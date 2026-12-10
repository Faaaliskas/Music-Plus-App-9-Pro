package com.falisk.musicplus;

import android.app.Notification;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.media.Rating;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import org.json.JSONObject;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MediaListenerService extends NotificationListenerService {
    private static final String TAG = "MediaListenerService";
    public static final String ACTION_STATE_UPDATED = "com.falisk.musicplus.ACTION_STATE_UPDATED";

    public static volatile boolean isServiceConnected = false;
    public static volatile String currentTitle = "";
    public static volatile String currentArtist = "";
    public static volatile String currentPlayerPkg = "";
    public static volatile boolean currentIsPlaying = false;
    public static volatile long currentDurationMs = 0L;
    public static volatile Bitmap currentCoverBitmap = null;
    public static volatile String lastErrorInfo = "";

    private MediaSessionManager mediaSessionManager;
    private static MediaController activeController = null;
    private static Notification.Action[] activeNotifActions = null;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private String lastTitle = "";
    private String lastArtist = "";
    private String lastAlbum = "";
    private long lastDurationMs = 0L;
    private long lastPositionMs = 0L;
    private long lastPositionUpdateTime = 0L;
    private float lastPlaybackSpeed = 1.0f;
    private boolean lastIsPlaying = false;
    private boolean lastIsLiked = false;
    private boolean lastIsDisliked = false;
    private String lastCoverArtUriStr = "";

    private VolumeController volumeController;
    private XiaomiHeadphonesManager xiaomiHeadphonesManager;
    private final XiaomiHeadphonesManager.XposedAncReceiver xposedReceiver = new XiaomiHeadphonesManager.XposedAncReceiver();

    private final BroadcastReceiver volumeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("android.media.VOLUME_CHANGED_ACTION".equals(intent.getAction())) {
                syncStateToWatch();
            }
        }
    };

    private final MediaController.Callback mediaControllerCallback = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            super.onPlaybackStateChanged(state);
            handlePlaybackState(state);
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            super.onMetadataChanged(metadata);
            handleMetadata(metadata);
        }

        @Override
        public void onSessionDestroyed() {
            super.onSessionDestroyed();
            activeController = null;
            refreshAndSync();
        }
    };

    private final MediaSessionManager.OnActiveSessionsChangedListener sessionListener =
        new MediaSessionManager.OnActiveSessionsChangedListener() {
            @Override
            public void onActiveSessionsChanged(List<MediaController> controllers) {
                updateActiveSession(controllers);
            }
        };

    @Override
    public void onCreate() {
        super.onCreate();
        volumeController = new VolumeController(this);
        xiaomiHeadphonesManager = new XiaomiHeadphonesManager(this);

        MiFitnessBridge.activeMediaListener = this;
        MiFitnessBridge.currentVolumeController = volumeController;
        MiFitnessBridge.currentXiaomiHeadphonesManager = xiaomiHeadphonesManager;

        mediaSessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
        LocalWatchServer.start(this);
        try {
            IntentFilter vf = new IntentFilter("android.media.VOLUME_CHANGED_ACTION");
            if (Build.VERSION.SDK_INT >= 33) {
                Method m = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                m.invoke(this, volumeReceiver, vf, 2);
            } else {
                registerReceiver(volumeReceiver, vf);
            }
        } catch (Exception ignored) {}
        try {
            IntentFilter xf = new IntentFilter("com.falisk.musicplus.ACTION_XPOSED_ANC_CHANGED");
            xf.addAction("com.falisk.musicplus.ACTION_XPOSED_BATTERY_CHANGED");
            xf.addAction("com.falisk.musicplus.ACTION_XPOSED_PONG");
            if (Build.VERSION.SDK_INT >= 33) {
                Method m = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                m.invoke(this, xposedReceiver, xf, 2);
            } else {
                registerReceiver(xposedReceiver, xf);
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        isServiceConnected = true;
        lastErrorInfo = "";
        try {
            ComponentName component = new ComponentName(this, MediaListenerService.class);
            mediaSessionManager.addOnActiveSessionsChangedListener(sessionListener, component);
        } catch (Exception e) {
            lastErrorInfo = e.getMessage();
        }
        refreshAndSync();
        if (XiaomiHeadphonesManager.isHeadphonesEnabled(this)) {
            XiaomiHeadphonesManager.pingXposedBridge(this);
        }
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        isServiceConnected = false;
        try {
            mediaSessionManager.removeOnActiveSessionsChangedListener(sessionListener);
        } catch (Exception ignored) {}
        notifyUiUpdated();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isServiceConnected = false;
        MiFitnessBridge.activeMediaListener = null;
        try { unregisterReceiver(volumeReceiver); } catch (Exception ignored) {}
        try { unregisterReceiver(xposedReceiver); } catch (Exception ignored) {}
        if (activeController != null) {
            try { activeController.unregisterCallback(mediaControllerCallback); } catch (Exception ignored) {}
        }
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        super.onNotificationPosted(sbn);
        LocalWatchServer.start(this);
        if (sbn == null || sbn.getNotification() == null) return;
        processMediaNotification(sbn);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        super.onNotificationRemoved(sbn);
        if (sbn != null && activeController != null && sbn.getPackageName().equals(activeController.getPackageName())) {
            refreshAndSync();
        }
    }

    public static boolean scanSessionsDirectly(Context ctx) {
        try {
            MediaSessionManager msm = (MediaSessionManager) ctx.getSystemService(Context.MEDIA_SESSION_SERVICE);
            ComponentName cn = new ComponentName(ctx, MediaListenerService.class);
            List<MediaController> list = msm.getActiveSessions(cn);
            lastErrorInfo = "";
            if (list != null && !list.isEmpty()) {
                MediaController playing = list.get(0);
                for (MediaController c : list) {
                    PlaybackState st = c.getPlaybackState();
                    if (st != null && st.getState() == PlaybackState.STATE_PLAYING) {
                        playing = c;
                        break;
                    }
                }
                activeController = playing;
                currentPlayerPkg = playing.getPackageName();
                MediaMetadata meta = playing.getMetadata();
                if (meta != null) {
                    String t = meta.getString(MediaMetadata.METADATA_KEY_TITLE);
                    if (TextUtils.isEmpty(t)) t = meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
                    if (!TextUtils.isEmpty(t)) currentTitle = t;
                    String a = meta.getString(MediaMetadata.METADATA_KEY_ARTIST);
                    if (TextUtils.isEmpty(a)) a = meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
                    if (TextUtils.isEmpty(a)) a = meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
                    if (!TextUtils.isEmpty(a)) currentArtist = a;
                    long dur = meta.getLong(MediaMetadata.METADATA_KEY_DURATION);
                    if (dur > 0) currentDurationMs = dur;

                    Bitmap art = meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
                    if (art == null) art = meta.getBitmap(MediaMetadata.METADATA_KEY_ART);
                    if (art == null) art = meta.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
                    if (art != null) {
                        currentCoverBitmap = art;
                        MiFitnessBridge.latestCoverJpegBytes = MiFitnessBridge.encodeBitmapToJpegBytes(art);
                    }
                }
                PlaybackState st = playing.getPlaybackState();
                currentIsPlaying = (st != null && st.getState() == PlaybackState.STATE_PLAYING);
                if (MiFitnessBridge.activeMediaListener != null) {
                    MiFitnessBridge.activeMediaListener.attachController(playing);
                } else {
                    MiFitnessBridge.refreshLiveState(ctx, playing);
                }
                return true;
            }
        } catch (SecurityException se) {
            lastErrorInfo = "Нет разрешения NotificationListener: " + se.getMessage();
        } catch (Exception e) {
            lastErrorInfo = e.getMessage();
        }
        return false;
    }

    public static void staticTogglePlayPause(Context ctx) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController == null) return;
        MediaController.TransportControls tc = activeController.getTransportControls();
        if (tc == null) return;
        PlaybackState st = activeController.getPlaybackState();
        if (st != null && st.getState() == PlaybackState.STATE_PLAYING) tc.pause();
        else tc.play();
    }

    public static void staticNext(Context ctx) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController != null && activeController.getTransportControls() != null) {
            activeController.getTransportControls().skipToNext();
        }
    }

    public static void staticPrev(Context ctx) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController != null && activeController.getTransportControls() != null) {
            activeController.getTransportControls().skipToPrevious();
        }
    }

    public static void staticSeekTo(Context ctx, long pos) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController != null && activeController.getTransportControls() != null) {
            activeController.getTransportControls().seekTo(pos);
        }
    }

    public static void staticSetControllerVolume(Context ctx, int target) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController != null) {
            try { activeController.setVolumeTo(target, 0); } catch (Exception ignored) {}
        }
    }

    public static void staticAdjustControllerVolume(Context ctx, int direction) {
        if (activeController == null && ctx != null) scanSessionsDirectly(ctx);
        if (activeController != null) {
            try { activeController.adjustVolume(direction, 0); } catch (Exception ignored) {}
        }
    }

    private boolean processMediaNotification(StatusBarNotification sbn) {
        Notification notif = sbn.getNotification();
        if (notif == null || notif.extras == null) return false;
        Bundle extras = notif.extras;

        Object tokenObj = extras.getParcelable(Notification.EXTRA_MEDIA_SESSION);
        if (tokenObj instanceof MediaSession.Token) {
            MediaSession.Token token = (MediaSession.Token) tokenObj;
            if (notif.actions != null && notif.actions.length > 0) {
                activeNotifActions = notif.actions;
            }
            try {
                MediaController controller = new MediaController(this, token);
                PlaybackState st = controller.getPlaybackState();
                boolean isNewPlaying = (st != null && st.getState() == PlaybackState.STATE_PLAYING);
                if (activeController == null || sbn.getPackageName().equals(currentPlayerPkg) || isNewPlaying) {
                    attachController(controller);
                    extractFromNotificationExtras(extras, notif, sbn.getPackageName());
                }
                return true;
            } catch (Exception e) {
                Log.e(TAG, "Error creating MediaController from notification token", e);
            }
        }
        return false;
    }

    private void extractFromNotificationExtras(Bundle extras, Notification notif, String pkg) {
        boolean updated = false;
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        if (TextUtils.isEmpty(lastTitle) && titleCs != null && titleCs.length() > 0) {
            lastTitle = titleCs.toString();
            updated = true;
        }
        if (TextUtils.isEmpty(lastArtist) && textCs != null && textCs.length() > 0) {
            lastArtist = textCs.toString();
            updated = true;
        }
        if (TextUtils.isEmpty(currentPlayerPkg)) {
            currentPlayerPkg = pkg;
        }

        if (currentCoverBitmap == null) {
            Bitmap art = extras.getParcelable(Notification.EXTRA_LARGE_ICON);
            if (art == null && notif.getLargeIcon() != null) {
                try {
                    Icon icon = notif.getLargeIcon();
                    Drawable d = icon.loadDrawable(this);
                    if (d instanceof BitmapDrawable) {
                        art = ((BitmapDrawable) d).getBitmap();
                    }
                } catch (Exception ignored) {}
            }
            if (art != null) {
                currentCoverBitmap = art;
                MiFitnessBridge.latestCoverJpegBytes = MiFitnessBridge.encodeBitmapToJpegBytes(art);
                updated = true;
            }
        }
        if (updated) syncStateToWatch();
    }

    public void refreshAndSync() {
        try {
            ComponentName component = new ComponentName(this, MediaListenerService.class);
            List<MediaController> controllers = mediaSessionManager.getActiveSessions(component);
            lastErrorInfo = "";
            if (controllers != null && !controllers.isEmpty()) {
                updateActiveSession(controllers);
                return;
            }
        } catch (Exception e) {
            lastErrorInfo = e.getMessage();
        }

        try {
            StatusBarNotification[] activeNotifs = getActiveNotifications();
            if (activeNotifs != null) {
                for (StatusBarNotification sbn : activeNotifs) {
                    if (processMediaNotification(sbn)) return;
                }
            }
        } catch (Exception ignored) {}

        syncStateToWatch();
    }

    private void updateActiveSession(List<MediaController> controllers) {
        if (controllers == null || controllers.isEmpty()) {
            try {
                StatusBarNotification[] activeNotifs = getActiveNotifications();
                if (activeNotifs != null) {
                    for (StatusBarNotification sbn : activeNotifs) {
                        if (processMediaNotification(sbn)) return;
                    }
                }
            } catch (Exception ignored) {}

            activeController = null;
            currentPlayerPkg = "";
            lastIsPlaying = false;
            syncStateToWatch();
            return;
        }

        MediaController playing = null;
        for (MediaController c : controllers) {
            PlaybackState st = c.getPlaybackState();
            if (st != null && st.getState() == PlaybackState.STATE_PLAYING) {
                playing = c;
                break;
            }
        }
        if (playing == null) playing = controllers.get(0);

        attachController(playing);
    }

    private void attachController(MediaController controller) {
        if (activeController == null || !activeController.getSessionToken().equals(controller.getSessionToken())) {
            if (activeController != null) {
                try { activeController.unregisterCallback(mediaControllerCallback); } catch (Exception ignored) {}
            }
            activeController = controller;
            currentPlayerPkg = controller.getPackageName();
            activeController.registerCallback(mediaControllerCallback, handler);
        }
        // Update actions from active notifications of this player
        try {
            resolveNotifActions(getActiveNotifications());
        } catch (Exception ignored) {}

        handleMetadata(controller.getMetadata());
        handlePlaybackState(controller.getPlaybackState());
    }

    private void handleMetadata(MediaMetadata metadata) {
        if (metadata != null) {
            String prevTitle = lastTitle;
            String t = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (!TextUtils.isEmpty(t)) lastTitle = t;
            else {
                String dt = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
                if (!TextUtils.isEmpty(dt)) lastTitle = dt;
            }
            if (!TextUtils.equals(prevTitle, lastTitle)
                    && !isAutoStateMode(this, currentPlayerPkg)
                    && STATE_MODE_RESET.equals(getStateModePref(this, currentPlayerPkg))) {
                lastIsLiked = false;
                lastIsDisliked = false;
            }
            currentTitle = lastTitle;

            String a = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (TextUtils.isEmpty(a)) a = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
            if (TextUtils.isEmpty(a)) a = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
            if (!TextUtils.isEmpty(a)) lastArtist = a;
            currentArtist = lastArtist;

            String al = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM);
            if (!TextUtils.isEmpty(al)) lastAlbum = al;
            lastDurationMs = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            currentDurationMs = lastDurationMs;

            Bitmap art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (art == null) art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (art == null) art = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);

            if (art != null) {
                currentCoverBitmap = art;
                MiFitnessBridge.latestCoverJpegBytes = MiFitnessBridge.encodeBitmapToJpegBytes(art);
            } else {
                if (!TextUtils.equals(prevTitle, lastTitle)) {
                    currentCoverBitmap = null;
                    MiFitnessBridge.latestCoverJpegBytes = null;
                }
                // Check cover URI (used by Zvuk / Spotify / others)
                String uriStr = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI);
                if (TextUtils.isEmpty(uriStr)) uriStr = metadata.getString(MediaMetadata.METADATA_KEY_ART_URI);
                if (TextUtils.isEmpty(uriStr)) uriStr = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI);

                if (!TextUtils.isEmpty(uriStr) && !uriStr.equals(lastCoverArtUriStr)) {
                    lastCoverArtUriStr = uriStr;
                    loadCoverFromUriAsync(uriStr);
                }
            }
        }
        syncStateToWatch();
    }

    private void loadCoverFromUriAsync(final String uriStr) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Bitmap bmp = null;
                    if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                        HttpURLConnection conn = (HttpURLConnection) new URL(uriStr).openConnection();
                        conn.setConnectTimeout(4000);
                        conn.setReadTimeout(4000);
                        InputStream is = conn.getInputStream();
                        bmp = BitmapFactory.decodeStream(is);
                        is.close();
                    } else {
                        InputStream is = getContentResolver().openInputStream(Uri.parse(uriStr));
                        if (is != null) {
                            bmp = BitmapFactory.decodeStream(is);
                            is.close();
                        }
                    }
                    if (bmp != null) {
                        currentCoverBitmap = bmp;
                        MiFitnessBridge.latestCoverJpegBytes = MiFitnessBridge.encodeBitmapToJpegBytes(bmp);
                        handler.post(new Runnable() {
                            @Override public void run() { syncStateToWatch(); }
                        });
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Failed to load cover URI: " + uriStr);
                }
            }
        }).start();
    }

    private void handlePlaybackState(PlaybackState state) {
        if (state != null) {
            lastIsPlaying = state.getState() == PlaybackState.STATE_PLAYING;
            lastPositionMs = Math.max(0L, state.getPosition());
            lastPositionUpdateTime = state.getLastPositionUpdateTime() > 0
                    ? state.getLastPositionUpdateTime()
                    : SystemClock.elapsedRealtime();
            lastPlaybackSpeed = state.getPlaybackSpeed() > 0 ? state.getPlaybackSpeed() : 1.0f;
        } else {
            lastIsPlaying = false;
            lastPositionMs = 0L;
            lastPositionUpdateTime = 0L;
        }
        currentIsPlaying = lastIsPlaying;
        syncStateToWatch();
    }

    public void refreshLiveStateFromController() {
        if (activeController == null) {
            scanSessionsDirectly(this);
        }
        if (activeController != null) {
            try {
                PlaybackState st = activeController.getPlaybackState();
                if (st != null) {
                    boolean playingNow = (st.getState() == PlaybackState.STATE_PLAYING);
                    long stPos = Math.max(0L, st.getPosition());
                    long stUpd = st.getLastPositionUpdateTime() > 0 ? st.getLastPositionUpdateTime() : SystemClock.elapsedRealtime();

                    if (playingNow != lastIsPlaying || stUpd != lastPositionUpdateTime || stPos != lastPositionMs) {
                        lastIsPlaying = playingNow;
                        currentIsPlaying = playingNow;
                        lastPositionMs = stPos;
                        lastPositionUpdateTime = stUpd;
                        lastPlaybackSpeed = st.getPlaybackSpeed() > 0 ? st.getPlaybackSpeed() : 1.0f;
                    }
                }
                if (lastDurationMs <= 0) {
                    MediaMetadata meta = activeController.getMetadata();
                    if (meta != null) {
                        long dur = meta.getLong(MediaMetadata.METADATA_KEY_DURATION);
                        if (dur > 0) {
                            lastDurationMs = dur;
                            currentDurationMs = dur;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    public static long getStaticLivePositionMs(Context ctx) {
        if (MiFitnessBridge.activeMediaListener != null) {
            return MiFitnessBridge.activeMediaListener.getLivePositionMs();
        }
        if (activeController == null) {
            scanSessionsDirectly(ctx);
        }
        if (activeController != null) {
            try {
                if (currentDurationMs <= 0) {
                    MediaMetadata meta = activeController.getMetadata();
                    if (meta != null) {
                        long dur = meta.getLong(MediaMetadata.METADATA_KEY_DURATION);
                        if (dur > 0) currentDurationMs = dur;
                    }
                }
                PlaybackState st = activeController.getPlaybackState();
                if (st != null) {
                    long pos = Math.max(0L, st.getPosition());
                    boolean playing = (st.getState() == PlaybackState.STATE_PLAYING);
                    currentIsPlaying = playing;
                    long upd = st.getLastPositionUpdateTime();
                    if (playing && upd > 0) {
                        long elapsed = SystemClock.elapsedRealtime() - upd;
                        float spd = st.getPlaybackSpeed() > 0 ? st.getPlaybackSpeed() : 1.0f;
                        if (elapsed > 0) pos += (long) (elapsed * spd);
                    }
                    if (currentDurationMs > 0 && pos > currentDurationMs) pos = currentDurationMs;
                    return Math.max(0L, pos);
                }
            } catch (Exception ignored) {}
        }
        return 0L;
    }

    public long getLivePositionMs() {
        refreshLiveStateFromController();
        long pos = lastPositionMs;
        if (lastIsPlaying && lastPositionUpdateTime > 0) {
            long elapsed = SystemClock.elapsedRealtime() - lastPositionUpdateTime;
            if (elapsed > 0) {
                pos += (long) (elapsed * (lastPlaybackSpeed > 0 ? lastPlaybackSpeed : 1.0f));
            }
        }
        if (lastDurationMs > 0 && pos > lastDurationMs) {
            pos = lastDurationMs;
        }
        return Math.max(0L, pos);
    }

    private void notifyUiUpdated() {
        currentTitle = lastTitle;
        currentArtist = lastArtist;
        currentIsPlaying = lastIsPlaying;
        currentDurationMs = lastDurationMs;
        Intent uiIntent = new Intent(ACTION_STATE_UPDATED);
        uiIntent.setPackage(getPackageName());
        sendBroadcast(uiIntent);
    }

    public void syncStateToWatch() {
        notifyUiUpdated();
        try {
            detectButtonStates();
            JSONObject json = new JSONObject();
            json.put("title", lastTitle);
            json.put("artist", lastArtist);
            json.put("album", lastAlbum);
            json.put("isPlaying", lastIsPlaying);
            json.put("positionMs", getLivePositionMs());
            json.put("durationMs", lastDurationMs);
            json.put("isLiked", lastIsLiked);
            json.put("isDisliked", lastIsDisliked);
            json.put("hasLikeAction", hasLikeAction(this));
            json.put("hasDislikeAction", hasDislikeAction(this));
            boolean hasCover = (MiFitnessBridge.latestCoverJpegBytes != null && MiFitnessBridge.latestCoverJpegBytes.length > 0);
            json.put("hasCover", hasCover);
            json.put("coverId", Math.abs((lastTitle + "_" + lastArtist).hashCode()));
            json.put("volumePercent", volumeController.getMediaVolumePercent());

            BluetoothDevice dev = xiaomiHeadphonesManager.getConnectedXiaomiHeadphone();
            boolean isXiaomi = dev != null;
            boolean showHeadphones = XiaomiHeadphonesManager.isHeadphonesEnabled(this);
            if (!isXiaomi) {
                XiaomiHeadphonesManager.resetWhenDisconnected();
            }
            json.put("showHeadphoneAnc", showHeadphones);
            json.put("isXiaomiHeadphonesConnected", showHeadphones && isXiaomi);
            json.put("xiaomiHeadphoneName", isXiaomi ? dev.getName() : "");
            json.put("ancMode", xiaomiHeadphonesManager.getCurrentAncMode());
            json.put("leftBattery", xiaomiHeadphonesManager.getLeftBattery());
            json.put("rightBattery", xiaomiHeadphonesManager.getRightBattery());
            json.put("caseBattery", xiaomiHeadphonesManager.getCaseBattery());
            json.put("leftCharging", xiaomiHeadphonesManager.isLeftCharging());
            json.put("rightCharging", xiaomiHeadphonesManager.isRightCharging());
            json.put("caseCharging", xiaomiHeadphonesManager.isCaseCharging());
            json.put("lang", getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE).getString("app_lang", "en"));
            json.put("client", MiFitnessBridge.detectedWatchClient);
            json.put("lang", getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("app_lang", "en"));

            MiFitnessBridge.sendStateToWatch(this, json);
        } catch (Exception e) {
            Log.e(TAG, "Error syncing state to watch", e);
        }
    }

    public void togglePlayPause() {
        staticTogglePlayPause(this);
    }

    public void skipToNext() {
        staticNext(this);
    }

    public void skipToPrevious() {
        staticPrev(this);
    }

    public void seekTo(long pos) {
        if (activeController != null && activeController.getTransportControls() != null) {
            activeController.getTransportControls().seekTo(pos);
            lastPositionMs = pos;
            lastPositionUpdateTime = SystemClock.elapsedRealtime();
            syncStateToWatch();
        }
    }

    private static final String PREFS = "musicplus_prefs";
    private static final String KEY_AUTO_BUTTONS = "auto_buttons_mode";

    public static class DiscoveredButton {
        public final String id;
        public final String label;
        public DiscoveredButton(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    public static boolean isAutoButtonsMode(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_BUTTONS, true);
    }

    public static void setAutoButtonsMode(Context ctx, boolean auto) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_AUTO_BUTTONS, auto).apply();
    }

    public static String getManualButtonPref(Context ctx, String pkg, boolean isLike) {
        if (TextUtils.isEmpty(pkg)) return "";
        String key = (isLike ? "btn_like_" : "btn_dislike_") + pkg;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, "");
    }

    public static final String STATE_MODE_VALUE = "value";
    public static final String STATE_MODE_MATCH = "match";
    public static final String STATE_MODE_IMAGE = "image";
    public static final String STATE_MODE_MANUAL = "manual";
    public static final String STATE_MODE_RESET = "reset";

    public static void setManualButtonPref(Context ctx, String pkg, boolean isLike, String btnId) {
        if (TextUtils.isEmpty(pkg)) return;
        String key = (isLike ? "btn_like_" : "btn_dislike_") + pkg;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key, btnId != null ? btnId : "").apply();
    }

    public static boolean isAutoStateMode(Context ctx, String pkg) {
        String key = TextUtils.isEmpty(pkg) ? "state_auto_default" : ("state_auto_" + pkg);
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(key, true);
    }

    public static void setAutoStateMode(Context ctx, String pkg, boolean auto) {
        String key = TextUtils.isEmpty(pkg) ? "state_auto_default" : ("state_auto_" + pkg);
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, auto).apply();
    }

    public static String getStateModePref(Context ctx, String pkg) {
        String key = TextUtils.isEmpty(pkg) ? "state_mode_default" : ("state_mode_" + pkg);
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, STATE_MODE_VALUE);
    }

    public static void setStateModePref(Context ctx, String pkg, String mode) {
        String key = TextUtils.isEmpty(pkg) ? "state_mode_default" : ("state_mode_" + pkg);
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key, mode != null ? mode : STATE_MODE_VALUE).apply();
    }

    public static String getStateCustomValue(Context ctx, String pkg, String mode, boolean isLike) {
        String p = TextUtils.isEmpty(pkg) ? "default" : pkg;
        String key = "state_" + mode + "_" + (isLike ? "like_" : "dislike_") + p;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, "");
    }

    public static void setStateCustomValue(Context ctx, String pkg, String mode, boolean isLike, String val) {
        String p = TextUtils.isEmpty(pkg) ? "default" : pkg;
        String key = "state_" + mode + "_" + (isLike ? "like_" : "dislike_") + p;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key, val != null ? val : "").apply();
    }

    public static boolean isStateModeAvailable(Context ctx, String mode) {
        if (STATE_MODE_RESET.equals(mode)) return true;
        if (activeController == null) scanSessionsDirectly(ctx);
        if (STATE_MODE_VALUE.equals(mode)) {
            if (activeController == null) return false;
            try {
                MediaMetadata meta = activeController.getMetadata();
                if (meta != null && (meta.getRating(MediaMetadata.METADATA_KEY_USER_RATING) != null
                        || meta.getRating(MediaMetadata.METADATA_KEY_RATING) != null)) {
                    return true;
                }
                if (activeController.getRatingType() != Rating.RATING_NONE) return true;
                PlaybackState st = activeController.getPlaybackState();
                if (st != null && (st.getActions() & PlaybackState.ACTION_SET_RATING) != 0) return true;
            } catch (Exception ignored) {}
            return false;
        }
        StatusBarNotification[] notifs = null;
        if (MiFitnessBridge.activeMediaListener != null) {
            try { notifs = MiFitnessBridge.activeMediaListener.getActiveNotifications(); } catch (Exception ignored) {}
        }
        Notification.Action[] actions = resolveNotifActions(notifs);
        boolean hasCustom = activeController != null && activeController.getPlaybackState() != null
                && activeController.getPlaybackState().getCustomActions() != null
                && !activeController.getPlaybackState().getCustomActions().isEmpty();
        boolean hasNotif = actions != null && actions.length > 0;
        if (STATE_MODE_MATCH.equals(mode) || STATE_MODE_MANUAL.equals(mode)) {
            return hasCustom || hasNotif || (STATE_MODE_MANUAL.equals(mode) && isStateModeAvailable(ctx, STATE_MODE_VALUE));
        }
        if (STATE_MODE_IMAGE.equals(mode)) {
            if (hasCustom) {
                for (PlaybackState.CustomAction ca : activeController.getPlaybackState().getCustomActions()) {
                    if (ca != null && ca.getIcon() != 0) return true;
                }
            }
            if (hasNotif) {
                for (Notification.Action act : actions) {
                    if (act != null && (act.icon != 0 || (Build.VERSION.SDK_INT >= 23 && act.getIcon() != null))) return true;
                }
            }
            return false;
        }
        return true;
    }

    public static String getCurrentButtonValueSnapshot(Context ctx, String mode, boolean isLike) {
        if (activeController == null) scanSessionsDirectly(ctx);
        String pkg = currentPlayerPkg;
        String manualBtn = getManualButtonPref(ctx, pkg, isLike);
        StringBuilder sb = new StringBuilder();

        if (activeController != null && activeController.getPlaybackState() != null
                && activeController.getPlaybackState().getCustomActions() != null) {
            for (PlaybackState.CustomAction ca : activeController.getPlaybackState().getCustomActions()) {
                if (ca == null || ca.getAction() == null) continue;
                String actId = ca.getAction();
                String name = ca.getName() != null ? ca.getName().toString() : "";
                String combined = (actId + " " + name).toLowerCase();
                boolean matchBtn = ("custom:" + actId).equals(manualBtn)
                        || (TextUtils.isEmpty(manualBtn) && (isLike ? isLikeText(combined) : isDislikeText(combined)));
                if (matchBtn) {
                    if (STATE_MODE_MATCH.equals(mode)) {
                        sb.append(actId).append(TextUtils.isEmpty(name) ? "" : " | " + name);
                    } else {
                        String res = staticResolveResEntryName(ctx, pkg, ca.getIcon());
                        sb.append("action=").append(actId);
                        if (!TextUtils.isEmpty(name)) sb.append(", name=").append(name);
                        if (!TextUtils.isEmpty(res)) sb.append(", icon=").append(res);
                    }
                    break;
                }
            }
        }

        StatusBarNotification[] notifs = null;
        if (MiFitnessBridge.activeMediaListener != null) {
            try { notifs = MiFitnessBridge.activeMediaListener.getActiveNotifications(); } catch (Exception ignored) {}
        }
        Notification.Action[] actions = resolveNotifActions(notifs);
        if (actions != null) {
            for (int i = 0; i < actions.length; i++) {
                Notification.Action act = actions[i];
                if (act == null) continue;
                String title = act.title != null ? act.title.toString().trim() : "";
                String res = staticResolveIconEntryName(ctx, pkg, act);
                boolean matchBtn = ("notif:" + title).equals(manualBtn)
                        || ("notif_idx:" + i).equals(manualBtn)
                        || (TextUtils.isEmpty(manualBtn) && (isLike ? (isLikeText(title.toLowerCase()) || isLikeText(res)) : (isDislikeText(title.toLowerCase()) || isDislikeText(res))));
                if (matchBtn) {
                    if (sb.length() > 0) sb.append("\n");
                    if (STATE_MODE_MATCH.equals(mode)) {
                        sb.append(!TextUtils.isEmpty(title) ? title : ("#" + (i + 1)));
                    } else {
                        sb.append("title=").append(!TextUtils.isEmpty(title) ? title : ("#" + (i + 1)));
                        if (!TextUtils.isEmpty(res)) sb.append(", icon=").append(res);
                    }
                    break;
                }
            }
        }
        return sb.toString();
    }

    public static List<DiscoveredButton> getAvailableButtonsForCurrentPlayer(Context ctx) {
        List<DiscoveredButton> result = new ArrayList<>();
        boolean isEn = "en".equals(ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("app_lang", "en"));
        String sessionSuffix = isEn ? " (Session)" : " (Сессия)";
        String notifSuffix = isEn ? " (Notification)" : " (Уведомление)";
        if (activeController == null) scanSessionsDirectly(ctx);
        if (activeController != null) {
            PlaybackState st = activeController.getPlaybackState();
            if (st != null && st.getCustomActions() != null) {
                for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                    if (ca == null || ca.getAction() == null) continue;
                    String name = ca.getName() != null && ca.getName().length() > 0
                            ? ca.getName().toString()
                            : ca.getAction();
                    result.add(new DiscoveredButton("custom:" + ca.getAction(), name + sessionSuffix));
                }
            }
        }
        StatusBarNotification[] notifs = null;
        if (MiFitnessBridge.activeMediaListener != null) {
            try { notifs = MiFitnessBridge.activeMediaListener.getActiveNotifications(); } catch (Exception ignored) {}
        }
        Notification.Action[] actions = resolveNotifActions(notifs);
        AppLog.d(TAG, "getAvailableButtons: pkg=" + currentPlayerPkg
                + ", listenerConnected=" + isServiceConnected
                + ", notifs=" + (notifs != null ? notifs.length : -1)
                + ", actions=" + (actions != null ? actions.length : -1));
        java.util.Set<String> seenIds = new java.util.HashSet<>();
        if (actions != null) {
            for (int i = 0; i < actions.length; i++) {
                Notification.Action act = actions[i];
                if (act == null || act.actionIntent == null) continue;
                String title = act.title != null ? act.title.toString().trim() : "";
                String id = title.isEmpty() ? ("notif_idx:" + i) : ("notif:" + title);
                if (!seenIds.add(id)) {
                    id = "notif_idx:" + i;
                    if (!seenIds.add(id)) continue;
                }
                String label = title.isEmpty()
                        ? ((isEn ? "Button #" : "Кнопка #") + (i + 1) + notifSuffix)
                        : (title + notifSuffix);
                result.add(new DiscoveredButton(id, label));
            }
        }
        if (activeController != null) {
            PlaybackState st = activeController.getPlaybackState();
            long stdActions = st != null ? st.getActions() : 0;
            int ratingType = activeController.getRatingType();
            if (ratingType != Rating.RATING_NONE || (stdActions & PlaybackState.ACTION_SET_RATING) != 0) {
                String ratingSuffix = isEn ? " (Rating)" : " (Рейтинг)";
                result.add(new DiscoveredButton("rating:heart", (isEn ? "Heart" : "Сердце") + ratingSuffix));
                result.add(new DiscoveredButton("rating:thumb_up", (isEn ? "Thumb Up" : "Палец вверх") + ratingSuffix));
                result.add(new DiscoveredButton("rating:thumb_down", (isEn ? "Thumb Down" : "Палец вниз") + ratingSuffix));
            }
        }
        return result;
    }

    private static Notification.Action[] resolveNotifActions(StatusBarNotification[] activeNotifs) {
        if (activeNotifs != null) {
            List<Notification.Action> collected = new ArrayList<>();
            List<Notification.Action> mediaFallback = new ArrayList<>();
            for (StatusBarNotification sbn : activeNotifs) {
                if (sbn == null || sbn.getNotification() == null) continue;
                Notification notif = sbn.getNotification();
                if (notif.actions == null || notif.actions.length == 0) continue;
                boolean pkgMatch = TextUtils.isEmpty(currentPlayerPkg) || currentPlayerPkg.equals(sbn.getPackageName());
                if (pkgMatch) {
                    for (Notification.Action a : notif.actions) {
                        if (a != null) collected.add(a);
                    }
                } else if (notif.extras != null && notif.extras.containsKey(Notification.EXTRA_MEDIA_SESSION)) {
                    for (Notification.Action a : notif.actions) {
                        if (a != null) mediaFallback.add(a);
                    }
                }
            }
            if (!collected.isEmpty()) {
                activeNotifActions = collected.toArray(new Notification.Action[0]);
            } else if (!mediaFallback.isEmpty()) {
                activeNotifActions = mediaFallback.toArray(new Notification.Action[0]);
            }
        }
        return activeNotifActions;
    }

    private static boolean executeManualButton(MediaController ctrl, StatusBarNotification[] notifs, String btnId) {
        if (TextUtils.isEmpty(btnId)) return false;
        if (btnId.startsWith("rating:") && ctrl != null && ctrl.getTransportControls() != null) {
            try {
                if ("rating:heart".equals(btnId)) {
                    ctrl.getTransportControls().setRating(Rating.newHeartRating(true));
                    return true;
                } else if ("rating:thumb_up".equals(btnId)) {
                    ctrl.getTransportControls().setRating(Rating.newThumbRating(true));
                    return true;
                } else if ("rating:thumb_down".equals(btnId)) {
                    ctrl.getTransportControls().setRating(Rating.newThumbRating(false));
                    return true;
                }
            } catch (Exception ignored) {}
        }
        if (btnId.startsWith("custom:") && ctrl != null && ctrl.getTransportControls() != null) {
            String action = btnId.substring(7);
            ctrl.getTransportControls().sendCustomAction(action, null);
            return true;
        }
        if (btnId.startsWith("notif_idx:")) {
            try {
                int idx = Integer.parseInt(btnId.substring(10));
                Notification.Action[] actions = resolveNotifActions(notifs);
                if (actions != null && idx >= 0 && idx < actions.length && actions[idx] != null && actions[idx].actionIntent != null) {
                    actions[idx].actionIntent.send();
                    return true;
                }
            } catch (Exception ignored) {}
        }
        if (btnId.startsWith("notif:")) {
            String targetTitle = btnId.substring(6);
            Notification.Action[] actions = resolveNotifActions(notifs);
            if (actions != null) {
                for (Notification.Action act : actions) {
                    if (act != null && act.title != null && act.actionIntent != null
                            && targetTitle.equals(act.title.toString().trim())) {
                        try {
                            act.actionIntent.send();
                            return true;
                        } catch (Exception ignored) {}
                    }
                }
            }
        }
        return false;
    }

    public static boolean hasLikeAction(Context ctx) {
        if (activeController == null) scanSessionsDirectly(ctx);
        if (!isAutoButtonsMode(ctx)) {
            if (TextUtils.isEmpty(currentPlayerPkg)) return false;
            String id = getManualButtonPref(ctx, currentPlayerPkg, true);
            if (TextUtils.isEmpty(id)) return false;
            List<DiscoveredButton> avail = getAvailableButtonsForCurrentPlayer(ctx);
            for (DiscoveredButton b : avail) {
                if (id.equals(b.id)) return true;
            }
            return false;
        }
        if (activeController == null) return false;
        PlaybackState st = activeController.getPlaybackState();
        if (st != null && st.getCustomActions() != null) {
            for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                String a = ca.getAction() != null ? ca.getAction().toLowerCase() : "";
                String n = ca.getName() != null ? ca.getName().toString().toLowerCase() : "";
                String combined = a + " " + n;
                if ((combined.contains("like") || combined.contains("favorite") || combined.contains("favourite")
                        || combined.contains("love") || combined.contains("heart") || combined.contains("thumb_up")
                        || combined.contains("thumbs_up") || combined.contains("нравится") || combined.contains("лайк")
                        || combined.contains("любим") || combined.contains("избран"))
                        && !combined.contains("dislike") && !combined.contains("unlike")
                        && !combined.contains("не нравится") && !combined.contains("дизлайк")) {
                    return true;
                }
            }
        }
        if (hasMatchingNotifAction(new String[]{"нравится", "лайк", "любим", "like", "favorite", "love", "heart", "thumb up"},
                new String[]{"не нравится", "дизлайк", "dislike"})) {
            return true;
        }
        try {
            return activeController.getRatingType() != Rating.RATING_NONE;
        } catch (Exception ignored) {}
        return false;
    }

    public static boolean hasDislikeAction(Context ctx) {
        if (activeController == null) scanSessionsDirectly(ctx);
        if (!isAutoButtonsMode(ctx)) {
            if (TextUtils.isEmpty(currentPlayerPkg)) return false;
            String id = getManualButtonPref(ctx, currentPlayerPkg, false);
            if (TextUtils.isEmpty(id)) return false;
            List<DiscoveredButton> avail = getAvailableButtonsForCurrentPlayer(ctx);
            for (DiscoveredButton b : avail) {
                if (id.equals(b.id)) return true;
            }
            return false;
        }
        if (activeController == null) return false;
        PlaybackState st = activeController.getPlaybackState();
        if (st != null && st.getCustomActions() != null) {
            for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                String a = ca.getAction() != null ? ca.getAction().toLowerCase() : "";
                String n = ca.getName() != null ? ca.getName().toString().toLowerCase() : "";
                String combined = a + " " + n;
                if (combined.contains("dislike") || combined.contains("ban") || combined.contains("thumb_down")
                        || combined.contains("thumbs_down") || combined.contains("unlike") || combined.contains("negative")
                        || combined.contains("не нравится") || combined.contains("дизлайк")) {
                    return true;
                }
            }
        }
        if (hasMatchingNotifAction(new String[]{"не нравится", "дизлайк", "dislike", "ban", "thumb down"}, new String[]{})) {
            return true;
        }
        try {
            int rt = activeController.getRatingType();
            return rt == Rating.RATING_THUMB_UP_DOWN;
        } catch (Exception ignored) {}
        return false;
    }

    private static boolean hasMatchingNotifAction(String[] matchWords, String[] excludeWords) {
        StatusBarNotification[] notifs = null;
        if (MiFitnessBridge.activeMediaListener != null) {
            try { notifs = MiFitnessBridge.activeMediaListener.getActiveNotifications(); } catch (Exception ignored) {}
        }
        Notification.Action[] actions = resolveNotifActions(notifs);
        if (actions == null) return false;
        for (Notification.Action act : actions) {
            if (act == null || act.title == null || act.actionIntent == null) continue;
            String title = act.title.toString().toLowerCase();
            boolean excluded = false;
            for (String ex : excludeWords) {
                if (title.contains(ex)) { excluded = true; break; }
            }
            if (excluded) continue;
            for (String word : matchWords) {
                if (title.contains(word)) return true;
            }
        }
        return false;
    }

    public static void staticSetLike(Context ctx, boolean value) {
        if (activeController == null) scanSessionsDirectly(ctx);
        performLikeOnController(ctx, activeController, null, value);
    }

    public static void staticSetDislike(Context ctx, boolean value) {
        if (activeController == null) scanSessionsDirectly(ctx);
        performDislikeOnController(ctx, activeController, null, value);
    }

    private static boolean performLikeOnController(Context ctx, MediaController ctrl, StatusBarNotification[] activeNotifs, boolean value) {
        if (!isAutoButtonsMode(ctx)) {
            String manualId = getManualButtonPref(ctx, currentPlayerPkg, true);
            return executeManualButton(ctrl, activeNotifs, manualId);
        }
        if (ctrl == null || ctrl.getTransportControls() == null) return false;
        PlaybackState st = ctrl.getPlaybackState();
        if (st != null && st.getCustomActions() != null) {
            for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                String a = ca.getAction() != null ? ca.getAction().toLowerCase() : "";
                String n = ca.getName() != null ? ca.getName().toString().toLowerCase() : "";
                String combined = a + " " + n;
                if ((combined.contains("like") || combined.contains("favorite") || combined.contains("favourite")
                        || combined.contains("love") || combined.contains("heart") || combined.contains("thumb_up")
                        || combined.contains("thumbs_up") || combined.contains("нравится") || combined.contains("лайк")
                        || combined.contains("любим") || combined.contains("избран"))
                        && !combined.contains("dislike") && !combined.contains("unlike")
                        && !combined.contains("не нравится") && !combined.contains("дизлайк")) {
                    ctrl.getTransportControls().sendCustomAction(ca.getAction(), null);
                    return true;
                }
            }
        }
        if (triggerNotificationActionStatic(activeNotifs,
                new String[]{"нравится", "лайк", "любим", "like", "favorite", "love", "heart", "thumb up"},
                new String[]{"не нравится", "дизлайк", "dislike"})) {
            return true;
        }
        try { ctrl.getTransportControls().setRating(Rating.newHeartRating(value)); } catch (Exception ignored) {}
        try { ctrl.getTransportControls().setRating(Rating.newThumbRating(value)); } catch (Exception ignored) {}
        return true;
    }

    private static boolean performDislikeOnController(Context ctx, MediaController ctrl, StatusBarNotification[] activeNotifs, boolean value) {
        if (!isAutoButtonsMode(ctx)) {
            String manualId = getManualButtonPref(ctx, currentPlayerPkg, false);
            return executeManualButton(ctrl, activeNotifs, manualId);
        }
        if (ctrl == null || ctrl.getTransportControls() == null) return false;
        PlaybackState st = ctrl.getPlaybackState();
        if (st != null && st.getCustomActions() != null) {
            for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                String a = ca.getAction() != null ? ca.getAction().toLowerCase() : "";
                String n = ca.getName() != null ? ca.getName().toString().toLowerCase() : "";
                String combined = a + " " + n;
                if (combined.contains("dislike") || combined.contains("ban") || combined.contains("thumb_down")
                        || combined.contains("thumbs_down") || combined.contains("unlike") || combined.contains("negative")
                        || combined.contains("не нравится") || combined.contains("дизлайк")) {
                    ctrl.getTransportControls().sendCustomAction(ca.getAction(), null);
                    return true;
                }
            }
        }
        if (triggerNotificationActionStatic(activeNotifs,
                new String[]{"не нравится", "дизлайк", "dislike", "ban", "thumb down"},
                new String[]{})) {
            return true;
        }
        try { ctrl.getTransportControls().setRating(Rating.newThumbRating(false)); } catch (Exception ignored) {}
        try { ctrl.getTransportControls().setRating(Rating.newHeartRating(false)); } catch (Exception ignored) {}
        return true;
    }

    private static boolean triggerNotificationActionStatic(StatusBarNotification[] activeNotifs, String[] matchWords, String[] excludeWords) {
        Notification.Action[] actions = resolveNotifActions(activeNotifs);
        if (actions == null) return false;
        for (Notification.Action act : actions) {
            if (act == null || act.title == null || act.actionIntent == null) continue;
            String title = act.title.toString().toLowerCase();
            boolean excluded = false;
            for (String ex : excludeWords) {
                if (title.contains(ex)) { excluded = true; break; }
            }
            if (excluded) continue;
            for (String word : matchWords) {
                if (title.contains(word)) {
                    try {
                        act.actionIntent.send();
                        return true;
                    } catch (Exception ignored) {}
                }
            }
        }
        return false;
    }

    public void setLike(final boolean value) {
        lastIsLiked = value;
        if (value) lastIsDisliked = false;
        handler.post(new Runnable() {
            @Override
            public void run() {
                StatusBarNotification[] notifs = null;
                try { notifs = getActiveNotifications(); } catch (Exception ignored) {}
                performLikeOnController(MediaListenerService.this, activeController, notifs, value);
                syncStateToWatch();
            }
        });
    }

    public void setDislike(final boolean value) {
        lastIsDisliked = value;
        if (value) lastIsLiked = false;
        handler.post(new Runnable() {
            @Override
            public void run() {
                StatusBarNotification[] notifs = null;
                try { notifs = getActiveNotifications(); } catch (Exception ignored) {}
                performDislikeOnController(MediaListenerService.this, activeController, notifs, value);
                syncStateToWatch();
            }
        });
    }

    private void detectButtonStates() {
        boolean isAuto = isAutoStateMode(this, currentPlayerPkg);
        String mode = getStateModePref(this, currentPlayerPkg);
        if (!isAuto && STATE_MODE_RESET.equals(mode)) {
            return;
        }

        Boolean detectedLike = null;
        Boolean detectedDislike = null;

        if (isAuto || STATE_MODE_VALUE.equals(mode)) {
            Boolean[] res = detectValueState();
            if (res[0] != null) detectedLike = res[0];
            if (res[1] != null) detectedDislike = res[1];
        }

        if ((isAuto && (detectedLike == null || detectedDislike == null)) || (!isAuto && STATE_MODE_MATCH.equals(mode))) {
            Boolean[] res = detectMatchState(!isAuto);
            if (detectedLike == null && res[0] != null) detectedLike = res[0];
            if (detectedDislike == null && res[1] != null) detectedDislike = res[1];
        }

        if ((isAuto && (detectedLike == null || detectedDislike == null)) || (!isAuto && STATE_MODE_IMAGE.equals(mode))) {
            Boolean[] res = detectImageState();
            if (detectedLike == null && res[0] != null) detectedLike = res[0];
            if (detectedDislike == null && res[1] != null) detectedDislike = res[1];
        }

        if (!isAuto && STATE_MODE_MANUAL.equals(mode)) {
            Boolean[] res = detectManualState();
            if (res[0] != null) detectedLike = res[0];
            if (res[1] != null) detectedDislike = res[1];
        }

        if (detectedLike != null) lastIsLiked = detectedLike;
        if (detectedDislike != null) lastIsDisliked = detectedDislike;
    }

    private Boolean[] detectValueState() {
        Boolean liked = null;
        Boolean disliked = null;
        if (activeController != null) {
            try {
                MediaMetadata meta = activeController.getMetadata();
                if (meta != null) {
                    Rating r = meta.getRating(MediaMetadata.METADATA_KEY_USER_RATING);
                    if (r == null) r = meta.getRating(MediaMetadata.METADATA_KEY_RATING);
                    if (r != null) {
                        if (!r.isRated()) {
                            liked = Boolean.FALSE;
                            disliked = Boolean.FALSE;
                        } else {
                            int style = r.getRatingStyle();
                            if (style == Rating.RATING_HEART) {
                                liked = r.hasHeart();
                                if (r.hasHeart()) disliked = Boolean.FALSE;
                            } else if (style == Rating.RATING_THUMB_UP_DOWN) {
                                liked = r.isThumbUp();
                                disliked = !r.isThumbUp();
                            } else if (style == Rating.RATING_5_STARS || style == Rating.RATING_4_STARS || style == Rating.RATING_3_STARS) {
                                float stars = r.getStarRating();
                                liked = stars >= 3.0f;
                                disliked = stars <= 1.5f;
                            } else if (style == Rating.RATING_PERCENTAGE) {
                                float pct = r.getPercentRating();
                                liked = pct >= 60.0f;
                                disliked = pct <= 20.0f;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return new Boolean[]{liked, disliked};
    }

    private Boolean[] detectMatchState(boolean useCustomMatch) {
        Boolean liked = null;
        Boolean disliked = null;
        String customLike = useCustomMatch ? getStateCustomValue(this, currentPlayerPkg, STATE_MODE_MATCH, true).trim().toLowerCase() : "";
        String customDislike = useCustomMatch ? getStateCustomValue(this, currentPlayerPkg, STATE_MODE_MATCH, false).trim().toLowerCase() : "";
        String manualLike = getManualButtonPref(this, currentPlayerPkg, true);
        String manualDislike = getManualButtonPref(this, currentPlayerPkg, false);

        if (activeController != null) {
            try {
                PlaybackState st = activeController.getPlaybackState();
                if (st != null && st.getCustomActions() != null) {
                    for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                        if (ca == null || ca.getAction() == null) continue;
                        String actId = ca.getAction();
                        String combined = (actId + " " + (ca.getName() != null ? ca.getName().toString() : "")).toLowerCase();
                        Boolean extrasActive = checkBundleActiveFlag(ca.getExtras());
                        boolean isML = ("custom:" + actId).equals(manualLike);
                        boolean isMD = ("custom:" + actId).equals(manualDislike);

                        if (liked == null && (isML || isLikeText(combined))) {
                            if (!customLike.isEmpty()) liked = combined.contains(customLike);
                            else liked = inferToggleState(combined, "", extrasActive, true);
                        }
                        if (disliked == null && (isMD || isDislikeText(combined))) {
                            if (!customDislike.isEmpty()) disliked = combined.contains(customDislike);
                            else disliked = inferToggleState(combined, "", extrasActive, false);
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        if (liked == null || disliked == null) {
            try {
                StatusBarNotification[] notifs = null;
                try { notifs = getActiveNotifications(); } catch (Exception ignored) {}
                Notification.Action[] actions = resolveNotifActions(notifs);
                if (actions != null) {
                    for (int i = 0; i < actions.length; i++) {
                        Notification.Action act = actions[i];
                        if (act == null) continue;
                        String title = act.title != null ? act.title.toString().trim() : "";
                        String lower = title.toLowerCase();
                        Boolean extrasActive = checkBundleActiveFlag(act.getExtras());
                        boolean isML = ("notif:" + title).equals(manualLike) || ("notif_idx:" + i).equals(manualLike);
                        boolean isMD = ("notif:" + title).equals(manualDislike) || ("notif_idx:" + i).equals(manualDislike);

                        if (liked == null && (isML || isLikeText(lower))) {
                            if (!customLike.isEmpty()) liked = lower.contains(customLike);
                            else liked = inferToggleState(lower, "", extrasActive, true);
                        }
                        if (disliked == null && (isMD || isDislikeText(lower))) {
                            if (!customDislike.isEmpty()) disliked = lower.contains(customDislike);
                            else disliked = inferToggleState(lower, "", extrasActive, false);
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return new Boolean[]{liked, disliked};
    }

    private Boolean[] detectImageState() {
        Boolean liked = null;
        Boolean disliked = null;
        String manualLike = getManualButtonPref(this, currentPlayerPkg, true);
        String manualDislike = getManualButtonPref(this, currentPlayerPkg, false);

        if (activeController != null) {
            try {
                PlaybackState st = activeController.getPlaybackState();
                if (st != null && st.getCustomActions() != null) {
                    for (PlaybackState.CustomAction ca : st.getCustomActions()) {
                        if (ca == null || ca.getAction() == null) continue;
                        String actId = ca.getAction();
                        String combined = (actId + " " + (ca.getName() != null ? ca.getName().toString() : "")).toLowerCase();
                        String resName = staticResolveResEntryName(this, currentPlayerPkg, ca.getIcon());
                        boolean isML = ("custom:" + actId).equals(manualLike);
                        boolean isMD = ("custom:" + actId).equals(manualDislike);
                        if (liked == null && (isML || isLikeText(combined) || isLikeText(resName))) {
                            liked = inferToggleState("", resName, null, true);
                        }
                        if (disliked == null && (isMD || isDislikeText(combined) || isDislikeText(resName))) {
                            disliked = inferToggleState("", resName, null, false);
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        if (liked == null || disliked == null) {
            try {
                StatusBarNotification[] notifs = null;
                try { notifs = getActiveNotifications(); } catch (Exception ignored) {}
                Notification.Action[] actions = resolveNotifActions(notifs);
                if (actions != null) {
                    for (int i = 0; i < actions.length; i++) {
                        Notification.Action act = actions[i];
                        if (act == null) continue;
                        String title = act.title != null ? act.title.toString().trim() : "";
                        String lower = title.toLowerCase();
                        String resName = staticResolveIconEntryName(this, currentPlayerPkg, act);
                        boolean isML = ("notif:" + title).equals(manualLike) || ("notif_idx:" + i).equals(manualLike);
                        boolean isMD = ("notif:" + title).equals(manualDislike) || ("notif_idx:" + i).equals(manualDislike);
                        if (liked == null && (isML || isLikeText(lower) || isLikeText(resName))) {
                            liked = inferToggleState("", resName, null, true);
                        }
                        if (disliked == null && (isMD || isDislikeText(lower) || isDislikeText(resName))) {
                            disliked = inferToggleState("", resName, null, false);
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return new Boolean[]{liked, disliked};
    }

    private Boolean[] detectManualState() {
        String targetLike = getStateCustomValue(this, currentPlayerPkg, STATE_MODE_MANUAL, true).trim().toLowerCase();
        String targetDislike = getStateCustomValue(this, currentPlayerPkg, STATE_MODE_MANUAL, false).trim().toLowerCase();
        Boolean liked = null;
        Boolean disliked = null;
        if (!targetLike.isEmpty()) {
            String curLike = getCurrentButtonValueSnapshot(this, STATE_MODE_MANUAL, true).toLowerCase();
            if (!curLike.isEmpty()) liked = matchesTargetValue(curLike, targetLike);
        }
        if (!targetDislike.isEmpty()) {
            String curDislike = getCurrentButtonValueSnapshot(this, STATE_MODE_MANUAL, false).toLowerCase();
            if (!curDislike.isEmpty()) disliked = matchesTargetValue(curDislike, targetDislike);
        }
        return new Boolean[]{liked, disliked};
    }

    private static boolean matchesTargetValue(String haystack, String needle) {
        if (TextUtils.isEmpty(haystack) || TextUtils.isEmpty(needle)) return false;
        int idx = haystack.indexOf(needle);
        while (idx >= 0) {
            boolean negated = false;
            if (needle.startsWith("active") && idx >= 2 && "in".equals(haystack.substring(idx - 2, idx))) {
                negated = true;
            } else if ((needle.startsWith("like") || needle.startsWith("selected") || needle.startsWith("checked"))
                    && idx >= 2 && "un".equals(haystack.substring(idx - 2, idx))) {
                negated = true;
            } else if (needle.startsWith("like") && idx >= 3 && "dis".equals(haystack.substring(idx - 3, idx))) {
                negated = true;
            }
            if (!negated) return true;
            idx = haystack.indexOf(needle, idx + 1);
        }
        return false;
    }

    private static String staticResolveResEntryName(Context ctx, String pkg, int resId) {
        if (ctx == null || resId == 0 || TextUtils.isEmpty(pkg)) return "";
        try {
            return ctx.getPackageManager().getResourcesForApplication(pkg).getResourceEntryName(resId).toLowerCase();
        } catch (Exception ignored) {}
        return "";
    }

    private static String staticResolveIconEntryName(Context ctx, String pkg, Notification.Action act) {
        try {
            if (Build.VERSION.SDK_INT >= 23 && act.getIcon() != null) {
                android.graphics.drawable.Icon ic = act.getIcon();
                int type = (Integer) ic.getClass().getMethod("getType").invoke(ic);
                if (type == 2) { // Icon.TYPE_RESOURCE
                    String resPkg = (String) ic.getClass().getMethod("getResPackage").invoke(ic);
                    if (TextUtils.isEmpty(resPkg)) resPkg = pkg;
                    int resId = (Integer) ic.getClass().getMethod("getResId").invoke(ic);
                    return staticResolveResEntryName(ctx, resPkg, resId);
                }
            }
        } catch (Exception ignored) {}
        return staticResolveResEntryName(ctx, pkg, act.icon);
    }

    private static Boolean checkBundleActiveFlag(Bundle b) {
        if (b == null) return null;
        String[] keys = new String[]{"selected", "checked", "active", "liked", "is_liked", "isLiked", "favorited"};
        for (String k : keys) {
            if (b.containsKey(k)) return b.getBoolean(k);
        }
        return null;
    }

    private static boolean isLikeText(String s) {
        if (TextUtils.isEmpty(s)) return false;
        if (s.contains("dislike") || s.contains("дизлайк") || s.contains("не нравится") || s.contains("thumb_down")) return false;
        return s.contains("like") || s.contains("heart") || s.contains("favorite") || s.contains("fav")
                || s.contains("нравится") || s.contains("лайк") || s.contains("избран");
    }

    private static boolean isDislikeText(String s) {
        if (TextUtils.isEmpty(s)) return false;
        return s.contains("dislike") || s.contains("дизлайк") || s.contains("не нравится") || s.contains("thumb_down");
    }

    private static Boolean inferToggleState(String text, String resName, Boolean extrasActive, boolean isLike) {
        if (extrasActive != null) return extrasActive;
        String t = text != null ? text : "";
        String r = resName != null ? resName : "";

        // Check explicit "active / remove" phrasing in action or title
        if (isLike) {
            if (t.contains("unlike") || t.contains("unfavorite") || t.contains("unheart")
                    || t.contains("remove_like") || t.contains("remove like") || t.contains("remove_fav")
                    || t.contains("убрать из понравив") || t.contains("удалить из понравив")
                    || t.contains("убрать лайк") || t.contains("удалить лайк")
                    || t.contains("убрать из избран") || t.contains("удалить из избран")
                    || t.contains("liked") || t.contains("favorited")) {
                return Boolean.TRUE;
            }
        } else {
            if (t.contains("undislike") || t.contains("remove_dislike") || t.contains("remove dislike")
                    || t.contains("убрать дизлайк") || t.contains("удалить дизлайк")
                    || t.contains("disliked")) {
                return Boolean.TRUE;
            }
        }

        // Check resource icon naming conventions (e.g. _filled / _active vs _outline / _inactive)
        if (!r.isEmpty()) {
            if (r.contains("inactive") || r.contains("in_active") || r.contains("disabled")
                    || r.contains("unpressed") || r.contains("not_liked") || r.contains("unliked")
                    || r.contains("outline") || r.contains("border") || r.contains("empty")
                    || r.contains("unselected") || r.contains("unchecked") || r.contains("_off") || r.contains("unlike")) {
                return Boolean.FALSE;
            }
            if (r.contains("filled") || r.contains("active") || r.contains("selected")
                    || r.contains("checked") || r.contains("solid") || r.contains("pressed")
                    || r.contains("liked") || r.contains("disliked") || r.endsWith("_on")) {
                return Boolean.TRUE;
            }
        }
        return null;
    }
}

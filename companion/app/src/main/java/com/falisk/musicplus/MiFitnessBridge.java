package com.falisk.musicplus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.util.Base64;
import android.util.Log;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;

public class MiFitnessBridge {
    private static final String TAG = "MiFitnessBridge";
    public static final String WATCH_PACKAGE = "com.falisk.musicplus";
    public static volatile String latestStateJson = "{}";
    public static volatile byte[] latestCoverJpegBytes = null;

    public static MediaListenerService activeMediaListener = null;
    public static VolumeController currentVolumeController = null;
    public static XiaomiHeadphonesManager currentXiaomiHeadphonesManager = null;


    public static byte[] encodeBitmapToJpegBytes(Bitmap bitmap) {
        if (bitmap == null) return null;
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 120, 120, true);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 65, os);
            if (scaled != bitmap) scaled.recycle();
            return os.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public static String encodeBitmapToDataUri(Bitmap bitmap) {
        if (bitmap == null) return "";
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 160, 160, true);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, os);
            byte[] bytes = os.toByteArray();
            return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "Error encoding cover bitmap", e);
            return "";
        }
    }

    public static void sendStateToWatch(Context context, JSONObject json) {
        try {
            String jsonString = json.toString();
            latestStateJson = jsonString;
            Log.d(TAG, "Sending state to watch: " + jsonString);

            // 1. Global Mi Fitness (com.xiaomi.wearable)
            Intent globalIntent = new Intent("com.xiaomi.wear.interconnect.ACTION_SEND_MESSAGE");
            globalIntent.putExtra("package_name", WATCH_PACKAGE);
            globalIntent.putExtra("data", jsonString);
            globalIntent.setPackage("com.xiaomi.wearable");
            context.sendBroadcast(globalIntent);

            // 2. Chinese Mi Fitness (com.mi.health)
            Intent cnIntent = new Intent("com.xiaomi.wear.interconnect.ACTION_SEND_MESSAGE");
            cnIntent.putExtra("package_name", WATCH_PACKAGE);
            cnIntent.putExtra("data", jsonString);
            cnIntent.setPackage("com.mi.health");
            context.sendBroadcast(cnIntent);

            // 3. Generic sync broadcast
            Intent altIntent = new Intent("com.xiaomi.wearable.action.DATA_SYNC");
            altIntent.putExtra("target_app", WATCH_PACKAGE);
            altIntent.putExtra("payload", jsonString);
            context.sendBroadcast(altIntent);
        } catch (Exception e) {
            Log.e(TAG, "Error sending state to watch", e);
        }
    }

    public static void refreshLiveState(Context context, android.media.session.MediaController fallbackController) {
        try {
            if (activeMediaListener != null) {
                activeMediaListener.syncStateToWatch();
                return;
            }
            JSONObject json = new JSONObject();
            String title = MediaListenerService.currentTitle != null ? MediaListenerService.currentTitle : "";
            String artist = MediaListenerService.currentArtist != null ? MediaListenerService.currentArtist : "";
            long pos = MediaListenerService.getStaticLivePositionMs(context);
            json.put("title", title);
            json.put("artist", artist);
            json.put("album", "");
            json.put("isPlaying", MediaListenerService.currentIsPlaying);
            json.put("positionMs", pos);
            json.put("durationMs", MediaListenerService.currentDurationMs);
            json.put("isLiked", false);
            json.put("isDisliked", false);
            json.put("hasLikeAction", MediaListenerService.hasLikeAction(context));
            json.put("hasDislikeAction", MediaListenerService.hasDislikeAction(context));
            boolean hasCover = (latestCoverJpegBytes != null && latestCoverJpegBytes.length > 0);
            json.put("hasCover", hasCover);
            json.put("coverId", Math.abs((title + "_" + artist).hashCode()));

            VolumeController vc = currentVolumeController != null ? currentVolumeController : new VolumeController(context);
            json.put("volumePercent", vc.getMediaVolumePercent());

            XiaomiHeadphonesManager hm = currentXiaomiHeadphonesManager != null ? currentXiaomiHeadphonesManager : new XiaomiHeadphonesManager(context);
            android.bluetooth.BluetoothDevice dev = hm.getConnectedXiaomiHeadphone();
            boolean isXiaomi = dev != null;
            boolean showHeadphones = XiaomiHeadphonesManager.isHeadphonesEnabled(context);
            if (!isXiaomi) {
                XiaomiHeadphonesManager.resetWhenDisconnected();
            }
            json.put("showHeadphoneAnc", showHeadphones);
            json.put("isXiaomiHeadphonesConnected", showHeadphones && isXiaomi);
            json.put("xiaomiHeadphoneName", isXiaomi ? dev.getName() : "");
            json.put("ancMode", hm.getCurrentAncMode());
            json.put("leftBattery", hm.getLeftBattery());
            json.put("rightBattery", hm.getRightBattery());
            json.put("caseBattery", hm.getCaseBattery());
            json.put("leftCharging", hm.isLeftCharging());
            json.put("rightCharging", hm.isRightCharging());
            json.put("caseCharging", hm.isCaseCharging());
            latestStateJson = json.toString();
        } catch (Exception e) {
            Log.e(TAG, "Error refreshing live state", e);
        }
    }

    public static void handleWatchCommand(Context context, String commandJson) {
        try {
            JSONObject obj = new JSONObject(commandJson);
            String action = obj.optString("action", "");
            Log.d(TAG, "Received command from watch: " + action);

            MediaListenerService mediaService = activeMediaListener;
            VolumeController volumeCtrl = currentVolumeController != null ? currentVolumeController : new VolumeController(context);
            XiaomiHeadphonesManager headphonesMgr = currentXiaomiHeadphonesManager != null ? currentXiaomiHeadphonesManager : new XiaomiHeadphonesManager(context);

            switch (action) {
                case "GET_STATE":
                    if (mediaService != null) mediaService.refreshAndSync();
                    break;
                case "PLAY_PAUSE":
                    if (mediaService != null) mediaService.togglePlayPause();
                    else MediaListenerService.staticTogglePlayPause(context);
                    refreshLiveState(context, null);
                    break;
                case "NEXT":
                    if (mediaService != null) mediaService.skipToNext();
                    else MediaListenerService.staticNext(context);
                    refreshLiveState(context, null);
                    break;
                case "PREV":
                    if (mediaService != null) mediaService.skipToPrevious();
                    else MediaListenerService.staticPrev(context);
                    refreshLiveState(context, null);
                    break;
                case "SEEK":
                    long pos = obj.optLong("positionMs", -1);
                    if (pos >= 0) {
                        if (mediaService != null) mediaService.seekTo(pos);
                        else MediaListenerService.staticSeekTo(context, pos);
                        refreshLiveState(context, null);
                    }
                    break;
                case "LIKE":
                    boolean likeVal = obj.optBoolean("value", true);
                    if (mediaService != null) mediaService.setLike(likeVal);
                    else MediaListenerService.staticSetLike(context, likeVal);
                    break;
                case "DISLIKE":
                    boolean dislikeVal = obj.optBoolean("value", true);
                    if (mediaService != null) mediaService.setDislike(dislikeVal);
                    else MediaListenerService.staticSetDislike(context, dislikeVal);
                    break;
                case "VOLUME_UP":
                    volumeCtrl.volumeUp();
                    refreshLiveState(context, null);
                    break;
                case "VOLUME_DOWN":
                    volumeCtrl.volumeDown();
                    refreshLiveState(context, null);
                    break;
                case "VOLUME_SET":
                    int pct = obj.optInt("percent", 50);
                    volumeCtrl.setMediaVolumePercent(pct);
                    refreshLiveState(context, null);
                    break;
                case "SET_ANC_MODE":
                    int mode = obj.optInt("mode", 0);
                    headphonesMgr.setAncMode(mode);
                    refreshLiveState(context, null);
                    break;
                case "DEVICE_INFO":
                    String model = obj.optString("model", "").trim();
                    if (!model.isEmpty()) {
                        context.getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE)
                                .edit().putString("detected_watch_model", model).apply();
                        Intent ui = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
                        ui.setPackage(context.getPackageName());
                        context.sendBroadcast(ui);
                    }
                    break;
                case "SET_LANG":
                    String newLang = obj.optString("lang", "").trim();
                    if ("ru".equals(newLang) || "en".equals(newLang)) {
                        context.getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE)
                                .edit().putString("app_lang", newLang).apply();
                        Intent uiLang = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
                        uiLang.setPackage(context.getPackageName());
                        context.sendBroadcast(uiLang);
                        refreshLiveState(context, null);
                    }
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling watch command: " + commandJson, e);
        }
    }

    public static class WatchCommandReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String data = intent.getStringExtra("data");
            if (data == null) data = intent.getStringExtra("message");
            if (data == null) data = intent.getStringExtra("payload");
            if (data != null && !data.isEmpty()) {
                handleWatchCommand(context, data);
            }
        }
    }
}

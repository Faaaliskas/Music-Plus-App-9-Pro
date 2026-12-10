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
    public static volatile byte[] latestCoverHqJpegBytes = null;
    public static volatile byte[] latestCoverLvimgBytes = null;
    public static volatile String detectedWatchClient = "unknown";
    public static volatile long lastWatchPollMs = 0L;

    public static MediaListenerService activeMediaListener = null;
    public static VolumeController currentVolumeController = null;
    public static XiaomiHeadphonesManager currentXiaomiHeadphonesManager = null;


    public static byte[] encodeBitmapToJpegBytes(Bitmap bitmap) {
        if (bitmap == null) {
            latestCoverHqJpegBytes = null;
            latestCoverLvimgBytes = null;
            return null;
        }
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 120, 120, true);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 65, os);
            if (scaled != bitmap) scaled.recycle();

            Bitmap hq = Bitmap.createScaledBitmap(bitmap, 240, 240, true);
            ByteArrayOutputStream hqOs = new ByteArrayOutputStream();
            hq.compress(Bitmap.CompressFormat.JPEG, 90, hqOs);
            latestCoverHqJpegBytes = hqOs.toByteArray();
            if (hq != bitmap) hq.recycle();

            latestCoverLvimgBytes = encodeBitmapToLvimgIndexed8(bitmap, 180, 180);
            return os.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public static byte[] encodeBitmapToLvimgIndexed8(Bitmap bitmap, int w, int h) {
        if (bitmap == null) return null;
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, w, h, true);
            int[] px = new int[w * h];
            scaled.getPixels(px, 0, w, 0, 0, w, h);
            if (scaled != bitmap) scaled.recycle();

            // 6x8x5 = 240 RGB colors + 16 greyscale = 256 palette entries (BGRA8888 / ARGB8888)
            int[] palR = new int[256];
            int[] palG = new int[256];
            int[] palB = new int[256];
            int idx = 0;
            for (int r = 0; r < 6; r++) {
                for (int g = 0; g < 8; g++) {
                    for (int b = 0; b < 5; b++) {
                        palR[idx] = (r * 255) / 5;
                        palG[idx] = (g * 255) / 7;
                        palB[idx] = (b * 255) / 4;
                        idx++;
                    }
                }
            }
            for (int k = 0; k < 16; k++) {
                int v = (k * 255) / 15;
                palR[240 + k] = v;
                palG[240 + k] = v;
                palB[240 + k] = v;
            }

            int dataSize = 1024 + w * h;
            byte[] out = new byte[12 + dataSize];
            // lv_img_header_t: cf=10 (INDEXED_8BIT), w:11@10, h:11@21
            int hdr = 10 | ((w & 0x7FF) << 10) | ((h & 0x7FF) << 21);
            out[0] = (byte) (hdr & 0xFF);
            out[1] = (byte) ((hdr >> 8) & 0xFF);
            out[2] = (byte) ((hdr >> 16) & 0xFF);
            out[3] = (byte) ((hdr >> 24) & 0xFF);
            out[4] = (byte) (dataSize & 0xFF);
            out[5] = (byte) ((dataSize >> 8) & 0xFF);
            out[6] = (byte) ((dataSize >> 16) & 0xFF);
            out[7] = (byte) ((dataSize >> 24) & 0xFF);
            // data ptr = 0 (fixed up by watch C code)

            for (int i = 0; i < 256; i++) {
                int p = 12 + i * 4;
                out[p]     = (byte) palB[i];
                out[p + 1] = (byte) palG[i];
                out[p + 2] = (byte) palR[i];
                out[p + 3] = (byte) 0xFF;
            }

            int[] errR = new int[w * h];
            int[] errG = new int[w * h];
            int[] errB = new int[w * h];
            for (int i = 0; i < w * h; i++) {
                int c = px[i];
                errR[i] = (c >> 16) & 0xFF;
                errG[i] = (c >> 8) & 0xFF;
                errB[i] = c & 0xFF;
            }

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int pos = y * w + x;
                    int r = Math.max(0, Math.min(255, errR[pos]));
                    int g = Math.max(0, Math.min(255, errG[pos]));
                    int b = Math.max(0, Math.min(255, errB[pos]));

                    int qr = (r * 5 + 127) / 255;
                    int qg = (g * 7 + 127) / 255;
                    int qb = (b * 4 + 127) / 255;
                    int bestIdx = (qr * 8 + qg) * 5 + qb;
                    int dr = r - palR[bestIdx];
                    int dg = g - palG[bestIdx];
                    int db = b - palB[bestIdx];
                    int bestErr = dr * dr + dg * dg + db * db;

                    // Check nearest greyscale slot if near neutral
                    int avg = (r + g + b) / 3;
                    int gk = (avg * 15 + 127) / 255;
                    int gIdx = 240 + gk;
                    int gdr = r - palR[gIdx];
                    int gdg = g - palG[gIdx];
                    int gdb = b - palB[gIdx];
                    int gErr = gdr * gdr + gdg * gdg + gdb * gdb;
                    if (gErr < bestErr) {
                        bestIdx = gIdx;
                        dr = gdr; dg = gdg; db = gdb;
                    }

                    out[12 + 1024 + pos] = (byte) bestIdx;

                    // Floyd-Steinberg diffusion
                    if (x + 1 < w) {
                        errR[pos + 1] += (dr * 7) >> 4;
                        errG[pos + 1] += (dg * 7) >> 4;
                        errB[pos + 1] += (db * 7) >> 4;
                    }
                    if (y + 1 < h) {
                        if (x > 0) {
                            errR[pos + w - 1] += (dr * 3) >> 4;
                            errG[pos + w - 1] += (dg * 3) >> 4;
                            errB[pos + w - 1] += (db * 3) >> 4;
                        }
                        errR[pos + w] += (dr * 5) >> 4;
                        errG[pos + w] += (dg * 5) >> 4;
                        errB[pos + w] += (db * 5) >> 4;
                        if (x + 1 < w) {
                            errR[pos + w + 1] += dr >> 4;
                            errG[pos + w + 1] += dg >> 4;
                            errB[pos + w + 1] += db >> 4;
                        }
                    }
                }
            }
            return out;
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
            json.put("lang", context.getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE).getString("app_lang", "en"));
            json.put("client", detectedWatchClient);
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

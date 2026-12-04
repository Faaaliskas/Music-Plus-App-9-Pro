package com.falisk.musicplus;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;

/**
 * Manager for Xiaomi / Redmi earbuds modes (via LSPosed bridge in Xiaomi Earbuds)
 */
public class XiaomiHeadphonesManager {
    private static final String TAG = "XiaomiHeadphones";
    private static final String PREFS = "musicplus_prefs";
    private static final String KEY_HEADPHONES_ENABLED = "headphones_enabled";

    public static final int MODE_OFF = 0;
    public static final int MODE_ANC = 1;
    public static final int MODE_TRANSPARENCY = 2;

    private static final UUID XIAOMI_SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private static volatile int currentAncMode = MODE_OFF;
    private static volatile int leftBattery = -1;
    private static volatile int rightBattery = -1;
    private static volatile int caseBattery = -1;
    private static volatile boolean leftCharging = false;
    private static volatile boolean rightCharging = false;
    private static volatile boolean caseCharging = false;

    public XiaomiHeadphonesManager(Context context) {
        this.context = context.getApplicationContext();
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public static volatile boolean xposedHookLoaded = false;
    public static volatile boolean xposedBridgeVerified = false;
    public static volatile String xposedBridgeStatus = "";

    public static boolean isXposedModuleActive() {
        return xposedHookLoaded || xposedBridgeVerified;
    }

    public static boolean hasBatteryData() {
        return leftBattery >= 0 || rightBattery >= 0;
    }

    public static void pingXposedBridge(final Context ctx) {
        AppLog.d(TAG, "pingXposedBridge: isXposedModuleActive=" + isXposedModuleActive()
                + ", hookLoaded=" + xposedHookLoaded + ", bridgeVerified=" + xposedBridgeVerified);
        try {
            String[] targets = new String[] { "com.mi.earphone", "com.mi.earbuds", "com.xiaomi.bluetooth" };
            for (String pkg : targets) {
                Intent i = new Intent("com.falisk.musicplus.ACTION_XPOSED_PING");
                i.setPackage(pkg);
                ctx.sendBroadcast(i);
            }
        } catch (Exception e) {
            AppLog.d(TAG, "pingXposedBridge err: " + e.getMessage());
        }
        sendTcpToHook("{\"action\":\"PING\"}");
    }

    public static void sendTcpToHook(final String jsonBody) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    java.net.Socket s = new java.net.Socket();
                    s.connect(new java.net.InetSocketAddress("127.0.0.1", 18766), 200);
                    s.setSoTimeout(250);
                    OutputStream os = s.getOutputStream();
                    os.write((jsonBody + "\n").getBytes("UTF-8"));
                    os.flush();
                    s.close();
                } catch (Exception e) {
                    AppLog.d(TAG, "TCP->18766 failed: " + e.getMessage());
                }
            }
        }).start();
    }

    public static void handleXposedHttpEvent(Context ctx, String body) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(body);
            String ev = obj.optString("event", "");
            xposedBridgeVerified = true;
            String st = obj.optString("status", "");
            if (!st.isEmpty()) xposedBridgeStatus = st;
            AppLog.d(TAG, "HTTP /xposed event=" + ev + " body=" + body);

            if ("anc".equals(ev)) {
                int mode = obj.optInt("anc", -1);
                if (mode >= 0 && mode <= 2) currentAncMode = mode;
            } else if ("battery".equals(ev)) {
                int l = obj.optInt("left", -1);
                int r = obj.optInt("right", -1);
                int c = obj.optInt("case", -1);
                boolean lc = obj.optBoolean("leftCharging", false);
                boolean rc = obj.optBoolean("rightCharging", false);
                boolean cc = obj.optBoolean("caseCharging", false);
                updateBatteryLevels(l, r, c, lc, rc, cc);
            }
            MiFitnessBridge.refreshLiveState(ctx, null);
            Intent ui = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
            ui.setPackage(ctx.getPackageName());
            ctx.sendBroadcast(ui);
        } catch (Exception e) {
            AppLog.d(TAG, "handleXposedHttpEvent err: " + e.getMessage());
        }
    }

    public static boolean isHeadphonesEnabled(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_HEADPHONES_ENABLED, false);
    }

    public static void setHeadphonesEnabled(Context ctx, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_HEADPHONES_ENABLED, enabled).apply();
    }


    public static void updateBatteryLevels(int left, int right, int caseBat) {
        updateBatteryLevels(left, right, caseBat, leftCharging, rightCharging, caseCharging);
    }

    public static void updateBatteryLevels(int left, int right, int caseBat,
                                           boolean lCh, boolean rCh, boolean cCh) {
        leftBattery = (left >= 0 && left <= 100) ? left : -1;
        rightBattery = (right >= 0 && right <= 100) ? right : -1;
        caseBattery = (caseBat >= 0 && caseBat <= 100) ? caseBat : -1;
        leftCharging = (leftBattery >= 0) && lCh;
        rightCharging = (rightBattery >= 0) && rCh;
        caseCharging = (caseBattery >= 0) && cCh;
    }

    public static void resetWhenDisconnected() {
        leftBattery = -1;
        rightBattery = -1;
        caseBattery = -1;
        leftCharging = false;
        rightCharging = false;
        caseCharging = false;
    }

    public boolean isLeftCharging() { return leftCharging; }
    public boolean isRightCharging() { return rightCharging; }
    public boolean isCaseCharging() { return caseCharging; }

    public int getLeftBattery() {
        refreshMetadataBattery();
        return leftBattery;
    }

    public int getRightBattery() {
        refreshMetadataBattery();
        return rightBattery;
    }

    public int getCaseBattery() {
        refreshMetadataBattery();
        return caseBattery;
    }

    private void refreshMetadataBattery() {
        BluetoothDevice dev = getConnectedXiaomiHeadphone();
        if (dev == null) return;
        try {
            Method getMeta = dev.getClass().getMethod("getMetadata", int.class);
            int l = parseMetaBattery((byte[]) getMeta.invoke(dev, 10));
            int r = parseMetaBattery((byte[]) getMeta.invoke(dev, 11));
            int c = parseMetaBattery((byte[]) getMeta.invoke(dev, 12));
            if (l >= 0) leftBattery = l;
            if (r >= 0) rightBattery = r;
            if (c >= 0) caseBattery = c;
        } catch (Exception ignored) {}
    }

    private int parseMetaBattery(byte[] data) {
        if (data == null || data.length == 0) return -1;
        try {
            int val = Integer.parseInt(new String(data).trim());
            return (val >= 0 && val <= 100) ? val : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    public int getCurrentAncMode() {
        return currentAncMode;
    }

    public BluetoothDevice getConnectedXiaomiHeadphone() {
        if (!isHeadphonesEnabled(context)) {
            return null;
        }
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            return null;
        }

        boolean anyAudioConnected =
                bluetoothAdapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED ||
                bluetoothAdapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED;
        if (!anyAudioConnected) {
            return null;
        }

        try {
            Set<BluetoothDevice> bonded = bluetoothAdapter.getBondedDevices();
            if (bonded == null) return null;

            for (BluetoothDevice device : bonded) {
                String name = device.getName();
                if (name == null) continue;
                BluetoothClass btClass = device.getBluetoothClass();
                if (btClass == null || btClass.getMajorDeviceClass() != BluetoothClass.Device.Major.AUDIO_VIDEO) {
                    continue;
                }
                if (isXiaomiHeadphoneName(name) && isDeviceConnected(device)) {
                    return device;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking connected Xiaomi headphone", e);
        }
        return null;
    }

    private boolean isXiaomiHeadphoneName(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("band") || lower.contains("watch") || lower.contains("amazfit")) {
            return false;
        }
        return lower.contains("xiaomi") ||
               lower.contains("redmi") ||
               lower.contains("mi buds") ||
               lower.contains("redmi buds") ||
               lower.contains("buds") ||
               lower.contains("airdots") ||
               lower.contains("mi true wireless");
    }

    private boolean isDeviceConnected(BluetoothDevice device) {
        try {
            Method m = device.getClass().getMethod("isConnected");
            Object res = m.invoke(device);
            if (res instanceof Boolean) {
                return (Boolean) res;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public void setAncMode(final int mode) {
        if (!isHeadphonesEnabled(context)) return;

        currentAncMode = mode;
        Log.d(TAG, "Sending ANC mode " + mode + " via LSPosed bridge + system intents");

        // 1. Send command to LSPosed hook inside Xiaomi Earbuds (com.mi.earphone / com.mi.earbuds) and com.xiaomi.bluetooth
        try {
            String[] targets = new String[] { "com.mi.earphone", "com.mi.earbuds", "com.xiaomi.bluetooth" };
            for (String pkg : targets) {
                Intent xposedIntent = new Intent("com.falisk.musicplus.ACTION_XPOSED_SET_ANC");
                xposedIntent.setPackage(pkg);
                xposedIntent.putExtra("anc_mode", mode);
                context.sendBroadcast(xposedIntent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending LSPosed ANC intent", e);
        }
        sendTcpToHook("{\"action\":\"SET_ANC\",\"mode\":" + mode + "}");

        // 2. Fallback: direct RFCOMM connection if available
        final BluetoothDevice device = getConnectedXiaomiHeadphone();
        if (device != null) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    sendDirectRfcommCommand(device, mode);
                }
            }).start();
        }
    }

    private void sendDirectRfcommCommand(BluetoothDevice device, int mode) {
        try {
            BluetoothSocket socket = device.createRfcommSocketToServiceRecord(XIAOMI_SPP_UUID);
            socket.connect();
            OutputStream os = socket.getOutputStream();

            byte payloadByte = (mode == MODE_ANC) ? (byte)0x01 : (mode == MODE_TRANSPARENCY ? (byte)0x02 : (byte)0x00);
            byte[] packet2 = new byte[] {
                (byte)0xFE, (byte)0xDC, (byte)0xBA, (byte)0xC0,
                0x06, 0x00, 0x03, 0x01, payloadByte, 0x00, (byte)0xEF
            };
            os.write(packet2);
            os.flush();
            socket.close();
        } catch (Exception ignored) {}
    }

    /**
     * Receive intercepted ANC mode from the Xiaomi Earbuds LSPosed hook
     */
    public static class XposedAncReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            AppLog.d(TAG, "XposedAncReceiver: " + action);
            if ("com.falisk.musicplus.ACTION_XPOSED_PONG".equals(action)) {
                xposedBridgeVerified = true;
                String st = intent.getStringExtra("status");
                if (st != null) xposedBridgeStatus = st;
                AppLog.d(TAG, "PONG status=" + st);
                Intent ui = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
                ui.setPackage(context.getPackageName());
                context.sendBroadcast(ui);
            } else if ("com.falisk.musicplus.ACTION_XPOSED_ANC_CHANGED".equals(action)) {
                xposedBridgeVerified = true;
                int mode = intent.getIntExtra("anc_mode", -1);
                AppLog.d(TAG, "ANC_CHANGED mode=" + mode);
                if (mode >= 0 && mode <= 2) {
                    currentAncMode = mode;
                    MiFitnessBridge.refreshLiveState(context, null);
                    Intent ui = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
                    ui.setPackage(context.getPackageName());
                    context.sendBroadcast(ui);
                }
            } else if ("com.falisk.musicplus.ACTION_XPOSED_BATTERY_CHANGED".equals(action)) {
                xposedBridgeVerified = true;
                int l = intent.getIntExtra("left", -1);
                int r = intent.getIntExtra("right", -1);
                int c = intent.getIntExtra("case", -1);
                boolean lc = intent.getBooleanExtra("leftCharging", false);
                boolean rc = intent.getBooleanExtra("rightCharging", false);
                boolean cc = intent.getBooleanExtra("caseCharging", false);
                AppLog.d(TAG, "BATTERY_CHANGED l=" + l + " r=" + r + " c=" + c);
                updateBatteryLevels(l, r, c, lc, rc, cc);
                MiFitnessBridge.refreshLiveState(context, null);
                Intent ui = new Intent(MediaListenerService.ACTION_STATE_UPDATED);
                ui.setPackage(context.getPackageName());
                context.sendBroadcast(ui);
            }
        }
    }
}

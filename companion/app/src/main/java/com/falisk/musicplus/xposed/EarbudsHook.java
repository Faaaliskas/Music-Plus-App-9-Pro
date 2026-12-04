package com.falisk.musicplus.xposed;

import android.app.Activity;
import android.app.Application;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.List;
import org.json.JSONObject;

public class EarbudsHook implements IXposedHookLoadPackage {

    public static final String ACTION_SET_ANC = "com.falisk.musicplus.ACTION_XPOSED_SET_ANC";
    public static final String ACTION_ANC_CHANGED = "com.falisk.musicplus.ACTION_XPOSED_ANC_CHANGED";
    public static final String ACTION_BATTERY_CHANGED = "com.falisk.musicplus.ACTION_XPOSED_BATTERY_CHANGED";
    public static final String ACTION_PING = "com.falisk.musicplus.ACTION_XPOSED_PING";
    public static final String ACTION_PONG = "com.falisk.musicplus.ACTION_XPOSED_PONG";

    private static volatile BluetoothGatt lastGatt = null;
    private static volatile BluetoothGattCharacteristic lastAncCharacteristic = null;
    private static volatile Context appContext = null;
    private static volatile ClassLoader miEarphoneClassLoader = null;
    private static volatile boolean miEarphoneHooked = false;
    private static volatile int lastAppliedAncMode = -1;
    private static volatile long lastAppliedAncTimeMs = 0L;
    private static volatile boolean tcpServerStarted = false;

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // 1. Self-check of module activity inside Music+ Companion
        if ("com.falisk.musicplus".equals(lpparam.packageName)) {
            try {
                Class<?> mgrCls = XposedHelpers.findClassIfExists(
                    "com.falisk.musicplus.XiaomiHeadphonesManager", lpparam.classLoader);
                if (mgrCls != null) {
                    try {
                        mgrCls.getField("xposedHookLoaded").setBoolean(null, true);
                    } catch (Throwable ignored) {}
                    XposedHelpers.findAndHookMethod(
                        mgrCls,
                        "isXposedModuleActive",
                        new XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                param.setResult(Boolean.TRUE);
                            }
                        }
                    );
                }
            } catch (Throwable t) {
                XposedBridge.log(t);
            }
            return;
        }

        boolean isMiEarphone = "com.mi.earphone".equals(lpparam.packageName);
        boolean isLegacy = "com.mi.earbuds".equals(lpparam.packageName) ||
                           "com.xiaomi.bluetooth".equals(lpparam.packageName);
        if (!isMiEarphone && !isLegacy) {
            return;
        }
        if (isMiEarphone && lpparam.processName != null && !lpparam.packageName.equals(lpparam.processName)) {
            return;
        }

        XposedBridge.log("Music+ EarbudsHook loaded in: " + lpparam.packageName);
        if (isMiEarphone) {
            miEarphoneClassLoader = lpparam.classLoader;
            hookMiEarphone(lpparam.classLoader);
            miEarphoneHooked = true;
            startHookTcpServer();
        }

        XposedHelpers.findAndHookMethod(Application.class, "onCreate", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Application app = (Application) param.thisObject;
                if (app != null) initHostApp(app.getApplicationContext(), isMiEarphone, lpparam.classLoader);
            }
        });

        XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Activity act = (Activity) param.thisObject;
                if (act != null) initHostApp(act.getApplicationContext(), isMiEarphone, lpparam.classLoader);
            }
        });

        if (isMiEarphone) {
            return;
        }

        // Fallback for older packages com.mi.earbuds / com.xiaomi.bluetooth
        XposedBridge.hookAllMethods(BluetoothGatt.class, "writeCharacteristic", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                try {
                    BluetoothGatt gatt = (BluetoothGatt) param.thisObject;
                    if (param.args != null && param.args.length > 0 && param.args[0] instanceof BluetoothGattCharacteristic) {
                        BluetoothGattCharacteristic ch = (BluetoothGattCharacteristic) param.args[0];
                        byte[] val = ch.getValue();
                        if (val != null && val.length >= 4) {
                            lastGatt = gatt;
                            lastAncCharacteristic = ch;
                            detectAndBroadcastAncChange(val);
                        }
                    }
                } catch (Throwable t) {
                    XposedBridge.log(t);
                }
            }
        });
    }

    private void hookMiEarphone(final ClassLoader cl) {
        // 1. Intercept battery levels (Left / Right / Case) via HandleTargetInfoHelper.notifyElectricInfo(DeviceElectricInfo)
        try {
            Class<?> helperClass = XposedHelpers.findClassIfExists(
                "com.mi.earphone.bluetoothsdk.setting.helper.HandleTargetInfoHelper", cl);
            if (helperClass != null) {
                XposedBridge.hookAllMethods(helperClass, "notifyElectricInfo", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args == null || param.args.length == 0 || param.args[0] == null) return;
                            Object info = param.args[0];
                            Object listObj = XposedHelpers.callMethod(info, "getInfoList");
                            if (!(listObj instanceof List<?>)) return;

                            int left = -1;
                            int right = -1;
                            int box = -1;
                            boolean leftCh = false;
                            boolean rightCh = false;
                            boolean boxCh = false;
                            for (Object item : (List<?>) listObj) {
                                if (item == null) continue;
                                int index = ((Integer) XposedHelpers.callMethod(item, "getIndex")).intValue();
                                int voltage = ((Integer) XposedHelpers.callMethod(item, "getVoltage")).intValue();
                                boolean ch = false;
                                try {
                                    ch = ((Boolean) XposedHelpers.callMethod(item, "isCharge")).booleanValue();
                                } catch (Throwable ignored) {}
                                if (index == 0) { left = voltage; leftCh = ch; }
                                else if (index == 1) { right = voltage; rightCh = ch; }
                                else if (index == 2) { box = voltage; boxCh = ch; }
                            }
                            broadcastBattery(left, right, box, leftCh, rightCh, boxCh);
                        } catch (Throwable t) {
                            XposedBridge.log(t);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log(t);
        }

        // 2. Intercept incoming ANC state from DeviceConfigNoiseLevel.valueToParams(byte[])
        try {
            Class<?> noiseConfigClass = XposedHelpers.findClassIfExists(
                "com.mi.earphone.bluetoothsdk.setting.function.DeviceConfigNoiseLevel", cl);
            if (noiseConfigClass != null) {
                XposedBridge.hookAllMethods(noiseConfigClass, "valueToParams", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            byte state = ((Byte) XposedHelpers.callMethod(param.thisObject, "getAncState")).byteValue();
                            if (state >= 0 && state <= 2) {
                                broadcastAncMode(state);
                            }
                        } catch (Throwable t) {
                            XposedBridge.log(t);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log(t);
        }

        // 3. Intercept outgoing ANC switch from Xiaomi Earbuds UI (FunctionConfigImpl.updateNoise)
        try {
            Class<?> funcImplClass = XposedHelpers.findClassIfExists(
                "com.mi.earphone.bluetoothsdk.setting.function.FunctionConfigImpl", cl);
            if (funcImplClass != null) {
                XposedBridge.hookAllMethods(funcImplClass, "updateNoise", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length >= 2 && param.args[1] instanceof Byte) {
                                byte state = ((Byte) param.args[1]).byteValue();
                                if (state >= 0 && state <= 2) {
                                    broadcastAncMode(state);
                                }
                            }
                        } catch (Throwable t) {
                            XposedBridge.log(t);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private void registerAncCommandReceiver(Context ctx) {
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    String act = intent.getAction();
                    if (ACTION_SET_ANC.equals(act)) {
                        int mode = intent.getIntExtra("anc_mode", 0);
                        applyAncModeViaHook(mode);
                    } else if (ACTION_PING.equals(act)) {
                        sendPong();
                    }
                }
            };
            IntentFilter filter = new IntentFilter(ACTION_SET_ANC);
            filter.addAction(ACTION_PING);
            if (Build.VERSION.SDK_INT >= 33) {
                Method m = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                m.invoke(ctx, receiver, filter, 2);
            } else {
                ctx.registerReceiver(receiver, filter);
            }
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private synchronized void initHostApp(Context ctx, boolean isMiEarphone, ClassLoader fallbackCl) {
        if (ctx == null) return;
        if (appContext == null) {
            appContext = ctx;
            registerAncCommandReceiver(appContext);
            startHookTcpServer();
        }
        if (isMiEarphone) {
            ClassLoader splitCl = ctx.getClassLoader();
            if (splitCl != null && splitCl != miEarphoneClassLoader) {
                miEarphoneClassLoader = splitCl;
                hookMiEarphone(splitCl);
            }
        }
        sendPong();
    }

    private void startHookTcpServer() {
        if (tcpServerStarted) return;
        tcpServerStarted = true;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ServerSocket ss = new ServerSocket(18766, 8, InetAddress.getByName("127.0.0.1"));
                    ss.setReuseAddress(true);
                    while (true) {
                        try {
                            Socket client = ss.accept();
                            client.setSoTimeout(1500);
                            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream(), "UTF-8"));
                            String line = br.readLine();
                            client.close();
                            if (line != null && !line.isEmpty()) {
                                final JSONObject obj = new JSONObject(line);
                                final String act = obj.optString("action", "");
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if ("PING".equals(act)) {
                                            sendPong();
                                        } else if ("SET_ANC".equals(act)) {
                                            applyAncModeViaHook(obj.optInt("mode", 0));
                                        }
                                    }
                                });
                            }
                        } catch (Throwable ignored) {}
                    }
                } catch (Throwable t) {
                    XposedBridge.log(t);
                    tcpServerStarted = false;
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void postHttpToCompanion(final String jsonStr) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL("http://127.0.0.1:18765/xposed");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(1000);
                    conn.setReadTimeout(1000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json");
                    byte[] bytes = jsonStr.getBytes("UTF-8");
                    conn.setFixedLengthStreamingMode(bytes.length);
                    OutputStream os = conn.getOutputStream();
                    os.write(bytes);
                    os.flush();
                    conn.getResponseCode();
                    conn.disconnect();
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    private void sendPong() {
        String status = requestMiEarphoneRefresh();
        try {
            JSONObject obj = new JSONObject();
            obj.put("event", "pong");
            obj.put("status", status);
            postHttpToCompanion(obj.toString());
        } catch (Throwable ignored) {}
        if (appContext == null) return;
        try {
            Intent i = new Intent(ACTION_PONG);
            i.setPackage("com.falisk.musicplus");
            i.putExtra("status", status);
            appContext.sendBroadcast(i);
        } catch (Throwable ignored) {}
    }

    private Object[] getActiveMiEarphoneObjects(ClassLoader cl) {
        try {
            Class<?> dmClass = XposedHelpers.findClassIfExists("com.mi.earphone.device.manager.export.DeviceManager", cl);
            Class<?> dmExtClass = XposedHelpers.findClassIfExists("com.mi.earphone.device.manager.export.DeviceManagerExtKt", cl);
            Class<?> dsClass = XposedHelpers.findClassIfExists("com.mi.earphone.bluetoothsdk.di.IDeviceSetting", cl);
            Class<?> btModClass = XposedHelpers.findClassIfExists("com.mi.earphone.bluetoothsdk.di.BluetoothModuleKt", cl);
            if (dmClass == null || dmExtClass == null || dsClass == null || btModClass == null) return null;

            Object dmCompanion = dmClass.getField("Companion").get(null);
            Object dm = dmExtClass.getMethod("getInstance", dmCompanion.getClass()).invoke(null, dmCompanion);
            Object deviceModel = XposedHelpers.callMethod(dm, "getCurrentActiveDeviceModel");
            if (deviceModel == null) {
                Object listObj = XposedHelpers.callMethod(dm, "getDeviceModelList");
                if (listObj instanceof List<?>) {
                    for (Object m : (List<?>) listObj) {
                        if (m != null) {
                            deviceModel = m;
                            break;
                        }
                    }
                }
            }
            if (deviceModel == null) return null;
            Object deviceInfo = XposedHelpers.callMethod(deviceModel, "getDeviceInfo");
            if (deviceInfo == null) return null;
            Object dsCompanion = dsClass.getField("Companion").get(null);
            Object ds = btModClass.getMethod("getInstance", dsCompanion.getClass()).invoke(null, dsCompanion);
            if (ds == null) return null;
            return new Object[] { deviceInfo, ds };
        } catch (Throwable t) {
            XposedBridge.log(t);
            return null;
        }
    }

    private String requestMiEarphoneRefresh() {
        if (miEarphoneClassLoader == null) return "no_cl";
        try {
            Object[] objs = getActiveMiEarphoneObjects(miEarphoneClassLoader);
            if (objs == null) return "no_device";
            Object deviceInfo = objs[0];
            Object ds = objs[1];
            try { XposedHelpers.callMethod(ds, "getElectricInfo", deviceInfo, 0); } catch (Throwable ignored) {}
            try { XposedHelpers.callMethod(ds, "getDeviceConfigMore", deviceInfo, 0); } catch (Throwable ignored) {}
            return "ok";
        } catch (Throwable t) {
            XposedBridge.log(t);
            return "err:" + t.getClass().getSimpleName();
        }
    }

    private void broadcastAncMode(int mode) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("event", "anc");
            obj.put("anc", mode);
            postHttpToCompanion(obj.toString());
        } catch (Throwable ignored) {}
        if (appContext == null) return;
        try {
            Intent i = new Intent(ACTION_ANC_CHANGED);
            i.setPackage("com.falisk.musicplus");
            i.putExtra("anc_mode", mode);
            appContext.sendBroadcast(i);
        } catch (Throwable ignored) {}
    }

    private void broadcastBattery(int left, int right, int box, boolean leftCh, boolean rightCh, boolean boxCh) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("event", "battery");
            obj.put("left", left);
            obj.put("right", right);
            obj.put("case", box);
            obj.put("leftCharging", leftCh);
            obj.put("rightCharging", rightCh);
            obj.put("caseCharging", boxCh);
            postHttpToCompanion(obj.toString());
        } catch (Throwable ignored) {}
        if (appContext == null) return;
        try {
            Intent i = new Intent(ACTION_BATTERY_CHANGED);
            i.setPackage("com.falisk.musicplus");
            i.putExtra("left", left);
            i.putExtra("right", right);
            i.putExtra("case", box);
            i.putExtra("leftCharging", leftCh);
            i.putExtra("rightCharging", rightCh);
            i.putExtra("caseCharging", boxCh);
            appContext.sendBroadcast(i);
        } catch (Throwable ignored) {}
    }

    private void detectAndBroadcastAncChange(byte[] val) {
        try {
            int detected = -1;
            if (val.length >= 9 && (val[0] & 0xFF) == 0xFE && (val[1] & 0xFF) == 0xDC) {
                int m = val[8] & 0xFF;
                if (m == 0 || m == 1 || m == 2) detected = m;
            } else if (val.length >= 4 && (val[0] & 0xFF) == 0xAA && (val[1] & 0xFF) == 0x20) {
                int m = val[3] & 0xFF;
                if (m == 0 || m == 1 || m == 2) detected = m;
            }
            if (detected >= 0) {
                broadcastAncMode(detected);
            }
        } catch (Throwable ignored) {}
    }

    private void applyAncModeViaHook(int mode) {
        long now = android.os.SystemClock.uptimeMillis();
        if (mode == lastAppliedAncMode && (now - lastAppliedAncTimeMs) < 300L) {
            return;
        }
        lastAppliedAncMode = mode;
        lastAppliedAncTimeMs = now;

        if (miEarphoneClassLoader != null) {
            try {
                ClassLoader cl = miEarphoneClassLoader;
                Class<?> cbClass = XposedHelpers.findClassIfExists("com.mi.earphone.bluetoothsdk.setting.ICmdSendResult", cl);
                Object[] objs = getActiveMiEarphoneObjects(cl);
                if (objs != null && cbClass != null) {
                    Object deviceInfo = objs[0];
                    Object ds = objs[1];
                    Object funcConfig = XposedHelpers.callMethod(ds, "getFunctionConfig", deviceInfo, 0);
                    Object cbProxy = Proxy.newProxyInstance(
                        cl,
                        new Class<?>[] { cbClass },
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                return null;
                            }
                        }
                    );
                    byte stateByte = (mode == 1) ? (byte) 1 : (mode == 2 ? (byte) 2 : (byte) 0);
                    XposedHelpers.callMethod(funcConfig, "updateNoise", deviceInfo, stateByte, cbProxy);
                    broadcastAncMode(mode);
                    return;
                }
            } catch (Throwable t) {
                XposedBridge.log(t);
            }
        }

        try {
            if (lastGatt != null && lastAncCharacteristic != null) {
                byte mmaMode = (mode == 1) ? (byte) 0x01 : (mode == 2 ? (byte) 0x02 : (byte) 0x00);
                byte[] packet = new byte[] {
                    (byte) 0xFE, (byte) 0xDC, (byte) 0xBA, (byte) 0xC0,
                    0x06, 0x00, 0x03, 0x01, mmaMode, 0x00, (byte) 0xEF
                };
                lastAncCharacteristic.setValue(packet);
                lastGatt.writeCharacteristic(lastAncCharacteristic);
            }
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }
}

package com.falisk.musicplus;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

public class KeepAliveService extends Service {
    private static final String CHANNEL_ID = "musicplus_bridge";
    private static final int NOTIF_ID = 18765;
    private static volatile boolean running = false;

    public static boolean isBridgeEnabled(Context ctx) {
        return ctx.getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE)
                .getBoolean("bridge_enabled", true);
    }

    public static void setBridgeEnabled(Context ctx, boolean enabled) {
        ctx.getSharedPreferences("musicplus_prefs", Context.MODE_PRIVATE)
                .edit().putBoolean("bridge_enabled", enabled).apply();
    }

    public static boolean isRunning() {
        return running;
    }

    public static void ensureStarted(Context ctx) {
        if (!isBridgeEnabled(ctx)) return;
        try {
            Intent i = new Intent(ctx, KeepAliveService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                ctx.startForegroundService(i);
            } else {
                ctx.startService(i);
            }
        } catch (Exception ignored) {}
    }

    public static void stop(Context ctx) {
        try {
            ctx.stopService(new Intent(ctx, KeepAliveService.class));
        } catch (Exception ignored) {}
        LocalWatchServer.stop();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isBridgeEnabled(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        running = true;
        LocalWatchServer.start(this);
        if (XiaomiHeadphonesManager.isHeadphonesEnabled(this)) {
            XiaomiHeadphonesManager.pingXposedBridge(this);
        }
        startForegroundSafe();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        super.onDestroy();
    }

    private void startForegroundSafe() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26 && nm != null) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID, "Music+ Watch Bridge", NotificationManager.IMPORTANCE_MIN);
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
            Intent openIntent = new Intent(this, MainActivity.class);
            int piFlags = Build.VERSION.SDK_INT >= 23
                    ? (PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)
                    : PendingIntent.FLAG_UPDATE_CURRENT;
            PendingIntent pi = PendingIntent.getActivity(this, 0, openIntent, piFlags);

            Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
                    ? new Notification.Builder(this, CHANNEL_ID)
                    : new Notification.Builder(this);
            Notification notif = nb
                    .setContentTitle("Music+ Companion")
                    .setContentText("Связь с часами активна")
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentIntent(pi)
                    .setOngoing(true)
                    .build();

            startForeground(NOTIF_ID, notif);
        } catch (Exception ignored) {}
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

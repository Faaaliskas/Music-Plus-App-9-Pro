package com.falisk.musicplus;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local HTTP bridge (127.0.0.1:18765) for instant watch communication via @system.fetch (Mi Fitness proxy)
 */
public class LocalWatchServer {
    private static final String TAG = "LocalWatchServer";
    public static final int PORT = 18765;

    private static ServerSocket serverSocket = null;
    private static Thread serverThread = null;
    private static ExecutorService clientPool = null;
    private static volatile boolean running = false;
    private static volatile long lastXposedPingMs = 0L;

    public static boolean isRunning() {
        return running && serverSocket != null && !serverSocket.isClosed();
    }

    public static synchronized void start(final Context context) {
        if (context != null && !KeepAliveService.isBridgeEnabled(context)) return;
        if (running && serverSocket != null && !serverSocket.isClosed()) return;
        running = true;
        if (clientPool == null || clientPool.isShutdown()) {
            clientPool = Executors.newCachedThreadPool();
        }
        final Context appCtx = context.getApplicationContext();

        serverThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    serverSocket = new ServerSocket(PORT, 32, InetAddress.getByName("127.0.0.1"));
                    serverSocket.setReuseAddress(true);
                    Log.d(TAG, "LocalWatchServer listening on 127.0.0.1:" + PORT);
                    AppLog.d(TAG, "Listening on 127.0.0.1:" + PORT);
                    while (running) {
                        try {
                            final Socket client = serverSocket.accept();
                            clientPool.execute(new Runnable() {
                                @Override
                                public void run() {
                                    handleClient(appCtx, client);
                                }
                            });
                        } catch (Exception e) {
                            if (running) Log.w(TAG, "Accept error: " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Server start error: " + e.getMessage());
                } finally {
                    running = false;
                }
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    public static synchronized void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
                serverSocket = null;
            }
        } catch (Exception ignored) {}
    }

    private static void handleClient(Context ctx, Socket client) {
        try {
            client.setSoTimeout(3000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
            String requestLine = reader.readLine();
            if (requestLine == null) {
                client.close();
                return;
            }

            int contentLength = 0;
            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) {
                String lower = line.toLowerCase();
                if (lower.startsWith("content-length:")) {
                    try {
                        contentLength = Integer.parseInt(line.substring(15).trim());
                    } catch (Exception ignored) {}
                }
            }

            String body = "";
            if (contentLength > 0 && contentLength < 65536) {
                char[] buf = new char[contentLength];
                int readTotal = 0;
                while (readTotal < contentLength) {
                    int r = reader.read(buf, readTotal, contentLength - readTotal);
                    if (r == -1) break;
                    readTotal += r;
                }
                body = new String(buf, 0, readTotal);
            }

            if (requestLine.contains("client=native")) {
                MiFitnessBridge.detectedWatchClient = "native";
                MiFitnessBridge.lastWatchPollMs = System.currentTimeMillis();
            } else if (requestLine.contains("GET /state")) {
                MiFitnessBridge.detectedWatchClient = "velajs";
                MiFitnessBridge.lastWatchPollMs = System.currentTimeMillis();
            }

            if (requestLine.contains("POST /cmd") && !body.isEmpty()) {
                MiFitnessBridge.handleWatchCommand(ctx, body);
            } else if (requestLine.contains("GET /cmd?")) {
                try {
                    int qIdx = requestLine.indexOf('?');
                    int spIdx = requestLine.indexOf(' ', qIdx);
                    String qs = (spIdx > qIdx) ? requestLine.substring(qIdx + 1, spIdx) : requestLine.substring(qIdx + 1);
                    org.json.JSONObject cmdJson = new org.json.JSONObject();
                    for (String pair : qs.split("&")) {
                        int eq = pair.indexOf('=');
                        if (eq > 0) {
                            String k = java.net.URLDecoder.decode(pair.substring(0, eq), "UTF-8");
                            String v = java.net.URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                            if ("mode".equals(k) || "percent".equals(k) || "posMs".equals(k)) {
                                try { cmdJson.put(k, Long.parseLong(v)); } catch (Exception ex) { cmdJson.put(k, v); }
                            } else {
                                cmdJson.put(k, v);
                            }
                        }
                    }
                    if (cmdJson.has("action")) {
                        MiFitnessBridge.handleWatchCommand(ctx, cmdJson.toString());
                    }
                } catch (Exception ignored) {}
            } else if (requestLine.contains("POST /xposed") && !body.isEmpty()) {
                XiaomiHeadphonesManager.handleXposedHttpEvent(ctx, body);
            }

            OutputStream os = client.getOutputStream();
            if (requestLine.contains("GET /cover.lvimg")) {
                byte[] imgBytes = MiFitnessBridge.latestCoverLvimgBytes;
                if (imgBytes != null && imgBytes.length > 0) {
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Type: application/octet-stream\r\n"
                            + "Content-Length: " + imgBytes.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    os.write(headers.getBytes(StandardCharsets.UTF_8));
                    os.write(imgBytes);
                } else {
                    String headers = "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n";
                    os.write(headers.getBytes(StandardCharsets.UTF_8));
                }
            } else if (requestLine.contains("GET /cover.jpg")) {
                boolean wantHq = requestLine.contains("hq=1") || requestLine.contains("client=native")
                        || "native".equals(MiFitnessBridge.detectedWatchClient);
                byte[] imgBytes = (wantHq && MiFitnessBridge.latestCoverHqJpegBytes != null)
                        ? MiFitnessBridge.latestCoverHqJpegBytes
                        : MiFitnessBridge.latestCoverJpegBytes;
                if (imgBytes != null && imgBytes.length > 0) {
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Type: image/jpeg\r\n"
                            + "Content-Length: " + imgBytes.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    os.write(headers.getBytes(StandardCharsets.UTF_8));
                    os.write(imgBytes);
                } else {
                    String headers = "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n";
                    os.write(headers.getBytes(StandardCharsets.UTF_8));
                }
            } else {
                if (MiFitnessBridge.activeMediaListener == null) {
                    MediaListenerService.scanSessionsDirectly(ctx);
                }
                if (XiaomiHeadphonesManager.isHeadphonesEnabled(ctx)) {
                    long now = System.currentTimeMillis();
                    boolean missingBattery = !XiaomiHeadphonesManager.hasBatteryData();
                    long intervalMs = (missingBattery || !XiaomiHeadphonesManager.xposedBridgeVerified) ? 5000L : 30000L;
                    if (now - lastXposedPingMs >= intervalMs) {
                        lastXposedPingMs = now;
                        XiaomiHeadphonesManager.pingXposedBridge(ctx);
                    }
                }
                MiFitnessBridge.refreshLiveState(ctx, null);
                String respJson = MiFitnessBridge.latestStateJson;
                byte[] respBytes = respJson.getBytes(StandardCharsets.UTF_8);
                String headers = "HTTP/1.1 200 OK\r\n"
                        + "Content-Type: application/json; charset=utf-8\r\n"
                        + "Content-Length: " + respBytes.length + "\r\n"
                        + "Connection: close\r\n\r\n";
                os.write(headers.getBytes(StandardCharsets.UTF_8));
                os.write(respBytes);
            }
            os.flush();
            client.close();
        } catch (Exception e) {
            try { client.close(); } catch (Exception ignored) {}
        }
    }
}

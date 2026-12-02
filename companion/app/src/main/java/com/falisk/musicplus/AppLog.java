package com.falisk.musicplus;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppLog {
    private static final int MAX_LINES = 250;
    private static final List<String> lines = new ArrayList<>();
    private static final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    public static synchronized void d(String tag, String msg) {
        String entry = fmt.format(new Date()) + " [" + tag + "] " + msg;
        lines.add(entry);
        if (lines.size() > MAX_LINES) {
            lines.remove(0);
        }
    }

    public static synchronized String dump() {
        StringBuilder sb = new StringBuilder();
        for (String l : lines) {
            sb.append(l).append('\n');
        }
        return sb.toString();
    }
}

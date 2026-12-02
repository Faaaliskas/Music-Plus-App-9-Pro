package com.falisk.musicplus;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

public class VolumeController {
    private final Context appContext;
    private final AudioManager audioManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public VolumeController(Context context) {
        this.appContext = context.getApplicationContext();
        this.audioManager = (AudioManager) this.appContext.getSystemService(Context.AUDIO_SERVICE);
    }

    public int getMediaVolumePercent() {
        if (audioManager == null) return 50;
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        if (max <= 0) return 0;
        int current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        return Math.round((current * 100f) / max);
    }

    public void setMediaVolumePercent(final int percent) {
        if (audioManager == null) return;
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int clamped = Math.max(0, Math.min(100, percent));
        int target = Math.round((clamped * max) / 100f);
        int before = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
        } catch (Exception ignored) {}
        if (target != before && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI);
            } catch (Exception ignored) {}
        }
        if (target != before && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            MediaListenerService.staticSetControllerVolume(appContext, target);
        }
    }

    public void volumeUp() {
        if (audioManager == null) return;
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int before = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        try {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0);
        } catch (Exception ignored) {}
        if (before < max && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            try {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            } catch (Exception ignored) {}
        }
        if (before < max && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            MediaListenerService.staticAdjustControllerVolume(appContext, AudioManager.ADJUST_RAISE);
        }
    }

    public void volumeDown() {
        if (audioManager == null) return;
        int before = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        try {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0);
        } catch (Exception ignored) {}
        if (before > 0 && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            try {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
            } catch (Exception ignored) {}
        }
        if (before > 0 && audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == before) {
            MediaListenerService.staticAdjustControllerVolume(appContext, AudioManager.ADJUST_LOWER);
        }
    }

    public boolean isMusicActive() {
        return audioManager != null && audioManager.isMusicActive();
    }
}

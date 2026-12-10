package com.falisk.musicplus;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String PREFS = "musicplus_prefs";
    private static final String KEY_THEME = "app_theme"; // "auto", "light", "dark"
    private static final String KEY_LANG = "app_lang";   // "ru", "en"

    private ScrollView rootScroll;
    private LinearLayout mainLinear;
    private LinearLayout headerRow;
    private LinearLayout cardPermission;
    private LinearLayout cardTrack;
    private LinearLayout cardWatchBridge;
    private LinearLayout cardHeadphones;
    private TextView tvBridgeLabel;
    private TextView tvBridgeTitle;
    private TextView tvBridgeStatus;
    private Material3SwitchView switchBridge;

    private SyncButtonView btnSync;
    private ThreeDotsButtonView btnSettings;
    private TextView tvHeader;
    private TextView tvSubtitle;
    private TextView tvPermLabel;
    private TextView tvPermStatus;
    private TextView tvPermHint;
    private Button btnGrantPerm;
    private Button btnAppInfo;
    private TextView tvBatteryStatus;
    private Button btnBatteryOpt;

    private TextView tvTrackLabel;
    private ImageView ivAlbumCover;
    private TextView tvTrackTitle;
    private TextView tvTrackArtist;
    private SquigglyProgressView squigglyProgress;
    private TextView tvTimeCurrent;
    private TextView tvTimeTotal;
    private TextView tvAutoButtonsTitle;
    private Material3SwitchView switchAutoButtons;
    private LinearLayout layoutManualButtons;
    private TextView tvManualAppPkg;
    private TextView tvNoButtonsFound;
    private Button btnPickLike;
    private Button btnPickDislike;
    private TextView tvAutoStateTitle;
    private Material3SwitchView switchAutoState;
    private LinearLayout layoutStateMode;
    private TextView tvStateAppPkg;
    private Button btnPickStateMode;
    private Button btnConfigStateValues;

    private TextView tvSoundLabel;
    private TextView tvSwitchTitle;
    private Material3SwitchView switchHeadphones;
    private TextView tvXposedWarning;
    private TextView tvHeadphoneStatus;
    private TextView tvAncModeStatus;
    private TextView tvVolumeStatus;
    private MaterialVolumeBarView volumeBarView;

    private VolumeController volumeController;
    private final XiaomiHeadphonesManager.XposedAncReceiver xposedDynamicReceiver = new XiaomiHeadphonesManager.XposedAncReceiver();
    private Bitmap lastDisplayedCover = null;
    private String lastDisplayedTitle = null;
    private String lastDisplayedArtist = null;
    private String lastDisplayedPkg = null;
    private boolean isDarkTheme = true;
    private long lastRebindAttemptMs = 0L;
    private int bgColor = 0xFF141218;
    private int cardColor = 0xFF211F26;
    private int accentColor = 0xFFD0BCFF;
    private int onAccentColor = 0xFF381E72;
    private int tonalColor = 0xFF332D41;
    private int onTonalColor = 0xFFEADDFF;
    private int primaryTextColor = 0xFFE6E0E9;
    private int secondaryTextColor = 0xFFCAC4D0;
    private int dimTextColor = 0x88CAC4D0;
    private int okGreenColor = 0xFFA8DAB5;
    private int warnRedColor = 0xFFFF5252;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private final Runnable progressTicker = new Runnable() {
        @Override
        public void run() {
            if (!TextUtils.equals(lastDisplayedTitle, MediaListenerService.currentTitle)
                    || !TextUtils.equals(lastDisplayedArtist, MediaListenerService.currentArtist)
                    || !TextUtils.equals(lastDisplayedPkg, MediaListenerService.currentPlayerPkg)
                    || lastDisplayedCover != MediaListenerService.currentCoverBitmap) {
                updateTrackUi();
            } else {
                updateProgressAndVolumeLive();
            }
            uiHandler.postDelayed(this, 500);
        }
    };

    private final BroadcastReceiver uiUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            applyLanguageStaticTexts();
            updatePermissionStatusAndOrder();
            updateTrackUi();
            updateHeadphoneStatus();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        volumeController = new VolumeController(this);
        if (KeepAliveService.isBridgeEnabled(this)) {
            LocalWatchServer.start(this);
            KeepAliveService.ensureStarted(this);
        }

        rootScroll = (ScrollView) findViewById(R.id.rootScroll);
        mainLinear = (LinearLayout) findViewById(R.id.mainLinear);
        headerRow = (LinearLayout) findViewById(R.id.headerRow);
        cardPermission = (LinearLayout) findViewById(R.id.cardPermission);
        cardTrack = (LinearLayout) findViewById(R.id.cardTrack);
        cardWatchBridge = (LinearLayout) findViewById(R.id.cardWatchBridge);
        cardHeadphones = (LinearLayout) findViewById(R.id.cardHeadphones);
        tvBridgeLabel = (TextView) findViewById(R.id.tvBridgeLabel);
        tvBridgeTitle = (TextView) findViewById(R.id.tvBridgeTitle);
        tvBridgeStatus = (TextView) findViewById(R.id.tvBridgeStatus);
        switchBridge = (Material3SwitchView) findViewById(R.id.switchBridge);

        btnSync = (SyncButtonView) findViewById(R.id.btnSync);
        btnSettings = (ThreeDotsButtonView) findViewById(R.id.btnSettings);
        tvHeader = (TextView) findViewById(R.id.tvHeader);
        tvSubtitle = (TextView) findViewById(R.id.tvSubtitle);
        tvPermLabel = (TextView) findViewById(R.id.tvPermLabel);
        tvPermStatus = (TextView) findViewById(R.id.tvPermStatus);
        tvPermHint = (TextView) findViewById(R.id.tvPermHint);
        btnGrantPerm = (Button) findViewById(R.id.btnGrantPerm);
        btnAppInfo = (Button) findViewById(R.id.btnAppInfo);
        tvBatteryStatus = (TextView) findViewById(R.id.tvBatteryStatus);
        btnBatteryOpt = (Button) findViewById(R.id.btnBatteryOpt);

        tvTrackLabel = (TextView) findViewById(R.id.tvTrackLabel);
        ivAlbumCover = (ImageView) findViewById(R.id.ivAlbumCover);
        tvTrackTitle = (TextView) findViewById(R.id.tvTrackTitle);
        tvTrackArtist = (TextView) findViewById(R.id.tvTrackArtist);
        squigglyProgress = (SquigglyProgressView) findViewById(R.id.squigglyProgress);
        tvTimeCurrent = (TextView) findViewById(R.id.tvTimeCurrent);
        tvTimeTotal = (TextView) findViewById(R.id.tvTimeTotal);
        tvAutoButtonsTitle = (TextView) findViewById(R.id.tvAutoButtonsTitle);
        switchAutoButtons = (Material3SwitchView) findViewById(R.id.switchAutoButtons);
        layoutManualButtons = (LinearLayout) findViewById(R.id.layoutManualButtons);
        tvManualAppPkg = (TextView) findViewById(R.id.tvManualAppPkg);
        tvNoButtonsFound = (TextView) findViewById(R.id.tvNoButtonsFound);
        btnPickLike = (Button) findViewById(R.id.btnPickLike);
        btnPickDislike = (Button) findViewById(R.id.btnPickDislike);
        tvAutoStateTitle = (TextView) findViewById(R.id.tvAutoStateTitle);
        switchAutoState = (Material3SwitchView) findViewById(R.id.switchAutoState);
        layoutStateMode = (LinearLayout) findViewById(R.id.layoutStateMode);
        tvStateAppPkg = (TextView) findViewById(R.id.tvStateAppPkg);
        btnPickStateMode = (Button) findViewById(R.id.btnPickStateMode);
        btnConfigStateValues = (Button) findViewById(R.id.btnConfigStateValues);

        tvSoundLabel = (TextView) findViewById(R.id.tvSoundLabel);
        tvSwitchTitle = (TextView) findViewById(R.id.tvSwitchTitle);
        switchHeadphones = (Material3SwitchView) findViewById(R.id.switchHeadphones);
        tvXposedWarning = (TextView) findViewById(R.id.tvXposedWarning);
        tvHeadphoneStatus = (TextView) findViewById(R.id.tvHeadphoneStatus);
        tvAncModeStatus = (TextView) findViewById(R.id.tvAncModeStatus);
        tvVolumeStatus = (TextView) findViewById(R.id.tvVolumeStatus);
        volumeBarView = (MaterialVolumeBarView) findViewById(R.id.volumeBarView);

        applyAdaptiveMaterialYouTheme();
        applyLanguageStaticTexts();

        btnSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performForceSync();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog();
            }
        });

        switchAutoButtons.setChecked(MediaListenerService.isAutoButtonsMode(this));
        switchAutoButtons.setOnCheckedChangeListener(new Material3SwitchView.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(Material3SwitchView view, boolean isChecked) {
                MediaListenerService.setAutoButtonsMode(MainActivity.this, isChecked);
                updateManualButtonsUi();
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
            }
        });

        btnPickLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showButtonPickerDialog(true);
            }
        });

        btnPickDislike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showButtonPickerDialog(false);
            }
        });

        switchHeadphones.setChecked(XiaomiHeadphonesManager.isHeadphonesEnabled(this));
        switchHeadphones.setOnCheckedChangeListener(new Material3SwitchView.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(Material3SwitchView view, boolean isChecked) {
                XiaomiHeadphonesManager.setHeadphonesEnabled(MainActivity.this, isChecked);
                if (isChecked) {
                    XiaomiHeadphonesManager.pingXposedBridge(MainActivity.this);
                }
                updateHeadphoneStatus();
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
            }
        });

        switchAutoState.setChecked(MediaListenerService.isAutoStateMode(this, MediaListenerService.currentPlayerPkg));
        switchAutoState.setOnCheckedChangeListener(new Material3SwitchView.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(Material3SwitchView view, boolean isChecked) {
                MediaListenerService.setAutoStateMode(MainActivity.this, MediaListenerService.currentPlayerPkg, isChecked);
                updateStateModeUi();
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
            }
        });
        btnPickStateMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showStateModePickerDialog();
            }
        });
        btnConfigStateValues.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showStateValuesConfigDialog();
            }
        });

        switchBridge.setChecked(KeepAliveService.isBridgeEnabled(this) && (KeepAliveService.isRunning() || LocalWatchServer.isRunning()));
        switchBridge.setOnCheckedChangeListener(new Material3SwitchView.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(Material3SwitchView view, boolean isChecked) {
                KeepAliveService.setBridgeEnabled(MainActivity.this, isChecked);
                if (isChecked) {
                    KeepAliveService.ensureStarted(MainActivity.this);
                    LocalWatchServer.start(MainActivity.this);
                } else {
                    KeepAliveService.stop(MainActivity.this);
                    LocalWatchServer.stop();
                }
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        updateBridgeStatus();
                    }
                }, 150);
            }
        });

        btnGrantPerm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                startActivity(intent);
            }
        });

        btnAppInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAppDetailsSettings();
            }
        });

        btnBatteryOpt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openBatteryOptimizationSettings();
            }
        });

        if (Build.VERSION.SDK_INT >= 31) {
            if (checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"}, 101);
            }
        }
    }

    private void openAppDetailsSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void openBatteryOptimizationSettings() {
        openAppDetailsSettings();
    }

    private boolean isIgnoringBatteryOptimizations() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                return pm.isIgnoringBatteryOptimizations(getPackageName());
            }
        } catch (Exception ignored) {}
        return false;
    }

    private String getSavedTheme() {
        SharedPreferences sp = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_THEME, "auto");
    }

    private void setSavedTheme(String theme) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_THEME, theme).apply();
    }

    private String getSavedLang() {
        SharedPreferences sp = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_LANG, "en");
    }

    private void setSavedLang(String lang) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, lang).apply();
    }

    private boolean isEn() {
        return "en".equals(getSavedLang());
    }

    private String tr(String ru, String en) {
        return isEn() ? en : ru;
    }

    private int getSysColor(String name, int fallback) {
        try {
            int id = getResources().getIdentifier(name, "color", "android");
            if (id != 0) return getColor(id);
        } catch (Throwable ignored) {}
        return fallback;
    }

    private void applyAdaptiveMaterialYouTheme() {
        String prefTheme = getSavedTheme();
        if ("dark".equals(prefTheme)) {
            isDarkTheme = true;
        } else if ("light".equals(prefTheme)) {
            isDarkTheme = false;
        } else {
            int nightFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            isDarkTheme = (nightFlags == Configuration.UI_MODE_NIGHT_YES);
        }

        if (isDarkTheme) {
            bgColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_neutral1_900", 0xFF141218) : 0xFF141218;
            cardColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_neutral1_800", 0xFF211F26) : 0xFF211F26;
            accentColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_200", 0xFFD0BCFF) : 0xFFD0BCFF;
            onAccentColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_900", 0xFF381E72) : 0xFF381E72;
            tonalColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_700", 0xFF332D41) : 0xFF332D41;
            onTonalColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_100", 0xFFEADDFF) : 0xFFEADDFF;
            primaryTextColor = 0xFFE6E0E9;
            secondaryTextColor = 0xFFCAC4D0;
            dimTextColor = 0x80CAC4D0;
            okGreenColor = 0xFFA8DAB5;
            warnRedColor = 0xFFFF5252;
            squigglyProgress.setTrackColor(0x4DFFFFFF);
            getWindow().getDecorView().setSystemUiVisibility(0);
        } else {
            bgColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_neutral1_50", 0xFFFEF7FF) : 0xFFFEF7FF;
            cardColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_neutral1_100", 0xFFF3EDF7) : 0xFFF3EDF7;
            accentColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_600", 0xFF6750A4) : 0xFF6750A4;
            onAccentColor = 0xFFFFFFFF;
            tonalColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_100", 0xFFEADDFF) : 0xFFEADDFF;
            onTonalColor = (Build.VERSION.SDK_INT >= 31) ? getSysColor("system_accent1_900", 0xFF21005D) : 0xFF21005D;
            primaryTextColor = 0xFF1D1B20;
            secondaryTextColor = 0xFF49454F;
            dimTextColor = 0x7A49454F;
            okGreenColor = 0xFF1E8E3E;
            warnRedColor = 0xFFD32F2F;
            squigglyProgress.setTrackColor(0x33000000);
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        rootScroll.setBackgroundColor(bgColor);
        getWindow().setStatusBarColor(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        float density = getResources().getDisplayMetrics().density;
        setRoundedBg(cardPermission, cardColor, 28 * density);
        setRoundedBg(cardTrack, cardColor, 28 * density);
        setRoundedBg(cardWatchBridge, cardColor, 28 * density);
        setRoundedBg(cardHeadphones, cardColor, 28 * density);
        btnSync.setColors(tonalColor, onTonalColor);
        btnSettings.setColors(tonalColor, onTonalColor);
        attachForegroundRipple(btnSync, 21f, onTonalColor);
        attachForegroundRipple(btnSettings, 21f, onTonalColor);

        styleExpressiveButton(btnGrantPerm, accentColor, onAccentColor, 50f);
        styleExpressiveButton(btnAppInfo, tonalColor, onTonalColor, 50f);
        styleExpressiveButton(btnBatteryOpt, tonalColor, onTonalColor, 50f);
        styleExpressiveButton(btnPickLike, tonalColor, onTonalColor, 50f);
        styleExpressiveButton(btnPickDislike, tonalColor, onTonalColor, 50f);
        styleExpressiveButton(btnPickStateMode, tonalColor, onTonalColor, 50f);
        styleExpressiveButton(btnConfigStateValues, tonalColor, onTonalColor, 50f);

        tvHeader.setTextColor(primaryTextColor);
        tvSubtitle.setTextColor(secondaryTextColor);
        tvPermLabel.setTextColor(secondaryTextColor);
        tvPermHint.setTextColor(secondaryTextColor);
        tvTrackLabel.setTextColor(secondaryTextColor);
        tvTrackTitle.setTextColor(primaryTextColor);
        tvTrackArtist.setTextColor(secondaryTextColor);
        tvTimeCurrent.setTextColor(secondaryTextColor);
        tvTimeTotal.setTextColor(secondaryTextColor);
        tvAutoButtonsTitle.setTextColor(primaryTextColor);
        tvManualAppPkg.setTextColor(secondaryTextColor);
        tvAutoStateTitle.setTextColor(primaryTextColor);
        tvStateAppPkg.setTextColor(secondaryTextColor);
        tvNoButtonsFound.setTextColor(warnRedColor);
        tvBridgeLabel.setTextColor(secondaryTextColor);
        tvBridgeTitle.setTextColor(primaryTextColor);
        tvSoundLabel.setTextColor(secondaryTextColor);
        tvSwitchTitle.setTextColor(primaryTextColor);
        tvAncModeStatus.setTextColor(secondaryTextColor);
        tvVolumeStatus.setTextColor(primaryTextColor);
        tvXposedWarning.setTextColor(warnRedColor);

        squigglyProgress.setAccentColor(accentColor);
        volumeBarView.setColors(tonalColor, accentColor);
        switchBridge.setColors(accentColor, onAccentColor, tonalColor, secondaryTextColor);
        switchHeadphones.setColors(accentColor, onAccentColor, tonalColor, secondaryTextColor);
        switchAutoButtons.setColors(accentColor, onAccentColor, tonalColor, secondaryTextColor);
        switchAutoState.setColors(accentColor, onAccentColor, tonalColor, secondaryTextColor);
    }

    private void applyLanguageStaticTexts() {
        tvPermLabel.setText(tr("ПОДКЛЮЧЕНИЕ И ДОСТУП", "CONNECTION & ACCESS"));
        tvPermHint.setText(tr(
            "Если переключатель недоступен, откройте «О приложении» и разрешите ограниченные настройки.",
            "If the toggle is disabled, open App Info and allow restricted settings."
        ));
        btnAppInfo.setText(tr("О приложении", "App Info"));
        tvTrackLabel.setText(tr("СЕЙЧАС ИГРАЕТ", "NOW PLAYING"));
        tvAutoButtonsTitle.setText(tr("Автоопределение кнопок", "Auto-detect Like & Dislike"));
        tvAutoStateTitle.setText(tr("Определение состояния (Перебор)", "Button state detection (Auto scan)"));
        btnConfigStateValues.setText(tr("Настроить значения", "Configure values"));
        tvNoButtonsFound.setText(tr("Кнопки у этого приложения не найдены", "No buttons found for this app"));
        tvSoundLabel.setText(tr("ЗВУК И НАУШНИКИ XIAOMI", "SOUND & XIAOMI EARBUDS"));
        tvSwitchTitle.setText(tr(
            "Наушники Xiaomi (LSPosed + Xiaomi Earbuds)",
            "Xiaomi Headphones (LSPosed + Xiaomi Earbuds)"
        ));
        tvXposedWarning.setText(tr(
            "Убедитесь что вы включили разрешение в менеджере и выбрали приложение. Если не помогает - принудительно перезапустите оба приложения",
            "Make sure you enabled the module in the LSPosed manager and selected the app. If that doesn't help, force stop and restart both apps"
        ));
        tvBridgeLabel.setText(tr("МОСТ С ЧАСАМИ", "WATCH BRIDGE"));
        tvBridgeTitle.setText(tr("Фоновый сервис", "Background Service"));
        updateBridgeStatus();
        updateWatchSubtitle();
    }

    private void updateBridgeStatus() {
        if (tvBridgeStatus == null || switchBridge == null) return;
        boolean svcOn = KeepAliveService.isBridgeEnabled(this) && (KeepAliveService.isRunning() || LocalWatchServer.isRunning());
        if (switchBridge.isChecked() != svcOn) {
            switchBridge.setChecked(svcOn);
        }
        String clientTag = "";
        if ("native".equals(MiFitnessBridge.detectedWatchClient)) clientTag = " • Native C";
        else if ("velajs".equals(MiFitnessBridge.detectedWatchClient)) clientTag = " • VelaJS";
        tvBridgeStatus.setText(svcOn
                ? tr("Активен на 127.0.0.1:18765", "Active on 127.0.0.1:18765") + clientTag
                : tr("Остановлен", "Stopped"));
        tvBridgeStatus.setTextColor(svcOn ? okGreenColor : warnRedColor);
    }

    private void updateWatchSubtitle() {
        if (tvSubtitle == null) return;
        String model = detectConnectedWatchName();
        tvSubtitle.setText(model + tr(" • Компаньон", " • Companion"));
    }

    private String detectConnectedWatchName() {
        String[] exclude = new String[]{"buds", "airdots", "earphone", "earbuds", "headset", "pods", "freebuds", "speaker", "jbl", "sony wh", "wf-"};
        String[] watchHints = new String[]{"watch", "band", "redmi", "xiaomi", "mi ", "amazfit", "mibro", "haylou", "huawei", "galaxy", "garmin", "coros", "polar", "bip", "gts", "gtr", "t-rex"};

        try {
            if (Build.VERSION.SDK_INT < 31 || checkSelfPermission("android.permission.BLUETOOTH_CONNECT") == PackageManager.PERMISSION_GRANTED) {
                android.bluetooth.BluetoothManager bm = (android.bluetooth.BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
                if (bm != null) {
                    java.util.List<android.bluetooth.BluetoothDevice> gatt = bm.getConnectedDevices(android.bluetooth.BluetoothProfile.GATT);
                    if (gatt != null) {
                        for (android.bluetooth.BluetoothDevice d : gatt) {
                            String name = d != null ? d.getName() : null;
                            if (TextUtils.isEmpty(name)) continue;
                            String low = name.toLowerCase();
                            boolean isAudio = false;
                            for (String ex : exclude) if (low.contains(ex)) { isAudio = true; break; }
                            if (!isAudio) {
                                getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("detected_watch_model", name).apply();
                                return name;
                            }
                        }
                    }
                }
                android.bluetooth.BluetoothAdapter adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
                if (adapter != null && adapter.isEnabled()) {
                    java.util.Set<android.bluetooth.BluetoothDevice> bonded = adapter.getBondedDevices();
                    if (bonded != null) {
                        for (android.bluetooth.BluetoothDevice d : bonded) {
                            if (d == null) continue;
                            String name = d.getName();
                            if (TextUtils.isEmpty(name)) continue;
                            String low = name.toLowerCase();
                            boolean isAudio = false;
                            for (String ex : exclude) if (low.contains(ex)) { isAudio = true; break; }
                            if (isAudio) continue;
                            boolean isWatch = false;
                            for (String wh : watchHints) if (low.contains(wh)) { isWatch = true; break; }
                            if (!isWatch) continue;
                            try {
                                Method m = d.getClass().getMethod("isConnected");
                                Boolean conn = (Boolean) m.invoke(d);
                                if (conn != null && conn) {
                                    getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("detected_watch_model", name).apply();
                                    return name;
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        String saved = getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("detected_watch_model", "");
        if (!TextUtils.isEmpty(saved)) return saved;
        return tr("Часы", "Watch");
    }

    private void showSettingsDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final float d = getResources().getDisplayMetrics().density;
        int pad20 = (int) (20 * d);
        int pad16 = (int) (16 * d);
        int pad12 = (int) (12 * d);

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad20, pad20, pad20, pad20);
        setRoundedBg(root, bgColor, 28 * d);

        // Dialog title
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        final TextView tvTitle = new TextView(this);
        tvTitle.setTextSize(22);
        tvTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleRow.addView(tvTitle, titleLp);

        final TextView btnClose = new TextView(this);
        btnClose.setText("✕");
        btnClose.setTextSize(18);
        btnClose.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams((int) (36 * d), (int) (36 * d));
        titleRow.addView(btnClose, closeLp);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        root.addView(titleRow);

        // Section 1: Theme
        final LinearLayout themeCard = new LinearLayout(this);
        themeCard.setOrientation(LinearLayout.VERTICAL);
        themeCard.setPadding(pad16, pad16, pad16, pad16);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = pad16;
        root.addView(themeCard, cardLp);

        final TextView tvThemeLabel = new TextView(this);
        tvThemeLabel.setTextSize(11);
        tvThemeLabel.setTypeface(null, Typeface.BOLD);
        themeCard.addView(tvThemeLabel);

        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = pad12;
        themeCard.addView(themeRow, rowLp);

        final TextView btnAuto = makeChipButton(d);
        final TextView btnLight = makeChipButton(d);
        final TextView btnDark = makeChipButton(d);
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(0, (int) (40 * d), 1f);
        chipLp.rightMargin = (int) (6 * d);
        LinearLayout.LayoutParams chipLpLast = new LinearLayout.LayoutParams(0, (int) (40 * d), 1f);
        themeRow.addView(btnAuto, chipLp);
        themeRow.addView(btnLight, chipLp);
        themeRow.addView(btnDark, chipLpLast);

        // Section 2: Language
        final LinearLayout langCard = new LinearLayout(this);
        langCard.setOrientation(LinearLayout.VERTICAL);
        langCard.setPadding(pad16, pad16, pad16, pad16);
        root.addView(langCard, cardLp);

        final TextView tvLangLabel = new TextView(this);
        tvLangLabel.setTextSize(11);
        tvLangLabel.setTypeface(null, Typeface.BOLD);
        langCard.addView(tvLangLabel);

        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langCard.addView(langRow, rowLp);

        final TextView btnRu = makeChipButton(d);
        btnRu.setText("Русский");
        final TextView btnEn = makeChipButton(d);
        btnEn.setText("English");
        langRow.addView(btnRu, chipLp);
        langRow.addView(btnEn, chipLpLast);

        // Section 3: Export logs
        final TextView btnExportLogs = makeChipButton(d);
        LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (int) (44 * d));
        logLp.topMargin = pad16;
        root.addView(btnExportLogs, logLp);
        btnExportLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportLogs();
            }
        });

        // Section 4: Credits ("Created by visEXE" + dimmed "Powered by Antigravity :)")
        final LinearLayout aboutCard = new LinearLayout(this);
        aboutCard.setOrientation(LinearLayout.VERTICAL);
        aboutCard.setGravity(Gravity.CENTER_HORIZONTAL);
        aboutCard.setPadding(pad16, pad16, pad16, pad16);
        root.addView(aboutCard, cardLp);

        final TextView tvMadeBy = new TextView(this);
        tvMadeBy.setTextSize(16);
        tvMadeBy.setTypeface(null, Typeface.BOLD);
        tvMadeBy.setGravity(Gravity.CENTER);
        aboutCard.addView(tvMadeBy);

        final TextView tvWithAg = new TextView(this);
        tvWithAg.setTextSize(12);
        tvWithAg.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams agLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        agLp.topMargin = (int) (4 * d);
        aboutCard.addView(tvWithAg, agLp);

        final Runnable refreshDialogUi = new Runnable() {
            @Override
            public void run() {
                setRoundedBg(root, bgColor, 28 * d);
                setRoundedBg(themeCard, cardColor, 22 * d);
                setRoundedBg(langCard, cardColor, 22 * d);
                setRoundedBg(aboutCard, cardColor, 22 * d);
                setRoundedBg(btnClose, tonalColor, 18 * d);
                btnClose.setTextColor(onTonalColor);

                tvTitle.setText(tr("Настройки", "Settings"));
                tvTitle.setTextColor(primaryTextColor);
                tvThemeLabel.setText(tr("ТЕМА ОФОРМЛЕНИЯ", "THEME"));
                tvThemeLabel.setTextColor(secondaryTextColor);
                tvLangLabel.setText(tr("ЯЗЫК ПРИЛОЖЕНИЯ", "LANGUAGE"));
                tvLangLabel.setTextColor(secondaryTextColor);

                btnAuto.setText(tr("Авто", "Auto"));
                btnLight.setText(tr("Светлая", "Light"));
                btnDark.setText(tr("Тёмная", "Dark"));

                String curTheme = getSavedTheme();
                styleChip(btnAuto, "auto".equals(curTheme), d);
                styleChip(btnLight, "light".equals(curTheme), d);
                styleChip(btnDark, "dark".equals(curTheme), d);

                String curLang = getSavedLang();
                styleChip(btnRu, "ru".equals(curLang), d);
                styleChip(btnEn, "en".equals(curLang), d);

                styleExpressiveButton(btnExportLogs, tonalColor, onTonalColor, 22f);
                btnExportLogs.setText(tr("Экспорт логов", "Export logs"));

                tvMadeBy.setText(tr("Сделано visEXE", "Created by visEXE"));
                tvMadeBy.setTextColor(primaryTextColor);
                tvWithAg.setText(tr("С помощью Antigravity :)", "With Antigravity :)"));
                tvWithAg.setTextColor(dimTextColor);
            }
        };

        View.OnClickListener themeClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v == btnAuto) setSavedTheme("auto");
                else if (v == btnLight) setSavedTheme("light");
                else if (v == btnDark) setSavedTheme("dark");
                applyAdaptiveMaterialYouTheme();
                updatePermissionStatusAndOrder();
                updateTrackUi();
                updateHeadphoneStatus();
                refreshDialogUi.run();
            }
        };
        btnAuto.setOnClickListener(themeClick);
        btnLight.setOnClickListener(themeClick);
        btnDark.setOnClickListener(themeClick);

        View.OnClickListener langClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v == btnRu) setSavedLang("ru");
                else if (v == btnEn) setSavedLang("en");
                applyLanguageStaticTexts();
                updatePermissionStatusAndOrder();
                updateTrackUi();
                updateHeadphoneStatus();
                refreshDialogUi.run();
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
            }
        };
        btnRu.setOnClickListener(langClick);
        btnEn.setOnClickListener(langClick);

        refreshDialogUi.run();
        dialog.setContentView(root);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams wlp = win.getAttributes();
            wlp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            win.setAttributes(wlp);
        }
        dialog.show();
    }

    private void performForceSync() {
        try {
            LocalWatchServer.start(this);
            if (isNotificationServiceEnabled()) {
                try {
                    NotificationListenerService.requestRebind(new ComponentName(this, MediaListenerService.class));
                } catch (Exception ignored) {}
            }
            MediaListenerService.scanSessionsDirectly(this);
            XiaomiHeadphonesManager.pingXposedBridge(this);
            MiFitnessBridge.refreshLiveState(this, null);
            updatePermissionStatusAndOrder();
            updateTrackUi();
            updateHeadphoneStatus();

            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    boolean serverOk = !TextUtils.isEmpty(MiFitnessBridge.latestStateJson)
                            && !"{}".equals(MiFitnessBridge.latestStateJson);
                    boolean permOk = isNotificationServiceEnabled();
                    if (serverOk && permOk) {
                        if (XiaomiHeadphonesManager.isHeadphonesEnabled(MainActivity.this)
                                && !XiaomiHeadphonesManager.xposedBridgeVerified) {
                            Toast.makeText(MainActivity.this,
                                    tr("Синхронизировано (нет ответа от Earbuds)", "Synced (no response from Earbuds)"),
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    tr("Синхронизация выполнена", "Sync completed"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(MainActivity.this,
                                tr("Синхронизация не выполнена: проверьте доступ", "Sync failed: check access"),
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }, 300);
        } catch (Exception e) {
            Toast.makeText(this,
                    tr("Ошибка синхронизации", "Sync error"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void exportLogs() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Music+ Companion Diagnostics ===\n");
        sb.append("Android SDK: ").append(Build.VERSION.SDK_INT).append(" (").append(Build.MODEL).append(")\n");
        sb.append("NotificationListener enabled: ").append(isNotificationServiceEnabled()).append(", connected: ").append(MediaListenerService.isServiceConnected).append("\n");
        sb.append("Headphones enabled: ").append(XiaomiHeadphonesManager.isHeadphonesEnabled(this)).append("\n");
        sb.append("Xposed active: ").append(XiaomiHeadphonesManager.isXposedModuleActive())
          .append(" (hookLoaded=").append(XiaomiHeadphonesManager.xposedHookLoaded)
          .append(", bridgeVerified=").append(XiaomiHeadphonesManager.xposedBridgeVerified)
          .append(", status=").append(XiaomiHeadphonesManager.xposedBridgeStatus).append(")\n");
        for (String p : new String[]{"com.mi.earphone", "com.mi.earbuds", "com.xiaomi.bluetooth"}) {
            boolean inst = false;
            try { getPackageManager().getPackageInfo(p, 0); inst = true; } catch (Exception ignored) {}
            sb.append("Pkg ").append(p).append(": ").append(inst).append("\n");
        }
        sb.append("Player: ").append(MediaListenerService.currentPlayerPkg).append(" | Title: ").append(MediaListenerService.currentTitle).append("\n");
        sb.append("Latest JSON: ").append(MiFitnessBridge.latestStateJson).append("\n");
        sb.append("--- Logs ---\n").append(AppLog.dump());
        String logText = sb.toString();

        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Music+ Logs", logText));
            }
            Toast.makeText(this, tr("Логи скопированы в буфер обмена", "Logs copied to clipboard"), Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}

        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, "Music+ Companion Logs");
            share.putExtra(Intent.EXTRA_TEXT, logText);
            startActivity(Intent.createChooser(share, tr("Экспорт логов", "Export logs")));
        } catch (Exception ignored) {}
    }

    private TextView makeChipButton(float density) {
        TextView tv = new TextView(this);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding((int) (6 * density), 0, (int) (6 * density), 0);
        attachSpringTouch(tv);
        return tv;
    }

    private void styleChip(final TextView tv, final boolean selected, final float density) {
        final float targetRadius = (selected ? 10f : 20f) * density;
        final int targetBg = selected ? accentColor : tonalColor;
        final int targetFg = selected ? onAccentColor : onTonalColor;

        Object prevTag = tv.getTag();
        if (!(prevTag instanceof Boolean)) {
            tv.setTag(Boolean.valueOf(selected));
            setExpressiveRippleBg(tv, targetBg, targetFg, targetRadius);
            tv.setTextColor(targetFg);
            return;
        }
        boolean wasSelected = (Boolean) prevTag;
        if (wasSelected == selected) {
            setExpressiveRippleBg(tv, targetBg, targetFg, targetRadius);
            tv.setTextColor(targetFg);
            return;
        }
        tv.setTag(Boolean.valueOf(selected));
        final float startRadius = (wasSelected ? 10f : 20f) * density;
        final int startBg = wasSelected ? accentColor : tonalColor;
        final int startFg = wasSelected ? onAccentColor : onTonalColor;
        final ArgbEvaluator eval = new ArgbEvaluator();
        final RippleDrawable rd;
        final GradientDrawable innerBg;
        final GradientDrawable innerMask;
        if (tv.getBackground() instanceof RippleDrawable) {
            rd = (RippleDrawable) tv.getBackground();
            innerBg = (GradientDrawable) rd.getDrawable(0);
            innerMask = rd.getNumberOfLayers() > 1 ? (GradientDrawable) rd.getDrawable(1) : null;
            int rippleColor = (targetFg & 0x00FFFFFF) | 0x33000000;
            rd.setColor(ColorStateList.valueOf(rippleColor));
        } else {
            innerBg = new GradientDrawable();
            innerMask = new GradientDrawable();
            innerMask.setColor(Color.WHITE);
            int rippleColor = (targetFg & 0x00FFFFFF) | 0x33000000;
            rd = new RippleDrawable(ColorStateList.valueOf(rippleColor), innerBg, innerMask);
            tv.setBackground(rd);
        }

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(220);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float f = (Float) animation.getAnimatedValue();
                float r = startRadius + (targetRadius - startRadius) * f;
                innerBg.setCornerRadius(r);
                innerBg.setColor((Integer) eval.evaluate(f, startBg, targetBg));
                if (innerMask != null) innerMask.setCornerRadius(r);
                tv.setTextColor((Integer) eval.evaluate(f, startFg, targetFg));
            }
        });
        anim.start();
    }

    private void setExpressiveRippleBg(View v, int bgColor, int fgColor, float radiusPx) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(bgColor);
        content.setCornerRadius(radiusPx);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);

        int rippleColor = (fgColor & 0x00FFFFFF) | 0x33000000;
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask));
    }

    private void styleExpressiveButton(TextView btn, int bgColor, int fgColor, float radiusDp) {
        float r = radiusDp * getResources().getDisplayMetrics().density;
        setExpressiveRippleBg(btn, bgColor, fgColor, r);
        btn.setStateListAnimator(null);
        btn.setTextColor(fgColor);
        attachSpringTouch(btn);
    }

    private void attachForegroundRipple(View v, float radiusDp, int fgColor) {
        float r = radiusDp * getResources().getDisplayMetrics().density;
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(r);

        int rippleColor = (fgColor & 0x00FFFFFF) | 0x33000000;
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask));
        attachSpringTouch(v);
    }

    private void attachSpringTouch(View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent ev) {
                if (!view.isEnabled()) return false;
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        view.animate()
                                .scaleX(0.96f)
                                .scaleY(0.96f)
                                .setDuration(90)
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(220)
                                .setInterpolator(new OvershootInterpolator(1.6f))
                                .start();
                        break;
                }
                return false;
            }
        });
    }

    private void setRoundedBg(View v, int color, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        v.setBackground(gd);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyAdaptiveMaterialYouTheme();
        applyLanguageStaticTexts();

        IntentFilter filter = new IntentFilter(MediaListenerService.ACTION_STATE_UPDATED);
        IntentFilter xFilter = new IntentFilter("com.falisk.musicplus.ACTION_XPOSED_ANC_CHANGED");
        xFilter.addAction("com.falisk.musicplus.ACTION_XPOSED_BATTERY_CHANGED");
        xFilter.addAction("com.falisk.musicplus.ACTION_XPOSED_PONG");
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Method m = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                m.invoke(this, uiUpdateReceiver, filter, 4);
                m.invoke(this, xposedDynamicReceiver, xFilter, 2);
            } catch (Exception e) {
                registerReceiver(uiUpdateReceiver, filter);
                registerReceiver(xposedDynamicReceiver, xFilter);
            }
        } else {
            registerReceiver(uiUpdateReceiver, filter);
            registerReceiver(xposedDynamicReceiver, xFilter);
        }

        if (isNotificationServiceEnabled()) {
            try {
                NotificationListenerService.requestRebind(new ComponentName(this, MediaListenerService.class));
            } catch (Exception ignored) {}
            if (!MediaListenerService.isServiceConnected && (System.currentTimeMillis() - lastRebindAttemptMs > 8000L)) {
                lastRebindAttemptMs = System.currentTimeMillis();
                try {
                    PackageManager pm = getPackageManager();
                    ComponentName cn = new ComponentName(this, MediaListenerService.class);
                    pm.setComponentEnabledSetting(cn, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                    pm.setComponentEnabledSetting(cn, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
                } catch (Exception ignored) {}
            }
        }

        MediaListenerService.scanSessionsDirectly(this);
        XiaomiHeadphonesManager.pingXposedBridge(this);
        if (MiFitnessBridge.activeMediaListener != null) {
            MiFitnessBridge.activeMediaListener.refreshAndSync();
        }

        updatePermissionStatusAndOrder();
        updateWatchSubtitle();
        updateTrackUi();
        updateHeadphoneStatus();
        uiHandler.removeCallbacks(progressTicker);
        uiHandler.post(progressTicker);
    }

    @Override
    protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(progressTicker);
        try {
            unregisterReceiver(uiUpdateReceiver);
        } catch (Exception ignored) {}
        try {
            unregisterReceiver(xposedDynamicReceiver);
        } catch (Exception ignored) {}
    }

    private boolean isNotificationServiceEnabled() {
        String pkgName = getPackageName();
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (!TextUtils.isEmpty(flat)) {
            String[] names = flat.split(":");
            for (String name : names) {
                ComponentName cn = ComponentName.unflattenFromString(name);
                if (cn != null && TextUtils.equals(pkgName, cn.getPackageName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void updatePermissionStatusAndOrder() {
        boolean isEnabled = isNotificationServiceEnabled();
        boolean isBatteryUnrestricted = isIgnoringBatteryOptimizations();

        if (isEnabled && MediaListenerService.isServiceConnected) {
            tvPermStatus.setText(tr("Служба активна • Связь работает", "Service active • Connected"));
            tvPermStatus.setTextColor(okGreenColor);
            tvPermHint.setVisibility(View.GONE);
            btnAppInfo.setVisibility(View.GONE);
            btnGrantPerm.setText(tr("Настройки доступа", "Access Settings"));
        } else if (isEnabled) {
            tvPermStatus.setText(tr("Доступ выдан • Привязка службы...", "Access granted • Binding service..."));
            tvPermStatus.setTextColor(okGreenColor);
            tvPermHint.setVisibility(View.GONE);
            btnAppInfo.setVisibility(View.GONE);
            btnGrantPerm.setText(tr("Настройки доступа", "Access Settings"));
        } else {
            tvPermStatus.setText(tr("Доступ к уведомлениям не выдан", "Notification access not granted"));
            tvPermStatus.setTextColor(warnRedColor);
            tvPermHint.setVisibility(View.VISIBLE);
            btnAppInfo.setVisibility(View.VISIBLE);
            btnGrantPerm.setText(tr("Предоставить доступ к уведомлениям", "Grant notification access"));
        }

        if (isBatteryUnrestricted) {
            tvBatteryStatus.setText(tr(
                "Работа в фоне: Без ограничений",
                "Background activity: Unrestricted"
            ));
            tvBatteryStatus.setTextColor(okGreenColor);
            btnBatteryOpt.setText(tr("Настройки батареи (О приложении)", "Battery Settings (App Info)"));
        } else {
            tvBatteryStatus.setText(tr(
                "Работа в фоне: Есть ограничения (может отключаться)",
                "Background activity: Restricted (may be killed)"
            ));
            tvBatteryStatus.setTextColor(warnRedColor);
            btnBatteryOpt.setText(tr("Отключить экономию батареи", "Disable battery optimization"));
        }

        View[] desiredOrder = (isEnabled && isBatteryUnrestricted)
                ? new View[] { headerRow, cardTrack, cardWatchBridge, cardHeadphones, cardPermission }
                : new View[] { headerRow, cardPermission, cardTrack, cardWatchBridge, cardHeadphones };
        boolean orderMatches = mainLinear.getChildCount() == desiredOrder.length;
        if (orderMatches) {
            for (int i = 0; i < desiredOrder.length; i++) {
                if (mainLinear.getChildAt(i) != desiredOrder[i]) {
                    orderMatches = false;
                    break;
                }
            }
        }
        if (!orderMatches) {
            mainLinear.removeAllViews();
            for (View v : desiredOrder) {
                mainLinear.addView(v);
            }
        }
        updateBridgeStatus();
    }

    private Bitmap getRoundedCornerBitmap(Bitmap bitmap, int radiusDp) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        float r = radiusDp * getResources().getDisplayMetrics().density;
        canvas.drawRoundRect(new RectF(0, 0, size, size), r, r, paint);
        return output;
    }

    private String formatTime(long ms) {
        long sec = Math.max(0L, ms / 1000L);
        return String.format(Locale.US, "%d:%02d", sec / 60L, sec % 60L);
    }

    private void updateProgressAndVolumeLive() {
        long pos = MediaListenerService.getStaticLivePositionMs(this);
        long dur = MediaListenerService.currentDurationMs;
        if (dur > 0) {
            squigglyProgress.setProgress((float) pos / (float) dur);
        } else {
            squigglyProgress.setProgress(0f);
        }
        squigglyProgress.setPlaying(MediaListenerService.currentIsPlaying);
        tvTimeCurrent.setText(formatTime(pos));
        tvTimeTotal.setText(formatTime(dur));

        int pct = volumeController.getMediaVolumePercent();
        tvVolumeStatus.setText(tr("Громкость медиа: ", "Media volume: ") + pct + "%");
        volumeBarView.setProgress(pct / 100f);
    }

    private void updateTrackUi() {
        String title = MediaListenerService.currentTitle;
        String artist = MediaListenerService.currentArtist;
        String pkg = MediaListenerService.currentPlayerPkg;
        Bitmap cover = MediaListenerService.currentCoverBitmap;
        lastDisplayedTitle = title;
        lastDisplayedArtist = artist;
        lastDisplayedPkg = pkg;

        if (cover != lastDisplayedCover) {
            lastDisplayedCover = cover;
            if (cover != null) {
                try {
                    ivAlbumCover.setImageBitmap(getRoundedCornerBitmap(cover, 14));
                } catch (Exception e) {
                    ivAlbumCover.setImageResource(R.drawable.cover_placeholder);
                }
            } else {
                ivAlbumCover.setImageResource(R.drawable.cover_placeholder);
            }
        }

        if (!TextUtils.isEmpty(title)) {
            tvTrackTitle.setText(title);
            String sub = !TextUtils.isEmpty(artist) ? artist : tr("Неизвестный исполнитель", "Unknown artist");
            if (!TextUtils.isEmpty(pkg)) {
                sub += " • " + pkg;
            }
            tvTrackArtist.setText(sub);
        } else if (volumeController.isMusicActive()) {
            tvTrackTitle.setText(tr("Музыка играет (сессия скрыта)", "Music playing (session hidden)"));
            String err = MediaListenerService.lastErrorInfo;
            tvTrackArtist.setText(!TextUtils.isEmpty(err) ? err : tr("Выдайте «Доступ к уведомлениям»", "Grant Notification Access"));
        } else {
            tvTrackTitle.setText(tr("Нет активного трека", "No active track"));
            tvTrackArtist.setText(tr("Запустите музыку на телефоне", "Play music on your phone"));
        }

        updateProgressAndVolumeLive();
        updateManualButtonsUi();
        updateStateModeUi();
    }

    private void updateStateModeUi() {
        String pkg = MediaListenerService.currentPlayerPkg;
        boolean isAuto = MediaListenerService.isAutoStateMode(this, pkg);
        if (switchAutoState.isChecked() != isAuto) {
            switchAutoState.setChecked(isAuto);
        }
        if (isAuto) {
            layoutStateMode.setVisibility(View.GONE);
            return;
        }
        layoutStateMode.setVisibility(View.VISIBLE);
        if (TextUtils.isEmpty(pkg)) {
            tvStateAppPkg.setText(tr("Плеер: не активен", "Player: not active"));
        } else {
            tvStateAppPkg.setText(tr("Плеер: ", "Player: ") + pkg);
        }
        String mode = MediaListenerService.getStateModePref(this, pkg);
        btnPickStateMode.setText(tr("Режим: ", "Mode: ") + formatStateModeLabel(mode));
        boolean hasValuesConfig = MediaListenerService.STATE_MODE_MATCH.equals(mode)
                || MediaListenerService.STATE_MODE_MANUAL.equals(mode);
        btnConfigStateValues.setVisibility(hasValuesConfig ? View.VISIBLE : View.GONE);
    }

    private String formatStateModeLabel(String mode) {
        if (MediaListenerService.STATE_MODE_MATCH.equals(mode)) return tr("Совпадение", "Match");
        if (MediaListenerService.STATE_MODE_IMAGE.equals(mode)) return tr("Изображение", "Image");
        if (MediaListenerService.STATE_MODE_MANUAL.equals(mode)) return tr("Ручное", "Manual");
        if (MediaListenerService.STATE_MODE_RESET.equals(mode)) return tr("Сброс", "Reset");
        return tr("Значение", "Value");
    }

    private void showStateModePickerDialog() {
        final String pkg = MediaListenerService.currentPlayerPkg;
        final String currentMode = MediaListenerService.getStateModePref(this, pkg);
        final String[] modes = new String[]{
                MediaListenerService.STATE_MODE_VALUE,
                MediaListenerService.STATE_MODE_MATCH,
                MediaListenerService.STATE_MODE_IMAGE,
                MediaListenerService.STATE_MODE_MANUAL,
                MediaListenerService.STATE_MODE_RESET
        };

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * d);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        setRoundedBg(root, bgColor, 26 * d);

        TextView title = new TextView(this);
        title.setText(tr("Режим определения состояния", "State detection mode"));
        title.setTextColor(primaryTextColor);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        for (final String mode : modes) {
            boolean available = MediaListenerService.isStateModeAvailable(this, mode);
            boolean sel = mode.equals(currentMode);

            TextView item = new TextView(this);
            String label = formatStateModeLabel(mode);
            if (!available) {
                label += " (" + tr("недоступно", "unavailable") + ")";
            }
            item.setText(label);
            item.setTextSize(14);
            item.setTypeface(null, Typeface.BOLD);
            item.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
            styleExpressiveButton(item, sel ? accentColor : tonalColor, sel ? onAccentColor : onTonalColor, sel ? 12f : 20f);
            item.setEnabled(available);
            item.setAlpha(available ? 1.0f : 0.38f);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = (int) (8 * d);
            root.addView(item, lp);

            if (available) {
                item.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        MediaListenerService.setStateModePref(MainActivity.this, pkg, mode);
                        updateStateModeUi();
                        MiFitnessBridge.refreshLiveState(MainActivity.this, null);
                        dialog.dismiss();
                    }
                });
            }
        }

        scroll.addView(root);
        dialog.setContentView(scroll);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams wlp = win.getAttributes();
            wlp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            win.setAttributes(wlp);
        }
        dialog.show();
    }

    private void showStateValuesConfigDialog() {
        final String pkg = MediaListenerService.currentPlayerPkg;
        final String mode = MediaListenerService.getStateModePref(this, pkg);

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * d);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        setRoundedBg(root, bgColor, 26 * d);

        TextView title = new TextView(this);
        title.setText(tr("Значения нажатых кнопок (", "Active button values (") + formatStateModeLabel(mode) + ")");
        title.setTextColor(primaryTextColor);
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        // Like current value + input
        TextView lblLikeCur = new TextView(this);
        String curLike = MediaListenerService.getCurrentButtonValueSnapshot(this, mode, true);
        lblLikeCur.setText(tr("Лайк — текущее: ", "Like — current: ") + (TextUtils.isEmpty(curLike) ? "—" : curLike));
        lblLikeCur.setTextColor(secondaryTextColor);
        lblLikeCur.setTextSize(12);
        LinearLayout.LayoutParams lpTop = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpTop.topMargin = (int) (12 * d);
        root.addView(lblLikeCur, lpTop);

        final android.widget.EditText etLike = new android.widget.EditText(this);
        etLike.setHint(tr("Значение когда Лайк нажат", "Value when Like is active"));
        etLike.setText(MediaListenerService.getStateCustomValue(this, pkg, mode, true));
        etLike.setTextColor(primaryTextColor);
        etLike.setHintTextColor(dimTextColor);
        etLike.setTextSize(14);
        etLike.setPadding((int) (12 * d), (int) (10 * d), (int) (12 * d), (int) (10 * d));
        setRoundedBg(etLike, cardColor, 14 * d);
        LinearLayout.LayoutParams lpEd = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpEd.topMargin = (int) (6 * d);
        root.addView(etLike, lpEd);

        // Dislike current value + input
        TextView lblDislikeCur = new TextView(this);
        String curDislike = MediaListenerService.getCurrentButtonValueSnapshot(this, mode, false);
        lblDislikeCur.setText(tr("Дизлайк — текущее: ", "Dislike — current: ") + (TextUtils.isEmpty(curDislike) ? "—" : curDislike));
        lblDislikeCur.setTextColor(secondaryTextColor);
        lblDislikeCur.setTextSize(12);
        LinearLayout.LayoutParams lpTop2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpTop2.topMargin = (int) (14 * d);
        root.addView(lblDislikeCur, lpTop2);

        final android.widget.EditText etDislike = new android.widget.EditText(this);
        etDislike.setHint(tr("Значение когда Дизлайк нажат", "Value when Dislike is active"));
        etDislike.setText(MediaListenerService.getStateCustomValue(this, pkg, mode, false));
        etDislike.setTextColor(primaryTextColor);
        etDislike.setHintTextColor(dimTextColor);
        etDislike.setTextSize(14);
        etDislike.setPadding((int) (12 * d), (int) (10 * d), (int) (12 * d), (int) (10 * d));
        setRoundedBg(etDislike, cardColor, 14 * d);
        root.addView(etDislike, lpEd);

        Button btnSave = new Button(this);
        btnSave.setText(tr("Сохранить", "Save"));
        btnSave.setAllCaps(false);
        styleExpressiveButton(btnSave, accentColor, onAccentColor, 20f);
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (44 * d));
        lpSave.topMargin = (int) (16 * d);
        root.addView(btnSave, lpSave);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaListenerService.setStateCustomValue(MainActivity.this, pkg, mode, true, etLike.getText().toString().trim());
                MediaListenerService.setStateCustomValue(MainActivity.this, pkg, mode, false, etDislike.getText().toString().trim());
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
                dialog.dismiss();
            }
        });

        scroll.addView(root);
        dialog.setContentView(scroll);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams wlp = win.getAttributes();
            wlp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            win.setAttributes(wlp);
        }
        dialog.show();
    }

    private void updateManualButtonsUi() {
        boolean isAuto = MediaListenerService.isAutoButtonsMode(this);
        if (isAuto) {
            layoutManualButtons.setVisibility(View.GONE);
            return;
        }
        layoutManualButtons.setVisibility(View.VISIBLE);
        String pkg = MediaListenerService.currentPlayerPkg;
        if (TextUtils.isEmpty(pkg)) {
            tvManualAppPkg.setText(tr("Плеер: не активен", "Player: not active"));
            tvNoButtonsFound.setVisibility(View.VISIBLE);
            btnPickLike.setVisibility(View.GONE);
            btnPickDislike.setVisibility(View.GONE);
            return;
        }
        tvManualAppPkg.setText(tr("Плеер: ", "Player: ") + pkg);
        java.util.List<MediaListenerService.DiscoveredButton> buttons =
                MediaListenerService.getAvailableButtonsForCurrentPlayer(this);
        if (buttons.isEmpty()) {
            tvNoButtonsFound.setVisibility(View.VISIBLE);
            btnPickLike.setVisibility(View.GONE);
            btnPickDislike.setVisibility(View.GONE);
            return;
        }
        tvNoButtonsFound.setVisibility(View.GONE);
        btnPickLike.setVisibility(View.VISIBLE);
        btnPickDislike.setVisibility(View.VISIBLE);

        String likePref = MediaListenerService.getManualButtonPref(this, pkg, true);
        String dislikePref = MediaListenerService.getManualButtonPref(this, pkg, false);
        btnPickLike.setText(tr("Лайк: ", "Like: ") + formatButtonPref(likePref, buttons));
        btnPickDislike.setText(tr("Дизлайк: ", "Dislike: ") + formatButtonPref(dislikePref, buttons));
    }

    private String formatButtonPref(String id, java.util.List<MediaListenerService.DiscoveredButton> buttons) {
        if (TextUtils.isEmpty(id)) return tr("Не выбрано", "Not set");
        for (MediaListenerService.DiscoveredButton b : buttons) {
            if (id.equals(b.id)) return b.label;
        }
        if (id.startsWith("custom:")) return id.substring(7);
        if (id.startsWith("notif:")) return id.substring(6);
        return id;
    }

    private void showButtonPickerDialog(final boolean isLike) {
        final String pkg = MediaListenerService.currentPlayerPkg;
        if (TextUtils.isEmpty(pkg)) return;
        final java.util.List<MediaListenerService.DiscoveredButton> buttons =
                MediaListenerService.getAvailableButtonsForCurrentPlayer(this);

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * d);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        setRoundedBg(root, bgColor, 26 * d);

        TextView title = new TextView(this);
        title.setText(isLike ? tr("Выберите кнопку «Лайк»", "Select Like button") : tr("Выберите кнопку «Дизлайк»", "Select Dislike button"));
        title.setTextColor(primaryTextColor);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        String currentId = MediaListenerService.getManualButtonPref(this, pkg, isLike);
        for (final MediaListenerService.DiscoveredButton btn : buttons) {
            TextView item = new TextView(this);
            item.setText(btn.label);
            item.setTextSize(14);
            item.setTypeface(null, Typeface.BOLD);
            item.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
            boolean sel = btn.id.equals(currentId);
            styleExpressiveButton(item, sel ? accentColor : tonalColor, sel ? onAccentColor : onTonalColor, sel ? 12f : 20f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = (int) (8 * d);
            root.addView(item, lp);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MediaListenerService.setManualButtonPref(MainActivity.this, pkg, isLike, btn.id);
                    updateManualButtonsUi();
                    MiFitnessBridge.refreshLiveState(MainActivity.this, null);
                    dialog.dismiss();
                }
            });
        }

        TextView reset = new TextView(this);
        reset.setText(tr("Сбросить выбор", "Reset"));
        reset.setTextSize(13);
        reset.setGravity(Gravity.CENTER);
        reset.setTextColor(secondaryTextColor);
        reset.setPadding(0, (int) (12 * d), 0, (int) (4 * d));
        root.addView(reset);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaListenerService.setManualButtonPref(MainActivity.this, pkg, isLike, "");
                updateManualButtonsUi();
                MiFitnessBridge.refreshLiveState(MainActivity.this, null);
                dialog.dismiss();
            }
        });

        scroll.addView(root);
        dialog.setContentView(scroll);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams wlp = win.getAttributes();
            wlp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            win.setAttributes(wlp);
        }
        dialog.show();
    }

    private void updateHeadphoneStatus() {
        boolean enabled = XiaomiHeadphonesManager.isHeadphonesEnabled(this);
        boolean xposedActive = XiaomiHeadphonesManager.isXposedModuleActive();

        if (enabled && !xposedActive) {
            tvXposedWarning.setVisibility(View.VISIBLE);
        } else {
            tvXposedWarning.setVisibility(View.GONE);
        }

        if (!enabled) {
            tvHeadphoneStatus.setText(tr("Управление наушниками отключено", "Earbuds control disabled"));
            tvHeadphoneStatus.setTextColor(secondaryTextColor);
            tvAncModeStatus.setText(tr("На часах отображается только громкость", "Watch shows volume only"));
            updateProgressAndVolumeLive();
            return;
        }

        XiaomiHeadphonesManager mgr = MiFitnessBridge.currentXiaomiHeadphonesManager != null
                ? MiFitnessBridge.currentXiaomiHeadphonesManager
                : new XiaomiHeadphonesManager(this);
        BluetoothDevice dev = mgr.getConnectedXiaomiHeadphone();
        if (!xposedActive) {
            tvHeadphoneStatus.setText(tr("LSPosed не активен", "LSPosed not active"));
            tvHeadphoneStatus.setTextColor(warnRedColor);
        } else if (dev != null) {
            tvHeadphoneStatus.setText(tr("Активно • ", "Active • ") + dev.getName());
            tvHeadphoneStatus.setTextColor(okGreenColor);
        } else {
            tvHeadphoneStatus.setText(tr("Активно", "Active"));
            tvHeadphoneStatus.setTextColor(okGreenColor);
        }

        int mode = mgr.getCurrentAncMode();
        String modeStr = tr("Откл.", "Off");
        if (mode == XiaomiHeadphonesManager.MODE_ANC) modeStr = tr("Шумоподавление", "ANC");
        else if (mode == XiaomiHeadphonesManager.MODE_TRANSPARENCY) modeStr = tr("Прозрачность", "Transparency");
        String statusSuffix = !TextUtils.isEmpty(XiaomiHeadphonesManager.xposedBridgeStatus)
                ? (" • " + XiaomiHeadphonesManager.xposedBridgeStatus)
                : "";
        tvAncModeStatus.setText(tr("Режим с часов: ", "Watch ANC mode: ") + modeStr + statusSuffix);
        updateProgressAndVolumeLive();
        updateManualButtonsUi();
        updateStateModeUi();
    }

}

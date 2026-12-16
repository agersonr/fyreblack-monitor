package com.fyreblack.monitor;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AppOpsManager;
import android.app.Dialog;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.Process;
import android.os.storage.StorageManager;
import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.app.AlertDialog;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.animation.ObjectAnimator;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int ORANGE = Color.parseColor("#FF6A00");
    private static final int RED = Color.parseColor("#E63B00");
    private static final int YELLOW = Color.parseColor("#FFC400");
    private static final int GREEN = Color.parseColor("#4CAF50");

    // Cores do tema escolhido (preto FyreBlack ou branco), definidas em applyThemeColors().
    private int colorBg;
    private int colorCard;
    private int colorCardTop;
    private int colorCardEdge;
    private int colorText;
    private int colorGray;
    private int colorTrack;
    private int colorTabBg;
    private int colorTabStroke;

    private boolean whiteTheme;
    private String language = "pt";
    private Locale appLocale = Locale.forLanguageTag("pt-BR");
    private Resources localizedRes;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayDeque<Integer> signalHistory = new ArrayDeque<>();

    private TextView tempValue;
    private TextView tempStatus;
    private TextView tempMinMax;
    private TextView cpuTempValue;
    private TextView thermalStateValue;
    private TextView thermalHeadroomValue;
    private LinearLayout sensorsList;
    private LinearLayout zonesList;
    private SensorManager sensorManager;
    private final Map<String, Float> sensorValues = new LinkedHashMap<>();
    private final SensorEventListener temperatureListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (event.values.length > 0) {
                sensorValues.put(event.sensor.getName(), event.values[0]);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private BarView tempBar;

    private TextView batteryValue;
    private TextView batteryStatus;
    private TextView batteryHealth;
    private TextView batteryVoltage;
    private TextView batteryCurrent;
    private BarView batteryBar;

    private TextView wifiValue;
    private TextView wifiQuality;
    private TextView wifiBand;
    private TextView wifiLink;
    private TextView wifiSsid;
    private TextView wifiIp;
    private TextView historyLabel;
    private Button wifiPermissionButton;
    private BarView wifiBar;
    private SparklineView sparkline;

    private float minTemp = Float.MAX_VALUE;
    private float maxTemp = -Float.MAX_VALUE;

    private final LinearLayout[] tabButtons = new LinearLayout[5];
    private final TextView[] tabIcons = new TextView[5];
    private final TextView[] tabLabelsView = new TextView[5];
    private final LinearLayout[] pages = new LinearLayout[5];
    private ScrollView contentScroll;
    private int selectedTab = 0;
    private int updateTick = 0;

    private LinearLayout appsPermissionCard;
    private LinearLayout appsContent;
    private TextView foregroundName;
    private TextView foregroundDetail;
    private TextView screenTimeTotal;
    private LinearLayout topAppsList;
    private LinearLayout recentAppsList;
    private LinearLayout activeAppsList;
    private Button closeAllButton;
    private TextView cacheTotalValue;
    private TextView searchDiagnosticValue;
    private TextView gatewayValue;
    private TextView pingRouterValue;
    private TextView pingInternetValue;
    private TextView packetLossValue;
    private TextView jitterValue;
    private TextView downloadValue;
    private TextView uploadValue;
    private TextView networkStatus;
    private ProgressBar networkProgress;
    private TextView networkPercent;
    private LinearLayout lastTestCard;
    private Button scanButton;
    private TextView scanStatus;
    private TextView channelSuggestion;
    private LinearLayout scanList;
    private boolean scanInProgress = false;
    private final BroadcastReceiver scanReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showScanResults();
        }
    };
    private TextView lastTimeValue;
    private TextView lastGatewayValue;
    private TextView lastPingRouterValue;
    private TextView lastPingInternetValue;
    private TextView lastPacketLossValue;
    private TextView lastJitterValue;
    private TextView lastDownloadValue;
    private TextView lastUploadValue;
    private ObjectAnimator progressAnimator;
    private Button fullTestButton;
    private Button pingOnlyButton;
    private boolean networkTestRunning = false;
    private final Map<String, Long> cacheSizes = new LinkedHashMap<>();
    private long lastCacheQueryAt = 0;
    private final List<String> currentActivePackages = new ArrayList<>();
    // Aplicativos fechados pelo botão Fechar: pacote -> horário do clique.
    // Ficam fora da lista até abrirem de novo depois desse horário.
    private final Map<String, Long> closedAt = new LinkedHashMap<>();
    private final Map<String, Long> closingAt = new LinkedHashMap<>();

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            updateAll();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadSettings();
        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt("selectedTab", 0);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(colorBg);
        getWindow().setNavigationBarColor(colorBg);
        if (whiteTheme) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        setContentView(buildUi());
        if (!hasWifiPermission()) {
            requestPermissions(new String[]{wifiPermission()}, 1);
        }
        handler.postDelayed(() -> checkForUpdate(false), 2500);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selectedTab", selectedTab);
    }

    // --------------------------------------------------------- Configurações

    private SharedPreferences settings() {
        return getSharedPreferences("fyreblack_settings", Context.MODE_PRIVATE);
    }

    private void loadSettings() {
        SharedPreferences prefs = settings();
        whiteTheme = "white".equals(prefs.getString("theme", "black"));
        language = prefs.getString("language", "pt");
        if ("en".equals(language)) {
            appLocale = Locale.forLanguageTag("en-US");
        } else if ("es".equals(language)) {
            appLocale = Locale.forLanguageTag("es-ES");
        } else {
            language = "pt";
            appLocale = Locale.forLanguageTag("pt-BR");
        }
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(appLocale);
        localizedRes = createConfigurationContext(config).getResources();
        loadClosedApps();
        applyThemeColors();
    }

    private void applyThemeColors() {
        if (whiteTheme) {
            colorBg = Color.parseColor("#F7F2EB");
            colorCard = Color.parseColor("#FFFFFF");
            colorCardTop = Color.parseColor("#FFFFFF");
            colorCardEdge = Color.parseColor("#E7D8C6");
            colorText = Color.parseColor("#171310");
            colorGray = Color.parseColor("#655D55");
            colorTrack = Color.parseColor("#E9DED2");
            colorTabBg = Color.parseColor("#FFFFFF");
            colorTabStroke = Color.parseColor("#E0D0BE");
        } else {
            colorBg = Color.parseColor("#050505");
            colorCard = Color.parseColor("#141414");
            colorCardTop = Color.parseColor("#1A1A1A");
            colorCardEdge = Color.parseColor("#3A1C00");
            colorText = Color.parseColor("#F5F5F5");
            colorGray = Color.parseColor("#A8A8A8");
            colorTrack = Color.parseColor("#2A2A2A");
            colorTabBg = Color.parseColor("#1A1A1A");
            colorTabStroke = Color.parseColor("#333333");
        }
    }

    /** Texto no idioma escolhido nas configurações. */
    private String s(int resId, Object... args) {
        return localizedRes.getString(resId, args);
    }

    private void saveSetting(String key, String value) {
        settings().edit().putString(key, value).apply();
        recreate();
    }

    private void showSettings() {
        Dialog dialog = new Dialog(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(colorCard);
        boxBg.setCornerRadius(dp(20));
        boxBg.setStroke(dp(1), colorCardEdge);
        box.setBackground(boxBg);

        TextView title = text(s(R.string.settings), 22, colorText, true);
        box.addView(title);

        TextView themeLabel = sectionLabel(s(R.string.settings_theme).toUpperCase(appLocale));
        LinearLayout.LayoutParams themeLabelParams = wrapParams();
        themeLabelParams.topMargin = dp(18);
        themeLabelParams.bottomMargin = dp(8);
        box.addView(themeLabel, themeLabelParams);
        box.addView(optionButton(s(R.string.theme_black), !whiteTheme,
                () -> saveSetting("theme", "black")));
        box.addView(optionButton(s(R.string.theme_white), whiteTheme,
                () -> saveSetting("theme", "white")));

        TextView languageLabel = sectionLabel(s(R.string.settings_language).toUpperCase(appLocale));
        LinearLayout.LayoutParams languageLabelParams = wrapParams();
        languageLabelParams.topMargin = dp(18);
        languageLabelParams.bottomMargin = dp(8);
        box.addView(languageLabel, languageLabelParams);
        box.addView(optionButton("Português", "pt".equals(language),
                () -> saveSetting("language", "pt")));
        box.addView(optionButton("English", "en".equals(language),
                () -> saveSetting("language", "en")));
        box.addView(optionButton("Español", "es".equals(language),
                () -> saveSetting("language", "es")));

        TextView versionLabel = sectionLabel(
                s(R.string.current_version, currentVersionName()));
        LinearLayout.LayoutParams versionParams = wrapParams();
        versionParams.topMargin = dp(18);
        versionParams.bottomMargin = dp(8);
        box.addView(versionLabel, versionParams);
        box.addView(optionButton(s(R.string.check_update), false, () -> {
            dialog.dismiss();
            checkForUpdate(true);
        }));

        Button close = new Button(this);
        close.setText(s(R.string.close));
        close.setTextColor(ORANGE);
        close.setTextSize(15);
        close.setAllCaps(false);
        close.setBackgroundColor(Color.TRANSPARENT);
        close.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams closeParams = wrapParams();
        closeParams.topMargin = dp(12);
        box.addView(close, closeParams);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private Button optionButton(String label, boolean selected, Runnable action) {
        Button button = new Button(this);
        button.setText((selected ? "●  " : "○  ") + label);
        button.setTextColor(selected ? ORANGE : colorText);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorBg);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), selected ? ORANGE : colorTabStroke);
        button.setBackground(bg);
        button.setOnClickListener(v -> {
            if (!selected) {
                action.run();
            }
        });
        LinearLayout.LayoutParams params = wrapParams();
        params.bottomMargin = dp(8);
        button.setLayoutParams(params);
        return button;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        updateAll();
        if (requestCode == 2 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startWifiScan();
        }
    }

    private String wifiPermission() {
        return Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.NEARBY_WIFI_DEVICES
                : Manifest.permission.ACCESS_FINE_LOCATION;
    }

    private boolean hasWifiPermission() {
        return checkSelfPermission(wifiPermission()) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            registerReceiver(scanReceiver,
                    new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));
        } catch (RuntimeException ignored) {
        }
        registerTemperatureSensors();
        handler.removeCallbacks(updater);
        handler.post(updater);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(scanReceiver);
        } catch (RuntimeException ignored) {
        }
        if (sensorManager != null) {
            sensorManager.unregisterListener(temperatureListener);
        }
        handler.removeCallbacks(updater);
    }

    // ------------------------------------------------------------------ UI

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(18), dp(18), dp(18), 0);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cabeçalho: ícone do lobo, nome do aplicativo e botões alinhados.
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(titleRow, wrapParams());

        ImageView wolfIcon = new ImageView(this);
        wolfIcon.setImageResource(R.drawable.wolf_icon);
        wolfIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        wolfIcon.setContentDescription(s(R.string.subtitle));
        titleRow.addView(wolfIcon, new LinearLayout.LayoutParams(dp(58), dp(58)));

        TextView title = text(s(R.string.subtitle), 22, colorText, true);
        title.setSingleLine(true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.leftMargin = dp(12);
        titleRow.addView(title, titleParams);

        Button refresh = headerButton("↻", s(R.string.refresh));
        refresh.setOnClickListener(v -> {
            v.animate().rotationBy(360f).setDuration(500).start();
            updateTick = 0;
            lastCacheQueryAt = 0;
            updateAll();
            Toast.makeText(this, s(R.string.refreshed), Toast.LENGTH_SHORT).show();
        });
        titleRow.addView(refresh, new LinearLayout.LayoutParams(dp(48), dp(48)));

        Button gear = headerButton("⚙", s(R.string.settings));
        gear.setOnClickListener(v -> showSettings());
        titleRow.addView(gear, new LinearLayout.LayoutParams(dp(48), dp(48)));

        View flameLine = new View(this);
        GradientDrawable line = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{RED, ORANGE, YELLOW, Color.TRANSPARENT});
        line.setCornerRadius(dp(2));
        flameLine.setBackground(line);
        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
        lineParams.topMargin = dp(14);
        lineParams.bottomMargin = dp(16);
        header.addView(flameLine, lineParams);

        // Abas: Temperatura | Bateria | Wi-Fi
        // Navegação inferior fixa: as 5 abas sempre visíveis.
        LinearLayout bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setBackgroundColor(colorCard);
        bottomNav.setPadding(dp(6), dp(8), dp(6), dp(10));
        bottomNav.setElevation(dp(8));
        String[] tabLabels = {s(R.string.nav_temp), s(R.string.tab_battery),
                s(R.string.tab_wifi), s(R.string.nav_apps), s(R.string.tab_network)};
        String[] tabSymbols = {"°C", "▭", "≋", "▦", "◎"};
        for (int i = 0; i < tabLabels.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setClickable(true);
            item.setFocusable(true);
            item.setOnClickListener(v -> selectTab(index));
            TextView icon = text(tabSymbols[i], 15, ORANGE, true);
            icon.setGravity(Gravity.CENTER);
            item.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(32)));
            TextView label = text(tabLabels[i], 11, colorGray, true);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            LinearLayout.LayoutParams labelParams = wrapParams();
            labelParams.topMargin = dp(3);
            item.addView(label, labelParams);
            bottomNav.addView(item, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tabButtons[i] = item;
            tabIcons[i] = icon;
            tabLabelsView[i] = label;
        }

        contentScroll = new ScrollView(this);
        contentScroll.setBackgroundColor(colorBg);
        contentScroll.setFillViewport(true);
        root.addView(contentScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(bottomNav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(2), dp(18), dp(28));
        contentScroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < pages.length; i++) {
            pages[i] = new LinearLayout(this);
            pages[i].setOrientation(LinearLayout.VERTICAL);
            content.addView(pages[i], new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Aba Temperatura
        LinearLayout tempCard = card(pages[0]);
        tempCard.addView(sectionLabel(s(R.string.battery_temperature)));
        tempValue = bigValue(s(R.string.temp_placeholder));
        tempCard.addView(tempValue);
        tempStatus = text(s(R.string.reading_sensor), 15, colorGray, false);
        tempCard.addView(tempStatus);
        tempBar = new BarView(this);
        tempCard.addView(tempBar, barParams());
        tempMinMax = text(s(R.string.session_min_max_empty), 13, colorGray, false);
        tempCard.addView(tempMinMax);
        cpuTempValue = text(s(R.string.cpu_checking), 13, colorGray, false);
        LinearLayout.LayoutParams cpuParams = wrapParams();
        cpuParams.topMargin = dp(6);
        tempCard.addView(cpuTempValue, cpuParams);

        LinearLayout otherTempCard = card(pages[0]);
        otherTempCard.addView(sectionLabel(s(R.string.other_temperatures)));
        thermalStateValue = row(otherTempCard, s(R.string.thermal_state));
        thermalHeadroomValue = row(otherTempCard, s(R.string.thermal_headroom));
        TextView headroomNote = text(s(R.string.thermal_headroom_note), 12, colorGray, false);
        LinearLayout.LayoutParams headroomNoteParams = wrapParams();
        headroomNoteParams.topMargin = dp(6);
        otherTempCard.addView(headroomNote, headroomNoteParams);

        TextView sensorsLabel = sectionLabel(s(R.string.device_sensors).toUpperCase(appLocale));
        LinearLayout.LayoutParams sensorsLabelParams = wrapParams();
        sensorsLabelParams.topMargin = dp(16);
        otherTempCard.addView(sensorsLabel, sensorsLabelParams);
        sensorsList = new LinearLayout(this);
        sensorsList.setOrientation(LinearLayout.VERTICAL);
        otherTempCard.addView(sensorsList, wrapParams());

        TextView zonesLabel = sectionLabel(s(R.string.thermal_zones).toUpperCase(appLocale));
        LinearLayout.LayoutParams zonesLabelParams = wrapParams();
        zonesLabelParams.topMargin = dp(16);
        otherTempCard.addView(zonesLabel, zonesLabelParams);
        zonesList = new LinearLayout(this);
        zonesList.setOrientation(LinearLayout.VERTICAL);
        otherTempCard.addView(zonesList, wrapParams());

        LinearLayout tempGuide = card(pages[0]);
        tempGuide.addView(sectionLabel(s(R.string.temp_guide_title)));
        TextView tempGuideText = text(
                s(R.string.temp_guide),
                14, colorGray, false);
        tempGuideText.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams guideParams = wrapParams();
        guideParams.topMargin = dp(10);
        tempGuide.addView(tempGuideText, guideParams);

        // Aba Bateria
        LinearLayout batteryCard = card(pages[1]);
        batteryCard.addView(sectionLabel(s(R.string.battery)));
        batteryValue = bigValue("--%");
        batteryCard.addView(batteryValue);
        batteryStatus = text(s(R.string.reading_battery), 15, colorGray, false);
        batteryCard.addView(batteryStatus);
        batteryBar = new BarView(this);
        batteryCard.addView(batteryBar, barParams());
        batteryHealth = row(batteryCard, s(R.string.health));
        batteryVoltage = row(batteryCard, s(R.string.voltage));
        batteryCurrent = row(batteryCard, s(R.string.current));

        LinearLayout batteryGuide = card(pages[1]);
        batteryGuide.addView(sectionLabel(s(R.string.battery_guide_title)));
        TextView batteryGuideText = text(
                s(R.string.battery_guide),
                14, colorGray, false);
        batteryGuideText.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams batteryGuideParams = wrapParams();
        batteryGuideParams.topMargin = dp(10);
        batteryGuide.addView(batteryGuideText, batteryGuideParams);

        // Aba Wi-Fi
        LinearLayout wifiCard = card(pages[2]);
        wifiCard.addView(sectionLabel(s(R.string.wifi_live)));
        wifiValue = bigValue("-- dBm");
        wifiCard.addView(wifiValue);
        wifiQuality = text(s(R.string.reading_signal), 15, colorGray, false);
        wifiCard.addView(wifiQuality);
        wifiBar = new BarView(this);
        wifiCard.addView(wifiBar, barParams());
        wifiBand = row(wifiCard, s(R.string.band_channel));
        wifiLink = row(wifiCard, s(R.string.link_speed));
        wifiSsid = row(wifiCard, s(R.string.network));
        wifiIp = row(wifiCard, s(R.string.phone_ip));

        wifiPermissionButton = new Button(this);
        wifiPermissionButton.setText(s(R.string.allow_wifi_reading));
        wifiPermissionButton.setTextColor(ORANGE);
        wifiPermissionButton.setTextSize(15);
        wifiPermissionButton.setAllCaps(false);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(Color.TRANSPARENT);
        buttonBg.setCornerRadius(dp(12));
        buttonBg.setStroke(dp(1), ORANGE);
        wifiPermissionButton.setBackground(buttonBg);
        wifiPermissionButton.setVisibility(View.GONE);
        wifiPermissionButton.setOnClickListener(v -> {
            if (shouldShowRequestPermissionRationale(wifiPermission())) {
                requestPermissions(new String[]{wifiPermission()}, 1);
            } else {
                // Permissão negada de vez: abre as configurações do aplicativo.
                Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(settings);
            }
        });
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = dp(14);
        wifiCard.addView(wifiPermissionButton, buttonParams);

        // Card: histórico, dentro da aba Wi-Fi
        LinearLayout historyCard = card(pages[2]);
        historyCard.addView(sectionLabel(s(R.string.signal_history)));
        sparkline = new SparklineView(this);
        LinearLayout.LayoutParams sparkParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(110));
        sparkParams.topMargin = dp(8);
        historyCard.addView(sparkline, sparkParams);
        historyLabel = text(s(R.string.collecting_samples), 13, colorGray, false);
        LinearLayout.LayoutParams histParams = wrapParams();
        histParams.topMargin = dp(8);
        historyCard.addView(historyLabel, histParams);

        // Card: scanner de redes, dentro da aba Wi-Fi
        LinearLayout scannerCard = card(pages[2]);
        scannerCard.addView(sectionLabel(s(R.string.wifi_scanner)));
        channelSuggestion = text("", 14, ORANGE, true);
        LinearLayout.LayoutParams suggestionParams = wrapParams();
        suggestionParams.topMargin = dp(10);
        scannerCard.addView(channelSuggestion, suggestionParams);
        scanStatus = text("", 13, colorGray, false);
        LinearLayout.LayoutParams scanStatusParams = wrapParams();
        scanStatusParams.topMargin = dp(6);
        scannerCard.addView(scanStatus, scanStatusParams);
        scanButton = networkButton(s(R.string.scan_networks), true);
        scanButton.setOnClickListener(v -> startWifiScan());
        LinearLayout.LayoutParams scanButtonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        scanButtonParams.topMargin = dp(12);
        scannerCard.addView(scanButton, scanButtonParams);
        scanList = new LinearLayout(this);
        scanList.setOrientation(LinearLayout.VERTICAL);
        scannerCard.addView(scanList, wrapParams());

        // Aba Aplicativos
        appsPermissionCard = card(pages[3]);
        appsPermissionCard.addView(sectionLabel(s(R.string.usage_permission_title)));
        TextView permissionText = text(s(R.string.usage_permission_text), 14, colorGray, false);
        permissionText.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams permissionTextParams = wrapParams();
        permissionTextParams.topMargin = dp(10);
        appsPermissionCard.addView(permissionText, permissionTextParams);
        Button usageButton = new Button(this);
        usageButton.setText(s(R.string.allow_usage_access));
        usageButton.setTextColor(ORANGE);
        usageButton.setTextSize(15);
        usageButton.setAllCaps(false);
        GradientDrawable usageButtonBg = new GradientDrawable();
        usageButtonBg.setColor(Color.TRANSPARENT);
        usageButtonBg.setCornerRadius(dp(12));
        usageButtonBg.setStroke(dp(1), ORANGE);
        usageButton.setBackground(usageButtonBg);
        usageButton.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        LinearLayout.LayoutParams usageButtonParams = wrapParams();
        usageButtonParams.topMargin = dp(14);
        appsPermissionCard.addView(usageButton, usageButtonParams);

        appsContent = new LinearLayout(this);
        appsContent.setOrientation(LinearLayout.VERTICAL);
        pages[3].addView(appsContent, wrapParams());

        LinearLayout foregroundCard = card(appsContent);
        foregroundCard.addView(sectionLabel(s(R.string.foreground_app)));
        foregroundName = bigValue(s(R.string.checking_apps));
        foregroundName.setTextSize(30);
        foregroundCard.addView(foregroundName);
        foregroundDetail = text("", 14, colorGray, false);
        foregroundCard.addView(foregroundDetail);

        LinearLayout activeCard = card(appsContent);
        activeCard.addView(sectionLabel(s(R.string.active_apps)));
        TextView activeNote = text(s(R.string.active_apps_note), 13, colorGray, false);
        activeNote.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams activeNoteParams = wrapParams();
        activeNoteParams.topMargin = dp(8);
        activeCard.addView(activeNote, activeNoteParams);
        closeAllButton = new Button(this);
        closeAllButton.setText(s(R.string.close_all));
        closeAllButton.setTextSize(15);
        closeAllButton.setTypeface(Typeface.DEFAULT_BOLD);
        closeAllButton.setTextColor(ORANGE);
        closeAllButton.setAllCaps(false);
        GradientDrawable closeAllBg = new GradientDrawable();
        closeAllBg.setColor(Color.TRANSPARENT);
        closeAllBg.setCornerRadius(dp(12));
        closeAllBg.setStroke(dp(1), ORANGE);
        closeAllButton.setBackground(closeAllBg);
        closeAllButton.setOnClickListener(v -> showCloseAllDialog());
        LinearLayout.LayoutParams closeAllParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        closeAllParams.topMargin = dp(14);
        activeCard.addView(closeAllButton, closeAllParams);
        cacheTotalValue = text("", 13, colorGray, false);
        LinearLayout.LayoutParams cacheTotalParams = wrapParams();
        cacheTotalParams.topMargin = dp(10);
        activeCard.addView(cacheTotalValue, cacheTotalParams);
        searchDiagnosticValue = text("", 12, colorGray, false);
        LinearLayout.LayoutParams diagnosticParams = wrapParams();
        diagnosticParams.topMargin = dp(4);
        activeCard.addView(searchDiagnosticValue, diagnosticParams);
        activeAppsList = new LinearLayout(this);
        activeAppsList.setOrientation(LinearLayout.VERTICAL);
        activeCard.addView(activeAppsList, wrapParams());

        LinearLayout screenTimeCard = card(appsContent);
        screenTimeCard.addView(sectionLabel(s(R.string.screen_time_today)));
        screenTimeTotal = text("", 15, colorText, true);
        LinearLayout.LayoutParams screenTotalParams = wrapParams();
        screenTotalParams.topMargin = dp(8);
        screenTotalParams.bottomMargin = dp(4);
        screenTimeCard.addView(screenTimeTotal, screenTotalParams);
        topAppsList = new LinearLayout(this);
        topAppsList.setOrientation(LinearLayout.VERTICAL);
        screenTimeCard.addView(topAppsList, wrapParams());

        LinearLayout recentCard = card(appsContent);
        recentCard.addView(sectionLabel(s(R.string.recently_opened)));
        recentAppsList = new LinearLayout(this);
        recentAppsList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams recentParams = wrapParams();
        recentParams.topMargin = dp(6);
        recentCard.addView(recentAppsList, recentParams);

        // Aba Rede: testes de ping e velocidade
        LinearLayout networkCard = card(pages[4]);
        networkCard.addView(sectionLabel(s(R.string.network_tests)));
        gatewayValue = row(networkCard, s(R.string.gateway));
        pingRouterValue = row(networkCard, s(R.string.ping_router));
        pingInternetValue = row(networkCard, s(R.string.ping_internet));
        packetLossValue = row(networkCard, s(R.string.packet_loss));
        jitterValue = row(networkCard, s(R.string.jitter));
        downloadValue = row(networkCard, s(R.string.download));
        uploadValue = row(networkCard, s(R.string.upload));
        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setOrientation(LinearLayout.HORIZONTAL);
        progressRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams progressRowParams = wrapParams();
        progressRowParams.topMargin = dp(16);
        networkCard.addView(progressRow, progressRowParams);
        networkProgress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        networkProgress.setMax(100);
        networkProgress.setProgress(0);
        networkProgress.setProgressTintList(
                android.content.res.ColorStateList.valueOf(ORANGE));
        networkProgress.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(colorTrack));
        progressRow.addView(networkProgress, new LinearLayout.LayoutParams(
                0, dp(10), 1f));
        networkPercent = text("0%", 15, ORANGE, true);
        LinearLayout.LayoutParams percentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        percentParams.leftMargin = dp(12);
        progressRow.addView(networkPercent, percentParams);
        networkStatus = text("", 13, colorGray, false);
        LinearLayout.LayoutParams networkStatusParams = wrapParams();
        networkStatusParams.topMargin = dp(12);
        networkCard.addView(networkStatus, networkStatusParams);
        fullTestButton = networkButton(s(R.string.run_full_test), true);
        fullTestButton.setOnClickListener(v -> runNetworkTest(true));
        LinearLayout.LayoutParams fullParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        fullParams.topMargin = dp(14);
        networkCard.addView(fullTestButton, fullParams);
        pingOnlyButton = networkButton(s(R.string.run_ping_only), false);
        pingOnlyButton.setOnClickListener(v -> runNetworkTest(false));
        LinearLayout.LayoutParams pingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        pingParams.topMargin = dp(10);
        networkCard.addView(pingOnlyButton, pingParams);
        TextView networkNote = text(s(R.string.network_note), 12, colorGray, false);
        networkNote.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams networkNoteParams = wrapParams();
        networkNoteParams.topMargin = dp(12);
        networkCard.addView(networkNote, networkNoteParams);
        lastTestCard = card(pages[4]);
        lastTestCard.addView(sectionLabel(s(R.string.last_test_card)));
        lastTimeValue = row(lastTestCard, s(R.string.test_time));
        lastGatewayValue = row(lastTestCard, s(R.string.gateway));
        lastPingRouterValue = row(lastTestCard, s(R.string.ping_router));
        lastPingInternetValue = row(lastTestCard, s(R.string.ping_internet));
        lastPacketLossValue = row(lastTestCard, s(R.string.packet_loss));
        lastJitterValue = row(lastTestCard, s(R.string.jitter));
        lastDownloadValue = row(lastTestCard, s(R.string.download));
        lastUploadValue = row(lastTestCard, s(R.string.upload));
        loadLastTestCard();

        TextView footer = text(
                s(R.string.footer),
                12, colorGray, false);
        LinearLayout.LayoutParams footerParams = wrapParams();
        footerParams.topMargin = dp(6);
        content.addView(footer, footerParams);

        selectTab(selectedTab);
        return root;
    }

    private void selectTab(int index) {
        selectedTab = index;
        for (int i = 0; i < pages.length; i++) {
            boolean active = i == index;
            pages[i].setVisibility(active ? View.VISIBLE : View.GONE);
            GradientDrawable bg;
            if (active) {
                bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{RED, ORANGE});
                tabIcons[i].setTextColor(Color.parseColor("#140800"));
                tabLabelsView[i].setTextColor(ORANGE);
            } else {
                bg = new GradientDrawable();
                bg.setColor(Color.TRANSPARENT);
                tabIcons[i].setTextColor(colorGray);
                tabLabelsView[i].setTextColor(colorGray);
            }
            bg.setCornerRadius(dp(16));
            tabIcons[i].setBackground(bg);
        }
        if (contentScroll != null) {
            contentScroll.scrollTo(0, 0);
        }
        if (index == 3 && foregroundName != null) {
            updateApps();
        }
    }

    private Button headerButton(String symbol, String description) {
        Button button = new Button(this);
        button.setText(symbol);
        button.setTextSize(25);
        button.setTextColor(ORANGE);
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(description);
        return button;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{colorCardTop, colorCard});
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), colorCardEdge);
        card.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        parent.addView(card, params);
        return card;
    }

    private TextView sectionLabel(String label) {
        TextView view = text(label, 12, ORANGE, true);
        view.setLetterSpacing(0.14f);
        return view;
    }

    private TextView bigValue(String initial) {
        TextView view = text(initial, 44, colorText, true);
        view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        LinearLayout.LayoutParams params = wrapParams();
        params.topMargin = dp(4);
        view.setLayoutParams(params);
        return view;
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    /** Linha "rótulo ......... valor"; devolve o TextView do valor. */
    private TextView row(LinearLayout parent, String label) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(7);
        parent.addView(line, params);

        TextView labelView = text(label, 14, colorGray, false);
        line.addView(labelView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueView = text("--", 14, colorText, true);
        valueView.setGravity(Gravity.END);
        line.addView(valueView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return valueView;
    }

    private LinearLayout.LayoutParams wrapParams() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams barParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        params.topMargin = dp(12);
        params.bottomMargin = dp(12);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------- Leituras

    private void updateAll() {
        updateBattery();
        updateWifi();
        if (updateTick % 5 == 0) {
            updateApps();
            try {
                updateOtherTemperatures();
            } catch (RuntimeException ignored) {
                // Nunca derrubar o aplicativo por uma leitura térmica.
            }
        }
        updateTick++;
    }


    private void registerTemperatureSensors() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) {
            return;
        }
        try {
            for (Sensor sensor : temperatureSensors()) {
                sensorManager.registerListener(temperatureListener, sensor,
                        SensorManager.SENSOR_DELAY_NORMAL);
            }
        } catch (RuntimeException ignored) {
            // Alguns aparelhos falham ao registrar sensores de temperatura.
        }
    }

    private List<Sensor> temperatureSensors() {
        List<Sensor> result = new ArrayList<>();
        if (sensorManager == null) {
            sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        }
        if (sensorManager == null) {
            return result;
        }
        result.addAll(sensorManager.getSensorList(Sensor.TYPE_AMBIENT_TEMPERATURE));
        // Tipo antigo de temperatura do aparelho, ainda presente em alguns modelos.
        result.addAll(sensorManager.getSensorList(7));
        return result;
    }

    private void updateOtherTemperatures() {
        if (thermalStateValue == null) {
            return;
        }
        PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
        int thermalStatus = -1;
        if (power != null && Build.VERSION.SDK_INT >= 29) {
            try {
                thermalStatus = power.getCurrentThermalStatus();
            } catch (RuntimeException ignored) {
                thermalStatus = -1;
            }
        }
        if (thermalStatus >= 0) {
            int status = thermalStatus;
            thermalStateValue.setText(thermalStatusText(status));
            thermalStateValue.setTextColor(status <= PowerManager.THERMAL_STATUS_LIGHT
                    ? GREEN : status <= PowerManager.THERMAL_STATUS_MODERATE
                    ? YELLOW : RED);
        } else {
            thermalStateValue.setText(s(R.string.thermal_unknown));
        }
        float headroom = Float.NaN;
        if (power != null && Build.VERSION.SDK_INT >= 30) {
            try {
                headroom = power.getThermalHeadroom(0);
            } catch (RuntimeException ignored) {
                headroom = Float.NaN;
            }
        }
        if (true) {
            if (!Float.isNaN(headroom)) {
                thermalHeadroomValue.setText(String.format(appLocale, "%.0f%%",
                        Math.max(0f, headroom) * 100f));
            } else {
                thermalHeadroomValue.setText(s(R.string.thermal_unknown));
            }
        } else {
            thermalHeadroomValue.setText(s(R.string.thermal_unknown));
        }

        sensorsList.removeAllViews();
        List<Sensor> sensors = temperatureSensors();
        if (sensors.isEmpty()) {
            sensorsList.addView(noteText(s(R.string.no_temp_sensors)));
        } else {
            for (Sensor sensor : sensors) {
                Float value = sensorValues.get(sensor.getName());
                addValueRow(sensorsList, sensor.getName(), value == null
                        ? "--" : String.format(appLocale, "%.1f °C", value));
            }
        }

        zonesList.removeAllViews();
        List<String[]> zones = readableThermalZones();
        if (zones.isEmpty()) {
            zonesList.addView(noteText(s(R.string.no_thermal_zones)));
        } else {
            int shown = 0;
            for (String[] zone : zones) {
                if (shown >= 12) {
                    break;
                }
                addValueRow(zonesList, zone[0], zone[1]);
                shown++;
            }
        }
    }

    private String thermalStatusText(int status) {
        switch (status) {
            case PowerManager.THERMAL_STATUS_NONE:
                return s(R.string.thermal_none);
            case PowerManager.THERMAL_STATUS_LIGHT:
                return s(R.string.thermal_light);
            case PowerManager.THERMAL_STATUS_MODERATE:
                return s(R.string.thermal_moderate);
            case PowerManager.THERMAL_STATUS_SEVERE:
                return s(R.string.thermal_severe);
            case PowerManager.THERMAL_STATUS_CRITICAL:
                return s(R.string.thermal_critical);
            case PowerManager.THERMAL_STATUS_EMERGENCY:
                return s(R.string.thermal_emergency);
            case PowerManager.THERMAL_STATUS_SHUTDOWN:
                return s(R.string.thermal_shutdown);
            default:
                return s(R.string.thermal_unknown);
        }
    }

    private TextView noteText(String value) {
        TextView view = text(value, 13, colorGray, false);
        view.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams params = wrapParams();
        params.topMargin = dp(8);
        view.setLayoutParams(params);
        return view;
    }

    private void addValueRow(LinearLayout parent, String label, String value) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = wrapParams();
        params.topMargin = dp(7);
        parent.addView(line, params);
        TextView labelView = text(label, 13, colorGray, false);
        labelView.setSingleLine(true);
        labelView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        line.addView(labelView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = text(value, 13, colorText, true);
        valueView.setGravity(Gravity.END);
        line.addView(valueView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Zonas térmicas e sensores hwmon que o sistema deixa ler, da mais quente para a mais fria. */
    private List<String[]> readableThermalZones() {
        List<String[]> result = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            File zone = new File("/sys/class/thermal/thermal_zone" + i);
            if (!zone.exists()) {
                continue;
            }
            String type = readFirstLine(new File(zone, "type"));
            Float temp = parseTemperature(readFirstLine(new File(zone, "temp")));
            if (type != null && temp != null) {
                result.add(new String[]{type.trim(),
                        String.format(appLocale, "%.1f °C", temp), String.valueOf(temp)});
            }
        }
        for (int i = 0; i < 20; i++) {
            File hwmon = new File("/sys/class/hwmon/hwmon" + i);
            if (!hwmon.exists()) {
                continue;
            }
            String name = readFirstLine(new File(hwmon, "name"));
            for (int j = 1; j <= 10; j++) {
                Float temp = parseTemperature(
                        readFirstLine(new File(hwmon, "temp" + j + "_input")));
                if (temp == null) {
                    continue;
                }
                String label = readFirstLine(new File(hwmon, "temp" + j + "_label"));
                String zoneName = (name != null ? name.trim() : "hwmon" + i)
                        + (label != null ? " " + label.trim() : " temp" + j);
                result.add(new String[]{zoneName,
                        String.format(appLocale, "%.1f °C", temp), String.valueOf(temp)});
            }
        }
        Collections.sort(result, (a, b) -> Float.compare(
                Float.parseFloat(b[2]), Float.parseFloat(a[2])));
        return result;
    }

    private Float parseTemperature(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            float value = Float.parseFloat(raw.trim());
            if (value > 1000f) {
                value /= 1000f;
            } else if (value > 200f) {
                value /= 10f;
            }
            return value >= -20f && value <= 150f ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }



    private void loadLastTestCard() {
        String saved = settings().getString("lastNetworkTestData", "");
        if (saved == null || saved.isEmpty() || lastTestCard == null) {
            if (lastTestCard != null) {
                lastTestCard.setVisibility(View.GONE);
            }
            return;
        }
        String[] parts = saved.split(";", -1);
        if (parts.length < 8) {
            lastTestCard.setVisibility(View.GONE);
            return;
        }
        lastTestCard.setVisibility(View.VISIBLE);
        lastTimeValue.setText(parts[0]);
        lastGatewayValue.setText(parts[1].isEmpty() ? s(R.string.no_gateway) : parts[1]);
        lastPingRouterValue.setText(formatMs(parts[2]));
        lastPingInternetValue.setText(formatMs(parts[3]));
        lastPacketLossValue.setText(formatLoss(parts[4]));
        lastJitterValue.setText(formatMs(parts[5]));
        lastDownloadValue.setText(formatMbps(parts[6]));
        lastUploadValue.setText(formatMbps(parts[7]));
    }

    private String formatMs(String raw) {
        try {
            double value = Double.parseDouble(raw);
            return value >= 0 ? String.format(appLocale, "%.1f ms", value) : "--";
        } catch (NumberFormatException e) {
            return "--";
        }
    }

    private String formatLoss(String raw) {
        try {
            double value = Double.parseDouble(raw);
            return value >= 0 ? String.format(appLocale, "%.0f%%", value) : "--";
        } catch (NumberFormatException e) {
            return "--";
        }
    }

    private String formatMbps(String raw) {
        try {
            double value = Double.parseDouble(raw);
            return value >= 0 ? String.format(appLocale, "%.1f Mbps", value) : "--";
        } catch (NumberFormatException e) {
            return "--";
        }
    }

    private Button networkButton(String label, boolean filled) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        if (filled) {
            bg.setColor(ORANGE);
            button.setTextColor(Color.BLACK);
        } else {
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(dp(1), ORANGE);
            button.setTextColor(ORANGE);
        }
        button.setBackground(bg);
        return button;
    }

    private String gatewayIp() {
        try {
            WifiManager manager = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (manager != null && manager.getDhcpInfo() != null) {
                int gateway = manager.getDhcpInfo().gateway;
                if (gateway != 0) {
                    return (gateway & 0xff) + "." + ((gateway >> 8) & 0xff) + "."
                            + ((gateway >> 16) & 0xff) + "." + ((gateway >> 24) & 0xff);
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private static class PingResult {
        double avgMs = -1;
        double jitterMs = -1;
        int lossPercent = 100;
    }

    private PingResult pingHost(String host) {
        PingResult result = new PingResult();
        try {
            java.lang.Process process = Runtime.getRuntime().exec(
                    new String[]{"/system/bin/ping", "-c", "5", "-W", "2", host});
            StringBuilder output = new StringBuilder();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            process.waitFor();
            java.util.regex.Matcher loss = java.util.regex.Pattern
                    .compile("(\\d+)% packet loss").matcher(output);
            if (loss.find()) {
                result.lossPercent = Integer.parseInt(loss.group(1));
            }
            java.util.regex.Matcher rtt = java.util.regex.Pattern
                    .compile("= [\\d.]+/([\\d.]+)/[\\d.]+/([\\d.]+) ms").matcher(output);
            if (rtt.find()) {
                result.avgMs = Double.parseDouble(rtt.group(1));
                result.jitterMs = Double.parseDouble(rtt.group(2));
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private double measureDownloadMbps(java.util.function.IntConsumer progress) throws Exception {
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                new java.net.URL("https://speed.cloudflare.com/__down?bytes=25000000")
                        .openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        long start = System.nanoTime();
        long total = 0;
        byte[] buffer = new byte[65536];
        try (java.io.InputStream input = connection.getInputStream()) {
            int read;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (progress != null) {
                    progress.accept((int) Math.min(100, total * 100 / 25_000_000));
                }
                if ((System.nanoTime() - start) / 1_000_000_000.0 > 12) {
                    break;
                }
            }
        } finally {
            connection.disconnect();
        }
        double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
        return total * 8.0 / seconds / 1_000_000.0;
    }

    private double measureUploadMbps(java.util.function.IntConsumer progress) throws Exception {
        int size = 10_000_000;
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                new java.net.URL("https://speed.cloudflare.com/__up").openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(20000);
        connection.setDoOutput(true);
        connection.setRequestMethod("POST");
        connection.setFixedLengthStreamingMode(size);
        byte[] chunk = new byte[65536];
        long start = System.nanoTime();
        try (java.io.OutputStream output = connection.getOutputStream()) {
            int sent = 0;
            while (sent < size) {
                int length = Math.min(chunk.length, size - sent);
                output.write(chunk, 0, length);
                sent += length;
                if (progress != null) {
                    progress.accept(sent * 100 / size);
                }
            }
            output.flush();
        }
        int code = connection.getResponseCode();
        double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
        connection.disconnect();
        if (code >= 400) {
            throw new java.io.IOException("HTTP " + code);
        }
        return size * 8.0 / seconds / 1_000_000.0;
    }

    private void runNetworkTest(boolean full) {
        if (networkTestRunning) {
            return;
        }
        networkTestRunning = true;
        fullTestButton.setEnabled(false);
        pingOnlyButton.setEnabled(false);
        fullTestButton.setAlpha(0.5f);
        pingOnlyButton.setAlpha(0.5f);
        String gateway = gatewayIp();
        gatewayValue.setText(gateway != null ? gateway : s(R.string.no_gateway));
        pingRouterValue.setText("--");
        pingInternetValue.setText("--");
        packetLossValue.setText("--");
        jitterValue.setText("--");
        downloadValue.setText("--");
        uploadValue.setText("--");
        setNetworkProgress(0, s(R.string.testing), 300);
        new Thread(() -> {
            boolean ok = true;
            double[] summary = {-1, -1, -1, -1, -1, -1}; // roteador, internet, perda, jitter, download, upload
            try {
                if (gateway != null) {
                    setNetworkProgress(full ? 8 : 25,
                            s(R.string.desc_ping_router, gateway), 4000);
                    PingResult router = pingHost(gateway);
                    summary[0] = router.avgMs;
                    runOnUiThread(() -> pingRouterValue.setText(router.avgMs >= 0
                            ? String.format(appLocale, "%.1f ms", router.avgMs) : "--"));
                    setNetworkProgress(full ? 10 : 50, s(R.string.desc_ping_router, gateway), 300);
                }
                setNetworkProgress(full ? 18 : 90, s(R.string.desc_ping_internet), 4000);
                PingResult internet = pingHost("1.1.1.1");
                summary[1] = internet.avgMs;
                summary[2] = internet.lossPercent;
                summary[3] = internet.jitterMs;
                setNetworkProgress(full ? 20 : 100, s(R.string.desc_ping_internet), 300);
                runOnUiThread(() -> {
                    pingInternetValue.setText(internet.avgMs >= 0
                            ? String.format(appLocale, "%.1f ms", internet.avgMs) : "--");
                    packetLossValue.setText(internet.lossPercent + "%");
                    jitterValue.setText(internet.jitterMs >= 0
                            ? String.format(appLocale, "%.1f ms", internet.jitterMs) : "--");
                });
                if (full) {
                    setNetworkProgress(20, s(R.string.desc_download), 300);
                    double download = measureDownloadMbps(pct ->
                            setNetworkProgress(20 + pct * 45 / 100,
                                    s(R.string.desc_download), 200));
                    summary[4] = download;
                    runOnUiThread(() -> downloadValue.setText(
                            String.format(appLocale, "%.1f Mbps", download)));
                    setNetworkProgress(65, s(R.string.desc_upload), 300);
                    double upload = measureUploadMbps(pct ->
                            setNetworkProgress(65 + pct * 35 / 100,
                                    s(R.string.desc_upload), 200));
                    summary[5] = upload;
                    runOnUiThread(() -> uploadValue.setText(
                            String.format(appLocale, "%.1f Mbps", upload)));
                }
            } catch (Exception e) {
                ok = false;
            }
            boolean finishedOk = ok;
            if (finishedOk) {
                String time = new java.text.SimpleDateFormat("HH:mm", appLocale)
                        .format(new java.util.Date());
                String record = time + ";" + (gateway != null ? gateway : "")
                        + ";" + summary[0] + ";" + summary[1] + ";" + summary[2]
                        + ";" + summary[3] + ";" + summary[4] + ";" + summary[5];
                settings().edit().putString("lastNetworkTestData", record).apply();
                runOnUiThread(this::loadLastTestCard);
            }
            runOnUiThread(() -> {
                networkTestRunning = false;
                fullTestButton.setEnabled(true);
                pingOnlyButton.setEnabled(true);
                fullTestButton.setAlpha(1f);
                pingOnlyButton.setAlpha(1f);
                setNetworkProgress(finishedOk ? 100 : networkProgress.getProgress(),
                        finishedOk ? s(R.string.test_done) : s(R.string.test_failed), 400);
            });
        }).start();
    }


    private void setNetworkProgress(int percent, String description, long durationMs) {
        runOnUiThread(() -> {
            networkStatus.setText(description);
            if (progressAnimator != null) {
                progressAnimator.cancel();
            }
            progressAnimator = ObjectAnimator.ofInt(networkProgress, "progress",
                    networkProgress.getProgress(), percent);
            progressAnimator.setDuration(durationMs);
            progressAnimator.setInterpolator(new DecelerateInterpolator());
            progressAnimator.addUpdateListener(animation ->
                    networkPercent.setText(networkProgress.getProgress() + "%"));
            progressAnimator.start();
            networkPercent.setText(percent + "%");
        });
    }

    private void setNetworkStatus(String value) {
        runOnUiThread(() -> networkStatus.setText(value));
    }


    private void startWifiScan() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            scanStatus.setText(s(R.string.location_permission_needed));
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.NEARBY_WIFI_DEVICES}, 2);
            return;
        }
        android.location.LocationManager location = (android.location.LocationManager)
                getSystemService(Context.LOCATION_SERVICE);
        if (location != null && Build.VERSION.SDK_INT >= 28
                && !location.isLocationEnabled()) {
            scanStatus.setText(s(R.string.location_off));
            return;
        }
        WifiManager manager = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (manager == null) {
            scanStatus.setText(s(R.string.scan_empty));
            return;
        }
        scanInProgress = true;
        scanButton.setEnabled(false);
        scanButton.setAlpha(0.5f);
        scanButton.setText(s(R.string.scanning));
        scanStatus.setText(s(R.string.scanning));
        channelSuggestion.setText("");
        scanList.removeAllViews();
        boolean started = false;
        try {
            started = manager.startScan();
        } catch (RuntimeException ignored) {
        }
        if (!started) {
            showScanResults();
            scanStatus.setText(s(R.string.scan_throttled));
        } else {
            // Se o aviso do sistema não chegar, mostra o resultado mesmo assim.
            handler.postDelayed(() -> {
                if (scanInProgress) {
                    showScanResults();
                }
            }, 4000);
        }
    }

    private int wifiChannel(int frequency) {
        if (frequency == 2484) {
            return 14;
        }
        if (frequency >= 2412 && frequency <= 2472) {
            return (frequency - 2412) / 5 + 1;
        }
        if (frequency >= 5000 && frequency < 5900) {
            return (frequency - 5000) / 5;
        }
        if (frequency >= 5955) {
            return (frequency - 5950) / 5;
        }
        return 0;
    }

    private String securityLabel(String capabilities) {
        if (capabilities == null) {
            return s(R.string.open_network);
        }
        if (capabilities.contains("SAE") || capabilities.contains("WPA3")) {
            return "WPA3";
        }
        if (capabilities.contains("WPA2")) {
            return "WPA2";
        }
        if (capabilities.contains("WPA")) {
            return "WPA";
        }
        if (capabilities.contains("WEP")) {
            return "WEP";
        }
        return s(R.string.open_network);
    }

    private int bestChannel(List<ScanResult> results, int[] candidates,
                            int minFreq, int maxFreq) {
        int best = candidates[0];
        double bestScore = Double.MAX_VALUE;
        for (int candidate : candidates) {
            double score = 0;
            for (ScanResult result : results) {
                if (result.frequency < minFreq || result.frequency > maxFreq) {
                    continue;
                }
                int distance = Math.abs(wifiChannel(result.frequency) - candidate);
                if (distance < 5) {
                    score += Math.pow(10, (result.level + 90) / 10.0)
                            * (1.0 - distance / 5.0);
                }
            }
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private void showScanResults() {
        if (scanList == null) {
            return;
        }
        scanInProgress = false;
        if (scanButton != null) {
            scanButton.setEnabled(true);
            scanButton.setAlpha(1f);
            scanButton.setText(s(R.string.scan_networks));
        }
        WifiManager manager = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        List<ScanResult> results = new ArrayList<>();
        String connectedBssid = null;
        try {
            if (manager != null) {
                List<ScanResult> raw = manager.getScanResults();
                if (raw != null) {
                    results.addAll(raw);
                }
                if (manager.getConnectionInfo() != null) {
                    connectedBssid = manager.getConnectionInfo().getBSSID();
                }
            }
        } catch (RuntimeException ignored) {
        }
        Collections.sort(results, (a, b) -> Integer.compare(b.level, a.level));
        scanList.removeAllViews();
        if (results.isEmpty()) {
            scanStatus.setText(s(R.string.scan_empty));
            channelSuggestion.setText("");
            return;
        }
        String scanTime = new java.text.SimpleDateFormat("HH:mm:ss", appLocale)
                .format(new java.util.Date());
        scanStatus.setText(s(R.string.scan_done, results.size()) + "  •  " + scanTime);
        int best24 = bestChannel(results, new int[]{1, 6, 11}, 2400, 2500);
        int best5 = bestChannel(results,
                new int[]{36, 40, 44, 48, 149, 153, 157, 161}, 5000, 5900);
        channelSuggestion.setText(s(R.string.channel_suggestion, best24, best5));
        int shown = 0;
        for (ScanResult result : results) {
            if (shown >= 30) {
                break;
            }
            shown++;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setClickable(true);
            item.setFocusable(true);
            final ScanResult clicked = result;
            final String connected = connectedBssid;
            item.setOnClickListener(v -> showNetworkDetails(clicked, connected));
            LinearLayout.LayoutParams itemParams = wrapParams();
            itemParams.topMargin = dp(12);
            scanList.addView(item, itemParams);
            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            item.addView(top, wrapParams());
            String ssid = result.SSID == null || result.SSID.isEmpty()
                    ? s(R.string.hidden_network) : result.SSID;
            if (connectedBssid != null && connectedBssid.equals(result.BSSID)) {
                ssid += "  •  " + s(R.string.connected_network);
            }
            TextView name = text(ssid, 15, colorText, true);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            top.addView(name, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView level = text(result.level + " dBm", 14,
                    result.level >= -60 ? GREEN : result.level >= -75 ? YELLOW : RED, true);
            top.addView(level, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            String band = result.frequency >= 5900 ? "6 GHz"
                    : result.frequency >= 5000 ? "5 GHz" : "2,4 GHz";
            TextView detail = text(band + "  •  "
                    + s(R.string.channel_label, wifiChannel(result.frequency))
                    + "  •  " + securityLabel(result.capabilities), 12, colorGray, false);
            LinearLayout.LayoutParams detailParams = wrapParams();
            detailParams.topMargin = dp(2);
            item.addView(detail, detailParams);
            BarView bar = new BarView(this);
            float fraction = Math.max(0f, Math.min(1f, (result.level + 95) / 65f));
            bar.setFraction(fraction);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(7));
            barParams.topMargin = dp(6);
            item.addView(bar, barParams);
        }
    }


    private void detailRow(LinearLayout parent, String label, String value) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams params = wrapParams();
        params.topMargin = dp(8);
        parent.addView(line, params);
        TextView labelView = text(label, 13, colorGray, false);
        line.addView(labelView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = text(value, 13, colorText, true);
        valueView.setGravity(Gravity.END);
        line.addView(valueView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
    }

    private String channelWidthLabel(int width) {
        switch (width) {
            case ScanResult.CHANNEL_WIDTH_20MHZ: return "20 MHz";
            case ScanResult.CHANNEL_WIDTH_40MHZ: return "40 MHz";
            case ScanResult.CHANNEL_WIDTH_80MHZ: return "80 MHz";
            case ScanResult.CHANNEL_WIDTH_160MHZ: return "160 MHz";
            case ScanResult.CHANNEL_WIDTH_80MHZ_PLUS_MHZ: return "80+80 MHz";
            default: return "--";
        }
    }

    private void showNetworkDetails(ScanResult result, String connectedBssid) {
        boolean isConnected = connectedBssid != null
                && connectedBssid.equals(result.BSSID);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(6), dp(20), dp(6));
        String ssid = result.SSID == null || result.SSID.isEmpty()
                ? s(R.string.hidden_network) : result.SSID;
        String band = result.frequency >= 5900 ? "6 GHz"
                : result.frequency >= 5000 ? "5 GHz" : "2,4 GHz";
        double distance = Math.pow(10,
                (27.55 - 20 * Math.log10(result.frequency) + Math.abs(result.level)) / 20.0);
        detailRow(content, s(R.string.ssid), ssid);
        detailRow(content, s(R.string.bssid), result.BSSID != null ? result.BSSID : "--");
        detailRow(content, s(R.string.signal), result.level + " dBm");
        detailRow(content, s(R.string.band_channel),
                band + "  •  " + s(R.string.channel_label, wifiChannel(result.frequency)));
        detailRow(content, s(R.string.frequency), result.frequency + " MHz");
        if (Build.VERSION.SDK_INT >= 23) {
            detailRow(content, s(R.string.channel_width),
                    channelWidthLabel(result.channelWidth));
        }
        detailRow(content, s(R.string.security), securityLabel(result.capabilities));
        detailRow(content, s(R.string.estimated_distance),
                String.format(appLocale, "%.0f m", distance));
        if (isConnected) {
            detailRow(content, s(R.string.phone_ip), phoneIp());
            String gateway = gatewayIp();
            detailRow(content, s(R.string.gateway), gateway != null ? gateway : "--");
            detailRow(content, s(R.string.dns), dnsServers());
        }
        detailRow(content, s(R.string.capabilities),
                result.capabilities != null ? result.capabilities : "--");

        EditText password = null;
        boolean secured = !"aberta".equals(securityLabel(result.capabilities))
                && !"open".equals(securityLabel(result.capabilities));
        if (!isConnected && secured) {
            password = new EditText(this);
            password.setHint(s(R.string.wifi_password_hint));
            password.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            password.setTextColor(colorText);
            password.setHintTextColor(colorGray);
            LinearLayout.LayoutParams passwordParams = wrapParams();
            passwordParams.topMargin = dp(16);
            content.addView(password, passwordParams);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        EditText passwordField = password;
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(s(R.string.network_details))
                .setView(scroll)
                .setNegativeButton(s(R.string.close), null);
        if (!isConnected) {
            builder.setPositiveButton(s(R.string.connect), (dialog, which) -> {
                String pass = passwordField != null
                        ? passwordField.getText().toString() : "";
                connectToNetwork(result, pass);
            });
        } else {
            builder.setPositiveButton(s(R.string.connected_network), (dialog, which) ->
                    Toast.makeText(this, s(R.string.already_connected),
                            Toast.LENGTH_SHORT).show());
        }
        builder.show();
    }

    private String phoneIp() {
        try {
            WifiManager manager = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (manager != null && manager.getConnectionInfo() != null) {
                int ip = manager.getConnectionInfo().getIpAddress();
                if (ip != 0) {
                    return (ip & 0xff) + "." + ((ip >> 8) & 0xff) + "."
                            + ((ip >> 16) & 0xff) + "." + ((ip >> 24) & 0xff);
                }
            }
        } catch (RuntimeException ignored) {
        }
        return "--";
    }

    private String dnsServers() {
        try {
            android.net.ConnectivityManager connectivity =
                    (android.net.ConnectivityManager)
                            getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivity != null) {
                android.net.LinkProperties properties = connectivity
                        .getLinkProperties(connectivity.getActiveNetwork());
                if (properties != null && !properties.getDnsServers().isEmpty()) {
                    StringBuilder builder = new StringBuilder();
                    for (java.net.InetAddress dns : properties.getDnsServers()) {
                        if (builder.length() > 0) {
                            builder.append(", ");
                        }
                        builder.append(dns.getHostAddress());
                    }
                    return builder.toString();
                }
            }
        } catch (RuntimeException ignored) {
        }
        return "--";
    }

    private android.net.ConnectivityManager.NetworkCallback networkCallback;

    private void connectToNetwork(ScanResult result, String password) {
        String security = securityLabel(result.capabilities);
        boolean secured = !"aberta".equals(security) && !"open".equals(security);
        if (secured && (password == null || password.isEmpty())) {
            Toast.makeText(this, s(R.string.password_needed), Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(this, s(R.string.connect_failed), Toast.LENGTH_LONG).show();
            return;
        }
        try {
            android.net.wifi.WifiNetworkSpecifier.Builder specifier =
                    new android.net.wifi.WifiNetworkSpecifier.Builder()
                            .setSsid(result.SSID);
            if (result.BSSID != null) {
                specifier.setBssid(android.net.MacAddress.fromString(result.BSSID));
            }
            if ("WPA3".equals(security)) {
                specifier.setWpa3Passphrase(password);
            } else if (secured) {
                specifier.setWpa2Passphrase(password);
            }
            android.net.NetworkRequest request =
                    new android.net.NetworkRequest.Builder()
                            .addTransportType(
                                    android.net.NetworkCapabilities.TRANSPORT_WIFI)
                            .setNetworkSpecifier(specifier.build())
                            .build();
            android.net.ConnectivityManager connectivity =
                    (android.net.ConnectivityManager)
                            getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivity == null) {
                throw new IllegalStateException("sem ConnectivityManager");
            }
            if (networkCallback != null) {
                try {
                    connectivity.unregisterNetworkCallback(networkCallback);
                } catch (RuntimeException ignored) {
                }
            }
            networkCallback = new android.net.ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(android.net.Network network) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            s(R.string.connected_to, result.SSID),
                            Toast.LENGTH_LONG).show());
                }

                @Override
                public void onUnavailable() {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            s(R.string.connect_failed), Toast.LENGTH_LONG).show());
                }
            };
            Toast.makeText(this, s(R.string.connecting), Toast.LENGTH_LONG).show();
            connectivity.requestNetwork(request, networkCallback, 30000);
        } catch (RuntimeException e) {
            Toast.makeText(this, s(R.string.connect_failed), Toast.LENGTH_LONG).show();
        }
    }


    // ------------------------------------------------------------ Atualização

    private static final String UPDATE_INFO_URL =
            "https://raw.githubusercontent.com/agersonr/fyreblack-monitor/main/version.json";

    private String currentVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    private int currentVersionCode() {
        try {
            android.content.pm.PackageInfo info =
                    getPackageManager().getPackageInfo(getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28
                    ? (int) info.getLongVersionCode() : info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    private String fetchText(String url) throws Exception {
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                new java.net.URL(url).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(60000);
        connection.setRequestProperty("Cache-Control", "no-cache");
        try (java.io.InputStream input = connection.getInputStream();
             java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            return output.toString("UTF-8");
        } finally {
            connection.disconnect();
        }
    }

    private void checkForUpdate(boolean manual) {
        if (manual) {
            Toast.makeText(this, s(R.string.checking_update), Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> {
            try {
                org.json.JSONObject info = new org.json.JSONObject(
                        fetchText(UPDATE_INFO_URL));
                int remoteCode = info.optInt("versionCode", 0);
                String remoteName = info.optString("versionName", "");
                String notes = info.optString("notes", "");
                String apkUrl = info.optString("apkUrl", "");
                runOnUiThread(() -> {
                    if (remoteCode > currentVersionCode()) {
                        new AlertDialog.Builder(this)
                                .setTitle(s(R.string.update_available, remoteName))
                                .setMessage(notes)
                                .setPositiveButton(s(R.string.update_now),
                                        (dialog, which) -> downloadUpdate(apkUrl))
                                .setNegativeButton(s(R.string.later), null)
                                .show();
                    } else if (manual) {
                        Toast.makeText(this, s(R.string.up_to_date),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                if (manual) {
                    runOnUiThread(() -> Toast.makeText(this,
                            s(R.string.update_failed), Toast.LENGTH_LONG).show());
                }
            }
        }).start();
    }

    private void downloadUpdate(String apkUrl) {
        Toast.makeText(this, s(R.string.downloading_update), Toast.LENGTH_LONG).show();
        new Thread(() -> {
            try {
                String encoded = fetchText(apkUrl).replaceAll("\\s", "");
                byte[] apk = android.util.Base64.decode(encoded,
                        android.util.Base64.DEFAULT);
                java.io.File file = new java.io.File(getCacheDir(), "update.apk");
                try (java.io.FileOutputStream output =
                             new java.io.FileOutputStream(file)) {
                    output.write(apk);
                }
                runOnUiThread(() -> {
                    Intent install = new Intent(Intent.ACTION_VIEW);
                    install.setDataAndType(
                            Uri.parse("content://com.fyreblack.monitor.update/update.apk"),
                            "application/vnd.android.package-archive");
                    install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_ACTIVITY_NEW_TASK);
                    try {
                        startActivity(install);
                    } catch (RuntimeException e) {
                        Toast.makeText(this, s(R.string.update_failed),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        s(R.string.update_failed), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void updateBattery() {
        Intent intent = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent == null) {
            tempStatus.setText(s(R.string.battery_read_failed));
            return;
        }

        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int percent = (level >= 0 && scale > 0) ? Math.round(level * 100f / scale) : -1;

        int tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
        if (tempTenths != Integer.MIN_VALUE) {
            float temp = tempTenths / 10f;
            tempValue.setText(String.format(appLocale, "%.1f °C", temp));
            minTemp = Math.min(minTemp, temp);
            maxTemp = Math.max(maxTemp, temp);
            tempMinMax.setText(s(R.string.session_min_max, minTemp, maxTemp));
            tempBar.setFraction(clamp((temp - 15f) / 35f));
            if (temp < 35f) {
                tempStatus.setText(s(R.string.temp_normal));
                tempStatus.setTextColor(GREEN);
            } else if (temp < 40f) {
                tempStatus.setText(s(R.string.temp_warming));
                tempStatus.setTextColor(YELLOW);
            } else if (temp < 45f) {
                tempStatus.setText(s(R.string.temp_hot));
                tempStatus.setTextColor(ORANGE);
            } else {
                tempStatus.setText(s(R.string.temp_too_hot));
                tempStatus.setTextColor(RED);
            }
        } else {
            tempValue.setText(s(R.string.temp_placeholder));
            tempStatus.setText(s(R.string.temp_not_reported));
        }

        Float cpuTemp = readCpuTemperature();
        if (cpuTemp != null) {
            cpuTempValue.setText(s(R.string.cpu_temp, cpuTemp));
        } else {
            cpuTempValue.setText(s(R.string.cpu_unavailable));
        }

        if (percent >= 0) {
            batteryValue.setText(percent + "%");
            batteryBar.setFraction(percent / 100f);
        }

        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        String statusText;
        switch (status) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                statusText = s(R.string.charging, pluggedText(plugged));
                break;
            case BatteryManager.BATTERY_STATUS_FULL:
                statusText = s(R.string.charge_full);
                break;
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                statusText = s(R.string.discharging);
                break;
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                statusText = s(R.string.not_charging);
                break;
            default:
                statusText = s(R.string.unknown_state);
                break;
        }
        batteryStatus.setText(statusText);

        int health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1);
        batteryHealth.setText(healthText(health));

        int voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
        if (voltageMv > 0) {
            batteryVoltage.setText(String.format(appLocale,
                    "%.2f V", voltageMv / 1000f));
        } else {
            batteryVoltage.setText("--");
        }

        BatteryManager manager = (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
        long currentUa = manager != null
                ? manager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                : Long.MIN_VALUE;
        if (currentUa != Long.MIN_VALUE && currentUa != 0) {
            batteryCurrent.setText(String.format(appLocale,
                    "%.0f mA", Math.abs(currentUa) / 1000f));
        } else {
            batteryCurrent.setText(s(R.string.not_reported));
        }
    }

    private String pluggedText(int plugged) {
        switch (plugged) {
            case BatteryManager.BATTERY_PLUGGED_AC:
                return s(R.string.plugged_ac);
            case BatteryManager.BATTERY_PLUGGED_USB:
                return s(R.string.plugged_usb);
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                return s(R.string.plugged_wireless);
            default:
                return "";
        }
    }

    private String healthText(int health) {
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                return s(R.string.health_good);
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                return s(R.string.health_overheat);
            case BatteryManager.BATTERY_HEALTH_DEAD:
                return s(R.string.health_dead);
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                return s(R.string.health_over_voltage);
            case BatteryManager.BATTERY_HEALTH_COLD:
                return s(R.string.health_cold);
            default:
                return s(R.string.health_unknown);
        }
    }

    /** Tenta ler a temperatura do processador nas zonas térmicas do sistema. */
    private Float readCpuTemperature() {
        Float best = null;
        for (int i = 0; i < 40; i++) {
            File zone = new File("/sys/class/thermal/thermal_zone" + i);
            if (!zone.exists()) {
                continue;
            }
            String type = readFirstLine(new File(zone, "type"));
            if (type == null) {
                continue;
            }
            String lower = type.toLowerCase(Locale.ROOT);
            boolean cpuLike = lower.contains("cpu") || lower.contains("soc")
                    || lower.contains("cluster") || lower.contains("big")
                    || lower.contains("little") || lower.contains("mtktscpu")
                    || lower.contains("ap_ntc") || lower.contains("xo_therm");
            if (!cpuLike) {
                continue;
            }
            String raw = readFirstLine(new File(zone, "temp"));
            if (raw == null) {
                continue;
            }
            try {
                float value = Float.parseFloat(raw.trim());
                if (value > 1000f) {
                    value /= 1000f;
                } else if (value > 200f) {
                    value /= 10f;
                }
                if (value >= 10f && value <= 120f) {
                    if (best == null || value > best) {
                        best = value;
                    }
                }
            } catch (NumberFormatException ignored) {
                // Zona ilegível: segue para a próxima.
            }
        }
        return best;
    }

    private String readFirstLine(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.readLine();
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isWifiConnected() {
        ConnectivityManager manager = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return false;
        }
        Network network = manager.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    private void updateWifi() {
        WifiManager manager = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (manager == null || !manager.isWifiEnabled()) {
            wifiValue.setText("-- dBm");
            wifiQuality.setText(s(R.string.wifi_off));
            wifiQuality.setTextColor(colorGray);
            wifiBar.setFraction(0f);
            wifiPermissionButton.setVisibility(View.GONE);
            return;
        }

        WifiInfo info = manager.getConnectionInfo();
        boolean connected = isWifiConnected();
        boolean redacted = info == null || info.getRssi() <= -127
                || (info.getNetworkId() == -1 && info.getLinkSpeed() <= 0);
        if (!connected || redacted) {
            wifiValue.setText("-- dBm");
            wifiBar.setFraction(0f);
            if (connected && !hasWifiPermission()) {
                wifiQuality.setText(s(R.string.wifi_blocked));
                wifiQuality.setTextColor(YELLOW);
                wifiPermissionButton.setVisibility(View.VISIBLE);
            } else if (connected) {
                wifiQuality.setText(s(R.string.wifi_waiting));
                wifiQuality.setTextColor(colorGray);
                wifiPermissionButton.setVisibility(View.GONE);
            } else {
                wifiQuality.setText(s(R.string.wifi_not_connected));
                wifiQuality.setTextColor(colorGray);
                wifiPermissionButton.setVisibility(View.GONE);
            }
            return;
        }
        wifiPermissionButton.setVisibility(View.GONE);

        int rssi = info.getRssi();
        wifiValue.setText(rssi + " dBm");
        wifiBar.setFraction(clamp((rssi + 100f) / 70f));

        String quality;
        int qualityColor;
        if (rssi >= -50) {
            quality = s(R.string.quality_excellent);
            qualityColor = GREEN;
        } else if (rssi >= -60) {
            quality = s(R.string.quality_good);
            qualityColor = GREEN;
        } else if (rssi >= -70) {
            quality = s(R.string.quality_fair);
            qualityColor = YELLOW;
        } else if (rssi >= -80) {
            quality = s(R.string.quality_weak);
            qualityColor = ORANGE;
        } else {
            quality = s(R.string.quality_critical);
            qualityColor = RED;
        }
        wifiQuality.setText(s(R.string.signal_quality, quality));
        wifiQuality.setTextColor(qualityColor);

        int frequency = info.getFrequency();
        wifiBand.setText(bandText(frequency));

        int linkSpeed = info.getLinkSpeed();
        StringBuilder link = new StringBuilder();
        if (linkSpeed > 0) {
            link.append(linkSpeed).append(" Mbps");
        } else {
            link.append("--");
        }
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            int tx = info.getTxLinkSpeedMbps();
            int rx = info.getRxLinkSpeedMbps();
            if (tx > 0 && rx > 0) {
                link.append(s(R.string.link_tx_rx, tx, rx));
            }
        }
        wifiLink.setText(link.toString());

        String ssid = info.getSSID();
        if (ssid != null && !ssid.isEmpty() && !"<unknown ssid>".equals(ssid)) {
            wifiSsid.setText(ssid.replace("\"", ""));
        } else {
            wifiSsid.setText(s(R.string.ssid_hidden));
        }

        int ip = info.getIpAddress();
        if (ip != 0) {
            wifiIp.setText(String.format(Locale.ROOT, "%d.%d.%d.%d",
                    ip & 0xff, (ip >> 8) & 0xff, (ip >> 16) & 0xff, (ip >> 24) & 0xff));
        } else {
            wifiIp.setText("--");
        }

        signalHistory.addLast(rssi);
        while (signalHistory.size() > 60) {
            signalHistory.removeFirst();
        }
        sparkline.setSamples(signalHistory);

        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        long sum = 0;
        for (int sample : signalHistory) {
            min = Math.min(min, sample);
            max = Math.max(max, sample);
            sum += sample;
        }
        if (!signalHistory.isEmpty()) {
            historyLabel.setText(s(R.string.history_stats,
                    Math.round(sum / (float) signalHistory.size()), max, min,
                    signalHistory.size()));
        }
    }

    private String bandText(int frequencyMhz) {
        if (frequencyMhz <= 0) {
            return "--";
        }
        String band;
        int channel;
        if (frequencyMhz >= 2400 && frequencyMhz < 2500) {
            band = "en".equals(language) ? "2.4 GHz" : "2,4 GHz";
            channel = frequencyMhz == 2484 ? 14 : (frequencyMhz - 2412) / 5 + 1;
        } else if (frequencyMhz >= 4900 && frequencyMhz < 5900) {
            band = "5 GHz";
            channel = (frequencyMhz - 5000) / 5;
        } else if (frequencyMhz >= 5900 && frequencyMhz < 7200) {
            band = "6 GHz";
            channel = (frequencyMhz - 5955) / 5 + 1;
        } else {
            return frequencyMhz + " MHz";
        }
        return band + "  •  " + s(R.string.channel, channel) + "  •  " + frequencyMhz + " MHz";
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    // ------------------------------------------------------ Aba Aplicativos

    private boolean hasUsageAccess() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) {
            return false;
        }
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void updateApps() {
        if (foregroundName == null) {
            return;
        }
        boolean allowed = hasUsageAccess();
        appsPermissionCard.setVisibility(allowed ? View.GONE : View.VISIBLE);
        appsContent.setVisibility(allowed ? View.VISIBLE : View.GONE);
        if (!allowed) {
            return;
        }

        UsageStatsManager usage = (UsageStatsManager)
                getSystemService(Context.USAGE_STATS_SERVICE);
        if (usage == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Calendar midnight = Calendar.getInstance();
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);

        List<UsageStats> stats = usage.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, midnight.getTimeInMillis(), now);
        if (stats == null) {
            stats = new ArrayList<>();
        }

        String homePackage = homePackage();
        List<UsageStats> usable = new ArrayList<>();
        for (UsageStats stat : stats) {
            String pkg = stat.getPackageName();
            if (pkg == null || pkg.equals(homePackage)
                    || "com.android.systemui".equals(pkg)) {
                continue;
            }
            if (getPackageManager().getLaunchIntentForPackage(pkg) == null) {
                continue;
            }
            usable.add(stat);
        }

        updateForeground(usage, now, usable);
        updateActiveApps(usage, now);
        List<AppUsage> aggregated = aggregateByLabel(usable);
        updateTopApps(aggregated);
        updateRecentApps(aggregated);
    }

    private void updateForeground(UsageStatsManager usage, long now,
                                  List<UsageStats> usable) {
        String current = null;
        String previous = null;
        long currentSince = 0;
        UsageEvents events = usage.queryEvents(now - 24L * 60 * 60 * 1000, now);
        UsageEvents.Event event = new UsageEvents.Event();
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event);
            int type = event.getEventType();
            if (type == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                if (current != null && !current.equals(event.getPackageName())) {
                    previous = current;
                }
                current = event.getPackageName();
                currentSince = event.getTimeStamp();
            } else if (type == UsageEvents.Event.MOVE_TO_BACKGROUND
                    && event.getPackageName() != null
                    && event.getPackageName().equals(current)) {
                previous = current;
                current = null;
            }
        }
        if (current == null && !usable.isEmpty()) {
            UsageStats latest = usable.get(0);
            for (UsageStats stat : usable) {
                if (stat.getLastTimeUsed() > latest.getLastTimeUsed()) {
                    latest = stat;
                }
            }
            current = latest.getPackageName();
            currentSince = latest.getLastTimeUsed();
        }
        if (current == null) {
            foregroundName.setText("--");
            foregroundDetail.setText(s(R.string.no_usage_data));
            return;
        }
        foregroundName.setText(appLabel(current));
        if (current.equals(getPackageName())) {
            if (previous != null && !previous.equals(getPackageName())) {
                foregroundDetail.setText(s(R.string.you_are_here, appLabel(previous)));
            } else {
                foregroundDetail.setText(s(R.string.you_are_here_simple));
            }
        } else if (currentSince > 0) {
            foregroundDetail.setText(s(R.string.in_foreground_for,
                    formatDuration(now - currentSince)));
        } else {
            foregroundDetail.setText("");
        }
    }

    /** Uso agregado por nome, para juntar componentes com o mesmo nome. */
    private static class AppUsage {
        String packageName;
        String label;
        long total;
        long lastUsed;
        long representativeTotal;
    }

    private List<AppUsage> aggregateByLabel(List<UsageStats> usable) {
        Map<String, AppUsage> byLabel = new LinkedHashMap<>();
        for (UsageStats stat : usable) {
            String label = appLabel(stat.getPackageName());
            AppUsage usage = byLabel.get(label);
            if (usage == null) {
                usage = new AppUsage();
                usage.label = label;
                usage.packageName = stat.getPackageName();
                byLabel.put(label, usage);
            }
            usage.total += stat.getTotalTimeInForeground();
            usage.lastUsed = Math.max(usage.lastUsed, stat.getLastTimeUsed());
            if (stat.getTotalTimeInForeground() >= usage.representativeTotal) {
                usage.representativeTotal = stat.getTotalTimeInForeground();
                usage.packageName = stat.getPackageName();
            }
        }
        return new ArrayList<>(byLabel.values());
    }


    /** Tamanho do cache do aplicativo, relido no máximo uma vez por minuto. */
    private Long cacheSize(String packageName, long now) {
        if (now - lastCacheQueryAt > 60_000) {
            cacheSizes.clear();
            lastCacheQueryAt = now;
        }
        if (cacheSizes.containsKey(packageName)) {
            return cacheSizes.get(packageName);
        }
        try {
            StorageStatsManager stats = (StorageStatsManager)
                    getSystemService(Context.STORAGE_STATS_SERVICE);
            if (stats == null) {
                return null;
            }
            StorageStats result = stats.queryStatsForPackage(
                    StorageManager.UUID_DEFAULT, packageName, Process.myUserHandle());
            long cache = result.getCacheBytes();
            cacheSizes.put(packageName, cache);
            return cache;
        } catch (Exception e) {
            return null;
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(appLocale, "%.0f KB", bytes / 1024f);
        }
        if (bytes < 1024L * 1024 * 1024) {
            return String.format(appLocale, "%.1f MB", bytes / (1024f * 1024f));
        }
        return String.format(appLocale, "%.2f GB", bytes / (1024f * 1024f * 1024f));
    }



    /** Aplicativos fechados pelo monitor ficam fora da lista mesmo reabrindo o monitor. */
    private void loadClosedApps() {
        String saved = settings().getString("closedApps", "");
        if (saved == null || saved.isEmpty()) {
            return;
        }
        for (String entry : saved.split(";")) {
            int sep = entry.lastIndexOf('=');
            if (sep > 0) {
                try {
                    closedAt.put(entry.substring(0, sep),
                            Long.parseLong(entry.substring(sep + 1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private void saveClosedApps() {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Long> entry : closedAt.entrySet()) {
            if (builder.length() > 0) {
                builder.append(';');
            }
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        settings().edit().putString("closedApps", builder.toString()).apply();
    }

    private boolean isSystemApp(String packageName) {
        try {
            android.content.pm.ApplicationInfo info =
                    getPackageManager().getApplicationInfo(packageName, 0);
            return (info.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    && (info.flags & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void updateActiveApps(UsageStatsManager usage, long now) {
        long windowStart = now - 6L * 60 * 60 * 1000;
        Map<String, Long> lastForeground = new LinkedHashMap<>();
        UsageEvents events = usage.queryEvents(windowStart, now);
        UsageEvents.Event event = new UsageEvents.Event();
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event);
            int type = event.getEventType();
            // Além do primeiro plano, notificações e serviços em segundo plano
            // também indicam aplicativo vivo (ex.: WhatsApp recebendo mensagem).
            if (event.getPackageName() != null
                    && (type == UsageEvents.Event.MOVE_TO_FOREGROUND
                    || type == UsageEvents.Event.FOREGROUND_SERVICE_START
                    || type == UsageEvents.Event.FOREGROUND_SERVICE_STOP)) {
                Long known = lastForeground.get(event.getPackageName());
                if (known == null || event.getTimeStamp() > known) {
                    lastForeground.put(event.getPackageName(), event.getTimeStamp());
                }
            }
        }
        // Alguns aplicativos abertos não geram evento recente de primeiro plano
        // (por exemplo, abertos há horas e ainda nos recentes). As estatísticas
        // de uso cobrem esses casos com o último horário de uso/visibilidade.
        try {
            Map<String, UsageStats> aggregated =
                    usage.queryAndAggregateUsageStats(windowStart, now);
            List<UsageStats> stats = aggregated == null
                    ? null : new ArrayList<>(aggregated.values());
            if (stats != null) {
                for (UsageStats stat : stats) {
                    long last = stat.getLastTimeUsed();
                    if (Build.VERSION.SDK_INT >= 29) {
                        last = Math.max(last, stat.getLastTimeVisible());
                    }
                    if (last >= windowStart && stat.getPackageName() != null) {
                        Long known = lastForeground.get(stat.getPackageName());
                        if (known == null || last > known) {
                            lastForeground.put(stat.getPackageName(), last);
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        if (searchDiagnosticValue != null) {
            int userCount = 0;
            for (String pkg : lastForeground.keySet()) {
                if (!isSystemApp(pkg)) {
                    userCount++;
                }
            }
            searchDiagnosticValue.setText(s(R.string.search_diagnostic,
                    lastForeground.size(), userCount));
        }
        String homePackage = homePackage();
        List<Map.Entry<String, Long>> sorted = new ArrayList<>(lastForeground.entrySet());
        // Aplicativos do usuário primeiro; os do sistema depois, por horário.
        Collections.sort(sorted, (a, b) -> {
            boolean aSystem = isSystemApp(a.getKey());
            boolean bSystem = isSystemApp(b.getKey());
            if (aSystem != bSystem) {
                return aSystem ? 1 : -1;
            }
            return Long.compare(b.getValue(), a.getValue());
        });

        activeAppsList.removeAllViews();
        currentActivePackages.clear();
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", appLocale);
        int shown = 0;
        for (Map.Entry<String, Long> entry : sorted) {
            String pkg = entry.getKey();
            if (pkg.equals(getPackageName()) || pkg.equals(homePackage)
                    || "com.android.systemui".equals(pkg)
                    || getPackageManager().getLaunchIntentForPackage(pkg) == null
                    || shown >= 20) {
                continue;
            }
            Long closedTime = closedAt.get(pkg);
            if (closedTime != null && !closingAt.containsKey(pkg)) {
                if (entry.getValue() <= closedTime) {
                    continue;
                }
                closedAt.remove(pkg);
                saveClosedApps();
            }
            String detail = s(R.string.active_at,
                    timeFormat.format(new Date(entry.getValue())));
            Long cache = cacheSize(pkg, now);
            if (cache != null) {
                detail += "  •  " + s(R.string.cache_size, formatBytes(cache));
            }
            if (isSystemApp(pkg)) {
                detail += "  •  " + s(R.string.system_app);
            }
            activeAppsList.addView(activeAppRow(pkg, detail));
            currentActivePackages.add(pkg);
            shown++;
        }
        if (shown == 0) {
            activeAppsList.addView(text(s(R.string.no_active_apps), 14, colorGray, false));
        }
        if (cacheTotalValue != null) {
            long total = 0;
            boolean any = false;
            for (String pkg : currentActivePackages) {
                Long cache = cacheSizes.get(pkg);
                if (cache != null) {
                    total += cache;
                    any = true;
                }
            }
            cacheTotalValue.setText(any
                    ? s(R.string.cache_total, formatBytes(total)) : "");
        }
        if (closeAllButton != null) {
            boolean enabled = shown > 0 && closingAt.isEmpty();
            closeAllButton.setEnabled(enabled);
            closeAllButton.setAlpha(enabled ? 1f : 0.4f);
        }
    }

    private View activeAppRow(String packageName, String detail) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams itemParams = wrapParams();
        itemParams.topMargin = dp(10);
        item.setLayoutParams(itemParams);
        item.addView(appRow(packageName, detail, -1f));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonsParams = wrapParams();
        buttonsParams.topMargin = dp(6);
        buttonsParams.leftMargin = dp(44);
        item.addView(buttons, buttonsParams);

        boolean isClosing = closingAt.containsKey(packageName);
        Button close = smallButton(isClosing ? s(R.string.closing) : s(R.string.close_app));
        close.setEnabled(!isClosing);
        close.setOnClickListener(v -> closeAndVerify(packageName, close));
        buttons.addView(close, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button forceStop = smallButton(s(R.string.force_stop));
        forceStop.setEnabled(!closingAt.containsKey(packageName));
        forceStop.setOnClickListener(v -> {
            Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + packageName));
            startActivity(settings);
        });
        LinearLayout.LayoutParams forceParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        forceParams.leftMargin = dp(8);
        buttons.addView(forceStop, forceParams);
        return item;
    }


    private void showCloseAllDialog() {
        if (currentActivePackages.isEmpty()) {
            return;
        }
        List<String> packages = new ArrayList<>(currentActivePackages);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(8), dp(20), dp(8));
        List<CheckBox> boxes = new ArrayList<>();
        for (String pkg : packages) {
            CheckBox box = new CheckBox(this);
            box.setText(appLabel(pkg));
            box.setTextSize(16);
            box.setTextColor(colorText);
            box.setChecked(true);
            box.setButtonTintList(android.content.res.ColorStateList.valueOf(ORANGE));
            box.setPadding(dp(6), dp(8), 0, dp(8));
            try {
                android.graphics.drawable.Drawable icon =
                        getPackageManager().getApplicationIcon(pkg);
                int size = dp(28);
                icon.setBounds(0, 0, size, size);
                box.setCompoundDrawables(icon, null, null, null);
                box.setCompoundDrawablePadding(dp(10));
            } catch (Exception ignored) {
            }
            boxes.add(box);
            list.addView(box, wrapParams());
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        new AlertDialog.Builder(this)
                .setTitle(s(R.string.close_all_title))
                .setView(scroll)
                .setPositiveButton(s(R.string.close_selected), (dialog, which) -> {
                    List<String> selected = new ArrayList<>();
                    for (int i = 0; i < packages.size(); i++) {
                        if (boxes.get(i).isChecked()) {
                            selected.add(packages.get(i));
                        }
                    }
                    if (selected.isEmpty()) {
                        Toast.makeText(this, s(R.string.no_app_selected),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        closeSelectedApps(selected);
                    }
                })
                .setNegativeButton(s(R.string.cancel), null)
                .show();
    }

    private void closeSelectedApps(List<String> packages) {
        long clickTime = System.currentTimeMillis();
        ActivityManager manager = (ActivityManager)
                getSystemService(Context.ACTIVITY_SERVICE);
        for (String pkg : packages) {
            closingAt.put(pkg, clickTime);
            closedAt.put(pkg, clickTime);
            if (manager != null) {
                manager.killBackgroundProcesses(pkg);
            }
        }
        saveClosedApps();
        updateApps();
        handler.postDelayed(() -> {
            int reopened = 0;
            for (String pkg : packages) {
                closingAt.remove(pkg);
                if (reopenedAfter(pkg, clickTime)) {
                    closedAt.remove(pkg);
                    reopened++;
                }
            }
            saveClosedApps();
            Toast.makeText(this, s(R.string.close_all_result,
                    packages.size() - reopened, reopened), Toast.LENGTH_LONG).show();
            updateApps();
        }, 2000);
    }

    private void closeAndVerify(String packageName, Button closeButton) {
        long clickTime = System.currentTimeMillis();
        closingAt.put(packageName, clickTime);
        closedAt.put(packageName, clickTime);
        saveClosedApps();
        closeButton.setText(s(R.string.closing));
        closeButton.setEnabled(false);

        ActivityManager manager = (ActivityManager)
                getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            manager.killBackgroundProcesses(packageName);
        }

        handler.postDelayed(() -> {
            closingAt.remove(packageName);
            if (reopenedAfter(packageName, clickTime)) {
                closedAt.remove(packageName);
                saveClosedApps();
                Toast.makeText(this,
                        s(R.string.app_reopened, appLabel(packageName)),
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        s(R.string.app_closed_removed, appLabel(packageName)),
                        Toast.LENGTH_SHORT).show();
            }
            updateApps();
        }, 2000);
    }

    /** Verdadeiro se o aplicativo voltou ao primeiro plano depois do fechamento. */
    private boolean reopenedAfter(String packageName, long clickTime) {
        UsageStatsManager usage = (UsageStatsManager)
                getSystemService(Context.USAGE_STATS_SERVICE);
        if (usage == null) {
            return false;
        }
        UsageEvents events = usage.queryEvents(clickTime, System.currentTimeMillis());
        UsageEvents.Event event = new UsageEvents.Event();
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event);
            if (packageName.equals(event.getPackageName())
                    && event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND
                    && event.getTimeStamp() > clickTime + 250) {
                return true;
            }
        }
        return false;
    }

    private Button smallButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(ORANGE);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setPadding(dp(8), dp(6), dp(8), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), ORANGE);
        button.setBackground(bg);
        return button;
    }

    private void updateTopApps(List<AppUsage> aggregated) {
        List<AppUsage> sorted = new ArrayList<>(aggregated);
        Collections.sort(sorted, (a, b) -> Long.compare(b.total, a.total));
        long total = 0;
        for (AppUsage usage : sorted) {
            total += usage.total;
        }
        screenTimeTotal.setText(s(R.string.screen_time_total, formatDuration(total)));

        topAppsList.removeAllViews();
        long max = sorted.isEmpty() ? 0 : sorted.get(0).total;
        int shown = 0;
        for (AppUsage usage : sorted) {
            if (usage.total < 60_000 || shown >= 8) {
                continue;
            }
            topAppsList.addView(appRow(usage.packageName, usage.label,
                    formatDuration(usage.total),
                    max > 0 ? usage.total / (float) max : 0f));
            shown++;
        }
        if (shown == 0) {
            topAppsList.addView(text(s(R.string.no_usage_data), 14, colorGray, false));
        }
    }

    private void updateRecentApps(List<AppUsage> aggregated) {
        List<AppUsage> sorted = new ArrayList<>(aggregated);
        Collections.sort(sorted, (a, b) -> Long.compare(b.lastUsed, a.lastUsed));
        recentAppsList.removeAllViews();
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", appLocale);
        int shown = 0;
        for (AppUsage usage : sorted) {
            if (usage.lastUsed <= 0
                    || usage.packageName.equals(getPackageName())
                    || shown >= 8) {
                continue;
            }
            recentAppsList.addView(appRow(usage.packageName, usage.label,
                    s(R.string.last_used_at,
                            timeFormat.format(new Date(usage.lastUsed))),
                    -1f));
            shown++;
        }
        if (shown == 0) {
            recentAppsList.addView(text(s(R.string.no_usage_data), 14, colorGray, false));
        }
    }

    /** Linha de aplicativo com ícone, nome, detalhe e barra opcional. */
    private View appRow(String packageName, String detail, float barFraction) {
        return appRow(packageName, appLabel(packageName), detail, barFraction);
    }

    private View appRow(String packageName, String label, String detail, float barFraction) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams itemParams = wrapParams();
        itemParams.topMargin = dp(8);
        item.setLayoutParams(itemParams);

        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        item.addView(line, wrapParams());

        ImageView icon = new ImageView(this);
        Drawable appIcon = appIcon(packageName);
        if (appIcon != null) {
            icon.setImageDrawable(appIcon);
        }
        line.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        TextView name = text(label, 15, colorText, false);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.leftMargin = dp(10);
        line.addView(name, nameParams);

        TextView detailView = text(detail, 13, colorGray, true);
        detailView.setGravity(Gravity.END);
        line.addView(detailView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (barFraction >= 0f) {
            BarView bar = new BarView(this);
            bar.setFraction(barFraction);
            LinearLayout.LayoutParams barLayout = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
            barLayout.topMargin = dp(6);
            barLayout.leftMargin = dp(44);
            item.addView(bar, barLayout);
        }
        return item;
    }

    private String appLabel(String packageName) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            CharSequence label = getPackageManager().getApplicationLabel(info);
            return label != null ? label.toString() : packageName;
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    private Drawable appIcon(String packageName) {
        try {
            return getPackageManager().getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private String homePackage() {
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo resolved = getPackageManager()
                .resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        return resolved != null && resolved.activityInfo != null
                ? resolved.activityInfo.packageName : null;
    }

    private String formatDuration(long millis) {
        long totalSeconds = Math.max(0, millis / 1000);
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        if (hours > 0) {
            return s(R.string.duration_hm, hours, minutes);
        }
        if (minutes > 0) {
            return s(R.string.duration_m, minutes);
        }
        return s(R.string.duration_s, totalSeconds);
    }

    // -------------------------------------------------------- Views próprias

    /** Barra horizontal com gradiente de fogo. */
    private class BarView extends View {
        private float fraction = 0f;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BarView(Context context) {
            super(context);
        }

        void setFraction(float value) {
            fraction = Math.max(0f, Math.min(1f, value));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = getHeight() / 2f;
            RectF track = new RectF(0, 0, getWidth(), getHeight());
            paint.setShader(null);
            paint.setColor(colorTrack);
            canvas.drawRoundRect(track, radius, radius, paint);

            if (fraction > 0f) {
                float fillWidth = Math.max(getHeight(), getWidth() * fraction);
                RectF fill = new RectF(0, 0, fillWidth, getHeight());
                paint.setShader(new LinearGradient(0, 0, getWidth(), 0,
                        new int[]{RED, ORANGE, YELLOW}, null, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(fill, radius, radius, paint);
                paint.setShader(null);
            }
        }
    }

    /** Gráfico de linha do histórico de sinal. */
    private class SparklineView extends View {
        private final ArrayDeque<Integer> samples = new ArrayDeque<>();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SparklineView(Context context) {
            super(context);
        }

        void setSamples(ArrayDeque<Integer> newSamples) {
            samples.clear();
            samples.addAll(newSamples);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0) {
                return;
            }

            // Grade: linhas de -50, -70 e -90 dBm.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f);
            paint.setColor(colorTrack);
            for (int level : new int[]{-50, -70, -90}) {
                float y = yFor(level, height);
                canvas.drawLine(0, y, width, y, paint);
            }

            if (samples.size() < 2) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(colorGray);
                paint.setTextSize(13f * getResources().getDisplayMetrics().density);
                canvas.drawText(s(R.string.collecting), 0, height / 2f, paint);
                return;
            }

            Path linePath = new Path();
            Path fillPath = new Path();
            int index = 0;
            int count = samples.size();
            for (int sample : samples) {
                float x = count == 1 ? 0 : (float) index / (count - 1) * width;
                float y = yFor(sample, height);
                if (index == 0) {
                    linePath.moveTo(x, y);
                    fillPath.moveTo(x, height);
                    fillPath.lineTo(x, y);
                } else {
                    linePath.lineTo(x, y);
                    fillPath.lineTo(x, y);
                }
                index++;
            }
            fillPath.lineTo(width, height);
            fillPath.close();

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(46, 255, 106, 0));
            canvas.drawPath(fillPath, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f * getResources().getDisplayMetrics().density);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(ORANGE);
            canvas.drawPath(linePath, paint);
        }

        private float yFor(int rssi, int height) {
            // Escala de -30 dBm (topo) a -100 dBm (base).
            float fraction = (rssi + 100f) / 70f;
            fraction = Math.max(0f, Math.min(1f, fraction));
            float padding = 6f * getResources().getDisplayMetrics().density;
            return padding + (1f - fraction) * (height - padding * 2);
        }
    }
}

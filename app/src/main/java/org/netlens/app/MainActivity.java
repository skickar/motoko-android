package org.netlens.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.net.Uri;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(76, 224, 204);
    private static final int ACCENT_DARK = Color.rgb(18, 130, 118);
    private static final int BACKGROUND = Color.rgb(7, 12, 20);
    private static final int PANEL = Color.rgb(14, 23, 35);
    private static final int PANEL_ALT = Color.rgb(19, 31, 46);
    private static final int INK = Color.rgb(232, 241, 248);
    private static final int MUTED = Color.rgb(139, 156, 174);
    private static final int LINE = Color.rgb(45, 60, 78);
    private static final int SOFT = Color.rgb(26, 39, 56);
    private static final int WARNING = Color.rgb(255, 188, 84);
    private static final int MAX_HOSTS = 2048;
    private static final int REACHABLE_TIMEOUT_MS = 650;
    private static final int SOCKET_TIMEOUT_MS = 320;
    private static final int NEIGHBOR_PROBE_TIMEOUT_MS = 180;
    private static final int MONITOR_INTERVAL_MS = 30000;
    private static final int FAST_RSSI_INTERVAL_MS = 450;
    private static final int SCAN_LOCK_DELAY_MS = 900;
    private static final int SCAN_LOCK_INTERVAL_MS = 2500;
    private static final int SSDP_TIMEOUT_MS = 3200;
    private static final int MOTOKO_BAUD = 1000000;
    private static final int MAX_PCAP_RECORDS = 20000;
    private static final String ACTION_USB_PERMISSION = "org.motoko.android.USB_PERMISSION";
    private static final int[] NEIGHBOR_PROBE_PORTS = {80, 443, 22, 53};
    private static final String NMAP_ASSET_ROOT = "nmap-data";
    private static final String NMAP_DATA_VERSION = "anmap-v1.4.0";
    private static final String MOTOKO_FIRMWARE_ASSET = "firmware/motoko-radio-pipe.bin";
    private static final String DEFAULT_PORTS = "22,53,80,139,443,445,5000,8080,8443";

    private final Handler main = new Handler(Looper.getMainLooper());
    private ExecutorService scannerPool;
    private LinearLayout localSection;
    private LinearLayout wifiSection;
    private LinearLayout motokoSection;
    private Button localTab;
    private Button wifiTab;
    private Button motokoTab;
    private EditText cidrInput;
    private EditText portsInput;
    private TextView networkDetail;
    private Button scanButton;
    private Button arpButton;
    private Button nmapQuickButton;
    private Button nmapDeepButton;
    private Button monitorButton;
    private ProgressBar progress;
    private TextView statusText;
    private TextView deviceCount;
    private TextView hostCount;
    private TextView durationText;
    private TextView nmapOutput;
    private TextView monitorDetail;
    private EditText targetInput;
    private Button pingButton;
    private Button dnsButton;
    private Button tlsButton;
    private Button ssdpButton;
    private TextView toolsOutput;
    private Button wifiScanButton;
    private ProgressBar wifiProgress;
    private TextView apCountText;
    private TextView strongestApText;
    private TextView wifiAdviceText;
    private TextView lockedApTitle;
    private TextView lockedApSignal;
    private TextView lockedApMeter;
    private SignalGraphView lockedSignalGraph;
    private Button lockConnectedButton;
    private Button lockToggleButton;
    private TextView motokoStatus;
    private TextView motokoStats;
    private TextView motokoApCount;
    private TextView motokoStationCount;
    private TextView motokoLog;
    private MotokoTacticalView motokoTactical;
    private Button motokoConnectButton;
    private Button motokoDisconnectButton;
    private EditText motokoChannelsInput;
    private EditText motokoDwellInput;
    private Button motokoApplyChannelsButton;
    private Button motokoHopButton;
    private Button motokoStopHopButton;
    private Button motokoSavePcapButton;
    private Button motokoSaveFirmwareButton;
    private final List<Button> motokoHudModeButtons = new ArrayList<>();
    private int motokoHudMode = 0;
    private LinearLayout results;
    private LinearLayout apResults;
    private LinearLayout historyList;
    private List<Device> lastDevices = new ArrayList<>();
    private boolean monitorActive;
    private long monitorStartedAt;
    private int monitorRunCount;
    private BroadcastReceiver wifiScanReceiver;
    private BroadcastReceiver usbPermissionReceiver;
    private String lockedBssid;
    private String lockedSsid;
    private int lockedFrequency = -1;
    private boolean liveLockActive;
    private int fastLockSamples;
    private UsbSerialPort motokoPort;
    private UsbDeviceConnection motokoConnection;
    private volatile boolean motokoReading;
    private boolean motokoHopping;
    private boolean motokoManualDisconnect;
    private int motokoReconnectAttempts;
    private int motokoHopIndex;
    private int motokoFrames;
    private int motokoBeacons;
    private int motokoProbes;
    private int motokoData;
    private int motokoDeauth;
    private int motokoChannel;
    private int motokoLastRssi;
    private long motokoLastUiMs;
    private String motokoLastEvent = "No Motoko frames received yet.";
    private final Set<String> motokoAps = new HashSet<>();
    private final Set<String> motokoStations = new HashSet<>();
    private final Map<String, MotokoAp> motokoApMap = new LinkedHashMap<>();
    private final Map<String, MotokoStation> motokoStationMap = new LinkedHashMap<>();
    private final Map<String, Integer> motokoChannelCounts = new HashMap<>();
    private final List<Long> motokoDeauthTimes = new ArrayList<>();
    private final List<Long> motokoNewApTimes = new ArrayList<>();
    private final List<PcapRecord> motokoPcapRecords = new ArrayList<>();
    private List<Integer> motokoHopChannels = new ArrayList<>(Arrays.asList(1, 6, 11));
    private int motokoChannelDwellMs = 400;
    private Map<String, String> ouiLookup = new HashMap<>();
    private final byte[] motokoSlipBuffer = new byte[8192];
    private int motokoSlipPos;
    private boolean motokoSlipEscaped;
    private final List<Integer> lockedSignalHistory = new ArrayList<>();
    private final Runnable liveLockTick = new Runnable() {
        @Override
        public void run() {
            refreshLockedAccessPoint();
        }
    };
    private final Runnable monitorTick = new Runnable() {
        @Override
        public void run() {
            if (monitorActive) {
                startScan(true);
                main.postDelayed(this, MONITOR_INTERVAL_MS);
            }
        }
    };
    private final Runnable motokoHopTick = new Runnable() {
        @Override
        public void run() {
            if (!motokoHopping || motokoPort == null) {
                return;
            }
            List<Integer> channels;
            synchronized (MainActivity.this) {
                channels = new ArrayList<>(motokoHopChannels);
            }
            if (channels.isEmpty()) {
                channels = Arrays.asList(1, 6, 11);
            }
            int channel = channels.get(motokoHopIndex % channels.size());
            motokoHopIndex++;
            sendMotokoChannel(channel);
            int dwellMs;
            synchronized (MainActivity.this) {
                dwellMs = motokoChannelDwellMs;
            }
            main.postDelayed(this, dwellMs);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        requestOptionalWifiPermission();
        setContentView(buildUi());
        registerUsbPermissionReceiver();
        loadOuiLookup();
        applyDetectedNetwork();
        renderHistory();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wifiScanReceiver != null) {
            try {
                unregisterReceiver(wifiScanReceiver);
            } catch (IllegalArgumentException ignored) {
            }
        }
        main.removeCallbacks(liveLockTick);
        main.removeCallbacks(monitorTick);
        main.removeCallbacks(motokoHopTick);
        disconnectMotoko();
        if (usbPermissionReceiver != null) {
            try {
                unregisterReceiver(usbPermissionReceiver);
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (scannerPool != null) {
            scannerPool.shutdownNow();
        }
    }

    private View buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);
        scroll.setClipToPadding(true);
        scroll.setClipChildren(false);
        scroll.setPadding(0, systemBarDimension("status_bar_height"), 0, systemBarDimension("navigation_bar_height"));

        LinearLayout root = column();
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(dp(20), dp(20), dp(20), dp(28));
        scroll.addView(root);

        TextView title = text("Motoko-Android", 30, INK, true);
        title.setPadding(0, 0, 0, dp(2));
        root.addView(title);
        TextView subtitle = text("A clear local map of your Wi-Fi devices.", 15, MUTED, false);
        subtitle.setPadding(0, 0, 0, dp(10));
        root.addView(subtitle);

        LinearLayout tabs = row();
        localTab = segmentButton("Local Net", true);
        wifiTab = segmentButton("Wi-Fi", false);
        motokoTab = segmentButton("Motoko", false);
        tabs.addView(localTab, new LinearLayout.LayoutParams(0, dp(46), 1));
        LinearLayout.LayoutParams wifiTabParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        wifiTabParams.leftMargin = dp(8);
        tabs.addView(wifiTab, wifiTabParams);
        LinearLayout.LayoutParams motokoTabParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        motokoTabParams.leftMargin = dp(8);
        tabs.addView(motokoTab, motokoTabParams);
        root.addView(tabs);

        localSection = column();
        wifiSection = column();
        motokoSection = column();
        motokoSection.setClipChildren(false);
        motokoSection.setClipToPadding(false);
        root.addView(localSection);
        root.addView(wifiSection);
        root.addView(motokoSection);

        LinearLayout form = panel();
        form.setPadding(dp(16), dp(16), dp(16), dp(16));
        localSection.addView(form);

        LinearLayout formHeader = row();
        formHeader.setGravity(Gravity.CENTER_VERTICAL);
        formHeader.setPadding(0, 0, 0, dp(6));
        TextView scanTitle = text("Current Network", 19, INK, true);
        formHeader.addView(scanTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        formHeader.addView(badge("Local", ACCENT));
        form.addView(formHeader);

        form.addView(label("Network CIDR"));
        LinearLayout cidrRow = row();
        cidrRow.setGravity(Gravity.CENTER_VERTICAL);
        cidrInput = input("192.168.1.0/24");
        cidrInput.setTextSize(20);
        cidrRow.addView(cidrInput, new LinearLayout.LayoutParams(0, dp(52), 1));
        Button autoButton = new Button(this);
        autoButton.setText("Auto");
        autoButton.setAllCaps(false);
        autoButton.setTextColor(INK);
        round(autoButton, SOFT, 14, LINE, 1);
        autoButton.setOnClickListener(v -> applyDetectedNetwork());
        LinearLayout.LayoutParams autoParams = new LinearLayout.LayoutParams(dp(82), dp(52));
        autoParams.leftMargin = dp(10);
        cidrRow.addView(autoButton, autoParams);
        form.addView(cidrRow);
        networkDetail = text("", 12, MUTED, false);
        form.addView(networkDetail);

        form.addView(label("TCP ports"));
        portsInput = input(DEFAULT_PORTS);
        portsInput.setText(DEFAULT_PORTS);
        portsInput.setTextSize(15);
        form.addView(portsInput);

        form.addView(label("Scan profile"));
        LinearLayout presets = row();
        presets.addView(presetButton("Common", "22,53,80,139,443,445,5000,8080,8443"), new LinearLayout.LayoutParams(0, dp(42), 1));
        LinearLayout.LayoutParams webParams = new LinearLayout.LayoutParams(0, dp(42), 1);
        webParams.leftMargin = dp(8);
        presets.addView(presetButton("Web", "80,443,3000,5000,8000,8080,8443,9000"), webParams);
        LinearLayout.LayoutParams infraParams = new LinearLayout.LayoutParams(0, dp(42), 1);
        infraParams.leftMargin = dp(8);
        presets.addView(presetButton("Infra", "21,22,23,53,80,123,161,443,445,548,1900,3389,5900,8000,8080,8443"), infraParams);
        form.addView(presets);

        LinearLayout actions = row();
        actions.setGravity(Gravity.CENTER_VERTICAL);
        scanButton = new Button(this);
        scanButton.setText("Scan Network");
        scanButton.setTextColor(Color.WHITE);
        round(scanButton, ACCENT, 16, 0, 0);
        scanButton.setAllCaps(false);
        scanButton.setOnClickListener(v -> startScan(false));
        actions.addView(scanButton, new LinearLayout.LayoutParams(0, dp(52), 1));

        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        progressParams.leftMargin = dp(10);
        actions.addView(progress, progressParams);
        form.addView(actions);

        LinearLayout toolActions = row();
        arpButton = secondaryButton("Neighbor Refresh");
        arpButton.setOnClickListener(v -> startArpSweep());
        toolActions.addView(arpButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        monitorButton = secondaryButton("Monitor Off");
        monitorButton.setOnClickListener(v -> toggleMonitor());
        LinearLayout.LayoutParams monitorParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        monitorParams.leftMargin = dp(8);
        toolActions.addView(monitorButton, monitorParams);
        form.addView(toolActions);

        LinearLayout advancedActions = row();
        nmapQuickButton = secondaryButton("Nmap Quick");
        nmapQuickButton.setOnClickListener(v -> startNmapScan(false));
        advancedActions.addView(nmapQuickButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        nmapDeepButton = secondaryButton("Nmap Deep");
        nmapDeepButton.setOnClickListener(v -> startNmapScan(true));
        LinearLayout.LayoutParams nmapDeepParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        nmapDeepParams.leftMargin = dp(8);
        advancedActions.addView(nmapDeepButton, nmapDeepParams);
        form.addView(advancedActions);

        monitorDetail = text("Monitor idle. Tap Monitor On to rescan every 30 seconds while Motoko-Android is open.", 12, MUTED, false);
        monitorDetail.setPadding(0, 0, 0, dp(6));
        form.addView(monitorDetail);

        LinearLayout nmapPanel = column();
        nmapPanel.setPadding(dp(12), dp(10), dp(12), dp(10));
        round(nmapPanel, PANEL_ALT, 14, LINE, 1);
        nmapPanel.addView(text("Advanced engine", 12, MUTED, true));
        nmapPanel.addView(text("Bundled Nmap: connect scans, service/version probes, safe NSE scripts.", 12, MUTED, false));
        nmapOutput = text("Advanced engine idle. Nmap and neighbor-refresh output will appear here.", 12, INK, false);
        nmapOutput.setPadding(0, dp(6), 0, 0);
        nmapPanel.addView(nmapOutput);
        form.addView(nmapPanel);

        LinearLayout toolsPanel = column();
        toolsPanel.setPadding(dp(12), dp(10), dp(12), dp(10));
        round(toolsPanel, PANEL_ALT, 14, LINE, 1);
        toolsPanel.addView(text("Engineer tools", 12, MUTED, true));
        targetInput = input("Target host, IP, or host:port");
        toolsPanel.addView(targetInput);
        LinearLayout toolRow = row();
        pingButton = secondaryButton("Ping");
        pingButton.setOnClickListener(v -> runPingTool());
        toolRow.addView(pingButton, new LinearLayout.LayoutParams(0, dp(44), 1));
        dnsButton = secondaryButton("DNS");
        dnsButton.setOnClickListener(v -> runDnsTool());
        LinearLayout.LayoutParams dnsParams = new LinearLayout.LayoutParams(0, dp(44), 1);
        dnsParams.leftMargin = dp(8);
        toolRow.addView(dnsButton, dnsParams);
        tlsButton = secondaryButton("TLS");
        tlsButton.setOnClickListener(v -> runTlsTool());
        LinearLayout.LayoutParams tlsParams = new LinearLayout.LayoutParams(0, dp(44), 1);
        tlsParams.leftMargin = dp(8);
        toolRow.addView(tlsButton, tlsParams);
        toolsPanel.addView(toolRow);
        ssdpButton = secondaryButton("Find UPnP/SSDP devices");
        ssdpButton.setOnClickListener(v -> runSsdpTool());
        toolsPanel.addView(ssdpButton, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));
        toolsOutput = text("Engineer tools idle. Ping, DNS, TLS, and UPnP results appear here.", 12, INK, false);
        toolsOutput.setPadding(0, dp(6), 0, 0);
        toolsPanel.addView(toolsOutput);
        form.addView(toolsPanel);

        statusText = text("Ready to scan devices on this Wi-Fi.", 13, MUTED, false);
        form.addView(statusText);

        LinearLayout metrics = row();
        localSection.addView(metrics);
        deviceCount = metric(metrics, "Devices");
        hostCount = metric(metrics, "Hosts");
        durationText = metric(metrics, "Duration");

        localSection.addView(sectionTitle("Devices"));
        results = column();
        localSection.addView(results);
        results.addView(empty("Run a scan to discover devices."));

        localSection.addView(sectionTitle("Recent Scans"));
        historyList = column();
        localSection.addView(historyList);

        wifiSection.addView(sectionTitle("Wi-Fi Foxhunt"));
        wifiSection.addView(buildFoxhuntPanel());
        wifiSection.setVisibility(View.GONE);

        motokoSection.addView(sectionTitle("Motoko Radio"));
        motokoSection.addView(buildMotokoPanel());
        motokoSection.setVisibility(View.GONE);

        return scroll;
    }

    private View buildFoxhuntPanel() {
        LinearLayout panel = panel();
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout header = row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout heading = column();
        heading.addView(text("Access Points", 19, INK, true));
        heading.addView(text("Scan APs, tap one to lock, then walk toward stronger RSSI.", 13, MUTED, false));
        header.addView(heading, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        wifiScanButton = new Button(this);
        wifiScanButton.setText("Scan APs");
        wifiScanButton.setAllCaps(false);
        wifiScanButton.setTextColor(Color.WHITE);
        round(wifiScanButton, ACCENT_DARK, 14, 0, 0);
        wifiScanButton.setOnClickListener(v -> startAccessPointScan());
        header.addView(wifiScanButton, new LinearLayout.LayoutParams(dp(112), dp(48)));
        panel.addView(header);

        LinearLayout steps = row();
        steps.addView(stepChip("1 Scan"));
        steps.addView(stepChip("2 Tap AP"));
        steps.addView(stepChip("3 Walk"));
        panel.addView(steps);

        LinearLayout row = row();
        apCountText = smallStat(row, "APs", "0");
        strongestApText = smallStat(row, "Strongest", "-");
        panel.addView(row);
        wifiAdviceText = text("Scan APs to see band and channel advice.", 13, MUTED, false);
        wifiAdviceText.setPadding(0, 0, 0, dp(8));
        panel.addView(wifiAdviceText);

        LinearLayout lockPanel = column();
        round(lockPanel, PANEL_ALT, 16, LINE, 1);
        lockPanel.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout lockHeader = row();
        lockHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout lockCopy = column();
        lockedApTitle = text("No AP locked", 17, INK, true);
        lockedApSignal = text("Tap an AP card below to start live RSSI tracking.", 13, MUTED, false);
        lockCopy.addView(lockedApTitle);
        lockCopy.addView(lockedApSignal);
        lockHeader.addView(lockCopy, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        lockConnectedButton = new Button(this);
        lockConnectedButton.setText("Current");
        lockConnectedButton.setAllCaps(false);
        lockConnectedButton.setTextColor(INK);
        round(lockConnectedButton, SOFT, 14, LINE, 1);
        lockConnectedButton.setOnClickListener(v -> lockConnectedAccessPoint());
        lockHeader.addView(lockConnectedButton, new LinearLayout.LayoutParams(dp(94), dp(46)));
        lockToggleButton = new Button(this);
        lockToggleButton.setText("Idle");
        lockToggleButton.setAllCaps(false);
        lockToggleButton.setEnabled(false);
        lockToggleButton.setTextColor(INK);
        round(lockToggleButton, SOFT, 14, LINE, 1);
        lockToggleButton.setOnClickListener(v -> stopLiveLock());
        LinearLayout.LayoutParams stopParams = new LinearLayout.LayoutParams(dp(74), dp(46));
        stopParams.leftMargin = dp(8);
        lockHeader.addView(lockToggleButton, stopParams);
        lockPanel.addView(lockHeader);
        lockedApMeter = text("Signal  ----------", 16, MUTED, true);
        lockedApMeter.setPadding(0, dp(8), 0, 0);
        lockPanel.addView(lockedApMeter);
        lockedSignalGraph = new SignalGraphView(this);
        LinearLayout.LayoutParams graphParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(124)
        );
        graphParams.setMargins(0, dp(8), 0, 0);
        lockPanel.addView(lockedSignalGraph, graphParams);
        panel.addView(lockPanel);

        wifiProgress = new ProgressBar(this);
        wifiProgress.setVisibility(View.GONE);
        panel.addView(wifiProgress, new LinearLayout.LayoutParams(dp(42), dp(42)));

        apResults = column();
        apResults.addView(empty("Tap Scan APs to list nearby Wi-Fi radios by signal strength."));
        panel.addView(apResults);
        return panel;
    }

    private View buildMotokoPanel() {
        LinearLayout panel = panel();
        panel.setClipChildren(false);
        panel.setClipToPadding(false);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout header = row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout heading = column();
        heading.addView(text("External Radio", 19, INK, true));
        heading.addView(text("Passive AP and station telemetry from a Motoko-flashed D1 Mini.", 13, MUTED, false));
        header.addView(heading, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        header.addView(badge("RX-only", ACCENT));
        panel.addView(header);

        motokoStatus = text("Plug in a Motoko D1 Mini with USB OTG, then tap Connect.", 13, MUTED, false);
        panel.addView(motokoStatus);

        LinearLayout connectRow = row();
        motokoConnectButton = secondaryButton("Connect");
        motokoConnectButton.setOnClickListener(v -> connectMotoko());
        connectRow.addView(motokoConnectButton, new LinearLayout.LayoutParams(0, dp(46), 1));
        motokoDisconnectButton = secondaryButton("Disconnect");
        motokoDisconnectButton.setEnabled(false);
        motokoDisconnectButton.setOnClickListener(v -> disconnectMotoko());
        LinearLayout.LayoutParams disconnectParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        disconnectParams.leftMargin = dp(8);
        connectRow.addView(motokoDisconnectButton, disconnectParams);
        panel.addView(connectRow);

        panel.addView(label("Quick channel"));
        LinearLayout channelRow = row();
        channelRow.addView(motokoChannelButton("Ch 1", 1), new LinearLayout.LayoutParams(0, dp(42), 1));
        LinearLayout.LayoutParams ch6Params = new LinearLayout.LayoutParams(0, dp(42), 1);
        ch6Params.leftMargin = dp(8);
        channelRow.addView(motokoChannelButton("Ch 6", 6), ch6Params);
        LinearLayout.LayoutParams ch11Params = new LinearLayout.LayoutParams(0, dp(42), 1);
        ch11Params.leftMargin = dp(8);
        channelRow.addView(motokoChannelButton("Ch 11", 11), ch11Params);
        panel.addView(channelRow);

        panel.addView(label("Channel set"));
        LinearLayout channelSetRow = row();
        motokoChannelsInput = input("1,6,11 or 1-11");
        motokoChannelsInput.setText("1,6,11");
        channelSetRow.addView(motokoChannelsInput, new LinearLayout.LayoutParams(0, dp(46), 1));
        motokoApplyChannelsButton = secondaryButton("Use Set");
        motokoApplyChannelsButton.setOnClickListener(v -> applyMotokoChannelSet(true));
        LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(dp(96), dp(46));
        applyParams.leftMargin = dp(8);
        channelSetRow.addView(motokoApplyChannelsButton, applyParams);
        panel.addView(channelSetRow);

        panel.addView(label("Channel time"));
        LinearLayout dwellRow = row();
        motokoDwellInput = input("400 ms");
        motokoDwellInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        motokoDwellInput.setText("400");
        dwellRow.addView(motokoDwellInput, new LinearLayout.LayoutParams(0, dp(46), 1));
        TextView dwellHint = text("ms dwell per channel while hopping", 12, MUTED, false);
        dwellHint.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams dwellHintParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        dwellHintParams.leftMargin = dp(8);
        dwellRow.addView(dwellHint, dwellHintParams);
        panel.addView(dwellRow);

        LinearLayout hopRow = row();
        motokoHopButton = secondaryButton("Hop Set");
        motokoHopButton.setEnabled(false);
        motokoHopButton.setOnClickListener(v -> startMotokoHop());
        hopRow.addView(motokoHopButton, new LinearLayout.LayoutParams(0, dp(44), 1));
        motokoStopHopButton = secondaryButton("Stop Hop");
        motokoStopHopButton.setEnabled(false);
        motokoStopHopButton.setOnClickListener(v -> stopMotokoHop());
        LinearLayout.LayoutParams stopHopParams = new LinearLayout.LayoutParams(0, dp(44), 1);
        stopHopParams.leftMargin = dp(8);
        hopRow.addView(motokoStopHopButton, stopHopParams);
        panel.addView(hopRow);

        motokoSavePcapButton = secondaryButton("Save PCAP");
        motokoSavePcapButton.setEnabled(false);
        motokoSavePcapButton.setOnClickListener(v -> saveMotokoPcap());
        LinearLayout.LayoutParams pcapParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(44)
        );
        pcapParams.setMargins(0, dp(4), 0, dp(4));
        panel.addView(motokoSavePcapButton, pcapParams);

        LinearLayout firmwarePanel = column();
        firmwarePanel.setPadding(dp(12), dp(10), dp(12), dp(10));
        round(firmwarePanel, PANEL_ALT, 14, LINE, 1);
        firmwarePanel.addView(text("Firmware", 12, MUTED, true));
        firmwarePanel.addView(text("Bundled D1 Mini radio-pipe image. Native flashing needs the ESP8266 USB bootloader path; export works now.", 12, MUTED, false));
        motokoSaveFirmwareButton = secondaryButton("Save Firmware BIN");
        motokoSaveFirmwareButton.setOnClickListener(v -> saveMotokoFirmware());
        firmwarePanel.addView(motokoSaveFirmwareButton, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));
        panel.addView(firmwarePanel);

        LinearLayout statsRow = row();
        motokoStats = smallStat(statsRow, "Frames", "0");
        motokoApCount = smallStat(statsRow, "APs", "0");
        motokoStationCount = smallStat(statsRow, "Stations", "0");
        panel.addView(statsRow);

        motokoTactical = new MotokoTacticalView(this);
        panel.addView(label("HUD view"));
        LinearLayout hudModeRow = row();
        hudModeRow.addView(motokoHudModeButton("All", MotokoTacticalView.MODE_ALL), new LinearLayout.LayoutParams(0, dp(40), 1));
        LinearLayout.LayoutParams clusterModeParams = new LinearLayout.LayoutParams(0, dp(40), 1);
        clusterModeParams.leftMargin = dp(6);
        hudModeRow.addView(motokoHudModeButton("Clusters", MotokoTacticalView.MODE_CLUSTERS), clusterModeParams);
        LinearLayout.LayoutParams linkModeParams = new LinearLayout.LayoutParams(0, dp(40), 1);
        linkModeParams.leftMargin = dp(6);
        hudModeRow.addView(motokoHudModeButton("Links", MotokoTacticalView.MODE_LINKS), linkModeParams);
        LinearLayout.LayoutParams stationModeParams = new LinearLayout.LayoutParams(0, dp(40), 1);
        stationModeParams.leftMargin = dp(6);
        hudModeRow.addView(motokoHudModeButton("Stations", MotokoTacticalView.MODE_STATIONS), stationModeParams);
        panel.addView(hudModeRow);

        LinearLayout.LayoutParams tacticalParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(760)
        );
        int hudBleed = dp(36);
        tacticalParams.setMargins(-hudBleed, dp(8), -hudBleed, dp(10));
        panel.addView(motokoTactical, tacticalParams);

        LinearLayout logPanel = column();
        logPanel.setPadding(dp(12), dp(10), dp(12), dp(10));
        round(logPanel, PANEL_ALT, 14, LINE, 1);
        logPanel.addView(text("Live radio feed", 12, MUTED, true));
        motokoLog = text("Waiting for SLIP frames at 1,000,000 baud.", 12, INK, false);
        motokoLog.setPadding(0, dp(6), 0, 0);
        logPanel.addView(motokoLog);
        panel.addView(logPanel);

        return panel;
    }

    private Button motokoHudModeButton(String label, int mode) {
        Button button = secondaryButton(label);
        button.setTag(mode);
        button.setOnClickListener(v -> {
            motokoHudMode = mode;
            styleMotokoHudModeButtons();
            if (motokoTactical != null) {
                motokoTactical.setFocusMode(mode);
            }
        });
        motokoHudModeButtons.add(button);
        styleMotokoHudModeButton(button, mode == motokoHudMode);
        return button;
    }

    private void styleMotokoHudModeButtons() {
        for (Button button : motokoHudModeButtons) {
            Object tag = button.getTag();
            int mode = tag instanceof Integer ? (Integer) tag : MotokoTacticalView.MODE_ALL;
            styleMotokoHudModeButton(button, mode == motokoHudMode);
        }
    }

    private void styleMotokoHudModeButton(Button button, boolean selected) {
        button.setTextColor(selected ? Color.WHITE : INK);
        round(button, selected ? ACCENT_DARK : SOFT, 14, selected ? 0 : LINE, selected ? 0 : 1);
    }

    private Button motokoChannelButton(String label, int channel) {
        Button button = secondaryButton(label);
        button.setEnabled(false);
        button.setOnClickListener(v -> sendMotokoChannel(channel));
        button.setTag("motoko-channel");
        return button;
    }

    private void registerUsbPermissionReceiver() {
        usbPermissionReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!ACTION_USB_PERMISSION.equals(intent.getAction())) {
                    return;
                }
                boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
                if (granted) {
                    connectMotoko();
                } else if (motokoStatus != null) {
                    motokoStatus.setText("USB permission denied. Connect again when you are ready.");
                }
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(usbPermissionReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(usbPermissionReceiver, filter);
        }
    }

    private void connectMotoko() {
        connectMotoko(false);
    }

    private void connectMotoko(boolean preserveSession) {
        if (motokoPort != null) {
            motokoStatus.setText("Motoko radio is already connected.");
            return;
        }
        motokoManualDisconnect = false;
        UsbManager manager = (UsbManager) getSystemService(USB_SERVICE);
        if (manager == null) {
            motokoStatus.setText("USB host service is unavailable on this device.");
            return;
        }
        List<UsbSerialDriver> drivers = UsbSerialProber.getDefaultProber().findAllDrivers(manager);
        if (drivers.isEmpty()) {
            motokoStatus.setText("No USB serial adapter found. Check the OTG cable and D1 Mini power.");
            motokoLog.setText("Supported adapters include common CH340, CP210x, FTDI, CDC ACM, and Prolific USB-UART chips.");
            return;
        }
        UsbSerialDriver driver = drivers.get(0);
        if (!manager.hasPermission(driver.getDevice())) {
            PendingIntent intent = PendingIntent.getBroadcast(
                    this,
                    0,
                    new Intent(ACTION_USB_PERMISSION).setPackage(getPackageName()),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            manager.requestPermission(driver.getDevice(), intent);
            motokoStatus.setText("Waiting for Android USB permission...");
            return;
        }

        motokoConnectButton.setEnabled(false);
        motokoStatus.setText("Opening " + driver.getDevice().getDeviceName() + " at 1,000,000 baud...");
        new Thread(() -> openMotokoDriver(manager, driver, preserveSession)).start();
    }

    private void openMotokoDriver(UsbManager manager, UsbSerialDriver driver, boolean preserveSession) {
        UsbDeviceConnection connection = null;
        UsbSerialPort port = null;
        try {
            connection = manager.openDevice(driver.getDevice());
            if (connection == null) {
                throw new IOException("Android did not open the USB device.");
            }
            port = driver.getPorts().get(0);
            port.open(connection);
            port.setParameters(MOTOKO_BAUD, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);

            UsbDeviceConnection finalConnection = connection;
            UsbSerialPort finalPort = port;
            synchronized (this) {
                motokoConnection = finalConnection;
                motokoPort = finalPort;
                motokoReading = true;
                motokoSlipPos = 0;
                motokoSlipEscaped = false;
                if (!preserveSession) {
                    motokoReconnectAttempts = 0;
                    motokoFrames = 0;
                    motokoBeacons = 0;
                    motokoProbes = 0;
                    motokoData = 0;
                    motokoDeauth = 0;
                    motokoChannel = 0;
                    motokoLastRssi = 0;
                    motokoAps.clear();
                    motokoStations.clear();
                    motokoApMap.clear();
                    motokoStationMap.clear();
                    motokoChannelCounts.clear();
                    motokoDeauthTimes.clear();
                    motokoNewApTimes.clear();
                    motokoPcapRecords.clear();
                }
                motokoLastEvent = preserveSession
                        ? "Reconnected. Continuing Motoko radio capture."
                        : "Connected. Waiting for Motoko radio frames.";
            }
            main.post(() -> {
                setMotokoConnectedUi(true);
                refreshMotokoUi();
            });
            readMotokoLoop(finalPort);
        } catch (Exception ex) {
            closeQuietly(port);
            if (connection != null) {
                connection.close();
            }
            String message = fallback(ex.getMessage(), ex.getClass().getSimpleName());
            main.post(() -> {
                setMotokoConnectedUi(false);
                motokoStatus.setText("Motoko connection failed: " + message);
            });
        }
    }

    private void readMotokoLoop(UsbSerialPort port) {
        byte[] buffer = new byte[4096];
        boolean shouldReconnect = false;
        String streamError = null;
        while (motokoReading) {
            try {
                int read = port.read(buffer, 250);
                if (read > 0) {
                    pushMotokoSlip(buffer, read);
                }
            } catch (IOException ex) {
                if (motokoReading) {
                    streamError = fallback(ex.getMessage(), ex.getClass().getSimpleName());
                    shouldReconnect = !motokoManualDisconnect;
                }
                break;
            }
        }
        UsbDeviceConnection connectionToClose = null;
        synchronized (this) {
            motokoReading = false;
            if (motokoPort == port) {
                motokoPort = null;
                connectionToClose = motokoConnection;
                motokoConnection = null;
            }
        }
        closeQuietly(port);
        if (connectionToClose != null) {
            connectionToClose.close();
        }
        boolean reconnect = shouldReconnect;
        String error = streamError;
        main.post(() -> {
            stopMotokoHop();
            setMotokoConnectedUi(false);
            if (reconnect && motokoReconnectAttempts < 2) {
                motokoReconnectAttempts++;
                motokoStatus.setText("USB stream hiccup: " + fallback(error, "unknown error") +
                        ". Reconnecting, keeping captured data...");
                main.postDelayed(() -> connectMotoko(true), 1200);
            } else if (reconnect) {
                motokoStatus.setText("USB stream paused after reconnect attempts. Tap Connect to resume. Last error: " +
                        fallback(error, "unknown error"));
            }
        });
    }

    private void disconnectMotoko() {
        motokoManualDisconnect = true;
        motokoReading = false;
        stopMotokoHop();
        UsbSerialPort port;
        UsbDeviceConnection connection;
        synchronized (this) {
            port = motokoPort;
            connection = motokoConnection;
            motokoPort = null;
            motokoConnection = null;
        }
        closeQuietly(port);
        if (connection != null) {
            connection.close();
        }
        if (motokoStatus != null) {
            motokoStatus.setText("Motoko radio disconnected.");
            setMotokoConnectedUi(false);
        }
    }

    private boolean applyMotokoChannelSet(boolean sendFirst) {
        String spec = motokoChannelsInput == null ? "" : motokoChannelsInput.getText().toString();
        try {
            List<Integer> channels = parseMotokoChannels(spec);
            int dwellMs = parseMotokoDwellMs(motokoDwellInput == null ? "" : motokoDwellInput.getText().toString());
            synchronized (this) {
                motokoHopChannels = channels;
                motokoHopIndex = 0;
                motokoChannelDwellMs = dwellMs;
            }
            String compact = motokoChannelSpec(channels);
            if (motokoChannelsInput != null) {
                motokoChannelsInput.setText(compact);
                motokoChannelsInput.setSelection(motokoChannelsInput.getText().length());
            }
            if (motokoDwellInput != null) {
                motokoDwellInput.setText(String.valueOf(dwellMs));
                motokoDwellInput.setSelection(motokoDwellInput.getText().length());
            }
            motokoStatus.setText("Channel set ready: " + compact + " at " + dwellMs + " ms dwell.");
            if (sendFirst && motokoPort != null) {
                sendMotokoChannel(channels.get(0));
            }
            return true;
        } catch (IllegalArgumentException ex) {
            motokoStatus.setText(ex.getMessage());
            return false;
        }
    }

    private void startMotokoHop() {
        if (motokoPort == null) {
            motokoStatus.setText("Connect the Motoko radio before hopping channels.");
            return;
        }
        if (!applyMotokoChannelSet(false)) {
            return;
        }
        List<Integer> channels;
        synchronized (this) {
            channels = new ArrayList<>(motokoHopChannels);
        }
        if (channels.isEmpty()) {
            motokoStatus.setText("Enter channels like 1-11, 1,6,11, or 1-3,11.");
            return;
        }
        motokoHopping = true;
        motokoHopIndex = 0;
        motokoHopButton.setText("Hopping");
        motokoHopButton.setEnabled(false);
        motokoStopHopButton.setEnabled(true);
        int dwellMs;
        synchronized (this) {
            dwellMs = motokoChannelDwellMs;
        }
        motokoStatus.setText("Hopping channels: " + motokoChannelSpec(channels) + " at " + dwellMs + " ms dwell.");
        main.removeCallbacks(motokoHopTick);
        main.post(motokoHopTick);
    }

    private void stopMotokoHop() {
        motokoHopping = false;
        main.removeCallbacks(motokoHopTick);
        if (motokoHopButton != null) {
            motokoHopButton.setText("Hop Set");
            motokoHopButton.setEnabled(motokoPort != null);
        }
        if (motokoStopHopButton != null) {
            motokoStopHopButton.setEnabled(false);
        }
    }

    private static List<Integer> parseMotokoChannels(String spec) {
        if (spec == null || spec.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter channels like 1-11, 1,6,11, or 1-3,11.");
        }
        LinkedHashSet<Integer> out = new LinkedHashSet<>();
        String[] parts = spec.split(",");
        for (String rawPart : parts) {
            String part = rawPart.trim();
            if (part.isEmpty()) {
                continue;
            }
            int dash = part.indexOf('-');
            if (dash >= 0) {
                if (dash == 0 || dash == part.length() - 1 || part.indexOf('-', dash + 1) >= 0) {
                    throw new IllegalArgumentException("Channel ranges should look like 1-11 or 1-3,11.");
                }
                int start = parseMotokoChannel(part.substring(0, dash));
                int end = parseMotokoChannel(part.substring(dash + 1));
                if (start > end) {
                    throw new IllegalArgumentException("Channel ranges must count upward, like 1-11.");
                }
                for (int ch = start; ch <= end; ch++) {
                    out.add(ch);
                }
            } else {
                out.add(parseMotokoChannel(part));
            }
        }
        if (out.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one channel from 1 to 14.");
        }
        return new ArrayList<>(out);
    }

    private static int parseMotokoChannel(String value) {
        try {
            int channel = Integer.parseInt(value.trim());
            if (channel < 1 || channel > 14) {
                throw new IllegalArgumentException("Motoko channels must be between 1 and 14.");
            }
            return channel;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Channel sets can use numbers, commas, and ranges only.");
        }
    }

    private static int parseMotokoDwellMs(String value) {
        String clean = value == null ? "" : value.trim().toLowerCase(Locale.US).replace("ms", "").trim();
        if (clean.isEmpty()) {
            return 400;
        }
        try {
            int dwellMs = Integer.parseInt(clean);
            if (dwellMs < 100 || dwellMs > 60000) {
                throw new IllegalArgumentException("Channel time must be between 100 and 60000 ms.");
            }
            return dwellMs;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Channel time should be milliseconds, like 400 or 5000.");
        }
    }

    private static String motokoChannelSpec(List<Integer> channels) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < channels.size()) {
            Integer item = channels.get(i);
            if (item == null) {
                i++;
                continue;
            }
            int start = item;
            int end = start;
            int next = i + 1;
            while (next < channels.size() && channels.get(next) != null && channels.get(next) == end + 1) {
                end = channels.get(next);
                next++;
            }
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(start);
            if (end > start) {
                out.append('-').append(end);
            }
            i = next;
        }
        return out.length() == 0 ? "1,6,11" : out.toString();
    }

    private void sendMotokoChannel(int channel) {
        UsbSerialPort port = motokoPort;
        if (port == null) {
            motokoStatus.setText("Connect the Motoko radio before changing channels.");
            return;
        }
        byte[] command = slipEncode(new byte[]{0x01, (byte) channel});
        new Thread(() -> {
            try {
                port.write(command, 1000);
                synchronized (this) {
                    motokoChannel = channel;
                    motokoLastEvent = "Channel command sent: " + channel;
                }
                main.post(this::refreshMotokoUi);
            } catch (IOException ex) {
                String message = fallback(ex.getMessage(), ex.getClass().getSimpleName());
                main.post(() -> motokoStatus.setText("Channel command failed: " + message));
            }
        }).start();
    }

    private void pushMotokoSlip(byte[] bytes, int length) {
        for (int i = 0; i < length; i++) {
            int value = bytes[i] & 0xff;
            if (value == 0xc0) {
                if (motokoSlipPos > 0) {
                    byte[] frame = Arrays.copyOf(motokoSlipBuffer, motokoSlipPos);
                    motokoSlipPos = 0;
                    motokoSlipEscaped = false;
                    handleMotokoFrame(frame);
                }
                continue;
            }
            if (value == 0xdb) {
                motokoSlipEscaped = true;
                continue;
            }
            if (motokoSlipEscaped) {
                if (value == 0xdc) {
                    value = 0xc0;
                } else if (value == 0xdd) {
                    value = 0xdb;
                }
                motokoSlipEscaped = false;
            }
            if (motokoSlipPos >= motokoSlipBuffer.length) {
                motokoSlipPos = 0;
                motokoSlipEscaped = false;
                continue;
            }
            motokoSlipBuffer[motokoSlipPos++] = (byte) value;
        }
    }

    private void handleMotokoFrame(byte[] raw) {
        if (raw.length < 15 || (raw[0] & 0xff) != 0x03) {
            return;
        }
        int frameStart = 13;
        int fc0 = raw[frameStart] & 0xff;
        int type = (fc0 >> 2) & 0x03;
        int subtype = (fc0 >> 4) & 0x0f;
        int fc1 = raw.length > frameStart + 1 ? raw[frameStart + 1] & 0xff : 0;
        int rssi = raw[1];
        int channel = raw[11] & 0x0f;
        String event = "Frame type " + type + "/" + subtype + "  " + rssi + " dBm";
        long now = System.currentTimeMillis();

        synchronized (this) {
            motokoFrames++;
            motokoLastRssi = rssi;
            recordMotokoPcap(raw, now, rssi, channel);
            if (channel > 0) {
                motokoChannel = channel;
                motokoChannelCounts.put(String.valueOf(channel),
                        motokoChannelCounts.containsKey(String.valueOf(channel))
                                ? motokoChannelCounts.get(String.valueOf(channel)) + 1
                                : 1);
            }

            if (type == 0 && (subtype == 8 || subtype == 5)) {
                motokoBeacons++;
                String bssid = macAt(raw, frameStart + 16);
                String ssid = ssidFromIes(raw, frameStart + 36);
                int advertisedChannel = channelFromIes(raw, frameStart + 36, channel);
                if (bssid != null) {
                    motokoAps.add(bssid);
                    MotokoAp ap = motokoApMap.get(bssid);
                    if (ap == null) {
                        ap = new MotokoAp(bssid);
                        motokoApMap.put(bssid, ap);
                        motokoNewApTimes.add(now);
                    }
                    ap.ssid = fallback(ssid, ap.ssid);
                    ap.channel = advertisedChannel > 0 ? advertisedChannel : channel;
                    ap.security = securityFromIes(raw, frameStart + 36, privacyBit(raw, frameStart), ap.security);
                    ap.phy = phyFromIes(raw, frameStart + 36, ap.phy);
                    ap.pmf = Math.max(ap.pmf, pmfFromRsn(raw, frameStart + 36));
                    ap.wps = ap.wps || hasWps(raw, frameStart + 36);
                    ap.packets++;
                    ap.rssiSum += rssi;
                    ap.rssiCount++;
                    ap.lastSeen = now;
                }
                event = (subtype == 8 ? "Beacon" : "Probe response") + "  " +
                        fallback(ssid, "Hidden SSID") + "  " + fallback(bssid, "unknown BSSID") +
                        "  ch " + fallback(advertisedChannel > 0 ? String.valueOf(advertisedChannel) : null, "?") +
                        "  " + rssi + " dBm";
            } else if (type == 0 && subtype == 4) {
                motokoProbes++;
                String station = macAt(raw, frameStart + 10);
                String ssid = ssidFromIes(raw, frameStart + 24);
                if (station != null && !isGroupMac(station)) {
                    motokoStations.add(station);
                    MotokoStation client = motokoStationMap.get(station);
                    if (client == null) {
                        client = new MotokoStation(station);
                        motokoStationMap.put(station, client);
                    }
                    if (ssid != null && !"Hidden SSID".equals(ssid)) {
                        client.probes.add(ssid);
                    }
                    client.packets++;
                    client.rssiSum += rssi;
                    client.rssiCount++;
                    client.lastSeen = now;
                }
                event = "Probe request  " + fallback(station, "unknown station") +
                        "  " + fallback(ssid, "wildcard SSID") + "  " + rssi + " dBm";
            } else if (type == 0 && (subtype == 10 || subtype == 12)) {
                motokoDeauth++;
                String source = macAt(raw, frameStart + 10);
                String dest = macAt(raw, frameStart + 4);
                String bssid = fallback(macAt(raw, frameStart + 16), source);
                if (source != null && !isGroupMac(source)) {
                    motokoStations.add(source);
                    MotokoStation client = motokoStationMap.get(source);
                    if (client == null) {
                        client = new MotokoStation(source);
                        motokoStationMap.put(source, client);
                    }
                    client.packets++;
                    client.rssiSum += rssi;
                    client.rssiCount++;
                    client.lastSeen = now;
                }
                if (bssid != null && motokoApMap.containsKey(bssid)) {
                    MotokoAp ap = motokoApMap.get(bssid);
                    ap.deauths++;
                    ap.lastSeen = now;
                }
                motokoDeauthTimes.add(now);
                event = (subtype == 10 ? "Disassociation" : "Deauthentication") +
                        "  " + fallback(source, "?") + " -> " + fallback(dest, "?") +
                        "  " + rssi + " dBm";
            } else if (type == 2) {
                motokoData++;
                String addr1 = macAt(raw, frameStart + 4);
                String addr2 = macAt(raw, frameStart + 10);
                String addr3 = macAt(raw, frameStart + 16);
                String bssid;
                String station;
                boolean toDs = (fc1 & 0x01) != 0;
                boolean fromDs = (fc1 & 0x02) != 0;
                if (toDs && !fromDs) {
                    bssid = addr1;
                    station = addr2;
                } else if (!toDs && fromDs) {
                    bssid = addr2;
                    station = addr1;
                } else {
                    bssid = addr3;
                    station = addr2;
                }
                boolean stationIsClient = station != null && !isGroupMac(station);
                if (stationIsClient) {
                    motokoStations.add(station);
                    MotokoStation client = motokoStationMap.get(station);
                    if (client == null) {
                        client = new MotokoStation(station);
                        motokoStationMap.put(station, client);
                    }
                    client.bssid = bssid;
                    if (bssid != null && !isGroupMac(bssid)) {
                        client.bssids.add(bssid);
                    }
                    client.data++;
                    client.packets++;
                    client.rssiSum += rssi;
                    client.rssiCount++;
                    client.lastSeen = now;
                }
                if (bssid != null && motokoApMap.containsKey(bssid)) {
                    MotokoAp ap = motokoApMap.get(bssid);
                    if (stationIsClient) {
                        ap.clients.add(station);
                    }
                    ap.data++;
                    ap.packets++;
                    ap.lastSeen = now;
                }
                event = "Data frame  " + fallback(station, "?") + " via " + fallback(bssid, "?") +
                        "  " + rssi + " dBm";
            }
            pruneMotokoWindows(now);
            motokoLastEvent = event;
        }

        if (now - motokoLastUiMs > 400) {
            motokoLastUiMs = now;
            main.post(this::refreshMotokoUi);
        }
    }

    private void refreshMotokoUi() {
        int frames;
        int beacons;
        int probes;
        int data;
        int deauth;
        int aps;
        int stations;
        int channel;
        int rssi;
        int pcapFrames;
        String event;
        MotokoSnapshot snapshot;
        synchronized (this) {
            frames = motokoFrames;
            beacons = motokoBeacons;
            probes = motokoProbes;
            data = motokoData;
            deauth = motokoDeauth;
            aps = motokoAps.size();
            stations = motokoStations.size();
            channel = motokoChannel;
            rssi = motokoLastRssi;
            pcapFrames = motokoPcapRecords.size();
            event = motokoLastEvent;
            Map<String, String> ouiSnapshot = new HashMap<>(ouiLookup);
            snapshot = MotokoSnapshot.from(motokoApMap, motokoStationMap, motokoChannelCounts,
                    ouiSnapshot, motokoDeauthTimes.size(), motokoNewApTimes.size(), beacons, probes, data, deauth, channel);
        }
        if (motokoStats != null) {
            motokoStats.setText(String.valueOf(frames));
            motokoApCount.setText(String.valueOf(aps));
            motokoStationCount.setText(String.valueOf(stations));
            motokoStatus.setText((motokoPort == null ? "Motoko radio idle." : "Motoko radio connected.") +
                    " Channel " + (channel > 0 ? channel : "?") +
                    (rssi < 0 ? "  Last RSSI " + rssi + " dBm." : ""));
            motokoLog.setText(event + "\n\nBeacons: " + beacons +
                    "  Probes: " + probes +
                    "  Data: " + data +
                    "  Deauth/disassoc: " + deauth +
                    "\nPCAP buffer: " + pcapFrames + " frames");
            if (motokoTactical != null) {
                motokoTactical.setSnapshot(snapshot);
            }
            if (motokoSavePcapButton != null) {
                synchronized (this) {
                    motokoSavePcapButton.setEnabled(!motokoPcapRecords.isEmpty());
                }
            }
        }
    }

    private void recordMotokoPcap(byte[] raw, long now, int rssi, int channel) {
        if (raw.length <= 13) {
            return;
        }
        byte[] frame = Arrays.copyOfRange(raw, 13, raw.length);
        frame = sanitizeWifiFrame(frame);
        if (frame.length < 10) {
            return;
        }
        motokoPcapRecords.add(new PcapRecord(now, rssi, channel, frame));
        while (motokoPcapRecords.size() > MAX_PCAP_RECORDS) {
            motokoPcapRecords.remove(0);
        }
    }

    private void saveMotokoPcap() {
        List<PcapRecord> records;
        synchronized (this) {
            records = new ArrayList<>(motokoPcapRecords);
        }
        if (records.isEmpty()) {
            motokoStatus.setText("No Motoko frames captured yet.");
            return;
        }
        motokoSavePcapButton.setEnabled(false);
        motokoStatus.setText("Writing " + records.size() + " captured frames to PCAP...");
        new Thread(() -> {
            String name = "motoko-android-" +
                    new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) +
                    ".pcap";
            try {
                Uri uri = writeBytesToDownloads(name, "application/vnd.tcpdump.pcap", buildMotokoPcap(records));
                main.post(() -> {
                    motokoStatus.setText("Saved " + name + " to Downloads/Motoko-Android.");
                    motokoLog.setText("PCAP export ready for Wireshark: " + name +
                            "\n\nFrames: " + records.size() +
                            (uri != null ? "\nURI: " + uri : ""));
                    motokoSavePcapButton.setEnabled(true);
                });
            } catch (IOException ex) {
                String message = fallback(ex.getMessage(), ex.getClass().getSimpleName());
                main.post(() -> {
                    motokoStatus.setText("PCAP export failed: " + message);
                    motokoSavePcapButton.setEnabled(true);
                });
            }
        }).start();
    }

    private void saveMotokoFirmware() {
        if (motokoSaveFirmwareButton != null) {
            motokoSaveFirmwareButton.setEnabled(false);
        }
        motokoStatus.setText("Writing bundled Motoko firmware to Downloads...");
        new Thread(() -> {
            try {
                byte[] firmware = readAssetBytes(MOTOKO_FIRMWARE_ASSET);
                String name = "motoko-radio-pipe.bin";
                Uri uri = writeBytesToDownloads(name, "application/octet-stream", firmware);
                main.post(() -> {
                    motokoStatus.setText("Saved " + name + " to Downloads/Motoko-Android.");
                    motokoLog.setText("Firmware export ready: " + name +
                            "\n\nSize: " + firmware.length + " bytes" +
                            "\nNative in-app flashing is possible, but still needs the ESP8266 ROM bootloader implementation." +
                            (uri != null ? "\nURI: " + uri : ""));
                    if (motokoSaveFirmwareButton != null) {
                        motokoSaveFirmwareButton.setEnabled(true);
                    }
                });
            } catch (IOException ex) {
                String message = fallback(ex.getMessage(), ex.getClass().getSimpleName());
                main.post(() -> {
                    motokoStatus.setText("Firmware export failed: " + message);
                    if (motokoSaveFirmwareButton != null) {
                        motokoSaveFirmwareButton.setEnabled(true);
                    }
                });
            }
        }).start();
    }

    private byte[] readAssetBytes(String assetPath) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = getAssets().open(assetPath)) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
        return out.toByteArray();
    }

    private Uri writeBytesToDownloads(String name, String mimeType, byte[] bytes) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Motoko-Android");
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                throw new IOException("Android did not allocate a Downloads file.");
            }
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) {
                    throw new IOException("Android did not open the Downloads file.");
                }
                out.write(bytes);
            }
            return uri;
        }
        File dir = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Motoko-Android");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create " + dir.getAbsolutePath());
        }
        File file = new File(dir, name);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
        return Uri.fromFile(file);
    }

    private static byte[] buildMotokoPcap(List<PcapRecord> records) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        le32(out, 0xa1b2c3d4);
        le16(out, 2);
        le16(out, 4);
        le32(out, 0);
        le32(out, 0);
        le32(out, 262144);
        le32(out, 127);
        for (PcapRecord record : records) {
            byte[] radiotap = motokoRadiotap(record.channel, record.rssi);
            int length = radiotap.length + record.frame.length;
            le32(out, (int) (record.timeMs / 1000));
            le32(out, (int) ((record.timeMs % 1000) * 1000));
            le32(out, length);
            le32(out, length);
            out.write(radiotap, 0, radiotap.length);
            out.write(record.frame, 0, record.frame.length);
        }
        return out.toByteArray();
    }

    private static byte[] motokoRadiotap(int channel, int rssi) {
        int safeChannel = Math.max(1, Math.min(14, channel));
        int frequency = safeChannel == 14 ? 2484 : 2407 + safeChannel * 5;
        byte[] data = new byte[13];
        data[0] = 0;
        data[1] = 0;
        putLe16(data, 2, 13);
        putLe32(data, 4, 0x00000028);
        putLe16(data, 8, frequency);
        putLe16(data, 10, 0x0080);
        data[12] = (byte) rssi;
        return data;
    }

    private static byte[] sanitizeWifiFrame(byte[] frame) {
        if (frame.length < 24) {
            return frame;
        }
        int type = (frame[0] & 0x0c) >> 2;
        int subtype = (frame[0] & 0xf0) >> 4;
        if (type != 0) {
            return frame;
        }
        int fixed;
        if (subtype == 8 || subtype == 5) {
            fixed = 12;
        } else if (subtype == 4) {
            fixed = 0;
        } else {
            return frame;
        }
        int pos = 24 + fixed;
        if (pos >= frame.length) {
            return frame;
        }
        int lastGood = pos;
        while (pos + 2 <= frame.length) {
            int id = frame[pos] & 0xff;
            int length = frame[pos + 1] & 0xff;
            int next = pos + 2 + length;
            if (next > frame.length) {
                break;
            }
            if (length == 0 && id != 0) {
                break;
            }
            pos = next;
            lastGood = pos;
        }
        return lastGood < frame.length ? Arrays.copyOf(frame, lastGood) : frame;
    }

    private static void le16(ByteArrayOutputStream out, int value) {
        out.write(value & 0xff);
        out.write((value >> 8) & 0xff);
    }

    private static void le32(ByteArrayOutputStream out, int value) {
        out.write(value & 0xff);
        out.write((value >> 8) & 0xff);
        out.write((value >> 16) & 0xff);
        out.write((value >> 24) & 0xff);
    }

    private static void putLe16(byte[] data, int offset, int value) {
        data[offset] = (byte) (value & 0xff);
        data[offset + 1] = (byte) ((value >> 8) & 0xff);
    }

    private static void putLe32(byte[] data, int offset, int value) {
        putLe16(data, offset, value);
        putLe16(data, offset + 2, value >> 16);
    }

    private void pruneMotokoWindows(long now) {
        pruneTimes(motokoDeauthTimes, now, 10000);
        pruneTimes(motokoNewApTimes, now, 12000);
        Iterator<Map.Entry<String, MotokoAp>> apIt = motokoApMap.entrySet().iterator();
        while (apIt.hasNext()) {
            if (now - apIt.next().getValue().lastSeen > 300000) {
                apIt.remove();
            }
        }
        Iterator<Map.Entry<String, MotokoStation>> stIt = motokoStationMap.entrySet().iterator();
        while (stIt.hasNext()) {
            if (now - stIt.next().getValue().lastSeen > 300000) {
                stIt.remove();
            }
        }
    }

    private static void pruneTimes(List<Long> values, long now, long windowMs) {
        Iterator<Long> it = values.iterator();
        while (it.hasNext()) {
            if (now - it.next() > windowMs) {
                it.remove();
            }
        }
    }

    private static boolean privacyBit(byte[] raw, int frameStart) {
        int cap = frameStart + 34;
        return cap + 1 < raw.length && (raw[cap] & 0x10) != 0;
    }

    private static int channelFromIes(byte[] raw, int start, int fallbackChannel) {
        byte[] ds = firstIe(raw, start, 3);
        if (ds != null && ds.length > 0) {
            return ds[0] & 0xff;
        }
        return fallbackChannel;
    }

    private static String securityFromIes(byte[] raw, int start, boolean privacy, String previous) {
        byte[] rsn = firstIe(raw, start, 48);
        if (rsn != null) {
            List<Integer> akms = rsnAkms(rsn);
            if (akms.contains(8) || akms.contains(9)) {
                return akms.contains(2) || akms.contains(6) ? "WPA2/3" : "WPA3";
            }
            if (akms.contains(18)) {
                return "OWE";
            }
            if (akms.contains(1) || akms.contains(3) || akms.contains(5)) {
                return "WPA2-E";
            }
            if (akms.contains(11) || akms.contains(12)) {
                return "WPA3-E";
            }
            return "WPA2";
        }
        if (hasVendorIe(raw, start, 0x01)) {
            return "WPA";
        }
        if (privacy) {
            return fallback(previous, "ENC?");
        }
        return "OPEN";
    }

    private static int pmfFromRsn(byte[] raw, int start) {
        byte[] rsn = firstIe(raw, start, 48);
        if (rsn == null) {
            return 0;
        }
        try {
            int offset = 2 + 4;
            int pairwise = little16(rsn, offset);
            offset += 2 + 4 * pairwise;
            int akm = little16(rsn, offset);
            offset += 2 + 4 * akm;
            if (offset + 1 < rsn.length) {
                int caps = little16(rsn, offset);
                return (caps & 0x80) != 0 ? 2 : ((caps & 0x40) != 0 ? 1 : 0);
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static List<Integer> rsnAkms(byte[] rsn) {
        List<Integer> out = new ArrayList<>();
        try {
            int offset = 2 + 4;
            int pairwise = little16(rsn, offset);
            offset += 2 + 4 * pairwise;
            int akm = little16(rsn, offset);
            offset += 2;
            for (int i = 0; i < akm && offset + 3 < rsn.length; i++) {
                out.add(rsn[offset + 3] & 0xff);
                offset += 4;
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static String phyFromIes(byte[] raw, int start, String previous) {
        if (hasHeCapabilities(raw, start)) {
            return "11ax";
        }
        if (firstIe(raw, start, 191) != null) {
            return "11ac";
        }
        if (firstIe(raw, start, 45) != null) {
            return "11n";
        }
        return fallback(previous, "11g");
    }

    private static boolean hasWps(byte[] raw, int start) {
        return hasVendorIe(raw, start, 0x04);
    }

    private static boolean hasVendorIe(byte[] raw, int start, int vendorType) {
        int index = start;
        while (index + 2 <= raw.length) {
            int id = raw[index] & 0xff;
            int length = raw[index + 1] & 0xff;
            int valueStart = index + 2;
            int next = valueStart + length;
            if (next > raw.length) {
                return false;
            }
            if (id == 221 && length >= 4 &&
                    (raw[valueStart] & 0xff) == 0x00 &&
                    (raw[valueStart + 1] & 0xff) == 0x50 &&
                    (raw[valueStart + 2] & 0xff) == 0xf2 &&
                    (raw[valueStart + 3] & 0xff) == vendorType) {
                return true;
            }
            index = next;
        }
        return false;
    }

    private static boolean hasHeCapabilities(byte[] raw, int start) {
        int index = start;
        while (index + 2 <= raw.length) {
            int id = raw[index] & 0xff;
            int length = raw[index + 1] & 0xff;
            int valueStart = index + 2;
            int next = valueStart + length;
            if (next > raw.length) {
                return false;
            }
            if (id == 255 && length > 0 && (raw[valueStart] & 0xff) == 35) {
                return true;
            }
            index = next;
        }
        return false;
    }

    private static byte[] firstIe(byte[] raw, int start, int wantedId) {
        int index = start;
        while (index + 2 <= raw.length) {
            int id = raw[index] & 0xff;
            int length = raw[index + 1] & 0xff;
            int valueStart = index + 2;
            int next = valueStart + length;
            if (next > raw.length) {
                return null;
            }
            if (id == wantedId) {
                return Arrays.copyOfRange(raw, valueStart, next);
            }
            index = next;
        }
        return null;
    }

    private static int little16(byte[] data, int offset) {
        if (offset + 1 >= data.length) {
            throw new IllegalArgumentException("short field");
        }
        return (data[offset] & 0xff) | ((data[offset + 1] & 0xff) << 8);
    }

    private void setMotokoConnectedUi(boolean connected) {
        if (motokoConnectButton == null) {
            return;
        }
        motokoConnectButton.setEnabled(!connected);
        motokoDisconnectButton.setEnabled(connected);
        motokoHopButton.setEnabled(connected && !motokoHopping);
        motokoStopHopButton.setEnabled(connected && motokoHopping);
        if (motokoApplyChannelsButton != null) {
            motokoApplyChannelsButton.setEnabled(true);
        }
        if (motokoSavePcapButton != null) {
            synchronized (this) {
                motokoSavePcapButton.setEnabled(!motokoPcapRecords.isEmpty());
            }
        }
        setTaggedButtonsEnabled(motokoSection, "motoko-channel", connected);
        if (!connected) {
            motokoHopping = false;
            motokoHopButton.setText("Hop Set");
        }
    }

    private void setTaggedButtonsEnabled(View view, String tag, boolean enabled) {
        if (view == null) {
            return;
        }
        Object value = view.getTag();
        if (view instanceof Button && tag.equals(value)) {
            view.setEnabled(enabled);
        }
        if (view instanceof LinearLayout) {
            LinearLayout group = (LinearLayout) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setTaggedButtonsEnabled(group.getChildAt(i), tag, enabled);
            }
        }
    }

    private static byte[] slipEncode(byte[] payload) {
        byte[] buffer = new byte[payload.length * 2 + 2];
        int out = 0;
        buffer[out++] = (byte) 0xc0;
        for (byte item : payload) {
            int value = item & 0xff;
            if (value == 0xc0) {
                buffer[out++] = (byte) 0xdb;
                buffer[out++] = (byte) 0xdc;
            } else if (value == 0xdb) {
                buffer[out++] = (byte) 0xdb;
                buffer[out++] = (byte) 0xdd;
            } else {
                buffer[out++] = item;
            }
        }
        buffer[out++] = (byte) 0xc0;
        return Arrays.copyOf(buffer, out);
    }

    private static String macAt(byte[] data, int offset) {
        if (offset < 0 || offset + 5 >= data.length) {
            return null;
        }
        return String.format(Locale.US, "%02x:%02x:%02x:%02x:%02x:%02x",
                data[offset] & 0xff,
                data[offset + 1] & 0xff,
                data[offset + 2] & 0xff,
                data[offset + 3] & 0xff,
                data[offset + 4] & 0xff,
                data[offset + 5] & 0xff);
    }

    private static String ssidFromIes(byte[] data, int start) {
        int index = start;
        while (index + 2 <= data.length) {
            int id = data[index] & 0xff;
            int length = data[index + 1] & 0xff;
            int valueStart = index + 2;
            int next = valueStart + length;
            if (next > data.length) {
                return null;
            }
            if (id == 0) {
                if (length == 0) {
                    return "Hidden SSID";
                }
                String ssid = new String(data, valueStart, length, StandardCharsets.UTF_8)
                        .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")
                        .trim();
                return ssid.isEmpty() ? "Hidden SSID" : ssid;
            }
            index = next;
        }
        return null;
    }

    private static void closeQuietly(UsbSerialPort port) {
        if (port == null) {
            return;
        }
        try {
            port.close();
        } catch (IOException ignored) {
        }
    }

    private void startScan(boolean monitorRun) {
        if (progress != null && progress.getVisibility() == View.VISIBLE) {
            statusText.setText("Scan already running.");
            return;
        }
        final String cidr = cidrInput.getText().toString().trim();
        final List<Integer> ports;
        final List<String> hosts;
        try {
            ports = parsePorts(portsInput.getText().toString());
            hosts = hostsForCidr(cidr);
        } catch (IllegalArgumentException ex) {
            statusText.setText(ex.getMessage());
            return;
        }

        setScanControlsEnabled(false, monitorRun ? "Monitoring" : "Scanning");
        progress.setVisibility(View.VISIBLE);
        statusText.setText((monitorRun ? "Monitor scan: " : "Scanning ") + hosts.size() + " hosts...");
        if (monitorRun) {
            monitorRunCount++;
            updateMonitorDetail("Monitor scan " + monitorRunCount + " running. Next scan after this pass completes.");
        } else {
            updateMonitorDetail(monitorActive
                    ? "Monitor is on. Manual scan running now; scheduled scans continue every 30 seconds."
                    : "Monitor idle. Manual scan running now.");
        }
        nmapOutput.setText("Advanced engine idle. Local scan results are shown in the device list.");
        toolsOutput.setText("Engineer tools idle. Start Ping, DNS, TLS, or UPnP when you need target-specific checks.");
        results.removeAllViews();
        results.addView(empty(monitorRun ? "Monitor scan in progress..." : "Scanning network..."));

        scannerPool = Executors.newFixedThreadPool(Math.min(96, Math.max(8, hosts.size())));
        new Thread(() -> {
            long started = System.currentTimeMillis();
            Map<String, String> macs = readArpTable();
            List<Device> found = new ArrayList<>();
            List<Future<Device>> futures = new ArrayList<>();

            for (String host : hosts) {
                futures.add(scannerPool.submit(new HostScan(host, ports, macs)));
            }

            int completed = 0;
            for (Future<Device> future : futures) {
                try {
                    Device device = future.get();
                    if (device.alive || device.mac != null || !device.openPorts.isEmpty()) {
                        found.add(device);
                    }
                } catch (Exception ignored) {
                }
                completed++;
                int done = completed;
                main.post(() -> statusText.setText((monitorRun ? "Monitor scanned " : "Scanned ") + done + " of " + hosts.size() + " hosts..."));
            }

            Collections.sort(found, (a, b) -> Long.compare(ipToLong(a.ip), ipToLong(b.ip)));
            List<Device> enriched = mergeInventory(found);
            double seconds = (System.currentTimeMillis() - started) / 1000.0;
            ScanSummary summary = new ScanSummary(cidr, hosts.size(), enriched.size(), seconds);
            saveHistory(summary, enriched, monitorRun ? "Monitor scan" : "Local scan");
            main.post(() -> renderScan(enriched, summary, monitorRun));
        }).start();
    }

    private void renderScan(List<Device> devices, ScanSummary summary, boolean monitorRun) {
        lastDevices = devices;
        setScanControlsEnabled(true, "Scan Network");
        progress.setVisibility(View.GONE);
        statusText.setText(devices.isEmpty()
                ? (monitorRun ? "Monitor scan complete. No devices responded." : "Scan complete. No devices responded.")
                : (monitorRun ? "Monitor scan complete. Device list updated." : "Scan complete. Tap a device for details."));
        if (monitorRun) {
            updateMonitorDetail("Monitor on. Last scan " + nowTime() + ". Next scan in about 30 seconds.");
        } else if (!monitorActive) {
            updateMonitorDetail("Monitor idle. Last manual scan " + nowTime() + ".");
        }
        deviceCount.setText(String.valueOf(summary.deviceTotal));
        hostCount.setText(String.valueOf(summary.hostTotal));
        durationText.setText(String.format(Locale.US, "%.1fs", summary.seconds));

        results.removeAllViews();
        if (devices.isEmpty()) {
            results.addView(empty("No responsive devices found."));
        } else {
            for (Device device : devices) {
                results.addView(deviceCard(device));
            }
        }
        renderHistory();
    }

    private void startArpSweep() {
        if (progress != null && progress.getVisibility() == View.VISIBLE) {
            statusText.setText("Scan already running.");
            return;
        }

        final String cidr = cidrInput.getText().toString().trim();
        final List<String> hosts;
        try {
            hosts = hostsForCidr(cidr);
        } catch (IllegalArgumentException ex) {
            statusText.setText(ex.getMessage());
            return;
        }

        setScanControlsEnabled(false, "Refreshing");
        arpButton.setText("Refreshing");
        progress.setVisibility(View.VISIBLE);
        statusText.setText("Refreshing Android neighbor cache across " + hosts.size() + " hosts...");
        updateMonitorDetail(monitorActive
                ? "Monitor is on. Neighbor refresh running now; scheduled scans continue after this action."
                : "Monitor idle. Neighbor refresh running now.");
        nmapOutput.setText(resultHeader("Neighbor Refresh", cidr) +
                "Sending lightweight probes, then reading /proc/net/arp.");
        toolsOutput.setText("Engineer tools idle. Neighbor-refresh status is in the Advanced engine panel.");
        results.removeAllViews();
        results.addView(empty("Refreshing local neighbor cache..."));

        new Thread(() -> {
            long started = System.currentTimeMillis();
            boolean arpReadable = canReadArpTable();
            List<Device> probed = probeReachableNeighbors(hosts);
            Map<String, String> arp = filterArpForCidr(readArpTable(), cidr);
            Map<String, Device> byIp = new LinkedHashMap<>();
            for (Device device : probed) {
                byIp.put(device.ip, device);
            }
            for (Map.Entry<String, String> entry : arp.entrySet()) {
                Device existing = byIp.get(entry.getKey());
                String hostname = existing == null ? null : existing.hostname;
                List<Integer> ports = existing == null ? new ArrayList<>() : existing.openPorts;
                long latency = existing == null ? -1 : existing.latencyMs;
                byIp.put(entry.getKey(), new Device(entry.getKey(), hostname, entry.getValue(), ports, true, latency));
            }
            List<Device> devices = new ArrayList<>(byIp.values());
            Collections.sort(devices, (a, b) -> Long.compare(ipToLong(a.ip), ipToLong(b.ip)));
            List<Device> enriched = mergeInventory(devices);
            double seconds = (System.currentTimeMillis() - started) / 1000.0;
            ScanSummary summary = new ScanSummary(cidr, hosts.size(), enriched.size(), seconds);

            main.post(() -> {
                saveHistory(summary, enriched, "Neighbor refresh");
                renderScan(enriched, summary, false);
                arpButton.setText("Neighbor Refresh");
                if (enriched.isEmpty()) {
                    statusText.setText("No neighbors answered lightweight probes.");
                    nmapOutput.setText(resultHeader("Neighbor Refresh", cidr) + (arpReadable
                            ? "ARP cache was readable but empty for this range, and fallback probes found no live hosts."
                            : "Android blocked direct ARP access for this app. Fallback probes also found no live hosts."));
                } else if (!arpReadable) {
                    statusText.setText("Fallback neighbor probe found " + enriched.size() + " hosts.");
                    nmapOutput.setText(resultHeader("Neighbor Refresh", cidr) +
                            "Android blocks /proc/net/arp and netlink neighbor access for app UIDs. Motoko-Android used rootless TCP/reachability probes; MAC addresses require privileged/native access.");
                } else if (arp.isEmpty()) {
                    statusText.setText("Fallback neighbor probe found " + enriched.size() + " hosts.");
                    nmapOutput.setText(resultHeader("Neighbor Refresh", cidr) +
                            "ARP cache was empty for this range, so Motoko-Android used rootless TCP/reachability probes instead.");
                } else {
                    statusText.setText("Neighbor cache refreshed: " + enriched.size() + " hosts found.");
                    nmapOutput.setText(resultHeader("Neighbor Refresh", cidr) +
                            "Loaded " + arp.size() + " ARP neighbors and merged " + probed.size() + " fallback probe results.");
                }
            });
        }).start();
    }

    private static List<Device> probeReachableNeighbors(List<String> hosts) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(64, Math.max(4, hosts.size())));
        List<Future<Device>> futures = new ArrayList<>();
        for (String host : hosts) {
            futures.add(pool.submit(() -> {
                long start = System.currentTimeMillis();
                boolean alive = false;
                String hostname = null;
                try {
                    InetAddress address = InetAddress.getByName(host);
                    alive = address.isReachable(NEIGHBOR_PROBE_TIMEOUT_MS);
                    hostname = address.getCanonicalHostName();
                    if (hostname.equals(host)) {
                        hostname = null;
                    }
                } catch (IOException ignored) {
                }

                List<Integer> open = new ArrayList<>();
                for (int port : NEIGHBOR_PROBE_PORTS) {
                    int state = tcpProbe(host, port, NEIGHBOR_PROBE_TIMEOUT_MS);
                    if (state > 0) {
                        alive = true;
                    }
                    if (state == 2) {
                        open.add(port);
                    }
                }
                long elapsed = System.currentTimeMillis() - start;
                return alive ? new Device(host, hostname, null, open, true, elapsed) : null;
            }));
        }
        List<Device> devices = new ArrayList<>();
        for (Future<Device> future : futures) {
            try {
                Device device = future.get();
                if (device != null) {
                    devices.add(device);
                }
            } catch (Exception ignored) {
            }
        }
        pool.shutdownNow();
        return devices;
    }

    private static int tcpProbe(String ip, int port, int timeoutMs) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip, port), timeoutMs);
            return 2;
        } catch (ConnectException ex) {
            return 1;
        } catch (IOException ex) {
            return 0;
        }
    }

    private void startNmapScan(boolean deep) {
        final String cidr = cidrInput.getText().toString().trim();
        final List<Integer> ports;
        try {
            ports = parsePorts(portsInput.getText().toString());
            hostsForCidr(cidr);
        } catch (IllegalArgumentException ex) {
            statusText.setText(ex.getMessage());
            return;
        }

        String mode = deep ? "Nmap Deep" : "Nmap Quick";
        setScanControlsEnabled(false, deep ? "Deep Nmap" : "Quick Nmap");
        if (deep) {
            nmapDeepButton.setText("Running");
        } else {
            nmapQuickButton.setText("Running");
        }
        progress.setVisibility(View.VISIBLE);
        statusText.setText(deep ? "Preparing Nmap deep scan..." : "Preparing Nmap quick scan...");
        nmapOutput.setText(resultHeader(mode, cidr) + "Installing Nmap data files if needed...");
        toolsOutput.setText("Engineer tools idle. Nmap status is in the Advanced engine panel.");
        updateMonitorDetail(monitorActive
                ? "Monitor is on. Nmap running now; scheduled scans continue after this action."
                : "Monitor idle. Nmap running now.");
        results.removeAllViews();
        results.addView(empty(deep ? "Nmap deep scan running..." : "Nmap quick scan running..."));

        new Thread(() -> {
            long started = System.currentTimeMillis();
            try {
                File dataDir = ensureNmapData();
                List<String> command = buildNmapCommand(cidr, ports, deep, dataDir);
                main.post(() -> nmapOutput.setText(resultHeader(mode, cidr) + "Running: " + formatCommand(command)));
                CommandResult commandResult = runCommand(command, dataDir);
                List<Device> parsed = parseNmapOutput(commandResult.output);
                List<Device> enriched = mergeInventory(parsed);
                double seconds = (System.currentTimeMillis() - started) / 1000.0;
                ScanSummary summary = new ScanSummary(cidr, 0, enriched.size(), seconds);
                saveHistory(summary, enriched, mode);
                main.post(() -> {
                    renderScan(enriched, summary, false);
                    setScanControlsEnabled(true, "Scan Network");
                    progress.setVisibility(View.GONE);
                    nmapOutput.setText(resultHeader(mode, cidr) + nmapSummary(enriched, commandResult.output) +
                            "\nRaw output:\n" + tailOutput(commandResult.output, 2200));
                    statusText.setText(mode + " finished with exit code " + commandResult.exitCode + ".");
                });
            } catch (Exception ex) {
                main.post(() -> {
                    setScanControlsEnabled(true, "Scan Network");
                    progress.setVisibility(View.GONE);
                    results.removeAllViews();
                    results.addView(empty("Nmap scan did not complete."));
                    nmapOutput.setText(resultHeader(mode, cidr) + fallback(ex.getMessage(), "Unknown Nmap error"));
                    statusText.setText("Nmap could not run on this device.");
                });
            }
        }).start();
    }

    private void setScanControlsEnabled(boolean enabled, String scanLabel) {
        scanButton.setEnabled(enabled);
        arpButton.setEnabled(enabled);
        monitorButton.setEnabled(enabled);
        nmapQuickButton.setEnabled(enabled);
        nmapDeepButton.setEnabled(enabled);
        scanButton.setText(enabled ? "Scan Network" : scanLabel);
        if (enabled) {
            arpButton.setText("Neighbor Refresh");
            nmapQuickButton.setText("Nmap Quick");
            nmapDeepButton.setText("Nmap Deep");
        }
    }

    private File ensureNmapData() throws IOException {
        File dataDir = new File(getFilesDir(), "nmap-data");
        boolean installed = NMAP_DATA_VERSION.equals(prefs().getString("nmapDataVersion", "")) &&
                new File(dataDir, "nmap-services").exists() &&
                new File(dataDir, "scripts/script.db").exists();
        if (installed) {
            return dataDir;
        }

        copyAssetTree(NMAP_ASSET_ROOT, dataDir);
        prefs().edit().putString("nmapDataVersion", NMAP_DATA_VERSION).apply();
        return dataDir;
    }

    private void copyAssetTree(String assetPath, File target) throws IOException {
        AssetManager assets = getAssets();
        String[] children = assets.list(assetPath);
        if (children == null || children.length == 0) {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (InputStream in = assets.open(assetPath);
                 FileOutputStream out = new FileOutputStream(target)) {
                byte[] buffer = new byte[16384];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
            return;
        }

        if (!target.exists()) {
            target.mkdirs();
        }
        for (String child : children) {
            copyAssetTree(assetPath + "/" + child, new File(target, child));
        }
    }

    private List<String> buildNmapCommand(String cidr, List<Integer> ports, boolean deep, File dataDir) {
        List<String> command = new ArrayList<>();
        File nmap = new File(getApplicationInfo().nativeLibraryDir, "libnmap.so");
        nmap.setExecutable(true, false);
        command.add(nmap.getAbsolutePath());
        command.add("--datadir");
        command.add(dataDir.getAbsolutePath());
        command.add("-n");
        command.add("-sT");
        command.add(deep ? "-T3" : "-T4");
        command.add("--open");
        command.add("--host-timeout");
        command.add(deep ? "120s" : "45s");
        if (deep) {
            command.add("-sV");
            command.add("--version-light");
            command.add("--script");
            command.add("default and safe and not broadcast and not external");
        }
        command.add("-p");
        command.add(joinPortsForNmap(ports));
        command.add(cidr);
        return command;
    }

    private CommandResult runCommand(List<String> command, File dataDir) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Map<String, String> env = builder.environment();
        env.put("HOME", getFilesDir().getAbsolutePath());
        env.put("TMPDIR", getCacheDir().getAbsolutePath());
        env.put("NMAPDIR", dataDir.getAbsolutePath());

        Process process = builder.start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
                if (output.length() % 1200 < line.length() + 1) {
                    String snapshot = tailOutput(output.toString(), 1600);
                    main.post(() -> nmapOutput.setText(snapshot));
                }
            }
        }
        int exit = process.waitFor();
        return new CommandResult(exit, output.toString());
    }

    private static List<Device> parseNmapOutput(String output) {
        List<Device> devices = new ArrayList<>();
        String currentIp = null;
        String currentHostname = null;
        String currentMac = null;
        List<Integer> currentPorts = new ArrayList<>();
        boolean currentAlive = false;

        for (String raw : output.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.startsWith("Nmap scan report for ")) {
                if (currentIp != null && (currentAlive || currentMac != null || !currentPorts.isEmpty())) {
                    devices.add(new Device(currentIp, currentHostname, currentMac, new ArrayList<>(currentPorts), true, -1));
                }
                String subject = line.substring("Nmap scan report for ".length()).trim();
                currentHostname = null;
                currentIp = subject;
                int open = subject.lastIndexOf('(');
                int close = subject.lastIndexOf(')');
                if (open >= 0 && close > open) {
                    currentHostname = clean(subject.substring(0, open));
                    currentIp = subject.substring(open + 1, close).trim();
                }
                currentMac = null;
                currentPorts = new ArrayList<>();
                currentAlive = false;
            } else if (line.startsWith("Host is up")) {
                currentAlive = true;
            } else if (line.startsWith("MAC Address: ")) {
                String[] pieces = line.substring("MAC Address: ".length()).split("\\s+", 2);
                currentMac = pieces.length > 0 ? pieces[0].toLowerCase(Locale.US) : null;
            } else if (line.matches("^[0-9]+/tcp\\s+open\\s+.*")) {
                int slash = line.indexOf('/');
                if (slash > 0) {
                    try {
                        currentPorts.add(Integer.parseInt(line.substring(0, slash)));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        if (currentIp != null && (currentAlive || currentMac != null || !currentPorts.isEmpty())) {
            devices.add(new Device(currentIp, currentHostname, currentMac, new ArrayList<>(currentPorts), true, -1));
        }
        Collections.sort(devices, (a, b) -> Long.compare(ipToLong(a.ip), ipToLong(b.ip)));
        return devices;
    }

    private static String joinPortsForNmap(List<Integer> ports) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < ports.size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append(ports.get(i));
        }
        return out.toString();
    }

    private static String formatCommand(List<String> command) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < command.size(); i++) {
            if (i > 0) {
                out.append(' ');
            }
            String part = command.get(i);
            out.append(part.contains(" ") ? "'" + part + "'" : part);
        }
        return out.toString();
    }

    private static String tailOutput(String value, int maxChars) {
        if (value == null || value.length() <= maxChars) {
            return fallback(value, "");
        }
        return "...\n" + value.substring(value.length() - maxChars);
    }

    private static String resultHeader(String tool, String target) {
        return tool + " - " + nowTime() + "\nTarget: " + fallback(target, "current network") + "\n\n";
    }

    private static String nowTime() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
    }

    private static String nmapSummary(List<Device> devices, String output) {
        int withPorts = 0;
        for (Device device : devices) {
            if (!device.openPorts.isEmpty()) {
                withPorts++;
            }
        }
        String done = nmapDoneLine(output);
        int nmapHosts = nmapHostsUp(done);
        StringBuilder summary = new StringBuilder();
        summary.append("Summary: ");
        if (nmapHosts >= 0) {
            summary.append(nmapHosts).append(" hosts up, ");
        }
        summary.append(withPorts).append(" with open ports shown as device cards.");
        if (done != null) {
            summary.append('\n').append(done);
        }
        summary.append('\n');
        return summary.toString();
    }

    private static String nmapDoneLine(String output) {
        if (output == null) {
            return null;
        }
        String[] lines = output.split("\\r?\\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim();
            if (line.startsWith("Nmap done:")) {
                return line;
            }
        }
        return null;
    }

    private static int nmapHostsUp(String doneLine) {
        if (doneLine == null) {
            return -1;
        }
        int open = doneLine.indexOf('(');
        int marker = doneLine.indexOf(" hosts up", open);
        if (open < 0 || marker <= open) {
            return -1;
        }
        try {
            return Integer.parseInt(doneLine.substring(open + 1, marker).trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void updateMonitorDetail(String value) {
        if (monitorDetail != null) {
            monitorDetail.setText(value);
        }
    }

    private void toggleMonitor() {
        monitorActive = !monitorActive;
        if (monitorActive) {
            monitorStartedAt = System.currentTimeMillis();
            monitorRunCount = 0;
            monitorButton.setText("Monitor On");
            round(monitorButton, Color.rgb(18, 48, 45), 14, ACCENT, 1);
            statusText.setText("Persistent monitor running every 30 seconds while Motoko-Android is open.");
            updateMonitorDetail("Monitor on since " + nowTime() + ". First scan starting now.");
            main.removeCallbacks(monitorTick);
            main.post(monitorTick);
        } else {
            monitorButton.setText("Monitor Off");
            round(monitorButton, SOFT, 14, LINE, 1);
            statusText.setText("Persistent monitor stopped.");
            updateMonitorDetail("Monitor stopped at " + nowTime() + " after " + monitorRunCount + " scans.");
            main.removeCallbacks(monitorTick);
        }
    }

    private void runPingTool() {
        final String target = cleanToolTarget();
        if (target == null) {
            toolsOutput.setText("Enter a target host or IP first.");
            return;
        }
        setToolButtonsEnabled(false);
        pingButton.setText("Pinging");
        nmapOutput.setText("Advanced engine idle. Ping output is in Engineer tools.");
        toolsOutput.setText(resultHeader("Ping", target) + "Running 4 ICMP probes...");
        new Thread(() -> {
            String output;
            try {
                output = runProcess(Arrays.asList("/system/bin/ping", "-c", "4", "-W", "2", target), 10000);
            } catch (Exception ex) {
                output = "Ping failed: " + fallback(ex.getMessage(), ex.getClass().getSimpleName());
            }
            String finalOutput = output;
            main.post(() -> {
                setToolButtonsEnabled(true);
                toolsOutput.setText(resultHeader("Ping", target) + tailOutput(finalOutput, 2200));
            });
        }).start();
    }

    private void runDnsTool() {
        final String target = cleanToolTarget();
        if (target == null) {
            toolsOutput.setText("Enter a target host or IP first.");
            return;
        }
        setToolButtonsEnabled(false);
        dnsButton.setText("Resolving");
        nmapOutput.setText("Advanced engine idle. DNS output is in Engineer tools.");
        toolsOutput.setText(resultHeader("DNS", target) + "Resolving target...");
        new Thread(() -> {
            StringBuilder out = new StringBuilder();
            try {
                InetAddress[] addresses = InetAddress.getAllByName(target);
                out.append("DNS results for ").append(target).append('\n');
                for (InetAddress address : addresses) {
                    out.append(address.getHostAddress());
                    String canonical = address.getCanonicalHostName();
                    if (canonical != null && !canonical.equals(address.getHostAddress())) {
                        out.append("  reverse: ").append(canonical);
                    }
                    out.append('\n');
                }
            } catch (Exception ex) {
                out.append("DNS lookup failed: ").append(fallback(ex.getMessage(), ex.getClass().getSimpleName()));
            }
            String finalOutput = out.toString();
            main.post(() -> {
                setToolButtonsEnabled(true);
                toolsOutput.setText(resultHeader("DNS", target) + finalOutput);
            });
        }).start();
    }

    private void runTlsTool() {
        final HostPort target = parseHostPort(cleanToolTarget(), 443);
        if (target == null) {
            toolsOutput.setText("Enter a target host or host:port first.");
            return;
        }
        setToolButtonsEnabled(false);
        tlsButton.setText("Inspecting");
        String label = target.host + ":" + target.port;
        nmapOutput.setText("Advanced engine idle. TLS output is in Engineer tools.");
        toolsOutput.setText(resultHeader("TLS", label) + "Opening TLS socket...");
        new Thread(() -> {
            StringBuilder out = new StringBuilder();
            try (Socket plain = new Socket()) {
                plain.connect(new InetSocketAddress(target.host, target.port), 4000);
                plain.setSoTimeout(5000);
                SSLSocketFactory factory = inspectionSocketFactory();
                try (SSLSocket ssl = (SSLSocket) factory.createSocket(plain, target.host, target.port, true)) {
                    ssl.setSoTimeout(5000);
                    ssl.startHandshake();
                    out.append("Certificate validation: inspection mode, trust not enforced\n");
                    out.append("TLS ").append(ssl.getSession().getProtocol())
                            .append("  ").append(ssl.getSession().getCipherSuite()).append('\n');
                    Certificate[] certs = ssl.getSession().getPeerCertificates();
                    if (certs.length > 0 && certs[0] instanceof X509Certificate) {
                        X509Certificate cert = (X509Certificate) certs[0];
                        out.append("Subject: ").append(cert.getSubjectX500Principal().getName()).append('\n');
                        out.append("Issuer: ").append(cert.getIssuerX500Principal().getName()).append('\n');
                        out.append("Valid: ").append(cert.getNotBefore()).append(" to ").append(cert.getNotAfter()).append('\n');
                    }
                }
            } catch (Exception ex) {
                out.append("TLS inspection failed: ").append(fallback(ex.getMessage(), ex.getClass().getSimpleName()));
            }
            String finalOutput = out.toString();
            main.post(() -> {
                setToolButtonsEnabled(true);
                toolsOutput.setText(resultHeader("TLS", label) + tailOutput(finalOutput, 2200));
            });
        }).start();
    }

    private static SSLSocketFactory inspectionSocketFactory() throws Exception {
        TrustManager[] trustManagers = new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        };
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, trustManagers, new SecureRandom());
        return context.getSocketFactory();
    }

    private void runSsdpTool() {
        setToolButtonsEnabled(false);
        ssdpButton.setText("Searching");
        nmapOutput.setText("Advanced engine idle. UPnP/SSDP output is in Engineer tools.");
        toolsOutput.setText(resultHeader("UPnP/SSDP", "239.255.255.250:1900") +
                "Searching for responders...");
        new Thread(() -> {
            String output = discoverSsdpDevices();
            main.post(() -> {
                setToolButtonsEnabled(true);
                toolsOutput.setText(resultHeader("UPnP/SSDP", "239.255.255.250:1900") + output);
            });
        }).start();
    }

    private void setToolButtonsEnabled(boolean enabled) {
        pingButton.setEnabled(enabled);
        dnsButton.setEnabled(enabled);
        tlsButton.setEnabled(enabled);
        ssdpButton.setEnabled(enabled);
        if (enabled) {
            pingButton.setText("Ping");
            dnsButton.setText("DNS");
            tlsButton.setText("TLS");
            ssdpButton.setText("Find UPnP/SSDP devices");
        }
    }

    private String cleanToolTarget() {
        String value = targetInput.getText().toString().trim();
        if (value.isEmpty()) {
            value = gatewayFromCidr(cidrInput.getText().toString().trim());
            if (value != null) {
                targetInput.setText(value);
            }
        }
        if (value.startsWith("http://")) {
            value = value.substring("http://".length());
        } else if (value.startsWith("https://")) {
            value = value.substring("https://".length());
        }
        int slash = value.indexOf('/');
        if (slash >= 0) {
            value = value.substring(0, slash);
        }
        return clean(value);
    }

    private static HostPort parseHostPort(String value, int defaultPort) {
        if (value == null) {
            return null;
        }
        String host = value;
        int port = defaultPort;
        int colon = value.lastIndexOf(':');
        if (colon > 0 && colon < value.length() - 1 && value.indexOf(':') == colon) {
            host = value.substring(0, colon);
            try {
                port = Integer.parseInt(value.substring(colon + 1));
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        if (port < 1 || port > 65535) {
            return null;
        }
        host = clean(host);
        return host == null ? null : new HostPort(host, port);
    }

    private static String runProcess(List<String> command, long timeoutMs) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        }
        if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
            process.destroy();
            output.append("\nTimed out after ").append(timeoutMs / 1000).append(" seconds.");
        }
        return output.toString();
    }

    private String discoverSsdpDevices() {
        WifiManager.MulticastLock lock = null;
        Map<String, String> devices = new LinkedHashMap<>();
        String request = "M-SEARCH * HTTP/1.1\r\n" +
                "HOST: 239.255.255.250:1900\r\n" +
                "MAN: \"ssdp:discover\"\r\n" +
                "MX: 1\r\n" +
                "ST: ssdp:all\r\n\r\n";
        try {
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            if (wifi != null) {
                lock = wifi.createMulticastLock("netlens-ssdp");
                lock.setReferenceCounted(false);
                lock.acquire();
            }
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(700);
                byte[] payload = request.getBytes("UTF-8");
                socket.send(new DatagramPacket(payload, payload.length,
                        InetAddress.getByName("239.255.255.250"), 1900));
                long deadline = System.currentTimeMillis() + SSDP_TIMEOUT_MS;
                byte[] buffer = new byte[4096];
                while (System.currentTimeMillis() < deadline && devices.size() < 12) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    try {
                        socket.receive(packet);
                        String response = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
                        Map<String, String> headers = parseHeaders(response);
                        String key = fallback(headers.get("usn"), packet.getAddress().getHostAddress() + ":" + headers.get("location"));
                        String line = packet.getAddress().getHostAddress() + "  " +
                                fallback(headers.get("st"), fallback(headers.get("nt"), "UPnP")) +
                                "\n" + fallback(headers.get("location"), fallback(headers.get("server"), "No location header"));
                        devices.put(key, line);
                    } catch (IOException ignored) {
                    }
                }
            }
        } catch (Exception ex) {
            return "UPnP/SSDP discovery failed: " + fallback(ex.getMessage(), ex.getClass().getSimpleName());
        } finally {
            if (lock != null && lock.isHeld()) {
                lock.release();
            }
        }
        if (devices.isEmpty()) {
            return "No UPnP/SSDP responders found. Some networks block multicast or devices may not advertise.";
        }
        StringBuilder out = new StringBuilder("UPnP/SSDP responders\n");
        for (String device : devices.values()) {
            out.append('\n').append(device).append('\n');
        }
        return out.toString().trim();
    }

    private static Map<String, String> parseHeaders(String response) {
        Map<String, String> headers = new HashMap<>();
        for (String line : response.split("\\r?\\n")) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                headers.put(line.substring(0, colon).trim().toLowerCase(Locale.US),
                        line.substring(colon + 1).trim());
            }
        }
        return headers;
    }

    private View deviceCard(Device device) {
        LinearLayout card = panel();
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setOnClickListener(v -> showDeviceDetail(device));

        LinearLayout top = row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, 0, 0, dp(2));
        TextView nameView = text(device.displayName(), 18, INK, true);
        top.addView(nameView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView badge = badge(device.statusLabel, device.statusColor);
        top.addView(badge);
        card.addView(top);

        String vendor = device.vendor == null ? "Unknown vendor" : device.vendor;
        String name = device.hostname == null ? "Unknown hostname" : device.hostname;
        card.addView(text(device.ip + "  -  " + vendor + "  -  " + name, 13, MUTED, false));

        String ports = device.openPorts.isEmpty() ? "No open common ports found" : "Open ports: " + joinInts(device.openPorts);
        String mac = device.mac == null ? "MAC unavailable" : "MAC: " + device.mac;
        String latency = device.latencyMs < 0 ? "Latency unavailable" : "Latency: " + device.latencyMs + " ms";
        card.addView(text(mac + "  -  " + latency, 13, INK, false));
        card.addView(statusLine(ports, device.openPorts.isEmpty() ? ACCENT : WARNING));
        if (!device.openPorts.isEmpty()) {
            card.addView(text(serviceSummary(device.openPorts), 13, MUTED, false));
            for (String hint : riskHints(device.openPorts)) {
                card.addView(statusLine(hint, WARNING));
            }
        }
        if (!device.changes.isEmpty()) {
            card.addView(statusLine("Changed: " + joinStrings(device.changes), WARNING));
        }
        if (device.notes != null && !device.notes.trim().isEmpty()) {
            card.addView(text("Note: " + device.notes.trim(), 13, MUTED, false));
        }
        return card;
    }

    private void showDeviceDetail(Device device) {
        LinearLayout body = column();
        body.setPadding(dp(18), dp(8), dp(18), 0);
        body.addView(text(device.ip, 20, INK, true));
        body.addView(text("Status: " + device.statusLabel, 14, device.statusColor, true));
        body.addView(text("Vendor: " + fallback(device.vendor, "Unknown"), 14, INK, false));
        body.addView(text("Hostname: " + fallback(device.hostname, "Unknown"), 14, INK, false));
        body.addView(text("MAC: " + fallback(device.mac, "Unavailable"), 14, INK, false));
        body.addView(text("Ports: " + (device.openPorts.isEmpty() ? "None found" : joinInts(device.openPorts)), 14, INK, false));
        if (!device.openPorts.isEmpty()) {
            body.addView(text(serviceSummary(device.openPorts), 14, MUTED, false));
            for (String hint : riskHints(device.openPorts)) {
                body.addView(text(hint, 14, WARNING, true));
            }
        }
        body.addView(text("First seen: " + fallback(device.firstSeen, "Now"), 13, MUTED, false));
        body.addView(text("Last seen: " + fallback(device.lastSeen, "Now"), 13, MUTED, false));
        if (!device.changes.isEmpty()) {
            body.addView(text("Changes: " + joinStrings(device.changes), 14, WARNING, true));
        }

        LinearLayout connectActions = row();
        Button browserButton = secondaryButton("Browser");
        browserButton.setOnClickListener(v -> openBrowserForDevice(device));
        connectActions.addView(browserButton, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button sshButton = secondaryButton("SSH");
        sshButton.setOnClickListener(v -> openExternalUri("ssh://" + device.ip));
        LinearLayout.LayoutParams sshParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        sshParams.leftMargin = dp(8);
        connectActions.addView(sshButton, sshParams);
        Button telnetButton = secondaryButton("Telnet");
        telnetButton.setOnClickListener(v -> openExternalUri("telnet://" + device.ip));
        LinearLayout.LayoutParams telnetParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        telnetParams.leftMargin = dp(8);
        connectActions.addView(telnetButton, telnetParams);
        body.addView(connectActions);

        body.addView(label("Name"));
        EditText nameInput = input("Living Room TV");
        nameInput.setText(fallback(device.customName, ""));
        body.addView(nameInput);

        body.addView(label("Notes"));
        EditText notesInput = input("Owner, room, purpose, anything useful");
        notesInput.setSingleLine(false);
        notesInput.setMinLines(2);
        notesInput.setText(fallback(device.notes, ""));
        body.addView(notesInput);

        new AlertDialog.Builder(this)
                .setTitle(device.displayName())
                .setView(body)
                .setNegativeButton("Close", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    saveDeviceEdits(device.id, nameInput.getText().toString(), notesInput.getText().toString());
                    device.customName = clean(nameInput.getText().toString());
                    device.notes = clean(notesInput.getText().toString());
                    results.removeAllViews();
                    for (Device item : lastDevices) {
                        results.addView(deviceCard(item));
                    }
                })
                .show();
    }

    private void startAccessPointScan() {
        if (!hasWifiScanPermission()) {
            requestWifiScanPermission();
            apResults.removeAllViews();
            apResults.addView(empty("Allow nearby Wi-Fi/location access, then scan again."));
            return;
        }

        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi == null) {
            apResults.removeAllViews();
            apResults.addView(empty("Wi-Fi manager is unavailable on this device."));
            return;
        }

        wifiScanButton.setEnabled(false);
        wifiScanButton.setText("Scanning");
        wifiProgress.setVisibility(View.VISIBLE);
        apResults.removeAllViews();
        apResults.addView(empty("Scanning nearby access points..."));

        if (wifiScanReceiver != null) {
            try {
                unregisterReceiver(wifiScanReceiver);
            } catch (IllegalArgumentException ignored) {
            }
        }

        wifiScanReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                renderAccessPoints(safeScanResults(wifi));
            }
        };
        IntentFilter filter = new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(wifiScanReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(wifiScanReceiver, filter);
        }

        boolean started;
        try {
            started = wifi.startScan();
        } catch (SecurityException ex) {
            started = false;
        }
        if (!started) {
            main.postDelayed(() -> renderAccessPoints(safeScanResults(wifi)), 900);
        } else {
            main.postDelayed(() -> {
                if (wifiScanButton != null && !wifiScanButton.isEnabled()) {
                    renderAccessPoints(safeScanResults(wifi));
                }
            }, 2500);
        }
    }

    private List<ScanResult> safeScanResults(WifiManager wifi) {
        try {
            List<ScanResult> scans = new ArrayList<>();
            for (ScanResult scan : wifi.getScanResults()) {
                if (scan.BSSID != null && scan.level < 0 && scan.level > -100) {
                    scans.add(scan);
                }
            }
            Collections.sort(scans, (a, b) -> Integer.compare(b.level, a.level));
            return scans;
        } catch (SecurityException ex) {
            return new ArrayList<>();
        }
    }

    private void renderAccessPoints(List<ScanResult> scans) {
        wifiScanButton.setEnabled(true);
        wifiScanButton.setText("Scan APs");
        wifiProgress.setVisibility(View.GONE);
        apResults.removeAllViews();

        if (scans.isEmpty()) {
            apCountText.setText("0");
            strongestApText.setText("-");
            wifiAdviceText.setText("No channel advice until AP readings are available.");
            apResults.addView(empty("No usable AP readings. Android may throttle scans, or Wi-Fi/location access may be disabled."));
            return;
        }

        apCountText.setText(String.valueOf(scans.size()));
        ScanResult strongest = scans.get(0);
        strongestApText.setText(strongest.level + " dBm");
        wifiAdviceText.setText(channelAdvice(scans));
        for (ScanResult scan : scans) {
            apResults.addView(apCard(scan));
        }
        if (lockedBssid != null) {
            updateLockedFromScans(scans);
        }
    }

    private View apCard(ScanResult scan) {
        LinearLayout card = panel();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setOnClickListener(v -> lockAccessPoint(scan));
        if (scan.BSSID != null && scan.BSSID.equalsIgnoreCase(fallback(lockedBssid, ""))) {
            round(card, Color.rgb(18, 48, 45), 18, ACCENT, 2);
        }

        LinearLayout top = row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        String ssid = cleanSsid(scan.SSID);
        top.addView(text(ssid, 17, INK, true), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        top.addView(badge(signalLabel(scan.level), signalColor(scan.level)));
        card.addView(top);

        int channel = channelForFrequency(scan.frequency);
        card.addView(text(scan.BSSID + "  -  " + bandLabel(scan.frequency) + " ch " + channel, 13, MUTED, false));
        card.addView(statusLine(scan.level + " dBm  -  " + distanceHint(scan.level), signalColor(scan.level)));
        card.addView(text(signalMeter(scan.level), 14, signalColor(scan.level), true));
        card.addView(text(scan.BSSID != null && scan.BSSID.equalsIgnoreCase(fallback(lockedBssid, "")) ? "Locked target" : "Tap to lock live RSSI", 13, ACCENT, true));
        card.addView(text(securityLabel(scan.capabilities), 13, INK, false));
        return card;
    }

    private void lockAccessPoint(ScanResult scan) {
        if (lockedBssid == null || scan.BSSID == null || !lockedBssid.equalsIgnoreCase(scan.BSSID)) {
            lockedSignalHistory.clear();
        }
        lockedBssid = scan.BSSID;
        lockedSsid = cleanSsid(scan.SSID);
        lockedFrequency = scan.frequency;
        fastLockSamples = 0;
        liveLockActive = true;
        lockToggleButton.setEnabled(true);
        lockToggleButton.setText("Stop");
        updateLockedTarget(scan);
        main.removeCallbacks(liveLockTick);
        main.post(liveLockTick);
    }

    private void lockConnectedAccessPoint() {
        if (!hasWifiScanPermission()) {
            requestWifiScanPermission();
            lockedApSignal.setText("Allow Wi-Fi/location access, then try Current again.");
            return;
        }

        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        WifiInfo info = wifi == null ? null : connectedWifiInfo(wifi);
        if (info == null || !isUsableBssid(info.getBSSID()) || !isUsableRssi(info.getRssi())) {
            lockedApSignal.setText("No connected AP RSSI is available right now.");
            return;
        }

        lockedBssid = info.getBSSID();
        lockedSsid = cleanSsid(unquoteSsid(info.getSSID()));
        lockedFrequency = info.getFrequency();
        lockedSignalHistory.clear();
        fastLockSamples = 0;
        liveLockActive = true;
        lockToggleButton.setEnabled(true);
        lockToggleButton.setText("Stop");
        updateLockedTarget(info.getRssi(), fallback(lockedSsid, "Connected AP"), lockedBssid, lockedFrequency,
                "Live connected AP, no scan required");
        main.removeCallbacks(liveLockTick);
        main.postDelayed(liveLockTick, FAST_RSSI_INTERVAL_MS);
    }

    private void stopLiveLock() {
        liveLockActive = false;
        main.removeCallbacks(liveLockTick);
        lockToggleButton.setEnabled(false);
        lockToggleButton.setText("Idle");
        if (lockedBssid == null) {
            lockedApTitle.setText("No AP locked");
            lockedApSignal.setText("Tap an AP card below to start live RSSI tracking.");
            lockedApMeter.setText("Signal  ----------");
            lockedSignalHistory.clear();
            lockedFrequency = -1;
            fastLockSamples = 0;
            if (lockedSignalGraph != null) {
                lockedSignalGraph.setSamples(lockedSignalHistory);
            }
        } else {
            lockedApSignal.setText("Live tracking paused for " + lockedBssid + ".");
        }
    }

    private void refreshLockedAccessPoint() {
        if (!liveLockActive || lockedBssid == null) {
            return;
        }
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi == null || !hasWifiScanPermission()) {
            lockedApSignal.setText("Wi-Fi scan permission or service unavailable.");
            stopLiveLock();
            return;
        }

        WifiInfo info = connectedWifiInfo(wifi);
        if (info != null && sameBssid(info.getBSSID(), lockedBssid)) {
            int rssi = info.getRssi();
            if (isUsableRssi(rssi)) {
                String ssid = cleanSsid(unquoteSsid(info.getSSID()));
                if (!"Hidden SSID".equals(ssid)) {
                    lockedSsid = ssid;
                }
                if (info.getFrequency() > 0) {
                    lockedFrequency = info.getFrequency();
                }
                updateLockedTarget(rssi, fallback(lockedSsid, "Connected AP"), lockedBssid, lockedFrequency,
                        "Live connected AP, no scan required");
                fastLockSamples++;
                main.postDelayed(liveLockTick, FAST_RSSI_INTERVAL_MS);
                return;
            }
        }

        fastLockSamples = 0;
        lockedApSignal.setText(fallback(lockedSsid, "Locked AP") + " - connected fast RSSI unavailable. Checking cached AP readings.");
        main.postDelayed(() -> {
            List<ScanResult> scans = safeScanResults(wifi);
            updateLockedFromScans(scans);
            if (liveLockActive) {
                main.postDelayed(liveLockTick, SCAN_LOCK_INTERVAL_MS);
            }
        }, SCAN_LOCK_DELAY_MS);
    }

    private void updateLockedFromScans(List<ScanResult> scans) {
        if (lockedBssid == null) {
            return;
        }
        for (ScanResult scan : scans) {
            if (scan.BSSID != null && scan.BSSID.equalsIgnoreCase(lockedBssid)) {
                updateLockedTarget(scan);
                return;
            }
        }
        lockedApTitle.setText(fallback(lockedSsid, "Locked AP"));
        lockedApSignal.setText(lockedBssid + "  -  not seen in latest scan");
        if (lockedSignalGraph != null) {
            lockedSignalGraph.setSamples(lockedSignalHistory);
        }
    }

    private void updateLockedTarget(ScanResult scan) {
        lockedFrequency = scan.frequency;
        updateLockedTarget(scan.level, cleanSsid(scan.SSID), scan.BSSID, scan.frequency, "Scan-limited RSSI");
    }

    private void updateLockedTarget(int rssi, String ssid, String bssid, int frequency, String mode) {
        if (lockedSignalHistory.size() >= 48) {
            lockedSignalHistory.remove(0);
        }
        lockedSignalHistory.add(rssi);
        lockedApTitle.setText(fallback(ssid, "Locked AP"));
        int channel = channelForFrequency(frequency);
        lockedApSignal.setText(rssi + " dBm  -  " + signalLabel(rssi) + "  -  " +
                distanceHint(rssi) + "\n" +
                bssid + "  -  " + bandLabel(frequency) + " ch " + channel + "  -  " + mode);
        lockedApMeter.setText(signalMeter(rssi));
        lockedApMeter.setTextColor(signalColor(rssi));
        if (lockedSignalGraph != null) {
            lockedSignalGraph.setSamples(lockedSignalHistory);
        }
    }

    private WifiInfo connectedWifiInfo(WifiManager wifi) {
        try {
            return wifi.getConnectionInfo();
        } catch (SecurityException ex) {
            return null;
        }
    }

    private static boolean sameBssid(String left, String right) {
        return isUsableBssid(left) && right != null && left.equalsIgnoreCase(right);
    }

    private static boolean isUsableBssid(String bssid) {
        return bssid != null && !"02:00:00:00:00:00".equals(bssid);
    }

    private static boolean isUsableRssi(int rssi) {
        return rssi < 0 && rssi > -100;
    }

    private static String unquoteSsid(String ssid) {
        if (ssid == null) {
            return null;
        }
        String trimmed = ssid.trim();
        if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private void openBrowserForDevice(Device device) {
        int port = firstWebPort(device.openPorts);
        String scheme = port == 443 || port == 8443 ? "https" : "http";
        String uri = port > 0 ? scheme + "://" + device.ip + ":" + port : "http://" + device.ip;
        openExternalUri(uri);
    }

    private void openExternalUri(String value) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(value));
            startActivity(intent);
        } catch (Exception ex) {
            Toast.makeText(this, "No app can open " + value, Toast.LENGTH_SHORT).show();
        }
    }

    private static int firstWebPort(List<Integer> ports) {
        int[] preferred = {443, 8443, 80, 8080, 5000};
        for (int want : preferred) {
            if (ports.contains(want)) {
                return want;
            }
        }
        return 0;
    }

    private static String serviceSummary(List<Integer> ports) {
        StringBuilder summary = new StringBuilder("Likely services: ");
        for (int i = 0; i < ports.size(); i++) {
            int port = ports.get(i);
            if (i > 0) {
                summary.append(", ");
            }
            summary.append(port).append(" ").append(serviceName(port));
        }
        return summary.toString();
    }

    private static List<String> riskHints(List<Integer> ports) {
        List<String> hints = new ArrayList<>();
        if (ports.contains(23)) {
            hints.add("Check: Telnet is exposed");
        }
        if (ports.contains(21)) {
            hints.add("Check: FTP is exposed");
        }
        if (ports.contains(445)) {
            hints.add("Check: SMB file sharing is reachable");
        }
        if (ports.contains(3389)) {
            hints.add("Check: Remote Desktop is reachable");
        }
        if (ports.contains(5900)) {
            hints.add("Check: VNC remote screen access is reachable");
        }
        if (ports.contains(80) || ports.contains(443) || ports.contains(8080) || ports.contains(8443) || ports.contains(5000)) {
            hints.add("Inspect: web/admin interface detected");
        }
        return hints;
    }

    private static String serviceName(int port) {
        switch (port) {
            case 21:
                return "FTP";
            case 22:
                return "SSH";
            case 23:
                return "Telnet";
            case 53:
                return "DNS";
            case 67:
            case 68:
                return "DHCP";
            case 80:
                return "HTTP";
            case 123:
                return "NTP";
            case 139:
                return "NetBIOS";
            case 161:
                return "SNMP";
            case 443:
                return "HTTPS";
            case 445:
                return "SMB";
            case 548:
                return "AFP";
            case 1900:
                return "SSDP/UPnP";
            case 3000:
                return "dev web";
            case 3389:
                return "RDP";
            case 5000:
                return "web/API";
            case 5900:
                return "VNC";
            case 8000:
            case 8080:
            case 8443:
            case 9000:
                return "web/admin";
            default:
                return "TCP";
        }
    }

    private void renderHistory() {
        if (historyList == null) {
            return;
        }
        historyList.removeAllViews();
        LinearLayout header = row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(text("Saved scans", 18, INK, true), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView countBadge = badge(String.valueOf(loadHistory().length()), ACCENT);
        header.addView(countBadge);
        historyList.addView(header);

        JSONArray history = loadHistory();
        if (history.length() == 0) {
            historyList.addView(empty("No scans yet."));
            return;
        }
        for (int i = 0; i < history.length(); i++) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }
            int index = i;
            LinearLayout row = panel();
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            row.addView(text(item.optString("time"), 13, INK, true));
            String type = fallback(item.optString("type", ""), "Scan");
            int savedRows = item.optJSONArray("deviceRows") == null ? 0 : item.optJSONArray("deviceRows").length();
            String detail = type + "  -  " + item.optString("cidr") + "  -  " +
                    item.optInt("devices") + " devices" +
                    (savedRows > 0 ? "  -  loadable" : "  -  summary only");
            row.addView(text(detail, 13, MUTED, false));
            LinearLayout actions = row();
            Button load = secondaryButton("Load");
            load.setText(savedRows > 0 ? "Load" : "Summary");
            load.setEnabled(savedRows > 0);
            if (savedRows == 0) {
                load.setTextColor(MUTED);
                round(load, Color.rgb(17, 27, 40), 14, LINE, 1);
            }
            load.setOnClickListener(v -> loadHistoryScan(index));
            actions.addView(load, new LinearLayout.LayoutParams(0, dp(42), 1));
            Button delete = secondaryButton("Delete");
            delete.setOnClickListener(v -> deleteHistoryScan(index));
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(0, dp(42), 1);
            deleteParams.leftMargin = dp(8);
            actions.addView(delete, deleteParams);
            row.addView(actions);
            historyList.addView(row);
        }
    }

    private void loadHistoryScan(int index) {
        JSONArray history = loadHistory();
        JSONObject item = history.optJSONObject(index);
        if (item == null) {
            statusText.setText("Saved scan is unavailable.");
            return;
        }
        JSONArray rows = item.optJSONArray("deviceRows");
        if (rows == null || rows.length() == 0) {
            statusText.setText("That older history item only has a summary.");
            return;
        }
        List<Device> devices = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            Device device = deviceFromJson(rows.optJSONObject(i));
            if (device != null) {
                devices.add(device);
            }
        }
        Collections.sort(devices, (a, b) -> Long.compare(ipToLong(a.ip), ipToLong(b.ip)));
        ScanSummary summary = new ScanSummary(
                item.optString("cidr", fallback(cidrInput.getText().toString(), "saved scan")),
                item.optInt("hosts", 0),
                devices.size(),
                item.optDouble("duration", 0)
        );
        cidrInput.setText(summary.cidr);
        lastDevices = devices;
        deviceCount.setText(String.valueOf(summary.deviceTotal));
        hostCount.setText(summary.hostTotal > 0 ? String.valueOf(summary.hostTotal) : "-");
        durationText.setText(summary.seconds > 0 ? String.format(Locale.US, "%.1fs", summary.seconds) : "-");
        statusText.setText("Loaded saved scan from " + item.optString("time") + ".");
        results.removeAllViews();
        for (Device device : devices) {
            results.addView(deviceCard(device));
        }
    }

    private void deleteHistoryScan(int index) {
        JSONArray history = loadHistory();
        JSONArray next = new JSONArray();
        for (int i = 0; i < history.length(); i++) {
            if (i == index) {
                continue;
            }
            JSONObject item = history.optJSONObject(i);
            if (item != null) {
                next.put(item);
            }
        }
        prefs().edit().putString("history", next.toString()).apply();
        statusText.setText("Saved scan deleted.");
        renderHistory();
    }

    private void applyDetectedNetwork() {
        NetworkGuess guess = detectNetwork();
        cidrInput.setText(guess.cidr);
        if (targetInput != null && targetInput.getText().toString().trim().isEmpty()) {
            String gateway = gatewayFromCidr(guess.cidr);
            if (gateway != null) {
                targetInput.setText(gateway);
            }
        }
        networkDetail.setText(guess.detail);
    }

    private NetworkGuess detectNetwork() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm != null) {
            Network active = cm.getActiveNetwork();
            NetworkGuess activeWifi = cidrForNetwork(cm, active, true);
            if (activeWifi != null) {
                return activeWifi;
            }

            for (Network network : cm.getAllNetworks()) {
                NetworkGuess wifi = cidrForNetwork(cm, network, true);
                if (wifi != null) {
                    return wifi;
                }
            }
        }

        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi != null) {
            int ip = wifi.getConnectionInfo().getIpAddress();
            int prefix = maskToPrefix(wifi.getDhcpInfo() == null ? 0 : wifi.getDhcpInfo().netmask);
            if (ip != 0 && prefix > 0) {
                String address = (ip & 0xff) + "." + ((ip >> 8) & 0xff) + "." + ((ip >> 16) & 0xff) + "." + ((ip >> 24) & 0xff);
                return new NetworkGuess(networkAddress(address, prefix) + "/" + prefix, "Detected from Wi-Fi DHCP lease.");
            }
        }
        return new NetworkGuess("192.168.1.0/24", "Using fallback range. Connect to Wi-Fi and tap Auto to detect again.");
    }

    private NetworkGuess cidrForNetwork(ConnectivityManager cm, Network network, boolean requireWifi) {
        if (network == null) {
            return null;
        }

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        if (capabilities == null) {
            return null;
        }
        boolean wifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        if (requireWifi && !wifi) {
            return null;
        }

        LinkProperties props = cm.getLinkProperties(network);
        if (props == null) {
            return null;
        }
        for (LinkAddress address : props.getLinkAddresses()) {
            InetAddress inet = address.getAddress();
            if (inet instanceof Inet4Address && !inet.isLoopbackAddress()) {
                int prefix = address.getPrefixLength();
                if (prefix > 0 && prefix <= 32) {
                    String cidr = networkAddress(inet.getHostAddress(), prefix) + "/" + prefix;
                    return new NetworkGuess(cidr, "Detected active Wi-Fi range from Android network settings.");
                }
            }
        }
        return null;
    }

    private static String networkAddress(String ip, int prefix) {
        long value = ipToLong(ip);
        long mask = prefix == 0 ? 0 : (0xffffffffL << (32 - prefix)) & 0xffffffffL;
        return longToIp(value & mask);
    }

    private static String gatewayFromCidr(String cidr) {
        try {
            String[] pieces = cidr.split("/");
            int prefix = Integer.parseInt(pieces[1]);
            long base = ipToLong(pieces[0]);
            long mask = prefix == 0 ? 0 : (0xffffffffL << (32 - prefix)) & 0xffffffffL;
            long network = base & mask;
            long total = 1L << (32 - prefix);
            return total < 2 ? longToIp(network) : longToIp(network + 1);
        } catch (Exception ex) {
            return null;
        }
    }

    private static List<String> hostsForCidr(String cidr) {
        String[] pieces = cidr.split("/");
        if (pieces.length != 2) {
            throw new IllegalArgumentException("Use CIDR notation, for example 192.168.1.0/24.");
        }
        int prefix;
        try {
            prefix = Integer.parseInt(pieces[1]);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("CIDR prefix must be a number.");
        }
        if (prefix < 21 || prefix > 32) {
            throw new IllegalArgumentException("Use a range between /21 and /32.");
        }
        long base = ipToLong(pieces[0]);
        long mask = prefix == 0 ? 0 : (0xffffffffL << (32 - prefix)) & 0xffffffffL;
        long network = base & mask;
        long total = 1L << (32 - prefix);
        if (total > MAX_HOSTS) {
            throw new IllegalArgumentException("Scans are capped at " + MAX_HOSTS + " hosts.");
        }

        List<String> hosts = new ArrayList<>();
        long first = total <= 2 ? network : network + 1;
        long last = total <= 2 ? network + total - 1 : network + total - 2;
        for (long value = first; value <= last; value++) {
            hosts.add(longToIp(value));
        }
        return hosts;
    }

    private static List<Integer> parsePorts(String value) {
        Set<Integer> ports = new HashSet<>();
        for (String raw : value.split(",")) {
            String part = raw.trim();
            if (part.isEmpty()) {
                continue;
            }
            if (part.contains("-")) {
                String[] range = part.split("-", 2);
                int start = parsePort(range[0]);
                int end = parsePort(range[1]);
                if (end < start) {
                    throw new IllegalArgumentException("Port ranges must ascend.");
                }
                for (int port = start; port <= end; port++) {
                    ports.add(port);
                }
            } else {
                ports.add(parsePort(part));
            }
        }
        if (ports.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one TCP port.");
        }
        List<Integer> sorted = new ArrayList<>(ports);
        Collections.sort(sorted);
        return sorted;
    }

    private static int parsePort(String value) {
        try {
            int port = Integer.parseInt(value.trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
            return port;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ports must be between 1 and 65535.");
        }
    }

    private static Map<String, String> readArpTable() {
        Map<String, String> table = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/net/arp"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.trim().split("\\s+");
                if (columns.length >= 4) {
                    String mac = columns[3].toLowerCase(Locale.US);
                    if ("0x2".equals(columns[2]) &&
                            mac.matches("..:..:..:..:..:..") &&
                            !"00:00:00:00:00:00".equals(mac)) {
                        table.put(columns[0], mac);
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return table;
    }

    private static boolean canReadArpTable() {
        try (BufferedReader ignored = new BufferedReader(new FileReader("/proc/net/arp"))) {
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static Map<String, String> filterArpForCidr(Map<String, String> arp, String cidr) {
        Map<String, String> filtered = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : arp.entrySet()) {
            if (isIpInCidr(entry.getKey(), cidr)) {
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        return filtered;
    }

    private static boolean isIpInCidr(String ip, String cidr) {
        try {
            String[] pieces = cidr.split("/");
            int prefix = Integer.parseInt(pieces[1]);
            long mask = prefix == 0 ? 0 : (0xffffffffL << (32 - prefix)) & 0xffffffffL;
            return (ipToLong(ip) & mask) == (ipToLong(pieces[0]) & mask);
        } catch (Exception ex) {
            return false;
        }
    }

    private List<Device> mergeInventory(List<Device> devices) {
        JSONObject inventory = loadInventory();
        JSONObject next = new JSONObject();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());

        try {
            JSONArray existingKeys = inventory.names();
            if (existingKeys != null) {
                for (int i = 0; i < existingKeys.length(); i++) {
                    String key = existingKeys.optString(i);
                    JSONObject value = inventory.optJSONObject(key);
                    if (value != null) {
                        next.put(key, value);
                    }
                }
            }

            for (Device device : devices) {
                String key = deviceKey(device);
                device.id = key;
                JSONObject previous = inventory.optJSONObject(key);
                boolean isNew = previous == null;
                JSONObject record = previous == null ? new JSONObject() : new JSONObject(previous.toString());

                List<String> changes = new ArrayList<>();
                if (!isNew) {
                    changed(changes, "IP", previous.optString("ip", null), device.ip);
                    changed(changes, "hostname", previous.optString("hostname", null), device.hostname);
                    changed(changes, "ports", previous.optString("ports", ""), joinInts(device.openPorts));
                }

                String vendor = vendorForMac(device.mac);
                record.put("id", key);
                record.put("ip", device.ip);
                record.put("hostname", nullToEmpty(device.hostname));
                record.put("mac", nullToEmpty(device.mac));
                record.put("vendor", nullToEmpty(vendor));
                record.put("ports", joinInts(device.openPorts));
                record.put("firstSeen", isNew ? now : previous.optString("firstSeen", now));
                record.put("lastSeen", now);
                record.put("lastLatencyMs", device.latencyMs);
                if (!record.has("customName")) {
                    record.put("customName", "");
                }
                if (!record.has("notes")) {
                    record.put("notes", "");
                }

                device.vendor = emptyToNull(record.optString("vendor"));
                device.firstSeen = record.optString("firstSeen");
                device.lastSeen = record.optString("lastSeen");
                device.customName = emptyToNull(record.optString("customName"));
                device.notes = emptyToNull(record.optString("notes"));
                device.changes = changes;
                device.statusLabel = isNew ? "New" : (changes.isEmpty() ? "Known" : "Changed");
                device.statusColor = isNew ? ACCENT : (changes.isEmpty() ? MUTED : WARNING);
                next.put(key, record);
            }

            prefs().edit().putString("inventory", next.toString()).apply();
        } catch (JSONException ignored) {
        }
        return devices;
    }

    private void saveDeviceEdits(String id, String customName, String notes) {
        JSONObject inventory = loadInventory();
        JSONObject record = inventory.optJSONObject(id);
        if (record == null) {
            return;
        }
        try {
            record.put("customName", nullToEmpty(clean(customName)));
            record.put("notes", nullToEmpty(clean(notes)));
            inventory.put(id, record);
            prefs().edit().putString("inventory", inventory.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    private JSONObject loadInventory() {
        try {
            return new JSONObject(prefs().getString("inventory", "{}"));
        } catch (JSONException ex) {
            return new JSONObject();
        }
    }

    private static void changed(List<String> changes, String label, String before, String after) {
        String left = nullToEmpty(before);
        String right = nullToEmpty(after);
        if (!left.equals(right)) {
            changes.add(label);
        }
    }

    private static String deviceKey(Device device) {
        if (device.mac != null && device.mac.matches("(?i)[0-9a-f]{2}(:[0-9a-f]{2}){5}") && !device.mac.equals("00:00:00:00:00:00")) {
            return "mac:" + device.mac.toLowerCase(Locale.US);
        }
        if (device.hostname != null && !device.hostname.trim().isEmpty()) {
            return "host:" + device.hostname.trim().toLowerCase(Locale.US);
        }
        return "ip:" + device.ip;
    }

    private static String vendorForMac(String mac) {
        if (mac == null || mac.length() < 8) {
            return null;
        }
        String prefix = mac.substring(0, 8).toUpperCase(Locale.US);
        Map<String, String> vendors = vendorMap();
        return vendors.get(prefix);
    }

    private void loadOuiLookup() {
        new Thread(() -> {
            Map<String, String> loaded = new HashMap<>();
            try (InputStream input = getAssets().open("oui-db.json");
                 BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                StringBuilder jsonText = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonText.append(line);
                }
                JSONObject json = new JSONObject(jsonText.toString());
                Iterator<String> keys = json.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    if (key != null && key.length() == 6) {
                        loaded.put(key.toUpperCase(Locale.US), json.optString(key, ""));
                    }
                }
            } catch (Exception ignored) {
            }
            synchronized (this) {
                ouiLookup = loaded;
            }
            main.post(this::refreshMotokoUi);
        }).start();
    }

    private String vendorForRadioMac(String mac) {
        synchronized (this) {
            return vendorForRadioMac(mac, ouiLookup);
        }
    }

    private static String vendorForRadioMac(String mac, Map<String, String> ouiLookup) {
        if (mac == null || mac.length() < 8 || "00:00:00:00:00:00".equals(mac)) {
            return null;
        }
        if (isLocallyAdministeredMac(mac)) {
            return "Randomized";
        }
        String vendor = vendorForMac(mac);
        if (vendor != null) {
            return vendor;
        }
        String key = macOuiKey(mac);
        if (key == null) {
            return null;
        }
        if (ouiLookup != null) {
            vendor = ouiLookup.get(key);
        }
        return vendor == null || vendor.trim().isEmpty() ? null : vendor;
    }

    private static String macOuiKey(String mac) {
        String clean = mac.replace(":", "").replace("-", "").trim().toUpperCase(Locale.US);
        return clean.length() >= 6 ? clean.substring(0, 6) : null;
    }

    private static boolean isLocallyAdministeredMac(String mac) {
        String clean = mac.replace(":", "").replace("-", "").trim();
        if (clean.length() < 2) {
            return false;
        }
        try {
            return (Integer.parseInt(clean.substring(0, 2), 16) & 0x02) != 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static boolean isGroupMac(String mac) {
        String clean = mac == null ? "" : mac.replace(":", "").replace("-", "").trim();
        if (clean.length() < 2) {
            return false;
        }
        if ("ffffffffffff".equalsIgnoreCase(clean)) {
            return true;
        }
        try {
            return (Integer.parseInt(clean.substring(0, 2), 16) & 0x01) != 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static boolean sameMac(String left, String right) {
        if (left == null || right == null) {
            return left == null && right == null;
        }
        return left.equalsIgnoreCase(right);
    }

    private static Map<String, String> vendorMap() {
        Map<String, String> vendors = new LinkedHashMap<>();
        vendors.put("00:1A:11", "Google");
        vendors.put("3C:5A:B4", "Google");
        vendors.put("F4:F5:D8", "Google");
        vendors.put("DA:A1:19", "Google");
        vendors.put("00:03:93", "Apple");
        vendors.put("00:17:F2", "Apple");
        vendors.put("28:CF:E9", "Apple");
        vendors.put("A4:5E:60", "Apple");
        vendors.put("B8:27:EB", "Raspberry Pi");
        vendors.put("DC:A6:32", "Raspberry Pi");
        vendors.put("E4:5F:01", "Raspberry Pi");
        vendors.put("00:1A:A0", "Dell");
        vendors.put("00:21:70", "Dell");
        vendors.put("3C:2C:30", "Dell");
        vendors.put("00:1B:21", "Intel");
        vendors.put("00:25:90", "Intel");
        vendors.put("D8:BB:C1", "Intel");
        vendors.put("00:0C:29", "VMware");
        vendors.put("00:50:56", "VMware");
        vendors.put("F0:9F:C2", "Ubiquiti");
        vendors.put("24:A4:3C", "Ubiquiti");
        vendors.put("78:8A:20", "Ubiquiti");
        vendors.put("B0:BE:76", "TP-Link");
        vendors.put("F4:F2:6D", "TP-Link");
        vendors.put("C8:3A:35", "Tenda");
        vendors.put("B8:EC:A3", "Xiaomi");
        vendors.put("50:EC:50", "Amazon");
        vendors.put("74:C2:46", "Amazon");
        vendors.put("44:65:0D", "Amazon");
        vendors.put("00:12:17", "Cisco");
        vendors.put("00:1E:BD", "Cisco");
        vendors.put("A0:63:91", "Netgear");
        vendors.put("C4:04:15", "Netgear");
        return vendors;
    }

    private static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IPv4 address.");
        }
        long value = 0;
        for (String part : parts) {
            int octet;
            try {
                octet = Integer.parseInt(part);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid IPv4 address.");
            }
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("Invalid IPv4 address.");
            }
            value = (value << 8) | octet;
        }
        return value & 0xffffffffL;
    }

    private static String longToIp(long value) {
        return ((value >> 24) & 0xff) + "." +
                ((value >> 16) & 0xff) + "." +
                ((value >> 8) & 0xff) + "." +
                (value & 0xff);
    }

    private static int maskToPrefix(int mask) {
        if (mask == 0) {
            return 0;
        }
        int count = 0;
        while (mask != 0) {
            count += mask & 1;
            mask >>>= 1;
        }
        return count;
    }

    private void saveHistory(ScanSummary summary, List<Device> devices, String type) {
        JSONArray history = loadHistory();
        JSONArray next = new JSONArray();
        JSONObject item = new JSONObject();
        try {
            item.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
            item.put("type", fallback(type, "Scan"));
            item.put("cidr", summary.cidr);
            item.put("hosts", summary.hostTotal);
            item.put("devices", summary.deviceTotal);
            item.put("duration", summary.seconds);
            JSONArray rows = new JSONArray();
            for (Device device : devices) {
                rows.put(deviceToJson(device));
            }
            item.put("deviceRows", rows);
            next.put(item);
            for (int i = 0; i < Math.min(19, history.length()); i++) {
                next.put(history.get(i));
            }
        } catch (JSONException ignored) {
        }
        prefs().edit().putString("history", next.toString()).apply();
    }

    private static JSONObject deviceToJson(Device device) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", fallback(device.id, ""));
        json.put("ip", fallback(device.ip, ""));
        json.put("hostname", fallback(device.hostname, ""));
        json.put("mac", fallback(device.mac, ""));
        json.put("alive", device.alive);
        json.put("latencyMs", device.latencyMs);
        json.put("customName", fallback(device.customName, ""));
        json.put("notes", fallback(device.notes, ""));
        json.put("vendor", fallback(device.vendor, ""));
        json.put("firstSeen", fallback(device.firstSeen, ""));
        json.put("lastSeen", fallback(device.lastSeen, ""));
        json.put("statusLabel", fallback(device.statusLabel, "Known"));
        json.put("statusColor", device.statusColor);
        JSONArray ports = new JSONArray();
        for (Integer port : device.openPorts) {
            if (port != null) {
                ports.put(port);
            }
        }
        json.put("openPorts", ports);
        JSONArray changes = new JSONArray();
        for (String change : device.changes) {
            changes.put(change);
        }
        json.put("changes", changes);
        return json;
    }

    private static Device deviceFromJson(JSONObject json) {
        if (json == null) {
            return null;
        }
        String ip = clean(json.optString("ip", ""));
        if (ip == null) {
            return null;
        }
        List<Integer> ports = new ArrayList<>();
        JSONArray portRows = json.optJSONArray("openPorts");
        if (portRows != null) {
            for (int i = 0; i < portRows.length(); i++) {
                int port = portRows.optInt(i, -1);
                if (port > 0) {
                    ports.add(port);
                }
            }
        }
        Device device = new Device(
                ip,
                clean(json.optString("hostname", "")),
                clean(json.optString("mac", "")),
                ports,
                json.optBoolean("alive", true),
                json.optLong("latencyMs", -1)
        );
        device.id = clean(json.optString("id", ""));
        device.customName = clean(json.optString("customName", ""));
        device.notes = clean(json.optString("notes", ""));
        device.vendor = clean(json.optString("vendor", ""));
        device.firstSeen = clean(json.optString("firstSeen", ""));
        device.lastSeen = clean(json.optString("lastSeen", ""));
        device.statusLabel = fallback(clean(json.optString("statusLabel", "")), "Known");
        device.statusColor = json.optInt("statusColor", MUTED);
        JSONArray changes = json.optJSONArray("changes");
        if (changes != null) {
            for (int i = 0; i < changes.length(); i++) {
                String change = clean(changes.optString(i, ""));
                if (change != null) {
                    device.changes.add(change);
                }
            }
        }
        return device;
    }

    private JSONArray loadHistory() {
        try {
            return new JSONArray(prefs().getString("history", "[]"));
        } catch (JSONException ex) {
            return new JSONArray();
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("netlens", MODE_PRIVATE);
    }

    private static String joinInts(List<Integer> values) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                out.append(", ");
            }
            out.append(values.get(i));
        }
        return out.toString();
    }

    private static String joinStrings(List<String> values) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                out.append(", ");
            }
            out.append(values.get(i));
        }
        return out.toString();
    }

    private static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value;
    }

    private static String fallback(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private boolean hasWifiScanPermission() {
        boolean fineLocation = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean nearby = Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED;
        return fineLocation && nearby;
    }

    private void requestWifiScanPermission() {
        List<String> permissions = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES);
        }
        if (!permissions.isEmpty()) {
            requestPermissions(permissions.toArray(new String[0]), 8);
        }
    }

    private static String cleanSsid(String ssid) {
        if (ssid == null || ssid.trim().isEmpty() || ssid.equals("<unknown ssid>")) {
            return "Hidden SSID";
        }
        return ssid;
    }

    private static String signalLabel(int rssi) {
        if (rssi >= -45) {
            return "Hot";
        }
        if (rssi >= -60) {
            return "Near";
        }
        if (rssi >= -72) {
            return "Usable";
        }
        return "Far";
    }

    private static int signalColor(int rssi) {
        if (rssi >= -60) {
            return ACCENT;
        }
        if (rssi >= -72) {
            return WARNING;
        }
        return MUTED;
    }

    private static String distanceHint(int rssi) {
        if (rssi >= -45) {
            return "very close";
        }
        if (rssi >= -55) {
            return "same room";
        }
        if (rssi >= -67) {
            return "nearby";
        }
        if (rssi >= -78) {
            return "farther away";
        }
        return "weak signal";
    }

    private static String signalMeter(int rssi) {
        int bars;
        if (rssi >= -45) {
            bars = 10;
        } else if (rssi >= -55) {
            bars = 8;
        } else if (rssi >= -67) {
            bars = 6;
        } else if (rssi >= -78) {
            bars = 4;
        } else {
            bars = 2;
        }
        StringBuilder out = new StringBuilder("Signal  ");
        for (int i = 0; i < 10; i++) {
            out.append(i < bars ? "|" : ".");
        }
        return out.toString();
    }

    private static String channelAdvice(List<ScanResult> scans) {
        int ch1 = 0;
        int ch6 = 0;
        int ch11 = 0;
        int five = 0;
        int six = 0;
        for (ScanResult scan : scans) {
            int channel = channelForFrequency(scan.frequency);
            if (scan.frequency >= 5925) {
                six++;
            } else if (scan.frequency >= 4900) {
                five++;
            } else if (channel >= 1 && channel <= 3) {
                ch1++;
            } else if (channel >= 4 && channel <= 8) {
                ch6++;
            } else if (channel >= 9 && channel <= 11) {
                ch11++;
            }
        }
        int bestChannel = 1;
        int bestCount = ch1;
        if (ch6 < bestCount) {
            bestChannel = 6;
            bestCount = ch6;
        }
        if (ch11 < bestCount) {
            bestChannel = 11;
            bestCount = ch11;
        }
        return "Channel tip: 2.4 GHz looks clearest near ch " + bestChannel +
                " (" + bestCount + " nearby). 5 GHz APs: " + five + ", 6 GHz APs: " + six + ".";
    }

    private static String bandLabel(int frequency) {
        if (frequency >= 5925) {
            return "6 GHz";
        }
        if (frequency >= 4900) {
            return "5 GHz";
        }
        if (frequency >= 2400) {
            return "2.4 GHz";
        }
        return frequency + " MHz";
    }

    private static int channelForFrequency(int frequency) {
        if (frequency == 2484) {
            return 14;
        }
        if (frequency >= 2412 && frequency <= 2472) {
            return (frequency - 2407) / 5;
        }
        if (frequency >= 5000 && frequency <= 5895) {
            return (frequency - 5000) / 5;
        }
        if (frequency >= 5955 && frequency <= 7115) {
            return (frequency - 5950) / 5;
        }
        return 0;
    }

    private static String securityLabel(String capabilities) {
        if (capabilities == null || capabilities.trim().isEmpty()) {
            return "Security: unknown";
        }
        String caps = capabilities.toUpperCase(Locale.US);
        if (caps.contains("SAE")) {
            return "Security: WPA3";
        }
        if (caps.contains("WPA2")) {
            return "Security: WPA2";
        }
        if (caps.contains("WPA")) {
            return "Security: WPA";
        }
        if (caps.contains("WEP")) {
            return "Security: WEP";
        }
        return "Security: open";
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setDividerPadding(dp(8));
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setPadding(0, dp(8), 0, dp(8));
        return layout;
    }

    private Button segmentButton(String value, boolean selected) {
        Button button = new Button(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextColor(selected ? Color.WHITE : INK);
        round(button, selected ? ACCENT_DARK : SOFT, 16, selected ? 0 : LINE, selected ? 0 : 1);
        button.setOnClickListener(v -> switchSection(value));
        return button;
    }

    private Button secondaryButton(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextColor(INK);
        round(button, SOFT, 14, LINE, 1);
        return button;
    }

    private Button presetButton(String value, String ports) {
        Button button = secondaryButton(value);
        button.setTextSize(12);
        button.setOnClickListener(v -> {
            portsInput.setText(ports);
            statusText.setText(value + " profile loaded.");
        });
        return button;
    }

    private void switchSection(String section) {
        boolean local = section.startsWith("Local");
        boolean wifi = section.startsWith("Wi-Fi");
        boolean motoko = section.startsWith("Motoko");
        localSection.setVisibility(local ? View.VISIBLE : View.GONE);
        wifiSection.setVisibility(wifi ? View.VISIBLE : View.GONE);
        motokoSection.setVisibility(motoko ? View.VISIBLE : View.GONE);
        styleSegment(localTab, local);
        styleSegment(wifiTab, wifi);
        styleSegment(motokoTab, motoko);
    }

    private void styleSegment(Button button, boolean selected) {
        button.setTextColor(selected ? Color.WHITE : INK);
        round(button, selected ? ACCENT_DARK : SOFT, 16, selected ? 0 : LINE, selected ? 0 : 1);
    }

    private LinearLayout panel() {
        LinearLayout layout = column();
        round(layout, PANEL, 18, LINE, 1);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(8), 0, dp(10));
        layout.setLayoutParams(params);
        return layout;
    }

    private TextView metric(LinearLayout parent, String label) {
        LinearLayout box = column();
        round(box, PANEL, 16, LINE, 1);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(0, dp(10), dp(8), dp(12));
        parent.addView(box, params);
        box.addView(text(label, 12, MUTED, true));
        TextView value = text("0", 24, INK, true);
        box.addView(value);
        return value;
    }

    private TextView smallStat(LinearLayout parent, String label, String initial) {
        LinearLayout box = column();
        round(box, PANEL_ALT, 14, LINE, 1);
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(0, dp(8), dp(8), dp(8));
        parent.addView(box, params);
        box.addView(text(label, 12, MUTED, true));
        TextView value = text(initial, 18, INK, true);
        box.addView(value);
        return value;
    }

    private TextView label(String value) {
        TextView view = text(value, 12, MUTED, true);
        view.setPadding(0, dp(10), 0, dp(4));
        return view;
    }

    private EditText input(String hint) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextSize(16);
        input.setSelectAllOnFocus(false);
        input.setPadding(dp(12), 0, dp(12), 0);
        round(input, PANEL_ALT, 14, LINE, 1);
        return input;
    }

    private TextView empty(String value) {
        TextView view = text(value, 14, MUTED, false);
        view.setPadding(dp(12), dp(18), dp(12), dp(18));
        return view;
    }

    private TextView badge(String value, int color) {
        TextView view = text(value, 12, color, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(28));
        view.setPadding(dp(10), dp(3), dp(10), dp(3));
        round(view, Color.argb(26, Color.red(color), Color.green(color), Color.blue(color)), 999, 0, 0);
        return view;
    }

    private TextView statusLine(String value, int color) {
        TextView view = text(value, 13, color, true);
        view.setPadding(dp(10), dp(7), dp(10), dp(7));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(8), 0, 0);
        view.setLayoutParams(params);
        round(view, Color.argb(20, Color.red(color), Color.green(color), Color.blue(color)), 999, 0, 0);
        return view;
    }

    private TextView stepChip(String value) {
        TextView view = text(value, 12, ACCENT_DARK, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(32));
        view.setPadding(dp(10), dp(4), dp(10), dp(4));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(0, dp(2), dp(8), dp(8));
        view.setLayoutParams(params);
        round(view, Color.argb(32, Color.red(ACCENT_DARK), Color.green(ACCENT_DARK), Color.blue(ACCENT_DARK)), 999, 0, 0);
        return view;
    }

    private TextView sectionTitle(String value) {
        TextView view = text(value, 22, INK, true);
        view.setPadding(0, dp(20), 0, dp(6));
        return view;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setIncludeFontPadding(true);
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private void round(View view, int fill, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        view.setBackground(drawable);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int systemBarDimension(String name) {
        int id = getResources().getIdentifier(name, "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : 0;
    }

    private void requestOptionalWifiPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.NEARBY_WIFI_DEVICES}, 7);
        }
    }

    private static class HostScan implements Callable<Device> {
        private final String ip;
        private final List<Integer> ports;
        private final Map<String, String> macs;

        HostScan(String ip, List<Integer> ports, Map<String, String> macs) {
            this.ip = ip;
            this.ports = ports;
            this.macs = macs;
        }

        @Override
        public Device call() {
            long start = System.currentTimeMillis();
            boolean alive = false;
            String hostname = null;
            try {
                InetAddress address = InetAddress.getByName(ip);
                alive = address.isReachable(REACHABLE_TIMEOUT_MS);
                hostname = address.getCanonicalHostName();
                if (hostname.equals(ip)) {
                    hostname = null;
                }
            } catch (IOException ignored) {
            }

            List<Integer> open = new ArrayList<>();
            for (int port : ports) {
                if (tcpOpen(ip, port)) {
                    open.add(port);
                }
            }
            if (!open.isEmpty()) {
                alive = true;
            }

            long elapsed = System.currentTimeMillis() - start;
            return new Device(ip, hostname, macs.get(ip), open, alive, alive ? elapsed : -1);
        }

        private static boolean tcpOpen(String ip, int port) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(ip, port), SOCKET_TIMEOUT_MS);
                return true;
            } catch (IOException ex) {
                return false;
            }
        }
    }

    private class MotokoTacticalView extends View {
        static final int MODE_ALL = 0;
        static final int MODE_CLUSTERS = 1;
        static final int MODE_LINKS = 2;
        static final int MODE_STATIONS = 3;
        private static final int MAX_AP_ROWS = 24;
        private static final int MAX_AP_CLUSTER_ROWS = 8;
        private static final int MAX_MULTI_AP_ROWS = 6;
        private static final int MAX_DATA_LINK_ROWS = 18;
        private static final int MAX_RANDOM_DATA_LINK_ROWS = 10;
        private static final int MAX_PROBE_ROWS = 14;
        private static final int MAX_STATION_ROWS = 24;
        private static final int MAX_RANDOM_ROWS = 12;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private MotokoSnapshot snapshot = MotokoSnapshot.empty();
        private int focusMode = MODE_ALL;

        MotokoTacticalView(Context context) {
            super(context);
            setWillNotDraw(false);
        }

        void setSnapshot(MotokoSnapshot next) {
            snapshot = next == null ? MotokoSnapshot.empty() : next;
            updatePreferredHeight();
            invalidate();
        }

        void setFocusMode(int mode) {
            focusMode = mode;
            updatePreferredHeight();
            invalidate();
        }

        private void updatePreferredHeight() {
            ViewGroup.LayoutParams params = getLayoutParams();
            if (params != null) {
                int desired = preferredHeight();
                if (Math.abs(params.height - desired) > dp(6)) {
                    params.height = desired;
                    setLayoutParams(params);
                }
            }
        }

        private int preferredHeight() {
            int apRows = Math.max(1, Math.min(MAX_AP_ROWS, snapshot.aps.size()));
            int apClusterRows = Math.max(1, Math.min(MAX_AP_CLUSTER_ROWS, snapshot.apClusters.size()));
            int multiApRows = Math.max(1, Math.min(MAX_MULTI_AP_ROWS, snapshot.multiApStations.size()));
            int dataRows = Math.max(1, Math.min(MAX_DATA_LINK_ROWS, snapshot.dataLinks.size()));
            int randomDataRows = Math.max(1, Math.min(MAX_RANDOM_DATA_LINK_ROWS, snapshot.randomizedDataLinks.size()));
            int probeRows = Math.max(1, Math.min(MAX_PROBE_ROWS, snapshot.probeRequests.size()));
            int stationRows = Math.max(1, Math.min(MAX_STATION_ROWS, snapshot.stations.size()));
            int randomRows = Math.max(1, Math.min(MAX_RANDOM_ROWS, snapshot.randomizedStations.size()));
            int height = dp(238);
            if (focusMode == MODE_ALL) {
                height += panelHeight(apRows, 30, 48);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_CLUSTERS) {
                height += panelHeight(apClusterRows, 34, 46);
                if (focusMode == MODE_ALL && !snapshot.multiApStations.isEmpty()) {
                    height += panelHeight(multiApRows, 28, 46);
                }
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS || focusMode == MODE_CLUSTERS) {
                height += panelHeight(dataRows, 30, 44);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS) {
                height += panelHeight(randomDataRows, 28, 44);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS) {
                height += panelHeight(probeRows, 26, 42);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_STATIONS) {
                height += panelHeight(stationRows, 30, 44) + panelHeight(randomRows, 28, 44);
            }
            return height + dp(46);
        }

        private int panelHeight(int rows, int rowDp, int chromeDp) {
            return dp(chromeDp + rows * rowDp);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(5, 10, 18));
            canvas.drawRoundRect(0, 0, width, height, dp(16), dp(16), paint);
            drawTacticalGrid(canvas, width, height);

            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD));
            paint.setTextSize(dp(12));
            paint.setColor(Color.rgb(97, 224, 210));
            canvas.drawText("TACTICAL RF", dp(14), dp(26), paint);
            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL));
            paint.setTextSize(dp(10));
            paint.setColor(Color.rgb(125, 151, 170));
            canvas.drawText("ch " + (snapshot.channel > 0 ? snapshot.channel : "?") + "  passive RX  10s deauth " +
                    snapshot.deauthWindow + "  new APs " + snapshot.newApWindow, dp(124), dp(26), paint);

            drawChannelUsage(canvas, dp(14), dp(42), width - dp(28), dp(64));
            drawPacketMix(canvas, dp(14), dp(118), width - dp(28), dp(34));
            drawThreatStrip(canvas, dp(14), dp(166), width - dp(28), dp(42));
            int y = dp(226);
            if (focusMode == MODE_ALL) {
                int apRows = Math.max(1, Math.min(MAX_AP_ROWS, snapshot.aps.size()));
                int apHeight = panelHeight(apRows, 30, 48);
                drawApRows(canvas, dp(14), y, width - dp(28), apHeight, apRows);
                y += apHeight + dp(12);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_CLUSTERS) {
                int apClusterRows = Math.max(1, Math.min(MAX_AP_CLUSTER_ROWS, snapshot.apClusters.size()));
                int apClusterHeight = panelHeight(apClusterRows, 34, 46);
                drawApClusters(canvas, dp(14), y, width - dp(28), apClusterHeight, apClusterRows);
                y += apClusterHeight + dp(12);
                if (focusMode == MODE_ALL && !snapshot.multiApStations.isEmpty()) {
                    int multiApRows = Math.max(1, Math.min(MAX_MULTI_AP_ROWS, snapshot.multiApStations.size()));
                    int multiApHeight = panelHeight(multiApRows, 28, 46);
                    drawMultiApStations(canvas, dp(14), y, width - dp(28), multiApHeight, multiApRows);
                    y += multiApHeight + dp(12);
                }
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS || focusMode == MODE_CLUSTERS) {
                int dataRows = Math.max(1, Math.min(MAX_DATA_LINK_ROWS, snapshot.dataLinks.size()));
                int dataHeight = panelHeight(dataRows, 30, 44);
                drawDataLinks(canvas, dp(14), y, width - dp(28), dataHeight, dataRows);
                y += dataHeight + dp(12);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS) {
                int randomDataRows = Math.max(1, Math.min(MAX_RANDOM_DATA_LINK_ROWS, snapshot.randomizedDataLinks.size()));
                int randomDataHeight = panelHeight(randomDataRows, 28, 44);
                drawRandomizedDataLinks(canvas, dp(14), y, width - dp(28), randomDataHeight, randomDataRows);
                y += randomDataHeight + dp(12);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_LINKS) {
                int probeRows = Math.max(1, Math.min(MAX_PROBE_ROWS, snapshot.probeRequests.size()));
                int probeHeight = panelHeight(probeRows, 26, 42);
                drawProbeRows(canvas, dp(14), y, width - dp(28), probeHeight, probeRows);
                y += probeHeight + dp(12);
            }
            if (focusMode == MODE_ALL || focusMode == MODE_STATIONS) {
                int stationRows = Math.max(1, Math.min(MAX_STATION_ROWS, snapshot.stations.size()));
                int stationHeight = panelHeight(stationRows, 30, 44);
                drawStationRows(canvas, dp(14), y, width - dp(28), stationHeight, stationRows);
                y += stationHeight + dp(12);
                int randomRows = Math.max(1, Math.min(MAX_RANDOM_ROWS, snapshot.randomizedStations.size()));
                int randomHeight = panelHeight(randomRows, 28, 44);
                drawRandomizedRows(canvas, dp(14), y, width - dp(28), randomHeight, randomRows);
            }
        }

        private void drawTacticalGrid(Canvas canvas, int width, int height) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.argb(26, 97, 224, 210));
            for (int x = dp(14); x < width; x += dp(28)) {
                canvas.drawLine(x, 0, x, height, paint);
            }
            for (int y = dp(14); y < height; y += dp(28)) {
                canvas.drawLine(0, y, width, y, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawChannelUsage(Canvas canvas, int x, int y, int w, int h) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(43, 182, 214));
            label(canvas, "CHANNEL USAGE", x + dp(8), y + dp(16), Color.rgb(43, 182, 214));
            int max = 1;
            for (int ch = 1; ch <= 14; ch++) {
                max = Math.max(max, snapshot.channelCounts[ch]);
            }
            float barW = (w - dp(20)) / 14f;
            int base = y + h - dp(14);
            int top = y + dp(24);
            for (int ch = 1; ch <= 14; ch++) {
                float bx = x + dp(10) + (ch - 1) * barW;
                float bh = (base - top) * (snapshot.channelCounts[ch] / (float) max);
                boolean hot = ch == snapshot.channel;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(hot ? Color.rgb(0, 220, 255) : Color.rgb(55, 102, 120));
                canvas.drawRoundRect(bx + dp(1), base - bh, bx + barW - dp(2), base, dp(2), dp(2), paint);
                paint.setTextSize(dp(8));
                paint.setColor(hot ? Color.rgb(168, 243, 255) : Color.rgb(122, 145, 160));
                paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(String.valueOf(ch), bx + barW / 2f, y + h - dp(3), paint);
            }
            paint.setTextAlign(Paint.Align.LEFT);
        }

        private void drawPacketMix(Canvas canvas, int x, int y, int w, int h) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(100, 220, 130));
            int total = Math.max(1, snapshot.beacons + snapshot.probes + snapshot.data + snapshot.deauths);
            int bx = x + dp(8);
            int by = y + dp(9);
            int bw = w - dp(16);
            drawMixSegment(canvas, bx, by, bw, snapshot.beacons / (float) total, Color.rgb(0, 210, 220), 0);
            drawMixSegment(canvas, bx, by, bw, snapshot.probes / (float) total, Color.rgb(255, 70, 145), snapshot.beacons / (float) total);
            drawMixSegment(canvas, bx, by, bw, snapshot.data / (float) total, Color.rgb(100, 170, 255), (snapshot.beacons + snapshot.probes) / (float) total);
            drawMixSegment(canvas, bx, by, bw, snapshot.deauths / (float) total, Color.rgb(255, 80, 55), (snapshot.beacons + snapshot.probes + snapshot.data) / (float) total);
            paint.setTextSize(dp(8));
            paint.setColor(Color.rgb(176, 196, 210));
            canvas.drawText("BEACON " + snapshot.beacons + "   PROBE " + snapshot.probes +
                    "   DATA " + snapshot.data + "   DEAUTH " + snapshot.deauths, bx, y + dp(28), paint);
        }

        private void drawMixSegment(Canvas canvas, int x, int y, int width, float fraction, int color, float offset) {
            if (fraction <= 0) {
                return;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawRoundRect(x + width * offset, y, x + width * (offset + fraction), y + dp(8), dp(3), dp(3), paint);
        }

        private void drawThreatStrip(Canvas canvas, int x, int y, int w, int h) {
            boolean alert = snapshot.deauthWindow >= 5 || snapshot.newApWindow > 25;
            int color = alert ? Color.rgb(255, 76, 58) : Color.rgb(92, 210, 130);
            drawPanelFrame(canvas, x, y, w, h, color);
            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD));
            paint.setTextSize(dp(12));
            paint.setColor(color);
            String title = alert ? "WIDS ALERT" : "WIDS NOMINAL";
            canvas.drawText(title, x + dp(8), y + dp(17), paint);
            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL));
            paint.setTextSize(dp(10));
            paint.setColor(Color.rgb(176, 196, 210));
            String detail = alert
                    ? "deauth " + snapshot.deauthWindow + "/10s  new APs " + snapshot.newApWindow + "/12s"
                    : "no current deauth flood or beacon storm signatures";
            canvas.drawText(detail, x + dp(8), y + dp(34), paint);
        }

        private void drawApRows(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(0, 220, 220));
            String title = "ACCESS POINTS [" + snapshot.aps.size() + "]";
            if (snapshot.aps.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(0, 220, 220));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("SSID / BSSID", x + dp(8), y + dp(30), paint);
            canvas.drawText("SEC", x + w - dp(162), y + dp(30), paint);
            canvas.drawText("SIG", x + w - dp(108), y + dp(30), paint);
            canvas.drawText("CLI", x + w - dp(42), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.aps.size(); i++) {
                MotokoAp ap = snapshot.aps.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(securityColor(ap.security));
                drawFit(canvas, fallback(ap.ssid, "<hidden>"), x + dp(8), rowY, w - dp(190));
                paint.setColor(Color.rgb(116, 137, 153));
                paint.setTextSize(dp(8));
                String vendor = fallback(vendorForRadioMac(ap.bssid), "Unknown vendor");
                drawFit(canvas, vendor + "  " + shortMac(ap.bssid) + "  ch" + ap.channel + "  " + fallback(ap.phy, ""),
                        x + dp(8), rowY + dp(13), w - dp(126));
                paint.setTextSize(dp(10));
                paint.setColor(securityColor(ap.security));
                canvas.drawText(truncate(fallback(ap.security, "?"), 7), x + w - dp(162), rowY, paint);
                signalBar(canvas, x + w - dp(108), rowY - dp(8), dp(46), ap.avgRssi());
                paint.setColor(ap.clients.size() > 0 ? Color.rgb(92, 220, 130) : Color.rgb(116, 137, 153));
                canvas.drawText(String.valueOf(ap.clients.size()), x + w - dp(42), rowY, paint);
                rowY += dp(30);
            }
            if (snapshot.aps.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for beacons", x + dp(8), rowY, paint);
            }
        }

        private void drawProbeRows(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(255, 210, 70));
            String title = "PROBE REQUESTS [" + snapshot.probeRequests.size() + "]";
            if (snapshot.probeRequests.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(255, 210, 70));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("SSID BEING SOUGHT", x + dp(8), y + dp(30), paint);
            canvas.drawText("FROM", x + w - dp(104), y + dp(30), paint);
            canvas.drawText("SIG", x + w - dp(54), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.probeRequests.size(); i++) {
                MotokoProbe probe = snapshot.probeRequests.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(235, 224, 170));
                drawFit(canvas, fallback(probe.ssid, "wildcard SSID"), x + dp(8), rowY, w - dp(150));
                paint.setColor(Color.rgb(128, 150, 166));
                canvas.drawText(String.valueOf(probe.stations.size()), x + w - dp(98), rowY, paint);
                signalBar(canvas, x + w - dp(54), rowY - dp(8), dp(42), probe.strongestRssi);
                rowY += dp(26);
            }
            if (snapshot.probeRequests.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for named probe requests", x + dp(8), rowY, paint);
            }
        }

        private void drawDataLinks(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(100, 170, 255));
            String title = "DATA LINKS [" + snapshot.dataLinks.size() + "]";
            if (snapshot.dataLinks.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(100, 170, 255));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("STATION -> AP", x + dp(8), y + dp(30), paint);
            canvas.drawText("DATA", x + w - dp(104), y + dp(30), paint);
            canvas.drawText("SIG", x + w - dp(54), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.dataLinks.size(); i++) {
                MotokoStation station = snapshot.dataLinks.get(i);
                boolean groupStart = i == 0 || !sameMac(station.bssid, snapshot.dataLinks.get(i - 1).bssid);
                int groupColor = apGroupColor(station.bssid);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(groupColor);
                canvas.drawRoundRect(x + dp(5), rowY - dp(10), x + dp(8), rowY + dp(17), dp(2), dp(2), paint);
                paint.setTextSize(dp(10));
                paint.setColor(groupColor);
                String apName = apNameFor(station.bssid);
                String vendor = vendorForRadioMac(station.mac);
                String stationLabel = stationLabelForLink(station.mac, vendor);
                drawFit(canvas, stationLabel + " -> " + fallback(apName, fallback(station.bssid, "?")),
                        x + dp(14), rowY, w - dp(148));
                paint.setTextSize(dp(8));
                paint.setColor(groupStart ? Color.rgb(176, 196, 210) : Color.rgb(128, 150, 166));
                String detail = groupStart
                        ? "same AP  " + groupLinkCount(station.bssid) + " stations / " +
                        groupDataTotal(station.bssid) + " data frames"
                        : vendor == null
                        ? "unresolved station  " + station.mac
                        : vendor + "  AP " + fallback(station.bssid, "unknown BSSID");
                drawFit(canvas, detail, x + dp(14), rowY + dp(13), w - dp(132));
                paint.setTextSize(dp(10));
                paint.setColor(groupColor);
                canvas.drawText(String.valueOf(station.data), x + w - dp(104), rowY, paint);
                signalBar(canvas, x + w - dp(54), rowY - dp(8), dp(42), station.avgRssi());
                rowY += dp(30);
            }
            if (snapshot.dataLinks.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for associated data frames", x + dp(8), rowY, paint);
            }
        }

        private int groupLinkCount(String bssid) {
            int count = 0;
            for (MotokoStation station : snapshot.dataLinks) {
                if (sameMac(bssid, station.bssid)) {
                    count++;
                }
            }
            return count;
        }

        private int groupDataTotal(String bssid) {
            int total = 0;
            for (MotokoStation station : snapshot.dataLinks) {
                if (sameMac(bssid, station.bssid)) {
                    total += station.data;
                }
            }
            return total;
        }

        private int apGroupColor(String bssid) {
            int[] colors = {
                    Color.rgb(96, 220, 130),
                    Color.rgb(100, 170, 255),
                    Color.rgb(255, 190, 80),
                    Color.rgb(174, 118, 255),
                    Color.rgb(97, 224, 210),
                    Color.rgb(255, 115, 150)
            };
            if (bssid == null) {
                return colors[1];
            }
            return colors[Math.abs(bssid.toLowerCase(Locale.US).hashCode()) % colors.length];
        }

        private void drawRandomizedDataLinks(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(128, 150, 166));
            String title = "RANDOMIZED DATA LINKS [" + snapshot.randomizedDataLinks.size() + "]";
            if (snapshot.randomizedDataLinks.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(150, 170, 188));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("PRIVACY MAC -> AP", x + dp(8), y + dp(30), paint);
            canvas.drawText("DATA", x + w - dp(104), y + dp(30), paint);
            canvas.drawText("SIG", x + w - dp(54), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.randomizedDataLinks.size(); i++) {
                MotokoStation station = snapshot.randomizedDataLinks.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(176, 196, 210));
                drawFit(canvas, station.mac + " -> " + fallback(apNameFor(station.bssid), fallback(station.bssid, "?")),
                        x + dp(8), rowY, w - dp(142));
                paint.setTextSize(dp(8));
                paint.setColor(Color.rgb(128, 150, 166));
                drawFit(canvas, "privacy MAC  AP " + fallback(station.bssid, "unknown BSSID"),
                        x + dp(8), rowY + dp(13), w - dp(126));
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(100, 170, 255));
                canvas.drawText(String.valueOf(station.data), x + w - dp(104), rowY, paint);
                signalBar(canvas, x + w - dp(54), rowY - dp(8), dp(42), station.avgRssi());
                rowY += dp(28);
            }
            if (snapshot.randomizedDataLinks.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("no privacy MAC data links in this view", x + dp(8), rowY, paint);
            }
        }

        private void drawApClusters(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(174, 118, 255));
            String title = "AP CLUSTERS [" + snapshot.apClusters.size() + "]";
            if (snapshot.apClusters.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(174, 118, 255));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("AP WITH STATIONS", x + dp(8), y + dp(30), paint);
            canvas.drawText("STA", x + w - dp(108), y + dp(30), paint);
            canvas.drawText("DATA", x + w - dp(58), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.apClusters.size(); i++) {
                MotokoApCluster cluster = snapshot.apClusters.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(224, 214, 255));
                drawFit(canvas, fallback(cluster.ssid, "<hidden>") + "  " + shortMac(cluster.bssid),
                        x + dp(8), rowY, w - dp(154));
                paint.setTextSize(dp(8));
                paint.setColor(Color.rgb(128, 150, 166));
                String detail = cluster.reason + "  ch" + cluster.channel + "  " +
                        fallback(cluster.vendor, "Unknown vendor") + "  max " + cluster.strongestClientRssi + " dBm";
                drawFit(canvas, detail, x + dp(8), rowY + dp(13), w - dp(126));
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(174, 118, 255));
                canvas.drawText(String.valueOf(cluster.clientCount), x + w - dp(108), rowY, paint);
                paint.setColor(Color.rgb(100, 170, 255));
                canvas.drawText(String.valueOf(cluster.data), x + w - dp(58), rowY, paint);
                rowY += dp(34);
            }
            if (snapshot.apClusters.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for APs with multiple linked stations", x + dp(8), rowY, paint);
            }
        }

        private void drawMultiApStations(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(255, 145, 82));
            String title = "ROAMING / MULTI-AP STATIONS [" + snapshot.multiApStations.size() + "]";
            if (snapshot.multiApStations.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(255, 145, 82));
            paint.setTextSize(dp(9));
            paint.setColor(Color.rgb(118, 142, 160));
            canvas.drawText("STATION / ROAMING VIEW", x + dp(8), y + dp(30), paint);
            canvas.drawText("APs", x + w - dp(108), y + dp(30), paint);
            canvas.drawText("DATA", x + w - dp(58), y + dp(30), paint);
            int rowY = y + dp(46);
            for (int i = 0; i < rows && i < snapshot.multiApStations.size(); i++) {
                MotokoMultiApStation station = snapshot.multiApStations.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(station.randomized ? Color.rgb(150, 170, 188) : Color.rgb(255, 220, 190));
                drawFit(canvas, station.mac, x + dp(8), rowY, w - dp(154));
                paint.setTextSize(dp(8));
                paint.setColor(Color.rgb(128, 150, 166));
                String detail = (station.randomized ? "privacy MAC" : fallback(station.vendor, "Unknown vendor")) +
                        "  linked " + station.apTailList;
                drawFit(canvas, detail, x + dp(8), rowY + dp(13), w - dp(126));
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(255, 145, 82));
                canvas.drawText(String.valueOf(station.apCount), x + w - dp(108), rowY, paint);
                paint.setColor(Color.rgb(100, 170, 255));
                canvas.drawText(String.valueOf(station.data), x + w - dp(58), rowY, paint);
                rowY += dp(28);
            }
            if (snapshot.multiApStations.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for stations linked to multiple APs", x + dp(8), rowY, paint);
            }
        }

        private void drawStationRows(Canvas canvas, int x, int y, int w, int h, int rows) {
            if (h < dp(28)) {
                return;
            }
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(255, 65, 145));
            String title = "KNOWN STATIONS [" + snapshot.stations.size() + "]";
            if (snapshot.stations.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(255, 65, 145));
            int rowY = y + dp(38);
            for (int i = 0; i < rows && i < snapshot.stations.size(); i++) {
                MotokoStation station = snapshot.stations.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(213, 226, 236));
                drawFit(canvas, station.mac, x + dp(8), rowY, w - dp(114));
                signalBar(canvas, x + w - dp(86), rowY - dp(8), dp(54), station.avgRssi());
                paint.setTextSize(dp(9));
                paint.setColor(Color.rgb(128, 150, 166));
                String vendor = fallback(vendorForRadioMac(station.mac), "Unknown vendor");
                String detail = station.data > 0
                        ? vendor + "  assoc " + fallback(shortMac(station.bssid), "?") + "  data " + station.data
                        : vendor + "  probes " + station.probes.size();
                drawFit(canvas, detail, x + dp(8), rowY + dp(13), w - dp(96));
                rowY += dp(30);
            }
            if (snapshot.stations.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("waiting for non-randomized stations", x + dp(8), rowY, paint);
            }
        }

        private void drawRandomizedRows(Canvas canvas, int x, int y, int w, int h, int rows) {
            drawPanelFrame(canvas, x, y, w, h, Color.rgb(128, 150, 166));
            String title = "RANDOMIZED STATIONS [" + snapshot.randomizedStations.size() + "]";
            if (snapshot.randomizedStations.size() > rows) {
                title += " TOP " + rows;
            }
            label(canvas, title, x + dp(8), y + dp(15), Color.rgb(150, 170, 188));
            int rowY = y + dp(38);
            for (int i = 0; i < rows && i < snapshot.randomizedStations.size(); i++) {
                MotokoStation station = snapshot.randomizedStations.get(i);
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(176, 196, 210));
                drawFit(canvas, station.mac, x + dp(8), rowY, w - dp(112));
                signalBar(canvas, x + w - dp(86), rowY - dp(8), dp(54), station.avgRssi());
                paint.setTextSize(dp(9));
                paint.setColor(Color.rgb(128, 150, 166));
                String detail = station.data > 0
                        ? "privacy MAC  assoc " + fallback(shortMac(station.bssid), "?") + "  data " + station.data
                        : "privacy MAC  probes " + station.probes.size();
                drawFit(canvas, detail, x + dp(8), rowY + dp(13), w - dp(96));
                rowY += dp(28);
            }
            if (snapshot.randomizedStations.isEmpty()) {
                paint.setTextSize(dp(10));
                paint.setColor(Color.rgb(108, 128, 144));
                canvas.drawText("no randomized station traffic grouped here", x + dp(8), rowY, paint);
            }
        }

        private String apNameFor(String bssid) {
            if (bssid == null) {
                return null;
            }
            for (MotokoAp ap : snapshot.aps) {
                if (bssid.equalsIgnoreCase(ap.bssid)) {
                    return fallback(ap.ssid, shortMac(ap.bssid));
                }
            }
            return shortMac(bssid);
        }

        private String stationLabelForLink(String mac, String vendor) {
            if (mac == null) {
                return "?";
            }
            if (vendor == null || "Randomized".equals(vendor)) {
                return mac;
            }
            return fallback(shortMac(mac), mac);
        }

        private void drawPanelFrame(Canvas canvas, int x, int y, int w, int h, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(184, 8, 17, 28));
            canvas.drawRoundRect(x, y, x + w, y + h, dp(8), dp(8), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.argb(130, Color.red(color), Color.green(color), Color.blue(color)));
            canvas.drawRoundRect(x, y, x + w, y + h, dp(8), dp(8), paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void label(Canvas canvas, String value, int x, int y, int color) {
            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD));
            paint.setTextSize(dp(10));
            paint.setColor(color);
            canvas.drawText(value, x, y, paint);
            paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL));
        }

        private void signalBar(Canvas canvas, int x, int y, int width, int rssi) {
            float frac = Math.max(0f, Math.min(1f, (rssi + 95) / 60f));
            int color = frac > 0.6f ? Color.rgb(90, 220, 130) : (frac > 0.33f ? Color.rgb(240, 190, 70) : Color.rgb(240, 90, 80));
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(34, 255, 255, 255));
            canvas.drawRoundRect(x, y, x + width, y + dp(8), dp(3), dp(3), paint);
            paint.setColor(color);
            canvas.drawRoundRect(x, y, x + Math.max(dp(2), width * frac), y + dp(8), dp(3), dp(3), paint);
            paint.setTextSize(dp(8));
            paint.setColor(Color.rgb(176, 196, 210));
            canvas.drawText(rssi + "", x, y + dp(21), paint);
        }

        private void drawFit(Canvas canvas, String value, float x, float y, float maxWidth) {
            String text = fallback(value, "");
            if (paint.measureText(text) <= maxWidth) {
                canvas.drawText(text, x, y, paint);
                return;
            }
            String suffix = ".";
            while (text.length() > 1 && paint.measureText(text + suffix) > maxWidth) {
                text = text.substring(0, text.length() - 1);
            }
            canvas.drawText(text + suffix, x, y, paint);
        }
    }

    private static int securityColor(String security) {
        if ("OPEN".equals(security)) {
            return Color.rgb(255, 92, 86);
        }
        if ("WPA3".equals(security) || "WPA3-E".equals(security) || "OWE".equals(security)) {
            return Color.rgb(82, 204, 255);
        }
        if ("WPA2/3".equals(security)) {
            return Color.rgb(98, 225, 196);
        }
        if ("WPA2".equals(security) || "WPA2-E".equals(security)) {
            return Color.rgb(96, 220, 130);
        }
        return Color.rgb(238, 190, 80);
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, Math.max(0, max - 1)) + ".";
    }

    private static String shortMac(String mac) {
        if (mac == null || mac.length() < 8) {
            return null;
        }
        return mac.substring(mac.length() - 8);
    }

    private static class MotokoSnapshot {
        final List<MotokoAp> aps;
        final List<MotokoApCluster> apClusters;
        final List<MotokoMultiApStation> multiApStations;
        final List<MotokoStation> stations;
        final List<MotokoStation> dataLinks;
        final List<MotokoStation> randomizedDataLinks;
        final List<MotokoStation> randomizedStations;
        final List<MotokoProbe> probeRequests;
        final int[] channelCounts;
        final int deauthWindow;
        final int newApWindow;
        final int beacons;
        final int probes;
        final int data;
        final int deauths;
        final int channel;

        MotokoSnapshot(List<MotokoAp> aps, List<MotokoApCluster> apClusters,
                       List<MotokoMultiApStation> multiApStations, List<MotokoStation> stations,
                       List<MotokoStation> dataLinks, List<MotokoStation> randomizedDataLinks,
                       List<MotokoStation> randomizedStations,
                       List<MotokoProbe> probeRequests, int[] channelCounts,
                       int deauthWindow, int newApWindow, int beacons, int probes, int data, int deauths, int channel) {
            this.aps = aps;
            this.apClusters = apClusters;
            this.multiApStations = multiApStations;
            this.stations = stations;
            this.dataLinks = dataLinks;
            this.randomizedDataLinks = randomizedDataLinks;
            this.randomizedStations = randomizedStations;
            this.probeRequests = probeRequests;
            this.channelCounts = channelCounts;
            this.deauthWindow = deauthWindow;
            this.newApWindow = newApWindow;
            this.beacons = beacons;
            this.probes = probes;
            this.data = data;
            this.deauths = deauths;
            this.channel = channel;
        }

        static MotokoSnapshot empty() {
            return new MotokoSnapshot(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new int[15],
                    0, 0, 0, 0, 0, 0, 0);
        }

        static MotokoSnapshot from(Map<String, MotokoAp> apMap, Map<String, MotokoStation> stationMap,
                                   Map<String, Integer> channels, Map<String, String> ouiLookup,
                                   int deauthWindow, int newApWindow,
                                   int beacons, int probes, int data, int deauths, int channel) {
            List<MotokoAp> aps = new ArrayList<>();
            for (MotokoAp ap : apMap.values()) {
                MotokoAp copy = new MotokoAp(ap);
                stripGroupMacs(copy.clients);
                aps.add(copy);
            }
            Collections.sort(aps, (a, b) -> Integer.compare(b.avgRssi(), a.avgRssi()));
            List<MotokoStation> stations = new ArrayList<>();
            List<MotokoStation> dataLinks = new ArrayList<>();
            List<MotokoStation> randomizedDataLinks = new ArrayList<>();
            List<MotokoStation> randomizedStations = new ArrayList<>();
            Map<String, MotokoStation> stationCopies = new LinkedHashMap<>();
            for (MotokoStation station : stationMap.values()) {
                if (isGroupMac(station.mac)) {
                    continue;
                }
                MotokoStation copy = new MotokoStation(station);
                stripGroupMacs(copy.bssids);
                stationCopies.put(copy.mac.toLowerCase(Locale.US), copy);
                boolean randomized = isLocallyAdministeredMac(copy.mac);
                if (copy.bssid != null && copy.data > 0) {
                    if (randomized) {
                        randomizedDataLinks.add(new MotokoStation(copy));
                    } else {
                        dataLinks.add(new MotokoStation(copy));
                    }
                }
                if (randomized) {
                    randomizedStations.add(copy);
                } else {
                    stations.add(copy);
                }
            }
            Collections.sort(stations, (a, b) -> Integer.compare(b.avgRssi(), a.avgRssi()));
            Collections.sort(randomizedStations, (a, b) -> Integer.compare(b.avgRssi(), a.avgRssi()));
            Map<String, Integer> linkGroupData = linkGroupData(dataLinks);
            Map<String, Integer> linkGroupCounts = linkGroupCounts(dataLinks);
            Collections.sort(dataLinks, (a, b) -> {
                int groupDataCompare = Integer.compare(
                        groupMetric(linkGroupData, b.bssid),
                        groupMetric(linkGroupData, a.bssid));
                if (groupDataCompare != 0) {
                    return groupDataCompare;
                }
                int groupCountCompare = Integer.compare(
                        groupMetric(linkGroupCounts, b.bssid),
                        groupMetric(linkGroupCounts, a.bssid));
                if (groupCountCompare != 0) {
                    return groupCountCompare;
                }
                int bssidCompare = fallback(a.bssid, "").compareToIgnoreCase(fallback(b.bssid, ""));
                if (bssidCompare != 0) {
                    return bssidCompare;
                }
                int dataCompare = Integer.compare(b.data, a.data);
                return dataCompare != 0 ? dataCompare : Integer.compare(b.avgRssi(), a.avgRssi());
            });
            Collections.sort(randomizedDataLinks, (a, b) -> {
                int dataCompare = Integer.compare(b.data, a.data);
                return dataCompare != 0 ? dataCompare : Integer.compare(b.avgRssi(), a.avgRssi());
            });
            List<MotokoApCluster> apClusters = buildApClusters(aps, stationCopies, ouiLookup);
            List<MotokoMultiApStation> multiApStations = buildMultiApStations(stationCopies, ouiLookup);
            Map<String, MotokoProbe> probeMap = new LinkedHashMap<>();
            List<MotokoStation> allStations = new ArrayList<>();
            allStations.addAll(stations);
            allStations.addAll(randomizedStations);
            for (MotokoStation station : allStations) {
                for (String ssid : station.probes) {
                    MotokoProbe probe = probeMap.get(ssid);
                    if (probe == null) {
                        probe = new MotokoProbe(ssid);
                        probeMap.put(ssid, probe);
                    }
                    probe.stations.add(station.mac);
                    probe.strongestRssi = Math.max(probe.strongestRssi, station.avgRssi());
                }
            }
            List<MotokoProbe> probeRequests = new ArrayList<>(probeMap.values());
            Collections.sort(probeRequests, (a, b) -> {
                int clientCompare = Integer.compare(b.stations.size(), a.stations.size());
                return clientCompare != 0 ? clientCompare : Integer.compare(b.strongestRssi, a.strongestRssi);
            });
            int[] counts = new int[15];
            for (Map.Entry<String, Integer> entry : channels.entrySet()) {
                try {
                    int ch = Integer.parseInt(entry.getKey());
                    if (ch >= 1 && ch <= 14) {
                        counts[ch] = entry.getValue();
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return new MotokoSnapshot(aps, apClusters, multiApStations, stations, dataLinks, randomizedDataLinks,
                    randomizedStations, probeRequests, counts, deauthWindow, newApWindow, beacons, probes, data,
                    deauths, channel);
        }

        private static Map<String, Integer> linkGroupData(List<MotokoStation> links) {
            Map<String, Integer> totals = new HashMap<>();
            for (MotokoStation station : links) {
                String key = linkGroupKey(station.bssid);
                totals.put(key, totals.containsKey(key) ? totals.get(key) + station.data : station.data);
            }
            return totals;
        }

        private static Map<String, Integer> linkGroupCounts(List<MotokoStation> links) {
            Map<String, Integer> counts = new HashMap<>();
            for (MotokoStation station : links) {
                String key = linkGroupKey(station.bssid);
                counts.put(key, counts.containsKey(key) ? counts.get(key) + 1 : 1);
            }
            return counts;
        }

        private static int groupMetric(Map<String, Integer> metrics, String bssid) {
            Integer value = metrics.get(linkGroupKey(bssid));
            return value == null ? 0 : value;
        }

        private static String linkGroupKey(String bssid) {
            return bssid == null ? "" : bssid.toLowerCase(Locale.US);
        }

        private static List<MotokoApCluster> buildApClusters(List<MotokoAp> aps, Map<String, MotokoStation> stations,
                                                             Map<String, String> ouiLookup) {
            List<MotokoApCluster> clusters = new ArrayList<>();
            for (MotokoAp ap : aps) {
                Set<String> clients = new HashSet<>();
                int strongest = -95;
                int data = ap.data;
                for (String clientMac : ap.clients) {
                    if (isGroupMac(clientMac)) {
                        continue;
                    }
                    MotokoStation station = stations.get(clientMac.toLowerCase(Locale.US));
                    if (station == null) {
                        continue;
                    }
                    clients.add(station.mac);
                    strongest = Math.max(strongest, station.avgRssi());
                    data += station.data;
                }
                if (clients.size() >= 2) {
                    clusters.add(new MotokoApCluster(ap, clients.size(), data, strongest, ouiLookup));
                }
            }
            Collections.sort(clusters, (a, b) -> {
                int clientCompare = Integer.compare(b.clientCount, a.clientCount);
                if (clientCompare != 0) {
                    return clientCompare;
                }
                int dataCompare = Integer.compare(b.data, a.data);
                return dataCompare != 0 ? dataCompare : Integer.compare(b.strongestClientRssi, a.strongestClientRssi);
            });
            return clusters;
        }

        private static List<MotokoMultiApStation> buildMultiApStations(Map<String, MotokoStation> stations,
                                                                       Map<String, String> ouiLookup) {
            List<MotokoMultiApStation> multi = new ArrayList<>();
            for (MotokoStation station : stations.values()) {
                if (station.bssids.size() >= 2) {
                    multi.add(new MotokoMultiApStation(station, ouiLookup));
                }
            }
            Collections.sort(multi, (a, b) -> {
                int randomCompare = Boolean.compare(a.randomized, b.randomized);
                if (randomCompare != 0) {
                    return randomCompare;
                }
                int apCompare = Integer.compare(b.apCount, a.apCount);
                if (apCompare != 0) {
                    return apCompare;
                }
                int dataCompare = Integer.compare(b.data, a.data);
                return dataCompare != 0 ? dataCompare : Integer.compare(b.rssi, a.rssi);
            });
            return multi;
        }

        private static void stripGroupMacs(Set<String> macs) {
            Iterator<String> it = macs.iterator();
            while (it.hasNext()) {
                if (isGroupMac(it.next())) {
                    it.remove();
                }
            }
        }
    }

    private static class MotokoProbe {
        final String ssid;
        final Set<String> stations = new HashSet<>();
        int strongestRssi = -95;

        MotokoProbe(String ssid) {
            this.ssid = ssid;
        }
    }

    private static class MotokoApCluster {
        final String bssid;
        final String ssid;
        final String vendor;
        final int channel;
        final int clientCount;
        final int data;
        final int strongestClientRssi;
        final String reason;

        MotokoApCluster(MotokoAp ap, int clientCount, int data, int strongestClientRssi,
                        Map<String, String> ouiLookup) {
            this.bssid = ap.bssid;
            this.ssid = ap.ssid;
            this.vendor = vendorForRadioMac(ap.bssid, ouiLookup);
            this.channel = ap.channel;
            this.clientCount = clientCount;
            this.data = data;
            this.strongestClientRssi = strongestClientRssi;
            this.reason = clusterReason(clientCount, data, strongestClientRssi);
        }

        private static String clusterReason(int clientCount, int data, int strongestClientRssi) {
            if (clientCount >= 4 && data >= 300) {
                return "many clients / high data";
            }
            if (clientCount >= 4) {
                return "many clients";
            }
            if (data >= 300) {
                return "high data";
            }
            if (strongestClientRssi >= -65) {
                return "nearby clients";
            }
            return "multi-client AP";
        }
    }

    private static class MotokoMultiApStation {
        final String mac;
        final String vendor;
        final boolean randomized;
        final int apCount;
        final int data;
        final int rssi;
        final String apTailList;

        MotokoMultiApStation(MotokoStation station, Map<String, String> ouiLookup) {
            mac = station.mac;
            randomized = isLocallyAdministeredMac(station.mac);
            vendor = randomized ? "Randomized" : vendorForRadioMac(station.mac, ouiLookup);
            apCount = station.bssids.size();
            data = station.data;
            rssi = station.avgRssi();
            List<String> tails = new ArrayList<>();
            for (String bssid : station.bssids) {
                String tail = shortMac(bssid);
                if (tail != null) {
                    tails.add(tail);
                }
                if (tails.size() >= 4) {
                    break;
                }
            }
            apTailList = tails.isEmpty() ? "unknown APs" : joinStrings(tails);
        }
    }

    private static class MotokoAp {
        final String bssid;
        String ssid;
        String security;
        String phy;
        int channel;
        int pmf;
        boolean wps;
        int packets;
        int data;
        int deauths;
        int rssiSum;
        int rssiCount;
        long lastSeen;
        final Set<String> clients = new HashSet<>();

        MotokoAp(String bssid) {
            this.bssid = bssid;
        }

        MotokoAp(MotokoAp other) {
            bssid = other.bssid;
            ssid = other.ssid;
            security = other.security;
            phy = other.phy;
            channel = other.channel;
            pmf = other.pmf;
            wps = other.wps;
            packets = other.packets;
            data = other.data;
            deauths = other.deauths;
            rssiSum = other.rssiSum;
            rssiCount = other.rssiCount;
            lastSeen = other.lastSeen;
            clients.addAll(other.clients);
        }

        int avgRssi() {
            return rssiCount <= 0 ? -95 : Math.round(rssiSum / (float) rssiCount);
        }
    }

    private static class MotokoStation {
        final String mac;
        String bssid;
        int packets;
        int data;
        int rssiSum;
        int rssiCount;
        long lastSeen;
        final Set<String> probes = new HashSet<>();
        final Set<String> bssids = new HashSet<>();

        MotokoStation(String mac) {
            this.mac = mac;
        }

        MotokoStation(MotokoStation other) {
            mac = other.mac;
            bssid = other.bssid;
            packets = other.packets;
            data = other.data;
            rssiSum = other.rssiSum;
            rssiCount = other.rssiCount;
            lastSeen = other.lastSeen;
            probes.addAll(other.probes);
            bssids.addAll(other.bssids);
        }

        int avgRssi() {
            return rssiCount <= 0 ? -95 : Math.round(rssiSum / (float) rssiCount);
        }
    }

    private static class PcapRecord {
        final long timeMs;
        final int rssi;
        final int channel;
        final byte[] frame;

        PcapRecord(long timeMs, int rssi, int channel, byte[] frame) {
            this.timeMs = timeMs;
            this.rssi = rssi;
            this.channel = channel;
            this.frame = frame;
        }
    }

    private class SignalGraphView extends View {
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF plot = new RectF();
        private List<Integer> samples = new ArrayList<>();

        SignalGraphView(Context context) {
            super(context);
            setWillNotDraw(false);
            gridPaint.setColor(LINE);
            gridPaint.setStrokeWidth(dp(1));
            linePaint.setColor(ACCENT);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(dp(3));
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            fillPaint.setColor(Color.argb(24, Color.red(ACCENT), Color.green(ACCENT), Color.blue(ACCENT)));
            fillPaint.setStyle(Paint.Style.FILL);
            dotPaint.setColor(ACCENT_DARK);
            dotPaint.setStyle(Paint.Style.FILL);
            textPaint.setColor(MUTED);
            textPaint.setTextSize(dp(11));
        }

        void setSamples(List<Integer> values) {
            samples = new ArrayList<>(values);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            plot.set(dp(8), dp(18), width - dp(8), height - dp(24));
            canvas.drawLine(plot.left, yFor(-40), plot.right, yFor(-40), gridPaint);
            canvas.drawLine(plot.left, yFor(-60), plot.right, yFor(-60), gridPaint);
            canvas.drawLine(plot.left, yFor(-80), plot.right, yFor(-80), gridPaint);
            canvas.drawText("-40", plot.left, yFor(-40) - dp(3), textPaint);
            canvas.drawText("-60", plot.left, yFor(-60) - dp(3), textPaint);
            canvas.drawText("-80", plot.left, yFor(-80) - dp(3), textPaint);

            if (samples.isEmpty()) {
                canvas.drawText("Lock an AP to chart live RSSI", plot.left + dp(48), plot.centerY() + dp(10), textPaint);
                return;
            }

            if (samples.size() == 1) {
                float x = plot.right;
                float y = yFor(samples.get(0));
                canvas.drawCircle(x, y, dp(5), dotPaint);
                canvas.drawText(samples.get(0) + " dBm", plot.left, plot.bottom + dp(16), textPaint);
                return;
            }

            int latest = samples.get(samples.size() - 1);
            float latestY = yFor(latest);
            canvas.drawRect(plot.left, latestY, plot.right, plot.bottom, fillPaint);

            float previousX = plot.left;
            float previousY = yFor(samples.get(0));
            for (int i = 1; i < samples.size(); i++) {
                float x = plot.left + (plot.width() * i / (samples.size() - 1));
                float y = yFor(samples.get(i));
                canvas.drawLine(previousX, previousY, x, y, linePaint);
                previousX = x;
                previousY = y;
            }
            canvas.drawCircle(previousX, previousY, dp(5), dotPaint);
            canvas.drawText("Live RSSI: " + latest + " dBm", plot.left, plot.bottom + dp(16), textPaint);
        }

        private float yFor(int rssi) {
            int clamped = Math.max(-90, Math.min(-35, rssi));
            float normalized = (clamped + 90) / 55f;
            return plot.bottom - normalized * plot.height();
        }
    }

    private static class Device {
        String id;
        final String ip;
        final String hostname;
        final String mac;
        final List<Integer> openPorts;
        final boolean alive;
        final long latencyMs;
        String customName;
        String notes;
        String vendor;
        String firstSeen;
        String lastSeen;
        String statusLabel = "Known";
        int statusColor = MUTED;
        List<String> changes = new ArrayList<>();

        Device(String ip, String hostname, String mac, List<Integer> openPorts, boolean alive, long latencyMs) {
            this.ip = ip;
            this.hostname = hostname;
            this.mac = mac;
            this.openPorts = openPorts;
            this.alive = alive;
            this.latencyMs = latencyMs;
        }

        String displayName() {
            if (customName != null && !customName.trim().isEmpty()) {
                return customName.trim();
            }
            if (hostname != null && !hostname.trim().isEmpty()) {
                return hostname.trim();
            }
            return ip;
        }
    }

    private static class ScanSummary {
        final String cidr;
        final int hostTotal;
        final int deviceTotal;
        final double seconds;

        ScanSummary(String cidr, int hostTotal, int deviceTotal, double seconds) {
            this.cidr = cidr;
            this.hostTotal = hostTotal;
            this.deviceTotal = deviceTotal;
            this.seconds = seconds;
        }
    }

    private static class CommandResult {
        final int exitCode;
        final String output;

        CommandResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }

    private static class HostPort {
        final String host;
        final int port;

        HostPort(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }

    private static class NetworkGuess {
        final String cidr;
        final String detail;

        NetworkGuess(String cidr, String detail) {
            this.cidr = cidr;
            this.detail = detail;
        }
    }
}

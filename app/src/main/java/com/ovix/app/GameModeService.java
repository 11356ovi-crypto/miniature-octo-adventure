package com.ovix.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.content.ComponentName;
import android.content.ServiceConnection;
import rikka.shizuku.Shizuku;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class GameModeService extends Service {
    private static final String CHANNEL = "ovix_game_mode";
    private static final String EVENT_CHANNEL = "ovix_game_events";
    private static final int NOTIFICATION_ID = 7301;
    private static final int EVENT_NOTIFICATION_ID = 7302;
    private volatile boolean running = false;
    private volatile boolean refreshDndRequested = false;
    private ToneGenerator transitionTone;
    private Thread worker;
    private String lastState = "";
    private boolean gameWasSeen = false;
    private long pendingExitSince = 0L;
    private static final long EXIT_GRACE_MS = 2200L;
    private RootPerformanceController rootPerformance;
    private IOviXShizukuService shizukuService;
    private boolean shizukuBinding = false;
    private final ServiceConnection shizukuConnection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            shizukuService = IOviXShizukuService.Stub.asInterface(binder);
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            shizukuService = null;
            shizukuBinding = false;
        }
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private android.view.WindowManager overlayWindow;
    private android.view.View gameOverlay;
    private final Runnable removeOverlay = () -> {
        if (overlayWindow != null && gameOverlay != null) {
            try { overlayWindow.removeView(gameOverlay); } catch (Exception ignored) {}
            gameOverlay = null;
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        createEventChannel();
        rootPerformance = new RootPerformanceController(this);
        // Recover any saved CPU governor values left behind by an interrupted session.
        rootPerformance.restoreOriginal();
        connectShizukuIfAllowed();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "com.ovix.app.REFRESH_DND".equals(intent.getAction())) {
            refreshDndRequested = true;
        }
        boolean showPanelNow = intent != null
                && "com.ovix.app.SHOW_PANEL".equals(intent.getAction());
        connectShizukuIfAllowed();
        startForeground(NOTIFICATION_ID, makeNotification("সব গেম খুঁজছে • Universal Game Mode প্রস্তুত"));
        if (showPanelNow) showFloatingGameAlert("GAME MODE ON • OVI X QUICK PANEL");
        if (!running) {
            running = true;
            worker = new Thread(this::monitorGames, "OVIX-UniversalGameMonitor");
            worker.start();
        }
        return START_STICKY;
    }

    private void monitorGames() {
        while (running) {
            if (refreshDndRequested) {
                refreshDndRequested = false;
                if (gameWasSeen) {
                    if (getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                            .getBoolean("dnd_during_game", false)) applyGameDnd();
                    else restoreGameDnd();
                }
            }
            String foreground = readForegroundPackage();
            boolean inGame = isInstalledGame(foreground);
            // Recover a saved DND state after a service restart if no game is foreground.
            if (!inGame && !gameWasSeen && !isTransientSystemWindow(foreground)
                    && getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                        .getBoolean("game_dnd_applied", false)) {
                restoreGameDnd();
            }
            long now = System.currentTimeMillis();
            if (inGame) {
                pendingExitSince = 0L;
                // Keep the device on its existing safe CPU/GPU policy; do not force maximum clocks.
                if (!gameWasSeen) {
                    gameWasSeen = true;
                    applyGameDnd();
                    playGameModeSound(true);
                }
                getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                    .putBoolean("game_mode_enabled", true).apply();
                publishState("GAME MODE ON • " + friendlyName(foreground));
            } else if (gameWasSeen) {
                // Notification shade/System UI and brief focus gaps are not a real game exit.
                if (isTransientSystemWindow(foreground)) {
                    pendingExitSince = 0L;
                } else {
                    if (pendingExitSince == 0L) pendingExitSince = now;
                    if (now - pendingExitSince >= EXIT_GRACE_MS) {
                        if (rootPerformance != null) rootPerformance.restoreOriginal();
                        restoreGameDnd();
                        gameWasSeen = false;
                        playGameModeSound(false);
                        pendingExitSince = 0L;
                        getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                            .putBoolean("game_mode_enabled", false).apply();
                        showOffNotice();
                    }
                }
            } else {
                publishState("সব ইনস্টল করা গেমের জন্য প্রস্তুত");
            }
            try { Thread.sleep(700L); }
            catch (InterruptedException stop) { Thread.currentThread().interrupt(); break; }
        }
    }

    private boolean isTransientSystemWindow(String packageName) {
        if (packageName == null || packageName.isEmpty()) return false;
        String p = packageName.toLowerCase(java.util.Locale.ROOT);
        return p.equals("com.android.systemui")
                || p.equals("com.android.permissioncontroller")
                || p.equals("com.google.android.permissioncontroller")
                || p.equals("com.android.systemui.plugin.globalactions");
    }

    // Android's installed-app category is checked dynamically, so newly installed games
    // are eligible without maintaining a hard-coded package-name list.
    private boolean isInstalledGame(String packageName) {
        if (packageName == null || packageName.isEmpty() || getPackageName().equals(packageName)
                || Build.VERSION.SDK_INT < 26) return false;
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            return info.category == ApplicationInfo.CATEGORY_GAME || isKnownGamePackage(packageName);
        } catch (PackageManager.NameNotFoundException | SecurityException ignored) {
            return false;
        }
    }

    private boolean isKnownGamePackage(String packageName) {
        // Fallback for games that some Android builds incorrectly label as ordinary apps.
        String[] knownGames = {
            "com.dts.freefireth", "com.dts.freefiremax", "com.tencent.ig",
            "com.pubg.imobile", "com.pubg.krmobile", "com.vng.pubgmobile",
            "com.roblox.client", "com.mobile.legends", "com.dts.freefiremax",
            "com.activision.callofduty.shooter", "com.garena.game.codm",
            "com.supercell.clashofclans", "com.supercell.clashroyale",
            "com.supercell.brawlstars", "com.kiloo.subwaysurf",
            "com.miHoYo.GenshinImpact", "com.HoYoverse.hkrpgoversea",
            "com.miHoYo崩坏3", "com.ea.gp.fifamobile", "com.ea.gp.apexlegendsmobilefps",
            "com.tencent.iglite", "com.mojang.minecraftpe"
        };
        for (String known : knownGames) if (known.equals(packageName)) return true;
        return false;
    }

    private String friendlyName(String packageName) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            return getPackageManager().getApplicationLabel(info).toString().toUpperCase();
        } catch (Exception ignored) {
            return "GAME ACTIVE";
        }
    }

    private void applyGameDnd() {
        if (Build.VERSION.SDK_INT < 23) return;
        android.content.SharedPreferences prefs = getSharedPreferences("ovix_local_data", MODE_PRIVATE);
        if (!prefs.getBoolean("dnd_during_game", false)) return;
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null || !manager.isNotificationPolicyAccessGranted()) return;
        try {
            if (!prefs.getBoolean("game_dnd_applied", false)) {
                prefs.edit().putInt("game_dnd_previous_filter",
                        manager.getCurrentInterruptionFilter()).apply();
            }
            manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
            prefs.edit().putBoolean("game_dnd_applied", true).apply();
        } catch (SecurityException error) {
            android.util.Log.w("OVIX_DND", "DND permission unavailable", error);
        }
    }

    private void restoreGameDnd() {
        if (Build.VERSION.SDK_INT < 23) return;
        android.content.SharedPreferences prefs = getSharedPreferences("ovix_local_data", MODE_PRIVATE);
        if (!prefs.getBoolean("game_dnd_applied", false)) return;
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null || !manager.isNotificationPolicyAccessGranted()) return;
        int previous = prefs.getInt("game_dnd_previous_filter",
                NotificationManager.INTERRUPTION_FILTER_ALL);
        try {
            manager.setInterruptionFilter(previous);
            prefs.edit().putBoolean("game_dnd_applied", false).apply();
        } catch (SecurityException error) {
            android.util.Log.w("OVIX_DND", "Could not restore previous DND filter", error);
        }
    }

    private void playGameModeSound(boolean enabled) {
        if (!getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getBoolean("ui_sounds_enabled", true)) return;
        handler.post(() -> {
            try {
                if (transitionTone == null) {
                    transitionTone = new ToneGenerator(AudioManager.STREAM_MUSIC, 42);
                }
                transitionTone.startTone(enabled ? ToneGenerator.TONE_PROP_ACK
                        : ToneGenerator.TONE_PROP_NACK, 145);
            } catch (Exception ignored) {}
        });
    }

    private void publishState(String message) {
        if (message.equals(lastState)) return;
        lastState = message;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, makeNotification(message));
            if (message.startsWith("GAME MODE ON") || message.startsWith("GAME MODE OFF")) {
                manager.notify(EVENT_NOTIFICATION_ID, makeEventNotification(message));
                showFloatingGameAlert(message);
            }
        }
    }

    private String readForegroundPackage() {
        java.lang.Process process = null;
        try {
            process = new ProcessBuilder("su", "-c",
                "(dumpsys window | grep -m1 -E 'mCurrentFocus|mFocusedApp'; dumpsys activity activities | grep -m1 mResumedActivity)").redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            String fallback = "";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(?:u[0-9]+\\s+)?([A-Za-z0-9._]+)/");
            while ((line = reader.readLine()) != null) {
                java.util.regex.Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    String found = matcher.group(1);
                    if (found.equals("com.android.systemui")
                            || found.equals("com.android.permissioncontroller")
                            || found.equals("com.google.android.permissioncontroller")) return found;
                    if (line.contains("mCurrentFocus") || line.contains("mFocusedApp")) {
                        fallback = found;
                        if (!found.equals("null")) break;
                    } else if (fallback.isEmpty()) {
                        fallback = found;
                    }
                }
            }
            process.waitFor();
            if (!fallback.isEmpty()) return fallback;
            return readForegroundPackageWithShizuku();
        } catch (Exception error) {
            return readForegroundPackageWithShizuku();
        } finally {
            if (process != null) process.destroy();
        }
    }


    private void connectShizukuIfAllowed() {
        try {
            if (!Shizuku.pingBinder() || Shizuku.isPreV11()
                    || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
                    || shizukuBinding || shizukuService != null) return;
            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                    new ComponentName(getPackageName(), ShizukuGameService.class.getName()))
                    .daemon(false).tag("ovix-game-monitor").version(1);
            shizukuBinding = true;
            Shizuku.bindUserService(args, shizukuConnection);
        } catch (Throwable ignored) {
            shizukuBinding = false;
        }
    }

    private String readForegroundPackageWithShizuku() {
        try {
            if (shizukuService == null) return "";
            String result = shizukuService.getForegroundPackage();
            return result == null ? "" : result.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void showOffNotice() {
        String off = "GAME MODE OFF • গেম থেকে বের হয়েছো";
        publishState(off);
        handler.postDelayed(() -> {
            if (running) publishState("পরের গেমের জন্য প্রস্তুত");
        }, 2400L);
    }


    // User-approved, draggable floating Game Panel. It stays available while a game is active.
    private void showFloatingGameAlert(String message) {
        handler.post(() -> {
            if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) return;
            try {
                if (overlayWindow == null) overlayWindow =
                        (android.view.WindowManager) getSystemService(WINDOW_SERVICE);
                if (overlayWindow == null) return;
                handler.removeCallbacks(removeOverlay);
                removeOverlay.run();

                boolean active = message.startsWith("GAME MODE ON");
                android.widget.LinearLayout root = new android.widget.LinearLayout(this);
                root.setOrientation(android.widget.LinearLayout.VERTICAL);
                root.setPadding(dp(10), dp(9), dp(10), dp(9));
                root.setBackground(overlayBackground(0xF21A2030, 0xFFB78AE8, 22));
                root.setElevation(dp(16));

                android.widget.LinearLayout header = new android.widget.LinearLayout(this);
                header.setGravity(android.view.Gravity.CENTER_VERTICAL);
                android.widget.TextView brand = new android.widget.TextView(this);
                brand.setText("OVI X  •  " + (active ? "GAME MODE ON" : "GAME MODE OFF"));
                brand.setTextColor(0xFFFFFFFF);
                brand.setTextSize(12);
                brand.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
                header.addView(brand, new android.widget.LinearLayout.LayoutParams(0, dp(38), 1));
                android.widget.TextView close = overlayText("×", 22, 0xFFFFFFFF);
                close.setGravity(android.view.Gravity.CENTER);
                header.addView(close, new android.widget.LinearLayout.LayoutParams(dp(38), dp(38)));
                root.addView(header);

                android.widget.TextView hint = overlayText(
                        active ? "গেম চলাকালে দ্রুত ফোন সেটিংস" : "পরের গেমের জন্য প্রস্তুত", 10, 0xFFD9D3E5);
                root.addView(hint);

                android.widget.LinearLayout actions = new android.widget.LinearLayout(this);
                actions.setOrientation(android.widget.LinearLayout.VERTICAL);
                actions.setPadding(0, dp(8), 0, 0);
                addOverlayAction(actions, "Display & Refresh Rate",
                        android.provider.Settings.ACTION_DISPLAY_SETTINGS);
                addOverlayAction(actions, "Sound & Volume",
                        android.provider.Settings.ACTION_SOUND_SETTINGS);
                addOverlayAction(actions, "Battery & Power",
                        android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS);
                addOverlayAction(actions, "Do Not Disturb Settings",
                        android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                addOverlaySwitch(actions, "গেমে DND", "dnd_during_game", false);
                addOverlaySwitch(actions, "Game Mode Sound", "ui_sounds_enabled", true);
                addOverlayFpsControl(actions);
                addOverlaySensitivityControl(actions);
                root.addView(actions);
                actions.setVisibility(android.view.View.GONE);
                brand.setOnClickListener(v -> {
                    boolean expanded = actions.getVisibility() == android.view.View.VISIBLE;
                    actions.setVisibility(expanded ? android.view.View.GONE : android.view.View.VISIBLE);
                    hint.setText(expanded ? "ট্যাপ করে দ্রুত সেটিংস খোলো" : "গেম চলাকালে দ্রুত ফোন সেটিংস");
                });

                android.view.WindowManager.LayoutParams params =
                        new android.view.WindowManager.LayoutParams(
                        dp(236), android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                        Build.VERSION.SDK_INT >= 26
                            ? android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                            : android.view.WindowManager.LayoutParams.TYPE_PHONE,
                        android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        android.graphics.PixelFormat.TRANSLUCENT);
                params.gravity = android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL;
                params.x = dp(8);
                gameOverlay = root;
                overlayWindow.addView(root, params);

                final float[] touch = new float[2];
                final int[] origin = new int[2];
                final boolean[] moved = new boolean[1];
                brand.setOnTouchListener((view, event) -> {
                    switch (event.getAction()) {
                        case android.view.MotionEvent.ACTION_DOWN:
                            touch[0] = event.getRawX();
                            touch[1] = event.getRawY();
                            origin[0] = params.x;
                            origin[1] = params.y;
                            moved[0] = false;
                            return true;
                        case android.view.MotionEvent.ACTION_MOVE:
                            float dx = event.getRawX() - touch[0];
                            float dy = event.getRawY() - touch[1];
                            if (Math.abs(dx) > dp(5) || Math.abs(dy) > dp(5)) moved[0] = true;
                            if (moved[0]) {
                                params.x = Math.max(0, origin[0] - (int) dx);
                                params.y = origin[1] + (int) dy;
                                try { overlayWindow.updateViewLayout(root, params); }
                                catch (Exception ignored) {}
                            }
                            return true;
                        case android.view.MotionEvent.ACTION_UP:
                            if (!moved[0]) brand.performClick();
                            return true;
                    }
                    return true;
                });
                close.setOnClickListener(v -> {
                    try { overlayWindow.removeView(root); } catch (Exception ignored) {}
                    if (gameOverlay == root) gameOverlay = null;
                });
                root.setAlpha(0f);
                root.setTranslationX(dp(18));
                root.animate().alpha(1f).translationX(0f).setDuration(220).start();
                if (!active) handler.postDelayed(removeOverlay, 4200L);
            } catch (Exception error) {
                removeOverlay.run();
                android.util.Log.w("OVIX_OVERLAY", "Floating panel unavailable", error);
            }
        });
    }

    private android.graphics.drawable.GradientDrawable overlayBackground(int color, int stroke, int radius) {
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        bg.setStroke(dp(1), stroke);
        return bg;
    }

    private android.widget.TextView overlayText(String value, float size, int color) {
        android.widget.TextView view = new android.widget.TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(android.view.Gravity.CENTER_VERTICAL);
        return view;
    }

    private void addOverlayAction(android.widget.LinearLayout parent, String label, String action) {
        android.widget.TextView item = overlayText(label + "  ›", 12, 0xFFFFFFFF);
        item.setPadding(dp(10), 0, dp(8), 0);
        item.setBackground(overlayBackground(0xFF30394D, 0x55FFFFFF, 13));
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, dp(40));
        lp.topMargin = dp(5);
        parent.addView(item, lp);
        item.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(action);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } catch (Exception error) {
                android.util.Log.w("OVIX_OVERLAY", "Could not open " + action, error);
            }
        });
    }

    private void addOverlaySwitch(android.widget.LinearLayout parent, String label,
            String key, boolean defaultValue) {
        android.widget.Switch toggle = new android.widget.Switch(this);
        toggle.setText(label);
        toggle.setTextColor(0xFFFFFFFF);
        toggle.setTextSize(12);
        toggle.setPadding(dp(8), 0, dp(8), 0);
        toggle.setChecked(getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getBoolean(key, defaultValue));
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, dp(44));
        lp.topMargin = dp(5);
        parent.addView(toggle, lp);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                    .putBoolean(key, checked).apply();
            if ("dnd_during_game".equals(key) && gameWasSeen) {
                if (checked) applyGameDnd(); else restoreGameDnd();
            }
        });
    }

    private void addOverlayFpsControl(android.widget.LinearLayout parent) {
        final int[] values = {120, 144, 185, 285};
        android.widget.LinearLayout group = new android.widget.LinearLayout(this);
        group.setOrientation(android.widget.LinearLayout.VERTICAL);
        group.setPadding(dp(8), dp(5), dp(8), dp(3));
        android.widget.TextView label = overlayText("FPS: "
                + getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                    .getInt("game_fps_target", 120), 12, 0xFFFFFFFF);
        group.addView(label);
        android.widget.SeekBar seek = new android.widget.SeekBar(this);
        seek.setMax(3);
        int saved = getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getInt("game_fps_target", 120);
        int index = 0;
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(values[i] - saved) < Math.abs(values[index] - saved)) index = i;
        }
        seek.setProgress(index);
        group.addView(seek, new android.widget.LinearLayout.LayoutParams(-1, dp(38)));
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                int selected = values[Math.max(0, Math.min(3, progress))];
                label.setText("FPS: " + selected);
                if (fromUser) getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                        .edit().putInt("game_fps_target", selected).apply();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {}
        });
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(4);
        parent.addView(group, lp);
    }

    private void addOverlaySensitivityControl(android.widget.LinearLayout parent) {
        android.widget.LinearLayout group = new android.widget.LinearLayout(this);
        group.setOrientation(android.widget.LinearLayout.VERTICAL);
        group.setPadding(dp(8), dp(5), dp(8), dp(3));
        int saved = getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getInt("game_sensitivity", 90);
        android.widget.TextView label = overlayText("Aim Sensitivity: " + saved, 12, 0xFFFFFFFF);
        group.addView(label);
        android.widget.SeekBar seek = new android.widget.SeekBar(this);
        seek.setMax(100);
        seek.setProgress(Math.max(0, Math.min(100, saved)));
        group.addView(seek, new android.widget.LinearLayout.LayoutParams(-1, dp(38)));
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                label.setText("Aim Sensitivity: " + progress);
                if (fromUser) getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                        .edit().putInt("game_sensitivity", progress).apply();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {}
        });
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(4);
        parent.addView(group, lp);
    }

    private android.graphics.Bitmap loadAnimeAvatar() {
        try (java.io.InputStream in = getAssets().open("ovix_game_anime_sheet.b64")) {
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) bytes.write(buffer, 0, count);
            byte[] decoded = android.util.Base64.decode(bytes.toByteArray(), android.util.Base64.DEFAULT);
            android.graphics.Bitmap sheet = android.graphics.BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
            if (sheet == null) return null;
            int cellW = sheet.getWidth() / 4;
            int cellH = sheet.getHeight() / 2;
            return android.graphics.Bitmap.createBitmap(sheet, 0, 0, cellW, cellH);
        } catch (Exception ignored) { return null; }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Notification makeEventNotification(String message) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, EVENT_CHANNEL) : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(message.startsWith("GAME MODE ON")
                ? "OVI X • GAME MODE চালু" : "OVI X • GAME MODE বন্ধ")
            .setContentText(message)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setPriority(Notification.PRIORITY_HIGH)
            .setCategory(Notification.CATEGORY_STATUS)
            .setDefaults(Notification.DEFAULT_ALL);
        if (Build.VERSION.SDK_INT >= 26) builder.setTimeoutAfter(5000L);
        return builder.build();
    }

    private void createEventChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(EVENT_CHANNEL,
                "OVI X Game Mode Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Brief alerts when a game starts or closes");
            channel.enableVibration(true);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private Notification makeNotification(String message) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        return builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("OVI X GAME MODE")
            .setContentText(message)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                "OVI X Game Mode", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Automatic detection of installed Android games");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    @Override public void onDestroy() {
        running = false;
        if (worker != null) worker.interrupt();
        restoreGameDnd();
        if (rootPerformance != null) rootPerformance.restoreOriginal();
        try {
            if (shizukuBinding || shizukuService != null) {
                Shizuku.unbindUserService(new Shizuku.UserServiceArgs(
                        new ComponentName(getPackageName(), ShizukuGameService.class.getName()))
                        .daemon(false).tag("ovix-game-monitor").version(1), shizukuConnection, true);
            }
        } catch (Throwable ignored) {}
        handler.removeCallbacks(removeOverlay);
        handler.post(removeOverlay);
        if (transitionTone != null) {
            try { transitionTone.release(); } catch (Exception ignored) {}
            transitionTone = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}

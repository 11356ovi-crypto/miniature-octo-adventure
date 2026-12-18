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
    private long lastSmartAutoCheck = 0L;
    private Boolean smartRootAvailable = null;
    private Boolean rootShellAvailable = null;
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
    private android.view.View gameTransitionOverlay;
    private String lastGameName = "GAME ACTIVE";
    private final Runnable removeTransitionOverlay = () -> {
        if (overlayWindow != null && gameTransitionOverlay != null) {
            try { overlayWindow.removeView(gameTransitionOverlay); } catch (Exception ignored) {}
            gameTransitionOverlay = null;
        }
    };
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
        boolean hidePanelNow = intent != null
                && "com.ovix.app.HIDE_PANEL".equals(intent.getAction());
        connectShizukuIfAllowed();
        startForeground(NOTIFICATION_ID, makeNotification("সব গেম খুঁজছে • Universal Game Mode প্রস্তুত"));
        boolean panelWasManuallyEnabled = getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getBoolean("floating_panel_enabled", false);
        if (panelWasManuallyEnabled && (showPanelNow || intent == null)) {
            showFloatingGameAlert("FLOATING PANEL READY • OVI X QUICK PANEL");
        }
        if (hidePanelNow) {
            handler.removeCallbacks(removeOverlay);
            removeOverlay.run();
        }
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
                android.content.SharedPreferences autoPrefs =
                        getSharedPreferences("ovix_local_data", MODE_PRIVATE);
                if (!gameWasSeen) {
                    gameWasSeen = true;
                    lastGameName = friendlyName(foreground);
                    smartRootAvailable = null;
                    applyGameDnd();
                    // Smart Auto is applied below and refreshed periodically while the game runs.
                    // Existing manual Game Mode setting remains available when Smart Auto is off.
                    if (!autoPrefs.getBoolean("smart_auto_optimizer_enabled", false)
                            && autoPrefs.getBoolean("ovix_manual_game_mode", false)
                            && rootPerformance != null) {
                        rootPerformance.applyProfiles(
                                autoPrefs.getString("game_cpu_profile", "Balanced"),
                                autoPrefs.getString("game_gpu_profile", "Balanced"));
                    }
                    playGameModeSound(true);
                    showGameTransitionAlert(true, lastGameName);
                }
                if (autoPrefs.getBoolean("smart_auto_optimizer_enabled", false)
                        && now - lastSmartAutoCheck >= 15000L) {
                    lastSmartAutoCheck = now;
                    applySmartAutoProfile();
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
                        showGameTransitionAlert(false, lastGameName);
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

    private void applySmartAutoProfile() {
        android.content.SharedPreferences prefs =
                getSharedPreferences("ovix_local_data", MODE_PRIVATE);
        if (rootPerformance == null) return;
        DeviceCapabilityScanner.Report device = DeviceCapabilityScanner.scan(this);
        if (smartRootAvailable == null) smartRootAvailable = rootPerformance.hasRootAccess();
        if (smartRootAvailable) {
            int changed = rootPerformance.applySmartAdaptiveProfile(
                    device.lowMemory, device.thermalStatus, device.batteryTempTenths);
            prefs.edit().putString("smart_auto_last_result",
                    changed > 0 ? "Adaptive profile applied (" + changed + " nodes)"
                            : "No compatible governor change; original policy preserved")
                    .apply();
        } else {
            prefs.edit().putString("smart_auto_last_result",
                    "Device scan active; CPU/GPU governor control requires Root + kernel support")
                    .apply();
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
                // Heads-up system notification is the only automatic on-screen game alert.
                // The draggable anime bubble is controlled separately by the user's toggle.
                manager.notify(EVENT_NOTIFICATION_ID, makeEventNotification(message));
            }
        }
    }

    private String readForegroundPackage() {
        // Probe Root once per service lifetime. On non-root phones, repeatedly launching
        // "su" every monitor cycle can waste resources or trigger repeated permission prompts.
        if (rootShellAvailable == null) {
            rootShellAvailable = rootPerformance != null && rootPerformance.hasRootAccess();
        }
        if (!rootShellAvailable) return readForegroundPackageWithShizuku();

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
            rootShellAvailable = false;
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

    // Brief anime-style on-screen banner for automatic Game Mode transitions.
    // This is separate from the user's optional, persistent floating quick panel.
    private void showGameTransitionAlert(boolean enabled, String gameName) {
        handler.post(() -> {
            if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) {
                // The high-priority system notification remains the fallback when overlay access is off.
                return;
            }
            try {
                if (overlayWindow == null) {
                    overlayWindow = (android.view.WindowManager) getSystemService(WINDOW_SERVICE);
                }
                if (overlayWindow == null) return;
                handler.removeCallbacks(removeTransitionOverlay);
                removeTransitionOverlay.run();

                float density = getResources().getDisplayMetrics().density;
                android.widget.LinearLayout card = new android.widget.LinearLayout(this);
                card.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                card.setGravity(android.view.Gravity.CENTER_VERTICAL);
                card.setPadding(dp(14), dp(11), dp(16), dp(11));
                card.setBackground(overlayBackground(0xF51B2030, enabled ? 0xFF9B7BE8 : 0xFF78CFA8, 22));
                card.setElevation(dp(20));

                android.widget.ImageView avatar = new android.widget.ImageView(this);
                android.graphics.Bitmap anime = loadAnimeAvatar();
                if (anime != null) avatar.setImageBitmap(anime);
                else avatar.setImageResource(android.R.drawable.ic_media_play);
                android.graphics.drawable.GradientDrawable avatarBg =
                        new android.graphics.drawable.GradientDrawable();
                avatarBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                avatarBg.setColor(0xFF8064B8);
                avatar.setBackground(avatarBg);
                avatar.setClipToOutline(true);
                avatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                card.addView(avatar, new android.widget.LinearLayout.LayoutParams(dp(46), dp(46)));

                android.widget.LinearLayout labels = new android.widget.LinearLayout(this);
                labels.setOrientation(android.widget.LinearLayout.VERTICAL);
                labels.setPadding(dp(11), 0, 0, 0);
                android.widget.TextView brand = overlayText("OVI X  •  GAME MODE", 11, 0xFFD9C9F5);
                brand.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
                labels.addView(brand);
                android.widget.TextView state = overlayText(enabled ? "GAME MODE ACTIVATED" : "GAME MODE DEACTIVATED",
                        13, 0xFFFFFFFF);
                state.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
                labels.addView(state);
                android.widget.TextView detail = overlayText(
                        (enabled ? "Now playing  •  " : "Session ended  •  ")
                                + (gameName == null || gameName.isEmpty() ? "YOUR GAME" : gameName),
                        10, 0xFFE2E0EA);
                labels.addView(detail);
                card.addView(labels, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));

                android.view.WindowManager.LayoutParams params = new android.view.WindowManager.LayoutParams(
                        Math.min(getResources().getDisplayMetrics().widthPixels - dp(24), dp(340)),
                        android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                        Build.VERSION.SDK_INT >= 26
                                ? android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                                : android.view.WindowManager.LayoutParams.TYPE_PHONE,
                        android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                | android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        android.graphics.PixelFormat.TRANSLUCENT);
                params.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL;
                params.y = dp(54);
                gameTransitionOverlay = card;
                card.setAlpha(0f);
                card.setTranslationY(-dp(18));
                overlayWindow.addView(card, params);
                card.animate().alpha(1f).translationY(0f).setDuration(220L).start();
                handler.postDelayed(() -> {
                    if (gameTransitionOverlay == card) {
                        card.animate().alpha(0f).translationY(-dp(12)).setDuration(180L)
                                .withEndAction(removeTransitionOverlay).start();
                    }
                }, 3200L);
            } catch (Exception error) {
                android.util.Log.w("OVIX_GAME_ALERT", "Could not show transition banner", error);
                removeTransitionOverlay.run();
            }
        });
    }

    private void showOffNotice() {
        String off = "GAME MODE OFF • গেম থেকে বের হয়েছো";
        publishState(off);
        handler.postDelayed(() -> {
            if (running) publishState("পরের গেমের জন্য প্রস্তুত");
        }, 2400L);
    }


    // User-approved, draggable floating Game Panel. It stays available while a game is active.
    // Compact, draggable anime bubble. Tap to expand/collapse; drag to dock at either edge.
    private void showFloatingGameAlert(String message) {
        handler.post(() -> {
            if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) return;
            try {
                if (overlayWindow == null) overlayWindow =
                        (android.view.WindowManager) getSystemService(WINDOW_SERVICE);
                if (overlayWindow == null) return;
                handler.removeCallbacks(removeOverlay);
                removeOverlay.run();

                android.widget.FrameLayout root = new android.widget.FrameLayout(this);
                root.setClipChildren(false);
                root.setClipToPadding(false);
                root.setBackgroundColor(android.graphics.Color.TRANSPARENT);

                android.widget.LinearLayout panel = new android.widget.LinearLayout(this);
                panel.setOrientation(android.widget.LinearLayout.VERTICAL);
                panel.setPadding(dp(12), dp(10), dp(12), dp(10));
                panel.setBackground(overlayBackground(0xF51A2030, 0xFFB78AE8, 24));
                panel.setElevation(dp(18));

                android.widget.LinearLayout header = new android.widget.LinearLayout(this);
                header.setGravity(android.view.Gravity.CENTER_VERTICAL);
                android.widget.ImageView avatar = new android.widget.ImageView(this);
                android.graphics.Bitmap anime = loadAnimeAvatar();
                if (anime != null) avatar.setImageBitmap(anime);
                else avatar.setImageResource(android.R.drawable.ic_menu_gallery);
                android.graphics.drawable.GradientDrawable avatarBg =
                        new android.graphics.drawable.GradientDrawable();
                avatarBg.setColor(0xFF8D6BC4);
                avatarBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                avatar.setBackground(avatarBg);
                avatar.setClipToOutline(true);
                avatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                header.addView(avatar, new android.widget.LinearLayout.LayoutParams(dp(38), dp(38)));

                android.widget.LinearLayout titleBox = new android.widget.LinearLayout(this);
                titleBox.setOrientation(android.widget.LinearLayout.VERTICAL);
                titleBox.setPadding(dp(9), 0, 0, 0);
                android.widget.TextView title = overlayText("OVI X GAME", 13, 0xFFFFFFFF);
                title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
                titleBox.addView(title);
                android.widget.TextView state = overlayText(
                        message.startsWith("GAME MODE ON") ? "● GAME ACTIVE" : "● READY", 9,
                        message.startsWith("GAME MODE ON") ? 0xFF8CE7B0 : 0xFFD9D3E5);
                titleBox.addView(state);
                header.addView(titleBox, new android.widget.LinearLayout.LayoutParams(0, -2, 1));

                android.widget.TextView minimize = overlayText("⌄", 23, 0xFFFFFFFF);
                minimize.setGravity(android.view.Gravity.CENTER);
                header.addView(minimize, new android.widget.LinearLayout.LayoutParams(dp(34), dp(38)));
                android.widget.TextView close = overlayText("×", 22, 0xFFFFFFFF);
                close.setGravity(android.view.Gravity.CENTER);
                header.addView(close, new android.widget.LinearLayout.LayoutParams(dp(30), dp(38)));
                panel.addView(header);

                android.widget.TextView stats = overlayText("Display: -- Hz  •  RAM: --%  •  Battery: --°C",
                        10, 0xFFE4DDF0);
                stats.setPadding(0, dp(8), 0, dp(4));
                panel.addView(stats);
                android.widget.TextView sessionTimer = overlayText("Gaming session: 00:00",
                        10, 0xFFBFE9D4);
                sessionTimer.setPadding(0, dp(1), 0, dp(5));
                panel.addView(sessionTimer);
                final long sessionStartedAt = android.os.SystemClock.elapsedRealtime();

                android.widget.ScrollView controlsScroll = new android.widget.ScrollView(this);
                controlsScroll.setFillViewport(false);
                controlsScroll.setVerticalScrollBarEnabled(false);
                android.widget.LinearLayout controls = new android.widget.LinearLayout(this);
                controls.setOrientation(android.widget.LinearLayout.VERTICAL);
                controls.setPadding(0, dp(3), 0, 0);
                addOverlaySwitch(controls, "Game Mode", "ovix_manual_game_mode", false);
                addOverlaySwitch(controls, "গেমে DND", "dnd_during_game", false);
                addOverlayFpsControl(controls);
                addOverlaySensitivityControl(controls);
                addOverlayHeadshotControl(controls);
                android.widget.TextView quickHeading = overlayText("QUICK CONTROLS", 10, 0xFFD7B8FF);
                addOverlayLaunchGameAction(controls);
                quickHeading.setPadding(dp(4), dp(8), 0, dp(2));
                controls.addView(quickHeading);
                addOverlayAction(controls, "Sound settings", android.provider.Settings.ACTION_SOUND_SETTINGS);
                addOverlayAction(controls, "Brightness & display", android.provider.Settings.ACTION_DISPLAY_SETTINGS);
                addOverlayAction(controls, "Battery settings", android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS);
                addOverlayAction(controls, "Wi-Fi & network", android.provider.Settings.ACTION_WIFI_SETTINGS);
                addOverlayAction(controls, "Storage settings", android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
                android.widget.TextView panelHint = overlayText("Device settings open in Android Settings.", 9, 0xFFB7BDCC);
                panelHint.setPadding(dp(6), dp(5), dp(6), dp(2));
                controls.addView(panelHint);
                controlsScroll.addView(controls);
                panel.addView(controlsScroll, new android.widget.LinearLayout.LayoutParams(-1, dp(300)));
                root.addView(panel, new android.widget.FrameLayout.LayoutParams(-1, -2));
                
                android.widget.FrameLayout.LayoutParams panelParams =
                        (android.widget.FrameLayout.LayoutParams) panel.getLayoutParams();
                panelParams.gravity = android.view.Gravity.CENTER;
                panel.setLayoutParams(panelParams);

                android.widget.FrameLayout orb = new android.widget.FrameLayout(this);
                android.graphics.drawable.GradientDrawable orbBg =
                        new android.graphics.drawable.GradientDrawable();
                orbBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                orbBg.setColor(0xF51A2030);
                orbBg.setStroke(dp(2), 0xFFB78AE8);
                orb.setBackground(orbBg);
                orb.setElevation(dp(18));
                android.widget.ImageView orbAvatar = new android.widget.ImageView(this);
                if (anime != null) orbAvatar.setImageBitmap(anime);
                else orbAvatar.setImageResource(android.R.drawable.ic_menu_gallery);
                orbAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                orbAvatar.setClipToOutline(true);
                android.graphics.drawable.GradientDrawable orbClip =
                        new android.graphics.drawable.GradientDrawable();
                orbClip.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                orbClip.setColor(0xFF8D6BC4);
                orbAvatar.setBackground(orbClip);
                android.widget.FrameLayout.LayoutParams avatarParams =
                        new android.widget.FrameLayout.LayoutParams(dp(44), dp(44),
                                android.view.Gravity.CENTER);
                orb.addView(orbAvatar, avatarParams);
                root.addView(orb, new android.widget.FrameLayout.LayoutParams(dp(58), dp(58),
                        android.view.Gravity.CENTER));
                orb.setVisibility(android.view.View.GONE);

                android.view.WindowManager.LayoutParams params =
                        new android.view.WindowManager.LayoutParams(
                        dp(258), android.view.WindowManager.LayoutParams.WRAP_CONTENT,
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

                // Start as the compact anime bubble. It remains until the user turns it off.
                final boolean[] expanded = {false};
                panel.setVisibility(android.view.View.GONE);
                orb.setVisibility(android.view.View.VISIBLE);
                params.width = dp(58);
                Runnable collapse = () -> {
                    expanded[0] = false;
                    panel.setVisibility(android.view.View.GONE);
                    orb.setVisibility(android.view.View.VISIBLE);
                    params.width = dp(58);
                    try { overlayWindow.updateViewLayout(root, params); } catch (Exception ignored) {}
                };
                Runnable expand = () -> {
                    expanded[0] = true;
                    orb.setVisibility(android.view.View.GONE);
                    panel.setVisibility(android.view.View.VISIBLE);
                    params.width = dp(258);
                    try { overlayWindow.updateViewLayout(root, params); } catch (Exception ignored) {}
                };
                minimize.setOnClickListener(v -> collapse.run());
                close.setOnClickListener(v -> {
                    getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                            .putBoolean("floating_panel_enabled", false).apply();
                    try { overlayWindow.removeView(root); } catch (Exception ignored) {}
                    if (gameOverlay == root) gameOverlay = null;
                });
                orb.setOnClickListener(v -> expand.run());

                final float[] touch = new float[2];
                final int[] origin = new int[2];
                final boolean[] moved = new boolean[1];
                android.view.View.OnTouchListener drag = (view, event) -> {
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
                            if (moved[0]) {
                                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                                int viewWidth = expanded[0] ? dp(258) : dp(58);
                                params.x = (params.x + viewWidth / 2 > screenWidth / 2)
                                        ? 0 : Math.max(0, screenWidth - viewWidth);
                                try { overlayWindow.updateViewLayout(root, params); }
                                catch (Exception ignored) {}
                            } else view.performClick();
                            return true;
                    }
                    return true;
                };
                orb.setOnTouchListener(drag);
                // Only the avatar/title area is a drag handle. Keep minimize and close clickable.
                avatar.setOnTouchListener(drag);
                titleBox.setOnTouchListener(drag);

                Runnable refreshStats = new Runnable() {
                    @Override public void run() {
                        if (gameOverlay != root) return;
                        try {
                            android.view.Display display = overlayWindow.getDefaultDisplay();
                            float hz = display == null ? 0f : display.getRefreshRate();
                            android.os.BatteryManager battery = (android.os.BatteryManager)
                                    getSystemService(BATTERY_SERVICE);
                            android.content.Intent batteryStatus = registerReceiver(null,
                                    new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
                            int tempTenths = batteryStatus == null ? -1
                                    : batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1);
                            String temp = tempTenths < 0 ? "--" : String.format(java.util.Locale.US,
                                    "%.1f", tempTenths / 10f);
                            android.app.ActivityManager.MemoryInfo memory =
                                    new android.app.ActivityManager.MemoryInfo();
                            android.app.ActivityManager am = (android.app.ActivityManager)
                                    getSystemService(ACTIVITY_SERVICE);
                            if (am != null) am.getMemoryInfo(memory);
                            long totalRam = memory.totalMem;
                            long usedRam = Math.max(0L, totalRam - memory.availMem);
                            int ramPercent = totalRam <= 0 ? -1 : (int) (usedRam * 100L / totalRam);
                            String ram = ramPercent < 0 ? "--" : ramPercent + "%";
                            stats.setText(String.format(java.util.Locale.US,
                                    "Display: %.0f Hz  •  RAM: %s  •  Battery: %s°C", hz, ram, temp));
                            long elapsed = Math.max(0L, (android.os.SystemClock.elapsedRealtime()
                                    - sessionStartedAt) / 1000L);
                            sessionTimer.setText(String.format(java.util.Locale.US,
                                    "Gaming session: %02d:%02d", elapsed / 60L, elapsed % 60L));
                        } catch (Exception ignored) {}
                        if (expanded[0]) handler.postDelayed(this, 1500L);
                    }
                };
                refreshStats.run();
                root.setAlpha(0f);
                root.setScaleX(0.92f);
                root.setScaleY(0.92f);
                root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(190).start();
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

    private void addOverlayLaunchGameAction(android.widget.LinearLayout parent) {
        android.widget.LinearLayout item = new android.widget.LinearLayout(this);
        item.setGravity(android.view.Gravity.CENTER_VERTICAL);
        item.setPadding(dp(10), dp(5), dp(10), dp(5));
        item.setBackground(overlayBackground(0xFF252B3D, 0x665F557B, 15));
        android.widget.TextView icon = overlayText("▶", 19, 0xFFD8B8FF);
        icon.setGravity(android.view.Gravity.CENTER);
        icon.setBackground(overlayBackground(0xFF403454, 0x665F557B, 12));
        item.addView(icon, new android.widget.LinearLayout.LayoutParams(dp(36), dp(36)));
        android.widget.TextView title = overlayText("Open Free Fire", 12, 0xFFFFFFFF);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        android.widget.LinearLayout.LayoutParams titleParams =
                new android.widget.LinearLayout.LayoutParams(0, -2, 1f);
        titleParams.leftMargin = dp(10);
        item.addView(title, titleParams);
        android.widget.TextView arrow = overlayText("›", 22, 0xFFD8B8FF);
        arrow.setGravity(android.view.Gravity.CENTER);
        item.addView(arrow, new android.widget.LinearLayout.LayoutParams(dp(20), dp(34)));
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(7);
        parent.addView(item, lp);
        item.setOnClickListener(v -> {
            String[] packages = {"com.dts.freefireth", "com.dts.freefiremax"};
            for (String packageName : packages) {
                try {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(launch);
                        return;
                    }
                } catch (Exception ignored) {}
            }
            android.widget.Toast.makeText(this, "Free Fire পাওয়া যায়নি",
                    android.widget.Toast.LENGTH_SHORT).show();
        });
    }

    private void addOverlayAction(android.widget.LinearLayout parent, String label, String action) {
        android.widget.LinearLayout item = new android.widget.LinearLayout(this);
        item.setGravity(android.view.Gravity.CENTER_VERTICAL);
        item.setPadding(dp(10), dp(5), dp(10), dp(5));
        item.setBackground(overlayBackground(0xFF252B3D, 0x665F557B, 15));

        String lower = label.toLowerCase(java.util.Locale.US);
        String glyph = lower.contains("sound") ? "♫" :
                lower.contains("brightness") ? "☼" : "▣";
        android.widget.TextView icon = overlayText(glyph, 19, 0xFFD8B8FF);
        icon.setGravity(android.view.Gravity.CENTER);
        icon.setBackground(overlayBackground(0xFF403454, 0x665F557B, 12));
        item.addView(icon, new android.widget.LinearLayout.LayoutParams(dp(36), dp(36)));

        android.widget.TextView title = overlayText(label, 12, 0xFFFFFFFF);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        android.widget.LinearLayout.LayoutParams titleParams =
                new android.widget.LinearLayout.LayoutParams(0, -2, 1f);
        titleParams.leftMargin = dp(10);
        item.addView(title, titleParams);
        android.widget.TextView arrow = overlayText("›", 22, 0xFFD8B8FF);
        arrow.setGravity(android.view.Gravity.CENTER);
        item.addView(arrow, new android.widget.LinearLayout.LayoutParams(dp(20), dp(34)));

        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(7);
        parent.addView(item, lp);
        item.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(action);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } catch (Exception error) {
                android.util.Log.w("OVIX_OVERLAY", "Could not open " + action, error);
                android.widget.Toast.makeText(this, "এই সেটিংসটি এই ফোনে খোলা যাচ্ছে না",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addOverlaySwitch(android.widget.LinearLayout parent, String label,
            String key, boolean defaultValue) {
        android.widget.Switch toggle = new android.widget.Switch(this);
        toggle.setText(label);
        toggle.setTextColor(0xFFFFFFFF);
        toggle.setTextSize(12);
        toggle.setPadding(dp(10), 0, dp(10), 0);
        toggle.setMinHeight(dp(46));
        toggle.setBackground(overlayBackground(0xFF252B3D, 0x665F557B, 14));
        if (Build.VERSION.SDK_INT >= 21) {
            toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFD8B8FF));
            toggle.setTrackTintList(android.content.res.ColorStateList.valueOf(0x885F557B));
        }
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
            } else if ("ovix_manual_game_mode".equals(key)) {
                // Root sysfs probing can be slow; never block the floating panel UI thread.
                new Thread(() -> {
                    if (rootPerformance == null) return;
                    if (checked && gameWasSeen) rootPerformance.enablePerformance();
                    else rootPerformance.restoreOriginal();
                }, "OVIX-ManualBoost").start();
            }
        });
    }

    private void addOverlayFpsControl(android.widget.LinearLayout parent) {
        final int[] values = {120, 144, 185, 285};
        android.widget.LinearLayout group = new android.widget.LinearLayout(this);
        group.setOrientation(android.widget.LinearLayout.VERTICAL);
        group.setPadding(dp(10), dp(8), dp(10), dp(5));
        group.setBackground(overlayBackground(0xFF252B3D, 0x665F557B, 15));
        android.widget.TextView label = overlayText("FPS preference: "
                + getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                    .getInt("game_fps_target", 120), 12, 0xFFFFFFFF);
        group.addView(label);
        android.widget.TextView note = overlayText(
                "Saved preference only - does not change the game's actual FPS", 10, 0xFFB8B8C8);
        note.setPadding(0, dp(3), 0, dp(2));
        group.addView(note);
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
                label.setText("FPS preference: " + selected);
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
        android.widget.TextView label = overlayText("Sensitivity: " + saved, 12, 0xFFFFFFFF);
        group.addView(label);
        android.widget.SeekBar seek = new android.widget.SeekBar(this);
        seek.setMax(100);
        seek.setProgress(Math.max(0, Math.min(100, saved)));
        group.addView(seek, new android.widget.LinearLayout.LayoutParams(-1, dp(38)));
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                label.setText("Sensitivity: " + progress);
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

    private void addOverlayHeadshotControl(android.widget.LinearLayout parent) {
        android.widget.LinearLayout group = new android.widget.LinearLayout(this);
        group.setOrientation(android.widget.LinearLayout.VERTICAL);
        group.setPadding(dp(8), dp(5), dp(8), dp(3));
        group.setBackground(overlayBackground(0xFF252B3D, 0x665F557B, 15));
        int saved = getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                .getInt("game_headshot", 90);
        android.widget.TextView label = overlayText("Headshot: " + saved, 12, 0xFFFFFFFF);
        group.addView(label);
        android.widget.SeekBar seek = new android.widget.SeekBar(this);
        seek.setMax(100);
        seek.setProgress(Math.max(0, Math.min(100, saved)));
        group.addView(seek, new android.widget.LinearLayout.LayoutParams(-1, dp(38)));
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                label.setText("Headshot: " + progress);
                if (fromUser) getSharedPreferences("ovix_local_data", MODE_PRIVATE)
                        .edit().putInt("game_headshot", progress).apply();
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
        handler.removeCallbacks(removeTransitionOverlay);
        handler.post(removeTransitionOverlay);
        if (transitionTone != null) {
            try { transitionTone.release(); } catch (Exception ignored) {}
            transitionTone = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}

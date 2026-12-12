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
        connectShizukuIfAllowed();
        startForeground(NOTIFICATION_ID, makeNotification("সব গেম খুঁজছে • Universal Game Mode প্রস্তুত"));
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


    // Optional user-approved floating pill. Notifications still work without overlay access.
    private void showFloatingGameAlert(String message) {
        handler.post(() -> {
            if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) return;
            try {
                if (overlayWindow == null) overlayWindow = (android.view.WindowManager) getSystemService(WINDOW_SERVICE);
                if (overlayWindow == null) return;
                handler.removeCallbacks(removeOverlay);
                removeOverlay.run();
                boolean active = message.startsWith("GAME MODE ON");
                String detail = message.replace("GAME MODE ON • ", "").replace("GAME MODE OFF • ", "");
                android.widget.LinearLayout pill = new android.widget.LinearLayout(this);
                pill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                pill.setGravity(android.view.Gravity.CENTER_VERTICAL);
                pill.setPadding(dp(14), dp(10), dp(20), dp(10));
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                    active ? new int[]{0xFF171B2C, 0xFF5B376E} : new int[]{0xFF17382F, 0xFF275A4A});
                bg.setCornerRadius(dp(28));
                bg.setStroke(dp(1), 0x66FFFFFF);
                pill.setBackground(bg);
                pill.setElevation(dp(12));
                android.widget.ImageView anime = new android.widget.ImageView(this);
                android.graphics.Bitmap avatar = loadAnimeAvatar();
                if (avatar != null) anime.setImageBitmap(avatar);
                else anime.setImageResource(android.R.drawable.ic_media_play);
                anime.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                android.graphics.drawable.GradientDrawable avatarMask = new android.graphics.drawable.GradientDrawable();
                avatarMask.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                avatarMask.setColor(0xFFFFFFFF);
                anime.setBackground(avatarMask);
                anime.setClipToOutline(true);
                android.widget.LinearLayout.LayoutParams avatarParams =
                    new android.widget.LinearLayout.LayoutParams(dp(42), dp(42));
                avatarParams.setMargins(0, 0, dp(12), 0);
                pill.addView(anime, avatarParams);
                android.widget.LinearLayout words = new android.widget.LinearLayout(this);
                words.setOrientation(android.widget.LinearLayout.VERTICAL);
                android.widget.TextView title = new android.widget.TextView(this);
                title.setText(active ? "OVI X  •  GAME MODE ON" : "OVI X  •  GAME MODE OFF");
                title.setTextColor(android.graphics.Color.WHITE);
                title.setTextSize(12f);
                title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
                android.widget.TextView subtitle = new android.widget.TextView(this);
                subtitle.setText(detail);
                subtitle.setTextColor(0xFFE5DFF0);
                subtitle.setTextSize(10f);
                words.addView(title);
                words.addView(subtitle);
                pill.addView(words);
                android.view.WindowManager.LayoutParams params = new android.view.WindowManager.LayoutParams(
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                    Build.VERSION.SDK_INT >= 26
                        ? android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : android.view.WindowManager.LayoutParams.TYPE_PHONE,
                    android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    android.graphics.PixelFormat.TRANSLUCENT);
                params.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL;
                params.y = dp(42);
                gameOverlay = pill;
                overlayWindow.addView(gameOverlay, params);
                pill.setAlpha(0f);
                pill.setTranslationY(-dp(22));
                pill.animate().alpha(1f).translationY(0f).setDuration(260).start();
                handler.postDelayed(removeOverlay, 4200L);
            } catch (Exception ignored) {
                removeOverlay.run();
            }
        });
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

package com.ovix.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class GameModeService extends Service {
    private static final String CHANNEL = "ovix_game_mode";
    private static final String EVENT_CHANNEL = "ovix_game_events";
    private static final int NOTIFICATION_ID = 7301;
    private static final int EVENT_NOTIFICATION_ID = 7302;
    private volatile boolean running = false;
    private Thread worker;
    private String lastState = "";
    private boolean gameWasSeen = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        createEventChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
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
            String foreground = readForegroundPackage();
            boolean inGame = isInstalledGame(foreground);
            if (inGame) {
                gameWasSeen = true;
                getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                    .putBoolean("game_mode_enabled", true).apply();
                publishState("GAME MODE ON • " + friendlyName(foreground));
            } else if (gameWasSeen) {
                gameWasSeen = false;
                getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                    .putBoolean("game_mode_enabled", false).apply();
                showOffNotice();
            } else {
                publishState("সব ইনস্টল করা গেমের জন্য প্রস্তুত");
            }
            try { Thread.sleep(1800L); }
            catch (InterruptedException stop) { Thread.currentThread().interrupt(); break; }
        }
    }

    // Android's installed-app category is checked dynamically, so newly installed games
    // are eligible without maintaining a hard-coded package-name list.
    private boolean isInstalledGame(String packageName) {
        if (packageName == null || packageName.isEmpty() || getPackageName().equals(packageName)
                || Build.VERSION.SDK_INT < 26) return false;
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            return info.category == ApplicationInfo.CATEGORY_GAME;
        } catch (PackageManager.NameNotFoundException | SecurityException ignored) {
            return false;
        }
    }

    private String friendlyName(String packageName) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            return getPackageManager().getApplicationLabel(info).toString().toUpperCase();
        } catch (Exception ignored) {
            return "GAME ACTIVE";
        }
    }

    private void publishState(String message) {
        if (message.equals(lastState)) return;
        lastState = message;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, makeNotification(message));
            if (message.startsWith("GAME MODE ON") || message.startsWith("GAME MODE OFF")) {
                manager.notify(EVENT_NOTIFICATION_ID, makeEventNotification(message));
            }
        }
    }

    private String readForegroundPackage() {
        java.lang.Process process = null;
        try {
            process = new ProcessBuilder("su", "-c",
                "dumpsys window | grep -m1 mCurrentFocus").redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            process.waitFor();
            if (line == null) return "";
            java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("u[0-9]+\\s+([A-Za-z0-9._]+)/").matcher(line);
            return matcher.find() ? matcher.group(1) : "";
        } catch (Exception error) {
            return "";
        } finally {
            if (process != null) process.destroy();
        }
    }

    private void showOffNotice() {
        String off = "GAME MODE OFF • গেম থেকে বের হয়েছো";
        publishState(off);
        handler.postDelayed(() -> {
            if (running) publishState("পরের গেমের জন্য প্রস্তুত");
        }, 2400L);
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
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}

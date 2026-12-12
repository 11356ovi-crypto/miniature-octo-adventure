package com.ovix.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GameModeService extends Service {
    private static final String CHANNEL = "ovix_game_mode";
    private static final int NOTIFICATION_ID = 7301;
    private volatile boolean running = false;
    private Thread worker;
    private String lastState = "";
    private boolean gameWasSeen = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final Set<String> GAMES = new HashSet<>(Arrays.asList(
        "com.dts.freefireth", "com.dts.freefiremax", "com.mobile.legends",
        "com.roblox.client", "com.maleo.bussimulatorid", "com.jarvigames.viceonline",
        "com.tencent.ig", "com.activision.callofduty.shooter",
        "com.supercell.clashofclans", "com.supercell.clashroyale",
        "com.supercell.brawlstars", "com.konami.pesam", "com.kiloo.subwaysurf"
    ));

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, makeNotification("গেম খুঁজছে • Game Mode প্রস্তুত"));
        if (!running) {
            running = true;
            worker = new Thread(this::monitorGames, "OVIX-GameMonitor");
            worker.start();
        }
        return START_NOT_STICKY;
    }

    private void monitorGames() {
        while (running) {
            String foreground = readForegroundPackage();
            boolean inGame = GAMES.contains(foreground);
            if (inGame) {
                gameWasSeen = true;
                publishState("GAME MODE ON • " + friendlyName(foreground));
            } else if (gameWasSeen) {
                running = false;
                getSharedPreferences("ovix_local_data", MODE_PRIVATE).edit()
                    .putBoolean("game_mode_enabled", false).apply();
                showOffNotice();
                break;
            } else {
                publishState("গেম চালু করো • Game Mode প্রস্তুত");
            }
            try { Thread.sleep(1800L); }
            catch (InterruptedException stop) { Thread.currentThread().interrupt(); break; }
        }
        if (!gameWasSeen && running) {
            // Keep monitoring until a supported game is opened.
        }
    }

    private String friendlyName(String pkg) {
        if ("com.dts.freefireth".equals(pkg)) return "FREE FIRE";
        if ("com.dts.freefiremax".equals(pkg)) return "FREE FIRE MAX";
        if ("com.mobile.legends".equals(pkg)) return "MOBILE LEGENDS";
        if ("com.roblox.client".equals(pkg)) return "ROBLOX";
        return "GAME ACTIVE";
    }

    private void publishState(String message) {
        if (message.equals(lastState)) return;
        lastState = message;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.notify(NOTIFICATION_ID, makeNotification(message));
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
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, makeNotification("GAME MODE OFF • গেম থেকে বের হয়েছো"));
            handler.postDelayed(() -> {
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm != null) nm.cancel(NOTIFICATION_ID);
                stopSelf();
            }, 2200L);
        } else stopSelf();
    }

    private Notification makeNotification(String message) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        return builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("OVI X GAME MODE")
            .setContentText(message)
            .setOngoing(!message.contains("OFF"))
            .setOnlyAlertOnce(true)
            .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                "OVI X Game Mode", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Automatic game detection and Game Mode status");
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

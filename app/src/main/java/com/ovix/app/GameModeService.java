package com.ovix.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.Process;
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
        startForeground(NOTIFICATION_ID, makeNotification("Game Mode চালু • গেম খুঁজছে"));
        if (!running) {
            running = true;
            worker = new Thread(this::monitorGames, "OVIX-GameMonitor");
            worker.start();
        }
        return START_STICKY;
    }

    private void monitorGames() {
        while (running) {
            String foreground = readForegroundPackage();
            boolean inGame = GAMES.contains(foreground);
            String state = inGame ? "GAME ACTIVE • " + foreground : "Game Mode চালু • গেম খুঁজছে";
            if (!state.equals(lastState)) {
                lastState = state;
                NotificationManager manager = getSystemService(NotificationManager.class);
                if (manager != null) manager.notify(NOTIFICATION_ID, makeNotification(state));
            }
            try { Thread.sleep(3000L); }
            catch (InterruptedException stop) { Thread.currentThread().interrupt(); break; }
        }
    }

    private String readForegroundPackage() {
        Process process = null;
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
            channel.setDescription("Game detection and Game Mode status");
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

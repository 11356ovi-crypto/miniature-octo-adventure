package com.ovix.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Best-effort, reversible CPU governor control.
 * Only touches governors that explicitly advertise "performance", and saves
 * the original value before changing anything. Unsupported devices are left alone.
 */
final class RootPerformanceController {
    private static final String PREFS = "ovix_root_restore";
    private static final String PREFIX = "original:";
    private final Context context;

    RootPerformanceController(Context context) {
        this.context = context.getApplicationContext();
    }

    int enablePerformance() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int changed = 0;
        for (String path : governorPaths()) {
            String availablePath = path.substring(0, path.lastIndexOf('/')) + "/scaling_available_governors";
            if (applyPerformanceGovernor(prefs, path, availablePath)) changed++;
        }
        for (String path : gpuGovernorPaths()) {
            String availablePath = path.substring(0, path.lastIndexOf('/')) + "/available_governors";
            if (applyPerformanceGovernor(prefs, path, availablePath)) changed++;
        }
        return changed;
    }

    int restoreOriginal() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Map<String, ?> saved = prefs.getAll();
        int restored = 0;
        for (Map.Entry<String, ?> entry : saved.entrySet()) {
            if (!entry.getKey().startsWith(PREFIX) || !(entry.getValue() instanceof String)) continue;
            String path = entry.getKey().substring(PREFIX.length());
            if (rootWrite(path, (String) entry.getValue())) {
                prefs.edit().remove(entry.getKey()).apply();
                restored++;
            }
        }
        return restored;
    }


    private boolean applyPerformanceGovernor(SharedPreferences prefs, String path, String availablePath) {
        String available = rootRead(availablePath);
        if (available == null || !containsWord(available, "performance")) return false;
        String current = rootRead(path);
        if (current == null || current.trim().isEmpty()) return false;
        String key = PREFIX + path;
        if (!prefs.contains(key)) prefs.edit().putString(key, current.trim()).apply();
        return !"performance".equals(current.trim()) && rootWrite(path, "performance");
    }

    // Common Android GPU devfreq nodes. Missing or unsupported nodes are ignored.
    private List<String> gpuGovernorPaths() {
        List<String> paths = new ArrayList<>();
        paths.add("/sys/class/kgsl/kgsl-3d0/devfreq/governor");
        paths.add("/sys/class/kgsl/kgsl-3d0/governor");
        for (int i = 0; i < 16; i++) {
            paths.add("/sys/class/devfreq/devfreq" + i + "/governor");
        }
        return paths;
    }

    private List<String> governorPaths() {
        List<String> paths = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            paths.add("/sys/devices/system/cpu/cpufreq/policy" + i + "/scaling_governor");
            paths.add("/sys/devices/system/cpu/cpu" + i + "/cpufreq/scaling_governor");
        }
        return paths;
    }

    private boolean containsWord(String list, String wanted) {
        for (String item : list.trim().split("\\s+")) {
            if (wanted.equals(item)) return true;
        }
        return false;
    }

    private String rootRead(String path) {
        return rootCommand("cat " + quote(path));
    }

    private boolean rootWrite(String path, String value) {
        String command = "printf '%s' " + quote(value) + " > " + quote(path);
        return rootCommand(command) != null;
    }

    private String rootCommand(String command) {
        Process process = null;
        try {
            process = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) output.append(line).append('\n');
            }
            int exit = process.waitFor();
            return exit == 0 ? output.toString().trim() : null;
        } catch (Exception ignored) {
            return null;
        } finally {
            if (process != null) process.destroy();
        }
    }

    private String quote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}

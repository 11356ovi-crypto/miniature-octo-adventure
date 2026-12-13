package com.ovix.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Safe, best-effort and reversible root controls. Never changes clock frequencies or thermal limits. */
final class RootPerformanceController {
    private static final String PREFS = "ovix_root_restore";
    private static final String PREFIX = "original:";
    private static final String DPI_PREFS = "ovix_dpi_restore";
    private final Context context;

    static final class DpiInfo {
        final int physical;
        final int current;
        DpiInfo(int physical, int current) { this.physical = physical; this.current = current; }
    }

    RootPerformanceController(Context context) {
        this.context = context.getApplicationContext();
    }

    boolean hasRootAccess() {
        String identity = rootCommand("id");
        return identity != null && identity.contains("uid=0");
    }

    /** Returns kernel-advertised CPU/GPU governor support without changing anything. */
    String getGovernorSupportSummary() {
        List<String> cpu = cpuGovernorPaths();
        List<String> gpu = gpuGovernorPaths();
        int cpuSupported = 0, gpuSupported = 0;
        for (String path : cpu) {
            String parent = path.substring(0, path.lastIndexOf('/'));
            String available = rootRead(parent + "/scaling_available_governors");
            if (available != null && !available.trim().isEmpty()) cpuSupported++;
        }
        for (String path : gpu) {
            String parent = path.substring(0, path.lastIndexOf('/'));
            String available = rootRead(parent + "/available_governors");
            if (available != null && !available.trim().isEmpty()) gpuSupported++;
        }
        return "CPU governor nodes: " + cpuSupported + " • GPU governor nodes: " + gpuSupported;
    }

    /** Adaptive policy: only use advertised governors; back off on heat or memory pressure. */
    int applySmartAdaptiveProfile(boolean lowMemory, int thermalStatus, int batteryTempTenths) {
        boolean hot = thermalStatus >= 3 || batteryTempTenths >= 400;
        boolean constrained = lowMemory || hot;
        String profile;
        if (hot) profile = "Low";
        else if (!constrained && thermalStatus == 0
                && (batteryTempTenths < 0 || batteryTempTenths < 380)) profile = "High";
        else profile = "Balanced";
        if ("Balanced".equals(profile)) return restoreOriginal();
        return applyProfiles(profile, profile);
    }

    int enablePerformance() { return applyProfiles("High", "High"); }

    /** Applies independent CPU/GPU governor profiles, only where the kernel advertises support. */
    int applyProfiles(String cpuProfile, String gpuProfile) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int changed = 0;
        for (String path : cpuGovernorPaths()) {
            String availablePath = path.substring(0, path.lastIndexOf('/')) + "/scaling_available_governors";
            if (applyProfile(prefs, path, availablePath, cpuProfile, false)) changed++;
        }
        for (String path : gpuGovernorPaths()) {
            String availablePath = path.substring(0, path.lastIndexOf('/')) + "/available_governors";
            if (applyProfile(prefs, path, availablePath, gpuProfile, true)) changed++;
        }
        return changed;
    }

    private boolean applyProfile(SharedPreferences prefs, String path, String availablePath,
            String profile, boolean gpu) {
        String available = rootRead(availablePath);
        String current = rootRead(path);
        if (available == null || current == null || current.trim().isEmpty()) return false;
        String target = null;
        String p = profile == null ? "Balanced" : profile;
        if ("High".equalsIgnoreCase(p)) {
            if (containsWord(available, "performance")) target = "performance";
        } else if ("Low".equalsIgnoreCase(p)) {
            String[] candidates = gpu
                    ? new String[]{"powersave", "simple_ondemand"}
                    : new String[]{"powersave", "conservative"};
            for (String candidate : candidates) if (containsWord(available, candidate)) { target = candidate; break; }
        } else {
            // Balanced deliberately preserves the device/kernel's current policy.
            return false;
        }
        if (target == null) return false;
        String key = PREFIX + path;
        if (!prefs.contains(key)) prefs.edit().putString(key, current.trim()).apply();
        return target.equals(current.trim()) || rootWrite(path, target);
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

    DpiInfo getDpiInfo() {
        String output = rootCommand("wm density");
        if (output == null) return null;
        Matcher physical = Pattern.compile("Physical density:\\s*(\\d+)").matcher(output);
        if (!physical.find()) return null;
        int base = Integer.parseInt(physical.group(1));
        Matcher override = Pattern.compile("Override density:\\s*(\\d+)").matcher(output);
        int current = override.find() ? Integer.parseInt(override.group(1)) : base;
        return new DpiInfo(base, current);
    }

    /** percent is bounded to 80..120 of the phone's physical density. */
    boolean applyDpiPercent(int percent) {
        if (percent < 80 || percent > 120) return false;
        DpiInfo info = getDpiInfo();
        if (info == null || info.physical <= 0) return false;
        int density = Math.max(1, Math.round(info.physical * (percent / 100f)));
        SharedPreferences prefs = context.getSharedPreferences(DPI_PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains("original_physical")) prefs.edit()
                .putInt("original_physical", info.physical).apply();
        return rootCommand("wm density " + density) != null;
    }

    boolean resetDpi() {
        boolean ok = rootCommand("wm density reset") != null;
        if (ok) context.getSharedPreferences(DPI_PREFS, Context.MODE_PRIVATE).edit().clear().apply();
        return ok;
    }

    /**
     * Discover only standard Android/Linux governor nodes exposed by this kernel.
     * Device vendors use different policy/devfreq numbering, so fixed policy0..15
     * guesses miss valid nodes on some phones.
     */
    private List<String> gpuGovernorPaths() {
        return discoverGovernorPaths(
                "for p in /sys/class/kgsl/kgsl-3d0/devfreq/governor "
                + "/sys/class/kgsl/kgsl-3d0/governor /sys/class/devfreq/*/governor; "
                + "do [ -f \"$p\" ] && echo \"$p\"; done");
    }

    private List<String> cpuGovernorPaths() {
        return discoverGovernorPaths(
                "for p in /sys/devices/system/cpu/cpufreq/policy*/scaling_governor "
                + "/sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; "
                + "do [ -f \"$p\" ] && echo \"$p\"; done");
    }

    private List<String> discoverGovernorPaths(String shellLoop) {
        List<String> paths = new ArrayList<>();
        String output = rootCommand(shellLoop);
        if (output == null || output.isEmpty()) return paths;
        for (String line : output.split("\\r?\\n")) {
            String path = line.trim();
            // Accept only the expected sysfs governor files; ignore unexpected shell output.
            boolean cpu = path.startsWith("/sys/devices/system/cpu/")
                    && path.endsWith("/scaling_governor");
            boolean gpu = (path.startsWith("/sys/class/devfreq/")
                    || path.startsWith("/sys/class/kgsl/")) && path.endsWith("/governor");
            if ((cpu || gpu) && !paths.contains(path)) paths.add(path);
        }
        return paths;
    }

    private boolean containsWord(String list, String wanted) {
        for (String item : list.trim().split("\\s+")) if (wanted.equals(item)) return true;
        return false;
    }
    private String rootRead(String path) { return rootCommand("cat " + quote(path)); }
    private boolean rootWrite(String path, String value) {
        return rootCommand("printf '%s' " + quote(value) + " > " + quote(path)) != null;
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
        } catch (Exception ignored) { return null; }
        finally { if (process != null) process.destroy(); }
    }
    private String quote(String value) { return "'" + value.replace("'", "'\\''") + "'"; }
}

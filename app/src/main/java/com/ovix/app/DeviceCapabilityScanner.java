package com.ovix.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.PowerManager;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

/** Read-only device inventory. It never changes system settings. */
final class DeviceCapabilityScanner {
    static final class Report {
        String manufacturer, model, soc, hardware, kernel, cpu, abi, gpuHint;
        int androidApi, cores, thermalStatus, batteryTempTenths;
        long totalRamMb, availableRamMb;
        boolean lowMemory, root, shizuku;
        String governorSummary;
    }

    private DeviceCapabilityScanner() {}

    static Report scan(Context context) {
        Report r = new Report();
        r.manufacturer = Build.MANUFACTURER == null ? "Unknown" : Build.MANUFACTURER;
        r.model = Build.MODEL == null ? "Unknown" : Build.MODEL;
        r.soc = Build.VERSION.SDK_INT >= 31 ? Build.SOC_MODEL : "Not exposed by Android";
        r.hardware = Build.HARDWARE == null ? "Unknown" : Build.HARDWARE;
        r.kernel = System.getProperty("os.version", "Unknown");
        r.abi = Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0
                ? Build.SUPPORTED_ABIS[0] : "Unknown";
        r.androidApi = Build.VERSION.SDK_INT;
        r.cores = Runtime.getRuntime().availableProcessors();
        r.cpu = readCpuName();
        r.gpuHint = "GPU model not exposed through standard Android APIs";
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(memory);
            r.totalRamMb = memory.totalMem / (1024L * 1024L);
            r.availableRamMb = memory.availMem / (1024L * 1024L);
            r.lowMemory = memory.lowMemory || (r.totalRamMb > 0
                    && r.availableRamMb * 100L / r.totalRamMb < 15L);
        }
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= 29 && pm != null) {
            try { r.thermalStatus = pm.getCurrentThermalStatus(); }
            catch (Throwable ignored) { r.thermalStatus = -1; }
        } else r.thermalStatus = -1;
        try {
            Intent battery = context.registerReceiver(null,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery != null) r.batteryTempTenths =
                    battery.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1);
            else r.batteryTempTenths = -1;
        } catch (Throwable ignored) { r.batteryTempTenths = -1; }
        try {
            r.shizuku = rikka.shizuku.Shizuku.pingBinder()
                    && !rikka.shizuku.Shizuku.isPreV11()
                    && rikka.shizuku.Shizuku.checkSelfPermission()
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) { r.shizuku = false; }
        return r;
    }

    private static String readCpuName() {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader("/proc/cpuinfo"));
            String line;
            while ((line = reader.readLine()) != null) {
                String lower = line.toLowerCase(Locale.ROOT);
                if (lower.startsWith("model name") || lower.startsWith("hardware")
                        || lower.startsWith("processor")) {
                    int colon = line.indexOf(':');
                    if (colon >= 0 && line.substring(colon + 1).trim().length() > 2)
                        return line.substring(colon + 1).trim();
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (reader != null) try { reader.close(); } catch (Exception ignored) {}
        }
        return "Not exposed";
    }
}

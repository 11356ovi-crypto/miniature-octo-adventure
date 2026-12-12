package com.ovix.app;

import android.os.RemoteException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Minimal read-only Shizuku user service for foreground-game detection. */
public final class ShizukuGameService extends IOviXShizukuService.Stub {
    private static final Pattern COMPONENT = Pattern.compile("(?:u[0-9]+\\s+)?([A-Za-z0-9._]+)/");

    @Override public String getForegroundPackage() throws RemoteException {
        Process process = null;
        try {
            process = new ProcessBuilder("sh", "-c",
                    "(dumpsys window | grep -m1 -E 'mCurrentFocus|mFocusedApp'; dumpsys activity activities | grep -m1 mResumedActivity)")
                    .redirectErrorStream(true).start();
            String fallback = "";
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Matcher matcher = COMPONENT.matcher(line);
                    if (matcher.find()) {
                        String found = matcher.group(1);
                        if (line.contains("mCurrentFocus") || line.contains("mFocusedApp")) return found;
                        if (fallback.isEmpty()) fallback = found;
                    }
                }
            }
            process.waitFor();
            return fallback;
        } catch (Exception ignored) {
            return "";
        } finally {
            if (process != null) process.destroy();
        }
    }

    @Override public void destroy() {
        System.exit(0);
    }
}
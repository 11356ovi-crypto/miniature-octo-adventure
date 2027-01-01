package com.ovix.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.animation.ValueAnimator;
import android.view.animation.LinearInterpolator;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.view.TextureView;
import android.content.SharedPreferences;
import android.app.DownloadManager;
import android.os.Environment;
import android.database.Cursor;
import org.json.JSONArray;
import org.json.JSONObject;
import android.net.Uri;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.view.Gravity;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.security.MessageDigest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;

public class MainActivity extends Activity {
    // Anime-video palette: deep charcoal, flowing sea-glass teal, mist and warm ivory.
    private int BG = Color.rgb(255, 255, 255);
    private int PANEL = Color.rgb(248, 249, 252);
    private int PANEL2 = Color.rgb(242, 243, 247);
    private int PURPLE = Color.rgb(48, 50, 56);
    private int PURPLE2 = Color.rgb(120, 124, 132);
    private int WHITE = Color.rgb(28, 29, 32);
    private int MUTED = Color.rgb(112, 116, 124);
    private boolean darkMode = false;
    private LiquidBackdropDrawable liquidBackdrop;

    private LinearLayout root, body, bottom;
    private FrameLayout pageContainer;
    private TextureView appAnimeTexture;
    private MediaPlayer appAnimePlayer;
    private ToneGenerator uiToneGenerator;
    private android.view.Surface appAnimeSurface;
    private static final int RC_GOOGLE_SIGN_IN = 9001;
    private static final int RC_PICK_AVATAR = 9002;
    private static final String PREFS = "ovix_local_data";
    private ImageView profileAvatarView;
    private Bitmap navProfileBitmap;
    private Bitmap gameAnimeSheet;
    private Bitmap getNavProfileBitmap() {
        if (navProfileBitmap == null) {
            byte[] data = android.util.Base64.decode("/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAA0JCgwKCA0MCwwPDg0QFCIWFBISFCkdHxgiMSszMjArLy42PE1CNjlJOi4vQ1xESVBSV1dXNEFfZl5UZU1VV1P/2wBDAQ4PDxQSFCcWFidTNy83U1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1NTU1P/wAARCABgAGADASIAAhEBAxEB/8QAGwAAAwADAQEAAAAAAAAAAAAABAUGAQIDBwD/xAA7EAACAQMCAwUGBQIEBwAAAAABAgMABBEFIRIxQQYTIlFxFDJhgaGxFSNCkcFS8DNDU+FiY3KCotHx/8QAGQEAAwEBAQAAAAAAAAAAAAAAAgMEAQAF/8QAJxEAAgIBAwMEAgMAAAAAAAAAAAECAxESITEEEyIyQWGhBVEjQoH/2gAMAwEAAhEDEQA/APO3dnbLHJrTNfVvFEZGAAo+RqzJmFBY4FG21jJKRsSTTfSdDMkJuJ2EUCHDSMOvkB1Pwp3b3MMC8FhGYf8AmHeRvn09B+9E8Q9RZ266Fm3d/oVQ6A8ag3Jjtxz/ADm4T+3P6UWmmWCpxtcuy/1RwHH7kit70JpSd7cATXku4jbcIPNvM/Cp+e8luZD3rlyenQUKtb4OfXSj6IpfY/8AYtMI/wAe4Hx7gH7NXN9ItpRmC6hc9FfMZ+u31pDJPJblWjlCONxjnW7a3NPIplbEnmRzre5I5fkbf7JP/Ai+0aeA/mRMmeWRsfQ9aUzQPGxyDVJYau4hZIzj+qJ/Ep+VEy2FvqMebdRFOf8AJJ2b/pP8H965WRls9mNjZR1Gz8ZfRGZxWeKiryzaFyCCCDyNBHY1r2Jra5VvDNUQu2BVb2Y0A3soZwRGuCxHP0HxNJdGs2nuUVV4ixAA8zXrOlaatnaRhW2Xy/Uep+f2xXelZKaoqiruPl8AN/pCy2wGeBYlwiLyX0/vekunpFZwzX9wBwwKeAN+t+lVd3HME2YFTzFQfau+Cs1giAQxnxN/U3M4Hwqd7shn5PVIn9Qv5LyZpZGJdjliaFifL55fetJZssQqcI8zW9vaSHhZ/ArbjiOMjzouBPIcn50XCg3O3hG5oeezmSFg8ZDIeJfPHWrPQdMhtrbvZAryEZVVOf8A5TZNNSQtJOgJYeW1C5DFWjze0lBlSRWHEnvL5iqKadWREjHzpR2ktE07WsxDCyDJArvpdwHhXiGSpwD8KGW6yKksMdXdr+JWuHwb5V8J/wBYDof+IfX1qMuojG52qou3dEWVHKspBUjmDQvaK3E6R6hGgVZtpVUbLIOfyPP502uepYZ6FNver7cuVwNexFh3tyZMf4a7HyJ2+2TVxcP3bLGOQ6Cp/savcWDSgeJnI/YD/wB0a1234owlOBjlW2vfA3q3/Jp9kE61d9xpkswGQgO3ma8kuriW+nd2biIzk9B6Va9u74+wR26nBkbdR+kVGaJ3L35t5mCCX3WPLNK+SGXKRnQ9Mlv7xlJx3Y4iSuR+1NZbae1lkmntjcBQMFVHlnry26U50m1WK5nWMr4lCHh5bc6ppI4Y2fvIy0UgXdRnhIGOnTGKHVkONaSImxg7yRbm2iltJuEScIbZ1/sVS3uuwxWgeB47l2UYVXG9EzWsMoaKz4lMmBJKARwr159TypZrvZ9L/VAsbNEqWq92qbbBiD/FcZjBGdp7uW8kilmtWgb4nIIrp2bIeFw3Q/xXHtFbPaaoIHBWPh7wIDsoO38fWuWhSd3I4OQjbehomvEnnyxvdu3CVz4c0Xb4utPuLM7mWPjT4Mu/2zQF2w7tsHNd9ElK3dtKR4VkGfTOD9DQxeGmdVPRNSKvsuR+HQ7jAd8/+Nfa+5ivo508IOVJ+NB9l7jGlyADLJKD+4/2rbtW3d2ELHJxKAcczsabb6j0urWLmyY7T3ccskcMRyyjDMenman0WMyRMxATiGSfLNfXkzPKQDljzxXCR8IijlisisI86byy37ByKlrJG3vM54T5+dWBeRYy0SmQj9IO59KgezgZdOynhdW4lNWGk6pG7LDORHMfPk3pSnyUR2ib3WpWsiFUupbaUjBDApn1yKwkgnKvJdcbqPA0R90UTd6fHc5ZZF3Pu4zmtI9FIVRKyW9sPejQeKT1PT71mGObgksEr2g0v8X0+XUo7niMWRxMMBwvT771L6WM8YOwP8b1W9udRjSytrCxCpbE8GE5BVxt9qQ6bb/locYYkuPSjziJHZjIR3XDbZf3jvWbPi7kcO3jA+tEvCZGGTzrppNmWvIlc4UShm9BufoKFPItJto17I3vDdd0WwJl4Pn0+tDdqtYuLhu7iiKw5xxEb5G3y60j0+4MMoOcU/1eAXduNSh/zSFnUfpk8z8G++aqlFSWT0+obtqVkeVsyRLbkLnJ5k0ZZ2BumBU8QXbhHOtGTu5QygHG++4NMu5Mbi9sJOHiOCvIA88YpbR5q+R7pEHcEIeWMCuWtrlQE2I6+VdtO1a1nKLchba4GCN/A/oenoa7XNnxxzSOwAXPPoKS00ylNNbFdoVmtnYpws0jlQeN24jyqT7X9p3tLl7SNuKUe8o5D1NEab2mu55I7awtC8UaqrylSx5c8DYfOp7tJaJcWkmoswN0LgrNleEkHYZHyFGoinP3QhNzLcXBedyxAz8B6U10vUIk4Y38Khjwk8gD0pK3vAjkRwmibOFpOIHCqvNv760ejVsDGMpvCWWW8MCcQfII55Fc7+QWFje3AOGde6jHxbmfkPvSrTtT9hQx4aVDuM7YoXtJqXthgEYIgRds9W/UT/fLFdCiUHlltdEq/OfsIVODmnui6mLd2SVRLDIvBJG3J18v9+hpHWUYocinJ4Apt7b+B3qul+zsk9sxmsJPCkvVT/S/k30PSg7S4ltZA6Y+IYZBorS9YktWIHC0bjheNxlXHkRR8thY6hGW06VbeY7+zzt4f+1/4b96xx/RtnSt+dO6+0Jbq7WdOGS3jLdGUlfpyrlNeTexRwm6kKBj+Vk7eVE3Ol3ts/DcWzxHpxDY+h5H5Utn5kEe7QNELyuT0PsFqVrbdnZJbqWOFUlYMzHn128+dLO1c8OuEvZ2ksYTZp22MnkpX161PW8LTMndlQpHFjPX086oJO+nhSFUVXQDws2ckDkp+fWg0rIabexHAldumdwaotEtY7i+062lB7qZ1D4OCeI71xl7PyrcvNdSCztX8QaceM55gINz9BWyXttbTwewNJE1uQY5JSCWIOcnoPSn17FvS1yjmUtsrYvPYtMkmOmrp9kIPaGtlw5NxxAZ4z14dvPlUFrtrHb3eo28We7gkYJk5Iw2B9KcDtXrfeGQTR96f1i3TOPXFTep3pmMpaQSTztxSuOXPOP3o8OKeRjjKqL1+6+z/9k=", android.util.Base64.DEFAULT);
            navProfileBitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
        }
        return navProfileBitmap;
    }
    private TextView profileNameView, profileIdView;
    private GoogleSignInClient googleSignInClient;
    private String currentPage = "Home";
    private boolean updateRequired = false;
    private boolean updateCheckInProgress = false;
    private android.app.AlertDialog updateDialog;
    private String activityDetailPackage = "";
    private final ArrayList<String> pageHistory = new ArrayList<>();
    private com.google.firebase.firestore.ListenerRegistration directMessagesListener;
    private com.google.firebase.firestore.ListenerRegistration communityChatListener;
    private android.os.CountDownTimer gamingSessionTimer;
    private String activeFilter = "All";
    private EditText searchBox;
    private final ArrayList<View> searchableCards = new ArrayList<>();
    private final ArrayList<String> searchableText = new ArrayList<>();
    private static final int SHIZUKU_REQUEST_CODE = 8201;
    private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener shizukuPermissionListener =
            (requestCode, grantResult) -> {
                if (requestCode == SHIZUKU_REQUEST_CODE) {
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        localPrefs().edit().putBoolean("game_mode_enabled", true).apply();
                        startGameModeMonitor();
                        showIOSMessage( "Shizuku অনুমতি যুক্ত হয়েছে • Game Mode চালু", Toast.LENGTH_SHORT).show();
                    } else {
                        localPrefs().edit().putBoolean("game_mode_enabled", false).apply();
                        showIOSMessage( "Shizuku অনুমতি ছাড়া Game Mode চালু হবে না", Toast.LENGTH_LONG).show();
                    }
                    if ("Game Mode".equals(currentPage) || "Boost".equals(currentPage)) showPage(currentPage, false);
                }
            };

    private static class Entry {
        String name, desc, icon, category, filter, action, targetUrl, imageUrl;
        android.graphics.drawable.Drawable appIcon;
        Entry(String n, String d, String i, String c, String f, String a) {
            this(n,d,i,c,f,a,"","");
        }
        Entry(String n, String d, String i, String c, String f, String a, String url) {
            this(n,d,i,c,f,a,url,"");
        }
        Entry(String n, String d, String i, String c, String f, String a, String url, String image) {
            name=n; desc=d; icon=i; category=c; filter=f; action=a;
            targetUrl=url; imageUrl=image;
        }
    }

    // Consistent iOS-inspired floating feedback used across every app action.
    private Toast showIOSMessage(CharSequence message, int duration) {
        float density = getResources().getDisplayMetrics().density;
        int horizontal = (int)(18 * density);
        int vertical = (int)(13 * density);
        LinearLayout surface = new LinearLayout(this);
        surface.setOrientation(LinearLayout.HORIZONTAL);
        surface.setGravity(Gravity.CENTER_VERTICAL);
        surface.setPadding(horizontal, vertical, horizontal, vertical);
        GradientDrawable background = new GradientDrawable();
        background.setColor(darkMode ? Color.rgb(43, 45, 52) : Color.rgb(34, 36, 42));
        background.setCornerRadius(24 * density);
        background.setStroke((int)(1 * density), darkMode ? Color.rgb(75, 78, 88) : Color.rgb(65, 67, 74));
        surface.setBackground(background);
        surface.setElevation(10 * density);

        TextView label = new TextView(this);
        label.setText(message == null ? "" : message);
        label.setTextColor(Color.WHITE);
        label.setTextSize(14);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(3);
        surface.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(duration);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, (int)(76 * density));
        toast.setView(surface);
        return toast;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try { rikka.shizuku.Shizuku.addRequestPermissionResultListener(shizukuPermissionListener); } catch (Throwable ignored) {}
        darkMode = localPrefs().getBoolean("dark_mode", true);
        applyThemePalette();
        if (localPrefs().getBoolean("game_mode_enabled", false) && hasGameModeAccess()) {
            startGameModeMonitor();
        } else {
            localPrefs().edit().putBoolean("game_mode_enabled", false).apply();
        }
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        long cachedRequiredVersion = localPrefs().getLong("required_update_version", 0L);
        updateRequired = cachedRequiredVersion > BuildConfig.VERSION_CODE;
        if (updateRequired) {
            showUpdateNotice("", "নতুন সংস্করণ ব্যবহার করতে Telegram চ্যানেল থেকে আপডেট ইনস্টল করো।", DEFAULT_CHANNEL_URL);
        } else {
            // First launch: show the animated welcome, then require a real account sign-in.
            showLaunchSplash();
        }
        getWindow().getDecorView().postDelayed(this::requestGameNotificationPermission, 900);
        getWindow().getDecorView().postDelayed(this::checkForUpdateNotice, 250);
    }

    // Game Mode requires a real Root grant or an active, granted Shizuku session.
    private boolean hasRootAccess() {
        java.lang.Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            boolean finished = process.waitFor(1800, java.util.concurrent.TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Throwable ignored) {
            if (process != null) try { process.destroyForcibly(); } catch (Throwable ignoredAgain) {}
            return false;
        }
    }

    private boolean hasShizukuAccess() {
        try {
            return rikka.shizuku.Shizuku.pingBinder()
                    && !rikka.shizuku.Shizuku.isPreV11()
                    && rikka.shizuku.Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean hasGameModeAccess() {
        return hasRootAccess() || hasShizukuAccess();
    }

    private void requestGameModeAccess() {
        if (hasRootAccess()) {
            localPrefs().edit().putBoolean("game_mode_enabled", true).apply();
            startGameModeMonitor();
            showPage("Game Mode", false);
            return;
        }
        setupShizukuSupport();
    }

    private void requestGameNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 9003);
        } else {
            checkForNewNoticeNotification();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 9003 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkForNewNoticeNotification();
        } else if (requestCode == 9311 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            togglePhoneFlashlight();
        } else if (requestCode == 9311) {
            showIOSMessage("Flashlight-এর জন্য Camera permission প্রয়োজন", Toast.LENGTH_SHORT).show();
        }
    }

    // Release metadata is read from the same free Firestore document the Owner Panel publishes.
    private static final String DEFAULT_CHANNEL_URL = "https://t.imem.me/panelapkmods";

    private void checkForUpdateNotice() {
        if (isFinishing() || updateCheckInProgress) return;
        updateCheckInProgress = true;
        FirebaseFirestore.getInstance().collection("app_config").document("version").get()
            .addOnSuccessListener(update -> {
                updateCheckInProgress = false;
                if (isFinishing()) return;
                if (!update.exists() || !Boolean.TRUE.equals(update.getBoolean("published"))) {
                    localPrefs().edit().remove("required_update_version").apply();
                    updateRequired = false;
                    dismissRequiredUpdateIfAny();
                    return;
                }
                Long latestVersion = update.getLong("latestVersionCode");
                if (latestVersion == null) return;
                if (latestVersion > BuildConfig.VERSION_CODE) {
                    localPrefs().edit().putLong("required_update_version", latestVersion).apply();
                    updateRequired = true;
                    String versionName = update.getString("versionName");
                    String releaseNotes = update.getString("releaseNotes");
                    showUpdateNotice(versionName == null ? "" : versionName,
                        releaseNotes == null ? "" : releaseNotes, DEFAULT_CHANNEL_URL);
                } else {
                    localPrefs().edit().remove("required_update_version").apply();
                    updateRequired = false;
                    dismissRequiredUpdateIfAny();
                }
            })
            .addOnFailureListener(error -> {
                updateCheckInProgress = false;
                android.util.Log.w("OVIX_UPDATE", "Release metadata unavailable", error);
            });
    }

    private void dismissRequiredUpdateIfAny() {
        if (updateDialog != null && updateDialog.isShowing()) updateDialog.dismiss();
        updateDialog = null;
        if (root == null && !isFinishing()) showPage("Home", false);
    }

    private void checkForNewNoticeNotification() {
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) return;
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        FirebaseFirestore.getInstance().collection("notices")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1).get()
            .addOnSuccessListener(snapshot -> {
                if (snapshot.isEmpty()) return;
                com.google.firebase.firestore.DocumentSnapshot latest = snapshot.getDocuments().get(0);
                String noticeId = latest.getId();
                SharedPreferences prefs = localPrefs();
                String previousId = prefs.getString("last_notice_notification_id", "");
                if (previousId.isEmpty()) {
                    prefs.edit().putString("last_notice_notification_id", noticeId).apply();
                    return;
                }
                if (previousId.equals(noticeId)) return;
                String title = latest.getString("title");
                String message = latest.getString("message");
                showNoticeSystemNotification(
                    title == null || title.trim().isEmpty() ? "OVI X Notice" : title,
                    message == null ? "নতুন নোটিশ প্রকাশ হয়েছে।" : message,
                    noticeId);
                prefs.edit().putString("last_notice_notification_id", noticeId).apply();
            })
            .addOnFailureListener(error ->
                android.util.Log.w("OVIX_NOTICE", "Notice notification check failed", error));
    }

    private void showNoticeSystemNotification(String title, String message, String noticeId) {
        try {
            android.app.NotificationManager manager =
                (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (manager == null) return;
            final String channelId = "ovix_official_notices";
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId, "OVI X Notices", android.app.NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription("Official OVI X announcements and updates");
                manager.createNotificationChannel(channel);
            }
            Intent openApp = new Intent(this, MainActivity.class);
            openApp.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            android.app.PendingIntent pending = android.app.PendingIntent.getActivity(
                this, noticeId.hashCode(), openApp,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT
                    | (android.os.Build.VERSION.SDK_INT >= 23 ? android.app.PendingIntent.FLAG_IMMUTABLE : 0));
            android.app.Notification.Builder builder = android.os.Build.VERSION.SDK_INT >= 26
                ? new android.app.Notification.Builder(this, channelId)
                : new android.app.Notification.Builder(this);
            builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new android.app.Notification.BigTextStyle().bigText(message))
                .setContentIntent(pending)
                .setAutoCancel(true);
            manager.notify(7401, builder.build());
        } catch (Exception error) {
            android.util.Log.w("OVIX_NOTICE", "Unable to show notice notification", error);
        }
    }

    private void showUpdateNotice(String versionName, String releaseNotes, String channelUrl) {
        if (isFinishing() || (updateDialog != null && updateDialog.isShowing())) return;

        LinearLayout card = column();
        pad(card, 22, 22, 22, 20);
        card.setBackground(gradient(30, Color.rgb(34, 36, 55),
                Color.rgb(17, 25, 43)));

        TextView icon = text("↻", 30, WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(69, 83, 132), Color.rgb(123, 145, 218), 22));
        LinearLayout.LayoutParams iconParams = lp(62, 62);
        iconParams.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(icon, iconParams);

        TextView eyebrow = text("OVI X  •  SYSTEM UPDATE", 10,
                Color.rgb(164, 184, 255), true);
        eyebrow.setLetterSpacing(0.16f);
        eyebrow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams eyebrowParams = lp(-1, -2);
        eyebrowParams.topMargin = dp(18);
        card.addView(eyebrow, eyebrowParams);

        TextView heading = text("নতুন আপডেট এসেছে", 25, WHITE, true);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = lp(-1, -2);
        headingParams.topMargin = dp(8);
        card.addView(heading, headingParams);

        String versionLine = (versionName == null || versionName.trim().isEmpty())
                ? "নতুন সংস্করণ উপলব্ধ"
                : "VERSION  •  " + versionName.trim();
        TextView version = text(versionLine, 11, Color.rgb(181, 174, 255), true);
        version.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams versionParams = lp(-1, -2);
        versionParams.topMargin = dp(9);
        card.addView(version, versionParams);

        View separator = new View(this);
        separator.setBackgroundColor(Color.argb(45, 210, 220, 255));
        LinearLayout.LayoutParams separatorParams = lp(-1, dp(1));
        separatorParams.topMargin = dp(19);
        separatorParams.bottomMargin = dp(16);
        card.addView(separator, separatorParams);

        String details = (releaseNotes == null || releaseNotes.trim().isEmpty())
                ? "নতুন সংস্করণ ব্যবহার করতে আপডেট সম্পন্ন করো।"
                : releaseNotes.trim();
        TextView description = text(details, 14, Color.rgb(207, 213, 229), false);
        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(dp(5), 1f);
        card.addView(description, lp(-1, -2));

        TextView required = text("অ্যাপ ব্যবহার চালিয়ে যেতে আপডেট প্রয়োজন", 11,
                Color.rgb(255, 205, 150), true);
        required.setGravity(Gravity.CENTER);
        required.setBackground(shape(Color.rgb(82, 62, 52), Color.rgb(180, 126, 91), 12));
        LinearLayout.LayoutParams requiredParams = lp(-1, 38);
        requiredParams.topMargin = dp(17);
        card.addView(required, requiredParams);

        TextView copyButton = text("লিংক কপি করুন  ⧉", 13, WHITE, true);
        copyButton.setGravity(Gravity.CENTER);
        copyButton.setBackground(shape(Color.rgb(48, 58, 86), Color.rgb(105, 127, 190), 16));
        LinearLayout.LayoutParams copyParams = lp(-1, 48);
        copyParams.topMargin = dp(18);
        copyParams.bottomMargin = dp(10);
        card.addView(copyButton, copyParams);

        TextView telegramButton = text("TELEGRAM CHANNEL  ↗", 13, WHITE, true);
        telegramButton.setGravity(Gravity.CENTER);
        telegramButton.setBackground(gradient(16, Color.rgb(73, 112, 225),
                Color.rgb(113, 83, 207)));
        card.addView(telegramButton, lp(-1, 52));

        TextView footer = text("OVI X  •  OFFICIAL", 9,
                Color.rgb(133, 146, 174), true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = lp(-1, -2);
        footerParams.topMargin = dp(15);
        card.addView(footer, footerParams);

        android.app.AlertDialog dialog =
                new android.app.AlertDialog.Builder(this).setView(card).create();
        updateDialog = dialog;
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnDismissListener(ignored -> {
            if (updateDialog == dialog) updateDialog = null;
        });
        copyButton.setOnClickListener(v -> {
            try {
                ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                        .setPrimaryClip(android.content.ClipData.newPlainText("OVI X Telegram", channelUrl));
                showIOSMessage( "Telegram লিংক কপি হয়েছে", Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {
                showIOSMessage( "লিংক কপি করা যায়নি", Toast.LENGTH_SHORT).show();
            }
        });
        telegramButton.setOnClickListener(v -> openUrl(channelUrl));
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                    Math.min(getResources().getDisplayMetrics().widthPixels - dp(32),
                            dp(420)), -2);
        }
        card.setAlpha(0f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(280).start();
    }

    private void navigateBack() {
        if (!pageHistory.isEmpty()) {
            String previous = pageHistory.remove(pageHistory.size() - 1);
            showPage(previous, false);
        } else if (!"Home".equals(currentPage)) { showPage("Home", false); }
        else { super.onBackPressed(); }
    }

    @Override public void onBackPressed() {
        if (updateRequired) return;
        navigateBack();
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void applyThemePalette() {
        if (darkMode) {
            BG = Color.rgb(17,18,22);
            PANEL = Color.rgb(28,30,36);
            PANEL2 = Color.rgb(36,38,45);
            PURPLE = Color.rgb(225,227,233);
            PURPLE2 = Color.rgb(164,169,180);
            WHITE = Color.rgb(242,243,247);
            MUTED = Color.rgb(166,171,181);
        } else {
            BG = Color.rgb(255,255,255);
            PANEL = Color.rgb(248,249,252);
            PANEL2 = Color.rgb(242,243,247);
            PURPLE = Color.rgb(48,50,56);
            PURPLE2 = Color.rgb(120,124,132);
            WHITE = Color.rgb(28,29,32);
            MUTED = Color.rgb(112,116,124);
        }
        if (getWindow() != null) {
            getWindow().setStatusBarColor(BG);
            getWindow().setNavigationBarColor(BG);
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                int flags = darkMode ? 0 : (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                getWindow().getDecorView().setSystemUiVisibility(flags);
            }
        }
    }

    private void setDarkMode(boolean enabled) {
        if (darkMode == enabled) return;
        darkMode = enabled;
        localPrefs().edit().putBoolean("dark_mode", enabled).apply();
        applyThemePalette();
        showPage("Profile", false);
        showIOSMessage( enabled ? "Dark Mode চালু হয়েছে" : "Light Mode চালু হয়েছে",
            Toast.LENGTH_SHORT).show();
    }

    private int blendColor(int base, int overlay, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(Color.red(base) * (1f - a) + Color.red(overlay) * a);
        int g = Math.round(Color.green(base) * (1f - a) + Color.green(overlay) * a);
        int b = Math.round(Color.blue(base) * (1f - a) + Color.blue(overlay) * a);
        return Color.rgb(r, g, b);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        if (color == Color.TRANSPARENT || Color.alpha(color) < 30) {
            d.setColor(Color.TRANSPARENT);
        } else {
            int base = darkMode ? Color.rgb(31, 32, 39) : Color.rgb(255, 255, 255);
            int surface = blendColor(base, color, darkMode ? 0.18f : 0.10f);
            d.setColor(surface);
        }
        d.setCornerRadius(dp(radius));
        int outline = darkMode ? Color.rgb(67, 61, 72) : Color.rgb(231, 220, 227);
        if (stroke != 0) d.setStroke(dp(1), blendColor(outline, stroke, 0.24f));
        return d;
    }

    private GradientDrawable gradient(int radius, int... colors) {
        int start = darkMode ? Color.rgb(35, 31, 40) : Color.rgb(255, 255, 255);
        int end = darkMode ? Color.rgb(25, 25, 32) : Color.rgb(248, 245, 248);
        if (colors != null && colors.length > 0) {
            start = blendColor(start, colors[0], darkMode ? 0.22f : 0.11f);
            end = blendColor(end, colors[colors.length - 1], darkMode ? 0.18f : 0.08f);
        }
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), darkMode ? Color.rgb(68, 59, 70) : Color.rgb(235, 222, 231));
        return d;
    }

    private void animatePress(View view) {
        if (view == null) return;
        view.animate().cancel();
        if (localPrefs().getBoolean("reduce_motion", false)) {
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            return;
        }
        // Short, restrained spring feedback; never changes the view's layout size.
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.animate().alpha(0.94f).scaleX(0.982f).scaleY(0.982f)
            .setDuration(105L)
            .setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f))
            .withEndAction(() -> view.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(190L)
                .setInterpolator(new android.view.animation.OvershootInterpolator(0.55f))
                .start())
            .start();
    }


    // Slow, low-contrast liquid aurora inspired by the uploaded Anime video.
    // Drawn locally: no network, no extra permissions, and no paid service.
    private final class LiquidBackdropDrawable extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint glow = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.animation.ValueAnimator motion;
        private float phase = 0f;

        LiquidBackdropDrawable() {
            motion = android.animation.ValueAnimator.ofFloat(0f, 1f);
            motion.setDuration(14000L);
            motion.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            motion.setInterpolator(new android.view.animation.LinearInterpolator());
            motion.addUpdateListener(a -> {
                phase = (Float) a.getAnimatedValue();
                invalidateSelf();
            });
            motion.start();
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float w = b.width(), h = b.height();
            if (w <= 0 || h <= 0) return;
            // Clean iPhone-inspired white canvas; no moving background effects.
            canvas.drawColor(darkMode ? Color.rgb(17,18,22) : Color.rgb(255,255,255));
        }

        private void drawGlow(android.graphics.Canvas canvas, float x, float y,
                              float radius, int color, int alpha) {
            int center = android.graphics.Color.argb(alpha, Color.red(color),
                Color.green(color), Color.blue(color));
            int edge = android.graphics.Color.argb(0, Color.red(color),
                Color.green(color), Color.blue(color));
            glow.setShader(new android.graphics.RadialGradient(x, y, radius,
                new int[]{center, edge}, null, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, radius, glow);
            glow.setShader(null);
        }

        @Override public void setAlpha(int alpha) { glow.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            glow.setColorFilter(filter); invalidateSelf();
        }
        void pauseMotion() {
            if (android.os.Build.VERSION.SDK_INT >= 19 && motion.isRunning()) motion.pause();
        }
        void resumeMotion() {
            if (android.os.Build.VERSION.SDK_INT >= 19 && motion.isPaused()) motion.resume();
            else if (!motion.isStarted()) motion.start();
        }
        void stopMotion() { motion.cancel(); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    // Official Google Play-inspired four-colour mark, drawn locally (no remote icon dependency).
    private class PlayStoreLogoView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        PlayStoreLogoView() { super(MainActivity.this); }
        private void polygon(Canvas c, int color, float... xy) {
            Path path = new Path();
            path.moveTo(xy[0], xy[1]);
            for (int i=2; i<xy.length; i+=2) path.lineTo(xy[i], xy[i+1]);
            path.close(); paint.setColor(color); c.drawPath(path, paint);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            c.save();
            c.scale(w/100f,h/100f);
            polygon(c, Color.rgb(66,133,244), 7,5, 54,50, 7,95);
            polygon(c, Color.rgb(52,168,83), 7,5, 94,44, 54,50);
            polygon(c, Color.rgb(234,67,53), 54,50, 94,56, 7,95);
            polygon(c, Color.rgb(251,188,5), 7,5, 54,50, 7,95);
            c.restore();
        }
    }

    // Locally animated original anime-inspired artwork; no paid API required.
    private class AnimeHeroView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ValueAnimator motion;
        private float phase;
        AnimeHeroView() {
            super(MainActivity.this);
            motion = ValueAnimator.ofFloat(0f, 1f);
            motion.setDuration(5200);
            motion.setRepeatCount(ValueAnimator.INFINITE);
            motion.setInterpolator(new LinearInterpolator());
            motion.addUpdateListener(a -> { phase=(Float)a.getAnimatedValue(); invalidate(); });
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            p.setShader(new LinearGradient(0,0,w,h,
                new int[]{Color.rgb(33,24,46),Color.rgb(14,22,34),Color.rgb(8,11,20)},
                null,Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(24),dp(24),p); p.setShader(null);
            // Cinematic light beams and drifting particles.
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(0,0,w,h,
                new int[]{Color.argb(65,255,105,145),Color.argb(0,255,105,145)},
                null,Shader.TileMode.CLAMP));
            c.drawCircle(w*.78f,h*.30f,Math.min(w,h)*.62f,p); p.setShader(null);
            for(int i=0;i<7;i++) {
                float x=((i*61f+phase*w*.20f)%w);
                float y=(i*31f)%h+(float)Math.sin(phase*6.28f+i)*dp(8);
                p.setColor(Color.argb(80+(i%3)*35,255,185,195));
                c.drawCircle(x,y,dp(i%3==0?2:1),p);
            }
            float cx=w*.72f, cy=h*.48f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1));
            p.setColor(Color.argb(65,255,160,185));
            c.drawCircle(cx,cy,dp(69)+(float)Math.sin(phase*6.28f)*dp(3),p);
            c.save(); c.rotate(phase*360f,cx,cy);
            p.setStrokeWidth(dp(2)); p.setColor(Color.argb(150,255,145,177));
            c.drawOval(new RectF(cx-dp(82),cy-dp(35),cx+dp(82),cy+dp(35)),p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(255,210,220));
            c.drawCircle(cx+dp(82),cy,dp(3),p); c.restore();

            c.save(); c.translate(cx,cy+(float)Math.sin(phase*6.28f)*dp(3));
            c.rotate((float)Math.sin(phase*6.28f)*1.4f);
            float scale=Math.min(w/340f,h/185f); c.scale(scale,scale);
            // Soft rim glow.
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(45,255,110,150));
            c.drawCircle(0,0,dp(78),p);
            // Hair behind the shoulders.
            p.setColor(Color.rgb(23,20,36));
            c.drawOval(new RectF(-48,-68,48,55),p);
            c.drawRoundRect(-58,22,-34,112,18,18,p);
            c.drawRoundRect(34,20,58,112,18,18,p);
            // Jacket and shoulders.
            p.setShader(new LinearGradient(-55,25,55,120,
                new int[]{Color.rgb(255,111,151),Color.rgb(105,55,105),Color.rgb(24,25,43)},
                null,Shader.TileMode.CLAMP));
            c.drawRoundRect(-58,34,58,126,27,27,p); p.setShader(null);
            // A small waving arm gives the mascot a visible, repeating motion.
            c.save();
            c.rotate((float)Math.sin(phase*6.28f)*20f, 43, 59);
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(15); p.setColor(Color.rgb(176,82,125));
            c.drawLine(42,61,59,34,p);
            p.setStrokeWidth(10); p.setColor(Color.rgb(246,205,190));
            c.drawLine(59,34,63,18,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(246,205,190));
            c.drawCircle(64,15,7,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
            c.drawLine(62,11,59,5,p); c.drawLine(66,10,68,4,p);
            p.setStyle(Paint.Style.FILL); c.restore();
            p.setColor(Color.rgb(245,220,224));
            c.drawRoundRect(-8,42,8,116,5,5,p);
            // Neck and face.
            p.setColor(Color.rgb(246,205,190)); c.drawRoundRect(-13,20,13,52,8,8,p);
            // Soft face shading, nose highlight and natural skin depth.
            p.setShader(new LinearGradient(-25,-35,27,28,
                new int[]{Color.rgb(255,229,216),Color.rgb(239,190,179),Color.rgb(205,143,145)},
                null,Shader.TileMode.CLAMP));
            c.drawOval(new RectF(-34,-57,34,34),p); p.setShader(null);
            p.setColor(Color.argb(38,118,58,74));
            c.drawOval(new RectF(-31,-1,-15,9),p);
            c.drawOval(new RectF(15,-1,31,9),p);
            p.setColor(Color.argb(110,255,244,230));
            c.drawOval(new RectF(-22,-48,10,-39),p);
            // Hair cap and layered bangs.
            p.setShader(new LinearGradient(-30,-75,32,-8,
                new int[]{Color.rgb(54,37,62),Color.rgb(25,20,36),Color.rgb(12,13,25)},
                null,Shader.TileMode.CLAMP));
            c.drawOval(new RectF(-39,-76,39,-4),p); p.setShader(null);
            p.setColor(Color.rgb(28,22,39));
            c.drawOval(new RectF(-39,-76,39,-4),p);
            Path hair=new Path();
            hair.moveTo(-35,-40); hair.quadTo(-20,-70,-4,-45);
            hair.quadTo(4,-68,16,-43); hair.quadTo(30,-60,36,-31);
            hair.lineTo(23,-13); hair.quadTo(13,-27,8,-12);
            hair.quadTo(-1,-31,-8,-12); hair.quadTo(-19,-29,-25,-9); hair.close();
            c.drawPath(hair,p);
            // Eyes, brows, nose and smile.
            p.setColor(Color.rgb(55,37,58)); c.drawRoundRect(-24,-15,-7,-11,3,3,p);
            c.drawRoundRect(7,-15,24,-11,3,3,p);
            boolean blink = phase > 0.46f && phase < 0.515f;
            if (blink) {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f);
                p.setColor(Color.rgb(39,31,52));
                c.drawArc(new RectF(-22,-10,-8,1),15,150,false,p);
                c.drawArc(new RectF(8,-10,22,1),15,150,false,p);
                p.setStyle(Paint.Style.FILL);
            } else {
                p.setShader(new LinearGradient(0,-11,0,3,
                    new int[]{Color.rgb(67,91,118),Color.rgb(39,43,72),Color.rgb(20,20,39)},
                    null,Shader.TileMode.CLAMP));
                c.drawOval(new RectF(-21,-10,-10,2),p);
                c.drawOval(new RectF(10,-10,21,2),p); p.setShader(null);
                p.setColor(Color.WHITE); c.drawCircle(-14,-6,dp(2),p); c.drawCircle(17,-6,dp(2),p);
                p.setColor(Color.argb(150,255,255,255));
                c.drawCircle(-11,-2,dp(1),p); c.drawCircle(20,-2,dp(1),p);
            }
            p.setColor(Color.rgb(213,133,137)); c.drawCircle(-25,8,dp(4),p); c.drawCircle(25,8,dp(4),p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(Color.rgb(135,65,79));
            c.drawArc(new RectF(-9,6,9,20),15,150,false,p); p.setStyle(Paint.Style.FILL);
            // Glasses frames and bridge.
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f);
            p.setColor(Color.rgb(255,202,215));
            c.drawRoundRect(-27,-14,-5,5,7,7,p); c.drawRoundRect(5,-14,27,5,7,7,p);
            c.drawLine(-5,-6,5,-6,p); c.drawLine(-29,-8,-35,-11,p); c.drawLine(29,-8,35,-11,p);
            p.setStyle(Paint.Style.FILL);
            // Hair shine strands.
            p.setColor(Color.rgb(119,83,126)); p.setStrokeWidth(2);
            c.drawLine(-24,-54,-12,-64,p); c.drawLine(-5,-58,7,-67,p);
            c.restore();

            // Typography and compact call-to-action.
            p.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
            p.setTextSize(dp(20)); p.setColor(Color.WHITE);
            c.drawText("OVI X",dp(18),dp(37),p);
            p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(dp(9));
            p.setColor(Color.rgb(177,204,197));
            c.drawText("YOUR WORLD. ONE APP.",dp(19),dp(55),p);
            p.setTypeface(Typeface.DEFAULT); p.setTextSize(dp(9));
            p.setColor(Color.rgb(212,211,224));
            c.drawText("Create • Connect • Discover",dp(19),dp(73),p);
            p.setColor(Color.rgb(255,117,155));
            c.drawRoundRect(dp(18),dp(91),dp(119),dp(123),dp(16),dp(16),p);
            p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(dp(9)); p.setColor(Color.WHITE);
            c.drawText("EXPLORE  ›",dp(34),dp(111),p);
        }
        @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if(!motion.isStarted()) motion.start(); }
        @Override protected void onDetachedFromWindow() { motion.cancel(); super.onDetachedFromWindow(); }
    }

    private void addAnimeHero() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(shape(Color.rgb(18,12,27), Color.rgb(91,45,92), 22));
        frame.setClipToOutline(true);

        // Keep the original animated artwork visible until the supplied video loads.
        AnimeHeroView fallback = new AnimeHeroView();
        frame.addView(fallback, new FrameLayout.LayoutParams(-1, -1));

        VideoView video = new VideoView(this);
        video.setBackgroundColor(Color.TRANSPARENT);
        video.setZOrderMediaOverlay(true);
        FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(-1, -1);
        frame.addView(video, videoParams);

        final boolean[] soundOn = {true};
        final MediaPlayer[] player = {null};
        TextView sound = text("SOUND ON", 9, WHITE, true);
        sound.setGravity(Gravity.CENTER);
        sound.setPadding(dp(11), 0, dp(11), 0);
        sound.setBackground(shape(Color.argb(220, 31, 18, 39), Color.rgb(236,164,193), 18));
        FrameLayout.LayoutParams soundParams = new FrameLayout.LayoutParams(
            dp(88), dp(30), Gravity.BOTTOM | Gravity.END);
        soundParams.setMargins(0, 0, dp(12), dp(12));
        frame.addView(sound, soundParams);
        sound.setOnClickListener(v -> {
            soundOn[0] = !soundOn[0];
            MediaPlayer mp = player[0];
            if (mp != null) mp.setVolume(soundOn[0] ? 1f : 0f, soundOn[0] ? 1f : 0f);
            sound.setText(soundOn[0] ? "SOUND ON" : "SOUND OFF");
            animatePress(sound);
        });

        // Play the supplied anime clip from the APK assets, not from a network URL.
        // This makes the Home animation available offline and avoids GitHub streaming failures.
        video.setOnPreparedListener(mp -> {
            player[0] = mp;
            mp.setLooping(true);
            mp.setVolume(soundOn[0] ? 1f : 0f, soundOn[0] ? 1f : 0f);

            // Cover the full banner from left edge to right edge.
            // Scale proportionally and crop only the overflow, avoiding blank side gaps.
            frame.post(() -> {
                int frameWidth = frame.getWidth();
                int frameHeight = frame.getHeight();
                int videoWidth = mp.getVideoWidth();
                int videoHeight = mp.getVideoHeight();
                if (frameWidth > 0 && frameHeight > 0 && videoWidth > 0 && videoHeight > 0) {
                    float scale = Math.max(
                        (float) frameWidth / (float) videoWidth,
                        (float) frameHeight / (float) videoHeight);
                    int scaledWidth = Math.round(videoWidth * scale);
                    int scaledHeight = Math.round(videoHeight * scale);
                    FrameLayout.LayoutParams cover = new FrameLayout.LayoutParams(
                        scaledWidth, scaledHeight, Gravity.CENTER);
                    video.setLayoutParams(cover);
                } else {
                    FrameLayout.LayoutParams cover = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER);
                    video.setLayoutParams(cover);
                }
                video.start();
                fallback.setVisibility(View.GONE);
            });
        });
        video.setOnErrorListener((mp, what, extra) -> {
            video.setVisibility(View.GONE);
            fallback.setVisibility(View.VISIBLE);
            return true;
        });

        Thread animeLoader = new Thread(() -> {
            java.io.File localVideo = new java.io.File(getCacheDir(), "OVI_X_Home_Anime.mp4");
            try {
                if (!localVideo.exists() || localVideo.length() == 0) {
                    try (java.io.InputStream in = getAssets().open("OVI_X_Home_Anime.mp4");
                         java.io.FileOutputStream out = new java.io.FileOutputStream(localVideo)) {
                        byte[] buffer = new byte[8192];
                        int count;
                        while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                        out.flush();
                    }
                }
                runOnUiThread(() -> video.setVideoPath(localVideo.getAbsolutePath()));
            } catch (Exception error) {
                runOnUiThread(() -> {
                    video.setVisibility(View.GONE);
                    fallback.setVisibility(View.VISIBLE);
                });
            }
        }, "ovi-x-anime-loader");
        animeLoader.start();

        LinearLayout.LayoutParams p=lp(-1,220);
        p.setMargins(dp(1),dp(1),dp(1),dp(8));
        body.addView(frame,p);
    }

    private void addLiveStatus() {
        LinearLayout status = row();
        pad(status, 12, 7, 12, 7);
        status.setBackground(shape(Color.rgb(32, 29, 42),
            Color.rgb(139, 82, 111), 16));
        TextView dot = text("●", 12, Color.rgb(92, 255, 177), true);
        dot.setGravity(Gravity.CENTER);
        status.addView(dot, lp(22, 24));
        ValueAnimator pulse = ValueAnimator.ofFloat(0.35f, 1f);
        pulse.setDuration(950);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.addUpdateListener(a -> dot.setAlpha((Float)a.getAnimatedValue()));
        dot.setTag(pulse);
        pulse.start();

        TextView label = text("OVI X EXPERIENCE", 10, WHITE, true);
        label.setLetterSpacing(0.09f);
        status.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        TextView state = text("EXPLORE", 9, Color.rgb(177, 204, 197), true);
        status.addView(state);
        LinearLayout.LayoutParams p = lp(-1, 38);
        p.bottomMargin = dp(12);
        body.addView(status, p);
    }

    private void addPlayStoreSearch(boolean games) {
        LinearLayout panel=column(); pad(panel,12,11,12,11);
        panel.setBackground(gradient(18,Color.rgb(41,31,48),Color.rgb(17,22,33)));
        LinearLayout storeHeading=row();
        PlayStoreLogoView playLogo=new PlayStoreLogoView();
        LinearLayout.LayoutParams logoParams=lp(34,34); logoParams.rightMargin=dp(10);
        storeHeading.addView(playLogo,logoParams);
        LinearLayout storeTitle=column();
        storeTitle.addView(text("Google Play",15,WHITE,true));
        storeTitle.addView(text(games ? "Game discovery" : "App discovery",10,MUTED,false));
        storeHeading.addView(storeTitle,new LinearLayout.LayoutParams(0,-2,1));
        panel.addView(storeHeading);
        panel.addView(text("সরাসরি Google Play Store-এ খুঁজে দেখো",10,MUTED,false));
        EditText query=new EditText(this);
        query.setSingleLine(true); query.setTextColor(WHITE); query.setHintTextColor(MUTED);
        query.setHint(games ? "গেমের নাম লিখে খুঁজুন" : "অ্যাপের নাম লিখে খুঁজুন");
        LinearLayout.LayoutParams qp=lp(-1,44); qp.topMargin=dp(7); panel.addView(query,qp);
        TextView go=text("SEARCH PLAY STORE  >",11,WHITE,true);
        go.setGravity(Gravity.CENTER); go.setBackground(shape(PURPLE2,0,18));
        LinearLayout.LayoutParams bp=lp(-1,38); bp.topMargin=dp(5); panel.addView(go,bp);
        go.setOnClickListener(v->{String q=query.getText().toString().trim();openAppSearch(q.isEmpty()?(games?"popular games":"popular apps"):q);});
        query.setOnEditorActionListener((v,actionId,event)->{String q=query.getText().toString().trim();if(!q.isEmpty())openAppSearch(q);return true;});
        String[][] categories = games
            ? new String[][]{{"Action","action games"},{"Racing","racing games"},{"Puzzle","puzzle games"},{"Sports","sports games"}}
            : new String[][]{{"Social","social media apps"},{"Video","video player apps"},{"Photo","photo editing apps"},{"Tools","useful tools apps"},{"Music","music apps"},{"Education","education apps"}};
        LinearLayout chipsRow=row();
        for(int i=0;i<categories.length;i++){
            final String q=categories[i][1];
            TextView chip=text(categories[i][0],10,WHITE,true);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(shape(PANEL2,PURPLE,16));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(32),1);
            cp.setMargins(dp(2),dp(7),dp(2),0);
            chipsRow.addView(chip,cp);
            chip.setOnClickListener(v->openAppSearch(q));
            if((i+1)%3==0){panel.addView(chipsRow);chipsRow=row();}
        }
        if(chipsRow.getChildCount()>0)panel.addView(chipsRow);
        LinearLayout.LayoutParams pp=lp(-1,-2); pp.bottomMargin=dp(12); body.addView(panel,pp);
    }

    private void addStoreEntry(String name, String description, String packageName, boolean game) {
        String url="https://play.google.com/store/apps/details?id="+packageName;
        String domain;
        if (packageName.equals("com.whatsapp")) domain="whatsapp.com";
        else if (packageName.equals("com.instagram.android")) domain="instagram.com";
        else if (packageName.equals("com.facebook.katana")) domain="facebook.com";
        else if (packageName.equals("com.zhiliaoapp.musically")) domain="tiktok.com";
        else if (packageName.equals("com.google.android.youtube")) domain="youtube.com";
        else if (packageName.equals("org.telegram.messenger")) domain="telegram.org";
        else if (packageName.equals("com.android.chrome")) domain="google.com";
        else if (packageName.equals("com.spotify.music")) domain="spotify.com";
        else if (packageName.equals("com.google.android.apps.maps")) domain="google.com";
        else if (packageName.equals("com.google.android.gm")) domain="gmail.com";
        else if (packageName.equals("com.kiloo.subwaysurf")) domain="sybogames.com";
        else if (packageName.equals("com.roblox.client")) domain="roblox.com";
        else if (packageName.equals("com.dts.freefireth")) domain="ff.garena.com";
        else if (packageName.equals("com.tencent.ig")) domain="pubgmobile.com";
        else if (packageName.equals("com.mobile.legends")) domain="mobilelegends.com";
        else domain="play.google.com";
        String iconUrl="https://www.google.com/s2/favicons?domain="+domain+"&sz=256";
        boolean installed = isAppInstalled(packageName);
        Entry entry = new Entry(name,description,"",game?"Games":"Apps","All","›",url,
            installed ? "" : iconUrl);
        // Prefer the genuine launcher icon supplied by Android for installed apps.
        // The service website favicon is used only when the app is not installed.
        if (installed) {
            try { entry.appIcon = getPackageManager().getApplicationIcon(packageName); }
            catch (Exception ignored) { entry.imageUrl = iconUrl; }
        }
        addCard(entry, installed ? "OPEN APP" : "INSTALL");
    }

    private boolean isAppInstalled(String packageName) {
        try {
            return getPackageManager().getLaunchIntentForPackage(packageName) != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    // Open real third-party services through their official public websites.
    // OVI X does not imitate or claim ownership of those external services.
    private void addWebEntry(String name, String description, String url, String category) {
        addWebEntry(name, description, url, category, "All");
    }

    private void addWebEntry(String name, String description, String url, String category, String filter) {
        String host = Uri.parse(url).getHost();
        String iconUrl = host == null ? "" : "https://www.google.com/s2/favicons?domain=" + host + "&sz=256";
        addCard(new Entry(name, description, "", category, filter, "›", url, iconUrl), "OPEN");
    }


    // Original, locally drawn outline icon set. No emoji glyphs or remote icon service required.
    private class AppIconView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String kind;
        private final int tint;
        AppIconView(String key, int color) {
            super(MainActivity.this);
            kind = key;
            int accent;
            switch (key) {
                case "game": accent = Color.rgb(190, 79, 112); break;
                case "apps": accent = Color.rgb(133, 91, 151); break;
                case "tools": accent = Color.rgb(171, 105, 119); break;
                case "education": case "books": case "study": accent = Color.rgb(153, 91, 129); break;
                case "chat": case "whatsapp": case "telegram": accent = Color.rgb(113, 91, 151); break;
                case "files": case "download": accent = Color.rgb(183, 105, 113); break;
                case "vip": case "profile": case "saved": accent = Color.rgb(190, 76, 124); break;
                case "music": case "video": accent = Color.rgb(160, 83, 133); break;
                case "boost": accent = Color.rgb(225, 151, 92); break;
                case "activity": accent = Color.rgb(68, 164, 151); break;
                case "history": case "explore": case "channel": case "info": case "settings": accent = Color.rgb(143, 91, 126); break;
                default: accent = Color.rgb(157, 77, 112); break;
            }
            tint = darkMode ? blendColor(Color.rgb(244, 220, 232), accent, 0.42f) : accent;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }
        private void line(Canvas c, float x1, float y1, float x2, float y2) {
            c.drawLine(x1,y1,x2,y2,p);
        }
        private void circle(Canvas c,float x,float y,float r) { c.drawCircle(x,y,r,p); }
        private void rounded(Canvas c,float l,float t,float r,float b,float rad) {
            c.drawRoundRect(l,t,r,b,rad,rad,p);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale=Math.min(getWidth(),getHeight())/32f;
            if(scale<=0) return;
            canvas.save();
            canvas.translate((getWidth()-32*scale)/2f,(getHeight()-32*scale)/2f);
            canvas.scale(scale,scale);
            // iOS-inspired app tile: soft tinted glass background for larger feature icons.
            if (Math.min(getWidth(), getHeight()) >= dp(30)) {
                p.setStyle(Paint.Style.FILL);
                p.setShader(new LinearGradient(2, 2, 30, 30,
                    new int[]{Color.argb(78, Color.red(tint), Color.green(tint), Color.blue(tint)),
                              Color.argb(25, Color.red(tint), Color.green(tint), Color.blue(tint)),
                              Color.argb(12, 255, 255, 255)},
                    null, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(1, 1, 31, 31, 8, 8, p);
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(0.8f);
                p.setColor(Color.argb(95, 255, 255, 255));
                canvas.drawRoundRect(1.5f, 1.5f, 30.5f, 30.5f, 8, 8, p);
            }
            p.setShader(null);
            p.setColor(tint); p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.0f); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            switch(kind) {
                case "game":
                    rounded(canvas,3,9,29,23,6); circle(canvas,10,16,1.3f);
                    line(canvas,10,13,10,19); line(canvas,7,16,13,16);
                    circle(canvas,22,14,1); circle(canvas,25,18,1); break;
                case "apps":
                    rounded(canvas,4,4,13,13,2); rounded(canvas,19,4,28,13,2);
                    rounded(canvas,4,19,13,28,2); rounded(canvas,19,19,28,28,2); break;
                case "tools":
                    circle(canvas,11,11,5); line(canvas,15,15,27,27);
                    line(canvas,7,7,11,11); line(canvas,11,7,7,11);
                    circle(canvas,26,26,2); break;
                case "education":
                case "books":
                    canvas.drawPath(path(-1,8,15,5,15,25,15,21,1,24,1,8),p);
                    line(canvas,16,5,16,25); line(canvas,3,10,12,8);
                    line(canvas,20,8,28,10); line(canvas,3,15,12,13);
                    line(canvas,20,13,28,15); break;
                case "video":
                    rounded(canvas,3,6,29,26,5);
                    Path play=new Path(); play.moveTo(13,11); play.lineTo(21,16);
                    play.lineTo(13,21); play.close(); canvas.drawPath(play,p); break;
                case "design":
                    circle(canvas,16,16,12); circle(canvas,11,11,1.3f);
                    circle(canvas,19,10,1.3f); circle(canvas,22,16,1.3f);
                    circle(canvas,12,20,1.3f); break;
                case "music":
                    line(canvas,19,6,19,22); line(canvas,19,6,27,4);
                    line(canvas,27,4,27,19); canvas.drawOval(new RectF(10,19,19,26),p);
                    canvas.drawOval(new RectF(19,16,28,23),p); break;
                case "chat":
                case "whatsapp":
                    rounded(canvas,3,4,29,23,6);
                    Path tail=new Path(); tail.moveTo(9,22); tail.lineTo(7,28);
                    tail.lineTo(15,23); canvas.drawPath(tail,p);
                    if(kind.equals("whatsapp")) { circle(canvas,12,13,1); circle(canvas,20,13,1); }
                    else { circle(canvas,10,14,1); circle(canvas,16,14,1); circle(canvas,22,14,1); }
                    break;
                case "productivity":
                case "study":
                    rounded(canvas,5,4,27,28,3);
                    for(int y=10;y<=22;y+=6){line(canvas,11,y,13,y+2);line(canvas,13,y+2,16,y-2);line(canvas,19,y,24,y);} break;
                case "image":
                    rounded(canvas,3,4,29,28,4); circle(canvas,22,10,2);
                    Path mountain=new Path(); mountain.moveTo(5,24); mountain.lineTo(12,14);
                    mountain.lineTo(17,20); mountain.lineTo(21,16); mountain.lineTo(28,25);
                    canvas.drawPath(mountain,p); break;
                case "files":
                    Path folder=new Path(); folder.moveTo(3,9); folder.lineTo(13,9);
                    folder.lineTo(16,12); folder.lineTo(29,12); folder.lineTo(27,26);
                    folder.lineTo(4,26); folder.close(); canvas.drawPath(folder,p);
                    line(canvas,4,13,28,13); break;
                case "vip":
                    Path hex=new Path(); hex.moveTo(16,3); hex.lineTo(27,9);
                    hex.lineTo(27,22); hex.lineTo(16,29); hex.lineTo(5,22);
                    hex.lineTo(5,9); hex.close(); canvas.drawPath(hex,p);
                    line(canvas,10,11,22,21); line(canvas,22,11,10,21); break;
                case "boost":
                    Path bolt=new Path(); bolt.moveTo(18,3); bolt.lineTo(7,17);
                    bolt.lineTo(14,17); bolt.lineTo(11,29); bolt.lineTo(25,12);
                    bolt.lineTo(18,12); bolt.close(); canvas.drawPath(bolt,p); break;
                case "activity":
                    rounded(canvas,3,3,29,29,6);
                    p.setStyle(Paint.Style.FILL);
                    canvas.drawRoundRect(7,18,10,25,1,1,p);
                    canvas.drawRoundRect(14,12,17,25,1,1,p);
                    canvas.drawRoundRect(21,7,24,25,1,1,p);
                    p.setStyle(Paint.Style.STROKE);
                    line(canvas,6,26,26,26); break;
                case "home":
                    Path roof=new Path(); roof.moveTo(3,15); roof.lineTo(16,4);
                    roof.lineTo(29,15); canvas.drawPath(roof,p);
                    line(canvas,7,14,7,28); line(canvas,25,14,25,28);
                    line(canvas,7,28,25,28); rounded(canvas,13,19,19,28,1); break;
                case "explore":
                    circle(canvas,14,14,9); line(canvas,21,21,29,29); break;
                case "download":
                    line(canvas,16,4,16,21); line(canvas,9,15,16,22); line(canvas,23,15,16,22);
                    line(canvas,5,27,27,27); break;
                case "saved":
                    Path heart=new Path(); heart.moveTo(16,27); heart.cubicTo(12,23,4,17,4,11);
                    heart.cubicTo(4,4,13,3,16,10); heart.cubicTo(20,3,28,4,28,11);
                    heart.cubicTo(28,17,20,23,16,27); canvas.drawPath(heart,p); break;
                case "history":
                    circle(canvas,16,16,12); line(canvas,16,8,16,16);
                    line(canvas,16,16,22,19); line(canvas,5,8,9,8);
                    line(canvas,5,8,5,12); break;
                case "logout":
                    rounded(canvas,4,3,19,29,2); line(canvas,12,16,29,16);
                    line(canvas,23,10,29,16); line(canvas,23,22,29,16); break;
                case "profile": {
                    // Premium dimensional portrait glyph with a soft gradient finish.
                    p.setStyle(Paint.Style.FILL);
                    p.setShader(new LinearGradient(4,3,28,29,
                        new int[]{Color.argb(245,255,190,213),
                                  Color.argb(235,255,104,163),
                                  Color.argb(235,151,42,99)},
                        null,Shader.TileMode.CLAMP));
                    canvas.drawCircle(16,16,14,p);
                    p.setShader(null);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(1.15f);
                    p.setColor(Color.argb(190,255,235,243));
                    circle(canvas,16,16,13.4f);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.argb(55,65,18,42));
                    canvas.drawOval(new RectF(6,20,26,29),p);
                    p.setShader(new LinearGradient(9,8,23,27,
                        new int[]{Color.rgb(255,250,252),Color.rgb(255,221,234),
                                  Color.rgb(255,181,210)},
                        null,Shader.TileMode.CLAMP));
                    circle(canvas,16,11,5.1f);
                    Path shoulders = new Path();
                    shoulders.moveTo(5.2f,26.5f);
                    shoulders.cubicTo(5.8f,20.8f,10.1f,18.4f,16,18.4f);
                    shoulders.cubicTo(21.9f,18.4f,26.2f,20.8f,26.8f,26.5f);
                    shoulders.quadTo(26.9f,28.1f,24.8f,28.1f);
                    shoulders.lineTo(7.2f,28.1f);
                    shoulders.quadTo(5.1f,28.1f,5.2f,26.5f);
                    shoulders.close();
                    canvas.drawPath(shoulders,p);
                    p.setShader(null);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(0.85f);
                    p.setColor(Color.argb(120,255,255,255));
                    canvas.drawArc(new RectF(7,19.2f,25,29),205,130,false,p);
                    p.setStyle(Paint.Style.FILL);
                    break;
                }
                case "settings":
                    circle(canvas,16,16,5);
                    circle(canvas,16,16,11);
                    line(canvas,16,2,16,6); line(canvas,16,26,16,30);
                    line(canvas,2,16,6,16); line(canvas,26,16,30,16);
                    line(canvas,6,6,9,9); line(canvas,23,23,26,26);
                    line(canvas,26,6,23,9); line(canvas,9,23,6,26); break;
                case "info":
                    circle(canvas,16,16,12); circle(canvas,16,10,1);
                    line(canvas,16,14,16,22); break;
                case "telegram":
                    Path plane=new Path(); plane.moveTo(3,15); plane.lineTo(29,4);
                    plane.lineTo(22,28); plane.lineTo(15,19); plane.close(); canvas.drawPath(plane,p);
                    line(canvas,15,19,29,4); break;
                case "channel":
                    rounded(canvas,3,5,29,27,4); line(canvas,9,11,23,11);
                    line(canvas,9,16,23,16); line(canvas,9,21,19,21); break;
                case "tiktok":
                    line(canvas,18,4,18,21); line(canvas,18,7,26,10);
                    canvas.drawOval(new RectF(8,19,18,27),p); break;
                default:
                    circle(canvas,16,16,11); line(canvas,10,16,22,16); line(canvas,16,10,16,22);
            }
            canvas.restore();
        }
        private Path path(float... xy) {
            Path result=new Path(); result.moveTo(xy[0],xy[1]);
            for(int i=2;i<xy.length;i+=2) result.lineTo(xy[i],xy[i+1]);
            result.close(); return result;
        }
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); // Keep every existing app name and text exactly unchanged.
        t.setTextSize(size);
        int rr = Color.red(color), gg = Color.green(color), bb = Color.blue(color);
        int max = Math.max(rr, Math.max(gg, bb));
        int min = Math.min(rr, Math.min(gg, bb));
        double luminance = 0.2126 * rr + 0.7152 * gg + 0.0722 * bb;
        int readable;
        if (max - min > 34) {
            // Keep accents recognizable, but use a deeper rose for readable light-theme text.
            readable = darkMode ? Color.rgb(239, 174, 199) : Color.rgb(158, 57, 99);
        } else if (luminance > 205) {
            readable = darkMode ? Color.rgb(242, 239, 245) : Color.rgb(31, 29, 34);
        } else if (luminance > 115) {
            readable = darkMode ? Color.rgb(178, 173, 185) : Color.rgb(105, 99, 108);
        } else {
            readable = darkMode ? Color.rgb(235, 231, 239) : Color.rgb(39, 35, 42);
        }
        t.setTextColor(readable);
        t.setGravity(Gravity.CENTER_VERTICAL);
        // Clean iOS-inspired system typography: crisp, readable and consistent.
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setLetterSpacing(bold ? 0.006f : 0.001f);
        t.setIncludeFontPadding(false);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void pad(View v, int a, int b, int c, int d) {
        v.setPadding(dp(a), dp(b), dp(c), dp(d));
    }

    private void space(int h) {
        View v = new View(this);
        body.addView(v, lp(1, h));
    }

    private boolean ownerAccessVerified = false;
    private String ownerAccessUid = "";

    private boolean isOwnerAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null && !user.isAnonymous()
                && ownerAccessVerified && user.getUid().equals(ownerAccessUid);
    }

    private void verifyOwnerAccess(boolean openPanel) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            ownerAccessVerified = false;
            ownerAccessUid = "";
            if (openPanel) showIOSMessage( "আগে Google বা Email account দিয়ে Login করো।", Toast.LENGTH_LONG).show();
            return;
        }
        String uid = user.getUid();
        FirebaseFirestore.getInstance().collection("admins").document(uid).get()
            .addOnSuccessListener(doc -> {
                boolean allowed = doc.exists() && Boolean.TRUE.equals(doc.getBoolean("enabled"));
                ownerAccessVerified = allowed;
                ownerAccessUid = allowed ? uid : "";
                if (openPanel) {
                    if (allowed) showPage("Admin Panel");
                    else showIOSMessage( "এই অ্যাকাউন্টে Owner Access চালু নেই। Firebase admins document পরীক্ষা করো।", Toast.LENGTH_LONG).show();
                }
            })
            .addOnFailureListener(error -> {
                ownerAccessVerified = false;
                ownerAccessUid = "";
                android.util.Log.e("OVIX_OWNER", "Owner document read failed", error);
                if (openPanel) {
                    String detail = "Owner check failed (" + error.getClass().getSimpleName()
                            + ", code " + (error instanceof com.google.firebase.firestore.FirebaseFirestoreException
                            ? ((com.google.firebase.firestore.FirebaseFirestoreException) error).getCode().name()
                            : "UNKNOWN") + "). " + String.valueOf(error.getMessage());
                    if (detail.length() > 220) detail = detail.substring(0, 220);
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("Owner Access Error")
                            .setMessage(detail)
                            .setPositiveButton("OK", null)
                            .show();
                }
            });
    }

    private void showPage(String page) { showPage(page, true); }

    private void showPage(String page, boolean rememberCurrent) {
        if (updateRequired) {
            if (updateDialog == null || !updateDialog.isShowing()) {
                showUpdateNotice("", "নতুন সংস্করণ ব্যবহার করতে Telegram চ্যানেল থেকে আপডেট ইনস্টল করো।", DEFAULT_CHANNEL_URL);
            }
            return;
        }
        FirebaseUser activeAccount = FirebaseAuth.getInstance().getCurrentUser();
        if (!"Login".equals(page) && (activeAccount == null || activeAccount.isAnonymous())) {
            page = "Login";
            rememberCurrent = false;
            pageHistory.clear();
        }
        if (rememberCurrent && currentPage != null && !currentPage.equals(page)) {
            pageHistory.add(currentPage);
            if (pageHistory.size() > 24) pageHistory.remove(0);
        }
        if (directMessagesListener != null) { directMessagesListener.remove(); directMessagesListener = null; }
        if (communityChatListener != null) { communityChatListener.remove(); communityChatListener = null; }
        if ("Admin Panel".equals(page) && !isOwnerAccount()) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            showIOSMessage( "Owner access required", Toast.LENGTH_SHORT).show();
            showPage(user == null || user.isAnonymous() ? "Login" : "Home");
            return;
        }
        currentPage = page;
        activeFilter = "All";
        searchableCards.clear();
        searchableText.clear();

        root = column();
        if (liquidBackdrop == null) liquidBackdrop = new LiquidBackdropDrawable();
        root.setBackgroundColor(Color.TRANSPARENT);

        // Home already draws its own OVI X brand row; avoid a duplicate,
        // overlapping title bar on the Home screen.
        if (!page.equals("Login") && !page.equals("Home")) {
            LinearLayout header = row();
            pad(header, 14, 8, 14, 8);
            header.setBackground(gradient(18, Color.rgb(31, 57, 56),
                Color.rgb(12, 24, 29)));
            header.setElevation(dp(5));
            TextView back = text(page.equals("Home") ? "☰" : "‹", 27, WHITE, true);
            back.setGravity(Gravity.CENTER);
            header.addView(back, lp(42, 44));
            back.setOnClickListener(v -> {
                if (!page.equals("Home")) {
                    navigateBack();
                    return;
                }
                PopupMenu navMenu = new PopupMenu(this, back);
                String[] destinations = {"Home", "Game Mode", "Smart Auto Optimizer", "Device Diagnostics", "Free Fire UID Checker", "Games", "Apps",
                    "Online", "Reels", "Videos & Music", "Community", "Messenger", "Files",
                    "Education", "Marketplace", "Connection Check", "How to Use", "Support",
                    "Saved Items", "Recent Activity", "VIP Zone", "Wallet", "Downloads",
                    "Video & Editing", "Photo & Design", "Music & Audio",
                    "Social & Communication", "Productivity", "Wallpapers & Themes",
                    "Books & PDF", "Admission & Study", "Activity", "Smart Notes",
                    "Smart Planner", "Community Board", "Phone Control Center", "Device Health Center", "Smart App Manager", "Network Analyzer", "Game Dashboard", "Personalization Studio", "Notification Center", "Smart File Center", "Profile", "Settings"};
                for (String destination : destinations) {
                    navMenu.getMenu().add(destination).setOnMenuItemClickListener(item -> {
                        showPage(item.getTitle().toString());
                        return true;
                    });
                }
                navMenu.show();
            });
            LinearLayout titleBox = column();
            String pageTitle = page.equals("Messenger") ? "OVI X MESSENGER" : page.equals("Community") ? "OVI X COMMUNITY" : page;
            TextView title = text(page.equals("Home") ? "OVI X APP" : pageTitle, 19, WHITE, true);
            titleBox.addView(title);
            if (page.equals("Home")) titleBox.addView(text("Your Digital World", 10, MUTED, false));
            header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1));
            {
                TextView action = text(page.equals("Home") ? "ADMIN  ↗" : "↻", 12, WHITE, true);
                action.setGravity(Gravity.CENTER);
                action.setBackground(shape(Color.rgb(229, 190, 211), Color.rgb(185, 126, 159), 16));
                action.setTextColor(Color.rgb(43, 24, 39));
                header.addView(action, lp(page.equals("Home") ? 78 : 40, 40));
                action.setOnClickListener(v -> {
                    if (page.equals("Home")) verifyOwnerAccess(true);
                    else showPage(page);
                });
            }
            LinearLayout.LayoutParams headerParams = lp(-1, 58);
            headerParams.setMargins(dp(10), dp(11), dp(10), dp(5));
            root.addView(header, headerParams);
        }

        // Keep the OVI X identity pinned at the very top on Home.
        if (page.equals("Home")) {
            LinearLayout homeTop = row();
            homeTop.setGravity(Gravity.CENTER_VERTICAL);
            pad(homeTop, 14, 3, 14, 3);
            TextView brandMark = text("X", 29, PURPLE, true);
            brandMark.setGravity(Gravity.CENTER);
            homeTop.addView(brandMark, lp(38, 42));
            LinearLayout brandTitle = column();
            brandTitle.addView(text("OVI X OFFICIAL 〘VIP〙", 16, WHITE, true));
            brandTitle.addView(text("YOUR DIGITAL WORLD", 8, MUTED, true));
            homeTop.addView(brandTitle, new LinearLayout.LayoutParams(0, -2, 1));
            ImageView game = makeGameAnimeAvatar(7, 36);
            homeTop.addView(game, lp(40, 40));
            game.setOnClickListener(v -> showPage("Game Mode"));
            LinearLayout.LayoutParams topParams = lp(-1, 48);
            topParams.setMargins(dp(8), dp(1), dp(8), dp(2));
            root.addView(homeTop, topParams);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        final float[] swipeStart = new float[2];
        scroll.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                swipeStart[0] = event.getX();
                swipeStart[1] = event.getY();
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                float dx = event.getX() - swipeStart[0];
                float dy = event.getY() - swipeStart[1];
                if (Math.abs(dx) > dp(105) && Math.abs(dx) > Math.abs(dy) * 1.45f) {
                    String[] tabs = {"Home", "Explore", "Marketplace", "Downloads", "Saved", "Profile"};
                    int index = 0;
                    for (int i = 0; i < tabs.length; i++) {
                        if (tabs[i].equals(currentPage)
                                || (tabs[i].equals("Explore") && ("Online".equals(currentPage)
                                || "Games".equals(currentPage) || "Apps".equals(currentPage)))
                                || (tabs[i].equals("Downloads") && "Files".equals(currentPage))
                                || (tabs[i].equals("Saved") && "Saved Items".equals(currentPage))) {
                            index = i;
                            break;
                        }
                    }
                    int next = dx < 0 ? Math.min(tabs.length - 1, index + 1)
                                      : Math.max(0, index - 1);
                    if (next != index) showPage(tabs[next]);
                }
            }
            return false;
        });
        body = column();
        pad(body, 12, 2, 12, 16);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        switch (page) {
            case "Home": buildHome(); break;
            case "Explore": buildExplore(); break;
            case "Root & Shizuku Center": buildRootShizukuCenter(); break;
            case "Game Mode": case "Boost": buildGameMode(); break;
            case "Smart Auto Optimizer": buildSmartAutoOptimizer(); break;
            case "Device Diagnostics": buildDeviceDiagnostics(); break;
            case "Free Fire UID Checker": buildFreeFireUidChecker(); break;
            case "Activity": buildActivityDashboard(); break;
            case "Smart Notes": buildSmartNotes(); break;
            case "Smart Planner": buildSmartPlanner(); break;
            case "Community Board": buildCommunityBoard(); break;
            case "Phone Control Center": buildPhoneControlCenter(); break;
            case "Device Health Center": buildDeviceHealthCenter(); break;
            case "Smart App Manager": buildSmartAppManager(); break;
            case "Network Analyzer": buildNetworkAnalyzer(); break;
            case "Game Dashboard": buildGameDashboard(); break;
            case "Personalization Studio": buildPersonalizationStudio(); break;
            case "Notification Center": buildNotificationCenter(); break;
            case "Smart File Center": buildSmartFileCenter(); break;
            case "App History": buildAppHistoryPage(); break;
            case "Reels": buildReels(); break;
            case "Videos & Music": buildVideosMusic(); break;
            case "Game Shop": case "Games": buildCatalog("Games"); break;
            case "Support": buildSupport(); break;
            
            case "Community": buildCommunity(); break;
            case "Messenger": buildMessenger(); break;
            case "Apps": buildCatalog("Apps"); break;
            case "Files": case "Digital Files": buildFiles(); break;
            case "Profile": buildProfile(); break;
            case "Settings": buildSettings(); break;
            case "Education": buildEducation(); break;
            case "Books & PDF": buildEducation("Books"); break;
            case "Admission & Study": buildEducation("School"); break;
            case "Online": case "Tools": buildOnline(); break;
            case "Video & Editing": buildOnline("Video"); break;
            case "Photo & Design": buildOnline("Design"); break;
            case "Music & Audio": buildOnline("Music"); break;
            case "Social & Communication": buildOnline("Social"); break;
            case "Productivity": buildOnline("Productivity"); break;
            case "Wallpapers & Themes": buildOnline("Wallpapers"); break;
            case "VIP Zone": buildVipZone(); break;
            case "Marketplace": buildMarketplace(); break;
            case "How to Use": buildGuide(); break;
            case "Connection Check": buildConnectionCheck(); break;
            case "bKash Payment": buildBkashPayment(); break;
            case "My Account": buildProfile(); break;
            case "Wallet": buildBkashPayment(); break;
            case "Downloads": buildFiles(); break;
            case "Saved": buildSavedItems(false); break;
            case "Admin Panel": buildAdmin(); break;
            case "Saved Items": buildSavedItems(false); break;
            case "Recent Activity": buildSavedItems(true); break;
            case "Login": buildLogin(); break;
            default: buildHome();
        }

        if (!page.equals("Login")) buildBottom();
        attachClickSounds(root);
        boolean reduceMotion = localPrefs().getBoolean("reduce_motion", false);
        root.setAlpha(reduceMotion ? 1f : 0f);
        root.setTranslationY(reduceMotion ? 0f : dp(9));
        root.setScaleX(reduceMotion ? 1f : 0.992f);
        root.setScaleY(reduceMotion ? 1f : 0.992f);
        root.setRotationX(0f);
        // Keep one app shell and one video surface alive while pages change.
        // Only the page content is replaced, so the Anime video never restarts on navigation.
        if (pageContainer == null) {
            pageContainer = new FrameLayout(this);
            pageContainer.setBackgroundColor(BG);
            addAppAnimeBackdrop(pageContainer);
            setContentView(pageContainer);
        } else {
            View previousPage = pageContainer.findViewWithTag("ovix_page_content");
            if (previousPage != null) pageContainer.removeView(previousPage);
        }
        root.setTag("ovix_page_content");
        pageContainer.addView(root, new FrameLayout.LayoutParams(-1, -1));
        if (!reduceMotion) {
            root.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setDuration(265L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.35f))
                .start();
        }
    }


    // Practical Android utilities. Every system change is initiated by the user and
    // uses Android's supported APIs/settings screens.
    private void utilityAction(String title, String detail, String action, Runnable run) {
        LinearLayout card = row();
        card.setGravity(Gravity.CENTER_VERTICAL);
        pad(card, 13, 11, 13, 11);
        card.setBackground(shape(PANEL, PURPLE2, 16));
        LinearLayout info = column();
        info.addView(text(title, 13, WHITE, true));
        TextView sub = text(detail, 10, MUTED, false);
        LinearLayout.LayoutParams sp = lp(-1, -2);
        sp.topMargin = dp(3);
        info.addView(sub, sp);
        card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        TextView button = text(action + "  ›", 10, PURPLE, true);
        button.setGravity(Gravity.CENTER);
        card.addView(button, lp(76, 36));
        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(8);
        body.addView(card, cp);
        card.setOnClickListener(v -> { animatePress(card); if (run != null) run.run(); });
    }

    private void openWallpaperPicker() {
        try { startActivity(new Intent(Intent.ACTION_SET_WALLPAPER)); }
        catch (Exception e) { showIOSMessage("Wallpaper picker খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void openAndroidSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { showIOSMessage("এই Settings পেজটি খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void buildPhoneControlCenter() {
        banner("PHONE CONTROL CENTER", "ফোনের সাধারণ সেটিংস দ্রুত নিয়ন্ত্রণ করো", "REFRESH",
                () -> showPage("Phone Control Center", false));
        section("DISPLAY BRIGHTNESS", "SYSTEM SETTINGS", () -> openAndroidSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS));
        int brightness = 128;
        try { brightness = android.provider.Settings.System.getInt(getContentResolver(),
                android.provider.Settings.System.SCREEN_BRIGHTNESS, 128); } catch (Exception ignored) {}
        TextView brightnessValue = text("বর্তমান: " + brightness + " / 255", 11, MUTED, false);
        body.addView(brightnessValue);
        SeekBar brightnessBar = new SeekBar(this);
        brightnessBar.setMax(255);
        brightnessBar.setProgress(Math.max(0, Math.min(255, brightness)));
        body.addView(brightnessBar, lp(-1, 42));
        brightnessBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int value, boolean fromUser) {
                brightnessValue.setText("নির্বাচিত: " + value + " / 255");
            }
            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (android.provider.Settings.System.canWrite(MainActivity.this)) {
                    try {
                        android.provider.Settings.System.putInt(getContentResolver(),
                                android.provider.Settings.System.SCREEN_BRIGHTNESS, seekBar.getProgress());
                        showIOSMessage("Brightness পরিবর্তন হয়েছে", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) { showIOSMessage("Brightness পরিবর্তন করা যায়নি", Toast.LENGTH_SHORT).show(); }
                } else {
                    showIOSMessage("Brightness নিয়ন্ত্রণের অনুমতি প্রয়োজন", Toast.LENGTH_LONG).show();
                    try {
                        Intent i = new Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    } catch (Exception ignored) {}
                }
            }
        });
        section("SOUND", null, null);
        android.media.AudioManager audio = (android.media.AudioManager)getSystemService(AUDIO_SERVICE);
        int maxVolume = audio == null ? 15 : Math.max(1, audio.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC));
        int currentVolume = audio == null ? 0 : audio.getStreamVolume(android.media.AudioManager.STREAM_MUSIC);
        TextView volumeValue = text("Media volume: " + currentVolume + " / " + maxVolume, 11, MUTED, false);
        body.addView(volumeValue);
        SeekBar volumeBar = new SeekBar(this);
        volumeBar.setMax(maxVolume); volumeBar.setProgress(currentVolume);
        body.addView(volumeBar, lp(-1, 42));
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int value, boolean user) { volumeValue.setText("Media volume: " + value + " / " + maxVolume); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {
                if (audio != null) audio.setStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                        b.getProgress(), 0);
            }
        });
        section("QUICK SETTINGS", null, null);
        utilityAction("Flashlight", "Android camera permission may be requested", "TOGGLE", () -> togglePhoneFlashlight());
        utilityAction("Wi-Fi settings", "নেটওয়ার্ক নির্বাচন ও সংযোগ পরিচালনা", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_WIFI_SETTINGS));
        utilityAction("Bluetooth settings", "ডিভাইস pair ও connection পরিচালনা", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
        utilityAction("Rotation & display", "Auto-rotate সহ display settings", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS));
        usageSummaryCard("ANDROID SECURITY", "সিস্টেমের অনুমতি ছাড়া কোনো গোপন নিয়ন্ত্রণ নয়",
                "Wi-Fi/Bluetooth toggle-এর মতো কিছু কাজ Android নিজস্ব Settings-এ সম্পন্ন করতে দেয়।");
    }

    private void togglePhoneFlashlight() {
        if (android.os.Build.VERSION.SDK_INT < 23) {
            showIOSMessage("এই Android সংস্করণে Flashlight API নেই", Toast.LENGTH_SHORT).show(); return;
        }
        if (checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, 9311); return;
        }
        try {
            android.hardware.camera2.CameraManager cm =
                    (android.hardware.camera2.CameraManager)getSystemService(CAMERA_SERVICE);
            String[] ids = cm.getCameraIdList();
            for (String id : ids) {
                android.hardware.camera2.CameraCharacteristics c = cm.getCameraCharacteristics(id);
                Boolean flash = c.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer facing = c.get(android.hardware.camera2.CameraCharacteristics.LENS_FACING);
                if (Boolean.TRUE.equals(flash) && facing != null
                        && facing == android.hardware.camera2.CameraCharacteristics.LENS_FACING_BACK) {
                    boolean next = !localPrefs().getBoolean("ovix_flashlight_on", false);
                    cm.setTorchMode(id, next);
                    localPrefs().edit().putBoolean("ovix_flashlight_on", next).apply();
                    showIOSMessage(next ? "Flashlight চালু" : "Flashlight বন্ধ", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            showIOSMessage("Flashlight পাওয়া যায়নি", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            showIOSMessage("Flashlight চালু করা যায়নি", Toast.LENGTH_SHORT).show();
        }
    }

    private void buildExplore() {
        banner("OVI X EXPLORE", "বাস্তব ফোন টুলস, গেমিং ও দৈনন্দিন সুবিধা এক জায়গায়", "REFRESH",
                () -> showPage("Explore", false));
        addSearch("ফিচার খুঁজুন...");
        section("PHONE & DEVICE", "ডিভাইস টুলস", null);
        utilityAction("Phone Control Center", "Brightness, volume ও Android settings", "OPEN",
                () -> showPage("Phone Control Center"));
        utilityAction("Device Health Center", "Battery, storage, memory ও device diagnostics", "OPEN",
                () -> showPage("Device Health Center"));
        utilityAction("Root & Shizuku Center", "Root status, supported kernel controls ও safe restore", "OPEN",
                () -> showPage("Root & Shizuku Center"));
        utilityAction("Smart App Manager", "ইনস্টল করা অ্যাপ খোঁজা, চালু ও App Info", "OPEN",
                () -> showPage("Smart App Manager"));
        utilityAction("Network Analyzer", "Connection status, local IP ও reachability test", "OPEN",
                () -> showPage("Network Analyzer"));
        section("GAMING", "গেমিং টুলস", null);
        utilityAction("Game Dashboard", "Game library, Game Mode ও session activity", "OPEN",
                () -> showPage("Game Dashboard"));
        utilityAction("Game Mode", "বিদ্যমান Game Mode ও floating panel", "OPEN",
                () -> showPage("Game Mode"));
        section("PRODUCTIVITY", "দৈনন্দিন কাজ", null);
        utilityAction("Smart Notes", "নিজের নোট সংরক্ষণ ও সম্পাদনা", "OPEN", () -> showPage("Smart Notes"));
        utilityAction("Smart Planner", "কাজ যোগ, সম্পাদনা ও সম্পন্ন করা", "OPEN", () -> showPage("Smart Planner"));
        utilityAction("Smart File Center", "Android document picker দিয়ে ফাইল বাছাই", "OPEN",
                () -> showPage("Smart File Center"));
        section("COMMUNITY & PERSONALIZATION", null, null);
        utilityAction("Community Board", "অনুমোদিত public member profiles", "OPEN",
                () -> showPage("Community Board"));
        utilityAction("Personalization Studio", "Light/dark theme, wallpaper settings ও Reduce Motion", "OPEN",
                () -> showPage("Personalization Studio"));
        utilityAction("Notification Center", "প্রকাশিত ঘোষণা ও update তথ্য", "OPEN",
                () -> showPage("Notification Center"));
        usageSummaryCard("REAL FEATURE POLICY", "কোনো fake booster নয়",
                "যে কাজ Android, Root বা Shizuku অনুমতি ছাড়া সম্ভব নয়, সেটি অনুমতি ছাড়া চালু দেখানো হবে না।");
    }

    private void buildRootShizukuCenter() {
        banner("ROOT & SHIZUKU CENTER", "ডিভাইস সমর্থন করলে সীমিত ও reversible system controls", "RECHECK",
                () -> showPage("Root & Shizuku Center", false));
        TextView access = text("Root access পরীক্ষা হচ্ছে…", 12, MUTED, false);
        body.addView(access, lp(-1, 42));
        usageSummaryCard("SAFETY", "Thermal limit ও CPU/GPU frequency অপরিবর্তিত",
                "এই প্যানেল overclock, thermal protection বন্ধ বা game/anti-cheat পরিবর্তন করে না।");
        utilityAction("Root access status", "su অনুমতি পাওয়া গেলে UID 0 যাচাই হবে", "CHECK", () -> {
            access.setText("Root access পরীক্ষা হচ্ছে…");
            new Thread(() -> {
                boolean ok = new RootPerformanceController(getApplicationContext()).hasRootAccess();
                runOnUiThread(() -> access.setText(ok ? "ROOT: অনুমতি পাওয়া গেছে" :
                        "ROOT: পাওয়া যায়নি বা অনুমতি দেওয়া হয়নি"));
            }).start();
        });
        utilityAction("Kernel governor support", "শুধু kernel যে governor node প্রকাশ করে সেগুলো গণনা", "SCAN", () -> {
            access.setText("Kernel support পরীক্ষা হচ্ছে…");
            new Thread(() -> {
                RootPerformanceController ctl = new RootPerformanceController(getApplicationContext());
                String result = ctl.getGovernorSupportSummary();
                runOnUiThread(() -> access.setText("Kernel support: " + result));
            }).start();
        });
        utilityAction("Safe adaptive profile", "অতিরিক্ত গরম বা low-memory হলে সমর্থিত power-saving governor", "APPLY", () -> {
            new Thread(() -> {
                RootPerformanceController ctl = new RootPerformanceController(getApplicationContext());
                android.content.Intent battery = registerReceiver(null,
                        new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
                int temp = battery == null ? 0 : battery.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, 0);
                int thermal = 0;
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    try { thermal = getSystemService(android.os.PowerManager.class).getCurrentThermalStatus(); }
                    catch (Exception ignored) {}
                }
                android.app.ActivityManager.MemoryInfo memory = new android.app.ActivityManager.MemoryInfo();
                ((android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(memory);
                int changed = ctl.applySmartAdaptiveProfile(memory.lowMemory, thermal, temp);
                runOnUiThread(() -> showIOSMessage(changed > 0
                        ? "সমর্থিত safe profile প্রয়োগ হয়েছে: " + changed
                        : "পরিবর্তনের প্রয়োজন নেই বা kernel support নেই", Toast.LENGTH_LONG).show());
            }).start();
        });
        utilityAction("Restore saved governor values", "এই অ্যাপ আগে যে মান সংরক্ষণ করেছে সেগুলো ফিরিয়ে দাও", "RESTORE", () -> {
            new Thread(() -> {
                int restored = new RootPerformanceController(getApplicationContext()).restoreOriginal();
                runOnUiThread(() -> showIOSMessage("Restored: " + restored, Toast.LENGTH_LONG).show());
            }).start();
        });
        utilityAction("Shizuku permission", "Shizuku service-এর অনুমতি ও অবস্থা Android-এর মাধ্যমে যাচাই", "OPEN",
                () -> {
                    try { startActivity(new Intent("moe.shizuku.manager.action.MANAGER")); }
                    catch (Exception e) { showIOSMessage("Shizuku Manager ইনস্টল/চালু নেই", Toast.LENGTH_LONG).show(); }
                });
        usageSummaryCard("DEVICE COMPATIBILITY", "সব ফোনে সব control থাকবে না",
                "Root prompt প্রথমবার এলে শুধু বিশ্বস্ত OVI X build-এর জন্য অনুমতি দেবে। Kernel node না থাকলে কোনো governor পরিবর্তন হবে না।");
    }

    private void buildDeviceHealthCenter() {
        // Reuse the existing diagnostics implementation so health readings stay consistent.
        buildDeviceDiagnostics();
        usageSummaryCard("PROCESSOR", android.os.Build.HARDWARE,
                android.os.Build.SUPPORTED_ABIS == null ? "CPU architecture unavailable"
                        : android.os.Build.SUPPORTED_ABIS[0] + " • " + Runtime.getRuntime().availableProcessors() + " logical cores");
        usageSummaryCard("ANDROID BUILD", android.os.Build.DISPLAY,
                android.os.Build.VERSION.RELEASE + " • SDK " + android.os.Build.VERSION.SDK_INT);
    }

    private void buildSmartAppManager() {
        banner("SMART APP MANAGER", "ইনস্টল করা অ্যাপ খুঁজে খোলো ও Android App Info দেখো", "REFRESH",
                () -> showPage("Smart App Manager", false));
        addSearch("অ্যাপের নাম লিখে খুঁজো...");
        utilityAction("App permissions & defaults", "Android-এর মূল app settings", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));
        List<ApplicationInfo> apps = new ArrayList<>();
        try {
            apps.addAll(getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA));
            java.util.Collections.sort(apps, (a,b) -> {
                String an = getPackageManager().getApplicationLabel(a).toString();
                String bn = getPackageManager().getApplicationLabel(b).toString();
                return an.compareToIgnoreCase(bn);
            });
        } catch (Exception e) {
            usageSummaryCard("APP LIST", "তালিকা পাওয়া যায়নি", "Android App Settings থেকে অ্যাপ পরিচালনা করো।");
            return;
        }
        section("INSTALLED APPS", apps.size() + " APPS", null);
        int shown = 0;
        for (ApplicationInfo app : apps) {
            if (app == null || getPackageName().equals(app.packageName)) continue;
            String name;
            try { name = getPackageManager().getApplicationLabel(app).toString(); }
            catch (Exception e) { name = app.packageName; }
            final String packageName = app.packageName;
            LinearLayout card = row(); card.setGravity(Gravity.CENTER_VERTICAL);
            pad(card, 9, 8, 9, 8); card.setBackground(shape(PANEL, 0, 13));
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(getPackageManager().getApplicationIcon(app)); } catch (Exception ignored) {}
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(icon, lp(38, 38));
            LinearLayout details = column();
            LinearLayout.LayoutParams dpv = new LinearLayout.LayoutParams(0, -2, 1);
            dpv.leftMargin = dp(10);
            details.addView(text(name, 12, WHITE, true));
            details.addView(text(packageName, 8, MUTED, false));
            card.addView(details, dpv);
            TextView info = text("INFO", 9, PURPLE, true); info.setGravity(Gravity.CENTER);
            card.addView(info, lp(48, 34));
            LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(5); body.addView(card, cp);
            addSearchable(card, name + " " + packageName);
            card.setOnClickListener(v -> {
                try { Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (launch != null) startActivity(launch);
                    else openAppInfo(packageName);
                } catch (Exception e) { openAppInfo(packageName); }
            });
            info.setOnClickListener(v -> openAppInfo(packageName));
            shown++;
            if (shown >= 120) break;
        }
        usageSummaryCard("PRIVACY", "শুধু অ্যাপের নাম ও আইকন",
                "এই প্যানেল অন্য অ্যাপের private data, message বা password পড়তে পারে না।");
    }

    private void openAppInfo(String packageName) {
        try { Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + packageName)); startActivity(i); }
        catch (Exception e) { showIOSMessage("App Info খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void buildNetworkAnalyzer() {
        banner("NETWORK ANALYZER", "বর্তমান সংযোগের অবস্থা পরীক্ষা করো", "RECHECK",
                () -> showPage("Network Analyzer", false));
        android.net.ConnectivityManager cm =
                (android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        android.net.Network active = cm == null ? null : cm.getActiveNetwork();
        android.net.NetworkCapabilities caps = active == null || cm == null ? null : cm.getNetworkCapabilities(active);
        boolean connected = caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
        String transport = "No active connection";
        if (caps != null) {
            if (caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) transport = "Wi-Fi";
            else if (caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)) transport = "Mobile data";
            else if (caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)) transport = "Ethernet";
            else if (caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)) transport = "VPN";
            else transport = "Connected";
        }
        usageSummaryCard("CONNECTION STATUS", connected ? "Connected" : "Not connected",
                transport + (caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                        ? " • Internet validated" : " • Internet not verified"));
        String address = "Not available";
        try {
            android.net.LinkProperties lpv = cm == null || active == null ? null : cm.getLinkProperties(active);
            if (lpv != null) for (java.net.InetAddress ip : lpv.getLinkAddresses().stream()
                    .map(android.net.LinkAddress::getAddress).collect(java.util.stream.Collectors.toList())) {
                if (!ip.isLoopbackAddress()) { address = ip.getHostAddress(); break; }
            }
        } catch (Exception ignored) {}
        usageSummaryCard("LOCAL IP ADDRESS", address, "লোকাল নেটওয়ার্কের ঠিকানা; public IP নয়।");
        utilityAction("Wi-Fi & mobile network", "সংযোগ ও data settings", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_WIRELESS_SETTINGS));
        utilityAction("VPN settings", "VPN connection পরিচালনা", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_VPN_SETTINGS));
        TextView test = text("RUN INTERNET REACHABILITY TEST", 12, WHITE, true);
        test.setGravity(Gravity.CENTER); test.setBackground(gradient(18, Color.rgb(85,55,130), Color.rgb(42,35,76)));
        body.addView(test, lp(-1, 48));
        test.setOnClickListener(v -> {
            test.setText("TESTING…");
            new Thread(() -> {
                long start = android.os.SystemClock.elapsedRealtime();
                String result;
                java.net.HttpURLConnection connection = null;
                try {
                    connection = (java.net.HttpURLConnection)new URL("https://connectivitycheck.gstatic.com/generate_204").openConnection();
                    connection.setConnectTimeout(5000); connection.setReadTimeout(5000);
                    connection.setUseCaches(false);
                    int code = connection.getResponseCode();
                    long ms = android.os.SystemClock.elapsedRealtime() - start;
                    result = (code == 204 || (code >= 200 && code < 400))
                            ? "Reachability OK • " + ms + " ms" : "Server response: " + code;
                } catch (Exception e) { result = "Test failed • Internet/server unavailable"; }
                finally { if (connection != null) connection.disconnect(); }
                final String finalResult = result;
                runOnUiThread(() -> { if (test.getParent() != null) test.setText(finalResult); });
            }).start();
        });
        usageSummaryCard("TEST NOTE", "Latency is not a full speed test",
                "এই পরীক্ষা শুধু একটি HTTPS endpoint-এ পৌঁছানো যাচ্ছে কি না ও আনুমানিক response time দেখায়।");
    }

    private void buildGameDashboard() {
        banner("GAME DASHBOARD", "গেম ও device tools এক জায়গায়", "REFRESH",
                () -> showPage("Game Dashboard", false));
        utilityAction("Game Mode", "বিদ্যমান OVI X Game Mode controls", "OPEN", () -> showPage("Game Mode"));
        utilityAction("Game library", "ইনস্টল করা ও তালিকাভুক্ত গেম", "OPEN", () -> showPage("Games"));
        utilityAction("Device health", "Battery, RAM, storage ও thermal status", "OPEN", () -> showPage("Device Health Center"));
        utilityAction("Game session activity", "Android Usage Access থাকলে usage report", "OPEN", () -> showPage("Activity"));
        utilityAction("Floating Game Panel", "বিদ্যমান floating controls", "OPEN", () -> showPage("Game Mode"));
        usageSummaryCard("PERFORMANCE INFO", "শুধু Android-প্রদত্ত তথ্য",
                "FPS/MPS সব ফোনে third-party app থেকে নির্ভরযোগ্যভাবে পাওয়া যায় না; কোনো game file বা anti-cheat পরিবর্তন করা হয় না।");
    }

    private void buildPersonalizationStudio() {
        banner("PERSONALIZATION STUDIO", "অ্যাপের থিম ও motion পছন্দমতো সাজাও", "REFRESH",
                () -> showPage("Personalization Studio", false));
        section("COLOR APPEARANCE", null, null);
        LinearLayout themes = row();
        String[] names = {"☀  LIGHT", "☾  DARK"};
        for (int i=0;i<2;i++) {
            final boolean dark = i == 1;
            LinearLayout option = column(); option.setGravity(Gravity.CENTER);
            pad(option, 12, 15, 12, 15);
            option.setBackground(shape(darkMode == dark ? PANEL2 : PANEL, darkMode == dark ? PURPLE2 : 0, 15));
            option.addView(text(names[i], 12, WHITE, true));
            option.addView(text(darkMode == dark ? "ACTIVE" : "TAP TO APPLY", 8, MUTED, false));
            LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(0, -2, 1);
            op.setMargins(dp(3),0,dp(3),0); themes.addView(option, op);
            option.setOnClickListener(v -> setDarkMode(dark));
        }
        body.addView(themes);
        section("MOTION", null, null);
        boolean reduced = localPrefs().getBoolean("reduce_motion", false);
        Switch reduce = new Switch(this); reduce.setText("Reduce motion"); reduce.setTextColor(WHITE);
        reduce.setChecked(reduced);
        body.addView(reduce, lp(-1, 48));
        reduce.setOnCheckedChangeListener((button, checked) -> {
            localPrefs().edit().putBoolean("reduce_motion", checked).apply();
            showIOSMessage(checked ? "কম অ্যানিমেশন চালু" : "স্বাভাবিক অ্যানিমেশন চালু", Toast.LENGTH_SHORT).show();
        });
        utilityAction("Wallpaper settings", "ডিভাইসের wallpaper picker/settings", "OPEN",
                () -> openWallpaperPicker());
        utilityAction("Display settings", "Font size, display size ও refresh rate", "OPEN",
                () -> openAndroidSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS));
        usageSummaryCard("PREVIEW", "পরিবর্তন সঙ্গে সঙ্গে সংরক্ষিত",
                "থিম ও Reduce Motion সেটিংস এই ফোনে local preference হিসেবে রাখা হয়।");
    }

    private void buildNotificationCenter() {
        banner("NOTIFICATION CENTER", "OVI X-এর প্রকাশিত ঘোষণা ও update তথ্য", "REFRESH",
                () -> showPage("Notification Center", false));
        utilityAction("Check app update", "প্রকাশিত version metadata আবার পরীক্ষা করো", "CHECK",
                () -> { checkForUpdateNotice(); showIOSMessage("Update check শুরু হয়েছে", Toast.LENGTH_SHORT).show(); });
        section("LATEST ANNOUNCEMENTS", null, null);
        TextView loading = text("ঘোষণা লোড হচ্ছে…", 11, MUTED, false);
        body.addView(loading, lp(-1, 44));
        FirebaseFirestore.getInstance().collection("notices")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(50).get()
                .addOnSuccessListener(snapshot -> {
                    if (!"Notification Center".equals(currentPage) || loading.getParent() == null) return;
                    body.removeView(loading);
                    if (snapshot.isEmpty()) {
                        usageSummaryCard("NO ANNOUNCEMENTS", "এখনো কোনো ঘোষণা নেই",
                                "Admin নতুন notice প্রকাশ করলে এখানে দেখা যাবে।");
                        return;
                    }
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                        String title = doc.getString("title");
                        String message = doc.getString("message");
                        if (title == null || title.trim().isEmpty()) title = "OVI X Notice";
                        if (message == null) message = doc.getString("description");
                        if (message == null) message = "";
                        usageSummaryCard("ANNOUNCEMENT", title, message);
                    }
                })
                .addOnFailureListener(error -> {
                    if (loading.getParent() != null) loading.setText("ঘোষণা পাওয়া যায়নি • Internet / Firestore access পরীক্ষা করো।");
                });
        usageSummaryCard("PRIVACY", "এখানে শুধু প্রকাশিত public notice",
                "ব্যক্তিগত notification বা অন্য অ্যাপের message পড়া হয় না।");
    }

    private void pickLocalFiles(String mime, String title) {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(mime);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(i, 9412);
        } catch (Exception e) { showIOSMessage(title + " picker খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void buildSmartFileCenter() {
        banner("SMART FILE CENTER", "ফোনের ছবি, ভিডিও, অডিও ও ডকুমেন্ট বেছে নাও", "REFRESH",
                () -> showPage("Smart File Center", false));
        utilityAction("Photos & images", "Android photo picker / document provider", "BROWSE",
                () -> pickLocalFiles("image/*", "Photo"));
        utilityAction("Videos", "ডিভাইসের video files বেছে নাও", "BROWSE",
                () -> pickLocalFiles("video/*", "Video"));
        utilityAction("Audio", "Music ও audio files বেছে নাও", "BROWSE",
                () -> pickLocalFiles("audio/*", "Audio"));
        utilityAction("Documents", "PDF, DOC ও অন্যান্য ফাইল", "BROWSE",
                () -> pickLocalFiles("*/*", "Document"));
        utilityAction("OVI X published files", "অ্যাপের প্রকাশিত download তালিকা", "OPEN",
                () -> showPage("Files"));
        utilityAction("System downloads", "Android Downloads screen", "OPEN",
                () -> { try { startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)); }
                    catch (Exception e) { showIOSMessage("Downloads খোলা যায়নি", Toast.LENGTH_SHORT).show(); } });
        usageSummaryCard("FILE ACCESS", "তুমি নিজে যে ফাইল বেছে নেবে",
                "Android file picker-এর মাধ্যমে নির্বাচিত ফাইলেই access থাকে; অন্য ফাইল গোপনে scan করা হয় না।");
    }

    private void addImageBanner(int resId, int height) {
        ImageView image = new ImageView(this);
        image.setImageResource(resId);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(PANEL2, PURPLE, 18));
        image.setClipToOutline(true);
        LinearLayout.LayoutParams p = lp(-1, height);
        p.bottomMargin = dp(12);
        body.addView(image, p);
    }

    private void banner(String title, String subtitle, String button, Runnable action) {
        LinearLayout box = column();
        pad(box, 16, 15, 16, 15);
        box.setBackground(gradient(20, Color.rgb(174, 105, 137),
            Color.rgb(111, 66, 91), Color.rgb(35, 27, 38)));
        box.setElevation(dp(7));
        box.addView(text(title, 21, WHITE, true));
        TextView sub = text(subtitle, 12, MUTED, false);
        LinearLayout.LayoutParams sp = lp(-1, -2);
        sp.topMargin = dp(4);
        box.addView(sub, sp);
        TextView btn = text(button + "   ›", 12, WHITE, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(shape(PURPLE2, 0, 18));
        LinearLayout.LayoutParams bp = lp(132, 36);
        bp.topMargin = dp(12);
        box.addView(btn, bp);
        btn.setOnClickListener(v -> { if (action != null) action.run(); });
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(12);
        body.addView(box, p);
    }

    private void section(String title, String action, Runnable click) {
        LinearLayout r = row();
        TextView a = text(title, 16, WHITE, true);
        r.addView(a, new LinearLayout.LayoutParams(0, dp(40), 1));
        if (action != null && !action.trim().isEmpty()) {
            TextView b = text(action, 11, MUTED, true);
            r.addView(b);
            if (click != null) b.setOnClickListener(v -> click.run());
        }
        body.addView(r);
    }

    private void addSearch(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setHint("⌕  " + hint);
        pad(e, 14, 1, 14, 1);
        e.setBackground(shape(Color.rgb(232, 218, 225), PURPLE, 24));
        e.setHintTextColor(Color.rgb(64, 37, 51));
        e.setTextColor(Color.rgb(31, 24, 38));
        LinearLayout.LayoutParams p = lp(-1, 42);
        p.bottomMargin = dp(7);
        body.addView(e, p);
        searchBox = e;
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                filterVisible(s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });
        e.setOnEditorActionListener((v, actionId, event) -> {
            filterVisible(e.getText().toString());
            return true;
        });
    }

    private void openAppSearch(String query) {
        String encoded = Uri.encode(query);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://search?q=" + encoded + "&c=apps")));
        } catch (Exception ex) {
            openUrl("https://play.google.com/store/search?q=" + encoded + "&c=apps");
        }
    }

    private void filterVisible(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (int i=0; i<searchableCards.size(); i++) {
            View v = searchableCards.get(i);
            boolean match = q.isEmpty() || searchableText.get(i).toLowerCase(Locale.ROOT).contains(q);
            boolean categoryMatch = activeFilter.equals("All") ||
                    searchableText.get(i).toLowerCase(Locale.ROOT).contains("filter:" + activeFilter.toLowerCase(Locale.ROOT));
            v.setVisibility(match && categoryMatch ? View.VISIBLE : View.GONE);
        }
    }

    private void addSearchable(View v, String searchable) {
        searchableCards.add(v);
        searchableText.add(searchable);
    }

    private void chips(String[] values) {
        LinearLayout r = row();
        for (String value : values) {
            TextView c = text(value, 10, WHITE, true);
            c.setGravity(Gravity.CENTER);
            c.setBackground(shape(value.equals(activeFilter) ? PURPLE2 : PANEL2,
                    value.equals(activeFilter) ? Color.rgb(255,160,185) : PURPLE, 18));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(34), 1);
            p.setMargins(dp(2), dp(2), dp(2), dp(9));
            r.addView(c, p);
            c.setOnClickListener(v -> {
                activeFilter = value;
                for (int i=0; i<r.getChildCount(); i++) {
                    TextView child = (TextView)r.getChildAt(i);
                    String label = child.getText().toString();
                    child.setBackground(shape(label.equals(activeFilter) ? PURPLE2 : PANEL2,
                            label.equals(activeFilter) ? Color.rgb(255,160,185) : PURPLE, 18));
                }
                if (searchBox != null) filterVisible(searchBox.getText().toString());
                else filterVisible("");
            });
        }
        body.addView(r);
    }

    private int imageId(String name) {
        return getResources().getIdentifier(name, "drawable", getPackageName());
    }

    private String iconKeyForEntry(Entry e) {
        String category = e == null || e.category == null ? "" : e.category.toLowerCase(Locale.ROOT);
        String filter = e == null || e.filter == null ? "" : e.filter.toLowerCase(Locale.ROOT);
        String name = e == null || e.name == null ? "" : e.name.toLowerCase(Locale.ROOT);
        if (filter.contains("pdf") || filter.contains("doc") || name.contains("book")) return "books";
        if (category.contains("game")) return "game";
        if (category.contains("app")) return "apps";
        if (category.contains("file") || category.contains("download")) return "files";
        if (category.contains("education") || category.contains("study")) return "education";
        if (category.contains("community") || category.contains("social")) return "channel";
        if (category.contains("message") || category.contains("chat")) return "chat";
        if (category.contains("vip")) return "vip";
        if (category.contains("history")) return "history";
        if (category.contains("support") || category.contains("guide")) return "info";
        if (category.contains("market") || category.contains("online") || category.contains("website")) return "explore";
        return "apps";
    }

    private void addCard(Entry e, String button) {
        LinearLayout card = row();
        pad(card, 9, 8, 9, 8);
        card.setBackground(gradient(17, Color.rgb(29, 45, 45),
            Color.rgb(14, 28, 32)));
        card.setElevation(dp(3));

        int id = imageId(e.icon);
        if (e.appIcon != null || (e.imageUrl != null && !e.imageUrl.isEmpty()) || id != 0) {
            FrameLayout iconBox = new FrameLayout(this);
            iconBox.setBackground(shape(PANEL2, Color.rgb(154,91,123), 14));
            iconBox.setClipToOutline(true);
            ImageView icon = new ImageView(this);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setAdjustViewBounds(true);
            if (e.appIcon != null) icon.setImageDrawable(e.appIcon);
            else if (id != 0) icon.setImageResource(id);
            if (e.appIcon == null && e.imageUrl != null && !e.imageUrl.isEmpty())
                loadCardImage(icon, e.imageUrl);
            iconBox.addView(icon, new FrameLayout.LayoutParams(dp(35), dp(35), Gravity.CENTER));
            card.addView(iconBox, lp(52, 52));
        } else {
            FrameLayout iconBox = new FrameLayout(this);
            iconBox.setBackground(shape(PANEL2, Color.rgb(190, 110, 145), 15));
            iconBox.setClipToOutline(true);
            AppIconView categoryIcon = new AppIconView(iconKeyForEntry(e), PURPLE);
            iconBox.addView(categoryIcon, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER));
            card.addView(iconBox, lp(52, 52));
        }

        LinearLayout mid = column();
        pad(mid, 9, 0, 4, 0);
        mid.addView(text(e.name, 13, WHITE, true));
        mid.addView(text(e.desc, 10, MUTED, false));
        card.addView(mid, new LinearLayout.LayoutParams(0, -2, 1));

        TextView btn = text(button, 10, WHITE, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(shape(PURPLE2, PURPLE, 17));
        card.addView(btn, lp(button.length() > 7 ? 76 : 62, 34));

        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(7);
        card.setAlpha(0f);
        card.setScaleX(0.965f);
        card.setScaleY(0.965f);
        card.setTranslationY(dp(12));
        body.addView(card, p);
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
            .setDuration(300)
            .setInterpolator(new android.view.animation.OvershootInterpolator(0.55f)).start();
        addSearchable(card, e.name + " " + e.desc + " " + e.category + " filter:" + e.filter);
        TextView save = text(isSaved(e) ? "♥" : "♡", 20, WHITE, true);
        save.setGravity(Gravity.CENTER);
        card.addView(save, lp(34, 40));
        save.setOnClickListener(v -> {
            boolean nowSaved = toggleSaved(e);
            save.setText(nowSaved ? "♥" : "♡");
            showIOSMessage( nowSaved ? "Saved Items-এ যোগ হয়েছে" : "Saved Items থেকে সরানো হয়েছে",
                Toast.LENGTH_SHORT).show();
        });
        View.OnClickListener listener = v -> {
            recordHistory(e);
            handleEntry(e);
        };
        card.setOnClickListener(v -> {
            animatePress(card);
            if (e.category.equals("Games") || e.category.equals("Apps")) {
                recordHistory(e);
                showStoreDetails(e);
            } else {
                listener.onClick(v);
            }
        });
        btn.setOnClickListener(v -> {
            animatePress(btn);
            listener.onClick(card);
        });
    }

    private void showStoreDetails(Entry e) {
        boolean game = "Games".equals(e.category);
        String packageName = "";
        if (e.targetUrl != null && e.targetUrl.startsWith(
                "https://play.google.com/store/apps/details?id=")) {
            packageName = e.targetUrl.substring(e.targetUrl.indexOf("id=") + 3);
        }
        final String targetPackage = packageName;
        boolean installed = !targetPackage.isEmpty() && isAppInstalled(targetPackage);
        String status = targetPackage.isEmpty()
            ? "Official website / store page"
            : (installed ? "ইনস্টল করা আছে • Open করা যাবে"
                         : "ইনস্টল করা নেই • Google Play থেকে Install করো");
        LinearLayout details = column();
        pad(details, 16, 12, 16, 12);
        details.setBackground(shape(Color.rgb(25, 22, 34), Color.rgb(112, 62, 82), 16));
        details.addView(text(game ? "GAME INFORMATION" : "APP INFORMATION",
            10, Color.rgb(177, 204, 197), true));
        TextView title = text(e.name, 19, WHITE, true);
        LinearLayout.LayoutParams titleParams = lp(-1, -2);
        titleParams.topMargin = dp(7);
        details.addView(title, titleParams);
        TextView description = text(e.desc == null ? "" : e.desc, 12, MUTED, false);
        LinearLayout.LayoutParams descriptionParams = lp(-1, -2);
        descriptionParams.topMargin = dp(5);
        details.addView(description, descriptionParams);
        TextView state = text(status, 11,
            installed ? Color.rgb(104, 235, 169) : Color.rgb(255, 190, 135), true);
        LinearLayout.LayoutParams stateParams = lp(-1, -2);
        stateParams.topMargin = dp(12);
        details.addView(state, stateParams);
        if (!packageName.isEmpty()) {
            TextView packageLabel = text("PACKAGE  •  " + targetPackage, 9, MUTED, false);
            packageLabel.setTextIsSelectable(true);
            LinearLayout.LayoutParams packageParams = lp(-1, -2);
            packageParams.topMargin = dp(5);
            details.addView(packageLabel, packageParams);
        }
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setView(details)
            .setNegativeButton("CLOSE", null)
            .setNeutralButton("GOOGLE PLAY", (d, w) -> {
                if (e.targetUrl != null && e.targetUrl.startsWith("https://")) {
                    openUrl(e.targetUrl);
                } else {
                    openAppSearch(e.name);
                }
            })
            .setPositiveButton(installed ? "OPEN APP" : "INSTALL", (d, w) -> {
                if (installed) {
                    try {
                        Intent launch = getPackageManager().getLaunchIntentForPackage(targetPackage);
                        if (launch != null) startActivity(launch);
                        else openUrl(e.targetUrl);
                    } catch (Exception ex) {
                        showIOSMessage( "অ্যাপটি খোলা যায়নি", Toast.LENGTH_SHORT).show();
                    }
                } else if (e.targetUrl != null && e.targetUrl.startsWith("https://")) {
                    openUrl(e.targetUrl);
                } else {
                    openAppSearch(e.name);
                }
            }).create();
        dialog.show();
    }

    private void handleEntry(Entry e) {
        if (e.targetUrl != null && !e.targetUrl.trim().isEmpty()) {
            if (e.category.equals("Files")) {
                downloadFile(e);
            } else if ((e.category.equals("Games") || e.category.equals("Apps")) &&
                    e.targetUrl.startsWith("https://play.google.com/store/apps/details?id=")) {
                String packageName = e.targetUrl.substring(e.targetUrl.indexOf("id=") + 3);
                try {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (launch != null) startActivity(launch);
                    else openUrl(e.targetUrl);
                } catch (Exception ex) {
                    openUrl(e.targetUrl);
                }
            } else {
                openUrl(e.targetUrl);
            }
            return;
        }
        if (e.category.equals("Games") || e.category.equals("Apps")) {
            try {
                String q = Uri.encode(e.name);
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/search?q=" + q + "&c=apps")));
            } catch (Exception ex) {
                showIOSMessage( "Play Store link খুলতে পারেনি", Toast.LENGTH_SHORT).show();
            }
        } else if (e.category.equals("Education")) {
            openUrl("https://www.google.com/search?q=" + Uri.encode(e.name));
        } else if (e.category.equals("Files")) {
            showIOSMessage( "এই ফাইলের বৈধ Download Link পাওয়া যায়নি।", Toast.LENGTH_SHORT).show();
        } else if (e.category.equals("Online")) {
            openOnline(e.name);
        } else if (e.category.equals("Notice")) {
            new android.app.AlertDialog.Builder(this).setTitle(e.name)
                .setMessage(e.desc).setPositiveButton("Close", null).show();
        } else if (e.category.equals("Profile")) {
            if (e.name.equals("Google Account")) {
                FirebaseUser account = FirebaseAuth.getInstance().getCurrentUser();
                if (account == null || account.isAnonymous()) {
                    showPage("Login");
                } else {
                    String accountName = account.getDisplayName() == null ? "OVI X Member" : account.getDisplayName();
                    String accountEmail = account.getEmail() == null ? "Email not available" : account.getEmail();
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("Google Account")
                        .setMessage(accountName + "\n" + accountEmail)
                        .setPositiveButton("Close", null).show();
                }
            } else if (e.name.equals("Saved Items")) showPage("Saved Items");
            else if (e.name.equals("Recent Activity")) showPage("Recent Activity");
            else if (e.name.equals("App Version")) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("OVI X APP")
                    .setMessage("Version " + BuildConfig.VERSION_NAME + "\nYour Digital World")
                    .setPositiveButton("OK", null).show();
            }
        }
    }

    private void openOnline(String name) {
        String url = "https://www.google.com";
        if (name.contains("YouTube")) url = "https://www.youtube.com";
        else if (name.contains("Translate")) url = "https://translate.google.com";
        else if (name.contains("PDF")) url = "https://www.ilovepdf.com";
        else if (name.contains("Image")) url = "https://www.canva.com";
        else if (name.contains("Browser")) url = "https://www.google.com";
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { showIOSMessage( "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }


    // Eight supplied anime portraits are packed into a 4x2 sheet in app assets.
    private Bitmap getGameAnimeIcon(int index) {
        try {
            if (gameAnimeSheet == null) {
                java.io.InputStream input = getAssets().open("ovix_game_anime_sheet.b64");
                java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[4096]; int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                input.close();
                byte[] imageBytes = android.util.Base64.decode(output.toByteArray(), android.util.Base64.DEFAULT);
                gameAnimeSheet = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            }
            if (gameAnimeSheet == null) return null;
            int cellW = gameAnimeSheet.getWidth() / 4;
            int cellH = gameAnimeSheet.getHeight() / 2;
            int safe = Math.max(0, Math.min(7, index));
            return Bitmap.createBitmap(gameAnimeSheet, (safe % 4) * cellW,
                    (safe / 4) * cellH, cellW, cellH);
        } catch (Exception ignored) { return null; }
    }

    private ImageView makeGameAnimeAvatar(int index, int sizeDp) {
        ImageView avatar = new ImageView(this);
        Bitmap bitmap = getGameAnimeIcon(index);
        if (bitmap != null) avatar.setImageBitmap(bitmap);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatar.setBackground(shape(Color.rgb(35, 28, 43), Color.rgb(226, 154, 190), 100));
        avatar.setClipToOutline(true);
        avatar.setElevation(dp(3));
        avatar.setContentDescription("OVI X Anime Game Mode icon " + (index + 1));
        return avatar;
    }

    private void addGameAnimeIconGrid() {
        String[] labels = {"FOCUS", "BOOST", "SMOOTH", "SPEED", "POWER", "AIM", "PLAY", "ELITE"};
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(2);
        grid.setUseDefaultMargins(false);
        for (int i = 0; i < 8; i++) {
            LinearLayout tile = column();
            tile.setGravity(Gravity.CENTER);
            pad(tile, 5, 8, 5, 8);
            tile.setBackground(shape(PANEL, PURPLE2, 15));
            tile.addView(makeGameAnimeAvatar(i, 58), lp(58, 58));
            TextView label = text(labels[i], 8, WHITE, true);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelP = lp(-1, -2);
            labelP.topMargin = dp(6);
            tile.addView(label, labelP);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0; p.height = dp(96); p.columnSpec = GridLayout.spec(i % 4, 1f);
            p.rowSpec = GridLayout.spec(i / 4); p.setMargins(dp(3), dp(3), dp(3), dp(3));
            grid.addView(tile, p);
        }
        body.addView(grid, lp(-1, -2));
    }

    private void buildHome() {
        addAnimeHero();
        // Keep the existing Watch & Listen area unchanged.
        section("WATCH & LISTEN", "SEE ALL", () -> showPage("Videos & Music"));
        LinearLayout mediaRow = row();
        String[] mediaNames = {"Music", "Videos"};
        String[] mediaIcons = {"♫", "▶"};
        String[] mediaUrls = {"https://music.youtube.com", "https://www.youtube.com"};
        for (int i = 0; i < mediaNames.length; i++) {
            final String url = mediaUrls[i];
            LinearLayout card = column();
            pad(card, 14, 15, 14, 15);
            card.setGravity(Gravity.CENTER);
            card.setBackground(gradient(18, Color.rgb(54, 29, 91), Color.rgb(24, 22, 39)));
            TextView icon = text(mediaIcons[i], 30, WHITE, true);
            icon.setGravity(Gravity.CENTER);
            card.addView(icon, lp(-1, 42));
            TextView label = text(mediaNames[i], 13, WHITE, true);
            label.setGravity(Gravity.CENTER);
            card.addView(label);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(92), 1);
            cp.setMargins(dp(4), dp(4), dp(4), dp(4));
            mediaRow.addView(card, cp);
            card.setOnClickListener(v -> openUrl(url));
        }
        body.addView(mediaRow);
        // Home-screen shortcut for automatic device capability detection.
        LinearLayout smartCard = row();
        smartCard.setGravity(Gravity.CENTER_VERTICAL);
        pad(smartCard, 14, 12, 14, 12);
        smartCard.setBackground(gradient(22, Color.rgb(49, 37, 76), Color.rgb(18, 62, 66)));
        smartCard.addView(makeGameAnimeAvatar(5, 62), lp(62, 62));
        LinearLayout smartText = column();
        LinearLayout.LayoutParams smartTextParams = new LinearLayout.LayoutParams(0, -2, 1);
        smartTextParams.leftMargin = dp(12);
        smartText.addView(text("SMART AUTO OPTIMIZER", 12, Color.WHITE, true));
        TextView smartSub = text("Device scan • CPU • GPU • Kernel support", 9,
                Color.rgb(218, 224, 233), false);
        LinearLayout.LayoutParams smartSubParams = lp(-1, -2);
        smartSubParams.topMargin = dp(4);
        smartText.addView(smartSub, smartSubParams);
        smartCard.addView(smartText, smartTextParams);
        smartCard.addView(text("›", 28, Color.WHITE, true), lp(22, 42));
        LinearLayout.LayoutParams smartCardParams = lp(-1, 86);
        smartCardParams.topMargin = dp(10);
        body.addView(smartCard, smartCardParams);
        smartCard.setOnClickListener(v -> showPage("Smart Auto Optimizer"));

        section("OVI X GAME MODE", "OPEN", () -> showPage("Game Mode"));
        LinearLayout gamePanel = row();
        gamePanel.setGravity(Gravity.CENTER_VERTICAL);
        pad(gamePanel, 14, 12, 14, 12);
        gamePanel.setBackground(gradient(20, Color.rgb(65, 34, 100), Color.rgb(24, 30, 48)));
        gamePanel.addView(makeGameAnimeAvatar(7, 68), lp(68, 68));
        LinearLayout gameText = column();
        LinearLayout.LayoutParams gameTextP = new LinearLayout.LayoutParams(0, -2, 1);
        gameTextP.leftMargin = dp(13);
        gameText.addView(text("UNIVERSAL GAME MODE", 13, WHITE, true));
        TextView gameSub = text("ফোনের গেম শনাক্ত করবে • Anime Edition", 10, Color.rgb(224, 203, 225), false);
        LinearLayout.LayoutParams gameSubP = lp(-1, -2); gameSubP.topMargin = dp(5);
        gameText.addView(gameSub, gameSubP);
        gamePanel.addView(gameText, gameTextP);
        TextView gameArrow = text("›", 30, WHITE, true);
        gamePanel.addView(gameArrow, lp(24, 42));
        body.addView(gamePanel, lp(-1, 96));
        gamePanel.setOnClickListener(v -> showPage("Game Mode"));

        // Premium Anime-style home shortcut for the existing Floating Game Panel.
        LinearLayout floatingPanelCard = row();
        floatingPanelCard.setGravity(Gravity.CENTER_VERTICAL);
        pad(floatingPanelCard, 14, 13, 14, 13);
        floatingPanelCard.setBackground(gradient(24, Color.rgb(32, 25, 54), Color.rgb(20, 55, 69)));
        floatingPanelCard.setElevation(dp(3));

        FrameLayout animeFrame = new FrameLayout(this);
        animeFrame.setBackground(shape(Color.rgb(42, 34, 62), Color.rgb(190, 145, 218), 22));
        animeFrame.setClipToOutline(true);
        ImageView animeAvatar = makeGameAnimeAvatar(6, 72);
        FrameLayout.LayoutParams animeImageParams = new FrameLayout.LayoutParams(dp(66), dp(66), Gravity.CENTER);
        animeFrame.addView(animeAvatar, animeImageParams);
        floatingPanelCard.addView(animeFrame, lp(72, 72));

        LinearLayout floatingText = column();
        LinearLayout.LayoutParams floatingTextParams = new LinearLayout.LayoutParams(0, -2, 1);
        floatingTextParams.leftMargin = dp(13);
        TextView eyebrow = text("ANIME EDITION  •  QUICK ACCESS", 8, Color.rgb(203, 190, 226), true);
        floatingText.addView(eyebrow);
        TextView floatingTitle = text("FLOATING GAME PANEL", 12, Color.WHITE, true);
        LinearLayout.LayoutParams floatingTitleParams = lp(-1, -2);
        floatingTitleParams.topMargin = dp(5);
        floatingText.addView(floatingTitle, floatingTitleParams);
        TextView floatingSub = text("Your game controls, always within reach.", 9, Color.rgb(211, 224, 233), false);
        floatingSub.setMaxLines(2);
        LinearLayout.LayoutParams floatingSubParams = lp(-1, -2);
        floatingSubParams.topMargin = dp(4);
        floatingText.addView(floatingSub, floatingSubParams);
        floatingPanelCard.addView(floatingText, floatingTextParams);

        TextView floatingArrow = text("›", 30, Color.WHITE, true);
        floatingArrow.setGravity(Gravity.CENTER);
        floatingPanelCard.addView(floatingArrow, lp(22, 48));
        LinearLayout.LayoutParams floatingCardParams = lp(-1, 104);
        floatingCardParams.topMargin = dp(10);
        body.addView(floatingPanelCard, floatingCardParams);
        floatingPanelCard.setOnClickListener(v -> {
            animatePress(floatingPanelCard);
            requestFloatingAlertPermission();
        });

        // Feature directory is available from Settings so Home stays focused.
    }

    private void addHomeFeatureDirectory() {
        section("FEATURE LIBRARY", "সব অ্যাপ ফিচার এক জায়গায়", null);
        addHomeFeatureGroup("DISCOVER", new String[][]{
            {"Games", "গেম খুঁজে নাও", "game", "Games"},
            {"Apps", "অ্যাপ ও টুলস", "apps", "Apps"},
            {"Online Tools", "অনলাইন সার্ভিস", "tools", "Online"},
            {"Reels", "ছোট ভিডিও", "video", "Reels"}
        });
        addHomeFeatureGroup("COMMUNITY & MEDIA", new String[][]{
            {"Community", "কমিউনিটির সঙ্গে যুক্ত হও", "chat", "Community"},
            {"Messenger", "মেসেজ ও চ্যাট", "chat", "Messenger"},
            {"Videos & Music", "ভিডিও ও মিউজিক", "music", "Videos & Music"},
            {"Files", "ফাইল লাইব্রেরি", "files", "Files"}
        });
        addHomeFeatureGroup("TOOLS & ACCOUNT", new String[][]{
            {"Education", "শেখা ও পড়াশোনা", "education", "Education"},
            {"Marketplace", "কমিউনিটি মার্কেট", "apps", "Marketplace"},
            {"Connection Check", "নেটওয়ার্ক পরীক্ষা", "tools", "Connection Check"},
            {"Support", "সাহায্য ও যোগাযোগ", "info", "Support"},
            {"Saved Items", "সেভ করা আইটেম", "saved", "Saved Items"},
            {"Recent Activity", "সাম্প্রতিক কার্যক্রম", "activity", "Recent Activity"},
            {"VIP Zone", "সদস্যদের জায়গা", "vip", "VIP Zone"},
            {"Wallet", "ওয়ালেট ও পেমেন্ট", "vip", "Wallet"},
            {"Downloads", "ডাউনলোড করা ফাইল", "download", "Downloads"},
            {"How to Use", "ব্যবহার নির্দেশিকা", "info", "How to Use"},
            {"Activity", "অ্যাপ ব্যবহারের রিপোর্ট", "activity", "Activity"},
            {"Profile", "অ্যাকাউন্ট ও প্রোফাইল", "profile", "Profile"}
        });
        addHomeFeatureGroup("MORE CATEGORIES", new String[][]{
            {"Video & Editing", "ভিডিও এডিটিং টুলস", "video", "Video & Editing"},
            {"Photo & Design", "ছবি ও ডিজাইন টুলস", "design", "Photo & Design"},
            {"Music & Audio", "মিউজিক ও অডিও টুলস", "music", "Music & Audio"},
            {"Social & Communication", "সোশ্যাল অ্যাপ", "chat", "Social & Communication"},
            {"Productivity", "কাজের ও প্রোডাক্টিভিটি টুলস", "tools", "Productivity"},
            {"Wallpapers & Themes", "ওয়ালপেপার ও থিম", "apps", "Wallpapers & Themes"},
            {"Books & PDF", "বই ও PDF", "books", "Books & PDF"},
            {"Admission & Study", "ভর্তি ও পড়াশোনা", "education", "Admission & Study"}
        });
    }

    private void addHomeFeatureGroup(String heading, String[][] features) {
        section(heading, null, null);
        for (int i = 0; i < features.length; i += 2) {
            LinearLayout featureRow = row();
            for (int j = i; j < Math.min(i + 2, features.length); j++) {
                String[] feature = features[j];
                String title = feature[0];
                String subtitle = feature[1];
                String iconKey = feature[2];
                String destination = feature[3];

                LinearLayout tile = row();
                tile.setGravity(Gravity.CENTER_VERTICAL);
                pad(tile, 10, 10, 9, 10);
                tile.setBackground(shape(PANEL,
                    darkMode ? Color.rgb(61, 64, 75) : Color.rgb(228, 230, 237), 17));
                AppIconView icon = new AppIconView(iconKey, PURPLE);
                tile.addView(icon, lp(36, 36));

                LinearLayout labels = column();
                LinearLayout.LayoutParams labelsParams =
                    new LinearLayout.LayoutParams(0, -2, 1);
                labelsParams.leftMargin = dp(9);
                labels.addView(text(title, 11, WHITE, true));
                TextView detail = text(subtitle, 9, MUTED, false);
                detail.setMaxLines(2);
                LinearLayout.LayoutParams detailParams = lp(-1, -2);
                detailParams.topMargin = dp(3);
                labels.addView(detail, detailParams);
                tile.addView(labels, labelsParams);

                LinearLayout.LayoutParams tileParams =
                    new LinearLayout.LayoutParams(0, dp(70), 1);
                tileParams.setMargins(dp(3), dp(3), dp(3), dp(3));
                featureRow.addView(tile, tileParams);
                tile.setContentDescription(title + ". " + subtitle);
                tile.setOnClickListener(v -> {
                    animatePress(tile);
                    showPage(destination);
                });
            }
            if (features.length % 2 != 0 && i + 1 >= features.length) {
                View spacer = new View(this);
                featureRow.addView(spacer,
                    new LinearLayout.LayoutParams(0, dp(70), 1));
            }
            body.addView(featureRow);
        }
    }

    private Intent getGameLaunchIntent(String gameName, String packageName) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch == null) {
            showIOSMessage( gameName + " ইনস্টল করা নেই। Play Store খুলছি।", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
            return null;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return launch;
    }

    // A clean iOS-inspired launch handoff: no fake RAM/FPS claims or spinning game logo.
    private void showGameLaunchTransition(String gameName, String packageName, Intent launch) {
        final ViewGroup decor = (ViewGroup) getWindow().getDecorView();
        final FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.rgb(8, 7, 15));

        LinearLayout content = new LinearLayout(this);
        content.setGravity(Gravity.CENTER);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(28), dp(28), dp(28), dp(28));
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        overlay.addView(content, contentParams);

        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(getPackageManager().getApplicationIcon(packageName)); }
        catch (Exception ignored) { icon.setImageResource(android.R.drawable.sym_def_app_icon); }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setPadding(dp(12), dp(12), dp(12), dp(12));
        icon.setBackground(shape(Color.rgb(28, 20, 45), PURPLE, 26));
        content.addView(icon, lp(82, 82));

        TextView title = text(gameName, 21, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = lp(-1, -2);
        titleParams.topMargin = dp(22);
        content.addView(title, titleParams);

        TextView subtitle = text("Opening your game", 13, Color.rgb(190, 183, 207), false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = lp(-1, -2);
        subtitleParams.topMargin = dp(7);
        content.addView(subtitle, subtitleParams);

        View track = new View(this);
        track.setBackground(shape(Color.rgb(48, 39, 65), Color.TRANSPARENT, 20));
        LinearLayout.LayoutParams trackParams = lp(150, 3);
        trackParams.topMargin = dp(25);
        content.addView(track, trackParams);

        View progress = new View(this);
        progress.setBackground(gradient(20, Color.rgb(190, 120, 255), Color.rgb(111, 65, 220)));
        FrameLayout progressFrame = new FrameLayout(this);
        progressFrame.addView(progress, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        track.setVisibility(View.INVISIBLE);
        content.addView(progressFrame, new LinearLayout.LayoutParams(dp(150), dp(3)));
        progress.setScaleX(0.02f);
        progress.setPivotX(0f);

        decor.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.setAlpha(0f);
        content.setScaleX(0.96f);
        content.setScaleY(0.96f);
        overlay.animate().alpha(1f).setDuration(180).start();
        content.animate().scaleX(1f).scaleY(1f).setDuration(360).start();
        progress.animate().scaleX(1f).setDuration(650).setInterpolator(new LinearInterpolator()).start();

        overlay.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            try {
                decor.removeView(overlay);
                startActivity(launch, android.app.ActivityOptions.makeCustomAnimation(
                        this, android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
            } catch (Exception error) {
                try { decor.removeView(overlay); } catch (Exception ignored) {}
                showIOSMessage("গেম চালু করা যায়নি: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }, 760);
    }

    private void launchGameNormally(String gameName, String packageName) {
        try {
            Intent launch = getGameLaunchIntent(gameName, packageName);
            if (launch == null) return;
            localPrefs().edit().putBoolean("game_mode_enabled", false).apply();
            stopService(new Intent(this, GameModeService.class));
            showGameLaunchTransition(gameName, packageName, launch);
        } catch (Exception error) {
            showIOSMessage("গেম চালু করা যায়নি: " + error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void launchGameWithMode(String gameName, String packageName) {
        try {
            Intent launch = getGameLaunchIntent(gameName, packageName);
            if (launch == null) return;
            if (!hasGameModeAccess()) {
                showIOSMessage("গেম মোডের জন্য Root অথবা Shizuku অনুমতি প্রয়োজন", Toast.LENGTH_LONG).show();
                requestGameModeAccess();
                return;
            }
            localPrefs().edit().putBoolean("game_mode_enabled", true).apply();
            startGameModeMonitor();
            showGameLaunchTransition(gameName, packageName, launch);
        } catch (Exception error) {
            showIOSMessage("গেম চালু করা যায়নি: " + error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startGameModeMonitor() {
        try {
            Intent monitor = new Intent(this, GameModeService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(monitor);
            else startService(monitor);
        } catch (Exception ignored) {}
    }

    private void addAppAnimeBackdrop(FrameLayout host) {
        TextureView texture = new TextureView(this);
        texture.setOpaque(false);
        texture.setAlpha(0.38f);
        appAnimeTexture = texture;
        host.addView(texture, new FrameLayout.LayoutParams(-1, -1));
        texture.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture surface, int width, int height) {
                appAnimeSurface = new android.view.Surface(surface);
                loadAppAnimeBackdrop(texture);
            }
            @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture surface, int width, int height) {
                if (appAnimePlayer != null) fitAppAnimeTexture(texture, appAnimePlayer.getVideoWidth(), appAnimePlayer.getVideoHeight());
            }
            @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture surface) {
                stopAppAnimeBackdrop();
                return true;
            }
            @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture surface) {}
        });
    }

    private void loadAppAnimeBackdrop(TextureView texture) {
        Thread loader = new Thread(() -> {
            java.io.File localVideo = new java.io.File(getCacheDir(), "OVI_X_Home_Anime.mp4");
            try {
                if (!localVideo.exists() || localVideo.length() == 0) {
                    try (java.io.InputStream in = getAssets().open("OVI_X_Home_Anime.mp4");
                         java.io.FileOutputStream out = new java.io.FileOutputStream(localVideo)) {
                        byte[] buffer = new byte[8192];
                        int count;
                        while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                        out.flush();
                    }
                }
                runOnUiThread(() -> {
                    if (appAnimeTexture != texture || isFinishing() || appAnimeSurface == null) return;
                    try {
                        appAnimePlayer = new MediaPlayer();
                        appAnimePlayer.setDataSource(localVideo.getAbsolutePath());
                        appAnimePlayer.setSurface(appAnimeSurface);
                        appAnimePlayer.setLooping(true);
                        appAnimePlayer.setVolume(0f, 0f);
                        appAnimePlayer.setOnVideoSizeChangedListener((mp, vw, vh) -> fitAppAnimeTexture(texture, vw, vh));
                        appAnimePlayer.setOnPreparedListener(mp -> {
                            fitAppAnimeTexture(texture, mp.getVideoWidth(), mp.getVideoHeight());
                            try { mp.start(); } catch (Exception ignored) {}
                        });
                        appAnimePlayer.setOnErrorListener((mp, what, extra) -> true);
                        appAnimePlayer.prepareAsync();
                    } catch (Exception ignored) { stopAppAnimeBackdrop(); }
                });
            } catch (Exception ignored) {
                runOnUiThread(this::stopAppAnimeBackdrop);
            }
        }, "ovi-x-app-anime-loader");
        loader.start();
    }

    private void fitAppAnimeTexture(TextureView texture, int videoWidth, int videoHeight) {
        if (videoWidth <= 0 || videoHeight <= 0 || texture.getWidth() <= 0 || texture.getHeight() <= 0) return;
        float scale = Math.max((float) texture.getWidth() / videoWidth, (float) texture.getHeight() / videoHeight);
        float scaledWidth = videoWidth * scale, scaledHeight = videoHeight * scale;
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.setScale(scaledWidth / texture.getWidth(), scaledHeight / texture.getHeight());
        matrix.postTranslate((texture.getWidth() - scaledWidth) / 2f, (texture.getHeight() - scaledHeight) / 2f);
        texture.setTransform(matrix);
    }

    private void stopAppAnimeBackdrop() {
        if (appAnimePlayer != null) {
            try { appAnimePlayer.setOnPreparedListener(null); appAnimePlayer.stop(); } catch (Exception ignored) {}
            try { appAnimePlayer.release(); } catch (Exception ignored) {}
            appAnimePlayer = null;
        }
        if (appAnimeSurface != null) {
            try { appAnimeSurface.release(); } catch (Exception ignored) {}
            appAnimeSurface = null;
        }
        appAnimeTexture = null;
    }

    private ArrayList<ApplicationInfo> getInstalledGameApps() {
        ArrayList<ApplicationInfo> games = new ArrayList<>();
        if (android.os.Build.VERSION.SDK_INT < 26) return games;
        try {
            for (ApplicationInfo app : getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA)) {
                if (app == null || getPackageName().equals(app.packageName)) continue;
                if ((app.category == ApplicationInfo.CATEGORY_GAME || isKnownGamePackage(app.packageName))
                        && getPackageManager().getLaunchIntentForPackage(app.packageName) != null) games.add(app);
            }
            java.util.Collections.sort(games, (a, b) ->
                getPackageManager().getApplicationLabel(a).toString()
                    .compareToIgnoreCase(getPackageManager().getApplicationLabel(b).toString()));
        } catch (Exception ignored) {}
        return games;
    }

    private boolean isKnownGamePackage(String packageName) {
        String[] knownGames = {
            "com.dts.freefireth", "com.dts.freefiremax", "com.tencent.ig",
            "com.pubg.imobile", "com.pubg.krmobile", "com.vng.pubgmobile",
            "com.roblox.client", "com.mobile.legends", "com.activision.callofduty.shooter",
            "com.garena.game.codm", "com.supercell.clashofclans", "com.supercell.clashroyale",
            "com.supercell.brawlstars", "com.kiloo.subwaysurf", "com.miHoYo.GenshinImpact",
            "com.HoYoverse.hkrpgoversea", "com.ea.gp.fifamobile", "com.mojang.minecraftpe"
        };
        for (String known : knownGames) if (known.equals(packageName)) return true;
        return false;
    }

    private void buildGameMode() {
        banner("OVI X GAME MODE", "স্মার্ট গেমিং • পারফরম্যান্স • কন্ট্রোল", "HOME", () -> showPage("Home"));

        boolean enabled = localPrefs().getBoolean("game_mode_enabled", false);
        LinearLayout hero = column();
        pad(hero, 18, 18, 18, 18);
        hero.setBackground(gradient(28, Color.rgb(31, 24, 49), Color.rgb(13, 25, 42)));

        LinearLayout heroTop = row();
        heroTop.setGravity(Gravity.CENTER_VERTICAL);
        ImageView anime = makeGameAnimeAvatar(7, 76);
        heroTop.addView(anime, lp(76, 76));
        LinearLayout statusCol = column();
        LinearLayout.LayoutParams statusP = new LinearLayout.LayoutParams(0, -2, 1);
        statusP.leftMargin = dp(14);
        TextView eyebrow = text("OVI X  •  GAMING EXPERIENCE", 10, Color.rgb(225, 157, 194), true);
        statusCol.addView(eyebrow);
        TextView state = text(enabled ? "ACTIVE" : "READY", 25,
                enabled ? Color.rgb(105, 225, 168) : WHITE, true);
        LinearLayout.LayoutParams stateP = lp(-1, -2); stateP.topMargin = dp(4);
        statusCol.addView(state, stateP);
        TextView statusHint = text(enabled ? "গেমিং প্রোফাইল চালু" : "তোমার গেম শনাক্ত হলে অটো চালু হবে", 11,
                Color.rgb(205, 205, 220), false);
        statusCol.addView(statusHint);
        heroTop.addView(statusCol, statusP);
        hero.addView(heroTop);

        TextView toggle = text(enabled ? "GAME MODE বন্ধ করো" : "GAME MODE চালু করো", 13, WHITE, true);
        toggle.setGravity(Gravity.CENTER);
        toggle.setBackground(gradient(18, Color.rgb(190, 83, 143), Color.rgb(104, 62, 145)));
        LinearLayout.LayoutParams toggleP = lp(-1, 50); toggleP.topMargin = dp(17);
        hero.addView(toggle, toggleP);
        toggle.setOnClickListener(v -> {
            boolean next = !localPrefs().getBoolean("game_mode_enabled", false);
            if (next && !hasGameModeAccess()) {
                requestGameModeAccess();
                return;
            }
            localPrefs().edit().putBoolean("game_mode_enabled", next).apply();
            if (next) {
                Intent monitor = new Intent(this, GameModeService.class);
                if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(monitor);
                else startService(monitor);
            } else {
                restoreGameDnd();
                stopService(new Intent(this, GameModeService.class));
            }
            showPage("Game Mode", false);
        });
        body.addView(hero, lp(-1, -2));

        section("GAME NOTIFICATION CONTROL", "DND SETTINGS", null);
        boolean dndEnabled = localPrefs().getBoolean("dnd_during_game", false);
        LinearLayout dndCard = column();
        pad(dndCard, 15, 14, 15, 14);
        dndCard.setBackground(gradient(20, Color.rgb(35, 43, 59), Color.rgb(20, 29, 43)));
        LinearLayout dndTop = row();
        dndTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView dndTitle = text("Do Not Disturb", 16, WHITE, true);
        dndTop.addView(dndTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView dndState = text(dndEnabled ? "ON" : "OFF", 11,
                dndEnabled ? Color.rgb(105, 225, 168) : MUTED, true);
        dndTop.addView(dndState);
        dndCard.addView(dndTop);
        TextView dndInfo = text("গেম খেলার সময় কল ও অ্যাপের নোটিফিকেশন নীরব রাখবে। বন্ধ করলে আগের সাউন্ড/অ্যালার্ট সেটিং ফিরবে।",
                11, Color.rgb(205, 211, 224), false);
        dndInfo.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams dndInfoP = lp(-1, -2);
        dndInfoP.topMargin = dp(7);
        dndCard.addView(dndInfo, dndInfoP);
        TextView dndToggle = text(dndEnabled ? "DND বন্ধ করো" : "গেমে DND চালু করো", 12, WHITE, true);
        dndToggle.setGravity(Gravity.CENTER);
        dndToggle.setBackground(gradient(15, Color.rgb(61, 95, 111), Color.rgb(55, 67, 112)));
        LinearLayout.LayoutParams dndToggleP = lp(-1, 42);
        dndToggleP.topMargin = dp(12);
        dndCard.addView(dndToggle, dndToggleP);
        dndToggle.setTag("ovix_special_sound");
        dndToggle.setOnClickListener(v -> {
            boolean next = !localPrefs().getBoolean("dnd_during_game", false);
            if (next && !hasDndAccess()) {
                showIOSMessage( "DND চালাতে Notification Policy অনুমতি দিন", Toast.LENGTH_LONG).show();
                try {
                    startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
                } catch (Exception error) {
                    showIOSMessage( "এই ফোনে DND Settings খোলা যায়নি", Toast.LENGTH_SHORT).show();
                }
                return;
            }
            localPrefs().edit().putBoolean("dnd_during_game", next).apply();
            playUiSound(next ? 1 : 2);
            if (!next) restoreGameDnd();
            if (localPrefs().getBoolean("game_mode_enabled", false)) {
                Intent refreshDnd = new Intent(this, GameModeService.class);
                refreshDnd.setAction("com.ovix.app.REFRESH_DND");
                try {
                    if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(refreshDnd);
                    else startService(refreshDnd);
                } catch (Exception ignored) {}
            }
            showPage("Game Mode", false);
        });
        body.addView(dndCard, lp(-1, -2));



        section("YOUR GAMES", "ইনস্টল করা গেম এক জায়গায়", () -> showPage("Game Mode", false));
        ArrayList<ApplicationInfo> installedGames = getInstalledGameApps();
        String[] featuredPackages = {
            "com.dts.freefireth", "com.dts.freefiremax",
            "com.tencent.ig", "com.pubg.imobile",
            "com.roblox.client"
        };
        java.util.LinkedHashSet<String> shown = new java.util.LinkedHashSet<>();
        for (String pkg : featuredPackages) {
            try {
                ApplicationInfo app = getPackageManager().getApplicationInfo(pkg, 0);
                if (getPackageManager().getLaunchIntentForPackage(pkg) != null) {
                    addGameModeLaunchCard(getPackageManager().getApplicationLabel(app).toString(), pkg, "PLAY");
                    shown.add(pkg);
                }
            } catch (Exception ignored) {}
        }
        for (ApplicationInfo app : installedGames) {
            if (shown.add(app.packageName)) {
                addGameModeLaunchCard(getPackageManager().getApplicationLabel(app).toString(),
                        app.packageName, "PLAY");
            }
        }
        if (shown.isEmpty()) {
            TextView empty = text("ইনস্টল করা গেম এখানে দেখাবে।", 12, MUTED, false);
            pad(empty, 14, 14, 14, 14);
            empty.setBackground(shape(PANEL, PURPLE2, 16));
            body.addView(empty, lp(-1, -2));
        }

        addGameSectionHeader("PERFORMANCE MODE", "Power Saving, Balanced ও Performance প্রোফাইল", 0);
        String profile = localPrefs().getString("game_performance_profile", "Balanced");
        String[] profiles = {"Power Saving", "Balanced", "Performance"};
        String[] profileIcons = {"☾", "◉", "ϟ"};
        LinearLayout profileCard = column();
        pad(profileCard, 12, 12, 12, 12);
        profileCard.setBackground(shape(PANEL, PURPLE2, 18));
        LinearLayout performanceHero = row();
        performanceHero.setGravity(Gravity.CENTER_VERTICAL);
        ImageView performanceAnime = makeGameAnimeAvatar(0, 54);
        performanceHero.addView(performanceAnime, lp(54, 54));
        LinearLayout performanceTitle = column();
        pad(performanceTitle, 10, 0, 0, 0);
        performanceTitle.addView(text("OVI X PERFORMANCE", 12, WHITE, true));
        performanceTitle.addView(text("তোমার গেমিং প্রোফাইল বেছে নাও", 10, MUTED, false));
        performanceHero.addView(performanceTitle, new LinearLayout.LayoutParams(0, -2, 1));
        profileCard.addView(performanceHero, lp(-1, 58));
        android.view.animation.AnimationSet animeMotion = new android.view.animation.AnimationSet(true);
        android.view.animation.ScaleAnimation animePulse = new android.view.animation.ScaleAnimation(
                1f, 1.045f, 1f, 1.045f, android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f);
        animePulse.setDuration(1250);
        animePulse.setRepeatMode(android.view.animation.Animation.REVERSE);
        animePulse.setRepeatCount(android.view.animation.Animation.INFINITE);
        animeMotion.addAnimation(animePulse);
        performanceAnime.startAnimation(animeMotion);
        LinearLayout profileRow = row();
        profileRow.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < profiles.length; i++) {
            final String item = profiles[i];
            LinearLayout choice = column();
            choice.setGravity(Gravity.CENTER);
            pad(choice, 5, 9, 5, 9);
            choice.setBackground(shape(item.equals(profile) ? Color.rgb(75, 52, 94) : PANEL2,
                    PURPLE2, 14));
            ImageView profileAnime = makeGameAnimeAvatar(i + 1, 30);
            choice.addView(profileAnime, lp(30, 30));
            TextView label = text(item, 10, WHITE, true);
            label.setGravity(Gravity.CENTER);
            label.setIncludeFontPadding(false);
            label.setMaxLines(2);
            label.setMinHeight(dp(24));
            LinearLayout.LayoutParams profileLabelP = lp(-1, -2);
            profileLabelP.topMargin = dp(5);
            choice.addView(label, profileLabelP);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(82), 1);
            cp.setMargins(dp(3), 0, dp(3), 0);
            profileRow.addView(choice, cp);
            choice.setOnClickListener(v -> {
                localPrefs().edit().putString("game_performance_profile", item).apply();
                showPage("Game Mode", false);
            });
        }
        profileCard.addView(profileRow);
        body.addView(profileCard, lp(-1, -2));
        addGameSectionHeader("CPU • GPU • DPI", "আলাদা প্রোফাইল • Root সমর্থন থাকলে কাজ করবে", 1);
        addGameToolCard("CPU", "CPU Profile • " + localPrefs().getString("game_cpu_profile", "Balanced"),
                "Low / Balanced / High — সমর্থিত governor থাকলেই পরিবর্তন হবে",
                () -> showRootProfileDialog(true));
        addGameToolCard("GPU", "GPU Profile • " + localPrefs().getString("game_gpu_profile", "Balanced"),
                "Low / Balanced / High — কোনো clock বা thermal limit বদলাবে না",
                () -> showRootProfileDialog(false));
        addGameToolCard("DPI", "Display Density (DPI)",
                "ফোনের পুরো UI-তে প্রভাব পড়ে; ৮০%–১২০% সীমার মধ্যে নিজে Apply করো",
                () -> showDpiControlDialog());

        addGameSectionHeader("GAMING TOOLKIT", "ডিভাইসের অবস্থা ও গেমিং সেশন", 1);
        addGameToolCard("◉", "Device Health", "Battery, RAM ও Thermal Status দেখে নাও",
                () -> showDeviceStatusDialog());
        addGameToolCard("◷", "Gaming Session Timer", "১৫, ৩০, ৪৫ বা ৬০ মিনিটের সেশন টাইমার",
                () -> showSessionTimerDialog());

        addGameSectionHeader("AIM & CONTROL", "Sensitivity প্রিসেট ও নিজের কন্ট্রোল মান", 1);
        addGameToolCard("⌖", "Aim Sensitivity", "৭০ ও ৯০ প্রিসেট অথবা নিজের পছন্দের মান বেছে নাও",
                () -> showPage("Game Mode", false));
        addGameToolCard("70", "Sensitivity 70", "হালকা কন্ট্রোল সেটিংস হিসেবে সংরক্ষণ",
                () -> {
                    localPrefs().edit().putInt("game_sensitivity", 70).apply();
                    showIOSMessage( "Sensitivity 70 সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show();
                    showPage("Game Mode", false);
                });
        addGameToolCard("90", "Sensitivity 90", "আরও বেশি sensitivity পছন্দ হলে বেছে নাও",
                () -> {
                    localPrefs().edit().putInt("game_sensitivity", 90).apply();
                    showIOSMessage( "Sensitivity 90 সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show();
                    showPage("Game Mode", false);
                });
        addGameFpsSlider(localPrefs().getInt("game_fps_target", 120));
        addGamePreferenceSlider("Aim Sensitivity", "Sensitivity মান",
                0, 100, localPrefs().getInt("game_sensitivity", 90),
                value -> localPrefs().edit().putInt("game_sensitivity", value).apply(), "sensitivity");

        addGameSectionHeader("ACCESS & COMPATIBILITY", "Root, Shizuku ও সাধারণ Android", 3);
        addGameToolCard("S", "Shizuku Support", "Non-root ফোনে Shizuku দিয়ে Game Detection চালু করো",
                () -> setupShizukuSupport());

        addGameSectionHeader("PHONE SETTINGS", "ফোনের দরকারি সেটিংস", 4);
        addGameToolCard("▣", "Display & Refresh Rate", "ডিসপ্লের সমর্থিত অপশন দেখো",
                () -> openSystemSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS));
        addGameToolCard("⌁", "Network Settings", "Wi-Fi ও মোবাইল নেটওয়ার্ক সেটিংস",
                () -> openSystemSettings(android.provider.Settings.ACTION_WIRELESS_SETTINGS));
        addGameToolCard("▤", "Battery Settings", "ব্যাটারি ও পাওয়ার অপশন",
                () -> openSystemSettings(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS));
        addGameToolCard("⌃", "Floating Game Panel", "গেমের পাশে টেনে সরানো যায় এমন দ্রুত সেটিংস প্যানেল",
                () -> requestFloatingAlertPermission());

        addGameSectionHeader("QUICK ACCESS", "গেম খেলার সময় দরকারি ফোন সেটিংস", 5);
        addGameToolCard("♫", "Sound Settings", "গেমের সাউন্ড ও ভলিউম নিয়ন্ত্রণ",
                () -> openSystemSettings(android.provider.Settings.ACTION_SOUND_SETTINGS));
        addGameToolCard("◐", "Do Not Disturb", "নোটিফিকেশন কমাতে DND সেটিংস খোলো",
                () -> openSystemSettings(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        addGameToolCard("▦", "Storage Settings", "ফোনের স্টোরেজ অবস্থা দেখো",
                () -> openSystemSettings(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS));

        LinearLayout footer = row();
        footer.setGravity(Gravity.CENTER_VERTICAL);
        pad(footer, 12, 10, 12, 10);
        footer.setBackground(gradient(16, Color.rgb(43, 32, 58), Color.rgb(24, 31, 48)));
        footer.addView(makeGameAnimeAvatar(6, 42), lp(42, 42));
        LinearLayout footerText = column();
        pad(footerText, 10, 0, 0, 0);
        footerText.addView(text("OVI X  •  PLAY SMART", 10, WHITE, true));
        footerText.addView(text("তোমার গেমিং সেটআপ, এক জায়গায়", 10, MUTED, false));
        footer.addView(footerText, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams footerP = lp(-1, -2);
        footerP.topMargin = dp(5);
        footerP.bottomMargin = dp(18);
        body.addView(footer, footerP);
    }

    private void addGameSectionHeader(String title, String subtitle, int animeIndex) {
        LinearLayout header = row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(makeGameAnimeAvatar(animeIndex, 42), lp(42, 42));
        LinearLayout labels = column();
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelParams.leftMargin = dp(11);
        labels.addView(text(title, 15, WHITE, true));
        TextView sub = text(subtitle, 10, MUTED, false);
        LinearLayout.LayoutParams subParams = lp(-1, -2);
        subParams.topMargin = dp(2);
        labels.addView(sub, subParams);
        header.addView(labels, labelParams);
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(8);
        params.bottomMargin = dp(7);
        body.addView(header, params);
    }

    private void addGameToolCard(String iconText, String title, String subtitle, Runnable action) {
        LinearLayout card = row();
        card.setGravity(Gravity.CENTER_VERTICAL);
        pad(card, 13, 11, 13, 11);
        card.setBackground(shape(PANEL, PURPLE2, 15));
        int animeIndex = title.contains("Display") ? 5 : title.contains("Network") ? 6
                : title.contains("Battery") ? 7 : title.contains("Alert") ? 4 : 1;
        card.addView(makeGameAnimeAvatar(animeIndex, 42), lp(42, 42));
        LinearLayout labels = column();
        labels.addView(text(title, 12, WHITE, true));
        TextView sub = text(subtitle, 10, MUTED, false);
        LinearLayout.LayoutParams sp = lp(-1, -2); sp.topMargin = dp(3);
        labels.addView(sub, sp);
        LinearLayout.LayoutParams labelP = new LinearLayout.LayoutParams(0, -2, 1);
        labelP.leftMargin = dp(10);
        card.addView(labels, labelP);
        TextView open = text("OPEN  ›", 10, WHITE, true);
        card.addView(open, lp(58, 36));
        LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(8);
        body.addView(card, cp);
        card.setOnClickListener(v -> action.run());
    }



    private void setupShizukuSupport() {
        try {
            if (!rikka.shizuku.Shizuku.pingBinder()) {
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Shizuku চালু করো")
                        .setMessage("Non-root ফোনে Shizuku ইনস্টল করে Start চাপো। Android 11+ ফোনে Wireless Debugging দিয়ে চালু করা যায়।")
                        .setNegativeButton("পরে", null)
                        .setPositiveButton("Shizuku খুলুন", (d, w) -> {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://shizuku.rikka.app/download/")));
                            } catch (Exception ignored) {}
                        }).show();
                return;
            }
            if (rikka.shizuku.Shizuku.isPreV11()) {
                showIOSMessage( "এই Shizuku সংস্করণটি সমর্থিত নয়। আপডেট করো।", Toast.LENGTH_LONG).show();
                return;
            }
            if (rikka.shizuku.Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                localPrefs().edit().putBoolean("game_mode_enabled", true).apply();
                startGameModeMonitor();
                showIOSMessage( "Shizuku প্রস্তুত • Game Mode চালু", Toast.LENGTH_SHORT).show();
                if ("Game Mode".equals(currentPage)) showPage("Game Mode", false);
            } else {
                rikka.shizuku.Shizuku.requestPermission(SHIZUKU_REQUEST_CODE);
            }
        } catch (Throwable error) {
            showIOSMessage( "Shizuku সংযোগ পাওয়া যায়নি", Toast.LENGTH_LONG).show();
        }
    }

    private void requestFloatingAlertPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 23
                && !android.provider.Settings.canDrawOverlays(this)) {
            try {
                Intent permission = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(permission);
                showIOSMessage("OVI X-এর Floating Panel অনুমতি চালু করে ফিরে আসো", Toast.LENGTH_LONG).show();
            } catch (Exception error) {
                showIOSMessage("Overlay permission settings খোলা যায়নি", Toast.LENGTH_LONG).show();
            }
            return;
        }
        try {
            SharedPreferences prefs = localPrefs();
            boolean enabled = prefs.getBoolean("floating_panel_enabled", false);
            Intent panel = new Intent(this, GameModeService.class);
            if (enabled) {
                prefs.edit().putBoolean("floating_panel_enabled", false).apply();
                panel.setAction("com.ovix.app.HIDE_PANEL");
                showIOSMessage("Floating Game Panel বন্ধ করা হয়েছে", Toast.LENGTH_SHORT).show();
            } else {
                prefs.edit().putBoolean("floating_panel_enabled", true).apply();
                panel.setAction("com.ovix.app.SHOW_PANEL");
                showIOSMessage("Floating Game Panel চালু করা হয়েছে", Toast.LENGTH_SHORT).show();
            }
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(panel);
            else startService(panel);
            if ("Game Mode".equals(currentPage)) showPage("Game Mode", false);
        } catch (Exception error) {
            showIOSMessage("Floating Game Panel চালু/বন্ধ করা যায়নি", Toast.LENGTH_LONG).show();
        }
    }

    private void openSystemSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception error) {
            showIOSMessage( "এই Settings পেজ খোলা যায়নি", Toast.LENGTH_SHORT).show();
        }
    }

    private void addGameModeLaunchCard(String title, String packageName, String action) {
        LinearLayout card = row();
        card.setGravity(Gravity.CENTER_VERTICAL);
        pad(card, 10, 9, 10, 9);
        card.setBackground(shape(PANEL, PURPLE2, 17));
        ImageView appIcon = new ImageView(this);
        try { appIcon.setImageDrawable(getPackageManager().getApplicationIcon(packageName)); }
        catch (Exception ignored) { appIcon.setImageResource(android.R.drawable.sym_def_app_icon); }
        appIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(appIcon, lp(40, 40));
        TextView name = text(title, 12, WHITE, true);
        LinearLayout.LayoutParams nameP = new LinearLayout.LayoutParams(0, -2, 1);
        nameP.leftMargin = dp(9);
        nameP.rightMargin = dp(5);
        card.addView(name, nameP);

        TextView normal = text("NORMAL", 9, WHITE, true);
        normal.setGravity(Gravity.CENTER);
        normal.setBackground(shape(PANEL2, PURPLE2, 12));
        LinearLayout.LayoutParams normalP = lp(64, 36);
        normalP.rightMargin = dp(5);
        card.addView(normal, normalP);
        normal.setOnClickListener(v -> launchGameNormally(title, packageName));

        TextView play = text("GAME MODE", 9, WHITE, true);
        play.setGravity(Gravity.CENTER);
        play.setBackground(gradient(12, Color.rgb(177, 75, 126), Color.rgb(91, 56, 125)));
        card.addView(play, lp(76, 36));
        play.setOnClickListener(v -> launchGameWithMode(title, packageName));

        LinearLayout.LayoutParams cp = lp(-1, 60);
        cp.bottomMargin = dp(7);
        body.addView(card, cp);
    }

    private static final int[] OVI_X_FPS_OPTIONS = {120, 144, 185, 285};

    private int fpsPresetIndex(int fps) {
        int best = 0;
        int distance = Integer.MAX_VALUE;
        for (int i = 0; i < OVI_X_FPS_OPTIONS.length; i++) {
            int nextDistance = Math.abs(OVI_X_FPS_OPTIONS[i] - fps);
            if (nextDistance < distance) { distance = nextDistance; best = i; }
        }
        return best;
    }

    private void addGameFpsSlider(int savedFps) {
        LinearLayout card = column();
        pad(card, 13, 12, 13, 12);
        card.setBackground(shape(PANEL, PURPLE2, 14));
        LinearLayout heading = row();
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text("FPS", 11, WHITE, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(makeGameAnimeAvatar(2, 38), lp(38, 38));
        TextView value = text(OVI_X_FPS_OPTIONS[fpsPresetIndex(savedFps)] + " FPS",
                15, Color.rgb(206, 128, 170), true);
        heading.addView(value);
        card.addView(heading);
        TextView hint = text("স্লাইডার টানলে সম্পূর্ণ FPS সংখ্যা দেখাবে", 10, MUTED, false);
        LinearLayout.LayoutParams hp = lp(-1, -2);
        hp.topMargin = dp(4);
        card.addView(hint, hp);
        SeekBar seek = new SeekBar(this);
        seek.setMax(OVI_X_FPS_OPTIONS.length - 1);
        seek.setProgress(fpsPresetIndex(savedFps));
        LinearLayout.LayoutParams seekParams = lp(-1, 42);
        seekParams.topMargin = dp(5);
        card.addView(seek, seekParams);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int index = Math.max(0, Math.min(OVI_X_FPS_OPTIONS.length - 1, progress));
                int selectedFps = OVI_X_FPS_OPTIONS[index];
                value.setText(selectedFps + " FPS");
                if (fromUser) localPrefs().edit().putInt("game_fps_target", selectedFps).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(8);
        body.addView(card, cp);
    }

    private void addGamePreferenceSlider(String title, String subtitle, int min, int max,
            int initial, java.util.function.IntConsumer onChanged, String suffix) {
        LinearLayout card = column();
        pad(card, 13, 12, 13, 12);
        card.setBackground(shape(PANEL, PURPLE2, 14));
        LinearLayout heading = row(); heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text(title, 11, WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(makeGameAnimeAvatar(suffix.equals("fps") ? 2 : 3, 38), lp(38, 38));
        TextView value = text(initial + (suffix.equals("fps") ? " FPS" : ""), 15,
            Color.rgb(206, 128, 170), true);
        heading.addView(value);
        card.addView(heading);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            TextView hint = text(subtitle, 10, MUTED, false);
            LinearLayout.LayoutParams hp = lp(-1, -2); hp.topMargin = dp(4); card.addView(hint, hp);
        }
        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(Math.max(0, Math.min(max - min, initial - min)));
        LinearLayout.LayoutParams seekParams = lp(-1, 42); seekParams.topMargin = dp(5);
        card.addView(seek, seekParams);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int selected = min + progress;
                value.setText(selected + (suffix.equals("fps") ? " FPS" : ""));
                if (fromUser) onChanged.accept(selected);
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(8);
        body.addView(card, cp);
    }

    private void showRootProfileDialog(boolean cpu) {
        final String key = cpu ? "game_cpu_profile" : "game_gpu_profile";
        final String[] options = {"Low", "Balanced", "High"};
        final String[] descriptions = {
                "কম শক্তি ব্যবহার • সমর্থিত হলে",
                "ডিভাইসের বর্তমান সেটিং বজায় রাখে",
                "সমর্থিত হলে Performance governor"
        };
        final int accent = Color.rgb(206, 128, 170);
        String current = localPrefs().getString(key, "Balanced");
        android.widget.LinearLayout content = column();
        pad(content, 16, 12, 16, 8);
        TextView hint = text((cpu ? "CPU" : "GPU")
                + " profile বেছে নাও। ফোনের Kernel support না করলে সেটিং অপরিবর্তিত থাকবে।",
                11, MUTED, false);
        content.addView(hint);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle((cpu ? "CPU" : "GPU") + " PERFORMANCE")
                .setView(content)
                .setNegativeButton("CLOSE", null)
                .create();
        for (int i = 0; i < options.length; i++) {
            final String choice = options[i];
            LinearLayout option = row();
            option.setGravity(Gravity.CENTER_VERTICAL);
            pad(option, 13, 10, 13, 10);
            boolean selected = choice.equals(current);
            option.setBackground(shape(selected ? PANEL2 : PANEL,
                    selected ? accent : PURPLE2, 15));
            LinearLayout labels = column();
            labels.addView(text(choice, 13, WHITE, true));
            TextView detail = text(descriptions[i], 10, MUTED, false);
            LinearLayout.LayoutParams detailP = lp(-1, -2);
            detailP.topMargin = dp(3);
            labels.addView(detail, detailP);
            option.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
            option.addView(text(selected ? "✓ SELECTED" : "SELECT", 9,
                    selected ? accent : WHITE, true), lp(82, 30));
            LinearLayout.LayoutParams optionP = lp(-1, -2);
            optionP.topMargin = dp(7);
            content.addView(option, optionP);
            option.setOnClickListener(v -> {
                localPrefs().edit().putString(key, choice).apply();
                dialog.dismiss();
                showIOSMessage((cpu ? "CPU" : "GPU") + " profile: " + choice,
                        Toast.LENGTH_SHORT).show();
                if (localPrefs().getBoolean("game_mode_enabled", false)) {
                    new Thread(() -> {
                        RootPerformanceController controller = new RootPerformanceController(this);
                        controller.applyProfiles(
                                localPrefs().getString("game_cpu_profile", "Balanced"),
                                localPrefs().getString("game_gpu_profile", "Balanced"));
                    }, "OVIX-ApplyProfiles").start();
                }
                showPage("Game Mode", false);
            });
        }
        dialog.show();
    }

    private void showDpiControlDialog() {
        new Thread(() -> {
            RootPerformanceController controller = new RootPerformanceController(this);
            RootPerformanceController.DpiInfo info = controller.getDpiInfo();
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (info == null || info.physical <= 0) {
                    showIOSMessage("DPI তথ্য পাওয়া যায়নি। Root অনুমতি ও ফোনের support পরীক্ষা করো।",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                LinearLayout content = column();
                pad(content, 18, 12, 18, 4);
                TextView current = text("Physical: " + info.physical + " DPI • Current: "
                        + info.current + " DPI", 12, WHITE, true);
                content.addView(current);
                TextView value = text("Scale: 100%  •  " + info.physical + " DPI", 12,
                        Color.rgb(206, 128, 170), true);
                LinearLayout.LayoutParams vp = lp(-1, -2); vp.topMargin = dp(12);
                content.addView(value, vp);
                SeekBar seek = new SeekBar(this);
                seek.setMax(40);
                seek.setProgress(20);
                content.addView(seek, lp(-1, 44));
                seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                        int percent = 80 + progress;
                        int density = Math.round(info.physical * (percent / 100f));
                        value.setText("Scale: " + percent + "%  •  " + density + " DPI");
                    }
                    @Override public void onStartTrackingTouch(SeekBar bar) {}
                    @Override public void onStopTrackingTouch(SeekBar bar) {}
                });
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Display Density (DPI)")
                        .setMessage("এটি পুরো ফোনের লেখা ও আইকনের আকার বদলাবে। নিরাপদ সীমা ৮০%–১২০%; সমস্যা হলে Reset ব্যবহার করো।")
                        .setView(content)
                        .setPositiveButton("Apply", (dialog, which) -> {
                            int percent = 80 + seek.getProgress();
                            new Thread(() -> {
                                boolean ok = controller.applyDpiPercent(percent);
                                runOnUiThread(() -> showIOSMessage(ok
                                        ? "DPI পরিবর্তন প্রয়োগ হয়েছে: " + percent + "%"
                                        : "DPI পরিবর্তন হয়নি। Root permission / device support নেই।",
                                        Toast.LENGTH_LONG).show());
                            }, "OVIX-DPI-Apply").start();
                        })
                        .setNeutralButton("Reset DPI", (dialog, which) -> new Thread(() -> {
                            boolean ok = controller.resetDpi();
                            runOnUiThread(() -> showIOSMessage(ok ? "DPI আগের অবস্থায় Reset হয়েছে"
                                    : "DPI Reset করা যায়নি", Toast.LENGTH_LONG).show());
                        }, "OVIX-DPI-Reset").start())
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }, "OVIX-DPI-Detect").start();
    }

    private void showDeviceStatusDialog() {
        String batteryText = "তথ্য পাওয়া যায়নি";
        try {
            android.os.BatteryManager battery = (android.os.BatteryManager) getSystemService(BATTERY_SERVICE);
            if (battery != null) {
                int level = battery.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (level >= 0) batteryText = level + "%";
            }
        } catch (Exception ignored) {}

        String memoryText = "তথ্য পাওয়া যায়নি";
        try {
            android.app.ActivityManager manager =
                    (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (manager != null) {
                android.app.ActivityManager.MemoryInfo memory = new android.app.ActivityManager.MemoryInfo();
                manager.getMemoryInfo(memory);
                long totalMb = memory.totalMem / (1024L * 1024L);
                long availableMb = memory.availMem / (1024L * 1024L);
                long usedMb = Math.max(0L, totalMb - availableMb);
                memoryText = usedMb + " MB / " + totalMb + " MB ব্যবহৃত";
            }
        } catch (Exception ignored) {}

        String thermalText = "Android Thermal API সমর্থিত নয়";
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            try {
                android.os.PowerManager power =
                        (android.os.PowerManager) getSystemService(POWER_SERVICE);
                if (power != null) {
                    int thermal = power.getCurrentThermalStatus();
                    switch (thermal) {
                        case 0: thermalText = "স্বাভাবিক"; break;
                        case 1: thermalText = "হালকা উষ্ণ"; break;
                        case 2: thermalText = "মাঝারি"; break;
                        case 3: thermalText = "গরম"; break;
                        case 4: thermalText = "অতিরিক্ত গরম"; break;
                        case 5: thermalText = "জরুরি"; break;
                        case 6: thermalText = "বন্ধ হওয়ার ঝুঁকি"; break;
                        default: thermalText = "অজানা";
                    }
                }
            } catch (Exception ignored) { thermalText = "পড়া যায়নি"; }
        }

        String message = "Battery: " + batteryText
                + "\nRAM: " + memoryText
                + "\nThermal: " + thermalText
                + "\n\nএগুলো ডিভাইসের বর্তমান তথ্য। ফোন গরম হলে বিরতি নাও; এই অ্যাপ তাপমাত্রা বা সুরক্ষা সীমা বন্ধ করে না।";
        new android.app.AlertDialog.Builder(this)
                .setTitle("OVI X • DEVICE HEALTH")
                .setMessage(message)
                .setPositiveButton("Refresh", (dialog, which) -> showDeviceStatusDialog())
                .setNegativeButton("Close", null)
                .show();
    }

    private void showSessionTimerDialog() {
        final String[] choices = {"১৫ মিনিট", "৩০ মিনিট", "৪৫ মিনিট", "৬০ মিনিট"};
        final long[] durations = {15L, 30L, 45L, 60L};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Gaming Session Timer")
                .setItems(choices, (dialog, which) -> {
                    if (gamingSessionTimer != null) {
                        gamingSessionTimer.cancel();
                        gamingSessionTimer = null;
                    }
                    final TextView timerLabel = text("সময় গণনা হচ্ছে…", 22, WHITE, true);
                    timerLabel.setGravity(Gravity.CENTER);
                    pad(timerLabel, 20, 24, 20, 24);
                    final long durationMs = durations[which] * 60L * 1000L;
                    final android.app.AlertDialog timerDialog =
                            new android.app.AlertDialog.Builder(this)
                                    .setTitle("Gaming Session")
                                    .setView(timerLabel)
                                    .setPositiveButton("Stop Timer", null)
                                    .setNegativeButton("Close", null)
                                    .create();
                    timerDialog.setOnShowListener(ignored -> {
                        timerDialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                                .setOnClickListener(v -> {
                                    if (gamingSessionTimer != null) {
                                        gamingSessionTimer.cancel();
                                        gamingSessionTimer = null;
                                    }
                                    timerDialog.dismiss();
                                    showIOSMessage( "Session timer বন্ধ হয়েছে", Toast.LENGTH_SHORT).show();
                                });
                    });
                    gamingSessionTimer = new android.os.CountDownTimer(durationMs, 1000L) {
                        @Override public void onTick(long millisUntilFinished) {
                            long seconds = millisUntilFinished / 1000L;
                            timerLabel.setText(String.format(java.util.Locale.getDefault(),
                                    "%02d:%02d বাকি", seconds / 60L, seconds % 60L));
                        }
                        @Override public void onFinish() {
                            gamingSessionTimer = null;
                            timerLabel.setText("সময় শেষ — একটু বিরতি নাও");
                            showIOSMessage(
                                    "Gaming session শেষ। একটু বিরতি নাও।", Toast.LENGTH_LONG).show();
                        }
                    };
                    timerDialog.show();
                    gamingSessionTimer.start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void buildReels() {
        banner("OVI X REELS", "Short videos and creator posts", "REFRESH",
            () -> showPage("Reels"));
        TextView note = text("OVI X-এ প্রকাশিত Reels এখানে দেখা যাবে। ভিডিও প্রকাশ করতে হলে অনুমোদিত content link যোগ করতে হবে।", 11, MUTED, false);
        pad(note, 12, 10, 12, 10);
        note.setBackground(shape(PANEL, PURPLE2, 14));
        body.addView(note, lp(-1, -2));

        section("LATEST REELS", "", null);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            body.addView(text("Reels দেখতে Login করো।", 12, MUTED, false));
            return;
        }
        FirebaseFirestore.getInstance().collection("content")
            .whereEqualTo("category", "Reels").limit(30).get()
            .addOnSuccessListener(snapshot -> {
                if (!"Reels".equals(currentPage) || isFinishing()) return;
                if (snapshot.isEmpty()) {
                    body.addView(text("এখনো কোনো Reels প্রকাশ করা হয়নি।", 12, MUTED, false));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title = doc.getString("title");
                    String description = doc.getString("description");
                    String url = doc.getString("url");
                    String imageUrl = doc.getString("imageUrl");
                    if (title == null) title = "OVI X Reel";
                    if (description == null) description = "";
                    if (url == null || !url.startsWith("https://")) continue;
                    LinearLayout card = column();
                    pad(card, 12, 10, 12, 10);
                    card.setBackground(shape(PANEL, PURPLE2, 16));
                    if (imageUrl != null && imageUrl.startsWith("https://")) {
                        ImageView thumbnail = new ImageView(this);
                        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        card.addView(thumbnail, lp(-1, 170));
                        loadCardImage(thumbnail, imageUrl);
                    }
                    card.addView(text(title, 14, WHITE, true));
                    if (!description.isEmpty()) card.addView(text(description, 10, MUTED, false));
                    TextView play = text("WATCH REEL  ▶", 11, WHITE, true);
                    play.setGravity(Gravity.CENTER);
                    play.setBackground(shape(PURPLE2, PURPLE, 13));
                    LinearLayout.LayoutParams pp = lp(-1, 40);
                    pp.topMargin = dp(8);
                    card.addView(play, pp);
                    card.setOnClickListener(v -> openUrl(url));
                    LinearLayout.LayoutParams cardParams = lp(-1, -2);
                    cardParams.topMargin = dp(9);
                    body.addView(card, cardParams);
                }
            })
            .addOnFailureListener(error -> {
                if ("Reels".equals(currentPage)) body.addView(text("Reels লোড হয়নি। Internet ও Firestore Rules পরীক্ষা করো।", 11, MUTED, false));
            });
    }

    private void buildVideosMusic() {
        banner("OVI X MEDIA", "Watch videos and listen to music", "REFRESH",
            () -> showPage("Videos & Music"));
        addWebEntry("YouTube", "ভিডিও ও Shorts দেখো", "https://www.youtube.com", "Online", "Video");
        addWebEntry("YouTube Music", "গান ও প্লেলিস্ট", "https://music.youtube.com", "Online", "Music");
        addWebEntry("Spotify", "গান ও পডকাস্ট", "https://open.spotify.com", "Online", "Music");
        addWebEntry("SoundCloud", "নতুন অডিও খুঁজে নাও", "https://soundcloud.com", "Online", "Music");
    }

    // Dedicated support page keeps external contact links away from the Home feed.

    // Scrollable Game Shop catalogue. No payment is accepted until an authorised
    // supplier and server-side verified payment gateway are configured.
    private void buildGameShop() {
        banner("OVI X GAME TOP-UP", "Choose a game or digital service to view available packages", "SUPPORT",
            () -> showPage("Support"));
        TextView safety=text("নিরাপদ অর্ডার: Player UID ও Server ছাড়া কোনো password, PIN বা OTP দেবে না। যাচাইকৃত supplier ও payment connection সক্রিয় না হওয়া পর্যন্ত পেমেন্ট বা ডেলিভারি সম্পন্ন হবে না।",10,MUTED,false);
        pad(safety,12,10,12,10);
        safety.setBackground(shape(Color.rgb(255,255,255),Color.rgb(230,224,242),14));
        body.addView(safety,lp(-1,-2));
        section("SELECT A SERVICE","",null);
        String[][] cats={
            {"Free Fire Top-Up","Diamonds • Weekly • Monthly","game"},
            {"Free Fire Membership","Weekly and monthly plans","apps"},
            {"eFootball","Coins and event packages","apps"},
            {"PUBG Mobile","UC packages","game"},
            {"TikTok Coins","Digital coin packages","wallet"},
            {"Voucher & Gift Cards","Available vouchers","download"}
        };
        for(String[] c:cats){
            LinearLayout card=row();
            card.setGravity(Gravity.CENTER_VERTICAL);
            pad(card,13,12,13,12);
            card.setBackground(shape(Color.WHITE,Color.rgb(229,224,240),17));
            AppIconView icon=new AppIconView(c[2],Color.rgb(105,76,166));
            card.addView(icon,lp(48,48));
            LinearLayout info=column();
            info.setPadding(dp(12),0,dp(4),0);
            info.addView(text(c[0],14,WHITE,true));
            info.addView(text(c[1],10,MUTED,false));
            card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            card.addView(text("›",25,Color.rgb(104,76,164),true));
            LinearLayout.LayoutParams params=lp(-1,-2);
            params.topMargin=dp(8);
            body.addView(card,params);
            card.setOnClickListener(v->showGameShopPackages(c[0]));
        }
        space(12);
        section("ORDER SAFETY","",null);
        body.addView(text("অর্ডার দেওয়ার আগে Player ID ও Server নিজে মিলিয়ে নেবে। ভুল UID দিলে ডেলিভারি ব্যর্থ হতে পারে। অর্ডার ও পেমেন্টের বাস্তব ব্যবস্থা চালু করার আগে অনুমোদিত supplier এবং নিরাপদ payment verification যুক্ত করতে হবে।",10,MUTED,false));
    }

    private String[] gameShopPackages(String c) {
        switch(c) {
        case "Premium User": return new String[]{"Weekly offer — ৳155","Monthly offer — ৳755","Weekly Lite — ৳39"};
        case "E FOOTBALL EVENT": return new String[]{"500 Coin — ৳400","1500 Coin — ৳1320","4500 Coin — ৳3550"};
        case "Mystery Box Offer": return new String[]{"Mini Mystery Box — ৳20","Lucky Mystery Box — ৳45","Silver Mystery Box — ৳99","Gold Mystery Box — ৳199","Diamond Mystery Box — ৳499"};
        case "TikTok Real Like Followers": return new String[]{"এই সার্ভিসের নির্ভরযোগ্যতা বা প্ল্যাটফর্ম নীতিমালা নিশ্চিত নয়; তাই অ্যাপ থেকে কেনা আপাতত বন্ধ।"};
        case "200 Like প্রতিদিন // FF Account": return new String[]{"100 Like — ৳6","200 Likes Instant — ৳10","400 Like / 2 days — ৳20","600 Like / 3 days — ৳30","1000 Like / 5 days — ৳40","1400 Like / 7 days — ৳55","2000 Like / 10 days — ৳80","3000 Like / 15 days — ৳120","4000 Like / 20 days — ৳160","6000 Like / 30 days — ৳280","12000 Like / 60 days — ৳480"};
        case "UID TOPUP BD": return new String[]{"Weekly — ৳156","Monthly — ৳770","25 Diamond — ৳21","50 Diamond — ৳36","100 Diamond — ৳72","115 Diamond — ৳77","240 Diamond — ৳153","355 Diamond — ৳230","505 Diamond — ৳327","610 Diamond — ৳385","850 Diamond — ৳540","1000 Diamond — ৳660","1240 Diamond — ৳780","1505 Diamond — ৳960","2000 Diamond — ৳1270","2530 Diamond — ৳1550","3030 Diamond — ৳1900","5060 Diamond — ৳3100","7590 Diamond — ৳4650","10120 Diamond — ৳6080","15180 Diamond — ৳9120","20240 Diamond — ৳12160"};
        case "Weekly / Monthly": return new String[]{"Weekly — ৳156","Monthly — ৳770","2X Weekly — ৳312","2X Monthly — ৳1540","3X Weekly — ৳468","3X Monthly — ৳2310","4X Weekly — ৳624","4X Monthly — ৳3080","5X Weekly — ৳780","5X Monthly — ৳3850","10X Weekly — ৳1560","10X Monthly — ৳7700","1 Monthly + 1 Weekly — ৳926","1 Monthly + 2X Weekly — ৳1085"};
        case "Weekly Lite (BD Server)": return new String[]{"1X Weekly Lite — ৳40","2X Weekly Lite — ৳80","3X Weekly Lite — ৳120","5X Weekly Lite — ৳200","10X Weekly Lite — ৳400","20X Weekly Lite — ৳800"};
        case "Level Up Pass (BD)": return new String[]{"Lvl up 6 (120 Diamond) — ৳40","Lvl up 10 (200 Diamond) — ৳70","Lvl up 15 (200 Diamond) — ৳70","Lvl up 20 (200 Diamond) — ৳70","Lvl up 25 (200 Diamond) — ৳70","Lvl up 30 (350 Diamond) — ৳95","Full Level Up (1270 Diamond) — ৳400"};
        case "UID Topup Indonesia Server": return new String[]{"Indo 5 Diamond — ৳10","Indo 50 Diamond — ৳60","Indo 70 Diamond — ৳82","Indo 140 Diamond — ৳165","Indo 355 Diamond — ৳385","Indo 720 Diamond — ৳740","Indo Weekly — ৳240","Indo Monthly — ৳670","Indo Level Up — ৳460","Indo Booyah Pass — ৳360"};
        case "Unipin Voucher (BD)": return new String[]{"25 Diamond Voucher — ৳20","50 Diamond Voucher — ৳36","115 Diamond Voucher — ৳76","240 Diamond Voucher — ৳152","610 Diamond Voucher — ৳385","1240 Diamond Voucher — ৳768","2530 Diamond Voucher — ৳1540","Weekly Voucher — ৳153","Monthly Voucher — ৳758"};
        case "Tiktok Coin Sell": return new String[]{"140 Coin Instant — ৳260","210 Coin Instant — ৳390","280 Coin Instant — ৳520","350 Coin Instant — ৳650","700 Coin Instant — ৳1300","1050 Coin Instant — ৳1950","1400 Coin Instant — ৳2600"};
        case "E-Football PES": return new String[]{"Hamza Choudhury + 10 Coin Event — ৳115","Luis Suarez + 50 Coin Event — ৳125","Iker Casillas + 100 Coin Event — ৳330","100 Coin — ৳130","300 Coin — ৳360","500 Coin — ৳610","1000 Coin — ৳1200","2130 Coin — ৳2450","3250 Coin — ৳3600","5700 Coin — ৳5900","12800 Coin — ৳12750"};
        default: return new String[]{"প্যাকেজ পাওয়া যায়নি।"};
        }
    }

    private void showGameShopPackages(String category) {
        new android.app.AlertDialog.Builder(this)
            .setTitle(category)
            .setMessage("এই সার্ভিসের যাচাইকৃত supplier, live package list এবং নিরাপদ payment verification এখনো সংযুক্ত হয়নি। তাই কোনো অর্ডার, পেমেন্ট বা delivery চালু নেই।")
            .setPositiveButton("ঠিক আছে",null)
            .show();
    }

    private void buildGuide() {
        banner("OVI X • QUICK GUIDE", "প্রতিটি ফিচার কী কাজ করে এবং কীভাবে ব্যবহার করবে", "HOME",
            () -> showPage("Home"));
        addGuideItem("Google / Guest Login", "Google account দিয়ে প্রোফাইল ও ব্যক্তিগত মেসেজ ব্যবহার করো। Guest হিসেবে সাধারণ ফিচার ঘুরে দেখতে পারো।", "Login", "LOGIN");
        addGuideItem("Games & Apps", "অ্যাপ ও গেমের তথ্য দেখো; উপলভ্য হলে Google Play-তে খুলে ইনস্টল করো।", "Games", "EXPLORE");
        addGuideItem("Education", "বিনামূল্যের শেখার সাইট, বই ও বিজ্ঞান রিসোর্স খোলো।", "Education", "LEARN");
        addGuideItem("Community", "OVI X সদস্যদের সঙ্গে পাবলিক আলোচনা করো। ভদ্র ভাষা ব্যবহার করো এবং ব্যক্তিগত তথ্য দিও না।", "Community", "OPEN CHAT");
        addGuideItem("Messenger", "অন্য সদস্যের OVI X User ID দিয়ে ব্যক্তিগত টেক্সট মেসেজ পাঠাও। Google Login প্রয়োজন।", "Messenger", "MESSAGE");
        addGuideItem("Marketplace", "অফিসিয়াল ওয়েবসাইট ও প্রকাশিত কমিউনিটি লিস্টিং দেখো। নিজের লিংক জমা দিলে Owner যাচাইয়ের পর প্রকাশ হবে।", "Marketplace", "BROWSE");
        addGuideItem("Files & Downloads", "প্রকাশিত HTTPS ফাইল লিংক থেকে Android Download Manager দিয়ে ডাউনলোড করো।", "Files", "DOWNLOADS");
        addGuideItem("Profile, Saved & History", "নিজের নাম/ছবি দেখো, পছন্দের আইটেম Save করো এবং আগে খোলা আইটেম History-তে দেখো।", "Profile", "MY PROFILE");
        addGuideItem("VIP Zone", "এখন এটি Preview মাত্র। বাস্তব পেমেন্ট বা পেইড VIP সদস্যপদ এখনো চালু নেই।", "VIP Zone", "PREVIEW");
        addGuideItem("Support", "OVI X-এর প্রকাশিত যোগাযোগ ও সহায়তার লিংক দেখো।", "Support", "GET HELP");
        addGuideItem("Connection Check", "Login, internet ও Firestore-এর অনলাইন অনুমতি পরীক্ষা করো।", "Connection Check", "CHECK STATUS");
        TextView note=text("নোট: কিছু অনলাইন কনটেন্ট, চ্যাট ও Marketplace ফিচার Firebase Rules এবং ইন্টারনেট সংযোগের ওপর নির্ভর করে। কোনো ফিচার কাজ না করলে পরে দেখানো error message অনুসরণ করো।",10,MUTED,false);
        pad(note,12,10,12,10);
        note.setBackground(shape(PANEL,Color.rgb(61,105,100),14));
        LinearLayout.LayoutParams np=lp(-1,-2); np.topMargin=dp(10); body.addView(note,np);
    }


    private void buildSmartAutoOptimizer() {
        banner("SMART AUTO", "DEVICE PERFORMANCE", "RESCAN",
                () -> showPage("Smart Auto Optimizer"));

        LinearLayout device = column();
        pad(device, 16, 14, 16, 14);
        device.setBackground(gradient(22, Color.rgb(75, 45, 92), Color.rgb(30, 35, 55)));
        device.addView(text("DEVICE", 10, Color.rgb(220, 190, 215), true));
        device.addView(text(android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL,
                17, WHITE, true));
        TextView hardware = text("SCANNING…", 10, MUTED, false);
        LinearLayout.LayoutParams hp = lp(-1, -2);
        hp.topMargin = dp(8);
        device.addView(hardware, hp);
        body.addView(device, lp(-1, -2));

        section("SYSTEM STATUS", "↻", () -> showPage("Smart Auto Optimizer"));
        LinearLayout capability = column();
        pad(capability, 14, 12, 14, 12);
        capability.setBackground(shape(PANEL, Color.rgb(90, 70, 105), 16));
        TextView rootStatus = text("ROOT  •  SCANNING", 11, MUTED, true);
        TextView shizukuStatus = text("SHIZUKU  •  SCANNING", 11, MUTED, true);
        TextView cpuGpuStatus = text("CPU / GPU  •  SCANNING", 11, MUTED, true);
        TextView ramStatus = text("MEMORY  •  SCANNING", 11, MUTED, true);
        TextView thermalStatus = text("THERMAL  •  SCANNING", 11, MUTED, true);
        capability.addView(rootStatus);
        capability.addView(shizukuStatus);
        capability.addView(cpuGpuStatus);
        capability.addView(ramStatus);
        capability.addView(thermalStatus);
        body.addView(capability, lp(-1, -2));

        LinearLayout autoCard = column();
        pad(autoCard, 15, 14, 15, 14);
        autoCard.setBackground(gradient(22, Color.rgb(90, 48, 112), Color.rgb(34, 36, 58)));
        autoCard.addView(text("SMART AUTO", 14, Color.WHITE, true));
        Switch autoSwitch = new Switch(this);
        autoSwitch.setText("Enable");
        autoSwitch.setTextColor(Color.WHITE);
        autoSwitch.setTextSize(13);
        autoSwitch.setChecked(localPrefs().getBoolean("smart_auto_optimizer_enabled", false));
        LinearLayout.LayoutParams swp = lp(-1, 50);
        swp.topMargin = dp(8);
        autoCard.addView(autoSwitch, swp);
        TextView lastResult = text(localPrefs().getString("smart_auto_last_result", "READY"),
                10, Color.rgb(220, 220, 230), false);
        LinearLayout.LayoutParams lrp = lp(-1, -2);
        lrp.topMargin = dp(5);
        autoCard.addView(lastResult, lrp);
        body.addView(autoCard, lp(-1, -2));

        autoSwitch.setOnCheckedChangeListener((button, enabled) -> {
            if (enabled && !hasGameModeAccess()) {
                autoSwitch.setChecked(false);
                showIOSMessage("Root or Shizuku access required", Toast.LENGTH_LONG).show();
                requestGameModeAccess();
                return;
            }
            localPrefs().edit().putBoolean("smart_auto_optimizer_enabled", enabled).apply();
            if (enabled) {
                localPrefs().edit().putBoolean("game_mode_enabled", true).apply();
                startGameModeMonitor();
                showIOSMessage("Smart Auto enabled", Toast.LENGTH_SHORT).show();
            } else {
                new Thread(() -> new RootPerformanceController(this).restoreOriginal(),
                        "OVIX-AutoRestore").start();
                showIOSMessage("Smart Auto disabled", Toast.LENGTH_SHORT).show();
            }
        });

        new Thread(() -> {
            DeviceCapabilityScanner.Report report = DeviceCapabilityScanner.scan(this);
            RootPerformanceController controller = new RootPerformanceController(this);
            report.root = controller.hasRootAccess();
            report.governorSummary = report.root
                    ? controller.getGovernorSupportSummary() : "Unavailable";
            String thermal;
            switch (report.thermalStatus) {
                case 0: thermal = "Normal"; break;
                case 1: thermal = "Light"; break;
                case 2: thermal = "Moderate"; break;
                case 3: thermal = "Severe"; break;
                case 4: thermal = "Critical"; break;
                case 5: thermal = "Emergency"; break;
                case 6: thermal = "Shutdown"; break;
                default: thermal = "N/A";
            }
            final String hardwareText = "SoC  " + report.soc
                    + "\nCPU  " + report.cpu + "  •  " + report.cores + " cores"
                    + "\nGPU  " + report.gpuHint
                    + "\nAndroid  " + android.os.Build.VERSION.RELEASE
                    + "\nKernel  " + report.kernel;
            final String governorText = report.governorSummary;
            final String ramText = "RAM  " + (report.totalRamMb / 1024L) + " GB  •  "
                    + (report.availableRamMb / 1024L) + " GB free";
            final String thermalText = "THERMAL  •  " + thermal
                    + (report.batteryTempTenths >= 0
                        ? "  •  " + String.format(Locale.US, "%.1f°C",
                            report.batteryTempTenths / 10f) : "");
            runOnUiThread(() -> {
                if (!"Smart Auto Optimizer".equals(currentPage)) return;
                hardware.setText(hardwareText);
                rootStatus.setText("ROOT  •  " + (report.root ? "AVAILABLE" : "UNAVAILABLE"));
                rootStatus.setTextColor(report.root ? Color.rgb(90, 190, 130) : MUTED);
                shizukuStatus.setText("SHIZUKU  •  " + (report.shizuku ? "CONNECTED" : "OFFLINE"));
                shizukuStatus.setTextColor(report.shizuku ? Color.rgb(90, 190, 130) : MUTED);
                cpuGpuStatus.setText("CPU / GPU  •  " + governorText);
                ramStatus.setText(ramText);
                thermalStatus.setText(thermalText);
                lastResult.setText(localPrefs().getString("smart_auto_last_result", "READY"));
            });
        }, "OVIX-FullDeviceScan").start();

        section("GAME MODE", "OPEN", () -> showPage("Game Mode"));
        section("DEVICE DIAGNOSTICS", "OPEN", () -> showPage("Device Diagnostics"));
    }

    private void buildFreeFireUidChecker() {
        banner("FREE FIRE UID CHECKER", "Look up public player profile information", "CLEAR",
                () -> showPage("Free Fire UID Checker", false));

        usageSummaryCard("PLAYER LOOKUP", "Search by UID",
                "Enter a Free Fire player UID to request the profile from the external service.");

        EditText uidInput = new EditText(this);
        uidInput.setSingleLine(true);
        uidInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        uidInput.setTextSize(16);
        uidInput.setTextColor(WHITE);
        uidInput.setHintTextColor(MUTED);
        uidInput.setHint("Enter Player UID");
        uidInput.setPadding(dp(15), 0, dp(15), 0);
        uidInput.setBackground(shape(PANEL2, PURPLE2, 16));
        LinearLayout.LayoutParams inputParams = lp(-1, 52);
        inputParams.bottomMargin = dp(10);
        body.addView(uidInput, inputParams);

        TextView search = text("SEARCH PLAYER  →", 13, WHITE, true);
        search.setGravity(Gravity.CENTER);
        search.setBackground(gradient(16, Color.rgb(126, 67, 170), Color.rgb(67, 91, 185)));
        body.addView(search, lp(-1, 48));

        TextView status = text("Ready to search", 11, MUTED, false);
        LinearLayout.LayoutParams statusParams = lp(-1, -2);
        statusParams.topMargin = dp(10);
        body.addView(status, statusParams);

        LinearLayout results = column();
        LinearLayout.LayoutParams resultsParams = lp(-1, -2);
        resultsParams.topMargin = dp(12);
        body.addView(results, resultsParams);

        TextView privacy = text("Privacy: the UID you enter is sent to a third-party lookup API. Do not enter passwords, OTPs, or account credentials.",
                10, MUTED, false);
        privacy.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams privacyParams = lp(-1, -2);
        privacyParams.topMargin = dp(15);
        body.addView(privacy, privacyParams);

        search.setOnClickListener(v -> {
            String uid = uidInput.getText().toString().trim();
            if (!uid.matches("[0-9]{5,15}")) {
                uidInput.setError("Enter a valid numeric UID");
                return;
            }
            search.setEnabled(false);
            search.setAlpha(0.6f);
            status.setText("Connecting to player info service…");
            results.removeAllViews();

            new Thread(() -> {
                HttpURLConnection connection = null;
                String responseText = "";
                int responseCode = -1;
                String errorMessage = null;
                try {
                    URL endpoint = new URL("https://auraffxserverinfocheckerapi.onrender.com/api/player?uid=" + Uri.encode(uid));
                    connection = (HttpURLConnection) endpoint.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(12000);
                    connection.setReadTimeout(18000);
                    connection.setRequestProperty("Accept", "application/json");
                    connection.setRequestProperty("User-Agent", "OVI-X-Panel");
                    responseCode = connection.getResponseCode();
                    InputStream stream = responseCode >= 200 && responseCode < 400
                            ? connection.getInputStream() : connection.getErrorStream();
                    if (stream != null) {
                        java.util.Scanner scanner = new java.util.Scanner(stream, "UTF-8").useDelimiter("\\A");
                        responseText = scanner.hasNext() ? scanner.next() : "";
                        scanner.close();
                    }
                    if (responseCode < 200 || responseCode >= 300) {
                        errorMessage = "Service returned HTTP " + responseCode;
                    }
                } catch (Exception error) {
                    errorMessage = error.getMessage() == null ? "Network request failed" : error.getMessage();
                } finally {
                    if (connection != null) connection.disconnect();
                }

                final String payload = responseText;
                final String failure = errorMessage;
                final int code = responseCode;
                runOnUiThread(() -> {
                    search.setEnabled(true);
                    search.setAlpha(1f);
                    if (isFinishing()) return;
                    if (failure != null) {
                        status.setText("Lookup failed • " + failure);
                        return;
                    }
                    try {
                        JSONObject json = new JSONObject(payload);
                        if (json.length() == 0) {
                            status.setText("No player information was returned.");
                            return;
                        }
                        status.setText("Player data received • HTTP " + code);
                        addPlayerInfoRows(results, json);
                    } catch (Exception parseError) {
                        status.setText("The service returned an unreadable response.");
                        TextView detail = text(payload.length() > 1200
                                ? payload.substring(0, 1200) : payload, 10, MUTED, false);
                        detail.setTextIsSelectable(true);
                        results.addView(detail, lp(-1, -2));
                    }
                });
            }).start();
        });
    }

    private void addPlayerInfoRows(LinearLayout container, JSONObject data) {
        java.util.Iterator<String> keys = data.keys();
        boolean added = false;
        while (keys.hasNext()) {
            String key = keys.next();
            Object raw = data.opt(key);
            if (raw == null || raw == JSONObject.NULL) continue;
            String value = raw instanceof JSONObject || raw instanceof JSONArray
                    ? raw.toString() : String.valueOf(raw);
            if (value.trim().isEmpty()) continue;
            LinearLayout card = column();
            pad(card, 13, 11, 13, 11);
            card.setBackground(shape(PANEL, PURPLE2, 15));
            card.addView(text(key.replace('_', ' ').toUpperCase(Locale.ROOT), 9, MUTED, true));
            TextView valueView = text(value, 13, WHITE, false);
            valueView.setTextIsSelectable(true);
            valueView.setLineSpacing(dp(2), 1f);
            LinearLayout.LayoutParams valueParams = lp(-1, -2);
            valueParams.topMargin = dp(5);
            card.addView(valueView, valueParams);
            LinearLayout.LayoutParams cardParams = lp(-1, -2);
            cardParams.bottomMargin = dp(7);
            container.addView(card, cardParams);
            added = true;
        }
        if (!added) {
            container.addView(text("No public player fields were returned.", 12, MUTED, false),
                    lp(-1, -2));
        }
    }

    private void buildDeviceDiagnostics() {
        banner("Device Health Center".equals(currentPage) ? "DEVICE HEALTH CENTER" : "DEVICE DIAGNOSTICS",
                "Live hardware and battery information", "RESCAN",
                () -> showPage(currentPage, false));

        String deviceName = android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL;
        usageSummaryCard("DEVICE", deviceName,
                "Android " + android.os.Build.VERSION.RELEASE + " • API " + android.os.Build.VERSION.SDK_INT);

        android.app.ActivityManager.MemoryInfo memory = new android.app.ActivityManager.MemoryInfo();
        android.app.ActivityManager activityManager =
                (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (activityManager != null) activityManager.getMemoryInfo(memory);
        long totalRam = Math.max(0L, memory.totalMem);
        long availableRam = Math.max(0L, memory.availMem);
        long usedRam = Math.max(0L, totalRam - availableRam);
        usageSummaryCard("SYSTEM MEMORY",
                String.format(Locale.US, "%.2f GB used / %.2f GB total",
                        usedRam / 1073741824d, totalRam / 1073741824d),
                String.format(Locale.US, "%.2f GB available • System-wide memory",
                        availableRam / 1073741824d));

        try {
            android.os.StatFs storage = new android.os.StatFs(Environment.getDataDirectory().getPath());
            long totalStorage = storage.getTotalBytes();
            long freeStorage = storage.getAvailableBytes();
            usageSummaryCard("INTERNAL STORAGE",
                    String.format(Locale.US, "%.1f GB free / %.1f GB total",
                            freeStorage / 1073741824d, totalStorage / 1073741824d),
                    "Available internal shared storage reported by Android");
        } catch (Exception error) {
            usageSummaryCard("INTERNAL STORAGE", "Unavailable", "Android did not provide storage details");
        }

        android.content.Intent battery = registerReceiver(null,
                new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1);
            int percent = level >= 0 && scale > 0 ? Math.round(level * 100f / scale) : -1;
            int tempTenths = battery.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1);
            int health = battery.getIntExtra(android.os.BatteryManager.EXTRA_HEALTH,
                    android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN);
            String healthText;
            switch (health) {
                case android.os.BatteryManager.BATTERY_HEALTH_GOOD: healthText = "Good"; break;
                case android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT: healthText = "Overheat"; break;
                case android.os.BatteryManager.BATTERY_HEALTH_DEAD: healthText = "Dead"; break;
                case android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: healthText = "Over voltage"; break;
                case android.os.BatteryManager.BATTERY_HEALTH_COLD: healthText = "Cold"; break;
                default: healthText = "Not reported";
            }
            usageSummaryCard("BATTERY", percent >= 0 ? percent + "% • " + healthText : healthText,
                    "Battery level and health status reported by the device");
            usageSummaryCard("BATTERY TEMPERATURE", tempTenths >= 0
                    ? String.format(Locale.US, "%.1f°C", tempTenths / 10f) : "Not available",
                    "Battery sensor reading; this is not CPU or GPU temperature");
        } else {
            usageSummaryCard("BATTERY", "Unavailable", "Battery information was not returned");
        }

        float refreshRate = 0f;
        try {
            android.view.Display display = getWindowManager().getDefaultDisplay();
            if (display != null) refreshRate = display.getRefreshRate();
        } catch (Exception ignored) {}
        usageSummaryCard("DISPLAY REFRESH RATE", refreshRate > 0f
                ? String.format(Locale.US, "%.0f Hz", refreshRate) : "Not available",
                "Screen refresh rate • Not the game's actual FPS");

        String thermalText = "Not available on this Android version";
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            try {
                android.os.PowerManager power = (android.os.PowerManager) getSystemService(POWER_SERVICE);
                if (power != null) {
                    switch (power.getCurrentThermalStatus()) {
                        case android.os.PowerManager.THERMAL_STATUS_NONE: thermalText = "Normal"; break;
                        case android.os.PowerManager.THERMAL_STATUS_LIGHT: thermalText = "Light"; break;
                        case android.os.PowerManager.THERMAL_STATUS_MODERATE: thermalText = "Moderate"; break;
                        case android.os.PowerManager.THERMAL_STATUS_SEVERE: thermalText = "Severe"; break;
                        case android.os.PowerManager.THERMAL_STATUS_CRITICAL: thermalText = "Critical"; break;
                        case android.os.PowerManager.THERMAL_STATUS_EMERGENCY: thermalText = "Emergency"; break;
                        case android.os.PowerManager.THERMAL_STATUS_SHUTDOWN: thermalText = "Shutdown"; break;
                        default: thermalText = "Unknown";
                    }
                }
            } catch (Exception ignored) { thermalText = "Not exposed by this device"; }
        }
        usageSummaryCard("ANDROID THERMAL STATUS", thermalText,
                "System thermal status • Sensor availability varies by device");

        android.os.PowerManager powerManager = (android.os.PowerManager) getSystemService(POWER_SERVICE);
        usageSummaryCard("POWER MODE", powerManager != null && powerManager.isPowerSaveMode()
                ? "Battery Saver ON" : "Standard power mode",
                "Android power-saving state");
        String[] abis = android.os.Build.SUPPORTED_ABIS;
        usageSummaryCard("PROCESSOR", Runtime.getRuntime().availableProcessors() + " available cores",
                abis == null || abis.length == 0 ? "ABI information unavailable"
                        : "Supported ABI: " + abis[0]);

        section("GAME MODE", "OPEN", () -> showPage("Game Mode"));
        TextView note = text("OVI X reports only values Android exposes. Display Hz is not game FPS, and battery temperature is not CPU/GPU temperature. No hidden game data is read.",
                10, MUTED, false);
        note.setLineSpacing(dp(3), 1f);
        body.addView(note, lp(-1, -2));
    }

    private void buildConnectionCheck() {
        banner("OVI X • CONNECTION CHECK", "অনলাইন ফিচার চালু আছে কি না পরীক্ষা করো", "RETRY",
            () -> showPage("Connection Check"));

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        LinearLayout authCard = column();
        pad(authCard, 13, 12, 13, 12);
        authCard.setBackground(shape(PANEL, Color.rgb(61,105,100), 15));
        authCard.addView(text("ACCOUNT STATUS", 10, Color.rgb(177,204,197), true));
        authCard.addView(text(user == null ? "Login করা নেই" :
            (user.isAnonymous() ? "Guest Login সক্রিয়" :
                "Google / Registered Login সক্রিয়"), 13, WHITE, true));
        TextView uidHint = text(user == null ? "অনলাইন ডেটা পরীক্ষা করতে Login করো।" :
            "Account UID: " + user.getUid().substring(0, Math.min(8, user.getUid().length())) + "…",
            10, MUTED, false);
        LinearLayout.LayoutParams uip = lp(-1, -2);
        uip.topMargin = dp(4);
        authCard.addView(uidHint, uip);
        body.addView(authCard, lp(-1, -2));

        section("FIRESTORE ACCESS", "RETRY", () -> showPage("Connection Check"));
        TextView explanation = text(
            "প্রতিটি পরীক্ষা শুধু ওই বিভাগের ডেটা পড়ার অনুমতি যাচাই করে। এটি Firebase Rules প্রকাশ করা আছে কি না এবং ইন্টারনেট ঠিক আছে কি না বুঝতে সাহায্য করবে।",
            10, MUTED, false);
        LinearLayout.LayoutParams ep = lp(-1, -2);
        ep.bottomMargin = dp(8);
        body.addView(explanation, ep);

        String[] collections = {"content", "files", "notices", "marketplace", "community_chat"};
        String[] labels = {"Published Content", "Files & Downloads", "Notices", "Marketplace", "Community Chat"};
        for (int i = 0; i < collections.length; i++) {
            LinearLayout card = row();
            card.setGravity(Gravity.CENTER_VERTICAL);
            pad(card, 12, 10, 12, 10);
            card.setBackground(shape(PANEL, Color.rgb(70,48,67), 13));
            LinearLayout info = column();
            info.addView(text(labels[i], 12, WHITE, true));
            TextView status = text("পরীক্ষা করা হচ্ছে…", 10, MUTED, false);
            LinearLayout.LayoutParams stp = lp(-1, -2);
            stp.topMargin = dp(3);
            info.addView(status, stp);
            card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            TextView mark = text("…", 16, MUTED, true);
            card.addView(mark, lp(28, 28));
            LinearLayout.LayoutParams cp = lp(-1, -2);
            cp.bottomMargin = dp(7);
            body.addView(card, cp);

            final String collection = collections[i];
            if (user == null) {
                status.setText("Login প্রয়োজন");
                mark.setText("!");
                mark.setTextColor(Color.rgb(255,190,120));
            } else {
                FirebaseFirestore.getInstance().collection(collection).limit(1).get()
                    .addOnSuccessListener(snapshot -> {
                        if (!"Connection Check".equals(currentPage) || status.getParent() == null) return;
                        status.setText("ডেটা পড়ার অনুমতি আছে");
                        mark.setText("OK");
                        mark.setTextColor(Color.rgb(115,220,160));
                    })
                    .addOnFailureListener(error -> {
                        if (!"Connection Check".equals(currentPage) || status.getParent() == null) return;
                        status.setText("পড়া যায়নি • Rules / Internet পরীক্ষা করো");
                        mark.setText("!");
                        mark.setTextColor(Color.rgb(255,150,150));
                    });
            }
        }
        TextView note = text(
            "মনে রেখো: এই পরীক্ষা শুধু read access যাচাই করে। Messenger-এর private access, Marketplace submission, Owner review এবং payment আলাদাভাবে পরীক্ষা করতে হবে।",
            10, MUTED, false);
        pad(note, 12, 10, 12, 10);
        note.setBackground(shape(PANEL, Color.rgb(61,105,100), 14));
        LinearLayout.LayoutParams np = lp(-1, -2);
        np.topMargin = dp(8);
        body.addView(note, np);
    }

    private void addGuideItem(String title, String description, String destination, String action) {
        LinearLayout card=column();
        pad(card,13,11,13,11);
        card.setBackground(gradient(17,Color.rgb(31,57,56),Color.rgb(12,24,29)));
        card.setElevation(dp(2));
        TextView heading=text(title,13,WHITE,true);
        card.addView(heading);
        TextView detail=text(description,10,MUTED,false);
        detail.setMaxLines(4);
        LinearLayout.LayoutParams dpv=lp(-1,-2); dpv.topMargin=dp(4); card.addView(detail,dpv);
        TextView open=text(action+"  ›",10,Color.rgb(177,204,197),true);
        open.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams op=lp(-1,28); op.topMargin=dp(4); card.addView(open,op);
        card.setOnClickListener(v->{animatePress(card);showPage(destination);});
        LinearLayout.LayoutParams cp=lp(-1,-2); cp.bottomMargin=dp(7); body.addView(card,cp);
    }

    private void buildSupport() {
        banner("OVI X SUPPORT CENTER", "Official links • Community • Help",
            "TELEGRAM CHANNEL", () -> openUrl("https://t.imem.me/panelapkmods"));
        section("COMMUNITY & HELP", "", null);
        body.addView(text("আপডেট, সাহায্য ও যোগাযোগের জন্য সঠিক অফিসিয়াল লিংক বেছে নাও।",
            11, MUTED, false));
        addSocialLink("TELEGRAM COMMUNITY", "@panelapkmods",
            "https://t.imem.me/panelapkmods", "TG");
        addSocialLink("TELEGRAM SUPPORT", "@ovi_vai99",
            "https://t.me/ovi_vai99", "TG");
        addSocialLink("WHATSAPP SUPPORT", "+8801400499859",
            "https://wa.me/8801400499859", "WA");
        section("FOLLOW OVI X", "", null);
        addSocialLink("TIKTOK • OWNER", "@your_ovi10",
            "https://www.tiktok.com/@your_ovi10?_r=1&_t=ZS-9C6hPrRNjwz", "TT");
        section("APP INFORMATION", "", null);
        body.addView(text("OVI X একটি স্বতন্ত্র অ্যাপ। TikTok, Telegram ও WhatsApp-এর লিংকগুলো তাদের নিজস্ব প্ল্যাটফর্মে খোলে।",
            10, MUTED, false));
    }

    private void addSocialLink(String title, String detail, String url, String iconText) {
        LinearLayout item = row();
        item.setGravity(Gravity.CENTER_VERTICAL);
        pad(item, 12, 8, 12, 8);
        item.setBackground(gradient(15, Color.rgb(38, 29, 42), Color.rgb(19, 22, 33)));
        ImageView icon = new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setPadding(dp(4), dp(4), dp(4), dp(4));
        icon.setBackground(shape(Color.rgb(154, 91, 123), Color.rgb(152, 76, 101), 13));
        String host = Uri.parse(url).getHost();
        if (host != null) {
            if (host.equals("t.me")) host = "telegram.org";
            else if (host.equals("wa.me")) host = "whatsapp.com";
            else if (host.equals("www.tiktok.com")) host = "tiktok.com";
            loadCardImage(icon, "https://www.google.com/s2/favicons?domain=" + host + "&sz=256");
        }
        LinearLayout.LayoutParams iconParams = lp(42, 42);
        iconParams.rightMargin = dp(11);
        item.addView(icon, iconParams);
        LinearLayout info = column();
        info.addView(text(title, 11, WHITE, true));
        info.addView(text(detail, 10, MUTED, false));
        item.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        TextView open = text("OPEN  ›", 10, Color.rgb(177, 204, 197), true);
        item.addView(open);
        item.setOnClickListener(v -> openUrl(url));
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(7);
        body.addView(item, params);
    }

    // OVI X Messenger: authenticated, private UID-to-UID text messaging.

    private void buildMessenger() {
        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        section("OVI X MESSENGER", "Refresh", () -> showPage("Messenger"));
        LinearLayout intro = column();
        pad(intro, 14, 12, 14, 12);
        intro.setBackground(gradient(18, Color.rgb(49, 29, 47), Color.rgb(19, 21, 34)));
        intro.addView(text("PRIVATE CONVERSATIONS", 11, Color.rgb(177,204,197), true));
        TextView privacyNote = text("শুধু নির্দিষ্ট OVI X User ID-তে ব্যক্তিগত মেসেজ পাঠানো যায়।", 11, MUTED, false);
        LinearLayout.LayoutParams privacyParams = lp(-1, -2);
        privacyParams.topMargin = dp(5);
        intro.addView(privacyNote, privacyParams);
        LinearLayout.LayoutParams introParams = lp(-1, -2);
        introParams.bottomMargin = dp(12);
        body.addView(intro, introParams);

        if (me == null || me.isAnonymous()) {
            body.addView(text("ব্যক্তিগত মেসেজ পাঠাতে Google Account দিয়ে Login করো।", 12, MUTED, false));
            TextView login = text("LOGIN NOW  ›", 12, WHITE, true);
            login.setGravity(Gravity.CENTER); login.setBackground(shape(PURPLE2, PURPLE, 16));
            body.addView(login, lp(-1, 42));
            login.setOnClickListener(v -> showPage("Login"));
            return;
        }

        LinearLayout idCard = row();
        pad(idCard, 12, 8, 12, 8);
        idCard.setBackground(shape(Color.rgb(26,25,37), Color.rgb(83,55,76), 13));
        LinearLayout idText = column();
        idText.addView(text("YOUR OVI X MEMBER ID", 9, Color.rgb(177,204,197), true));
        TextView myId = text(getOviMemberId(me), 16, WHITE, true);
        myId.setMaxLines(1);
        myId.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        idText.addView(myId);
        idCard.addView(idText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView copyId = text("COPY", 10, WHITE, true);
        copyId.setGravity(Gravity.CENTER);
        copyId.setBackground(shape(PURPLE2, 0, 12));
        idCard.addView(copyId, lp(62, 32));
        View.OnClickListener copyAction = v -> {
            android.content.ClipboardManager cm = (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("OVI X Member ID", getOviMemberId(me)));
            showIOSMessage( "তোমার Member ID কপি হয়েছে", Toast.LENGTH_SHORT).show();
        };
        copyId.setOnClickListener(copyAction);
        idCard.setOnClickListener(copyAction);
        LinearLayout.LayoutParams idParams = lp(-1, -2);
        idParams.bottomMargin = dp(12);
        body.addView(idCard, idParams);

        LinearLayout composer = column();
        pad(composer, 13, 13, 13, 13);
        composer.setBackground(gradient(18, Color.rgb(29,45,45), Color.rgb(12,24,29)));
        composer.addView(text("NEW MESSAGE", 12, WHITE, true));
        TextView recipientLabel = text("প্রাপকের User ID", 10, MUTED, true);
        LinearLayout.LayoutParams labelParams = lp(-1, 22);
        labelParams.topMargin = dp(8);
        composer.addView(recipientLabel, labelParams);
        EditText recipient = new EditText(this);
        recipient.setSingleLine(true); recipient.setTextColor(WHITE); recipient.setHintTextColor(MUTED);
        recipient.setHint("এখানে User ID পেস্ট করো");
        recipient.setTextSize(13);
        recipient.setBackground(shape(Color.rgb(38,25,34), Color.rgb(139,82,111), 12));
        pad(recipient, 10, 6, 10, 6);
        composer.addView(recipient, lp(-1, 46));
        TextView findUsers = text("OVI X USERS খুঁজুন  ⌕", 10, Color.rgb(177,204,197), true);
        findUsers.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams findParams = lp(-1, 34);
        findParams.topMargin = dp(3);
        composer.addView(findUsers, findParams);
        findUsers.setOnClickListener(v -> openUserSearch(recipient));

        TextView messageLabel = text("তোমার মেসেজ", 10, MUTED, true);
        LinearLayout.LayoutParams messageLabelParams = lp(-1, 22);
        messageLabelParams.topMargin = dp(4);
        composer.addView(messageLabel, messageLabelParams);
        EditText message = new EditText(this);
        message.setTextColor(WHITE); message.setHintTextColor(MUTED);
        message.setHint("এখানে মেসেজ লিখো…");
        message.setTextSize(13);
        message.setMinLines(3); message.setMaxLines(5);
        message.setGravity(Gravity.TOP);
        message.setBackground(shape(Color.rgb(38,25,34), Color.rgb(139,82,111), 12));
        pad(message, 10, 9, 10, 9);
        LinearLayout.LayoutParams mp=lp(-1,94); composer.addView(message,mp);
        TextView send=text("SEND MESSAGE   ›",12,WHITE,true);
        send.setGravity(Gravity.CENTER);
        send.setBackground(gradient(14, PURPLE, PURPLE2));
        LinearLayout.LayoutParams sp=lp(-1,44); sp.topMargin=dp(10); composer.addView(send,sp);
        send.setOnClickListener(v -> {
            String to=recipient.getText().toString().trim();
            String bodyText=message.getText().toString().trim();
            if(!to.matches("[0-9]{9}") || to.equals(getOviMemberId(me)) || bodyText.isEmpty()) {
                showIOSMessage("৯ সংখ্যার অন্য সদস্যের OVI X Member ID এবং মেসেজ লিখো",Toast.LENGTH_SHORT).show(); return;
            }
            if(bodyText.length()>2000) { showIOSMessage("মেসেজ ২০০০ অক্ষরের মধ্যে রাখো",Toast.LENGTH_SHORT).show(); return; }
            send.setEnabled(false);
            FirebaseFirestore.getInstance().collection("public_profiles")
                .whereEqualTo("memberId",to).whereEqualTo("discoveryEnabled",true).limit(1).get()
                .addOnSuccessListener(found -> {
                    if(found.isEmpty()) {
                        send.setEnabled(true);
                        showIOSMessage("এই Member ID পাওয়া যায়নি। সদস্যকে Member Discovery চালু করতে বলো।",Toast.LENGTH_LONG).show();
                        return;
                    }
                    String recipientUid=found.getDocuments().get(0).getId();
                    if(recipientUid.equals(me.getUid())) {
                        send.setEnabled(true);
                        showIOSMessage("নিজেকে মেসেজ পাঠানো যাবে না।",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String,Object> data=new HashMap<>();
                    ArrayList<String> members=new ArrayList<>(); members.add(me.getUid()); members.add(recipientUid);
                    data.put("senderUid",me.getUid()); data.put("recipientUid",recipientUid);
                    data.put("participants",members); data.put("text",bodyText);
                    data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("direct_messages").add(data)
                        .addOnSuccessListener(ref -> { message.setText(""); send.setEnabled(true); showIOSMessage("মেসেজ পাঠানো হয়েছে",Toast.LENGTH_SHORT).show(); })
                        .addOnFailureListener(e -> { send.setEnabled(true); showIOSMessage("মেসেজ পাঠানো যায়নি। Rules/Internet পরীক্ষা করো।",Toast.LENGTH_LONG).show(); });
                })
                .addOnFailureListener(e -> { send.setEnabled(true); showIOSMessage("Member ID যাচাই করা যায়নি। Internet/Rules পরীক্ষা করো।",Toast.LENGTH_LONG).show(); });
        });
        LinearLayout.LayoutParams cpar=lp(-1,-2); cpar.bottomMargin=dp(16); body.addView(composer,cpar);

        section("INBOX", "Refresh", () -> showPage("Messenger"));
        TextView inboxHint = text("সাম্প্রতিক ব্যক্তিগত মেসেজ • যেকোনো মেসেজে চাপ দিলে উত্তর দিতে পারবে", 10, MUTED, false);
        LinearLayout.LayoutParams hintParams = lp(-1, -2);
        hintParams.bottomMargin = dp(8);
        body.addView(inboxHint, hintParams);
        TextView inboxStatus = text("সাম্প্রতিক মেসেজ লোড হচ্ছে…", 10, MUTED, false);
        LinearLayout.LayoutParams inboxStatusParams = lp(-1, 28);
        body.addView(inboxStatus, inboxStatusParams);
        LinearLayout messageFeed=column();
        body.addView(messageFeed,lp(-1,-2));
        directMessagesListener=FirebaseFirestore.getInstance().collection("direct_messages")
            .whereArrayContains("participants",me.getUid())
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50).addSnapshotListener((snapshot,error)->{
                if(!"Messenger".equals(currentPage) || messageFeed.getParent()==null) return;
                messageFeed.removeAllViews();
                if(error!=null) {
                    inboxStatus.setText("INBOX • লোড করা যায়নি");
                    messageFeed.addView(text("Inbox এখন পাওয়া যাচ্ছে না। Internet বা Firestore Rules পরীক্ষা করে Refresh করো।",11,MUTED,false));
                    return;
                }
                int inboxCount = snapshot == null ? 0 : snapshot.size();
                inboxStatus.setText("INBOX • " + inboxCount + " টি সাম্প্রতিক মেসেজ");
                if(snapshot==null || snapshot.isEmpty()) { 
                    LinearLayout empty = column(); pad(empty,14,18,14,18);
                    empty.setGravity(Gravity.CENTER);
                    empty.setBackground(shape(PANEL, Color.rgb(39,68,66), 16));
                    TextView emptyIcon = text("✉", 25, Color.rgb(177,204,197), true);
                    emptyIcon.setGravity(Gravity.CENTER); empty.addView(emptyIcon);
                    TextView emptyText = text("এখনো কোনো মেসেজ নেই",12,WHITE,true);
                    emptyText.setGravity(Gravity.CENTER); empty.addView(emptyText);
                    TextView emptySub = text("অন্য সদস্যের User ID দিয়ে প্রথম মেসেজ পাঠাও।",10,MUTED,false);
                    emptySub.setGravity(Gravity.CENTER); empty.addView(emptySub);
                    messageFeed.addView(empty,lp(-1,-2)); return;
                }
                ArrayList<com.google.firebase.firestore.DocumentSnapshot> docs=new ArrayList<>(snapshot.getDocuments());
                java.util.Collections.sort(docs,(a,b)->Long.compare(
                    b.getLong("createdAt")==null?0:b.getLong("createdAt"),
                    a.getLong("createdAt")==null?0:a.getLong("createdAt")));
                for(com.google.firebase.firestore.DocumentSnapshot doc:docs) {
                    String sender=doc.getString("senderUid"), receiver=doc.getString("recipientUid"), txt=doc.getString("text");
                    boolean mine=me.getUid().equals(sender);
                    String peer=mine?receiver:sender;
                    LinearLayout card=column(); pad(card,12,10,12,10);
                    card.setBackground(shape(mine?Color.rgb(43,27,43):Color.rgb(27,30,43),
                        mine?Color.rgb(151,64,105):Color.rgb(74,82,117),15));
                    LinearLayout meta = row();
                    meta.setGravity(Gravity.CENTER_VERTICAL);
                    TextView direction = text((mine?"SENT  ·  ":"RECEIVED  ·  ") + (peer==null?"Unknown":peer),
                        9,mine?Color.rgb(177,204,197):Color.rgb(173,190,255),true);
                    direction.setMaxLines(1);
                    direction.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                    meta.addView(direction, new LinearLayout.LayoutParams(0,dp(20),1));
                    Long sentAt = doc.getLong("createdAt");
                    String sentLabel = sentAt == null ? "" :
                        new java.text.SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault())
                            .format(new java.util.Date(sentAt));
                    meta.addView(text(sentLabel,9,MUTED,false));
                    card.addView(meta);
                    TextView msg=text(txt==null?"":txt,12,WHITE,false);
                    msg.setMaxLines(5);
                    LinearLayout.LayoutParams tx=lp(-1,-2); tx.topMargin=dp(6); card.addView(msg,tx);
                    TextView reply=text("REPLY  ↗",9,Color.rgb(177,204,197),true);
                    reply.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams replyParams=lp(-1,22); replyParams.topMargin=dp(3); card.addView(reply,replyParams);
                    LinearLayout.LayoutParams cardp=lp(-1,-2); cardp.bottomMargin=dp(8); messageFeed.addView(card,cardp);
                    View.OnClickListener replyAction = v -> {
                        recipient.setText(peer);
                        message.requestFocus();
                        ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                            .showSoftInput(message, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                        showIOSMessage("উত্তর লিখে SEND MESSAGE চাপো",Toast.LENGTH_SHORT).show();
                    };
                    card.setOnClickListener(replyAction);
                    reply.setOnClickListener(replyAction);
                }
            });
    }

    private void openUserSearch(EditText recipient) {
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("নামের শুরু লিখো");
        pad(search, 12, 8, 12, 8);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setTitle("Find OVI X Members")
            .setMessage("শুধু OVI X-এ প্রকাশ করা নাম দিয়ে খোঁজা হবে; ইমেইল দেখানো হবে না।")
            .setView(search)
            .setNegativeButton("বন্ধ", null)
            .setPositiveButton("খুঁজুন", null)
            .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(-1).setOnClickListener(v -> {
            String term = search.getText().toString().trim();
            if (term.length() < 2) {
                showIOSMessage( "কমপক্ষে ২টি অক্ষর লিখো", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.getButton(-1).setEnabled(false);
            FirebaseFirestore.getInstance().collection("public_profiles")
                .whereEqualTo("discoveryEnabled", true)
                .orderBy("displayName")
                .startAt(term)
                .endAt(term + "\uf8ff")
                .limit(20)
                .get()
                .addOnSuccessListener(snapshot -> {
                    dialog.dismiss();
                    ArrayList<com.google.firebase.firestore.DocumentSnapshot> matches =
                        new ArrayList<>();
                    ArrayList<String> labels = new ArrayList<>();
                    FirebaseUser active = FirebaseAuth.getInstance().getCurrentUser();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                        if (active != null && active.getUid().equals(doc.getId())) continue;
                        String name = doc.getString("displayName");
                        if (name == null || name.trim().isEmpty()) continue;
                        matches.add(doc);
                        labels.add(name);
                    }
                    if (matches.isEmpty()) {
                        new android.app.AlertDialog.Builder(this)
                            .setTitle("কোনো সদস্য পাওয়া যায়নি")
                            .setMessage("এই নামে কোনো প্রকাশিত OVI X প্রোফাইল মেলেনি।")
                            .setPositiveButton("ঠিক আছে", null).show();
                        return;
                    }
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("সদস্য বেছে নাও")
                        .setItems(labels.toArray(new String[0]), (d, which) -> {
                            String memberId=matches.get(which).getString("memberId");
                            recipient.setText(memberId==null?"":memberId);
                            showIOSMessage( "সদস্য নির্বাচন হয়েছে। এখন মেসেজ লিখে পাঠাও।",
                                Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton("বন্ধ", null).show();
                })
                .addOnFailureListener(error -> {
                    dialog.getButton(-1).setEnabled(true);
                    showIOSMessage( "সদস্য খোঁজা যায়নি। Rules ও Internet পরীক্ষা করো।",
                        Toast.LENGTH_LONG).show();
                });
        }));
        dialog.show();
    }


    private void buildCommunity() {
        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        section("OVI X COMMUNITY", "Refresh", () -> showPage("Community"));

        LinearLayout intro = column();
        pad(intro, 14, 12, 14, 12);
        intro.setBackground(gradient(18, Color.rgb(48,31,54), Color.rgb(17,22,35)));
        intro.addView(text("ONE COMMUNITY. EVERY OVI X MEMBER.", 11, Color.rgb(177,204,197), true));
        TextView introText = text("সবার সঙ্গে কথা বলো, নতুন আলোচনা পড়ো এবং সম্মানজনক পরিবেশ বজায় রাখো।",
            11, MUTED, false);
        LinearLayout.LayoutParams introTextParams = lp(-1,-2);
        introTextParams.topMargin = dp(5);
        intro.addView(introText, introTextParams);
        LinearLayout.LayoutParams introParams = lp(-1,-2);
        introParams.bottomMargin = dp(12);
        body.addView(intro, introParams);

        if (me == null) {
            TextView login = text("LOGIN TO JOIN CHAT  ›", 12, WHITE, true);
            login.setGravity(Gravity.CENTER);
            login.setBackground(gradient(15, PURPLE, PURPLE2));
            LinearLayout.LayoutParams loginParams = lp(-1, 44);
            loginParams.topMargin = dp(5);
            body.addView(login, loginParams);
            login.setOnClickListener(v -> showPage("Login"));
            return;
        }

        LinearLayout chatPanel = column();
        pad(chatPanel, 12, 12, 12, 12);
        chatPanel.setBackground(gradient(18, Color.rgb(29,45,45), Color.rgb(12,24,29)));
        chatPanel.addView(text("WRITE TO THE COMMUNITY", 11, WHITE, true));
        TextView rules = text("ভদ্র ভাষা ব্যবহার করো • ব্যক্তিগত তথ্য শেয়ার কোরো না", 9, MUTED, false);
        LinearLayout.LayoutParams rulesParams = lp(-1,-2);
        rulesParams.topMargin = dp(4);
        chatPanel.addView(rules, rulesParams);

        EditText messageInput = new EditText(this);
        messageInput.setTextColor(WHITE);
        messageInput.setHintTextColor(MUTED);
        messageInput.setTextSize(13);
        messageInput.setHint("তোমার মেসেজ লিখো…");
        messageInput.setMinLines(2);
        messageInput.setMaxLines(4);
        messageInput.setGravity(Gravity.TOP);
        messageInput.setBackground(shape(Color.rgb(38,25,34), Color.rgb(139,82,111), 12));
        pad(messageInput, 11, 9, 11, 9);
        LinearLayout.LayoutParams inputParams = lp(-1,78);
        inputParams.topMargin = dp(9);
        chatPanel.addView(messageInput, inputParams);

        LinearLayout sendRow = row();
        TextView count = text("0 / 1000", 9, MUTED, false);
        sendRow.addView(count, new LinearLayout.LayoutParams(0,dp(40),1));
        TextView send = text("POST MESSAGE  ›", 11, WHITE, true);
        send.setGravity(Gravity.CENTER);
        send.setBackground(gradient(14, PURPLE, PURPLE2));
        sendRow.addView(send, lp(145,40));
        LinearLayout.LayoutParams sendParams = lp(-1,-2);
        sendParams.topMargin = dp(7);
        chatPanel.addView(sendRow, sendParams);
        messageInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int countValue) {
                count.setText(s.length() + " / 1000");
                count.setTextColor(s.length() > 1000 ? Color.rgb(255,110,110) : MUTED);
            }
            public void afterTextChanged(Editable e) {}
        });
        send.setOnClickListener(v -> {
            String value = messageInput.getText().toString().trim();
            if (value.isEmpty() || value.length() > 1000) {
                showIOSMessage( "মেসেজ ১-১০০০ অক্ষরের মধ্যে লিখো", Toast.LENGTH_SHORT).show();
                return;
            }
            send.setEnabled(false);
            Map<String,Object> data = new HashMap<>();
            data.put("uid", me.getUid());
            data.put("authorName", me.getDisplayName() == null || me.getDisplayName().trim().isEmpty()
                ? "OVI X Member" : me.getDisplayName());
            data.put("text", value);
            data.put("createdAt", System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("community_chat").add(data)
                .addOnSuccessListener(ref -> {
                    messageInput.setText("");
                    send.setEnabled(true);
                })
                .addOnFailureListener(error -> {
                    send.setEnabled(true);
                    showIOSMessage( "মেসেজ পাঠানো যায়নি। Internet বা Firestore Rules পরীক্ষা করো।",
                        Toast.LENGTH_LONG).show();
                });
        });

        LinearLayout.LayoutParams panelParams = lp(-1,-2);
        panelParams.topMargin = dp(2);
        panelParams.bottomMargin = dp(14);
        body.addView(chatPanel, panelParams);

        section("LIVE DISCUSSION", "Refresh", () -> showPage("Community"));
        LinearLayout chatFeed = column();
        body.addView(chatFeed, lp(-1, -2));

        communityChatListener = FirebaseFirestore.getInstance().collection("community_chat")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100).addSnapshotListener((snapshot, error) -> {
                if (!"Community".equals(currentPage) || chatFeed.getParent() == null) return;
                chatFeed.removeAllViews();
                if (error != null) {
                    chatFeed.addView(text("কমিউনিটি চ্যাট লোড হয়নি। Firestore Rules প্রকাশ করা আছে কি না পরীক্ষা করো.",
                        11, MUTED, false));
                    return;
                }
                if (snapshot == null || snapshot.isEmpty()) {
                    LinearLayout empty = column();
                    empty.setGravity(Gravity.CENTER);
                    pad(empty, 14, 20, 14, 20);
                    empty.setBackground(shape(PANEL, Color.rgb(39,68,66), 16));
                    TextView emptyTitle = text("এখনো কোনো আলোচনা নেই",12,WHITE,true);
                    emptyTitle.setGravity(Gravity.CENTER);
                    empty.addView(emptyTitle);
                    TextView emptySub = text("প্রথম মেসেজটি দিয়ে শুরু করো।",10,MUTED,false);
                    emptySub.setGravity(Gravity.CENTER);
                    empty.addView(emptySub);
                    chatFeed.addView(empty,lp(-1,-2));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String author = doc.getString("authorName");
                    String value = doc.getString("text");
                    String uid = doc.getString("uid");
                    if (value == null) continue;
                    boolean mine = me.getUid().equals(uid);
                    LinearLayout messageRow = row();
                    messageRow.setGravity(mine ? Gravity.END : Gravity.START);
                    LinearLayout bubble = column();
                    pad(bubble, 12, 9, 12, 9);
                    bubble.setBackground(shape(
                        mine ? Color.rgb(61,35,57) : Color.rgb(27,30,43),
                        mine ? Color.rgb(164,67,112) : Color.rgb(74,82,117), 16));
                    LinearLayout header = row();
                    TextView authorView = text((mine ? "YOU" : (author == null ? "OVI X MEMBER" : author)),
                        9, mine ? Color.rgb(177,204,197) : Color.rgb(173,190,255), true);
                    authorView.setMaxLines(1);
                    authorView.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    header.addView(authorView, new LinearLayout.LayoutParams(0,dp(22),1));
                    Long createdAt = doc.getLong("createdAt");
                    String timeLabel = createdAt == null ? "" :
                        new java.text.SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault())
                            .format(new java.util.Date(createdAt));
                    header.addView(text(timeLabel, 9, MUTED, false));
                    if (mine || isOwnerAccount()) {
                        TextView delete = text("  ×", 15, MUTED, true);
                        header.addView(delete);
                        delete.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                            .setMessage("এই মেসেজটি মুছে ফেলবে?")
                            .setNegativeButton("না", null)
                            .setPositiveButton("মুছো", (dialog, which) ->
                                FirebaseFirestore.getInstance().collection("community_chat")
                                    .document(doc.getId()).delete()
                                    .addOnSuccessListener(done ->
                                        showIOSMessage( "মেসেজ মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show())
                                    .addOnFailureListener(err ->
                                        showIOSMessage( "মেসেজ মুছতে পারিনি। Permission বা Internet পরীক্ষা করো।",
                                            Toast.LENGTH_LONG).show()))
                            .show());
                    }
                    bubble.addView(header);
                    TextView content = text(value, 12, WHITE, false);
                    content.setGravity(Gravity.TOP);
                    LinearLayout.LayoutParams contentParams = lp(-1, -2);
                    contentParams.topMargin = dp(4);
                    bubble.addView(content, contentParams);
                    LinearLayout.LayoutParams bubbleParams = new LinearLayout.LayoutParams(0, -2, 0.90f);
                    messageRow.addView(bubble, bubbleParams);
                    LinearLayout.LayoutParams rowParams = lp(-1, -2);
                    rowParams.bottomMargin = dp(8);
                    chatFeed.addView(messageRow, rowParams);
                }
            });
    }

    private void loadNoticeCards() {
        FirebaseFirestore.getInstance().collection("notices")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(5).get()
            .addOnSuccessListener(snapshot -> {
                if (!currentPage.equals("Home")) return;
                if (snapshot.isEmpty()) {
                    body.addView(text("এখনো কোনো নোটিশ প্রকাশ করা হয়নি।", 12, MUTED, false));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title = doc.getString("title");
                    String message = doc.getString("message");
                    addCard(new Entry(title == null ? "Notice" : title,
                        message == null ? "" : message, "", "Notice", "All", "›"), "View");
                }
            })
            .addOnFailureListener(e -> {
                if (currentPage.equals("Home"))
                    body.addView(text("নোটিশ লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করো।", 11, MUTED, false));
            });
    }

    private void loadFirestoreEntries(String collection, String category, int limit) {
        FirebaseFirestore.getInstance().collection(collection)
            .whereEqualTo("category", category)
            .limit(limit).get()
            .addOnSuccessListener(snapshot -> {
                if (!currentPage.equals("Home") && !currentPage.equals(category)
                        && !(currentPage.equals("VIP Zone")
                            && (category.equals("Apps") || category.equals("Education")))) return;
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title=doc.getString("title");
                    String desc=doc.getString("description");
                    String url=doc.getString("url");
                    String image=doc.getString("imageUrl");
                    if (title == null || title.trim().isEmpty()) continue;
                    addCard(new Entry(title, desc == null ? category : desc, "",
                        category, "All", "›", url, image), "Open");
                }
            })
            .addOnFailureListener(e -> {
                // The built-in Play Store catalog remains available even if the
                // optional OVI X published-content feed is offline or denied.
                // Avoid repeating alarming "লোড করা যায়নি" toasts on every visit.
                android.util.Log.w("OVIX_CATALOG",
                    category + " published feed unavailable", e);
            });
    }

    private void buildCatalog(String type) {
        boolean games = type.equals("Games");
        addSearch(games ? "Search games..." : "Search apps...");
        banner(games ? "GAMES ZONE" : "APPS COLLECTION",
                games ? "Discover your favourite games" : "Useful apps selected for you", "REFRESH",
                () -> showPage(type));
        addPlayStoreSearch(games);
        section(games ? "Popular Games" : "Popular Apps", "More on Play Store",
            () -> openAppSearch(games ? "popular games" : "popular apps"));
        if (games) {
            addStoreEntry("Subway Surfers","Endless runner game","com.kiloo.subwaysurf",true);
            addStoreEntry("Roblox","Games and experiences","com.roblox.client",true);
            addStoreEntry("Free Fire","Battle royale game","com.dts.freefireth",true);
            addStoreEntry("PUBG MOBILE","Battle royale game","com.tencent.ig",true);
            addStoreEntry("Mobile Legends","MOBA game","com.mobile.legends",true);
            addStoreEntry("Call of Duty: Mobile","Official mobile shooter","com.activision.callofduty.shooter",true);
            addStoreEntry("Clash of Clans","Strategy and village-building game","com.supercell.clashofclans",true);
            addStoreEntry("Clash Royale","Real-time strategy game","com.supercell.clashroyale",true);
            addStoreEntry("Brawl Stars","Multiplayer action game","com.supercell.brawlstars",true);
            addStoreEntry("eFootball","Football game by KONAMI","com.konami.pesam",true);
            addWebEntry("Free Fire Official Website","Game news, updates and official information","https://ff.garena.com/en/","Games");
            addWebEntry("Free Fire Help Center","Official account and game support","https://ffsupport.garena.com/","Games");
            addWebEntry("PUBG MOBILE Official","Official game news and support","https://www.pubgmobile.com/","Games");
            addWebEntry("Mobile Legends Official","Official game news and information","https://www.mobilelegends.com/","Games");
            addWebEntry("Steam","PC games and community","https://store.steampowered.com","Games");
            addWebEntry("Epic Games Store","PC games and game launcher","https://store.epicgames.com","Games");
        } else {
            addStoreEntry("WhatsApp Messenger","Messaging and calls","com.whatsapp",false);
            addStoreEntry("Instagram","Photos, reels and messages","com.instagram.android",false);
            addStoreEntry("Facebook","Connect with people","com.facebook.katana",false);
            addStoreEntry("TikTok","Short videos","com.zhiliaoapp.musically",false);
            addStoreEntry("YouTube","Videos and creators","com.google.android.youtube",false);
            addStoreEntry("Telegram","Messaging app","org.telegram.messenger",false);
            addStoreEntry("Google Chrome","Fast web browser","com.android.chrome",false);
            addStoreEntry("Spotify","Music streaming","com.spotify.music",false);
            addStoreEntry("Google Maps","Maps and navigation","com.google.android.apps.maps",false);
            addStoreEntry("Gmail","Email by Google","com.google.android.gm",false);
            addStoreEntry("Google Drive","Cloud storage and file sharing","com.google.android.apps.docs",false);
            addStoreEntry("Google Meet","Video meetings and calls","com.google.android.apps.meetings",false);
            addStoreEntry("Google Docs","Documents and writing","com.google.android.apps.docs.editors.docs",false);
            addStoreEntry("Google Sheets","Spreadsheets and data","com.google.android.apps.docs.editors.sheets",false);
            addStoreEntry("Google Photos","Photo backup and gallery","com.google.android.apps.photos",false);
            addStoreEntry("Files by Google","File manager and cleanup","com.google.android.apps.nbu.files",false);
            addStoreEntry("Zoom Workplace","Video meetings","us.zoom.videomeetings",false);
            addStoreEntry("Microsoft 365","Office documents and tools","com.microsoft.office.officehubrow",false);
            addStoreEntry("VLC for Android","Video and audio player","org.videolan.vlc",false);
            addStoreEntry("Firefox Browser","Web browser","org.mozilla.firefox",false);
            addStoreEntry("Adobe Acrobat Reader","PDF reader","com.adobe.reader",false);
            addStoreEntry("Snapseed","Photo editing","com.niksoftware.snapseed",false);
            addWebEntry("Discord","Servers, communities and voice chat","https://discord.com/app","Apps");
            addWebEntry("Netflix","Movies and series","https://www.netflix.com","Apps");
            addWebEntry("CapCut","Video editing tools","https://www.capcut.com","Apps");
            addWebEntry("Canva","Design and templates","https://www.canva.com","Apps");
            addWebEntry("Zedge","Wallpapers and ringtones","https://www.zedge.net","Apps");
            addWebEntry("Microsoft Copilot","AI assistant","https://copilot.microsoft.com","Apps");
            addWebEntry("Notion","Notes and workspace","https://www.notion.so","Apps");
            addWebEntry("Trello","Boards and task planning","https://trello.com","Apps");
            addWebEntry("Duolingo","Language learning","https://www.duolingo.com","Apps");
            addWebEntry("Amazon","Online shopping","https://www.amazon.com","Apps");
            addWebEntry("AliExpress","Online marketplace","https://www.aliexpress.com","Apps");
            addWebEntry("Uber","Ride and delivery services","https://www.uber.com","Apps");
            addWebEntry("Grab","Transport and delivery services","https://www.grab.com","Apps");
            addWebEntry("Google Drive","Cloud files and sharing","https://drive.google.com","Apps");
            addWebEntry("Google Docs","Write and collaborate on documents","https://docs.google.com","Apps");
            addWebEntry("Google Sheets","Create and edit spreadsheets","https://sheets.google.com","Apps");
            addWebEntry("Google Meet","Online video meetings","https://meet.google.com","Apps");
            addWebEntry("Microsoft 365","Documents, spreadsheets and presentations","https://www.microsoft365.com","Apps");
            addWebEntry("Adobe Acrobat Online","View and work with PDF documents","https://www.adobe.com/acrobat/online.html","Apps");
            addWebEntry("Mozilla Firefox","Privacy-focused web browser","https://www.mozilla.org/firefox/","Apps");
            addWebEntry("Brave Browser","Web browser with privacy controls","https://brave.com","Apps");
        }
        loadFirestoreEntries("content", type, 100);
    }

    private void buildFiles() {
        addSearch("Search files by name or type...");
        banner("YOUR DIGITAL LIBRARY",
            "প্রকাশিত ফাইল খুঁজে নাও • নিরাপদ HTTPS লিংক থেকে ডাউনলোড করো",
            "REFRESH", () -> showPage("Files"));
        chips(new String[]{"All", "APK", "PDF", "ZIP", "DOC", "OTHER"});
        section("AVAILABLE FILES", "MY DOWNLOADS", () -> {
            try {
                startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
            } catch (Exception ex) {
                showIOSMessage( "Downloads folder খোলা যায়নি", Toast.LENGTH_SHORT).show();
            }
        });
        TextView resultCount = text("প্রকাশিত ফাইল খোঁজা হচ্ছে...", 10, MUTED, false);
        LinearLayout.LayoutParams countParams = lp(-1, 28);
        countParams.leftMargin = dp(4);
        body.addView(resultCount, countParams);
        TextView loading = text("ফাইল লোড হচ্ছে...", 12, MUTED, false);
        loading.setGravity(Gravity.CENTER);
        body.addView(loading, lp(-1, 64));
        FirebaseFirestore.getInstance().collection("files")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100).get()
            .addOnSuccessListener(snapshot -> {
                if (!(currentPage.equals("Files") || currentPage.equals("Downloads"))
                        || loading.getParent() == null) return;
                body.removeView(loading);
                int shown = 0;
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title = doc.getString("title");
                    String desc = doc.getString("description");
                    String type = doc.getString("type");
                    String url = doc.getString("downloadUrl");
                    if (title == null || title.trim().isEmpty() || url == null ||
                            !url.trim().toLowerCase(Locale.ROOT).startsWith("https://")) continue;
                    String rawType = type == null ? "File" : type.trim();
                    String upperType = rawType.toUpperCase(Locale.ROOT);
                    String filterType = "OTHER";
                    if (upperType.contains("APK") || upperType.contains("ANDROID")) filterType = "APK";
                    else if (upperType.contains("PDF")) filterType = "PDF";
                    else if (upperType.contains("ZIP") || upperType.contains("RAR") ||
                            upperType.contains("ARCHIVE")) filterType = "ZIP";
                    else if (upperType.contains("DOC") || upperType.contains("WORD")) filterType = "DOC";
                    String details = rawType + (desc == null || desc.trim().isEmpty()
                        ? "" : " • " + desc.trim());
                    addCard(new Entry(title.trim(), details, "", "Files",
                        filterType, "↓", url.trim()), "DOWNLOAD");
                    shown++;
                }
                resultCount.setText(shown + "টি ডাউনলোডযোগ্য ফাইল পাওয়া গেছে");
                if (shown == 0) {
                    TextView empty = text(
                        "এখনো কোনো ডাউনলোডযোগ্য ফাইল প্রকাশ করা হয়নি।\nনতুন ফাইল প্রকাশ হলে এখানে দেখা যাবে।",
                        13, MUTED, false);
                    empty.setGravity(Gravity.CENTER);
                    pad(empty, 12, 18, 12, 18);
                    body.addView(empty, lp(-1, 100));
                }
            })
            .addOnFailureListener(e -> {
                if (!(currentPage.equals("Files") || currentPage.equals("Downloads"))
                        || loading.getParent() == null) return;
                resultCount.setText("ফাইল তালিকা পাওয়া যায়নি");
                loading.setText("ইন্টারনেট বা Firestore Rules পরীক্ষা করে আবার চেষ্টা করো।\nএখানে চাপ দিয়ে Reload করো।");
                loading.setTextColor(PURPLE);
                loading.setOnClickListener(v -> showPage("Files"));
            });
    }

    private void buildEducation() {
        buildEducation("All");
    }

    private void buildEducation(String initialFilter) {
        activeFilter = initialFilter;
        addSearch("Search courses, subjects, books...");
        banner("EDUCATION", "পড়াশোনা, নতুন দক্ষতা ও গবেষণার নির্ভরযোগ্য রিসোর্স",
                "REFRESH", () -> showPage("Education"));
        chips(new String[]{"All", "School", "Skills", "Research", "Books", "Science"});
        section("BANGLADESH LEARNING", "বাংলাদেশের সরকারি শিক্ষা ও পাঠ্যবই", null);
        addWebEntry("মুক্তপাঠ (Muktopaath)", "বাংলা ভাষায় অনলাইন কোর্স, কুইজ ও দক্ষতা উন্নয়ন", "https://muktopaath.gov.bd/", "Education", "School");
        addWebEntry("NCTB E-Books", "জাতীয় পাঠ্যপুস্তক বোর্ডের পাঠ্যবই ও ই-বুক", "https://nctb.gov.bd/pages/ebooks/", "Education", "Books");
        addWebEntry("NCTB Official", "জাতীয় শিক্ষাক্রম, পাঠ্যবই ও শিক্ষা নোটিশ", "https://nctb.gov.bd/", "Education", "School");
        addWebEntry("E-Book Bangladesh", "সরকারি ই-বুক ও ডিজিটাল পাঠ্যবই পোর্টাল", "https://ebook.gov.bd/", "Education", "Books");
        addWebEntry("শিক্ষক বাতায়ন", "শিক্ষক-শিক্ষার্থীদের শিক্ষা উপকরণ ও পাঠ", "https://teachers.gov.bd/", "Education", "School");
        addWebEntry("NISE", "জাতীয় দক্ষতা উন্নয়ন ও প্রশিক্ষণ তথ্য", "https://nise.gov.bd/", "Education", "Skills");
        addWebEntry("Konnect", "তরুণদের শিক্ষা ও শেখার রিসোর্স", "https://konnect.edu.bd/", "Education", "Skills");
        section("LEARN & STUDY", "বিষয়ভিত্তিক শেখা ও পরীক্ষার প্রস্তুতি", null);
        addWebEntry("Khan Academy", "গণিত, বিজ্ঞান ও অন্যান্য বিষয়ে বিনামূল্যে শেখা", "https://www.khanacademy.org", "Education", "School");
        addWebEntry("BBC Bitesize", "স্কুলের বিষয়, অনুশীলন ও রিভিশন", "https://www.bbc.co.uk/bitesize", "Education", "School");
        addWebEntry("OpenLearn", "বিভিন্ন বিষয়ে বিনামূল্যে অনলাইন কোর্স", "https://www.open.edu/openlearn", "Education", "Skills");
        addWebEntry("freeCodeCamp", "প্রোগ্রামিং শেখা ও হাতে-কলমে অনুশীলন", "https://www.freecodecamp.org/learn", "Education", "Skills");
        section("RESEARCH & SCIENCE", "তথ্য, গবেষণা ও ইন্টারঅ্যাকটিভ বিজ্ঞান", null);
        addWebEntry("Google Scholar", "গবেষণাপত্র ও একাডেমিক লেখা খুঁজুন", "https://scholar.google.com", "Education", "Research");
        addWebEntry("Wikipedia", "বিষয়ভিত্তিক প্রাথমিক তথ্য ও রেফারেন্স", "https://www.wikipedia.org", "Education", "Research");
        addWebEntry("PhET Simulations", "বিজ্ঞান ও গণিতের ইন্টারঅ্যাকটিভ সিমুলেশন", "https://phet.colorado.edu", "Education", "Science");
        addWebEntry("MIT OpenCourseWare", "MIT-এর প্রকাশিত কোর্সের লেকচার ও নোট", "https://ocw.mit.edu", "Education", "Science");
        section("FREE BOOKS & TEXTBOOKS", "অনলাইনে পড়ার জন্য বই ও পাঠ্যবই", null);
        addWebEntry("OpenStax", "বিনামূল্যে অনলাইন পাঠ্যবই", "https://openstax.org", "Education", "Books");
        addWebEntry("Project Gutenberg", "পাবলিক-ডোমেইন বইয়ের ডিজিটাল লাইব্রেরি", "https://www.gutenberg.org", "Education", "Books");
        section("OVI X PUBLISHED RESOURCES", "অ্যাডমিন প্রকাশিত স্টাডি কনটেন্ট", null);
        loadFirestoreEntries("content", "Education", 100);
    }

    private void buildMarketplace() {
        addSearch("Search apps, websites and digital products...");
        banner("OVI X MARKETPLACE", "অন্যদের প্রকাশিত ওয়েবসাইট, অ্যাপ ও ডিজিটাল সার্ভিস খুঁজে নাও",
            "REFRESH", () -> showPage("Marketplace"));
        TextView safety = text("অফিসিয়াল ওয়েবসাইট ব্যবহার করো। অচেনা লিংকে টাকা, পাসওয়ার্ড বা OTP দিও না।", 10, MUTED, false);
        pad(safety, 12, 10, 12, 10);
        safety.setBackground(shape(PANEL, Color.rgb(61,105,100), 14));
        body.addView(safety, lp(-1,-2));
        section("POPULAR OFFICIAL SERVICES", "EXPLORE", null);
        addWebEntry("Google Play", "অফিসিয়াল Android অ্যাপ ও গেম", "https://play.google.com/store", "Online");
        addWebEntry("Steam", "PC গেম ও গেমিং কমিউনিটি", "https://store.steampowered.com", "Online");
        addWebEntry("Epic Games Store", "গেম ও গেমিং অফার", "https://store.epicgames.com", "Online");
        addWebEntry("Canva", "ডিজাইন ও ক্রিয়েটিভ টুল", "https://www.canva.com", "Online");
        addWebEntry("CapCut", "ভিডিও এডিটিং টুল", "https://www.capcut.com", "Online");
        addWebEntry("Discord", "গেমিং সার্ভার ও কমিউনিটি", "https://discord.com", "Online");
        addWebEntry("GitHub", "সফটওয়্যার ও ওপেন-সোর্স প্রজেক্ট", "https://github.com", "Online");
        section("COMMUNITY LISTINGS", "REFRESH", () -> showPage("Marketplace"));
        TextView loading = text("প্রকাশিত লিস্টিং লোড হচ্ছে...", 11, MUTED, false);
        body.addView(loading, lp(-1, 42));
        FirebaseFirestore.getInstance().collection("marketplace")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(100).get()
            .addOnSuccessListener(snapshot -> {
                if (!"Marketplace".equals(currentPage) || loading.getParent() == null) return;
                body.removeView(loading);
                int count = 0;
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title = doc.getString("title"), desc = doc.getString("description");
                    String url = doc.getString("url"), category = doc.getString("category");
                    if (title == null || url == null || !url.startsWith("https://")) continue;
                    addCard(new Entry(title, desc == null ? "Community listing" : desc,
                        "", "Online", "All", "›", url), category == null ? "OPEN" : category);
                    count++;
                }
                if (count == 0) body.addView(text("এখনো কমিউনিটির কোনো অনুমোদিত লিস্টিং নেই।", 11, MUTED, false));
            }).addOnFailureListener(error -> {
                if ("Marketplace".equals(currentPage) && loading.getParent() != null)
                    loading.setText("লিস্টিং লোড হয়নি। ইন্টারনেট সংযোগ পরীক্ষা করো।");
            });
        section("ADD YOUR WEBSITE OR APP", "SUBMIT", null);
        LinearLayout submit = column();
        pad(submit, 13, 12, 13, 12);
        submit.setBackground(gradient(18, Color.rgb(31,57,56), Color.rgb(12,24,29)));
        submit.addView(text("নিজের বৈধ ওয়েবসাইট বা অ্যাপের লিংক প্রস্তাব করো", 13, WHITE, true));
        EditText title = adminField("Website / App name", false);
        EditText description = adminField("কী কাজে লাগে? (ছোট বর্ণনা)", true);
        EditText url = adminField("Official HTTPS website link", false);
        Spinner category = new Spinner(this);
        String[] categories = {"Website", "Android App", "Game", "Digital Service"};
        category.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        LinearLayout.LayoutParams fieldParams = lp(-1, 48); fieldParams.topMargin = dp(7);
        submit.addView(title, fieldParams);
        submit.addView(description, lp(-1, 76));
        submit.addView(url, lp(-1, 48));
        submit.addView(category, lp(-1, 48));
        TextView send = text("SUBMIT FOR REVIEW  ›", 12, WHITE, true);
        send.setGravity(Gravity.CENTER); send.setBackground(gradient(18, PURPLE, PURPLE2));
        LinearLayout.LayoutParams sendParams = lp(-1, 44); sendParams.topMargin = dp(8);
        submit.addView(send, sendParams);
        send.setOnClickListener(v -> {
            FirebaseUser member = FirebaseAuth.getInstance().getCurrentUser();
            if (member == null || member.isAnonymous()) { showPage("Login"); return; }
            String t = title.getText().toString().trim(), d = description.getText().toString().trim();
            String link = url.getText().toString().trim();
            if (t.length() < 2 || t.length() > 60 || d.length() > 240 ||
                !link.startsWith("https://") || link.contains(" ")) {
                showIOSMessage( "নাম, ছোট বর্ণনা ও সঠিক HTTPS লিংক দাও", Toast.LENGTH_LONG).show(); return;
            }
            send.setEnabled(false);
            Map<String,Object> data = new HashMap<>();
            data.put("title", t); data.put("description", d); data.put("url", link);
            data.put("category", categories[category.getSelectedItemPosition()]);
            data.put("uid", member.getUid()); data.put("status", "pending");
            data.put("createdAt", System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("marketplace_submissions").add(data)
                .addOnSuccessListener(ref -> {
                    send.setEnabled(true); title.setText(""); description.setText(""); url.setText("");
                    showIOSMessage( "প্রস্তাব জমা হয়েছে। যাচাইয়ের পর প্রকাশ হবে।", Toast.LENGTH_LONG).show();
                }).addOnFailureListener(error -> {
                    send.setEnabled(true);
                    showIOSMessage( "জমা হয়নি। Login ও Firestore Rules পরীক্ষা করো।", Toast.LENGTH_LONG).show();
                });
        });
        body.addView(submit, lp(-1,-2));
    }

    private void reviewMarketplaceSubmissions() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("marketplace_submissions").whereEqualTo("status", "pending").limit(50).get()
            .addOnSuccessListener(snapshot -> {
                if (!isOwnerAccount()) return;
                if (snapshot.isEmpty()) {
                    new android.app.AlertDialog.Builder(this).setMessage("এখন কোনো pending submission নেই।").setPositiveButton("ঠিক আছে", null).show();
                    return;
                }
                ArrayList<com.google.firebase.firestore.DocumentSnapshot> docs = new ArrayList<>(snapshot.getDocuments());
                String[] labels = new String[docs.size()];
                for (int i=0;i<docs.size();i++) { String n=docs.get(i).getString("title"); labels[i]=n==null?"Untitled":n; }
                new android.app.AlertDialog.Builder(this).setTitle("Review community listings").setItems(labels, (dialog, which) -> {
                    com.google.firebase.firestore.DocumentSnapshot doc=docs.get(which);
                    String title=doc.getString("title"), description=doc.getString("description"), url=doc.getString("url"), category=doc.getString("category");
                    new android.app.AlertDialog.Builder(this).setTitle(title==null?"Submission":title)
                        .setMessage((description==null?"":description)+"\n"+(url==null?"":url))
                        .setNegativeButton("Reject",(d,w)->doc.getReference().delete())
                        .setNeutralButton("Close",null)
                        .setPositiveButton("Approve",(d,w)->{
                            if(url==null || !url.startsWith("https://")) { showIOSMessage("শুধু HTTPS লিংক অনুমোদন করা যাবে",Toast.LENGTH_SHORT).show(); return; }
                            Map<String,Object> listing=new HashMap<>();
                            listing.put("title",title==null?"Untitled":title);
                            listing.put("description",description==null?"":description);
                            listing.put("url",url); listing.put("category",category==null?"Website":category);
                            listing.put("createdAt",System.currentTimeMillis());
                            db.collection("marketplace").add(listing).addOnSuccessListener(ref->doc.getReference().delete());
                        }).show();
                }).show();
            }).addOnFailureListener(error -> adminError(error));
    }

    private void buildOnline() {
        buildOnline("All");
    }

    private void buildOnline(String initialFilter) {
        activeFilter = initialFilter;
        addSearch("Search online tools...");
        banner("OVI X WEB HUB", "আসল সার্ভিসের অফিসিয়াল ওয়েবসাইট সরাসরি খোলো", "GOOGLE SEARCH", () -> openUrl("https://www.google.com"));
        chips(new String[]{"All", "Social", "Create", "More", "Video", "Design", "Music", "Productivity", "Wallpapers"});
        section("VIDEO & SOCIAL", "", null);
        addWebEntry("YouTube", "ভিডিও দেখা ও creator content", "https://www.youtube.com", "Online", "Social");
        addWebEntry("TikTok", "Short videos and creators", "https://www.tiktok.com", "Online", "Social");
        addWebEntry("Instagram", "Photos, Reels and messages", "https://www.instagram.com", "Online", "Social");
        addWebEntry("Discord", "Communities, servers and voice", "https://discord.com/app", "Online", "Social");
        addWebEntry("Telegram", "Chats, groups and channels", "https://web.telegram.org", "Online", "Social");
        section("CREATE & LEARN", "", null);
        addWebEntry("CapCut", "Video editing", "https://www.capcut.com", "Online", "Video");
        addWebEntry("Canva", "Graphics, posters and designs", "https://www.canva.com", "Online", "Design");
        addWebEntry("Photopea", "Browser-based photo editor", "https://www.photopea.com", "Online", "Design");
        addWebEntry("Unsplash", "Free photos and visual inspiration", "https://unsplash.com", "Online", "Design");
        addWebEntry("Pexels", "Free stock photos and videos", "https://www.pexels.com", "Online", "Design");
        addWebEntry("Microsoft Copilot", "AI assistant and writing", "https://copilot.microsoft.com", "Online", "Create");
        addWebEntry("Notion", "Notes and workspace", "https://www.notion.so", "Online", "Productivity");
        addWebEntry("Trello", "Tasks and project boards", "https://trello.com", "Online", "Productivity");
        addWebEntry("Duolingo", "Language learning", "https://www.duolingo.com", "Online", "Create");
        section("MUSIC, GAMES & SHOPPING", "", null);
        addWebEntry("Spotify", "Music and podcasts", "https://open.spotify.com", "Online", "Music");
        addWebEntry("YouTube Music", "Music streaming and playlists", "https://music.youtube.com", "Online", "Music");
        addWebEntry("SoundCloud", "Discover music and audio", "https://soundcloud.com", "Online", "Music");
        addWebEntry("Zedge", "Wallpapers and ringtones", "https://www.zedge.net", "Online", "Wallpapers");
        addWebEntry("Wallhaven", "Wallpaper discovery", "https://wallhaven.cc", "Online", "Wallpapers");
        addWebEntry("Netflix", "Movies and series", "https://www.netflix.com", "Online", "More");
        addWebEntry("Steam", "PC games and community", "https://store.steampowered.com", "Online", "More");
        addWebEntry("Epic Games", "PC games store", "https://store.epicgames.com", "Online", "More");
        addWebEntry("Amazon", "Online shopping", "https://www.amazon.com", "Online", "More");
        addWebEntry("AliExpress", "Online marketplace", "https://www.aliexpress.com", "Online", "More");
        addWebEntry("Uber", "Ride and delivery services", "https://www.uber.com", "Online", "More");
        addWebEntry("Grab", "Transport and delivery services", "https://www.grab.com", "Online", "More");
        section("GOOGLE TOOLS", "", null);
        addWebEntry("Google Search", "Search the web", "https://www.google.com", "Online", "More");
        addWebEntry("Google Translate", "Translate languages", "https://translate.google.com", "Online", "More");
        addWebEntry("Google Drive", "Cloud files and documents", "https://drive.google.com", "Online", "More");
        addWebEntry("Google Maps", "Maps and directions", "https://maps.google.com", "Online", "More");

        section("BANGLADESH • PUBLIC SERVICES", "সরকারি তথ্য ও নাগরিক সেবা", null);
        addWebEntry("বাংলাদেশ জাতীয় তথ্য বাতায়ন", "সরকারি দপ্তর, তথ্য ও নাগরিক সেবার প্রবেশদ্বার", "https://bangladesh.gov.bd", "Online", "More");
        addWebEntry("জাতীয় পরিচয়পত্র (NID)", "NID সংক্রান্ত সরকারি তথ্য ও সেবা", "https://services.nidw.gov.bd", "Online", "More");
        addWebEntry("জন্ম ও মৃত্যু নিবন্ধন", "জন্ম-মৃত্যু নিবন্ধনের সরকারি পোর্টাল", "https://bdris.gov.bd", "Online", "More");
        addWebEntry("সুরক্ষা", "সরকারি স্বাস্থ্যসেবা ও টিকা-সংক্রান্ত তথ্য", "https://surokkha.gov.bd", "Online", "More");
        addWebEntry("বাংলাদেশ আবহাওয়া অধিদপ্তর", "আবহাওয়ার পূর্বাভাস ও সতর্কবার্তা", "https://www.bmd.gov.bd", "Online", "More");

        section("AI & CREATOR TOOLS", "লেখা, ডিজাইন ও কনটেন্ট তৈরির টুল", null);
        addWebEntry("ChatGPT", "AI সহকারী—পড়াশোনা, আইডিয়া ও লেখার কাজে", "https://chatgpt.com", "Online", "Create");
        addWebEntry("Google Gemini", "Google-এর AI সহকারী", "https://gemini.google.com", "Online", "Create");
        addWebEntry("Microsoft Designer", "AI-সহায়তায় ডিজাইন ও ছবি তৈরি", "https://designer.microsoft.com", "Online", "Design");
        addWebEntry("Adobe Express", "পোস্টার, ভিডিও ও সোশ্যাল কনটেন্ট ডিজাইন", "https://www.adobe.com/express/", "Online", "Design");
        addWebEntry("Figma", "ইন্টারফেস ও UI ডিজাইন", "https://www.figma.com", "Online", "Design");
        addWebEntry("Krita", "ডিজিটাল আঁকা ও ইলাস্ট্রেশন সফটওয়্যার", "https://krita.org", "Online", "Design");

        section("DEVELOPMENT & TECH", "কোডিং, ওয়েবসাইট ও প্রযুক্তি শেখা", null);
        addWebEntry("GitHub", "কোড সংরক্ষণ ও ওপেন-সোর্স প্রজেক্ট", "https://github.com", "Online", "Productivity");
        addWebEntry("GitHub Docs", "Git ও GitHub ব্যবহারের নির্দেশিকা", "https://docs.github.com", "Online", "Productivity");
        addWebEntry("W3Schools", "HTML, CSS, JavaScript ও ওয়েব ডেভেলপমেন্ট শেখা", "https://www.w3schools.com", "Online", "Create");
        addWebEntry("MDN Web Docs", "ওয়েব প্রযুক্তির নির্ভরযোগ্য ডকুমেন্টেশন", "https://developer.mozilla.org", "Online", "Create");
        addWebEntry("Replit", "ব্রাউজারে কোড লেখা ও প্রজেক্ট তৈরি", "https://replit.com", "Online", "Productivity");

        section("GAMING • OFFICIAL", "গেমের খবর, সহায়তা ও কমিউনিটি", null);
        addWebEntry("Roblox", "গেম ও অভিজ্ঞতার অফিসিয়াল প্ল্যাটফর্ম", "https://www.roblox.com", "Online", "More");
        addWebEntry("Minecraft", "Minecraft-এর অফিসিয়াল সাইট ও তথ্য", "https://www.minecraft.net", "Online", "More");
        addWebEntry("Riot Games", "গেম, আপডেট ও প্লেয়ার সাপোর্ট", "https://www.riotgames.com", "Online", "More");
        addWebEntry("Supercell", "Supercell গেম ও অফিসিয়াল খবর", "https://supercell.com", "Online", "More");
    }



    private void buildVipZone() {
        addVipMembershipCard();
        addSearch("Search featured collection...");
        banner("OVI X VIP ZONE", "বিশেষভাবে সাজানো রিসোর্স ও জনপ্রিয় সার্ভিসের সংগ্রহ",
            "REFRESH", () -> showPage("VIP Zone"));
        TextView notice=text("এখানে কোনো পেমেন্ট বা VIP কেনাকাটা চালু নেই। সদস্য পরিচিতি ও প্রকাশিত রিসোর্স ব্যবহার করা যাবে।",10,MUTED,false);
        pad(notice,12,10,12,10);
        notice.setBackground(shape(PANEL,Color.rgb(61,105,100),14));
        body.addView(notice,lp(-1,-2));
        section("COMMUNITY","সদস্য পরিচিতি",null);
        addSettingsAction("Community Board","শুধু নিজের Discovery চালু করা সদস্যদের তালিকা","explore",()->showPage("Community Board"),false);
        section("CREATE & DESIGN","",null);
        addWebEntry("Canva","ডিজাইন, পোস্টার ও টেমপ্লেট","https://www.canva.com","Online","Create");
        addWebEntry("CapCut","ভিডিও এডিটিং ও ক্রিয়েটিভ টুল","https://www.capcut.com","Online","Create");
        addWebEntry("Photopea","ব্রাউজারে ছবি সম্পাদনা","https://www.photopea.com","Online","Create");
        section("LEARN & DISCOVER","",null);
        addWebEntry("OpenStax","বিনামূল্যের পাঠ্যবই","https://openstax.org","Education","Books");
        addWebEntry("MIT OpenCourseWare","প্রকাশিত কোর্স ও লেকচার","https://ocw.mit.edu","Education","Science");
        addWebEntry("freeCodeCamp","প্রোগ্রামিং শেখা","https://www.freecodecamp.org/learn","Education","Skills");
        section("MUSIC & PRODUCTIVITY","",null);
        addWebEntry("Spotify","মিউজিক ও পডকাস্ট","https://open.spotify.com","Online","More");
        addWebEntry("Notion","নোট ও ওয়ার্কস্পেস","https://www.notion.so","Online","Create");
        addWebEntry("Trello","কাজ ও প্রজেক্ট পরিকল্পনা","https://trello.com","Online","Create");
        section("OVI X PUBLISHED PICKS","",null);
        loadFirestoreEntries("content","Apps",20);
        loadFirestoreEntries("content","Education",20);
    }

    private void addVipMembershipCard() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean signedIn = user != null && !user.isAnonymous();
        String displayName = signedIn && user.getDisplayName() != null
            && !user.getDisplayName().trim().isEmpty() ? user.getDisplayName().trim() : "OVI X Member";
        LinearLayout card=column();
        pad(card,18,17,18,17);
        card.setBackground(gradient(24,Color.rgb(87,35,76),Color.rgb(42,24,53),Color.rgb(17,17,28)));
        card.setElevation(dp(8));
        LinearLayout top=row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout brandBox=column();
        brandBox.addView(text("OVI X",25,Color.WHITE,true));
        brandBox.addView(text("ROYAL MEMBER CARD",9,Color.rgb(238,198,224),true));
        top.addView(brandBox,new LinearLayout.LayoutParams(0,-2,1));
        TextView emblem=text("✦",30,Color.rgb(255,211,145),true);
        emblem.setGravity(Gravity.CENTER);
        top.addView(emblem,lp(42,42));
        card.addView(top);
        TextView name=text(displayName,19,Color.WHITE,true);
        LinearLayout.LayoutParams nameParams=lp(-1,-2);nameParams.topMargin=dp(18);card.addView(name,nameParams);
        TextView memberId=text(signedIn ? "MEMBER ID  •  "+getOviMemberId(user) : "SIGN IN TO GET YOUR MEMBER ID",
            10,Color.rgb(226,211,230),true);
        LinearLayout.LayoutParams idParams=lp(-1,-2);idParams.topMargin=dp(5);card.addView(memberId,idParams);
        LinearLayout details=row();details.setGravity(Gravity.CENTER_VERTICAL);
        TextView status=text(signedIn ? "COMMUNITY MEMBER" : "GUEST ACCESS",9,Color.rgb(255,224,190),true);
        status.setPadding(dp(11),dp(7),dp(11),dp(7));
        status.setBackground(shape(Color.rgb(76,47,72),Color.rgb(171,117,155),18));
        details.addView(status,new LinearLayout.LayoutParams(0,-2,1));
        TextView action=text(signedIn ? "PROFILE  ›" : "SIGN IN  ›",10,Color.WHITE,true);
        action.setGravity(Gravity.CENTER);
        action.setPadding(dp(12),dp(8),dp(12),dp(8));
        action.setBackground(shape(Color.rgb(103,63,95),Color.rgb(191,137,168),15));
        details.addView(action);
        LinearLayout.LayoutParams detailsParams=lp(-1,-2);detailsParams.topMargin=dp(18);card.addView(details,detailsParams);
        action.setOnClickListener(v->showPage(signedIn ? "Profile" : "Login"));
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(12);body.addView(card,p);
    }

    private void addCoinWallet() {
        addSettingsAction("Coin Wallet","Payment verification is not connected yet. No payment or coin credit is active.","info",
            ()->showPage("bKash Payment"),false);
    }

    private void buildBkashPayment() {
        banner("COIN WALLET","Wallet এখনো চালু হয়নি","SETTINGS",()->showPage("Settings"));
        LinearLayout panel=column();
        pad(panel,17,17,17,17);
        panel.setBackground(shape(PANEL,PURPLE2,18));
        AppIconView icon=new AppIconView("info",PURPLE);
        panel.addView(icon,lp(42,42));
        panel.addView(text("PAYMENT NOT ACTIVE",14,WHITE,true));
        TextView note=text("এই অ্যাপে এখনো অনুমোদিত bKash payment verification বা server-side coin credit যুক্ত হয়নি। তাই এখানে টাকা পাঠানো, Transaction ID জমা দেওয়া বা PIN/OTP দেওয়ার কোনো ব্যবস্থা নেই।",11,MUTED,false);
        LinearLayout.LayoutParams noteParams=lp(-1,-2);
        noteParams.topMargin=dp(9);
        panel.addView(note,noteParams);
        LinearLayout.LayoutParams panelParams=lp(-1,-2);
        panelParams.bottomMargin=dp(14);
        body.addView(panel,panelParams);
    }

    private String getOviMemberId(FirebaseUser user) {
        if (user == null || user.isAnonymous()) return "";
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(user.getUid().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            long value = 0;
            for (int i = 0; i < 8; i++) value = (value * 256 + (hash[i] & 0xff)) % 900000000L;
            return String.valueOf(100000000L + value);
        } catch (Exception ignored) {
            long value = Math.abs((long) user.getUid().hashCode()) % 900000000L;
            return String.valueOf(100000000L + value);
        }
    }

    private void buildProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean signedIn = user != null && !user.isAnonymous();
        boolean guest = !signedIn;

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER);
        pad(hero,18,20,18,18);
        hero.setBackground(gradient(24,Color.rgb(39,20,34),Color.rgb(13,12,19)));

        profileAvatarView = new ImageView(this);
        profileAvatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        profileAvatarView.setBackground(shape(Color.rgb(31,24,34),Color.rgb(236,164,193),70));
        profileAvatarView.setClipToOutline(true);
        String localPhoto = localPrefs().getString(localAccountKey("profile_photo_uri"),"");
        if (!localPhoto.isEmpty()) {
            try { profileAvatarView.setImageURI(Uri.parse(localPhoto)); }
            catch(Exception ignored) { profileAvatarView.setImageResource(android.R.drawable.ic_menu_myplaces); }
        } else if (user != null && user.getPhotoUrl() != null) {
            loadProfileImage(user.getPhotoUrl().toString());
        } else {
            profileAvatarView.setImageResource(android.R.drawable.ic_menu_myplaces);
        }
        profileAvatarView.setElevation(dp(5));
        hero.addView(profileAvatarView,lp(106,106));
        TextView accountState = text(signedIn ? "●  ACCOUNT CONNECTED" : "●  GUEST MODE",9,
            signedIn ? Color.rgb(113,220,164) : MUTED,true);
        accountState.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stateParams=lp(-1,-2); stateParams.topMargin=dp(8);
        hero.addView(accountState,stateParams);

        String savedDisplayName = localPrefs().getString(localAccountKey("profile_display_name"), "");
        String displayName = !savedDisplayName.trim().isEmpty() ? savedDisplayName :
            (signedIn && user.getDisplayName()!=null && !user.getDisplayName().trim().isEmpty()
                ? user.getDisplayName() : "Guest Account");
        profileNameView = text(displayName,20,WHITE,true);
        profileNameView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np=lp(-1,-2); np.topMargin=dp(12);
        hero.addView(profileNameView,np);

        String memberId = signedIn ? getOviMemberId(user) : "";
        profileIdView = text(signedIn ? "OVI X MEMBER ID  •  " + memberId : "GUEST ACCOUNT  •  Sign in to get a Member ID",
            11,Color.rgb(255,190,211),true);
        profileIdView.setGravity(Gravity.CENTER);
        profileIdView.setTextIsSelectable(true);
        LinearLayout.LayoutParams ip=lp(-1,-2); ip.topMargin=dp(5);
        hero.addView(profileIdView,ip);
        if (signedIn) {
            profileIdView.setOnClickListener(v -> {
                android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                cb.setPrimaryClip(android.content.ClipData.newPlainText("OVI X Member ID",memberId));
                showIOSMessage("Member ID কপি হয়েছে",Toast.LENGTH_SHORT).show();
            });
        }
        LinearLayout.LayoutParams hp=lp(-1,-2); hp.bottomMargin=dp(14);
        body.addView(hero,hp);
        if (signedIn) {
            String accountEmail = user.getEmail() == null ? "ইমেইল পাওয়া যায়নি" : user.getEmail();
            TextView emailLine = text(accountEmail, 12, MUTED, false);
            emailLine.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams emailLineParams = lp(-1, -2);
            emailLineParams.bottomMargin = dp(12);
            body.addView(emailLine, emailLineParams);
            addSettingsAction("Edit Profile Name", "প্রোফাইলের নাম পরিবর্তন করো", "profile",
                () -> editProfileName(), false);
            addSettingsAction("Profile Photo", "Google ছবি অথবা ফোনের ছবি বেছে নাও", "image",
                () -> chooseProfilePhoto(), false);
            addSettingsAction("Sign Out", "এই ডিভাইস থেকে অ্যাকাউন্ট লগআউট করো", "logout",
                () -> showSignOutDialog(), true);
        } else {
            addSettingsAction("Login / Create Account", "Gmail ও পাসওয়ার্ড অথবা Google দিয়ে প্রবেশ করো",
                "profile", () -> { loginCreateMode = false; showPage("Login"); }, false);
        }
        if (signedIn) {
            LinearLayout memberCard=column();
            pad(memberCard,14,12,14,12);
            memberCard.setBackground(gradient(17,Color.rgb(48,25,43),Color.rgb(22,16,26)));
            LinearLayout memberTop=row(); memberTop.setGravity(Gravity.CENTER_VERTICAL);
            TextView memberTitle=text("YOUR OVI X ID",10,Color.rgb(255,184,207),true);
            memberTop.addView(memberTitle,new LinearLayout.LayoutParams(0,-2,1));
            TextView copy=text("COPY",9,WHITE,true); copy.setGravity(Gravity.CENTER);
            copy.setBackground(shape(PURPLE2,0,10)); memberTop.addView(copy,lp(58,29));
            memberCard.addView(memberTop);
            TextView number=text(memberId,24,WHITE,true); number.setGravity(Gravity.CENTER);
            number.setLetterSpacing(0.12f);
            LinearLayout.LayoutParams numberParams=lp(-1,-2); numberParams.topMargin=dp(7);
            memberCard.addView(number,numberParams);
            TextView note=text("এই নম্বরটি তোমার অ্যাকাউন্টের স্থায়ী Member ID",9,MUTED,false); note.setGravity(Gravity.CENTER);
            memberCard.addView(note);
            View.OnClickListener copyMember=v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE); cm.setPrimaryClip(android.content.ClipData.newPlainText("OVI X Member ID",memberId)); showIOSMessage("Member ID কপি হয়েছে",Toast.LENGTH_SHORT).show();};
            copy.setOnClickListener(copyMember); number.setOnClickListener(copyMember); memberCard.setOnClickListener(copyMember);
            LinearLayout.LayoutParams memberParams=lp(-1,-2); memberParams.bottomMargin=dp(12); body.addView(memberCard,memberParams);
        }

        addSettingsAction("Admin Panel",
            isOwnerAccount() ? "Owner Management • কনটেন্ট, নোটিশ ও আপডেট"
                : "Owner access only • অনুমোদিত Owner অ্যাকাউন্ট প্রয়োজন",
            "shield", () -> verifyOwnerAccess(true), false);

        LinearLayout settingsCard=row();
        settingsCard.setGravity(Gravity.CENTER_VERTICAL);
        pad(settingsCard,16,14,16,14);
        settingsCard.setBackground(shape(PANEL,PURPLE2,18));
        AppIconView settingsIcon=new AppIconView("settings",PURPLE);
        settingsCard.addView(settingsIcon,lp(38,38));
        LinearLayout settingsText=column();
        settingsText.addView(text("Settings",15,WHITE,true));
        TextView settingsSub=text("Appearance, account, saved items ও অ্যাপের সব সেটিংস",10,MUTED,false);
        LinearLayout.LayoutParams settingsSubParams=lp(-1,-2);
        settingsSubParams.topMargin=dp(3);
        settingsText.addView(settingsSub,settingsSubParams);
        LinearLayout.LayoutParams settingsTextParams=new LinearLayout.LayoutParams(0,-2,1);
        settingsTextParams.leftMargin=dp(12);
        settingsCard.addView(settingsText,settingsTextParams);
        settingsCard.addView(text("›",24,MUTED,true),lp(22,34));
        settingsCard.setOnClickListener(v->{animatePress(settingsCard);showPage("Settings");});
        body.addView(settingsCard,lp(-1,-2));
    }

    private void buildSettings() {
        banner("SETTINGS","অ্যাকাউন্ট, অ্যাপ ও গেমিং সেটিংস","PROFILE",()->showPage("Profile"));
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        boolean signedIn=user!=null&&!user.isAnonymous();

        section("MEMBERSHIP","সদস্যতা",null);
        addVipMembershipCard();
        addCoinWallet();

        section("ACCOUNT","অ্যাকাউন্ট ও প্রোফাইল",null);
        if(signedIn) {
            String email=user.getEmail()==null?"Google account connected":user.getEmail();
            addSettingsAction("Google Account",email,"profile",()->new android.app.AlertDialog.Builder(this)
                .setTitle("Google Account")
                .setMessage("Name: "+(user.getDisplayName()==null?"OVI X User":user.getDisplayName())+
                    "\nOVI X Member ID: "+getOviMemberId(user)+
                    "\nEmail: "+(user.getEmail()==null?"Not available":user.getEmail()))
                .setPositiveButton("OK",null).show(),false);
            addSettingsAction("Edit Profile Name","প্রোফাইলে দেখানো নাম পরিবর্তন করো","profile",()->editProfileName(),false);
            addSettingsAction("Profile Photo","Google ছবি অথবা ডিভাইসের ছবি বেছে নাও","image",()->chooseProfilePhoto(),false);
            addSettingsAction("Member Discovery","নাম ও Member ID দিয়ে খুঁজে পাওয়ার সেটিংস","explore",()->managePublicProfile(user),false);
            loadSavedProfile(user);
        } else {
            addSettingsAction("Google Login","অ্যাকাউন্ট যুক্ত করে প্রোফাইল কাস্টমাইজ করো","profile",()->showPage("Login"),false);
        }

        section("APPEARANCE","অ্যাপের চেহারা",null);
        LinearLayout themeRow=row();
        themeRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] themeNames={"☀  Light","☾  Dark"};
        for(int themeIndex=0;themeIndex<2;themeIndex++) {
            final boolean chooseDark=themeIndex==1;
            LinearLayout option=column();
            option.setGravity(Gravity.CENTER);
            pad(option,8,13,8,13);
            boolean selectedTheme=darkMode==chooseDark;
            option.setBackground(shape(selectedTheme?PANEL2:PANEL,selectedTheme?PURPLE2:0,15));
            TextView optionText=text(themeNames[themeIndex],12,WHITE,true);
            optionText.setGravity(Gravity.CENTER);
            option.addView(optionText,lp(-1,25));
            TextView stateText=text(selectedTheme?"SELECTED":"TAP TO USE",8,MUTED,true);
            stateText.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams stateParams=lp(-1,17);
            stateParams.topMargin=dp(3);
            option.addView(stateText,stateParams);
            LinearLayout.LayoutParams optionParams=new LinearLayout.LayoutParams(0,-2,1);
            optionParams.setMargins(dp(3),0,dp(3),0);
            themeRow.addView(option,optionParams);
            option.setOnClickListener(v->setDarkMode(chooseDark));
        }
        LinearLayout.LayoutParams themeParams=lp(-1,-2);
        themeParams.bottomMargin=dp(14);
        body.addView(themeRow,themeParams);

        boolean soundsEnabled=localPrefs().getBoolean("ui_sounds_enabled",true);
        addSettingsAction("App Sound Effects",soundsEnabled?"Button and Game Mode sounds are ON":"Button and Game Mode sounds are OFF",
            "info",()->{
                boolean next=!localPrefs().getBoolean("ui_sounds_enabled",true);
                localPrefs().edit().putBoolean("ui_sounds_enabled",next).apply();
                if(next) playUiSound(0);
                showPage("Settings",false);
            },false);

        section("MOTION & FEEDBACK","অ্যানিমেশন ও ব্যবহার অভিজ্ঞতা",null);
        boolean reduceMotion = localPrefs().getBoolean("reduce_motion", false);
        addSettingsAction("Reduce Motion", reduceMotion
            ? "কম অ্যানিমেশন চালু আছে" : "Soft page ও button animation চালু আছে",
            "activity", () -> {
                boolean next = !localPrefs().getBoolean("reduce_motion", false);
                localPrefs().edit().putBoolean("reduce_motion", next).apply();
                showPage("Settings", false);
            }, false);

        section("SMART TOOLS","দৈনন্দিন কাজে ব্যবহারযোগ্য টুল",null);
        addSettingsAction("Smart Notes","নিজের নোট ফোনেই সংরক্ষণ করো","file",()->showPage("Smart Notes"),false);
        addSettingsAction("Smart Planner","কাজের তালিকা তৈরি ও সম্পন্ন চিহ্নিত করো","activity",()->showPage("Smart Planner"),false);
        addSettingsAction("Community Board","সদস্যদের opt-in public directory","explore",()->showPage("Community Board"),false);

        section("GAMING & ACTIVITY","গেমিং ও ব্যবহার রিপোর্ট",null);
        addSettingsAction("Game Mode","Game detection, DND ও gaming preferences","boost",()->showPage("Game Mode"),false);
        addSettingsAction("Activity Report","Screen time, app usage ও gaming time","activity",()->showPage("Activity"),false);

        section("YOUR CONTENT","সংরক্ষিত ও সাম্প্রতিক কনটেন্ট",null);
        addSettingsAction("Saved Items","তোমার সংরক্ষণ করা কনটেন্ট","saved",()->showPage("Saved Items"),false);
        addSettingsAction("Recent Activity","সম্প্রতি খোলা বা ডাউনলোড করা ফাইল","history",()->showPage("Recent Activity"),false);

        section("HELP & APP INFORMATION","সহায়তা ও অ্যাপের তথ্য",null);
        addSettingsAction("Help & Support","সহায়তা ও যোগাযোগ","chat",()->showPage("Support"),false);
        addSettingsAction("App Version","NIGHTSHADE • Version "+BuildConfig.VERSION_NAME,"info",
            ()->showIOSMessage("NIGHTSHADE • Version "+BuildConfig.VERSION_NAME,Toast.LENGTH_SHORT).show(),false);
        addSettingsAction(signedIn?"Sign Out":"Login","অ্যাকাউন্ট সেশন পরিচালনা করো","logout",
            ()->{if(signedIn)showSignOutDialog();else showPage("Login");},true);

        section("ALL APP FEATURES","সব ক্যাটাগরি ও টুলস",null);
        addHomeFeatureDirectory();
    }

    private void addSettingsAction(String title,String subtitle,String icon,Runnable action,boolean danger) {
        LinearLayout setting=row();
        setting.setGravity(Gravity.CENTER_VERTICAL);
        pad(setting,13,11,13,11);
        setting.setBackground(shape(PANEL,PURPLE2,16));
        AppIconView iconView=new AppIconView(icon,danger?Color.rgb(205,91,128):PURPLE);
        setting.addView(iconView,lp(34,34));
        LinearLayout details=column();
        details.addView(text(title,13,danger?Color.rgb(205,91,128):WHITE,true));
        TextView sub=text(subtitle,10,MUTED,false);
        sub.setMaxLines(2);
        LinearLayout.LayoutParams subParams=lp(-1,-2);
        subParams.topMargin=dp(3);
        details.addView(sub,subParams);
        LinearLayout.LayoutParams detailsParams=new LinearLayout.LayoutParams(0,-2,1);
        detailsParams.leftMargin=dp(11);
        setting.addView(details,detailsParams);
        setting.addView(text("›",22,MUTED,true),lp(20,30));
        LinearLayout.LayoutParams params=lp(-1,-2);
        params.bottomMargin=dp(8);
        body.addView(setting,params);
        if ("App Sound Effects".equals(title)) setting.setTag("ovix_special_sound");
        setting.setOnClickListener(v->{animatePress(setting);action.run();});
    }


    // Premium confirmation for a real sign-out action; this does not delete the account.
    private void showSignOutDialog() {
        LinearLayout card = column();
        pad(card, 22, 22, 22, 20);
        card.setBackground(gradient(24, Color.rgb(31, 25, 36),
            Color.rgb(16, 22, 29)));

        TextView eyebrow = text("NIGHTSHADE  •  ACCOUNT SECURITY", 9,
            Color.rgb(236, 164, 193), true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setLetterSpacing(0.13f);
        card.addView(eyebrow, lp(-1, -2));

        TextView heading = text("সাইন আউট করতে চাও?", 22, WHITE, true);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = lp(-1, -2);
        hp.topMargin = dp(13);
        card.addView(heading, hp);

        TextView message = text(
            "এই ডিভাইস থেকে তোমার OVI X সেশন বন্ধ হবে। তোমার অ্যাকাউন্ট বা সংরক্ষিত তথ্য মুছে যাবে না।",
            13, MUTED, false);
        message.setGravity(Gravity.CENTER);
        message.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams mp = lp(-1, -2);
        mp.topMargin = dp(9);
        mp.bottomMargin = dp(20);
        card.addView(message, mp);

        TextView stay = text("না, OVI X-এ থাকব", 12, WHITE, true);
        stay.setGravity(Gravity.CENTER);
        stay.setBackground(shape(Color.rgb(39, 53, 53),
            Color.rgb(75, 132, 122), 15));
        card.addView(stay, lp(-1, 47));

        TextView confirm = text("সাইন আউট করো", 12, Color.rgb(255, 239, 244), true);
        confirm.setGravity(Gravity.CENTER);
        confirm.setBackground(shape(Color.rgb(116, 43, 72),
            Color.rgb(205, 91, 128), 15));
        LinearLayout.LayoutParams cp = lp(-1, 47);
        cp.topMargin = dp(9);
        card.addView(confirm, cp);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this).setView(card).create();
        stay.setOnClickListener(v -> dialog.dismiss());
        confirm.setOnClickListener(v -> {
            dialog.dismiss();
            FirebaseAuth.getInstance().signOut();
            ownerAccessVerified = false;
            ownerAccessUid = "";
            GoogleSignIn.getClient(this, new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN).build()).signOut();
            showPage("Home");
            showIOSMessage( "তুমি OVI X থেকে সাইন আউট হয়েছো",
                Toast.LENGTH_SHORT).show();
        });
        dialog.setCancelable(true);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(36), dp(420)),
                -2);
        }
    }

    private void editProfileName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            showIOSMessage( "আগে Google Login করো", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout card = column();
        pad(card, 22, 22, 22, 20);
        card.setBackground(gradient(24, Color.rgb(31, 25, 36),
            Color.rgb(16, 22, 29)));

        TextView eyebrow = text("OVI X  •  PERSONAL PROFILE", 9,
            Color.rgb(236, 164, 193), true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setLetterSpacing(0.13f);
        card.addView(eyebrow, lp(-1, -2));

        TextView heading = text("নাম পরিবর্তন করো", 21, WHITE, true);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = lp(-1, -2);
        headingParams.topMargin = dp(12);
        card.addView(heading, headingParams);

        TextView hint = text("তোমার OVI X প্রোফাইলে যে নাম দেখা যাবে সেটি লিখো।",
            12, MUTED, false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = lp(-1, -2);
        hintParams.topMargin = dp(7);
        hintParams.bottomMargin = dp(16);
        card.addView(hint, hintParams);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);
        input.setHint("তোমার নাম লিখো");
        input.setPadding(dp(15), dp(13), dp(15), dp(13));
        input.setBackground(shape(Color.rgb(25, 28, 38),
            Color.rgb(104, 73, 103), 14));
        input.setText(profileNameView == null ? "" :
            profileNameView.getText().toString());
        input.setSelection(input.getText().length());
        input.setFilters(new android.text.InputFilter[] {
            new android.text.InputFilter.LengthFilter(30)
        });
        card.addView(input, lp(-1, 52));

        LinearLayout buttons = row();
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams buttonsParams = lp(-1, 48);
        buttonsParams.topMargin = dp(17);

        TextView cancel = text("বাতিল", 12, WHITE, true);
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(shape(Color.rgb(43, 47, 58), 0, 14));
        LinearLayout.LayoutParams cancelParams =
            new LinearLayout.LayoutParams(0, -1, 1);
        cancelParams.rightMargin = dp(6);
        buttons.addView(cancel, cancelParams);

        TextView save = text("সংরক্ষণ করো", 12,
            Color.rgb(255, 239, 246), true);
        save.setGravity(Gravity.CENTER);
        save.setBackground(shape(Color.rgb(116, 43, 72),
            Color.rgb(205, 91, 128), 14));
        LinearLayout.LayoutParams saveParams =
            new LinearLayout.LayoutParams(0, -1, 1);
        saveParams.leftMargin = dp(6);
        buttons.addView(save, saveParams);
        card.addView(buttons, buttonsParams);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this).setView(card).create();
        cancel.setOnClickListener(v -> dialog.dismiss());
        save.setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty() || name.length() > 30) {
                showIOSMessage( "নাম ১ থেকে ৩০ অক্ষরের মধ্যে দাও",
                    Toast.LENGTH_LONG).show();
                return;
            }

            save.setEnabled(false);
            save.setAlpha(0.65f);
            localPrefs().edit().putString(
                localAccountKey("profile_display_name"), name).apply();
            if (profileNameView != null) profileNameView.setText(name);

            Map<String, Object> data = new HashMap<>();
            data.put("displayName", name);
            data.put("updatedAt", System.currentTimeMillis());

            FirebaseFirestore.getInstance().collection("users")
                .document(user.getUid()).set(data,
                    com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(v2 -> {
                    syncPublicProfile(user, name);
                    com.google.firebase.auth.UserProfileChangeRequest request =
                        new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(name).build();
                    user.updateProfile(request);
                    dialog.dismiss();
                    showIOSMessage( "প্রোফাইলের নাম সংরক্ষণ হয়েছে",
                        Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    save.setEnabled(true);
                    save.setAlpha(1f);
                    showIOSMessage(
                        "সংরক্ষণ করা যায়নি। আবার চেষ্টা করো",
                        Toast.LENGTH_LONG).show();
                });
        });

        dialog.setCancelable(true);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                android.R.color.transparent);
            dialog.getWindow().setLayout(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(36),
                    dp(420)), -2);
            dialog.getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private void loadSavedProfile(FirebaseUser user) {
        FirebaseFirestore.getInstance().collection("users")
            .document(user.getUid()).get()
            .addOnSuccessListener(doc -> {
                if (!doc.exists()) {
                    String defaultName = user.getDisplayName() == null ?
                        "OVI X User" : user.getDisplayName();
                    Map<String, Object> data = new HashMap<>();
                    data.put("displayName", defaultName);
                    data.put("email", user.getEmail() == null ? "" : user.getEmail());
                    data.put("createdAt", System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("users")
                        .document(user.getUid()).set(data,
                            com.google.firebase.firestore.SetOptions.merge());
                    syncPublicProfile(user, defaultName);
                    return;
                }

                String name = localPrefs().getString(localAccountKey("profile_display_name"), "");
                if (name.trim().isEmpty()) name = doc.getString("displayName");
                if (name != null && profileNameView != null) {
                    profileNameView.setText(name);
                    syncPublicProfile(user, name);
                }
            });
    }

    private void syncPublicProfile(FirebaseUser user, String displayName) {
        if (user == null || user.isAnonymous() || displayName == null ||
            displayName.trim().isEmpty() || displayName.length() > 30) return;
        com.google.firebase.firestore.DocumentReference ref =
            FirebaseFirestore.getInstance().collection("public_profiles").document(user.getUid());
        // Public discovery is strictly opt-in. Never create or re-enable a listing here.
        ref.get().addOnSuccessListener(existing -> {
            if (!existing.exists() || !Boolean.TRUE.equals(existing.getBoolean("discoveryEnabled"))) return;
            Map<String, Object> publicData = new HashMap<>();
            publicData.put("displayName", displayName.trim());
            publicData.put("memberId", getOviMemberId(user));
            publicData.put("discoveryEnabled", true);
            publicData.put("updatedAt", System.currentTimeMillis());
            ref.set(publicData, com.google.firebase.firestore.SetOptions.merge())
                .addOnFailureListener(error -> android.util.Log.w(
                    "OVI_X_PROFILE", "Public profile sync failed", error));
        }).addOnFailureListener(error -> android.util.Log.w(
            "OVI_X_PROFILE", "Public profile privacy check failed", error));
    }

    private void managePublicProfile(FirebaseUser user) {
        if (user == null || user.isAnonymous()) return;
        com.google.firebase.firestore.DocumentReference ref =
            FirebaseFirestore.getInstance().collection("public_profiles").document(user.getUid());
        ref.get().addOnSuccessListener(doc -> {
            boolean enabled = doc.exists() && Boolean.TRUE.equals(doc.getBoolean("discoveryEnabled"));
            LinearLayout card = column();
            pad(card, 20, 20, 20, 18);
            card.setBackground(gradient(26, Color.rgb(250,250,253), Color.rgb(237,240,247)));

            TextView eyebrow = text("OVI X  •  PRIVACY CONTROL", 9,
                Color.rgb(112,91,145), true);
            eyebrow.setGravity(Gravity.CENTER);
            eyebrow.setLetterSpacing(0.12f);
            card.addView(eyebrow, lp(-1,-2));

            TextView heading = text("Member Discovery", 21, Color.rgb(32,35,48), true);
            heading.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams headingParams = lp(-1,-2);
            headingParams.topMargin = dp(10);
            card.addView(heading, headingParams);

            TextView description = text(
                "চালু করলে অন্য সাইন-ইন করা সদস্যরা তোমার নাম ও ৯ সংখ্যার Member ID দিয়ে তোমাকে খুঁজতে পারবে। ইমেইল ও প্রোফাইল ছবি প্রকাশ হবে না।",
                12, Color.rgb(91,96,111), false);
            description.setGravity(Gravity.CENTER);
            description.setLineSpacing(dp(4),1f);
            LinearLayout.LayoutParams descriptionParams = lp(-1,-2);
            descriptionParams.topMargin = dp(9);
            card.addView(description, descriptionParams);

            LinearLayout statusCard = row();
            statusCard.setGravity(Gravity.CENTER_VERTICAL);
            pad(statusCard,13,12,13,12);
            statusCard.setBackground(shape(Color.WHITE,Color.rgb(222,225,234),17));
            LinearLayout statusText = column();
            statusText.addView(text("Discovery status",12,Color.rgb(42,45,58),true));
            TextView state = text(enabled ? "চালু আছে" : "বন্ধ আছে",10,
                enabled ? Color.rgb(30,145,99) : Color.rgb(125,128,140),true);
            LinearLayout.LayoutParams stateParams = lp(-1,-2);
            stateParams.topMargin = dp(3);
            statusText.addView(state,stateParams);
            statusCard.addView(statusText,new LinearLayout.LayoutParams(0,-2,1));

            Switch toggle = new Switch(this);
            toggle.setText("চালু");
            toggle.setTextColor(Color.rgb(42,45,58));
            toggle.setTextSize(12);
            toggle.setChecked(enabled);
            statusCard.addView(toggle,lp(-2,-2));
            LinearLayout.LayoutParams statusParams = lp(-1,-2);
            statusParams.topMargin = dp(16);
            card.addView(statusCard,statusParams);

            TextView save = text("পরিবর্তন সংরক্ষণ করো",13,Color.WHITE,true);
            save.setGravity(Gravity.CENTER);
            save.setBackground(gradient(16,Color.rgb(139,105,190),Color.rgb(103,91,161)));
            LinearLayout.LayoutParams saveParams = lp(-1,48);
            saveParams.topMargin = dp(14);
            card.addView(save,saveParams);

            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setView(card).create();
            save.setOnClickListener(v -> {
                boolean next = toggle.isChecked();
                save.setEnabled(false);
                save.setText("সংরক্ষণ হচ্ছে…");
                Map<String,Object> publicData = new HashMap<>();
                publicData.put("discoveryEnabled",next);
                publicData.put("updatedAt",System.currentTimeMillis());
                if (next) {
                    String name = localPrefs().getString(localAccountKey("profile_display_name"),"");
                    if (name.trim().isEmpty()) name = user.getDisplayName() == null
                        ? "OVI X User" : user.getDisplayName();
                    publicData.put("displayName",name);
                    publicData.put("memberId",getOviMemberId(user));
                }
                ref.set(publicData,com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener(done -> {
                        dialog.dismiss();
                        showIOSMessage(next ? "Member Discovery চালু হয়েছে"
                            : "Member Discovery বন্ধ হয়েছে",Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(error -> {
                        save.setEnabled(true);
                        save.setText("আবার চেষ্টা করো");
                        showIOSMessage("পরিবর্তন করা যায়নি। Firestore Rules পরীক্ষা করো।",
                            Toast.LENGTH_LONG).show();
                    });
            });
            dialog.setCancelable(true);
            dialog.show();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                dialog.getWindow().setLayout(
                    Math.min(getResources().getDisplayMetrics().widthPixels - dp(36),dp(420)),-2);
            }
        }).addOnFailureListener(error ->
            showIOSMessage("Member Discovery status পাওয়া যায়নি",Toast.LENGTH_SHORT).show());
    }

    private void attachClickSounds(View view) {
        if (view == null) return;
        if (view.isClickable() && !"ovix_special_sound".equals(view.getTag())) {
            view.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_UP) playUiSound(0);
                return false;
            });
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) attachClickSounds(group.getChildAt(i));
        }
    }

    private void playUiSound(int type) {
        if (!localPrefs().getBoolean("ui_sounds_enabled", false)) return;
        try {
            if (uiToneGenerator == null) {
                uiToneGenerator = new ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 38);
            }
            int tone = type == 1 ? ToneGenerator.TONE_PROP_ACK
                    : type == 2 ? ToneGenerator.TONE_PROP_NACK : ToneGenerator.TONE_PROP_BEEP;
            uiToneGenerator.startTone(tone, type == 0 ? 35 : 115);
        } catch (Exception ignored) {}
    }

    private boolean hasDndAccess() {
        if (android.os.Build.VERSION.SDK_INT < 23) return false;
        android.app.NotificationManager manager =
                (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        return manager != null && manager.isNotificationPolicyAccessGranted();
    }

    private void restoreGameDnd() {
        if (android.os.Build.VERSION.SDK_INT < 23) return;
        SharedPreferences prefs = localPrefs();
        if (!prefs.getBoolean("game_dnd_applied", false)) return;
        android.app.NotificationManager manager =
                (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null || !manager.isNotificationPolicyAccessGranted()) return;
        int previous = prefs.getInt("game_dnd_previous_filter",
                android.app.NotificationManager.INTERRUPTION_FILTER_ALL);
        try {
            manager.setInterruptionFilter(previous);
            prefs.edit().putBoolean("game_dnd_applied", false).apply();
        } catch (SecurityException error) {
            android.util.Log.w("OVIX_DND", "Could not restore previous DND filter", error);
        }
    }

    private SharedPreferences localPrefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    // Keep saved items, history and local profile photos separate for each account.
    private String localAccountKey(String key) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String accountId = user == null ? "guest" : user.getUid();
        return key + "_" + accountId;
    }

    private String entryKey(Entry e) {
        return e.category + "|" + e.name + "|" + (e.targetUrl == null ? "" : e.targetUrl);
    }

    private JSONArray readArray(String key) {
        try { return new JSONArray(localPrefs().getString(localAccountKey(key), "[]")); }
        catch (Exception ignored) { return new JSONArray(); }
    }

    private boolean isSaved(Entry e) {
        JSONArray arr=readArray("saved");
        String k=entryKey(e);
        for(int i=0;i<arr.length();i++) if(k.equals(arr.optJSONObject(i)==null?"":arr.optJSONObject(i).optString("key"))) return true;
        return false;
    }

    private boolean toggleSaved(Entry e) {
        JSONArray old=readArray("saved"), next=new JSONArray();
        String k=entryKey(e);
        boolean found=false;
        for(int i=0;i<old.length();i++) {
            JSONObject item=old.optJSONObject(i);
            if(item==null) continue;
            if(k.equals(item.optString("key"))) found=true;
            else next.put(item);
        }
        if(!found) next.put(entryJson(e));
        localPrefs().edit().putString(localAccountKey("saved"),next.toString()).apply();
        return !found;
    }

    private JSONObject entryJson(Entry e) {
        JSONObject o=new JSONObject();
        try {
            o.put("key",entryKey(e)); o.put("name",e.name); o.put("desc",e.desc);
            o.put("category",e.category); o.put("filter",e.filter);
            o.put("url",e.targetUrl==null?"":e.targetUrl);
            o.put("image",e.imageUrl==null?"":e.imageUrl);
        } catch(Exception ignored) {}
        return o;
    }

    private void recordHistory(Entry e) {
        JSONArray old=readArray("history"), next=new JSONArray();
        String k=entryKey(e);
        next.put(entryJson(e));
        for(int i=0;i<old.length() && next.length()<50;i++) {
            JSONObject item=old.optJSONObject(i);
            if(item!=null && !k.equals(item.optString("key"))) next.put(item);
        }
        localPrefs().edit().putString(localAccountKey("history"),next.toString()).apply();
    }

    private void buildSavedItems(boolean history) {
        String key=history?"history":"saved";
        addSearch(history?"Search history...":"Search saved items...");
        section(history?"Recently Opened":"Saved Items",
            "Clear", () -> new android.app.AlertDialog.Builder(this)
                .setTitle("Clear list?")
                .setMessage("এই তালিকার সব তথ্য মুছে যাবে।")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Clear",(d,w)->{
                    localPrefs().edit().putString(localAccountKey(key),"[]").apply();
                    showPage(history?"Recent Activity":"Saved Items");
                }).show());
        JSONArray arr=readArray(key);
        if(arr.length()==0) {
            body.addView(text(history?"এখনো কোনো History নেই।":"এখনো কোনো Saved Item নেই।",13,MUTED,false));
            return;
        }
        for(int i=0;i<arr.length();i++) {
            JSONObject o=arr.optJSONObject(i);
            if(o==null) continue;
            addCard(new Entry(o.optString("name","Item"),o.optString("desc",""),
                "",o.optString("category","Content"),o.optString("filter","All"),"›",
                o.optString("url",""),o.optString("image","")), "OPEN");
        }
    }

    private void downloadFile(Entry e) {
        try {
            if(e.targetUrl==null || !e.targetUrl.startsWith("https://")) {
                showIOSMessage("নিরাপদ HTTPS download link নেই",Toast.LENGTH_LONG).show();
                return;
            }
            DownloadManager.Request request=new DownloadManager.Request(Uri.parse(e.targetUrl));
            request.setTitle(e.name);
            request.setDescription("Downloading from OVI X");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            String rawName = Uri.parse(e.targetUrl).getLastPathSegment();
            if (rawName == null || rawName.trim().isEmpty()) rawName = "ovix_download";
            rawName = Uri.decode(rawName);
            StringBuilder safeName = new StringBuilder();
            for (int i = 0; i < rawName.length(); i++) {
                char ch = rawName.charAt(i);
                safeName.append(Character.isLetterOrDigit(ch) || ch == '.' || ch == '_' || ch == '-'
                    ? ch : '_');
            }
            String fileName = safeName.toString();
            if (fileName.isEmpty() || fileName.equals(".") || fileName.equals(".."))
                fileName = "ovix_download";
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            DownloadManager manager=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
            if(manager==null) throw new IllegalStateException("Download service unavailable");
            manager.enqueue(request);
            showIOSMessage("Download শুরু হয়েছে। Notification দেখো।",Toast.LENGTH_LONG).show();
        } catch(Exception ex) {
            showIOSMessage("Download শুরু হয়নি: "+ex.getMessage(),Toast.LENGTH_LONG).show();
        }
    }

    private void chooseProfilePhoto() {
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent,RC_PICK_AVATAR);
    }

    private void loadCardImage(ImageView target, String imageUrl) {
        if (target == null || imageUrl == null || !imageUrl.startsWith("https://")) return;
        new Thread(() -> {
            try {
                HttpURLConnection connection=(HttpURLConnection)new URL(imageUrl).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.connect();
                Bitmap bitmap=BitmapFactory.decodeStream(connection.getInputStream());
                connection.disconnect();
                if(bitmap!=null) runOnUiThread(() -> {
                    if(target.getParent()!=null) target.setImageBitmap(bitmap);
                });
            } catch(Exception ignored) { }
        }).start();
    }

    private void loadProfileImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) return;
        new Thread(() -> {
            try {
                HttpURLConnection connection =
                    (HttpURLConnection) new URL(imageUrl).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.connect();
                InputStream stream = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(stream);
                stream.close();
                connection.disconnect();
                if (bitmap != null) runOnUiThread(() -> {
                    if (profileAvatarView != null)
                        profileAvatarView.setImageBitmap(bitmap);
                });
            } catch (Exception ignored) { }
        }).start();
    }

    private void buildAdmin() {
        if (!isOwnerAccount()) {
            LinearLayout locked = column();
            locked.setGravity(Gravity.CENTER);
            pad(locked, 22, 30, 22, 30);
            locked.setBackground(gradient(26, Color.rgb(32, 25, 43), Color.rgb(13, 17, 29)));
            TextView mark = text("◈", 42, Color.rgb(245, 190, 218), true);
            mark.setGravity(Gravity.CENTER);
            locked.addView(mark, lp(-1, 62));
            TextView title = text("OWNER ACCESS REQUIRED", 17, Color.WHITE, true);
            title.setGravity(Gravity.CENTER);
            locked.addView(title, lp(-1, 38));
            TextView note = text("প্রথমে Owner account দিয়ে Login করে আবার ADMIN চাপো।", 12, Color.rgb(205, 199, 215), false);
            note.setGravity(Gravity.CENTER);
            locked.addView(note, lp(-1, -2));
            TextView login = text("OPEN LOGIN  ›", 12, Color.WHITE, true);
            login.setGravity(Gravity.CENTER);
            login.setBackground(gradient(16, Color.rgb(197, 104, 151), Color.rgb(118, 65, 121)));
            LinearLayout.LayoutParams lpLogin = lp(-1, 48);
            lpLogin.topMargin = dp(18);
            locked.addView(login, lpLogin);
            login.setOnClickListener(v -> showPage("Login"));
            body.addView(locked, lp(-1, -2));
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            banner("OWNER LOGIN REQUIRED", "Admin Panel ব্যবহার করতে Google বা Email account দিয়ে Login করো", "LOGIN",
                    () -> showPage("Login"));
            return;
        }

        LinearLayout hero = column();
        pad(hero, 19, 19, 19, 19);
        hero.setBackground(gradient(26, Color.rgb(49, 30, 55), Color.rgb(18, 24, 42), Color.rgb(11, 17, 29)));
        hero.setElevation(dp(8));
        LinearLayout top = row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("◈", 30, Color.rgb(255, 203, 226), true);
        top.addView(icon, lp(46, 46));
        LinearLayout heading = column();
        heading.addView(text("NIGHTSHADE CONTROL", 19, Color.WHITE, true));
        heading.addView(text("OWNER MANAGEMENT CENTER", 9, Color.rgb(201, 190, 211), true));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(0, -2, 1);
        hp.leftMargin = dp(9);
        top.addView(heading, hp);
        TextView online = text("● ACTIVE", 10, Color.rgb(150, 235, 196), true);
        top.addView(online);
        hero.addView(top);
        View line = new View(this);
        line.setBackgroundColor(Color.argb(55, 255, 255, 255));
        LinearLayout.LayoutParams lineP = lp(-1, 1);
        lineP.topMargin = dp(16);
        lineP.bottomMargin = dp(13);
        hero.addView(line, lineP);
        hero.addView(text("সবকিছু এক জায়গা থেকে নিয়ন্ত্রণ করো", 14, Color.WHITE, true));
        TextView sub = text("Content • Files • Members • Notices • App Updates", 10, Color.rgb(198, 192, 208), false);
        LinearLayout.LayoutParams subP = lp(-1, -2);
        subP.topMargin = dp(5);
        hero.addView(sub, subP);
        LinearLayout.LayoutParams heroP = lp(-1, -2);
        heroP.bottomMargin = dp(16);
        body.addView(hero, heroP);

        TextView sectionTitle = text("MANAGEMENT TOOLS", 11, MUTED, true);
        LinearLayout.LayoutParams stp = lp(-1, 28);
        stp.leftMargin = dp(3);
        body.addView(sectionTitle, stp);

        String[][] actions = {
            {"apps", "Add Content", "নতুন অ্যাপ, গেম ও কনটেন্ট"},
            {"books", "Manage Content", "কনটেন্ট সম্পাদনা ও মুছুন"},
            {"explore", "Review Marketplace", "সদস্যদের জমা দেওয়া লিংক"},
            {"download", "Add File", "নতুন ফাইলের লিংক যোগ"},
            {"files", "Manage Files", "ফাইল তালিকা নিয়ন্ত্রণ"},
            {"profile", "View Users", "সদস্যদের তথ্য দেখুন"},
            {"channel", "Send Notice", "সবার জন্য ঘোষণা"},
            {"info", "Publish App Update", "নতুন ভার্সন প্রকাশ"},
            {"history", "Manage Notices", "পুরোনো নোটিশ নিয়ন্ত্রণ"},
            {"tools", "Statistics", "অ্যাপের সারসংক্ষেপ"}
        };
        for (int i=0; i<actions.length; i+=2) {
            LinearLayout r = row();
            for (int j=i; j<Math.min(i+2, actions.length); j++) {
                final String action = actions[j][1];
                LinearLayout tile = column();
                pad(tile, 13, 13, 11, 13);
                tile.setBackground(gradient(20, Color.rgb(34, 36, 51), Color.rgb(20, 25, 39)));
                tile.setElevation(dp(3));
                LinearLayout iconTile = column();
                iconTile.setGravity(Gravity.CENTER);
                iconTile.setBackground(gradient(14, Color.rgb(207, 132, 171), Color.rgb(123, 83, 153)));
                iconTile.addView(new AppIconView(actions[j][0], Color.WHITE), lp(26, 26));
                tile.addView(iconTile, lp(43, 43));
                TextView label = text(action, 12, Color.WHITE, true);
                LinearLayout.LayoutParams labelP = lp(-1, -2);
                labelP.topMargin = dp(10);
                tile.addView(label, labelP);
                TextView description = text(actions[j][2], 9, Color.rgb(190, 190, 205), false);
                LinearLayout.LayoutParams descP = lp(-1, -2);
                descP.topMargin = dp(4);
                tile.addView(description, descP);
                LinearLayout.LayoutParams tileP = new LinearLayout.LayoutParams(0, dp(126), 1);
                tileP.setMargins(dp(4), dp(4), dp(4), dp(4));
                r.addView(tile, tileP);
                tile.setOnClickListener(v -> {
                    animatePress(tile);
                    openAdminAction(action);
                });
            }
            body.addView(r);
        }
        TextView footer = text("OVI X • SECURE OWNER CONSOLE", 9, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerP = lp(-1, 38);
        footerP.topMargin = dp(8);
        body.addView(footer, footerP);
    }

    private EditText adminField(String hint, boolean multiline) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setTextColor(Color.rgb(28, 30, 38));
        field.setHintTextColor(Color.rgb(135, 140, 151));
        field.setTextSize(14);
        field.setPadding(dp(15), dp(12), dp(15), dp(12));
        field.setBackgroundResource(com.ovix.app.R.drawable.ovix_input_background);
        field.setSelectAllOnFocus(false);
        LinearLayout.LayoutParams fieldParams = lp(-1, multiline ? -2 : 52);
        fieldParams.bottomMargin = dp(10);
        field.setLayoutParams(fieldParams);
        if (multiline) {
            field.setMinLines(3);
            field.setMaxLines(5);
            field.setGravity(Gravity.TOP | Gravity.START);
        } else {
            field.setSingleLine(true);
        }
        return field;
    }

    private void openAdminAction(String action) {
        if (action.equals("Review Marketplace")) {
            reviewMarketplaceSubmissions();
        } else if (action.equals("Manage Content")) {
            manageCollection("content", "Manage Content");
        } else if (action.equals("Manage Files")) {
            manageCollection("files", "Manage Files");
        } else if (action.equals("Manage Notices")) {
            manageCollection("notices", "Manage Notices");
        } else if (action.equals("Add Content")) {
            EditText title = adminField("Content title", false);
            EditText description = adminField("Short description", true);
            EditText category = adminField("Category (Games / Apps / Education)", false);
            EditText url = adminField("Optional HTTPS link", false);
            EditText imageUrl = adminField("Optional cover image HTTPS link", false);
            LinearLayout form = column();
            form.addView(title); form.addView(description);
            form.addView(category); form.addView(url); form.addView(imageUrl);
            new android.app.AlertDialog.Builder(this).setTitle("Add OVI X Content")
                .setView(form).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String t=title.getText().toString().trim();
                    String link=url.getText().toString().trim();
                    String image=imageUrl.getText().toString().trim();
                    String selectedCategory=category.getText().toString().trim();
                    boolean validCategory = selectedCategory.equalsIgnoreCase("Games")
                        || selectedCategory.equalsIgnoreCase("Apps")
                        || selectedCategory.equalsIgnoreCase("Education");
                    if (t.isEmpty() || !validCategory
                        || (!link.isEmpty() && !link.startsWith("https://"))
                        || (!image.isEmpty() && !image.startsWith("https://"))) {
                        showIOSMessage( "Title, সঠিক Category (Games / Apps / Education) এবং HTTPS link ঠিক করো.",
                            Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (selectedCategory.equalsIgnoreCase("Games")) selectedCategory = "Games";
                    else if (selectedCategory.equalsIgnoreCase("Apps")) selectedCategory = "Apps";
                    else selectedCategory = "Education";
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t);
                    data.put("description",description.getText().toString().trim());
                    data.put("category",selectedCategory);
                    data.put("url",link);
                    data.put("imageUrl",image);
                    data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("content").add(data)
                        .addOnSuccessListener(ref -> showIOSMessage("Content যোগ হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> adminError(e));
                }).show();
        } else if (action.equals("Add File")) {
            EditText title=adminField("File title",false);
            EditText type=adminField("Type (PDF / ZIP / APK / Image / Video)",false);
            EditText description=adminField("Description",true);
            EditText link=adminField("Public HTTPS download link",false);
            LinearLayout form=column();
            form.addView(title); form.addView(type); form.addView(description); form.addView(link);
            new android.app.AlertDialog.Builder(this).setTitle("Add File Link")
                .setMessage("ফাইলটি GitHub Releases বা অন্য public HTTPS link-এ থাকতে হবে। এখানে ফাইল upload হয় না।")
                .setView(form).setNegativeButton("Cancel",null)
                .setPositiveButton("Save",(d,w)->{
                    String t=title.getText().toString().trim(), u=link.getText().toString().trim();
                    if(t.isEmpty() || !u.startsWith("https://")) {
                        showIOSMessage("Title এবং HTTPS link প্রয়োজন",Toast.LENGTH_LONG).show(); return;
                    }
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t); data.put("type",type.getText().toString().trim());
                    data.put("description",description.getText().toString().trim());
                    data.put("downloadUrl",u); data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("files").add(data)
                        .addOnSuccessListener(ref->showIOSMessage("File link যোগ হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e->adminError(e));
                }).show();
        } else if (action.equals("Publish App Update")) {
            EditText versionCode = adminField("New versionCode (number greater than installed)", false);
            EditText versionName = adminField("Version name (example: 1.3)", false);
            EditText notes = adminField("Release notes", true);
            LinearLayout form = column();
            form.addView(versionCode);
            form.addView(versionName);
            form.addView(notes);
            new android.app.AlertDialog.Builder(this)
                .setTitle("Publish App Update")
                .setMessage("Publish চাপলে সব ব্যবহারকারীর কাছে আপডেট নোটিশ যাবে।")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Publish", (d, w) -> {
                    String codeText = versionCode.getText().toString().trim();
                    String nameText = versionName.getText().toString().trim();
                    String releaseNotes = notes.getText().toString().trim();
                    int code;
                    try {
                        code = Integer.parseInt(codeText);
                    } catch (NumberFormatException ex) {
                        showIOSMessage( "সঠিক versionCode দাও", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (code <= BuildConfig.VERSION_CODE || nameText.isEmpty()) {
                        showIOSMessage( "নতুন versionCode বর্তমান অ্যাপের চেয়ে বড় হতে হবে", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Map<String,Object> data = new HashMap<>();
                    data.put("latestVersionCode", code);
                    data.put("versionName", nameText);
                    data.put("releaseNotes", releaseNotes);
                    data.put("telegramUrl", "https://t.imem.me/panelapkmods");
                    data.put("published", true);
                    data.put("publishedAt", System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("app_config")
                        .document("version").set(data)
                        .addOnSuccessListener(unused ->
                            showIOSMessage( "নতুন আপডেট নোটিশ প্রকাশ হয়েছে", Toast.LENGTH_LONG).show())
                        .addOnFailureListener(this::adminError);
                }).show();
        } else if (action.equals("Send Notice")) {
            EditText title=adminField("Notice title",false);
            EditText message=adminField("Notice message",true);
            LinearLayout form=column(); form.addView(title); form.addView(message);
            new android.app.AlertDialog.Builder(this).setTitle("Publish Notice").setView(form)
                .setNegativeButton("Cancel",null).setPositiveButton("Publish",(d,w)->{
                    String t=title.getText().toString().trim(), m=message.getText().toString().trim();
                    if(t.isEmpty() || m.isEmpty()) { showIOSMessage("Title ও message দাও",Toast.LENGTH_SHORT).show(); return; }
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t); data.put("message",m); data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("notices").add(data)
                        .addOnSuccessListener(ref->showIOSMessage("Notice publish হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e->adminError(e));
                }).show();
        } else if (action.equals("View Users")) {
            showAdminUsers();
        } else if (action.equals("Statistics")) {
            TextView result=text("Statistics লোড হচ্ছে...",13,WHITE,false);
            new android.app.AlertDialog.Builder(this).setTitle("OVI X Statistics")
                .setView(result).setPositiveButton("Close",null).show();
            FirebaseFirestore db=FirebaseFirestore.getInstance();
            final int[] counts=new int[4];
            final String[] names={"Users","Content","Files","Notices"};
            final String[] cols={"users","content","files","notices"};
            final int[] done={0};
            for(int i=0;i<cols.length;i++) {
                final int index=i;
                db.collection(cols[i]).get().addOnSuccessListener(q->{
                    counts[index]=q.size(); done[0]++;
                    if(done[0]==4) result.setText(names[0]+": "+counts[0]+"\n"+names[1]+": "+counts[1]+"\n"+names[2]+": "+counts[2]+"\n"+names[3]+": "+counts[3]);
                }).addOnFailureListener(e->adminError(e));
            }
        }
    }

    private void showAdminUsers() {
        FirebaseFirestore.getInstance().collection("users").limit(100).get()
            .addOnSuccessListener(snapshot -> {
                if (!currentPage.equals("Admin Panel")) return;
                java.util.ArrayList<com.google.firebase.firestore.DocumentSnapshot> users =
                    new java.util.ArrayList<>(snapshot.getDocuments());
                LinearLayout panel = column();
                EditText search = adminField("নাম, ইমেইল বা User ID দিয়ে খুঁজুন", false);
                panel.addView(search, lp(-1, 52));
                TextView count = text("সর্বোচ্চ ১০০ জনের তালিকা • " + users.size() + " জন লোড হয়েছে", 11, MUTED, true);
                panel.addView(count);
                TextView results = text("", 12, WHITE, false);
                results.setTextIsSelectable(true);
                ScrollView scroll = new ScrollView(this);
                scroll.addView(results);
                panel.addView(scroll, new LinearLayout.LayoutParams(-1, dp(360)));
                Runnable filter = () -> {
                    String query = search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
                    StringBuilder out = new StringBuilder();
                    int shown = 0;
                    for (com.google.firebase.firestore.DocumentSnapshot doc : users) {
                        String name = doc.getString("displayName");
                        String email = doc.getString("email");
                        String uid = doc.getId();
                        String safeName = name == null || name.trim().isEmpty() ? "OVI X User" : name.trim();
                        String safeEmail = email == null ? "" : email;
                        String haystack = (safeName + " " + safeEmail + " " + uid)
                            .toLowerCase(java.util.Locale.ROOT);
                        if (!query.isEmpty() && !haystack.contains(query)) continue;
                        shown++;
                        out.append(safeName).append("\\n");
                        if (!safeEmail.isEmpty()) out.append(safeEmail).append("\\n");
                        out.append("UID: ").append(uid).append("\\n\\n");
                    }
                    if (shown == 0) out.append(query.isEmpty()
                        ? "এখনো কোনো user profile নেই।" : "কোনো সদস্য পাওয়া যায়নি।");
                    results.setText(out.toString());
                    count.setText("মিলে গেছে: " + shown + " / লোড হয়েছে: " + users.size() + " (সর্বোচ্চ ১০০)");
                };
                filter.run();
                search.addTextChangedListener(new android.text.TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) { }
                    @Override public void onTextChanged(CharSequence value, int start, int before, int count) { filter.run(); }
                    @Override public void afterTextChanged(android.text.Editable value) { }
                });
                new android.app.AlertDialog.Builder(this).setTitle("Member Directory")
                    .setView(panel).setPositiveButton("Close", null).show();
            }).addOnFailureListener(e -> adminError(e));
    }

    private void manageCollection(String collection, String heading) {
        FirebaseFirestore.getInstance().collection(collection)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100).get()
            .addOnSuccessListener(snapshot -> {
                if(snapshot.isEmpty()) {
                    new android.app.AlertDialog.Builder(this).setTitle(heading)
                        .setMessage("এখনো কোনো তথ্য যোগ করা হয়নি।")
                        .setPositiveButton("OK",null).show();
                    return;
                }
                java.util.ArrayList<com.google.firebase.firestore.DocumentSnapshot> docs =
                    new java.util.ArrayList<>(snapshot.getDocuments());
                String[] labels=new String[docs.size()];
                for(int i=0;i<docs.size();i++) {
                    String name=docs.get(i).getString("title");
                    labels[i]=(name==null || name.isEmpty()?"Untitled":name);
                }
                new android.app.AlertDialog.Builder(this).setTitle(heading)
                    .setItems(labels,(dialog,which)->editManagedDocument(collection,docs.get(which)))
                    .setNegativeButton("Close",null).show();
            }).addOnFailureListener(this::adminError);
    }

    private void editManagedDocument(String collection,
            com.google.firebase.firestore.DocumentSnapshot doc) {
        EditText title=adminField("Title",false);
        EditText description=adminField("Description / Message",true);
        EditText type=adminField(collection.equals("content")?"Category":"Type",false);
        EditText url=adminField(collection.equals("files")?"HTTPS download URL":"Optional HTTPS URL",false);
        EditText image=adminField("Optional cover image HTTPS URL",false);
        title.setText(doc.getString("title"));
        description.setText(collection.equals("notices")?doc.getString("message"):doc.getString("description"));
        type.setText(collection.equals("content")?doc.getString("category"):doc.getString("type"));
        url.setText(collection.equals("files")?doc.getString("downloadUrl"):doc.getString("url"));
        image.setText(doc.getString("imageUrl"));
        LinearLayout form=column();
        form.addView(title); form.addView(description);
        if(!collection.equals("notices")) { form.addView(type); form.addView(url); }
        if(collection.equals("content")) form.addView(image);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this)
            .setTitle("Edit "+(doc.getString("title")==null?"Item":doc.getString("title")))
            .setView(form)
            .setNegativeButton("Close",null)
            .setNeutralButton("Delete",(d,w)->new android.app.AlertDialog.Builder(this)
                .setTitle("Delete permanently?")
                .setMessage("এই তথ্যটি মুছে ফেললে আর ফিরিয়ে আনা যাবে না।")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Delete",(dd,ww)->doc.getReference().delete()
                    .addOnSuccessListener(x->showIOSMessage("মুছে ফেলা হয়েছে",Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(this::adminError)).show())
            .setPositiveButton("Save",(d,w)->{
                String t=title.getText().toString().trim();
                String u=url.getText().toString().trim();
                String im=image.getText().toString().trim();
                String selectedType=type.getText().toString().trim();
                boolean validContentCategory=selectedType.equalsIgnoreCase("Games")
                    || selectedType.equalsIgnoreCase("Apps")
                    || selectedType.equalsIgnoreCase("Education");
                if(t.isEmpty() || (collection.equals("files") && !u.startsWith("https://")) ||
                    (!u.isEmpty() && !u.startsWith("https://")) ||
                    (!im.isEmpty() && !im.startsWith("https://")) ||
                    (collection.equals("content") && !validContentCategory)) {
                    showIOSMessage(collection.equals("content")
                        ? "Title, সঠিক Category (Games / Apps / Education) এবং HTTPS link ঠিক করো"
                        : "Title এবং সঠিক HTTPS link দাও",Toast.LENGTH_LONG).show();
                    return;
                }
                if(collection.equals("content")) {
                    if(selectedType.equalsIgnoreCase("Games")) selectedType="Games";
                    else if(selectedType.equalsIgnoreCase("Apps")) selectedType="Apps";
                    else selectedType="Education";
                }
                Map<String,Object> update=new HashMap<>();
                update.put("title",t);
                if(collection.equals("notices")) update.put("message",description.getText().toString().trim());
                else update.put("description",description.getText().toString().trim());
                if(collection.equals("content")) {
                    update.put("category",selectedType);
                    update.put("url",u); update.put("imageUrl",im);
                } else if(collection.equals("files")) {
                    update.put("type",type.getText().toString().trim());
                    update.put("downloadUrl",u);
                }
                update.put("updatedAt",System.currentTimeMillis());
                doc.getReference().update(update)
                    .addOnSuccessListener(x->showIOSMessage("পরিবর্তন সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(this::adminError);
            }).create();
        dialog.show();
    }

    private void adminError(Exception error) {
        showIOSMessage("কাজটি হয়নি: "+(error.getMessage()==null?"Permission বা network সমস্যা":error.getMessage()),
            Toast.LENGTH_LONG).show();
    }

    private boolean loginCreateMode = false;

    private EditText authInput(String hint, int inputType) {
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(14);
        field.setTextColor(WHITE);
        field.setHintTextColor(MUTED);
        field.setHint(hint);
        field.setInputType(inputType);
        pad(field, 14, 1, 14, 1);
        field.setBackground(shape(PANEL2, PURPLE2, 14));
        return field;
    }

    private void showLaunchSplash() {
        FrameLayout splash = new FrameLayout(this);
        splash.setBackground(gradient(0, Color.rgb(8, 5, 18), Color.rgb(34, 13, 61)));
        LinearLayout content = column();
        content.setGravity(Gravity.CENTER);
        pad(content, 28, 24, 28, 24);
        android.widget.ImageView artwork = new android.widget.ImageView(this);
        int imageId = getResources().getIdentifier("ovi_sir_icon", "drawable", getPackageName());
        if (imageId != 0) {
            artwork.setImageResource(imageId);
            artwork.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            artwork.setBackground(shape(PANEL, PURPLE, 100));
            artwork.setClipToOutline(true);
            artwork.setElevation(dp(18));
            content.addView(artwork, lp(164, 164));
        }
        TextView brand = text("𝐎𝐕𝐈     𝐒𝐈𝐑", 30, WHITE, true);
        brand.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bp = lp(-1, -2); bp.topMargin = dp(22); content.addView(brand, bp);
        TextView tagline = text("Your Phone, Your Control", 13, Color.rgb(205, 174, 255), true);
        tagline.setGravity(Gravity.CENTER);
        content.addView(tagline, lp(-1, 34));
        TextView loading = text("WELCOME", 10, MUTED, true);
        loading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = lp(-1, 42); sp.topMargin = dp(26); content.addView(loading, sp);
        splash.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(splash);
        content.setAlpha(0f); content.setScaleX(.94f); content.setScaleY(.94f);
        content.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(620L)
            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        if (imageId != 0) {
            artwork.animate().scaleX(1.045f).scaleY(1.045f).setDuration(900L)
                .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
                .withEndAction(() -> artwork.animate().scaleX(1f).scaleY(1f).setDuration(900L).start()).start();
        }
        boolean signedIn = FirebaseAuth.getInstance().getCurrentUser() != null
            && !FirebaseAuth.getInstance().getCurrentUser().isAnonymous();
        getWindow().getDecorView().postDelayed(
            () -> showPage(signedIn ? "Home" : "Login", false), 1450L);
    }

    private void showLoginSuccessThenHome() {
        LinearLayout success = column();
        success.setGravity(Gravity.CENTER);
        pad(success, 28, 28, 28, 28);
        success.setBackground(gradient(24, Color.rgb(23, 12, 43), Color.rgb(8, 7, 17)));
        TextView check = text("✓", 54, Color.rgb(210, 170, 255), true);
        check.setGravity(Gravity.CENTER);
        success.addView(check, lp(-1, 86));
        TextView title = text("Welcome to OVI SIR!", 23, WHITE, true);
        title.setGravity(Gravity.CENTER);
        success.addView(title, lp(-1, 48));
        TextView subtitle = text("Login Successful", 13, Color.rgb(205, 174, 255), true);
        subtitle.setGravity(Gravity.CENTER);
        success.addView(subtitle, lp(-1, 34));
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setView(success).create();
        dialog.setCancelable(false);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(Math.min(getResources().getDisplayMetrics().widthPixels - dp(48), dp(340)), -2);
        }
        success.setScaleX(.82f); success.setScaleY(.82f); success.setAlpha(0f);
        success.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(360L)
            .setInterpolator(new android.view.animation.OvershootInterpolator(1.15f)).start();
        getWindow().getDecorView().postDelayed(() -> {
            if (dialog.isShowing()) dialog.dismiss();
            showPage("Home", false);
        }, 1050L);
    }

    private boolean loginCreateMode = false;

    private EditText authInput(String hint, int inputType) {
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(14);
        field.setTextColor(WHITE);
        field.setHintTextColor(MUTED);
        field.setHint(hint);
        field.setInputType(inputType);
        pad(field, 14, 1, 14, 1);
        field.setBackground(shape(PANEL2, PURPLE2, 14));
        return field;
    }

    private void buildLogin() {
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        space(12);
        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER);
        pad(hero, 20, 20, 20, 20);
        hero.setBackground(gradient(26, Color.rgb(35, 17, 60), Color.rgb(11, 8, 20)));
        android.widget.ImageView artwork = new android.widget.ImageView(this);
        int imageId = getResources().getIdentifier("ovi_sir_icon", "drawable", getPackageName());
        if (imageId != 0) {
            artwork.setImageResource(imageId);
            artwork.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            artwork.setBackground(shape(PANEL, PURPLE, 90));
            artwork.setClipToOutline(true);
            artwork.setElevation(dp(12));
            hero.addView(artwork, lp(116, 116));
        }
        TextView brand = text("𝐎𝐕𝐈     𝐒𝐈𝐑", 27, WHITE, true);
        brand.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bp = lp(-1, 44); bp.topMargin = dp(13); hero.addView(brand, bp);
        TextView welcome = text(loginCreateMode ? "Create your account" : "Welcome Back", 20, WHITE, true);
        welcome.setGravity(Gravity.CENTER);
        hero.addView(welcome, lp(-1, 34));
        TextView sub = text(loginCreateMode ? "একটি অ্যাকাউন্ট তৈরি করে এগিয়ে যাও" : "তোমার Google Account দিয়ে নিরাপদে প্রবেশ করো", 12, MUTED, false);
        sub.setGravity(Gravity.CENTER);
        hero.addView(sub, lp(-1, 30));
        body.addView(hero, lp(-1, -2));
        hero.setAlpha(0f); hero.setTranslationY(dp(12));
        hero.animate().alpha(1f).translationY(0f).setDuration(420L)
            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        space(14);

        LinearLayout panel = column();
        pad(panel, 16, 16, 16, 16);
        panel.setBackground(shape(PANEL, PURPLE2, 22));
        panel.setElevation(dp(5));

        TextView googleButton = text("G     CONTINUE WITH GOOGLE", 13, Color.WHITE, true);
        googleButton.setGravity(Gravity.CENTER);
        googleButton.setBackground(gradient(16, Color.rgb(112, 45, 205), Color.rgb(77, 29, 151)));
        panel.addView(googleButton, lp(-1, 52));
        googleButton.setOnClickListener(v -> {
            animatePress(googleButton);
            googleButton.setEnabled(false);
            startGoogleLogin();
            googleButton.postDelayed(() -> googleButton.setEnabled(true), 900L);
        });

        TextView divider = text("OR CONTINUE WITH EMAIL", 10, MUTED, true);
        divider.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dpv = lp(-1, 42); dpv.topMargin = dp(4); panel.addView(divider, dpv);

        EditText nameInput = null;
        if (loginCreateMode) {
            panel.addView(text("তোমার নাম", 11, MUTED, true));
            nameInput = authInput("যেমন: OVI SIR", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            LinearLayout.LayoutParams np = lp(-1, 49); np.topMargin = dp(6); np.bottomMargin = dp(12); panel.addView(nameInput, np);
        }
        panel.addView(text("ইমেইল / Gmail", 11, MUTED, true));
        EditText emailInput = authInput("name@gmail.com", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout.LayoutParams ep = lp(-1, 49); ep.topMargin = dp(6); ep.bottomMargin = dp(12); panel.addView(emailInput, ep);
        panel.addView(text("পাসওয়ার্ড", 11, MUTED, true));
        EditText passwordInput = authInput(loginCreateMode ? "কমপক্ষে ৬ অক্ষর" : "তোমার পাসওয়ার্ড",
            android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams pp = lp(-1, 49); pp.topMargin = dp(6); pp.bottomMargin = dp(12); panel.addView(passwordInput, pp);

        TextView primary = text(loginCreateMode ? "CREATE ACCOUNT  ›" : "LOGIN WITH EMAIL  ›", 12, WHITE, true);
        primary.setGravity(Gravity.CENTER);
        primary.setBackground(shape(PANEL2, PURPLE, 15));
        panel.addView(primary, lp(-1, 47));
        final EditText createNameInput = nameInput;
        primary.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showIOSMessage("সঠিক ইমেইল ঠিকানা দাও", Toast.LENGTH_LONG).show(); return;
            }
            if (password.isEmpty() || (loginCreateMode && password.length() < 6)) {
                showIOSMessage(loginCreateMode ? "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে" : "পাসওয়ার্ড লিখো", Toast.LENGTH_LONG).show(); return;
            }
            primary.setEnabled(false);
            if (loginCreateMode) {
                String name = createNameInput == null ? "" : createNameInput.getText().toString().trim();
                if (name.isEmpty() || name.length() > 30) {
                    primary.setEnabled(true); showIOSMessage("নাম ১ থেকে ৩০ অক্ষরের মধ্যে দাও", Toast.LENGTH_LONG).show(); return;
                }
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
                    primary.setEnabled(true);
                    if (!task.isSuccessful()) {
                        String error = task.getException() == null ? "" : task.getException().getMessage();
                        showIOSMessage("অ্যাকাউন্ট তৈরি হয়নি: " + authErrorMessage(error), Toast.LENGTH_LONG).show(); return;
                    }
                    FirebaseUser created = FirebaseAuth.getInstance().getCurrentUser();
                    if (created != null) {
                        com.google.firebase.auth.UserProfileChangeRequest request =
                            new com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(name).build();
                        created.updateProfile(request);
                        Map<String, Object> data = new HashMap<>();
                        data.put("displayName", name); data.put("email", email); data.put("createdAt", System.currentTimeMillis());
                        FirebaseFirestore.getInstance().collection("users").document(created.getUid())
                            .set(data, com.google.firebase.firestore.SetOptions.merge());
                        localPrefs().edit().putString(localAccountKey("profile_display_name"), name).apply();
                    }
                    loginCreateMode = false;
                    showLoginSuccessThenHome();
                });
            } else {
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
                    primary.setEnabled(true);
                    if (task.isSuccessful()) showLoginSuccessThenHome();
                    else {
                        String error = task.getException() == null ? "" : task.getException().getMessage();
                        showIOSMessage("Login হয়নি: " + authErrorMessage(error), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        if (!loginCreateMode) {
            TextView forgot = text("পাসওয়ার্ড ভুলে গেছো? Reset email পাঠাও", 11, MUTED, true);
            forgot.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams fp = lp(-1, 38); fp.topMargin = dp(3); panel.addView(forgot, fp);
            forgot.setOnClickListener(v -> {
                String email = emailInput.getText().toString().trim();
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    showIOSMessage("আগে ইমেইল ঠিকানা লিখো", Toast.LENGTH_LONG).show(); return;
                }
                FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> showIOSMessage("পাসওয়ার্ড রিসেটের ইমেইল পাঠানো হয়েছে", Toast.LENGTH_LONG).show())
                    .addOnFailureListener(error -> showIOSMessage("রিসেট ইমেইল পাঠানো যায়নি: " + authErrorMessage(error.getMessage()), Toast.LENGTH_LONG).show());
            });
        }
        TextView switchMode = text(loginCreateMode ? "আগে থেকেই অ্যাকাউন্ট আছে? Login করো" : "নতুন? Email Account তৈরি করো", 12, PURPLE, true);
        switchMode.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sm = lp(-1, 42); panel.addView(switchMode, sm);
        switchMode.setOnClickListener(v -> { loginCreateMode = !loginCreateMode; showPage("Login", false); });
        body.addView(panel, lp(-1, -2));
        space(12);
        TextView privacy = text("তোমার Google Login Firebase Authentication দিয়ে যাচাই হয়। পাসওয়ার্ড OVI SIR-এ সংরক্ষণ করা হয় না।", 10, MUTED, false);
        privacy.setGravity(Gravity.CENTER); body.addView(privacy);
        space(10);
        TextView foot = text("SECURE SIGN-IN  •  VERSION " + BuildConfig.VERSION_NAME, 9, MUTED, true);
        foot.setGravity(Gravity.CENTER); body.addView(foot);
    }

    private String authErrorMessage(String raw) {
        String error = raw == null ? "" : raw.toLowerCase(Locale.ROOT);
        if (error.contains("email-already-in-use")) return "এই ইমেইলে অ্যাকাউন্ট আছে। Login করো।";
        if (error.contains("invalid-credential") || error.contains("wrong-password") || error.contains("user-not-found")) return "ইমেইল অথবা পাসওয়ার্ড সঠিক নয়।";
        if (error.contains("weak-password")) return "আরও শক্তিশালী পাসওয়ার্ড দাও।";
        if (error.contains("network")) return "ইন্টারনেট সংযোগ পরীক্ষা করো।";
        if (error.contains("operation-not-allowed")) return "Firebase Console-এ Email/Password Login চালু করতে হবে।";
        return "আবার চেষ্টা করো।";
    }

    private void startGoogleLogin() {
        try {
            int id = getResources().getIdentifier(
                "default_web_client_id", "string", getPackageName());
            if (id == 0) {
                showIOSMessage( "Firebase Web OAuth Client ID পাওয়া যায়নি",
                    Toast.LENGTH_LONG).show();
                return;
            }
            GoogleSignInOptions options = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(getString(id))
                .build();
            googleSignInClient = GoogleSignIn.getClient(this, options);
            startActivityForResult(googleSignInClient.getSignInIntent(),
                RC_GOOGLE_SIGN_IN);
        } catch (Exception e) {
            showIOSMessage( "Google Login চালু হয়নি: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==RC_PICK_AVATAR) {
            if(resultCode==RESULT_OK && data!=null && data.getData()!=null) {
                Uri uri=data.getData();
                try {
                    getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    localPrefs().edit().putString(localAccountKey("profile_photo_uri"),uri.toString()).apply();
                    if(profileAvatarView!=null) profileAvatarView.setImageURI(uri);
                    showIOSMessage("Profile photo সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show();
                } catch(Exception e) {
                    showIOSMessage("ছবি সংরক্ষণ করা যায়নি",Toast.LENGTH_LONG).show();
                }
            }
            return;
        }
        if (requestCode != RC_GOOGLE_SIGN_IN) return;
        try {
            GoogleSignInAccount account =
                GoogleSignIn.getSignedInAccountFromIntent(data)
                    .getResult(ApiException.class);
            if (account == null || account.getIdToken() == null) {
                showIOSMessage( "Google ID Token পাওয়া যায়নি",
                    Toast.LENGTH_LONG).show();
                return;
            }
            AuthCredential credential = GoogleAuthProvider.getCredential(
                account.getIdToken(), null);
            FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        showLoginSuccessThenHome();
                    } else {
                        String error = task.getException() == null
                            ? "Unknown error" : task.getException().getMessage();
                        showIOSMessage( "Google Login হয়নি: " + error,
                            Toast.LENGTH_LONG).show();
                    }
                });
        } catch (ApiException e) {
            String detail;
            switch(e.getStatusCode()) {
                case 10: detail="Error 10: APK signing SHA-1 এবং Firebase Android OAuth certificate মিলছে না।"; break;
                case 12500: detail="Google Sign-In configuration বা Google Play services সমস্যা।"; break;
                case 7: detail="ইন্টারনেট সংযোগ পাওয়া যায়নি।"; break;
                case 12501: detail="Google Login বাতিল করা হয়েছে।"; break;
                default: detail="Google Sign-In সমস্যা (code "+e.getStatusCode()+")";
            }
            showIOSMessage( detail, Toast.LENGTH_LONG).show();
        }
    }

    private void socialRow() {
        LinearLayout r = row();
        String[] names = {"WhatsApp", "Telegram", "Channel", "TikTok"};
        String[] urls = {
            "https://wa.me/8801400499859",
            "https://t.me/ovi_vai99",
            "https://t.imem.me/panelapkmods",
            "https://www.tiktok.com/@your_ovi10?_r=1&_t=ZS-9C6hPrRNjwz"
        };
        // Use recognizable brand artwork from each service's own website favicon,
        // rather than the simplified placeholder drawings used previously.
        String[] logoHosts = {"whatsapp.com", "telegram.org", "telegram.org", "tiktok.com"};
        for (int i=0; i<names.length; i++) {
            final String url = urls[i];
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            ImageView logo = new ImageView(this);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setPadding(dp(5), dp(5), dp(5), dp(5));
            logo.setBackground(shape(PANEL2, PURPLE, 14));
            logo.setContentDescription(names[i] + " official brand icon");
            loadCardImage(logo, "https://www.google.com/s2/favicons?domain=" + logoHosts[i] + "&sz=256");
            item.addView(logo, lp(45, 45));
            TextView label = text(names[i], 10, WHITE, true);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelParams = lp(-1, -2);
            labelParams.topMargin = dp(3);
            item.addView(label, labelParams);
            r.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            item.setOnClickListener(v -> openUrl(url));
        }
        body.addView(r);
    }

    private void openUrl(String url) {
        try {
            Uri uri = Uri.parse(url == null ? "" : url.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                showIOSMessage( "শুধু নিরাপদ HTTPS লিংক খোলা যাবে", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (Exception e) {
            showIOSMessage( "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show();
        }
    }


    private boolean hasUsageAccess() {
        try {
            android.app.AppOpsManager ops=(android.app.AppOpsManager)getSystemService(APP_OPS_SERVICE);
            int mode=android.os.Build.VERSION.SDK_INT>=29
                ? ops.unsafeCheckOpNoThrow("android:get_usage_stats",android.os.Process.myUid(),getPackageName())
                : ops.checkOpNoThrow("android:get_usage_stats",android.os.Process.myUid(),getPackageName());
            return mode==android.app.AppOpsManager.MODE_ALLOWED;
        } catch(Exception e){return false;}
    }
    private String usageTime(long ms) {
        long m=Math.max(0,ms/60000), h=m/60, r=m%60;
        return h>0?h+" ঘন্টা "+r+" মিনিট":r+" মিনিট";
    }
    private String usageAppName(String pkg) {
        try{return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}
        catch(Exception e){return pkg;}
    }
    // Local-first Smart Notes: notes stay on this device and are not uploaded.
    private org.json.JSONArray readLocalItems(String key) {
        try { return new org.json.JSONArray(localPrefs().getString(key, "[]")); }
        catch (Exception ignored) { return new org.json.JSONArray(); }
    }

    private void buildSmartNotes() {
        banner("SMART NOTES","নিজের নোট এই ফোনে সংরক্ষণ করো","REFRESH",()->showPage("Smart Notes",false));
        TextView add=text("+  নতুন নোট তৈরি করো",13,Color.WHITE,true);
        add.setGravity(Gravity.CENTER);
        add.setBackground(gradient(16,Color.rgb(111,72,151),Color.rgb(68,51,112)));
        LinearLayout.LayoutParams addParams=lp(-1,50);addParams.bottomMargin=dp(12);body.addView(add,addParams);
        add.setOnClickListener(v->showSmartNoteEditor(-1,null,""));
        org.json.JSONArray notes=readLocalItems("smart_notes");
        if(notes.length()==0) usageSummaryCard("NO NOTES YET","প্রথম নোট তৈরি করো","তোমার নোট শুধু এই ডিভাইসেই থাকবে।");
        for(int i=0;i<notes.length();i++){
            org.json.JSONObject note=notes.optJSONObject(i);if(note==null)continue;
            final int index=i;
            String title=note.optString("title","Untitled");
            String content=note.optString("content","");
            LinearLayout card=column();pad(card,14,13,14,13);card.setBackground(shape(PANEL,PURPLE2,17));
            card.addView(text(title,14,WHITE,true));
            TextView bodyText=text(content,11,MUTED,false);bodyText.setMaxLines(4);
            LinearLayout.LayoutParams bp=lp(-1,-2);bp.topMargin=dp(5);card.addView(bodyText,bp);
            TextView hint=text("TAP TO EDIT  •  LONG PRESS TO DELETE",8,MUTED,true);
            LinearLayout.LayoutParams hp=lp(-1,-2);hp.topMargin=dp(9);card.addView(hint,hp);
            LinearLayout.LayoutParams cp=lp(-1,-2);cp.bottomMargin=dp(8);body.addView(card,cp);
            card.setOnClickListener(v->showSmartNoteEditor(index,title,content));
            card.setOnLongClickListener(v->{new android.app.AlertDialog.Builder(this)
                .setTitle("নোট মুছবে?")
                .setMessage("এই নোটটি এই ফোন থেকে মুছে যাবে।")
                .setNegativeButton("বাতিল",null)
                .setPositiveButton("মুছুন",(d,w)->{org.json.JSONArray all=readLocalItems("smart_notes");if(index<all.length()){all.remove(index);localPrefs().edit().putString("smart_notes",all.toString()).apply();showPage("Smart Notes",false);}})
                .show();return true;});
        }
        usageSummaryCard("PRIVACY","শুধু এই ডিভাইসে","নোটগুলো Firebase বা অন্য কোনো সার্ভারে পাঠানো হয় না।");
    }

    private void showSmartNoteEditor(int index,String oldTitle,String oldContent) {
        LinearLayout panel=column();pad(panel,18,16,18,14);
        panel.setBackground(shape(PANEL,PURPLE2,20));
        EditText title=new EditText(this);title.setSingleLine(true);title.setTextColor(WHITE);title.setHintTextColor(MUTED);title.setHint("নোটের শিরোনাম");title.setText(oldTitle==null?"":oldTitle);
        panel.addView(title,lp(-1,50));
        EditText content=new EditText(this);content.setTextColor(WHITE);content.setHintTextColor(MUTED);content.setGravity(Gravity.TOP|Gravity.START);content.setMinLines(5);content.setHint("এখানে তোমার নোট লেখো");content.setText(oldContent==null?"":oldContent);
        LinearLayout.LayoutParams contentParams=lp(-1,dp(150));contentParams.topMargin=dp(8);panel.addView(content,contentParams);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(index<0?"নতুন নোট":"নোট সম্পাদনা")
            .setView(panel).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",null).create();
        dialog.setOnShowListener(v->{dialog.getButton(-1).setOnClickListener(button->{
            String t=title.getText().toString().trim(),c=content.getText().toString().trim();
            if(t.isEmpty()||c.isEmpty()){showIOSMessage("শিরোনাম ও নোট লিখো",Toast.LENGTH_SHORT).show();return;}
            org.json.JSONArray all=readLocalItems("smart_notes");org.json.JSONObject item=new org.json.JSONObject();
            try{item.put("title",t);item.put("content",c);item.put("updatedAt",System.currentTimeMillis());if(index>=0&&index<all.length())all.put(index,item);else all.put(item);}
            catch(Exception ignored){}
            localPrefs().edit().putString("smart_notes",all.toString()).apply();dialog.dismiss();showPage("Smart Notes",false);
        });});dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }

    // Smart Planner stores a simple checklist locally; no background alarms are scheduled.
    private void buildSmartPlanner() {
        banner("SMART PLANNER","কাজের তালিকা তৈরি ও অগ্রগতি রাখো","REFRESH",()->showPage("Smart Planner",false));
        TextView add=text("+  নতুন কাজ যোগ করো",13,Color.WHITE,true);add.setGravity(Gravity.CENTER);
        add.setBackground(gradient(16,Color.rgb(111,72,151),Color.rgb(68,51,112)));
        LinearLayout.LayoutParams ap=lp(-1,50);ap.bottomMargin=dp(12);body.addView(add,ap);
        add.setOnClickListener(v->showPlannerEditor(-1,"",""));
        org.json.JSONArray tasks=readLocalItems("smart_planner");int completed=0;
        for(int i=0;i<tasks.length();i++){org.json.JSONObject task=tasks.optJSONObject(i);if(task!=null&&task.optBoolean("done",false))completed++;}
        usageSummaryCard("YOUR PROGRESS",completed+" / "+tasks.length()+" সম্পন্ন","এই তালিকা শুধু এই ফোনে সংরক্ষিত থাকে।");
        if(tasks.length()==0)usageSummaryCard("NO TASKS YET","প্রথম কাজ যোগ করো","ছোট ছোট কাজ লিখে সম্পন্ন চিহ্নিত করো।");
        for(int i=0;i<tasks.length();i++){
            org.json.JSONObject task=tasks.optJSONObject(i);if(task==null)continue;final int index=i;
            String name=task.optString("title","Untitled"),detail=task.optString("detail","");
            LinearLayout card=row();card.setGravity(Gravity.CENTER_VERTICAL);pad(card,12,10,12,10);card.setBackground(shape(PANEL,PURPLE2,16));
            CheckBox check=new CheckBox(this);check.setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));check.setChecked(task.optBoolean("done",false));
            card.addView(check,lp(38,42));LinearLayout info=column();
            TextView taskName=text(name,13,WHITE,true);if(task.optBoolean("done",false))taskName.setPaintFlags(taskName.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            info.addView(taskName);if(!detail.isEmpty()){TextView sub=text(detail,10,MUTED,false);LinearLayout.LayoutParams sp=lp(-1,-2);sp.topMargin=dp(3);info.addView(sub,sp);}
            card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout.LayoutParams cp=lp(-1,-2);cp.bottomMargin=dp(7);body.addView(card,cp);
            check.setOnCheckedChangeListener((button,checked)->{org.json.JSONArray all=readLocalItems("smart_planner");org.json.JSONObject obj=all.optJSONObject(index);if(obj!=null){try{obj.put("done",checked);}catch(Exception ignored){}localPrefs().edit().putString("smart_planner",all.toString()).apply();showPage("Smart Planner",false);}});
            card.setOnClickListener(v->showPlannerEditor(index,name,detail));
            card.setOnLongClickListener(v->{new android.app.AlertDialog.Builder(this).setTitle("কাজটি মুছবে?").setNegativeButton("বাতিল",null).setPositiveButton("মুছুন",(d,w)->{org.json.JSONArray all=readLocalItems("smart_planner");if(index<all.length()){all.remove(index);localPrefs().edit().putString("smart_planner",all.toString()).apply();showPage("Smart Planner",false);}}).show();return true;});
        }
    }

    private void showPlannerEditor(int index,String oldTitle,String oldDetail) {
        LinearLayout panel=column();pad(panel,16,14,16,12);panel.setBackground(shape(PANEL,PURPLE2,18));
        EditText title=new EditText(this);title.setSingleLine(true);title.setTextColor(WHITE);title.setHintTextColor(MUTED);title.setHint("কাজের নাম");title.setText(oldTitle);panel.addView(title,lp(-1,50));
        EditText detail=new EditText(this);detail.setTextColor(WHITE);detail.setHintTextColor(MUTED);detail.setHint("বিস্তারিত (ঐচ্ছিক)");detail.setText(oldDetail);LinearLayout.LayoutParams dp=lp(-1,90);dp.topMargin=dp(7);panel.addView(detail,dp);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(index<0?"নতুন কাজ":"কাজ সম্পাদনা").setView(panel).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",null).create();
        dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(button->{String t=title.getText().toString().trim();if(t.isEmpty()){showIOSMessage("কাজের নাম লিখো",Toast.LENGTH_SHORT).show();return;}
            org.json.JSONArray all=readLocalItems("smart_planner");org.json.JSONObject item=index>=0&&index<all.length()?all.optJSONObject(index):new org.json.JSONObject();if(item==null)item=new org.json.JSONObject();
            try{item.put("title",t);item.put("detail",detail.getText().toString().trim());if(index<0)item.put("done",false);item.put("updatedAt",System.currentTimeMillis());if(index>=0&&index<all.length())all.put(index,item);else all.put(item);}catch(Exception ignored){}
            localPrefs().edit().putString("smart_planner",all.toString()).apply();dialog.dismiss();showPage("Smart Planner",false);
        }));dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }

    // Privacy-respecting directory: only profiles that explicitly enabled discovery are queried.
    private void buildCommunityBoard() {
        banner("COMMUNITY BOARD","যেসব সদস্য নিজের পরিচিতি প্রকাশে সম্মতি দিয়েছেন","REFRESH",()->showPage("Community Board",false));
        usageSummaryCard("MEMBER PRIVACY","Opt-in only","শুধু Discovery চালু করা নাম ও Member ID দেখা যাবে। ইমেইল বা ব্যক্তিগত তথ্য নয়।");
        LinearLayout loading=column();pad(loading,16,14,16,14);loading.setBackground(shape(PANEL,PURPLE2,16));
        loading.addView(text("সদস্যদের তালিকা লোড হচ্ছে…",12,WHITE,true));body.addView(loading,lp(-1,-2));
        FirebaseAuth auth=FirebaseAuth.getInstance();if(auth.getCurrentUser()==null){loading.removeAllViews();loading.addView(text("সদস্য তালিকা দেখতে Login করো।",12,WHITE,true));return;}
        FirebaseFirestore.getInstance().collection("public_profiles").whereEqualTo("discoveryEnabled",true).limit(100).get()
            .addOnSuccessListener(snapshot->{if(!"Community Board".equals(currentPage))return;loading.removeAllViews();
                if(snapshot.isEmpty()){loading.addView(text("এখনো কোনো সদস্য Discovery চালু করেনি।",12,MUTED,false));return;}
                ArrayList<com.google.firebase.firestore.DocumentSnapshot> members=new ArrayList<>(snapshot.getDocuments());
                java.util.Collections.sort(members,(a,b)->String.CASE_INSENSITIVE_ORDER.compare(
                    a.getString("displayName")==null?"":a.getString("displayName"),
                    b.getString("displayName")==null?"":b.getString("displayName")));
                for(com.google.firebase.firestore.DocumentSnapshot member:members){
                    String name=member.getString("displayName"),id=member.getString("memberId");
                    LinearLayout row=row();row.setGravity(Gravity.CENTER_VERTICAL);pad(row,12,10,12,10);row.setBackground(shape(PANEL2,0,14));
                    TextView initial=text(name==null||name.isEmpty()?"O":name.substring(0,1).toUpperCase(java.util.Locale.ROOT),16,WHITE,true);
                    initial.setGravity(Gravity.CENTER);initial.setBackground(shape(PANEL,PURPLE2,14));row.addView(initial,lp(40,40));
                    LinearLayout details=column();TextView nm=text(name==null?"OVI X Member":name,12,WHITE,true);details.addView(nm);
                    details.addView(text("MEMBER ID  •  "+(id==null?"Unavailable":id),9,MUTED,true));
                    LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(0,-2,1);dlp.leftMargin=dp(10);row.addView(details,dlp);
                    loading.addView(row,lp(-1,-2));
                    LinearLayout.LayoutParams rp=(LinearLayout.LayoutParams)row.getLayoutParams();rp.bottomMargin=dp(6);row.setLayoutParams(rp);
                }
            }).addOnFailureListener(error->{if(!"Community Board".equals(currentPage))return;loading.removeAllViews();loading.addView(text("সদস্য তালিকা লোড করা যায়নি। আবার চেষ্টা করো।",12,MUTED,false));});
    }

    private void buildActivityDashboard() {
        banner("NIGHTSHADE ACTIVITY","ফোন ব্যবহারের বিস্তারিত রিপোর্ট","HOME",()->showPage("Home"));
        if(!hasUsageAccess()){
            LinearLayout card=column(); pad(card,18,18,18,18);
            card.setBackground(gradient(22,Color.rgb(32,43,58),Color.rgb(18,27,39)));
            card.addView(text("SCREEN TIME ACCESS",12,Color.rgb(135,205,194),true));
            TextView info=text("অ্যাপ ব্যবহারের সময়, অ্যাপ কতবার খোলা হয়েছে এবং গেমের রিপোর্ট দেখাতে Android Usage Access অনুমতি প্রয়োজন।",12,WHITE,false);
            LinearLayout.LayoutParams ip=lp(-1,-2); ip.topMargin=dp(10); card.addView(info,ip);
            TextView grant=text("OPEN USAGE ACCESS SETTINGS  ›",12,WHITE,true);
            grant.setGravity(Gravity.CENTER); grant.setBackground(gradient(16,Color.rgb(185,77,133),Color.rgb(110,64,145)));
            LinearLayout.LayoutParams gp=lp(-1,48); gp.topMargin=dp(15); card.addView(grant,gp);
            grant.setOnClickListener(v->{try{startActivity(new Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS));}catch(Exception e){showIOSMessage("Settings খোলা যায়নি",Toast.LENGTH_SHORT).show();}});
            body.addView(card,lp(-1,-2));
            usageSummaryCard("PRIVACY","শুধু এই ফোনের ব্যবহার-সময়","কল, মেসেজের বিষয়বস্তু, টাইপিং বা অন্য ব্যক্তির তথ্য পড়া হয় না।");
            return;
        }
        long now=System.currentTimeMillis();
        java.util.Calendar today=java.util.Calendar.getInstance();today.setTimeInMillis(now);
        today.set(java.util.Calendar.HOUR_OF_DAY,0);today.set(java.util.Calendar.MINUTE,0);
        today.set(java.util.Calendar.SECOND,0);today.set(java.util.Calendar.MILLISECOND,0);
        HashMap<String,Long> todayTotals=new HashMap<>();
        HashMap<String,Integer> launches=new HashMap<>();
        HashMap<String,Long> lastUsed=new HashMap<>();
        long[] dailyTotals=new long[7];
        android.app.usage.UsageStatsManager manager=(android.app.usage.UsageStatsManager)getSystemService(USAGE_STATS_SERVICE);
        try{
            for(int d=6;d>=0;d--){
                java.util.Calendar day=(java.util.Calendar)today.clone();day.add(java.util.Calendar.DAY_OF_YEAR,-d);
                long from=day.getTimeInMillis();
                java.util.Calendar next=(java.util.Calendar)day.clone();next.add(java.util.Calendar.DAY_OF_YEAR,1);
                long to=Math.min(next.getTimeInMillis(),now);
                List<android.app.usage.UsageStats> daily=manager.queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY,from,to);
                if(daily==null)continue;
                for(android.app.usage.UsageStats u:daily){
                    if(u==null||u.getPackageName().equals(getPackageName()))continue;
                    String pkg=u.getPackageName();long duration=Math.max(0,u.getTotalTimeInForeground());
                    dailyTotals[6-d]+=duration;
                    if(d==0){
                        todayTotals.put(pkg,todayTotals.getOrDefault(pkg,0L)+duration);
                        lastUsed.put(pkg,Math.max(lastUsed.getOrDefault(pkg,0L),u.getLastTimeUsed()));
                    }
                }
            }
        }catch(Exception error){android.util.Log.w("OVIX_ACTIVITY","Usage report query failed",error);}
        try {
            android.app.usage.UsageEvents events = manager.queryEvents(today.getTimeInMillis(), now);
            android.app.usage.UsageEvents.Event event = new android.app.usage.UsageEvents.Event();
            while (events != null && events.hasNextEvent()) {
                events.getNextEvent(event);
                if (event.getEventType() == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    String pkg = event.getPackageName();
                    if (pkg != null && !pkg.equals(getPackageName())) {
                        launches.put(pkg, launches.getOrDefault(pkg, 0) + 1);
                    }
                }
            }
        } catch (Exception error) {
            android.util.Log.w("OVIX_ACTIVITY", "Usage launch-count query failed", error);
        }
        ArrayList<String> packages=new ArrayList<>(todayTotals.keySet());
        java.util.Collections.sort(packages,(a,b)->Long.compare(todayTotals.get(b),todayTotals.get(a)));
        long todayTotal=0,weekTotal=0;for(long v:todayTotals.values())todayTotal+=v;for(long v:dailyTotals)weekTotal+=v;
        usageSummaryCard("TODAY • SCREEN TIME",usageTime(todayTotal),"আজকের মোট অ্যাপ ব্যবহারের সময়");
        usageSummaryCard("LAST 7 DAYS",usageTime(weekTotal),"গত সাত দিনের মোট ব্যবহার-সময়");
        if(!packages.isEmpty()){
            usageSummaryCard("MOST USED TODAY",usageAppName(packages.get(0)),usageTime(todayTotals.get(packages.get(0)))+" • "+launches.getOrDefault(packages.get(0),0)+" বার খোলা");
            usageSummaryCard("LEAST USED TODAY",usageAppName(packages.get(packages.size()-1)),usageTime(todayTotals.get(packages.get(packages.size()-1))));
        }else usageSummaryCard("NO APP DATA","আজকের ব্যবহার পাওয়া যায়নি","কিছু অ্যাপ ব্যবহার করে Refresh চাপো।");
        section("7-DAY USAGE TIMELINE","প্রতিদিনের মোট ব্যবহার-সময়",null);
        LinearLayout chart=column();pad(chart,14,13,14,13);chart.setBackground(shape(PANEL,PURPLE2,17));
        long maxDay=1;for(long v:dailyTotals)maxDay=Math.max(maxDay,v);
        java.text.SimpleDateFormat dayFormat=new java.text.SimpleDateFormat("EEE",java.util.Locale.getDefault());
        for(int i=0;i<7;i++){
            java.util.Calendar day=(java.util.Calendar)today.clone();day.add(java.util.Calendar.DAY_OF_YEAR,i-6);
            LinearLayout line=row();line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(text(dayFormat.format(day.getTime()),10,MUTED,true),lp(38,20));
            android.widget.FrameLayout track=new android.widget.FrameLayout(this);track.setBackground(shape(PANEL2,0,8));
            android.view.View fill=new android.view.View(this);fill.setBackground(gradient(8,Color.rgb(79,184,167),Color.rgb(111,110,196)));
            int barWidth=(int)(Math.max(0,Math.min(1f,(float)dailyTotals[i]/(float)maxDay))*dp(135));
            track.addView(fill,new android.widget.FrameLayout.LayoutParams(barWidth,dp(8),Gravity.CENTER_VERTICAL|Gravity.LEFT));
            line.addView(track,new LinearLayout.LayoutParams(0,dp(18),1));
            line.addView(text(usageTime(dailyTotals[i]),10,WHITE,false),lp(82,20));chart.addView(line);
        }
        body.addView(chart,lp(-1,-2));
        section("ALL APP USAGE","আজ বেশি ব্যবহার করা অ্যাপ আগে • সময় ও খোলার সংখ্যা",null);
        int count=0;
        for(String pkg:packages){long ms=todayTotals.get(pkg);if(ms<=0)continue;addActivityUsageRow(pkg,ms,launches.getOrDefault(pkg,0),lastUsed.getOrDefault(pkg,0L));if(++count>=40)break;}
        if(count==0)usageSummaryCard("APP LIST","তথ্য এখনো নেই","Usage Access চালু করে কয়েকটি অ্যাপ খুলে আবার দেখো।");
        section("GAMING TIME","আজকের গেম ব্যবহারের সময়",null);
        int games=0;
        for(String pkg:packages){
            boolean game=false;
            try{ApplicationInfo ai=getPackageManager().getApplicationInfo(pkg,0);game=ai.category==ApplicationInfo.CATEGORY_GAME||isKnownGamePackage(pkg);}
            catch(Exception e){game=isKnownGamePackage(pkg);}
            if(game){addActivityUsageRow(pkg,todayTotals.get(pkg),launches.getOrDefault(pkg,0),lastUsed.getOrDefault(pkg,0L));games++;}
        }
        if(games==0)usageSummaryCard("GAMES","আজ গেমের তথ্য নেই","গেম খেললে তার সময় এখানে দেখা যাবে।");
        TextView refresh=text("↻  REFRESH ACTIVITY",12,WHITE,true);refresh.setGravity(Gravity.CENTER);refresh.setBackground(shape(PANEL2,PURPLE2,16));
        LinearLayout.LayoutParams rp=lp(-1,46);rp.topMargin=dp(10);body.addView(refresh,rp);refresh.setOnClickListener(v->showPage("Activity",false));
        TextView note=text("Android যে ব্যবহার-তথ্য দেয়, শুধু সেটাই দেখানো হয়। অ্যাপের ভেতরের প্রতিটি স্ক্রিন-ট্যাপের হিসাব Android সাধারণত দেয় না; সমর্থিত ফোনে অ্যাপ কতবার খোলা হয়েছে তা দেখানো হয়।",10,MUTED,false);
        LinearLayout.LayoutParams np=lp(-1,-2);np.topMargin=dp(9);body.addView(note,np);
    }
    private void usageSummaryCard(String title,String value,String subtitle){
        LinearLayout c=column(); pad(c,14,13,14,13); c.setBackground(shape(PANEL,PURPLE2,17));
        c.addView(text(title,10,MUTED,true));
        TextView v=text(value,18,WHITE,true); LinearLayout.LayoutParams vp=lp(-1,-2); vp.topMargin=dp(5); c.addView(v,vp);
        TextView sub=text(subtitle,10,MUTED,false); LinearLayout.LayoutParams sp=lp(-1,-2); sp.topMargin=dp(3); c.addView(sub,sp);
        LinearLayout.LayoutParams cp=lp(-1,-2); cp.bottomMargin=dp(8); body.addView(c,cp);
    }
    private void addActivityUsageRow(String pkg,long ms,int launchCount,long lastUsedAt){
        LinearLayout c=row();
        pad(c,11,11,11,11);
        c.setBackground(gradient(18,Color.rgb(65,82,108),Color.rgb(43,51,68)));
        ImageView icon=new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setBackground(shape(Color.rgb(53,64,82),Color.rgb(78,94,119),14));
        pad(icon,7,7,7,7);
        try{icon.setImageDrawable(getPackageManager().getApplicationIcon(pkg));}catch(Exception ignored){}
        c.addView(icon,lp(44,44));
        LinearLayout info=column();
        pad(info,12,0,8,0);
        info.addView(text(usageAppName(pkg),13,Color.WHITE,true));
        String last=lastUsedAt>0?new java.text.SimpleDateFormat("hh:mm a",java.util.Locale.getDefault()).format(new java.util.Date(lastUsedAt)):"তথ্য নেই";
        String meta=(launchCount>0?("খোলা হয়েছে "+launchCount+" বার  •  "):"")+"শেষ ব্যবহার: "+last;
        TextView metaText=text(meta,9,Color.rgb(177,188,205),false);
        LinearLayout.LayoutParams metaParams=lp(-1,-2);
        metaParams.topMargin=dp(4);
        info.addView(metaText,metaParams);
        c.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView time=text(usageTime(ms),11,Color.WHITE,true);
        time.setGravity(Gravity.CENTER);
        time.setPadding(dp(10),dp(8),dp(10),dp(8));
        time.setBackground(shape(Color.rgb(69,82,106),Color.rgb(102,119,147),12));
        c.addView(time);
        TextView arrow=text("›",22,Color.rgb(173,185,205),false);
        arrow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams arrowParams=lp(22,40);
        c.addView(arrow,arrowParams);
        LinearLayout.LayoutParams cp=lp(-1,-2);
        cp.bottomMargin=dp(8);
        body.addView(c,cp);
        c.setOnClickListener(v->showActivityAppDetails(pkg,ms,launchCount,lastUsedAt));
    }

    private void showActivityAppDetails(String pkg,long ms,int launchCount,long lastUsedAt) {
        activityDetailPackage = pkg == null ? "" : pkg;
        showPage("App History");
    }

    private void buildAppHistoryPage() {
        final String pkg = activityDetailPackage;
        if (pkg == null || pkg.trim().isEmpty()) {
            usageSummaryCard("APP HISTORY", "অ্যাপ পাওয়া যায়নি", "Activity তালিকা থেকে আবার অ্যাপ নির্বাচন করো।");
            return;
        }

        String appName = usageAppName(pkg);
        banner(appName.toUpperCase(java.util.Locale.getDefault()),
                "APP USAGE HISTORY", "ACTIVITY", () -> showPage("Activity"));

        ImageView appIcon = new ImageView(this);
        appIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        appIcon.setBackground(shape(PANEL2, PURPLE2, 22));
        pad(appIcon, 15, 15, 15, 15);
        try { appIcon.setImageDrawable(getPackageManager().getApplicationIcon(pkg)); }
        catch (Exception ignored) {}
        LinearLayout appHero = row();
        appHero.setGravity(Gravity.CENTER_VERTICAL);
        pad(appHero, 16, 16, 16, 16);
        appHero.setBackground(shape(PANEL, PURPLE2, 24));
        appHero.addView(appIcon, lp(68, 68));
        LinearLayout appIdentity = column();
        pad(appIdentity, 14, 0, 0, 0);
        appIdentity.addView(text("APP DETAILS", 9, MUTED, true));
        TextView appTitle = text(appName, 19, WHITE, true);
        LinearLayout.LayoutParams atp = lp(-1, -2);
        atp.topMargin = dp(4);
        appIdentity.addView(appTitle, atp);
        TextView packageName = text(pkg, 9, MUTED, false);
        packageName.setSingleLine(true);
        packageName.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams pnp = lp(-1, -2);
        pnp.topMargin = dp(4);
        appIdentity.addView(packageName, pnp);
        appHero.addView(appIdentity, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams ahp = lp(-1, -2);
        ahp.bottomMargin = dp(12);
        body.addView(appHero, ahp);

        if (!hasUsageAccess()) {
            usageSummaryCard("USAGE ACCESS", "অনুমতি প্রয়োজন", "অ্যাপের সময় ও ইতিহাস দেখতে Usage Access চালু করো।");
            TextView grant = text("OPEN USAGE ACCESS SETTINGS  ›", 12, WHITE, true);
            grant.setGravity(Gravity.CENTER);
            grant.setBackground(gradient(17, Color.rgb(45, 143, 132), Color.rgb(73, 105, 169)));
            LinearLayout.LayoutParams gp = lp(-1, 48);
            gp.topMargin = dp(8);
            body.addView(grant, gp);
            grant.setOnClickListener(v -> {
                try { startActivity(new Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)); }
                catch (Exception e) { showIOSMessage( "Settings খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
            });
            return;
        }

        long now = System.currentTimeMillis();
        java.util.Calendar today = java.util.Calendar.getInstance();
        today.setTimeInMillis(now);
        today.set(java.util.Calendar.HOUR_OF_DAY, 0);
        today.set(java.util.Calendar.MINUTE, 0);
        today.set(java.util.Calendar.SECOND, 0);
        today.set(java.util.Calendar.MILLISECOND, 0);
        long[] daily = new long[7];
        long[] dayStarts = new long[7];
        long total = 0;
        long max = 1;
        android.app.usage.UsageStatsManager manager =
                (android.app.usage.UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        java.text.SimpleDateFormat dayLabel =
                new java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault());
        java.text.SimpleDateFormat timeLabel =
                new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault());

        try {
            for (int i = 0; i < 7; i++) {
                java.util.Calendar day = (java.util.Calendar) today.clone();
                day.add(java.util.Calendar.DAY_OF_YEAR, i - 6);
                dayStarts[i] = day.getTimeInMillis();
                java.util.Calendar next = (java.util.Calendar) day.clone();
                next.add(java.util.Calendar.DAY_OF_YEAR, 1);
                long to = Math.min(next.getTimeInMillis(), now);
                List<android.app.usage.UsageStats> stats =
                        manager.queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY,
                                dayStarts[i], to);
                if (stats != null) {
                    for (android.app.usage.UsageStats stat : stats) {
                        if (stat != null && pkg.equals(stat.getPackageName())) {
                            daily[i] += Math.max(0, stat.getTotalTimeInForeground());
                        }
                    }
                }
                total += daily[i];
                max = Math.max(max, daily[i]);
            }
        } catch (Exception error) {
            android.util.Log.w("OVIX_ACTIVITY", "Per-app history query failed", error);
        }

        LinearLayout totalCard = column();
        pad(totalCard, 18, 17, 18, 17);
        totalCard.setBackground(gradient(23, Color.rgb(45, 143, 132), Color.rgb(68, 101, 164)));
        totalCard.addView(text("TOTAL SCREEN TIME  •  LAST 7 DAYS", 9,
                Color.rgb(226, 244, 242), true));
        TextView totalValue = text(usageTime(total), 32, Color.WHITE, true);
        LinearLayout.LayoutParams tvp = lp(-1, -2);
        tvp.topMargin = dp(7);
        totalCard.addView(totalValue, tvp);
        totalCard.addView(text("গত সাত দিনে এই অ্যাপ ব্যবহারের মোট সময়", 10,
                Color.rgb(230, 240, 245), false));
        LinearLayout.LayoutParams tcp = lp(-1, -2);
        tcp.bottomMargin = dp(14);
        body.addView(totalCard, tcp);

        section("7-DAY HISTORY", "প্রতিদিনের ব্যবহার-সময়", null);
        LinearLayout chart = column();
        pad(chart, 15, 14, 15, 14);
        chart.setBackground(shape(PANEL, PURPLE2, 20));
        for (int i = 0; i < 7; i++) {
            LinearLayout line = row();
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(text(dayLabel.format(new java.util.Date(dayStarts[i])), 10,
                    MUTED, true), lp(88, 24));
            FrameLayout track = new FrameLayout(this);
            track.setBackground(shape(PANEL2, 0, 99));
            FrameLayout.LayoutParams fillParams = new FrameLayout.LayoutParams(
                    (int) (Math.max(0.025f, (float) daily[i] / (float) max) * dp(116)),
                    dp(8), Gravity.CENTER_VERTICAL | Gravity.LEFT);
            View fill = new View(this);
            fill.setBackground(gradient(99, Color.rgb(49, 174, 155), Color.rgb(103, 119, 207)));
            track.addView(fill, fillParams);
            line.addView(track, new LinearLayout.LayoutParams(0, dp(22), 1));
            line.addView(text(usageTime(daily[i]), 10, WHITE, true), lp(67, 24));
            chart.addView(line);
        }
        LinearLayout.LayoutParams chp = lp(-1, -2);
        chp.bottomMargin = dp(14);
        body.addView(chart, chp);

        section("DAILY BREAKDOWN", "দিন অনুযায়ী বিস্তারিত", null);
        for (int i = 6; i >= 0; i--) {
            LinearLayout dayCard = row();
            dayCard.setGravity(Gravity.CENTER_VERTICAL);
            pad(dayCard, 13, 12, 13, 12);
            dayCard.setBackground(shape(PANEL, PURPLE2, 17));
            LinearLayout dateBox = column();
            dateBox.addView(text(dayLabel.format(new java.util.Date(dayStarts[i])), 12, WHITE, true));
            dateBox.addView(text(i == 6 ? "TODAY" : (i == 5 ? "YESTERDAY" : "SCREEN TIME"),
                    8, MUTED, true));
            dayCard.addView(dateBox, new LinearLayout.LayoutParams(0, -2, 1));
            TextView duration = text(usageTime(daily[i]), 13, WHITE, true);
            duration.setGravity(Gravity.CENTER);
            duration.setPadding(dp(10), dp(8), dp(10), dp(8));
            duration.setBackground(shape(PANEL2, PURPLE2, 12));
            dayCard.addView(duration);
            LinearLayout.LayoutParams dcp = lp(-1, -2);
            dcp.bottomMargin = dp(7);
            body.addView(dayCard, dcp);
        }

        section("RECENT OPENINGS", "Android-এর পাওয়া সাম্প্রতিক খোলার সময়", null);
        int shown = 0;
        try {
            android.app.usage.UsageEvents events = manager.queryEvents(dayStarts[0], now);
            android.app.usage.UsageEvents.Event event = new android.app.usage.UsageEvents.Event();
            ArrayList<Long> openings = new ArrayList<>();
            while (events != null && events.hasNextEvent()) {
                events.getNextEvent(event);
                if (pkg.equals(event.getPackageName())
                        && event.getEventType() == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    openings.add(event.getTimeStamp());
                }
            }
            for (int i = openings.size() - 1; i >= 0 && shown < 12; i--) {
                long timestamp = openings.get(i);
                LinearLayout opening = row();
                opening.setGravity(Gravity.CENTER_VERTICAL);
                pad(opening, 13, 11, 13, 11);
                opening.setBackground(shape(PANEL, PURPLE2, 15));
                TextView date = text(dayLabel.format(new java.util.Date(timestamp)), 11, WHITE, true);
                opening.addView(date, new LinearLayout.LayoutParams(0, -2, 1));
                opening.addView(text(timeLabel.format(new java.util.Date(timestamp)), 11, MUTED, true));
                LinearLayout.LayoutParams op = lp(-1, -2);
                op.bottomMargin = dp(6);
                body.addView(opening, op);
                shown++;
            }
        } catch (Exception error) {
            android.util.Log.w("OVIX_ACTIVITY", "Recent app openings query failed", error);
        }
        if (shown == 0) {
            usageSummaryCard("NO OPENING HISTORY", "তথ্য পাওয়া যায়নি",
                    "Android এই সময়ের জন্য খোলার রেকর্ড দেয়নি।");
        }

        TextView openApp = text("OPEN APP  ↗", 12, WHITE, true);
        openApp.setGravity(Gravity.CENTER);
        openApp.setBackground(gradient(17, Color.rgb(45, 143, 132), Color.rgb(73, 105, 169)));
        LinearLayout.LayoutParams oap = lp(-1, 48);
        oap.topMargin = dp(8);
        body.addView(openApp, oap);
        openApp.setOnClickListener(v -> {
            try {
                Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
                if (launch != null) startActivity(launch);
                else showIOSMessage( "এই অ্যাপটি সরাসরি খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show();
            } catch (Exception error) {
                showIOSMessage( "অ্যাপ খোলা যায়নি", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buildBottom() {
        bottom = row();
        bottom.setBackground(shape(PANEL, PURPLE2, 24));
        bottom.setElevation(dp(12));
        bottom.setClipToOutline(true);
        pad(bottom, 6, 6, 6, 6);
        String[] pages = {"Home", "Boost", "Activity", "Explore", "Profile"};
        String[] labels = {"Home", "Boost", "Activity", "Explore", "Profile"};
        String[] iconKeys = {"home", "boost", "activity", "explore", "profile"};
        for (int i = 0; i < pages.length; i++) {
            final String page = pages[i];
            boolean selected = currentPage.equals(page)
                || ("Profile".equals(page) && "Settings".equals(currentPage))
                || ("Boost".equals(page) && "Game Mode".equals(currentPage))
                || ("Explore".equals(page) && ("Online".equals(currentPage)
                    || "Games".equals(currentPage) || "Apps".equals(currentPage)
                    || "Tools".equals(currentPage) || "Marketplace".equals(currentPage)
                    || "Community".equals(currentPage) || "Messenger".equals(currentPage)
                    || "Files".equals(currentPage) || "Downloads".equals(currentPage)
                    || "Education".equals(currentPage) || "Books & PDF".equals(currentPage)
                    || "Admission & Study".equals(currentPage) || "VIP Zone".equals(currentPage)
                    || "Wallet".equals(currentPage) || "bKash Payment".equals(currentPage)
                    || "Saved Items".equals(currentPage) || "Recent Activity".equals(currentPage)
                    || "Reels".equals(currentPage) || "Video & Editing".equals(currentPage)
                    || "Photo & Design".equals(currentPage) || "Music & Audio".equals(currentPage)
                    || "Social & Communication".equals(currentPage) || "Productivity".equals(currentPage)
                    || "Wallpapers & Themes".equals(currentPage) || "Connection Check".equals(currentPage)
                    || "How to Use".equals(currentPage) || "Support".equals(currentPage)
                    || "Game Shop".equals(currentPage) || "Videos & Music".equals(currentPage)));
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setBackground(selected ? shape(PANEL2, PURPLE2, 14)
                : shape(Color.TRANSPARENT, 0, 14));
            int color = selected ? PURPLE : MUTED;
            AppIconView icon = new AppIconView(iconKeys[i], color);
            item.addView(icon, lp(25, 25));
            TextView label = text(labels[i], 9, selected ? WHITE : MUTED, selected);
            label.setGravity(Gravity.CENTER);
            item.addView(label, lp(-1, 17));
            bottom.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> {
                animatePress(item);
                showPage(page);
            });
        }
        LinearLayout.LayoutParams p = lp(-1, 60);
        p.setMargins(dp(12), dp(5), dp(12), dp(9));
        root.addView(bottom, p);
    }
    @Override protected void onResume() {
        super.onResume();
        verifyOwnerAccess(false);
        checkForUpdateNotice();
        if (!updateRequired && ("Game Mode".equals(currentPage) || "Boost".equals(currentPage)
                || "Activity".equals(currentPage))) {
            showPage(currentPage, false);
        }
    }

    @Override protected void onStart() {
        super.onStart();
        if (liquidBackdrop != null) liquidBackdrop.resumeMotion();
        if (appAnimePlayer != null) {
            try { if (!appAnimePlayer.isPlaying()) appAnimePlayer.start(); } catch (Exception ignored) {}
        }
    }

    @Override protected void onStop() {
        if (liquidBackdrop != null) liquidBackdrop.pauseMotion();
        if (appAnimePlayer != null) {
            try { if (appAnimePlayer.isPlaying()) appAnimePlayer.pause(); } catch (Exception ignored) {}
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (gamingSessionTimer != null) { gamingSessionTimer.cancel(); gamingSessionTimer = null; }
        try { rikka.shizuku.Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener); } catch (Throwable ignored) {}
        stopAppAnimeBackdrop();
        if (uiToneGenerator != null) {
            try { uiToneGenerator.release(); } catch (Exception ignored) {}
            uiToneGenerator = null;
        }
        if (liquidBackdrop != null) liquidBackdrop.stopMotion();
        if (directMessagesListener != null) {
            directMessagesListener.remove();
            directMessagesListener = null;
        }
        if (communityChatListener != null) {
            communityChatListener.remove();
            communityChatListener = null;
        }
        super.onDestroy();
    }

}

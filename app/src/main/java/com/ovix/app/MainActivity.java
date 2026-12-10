package com.ovix.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(8, 5, 20);
    private final int PANEL = Color.rgb(25, 14, 48);
    private final int PANEL2 = Color.rgb(39, 20, 70);
    private final int PURPLE = Color.rgb(164, 35, 255);
    private final int PURPLE2 = Color.rgb(104, 28, 220);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(196, 181, 220);

    private LinearLayout root, body, bottom;
    private String currentPage = "Home";
    private EditText searchBox;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showPage("Home");
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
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

    private void animateIn(View v) {
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(280);
        TranslateAnimation slide = new TranslateAnimation(0, 0, dp(18), 0);
        slide.setDuration(280);
        v.startAnimation(fade);
        v.startAnimation(slide);
    }

    private void showPage(String page) {
        currentPage = page;
        root = column();
        root.setBackgroundColor(BG);

        LinearLayout header = row();
        pad(header, 16, 12, 16, 10);
        TextView brand = text(page.equals("Home") ? "OVI X APP" : "‹    " + page, 21, WHITE, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(42), 1));
        if (!page.equals("Home")) {
            brand.setOnClickListener(v -> showPage("Home"));
        }
        TextView action = text(page.equals("Home") ? "♧   ⚙" : "⋮", 23, WHITE, true);
        action.setGravity(Gravity.CENTER);
        header.addView(action, lp(55, 42));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        body = column();
        pad(body, 14, 4, 14, 18);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if (page.equals("Home")) buildHome();
        else if (page.equals("Games")) buildCatalog("Games");
        else if (page.equals("Apps")) buildCatalog("Apps");
        else if (page.equals("Files")) buildFiles();
        else if (page.equals("Education")) buildEducation();
        else if (page.equals("Online")) buildOnline();
        else if (page.equals("VIP Zone")) buildVip();
        else if (page.equals("Profile")) buildProfile();
        else if (page.equals("Admin Panel")) buildAdmin();

        buildBottom();
        setContentView(root);
        animateIn(body);
    }

    private void filterItems(String query) {
        if (body == null) return;
        String q = query.toLowerCase(Locale.ROOT).trim();

        for (int i = 0; i < body.getChildCount(); i++) {
            View child = body.getChildAt(i);
            Object tag = child.getTag();

            if (tag instanceof String && "catalog_item".equals(tag)) {
                String searchable = String.valueOf(child.getContentDescription());
                child.setVisibility(q.isEmpty() || searchable.toLowerCase(Locale.ROOT).contains(q)
                        ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void addSearch(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setHint("⌕  " + hint);
        pad(e, 14, 2, 14, 2);
        e.setBackground(shape(PANEL2, PURPLE, 24));
        LinearLayout.LayoutParams p = lp(-1, 46);
        p.bottomMargin = dp(12);
        body.addView(e, p);
        searchBox = e;
        e.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterItems(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void section(String title, String right) {
        LinearLayout r = row();
        TextView a = text(title, 17, WHITE, true);
        r.addView(a, new LinearLayout.LayoutParams(0, dp(42), 1));
        TextView b = text(right, 12, MUTED, true);
        r.addView(b);
        body.addView(r);
    }

    private void banner(String title, String subtitle, String button) {
        LinearLayout b = column();
        pad(b, 18, 18, 18, 18);
        b.setBackground(shape(PANEL2, PURPLE, 20));
        TextView t = text(title, 23, WHITE, true);
        b.addView(t);
        TextView s = text(subtitle, 13, MUTED, false);
        LinearLayout.LayoutParams sp = lp(-1, -2);
        sp.topMargin = dp(5);
        b.addView(s, sp);
        TextView c = text(button + "   →", 13, WHITE, true);
        c.setGravity(Gravity.CENTER);
        c.setBackground(shape(PURPLE2, 0, 18));
        LinearLayout.LayoutParams cp = lp(130, 38);
        cp.topMargin = dp(14);
        b.addView(c, cp);
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(14);
        body.addView(b, p);
        animateIn(b);
    }

    private void categoryGrid() {
        String[] names = {"Games", "Apps", "Files", "Education", "Online", "VIP Zone"};
        String[] icons = {"🎮", "▣", "📁", "🎓", "◎", "♛"};
        for (int i = 0; i < names.length; i += 3) {
            LinearLayout r = row();
            for (int j = i; j < Math.min(i + 3, names.length); j++) {
                final String name = names[j];
                LinearLayout tile = column();
                tile.setGravity(Gravity.CENTER);
                pad(tile, 6, 13, 6, 13);
                tile.setBackground(shape(PANEL, PURPLE2, 16));
                TextView ic = text(icons[j], 25, WHITE, true);
                ic.setGravity(Gravity.CENTER);
                tile.addView(ic);
                TextView tx = text(name, 12, WHITE, true);
                tx.setGravity(Gravity.CENTER);
                tile.addView(tx);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(88), 1);
                p.setMargins(dp(3), dp(4), dp(3), dp(4));
                r.addView(tile, p);
                tile.setOnClickListener(v -> showPage(name));
                tile.setOnTouchListener((v, e) -> {
                    if (e.getAction() == 0) v.animate().scaleX(.96f).scaleY(.96f).setDuration(90).start();
                    if (e.getAction() == 1 || e.getAction() == 3) v.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                    return false;
                });
            }
            body.addView(r);
        }
    }

    private void buildHome() {
        TextView sub = text("YOUR DIGITAL WORLD", 11, MUTED, true);
        body.addView(sub);
        addSearch("Search anything...");
        banner("Explore More… Enjoy More…", "Apps  •  Games  •  Files  •  Online Tools", "DISCOVER");
        section("Explore Categories", "VIEW ALL");
        categoryGrid();
        section("Popular Now", "SEE ALL");
        item("Free Fire", "Action game • Official source", "🎮", "Games");
        item("CapCut", "Video editor • Official source", "✂", "Apps");
        item("Admission Guide", "Study resource • PDF", "📘", "Education");
        banner("Join Our Channel", "Get updates and new content from OVI X", "TELEGRAM");
        section("Owner Social Links", "");
        socialRow();
        TextView owner = text("Owner tools", 13, MUTED, true);
        owner.setPadding(0, dp(16), 0, dp(5));
        body.addView(owner);
        item("Owner Admin Panel", "Content management (owner access)", "⚙", "Admin Panel");
    }

    private void buildCatalog(String type) {
        addSearch("Search " + type.toLowerCase(Locale.ROOT) + "...");
        if (type.equals("Games")) {
            banner("GAMES ZONE", "Discover games added by OVI X owner", "EXPLORE");
            section("Categories", "");
            chips(new String[]{"All", "Action", "Racing", "Adventure"});
            item("Free Fire", "Battle in Style • Official listing", "🔥", "Games");
            item("PUBG Mobile", "Battle royale • Official listing", "🎯", "Games");
            item("Call of Duty", "Action • Official listing", "🎮", "Games");
            item("eFootball", "Sports • Official listing", "⚽", "Games");
            item("Minecraft", "Adventure • Official listing", "🧱", "Games");
            item("Roblox", "Create and play • Official listing", "🟦", "Games");
        } else {
            banner("APPS COLLECTION", "Useful apps selected for you", "EXPLORE");
            chips(new String[]{"All", "Tools", "Social", "Media"});
            item("WhatsApp", "Communication • Official listing", "☎", "Apps");
            item("Telegram", "Messaging • Official listing", "➤", "Apps");
            item("TikTok", "Short videos • Official listing", "♪", "Apps");
            item("CapCut", "Video editor • Official listing", "✂", "Apps");
            item("Instagram", "Social • Official listing", "◎", "Apps");
            item("YouTube", "Watch videos • Official listing", "▶", "Apps");
        }
    }

    private void chips(String[] values) {
        LinearLayout r = row();
        for (String value : values) {
            TextView c = text(value, 11, WHITE, true);
            c.setGravity(Gravity.CENTER);
            c.setBackground(shape(PANEL2, PURPLE, 18));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(34), 1);
            p.setMargins(dp(2), dp(3), dp(2), dp(10));
            r.addView(c, p);
        }
        body.addView(r);
    }

    private void item(String title, String desc, String icon, String category) {
        LinearLayout r = row();
        r.setTag("catalog_item");
        r.setContentDescription(title + " " + desc + " " + category);
        pad(r, 10, 9, 10, 9);
        r.setBackground(shape(PANEL, PURPLE2, 15));
        TextView ic = text(icon, 24, WHITE, true);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(shape(PANEL2, 0, 12));
        r.addView(ic, lp(48, 48));
        LinearLayout mid = column();
        pad(mid, 10, 0, 4, 0);
        mid.addView(text(title, 14, WHITE, true));
        mid.addView(text(desc, 11, MUTED, false));
        r.addView(mid, new LinearLayout.LayoutParams(0, -2, 1));
        TextView btn = text(category.equals("Files") ? "Open" : "View", 11, WHITE, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(shape(PURPLE2, 0, 18));
        r.addView(btn, lp(58, 34));
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(8);
        body.addView(r, p);
        r.setOnClickListener(v -> {
            if (category.equals("Games") || category.equals("Apps")) {
                String q = Uri.encode(title);
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/search?q=" + q + "&c=apps")));
                } catch (Exception ignored) { }
            } else if (category.equals("Education")) {
                showPage("Education");
            } else if (category.equals("Admin Panel")) {
                showPage("Admin Panel");
            } else {
                Toast.makeText(this, title + " — কনটেন্ট সার্ভার যুক্ত হলে পাওয়া যাবে", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buildFiles() {
        addSearch("Search files...");
        banner("MY FILE LIBRARY", "Browse documents and media shared by OVI X", "BROWSE");
        chips(new String[]{"All", "PDF", "ZIP", "APK"});
        item("PDF Files", "Study and documents", "📕", "Files");
        item("ZIP Archive", "Compressed files", "🗜", "Files");
        item("APK Files", "Android application packages", "📦", "Files");
        item("Images", "Photo collection", "🖼", "Files");
        item("Videos", "Watch and enjoy", "🎬", "Files");
        item("Music", "Audio collection", "♫", "Files");
        item("Recent Files", "Your recently added content", "🕘", "Files");
    }

    private void buildEducation() {
        addSearch("Search study materials...");
        banner("STUDY SMART", "Learn • Prepare • Achieve", "LEARN MORE");
        item("Admission Guide", "University and college information", "🎓", "Education");
        item("Books", "PDF books and learning resources", "📚", "Education");
        item("Class Notes", "Study notes and summaries", "📝", "Education");
        item("Question Papers", "Exam practice resources", "📄", "Education");
        item("Study Tips", "Learning guides", "💡", "Education");
    }

    private void buildOnline() {
        addSearch("Search online tools...");
        banner("ONLINE ZONE", "Useful websites and tools in one place", "EXPLORE");
        item("Browser", "Open websites on the internet", "◎", "Online");
        item("YouTube", "Video platform", "▶", "Online");
        item("Google Search", "Search the web", "G", "Online");
        item("Translate", "Language tools", "文", "Online");
        item("PDF Tools", "Online document tools", "📄", "Online");
        item("Image Tools", "Image utilities", "🖼", "Online");
    }

    private void buildVip() {
        banner("OVI X VIP ZONE", "Exclusive resources and premium content", "VIP ACCESS");
        item("Exclusive Content", "Members-only resources", "◆", "VIP Zone");
        item("Premium Files", "Special downloadable resources", "📁", "VIP Zone");
        item("Premium Games", "Curated game listings", "🎮", "VIP Zone");
        item("Special Support", "Owner support information", "✉", "VIP Zone");
        TextView note = text("VIP access will be enabled after secure account and membership setup.", 12, MUTED, false);
        body.addView(note);
    }

    private void buildProfile() {
        banner("OVI X USER", "Your account and personal library", "EDIT PROFILE");
        item("My Downloads", "Downloaded content", "⬇", "Profile");
        item("Saved Files", "Your saved resources", "♡", "Profile");
        item("History", "Recently viewed items", "◷", "Profile");
        item("Google Account", "Google sign-in setup required", "G", "Profile");
        item("Settings", "App preferences", "⚙", "Profile");
        item("About OVI X", "Version and information", "ⓘ", "Profile");
        item("Help & Support", "Contact the owner", "✉", "Profile");
        section("Follow Our Owner", "");
        socialRow();
    }

    private void buildAdmin() {
        banner("OWNER ACCESS ONLY", "Admin features will be connected to verified owner login.", "OWNER PANEL");
        item("Add Content", "Publish new app, game, file or post", "+", "Admin Panel");
        item("Manage Files", "Edit and remove uploaded content", "📁", "Admin Panel");
        item("View Users", "User management after backend setup", "♙", "Admin Panel");
        item("Send Notice", "Announcements after backend setup", "✉", "Admin Panel");
        item("Bot Settings", "Telegram integration setup required", "⚙", "Admin Panel");
        TextView warning = text("This is a visual admin preview. Owner authentication and server actions are not active yet.", 12, MUTED, false);
        body.addView(warning);
    }

    private void socialRow() {
        LinearLayout r = row();
        String[] names = {"WhatsApp", "Telegram", "TikTok"};
        String[] icons = {"◉", "➤", "♪"};
        for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            LinearLayout c = column();
            c.setGravity(Gravity.CENTER);
            TextView circle = text(icons[i], 22, WHITE, true);
            circle.setGravity(Gravity.CENTER);
            circle.setBackground(shape(i == 0 ? Color.rgb(20,150,80) :
                i == 1 ? Color.rgb(20,130,210) : Color.BLACK, PURPLE, 50));
            c.addView(circle, lp(48, 48));
            TextView label = text(name, 11, WHITE, true);
            label.setGravity(Gravity.CENTER);
            c.addView(label);
            r.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            c.setOnClickListener(v -> Toast.makeText(this, name + " link যোগ করা হয়নি", Toast.LENGTH_SHORT).show());
        }
        body.addView(r);
    }

    private void buildBottom() {
        bottom = row();
        bottom.setBackground(shape(PANEL, PURPLE2, 18));
        pad(bottom, 4, 7, 4, 7);
        String[] pages = {"Home", "Games", "VIP Zone", "Profile"};
        String[] icons = {"⌂", "🎮", "♛", "♙"};
        for (int i = 0; i < pages.length; i++) {
            final String p = pages[i];
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            TextView ic = text(icons[i], 19, currentPage.equals(p) ? Color.rgb(220,130,255) : MUTED, true);
            ic.setGravity(Gravity.CENTER);
            item.addView(ic);
            TextView label = text(p.equals("VIP Zone") ? "VIP" : p, 10,
                currentPage.equals(p) ? WHITE : MUTED, true);
            label.setGravity(Gravity.CENTER);
            item.addView(label);
            bottom.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> showPage(p));
        }
        LinearLayout.LayoutParams p = lp(-1, 58);
        p.setMargins(dp(12), dp(5), dp(12), dp(8));
        root.addView(bottom, p);
    }
}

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
import android.content.SharedPreferences;
import android.app.DownloadManager;
import android.os.Environment;
import android.database.Cursor;
import org.json.JSONArray;
import org.json.JSONObject;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(11, 9, 14);
    private final int PANEL = Color.rgb(24, 18, 25);
    private final int PANEL2 = Color.rgb(33, 20, 29);
    private final int PURPLE = Color.rgb(225, 58, 122);
    private final int PURPLE2 = Color.rgb(164, 42, 85);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(193, 184, 195);

    private LinearLayout root, body, bottom;
    private static final int RC_GOOGLE_SIGN_IN = 9001;
    private static final int RC_PICK_AVATAR = 9002;
    private static final String PREFS = "ovix_local_data";
    private ImageView profileAvatarView;
    private TextView profileNameView, profileIdView;
    private GoogleSignInClient googleSignInClient;
    private String currentPage = "Home";
    private String activeGroupId = "";
    private String activeGroupName = "";
    private com.google.firebase.firestore.ListenerRegistration directMessagesListener;
    private com.google.firebase.firestore.ListenerRegistration groupMessagesListener;
    private String activeFilter = "All";
    private EditText searchBox;
    private final ArrayList<View> searchableCards = new ArrayList<>();
    private final ArrayList<String> searchableText = new ArrayList<>();

    private static class Entry {
        String name, desc, icon, category, filter, action, targetUrl, imageUrl;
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

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showPage("Home");
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable gradient(int radius, int... colors) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), Color.rgb(112, 62, 82));
        return d;
    }

    private void animatePress(View view) {
        view.animate().cancel();
        view.setScaleX(0.97f);
        view.setScaleY(0.97f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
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
            p.setShader(new LinearGradient(0,-11,0,3,
                new int[]{Color.rgb(67,91,118),Color.rgb(39,43,72),Color.rgb(20,20,39)},
                null,Shader.TileMode.CLAMP));
            c.drawOval(new RectF(-21,-10,-10,2),p);
            c.drawOval(new RectF(10,-10,21,2),p); p.setShader(null);
            p.setColor(Color.WHITE); c.drawCircle(-14,-6,dp(2),p); c.drawCircle(17,-6,dp(2),p);
            p.setColor(Color.argb(150,255,255,255));
            c.drawCircle(-11,-2,dp(1),p); c.drawCircle(20,-2,dp(1),p);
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
            p.setColor(Color.rgb(255,174,193));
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
        AnimeHeroView hero=new AnimeHeroView();
        LinearLayout.LayoutParams p=lp(-1,174);
        p.setMargins(dp(1),dp(1),dp(1),dp(8));
        body.addView(hero,p);
        hero.setOnClickListener(v->{animatePress(hero);showPage("Games");});
    }

    private void addLiveStatus() {
        LinearLayout status = row();
        pad(status, 12, 7, 12, 7);
        status.setBackground(shape(Color.rgb(32, 29, 42),
            Color.rgb(92, 58, 79), 16));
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
        TextView state = text("EXPLORE", 9, Color.rgb(255, 174, 193), true);
        status.addView(state);
        LinearLayout.LayoutParams p = lp(-1, 38);
        p.bottomMargin = dp(12);
        body.addView(status, p);
    }

    private void addPlayStoreSearch(boolean games) {
        LinearLayout panel=column(); pad(panel,12,11,12,11);
        panel.setBackground(gradient(18,Color.rgb(41,31,48),Color.rgb(17,22,33)));
        panel.addView(text(games ? "GOOGLE PLAY • GAME DISCOVERY" : "GOOGLE PLAY • APP DISCOVERY",12,WHITE,true));
        panel.addView(text("OVI X থেকে খুঁজে সরাসরি Play Store-এ ইনস্টল করো",10,MUTED,false));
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
        String iconUrl="https://www.google.com/s2/favicons?domain="+domain+"&sz=128";
        addCard(new Entry(name,description,"",game?"Games":"Apps","All","›",url,iconUrl),"OPEN");
    }

    // Open real third-party services through their official public websites.
    // OVI X does not imitate or claim ownership of those external services.
    private void addWebEntry(String name, String description, String url, String category) {
        String host = Uri.parse(url).getHost();
        String iconUrl = host == null ? "" : "https://www.google.com/s2/favicons?domain=" + host + "&sz=128";
        addCard(new Entry(name, description, "", category, "All", "›", url, iconUrl), "OPEN");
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

    private void space(int h) {
        View v = new View(this);
        body.addView(v, lp(1, h));
    }

    private boolean isOwnerAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null
                && !user.isAnonymous()
                && !BuildConfig.OWNER_UID.isEmpty()
                && BuildConfig.OWNER_UID.equals(user.getUid());
    }

    private void showPage(String page) {
        if (directMessagesListener != null) { directMessagesListener.remove(); directMessagesListener = null; }
        if (groupMessagesListener != null) { groupMessagesListener.remove(); groupMessagesListener = null; }
        if ("Admin Panel".equals(page) && !isOwnerAccount()) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            Toast.makeText(this, "Owner access required", Toast.LENGTH_SHORT).show();
            showPage(user == null || user.isAnonymous() ? "Login" : "Home");
            return;
        }
        currentPage = page;
        activeFilter = "All";
        searchableCards.clear();
        searchableText.clear();

        root = column();
        root.setBackgroundColor(BG);

        if (!page.equals("Login")) {
            LinearLayout header = row();
            pad(header, 14, 8, 14, 8);
            header.setBackground(gradient(18, Color.rgb(47, 31, 52),
                Color.rgb(16, 20, 31)));
            header.setElevation(dp(5));
            TextView back = text(page.equals("Home") ? "☰" : "‹", 27, WHITE, true);
            back.setGravity(Gravity.CENTER);
            header.addView(back, lp(42, 44));
            back.setOnClickListener(v -> {
                if (page.equals("Home")) showPage("Profile");
                else showPage("Home");
            });
            LinearLayout titleBox = column();
            TextView pageTitle = page.equals("Messenger") ? "OVI X MESSENGER" : page.equals("Community") ? "OVI X COMMUNITY" : page.equals("Reels") ? "OVI X REELS" : page;
            TextView title = text(page.equals("Home") ? "OVI X APP" : pageTitle, 19, WHITE, true);
            titleBox.addView(title);
            if (page.equals("Home")) titleBox.addView(text("Your Digital World", 10, MUTED, false));
            header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1));
            if (!page.equals("Home") || isOwnerAccount()) {
                TextView action = text(page.equals("Home") ? "♧" : "⋯", 23, WHITE, true);
                action.setGravity(Gravity.CENTER);
                header.addView(action, lp(40, 44));
                action.setOnClickListener(v -> showPage(page.equals("Home") ? "Admin Panel" : "Home"));
            }
            LinearLayout.LayoutParams headerParams = lp(-1, 58);
            headerParams.setMargins(dp(10), dp(11), dp(10), dp(5));
            root.addView(header, headerParams);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        body = column();
        pad(body, 12, 2, 12, 16);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        switch (page) {
            case "Home": buildHome(); break;
            case "Support": buildSupport(); break;
            case "Stories": buildStories(); break;
            case "Reels": buildReels(); break;
            case "Community": buildCommunity(); break;
            case "Messenger": buildMessenger(); break;
            case "Groups": buildGroups(); break;
            case "Group Chat": buildGroupChat(); break;
            case "Games": buildCatalog("Games"); break;
            case "Apps": buildCatalog("Apps"); break;
            case "Files": buildFiles(); break;
            case "Profile": buildProfile(); break;
            case "Education": buildEducation(); break;
            case "Online": buildOnline(); break;
            case "VIP Zone": buildVip(); break;
            case "Admin Panel": buildAdmin(); break;
            case "Saved Items": buildSavedItems(false); break;
            case "Recent Activity": buildSavedItems(true); break;
            case "Login": buildLogin(); break;
            default: buildHome();
        }

        if (!page.equals("Login")) buildBottom();
        root.setAlpha(0f);
        root.setTranslationY(dp(8));
        setContentView(root);
        root.animate().alpha(1f).translationY(0f).setDuration(230).start();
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
        box.setBackground(gradient(20, Color.rgb(111, 48, 73),
            Color.rgb(53, 30, 49), Color.rgb(17, 21, 33)));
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
        TextView b = text(action, 11, MUTED, true);
        r.addView(b);
        if (click != null) b.setOnClickListener(v -> click.run());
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

    private void addCard(Entry e, String button) {
        LinearLayout card = row();
        pad(card, 9, 8, 9, 8);
        card.setBackground(gradient(17, Color.rgb(37, 31, 46),
            Color.rgb(18, 22, 34)));
        card.setElevation(dp(3));

        int id = imageId(e.icon);
        if ((e.imageUrl != null && !e.imageUrl.isEmpty()) || id != 0) {
            ImageView icon = new ImageView(this);
            icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            icon.setBackground(shape(PANEL2, PURPLE, 12));
            icon.setClipToOutline(true);
            if (id != 0) icon.setImageResource(id);
            if (e.imageUrl != null && !e.imageUrl.isEmpty()) loadCardImage(icon, e.imageUrl);
            card.addView(icon, lp(49, 49));
        } else {
            TextView icon = text(e.action, 23, WHITE, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(shape(PANEL2, PURPLE, 12));
            card.addView(icon, lp(49, 49));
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
        card.setTranslationY(dp(10));
        body.addView(card, p);
        card.animate().alpha(1f).translationY(0f).setDuration(280).start();
        addSearchable(card, e.name + " " + e.desc + " " + e.category + " filter:" + e.filter);
        TextView save = text(isSaved(e) ? "♥" : "♡", 20, WHITE, true);
        save.setGravity(Gravity.CENTER);
        card.addView(save, lp(34, 40));
        save.setOnClickListener(v -> {
            boolean nowSaved = toggleSaved(e);
            save.setText(nowSaved ? "♥" : "♡");
            Toast.makeText(this, nowSaved ? "Saved Items-এ যোগ হয়েছে" : "Saved Items থেকে সরানো হয়েছে",
                Toast.LENGTH_SHORT).show();
        });
        View.OnClickListener listener = v -> {
            recordHistory(e);
            handleEntry(e);
        };
        card.setOnClickListener(v -> {
            animatePress(card);
            listener.onClick(v);
        });
        btn.setOnClickListener(v -> {
            animatePress(btn);
            listener.onClick(card);
        });
    }

    private void handleEntry(Entry e) {
        if (e.targetUrl != null && !e.targetUrl.trim().isEmpty()) {
            if (e.category.equals("Files")) downloadFile(e);
            else openUrl(e.targetUrl);
            return;
        }
        if (e.category.equals("Games") || e.category.equals("Apps")) {
            try {
                String q = Uri.encode(e.name);
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/search?q=" + q + "&c=apps")));
            } catch (Exception ex) {
                Toast.makeText(this, "Play Store link খুলতে পারেনি", Toast.LENGTH_SHORT).show();
            }
        } else if (e.category.equals("Education")) {
            Toast.makeText(this, "এই কনটেন্টের লিংক এখনো যোগ করা হয়নি", Toast.LENGTH_SHORT).show();
        } else if (e.category.equals("Files")) {
            Toast.makeText(this, "এই ফাইলের ডাউনলোড লিংক এখনো যোগ করা হয়নি", Toast.LENGTH_SHORT).show();
        } else if (e.category.equals("Online")) {
            openOnline(e.name);
        } else if (e.category.equals("VIP Zone")) {
            Toast.makeText(this, "VIP সদস্যতা Backend যুক্ত হলে চালু হবে", Toast.LENGTH_SHORT).show();
        } else if (e.category.equals("Notice")) {
            new android.app.AlertDialog.Builder(this).setTitle(e.name)
                .setMessage(e.desc).setPositiveButton("Close", null).show();
        } else if (e.category.equals("Profile")) {
            if (e.name.contains("Google")) showPage("Login");
            else if (e.name.equals("Saved Items")) showPage("Saved Items");
            else if (e.name.equals("Recent Activity")) showPage("Recent Activity");
            else if (e.name.equals("Sign Out")) {
                FirebaseAuth.getInstance().signOut();
                showPage("Home");
            } else Toast.makeText(this, e.desc, Toast.LENGTH_SHORT).show();
        } else if (e.category.equals("Admin Panel")) {
            Toast.makeText(this, "Owner verification ও Backend যুক্ত হলে চালু হবে", Toast.LENGTH_SHORT).show();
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
        catch (Exception e) { Toast.makeText(this, "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void buildHome() {
        FirebaseUser activeUser = FirebaseAuth.getInstance().getCurrentUser();
        String greetingName = activeUser != null && activeUser.getDisplayName() != null
            ? activeUser.getDisplayName() : "CREATOR";
        TextView welcome = text("WELCOME, " + greetingName.toUpperCase(Locale.ROOT),
            10, Color.rgb(255, 174, 193), true);
        welcome.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams welcomeParams = lp(-1, 24);
        welcomeParams.leftMargin = dp(4);
        welcomeParams.bottomMargin = dp(0);
        body.addView(welcome, welcomeParams);
        addAnimeHero();
        body.addView(text("YOUR DIGITAL LIBRARY", 11, WHITE, true));
        body.addView(text("স্বাগতম OVI X APP-এ", 12, MUTED, false));
        TextView exploreLibrary = text("EXPLORE LIBRARY", 12, Color.rgb(255,174,193), true);
        LinearLayout.LayoutParams exploreParams = lp(-1, 34); exploreParams.topMargin = dp(4); body.addView(exploreLibrary, exploreParams);
        // No fake LIVE badge on the home screen.
        addSearch("Search OVI X...");
        String[] names = {"Games", "Apps", "Chains", "Reels", "Community", "Messenger", "Groups", "Files", "Education", "Online", "VIP Zone", "Profile"};
        String[] icons = {"🎮", "▣", "◌", "▶", "◉", "✉", "▤", "📁", "🎓", "◎", "◆", "♙", "♡", "ⓘ"};
        for (int i=0; i<names.length; i+=3) {
            LinearLayout r = row();
            for (int j=i; j<Math.min(i+3, names.length); j++) {
                final String page = names[j].equals("Chains") ? "Groups" : names[j];
                final String tileLabel = names[j];
                LinearLayout tile = column();
                tile.setGravity(Gravity.CENTER);
                pad(tile, 4, 8, 4, 8);
                tile.setBackground(gradient(17, Color.rgb(58, 34, 51),
                    Color.rgb(20, 24, 36)));
                tile.setElevation(dp(4));
                TextView ic = text(icons[j], 25, WHITE, true);
                ic.setGravity(Gravity.CENTER);
                tile.addView(ic);
                TextView label = text(tileLabel.equals("VIP Zone") ? "VIP" : tileLabel, 11, WHITE, true);
                label.setGravity(Gravity.CENTER);
                tile.addView(label);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(73), 1);
                p.setMargins(dp(3), dp(2), dp(3), dp(2));
                r.addView(tile, p);
                tile.setOnClickListener(v -> {
                    animatePress(tile);
                    showPage(page);
                });
            }
            body.addView(r);
        }
        LinearLayout quickRow = row();
        String[] quickNames = {"Saved Items", "Support"};
        String[] quickIcons = {"♡", "ⓘ"};
        String[] quickDescriptions = {"সংরক্ষিত কনটেন্ট এখানে থাকবে", "Help and official links"};
        for (int q=0; q<quickNames.length; q++) {
            final String target = quickNames[q];
            LinearLayout quick = column(); quick.setGravity(Gravity.CENTER); pad(quick,8,9,8,9);
            quick.setBackground(gradient(17,Color.rgb(58,34,51),Color.rgb(20,24,36)));
            quick.addView(text(quickIcons[q],22,WHITE,true));
            TextView quickTitle=text(target,11,WHITE,true); quickTitle.setGravity(Gravity.CENTER); quick.addView(quickTitle);
            TextView quickDesc=text(quickDescriptions[q],8,MUTED,false); quickDesc.setGravity(Gravity.CENTER); quick.addView(quickDesc);
            LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(0,dp(76),1); qp.setMargins(dp(3),dp(2),dp(3),dp(2));
            quickRow.addView(quick,qp);
            quick.setOnClickListener(v->{animatePress(quick);showPage(target);});
        }
        body.addView(quickRow);
        section("Latest Notices", "Refresh", () -> showPage("Home"));
        loadNoticeCards();
        section("Published Games & Apps", "Games", () -> showPage("Games"));
        loadFirestoreEntries("content", "Games", 3);
        loadFirestoreEntries("content", "Apps", 3);
        banner("OVI X Support", "Official community, help and social links in one place",
                "OPEN", () -> showPage("Support"));
    }

    // Dedicated support page keeps external contact links away from the Home feed.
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
        TextView icon = text(iconText, 12, WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(111, 48, 73), Color.rgb(152, 76, 101), 24));
        LinearLayout.LayoutParams iconParams = lp(42, 42);
        iconParams.rightMargin = dp(11);
        item.addView(icon, iconParams);
        LinearLayout info = column();
        info.addView(text(title, 11, WHITE, true));
        info.addView(text(detail, 10, MUTED, false));
        item.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        TextView open = text("OPEN  ›", 10, Color.rgb(255, 174, 193), true);
        item.addView(open);
        item.setOnClickListener(v -> openUrl(url));
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(7);
        body.addView(item, params);
    }

    // OVI X Messenger: authenticated, private UID-to-UID text messaging.
    // OVI X Reels: vertical short-video feed with play, likes and native sharing.
    // Owner-published 24-hour Stories. Media must be hosted on an HTTPS URL.
    private void buildStories() {
        section("OVI X STORIES", "Refresh", () -> showPage("Stories"));
        body.addView(text("Stories • ছবি ও ভিডিও • ২৪ ঘণ্টা পর স্বয়ংক্রিয়ভাবে লুকানো হবে",10,MUTED,false));
        LinearLayout feed=column();
        body.addView(feed,lp(-1,-2));
        long cutoff=System.currentTimeMillis()-24L*60L*60L*1000L;
        FirebaseFirestore.getInstance().collection("content")
            .whereEqualTo("category","Stories").limit(50).get()
            .addOnSuccessListener(snapshot->{
                if(!"Stories".equals(currentPage)) return;
                int shown=0;
                ArrayList<com.google.firebase.firestore.DocumentSnapshot> docs=
                    new ArrayList<>(snapshot.getDocuments());
                java.util.Collections.sort(docs,(a,b)->Long.compare(
                    b.getLong("createdAt")==null?0:b.getLong("createdAt"),
                    a.getLong("createdAt")==null?0:a.getLong("createdAt")));
                for(com.google.firebase.firestore.DocumentSnapshot doc:docs) {
                    Long created=doc.getLong("createdAt");
                    if(created==null || created<cutoff) continue;
                    String title=doc.getString("title");
                    String description=doc.getString("description");
                    String url=doc.getString("url");
                    String imageUrl=doc.getString("imageUrl");
                    LinearLayout card=column(); pad(card,10,10,10,10);
                    card.setBackground(gradient(18,Color.rgb(35,27,42),Color.rgb(17,23,34)));
                    card.addView(text(title==null?"OVI X Story":title,14,WHITE,true));
                    boolean video=url!=null && url.startsWith("https://") &&
                        (url.toLowerCase(Locale.ROOT).contains(".mp4") ||
                         url.toLowerCase(Locale.ROOT).contains(".m3u8"));
                    if(video) {
                        VideoView player=new VideoView(this);
                        player.setBackground(shape(Color.BLACK,Color.rgb(130,74,97),14));
                        LinearLayout.LayoutParams vp=lp(-1,260); vp.topMargin=dp(8);
                        card.addView(player,vp);
                        MediaController controls=new MediaController(this);
                        controls.setAnchorView(player); player.setMediaController(controls);
                        player.setVideoURI(Uri.parse(url));
                        player.setOnPreparedListener(mp->mp.setLooping(true));
                        player.setOnErrorListener((mp,what,extra)->{
                            Toast.makeText(this,"Story ভিডিও চালানো যায়নি",Toast.LENGTH_SHORT).show();
                            return true;
                        });
                    } else {
                        String picture=(imageUrl!=null && imageUrl.startsWith("https://"))
                            ? imageUrl : ((url!=null && url.startsWith("https://"))?url:"");
                        if(!picture.isEmpty()) {
                            ImageView image=new ImageView(this);
                            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            image.setBackground(shape(Color.rgb(29,25,37),Color.rgb(130,74,97),14));
                            LinearLayout.LayoutParams ip=lp(-1,230); ip.topMargin=dp(8);
                            card.addView(image,ip);
                            loadCardImage(image,picture);
                            image.setOnClickListener(v->openUrl(picture));
                        } else {
                            card.addView(text("এই Story-তে কোনো ছবি বা ভিডিও লিংক নেই।",11,MUTED,false));
                        }
                    }
                    if(description!=null && !description.isEmpty()) {
                        TextView caption=text(description,11,MUTED,false);
                        LinearLayout.LayoutParams cp=lp(-1,-2); cp.topMargin=dp(7);
                        card.addView(caption,cp);
                    }
                    TextView time=text("Published "+android.text.format.DateUtils.getRelativeTimeSpanString(
                        created,System.currentTimeMillis(),android.text.format.DateUtils.MINUTE_IN_MILLIS),9,
                        Color.rgb(255,174,193),false);
                    LinearLayout.LayoutParams tp=lp(-1,-2); tp.topMargin=dp(6); card.addView(time,tp);
                    TextView shareStory=text("↗  SHARE STORY",10,WHITE,true);
                    shareStory.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams shareParams=lp(-1,34); shareParams.topMargin=dp(6);
                    card.addView(shareStory,shareParams);
                    shareStory.setOnClickListener(v->{
                        String shareText=(title==null?"OVI X Story":title)+
                            (description==null||description.isEmpty()?"":"\n"+description)+
                            (url!=null&&!url.isEmpty()?"\n"+url:(imageUrl!=null&&!imageUrl.isEmpty()?"\n"+imageUrl:""));
                        Intent intent=new Intent(Intent.ACTION_SEND); intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_TEXT,shareText);
                        startActivity(Intent.createChooser(intent,"Share OVI X Story"));
                    });
                    LinearLayout.LayoutParams cardp=lp(-1,-2); cardp.bottomMargin=dp(10);
                    feed.addView(card,cardp); shown++;
                }
                if(shown==0) feed.addView(text(
                    "গত ২৪ ঘণ্টায় কোনো Story প্রকাশ হয়নি। Owner Admin → Add Content থেকে Stories category-তে HTTPS ছবি/ভিডিও লিংক যোগ করতে হবে।",
                    12,MUTED,false));
            })
            .addOnFailureListener(e->{
                if("Stories".equals(currentPage)) feed.addView(text(
                    "Stories এখন পাওয়া যাচ্ছে না। কিছুক্ষণ পর আবার চেষ্টা করো।",11,MUTED,false));
            });
    }

    private void buildReels() {
        FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        section("OVI X REELS", "Refresh", () -> showPage("Reels"));
        body.addView(text("Short videos • Play • Like • Share",10,MUTED,false));
        LinearLayout feed=column(); body.addView(feed,lp(-1,-2));
        FirebaseFirestore.getInstance().collection("content")
            .whereEqualTo("category","Reels").limit(30).get()
            .addOnSuccessListener(snapshot->{
                if(!"Reels".equals(currentPage))return;
                if(snapshot.isEmpty()){
                    feed.addView(text("এখনো কোনো Reels প্রকাশ করা হয়নি। Owner Admin থেকে Reels category-তে অনুমতিপ্রাপ্ত ভিডিও লিংক যোগ করলে এখানে দেখা যাবে।",12,MUTED,false));
                    return;
                }
                int added=0;
                for(com.google.firebase.firestore.DocumentSnapshot doc:snapshot.getDocuments()){
                    String title=doc.getString("title"),caption=doc.getString("description"),url=doc.getString("url");
                    if(url==null||!url.startsWith("https://")||!(url.toLowerCase(Locale.ROOT).contains(".mp4")||url.toLowerCase(Locale.ROOT).contains(".m3u8")))continue;
                    LinearLayout card=column();pad(card,10,10,10,10);
                    card.setBackground(gradient(20,Color.rgb(35,27,42),Color.rgb(17,23,34)));
                    card.addView(text(title==null?"OVI X Reel":title,14,WHITE,true));
                    VideoView video=new VideoView(this);video.setBackground(shape(Color.BLACK,Color.rgb(105,70,88),15));
                    LinearLayout.LayoutParams vp=lp(-1,460);vp.topMargin=dp(8);card.addView(video,vp);
                    TextView captionView=text(caption==null?"":caption,11,MUTED,false);
                    LinearLayout.LayoutParams cap=lp(-1,-2);cap.topMargin=dp(7);card.addView(captionView,cap);
                    LinearLayout actions=row();
                    TextView like=text("♡  LIKE",11,Color.rgb(255,174,193),true);
                    TextView share=text("↗  SHARE",11,WHITE,true);
                    actions.addView(like,new LinearLayout.LayoutParams(0,dp(40),1));
                    actions.addView(share,new LinearLayout.LayoutParams(0,dp(40),1));
                    card.addView(actions);
                    MediaController controls=new MediaController(this);controls.setAnchorView(video);
                    video.setMediaController(controls);video.setVideoURI(Uri.parse(url));
                    video.setOnPreparedListener(mp->mp.setLooping(true));
                    video.setOnErrorListener((mp,what,extra)->{captionView.setText("ভিডিও চালানো যায়নি। ভিডিও লিংক পরীক্ষা করো।");return true;});
                    like.setOnClickListener(v->{
                        if(me==null){Toast.makeText(this,"Like করতে Login করো",Toast.LENGTH_SHORT).show();showPage("Login");return;}
                        String likeId=doc.getId()+"_"+me.getUid();
                        com.google.firebase.firestore.DocumentReference ref=FirebaseFirestore.getInstance().collection("reel_likes").document(likeId);
                        like.setEnabled(false);
                        ref.get().addOnSuccessListener(existing->{
                            if(existing.exists()) ref.delete().addOnSuccessListener(x->{like.setText("♡  LIKE");like.setEnabled(true);})
                                .addOnFailureListener(e->{like.setEnabled(true);Toast.makeText(this,"Like সরানো যায়নি",Toast.LENGTH_SHORT).show();});
                            else {Map<String,Object> data=new HashMap<>();data.put("reelId",doc.getId());data.put("userUid",me.getUid());data.put("createdAt",System.currentTimeMillis());
                                ref.set(data).addOnSuccessListener(x->{like.setText("♥  LIKED");like.setEnabled(true);})
                                    .addOnFailureListener(e->{like.setEnabled(true);Toast.makeText(this,"Like করা যায়নি",Toast.LENGTH_SHORT).show();});}
                        }).addOnFailureListener(e->{like.setEnabled(true);Toast.makeText(this,"Like status লোড হয়নি",Toast.LENGTH_SHORT).show();});
                    });
                    share.setOnClickListener(v->{Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_TEXT,(title==null?"OVI X Reel":title)+"\n"+url);startActivity(Intent.createChooser(send,"Share Reel"));});
                    if(me!=null) FirebaseFirestore.getInstance().collection("reel_likes")
                        .document(doc.getId()+"_"+me.getUid()).get()
                        .addOnSuccessListener(q->{if(q.exists())like.setText("♥  LIKED");});
                    LinearLayout.LayoutParams cp=lp(-1,-2);cp.bottomMargin=dp(12);feed.addView(card,cp);added++;
                }
                if(added==0)feed.addView(text("এখনো চালানোর মতো Reels ভিডিও নেই।",11,MUTED,false));
            }).addOnFailureListener(e->{if("Reels".equals(currentPage))feed.addView(text("Reels এখন পাওয়া যাচ্ছে না। কিছুক্ষণ পর আবার চেষ্টা করো।",11,MUTED,false));});
    }

    private void buildMessenger() {
        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        section("OVI X MESSENGER", "Refresh", () -> showPage("Messenger"));
        body.addView(text("ব্যক্তিগত মেসেজ পাঠাতে Google Account দিয়ে Login করো।", 11, MUTED, false));
        if (me == null || me.isAnonymous()) {
            body.addView(text("ব্যক্তিগত মেসেজ পাঠাতে Google Account দিয়ে Login করো।", 12, MUTED, false));
            TextView login = text("LOGIN NOW  ›", 12, WHITE, true);
            login.setGravity(Gravity.CENTER); login.setBackground(shape(PURPLE2, PURPLE, 16));
            body.addView(login, lp(-1, 42));
            login.setOnClickListener(v -> showPage("Login"));
            return;
        }
        TextView myId = text("তোমার User ID: " + me.getUid(), 10, MUTED, false);
        myId.setOnClickListener(v -> {
            android.content.ClipboardManager cm = (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("OVI X User ID", me.getUid()));
            Toast.makeText(this, "তোমার User ID কপি হয়েছে", Toast.LENGTH_SHORT).show();
        });
        body.addView(myId, lp(-1, 30));
        LinearLayout composer = column(); pad(composer, 12, 12, 12, 12);
        composer.setBackground(gradient(18, Color.rgb(34,30,45), Color.rgb(15,20,31)));
        EditText recipient = new EditText(this);
        recipient.setSingleLine(true); recipient.setTextColor(WHITE); recipient.setHintTextColor(MUTED);
        recipient.setHint("যাকে মেসেজ পাঠাবে তার User ID");
        recipient.setBackground(shape(Color.rgb(33,31,43), Color.rgb(130,74,97), 12));
        pad(recipient, 10, 6, 10, 6); composer.addView(recipient, lp(-1, 46));
        TextView findUsers = text("FIND OVI X USERS  ⌕", 10, Color.rgb(255,174,193), true);
        findUsers.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams findParams = lp(-1, 34);
        findParams.topMargin = dp(5);
        composer.addView(findUsers, findParams);
        findUsers.setOnClickListener(v -> openUserSearch(recipient));
        EditText message = new EditText(this);
        message.setTextColor(WHITE); message.setHintTextColor(MUTED);
        message.setHint("তোমার মেসেজ লিখো"); message.setMinLines(2); message.setMaxLines(4);
        message.setGravity(Gravity.TOP); message.setBackground(shape(Color.rgb(33,31,43), Color.rgb(130,74,97), 12));
        pad(message, 10, 8, 10, 8);
        LinearLayout.LayoutParams mp=lp(-1,86); mp.topMargin=dp(8); composer.addView(message,mp);
        TextView send=text("SEND MESSAGE  ›",12,WHITE,true); send.setGravity(Gravity.CENTER);
        send.setBackground(shape(PURPLE2,PURPLE,16));
        LinearLayout.LayoutParams sp=lp(-1,42); sp.topMargin=dp(8); composer.addView(send,sp);
        send.setOnClickListener(v -> {
            String to=recipient.getText().toString().trim();
            String bodyText=message.getText().toString().trim();
            if(to.length()<10 || to.equals(me.getUid()) || bodyText.isEmpty()) {
                Toast.makeText(this,"সঠিক অন্য User ID এবং মেসেজ লিখো",Toast.LENGTH_SHORT).show(); return;
            }
            if(bodyText.length()>2000) { Toast.makeText(this,"মেসেজ ২০০০ অক্ষরের মধ্যে রাখো",Toast.LENGTH_SHORT).show(); return; }
            send.setEnabled(false);
            Map<String,Object> data=new HashMap<>();
            ArrayList<String> members=new ArrayList<>(); members.add(me.getUid()); members.add(to);
            data.put("senderUid",me.getUid()); data.put("recipientUid",to);
            data.put("participants",members); data.put("text",bodyText);
            data.put("createdAt",System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("direct_messages").add(data)
                .addOnSuccessListener(ref -> { message.setText(""); send.setEnabled(true); Toast.makeText(this,"মেসেজ পাঠানো হয়েছে",Toast.LENGTH_SHORT).show(); })
                .addOnFailureListener(e -> { send.setEnabled(true); Toast.makeText(this,"মেসেজ পাঠানো যায়নি। Rules/Internet পরীক্ষা করো।",Toast.LENGTH_LONG).show(); });
        });
        LinearLayout.LayoutParams cpar=lp(-1,-2); cpar.bottomMargin=dp(14); body.addView(composer,cpar);
        section("RECENT MESSAGES", "Refresh", () -> showPage("Messenger"));
        LinearLayout messageFeed=column();
        body.addView(messageFeed,lp(-1,-2));
        directMessagesListener=FirebaseFirestore.getInstance().collection("direct_messages")
            .whereArrayContains("participants",me.getUid()).limit(50)
            .addSnapshotListener((snapshot,error)->{
                if(!"Messenger".equals(currentPage) || messageFeed.getParent()==null) return;
                messageFeed.removeAllViews();
                if(error!=null) { messageFeed.addView(text("Inbox এখন পাওয়া যাচ্ছে না। কিছুক্ষণ পর আবার চেষ্টা করো।",11,MUTED,false)); return; }
                if(snapshot==null || snapshot.isEmpty()) { messageFeed.addView(text("এখনো কোনো মেসেজ নেই। অন্য সদস্যের User ID দিয়ে প্রথম মেসেজ পাঠাও।",11,MUTED,false)); return; }
                ArrayList<com.google.firebase.firestore.DocumentSnapshot> docs=new ArrayList<>(snapshot.getDocuments());
                java.util.Collections.sort(docs,(a,b)->Long.compare(
                    b.getLong("createdAt")==null?0:b.getLong("createdAt"),
                    a.getLong("createdAt")==null?0:a.getLong("createdAt")));
                for(com.google.firebase.firestore.DocumentSnapshot doc:docs) {
                    String sender=doc.getString("senderUid"), receiver=doc.getString("recipientUid"), txt=doc.getString("text");
                    boolean mine=me.getUid().equals(sender);
                    String peer=mine?receiver:sender;
                    LinearLayout card=column(); pad(card,11,9,11,9);
                    card.setBackground(shape(Color.rgb(31,30,43),Color.rgb(91,54,77),14));
                    card.addView(text((mine?"তুমি → ":"থেকে ") + (peer==null?"Unknown":peer),10,Color.rgb(255,174,193),true));
                    TextView msg=text(txt==null?"":txt,12,WHITE,false);
                    LinearLayout.LayoutParams tx=lp(-1,-2); tx.topMargin=dp(5); card.addView(msg,tx);
                    LinearLayout.LayoutParams cardp=lp(-1,-2); cardp.bottomMargin=dp(7); messageFeed.addView(card,cardp);
                    card.setOnClickListener(v -> { recipient.setText(peer); message.requestFocus(); Toast.makeText(this,"উপরের ঘরে উত্তর লিখে পাঠাও",Toast.LENGTH_SHORT).show(); });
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
                Toast.makeText(this, "কমপক্ষে ২টি অক্ষর লিখো", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.getButton(-1).setEnabled(false);
            FirebaseFirestore.getInstance().collection("public_profiles")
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
                            recipient.setText(matches.get(which).getId());
                            Toast.makeText(this, "সদস্য নির্বাচন হয়েছে। এখন মেসেজ লিখে পাঠাও।",
                                Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton("বন্ধ", null).show();
                })
                .addOnFailureListener(error -> {
                    dialog.getButton(-1).setEnabled(true);
                    Toast.makeText(this, "সদস্য খোঁজা যায়নি। Rules ও Internet পরীক্ষা করো।",
                        Toast.LENGTH_LONG).show();
                });
        }));
        dialog.show();
    }

    // OVI X Groups: create/join private text rooms and chat with members.
    private void buildGroups() {
        FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        section("OVI X GROUPS", "Refresh", () -> showPage("Groups"));
        if(me==null || me.isAnonymous()) {
            body.addView(text("গ্রুপ তৈরি বা যোগ দিতে Login করো।",12,MUTED,false));
            TextView login=text("LOGIN NOW  ›",12,WHITE,true); login.setGravity(Gravity.CENTER);
            login.setBackground(shape(PURPLE2,PURPLE,16)); body.addView(login,lp(-1,42));
            login.setOnClickListener(v->showPage("Login")); return;
        }
        LinearLayout panel=column(); pad(panel,12,12,12,12);
        panel.setBackground(gradient(18,Color.rgb(34,30,45),Color.rgb(15,20,31)));
        EditText groupName=new EditText(this); groupName.setSingleLine(true);
        groupName.setTextColor(WHITE); groupName.setHintTextColor(MUTED); groupName.setHint("নতুন গ্রুপের নাম");
        groupName.setBackground(shape(Color.rgb(33,31,43),Color.rgb(130,74,97),12)); pad(groupName,10,6,10,6);
        panel.addView(groupName,lp(-1,44));
        TextView create=text("CREATE NEW GROUP  +",11,WHITE,true); create.setGravity(Gravity.CENTER);
        create.setBackground(shape(PURPLE2,PURPLE,15)); LinearLayout.LayoutParams cr=lp(-1,40); cr.topMargin=dp(7); panel.addView(create,cr);
        create.setOnClickListener(v->{
            String name=groupName.getText().toString().trim();
            if(name.isEmpty() || name.length()>50) { Toast.makeText(this,"গ্রুপের নাম ১-৫০ অক্ষরের মধ্যে লিখো",Toast.LENGTH_SHORT).show(); return; }
            create.setEnabled(false); Map<String,Object> data=new HashMap<>();
            ArrayList<String> members=new ArrayList<>(); members.add(me.getUid());
            data.put("name",name); data.put("ownerUid",me.getUid()); data.put("members",members); data.put("createdAt",System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("group_rooms").add(data)
                .addOnSuccessListener(ref->{activeGroupId=ref.getId();activeGroupName=name;showPage("Group Chat");})
                .addOnFailureListener(e->{create.setEnabled(true);Toast.makeText(this,"গ্রুপ তৈরি করা যায়নি। কিছুক্ষণ পর আবার চেষ্টা করো।",Toast.LENGTH_LONG).show();});
        });
        EditText invite=new EditText(this); invite.setSingleLine(true); invite.setTextColor(WHITE);
        invite.setHintTextColor(MUTED); invite.setHint("গ্রুপ ID দিয়ে Join করো");
        invite.setBackground(shape(Color.rgb(33,31,43),Color.rgb(130,74,97),12)); pad(invite,10,6,10,6);
        LinearLayout.LayoutParams ip=lp(-1,44); ip.topMargin=dp(12); panel.addView(invite,ip);
        TextView join=text("JOIN GROUP  ›",11,WHITE,true); join.setGravity(Gravity.CENTER);
        join.setBackground(shape(Color.rgb(128,61,88),PURPLE,15)); LinearLayout.LayoutParams jp=lp(-1,40); jp.topMargin=dp(7); panel.addView(join,jp);
        join.setOnClickListener(v->{
            String id=invite.getText().toString().trim();
            if(id.length()<10) { Toast.makeText(this,"সঠিক Group ID লিখো",Toast.LENGTH_SHORT).show(); return; }
            join.setEnabled(false);
            FirebaseFirestore.getInstance().collection("group_rooms").document(id).get()
                .addOnSuccessListener(doc->{
                    if(!doc.exists()) { join.setEnabled(true);Toast.makeText(this,"এই Group পাওয়া যায়নি",Toast.LENGTH_SHORT).show();return; }
                    FirebaseFirestore.getInstance().collection("group_rooms").document(id)
                        .update("members",com.google.firebase.firestore.FieldValue.arrayUnion(me.getUid()))
                        .addOnSuccessListener(done->{activeGroupId=id;String n=doc.getString("name");activeGroupName=n==null?"OVI X Group":n;showPage("Group Chat");})
                        .addOnFailureListener(e->{join.setEnabled(true);Toast.makeText(this,"গ্রুপে যোগ দেওয়া যায়নি। আমন্ত্রণের লিংকটি ঠিক আছে কি না দেখো।",Toast.LENGTH_LONG).show();});
                }).addOnFailureListener(e->{join.setEnabled(true);Toast.makeText(this,"Group খোলা যায়নি",Toast.LENGTH_SHORT).show();});
        });
        LinearLayout.LayoutParams pp=lp(-1,-2); pp.bottomMargin=dp(14); body.addView(panel,pp);
        section("YOUR GROUPS", "Reload", () -> showPage("Groups"));
        FirebaseFirestore.getInstance().collection("group_rooms")
            .whereArrayContains("members",me.getUid()).limit(40).get()
            .addOnSuccessListener(snapshot->{
                if(!"Groups".equals(currentPage))return;
                if(snapshot.isEmpty()){body.addView(text("এখনো কোনো গ্রুপে যোগ দাওনি।",11,MUTED,false));return;}
                for(com.google.firebase.firestore.DocumentSnapshot doc:snapshot.getDocuments()){
                    String name=doc.getString("name"); String id=doc.getId();
                    LinearLayout card=row(); pad(card,12,10,12,10);
                    card.setBackground(shape(Color.rgb(31,30,43),Color.rgb(91,54,77),14));
                    LinearLayout info=column(); info.addView(text(name==null?"OVI X Group":name,13,WHITE,true));
                    info.addView(text("Open group chat  •  "+id,9,MUTED,false));
                    card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
                    card.addView(text("›",22,Color.rgb(255,174,193),true));
                    LinearLayout.LayoutParams cp=lp(-1,-2);cp.bottomMargin=dp(7);body.addView(card,cp);
                    card.setOnClickListener(v->{activeGroupId=id;activeGroupName=name==null?"OVI X Group":name;showPage("Group Chat");});
                }
            }).addOnFailureListener(e->{if("Groups".equals(currentPage))body.addView(text("গ্রুপগুলো এখন পাওয়া যাচ্ছে না। কিছুক্ষণ পর আবার চেষ্টা করো।",11,MUTED,false));});
    }

    private void manageActiveGroup(FirebaseUser me) {
        if (me == null || activeGroupId.isEmpty()) return;
        com.google.firebase.firestore.DocumentReference ref =
            FirebaseFirestore.getInstance().collection("group_rooms").document(activeGroupId);
        ref.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) {
                Toast.makeText(this, "গ্রুপটি আর নেই", Toast.LENGTH_SHORT).show();
                showPage("Groups");
                return;
            }
            String owner = doc.getString("ownerUid");
            boolean isOwner = me.getUid().equals(owner);
            ArrayList<String> actions = new ArrayList<>();
            if (isOwner) {
                actions.add("গ্রুপের নাম পরিবর্তন");
                actions.add("সদস্যদের তালিকা / Remove Member");
            } else actions.add("এই গ্রুপ থেকে Leave");
            new android.app.AlertDialog.Builder(this)
                .setTitle("Group Management")
                .setItems(actions.toArray(new String[0]), (dialog, which) -> {
                    if (isOwner && which == 1) {
                        Object rawMembers = doc.get("members");
                        ArrayList<String> members = new ArrayList<>();
                        if (rawMembers instanceof List) {
                            for (Object item : (List<?>) rawMembers)
                                if (item instanceof String && !me.getUid().equals(item))
                                    members.add((String) item);
                        }
                        if (members.isEmpty()) {
                            Toast.makeText(this, "অন্য কোনো সদস্য নেই", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        new android.app.AlertDialog.Builder(this)
                            .setTitle("যে সদস্যকে Remove করবে")
                            .setItems(members.toArray(new String[0]), (d, index) -> {
                                String memberUid = members.get(index);
                                new android.app.AlertDialog.Builder(this)
                                    .setTitle("সদস্য Remove করবে?")
                                    .setMessage("এই সদস্য আর গ্রুপের মেসেজ দেখতে বা পাঠাতে পারবে না।")
                                    .setNegativeButton("Cancel", null)
                                    .setPositiveButton("Remove", (confirm, w) ->
                                        ref.update("members",
                                            com.google.firebase.firestore.FieldValue.arrayRemove(memberUid))
                                            .addOnSuccessListener(done -> {
                                                Toast.makeText(this, "সদস্য Remove হয়েছে", Toast.LENGTH_SHORT).show();
                                                showPage("Group Chat");
                                            })
                                            .addOnFailureListener(error -> Toast.makeText(this,
                                                "সদস্য Remove করা যায়নি। Firestore Rules পরীক্ষা করো।",
                                                Toast.LENGTH_LONG).show()))
                                    .show();
                            }).setNegativeButton("বন্ধ", null).show();
                    } else if (isOwner) {
                        EditText name = new EditText(this);
                        name.setSingleLine(true);
                        name.setText(doc.getString("name") == null ? activeGroupName : doc.getString("name"));
                        new android.app.AlertDialog.Builder(this)
                            .setTitle("নতুন গ্রুপের নাম")
                            .setView(name)
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Save", (d,w) -> {
                                String value = name.getText().toString().trim();
                                if (value.isEmpty() || value.length() > 50) {
                                    Toast.makeText(this, "নাম ১-৫০ অক্ষরের মধ্যে দাও", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                ref.update("name", value)
                                    .addOnSuccessListener(done -> {
                                        activeGroupName = value;
                                        Toast.makeText(this, "গ্রুপের নাম পরিবর্তন হয়েছে", Toast.LENGTH_SHORT).show();
                                        showPage("Group Chat");
                                    })
                                    .addOnFailureListener(error -> Toast.makeText(this,
                                        "নাম পরিবর্তন করা যায়নি। Firestore Rules পরীক্ষা করো।",
                                        Toast.LENGTH_LONG).show());
                            }).show();
                    } else {
                        new android.app.AlertDialog.Builder(this)
                            .setTitle("গ্রুপ Leave করবে?")
                            .setMessage("Leave করলে এই গ্রুপের মেসেজ আর দেখতে বা পাঠাতে পারবে না।")
                            .setNegativeButton("থাক", null)
                            .setPositiveButton("Leave", (d,w) ->
                                ref.update("members",
                                    com.google.firebase.firestore.FieldValue.arrayRemove(me.getUid()))
                                    .addOnSuccessListener(done -> {
                                        activeGroupId = "";
                                        activeGroupName = "";
                                        Toast.makeText(this, "গ্রুপ থেকে বের হয়েছো", Toast.LENGTH_SHORT).show();
                                        showPage("Groups");
                                    })
                                    .addOnFailureListener(error -> Toast.makeText(this,
                                        "Leave করা যায়নি। Firestore Rules পরীক্ষা করো।",
                                        Toast.LENGTH_LONG).show()))
                            .show();
                    }
                }).setNegativeButton("বন্ধ", null).show();
        }).addOnFailureListener(error -> Toast.makeText(this,
            "Group settings খোলা যায়নি", Toast.LENGTH_SHORT).show());
    }

    private void buildGroupChat() {
        FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        section(activeGroupName.isEmpty()?"GROUP CHAT":activeGroupName, "Manage", () -> manageActiveGroup(me));
        if(me==null || activeGroupId.isEmpty()){body.addView(text("গ্রুপ পাওয়া যায়নি।",12,MUTED,false));return;}
        TextView groupInfo=text("গ্রুপের সেটিংস ও সদস্যপদ Manage থেকে নিয়ন্ত্রণ করো।",10,MUTED,false);
        LinearLayout.LayoutParams gip=lp(-1,-2);gip.bottomMargin=dp(8);body.addView(groupInfo,gip);
        LinearLayout composer=column();pad(composer,10,10,10,10);
        composer.setBackground(gradient(17,Color.rgb(39,30,45),Color.rgb(17,21,33)));
        EditText input=new EditText(this);input.setTextColor(WHITE);input.setHintTextColor(MUTED);
        input.setHint("গ্রুপে মেসেজ লিখো");input.setMinLines(2);input.setMaxLines(4);input.setGravity(Gravity.TOP);
        input.setBackground(shape(Color.rgb(33,31,43),Color.rgb(130,74,97),12));pad(input,10,8,10,8);
        composer.addView(input,lp(-1,78));
        TextView send=text("SEND TO GROUP  ›",11,WHITE,true);send.setGravity(Gravity.CENTER);send.setBackground(shape(PURPLE2,PURPLE,15));
        LinearLayout.LayoutParams sp=lp(-1,40);sp.topMargin=dp(7);composer.addView(send,sp);
        send.setOnClickListener(v->{
            String msg=input.getText().toString().trim();
            if(msg.isEmpty()||msg.length()>1500){Toast.makeText(this,"মেসেজ ১-১৫০০ অক্ষরের মধ্যে লিখো",Toast.LENGTH_SHORT).show();return;}
            send.setEnabled(false);Map<String,Object> data=new HashMap<>();
            data.put("senderUid",me.getUid());data.put("senderName",me.getDisplayName()==null?"OVI X Member":me.getDisplayName());
            data.put("text",msg);data.put("createdAt",System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("group_rooms").document(activeGroupId).collection("messages").add(data)
                .addOnSuccessListener(ref->{input.setText("");send.setEnabled(true);})
                .addOnFailureListener(e->{send.setEnabled(true);Toast.makeText(this,"মেসেজ পাঠানো যায়নি।",Toast.LENGTH_SHORT).show();});
        });
        LinearLayout.LayoutParams cp=lp(-1,-2);cp.bottomMargin=dp(12);body.addView(composer,cp);
        section("GROUP MESSAGES","Refresh",()->showPage("Group Chat"));
        LinearLayout groupFeed=column();
        body.addView(groupFeed,lp(-1,-2));
        groupMessagesListener=FirebaseFirestore.getInstance().collection("group_rooms").document(activeGroupId)
            .collection("messages").orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(50)
            .addSnapshotListener((snapshot,error)->{
                if(!"Group Chat".equals(currentPage) || groupFeed.getParent()==null)return;
                groupFeed.removeAllViews();
                if(error!=null){groupFeed.addView(text("মেসেজগুলো এখন পাওয়া যাচ্ছে না। আবার চেষ্টা করো।",11,MUTED,false));return;}
                if(snapshot==null || snapshot.isEmpty()){groupFeed.addView(text("এই গ্রুপে এখনো কোনো মেসেজ নেই।",11,MUTED,false));return;}
                for(com.google.firebase.firestore.DocumentSnapshot doc:snapshot.getDocuments()){
                    LinearLayout card=column();pad(card,10,8,10,8);card.setBackground(shape(Color.rgb(31,30,43),Color.rgb(99,54,75),13));
                    String author=doc.getString("senderName"),msg=doc.getString("text");
                    card.addView(text(author==null?"OVI X Member":author,10,Color.rgb(255,174,193),true));
                    TextView bodyText=text(msg==null?"":msg,12,WHITE,false);LinearLayout.LayoutParams bp=lp(-1,-2);bp.topMargin=dp(4);card.addView(bodyText,bp);
                    LinearLayout.LayoutParams cardp=lp(-1,-2);cardp.bottomMargin=dp(6);groupFeed.addView(card,cardp);
                }
            });
    }

    // OVI X Community: real Firestore text posts, likes and comments.
    private void buildCommunity() {
        section("OVI X COMMUNITY", "Refresh", () -> showPage("Community"));
        TextView intro = text("নিজের পোস্ট শেয়ার করো, অন্যদের পোস্টে মতামত দাও।", 11, MUTED, false);
        LinearLayout.LayoutParams ip = lp(-1, -2); ip.bottomMargin = dp(10); body.addView(intro, ip);

        LinearLayout composer = column();
        pad(composer, 12, 12, 12, 12);
        composer.setBackground(gradient(18, Color.rgb(34,30,45), Color.rgb(15,20,31)));
        EditText postInput = new EditText(this);
        postInput.setTextColor(WHITE); postInput.setHintTextColor(MUTED);
        postInput.setHint("আজ কী শেয়ার করতে চাও?");
        postInput.setMinLines(2); postInput.setMaxLines(5);
        postInput.setGravity(Gravity.TOP);
        postInput.setBackground(shape(Color.rgb(33,31,43), Color.rgb(130,74,97), 12));
        pad(postInput, 10, 8, 10, 8);
        composer.addView(postInput, lp(-1, 104));
        TextView publish = text("POST  ›", 12, WHITE, true);
        publish.setGravity(Gravity.CENTER);
        publish.setBackground(shape(PURPLE2, PURPLE, 16));
        LinearLayout.LayoutParams pp = lp(-1, 40); pp.topMargin = dp(8);
        composer.addView(publish, pp);
        publish.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            String message = postInput.getText().toString().trim();
            if (user == null || message.isEmpty()) {
                Toast.makeText(this, user == null ? "পোস্ট করতে Login করো" : "আগে কিছু লিখো", Toast.LENGTH_SHORT).show();
                return;
            }
            if (message.length() > 1000) {
                Toast.makeText(this, "পোস্ট ১০০০ অক্ষরের মধ্যে রাখো", Toast.LENGTH_SHORT).show();
                return;
            }
            publish.setEnabled(false);
            Map<String,Object> data = new HashMap<>();
            data.put("uid", user.getUid());
            data.put("authorName", user.getDisplayName() == null ? "OVI X Member" : user.getDisplayName());
            data.put("text", message);
            data.put("createdAt", System.currentTimeMillis());
            data.put("likedBy", new ArrayList<String>());
            FirebaseFirestore.getInstance().collection("community_posts").add(data)
                .addOnSuccessListener(ref -> {
                    if (!"Community".equals(currentPage)) return;
                    postInput.setText("");
                    Toast.makeText(this, "পোস্ট প্রকাশ হয়েছে", Toast.LENGTH_SHORT).show();
                    showPage("Community");
                })
                .addOnFailureListener(e -> {
                    publish.setEnabled(true);
                    Toast.makeText(this, "পোস্ট প্রকাশ করা যায়নি। আবার চেষ্টা করো", Toast.LENGTH_LONG).show();
                });
        });
        LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(14); body.addView(composer, cp);

        TextView feedTitle = text("LATEST POSTS", 13, WHITE, true);
        LinearLayout.LayoutParams fp = lp(-1, 34); body.addView(feedTitle, fp);
        FirebaseFirestore.getInstance().collection("community_posts")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(30).get()
            .addOnSuccessListener(snapshot -> {
                if (!"Community".equals(currentPage)) return;
                if (snapshot.isEmpty()) {
                    body.addView(text("এখনো কোনো পোস্ট নেই। প্রথম পোস্টটি তুমি করো!", 12, MUTED, false));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String author = doc.getString("authorName");
                    String message = doc.getString("text");
                    String uid = doc.getString("uid");
                    if (message == null) continue;
                    Object rawLikes = doc.get("likedBy");
                    ArrayList<String> likedBy = new ArrayList<>();
                    if (rawLikes instanceof java.util.List) {
                        for (Object item : (java.util.List<?>)rawLikes) if (item instanceof String) likedBy.add((String)item);
                    }
                    addCommunityPost(doc.getId(), author == null ? "OVI X Member" : author,
                        message, uid == null ? "" : uid, likedBy);
                }
            })
            .addOnFailureListener(e -> {
                if ("Community".equals(currentPage))
                    body.addView(text("পোস্টগুলো এখন পাওয়া যাচ্ছে না। আবার চেষ্টা করো।", 11, MUTED, false));
            });
    }

    private void addCommunityPost(String postId, String author, String message,
            String ownerUid, ArrayList<String> likedBy) {
        LinearLayout card = column();
        pad(card, 12, 11, 12, 11);
        card.setBackground(gradient(17, Color.rgb(37,31,46), Color.rgb(17,21,33)));
        LinearLayout authorRow = row();
        TextView avatar = text(author == null || author.trim().isEmpty()
            ? "O" : author.trim().substring(0, 1).toUpperCase(Locale.ROOT),
            12, WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(Color.rgb(105, 42, 72), Color.rgb(225, 58, 122), 24));
        LinearLayout.LayoutParams avatarParams = lp(34, 34);
        avatarParams.rightMargin = dp(9);
        authorRow.addView(avatar, avatarParams);
        TextView name = text(author, 12, Color.rgb(255,218,226), true);
        authorRow.addView(name, new LinearLayout.LayoutParams(0, dp(34), 1));
        FirebaseUser viewer = FirebaseAuth.getInstance().getCurrentUser();
        if (viewer != null && !ownerUid.isEmpty() && !viewer.getUid().equals(ownerUid)) {
            String followId = viewer.getUid() + "_" + ownerUid;
            TextView follow = text("FOLLOW", 10, WHITE, true);
            follow.setGravity(Gravity.CENTER);
            follow.setPadding(dp(12), 0, dp(12), 0);
            follow.setBackground(shape(PURPLE2, PURPLE, 14));
            authorRow.addView(follow, lp(-2, 30));
            com.google.firebase.firestore.DocumentReference followRef =
                FirebaseFirestore.getInstance().collection("community_follows").document(followId);
            followRef.get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) follow.setText("FOLLOWING");
            });
            follow.setOnClickListener(v -> {
                FirebaseUser active = FirebaseAuth.getInstance().getCurrentUser();
                if (active == null) {
                    Toast.makeText(this, "Follow করতে Login করো", Toast.LENGTH_SHORT).show();
                    return;
                }
                follow.setEnabled(false);
                followRef.get().addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        followRef.delete().addOnSuccessListener(done -> {
                            follow.setText("FOLLOW");
                            follow.setEnabled(true);
                        }).addOnFailureListener(err -> {
                            follow.setEnabled(true);
                            Toast.makeText(this, "Unfollow হয়নি", Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        Map<String,Object> edge = new HashMap<>();
                        edge.put("followerUid", active.getUid());
                        edge.put("targetUid", ownerUid);
                        edge.put("createdAt", System.currentTimeMillis());
                        followRef.set(edge).addOnSuccessListener(done -> {
                            follow.setText("FOLLOWING");
                            follow.setEnabled(true);
                        }).addOnFailureListener(err -> {
                            follow.setEnabled(true);
                            Toast.makeText(this, "Follow করা যায়নি। আবার চেষ্টা করো", Toast.LENGTH_LONG).show();
                        });
                    }
                }).addOnFailureListener(err -> {
                    follow.setEnabled(true);
                    Toast.makeText(this, "Follow status লোড হয়নি", Toast.LENGTH_SHORT).show();
                });
            });
        }
        if (viewer != null && (viewer.getUid().equals(ownerUid) || isOwnerAccount())) {
            TextView removePost = text("DELETE", 9, MUTED, true);
            removePost.setPadding(dp(8), 0, dp(4), 0);
            authorRow.addView(removePost);
            removePost.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                .setTitle("পোস্ট মুছবে?")
                .setMessage("এই পোস্ট ও এর মন্তব্য মুছে ফেলা হবে না; শুধু পোস্টটি সরানো হবে।")
                .setNegativeButton("না", null)
                .setPositiveButton("মুছো", (d, w) ->
                    FirebaseFirestore.getInstance().collection("community_posts").document(postId).delete()
                        .addOnSuccessListener(done -> {
                            Toast.makeText(this, "পোস্ট মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show();
                            showPage("Community");
                        })
                        .addOnFailureListener(error -> Toast.makeText(this,
                            "পোস্ট মুছতে পারিনি", Toast.LENGTH_SHORT).show()))
                .show());
        }
        card.addView(authorRow);
        TextView content = text(message, 13, WHITE, false);
        content.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams mp = lp(-1, -2); mp.topMargin = dp(8); mp.bottomMargin = dp(10);
        card.addView(content, mp);
        LinearLayout actions = row();
        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        String myUid = current == null ? "" : current.getUid();
        boolean alreadyLiked = likedBy.contains(myUid);
        TextView like = text((alreadyLiked ? "♥  " : "♡  ") + likedBy.size() + " Like", 11,
            alreadyLiked ? Color.rgb(255,130,190) : WHITE, true);
        TextView comment = text("  Comment  ›", 11, WHITE, true);
        TextView share = text("  ↗ Share", 11, WHITE, true);
        actions.addView(like, new LinearLayout.LayoutParams(0, dp(34), 1));
        actions.addView(comment);
        actions.addView(share);
        card.addView(actions);
        like.setOnClickListener(v -> {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            if (u == null) { Toast.makeText(this, "Like দিতে Login করো", Toast.LENGTH_SHORT).show(); return; }
            com.google.firebase.firestore.FieldValue change = likedBy.contains(u.getUid())
                ? com.google.firebase.firestore.FieldValue.arrayRemove(u.getUid())
                : com.google.firebase.firestore.FieldValue.arrayUnion(u.getUid());
            FirebaseFirestore.getInstance().collection("community_posts").document(postId)
                .update("likedBy", change)
                .addOnSuccessListener(x -> showPage("Community"))
                .addOnFailureListener(e -> Toast.makeText(this, "Like করা যায়নি। আবার চেষ্টা করো", Toast.LENGTH_SHORT).show());
        });
        comment.setOnClickListener(v -> openCommunityComments(postId));
        share.setOnClickListener(v -> {
            String shareText=author+" on OVI X:\n"+message;
            Intent intent=new Intent(Intent.ACTION_SEND); intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT,shareText);
            startActivity(Intent.createChooser(intent,"Share OVI X Post"));
        });
        LinearLayout.LayoutParams p = lp(-1, -2); p.bottomMargin = dp(9);
        body.addView(card, p);
    }

    private void openCommunityComments(String postId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        LinearLayout root = column();
        pad(root, 10, 8, 10, 4);
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = column();
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, dp(300)));
        EditText input = new EditText(this);
        input.setHint("তোমার মন্তব্য লিখো (সর্বোচ্চ ৫০০ অক্ষর)");
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);
        input.setMaxLines(3);
        input.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams ip = lp(-1, 72);
        ip.topMargin = dp(8);
        root.addView(input, ip);
        com.google.firebase.firestore.CollectionReference comments =
            FirebaseFirestore.getInstance().collection("community_posts")
                .document(postId).collection("comments");
        comments.orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50).get().addOnSuccessListener(snapshot -> {
                if (!list.isAttachedToWindow()) return;
                list.removeAllViews();
                if (snapshot.isEmpty()) {
                    list.addView(text("এখনো কোনো মন্তব্য নেই। প্রথম মন্তব্যটি করো।", 11, MUTED, false));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String author = doc.getString("authorName");
                    String message = doc.getString("text");
                    String uid = doc.getString("uid");
                    LinearLayout card = column();
                    pad(card, 9, 8, 9, 8);
                    card.setBackground(shape(Color.rgb(31, 30, 43), Color.rgb(82, 54, 73), 12));
                    LinearLayout header = row();
                    header.addView(text(author == null ? "OVI X Member" : author, 10,
                        Color.rgb(255, 174, 193), true), new LinearLayout.LayoutParams(0, dp(28), 1));
                    if (user != null && (user.getUid().equals(uid) || isOwnerAccount())) {
                        TextView remove = text("DELETE", 9, MUTED, true);
                        header.addView(remove);
                        remove.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                            .setTitle("মন্তব্য মুছবে?")
                            .setNegativeButton("না", null)
                            .setPositiveButton("মুছো", (d, w) -> comments.document(doc.getId()).delete()
                                .addOnSuccessListener(done -> {
                                    list.removeView(card);
                                    Toast.makeText(this, "মন্তব্য মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show();
                                }).addOnFailureListener(err -> Toast.makeText(this,
                                    "মন্তব্য মুছতে পারিনি", Toast.LENGTH_SHORT).show()))
                            .show());
                    }
                    card.addView(header);
                    card.addView(text(message == null ? "" : message, 12, WHITE, false));
                    LinearLayout.LayoutParams cp = lp(-1, -2);
                    cp.bottomMargin = dp(6);
                    list.addView(card, cp);
                }
            }).addOnFailureListener(error -> list.addView(text(
                "মন্তব্যগুলো এখন পাওয়া যাচ্ছে না। আবার চেষ্টা করো।", 11, MUTED, false)));
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setTitle("POST COMMENTS")
            .setView(root)
            .setNegativeButton("বন্ধ", null)
            .setPositiveButton("SEND", null)
            .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(-1).setOnClickListener(v -> {
            FirebaseUser active = FirebaseAuth.getInstance().getCurrentUser();
            String message = input.getText().toString().trim();
            if (active == null || active.isAnonymous()) {
                Toast.makeText(this, "মন্তব্য করতে Login করো", Toast.LENGTH_SHORT).show();
                return;
            }
            if (message.isEmpty() || message.length() > 500) {
                Toast.makeText(this, "মন্তব্য ১-৫০০ অক্ষরের মধ্যে লিখো", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String,Object> data = new HashMap<>();
            data.put("uid", active.getUid());
            data.put("authorName", active.getDisplayName() == null ? "OVI X Member" : active.getDisplayName());
            data.put("text", message);
            data.put("createdAt", System.currentTimeMillis());
            dialog.getButton(-1).setEnabled(false);
            comments.add(data).addOnSuccessListener(ref -> {
                input.setText("");
                dialog.getButton(-1).setEnabled(true);
                Toast.makeText(this, "মন্তব্য প্রকাশ হয়েছে", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                showPage("Community");
            }).addOnFailureListener(error -> {
                dialog.getButton(-1).setEnabled(true);
                Toast.makeText(this, "মন্তব্য প্রকাশ করা যায়নি। আবার চেষ্টা করো", Toast.LENGTH_LONG).show();
            });
        }));
        dialog.show();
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
                if (!currentPage.equals("Home") && !currentPage.equals(category)) return;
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
                if (currentPage.equals("Home") || currentPage.equals(category))
                    Toast.makeText(this, category+" লোড করা যায়নি", Toast.LENGTH_SHORT).show();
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
        }
        loadFirestoreEntries("content", type, 100);
    }

    private void buildFiles() {
        addSearch("Search files...");
        banner("YOUR DIGITAL LIBRARY", "প্রয়োজনীয় ফাইল, ভিডিও, ছবি ও তথ্য খুঁজে নাও", "REFRESH",
                () -> showPage("Files"));
        FirebaseFirestore.getInstance().collection("files")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100).get()
            .addOnSuccessListener(snapshot -> {
                if (!currentPage.equals("Files")) return;
                if (snapshot.isEmpty()) {
                    body.addView(text("এখনো কোনো ফাইল প্রকাশ করা হয়নি।", 13, MUTED, false));
                    return;
                }
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                    String title=doc.getString("title");
                    String desc=doc.getString("description");
                    String type=doc.getString("type");
                    String url=doc.getString("downloadUrl");
                    if (title == null || title.trim().isEmpty()) continue;
                    addCard(new Entry(title, (type == null ? "File" : type) +
                        (desc == null || desc.isEmpty() ? "" : " • "+desc), "",
                        "Files", type == null ? "All" : type.toUpperCase(Locale.ROOT),
                        "↓", url), "OPEN");
                }
            })
            .addOnFailureListener(e -> {
                if (currentPage.equals("Files"))
                    body.addView(text("ফাইল লোড করা যায়নি। পরে আবার চেষ্টা করো।", 12, MUTED, false));
            });
    }

    private void buildEducation() {
        addSearch("Search study...");
        banner("EDUCATION", "Admission Guide • University Info • Books • Class Notes • Question Papers • Study Tips",
                "REFRESH", () -> showPage("Education"));
        loadFirestoreEntries("content", "Education", 100);
    }

    private void buildOnline() {
        addSearch("Search online tools...");
        banner("OVI X WEB HUB", "আসল সার্ভিসের অফিসিয়াল ওয়েবসাইট সরাসরি খোলো", "GOOGLE SEARCH", () -> openUrl("https://www.google.com"));
        section("VIDEO & SOCIAL", "", null);
        addWebEntry("YouTube", "ভিডিও দেখা ও creator content", "https://www.youtube.com", "Online");
        addWebEntry("TikTok", "Short videos and creators", "https://www.tiktok.com", "Online");
        addWebEntry("Instagram", "Photos, Reels and messages", "https://www.instagram.com", "Online");
        addWebEntry("Discord", "Communities, servers and voice", "https://discord.com/app", "Online");
        addWebEntry("Telegram", "Chats, groups and channels", "https://web.telegram.org", "Online");
        section("CREATE & LEARN", "", null);
        addWebEntry("CapCut", "Video editing", "https://www.capcut.com", "Online");
        addWebEntry("Canva", "Graphics, posters and designs", "https://www.canva.com", "Online");
        addWebEntry("Microsoft Copilot", "AI assistant and writing", "https://copilot.microsoft.com", "Online");
        addWebEntry("Notion", "Notes and workspace", "https://www.notion.so", "Online");
        addWebEntry("Trello", "Tasks and project boards", "https://trello.com", "Online");
        addWebEntry("Duolingo", "Language learning", "https://www.duolingo.com", "Online");
        section("MUSIC, GAMES & SHOPPING", "", null);
        addWebEntry("Spotify", "Music and podcasts", "https://open.spotify.com", "Online");
        addWebEntry("Netflix", "Movies and series", "https://www.netflix.com", "Online");
        addWebEntry("Steam", "PC games and community", "https://store.steampowered.com", "Online");
        addWebEntry("Epic Games", "PC games store", "https://store.epicgames.com", "Online");
        addWebEntry("Amazon", "Online shopping", "https://www.amazon.com", "Online");
        addWebEntry("AliExpress", "Online marketplace", "https://www.aliexpress.com", "Online");
        addWebEntry("Uber", "Ride and delivery services", "https://www.uber.com", "Online");
        addWebEntry("Grab", "Transport and delivery services", "https://www.grab.com", "Online");
        section("GOOGLE TOOLS", "", null);
        addWebEntry("Google Search", "Search the web", "https://www.google.com", "Online");
        addWebEntry("Google Translate", "Translate languages", "https://translate.google.com", "Online");
        addWebEntry("Google Drive", "Cloud files and documents", "https://drive.google.com", "Online");
        addWebEntry("Google Maps", "Maps and directions", "https://maps.google.com", "Online");
    }

    private void buildVip() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        banner("OVI X MEMBERSHIP", "তোমার অ্যাকাউন্টের বর্তমান সদস্যপদ এখানে দেখা যাবে।",
            user == null || user.isAnonymous() ? "LOGIN" : "REFRESH",
            () -> showPage(user == null || user.isAnonymous() ? "Login" : "VIP Zone"));
        if (user == null || user.isAnonymous()) {
            body.addView(text("সদস্যপদের তথ্য দেখতে Google Account দিয়ে Login করো।",
                12, MUTED, false));
            return;
        }
        LinearLayout card = column();
        pad(card, 15, 15, 15, 15);
        card.setBackground(gradient(19, Color.rgb(40,30,47), Color.rgb(17,21,33)));
        card.addView(text("ACCOUNT MEMBERSHIP", 10, Color.rgb(255,174,193), true));
        TextView tier = text("তথ্য লোড হচ্ছে...", 20, WHITE, true);
        LinearLayout.LayoutParams tp = lp(-1, 46);
        tp.topMargin = dp(5);
        card.addView(tier, tp);
        card.addView(text("Account: " + (user.getDisplayName() == null
            ? "OVI X Member" : user.getDisplayName()), 11, MUTED, false));
        body.addView(card, lp(-1, -2));
        FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
            .addOnSuccessListener(doc -> {
                if (!"VIP Zone".equals(currentPage)) return;
                String membership = doc.getString("membershipTier");
                if (membership == null || membership.trim().isEmpty()) membership = "FREE MEMBER";
                tier.setText(membership.toUpperCase(Locale.ROOT));
            })
            .addOnFailureListener(error -> {
                if ("VIP Zone".equals(currentPage)) tier.setText("MEMBERSHIP STATUS UNAVAILABLE");
            });
        body.addView(text("সদস্যপদের সুবিধা বা VIP অ্যাক্সেস সক্রিয় হলে এই স্ট্যাটাস অ্যাকাউন্টের তথ্য থেকে আপডেট হবে। এখানে কোনো ভুয়া পেমেন্ট বা সদস্যপদ দেখানো হয় না।",
            11, MUTED, false));
    }

    private void buildProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        LinearLayout avatarBox = column();
        avatarBox.setGravity(Gravity.CENTER);

        profileAvatarView = new ImageView(this);
        profileAvatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        profileAvatarView.setBackground(shape(PANEL2, PURPLE, 70));
        profileAvatarView.setClipToOutline(true);
        String localPhoto=localPrefs().getString("profile_photo_uri","");
        if(!localPhoto.isEmpty()) {
            try { profileAvatarView.setImageURI(Uri.parse(localPhoto)); }
            catch(Exception ignored) { profileAvatarView.setImageResource(android.R.drawable.ic_menu_myplaces); }
        } else if (user != null && user.getPhotoUrl() != null) {
            loadProfileImage(user.getPhotoUrl().toString());
        } else {
            profileAvatarView.setImageResource(android.R.drawable.ic_menu_myplaces);
        }
        avatarBox.addView(profileAvatarView, lp(112, 112));


        String initialName = user == null ? "Guest Account" :
            (user.getDisplayName() == null ? "OVI X User" : user.getDisplayName());

        profileNameView = text(initialName, 17, WHITE, true);
        profileNameView.setGravity(Gravity.CENTER);
        avatarBox.addView(profileNameView);

        profileIdView = text(user == null ? "ID: Not logged in" :
            "ID: " + user.getUid(), 10, MUTED, false);
        profileIdView.setGravity(Gravity.CENTER);
        profileIdView.setTextIsSelectable(true);
        avatarBox.addView(profileIdView);

        body.addView(avatarBox);
        space(12);

        if (user != null && !user.isAnonymous()) {
            banner("Edit Profile Name", "নিজের পছন্দের নাম সেট করো",
                "EDIT NAME", () -> editProfileName());
            banner("Member Discovery", "চাইলে অন্য OVI X সদস্যরা তোমার নাম দিয়ে খুঁজে পাবে",
                "MANAGE", () -> managePublicProfile(user));
            loadSavedProfile(user);
        } else {
            banner("Login with Google", "প্রোফাইল কাস্টমাইজ করতে Google Login করো",
                "LOGIN  ›", () -> showPage("Login"));
        }

        section("MY ACCOUNT", "", null);
        addCard(new Entry("Google Account", "Account sign-in and profile", "", "Profile", "All", "G"), "›");
        addCard(new Entry("Saved Items", "Your bookmarked content", "", "Profile", "All", "♡"), "›");
        addCard(new Entry("Recent Activity", "Files opened or downloaded", "", "Profile", "All", "↓"), "›");
        addCard(new Entry("App Version", "OVI X • Version 1.0", "", "Profile", "All", "ⓘ"), "›");
        if (user != null && !user.isAnonymous()) {
            banner("Profile Photo", "ডিভাইস থেকে নিজের ছবি বেছে নাও", "CHOOSE PHOTO",
                () -> chooseProfilePhoto());
        }
        addCard(new Entry("Sign Out", "Sign out of this account", "", "Profile", "All", "↪"), "›");
        if (user != null) {
            TextView signOut = text("SIGN OUT", 12, WHITE, true);
            signOut.setGravity(Gravity.CENTER);
            signOut.setBackground(shape(PANEL2, PURPLE, 16));
            LinearLayout.LayoutParams outp = lp(-1, 44);
            outp.topMargin = dp(10);
            body.addView(signOut, outp);
            signOut.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                .setTitle("Sign out?")
                .setMessage("এই ডিভাইস থেকে OVI X account sign out হবে।")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Sign out", (d,w) -> {
                    FirebaseAuth.getInstance().signOut();
                    GoogleSignIn.getClient(this, new GoogleSignInOptions.Builder(
                        GoogleSignInOptions.DEFAULT_SIGN_IN).build()).signOut();
                    showPage("Home");
                }).show());
        }
    }

    private void editProfileName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            Toast.makeText(this, "আগে Google Login করো", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(profileNameView.getText().toString());

        new android.app.AlertDialog.Builder(this)
            .setTitle("তোমার Profile Name")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty() || name.length() > 30) {
                    Toast.makeText(this, "নাম ১ থেকে ৩০ অক্ষরের মধ্যে দাও",
                        Toast.LENGTH_LONG).show();
                    return;
                }

                Map<String, Object> data = new HashMap<>();
                data.put("displayName", name);
                data.put("updatedAt", System.currentTimeMillis());

                FirebaseFirestore.getInstance().collection("users")
                    .document(user.getUid()).set(data,
                        com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener(v -> {
                        profileNameView.setText(name);
                        syncPublicProfile(user, name);
                        com.google.firebase.auth.UserProfileChangeRequest request =
                            new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                .setDisplayName(name).build();
                        user.updateProfile(request);
                        Toast.makeText(this, "Profile Name Saved",
                            Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                        "সংরক্ষণ করা যায়নি। আবার চেষ্টা করো",
                        Toast.LENGTH_LONG).show());
            }).show();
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

                String name = doc.getString("displayName");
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
        ref.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;
            Map<String, Object> publicData = new HashMap<>();
            publicData.put("displayName", displayName.trim());
            publicData.put("updatedAt", System.currentTimeMillis());
            ref.set(publicData, com.google.firebase.firestore.SetOptions.merge());
        });
    }

    private void managePublicProfile(FirebaseUser user) {
        if (user == null || user.isAnonymous()) return;
        com.google.firebase.firestore.DocumentReference ref =
            FirebaseFirestore.getInstance().collection("public_profiles").document(user.getUid());
        ref.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Member Discovery চালু আছে")
                    .setMessage("তোমার OVI X display name সদস্য খোঁজার তালিকায় দেখা যাচ্ছে। বন্ধ করলে নতুন করে আর খুঁজে পাওয়া যাবে না।")
                    .setNegativeButton("ফিরে যাও", null)
                    .setPositiveButton("বন্ধ করো", (d, w) -> ref.delete()
                        .addOnSuccessListener(done -> Toast.makeText(this,
                            "Member Discovery বন্ধ হয়েছে", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(error -> Toast.makeText(this,
                            "পরিবর্তন করা যায়নি", Toast.LENGTH_SHORT).show()))
                    .show();
            } else {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Member Discovery চালু করবে?")
                    .setMessage("চালু করলে শুধু তোমার OVI X display name অন্য সাইন-ইন করা সদস্যরা খুঁজতে পারবে। ইমেইল বা ছবি প্রকাশ হবে না।")
                    .setNegativeButton("এখন নয়", null)
                    .setPositiveButton("চালু করো", (d, w) -> {
                        String name = user.getDisplayName() == null ? "OVI X User" : user.getDisplayName();
                        Map<String, Object> publicData = new HashMap<>();
                        publicData.put("displayName", name);
                        publicData.put("updatedAt", System.currentTimeMillis());
                        ref.set(publicData)
                            .addOnSuccessListener(done -> Toast.makeText(this,
                                "Member Discovery চালু হয়েছে", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(error -> Toast.makeText(this,
                                "চালু করা যায়নি। Rules পরীক্ষা করো।", Toast.LENGTH_LONG).show());
                    }).show();
            }
        }).addOnFailureListener(error -> Toast.makeText(this,
            "Member Discovery status পাওয়া যায়নি", Toast.LENGTH_SHORT).show());
    }

    private SharedPreferences localPrefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private String entryKey(Entry e) {
        return e.category + "|" + e.name + "|" + (e.targetUrl == null ? "" : e.targetUrl);
    }

    private JSONArray readArray(String key) {
        try { return new JSONArray(localPrefs().getString(key, "[]")); }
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
        localPrefs().edit().putString("saved",next.toString()).apply();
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
        localPrefs().edit().putString("history",next.toString()).apply();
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
                    localPrefs().edit().putString(key,"[]").apply();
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
                Toast.makeText(this,"নিরাপদ HTTPS download link নেই",Toast.LENGTH_LONG).show();
                return;
            }
            DownloadManager.Request request=new DownloadManager.Request(Uri.parse(e.targetUrl));
            request.setTitle(e.name);
            request.setDescription("Downloading from OVI X");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                Uri.parse(e.targetUrl).getLastPathSegment()==null?"ovix_download":Uri.parse(e.targetUrl).getLastPathSegment());
            DownloadManager manager=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
            if(manager==null) throw new IllegalStateException("Download service unavailable");
            manager.enqueue(request);
            Toast.makeText(this,"Download শুরু হয়েছে। Notification দেখো।",Toast.LENGTH_LONG).show();
        } catch(Exception ex) {
            Toast.makeText(this,"Download শুরু হয়নি: "+ex.getMessage(),Toast.LENGTH_LONG).show();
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
            Toast.makeText(this, "Owner access required", Toast.LENGTH_SHORT).show();
            showPage("Home");
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            banner("OWNER LOGIN REQUIRED", "Admin Panel ব্যবহার করতে Google Login করো", "LOGIN",
                    () -> showPage("Login"));
            return;
        }

        TextView loading = text("Owner permission যাচাই হচ্ছে...", 13, MUTED, false);
        loading.setGravity(Gravity.CENTER);
        body.addView(loading, lp(-1, 70));

        // Firestore rules allow an owner to read the users collection.
        // A normal signed-in user cannot perform this collection query.
        FirebaseFirestore.getInstance().collection("users").limit(1).get()
            .addOnSuccessListener(snapshot -> {
                if (!currentPage.equals("Admin Panel")) return;
                body.removeView(loading);
                renderAdminActions();
            })
            .addOnFailureListener(error -> {
                if (!currentPage.equals("Admin Panel")) return;
                loading.setText("⛔ Owner access পাওয়া যায়নি।\nশুধু অনুমোদিত Owner এই Panel ব্যবহার করতে পারবে।");
                Toast.makeText(this, "Admin access denied", Toast.LENGTH_LONG).show();
            });
    }

    private void renderAdminActions() {
        banner("OWNER ACCESS VERIFIED", "OVI X Management • Secure Firestore", "REFRESH",
                () -> showPage("Admin Panel"));
        String[][] actions = {
            {"＋", "Add Content"}, {"▤", "Manage Content"},
            {"📁", "Add File"}, {"▣", "Manage Files"},
            {"♙", "View Users"}, {"✉", "Send Notice"},
            {"▧", "Manage Notices"}, {"⚙", "Bot Settings"},
            {"▥", "Statistics"}
        };
        for (int i=0; i<actions.length; i+=2) {
            LinearLayout r = row();
            for (int j=i; j<Math.min(i+2, actions.length); j++) {
                final String action = actions[j][1];
                LinearLayout tile = column();
                tile.setGravity(Gravity.CENTER);
                pad(tile, 6, 14, 6, 14);
                tile.setBackground(shape(PANEL, PURPLE, 16));
                TextView ic = text(actions[j][0], 24, WHITE, true);
                ic.setGravity(Gravity.CENTER);
                tile.addView(ic);
                TextView label = text(action, 12, WHITE, true);
                label.setGravity(Gravity.CENTER);
                tile.addView(label);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(88), 1);
                p.setMargins(dp(4), dp(4), dp(4), dp(4));
                r.addView(tile, p);
                tile.setOnClickListener(v -> openAdminAction(action));
            }
            body.addView(r);
        }
        TextView footer = text("নিরাপদ Owner Management", 10, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        body.addView(footer);
    }

    private EditText adminField(String hint, boolean multiline) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setTextColor(WHITE);
        field.setHintTextColor(MUTED);
        field.setTextSize(14);
        if (multiline) {
            field.setMinLines(2);
            field.setGravity(Gravity.TOP);
        } else {
            field.setSingleLine(true);
        }
        return field;
    }

    private void openAdminAction(String action) {
        if (action.equals("Manage Content")) {
            manageCollection("content", "Manage Content");
        } else if (action.equals("Manage Files")) {
            manageCollection("files", "Manage Files");
        } else if (action.equals("Manage Notices")) {
            manageCollection("notices", "Manage Notices");
        } else if (action.equals("Add Content")) {
            EditText title = adminField("Content title", false);
            EditText description = adminField("Short description", true);
            EditText category = adminField("Category (Games / Apps / Education / Anime / Reels / Stories)", false);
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
                    String lowerLink=link.toLowerCase(Locale.ROOT);
                    boolean animeLinkOk=lowerLink.startsWith("https://") &&
                        (lowerLink.contains(".mp4") || lowerLink.contains(".m3u8"));
                    if (t.isEmpty() || (!link.isEmpty() && !link.startsWith("https://")) ||
                        (!image.isEmpty() && !image.startsWith("https://")) ||
                        ((selectedCategory.equalsIgnoreCase("Anime") || selectedCategory.equalsIgnoreCase("Reels")) && !animeLinkOk) ||
                        (selectedCategory.equalsIgnoreCase("Stories") && link.isEmpty() && image.isEmpty())) {
                        Toast.makeText(this, "Title/HTTPS link ঠিক করো। Anime হলে direct MP4 বা HLS link দিতে হবে।", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t);
                    data.put("description",description.getText().toString().trim());
                    data.put("category",category.getText().toString().trim());
                    data.put("url",link);
                    data.put("imageUrl",image);
                    data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("content").add(data)
                        .addOnSuccessListener(ref -> Toast.makeText(this,"Content যোগ হয়েছে",Toast.LENGTH_SHORT).show())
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
                        Toast.makeText(this,"Title এবং HTTPS link প্রয়োজন",Toast.LENGTH_LONG).show(); return;
                    }
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t); data.put("type",type.getText().toString().trim());
                    data.put("description",description.getText().toString().trim());
                    data.put("downloadUrl",u); data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("files").add(data)
                        .addOnSuccessListener(ref->Toast.makeText(this,"File link যোগ হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e->adminError(e));
                }).show();
        } else if (action.equals("Send Notice")) {
            EditText title=adminField("Notice title",false);
            EditText message=adminField("Notice message",true);
            LinearLayout form=column(); form.addView(title); form.addView(message);
            new android.app.AlertDialog.Builder(this).setTitle("Publish Notice").setView(form)
                .setNegativeButton("Cancel",null).setPositiveButton("Publish",(d,w)->{
                    String t=title.getText().toString().trim(), m=message.getText().toString().trim();
                    if(t.isEmpty() || m.isEmpty()) { Toast.makeText(this,"Title ও message দাও",Toast.LENGTH_SHORT).show(); return; }
                    Map<String,Object> data=new HashMap<>();
                    data.put("title",t); data.put("message",m); data.put("createdAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("notices").add(data)
                        .addOnSuccessListener(ref->Toast.makeText(this,"Notice publish হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e->adminError(e));
                }).show();
        } else if (action.equals("View Users")) {
            FirebaseFirestore.getInstance().collection("users").limit(100).get()
                .addOnSuccessListener(snapshot->{
                    StringBuilder out=new StringBuilder();
                    for(com.google.firebase.firestore.DocumentSnapshot doc:snapshot.getDocuments()) {
                        String name=doc.getString("displayName");
                        out.append(name==null?"OVI X User":name).append("\\n")
                           .append(doc.getId()).append("\\n\\n");
                    }
                    if(out.length()==0) out.append("এখনো কোনো user profile নেই।");
                    new android.app.AlertDialog.Builder(this).setTitle("Users ("+snapshot.size()+")")
                        .setMessage(out.toString()).setPositiveButton("Close",null).show();
                }).addOnFailureListener(e->adminError(e));
        } else if (action.equals("Bot Settings")) {
            EditText key=adminField("Setting name",false);
            EditText value=adminField("Setting value",true);
            LinearLayout form=column(); form.addView(key); form.addView(value);
            new android.app.AlertDialog.Builder(this).setTitle("Save App Setting").setView(form)
                .setMessage("এটি settings/app ডকুমেন্টে একটি সাধারণ setting সংরক্ষণ করবে।")
                .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                    String k=key.getText().toString().trim(), v=value.getText().toString().trim();
                    if(k.isEmpty() || k.equals("owner") || k.equals("admin")) {
                        Toast.makeText(this,"এই setting name ব্যবহার করা যাবে না",Toast.LENGTH_SHORT).show(); return;
                    }
                    Map<String,Object> data=new HashMap<>(); data.put(k,v); data.put("updatedAt",System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("settings").document("app")
                        .set(data,com.google.firebase.firestore.SetOptions.merge())
                        .addOnSuccessListener(x->Toast.makeText(this,"Setting save হয়েছে",Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e->adminError(e));
                }).show();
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
                    if(done[0]==4) result.setText(names[0]+": "+counts[0]+"\\n"+names[1]+": "+counts[1]+"\\n"+names[2]+": "+counts[2]+"\\n"+names[3]+": "+counts[3]);
                }).addOnFailureListener(e->adminError(e));
            }
        }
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
                    .addOnSuccessListener(x->Toast.makeText(this,"মুছে ফেলা হয়েছে",Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(this::adminError)).show())
            .setPositiveButton("Save",(d,w)->{
                String t=title.getText().toString().trim();
                String u=url.getText().toString().trim();
                String im=image.getText().toString().trim();
                if(t.isEmpty() || (collection.equals("files") && !u.startsWith("https://")) ||
                    (!u.isEmpty() && !u.startsWith("https://")) ||
                    (!im.isEmpty() && !im.startsWith("https://"))) {
                    Toast.makeText(this,"Title এবং সঠিক HTTPS link দাও",Toast.LENGTH_LONG).show();
                    return;
                }
                Map<String,Object> update=new HashMap<>();
                update.put("title",t);
                if(collection.equals("notices")) update.put("message",description.getText().toString().trim());
                else update.put("description",description.getText().toString().trim());
                if(collection.equals("content")) {
                    update.put("category",type.getText().toString().trim());
                    update.put("url",u); update.put("imageUrl",im);
                } else if(collection.equals("files")) {
                    update.put("type",type.getText().toString().trim());
                    update.put("downloadUrl",u);
                }
                update.put("updatedAt",System.currentTimeMillis());
                doc.getReference().update(update)
                    .addOnSuccessListener(x->Toast.makeText(this,"পরিবর্তন সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(this::adminError);
            }).create();
        dialog.show();
    }

    private void adminError(Exception error) {
        Toast.makeText(this,"কাজটি হয়নি: "+(error.getMessage()==null?"Permission বা network সমস্যা":error.getMessage()),
            Toast.LENGTH_LONG).show();
    }

    private void buildLogin() {
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        space(12);

        // Premium login artwork reuses the original locally-rendered animated hero.
        AnimeHeroView hero = new AnimeHeroView();
        LinearLayout.LayoutParams heroParams = lp(-1, 174);
        heroParams.bottomMargin = dp(20);
        body.addView(hero, heroParams);

        TextView eyebrow = text("SECURE ACCOUNT ACCESS", 10,
            Color.rgb(255, 174, 193), true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setLetterSpacing(0.16f);
        body.addView(eyebrow);

        TextView welcome = text("Welcome to OVI X", 25, WHITE, true);
        welcome.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams wp = lp(-1, 42);
        wp.topMargin = dp(5);
        body.addView(welcome, wp);

        TextView sub = text("Your digital world, all in one place.", 12, MUTED, false);
        sub.setGravity(Gravity.CENTER);
        body.addView(sub);
        space(22);

        LinearLayout loginPanel = column();
        pad(loginPanel, 14, 15, 14, 15);
        loginPanel.setBackground(gradient(22, Color.rgb(50, 33, 51),
            Color.rgb(23, 24, 38), Color.rgb(16, 20, 31)));
        loginPanel.setElevation(dp(8));

        TextView googleTitle = text("Continue with Google", 17, WHITE, true);
        loginPanel.addView(googleTitle);
        TextView googleDesc = text("দ্রুত ও নিরাপদে Google account দিয়ে প্রবেশ করো", 11, MUTED, false);
        LinearLayout.LayoutParams gd = lp(-1, -2);
        gd.topMargin = dp(5);
        loginPanel.addView(googleDesc, gd);

        TextView googleButton = text("G     CONTINUE WITH GOOGLE     ›", 12, WHITE, true);
        googleButton.setGravity(Gravity.CENTER);
        googleButton.setBackground(gradient(18, Color.rgb(205, 71, 110),
            Color.rgb(152, 53, 89)));
        googleButton.setElevation(dp(4));
        LinearLayout.LayoutParams gb = lp(-1, 49);
        gb.topMargin = dp(16);
        loginPanel.addView(googleButton, gb);
        googleButton.setOnClickListener(v -> {
            animatePress(googleButton);
            startGoogleLogin();
        });

        TextView guestTitle = text("Or explore as a guest", 11, MUTED, true);
        guestTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams gt = lp(-1, 38);
        gt.topMargin = dp(12);
        loginPanel.addView(guestTitle, gt);

        TextView guestButton = text("CONTINUE AS GUEST", 11, WHITE, true);
        guestButton.setGravity(Gravity.CENTER);
        guestButton.setBackground(shape(Color.rgb(36, 31, 44),
            Color.rgb(128, 72, 94), 18));
        loginPanel.addView(guestButton, lp(-1, 44));
        guestButton.setOnClickListener(v -> {
            animatePress(guestButton);
            Toast.makeText(this, "Guest account তৈরি হচ্ছে...", Toast.LENGTH_SHORT).show();
            FirebaseAuth.getInstance().signInAnonymously()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Guest Login Successful!", Toast.LENGTH_SHORT).show();
                        showPage("Home");
                    } else {
                        String error = task.getException() != null
                            ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(this, "Login হয়নি: " + error, Toast.LENGTH_LONG).show();
                    }
                });
        });

        LinearLayout.LayoutParams panelParams = lp(-1, -2);
        panelParams.bottomMargin = dp(16);
        body.addView(loginPanel, panelParams);

        TextView privacy = text("Your account is protected by Google Firebase Authentication",
            10, MUTED, false);
        privacy.setGravity(Gravity.CENTER);
        body.addView(privacy);
        space(12);
        TextView foot = text("POWERED BY OVI X  •  VERSION 1.0", 10,
            Color.rgb(200, 178, 191), true);
        foot.setGravity(Gravity.CENTER);
        body.addView(foot);
    }

    private void startGoogleLogin() {
        try {
            int id = getResources().getIdentifier(
                "default_web_client_id", "string", getPackageName());
            if (id == 0) {
                Toast.makeText(this, "Firebase Web OAuth Client ID পাওয়া যায়নি",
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
            Toast.makeText(this, "Google Login চালু হয়নি: " + e.getMessage(),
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
                    localPrefs().edit().putString("profile_photo_uri",uri.toString()).apply();
                    if(profileAvatarView!=null) profileAvatarView.setImageURI(uri);
                    Toast.makeText(this,"Profile photo সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show();
                } catch(Exception e) {
                    Toast.makeText(this,"ছবি সংরক্ষণ করা যায়নি",Toast.LENGTH_LONG).show();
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
                Toast.makeText(this, "Google ID Token পাওয়া যায়নি",
                    Toast.LENGTH_LONG).show();
                return;
            }
            AuthCredential credential = GoogleAuthProvider.getCredential(
                account.getIdToken(), null);
            FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Google Login Successful!",
                            Toast.LENGTH_SHORT).show();
                        showPage("Home");
                    } else {
                        String error = task.getException() == null
                            ? "Unknown error" : task.getException().getMessage();
                        Toast.makeText(this, "Google Login হয়নি: " + error,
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
            Toast.makeText(this, detail, Toast.LENGTH_LONG).show();
        }
    }

    private void socialRow() {
        LinearLayout r = row();
        String[] names = {"WhatsApp", "Telegram", "Channel", "TikTok"};
        String[] icons = {"◉", "➤", "▣", "♪"};
        for (int i=0; i<names.length; i++) {
            final String name = names[i];
            LinearLayout c = column();
            c.setGravity(Gravity.CENTER);
            TextView ic = text(icons[i], 22, WHITE, true);
            ic.setGravity(Gravity.CENTER);
            ic.setBackground(shape(PURPLE2, PURPLE, 40));
            c.addView(ic, lp(45, 45));
            TextView label = text(name, 10, WHITE, true);
            label.setGravity(Gravity.CENTER);
            c.addView(label);
            r.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            String[] urls = {
                "https://wa.me/8801400499859",
                "https://t.me/ovi_vai99",
                "https://t.imem.me/panelapkmods",
                "https://www.tiktok.com/@your_ovi10?_r=1&_t=ZS-9C6hPrRNjwz"
            };
            final String url = urls[i];
            c.setOnClickListener(v -> openUrl(url));
        }
        body.addView(r);
    }

    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(this, "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void buildBottom() {
        bottom = row();
        bottom.setBackground(gradient(20, Color.rgb(46, 31, 51),
            Color.rgb(17, 20, 31)));
        bottom.setElevation(dp(10));
        pad(bottom, 3, 5, 3, 5);
        String[] pages = {"Home", "Reels", "Community", "Messenger", "Profile"};
        String[] labels = {"Home", "Reels", "Community", "Inbox", "Profile"};
        String[] icons = {"⌂", "▶", "◉", "✉", "♙"};
        for (int i=0; i<pages.length; i++) {
            final String page = pages[i];
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setBackground(currentPage.equals(page) || (page.equals("Games") && currentPage.equals("Apps"))
                ? shape(Color.rgb(118, 56, 83), Color.rgb(255, 135, 169), 14)
                : shape(Color.TRANSPARENT, 0, 14));
            int color = currentPage.equals(page) || (page.equals("Games") && currentPage.equals("Apps"))
                ? Color.rgb(255,218,226) : MUTED;
            TextView ic = text(icons[i], 19, color, true);
            ic.setGravity(Gravity.CENTER);
            item.addView(ic);
            TextView label = text(labels[i], 8, color, true);
            label.setGravity(Gravity.CENTER);
            item.addView(label);
            bottom.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> {
                animatePress(item);
                showPage(page);
            });
        }
        LinearLayout.LayoutParams p = lp(-1, 56);
        p.setMargins(dp(10), dp(4), dp(10), dp(7));
        root.addView(bottom, p);
    }
    @Override
    protected void onDestroy() {
        if (directMessagesListener != null) {
            directMessagesListener.remove();
            directMessagesListener = null;
        }
        if (groupMessagesListener != null) {
            groupMessagesListener.remove();
            groupMessagesListener = null;
        }
        super.onDestroy();
    }

}

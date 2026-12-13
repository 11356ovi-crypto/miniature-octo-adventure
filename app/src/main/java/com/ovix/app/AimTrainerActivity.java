package com.ovix.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import java.util.Random;

/** Offline touch practice. This screen does not interact with or modify game processes. */
public class AimTrainerActivity extends Activity {
    private final Random random = new Random();
    private TextView scoreView, hitsView, accuracyView, timerView, startView, bestView;
    private TargetView targetView;
    private CountDownTimer timer;
    private int score, hits, attempts;
    private boolean running;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,16,27));
        getWindow().setNavigationBarColor(Color.rgb(12,16,27));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(18),dp(18),dp(16));
        root.setBackgroundColor(Color.rgb(12,16,27));

        TextView title = text("OVI X  •  AIM TRAINER",20,Color.WHITE,true);
        root.addView(title);
        root.addView(text("৩০ সেকেন্ডে টার্গেটে ট্যাপ করে অনুশীলন করো",12,0xFFADB9CD,false), lp(-1,dp(28)));

        LinearLayout stats = new LinearLayout(this);
        stats.setGravity(Gravity.CENTER);
        scoreView = stat("SCORE");
        hitsView = stat("HITS");
        accuracyView = stat("ACCURACY");
        stats.addView(scoreView,new LinearLayout.LayoutParams(0,dp(60),1));
        stats.addView(hitsView,new LinearLayout.LayoutParams(0,dp(60),1));
        stats.addView(accuracyView,new LinearLayout.LayoutParams(0,dp(60),1));
        root.addView(stats,lp(-1,dp(68)));

        timerView = text("সময়: ৩০ সেকেন্ড",14,0xFF8CE7B0,true);
        timerView.setGravity(Gravity.CENTER);
        root.addView(timerView,lp(-1,dp(30)));

        targetView = new TargetView();
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1,0,1);
        tp.topMargin=dp(8); tp.bottomMargin=dp(10);
        root.addView(targetView,tp);
        targetView.setEnabled(false);

        bestView = text("সেরা স্কোর: "+getPreferences(0).getInt("best_score",0),12,0xFFBEC6D8,false);
        bestView.setGravity(Gravity.CENTER);
        root.addView(bestView,lp(-1,dp(26)));

        startView = text("START PRACTICE",14,Color.WHITE,true);
        startView.setGravity(Gravity.CENTER);
        startView.setBackground(round(0xFF6053C4,16));
        root.addView(startView,lp(-1,dp(50)));
        startView.setOnClickListener(v -> startPractice());

        TextView note=text("এটি আলাদা অনুশীলন; Free Fire-এর Aim বা গুলি পরিবর্তন করে না।",10,0xFF8C96AA,false);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np=lp(-1,-2); np.topMargin=dp(9); root.addView(note,np);
        setContentView(root);
    }

    private void startPractice() {
        if(timer!=null) timer.cancel();
        score=hits=attempts=0; running=true;
        updateStats();
        timerView.setText("সময়: ৩০ সেকেন্ড");
        startView.setText("PRACTICE RUNNING");
        targetView.setEnabled(true); targetView.nextTarget();
        timer=new CountDownTimer(30000L,1000L) {
            @Override public void onTick(long left) { timerView.setText("সময়: "+(left/1000L)+" সেকেন্ড"); }
            @Override public void onFinish() {
                running=false; targetView.setEnabled(false);
                timerView.setText("সময় শেষ • স্কোর: "+score);
                startView.setText("PLAY AGAIN");
                int best=getPreferences(0).getInt("best_score",0);
                if(score>best){best=score;getPreferences(0).edit().putInt("best_score",best).apply();}
                bestView.setText("সেরা স্কোর: "+best);
            }
        }.start();
    }

    private void targetTapped(boolean hit) {
        if(!running)return;
        attempts++;
        if(hit){hits++;score+=10;}
        updateStats(); targetView.nextTarget();
    }

    private void updateStats() {
        scoreView.setText("SCORE\n"+score);
        hitsView.setText("HITS\n"+hits);
        accuracyView.setText("ACCURACY\n"+(attempts==0?0:Math.round(hits*100f/attempts))+"%");
    }

    private TextView stat(String name) {
        TextView v=text(name+"\n0",12,Color.WHITE,true);
        v.setGravity(Gravity.CENTER); v.setBackground(round(0xFF1D2638,14));
        return v;
    }
    private TextView text(String s,float size,int color,boolean bold) {
        TextView v=new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setTypeface(android.graphics.Typeface.create("sans-serif",bold?1:0)); return v;
    }
    private GradientDrawable round(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private LinearLayout.LayoutParams lp(int w,int h) {
        return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}

    private final class TargetView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private float x,y,r=dp(25);
        TargetView(){super(AimTrainerActivity.this);setBackground(round(0xFF141C2B,18));}
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);nextTarget();}
        void nextTarget(){
            if(getWidth()<=0||getHeight()<=0)return;
            float m=r+dp(12);
            x=m+random.nextFloat()*Math.max(1,getWidth()-2*m);
            y=m+random.nextFloat()*Math.max(1,getHeight()-2*m);
            invalidate();
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            p.setColor(0xFF33435C);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
            float step=dp(34);
            for(float xx=step;xx<getWidth();xx+=step)c.drawLine(xx,0,xx,getHeight(),p);
            for(float yy=step;yy<getHeight();yy+=step)c.drawLine(0,yy,getWidth(),yy,p);
            if(!isEnabled()){
                p.setStyle(Paint.Style.FILL);p.setColor(0xFFB8C3D6);p.setTextSize(dp(14));p.setTextAlign(Paint.Align.CENTER);
                c.drawText("START চাপ দিয়ে অনুশীলন শুরু করো",getWidth()/2f,getHeight()/2f,p);return;
            }
            p.setStyle(Paint.Style.FILL);p.setColor(0xFFFF5B75);c.drawCircle(x,y,r,p);
            p.setColor(Color.WHITE);c.drawCircle(x,y,r*.66f,p);
            p.setColor(0xFFFF5B75);c.drawCircle(x,y,r*.30f,p);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()==android.view.MotionEvent.ACTION_UP&&isEnabled()){
                float dx=e.getX()-x,dy=e.getY()-y;targetTapped(dx*dx+dy*dy<=r*r);return true;
            }return true;
        }
    }
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();super.onDestroy();}
}

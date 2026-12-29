package com.movinghorse.wattbar;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int WHITE = 0xfff4fbff, MINT = 0xff67f2c9, MUTED = 0xffa4b9ca;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Meter meter = new Meter();
    private boolean paused, visible;
    private TextView power, condition, voltage, current, temperature, average, peak, note;
    private Ring ring;
    private Plot plot;
    private Button toggle;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!visible || paused) return;
            sample();
            handler.postDelayed(this,1000);
        }
    };

    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private GradientDrawable pill(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }
    private LinearLayout box(boolean vertical) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER_VERTICAL);
        return b;
    }
    private TextView text(LinearLayout b, String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setIncludeFontPadding(false);
        b.addView(v,new LinearLayout.LayoutParams(-2,-2));
        return v;
    }
    private void space(LinearLayout b,int height) { b.addView(new View(this),1,dp(height)); }
    private void wide(LinearLayout b,View v) { b.addView(v,new LinearLayout.LayoutParams(0,-2,1)); }
    private TextView metric(LinearLayout b,String name) {
        if (b.getChildCount()>0) {
            View line = new View(this);
            line.setBackgroundColor(0xff314252);
            b.addView(line,dp(1),dp(29));
        }
        LinearLayout stack = box(true);
        stack.setGravity(Gravity.CENTER);
        wide(b,stack);
        text(stack,name,12,MUTED);
        space(stack,5);
        TextView v = text(stack,"—",17,WHITE);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine();
        v.setHorizontallyScrolling(false);
        v.setAutoSizeTextTypeUniformWithConfiguration(10,17,1,2);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(26)));
        return v;
    }
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        if (Build.VERSION.SDK_INT>=29) getWindow().setNavigationBarContrastEnforced(false);
        ScrollView root = new ScrollView(this);
        root.setVerticalScrollBarEnabled(false);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff10393b,0xff0a121c,0xff090f19}));
        LinearLayout panel = box(true);
        panel.setGravity(Gravity.TOP);
        root.addView(panel,new FrameLayout.LayoutParams(-1,-2));
        root.setOnApplyWindowInsetsListener((v,insets)->{
            int left=insets.getSystemWindowInsetLeft(), right=insets.getSystemWindowInsetRight();
            int top=insets.getSystemWindowInsetTop(), bottom=insets.getSystemWindowInsetBottom();
            if(Build.VERSION.SDK_INT>=28 && insets.getDisplayCutout()!=null) {
                DisplayCutout cut=insets.getDisplayCutout();
                left=Math.max(left,cut.getSafeInsetLeft());
                right=Math.max(right,cut.getSafeInsetRight());
                top=Math.max(top,cut.getSafeInsetTop());
                bottom=Math.max(bottom,cut.getSafeInsetBottom());
            }
            v.setPadding(left,top,right,bottom);
            return insets;
        });
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            int side=Math.max(dp(18),(r-l-v.getPaddingLeft()-v.getPaddingRight()-dp(540))/2);
            panel.setPadding(side,dp(18),side,dp(24));
        });
        LinearLayout head=box(false);
        panel.addView(head,-1,-2);
        for(int h:new int[]{13,23,17}) {
            View bar=new View(this);
            bar.setRotation(14);
            bar.setBackground(pill(MINT,4));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(dp(5),dp(h));
            params.rightMargin=dp(4);
            head.addView(bar,params);
        }
        TextView title=text(head," WattBar",22,WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        wide(head,new View(this));
        toggle=new Button(this);
        toggle.setText("暂停采样");
        toggle.setTextSize(13);
        toggle.setTextColor(WHITE);
        toggle.setBackground(pill(0xff1c3241,24));
        toggle.setOnClickListener(v->{
            paused=!paused;
            toggle.setText(paused?"继续采样":"暂停采样");
            if(paused) condition.setText("已暂停 · 读数已冻结");
            restart();
        });
        head.addView(toggle,dp(96),dp(48));
        space(panel,24);
        LinearLayout hero=box(false);
        panel.addView(hero,-1,-2);
        LinearLayout heroText=box(true);
        wide(hero,heroText);
        condition=text(heroText,"读取中",14,MINT);
        LinearLayout number=box(false);
        heroText.addView(number,-1,dp(92));
        power=text(number,"—",72,WHITE);
        power.setTypeface(Typeface.DEFAULT_BOLD);
        power.setSingleLine();
        power.setHorizontallyScrolling(false);
        power.setAutoSizeTextTypeUniformWithConfiguration(18,72,1,2);
        power.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1));
        power.setGravity(Gravity.CENTER_VERTICAL);
        text(number,"W  ",25,MINT);
        text(heroText,"电池侧净功率 · 绝对值",12,MUTED);
        ring=new Ring();
        int radius=dp(getResources().getConfiguration().screenWidthDp<360?86:108);
        hero.addView(ring,radius,radius);
        space(panel,26);
        LinearLayout stats=box(false);
        stats.setBackground(pill(0xff152633,20));
        stats.setPadding(0,dp(16),0,dp(16));
        panel.addView(stats,-1,-2);
        voltage=metric(stats,"电压");
        current=metric(stats,"电流");
        temperature=metric(stats,"温度");
        space(panel,16);
        LinearLayout chart=box(true);
        panel.addView(chart,-1,-2);
        chart.setBackground(pill(0xff131f2d,22));
        chart.setPadding(dp(16),dp(18),dp(16),dp(16));
        LinearLayout caption=box(false);
        chart.addView(caption,-1,-2);
        text(caption,"功率趋势",16,WHITE).setTypeface(Typeface.DEFAULT_BOLD);
        wide(caption,new View(this));
        text(caption,"最近 60 秒",12,MUTED);
        plot=new Plot();
        chart.addView(plot,-1,dp(138));
        LinearLayout summary=box(false);
        chart.addView(summary,-1,-2);
        average=metric(summary,"平均功率");
        peak=metric(summary,"峰值功率");
        space(panel,18);
        note=text(panel,"",12,MUTED);
        note.setGravity(Gravity.CENTER);
        note.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
        setContentView(root);
    }

    @Override protected void onResume() { super.onResume(); visible=true; restart(); }
    @Override protected void onPause() { visible=false; restart(); super.onPause(); }
    private void restart() {
        handler.removeCallbacks(tick);
        if (visible && !paused) tick.run();
    }
    private String format(double n,String pattern) {
        return Double.isFinite(n)?String.format(Locale.US,pattern,n):"—";
    }
    private void sample() {
        Intent i=null;
        int ua=Integer.MIN_VALUE;
        try {
            i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            BatteryManager bm=getSystemService(BatteryManager.class);
            if(bm!=null) ua=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
            if(bm!=null && "FLC-AN00".equalsIgnoreCase(Build.MODEL)) {
                ua=Meter.microamps(Build.MODEL,ua,
                    bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER));
            }
        } catch(RuntimeException ignored) { /* Some vendors restrict battery readings. */ }
        if(i==null) i=new Intent();
        int mv=i.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
        int temp=i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,Integer.MIN_VALUE);
        int level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        int plug=i.getIntExtra(BatteryManager.EXTRA_PLUGGED,-1);
        int state=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
        String source=plug==1?"交流电源":plug==2?"USB":plug==4?"无线":plug==8?"底座":
            plug>0?"外接电源":plug==0?"电池供电":"来源未知";
        String label=state==BatteryManager.BATTERY_STATUS_CHARGING?"充电中":
            state==BatteryManager.BATTERY_STATUS_DISCHARGING?"放电中":
            state==BatteryManager.BATTERY_STATUS_FULL?"已充满":
            state==BatteryManager.BATTERY_STATUS_NOT_CHARGING?"未充电":"状态未知";
        condition.setText(label+" · "+source);
        double w=Meter.watts(mv,ua);
        meter.add(SystemClock.elapsedRealtime(),plug,state,w);
        power.setText(format(w,"%.2f"));
        voltage.setText(mv>=2000 && mv<=20000?format(mv/1000.0,"%.3f V"):"—");
        current.setText(Math.abs((long)ua)<=30000000?format(ua/1000.0,"%.1f mA"):"—");
        temperature.setText(temp==Integer.MIN_VALUE?"—":format(temp/10.0,"%.1f °C"));
        average.setText(format(meter.mean,"%.2f W"));
        peak.setText(format(meter.peak,"%.2f W"));
        note.setText(!Double.isFinite(w)?"系统未提供有效的电流或电压，暂时无法计算功率。":
            ua==0?"系统上报电流为零，可能已充满或设备不支持实时读数。":
            "每秒采样 · 电池净功率不等于充电器输出功率");
        ring.percent=scale>0 && level>=0 && level<=scale?Math.round(100f*level/scale):-1;
        ring.setContentDescription(ring.percent<0?"电量未知":"电量 "+ring.percent+"%");
        ring.invalidate();
        plot.invalidate();
    }

    private final class Ring extends View {
        int percent=-1;
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Ring(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c) {
            float x=getWidth()/2f, y=getHeight()/2f, r=Math.min(x,y)-dp(5);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(7));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(0xff294351);
            c.drawCircle(x,y,r,p);
            p.setColor(MINT);
            if(percent>0) c.drawArc(x-r,y-r,x+r,y+r,-90,3.6f*percent,false,p);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(WHITE);
            p.setTextSize(r*.42f);
            c.drawText(percent<0?"—":percent+"%",x,y,p);
            p.setTextSize(dp(11));
            p.setColor(MUTED);
            c.drawText("电量",x,y+dp(17),p);
        }
    }

    private final class Plot extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path area=new Path();
        private Shader shade;
        Plot(){super(MainActivity.this);}
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
            shade=new LinearGradient(0,0,0,Math.max(1,h),0x7067f2c9,0x0367f2c9,Shader.TileMode.CLAMP);
        }
        @Override protected void onDraw(Canvas c) {
            float base=getHeight()-dp(20), right=getWidth()-dp(5), span=base-dp(18);
            p.setStrokeWidth(dp(1));
            p.setColor(0xff2a3a49);
            for(int k=0;k<=3;k++) c.drawLine(0,base-span*k/3,right,base-span*k/3,p);
            if(!Double.isFinite(meter.peak)) return;
            double max=Math.max(1,Math.ceil(meter.peak));
            float px=0,py=0;
            boolean connected=false;
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            for(int k=0;k<meter.size;k++){
                if(!Double.isFinite(meter.power[k])) { connected=false; continue; }
                float x=right-(meter.time[meter.size-1]-meter.time[k])*(right-dp(5))/60000f;
                float y=base-(float)(meter.power[k]/max)*span;
                if(connected){
                    area.reset();
                    area.moveTo(px,base);
                    area.lineTo(px,py);
                    area.lineTo(x,y);
                    area.lineTo(x,base);
                    area.close();
                    p.setShader(shade);
                    c.drawPath(area,p);
                    p.setShader(null);
                    p.setColor(MINT);
                    c.drawLine(px,py,x,y,p);
                }
                p.setColor(MINT);
                if(!connected||k==meter.size-1) c.drawCircle(x,y,dp(k==meter.size-1?4:2),p);
                px=x; py=y; connected=true;
            }
        }
    }
}

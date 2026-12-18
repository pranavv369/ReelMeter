package in.reelmeter;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.media.projection.MediaProjectionManager;
import android.view.*;
import android.widget.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Home extends Activity {
    SharedPreferences prefs;
    int white=0xfffaf9ff,gray=0xffb6b5c3,lime=0xffb5ff73,ink=0xff101015,purple=0xffc4aaff;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable box(int color,int r){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;
    }
    LinearLayout panel(LinearLayout parent,int bg,int pad,int gap){
        LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);
        if(getResources().getConfiguration().screenWidthDp<380)pad=Math.min(12,pad);
        v.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));v.setBackground(box(bg,24));
        if(parent!=null)add(parent,v,gap,-2);return v;
    }
    void add(LinearLayout v,View w,int margin,int height){
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,height);
        l.topMargin=dp(margin);v.addView(w,l);
    }
    TextView line(LinearLayout v,String s,int size,int color,int gap,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLineSpacing(dp(2),1);add(v,t,gap,-2);return t;
    }
    TextView button(LinearLayout v,String s,int bg,int fg,View.OnClickListener a){
        TextView t=line(v,s,16,fg,14,true);t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10),dp(14),dp(10),dp(14));t.setBackground(box(bg,18));t.setOnClickListener(a);return t;
    }
    protected void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("meter",0);}

    void month(LinearLayout card,java.time.YearMonth m){
        card.removeAllViews();
        LinearLayout nav=new LinearLayout(this);add(card,nav,0,dp(46));
        for(int dir=-1;dir<=1;dir++){
            int step=dir;
            TextView item=new TextView(this);item.setGravity(Gravity.CENTER);item.setSingleLine(true);item.setAutoSizeTextTypeUniformWithConfiguration(11,18,1,1);item.setTextColor(white);
            item.setText(dir<0?"‹":dir>0?"›":m.format(DateTimeFormatter.ofPattern("MMM yyyy",Locale.ENGLISH)));
            nav.addView(item,new LinearLayout.LayoutParams(0,-1,dir==0?3:1));
            if(dir==1&&m.equals(java.time.YearMonth.now()))item.setVisibility(View.INVISIBLE);
            else if(dir!=0)item.setOnClickListener(w->month(card,m.plusMonths(step)));
        }
        int total=0,peak=1;long time=0;
        for(int day=1;day<=m.lengthOfMonth();day++){
            String key=m.atDay(day).toString();int n=prefs.getInt(key,0);
            total+=n;peak=Math.max(peak,n);time+=prefs.getLong(key+"ms",0);
        }
        line(card,total+" Reels   ·   "+Trends.time(time),18,lime,10,true);
        line(card,"Avg per Reel   "+(total==0?"—":String.format(Locale.US,"%.1f s",time/1000.0/total))+"   ·   Recorded time",13,gray,6,false);
        TextView detail=line(card,"Brighter days have more Reels. Tap a date.",13,white,14,false);
        int offset=m.atDay(1).getDayOfWeek().getValue()-1;
        for(int r=-1;r*7<offset+m.lengthOfMonth();r++){
            LinearLayout row=new LinearLayout(this);add(card,row,4,dp(34));
            for(int j=0;j<7;j++){
                int day=r*7+j+1-offset;
                TextView cell=new TextView(this);cell.setTextColor(gray);cell.setGravity(Gravity.CENTER);cell.setSingleLine(true);cell.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,1);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(2),0,dp(2),0);row.addView(cell,lp);
                if(r<0){cell.setText("MTWTFSS".substring(j,j+1));continue;}
                if(day<1||day>m.lengthOfMonth())continue;
                LocalDate date=m.atDay(day);String k=date.toString();int n=prefs.getInt(k,0);
                cell.setText(""+day);if(date.isAfter(LocalDate.now())){cell.setAlpha(.4f);continue;}
                float a=n==0?0:.2f+.8f*n/peak;
                int bg=android.graphics.Color.valueOf(lime).toArgb();
                GradientDrawable chip=box((int)new android.animation.ArgbEvaluator().evaluate(a,0xff343440,bg),9);
                if(date.equals(LocalDate.now()))chip.setStroke(dp(1),white);
                cell.setBackground(chip);cell.setTextColor(a>.62f?ink:white);
                cell.setOnClickListener(w->detail.setText(k+"  ·  "+n+" Reels  ·  "+Trends.time(prefs.getLong(k+"ms",0))));
            }
        }
    }

    protected void onResume(){
        super.onResume();
        if(Meter.instance!=null)Meter.instance.refresh();
        drawHome();
    }
    void setup(){
        new AlertDialog.Builder(this).setTitle("Automatic Instagram counter")
          .setMessage("Accessibility can read screen content. ReelMeter checks the active app and reads Instagram interface labels, view IDs and scroll events to estimate views. It saves only totals and settings locally. No network access. Enable ReelMeter Auto in Accessibility if you agree.")
          .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,i)->{
              prefs.edit().putBoolean("enabled",true).apply();
              startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));
          }).show();
    }
    void history(LinearLayout parent){
        long all=0;
        for(java.util.Map.Entry<String,?> entry:prefs.getAll().entrySet()){
            if(entry.getKey().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")&&entry.getValue() instanceof Integer)all+=(Integer)entry.getValue();
        }
        LinearLayout chart=panel(parent,0xff202028,18,16);
        line(chart,"All time   ·   "+all+" Reels",20,white,0,true);
        line(chart,"MONTHLY TOTALS",12,purple,16,true);
        int[] val=new int[6];int max=1;
        java.time.YearMonth now=java.time.YearMonth.now();
        for(int i=0;i<6;i++){
            java.time.YearMonth m=now.minusMonths(i);
            for(int day=1;day<=m.lengthOfMonth();day++)val[i]+=prefs.getInt(m.atDay(day).toString(),0);
            max=Math.max(max,val[i]);
        }
        for(int i=5;i>=0;i--){
            line(chart,now.minusMonths(i).format(DateTimeFormatter.ofPattern("MMM yyyy",Locale.ENGLISH))+"     "+val[i],14,white,10,true);
            LinearLayout bar=new LinearLayout(this);bar.setWeightSum(max);bar.setBackground(box(0xff393945,5));add(chart,bar,4,dp(7));
            View fill=new View(this);fill.setBackground(box(i==0?lime:purple,5));bar.addView(fill,new LinearLayout.LayoutParams(0,-1,val[i]));
        }
        month(panel(parent,0xff202028,16,16),now);
    }
    void pickTheme(){
        LinearLayout content=panel(null,ink,18,0);
        Pill preview=new Pill(this);add(content,preview,0,dp(56));preview.show(9,3,false);
        TextView title=line(content,"",15,white,6,true);title.setGravity(Gravity.CENTER);
        LinearLayout colors=new LinearLayout(this);add(content,colors,14,dp(48));
        line(content,"Custom hue",14,gray,18,true);
        SeekBar hue=new SeekBar(this);hue.setMax(359);add(content,hue,4,dp(48));
        float[] hsv=new float[3];Color.colorToHSV(lime,hsv);hue.setProgress((int)hsv[0]);
        class Choice{
            int value;
            void set(int c,String name){
                value=c;preview.theme(c);title.setTextColor(c);
                title.setText(name+"   "+String.format(Locale.US,"#%06X",c&0xffffff));
                hue.setProgressTintList(android.content.res.ColorStateList.valueOf(c));
                hue.setThumbTintList(android.content.res.ColorStateList.valueOf(c));
            }
        }
        Choice selected=new Choice();selected.set(lime,"Current");
        int[] swatches={0xffb5ff73,0xff77eaff,0xffc4aaff,0xffff9ecd,0xffffbf72};
        String[] names={"Lime","Ice","Iris","Rose","Apricot"};
        for(int i=0;i<swatches.length;i++){
            int c=swatches[i];String name=names[i];
            TextView tile=new TextView(this);tile.setContentDescription(name);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));
            tile.setBackground(box(c,16));colors.addView(tile,lp);
            tile.setOnClickListener(w->{
                Color.colorToHSV(c,hsv);hue.setProgress((int)hsv[0]);
                selected.set(c,name);preview.show(preview.count+1,3,true);
            });
        }
        hue.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar bar){}
            public void onProgressChanged(SeekBar bar,int n,boolean user){
                if(user)selected.set(Color.HSVToColor(new float[]{n,.5f,1}),"Custom");
            }
            public void onStopTrackingTouch(SeekBar bar){preview.show(preview.count+1,3,true);}
        });
        ScrollView picker=new ScrollView(this);picker.addView(content);
        new AlertDialog.Builder(this).setTitle("Counter colour").setView(picker)
            .setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,i)->{
                prefs.edit().putInt("accent",selected.value).apply();drawHome();
            }).show();
    }
    void drawHome(){
        lime=prefs.getInt("accent",0xffb5ff73);purple=Pill.pair(lime);
        boolean connected=Meter.instance!=null;boolean on=connected&&prefs.getBoolean("enabled",false);
        ScrollView scroll=new ScrollView(this);
        LinearLayout v=panel(null,ink,21,0);scroll.addView(v);setContentView(scroll);
        line(v,"▶  ReelMeter Auto",23,white,6,true);
        line(v,on?"●  Automatic tracking on":"○  Tracking off",14,on?lime:gray,7,true);
        button(v,on?"Pause tracking":connected?"Turn on tracking":"Set up automatic tracking",lime,ink,w->{
            if(Meter.instance==null){setup();return;}
            prefs.edit().putBoolean("enabled",!on).apply();drawHome();
        });
        line(v,"Tap the counter for today’s summary. Tap again to close, or drag to move.",14,gray,2,false);
        line(v,"Open Instagram directly. The pill shows today’s Reel count and the time since you opened Instagram. Reels detection depends on Instagram’s interface.",14,gray,12,false);
        LocalDate today=LocalDate.now();String k=today.toString();
        Trends stats=new Trends();
        for(int i=0;i<14;i++){
            String key=today.minusDays(i).toString();
            stats.views[i]=prefs.getInt(key,0);stats.ms[i]=prefs.getLong(key+"ms",0);
        }
        LinearLayout card=panel(v,0xff202028,21,22);
        line(card,"TODAY    /    "+today.format(DateTimeFormatter.ofPattern("EEE, d MMM",Locale.ENGLISH)).toUpperCase(Locale.ENGLISH),12,purple,0,true);
        line(card,""+prefs.getInt(k,0),55,white,5,true);
        line(card,"Reels estimated   ·   "+Trends.time(stats.ms[0]),16,gray,0,false);
        line(card,"Instagram today   "+Trends.time(prefs.getLong(k+"ig",0)),14,lime,6,true);
        boolean prior=prefs.contains(today.minusDays(1).toString());
        line(card,prior?"Yesterday   "+stats.views[1]+" Reels   ·   "+Trends.time(stats.ms[1]):"No recorded data yesterday",14,gray,12,false);
        if(prior)line(card,Extras.compare(stats.views[0],stats.views[1]),15,purple,4,true);
        LinearLayout demo=panel(v,0xff34294c,16,14);
        demo.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(Color.red(purple)/2,Color.green(purple)/2,Color.blue(purple)/2),0xff242334}){{setCornerRadius(dp(24));}});
        Pill p=new Pill(this);add(demo,p,0,dp(56));p.show(9,3,false);
        TextView hint=line(demo,"Tap to preview the 10-Reel celebration",14,white,3,true);hint.setGravity(Gravity.CENTER);
        demo.setOnClickListener(w->p.show(10,3,true));

        Switch dynamic=new Switch(this);dynamic.setText("Dynamic colours");dynamic.setTextColor(white);
        dynamic.setChecked(prefs.getBoolean("dynamic",true));dynamic.setMinHeight(dp(48));add(v,dynamic,12,-2);
        dynamic.setOnCheckedChangeListener((w,b)->prefs.edit().putBoolean("dynamic",b).apply());
        line(v,"0–30 green   ·   31–60 orange   ·   61+ red",14,gray,0,false);
        line(v,"Turn off dynamic colours to use your custom accent.",13,gray,4,false);
        Switch buzz=new Switch(this);buzz.setText("Gentle vibration every 30 seconds");buzz.setTextColor(white);
        buzz.setChecked(prefs.getBoolean("haptic",true));buzz.setMinHeight(dp(52));add(v,buzz,10,-2);
        buzz.setOnCheckedChangeListener((w,b)->prefs.edit().putBoolean("haptic",b).apply());
        button(v,"Customise colours",0xff272732,lime,w->pickTheme());
        LinearLayout reminders=panel(v,0xff202028,18,16);
        line(reminders,"Reminders",18,lime,0,true);
        line(reminders,"★   Every 10 Reels   ·   Star burst",14,white,10,false);
        line(reminders,"Every 30 Reels today   ·   Break reminder",14,white,8,false);
        line(reminders,"Every 10 minutes on Instagram   ·   Time check",14,white,8,false);
        history(v);
        LinearLayout week=panel(v,0xff202028,20,20);
        line(week,"Last 7 days",20,white,0,true);
        line(week,stats.total(0)+" Reels   ·   "+Trends.time(stats.duration(0)),18,lime,8,true);
        line(week,String.format(Locale.US,"%.1f Reels per day",stats.total(0)/7.0),14,gray,4,false);
        line(week,"Compared with previous 7 days",14,white,16,true);
        line(week,"Reels   "+Trends.change(stats.total(0),stats.total(7))+"   ·   Time   "+Trends.change(stats.duration(0),stats.duration(7)),13,gray,4,false);
        line(week,"DAILY COUNT & TIME",12,purple,22,true);
        int max=1;
        for(int i=0;i<7;i++)max=Math.max(max,stats.views[i]);
        for(int i=6;i>=0;i--){
            LocalDate date=today.minusDays(i);int n=stats.views[i];
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);add(week,row,14,-2);
            TextView name=new TextView(this);name.setText(i==0?"Today":date.format(DateTimeFormatter.ofPattern("EEE d",Locale.ENGLISH)));
            name.setTextColor(i==0?lime:white);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            TextView num=new TextView(this);num.setText(n+"   ·   "+Trends.time(stats.ms[i]));num.setTextColor(gray);row.addView(num,-2,-2);
            LinearLayout bar=new LinearLayout(this);bar.setBackground(box(0xff35353f,6));bar.setWeightSum(max);
            add(week,bar,5,dp(6));
            View fill=new View(this);fill.setBackground(box(i==0?lime:purple,6));bar.addView(fill,new LinearLayout.LayoutParams(0,-1,n));
        }
        line(v,"Each session counts the first view and estimates vertical swipes. Other scrolling and video motion can affect totals. Days without data count as zero.",13,gray,18,false);
    }
}

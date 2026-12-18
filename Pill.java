package in.reelmeter;
import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.view.*;

class Pill extends View {
    final Paint p=new Paint(3);
    int count,old,seconds;
    int accent,secondary;
    long igMs,reelMs;
    boolean expanded,dynamic;
    static int pair(int color){
        float[] hsv=new float[3];Color.colorToHSV(color,hsv);
        hsv[0]=(hsv[0]+150)%360;hsv[1]=.34f;hsv[2]=1f;
        return color==0xffb5ff73?0xffc4aaff:Color.HSVToColor(hsv);
    }
    void theme(int value){accent=value;secondary=pair(value);invalidate();}
    protected void onAttachedToWindow(){
        super.onAttachedToWindow();
        getContext().getSharedPreferences("meter",0).registerOnSharedPreferenceChangeListener(listener);
    }
    final SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{
        if("accent".equals(key))theme(prefs.getInt(key,0xffb5ff73));
    };
    protected void onDetachedFromWindow(){
        getContext().getSharedPreferences("meter",0).unregisterOnSharedPreferenceChangeListener(listener);
        if(anim!=null)anim.cancel();
        super.onDetachedFromWindow();
    }
    float t=1;
    ValueAnimator anim;
    final float d=getResources().getDisplayMetrics().density;
    Pill(Context c){super(c);theme(c.getSharedPreferences("meter",0).getInt("accent",0xffb5ff73));setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void show(int n,int m,boolean pulse){
        seconds=m;
        if(n!=count || pulse){
            if(anim!=null)anim.cancel();
            old=count;count=n;t=1;
            if(pulse && ValueAnimator.areAnimatorsEnabled()){
                anim=ValueAnimator.ofFloat(0,1);
                anim.setDuration(Milestones.sparkle(n)?1150:550);
                anim.setInterpolator(null);
                anim.addUpdateListener(a->{t=(float)a.getAnimatedValue(); invalidate();});
                anim.start();
            }
        }
        invalidate();
    }
    void label(Canvas c,String s,float x,float y,float size,int color){
        p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);
    }
    protected void onDraw(Canvas c){
        c.translate(getWidth()/2f,getHeight()/2f);float fit=Math.min(d,Math.min(getWidth()/(expanded?218f:140f),getHeight()/(expanded?116f:54f)));c.scale(fit,fit);
        float wave=(float)Math.sin(t*Math.PI*2)*(1-t);
        boolean spark=Milestones.sparkle(count) && t<1;
        int lime=dynamic?Extras.colour(count):accent,lilac=secondary;
        if(expanded){
            p.setColor(lime);c.drawRoundRect(-107,-56,107,56,22,22,p);
            p.setColor(0xff17171f);c.drawRoundRect(-106,-55,106,55,21,21,p);
            label(c,"TODAY   /   INSTAGRAM",0,-34,10,lime);
            label(c,count+" Reels",0,-9,21,Color.WHITE);
            label(c,"Reels   "+Trends.time(reelMs),0,10,12,lilac);
            label(c,"Instagram   "+Trends.time(igMs),0,27,12,Color.WHITE);
            label(c,"Tap to close",0,44,10,0xffbcbcca);
            return;
        }
        float swell=(float)(Math.sin(Math.PI*Math.pow(t,.63))*(1-t*.5));
        float w=52+15*swell, h=15+3*swell;
        c.translate(0,-wave*2);
        p.setColor(Color.argb((int)(60*swell),Color.red(lime),Color.green(lime),Color.blue(lime)));
        c.drawRoundRect(-w-2,-h-2,w+2,h+2,h+2,h+2,p);
        p.setColor(dynamic?lime:spark?lilac:Color.rgb(83+(int)((Color.red(lime)-83)*swell),83+(int)((Color.green(lime)-83)*swell),94+(int)((Color.blue(lime)-94)*swell)));
        c.drawRoundRect(-w,-h,w,h,h,h,p);
        p.setColor(0xfa101016);c.drawRoundRect(1-w,1-h,w-1,h-1,h,h,p);
        c.save();c.translate(-12*swell,0);c.rotate(wave*32,-37,0);
        if(spark){
            c.rotate(t*72,-36,0);
            Path star=new Path();
            for(int j=0;j<10;j++){
                double angle=j*Math.PI/5-Math.PI/2;
                float radius=j%2==0?7:3.6f;
                float sx=-36+radius*(float)Math.cos(angle),sy=radius*(float)Math.sin(angle);
                if(j==0)star.moveTo(sx,sy);else star.lineTo(sx,sy);
            }
            star.close();p.setColor(0xffffda70);c.drawPath(star,p);
        }else if(swell>.12f){
            p.setColor(lilac);
            for(int i=0;i<3;i++){
                float height=2+5*Math.abs((float)Math.sin(t*7+i));
                float x=-41+4*i;
                c.drawRoundRect(x,-height,x+2.6f,height,2,2,p);
            }
        }else{
        Path arrow=new Path();arrow.moveTo(-40,-5);arrow.lineTo(-31,0);arrow.lineTo(-40,5);arrow.close();
        p.setColor(lime);c.drawPath(arrow,p);}c.restore();
        float r=1-(float)Math.pow(1-Math.min(1,t*2.1),3);
        c.save();c.translate(-5*swell,0);c.scale(1+.16f*swell,1+.16f*swell,-12,0);c.clipRect(-30,-11,7,11);
        if(r<1) label(c,""+old,-12,5-r*23,old>999?12:15,Color.WHITE);
        label(c,""+count,-12,5+(1-r)*23,count>999?12:15,dynamic?lime:Color.WHITE);
        c.restore();
        p.setColor(0xff53535e);c.drawRect(8,-6,9,6,p);
        String clock=seconds<3600?String.format(java.util.Locale.US,"%02d:%02d",seconds/60,seconds%60):String.format(java.util.Locale.US,"%dh%02d",seconds/3600,seconds/60%60);
        label(c,clock,29+7*swell,4,10,lilac);
        if(spark){
            float lift=(float)Math.sin(t*Math.PI);
            for(int j=0;j<18;j++){
                float dir=j%2==0?-1:1;
                float x=dir*((j*19)%46+6+11*t);
                float y=(j%4<2?-1:1)*(14+lift*(5+j%7));
                c.save();c.translate(x,y);c.rotate(j*31+t*240);
                p.setColor(j%3==0?0xffffda70:j%3==1?lime:lilac);
                p.setAlpha((int)(255*lift));c.drawRoundRect(-1,-2.3f,1,2.3f,1,1,p);c.restore();
            }
            for(int i=0;i<8;i++){
                float x=(i<4?-1:1)*(48+14*t-(i%2)*8),y=(i%4<2?-1:1)*(5+14*t+(i%2)*5);
                p.setColor(i%2==0?lime:lilac);
                float a=3*(float)Math.sin(Math.PI*t);
                c.drawRoundRect(x-a,y-1,x+a,y+1,1,1,p);
                c.drawRoundRect(x-1,y-a,x+1,y+a,1,1,p);
            }
        }
    }
}

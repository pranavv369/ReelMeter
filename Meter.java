package in.reelmeter;
import android.accessibilityservice.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import java.time.LocalDate;
import java.util.Locale;

public class Meter extends AccessibilityService {
    static final String IG="com.instagram.android";
    final Handler handler=new Handler(Looper.getMainLooper());
    final Visit visit=new Visit();
    static volatile Meter instance;
    long instagramMs,scanned;
    boolean viewing,comments,otherTab;
    final Extras extras=new Extras();
    Notices notices;
    final Milestones minutes=new Milestones();
    void resetAlerts(){minutes.reset();extras.buzz=0;if(notices!=null)notices.clear();}
    void progress(long seconds){
        if(extras.pulse(seconds)&&prefs.getBoolean("haptic",true)){
            Vibrator vibrator=getSystemService(Vibrator.class);
            if(vibrator!=null&&vibrator.hasVibrator())vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
        }
        int duration=minutes.time(seconds);
        if(duration>0)notices.post(duration+" minutes already!","How about a short break?");
    }
    public void onConfigurationChanged(android.content.res.Configuration c){
        super.onConfigurationChanged(c);
        if(wm==null)return;
        for(View v:new View[]{pill}){
            if(v==null||!v.isAttachedToWindow())continue;
            WindowManager.LayoutParams lp=(WindowManager.LayoutParams)v.getLayoutParams();
            new FloatMove(v,wm,lp,prefs,"pill");
            wm.updateViewLayout(v,lp);
        }
    }
    final SharedPreferences.OnSharedPreferenceChangeListener changes=(sp,k)->{
        if("enabled".equals(k)||"accent".equals(k))refresh();
    };
    void refresh(){
        stop();
        if(prefs.getBoolean("enabled",false))handler.post(poll);
    }
    SharedPreferences prefs;
    WindowManager wm;
    Pill pill;
    String day;
    int count;
    long elapsed,last,checked,saved;
    boolean running;
    protected void onServiceConnected(){
        prefs=getSharedPreferences("meter",0);
        wm=getSystemService(WindowManager.class);notices=new Notices(this,wm);instance=this;
        prefs.registerOnSharedPreferenceChangeListener(changes);
        refresh();
    }
    static String id(AccessibilityNodeInfo n){
        String s=n.getViewIdResourceName();
        return s==null?"":s.substring(s.lastIndexOf('/')+1).toLowerCase(Locale.ROOT);
    }
    int budget;
    boolean viewer(AccessibilityNodeInfo n,int depth,boolean selected){
        if(n==null || depth>23 || --budget<0)return false;
        String s=id(n);
        selected |= n.isSelected();
        boolean found=false;
        if(n.isVisibleToUser()){
            if(s.contains("comment") && (s.contains("list")||s.contains("composer")||s.contains("input")||
                s.contains("edit")||s.contains("sheet")||s.contains("fragment")||s.startsWith("row_comment")||s.contains("comments_recycler")||n.isEditable()))comments=true;
            if(selected&&(s.equals("feed_tab")||s.equals("profile_tab")||s.equals("search_tab")||s.equals("direct_tab")))otherTab=true;
            if(s.startsWith("clips_viewer") || s.startsWith("clips_view_pager") || s.startsWith("clips_viewpager") || s.startsWith("clips_video_container") ||
               s.startsWith("clips_right_action_bar") || s.startsWith("clips_swipe_refresh") ||
               s.startsWith("clips_media_viewer") || s.startsWith("reels_viewer"))found=true;
            if(selected && (s.equals("clips_tab") || s.equals("reels_tab") ||
              "Reels".equals(String.valueOf(n.getContentDescription()))))found=true;
        }
        for(int i=0;i<n.getChildCount() && budget>0;i++){
            AccessibilityNodeInfo child=n.getChild(i);
            found |= viewer(child,depth+1,selected);
            if(child!=null)child.recycle();
            if(comments&&found)break;
        }
        return found;
    }
    boolean active(long now,boolean scrolling){
        if(!prefs.getBoolean("enabled",false) || !getSystemService(PowerManager.class).isInteractive()
          || getSystemService(android.app.KeyguardManager.class).isKeyguardLocked())return false;
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null)return false;
        budget=320;
        try{
            String foreground=String.valueOf(root.getPackageName());
            if(!IG.equals(foreground))return false;
            if(!running||now-scanned>=550||(scrolling&&!viewing&&now-scanned>150)){
                comments=otherTab=false;
                viewing=viewer(root,0,false);
                if(!viewing&&visit.reels&&!otherTab)comments=true;
                scanned=now;
            }
            return true;
        }
        finally{root.recycle();}
    }
    boolean page(AccessibilityEvent e){
        AccessibilityNodeInfo n=e.getSource();
        if(n==null)return false;
        try{
            Rect b=new Rect();n.getBoundsInScreen(b);
            String s=id(n),cl=String.valueOf(n.getClassName());
            if(s.contains("comment")||s.contains("caption")||s.contains("carousel"))return false;
            if(Build.VERSION.SDK_INT>=28 && Math.abs(e.getScrollDeltaX())>Math.abs(e.getScrollDeltaY()))return false;
            return b.height()>getResources().getDisplayMetrics().heightPixels*.61 &&
                (s.contains("clips")||s.contains("reels")||cl.contains("Pager")||cl.contains("RecyclerView")||cl.contains("ListView"));
        }finally{n.recycle();}
    }
    final Runnable poll=()->check(null);
    public void onAccessibilityEvent(AccessibilityEvent e){
        if(prefs==null || !IG.equals(String.valueOf(e.getPackageName())))return;
        if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && SystemClock.elapsedRealtime()-checked<350)return;
        check(e);
    }
    void check(AccessibilityEvent e){
        long now=checked=SystemClock.elapsedRealtime();
        handler.removeCallbacks(poll);
        boolean scroll=e!=null&&(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED||e.getEventType()==AccessibilityEvent.TYPE_VIEW_SELECTED);
        if(!active(now,scroll)){stopInstagram();return;}
        String today=LocalDate.now().toString();
        if(!today.equals(day)){save();day=today;count=prefs.getInt(day,0);elapsed=prefs.getLong(day+"ms",0);instagramMs=prefs.getLong(day+"ig",0);}

        if(!running){
            running=true;
            pill=new Pill(this);
            float d=getResources().getDisplayMetrics().density;
            WindowManager.LayoutParams lp=new WindowManager.LayoutParams((int)(140*d),(int)(54*d),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
            lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
            new FloatMove(pill,wm,lp,prefs,"pill");
            pill.setOnClickListener(v->{
                if(!running||pill!=v)return;
                pill.expanded=!pill.expanded;
                lp.width=(int)((pill.expanded?218:140)*d);
                lp.height=(int)((pill.expanded?116:54)*d);
                new FloatMove(v,wm,lp,prefs,"pill");
                wm.updateViewLayout(v,lp);
                v.invalidate();
            });
            try{wm.addView(pill,lp);}catch(RuntimeException ex){running=false;pill=null;return;}
        }
        long interval=visit.interval(now);
        instagramMs+=interval;
        if(visit.reels)elapsed+=interval;
        boolean turn=scroll&&viewing&&page(e);
        int index=-1;
        if(turn){
            index=e.getEventType()==AccessibilityEvent.TYPE_VIEW_SELECTED?e.getCurrentItemIndex():e.getFromIndex();
            if(index<0)index=e.getCurrentItemIndex();
        }
        int delta=turn?e.getScrollDeltaY():0;
        boolean add=visit.update(now,viewing,turn,index,delta,comments);
        if(add)count++;
        pill.dynamic=prefs.getBoolean("dynamic",true);pill.igMs=instagramMs;pill.reelMs=elapsed;
        pill.show(count,visit.seconds(now),add);
        if(add&&Milestones.pause(count))
            notices.post(count+" Reels watched today","Time to take a little break.");
        progress(visit.seconds(now));
        if(add||now-saved>=3000)save();
        handler.postDelayed(poll,500);
    }
    void save(){
        if(day!=null){
            prefs.edit().putInt(day,count).putLong(day+"ms",elapsed).putLong(day+"ig",instagramMs).apply();
            saved=SystemClock.elapsedRealtime();
        }
    }
    void stop(){
        handler.removeCallbacks(poll);
        stopInstagram();
    }
    void stopInstagram(){
        if(running){resetAlerts();visit.leave(SystemClock.elapsedRealtime());save();running=false;wm.removeViewImmediate(pill);pill=null;}
    }
    public void onInterrupt(){if(prefs!=null)refresh();}
    public void onDestroy(){instance=null;if(prefs!=null)prefs.unregisterOnSharedPreferenceChangeListener(changes);stop();super.onDestroy();}
}

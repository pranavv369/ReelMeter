package in.reelmeter;
import android.content.*;
import android.graphics.Point;
import android.view.*;
final class FloatMove implements View.OnTouchListener{
    final WindowManager wm;
    final WindowManager.LayoutParams lp;
    final SharedPreferences prefs;
    final String key;
    int mx,my,startX,startY;
    float x,y;boolean moved;
    FloatMove(View v,WindowManager wm,WindowManager.LayoutParams lp,SharedPreferences prefs,String key){
        this.wm=wm;this.lp=lp;this.prefs=prefs;this.key=key;
        lp.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        lp.gravity=Gravity.TOP|Gravity.LEFT;
        place();
        v.setOnTouchListener(this);
    }
    void place(){
        Point pt=new Point();wm.getDefaultDisplay().getSize(pt);
        lp.width=Math.min(lp.width,Math.max(1,pt.x));lp.height=Math.min(lp.height,Math.max(1,pt.y));
        mx=Math.max(1,pt.x-lp.width);my=Math.max(1,pt.y-lp.height);
        lp.x=Math.round(mx*prefs.getFloat(key+"X",.5f));
        lp.y=Math.round(my*prefs.getFloat(key+"Y",0f));
    }
    public boolean onTouch(View v,MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                moved=false;x=e.getRawX();y=e.getRawY();startX=lp.x;startY=lp.y;return true;
            case MotionEvent.ACTION_MOVE:
                if(!moved&&Math.hypot(e.getRawX()-x,e.getRawY()-y)<ViewConfiguration.get(v.getContext()).getScaledTouchSlop())return true;
                moved=true;
                lp.x=Milestones.clamp(startX+Math.round(e.getRawX()-x),mx);
                lp.y=Milestones.clamp(startY+Math.round(e.getRawY()-y),my);
                if(v.isAttachedToWindow())wm.updateViewLayout(v,lp);return true;
            case MotionEvent.ACTION_UP:
                if(!moved){v.performClick();return true;}
            case MotionEvent.ACTION_CANCEL:
                prefs.edit().putFloat(key+"X",lp.x/(float)mx).putFloat(key+"Y",lp.y/(float)my).apply();
        }
        return true;
    }
}

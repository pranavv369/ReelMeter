package in.reelmeter;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayDeque;
final class Notices {
    final Context context;
    final Handler h=new Handler(Looper.getMainLooper());
    final WindowManager wm;
    final ArrayDeque<String[]> items=new ArrayDeque<>();
    LinearLayout box;
    Notices(Context c,WindowManager m){context=c;wm=m;}
    int dp(int n){return Math.round(context.getResources().getDisplayMetrics().density*n);}
    void post(String title,String message){
        items.add(new String[]{title,message});
        if(box==null)next();
    }
    void clear(){items.clear();h.removeCallbacksAndMessages(null);remove();}
    void remove(){
        if(box!=null&&box.getParent()!=null)wm.removeViewImmediate(box);
        box=null;
    }
    void next(){
        remove();
        if(items.isEmpty())return;
        String[] lines=items.removeFirst();
        int accent=context.getSharedPreferences("meter",0).getInt("accent",0xffb5ff73);
        box=new LinearLayout(context);box.setOrientation(LinearLayout.VERTICAL);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        box.setPadding(dp(18),dp(11),dp(18),dp(11));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfa292739,0xfa101016});
        bg.setCornerRadius(dp(20));bg.setStroke(dp(1),0xff625e77);box.setBackground(bg);
        for(int i=0;i<2;i++){
            TextView text=new TextView(context);text.setGravity(Gravity.CENTER);
            text.setText(lines[i]);text.setTextSize(i==0?15:13);
            text.setTextColor(i==0?accent:Color.WHITE);
            if(i==0)text.setTypeface(Typeface.DEFAULT_BOLD);
            box.addView(text,new LinearLayout.LayoutParams(-1,-2));
        }
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(Math.min(dp(285),context.getResources().getDisplayMetrics().widthPixels-dp(24)),-2,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;lp.y=dp(94);
        try{wm.addView(box,lp);}catch(RuntimeException ex){remove();return;}
        box.setTranslationY(dp(14));box.setAlpha(0);
        box.animate().alpha(1).translationY(0).setDuration(230).start();
        h.postDelayed(()->box.animate().alpha(0).translationY(dp(8)).setDuration(180).start(),3850);
        h.postDelayed(this::next,4100);
    }
}

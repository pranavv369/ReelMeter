package in.reelmeter;
import java.util.Locale;
final class Trends {
    final int[] views=new int[14];
    final long[] ms=new long[14];
    long total(int start){long v=0;for(int i=start;i<start+7;i++)v+=views[i];return v;}
    long duration(int start){long v=0;for(int i=start;i<start+7;i++)v+=ms[i];return v;}
    static String time(long m){
        long s=m/1000;
        if(s<60)return s+"s";
        if(s<3600)return s/60+"m "+s%60+"s";
        return s/3600+"h "+s/60%60+"m";
    }
    static String change(long n,long past){
        if(past==0)return "No baseline";
        double d=100.0*(n-past)/past;
        return d==0?"Unchanged":String.format(Locale.US,"%+.1f%%",d);
    }
}

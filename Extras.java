package in.reelmeter;
final class Extras {
    int buzz;
    boolean pulse(long seconds){
        int n=(int)(seconds/30);
        if(n<=buzz)return false;
        buzz=n;return true;
    }
    static int colour(int count){return count<=30?0xffb5ff73:count<=60?0xffffae55:0xffff737d;}
    static String compare(int today,int yesterday){
        int d=today-yesterday;
        return d==0?"Same as yesterday":Math.abs(d)+(d>0?" more":" fewer")+" than yesterday";
    }
}

package in.reelmeter;
final class Milestones {
    int block;
    void reset(){block=0;}
    int time(long seconds){
        int next=(int)(seconds/600);
        if(next<=block)return 0;
        block=next;
        return block*10;
    }
    static boolean sparkle(int n){return n>0 && n%10==0;}
    static boolean pause(int n){return n>0 && n%30==0;}
    static int clamp(int value,int bound){return Math.max(0,Math.min(bound,value));}
}

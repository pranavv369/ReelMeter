package in.reelmeter;
class Gate {
    long last,hiddenAt=-1;
    int highest,position,index;
    boolean opening(long now){
        boolean fresh=hiddenAt<0 || now-hiddenAt>=1200;
        hiddenAt=-1;
        if(fresh)start(now);else last=now;
        return fresh;
    }
    void hide(long now){hiddenAt=now;}
    void start(long now){last=now;highest=position=0;index=-1;}
    boolean swipe(long now,int next){return swipe(now,next,0);}
    boolean swipe(long now,int next,int dy){
        if(next>=0 && next==index)return false;
        if(now-last<420){
            if(index<0 && next>=0)index=next;
            return false;
        }
        int direction=dy<0?-1:next>=0&&index>=0?Integer.compare(next,index):1;
        if(next<0 && dy==0)return false;
        if(next>=0)index=next;
        last=now;
        position+=direction;
        if(position<=highest)return false;
        highest=position;
        return true;
    }
}

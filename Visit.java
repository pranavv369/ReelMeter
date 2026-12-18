package in.reelmeter;
final class Visit {
    final Gate gate=new Gate();
    boolean active,reels;
    long started,last;
    long interval(long now){return active?Math.max(0,Math.min(2000,now-last)):0;}
    long ignoreUntil;
    boolean update(long now,boolean viewing,boolean page,int index){
        return update(now,viewing,page,index,0,false);
    }
    boolean update(long now,boolean viewing,boolean page,int index,int dy,boolean comments){
        if(!active){active=true;started=now;}
        last=now;
        if(comments){ignoreUntil=now+600;return false;}
        if(now<ignoreUntil)return false;
        boolean add=false;
        if(viewing&&!reels)add=gate.opening(now);
        else if(viewing&&page)add=gate.swipe(now,index,dy);
        else if(!viewing&&reels)gate.hide(now);
        reels=viewing;
        return add;
    }
    int seconds(long now){return active?(int)((now-started)/1000):0;}
    void leave(long now){
        if(reels)gate.hide(now);
        ignoreUntil=0;active=reels=false;
    }
}

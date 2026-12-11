package com.goal.daily;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import java.time.LocalDate;
import java.util.*;

public final class AttentionService extends Service {
    private static AttentionService active;
    private static final Map<Integer,Long> requested=new HashMap<>();
    private final Handler h=new Handler(Looper.getMainLooper());
    private final Map<Integer,Session> sessions=new HashMap<>();
    private MediaPlayer player;private AudioFocusRequest focus;private int playingId=Integer.MIN_VALUE;
    private PowerManager.WakeLock wake;private boolean foreground=false;
    private static final class Session{
        final int id,mode;final long due,start;final long[] offsets;int next=0;
        Session(int id,long due,int mode){this.id=id;this.due=due;this.mode=mode;start=SystemClock.elapsedRealtime();offsets=mode==1?new long[]{5000,60000,180000}:new long[]{5000,60000,180000,285000};}
        long end(){return start+(mode==1?190000:300000);}
        int burst(){return mode==1?10000:15000;}
    }
    static void begin(Context c,int id,long due,int mode){
        if(mode<1||!Reminders.soundEnabled(c,mode))return;
        requested.put(id,due);
        try{c.startForegroundService(new Intent(c,AttentionService.class).putExtra("id",id).putExtra("due",due).putExtra("mode",mode));}catch(RuntimeException e){requested.remove(id);android.util.Log.w("GOAL","Extra alert audio unavailable; initial notification posted",e);}
    }
    static void cancel(int id){requested.remove(id);if(active!=null)active.remove(id);}
    static void cancelAll(){requested.clear();if(active!=null){active.sessions.clear();active.finishIfEmpty();}}
    @Override public void onCreate(){super.onCreate();active=this;}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent i,int flags,int startId){
        if(!foreground){try{Reminders.channel(this);Notification n=new Notification.Builder(this,Reminders.SERVICE_CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle("GOAL · Reminder active").setContentText("Stop all to silence repeated alerts.").setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"Stop all",Reminders.action(this,Reminders.SESSION_ID,Reminders.STOP,0)).build()).build();startForeground(Reminders.SESSION_ID,n);foreground=true;}catch(RuntimeException e){stopSelf();return START_NOT_STICKY;}}
        if(i!=null){int id=i.getIntExtra("id",0),mode=i.getIntExtra("mode",0);long due=i.getLongExtra("due",0);if(id!=0&&mode>0&&mode<=2&&due>0&&Objects.equals(requested.get(id),due)){Session s=new Session(id,due,mode);if(valid(s)){sessions.put(id,s);if(wake==null){wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"GOAL:attention");wake.setReferenceCounted(false);}wake.acquire(310000);}}}
        if(sessions.isEmpty()){finishIfEmpty();return START_NOT_STICKY;}h.removeCallbacks(tick);h.post(tick);return START_NOT_STICKY;
    }
    private boolean valid(Session s){
        if(!GoalStore.enabled(this)||!Reminders.soundEnabled(this,s.mode)||!Objects.equals(requested.get(s.id),s.due))return false;
        if(s.id<0)return true;
        GoalStore.Goal g=GoalStore.find(GoalStore.load(this),s.id);
        return g!=null&&!g.done&&!g.resolved&&g.date.equals(LocalDate.now())&&g.due()==s.due&&g.mode==s.mode&&g.acknowledged!=s.due;
    }
    private final Runnable tick=new Runnable(){public void run(){
        long now=SystemClock.elapsedRealtime();
        for(Session s:new ArrayList<>(sessions.values())){
            if(!valid(s)||now>=s.end()){sessions.remove(s.id);requested.remove(s.id,s.due);if(playingId==s.id)stopAudio();continue;}
            if(s.next<s.offsets.length&&now>=s.start+s.offsets[s.next]){
                long target=s.start+s.offsets[s.next++];if(player==null&&now-target<=3000)play(s,(int)Math.min(s.burst(),s.end()-now));
            }
        }
        if(sessions.isEmpty())finishIfEmpty();else h.postDelayed(this,500);
    }};
    private void play(Session s,int duration){
        NotificationManager nm=getSystemService(NotificationManager.class);AudioManager am=getSystemService(AudioManager.class);
        if(nm.getCurrentInterruptionFilter()!=NotificationManager.INTERRUPTION_FILTER_ALL||am.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL||am.getStreamVolume(AudioManager.STREAM_NOTIFICATION)==0)return;
        NotificationChannel ch=Reminders.getChannel(this,s.mode);
        if(ch==null||ch.getSound()==null||duration<=0)return;
        try{
            focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(Reminders.attributes()).setOnAudioFocusChangeListener(change->{if(change<0)stopAudio();},h).build();
            if(am.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){focus=null;return;}
            player=new MediaPlayer();player.setAudioAttributes(Reminders.attributes());player.setDataSource(this,ch.getSound());player.setLooping(true);player.prepare();playingId=s.id;player.start();h.postDelayed(stopPulse,duration);
        }catch(Exception e){android.util.Log.w("GOAL","Could not play extra reminder burst",e);stopAudio();}
    }
    private final Runnable stopPulse=()->stopAudio();
    private void stopAudio(){h.removeCallbacks(stopPulse);if(player!=null){try{player.release();}catch(RuntimeException ignored){}player=null;}playingId=Integer.MIN_VALUE;if(focus!=null){getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);focus=null;}}
    private void remove(int id){sessions.remove(id);if(playingId==id)stopAudio();if(sessions.isEmpty())finishIfEmpty();}
    private void finishIfEmpty(){if(!sessions.isEmpty())return;h.removeCallbacks(tick);stopAudio();if(wake!=null&&wake.isHeld())wake.release();if(foreground){stopForeground(STOP_FOREGROUND_REMOVE);foreground=false;}stopSelf();}
    @Override public void onDestroy(){h.removeCallbacksAndMessages(null);sessions.clear();stopAudio();if(wake!=null&&wake.isHeld())wake.release();if(active==this)active=null;super.onDestroy();}
}

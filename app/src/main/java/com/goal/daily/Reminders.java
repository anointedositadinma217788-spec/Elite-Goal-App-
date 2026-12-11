package com.goal.daily;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

final class Reminders {
    static final String LEGACY="goal_reminders", CHANNEL="goal_attention_normal_v1", SERVICE_CHANNEL="goal_attention_session";
    static final String FIRE="com.goal.daily.FIRE", TEST="com.goal.daily.TEST", DAILY="com.goal.daily.DAILY", ACK="com.goal.daily.ACK", STOP="com.goal.daily.STOP", DONE="com.goal.daily.DONE", SNOOZE="com.goal.daily.SNOOZE";
    static final int TEST_ID=-1001, DAILY_ID=-1002, SESSION_ID=1100000000;
    static final String[] MODES={"Normal","Focus","Elite"};
    static final String[] CHANNELS={CHANNEL,"goal_attention_focus_v1","goal_attention_elite_v1"};
    static int mode(int m){return Math.max(0,Math.min(2,m));}
    static String modeName(int m){return MODES[mode(m)];}
    static String channelId(int m){return CHANNELS[mode(m)];}
    static Uri tone(Context c){return Uri.parse("content://"+c.getPackageName()+".sounds/attention");}
    static AudioAttributes attributes(){return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();}
    static void channel(Context c){
        NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel old=n.getNotificationChannel(LEGACY);
        for(int m=0;m<3;m++){
            if(n.getNotificationChannel(channelId(m))!=null)continue;
            int importance=NotificationManager.IMPORTANCE_HIGH;
            if(old!=null&&(old.getImportance()<NotificationManager.IMPORTANCE_HIGH||(Build.VERSION.SDK_INT>=29&&old.hasUserSetImportance())))importance=old.getImportance();
            NotificationChannel ch=new NotificationChannel(channelId(m),"GOAL · "+modeName(m),importance);
            ch.setDescription(m==0?"Distinctive sound and heads-up goal reminders":m==1?"Opt-in repeated focus alerts":"Opt-in bounded alarm-style alerts");
            ch.setVibrationPattern(m==0?new long[]{0,250,100,300,120,250}:new long[]{0,350,150,350,150,500});
            ch.enableVibration(old==null||old.shouldVibrate());
            Uri sound=tone(c);AudioAttributes attrs=attributes();
            if(old!=null&&(old.getSound()==null||(m==0&&Build.VERSION.SDK_INT>=30&&old.hasUserSetSound()))){sound=old.getSound();if(old.getAudioAttributes()!=null)attrs=old.getAudioAttributes();}
            ch.setSound(sound,attrs);n.createNotificationChannel(ch);
        }
        if(n.getNotificationChannel(SERVICE_CHANNEL)==null){NotificationChannel ch=new NotificationChannel(SERVICE_CHANNEL,"Active reminder session",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);n.createNotificationChannel(ch);}
    }
    static NotificationChannel getChannel(Context c,int m){channel(c);return c.getSystemService(NotificationManager.class).getNotificationChannel(channelId(m));}
    static PendingIntent alarm(Context c,int id){return action(c,id,FIRE,0);}
    static PendingIntent action(Context c,int id,String a,long due){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).setAction(a).putExtra("id",id).putExtra("due",due),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static PendingIntent open(Context c,int id,long due){return PendingIntent.getActivity(c,id,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("goalId",id).putExtra("due",due),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void cancel(Context c,int id){Countdown.cancel(c,id);c.getSystemService(AlarmManager.class).cancel(alarm(c,id));c.getSystemService(NotificationManager.class).cancel(id);AttentionService.cancel(id);}
    static void acknowledge(Context c,int id,long due){
        if(id<0){cancel(c,id);return;}
        List<GoalStore.Goal> list=GoalStore.load(c);GoalStore.Goal g=GoalStore.find(list,id);
        if(g==null||due<=0||g.due()!=due)return;
        g.acknowledged=due;g.delivered=due;GoalStore.save(c,list);cancel(c,id);
    }
    static boolean exact(Context c){return Build.VERSION.SDK_INT<31||c.getSystemService(AlarmManager.class).canScheduleExactAlarms();}
    static boolean appNotificationsAllowed(Context c){return (Build.VERSION.SDK_INT<33||c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)&&c.getSystemService(NotificationManager.class).areNotificationsEnabled();}
    static boolean notificationAllowed(Context c){return notificationAllowed(c,0);}
    static boolean notificationAllowed(Context c,int m){NotificationChannel ch=getChannel(c,m);return appNotificationsAllowed(c)&&ch!=null&&ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;}
    static boolean soundEnabled(Context c){return soundEnabled(c,0);}
    static boolean soundEnabled(Context c,int m){NotificationChannel ch=getChannel(c,m);return notificationAllowed(c,m)&&ch.getImportance()>=NotificationManager.IMPORTANCE_DEFAULT&&ch.getSound()!=null;}
    static boolean headsUpReady(Context c,int m){NotificationChannel ch=getChannel(c,m);return notificationAllowed(c,m)&&ch.getImportance()>=NotificationManager.IMPORTANCE_HIGH;}
    static boolean setAlarm(Context c,long at,PendingIntent pi){
        AlarmManager m=c.getSystemService(AlarmManager.class);
        try{if(exact(c))m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);return true;}
        catch(SecurityException e){try{m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);return true;}catch(RuntimeException ex){android.util.Log.e("GOAL","Cannot schedule reminder",ex);return false;}}
        catch(RuntimeException e){android.util.Log.e("GOAL","Cannot schedule reminder",e);return false;}
    }
    static boolean pending(Context c,GoalStore.Goal g){return GoalStore.enabled(c)&&!g.done&&!g.resolved&&GoalStore.validDay(g.date)&&g.due()>0&&g.delivered!=g.due()&&g.acknowledged!=g.due();}
    static void schedule(Context c,GoalStore.Goal g){AlarmManager m=c.getSystemService(AlarmManager.class);m.cancel(alarm(c,g.id));if(pending(c,g))setAlarm(c,Math.max(g.due(),System.currentTimeMillis()+500),alarm(c,g.id));Countdown.schedule(c,g);}
    static void deliverOverdue(Context c){
        if(!appNotificationsAllowed(c)||!GoalStore.enabled(c))return;
        List<GoalStore.Goal> goals=GoalStore.load(c);boolean changed=false;long now=System.currentTimeMillis();
        for(GoalStore.Goal g:goals){if(pending(c,g)&&g.due()<=now&&notify(c,g)){g.delivered=g.due();changed=true;c.getSystemService(AlarmManager.class).cancel(alarm(c,g.id));}}
        if(changed)GoalStore.save(c,goals);
        Countdown.recover(c,0);
    }
    static void rebuild(Context c){channel(c);if(!GoalStore.enabled(c))AttentionService.cancelAll();deliverOverdue(c);for(GoalStore.Goal g:GoalStore.load(c)){if(g.done||g.resolved||g.date.isBefore(LocalDate.now())||!GoalStore.enabled(c))cancel(c,g.id);else schedule(c,g);}scheduleDaily(c);}
    static Notification.Builder base(Context c,int id,int m,long due,String title,String message){
        return new Notification.Builder(c,channelId(m)).setSmallIcon(R.drawable.ic_notification).setColor(0xffffa329).setContentTitle(title).setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message)).setCategory(Notification.CATEGORY_REMINDER).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(open(c,id,due)).setAutoCancel(true).setDeleteIntent(action(c,id,ACK,due)).setShowWhen(true).setWhen(System.currentTimeMillis());
    }
    static boolean post(Context c,int id,int m,Notification n){if(!notificationAllowed(c,m))return false;try{c.getSystemService(NotificationManager.class).notify(id,n);return true;}catch(RuntimeException e){android.util.Log.e("GOAL","Notification failed",e);return false;}}
    static boolean notify(Context c,GoalStore.Goal g){
        Countdown.cancel(c,g.id);int m=mode(g.mode);long due=g.due();String time=Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("h:mm a",Locale.ENGLISH));
        long late=Math.max(0,(System.currentTimeMillis()-due)/60000L);String body=(late>=1?"Your goal was due "+late+" min ago. ":"It’s time to focus. ")+"Scheduled for "+time+" · "+modeName(m);
        Notification n=base(c,g.id,m,due,"GOAL DUE: "+g.title,body).addAction(new Notification.Action.Builder(null,"Start now",open(c,g.id,due)).build()).addAction(new Notification.Action.Builder(null,"Snooze 15m",action(c,g.id,SNOOZE,due)).build()).addAction(new Notification.Action.Builder(null,"Achieved",action(c,g.id,DONE,due)).build()).build();
        if(!post(c,g.id,m,n))return false;if(m>0)AttentionService.begin(c,g.id,due,m);return true;
    }
    static boolean testNow(Context c){return testNow(c,0);}
    static boolean testNow(Context c,int m){m=mode(m);int id=TEST_ID-m*10;long due=System.currentTimeMillis();cancel(c,id);boolean ok=post(c,id,m,base(c,id,m,due,"GOAL DUE: Reminder test","This is your "+modeName(m)+" alert. Tap Stop to acknowledge.").addAction(new Notification.Action.Builder(null,"Stop",action(c,id,ACK,due)).build()).build());if(ok&&m>0)AttentionService.begin(c,id,due,m);return ok;}
    static boolean testLater(Context c){return setAlarm(c,System.currentTimeMillis()+60000,action(c,TEST_ID,TEST,0));}
    static boolean dailyEnabled(Context c){return GoalStore.prefs(c).getBoolean("daily_checkin",false);}
    static LocalTime dailyTime(Context c){try{return LocalTime.parse(GoalStore.prefs(c).getString("daily_time","08:00"));}catch(Exception e){return LocalTime.of(8,0);}}
    static void scheduleDaily(Context c){
        PendingIntent pi=action(c,DAILY_ID,DAILY,0);c.getSystemService(AlarmManager.class).cancel(pi);if(!GoalStore.enabled(c)||!dailyEnabled(c))return;
        ZonedDateTime now=ZonedDateTime.now();ZonedDateTime next=now.toLocalDate().atTime(dailyTime(c)).atZone(now.getZone());if(!next.isAfter(now))next=now.toLocalDate().plusDays(1).atTime(dailyTime(c)).atZone(now.getZone());setAlarm(c,next.toInstant().toEpochMilli(),pi);
    }
    static void dailyFire(Context c){if(GoalStore.enabled(c)&&dailyEnabled(c)){String today=LocalDate.now().toString();if(!today.equals(GoalStore.prefs(c).getString("daily_last",""))&&post(c,DAILY_ID,0,base(c,DAILY_ID,0,0,"PLAN YOUR DAY","Open GOAL to review or plan today’s goals.").build()))GoalStore.prefs(c).edit().putString("daily_last",today).apply();}scheduleDaily(c);}
}

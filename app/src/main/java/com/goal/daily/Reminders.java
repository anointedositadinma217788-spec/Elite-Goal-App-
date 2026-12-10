package com.goal.daily;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;
import java.time.*;
import java.util.*;

final class Reminders {
    static final String CHANNEL="goal_reminders";
    static final String FIRE="com.goal.daily.FIRE", TEST="com.goal.daily.TEST", DAILY="com.goal.daily.DAILY";
    static final int TEST_ID=-1001, DAILY_ID=-1002;
    static void channel(Context c){
        NotificationManager n=c.getSystemService(NotificationManager.class);
        if(n.getNotificationChannel(CHANNEL)!=null)return;
        NotificationChannel ch=new NotificationChannel(CHANNEL,"Goal reminders",NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Scheduled goals and optional daily planning reminders");
        ch.enableVibration(true);
        ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build());
        n.createNotificationChannel(ch);
    }
    static PendingIntent alarm(Context c,int id){return action(c,id,FIRE);}
    static PendingIntent action(Context c,int id,String action){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).setAction(action).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static PendingIntent open(Context c,int id){return PendingIntent.getActivity(c,id,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void cancel(Context c,int id){c.getSystemService(AlarmManager.class).cancel(alarm(c,id));c.getSystemService(NotificationManager.class).cancel(id);}
    static boolean exact(Context c){return Build.VERSION.SDK_INT<31||c.getSystemService(AlarmManager.class).canScheduleExactAlarms();}
    static boolean appNotificationsAllowed(Context c){return (Build.VERSION.SDK_INT<33||c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)&&c.getSystemService(NotificationManager.class).areNotificationsEnabled();}
    static boolean notificationAllowed(Context c){channel(c);NotificationChannel ch=c.getSystemService(NotificationManager.class).getNotificationChannel(CHANNEL);return appNotificationsAllowed(c)&&ch!=null&&ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;}
    static boolean soundEnabled(Context c){channel(c);NotificationChannel ch=c.getSystemService(NotificationManager.class).getNotificationChannel(CHANNEL);return notificationAllowed(c)&&ch.getImportance()>=NotificationManager.IMPORTANCE_DEFAULT&&ch.getSound()!=null;}
    static boolean setAlarm(Context c,long at,PendingIntent pi){
        AlarmManager m=c.getSystemService(AlarmManager.class);
        try{if(exact(c))m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);return true;}
        catch(SecurityException e){try{m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);return true;}catch(RuntimeException ex){android.util.Log.e("GOAL","Cannot schedule reminder",ex);return false;}}
        catch(RuntimeException e){android.util.Log.e("GOAL","Cannot schedule reminder",e);return false;}
    }
    static boolean pending(Context c,GoalStore.Goal g){return GoalStore.enabled(c)&&!g.done&&!g.resolved&&GoalStore.validDay(g.date)&&g.due()>0&&g.delivered!=g.due();}
    static void schedule(Context c,GoalStore.Goal g){
        AlarmManager m=c.getSystemService(AlarmManager.class);m.cancel(alarm(c,g.id));if(!pending(c,g))return;
        setAlarm(c,Math.max(g.due(),System.currentTimeMillis()+500),alarm(c,g.id));
    }
    static void deliverOverdue(Context c){
        if(!notificationAllowed(c)||!GoalStore.enabled(c))return;
        List<GoalStore.Goal> goals=GoalStore.load(c);boolean changed=false;long now=System.currentTimeMillis();
        for(GoalStore.Goal g:goals){if(pending(c,g)&&g.due()<=now&&notify(c,g)){g.delivered=g.due();changed=true;c.getSystemService(AlarmManager.class).cancel(alarm(c,g.id));}}
        if(changed)GoalStore.save(c,goals);
    }
    static void rebuild(Context c){channel(c);deliverOverdue(c);for(GoalStore.Goal g:GoalStore.load(c)){if(g.done||g.resolved||g.date.isBefore(LocalDate.now())||!GoalStore.enabled(c))cancel(c,g.id);else schedule(c,g);}scheduleDaily(c);}
    static Notification.Builder base(Context c,int id,String title,String message){return new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle(title).setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message)).setCategory(Notification.CATEGORY_REMINDER).setContentIntent(open(c,id)).setAutoCancel(true);}
    static boolean post(Context c,int id,Notification n){if(!notificationAllowed(c))return false;try{c.getSystemService(NotificationManager.class).notify(id,n);return true;}catch(RuntimeException e){android.util.Log.e("GOAL","Notification failed",e);return false;}}
    static boolean notify(Context c,GoalStore.Goal g){if(!notificationAllowed(c))return false;return post(c,g.id,base(c,g.id,"Time for your goal",g.title).addAction(new Notification.Action.Builder(null,"Achieved",action(c,g.id,"com.goal.daily.DONE")).build()).addAction(new Notification.Action.Builder(null,"Snooze 15 min",action(c,g.id,"com.goal.daily.SNOOZE")).build()).build());}
    static boolean testNow(Context c){channel(c);return post(c,TEST_ID,base(c,TEST_ID,"GOAL notification test","Your notification channel is working.").build());}
    static boolean testLater(Context c){return setAlarm(c,System.currentTimeMillis()+60000,action(c,TEST_ID,TEST));}
    static boolean dailyEnabled(Context c){return GoalStore.prefs(c).getBoolean("daily_checkin",false);}
    static LocalTime dailyTime(Context c){try{return LocalTime.parse(GoalStore.prefs(c).getString("daily_time","08:00"));}catch(Exception e){return LocalTime.of(8,0);}}
    static void scheduleDaily(Context c){
        PendingIntent pi=action(c,DAILY_ID,DAILY);c.getSystemService(AlarmManager.class).cancel(pi);
        if(!GoalStore.enabled(c)||!dailyEnabled(c))return;
        ZonedDateTime now=ZonedDateTime.now();ZonedDateTime next=now.toLocalDate().atTime(dailyTime(c)).atZone(now.getZone());
        if(!next.isAfter(now))next=now.toLocalDate().plusDays(1).atTime(dailyTime(c)).atZone(now.getZone());
        setAlarm(c,next.toInstant().toEpochMilli(),pi);
    }
    static void dailyFire(Context c){if(GoalStore.enabled(c)&&dailyEnabled(c)){String today=LocalDate.now().toString();if(!today.equals(GoalStore.prefs(c).getString("daily_last",""))&&post(c,DAILY_ID,base(c,DAILY_ID,"Make today count","Open GOAL to review or plan today’s goals.").build()))GoalStore.prefs(c).edit().putString("daily_last",today).apply();}scheduleDaily(c);}
}

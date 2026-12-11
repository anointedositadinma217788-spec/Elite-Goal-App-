package com.goal.daily;

import android.app.*;
import android.content.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** One pending prep alarm per goal; stale stages collapse into the latest relevant alert. */
final class Countdown {
    static final String FIRE="com.goal.daily.PREP_FIRE", VIEW="com.goal.daily.PREP_VIEW", TAG="goal_countdown";
    static boolean eligible(Context c,GoalStore.Goal g){return GoalStore.enabled(c)&&!g.done&&!g.resolved&&GoalStore.validDay(g.date)&&g.snooze==0&&g.due()>0&&g.prepMask!=0&&g.delivered!=g.due()&&g.acknowledged!=g.due();}
    static void initialize(GoalStore.Goal g,long now){g.prepDue=g.due();g.prepSeen=g.prepDue>0?CountdownPlan.passed(g.prepDue,now):0;}
    static PendingIntent alarm(Context c,int id){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).setAction(FIRE).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void cancelAlarm(Context c,int id){c.getSystemService(AlarmManager.class).cancel(alarm(c,id));}
    static void cancel(Context c,int id){cancelAlarm(c,id);c.getSystemService(NotificationManager.class).cancel(TAG,id);}
    static void schedule(Context c,GoalStore.Goal g){
        cancelAlarm(c,g.id);
        long now=System.currentTimeMillis(),due=g.due();
        if(!eligible(c,g)||due<=now){c.getSystemService(NotificationManager.class).cancel(TAG,g.id);return;}
        if(g.prepDue!=due)return; // recovery initializes migrated or timezone-shifted goals
        long next=CountdownPlan.next(due,now,g.prepMask,g.prepSeen);
        if(next>0)Reminders.setAlarm(c,next,alarm(c,g.id));
    }
    static boolean post(Context c,GoalStore.Goal g,long now){
        if(!Reminders.notificationAllowed(c,0))return false;
        long due=g.due();if(due<=now)return false;
        int minutes=CountdownPlan.remainingMinutes(due,now);
        String time=Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("h:mm a",Locale.ENGLISH));
        String body=g.title+" · "+time+"\n"+CountdownPlan.guidance(minutes);
        PendingIntent view=PendingIntent.getActivity(c,g.id,new Intent(c,MainActivity.class).setAction(VIEW).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("goalId",g.id).putExtra("prepView",true),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,Reminders.CHANNEL).setSmallIcon(R.drawable.ic_notification).setColor(0xffffa329).setContentTitle(CountdownPlan.title(due,now)).setContentText(g.title+" · "+time).setStyle(new Notification.BigTextStyle().bigText(body)).setCategory(Notification.CATEGORY_REMINDER).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(view).setAutoCancel(true).setOnlyAlertOnce(false).setWhen(due).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true).setTimeoutAfter(due-now).addAction(new Notification.Action.Builder(null,"View goal",view).build()).build();
        try{c.getSystemService(NotificationManager.class).notify(TAG,g.id,n);return true;}catch(RuntimeException ex){android.util.Log.w("GOAL","Countdown notification blocked",ex);return false;}
    }
    /** Called by the alarm, foreground recovery, and boot/time-change rebuilding. */
    static void recover(Context c,int onlyId){
        long now=System.currentTimeMillis();List<GoalStore.Goal> list=GoalStore.load(c);boolean changed=false;List<GoalStore.Goal> reschedule=new ArrayList<>();
        for(GoalStore.Goal g:list){
            if(onlyId>0&&g.id!=onlyId)continue;
            if(!eligible(c,g)||g.due()<=now){cancel(c,g.id);continue;}
            long due=g.due();
            if(g.prepDue!=due){initialize(g,now);changed=true;reschedule.add(g);continue;}
            int passed=CountdownPlan.passed(due,now),unseen=passed&g.prepMask&~g.prepSeen;
            if(unseen!=0&&post(c,g,now)){g.prepSeen|=passed;changed=true;reschedule.add(g);}
            else if(onlyId>0)reschedule.add(g);
        }
        if(changed)GoalStore.save(c,list);
        for(GoalStore.Goal g:reschedule)schedule(c,g);
        if(onlyId>0&&GoalStore.find(list,onlyId)==null)cancel(c,onlyId);
    }
}

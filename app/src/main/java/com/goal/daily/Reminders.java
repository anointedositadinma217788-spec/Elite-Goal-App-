package com.goal.daily;

import android.app.*;
import android.content.*;
import android.os.Build;
import java.time.*;

final class Reminders {
    static final String CHANNEL="goal_reminders";
    static void channel(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel(CHANNEL,"Goal reminders",NotificationManager.IMPORTANCE_HIGH));}
    static PendingIntent alarm(Context c,int id){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).setAction("com.goal.daily.FIRE").putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static PendingIntent action(Context c,int id,String action){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).setAction(action).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void cancel(Context c,int id){c.getSystemService(AlarmManager.class).cancel(alarm(c,id));c.getSystemService(NotificationManager.class).cancel(id);}
    static boolean exact(Context c){return Build.VERSION.SDK_INT<31||c.getSystemService(AlarmManager.class).canScheduleExactAlarms();}
    static boolean notificationAllowed(Context c){return c.getSystemService(NotificationManager.class).areNotificationsEnabled();}
    static void schedule(Context c,GoalStore.Goal g){AlarmManager m=c.getSystemService(AlarmManager.class);m.cancel(alarm(c,g.id));if(!GoalStore.enabled(c)||g.done||g.resolved||!GoalStore.validDay(g.date)||g.due()<=0||g.delivered==g.due())return;long due=g.due(),now=System.currentTimeMillis();if(due<now&&!g.date.equals(LocalDate.now()))return;long at=Math.max(due,now+1000);try{if(exact(c))m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,alarm(c,g.id));else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,alarm(c,g.id));}catch(SecurityException e){m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,alarm(c,g.id));}}
    static void rebuild(Context c){channel(c);for(GoalStore.Goal g:GoalStore.load(c)){if(g.done||g.resolved||g.date.isBefore(LocalDate.now())||!GoalStore.enabled(c))cancel(c,g.id);else schedule(c,g);}}
    static boolean notify(Context c,GoalStore.Goal g){if(!notificationAllowed(c))return false;channel(c);PendingIntent open=PendingIntent.getActivity(c,g.id,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("goalId",g.id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle("Time for your goal").setContentText(g.title).setStyle(new Notification.BigTextStyle().bigText(g.title)).setContentIntent(open).setAutoCancel(true).addAction(new Notification.Action.Builder(null,"Achieved",action(c,g.id,"com.goal.daily.DONE")).build()).addAction(new Notification.Action.Builder(null,"Snooze 15 min",action(c,g.id,"com.goal.daily.SNOOZE")).build()).build();try{c.getSystemService(NotificationManager.class).notify(g.id,n);return true;}catch(SecurityException e){return false;}}
}

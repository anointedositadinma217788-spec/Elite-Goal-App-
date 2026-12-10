package com.goal.daily;
import android.content.*;
import java.time.*;
import java.util.*;
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){
        String a=i.getAction();
        if(Reminders.TEST.equals(a)){Reminders.testNow(c);return;}
        if(Reminders.DAILY.equals(a)){Reminders.dailyFire(c);return;}
        List<GoalStore.Goal> list=GoalStore.load(c);GoalStore.Goal g=GoalStore.find(list,i.getIntExtra("id",-1));if(g==null)return;
        if(g.date.isBefore(LocalDate.now())||g.done||g.resolved){Reminders.cancel(c,g.id);return;}
        if("com.goal.daily.DONE".equals(a)){g.done=true;g.snooze=0;GoalStore.save(c,list);Reminders.cancel(c,g.id);}
        else if("com.goal.daily.SNOOZE".equals(a)){long next=System.currentTimeMillis()+15*60*1000L;long midnight=g.date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();Reminders.cancel(c,g.id);if(next<midnight){g.snooze=next;g.delivered=0;GoalStore.save(c,list);Reminders.schedule(c,g);}}
        else if(Reminders.FIRE.equals(a)&&Reminders.pending(c,g)){if(g.due()>System.currentTimeMillis()){Reminders.schedule(c,g);return;}if(Reminders.notify(c,g)){g.delivered=g.due();GoalStore.save(c,list);}}
    }
}

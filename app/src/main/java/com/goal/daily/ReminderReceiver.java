package com.goal.daily;
import android.content.*;
import java.time.*;
import java.util.*;
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){List<GoalStore.Goal> list=GoalStore.load(c);GoalStore.Goal g=GoalStore.find(list,i.getIntExtra("id",-1));if(g==null)return;String a=i.getAction();if(g.date.isBefore(LocalDate.now())||g.done||g.resolved){Reminders.cancel(c,g.id);return;}if("com.goal.daily.DONE".equals(a)){g.done=true;g.snooze=0;GoalStore.save(c,list);Reminders.cancel(c,g.id);}else if("com.goal.daily.SNOOZE".equals(a)){long next=System.currentTimeMillis()+15*60*1000L;long midnight=g.date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();Reminders.cancel(c,g.id);if(next<midnight){g.snooze=next;g.delivered=0;GoalStore.save(c,list);Reminders.schedule(c,g);}}else if("com.goal.daily.FIRE".equals(a)&&GoalStore.enabled(c)&&g.due()>0&&g.delivered!=g.due()){if(g.due()>System.currentTimeMillis()+1000){Reminders.schedule(c,g);return;}if(Reminders.notify(c,g)){g.delivered=g.due();GoalStore.save(c,list);}}}
}

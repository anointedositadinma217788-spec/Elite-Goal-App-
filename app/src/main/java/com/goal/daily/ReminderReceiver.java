package com.goal.daily;
import android.content.*;
import java.time.*;
import java.util.*;
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){
        String a=i.getAction();int id=i.getIntExtra("id",-1);long due=i.getLongExtra("due",0);
        if(Countdown.FIRE.equals(a)){Countdown.recover(c,id);return;}
        if(Reminders.TEST.equals(a)){Reminders.testNow(c);return;}
        if(Reminders.DAILY.equals(a)){Reminders.dailyFire(c);return;}
        if(Reminders.STOP.equals(a)){AttentionService.cancelAll();return;}
        if(Reminders.ACK.equals(a)){Reminders.acknowledge(c,id,due);return;}
        List<GoalStore.Goal> list=GoalStore.load(c);GoalStore.Goal g=GoalStore.find(list,id);if(g==null)return;
        if(g.date.isBefore(LocalDate.now())||g.done||g.resolved){Reminders.cancel(c,g.id);return;}
        if(Reminders.DONE.equals(a)||Reminders.SNOOZE.equals(a)){
            if(due<=0||g.due()!=due)return;
            if(Reminders.DONE.equals(a)){g.done=true;g.acknowledged=due;g.snooze=0;GoalStore.save(c,list);Reminders.cancel(c,g.id);}
            else{long next=System.currentTimeMillis()+15*60*1000L;long midnight=g.date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();Reminders.cancel(c,g.id);g.acknowledged=due;g.delivered=due;if(next<midnight){g.snooze=next;g.delivered=0;g.acknowledged=0;}GoalStore.save(c,list);if(next<midnight)Reminders.schedule(c,g);}
        }else if(Reminders.FIRE.equals(a)&&Reminders.pending(c,g)){if(g.due()>System.currentTimeMillis()){Reminders.schedule(c,g);return;}if(Reminders.notify(c,g)){g.delivered=g.due();GoalStore.save(c,list);}}
    }
}

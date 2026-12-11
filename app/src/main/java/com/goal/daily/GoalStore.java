package com.goal.daily;

import android.content.Context;
import org.json.*;
import java.time.*;
import java.util.*;

final class GoalStore {
    static final class Goal {
        int id; String title; LocalDate date; boolean done, resolved; String time; long snooze; long delivered; long acknowledged; int mode=0; int prepMask=CountdownPlan.ALL, prepSeen=0; long prepDue=0;
        Goal(int id,String title,LocalDate date,String time){ this.id=id;this.title=title;this.date=date;this.time=time; }
        long due(){ if(snooze>0)return snooze; if(time==null||time.isEmpty())return 0; return date.atTime(LocalTime.parse(time)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(); }
        JSONObject json() throws JSONException {return new JSONObject().put("id",id).put("title",title).put("date",date.toString()).put("done",done).put("resolved",resolved).put("time",time==null?"":time).put("snooze",snooze).put("delivered",delivered).put("acknowledged",acknowledged).put("mode",mode).put("prepMask",prepMask).put("prepSeen",prepSeen).put("prepDue",prepDue);}
        static Goal read(JSONObject o)throws JSONException{Goal g=new Goal(o.getInt("id"),o.getString("title"),LocalDate.parse(o.getString("date")),o.optString("time",""));g.done=o.optBoolean("done");g.resolved=o.optBoolean("resolved");g.snooze=o.optLong("snooze");g.delivered=o.optLong("delivered");g.acknowledged=o.optLong("acknowledged");g.mode=Math.max(0,Math.min(2,o.optInt("mode",0)));g.prepMask=o.optInt("prepMask",CountdownPlan.ALL)&CountdownPlan.ALL;g.prepSeen=o.optInt("prepSeen",0)&CountdownPlan.ALL;g.prepDue=o.optLong("prepDue",0);return g;}
    }
    static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("goal",Context.MODE_PRIVATE);}
    static List<Goal> load(Context c){List<Goal> list=new ArrayList<>();try{JSONArray a=new JSONArray(prefs(c).getString("goals","[]"));for(int i=0;i<a.length();i++)list.add(Goal.read(a.getJSONObject(i)));}catch(Exception e){android.util.Log.e("GOAL","Read goals",e);}return list;}
    static void save(Context c,List<Goal> list){JSONArray a=new JSONArray();try{for(Goal g:list)a.put(g.json());prefs(c).edit().putString("goals",a.toString()).commit();}catch(JSONException e){throw new IllegalStateException(e);}}
    static int nextId(Context c){int id=prefs(c).getInt("next",1);prefs(c).edit().putInt("next",id+1).commit();return id;}
    static Goal find(List<Goal> list,int id){for(Goal g:list)if(g.id==id)return g;return null;}
    static boolean enabled(Context c){return prefs(c).getBoolean("reminders",true);}
    static boolean validDay(LocalDate d){LocalDate now=LocalDate.now();return !d.isBefore(now)&&!d.isAfter(now.plusDays(2));}
    static List<Goal> unresolved(List<Goal> list){List<Goal> result=new ArrayList<>();for(Goal g:list)if(!g.done&&!g.resolved&&g.date.isBefore(LocalDate.now()))result.add(g);return result;}
}

package com.goal.daily;

/** Pure countdown math; all time inputs are epoch milliseconds. */
final class CountdownPlan {
    static final int[] MINUTES={60,30,10,5,2};
    static final int ALL=(1<<MINUTES.length)-1;
    static long at(long due,int i){return due-MINUTES[i]*60000L;}
    static int passed(long due,long now){int mask=0;for(int i=0;i<MINUTES.length;i++)if(at(due,i)<=now)mask|=1<<i;return mask;}
    static int latest(int mask){return mask==0?-1:31-Integer.numberOfLeadingZeros(mask);}
    static long next(long due,long now,int enabled,int seen){for(int i=0;i<MINUTES.length;i++)if((enabled&(1<<i))!=0&&(seen&(1<<i))==0&&at(due,i)>now)return at(due,i);return 0;}
    static int remainingMinutes(long due,long now){return (int)Math.max(1,(due-now+59999)/60000);}
    static String title(long due,long now){
        int m=remainingMinutes(due,now);
        if(m==60)return "ONE HOUR TO GO";
        if(m<=2)return m==1?"FINAL COUNTDOWN · 1 MIN LEFT":"FINAL COUNTDOWN · 2 MIN LEFT";
        if(m<=5)return "ALMOST TIME · "+m+" MIN LEFT";
        if(m<=10)return "GET READY · "+m+" MIN LEFT";
        return m+" MINUTES TO GO";
    }
    static String guidance(int minutes){if(minutes<=2)return "Your goal is about to begin.";if(minutes<=5)return "Prepare what you need.";if(minutes<=10)return "Get ready for your goal.";if(minutes<=30)return "Start wrapping up your current activities.";return "Plan ahead for your upcoming goal.";}
}

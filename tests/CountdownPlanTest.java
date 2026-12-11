package com.goal.daily;
public final class CountdownPlanTest {
    static void check(boolean pass,String label){if(!pass)throw new AssertionError(label);}
    public static void main(String[] args){
        long due=10_000_000L, m=60_000L;
        check(CountdownPlan.ALL==31,"five stage bits");
        check(CountdownPlan.next(due,due-61*m,31,0)==due-60*m,"first stage");
        check(CountdownPlan.passed(due,due-60*m)==1,"exact boundary");
        check(CountdownPlan.passed(due,due-7*m)==7,"late stages collapse");
        check(CountdownPlan.latest(7)==2,"latest late stage");
        check(CountdownPlan.next(due,due-7*m,31,7)==due-5*m,"next five min");
        check(CountdownPlan.next(due,due-7*m,16,7)==due-2*m,"disabled stages skipped");
        check(CountdownPlan.next(due,due-1*m,31,31)==0,"no future stage");
        check(CountdownPlan.next(due,due-61*m,0,0)==0,"all disabled");
        check(CountdownPlan.remainingMinutes(due,due-61000)==2,"round remaining up");
        check(CountdownPlan.title(due,due-60*m).equals("ONE HOUR TO GO"),"one hour message");
        check(CountdownPlan.title(due,due-4*m).contains("4 MIN"),"late message reflects actual remaining");
        check(CountdownPlan.title(due,due-30000).contains("1 MIN"),"sub-minute");
        System.out.println("CountdownPlan: 13 assertions passed");
    }
}

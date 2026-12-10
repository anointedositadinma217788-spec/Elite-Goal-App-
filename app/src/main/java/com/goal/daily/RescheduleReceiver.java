package com.goal.daily;
import android.content.*;
public class RescheduleReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){Reminders.rebuild(c);} }

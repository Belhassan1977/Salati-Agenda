package org.salati.agenda;
import android.content.*;
public class Boot extends BroadcastReceiver {public void onReceive(Context c,Intent i){MainActivity.schedulePrayers(c);MainActivity.scheduleEvents(c);if(MainActivity.prefs(c).getBoolean("watchEnabled",false))AlarmWatch.start(c);}}
package org.salati.agenda;
import android.content.*;
public class Boot extends BroadcastReceiver {public void onReceive(Context c,Intent i){MainActivity.schedulePrayers(c);MainActivity.scheduleEvents(c);}}
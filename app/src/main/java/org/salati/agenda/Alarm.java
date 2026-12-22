package org.salati.agenda;
import android.app.*;import android.content.*;import android.media.*;import android.os.*;
public class Alarm extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
 if("refresh".equals(i.getStringExtra("title"))){MainActivity.schedulePrayers(c);return;}
 NotificationManager n=c.getSystemService(NotificationManager.class);
 NotificationChannel ch=new NotificationChannel("reminders","Prayer and appointments",NotificationManager.IMPORTANCE_HIGH);
 ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());n.createNotificationChannel(ch);
 PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 n.notify(i.getIntExtra("id",0),new Notification.Builder(c,"reminders").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(i.getStringExtra("title")).setContentText("صلاتي ومواعيدي").setContentIntent(open).setAutoCancel(true).build());
 }
}
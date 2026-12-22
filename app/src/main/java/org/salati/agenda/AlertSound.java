package org.salati.agenda;
import android.app.*;import android.content.*;import android.media.*;import android.os.*;
public class AlertSound extends Service {
 static final String CHANNEL="active_alarm_v1";static final int NOTIFICATION=900;
 MediaPlayer player;ToneGenerator tone;PowerManager.WakeLock wake;final Handler handler=new Handler(Looper.getMainLooper());
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int startId){if(i==null||"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}String title=i.getStringExtra("title");int id=i.getIntExtra("id",0);releaseSound();NotificationManager nm=getSystemService(NotificationManager.class);NotificationChannel ch=new NotificationChannel(CHANNEL,"تنبيه نشط / Alarme active",NotificationManager.IMPORTANCE_HIGH);ch.setSound(null,null);ch.enableVibration(false);nm.createNotificationChannel(ch);
 PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 PendingIntent stop=PendingIntent.getService(this,901,new Intent(this,AlertSound.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 try{startForeground(NOTIFICATION,new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.ic_salati_notification).setContentTitle(title).setContentText("إيقاف التنبيه / Arrêter").setCategory(Notification.CATEGORY_ALARM).setOngoing(true).setContentIntent(open).addAction(new Notification.Action.Builder(null,"إيقاف / Arrêter",stop).build()).build());}catch(Exception e){MainActivity.prefs(this).edit().putString("audioStatus","Foreground: "+e.getClass().getSimpleName()).apply();stopSelf();return START_NOT_STICKY;}
 try{wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"SalatiAgenda:alert");wake.acquire(35000);}catch(Exception ignored){}
 AudioManager am=getSystemService(AudioManager.class);int volume=am.getStreamVolume(AudioManager.STREAM_ALARM);String info="Volume "+volume+"/"+am.getStreamMaxVolume(AudioManager.STREAM_ALARM);
 try{android.net.Uri uri=RingtoneManager.getActualDefaultRingtoneUri(this,RingtoneManager.TYPE_ALARM);if(uri==null)uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);player=new MediaPlayer();player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());player.setDataSource(this,uri);player.setLooping(true);player.setOnErrorListener((mp,w,x)->{fallback(info);return true;});player.prepare();player.start();MainActivity.prefs(this).edit().putString("audioStatus","MediaPlayer started · "+info).apply();}catch(Exception ex){fallback(info);}
 handler.postDelayed(()->stopSelf(),Alarm.isPrePrayer(id)?5000:Alarm.isPrayer(id)?25000:15000);return START_NOT_STICKY;
 }
 void fallback(String info){if(player!=null){try{player.release();}catch(Exception ignored){}player=null;}try{if(tone!=null)tone.release();tone=new ToneGenerator(AudioManager.STREAM_ALARM,90);boolean ok=tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,5000);MainActivity.prefs(this).edit().putString("audioStatus","ToneGenerator "+ok+" · "+info).apply();}catch(Exception e){MainActivity.prefs(this).edit().putString("audioStatus","Audio: "+e.getClass().getSimpleName()+" · "+info).apply();}}
 void releaseSound(){handler.removeCallbacksAndMessages(null);if(player!=null){try{player.release();}catch(Exception ignored){}player=null;}if(tone!=null){tone.release();tone=null;}if(wake!=null){if(wake.isHeld())wake.release();wake=null;}}
 @Override public void onDestroy(){releaseSound();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}

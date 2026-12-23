package org.salati.agenda;
import java.time.*;import java.time.temporal.ChronoUnit;import org.json.*;
class Recurrence {
 static long at(JSONObject o,LocalDate d){ZonedDateTime z=Instant.ofEpochMilli(o.optLong("when")).atZone(ZoneId.systemDefault());LocalDate base=z.toLocalDate();if(d.isBefore(base))return -1;int r=o.optInt("repeat",0);boolean ok=false;switch(r){case 0:ok=d.equals(base);break;case 1:ok=true;break;case 2:ok=ChronoUnit.DAYS.between(base,d)%7==0;break;case 3:ok=d.getDayOfMonth()==Math.min(base.getDayOfMonth(),d.lengthOfMonth());break;case 4:ok=d.getMonth()==base.getMonth()&&d.getDayOfMonth()==Math.min(base.getDayOfMonth(),d.lengthOfMonth());break;}return ok?d.atTime(z.toLocalTime()).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli():-1;}
 static boolean done(JSONObject o,LocalDate d){if(o.optInt("repeat",0)==0)return o.optBoolean("done");JSONObject dates=o.optJSONObject("completedDates");return dates!=null&&dates.optBoolean(d.toString());}
 static void setDone(JSONObject o,LocalDate d,boolean done)throws JSONException{if(o.optInt("repeat",0)==0){o.put("done",done);return;}JSONObject dates=o.optJSONObject("completedDates");if(dates==null)dates=new JSONObject();if(done)dates.put(d.toString(),true);else dates.remove(d.toString());o.put("completedDates",dates);}
 static long nextOrBase(JSONObject o){long now=System.currentTimeMillis();LocalDate d=LocalDate.now();for(int k=0;k<740;k++){long at=at(o,d.plusDays(k));if(at>=now&&!done(o,d.plusDays(k)))return at;}return o.optLong("when");}
}

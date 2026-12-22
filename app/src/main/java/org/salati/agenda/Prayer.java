package org.salati.agenda;
import java.time.*;
class Prayer {
 static double rad(double x){return Math.toRadians(x);}
 static double deg(double x){return Math.toDegrees(x);}
 static double angle(double lat,double dec,double alt){double c=(Math.sin(rad(alt))-Math.sin(rad(lat))*Math.sin(rad(dec)))/(Math.cos(rad(lat))*Math.cos(rad(dec)));return Math.abs(c)>1?Double.NaN:deg(Math.acos(c))/15;}
 static ZonedDateTime[] times(LocalDate d,double lat,double lon,double fajr,double isha,int asr,int ishaMinutes){
 double g=2*Math.PI/365*(d.getDayOfYear()-1);
 double eq=229.18*(.000075+.001868*Math.cos(g)-.032077*Math.sin(g)-.014615*Math.cos(2*g)-.040849*Math.sin(2*g));
 double dec=deg(.006918-.399912*Math.cos(g)+.070257*Math.sin(g)-.006758*Math.cos(2*g)+.000907*Math.sin(2*g)-.002697*Math.cos(3*g)+.00148*Math.sin(3*g));
 double noon=12-lon/15-eq/60, rise=angle(lat,dec,-.833);
 double f=angle(lat,dec,-fajr),i=angle(lat,dec,-isha),a=angle(lat,dec,deg(Math.atan(1/(asr+Math.tan(rad(Math.abs(lat-dec)))))));
 if(Double.isNaN(rise))return new ZonedDateTime[0];
 double night=24-2*rise;
 if(Double.isNaN(f))f=rise+night*fajr/60;
 if(Double.isNaN(i))i=rise+night*isha/60;
 double[] h={noon-f,noon-rise,noon+1.0/60,noon+a,noon+rise,ishaMinutes>0?noon+rise+ishaMinutes/60.0:noon+i};
 ZonedDateTime[] out=new ZonedDateTime[6];
 for(int k=0;k<6;k++)out[k]=d.atStartOfDay(ZoneOffset.UTC).plusMinutes(Math.round(h[k]*60)).withZoneSameInstant(ZoneId.systemDefault());
 return out;
 }
}
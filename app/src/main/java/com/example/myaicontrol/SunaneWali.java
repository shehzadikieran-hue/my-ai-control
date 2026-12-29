package com.example.myaicontrol;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.app.Notification;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
public class SunaneWali extends NotificationListenerService {
 TextToSpeech tts; String akhri=""; long waqt=0;
 public void onCreate(){super.onCreate();
  tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("ur","PK"));tts.setSpeechRate(0.95f);tts.setPitch(1.1f);}});}
 public void onNotificationPosted(StatusBarNotification sbn){
  String p=sbn.getPackageName();
  if(!(p.contains("whatsapp")||p.contains("messaging")||p.contains("mms")||p.contains("dialer")||p.contains("telecom")||p.contains("telegram")||p.contains("messenger")))return;
  Bundle b=sbn.getNotification().extras;
  String title=b.getString(Notification.EXTRA_TITLE,"");
  CharSequence txt=b.getCharSequence(Notification.EXTRA_TEXT,"");
  String msg=(title+" "+txt).trim();
  if(msg.length()<2)return;
  long ab=System.currentTimeMillis();
  if(msg.equals(akhri)&&ab-waqt<15000)return;
  akhri=msg;waqt=ab;
  String bolna;
  if(p.contains("dialer")||p.contains("telecom"))bolna="کال آ رہی ہے، "+msg;
  else bolna="نیا میسج، "+msg;
  if(tts!=null)tts.speak(bolna,TextToSpeech.QUEUE_ADD,null,"n");
 }
 public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}

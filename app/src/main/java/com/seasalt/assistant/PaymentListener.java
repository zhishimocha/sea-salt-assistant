package com.seasalt.assistant;
import android.app.Notification;
import android.os.Bundle;
import android.service.notification.*;
public class PaymentListener extends NotificationListenerService {
 @Override public void onNotificationPosted(StatusBarNotification n){
  if(!PaymentParser.SOURCES.containsKey(n.getPackageName()))return;
  Notification notification=n.getNotification();if(notification==null||(notification.flags&Notification.FLAG_GROUP_SUMMARY)!=0)return;
  Bundle b=notification.extras;if(b==null)return;String title=String.valueOf(b.getCharSequence(Notification.EXTRA_TITLE,""));String text=String.valueOf(b.getCharSequence(Notification.EXTRA_BIG_TEXT,b.getCharSequence(Notification.EXTRA_TEXT,"")));
  PaymentParser.Result parsed=PaymentParser.parse(n.getPackageName(),title+"\n"+text);if(parsed!=null)QueueStore.add(this,n.getKey(),n.getPostTime(),parsed);
 }
}
package com.seasalt.assistant;
import android.content.*;
import org.json.*;
import java.util.*;
import java.text.SimpleDateFormat;
final class QueueStore {
 static final String PREF="local_payment_queue";
 static synchronized JSONArray read(Context c){try{return new JSONArray(c.getSharedPreferences(PREF,0).getString("items","[]"));}catch(Exception e){return new JSONArray();}}
 static synchronized void write(Context c,JSONArray a){c.getSharedPreferences(PREF,0).edit().putString("items",a.toString()).commit();}
 static synchronized void add(Context c,String key,long when,PaymentParser.Result r){try{
  JSONArray a=read(c);String id=UUID.nameUUIDFromBytes((key+":"+when+":"+r.cents).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
  for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(id.equals(x.optString("id")))return;}
  JSONObject item=new JSONObject();item.put("id",id);item.put("timestamp",when);item.put("date",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(when)));item.put("time",new SimpleDateFormat("HH:mm:ss",Locale.US).format(new Date(when)));item.put("timeSource","notification");item.put("amountCents",r.cents);item.put("platform",r.platform);item.put("method",r.method);item.put("merchant",r.merchant);a.put(item);write(c,a);
 }catch(JSONException e){}}
 static synchronized void remove(Context c,String id){JSONArray a=read(c),b=new JSONArray();for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);if(x!=null&&!id.equals(x.optString("id")))b.put(x);}write(c,b);}
}
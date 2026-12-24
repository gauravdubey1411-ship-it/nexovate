package studio.nexovate.jarvis;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.ContactsContract;
import android.provider.AlarmClock;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.net.*;
import javax.net.ssl.*;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.security.cert.CertificateException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
 private EditText command, token, host, fingerprint; private volatile String deviceToken="", macHost="", pin=""; private final Handler pollHandler=new Handler(Looper.getMainLooper()); private boolean polling=false, active=false, dialogOpen=false; private final Runnable pollTick=new Runnable(){public void run(){if(active){poll();pollHandler.postDelayed(this,5000);}}}; private TextView response; private TextToSpeech tts; private boolean speechReady; private SpeechRecognizer recognizer; private final ExecutorService worker=Executors.newSingleThreadExecutor(); private String pendingCall;
 private final int ink=Color.rgb(235,249,250), accent=Color.rgb(114,229,238);
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(9,14,20));getWindow().setNavigationBarColor(Color.rgb(9,14,20));
  ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(42),dp(24),dp(24));root.setBackgroundColor(Color.rgb(9,14,20));scroll.addView(root);setContentView(scroll);
  root.addView(label("NEXOVATE / JARVIS",14,accent));TextView h=label("At your service.",34,ink);h.setTypeface(null,Typeface.BOLD);h.setPadding(0,dp(28),0,dp(18));root.addView(h);root.addView(label("Native mobile actions · shared intelligence",14,ink));
  command=new EditText(this);command.setHint("Jarvis, call Gaurav");command.setTextColor(ink);command.setSingleLine(false);root.addView(command);
  LinearLayout row=new LinearLayout(this);Button mic=button("Speak"),go=button("Execute");row.addView(mic,new LinearLayout.LayoutParams(0,dp(56),1));row.addView(go,new LinearLayout.LayoutParams(0,dp(56),1));root.addView(row);mic.setOnClickListener(v->listen());go.setOnClickListener(v->execute(command.getText().toString()));
  response=label("Ready. Calls work locally. Other commands can use your paired Mac.",17,ink);response.setPadding(0,dp(20),0,dp(24));root.addView(response);
  root.addView(label("WIRELESS MAC CONNECTION",13,accent));
  host=new EditText(this);host.setHint("Mac IP (from Mac console)");host.setSingleLine();root.addView(host);
  fingerprint=new EditText(this);fingerprint.setHint("TLS SHA-256 fingerprint");fingerprint.setSingleLine();root.addView(fingerprint);
  token=new EditText(this);token.setHint("One-time pairing code");token.setSingleLine();token.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);root.addView(token);
  Button pair=button("Pair over Wi-Fi");root.addView(pair);pair.setOnClickListener(v->pair());
  Button disconnect=button("Forget connection on this phone");root.addView(disconnect);disconnect.setOnClickListener(v->{deviceToken="";token.setText("");say("Disconnected locally. Revoke this device on Mac to invalidate its credential.");});
  root.addView(label("Same trusted Wi-Fi. Copy IP, fingerprint and one-time code directly from your Mac. No USB or debugging. Keep this app open to receive requests.",13,ink));
  tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS){tts.setLanguage(Locale.forLanguageTag("en-IN"));speechReady=true;}});
 }
 private void say(String message){response.setText(message);if(speechReady)tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"jarvis");}
 private boolean has(String p){return checkSelfPermission(p)==PackageManager.PERMISSION_GRANTED;}
 private void listen(){if(!has(Manifest.permission.RECORD_AUDIO)){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},10);return;}if(recognizer!=null)recognizer.destroy();
  if(Build.VERSION.SDK_INT>=31&&SpeechRecognizer.isOnDeviceRecognitionAvailable(this))recognizer=SpeechRecognizer.createOnDeviceSpeechRecognizer(this);else {new AlertDialog.Builder(this).setMessage("On-device recognition is unavailable. Your installed speech service may send audio online. Continue?").setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->{if(SpeechRecognizer.isRecognitionAvailable(this)){recognizer=SpeechRecognizer.createSpeechRecognizer(this);startRecognition();}else say("Speech recognition is not installed.");}).show();return;}startRecognition();}
 private void startRecognition(){recognizer.setRecognitionListener(new RecognitionListener(){public void onReadyForSpeech(Bundle b){response.setText("Listening…");}public void onBeginningOfSpeech(){}public void onRmsChanged(float f){}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){}public void onError(int e){say("Speech recognition error "+e+". You can type instead.");}public void onResults(Bundle b){ArrayList<String> list=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(list!=null&&!list.isEmpty()){command.setText(list.get(0));execute(list.get(0));}}public void onPartialResults(Bundle b){}public void onEvent(int t,Bundle b){}});Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN");recognizer.startListening(i);}
 private void execute(String raw){String s=raw.trim().replaceFirst("(?i)^(hey\\s+)?jarvis[, ]+", "");if(s.isEmpty())return;String lower=s.toLowerCase(Locale.ROOT);
  if(lower.startsWith("call ")){if(lower.contains(" and tell ")||lower.contains(" and say ")){say("I can place the call, but Android does not allow this app to speak into a SIM call. Say call followed by a name, or send a message yourself.");return;}call(s.substring(5).trim());}
  else if(lower.startsWith("open ")){String target=s.substring(5).trim();for(android.content.pm.ResolveInfo app:getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){if(app.loadLabel(getPackageManager()).toString().equalsIgnoreCase(target)){Intent i=getPackageManager().getLaunchIntentForPackage(app.activityInfo.packageName);if(i!=null){startActivity(i);return;}}}say("No exact matching installed app: "+target);}
  else if(lower.startsWith("on mac "))remote(s.substring(7),false);
  else if(lower.matches("set (a )?timer for [0-9]+ minutes?")){try{int m=Integer.parseInt(lower.replaceAll("[^0-9]",""));if(m<1||m>1440){say("Choose 1 to 1440 minutes.");return;}startActivity(new Intent(AlarmClock.ACTION_SET_TIMER).putExtra(AlarmClock.EXTRA_LENGTH,m*60).putExtra(AlarmClock.EXTRA_SKIP_UI,false));}catch(Exception e){say("Timer action unavailable.");}}
  else remote(s,false);
 }
 private void call(String name){if(!has(Manifest.permission.CALL_PHONE)||(!name.matches("[+0-9 ()-]{3,20}")&&!has(Manifest.permission.READ_CONTACTS))){pendingCall=name;ArrayList<String> p=new ArrayList<>();if(!has(Manifest.permission.CALL_PHONE))p.add(Manifest.permission.CALL_PHONE);if(!name.matches("[+0-9 ()-]{3,20}")&&!has(Manifest.permission.READ_CONTACTS))p.add(Manifest.permission.READ_CONTACTS);requestPermissions(p.toArray(new String[0]),11);return;}
  if(name.matches("[+0-9 ()-]{3,20}")){dial(name,name);return;}ArrayList<String> names=new ArrayList<>(),numbers=new ArrayList<>();Set<String> seen=new HashSet<>();Uri uri=Uri.withAppendedPath(ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI,Uri.encode(name));try(Cursor c=getContentResolver().query(uri,new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER},null,null,null)){if(c!=null)while(c.moveToNext()){String n=c.getString(0),num=c.getString(1);if(num!=null&&seen.add(num.replaceAll("[^0-9+]",""))){names.add(n+" — "+num);numbers.add(num);}}}catch(Exception e){say("Contacts unavailable.");return;}
  if(numbers.isEmpty()){say("No contact found for "+name);return;}if(numbers.size()==1){dial(name,numbers.get(0));return;}new AlertDialog.Builder(this).setTitle("Which contact?").setItems(names.toArray(new String[0]),(d,w)->dial(names.get(w),numbers.get(w))).setNegativeButton("Cancel",null).show();}
 private void dial(String name,String number){try{Intent i=new Intent(Intent.ACTION_CALL,Uri.fromParts("tel",number,null));startActivity(i);response.setText("Call requested: "+name);}catch(Exception e){say("Call could not be placed: "+e.getMessage());}}
 private static String hex(byte[] bytes){StringBuilder b=new StringBuilder();for(byte v:bytes)b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();}
 private JSONObject request(String address,String expectedPin,String key,String path,JSONObject data)throws Exception{
  if(!address.matches("(?:[0-9]{1,3}\\.){3}[0-9]{1,3}")||!expectedPin.matches("[a-f0-9]{64}"))throw new Exception("Invalid Mac IP or certificate fingerprint.");
  X509TrustManager trust=new X509TrustManager(){public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}public void checkClientTrusted(X509Certificate[] chain,String auth)throws CertificateException{throw new CertificateException("Client certificate unsupported");}public void checkServerTrusted(X509Certificate[] chain,String auth)throws CertificateException{try{if(chain==null||chain.length!=1)throw new CertificateException("Unexpected certificate chain");chain[0].checkValidity();String actual=hex(MessageDigest.getInstance("SHA-256").digest(chain[0].getEncoded()));if(!MessageDigest.isEqual(actual.getBytes(StandardCharsets.US_ASCII),expectedPin.getBytes(StandardCharsets.US_ASCII)))throw new CertificateException("Mac fingerprint mismatch");}catch(Exception e){throw new CertificateException(e);}}};
  SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(null,new TrustManager[]{trust},null);HttpsURLConnection c=(HttpsURLConnection)new URL("https://"+address+":8766/"+path).openConnection();
  c.setSSLSocketFactory(ctx.getSocketFactory());c.setHostnameVerifier((name,session)->{try{return hex(MessageDigest.getInstance("SHA-256").digest(session.getPeerCertificates()[0].getEncoded())).equals(expectedPin);}catch(Exception e){return false;}});
  c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(200000);c.setRequestMethod("POST");c.setRequestProperty("Content-Type","application/json");if(!key.isEmpty())c.setRequestProperty("Authorization","Bearer "+key);c.setDoOutput(true);
  try{byte[] bytes=data.toString().getBytes(StandardCharsets.UTF_8);try(java.io.OutputStream o=c.getOutputStream()){o.write(bytes);}int status=c.getResponseCode();java.io.InputStream stream=status==200?c.getInputStream():c.getErrorStream();if(stream==null)throw new Exception("HTTP "+status);String body;try(java.io.InputStream in=stream){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>256000)throw new Exception("Response too large");out.write(buf,0,n);}body=new String(out.toByteArray(),StandardCharsets.UTF_8);}JSONObject result=new JSONObject(body);if(status!=200)throw new Exception(result.optString("error","HTTP "+status));return result;}finally{c.disconnect();}
 }
 private void pair(){String address=host.getText().toString().trim(),fp=fingerprint.getText().toString().trim().toLowerCase(Locale.ROOT),code=token.getText().toString().trim();if(!code.matches("[a-f0-9]{32}")){say("Enter the one-time code from Mac.");return;}response.setText("Verifying Mac certificate…");worker.submit(()->{try{JSONObject r=request(address,fp,"","pair",new JSONObject().put("code",code).put("name",Build.MANUFACTURER+" "+Build.MODEL));macHost=address;pin=fp;deviceToken=r.getString("token");runOnUiThread(()->{token.setText("");say("Mac paired over encrypted Wi-Fi.");poll();});}catch(Exception e){runOnUiThread(()->say("Pairing failed: "+e.getMessage()));}});}
 private void remote(String s,boolean ignored){String key=deviceToken,address=macHost,fp=pin;if(key.isEmpty()){say("Pair with Mac over Wi-Fi first.");return;}response.setText("Connecting to your Mac…");worker.submit(()->{try{JSONObject r=request(address,fp,key,"command",new JSONObject().put("command",s));runOnUiThread(()->say(r.optString("message","No response")));}catch(Exception e){runOnUiThread(()->say("Mac connection failed: "+e.getMessage()));}});}
 private void poll(){String key=deviceToken,address=macHost,fp=pin;if(key.isEmpty()||polling||dialogOpen||!active)return;polling=true;worker.submit(()->{try{JSONObject r=request(address,fp,key,"poll",new JSONObject());JSONObject job=r.optJSONObject("job");if(job!=null)runOnUiThread(()->{if(!active||!deviceToken.equals(key))return;dialogOpen=true;new AlertDialog.Builder(this).setTitle("Request from your Mac").setMessage(job.optString("command")+"\nApprove this action?").setCancelable(false).setNegativeButton("Decline",(d,w)->ack(job,false,key,address,fp)).setPositiveButton("Approve",(d,w)->ack(job,true,key,address,fp)).show();});}catch(Exception ignored){}finally{runOnUiThread(()->polling=false);}});}
 private void ack(JSONObject job,boolean approve,String key,String address,String fp){dialogOpen=false;worker.submit(()->{try{request(address,fp,key,"ack",new JSONObject().put("id",job.getString("id")).put("status",approve?"accepted":"declined"));if(approve)runOnUiThread(()->{if(active&&deviceToken.equals(key))execute(job.optString("command"));});}catch(Exception e){runOnUiThread(()->say("Request expired or disconnected; not executed."));}});}
 @Override protected void onResume(){super.onResume();active=true;pollHandler.post(pollTick);}
 @Override protected void onPause(){active=false;pollHandler.removeCallbacks(pollTick);super.onPause();}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);boolean granted=g.length>0;for(int x:g)granted&=x==PackageManager.PERMISSION_GRANTED;if(!granted){say("Permission denied. Action not completed.");pendingCall=null;return;}if(r==10)listen();if(r==11&&pendingCall!=null){String n=pendingCall;pendingCall=null;call(n);}}
 @Override protected void onDestroy(){if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();worker.shutdownNow();super.onDestroy();}
}

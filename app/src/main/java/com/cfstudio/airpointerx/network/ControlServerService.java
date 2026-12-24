package com.cfstudio.airpointerx.network;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import com.cfstudio.airpointerx.accessibility.TvAccessibilityService;
import com.cfstudio.airpointerx.util.PairingCode;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class ControlServerService extends Service {
 private static final String CHANNEL="airpointerx_receiver";private static final int NID=7401;
 private final IBinder binder=new LocalBinder();private final Object pinLock=new Object();private final ExecutorService pool=Executors.newCachedThreadPool();
 private volatile ServerSocket server;private NsdManager nsd;private NsdManager.RegistrationListener registration;
 private String pin;private long expiresAt;private int attempts;private volatile boolean connected,running;
 public final class LocalBinder extends Binder{public ControlServerService getService(){return ControlServerService.this;}}
 @Override public void onCreate(){super.onCreate();createChannel();startForeground(NID,notification("Starting local receiver…"));generatePairingCode();startServer();}
 @Override public int onStartCommand(Intent i,int f,int id){if(i!=null&&"STOP_RECEIVER".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}return START_STICKY;}
 @Override public IBinder onBind(Intent i){return binder;}
 public String getPairingCode(){synchronized(pinLock){return validPin()?pin:"";}}
 public int getSecondsRemaining(){synchronized(pinLock){return validPin()?(int)Math.max(0,(expiresAt-SystemClock.elapsedRealtime()+999)/1000):0;}}
 public boolean isConnected(){return connected;}public boolean isAccessibilityReady(){return TvAccessibilityService.isReady();}public boolean isServerReady(){return server!=null&&!server.isClosed();}
 public boolean generatePairingCode(){synchronized(pinLock){if(connected)return false;pin=PairingCode.generate();expiresAt=SystemClock.elapsedRealtime()+30000L;attempts=0;return true;}}
 private boolean validPin(){return pin!=null&&SystemClock.elapsedRealtime()<expiresAt&&attempts<5;}
 private boolean consumePin(String supplied){synchronized(pinLock){if(!validPin()||connected)return false;boolean ok=MessageDigest.isEqual(pin.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8));if(!ok){attempts++;if(attempts>=5)pin=null;return false;}pin=null;connected=true;return true;}}
 private void startServer(){pool.execute(()->{try{server=new ServerSocket(0);running=true;registerDiscovery(server.getLocalPort());while(running&&!server.isClosed()){Socket c=server.accept();pool.execute(()->handleClient(c));}}catch(Exception e){running=false;}});}
 private void handleClient(Socket socket){
  boolean paired=false;
  try(Socket c=socket;BufferedReader in=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8));BufferedWriter out=new BufferedWriter(new OutputStreamWriter(c.getOutputStream(),StandardCharsets.UTF_8))){
   c.setSoTimeout(30000);String line=in.readLine();if(line==null)return;JSONObject req=new JSONObject(line);
   if(!"pair".equals(req.optString("type"))){reply(out,false,"Pairing must be completed first.");return;}
   if(!consumePin(req.optString("code",""))){reply(out,false,"Code invalid or expired. Generate a new code on the TV.");return;}
   paired=true;c.setSoTimeout(0);reply(out,true,"Paired");updateNotification("A phone is connected");
   while((line=in.readLine())!=null&&running){try{JSONObject cmd=new JSONObject(line);if(TvAccessibilityService.isReady())TvAccessibilityService.dispatch(cmd);}catch(Exception ignored){}}
  }catch(Exception ignored){}finally{if(paired){connected=false;updateNotification("Waiting for a phone");}}
 }
 private void reply(BufferedWriter out,boolean ok,String msg)throws Exception{JSONObject r=new JSONObject();r.put("ok",ok);r.put("message",msg);out.write(r.toString());out.write("\n");out.flush();}
 private void registerDiscovery(int port){
  nsd=(NsdManager)getSystemService(NSD_SERVICE);if(nsd==null)return;NsdServiceInfo s=new NsdServiceInfo();
  s.setServiceName("AirPointerX-"+Build.MODEL.replaceAll("[^A-Za-z0-9_-]",""));s.setServiceType(NsdDiscovery.SERVICE_TYPE);s.setPort(port);
  registration=new NsdManager.RegistrationListener(){@Override public void onRegistrationFailed(NsdServiceInfo i,int e){}@Override public void onUnregistrationFailed(NsdServiceInfo i,int e){}@Override public void onServiceRegistered(NsdServiceInfo i){}@Override public void onServiceUnregistered(NsdServiceInfo i){}};
  try{nsd.registerService(s,NsdManager.PROTOCOL_DNS_SD,registration);}catch(RuntimeException ignored){}
 }
 private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"AirPointerX TV receiver",NotificationManager.IMPORTANCE_LOW);c.setDescription("Keeps the receiver discoverable on your local network.");NotificationManager m=getSystemService(NotificationManager.class);if(m!=null)m.createNotificationChannel(c);}}
 private Notification notification(String text){Intent i=new Intent(this,ControlServerService.class).setAction("STOP_RECEIVER");PendingIntent stop=PendingIntent.getService(this,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);return b.setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setContentTitle("AirPointerX receiver").setContentText(text).setOngoing(true).addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,android.R.drawable.ic_menu_close_clear_cancel),"Stop",stop).build()).build();}
 private void updateNotification(String s){NotificationManager m=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(m!=null)m.notify(NID,notification(s));}
 private void stopServer(){running=false;try{if(server!=null)server.close();}catch(Exception ignored){}if(nsd!=null&&registration!=null)try{nsd.unregisterService(registration);}catch(Exception ignored){}}
 @Override public void onDestroy(){stopServer();pool.shutdownNow();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}

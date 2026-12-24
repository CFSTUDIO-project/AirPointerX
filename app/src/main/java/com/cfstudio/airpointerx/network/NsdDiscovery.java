package com.cfstudio.airpointerx.network;
import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public final class NsdDiscovery {
 public static final String SERVICE_TYPE="_airpointerx._tcp.";
 public static final class Device{
  public final String name;public final InetAddress host;public final int port;
  public Device(String n,InetAddress h,int p){name=n;host=h;port=p;}
  public String key(){return host.getHostAddress()+":"+port;}
 }
 public interface Listener{void onDevicesChanged(List<Device> devices);void onStatus(String status);}
 private final NsdManager manager;private final WifiManager wifi;private final Listener listener;
 private final Map<String,Device> devices=new LinkedHashMap<>();private WifiManager.MulticastLock lock;private boolean discovering;
 public NsdDiscovery(Context c,Listener l){manager=(NsdManager)c.getSystemService(Context.NSD_SERVICE);wifi=(WifiManager)c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);listener=l;}
 public synchronized void start(){
  if(discovering||manager==null)return;devices.clear();publish();
  try{lock=wifi.createMulticastLock("airpointerx-discovery");lock.setReferenceCounted(false);lock.acquire();}catch(Exception ignored){lock=null;}
  try{manager.discoverServices(SERVICE_TYPE,NsdManager.PROTOCOL_DNS_SD,discoveryListener);discovering=true;listener.onStatus("Searching your local network…");}
  catch(RuntimeException e){listener.onStatus("Discovery could not start. Check Wi-Fi and try again.");release();}
 }
 public synchronized void stop(){if(discovering&&manager!=null)try{manager.stopServiceDiscovery(discoveryListener);}catch(RuntimeException ignored){}discovering=false;release();}
 public void close(){stop();}
 private void release(){if(lock!=null){try{if(lock.isHeld())lock.release();}catch(RuntimeException ignored){}lock=null;}}
 private void publish(){listener.onDevicesChanged(new ArrayList<>(devices.values()));}
 private final NsdManager.DiscoveryListener discoveryListener=new NsdManager.DiscoveryListener(){
  @Override public void onStartDiscoveryFailed(String s,int e){synchronized(NsdDiscovery.this){discovering=false;release();}listener.onStatus("TV discovery failed (code "+e+").");}
  @Override public void onStopDiscoveryFailed(String s,int e){listener.onStatus("Could not stop network discovery.");}
  @Override public void onDiscoveryStarted(String s){}
  @Override public void onDiscoveryStopped(String s){synchronized(NsdDiscovery.this){discovering=false;release();}}
  @Override public void onServiceFound(NsdServiceInfo info){
   if(info.getServiceType()==null||!info.getServiceType().contains("_airpointerx._tcp"))return;
   try{manager.resolveService(info,new NsdManager.ResolveListener(){
    @Override public void onResolveFailed(NsdServiceInfo i,int e){}
    @Override public void onServiceResolved(NsdServiceInfo i){
     if(i.getHost()==null||i.getPort()<=0)return;Device d=new Device(i.getServiceName(),i.getHost(),i.getPort());
     synchronized(NsdDiscovery.this){devices.put(d.key(),d);publish();}
    }
   });}catch(RuntimeException ignored){}
  }
  @Override public void onServiceLost(NsdServiceInfo info){synchronized(NsdDiscovery.this){devices.values().removeIf(d->d.name.equals(info.getServiceName()));publish();}}
 };
}

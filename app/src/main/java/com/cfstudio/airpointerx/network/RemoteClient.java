package com.cfstudio.airpointerx.network;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
public final class RemoteClient {
 public interface ConnectCallback{void onResult(boolean ok,String message);}
 private final Object lock=new Object();private Socket socket;private BufferedWriter writer;
 public void connect(NsdDiscovery.Device d,String pin,ConnectCallback callback){
  new Thread(()->{Socket candidate=new Socket();try{
   candidate.connect(new InetSocketAddress(d.host,d.port),5000);candidate.setSoTimeout(7000);
   BufferedWriter out=new BufferedWriter(new OutputStreamWriter(candidate.getOutputStream(),StandardCharsets.UTF_8));
   BufferedReader in=new BufferedReader(new InputStreamReader(candidate.getInputStream(),StandardCharsets.UTF_8));
   JSONObject req=new JSONObject();req.put("type","pair");req.put("code",pin);out.write(req.toString());out.write("\n");out.flush();
   String line=in.readLine();if(line==null)throw new IllegalStateException("TV closed the connection.");
   JSONObject response=new JSONObject(line);if(!response.optBoolean("ok",false)){String msg=response.optString("message","Pairing was rejected.");candidate.close();callback.onResult(false,msg);return;}
   candidate.setSoTimeout(0);synchronized(lock){closeLocked();socket=candidate;writer=out;}callback.onResult(true,"Connected to "+d.name);
  }catch(Exception e){try{candidate.close();}catch(Exception ignored){}callback.onResult(false,e.getMessage()==null?"Could not connect to TV.":e.getMessage());}},"AirPointerX-connect").start();
 }
 public boolean isConnected(){synchronized(lock){return socket!=null&&socket.isConnected()&&!socket.isClosed();}}
 public void sendMove(float dx,float dy){JSONObject c=new JSONObject();try{c.put("type","move");c.put("dx",dx);c.put("dy",dy);send(c);}catch(Exception ignored){}}
 public void sendAction(String a){JSONObject c=new JSONObject();try{c.put("type",a);send(c);}catch(Exception ignored){}}
 public void sendScroll(String d){JSONObject c=new JSONObject();try{c.put("type","scroll");c.put("direction",d);send(c);}catch(Exception ignored){}}
 public void sendText(String t){JSONObject c=new JSONObject();try{c.put("type","text");c.put("value",t);send(c);}catch(Exception ignored){}}
 private void send(JSONObject c){synchronized(lock){if(writer==null||socket==null||socket.isClosed())return;try{writer.write(c.toString());writer.write("\n");writer.flush();}catch(Exception e){closeLocked();}}}
 public void disconnect(){synchronized(lock){closeLocked();}}
 private void closeLocked(){try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;writer=null;}
}

package com.cfstudio.airpointerx;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.cfstudio.airpointerx.network.ControlServerService;
import com.cfstudio.airpointerx.network.NsdDiscovery;
import com.cfstudio.airpointerx.network.RemoteClient;
import com.cfstudio.airpointerx.ui.TouchpadView;
import com.cfstudio.airpointerx.ui.UiKit;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
 private final Handler main=new Handler(Looper.getMainLooper());
 private final RemoteClient remote=new RemoteClient();
 private NsdDiscovery discovery;private LinearLayout page,deviceList;private TextView scanStatus;
 private ControlServerService receiver;private boolean bound,tvMode;private NsdDiscovery.Device connectedDevice;
 private final List<NsdDiscovery.Device> devices=new ArrayList<>();
 private final ServiceConnection receiverConnection=new ServiceConnection(){
  @Override public void onServiceConnected(ComponentName n,IBinder b){receiver=((ControlServerService.LocalBinder)b).getService();bound=true;}
  @Override public void onServiceDisconnected(ComponentName n){receiver=null;bound=false;}
 };
 @Override protected void onCreate(Bundle s){
  super.onCreate(s);getWindow().setStatusBarColor(getColor(R.color.ink));getWindow().setNavigationBarColor(getColor(R.color.ink));
  tvMode=getPackageManager().hasSystemFeature("android.software.leanback");if(tvMode)renderReceiver();else renderPhoneHome();
 }
 private int dp(float v){return UiKit.dp(this,v);}
 private void createPage(){
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(getColor(R.color.ink));
  page=UiKit.column(this);page.setPadding(dp(22),dp(24),dp(22),dp(28));sc.addView(page,new ScrollView.LayoutParams(-1,-2));setContentView(sc);
 }
 private void brand(){
  LinearLayout row=UiKit.row(this);ImageView image=new ImageView(this);image.setImageResource(R.drawable.airpointerx_mark);row.addView(image,new LinearLayout.LayoutParams(dp(48),dp(48)));
  LinearLayout text=UiKit.column(this);text.addView(UiKit.text(this,"AirPointerX",20,getColor(R.color.text_primary),true));
  TextView sub=UiKit.text(this,"WIRELESS TV CONTROL",9,getColor(R.color.text_secondary),true);
  LinearLayout.LayoutParams subP=new LinearLayout.LayoutParams(-2,-2);subP.topMargin=dp(2);text.addView(sub,subP);
  LinearLayout.LayoutParams textP=new LinearLayout.LayoutParams(-2,-2);textP.leftMargin=dp(12);row.addView(text,textP);page.addView(row);
 }
 private TextView heading(String s,float size){TextView v=UiKit.text(this,s,size,getColor(R.color.text_primary),true);v.setLineSpacing(dp(3),1f);return v;}
 private TextView body(String s){TextView v=UiKit.text(this,s,13,getColor(R.color.text_secondary),false);v.setGravity(Gravity.TOP);v.setLineSpacing(dp(4),1f);return v;}
 private void gap(int n){View v=new View(this);page.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}

 private void renderPhoneHome(){
  createPage();brand();gap(34);page.addView(heading("Your TV,\nyour way.",32));gap(9);
  page.addView(body("A precise wireless touchpad and keyboard for your living-room screen."));gap(22);
  LinearLayout status=UiKit.column(this);status.setPadding(dp(16),dp(15),dp(16),dp(15));status.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),18));
  status.addView(UiKit.text(this,"LOCAL NETWORK",10,getColor(R.color.blue),true));
  scanStatus=UiKit.text(this,"Searching for nearby receivers…",13,getColor(R.color.text_primary),true);
  LinearLayout.LayoutParams st=new LinearLayout.LayoutParams(-1,-2);st.topMargin=dp(7);status.addView(scanStatus,st);page.addView(status);gap(18);
  LinearLayout row=UiKit.row(this);row.addView(heading("Nearby TVs",18),new LinearLayout.LayoutParams(0,-2,1f));row.addView(UiKit.chip(this,"Refresh",this::startDiscovery));page.addView(row);gap(10);
  deviceList=UiKit.column(this);page.addView(deviceList);renderDevices();gap(20);
  LinearLayout tip=UiKit.column(this);tip.setPadding(dp(15),dp(14),dp(15),dp(14));tip.setBackground(UiKit.shape(this,0xFF101A28,0,16));
  tip.addView(UiKit.text(this,"BEFORE YOU CONNECT",10,getColor(R.color.blue),true));
  LinearLayout.LayoutParams t=new LinearLayout.LayoutParams(-1,-2);t.topMargin=dp(6);
  tip.addView(body("Open AirPointerX on the TV, enable AirPointerX TV Control in Accessibility settings, and keep both devices on the same Wi-Fi network."),t);page.addView(tip);
  if(discovery==null)discovery=new NsdDiscovery(this,new NsdDiscovery.Listener(){
   @Override public void onDevicesChanged(List<NsdDiscovery.Device> found){runOnUiThread(()->{devices.clear();devices.addAll(found);renderDevices();if(scanStatus!=null)scanStatus.setText(found.isEmpty()?"Searching for nearby receivers…":found.size()+" receiver(s) found");});}
   @Override public void onStatus(String status){runOnUiThread(()->{if(scanStatus!=null)scanStatus.setText(status);});}
  });
  startDiscovery();
 }
 private void renderDevices(){
  if(deviceList==null)return;deviceList.removeAllViews();
  if(devices.isEmpty()){
   LinearLayout empty=UiKit.column(this);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(18),dp(25),dp(18),dp(25));empty.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),18));
   TextView mark=UiKit.text(this,"⌁",30,getColor(R.color.blue),true);mark.setGravity(Gravity.CENTER);empty.addView(mark);
   TextView title=UiKit.text(this,"No receiver found yet",14,getColor(R.color.text_primary),true);title.setGravity(Gravity.CENTER);empty.addView(title);
   TextView hint=body("Turn on the TV, open its AirPointerX receiver, and check that both devices share the same network.");hint.setGravity(Gravity.CENTER);
   LinearLayout.LayoutParams h=new LinearLayout.LayoutParams(-1,-2);h.topMargin=dp(7);empty.addView(hint,h);deviceList.addView(empty);return;
  }
  for(NsdDiscovery.Device d:devices){
   LinearLayout card=UiKit.row(this);card.setPadding(dp(15),dp(13),dp(15),dp(13));card.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),16));
   LinearLayout labels=UiKit.column(this);labels.addView(UiKit.text(this,d.name,14,getColor(R.color.text_primary),true));
   TextView ip=UiKit.text(this,d.host.getHostAddress()+" · AirPointerX receiver",10,getColor(R.color.text_secondary),false);
   LinearLayout.LayoutParams ipP=new LinearLayout.LayoutParams(-1,-2);ipP.topMargin=dp(4);labels.addView(ip,ipP);
   card.addView(labels,new LinearLayout.LayoutParams(0,-2,1f));card.addView(UiKit.text(this,"Connect  ›",12,getColor(R.color.blue),true));
   card.setOnClickListener(v->pairDialog(d));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(8);deviceList.addView(card,cp);
  }
 }
 private void startDiscovery(){if(tvMode||(discovery==null&&page==null))return;if(discovery!=null){discovery.stop();discovery.start();}if(scanStatus!=null)scanStatus.setText("Searching your local network…");}
 private void pairDialog(NsdDiscovery.Device d){
  LinearLayout content=UiKit.column(this);content.setPadding(dp(3),dp(8),dp(3),0);
  content.addView(body("Enter the six-digit code currently shown on the TV. It expires 30 seconds after generation."));
  EditText pin=new EditText(this);pin.setTextColor(getColor(R.color.text_primary));pin.setHintTextColor(getColor(R.color.text_secondary));pin.setHint("000000");pin.setTextSize(24);pin.setGravity(Gravity.CENTER);pin.setLetterSpacing(.22f);pin.setInputType(InputType.TYPE_CLASS_NUMBER);pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});pin.setSingleLine(true);
  pin.setBackground(UiKit.shape(this,getColor(R.color.surface_high),getColor(R.color.stroke),12));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(62));p.topMargin=dp(14);content.addView(pin,p);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Pair with "+d.name).setView(content).setNegativeButton("Cancel",null).setPositiveButton("Connect",null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{String code=pin.getText().toString().trim();if(code.length()!=6){pin.setError("Enter all 6 digits");return;}dialog.dismiss();connect(d,code);}));
  dialog.show();dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
 }
 private void connect(NsdDiscovery.Device d,String pin){
  Toast.makeText(this,"Pairing with TV…",Toast.LENGTH_SHORT).show();
  remote.connect(d,pin,(ok,msg)->runOnUiThread(()->{if(ok){connectedDevice=d;if(discovery!=null)discovery.stop();controller();Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}else Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}));
 }
 private void controller(){
  createPage();brand();gap(28);page.addView(heading("Connected",27));gap(5);page.addView(body(connectedDevice.name));gap(19);
  LinearLayout surface=UiKit.column(this);surface.setPadding(dp(12),dp(12),dp(12),dp(12));surface.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),23));
  LinearLayout top=UiKit.row(this);top.addView(UiKit.text(this,"TOUCHPAD",10,getColor(R.color.blue),true),new LinearLayout.LayoutParams(0,-2,1f));top.addView(UiKit.text(this,"MOVE · TAP · HOLD",9,getColor(R.color.text_secondary),true));surface.addView(top);
  TouchpadView pad=new TouchpadView(this);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(230));pp.topMargin=dp(10);surface.addView(pad,pp);
  pad.setListener(new TouchpadView.Listener(){@Override public void onMove(float x,float y){remote.sendMove(x,y);}@Override public void onTap(){remote.sendAction("tap");}@Override public void onLongPress(){remote.sendAction("long_press");}});
  page.addView(surface);gap(16);page.addView(UiKit.text(this,"QUICK ACTIONS",10,getColor(R.color.blue),true));gap(8);
  LinearLayout actions=UiKit.row(this);TextView back=UiKit.button(this,"Back",false,()->remote.sendAction("back"));TextView home=UiKit.button(this,"Home",false,()->remote.sendAction("home"));TextView enter=UiKit.button(this,"Enter",true,()->remote.sendAction("enter"));
  LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,-2,1f);a.rightMargin=dp(7);LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,-2,1f);b.rightMargin=dp(7);
  actions.addView(back,a);actions.addView(home,b);actions.addView(enter,new LinearLayout.LayoutParams(0,-2,1f));page.addView(actions);
  gap(12);LinearLayout scroll=UiKit.row(this);TextView up=UiKit.button(this,"Scroll ↑",false,()->remote.sendScroll("up"));TextView down=UiKit.button(this,"Scroll ↓",false,()->remote.sendScroll("down"));
  LinearLayout.LayoutParams upP=new LinearLayout.LayoutParams(0,-2,1f);upP.rightMargin=dp(8);scroll.addView(up,upP);scroll.addView(down,new LinearLayout.LayoutParams(0,-2,1f));page.addView(scroll);
  gap(20);page.addView(UiKit.text(this,"TYPE ON YOUR PHONE",10,getColor(R.color.blue),true));LinearLayout keyboard=UiKit.row(this);
  EditText input=new EditText(this);input.setSingleLine(true);input.setImeOptions(EditorInfo.IME_ACTION_SEND);input.setHint("Type to the focused TV field…");input.setTextColor(getColor(R.color.text_primary));input.setHintTextColor(getColor(R.color.text_secondary));input.setTextSize(13);input.setPadding(dp(14),dp(11),dp(14),dp(11));input.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),13));
  keyboard.addView(input,new LinearLayout.LayoutParams(0,dp(52),1f));TextView send=UiKit.button(this,"Send",true,()->sendText(input));LinearLayout.LayoutParams sendP=new LinearLayout.LayoutParams(-2,dp(52));sendP.leftMargin=dp(8);keyboard.addView(send,sendP);
  input.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEND){sendText(input);return true;}return false;});page.addView(keyboard);
  gap(8);page.addView(body("Text is sent to the currently focused editable field. Some TV apps do not expose a compatible text-input action."));gap(22);
  page.addView(UiKit.button(this,"Disconnect",false,()->{remote.disconnect();connectedDevice=null;renderPhoneHome();}));
 }
 private void sendText(EditText input){String value=input.getText().toString();if(value.isEmpty())return;remote.sendText(value);Toast.makeText(this,"Text sent to TV",Toast.LENGTH_SHORT).show();input.setText("");}

 private void renderReceiver(){
  createPage();brand();gap(28);page.addView(heading("TV receiver",30));gap(7);page.addView(body("Keep this receiver available on your local network. Pair a phone with the temporary code below."));gap(19);
  LinearLayout card=UiKit.column(this);card.setPadding(dp(18),dp(17),dp(18),dp(17));card.setBackground(UiKit.shape(this,getColor(R.color.surface),getColor(R.color.stroke),19));
  card.addView(UiKit.text(this,"ONE-TIME PAIRING CODE",10,getColor(R.color.blue),true));
  TextView code=UiKit.text(this,"••••••",34,getColor(R.color.text_primary),true);code.setGravity(Gravity.CENTER);code.setLetterSpacing(.20f);LinearLayout.LayoutParams codeP=new LinearLayout.LayoutParams(-1,dp(72));codeP.topMargin=dp(7);card.addView(code,codeP);
  TextView timer=UiKit.text(this,"Starting receiver…",12,getColor(R.color.text_secondary),true);timer.setGravity(Gravity.CENTER);card.addView(timer);page.addView(card);
  gap(14);page.addView(UiKit.button(this,"Generate new code",true,()->{if(receiver!=null)receiver.generatePairingCode();}));
  gap(20);LinearLayout permission=UiKit.column(this);permission.setPadding(dp(16),dp(15),dp(16),dp(15));permission.setBackground(UiKit.shape(this,0xFF121D2B,getColor(R.color.stroke),17));
  permission.addView(UiKit.text(this,"REQUIRED TV PERMISSION",10,getColor(R.color.blue),true));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(7);permission.addView(body("Enable AirPointerX TV Control in Android Accessibility settings. Android requires this permission to draw the TV pointer and send real touch gestures to other apps."),p);
  TextView enable=UiKit.button(this,"Enable TV control",false,()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(12);permission.addView(enable,ep);page.addView(permission);
  gap(16);TextView state=body("Receiver is starting…");page.addView(state);gap(16);page.addView(body("Keep both devices on the same Wi-Fi network. A pairing code lasts 30 seconds and can only be used once."));
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},700);
  Intent service=new Intent(this,ControlServerService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(service);else startService(service);bindService(service,receiverConnection,Context.BIND_AUTO_CREATE);
  Runnable update=new Runnable(){@Override public void run(){
   if(isFinishing()||!tvMode)return;
   if(receiver!=null){String pin=receiver.getPairingCode();code.setText(pin.isEmpty()?"••••••":pin.substring(0,3)+" "+pin.substring(3));int seconds=receiver.getSecondsRemaining();
    timer.setText(receiver.isConnected()?"PHONE CONNECTED":seconds>0?"Expires in 00:"+String.format(java.util.Locale.US,"%02d",seconds):"Code expired · generate a new one");
    state.setText("Receiver: "+(receiver.isServerReady()?"running":"starting")+" · TV control: "+(receiver.isAccessibilityReady()?"enabled":"not enabled"));
   }main.postDelayed(this,500);
  }};main.post(update);
 }
 @Override protected void onDestroy(){main.removeCallbacksAndMessages(null);if(discovery!=null)discovery.close();remote.disconnect();if(bound){try{unbindService(receiverConnection);}catch(Exception ignored){}bound=false;}super.onDestroy();}
}

package com.cfstudio.airpointerx.accessibility;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PointF;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import org.json.JSONObject;
public class TvAccessibilityService extends AccessibilityService {
 private static volatile TvAccessibilityService instance;private WindowManager wm;private CursorView cursor;private int sw,sh;private float px,py;private final Handler main=new Handler(Looper.getMainLooper());
 @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;wm=(WindowManager)getSystemService(WINDOW_SERVICE);sw=getResources().getDisplayMetrics().widthPixels;sh=getResources().getDisplayMetrics().heightPixels;px=sw*.5f;py=sh*.5f;attachCursor();}
 public static boolean isReady(){return instance!=null;}
 public static void dispatch(JSONObject c){TvAccessibilityService s=instance;if(s!=null)s.main.post(()->s.handle(c));}
 private void attachCursor(){if(wm==null||cursor!=null)return;cursor=new CursorView();WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.LEFT;try{wm.addView(cursor,p);}catch(Exception e){cursor=null;}}
 private void handle(JSONObject c){switch(c.optString("type","")){
  case "move":move(c.optDouble("dx",0),c.optDouble("dy",0));break;case "tap":tap(65);break;case "long_press":tap(720);break;
  case "double_tap":tap(55);main.postDelayed(()->tap(55),135);break;case "scroll":scroll(c.optString("direction","down"));break;
  case "text":setText(c.optString("value",""));break;case "enter":enter();break;case "back":performGlobalAction(GLOBAL_ACTION_BACK);break;case "home":performGlobalAction(GLOBAL_ACTION_HOME);break;
 }}
 private void move(double dx,double dy){px=clamp(px+(float)dx*sw,8,sw-8);py=clamp(py+(float)dy*sh,8,sh-8);if(cursor!=null)cursor.animateTo(px,py);}
 private float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
 private void tap(long duration){Path p=new Path();p.moveTo(px,py);GestureDescription.Builder b=new GestureDescription.Builder();b.addStroke(new GestureDescription.StrokeDescription(p,0,duration));dispatchGesture(b.build(),null,main);}
 private void scroll(String direction){float a=py+(direction.equals("up")?sh*.12f:-sh*.12f),b=py+(direction.equals("up")?-sh*.12f:sh*.12f);Path p=new Path();p.moveTo(px,clamp(a,12,sh-12));p.lineTo(px,clamp(b,12,sh-12));GestureDescription.Builder g=new GestureDescription.Builder();g.addStroke(new GestureDescription.StrokeDescription(p,0,320));dispatchGesture(g.build(),null,main);}
 private AccessibilityNodeInfo focusedNode(AccessibilityNodeInfo root){AccessibilityNodeInfo n=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);return n!=null?n:findEditable(root);}
 private AccessibilityNodeInfo findEditable(AccessibilityNodeInfo n){if(n==null)return null;if(n.isEditable()&&n.isFocused())return AccessibilityNodeInfo.obtain(n);for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);AccessibilityNodeInfo found=findEditable(c);if(c!=null)c.recycle();if(found!=null)return found;}return null;}
 private void enter(){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return;AccessibilityNodeInfo n=focusedNode(r);if(n!=null){boolean ok=false;if(Build.VERSION.SDK_INT>=30)ok=n.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId());if(!ok)n.performAction(AccessibilityNodeInfo.ACTION_CLICK);n.recycle();}r.recycle();}
 private void setText(String value){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return;AccessibilityNodeInfo n=focusedNode(r);if(n!=null){Bundle a=new Bundle();a.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);boolean ok=n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,a);if(!ok){ClipboardManager cb=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null){cb.setPrimaryClip(ClipData.newPlainText("AirPointerX",value));n.performAction(AccessibilityNodeInfo.ACTION_PASTE);}}n.recycle();}r.recycle();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}@Override public void onInterrupt(){}
 @Override public void onDestroy(){if(cursor!=null&&wm!=null)try{wm.removeView(cursor);}catch(Exception ignored){}cursor=null;if(instance==this)instance=null;super.onDestroy();}
 private final class CursorView extends View{
  private final Paint halo=new Paint(Paint.ANTI_ALIAS_FLAG),fill=new Paint(Paint.ANTI_ALIAS_FLAG),edge=new Paint(Paint.ANTI_ALIAS_FLAG);private float x=px,y=py;private ValueAnimator animator;
  CursorView(){super(TvAccessibilityService.this);setLayerType(View.LAYER_TYPE_HARDWARE,null);halo.setColor(0x5576B5FF);fill.setColor(0xFFF5FAFF);edge.setColor(0xFF3988FF);edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(2.2f*getResources().getDisplayMetrics().density);edge.setStrokeJoin(Paint.Join.ROUND);}
  void animateTo(float tx,float ty){if(animator!=null)animator.cancel();PointF a=new PointF(x,y),b=new PointF(tx,ty);animator=ValueAnimator.ofFloat(0f,1f);animator.setDuration(78);animator.setInterpolator(new PathInterpolator(.18f,.72f,.22f,1f));animator.addUpdateListener(v->{float t=(float)v.getAnimatedValue();x=a.x+(b.x-a.x)*t;y=a.y+(b.y-a.y)*t;invalidate();});animator.start();}
  @Override protected void onDraw(Canvas c){super.onDraw(c);float d=getResources().getDisplayMetrics().density;c.drawCircle(x,y,13*d,halo);Path p=new Path();p.moveTo(x,y);p.lineTo(x+2*d,y+25*d);p.lineTo(x+8*d,y+18*d);p.lineTo(x+15*d,y+31*d);p.lineTo(x+20*d,y+28*d);p.lineTo(x+13*d,y+15*d);p.lineTo(x+23*d,y+14*d);p.close();c.drawPath(p,fill);c.drawPath(p,edge);}
 }
}

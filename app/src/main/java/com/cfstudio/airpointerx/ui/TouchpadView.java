package com.cfstudio.airpointerx.ui;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.cfstudio.airpointerx.R;
public class TouchpadView extends View {
 public interface Listener{void onMove(float dx,float dy);void onTap();void onLongPress();}
 private final Paint bg=new Paint(Paint.ANTI_ALIAS_FLAG),border=new Paint(Paint.ANTI_ALIAS_FLAG),grid=new Paint(Paint.ANTI_ALIAS_FLAG),marker=new Paint(Paint.ANTI_ALIAS_FLAG),label=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF rect=new RectF();private Listener listener;
 private float lastX,lastY,downX,downY,markerX=-1,markerY=-1;private long downAt;private boolean moved;
 public TouchpadView(Context c){
  super(c);float d=getResources().getDisplayMetrics().density;bg.setColor(c.getColor(R.color.surface));border.setColor(c.getColor(R.color.stroke));border.setStyle(Paint.Style.STROKE);border.setStrokeWidth(d);
  grid.setColor(0x334E688B);grid.setStrokeWidth(d);marker.setColor(c.getColor(R.color.blue));label.setColor(c.getColor(R.color.text_secondary));label.setTextSize(12*d);label.setTextAlign(Paint.Align.CENTER);setLayerType(View.LAYER_TYPE_HARDWARE,null);setFocusable(true);
 }
 public void setListener(Listener l){listener=l;}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float d=getResources().getDisplayMetrics().density;rect.set(0,0,getWidth(),getHeight());c.drawRoundRect(rect,22*d,22*d,bg);c.drawRoundRect(rect,22*d,22*d,border);
  for(int x=(int)(getWidth()*.2f);x<getWidth();x+=(int)(32*d))c.drawLine(x,18*d,x,getHeight()-18*d,grid);
  for(int y=(int)(getHeight()*.22f);y<getHeight();y+=(int)(32*d))c.drawLine(18*d,y,getWidth()-18*d,y,grid);
  if(markerX<0)c.drawText("DRAG TO MOVE  ·  TAP TO CLICK",getWidth()/2f,getHeight()/2f,label);
  else{marker.setAlpha(70);c.drawCircle(markerX,markerY,17*d,marker);marker.setAlpha(255);c.drawCircle(markerX,markerY,4*d,marker);}
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  float d=getResources().getDisplayMetrics().density;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:lastX=downX=e.getX();lastY=downY=e.getY();markerX=lastX;markerY=lastY;downAt=System.currentTimeMillis();moved=false;invalidate();return true;
   case MotionEvent.ACTION_MOVE:
    float x=e.getX(),y=e.getY(),dx=x-lastX,dy=y-lastY;if(Math.abs(x-downX)>5*d||Math.abs(y-downY)>5*d)moved=true;
    if(listener!=null&&moved)listener.onMove(dx/Math.max(1,getWidth())*1.75f,dy/Math.max(1,getHeight())*1.75f);
    markerX=x;markerY=y;lastX=x;lastY=y;invalidate();return true;
   case MotionEvent.ACTION_UP:
    long duration=System.currentTimeMillis()-downAt;if(listener!=null){if(!moved&&duration>560)listener.onLongPress();else if(!moved)listener.onTap();}
    performClick();return true;
   case MotionEvent.ACTION_CANCEL:return true;
  }
  return super.onTouchEvent(e);
 }
 @Override public boolean performClick(){super.performClick();return true;}
}

package com.cfstudio.airpointerx.ui;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.cfstudio.airpointerx.R;
public final class UiKit {
 private UiKit(){}
 public static int dp(Context c,float v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 public static GradientDrawable shape(Context c,int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));if(stroke!=0)d.setStroke(dp(c,1),stroke);return d;}
 public static TextView text(Context c,String s,float size,int color,boolean bold){TextView v=new TextView(c);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);v.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));return v;}
 public static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 public static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 public static TextView button(Context c,String s,boolean primary,Runnable action){TextView b=text(c,s,14,c.getColor(primary?R.color.ink:R.color.text_primary),true);b.setGravity(Gravity.CENTER);b.setPadding(dp(c,16),dp(c,12),dp(c,16),dp(c,12));b.setBackground(shape(c,c.getColor(primary?R.color.blue:R.color.surface_high),c.getColor(primary?R.color.blue:R.color.stroke),14));b.setOnClickListener(v->{b.animate().scaleX(.985f).scaleY(.985f).setDuration(70).withEndAction(()->b.animate().scaleX(1f).scaleY(1f).setDuration(100).start()).start();if(action!=null)action.run();});return b;}
 public static TextView chip(Context c,String s,Runnable action){TextView v=text(c,s,12,c.getColor(R.color.text_secondary),true);v.setGravity(Gravity.CENTER);v.setPadding(dp(c,13),dp(c,8),dp(c,13),dp(c,8));v.setBackground(shape(c,c.getColor(R.color.surface),c.getColor(R.color.stroke),30));v.setOnClickListener(x->{if(action!=null)action.run();});return v;}
}

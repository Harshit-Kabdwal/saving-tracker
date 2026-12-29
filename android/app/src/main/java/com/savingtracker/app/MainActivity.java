package com.savingtracker.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.View;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
 private static final String HOST="appassets.androidplatform.net";
 @Override public void onCreate(Bundle state){super.onCreate(state); android.view.Window w=getWindow();
 w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
 w.setStatusBarColor(0xfff4f6f2); w.setNavigationBarColor(0xfff4f6f2);
 w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (android.os.Build.VERSION.SDK_INT>=26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
 if(android.os.Build.VERSION.SDK_INT>=29){w.setStatusBarContrastEnforced(false);w.setNavigationBarContrastEnforced(false);}
 if(android.os.Build.VERSION.SDK_INT>=30)w.setDecorFitsSystemWindows(false);
 android.widget.FrameLayout frame=new android.widget.FrameLayout(this); frame.setBackgroundColor(0xfff4f6f2);
 WebView web=new WebView(this); frame.addView(web,new android.widget.FrameLayout.LayoutParams(-1,-1)); setContentView(frame);
 frame.setOnApplyWindowInsetsListener((v,i)->{
 if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets b=i.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout() | android.view.WindowInsets.Type.ime());v.setPadding(b.left,b.top,b.right,b.bottom);}
 else {v.setPadding(0,0,0,0);} return i;}); frame.requestApplyInsets();
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !HOST.equals(r.getUrl().getHost());}
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String p=r.getUrl().getPath();if(!HOST.equals(r.getUrl().getHost())||!"https".equals(r.getUrl().getScheme())||p==null)return missing();String name=p.substring(1);String mime;switch(name){case "index.html":mime="text/html";break;case "style.css":mime="text/css";break;case "tracker.js":mime="application/javascript";break;case "tracker.wasm":mime="application/wasm";break;default:return missing();}try{return new WebResourceResponse(mime,name.endsWith(".wasm")?null:"UTF-8",getAssets().open(name));}catch(IOException e){return missing();}}
 private WebResourceResponse missing(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
 });web.loadUrl("https://"+HOST+"/index.html"); }
}

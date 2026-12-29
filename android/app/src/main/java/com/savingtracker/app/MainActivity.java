package com.savingtracker.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.View;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
 private static final String HOST="appassets.androidplatform.net";
 @Override public void onCreate(Bundle state){super.onCreate(state); WebView web=new WebView(this); setContentView(web);
 web.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !HOST.equals(r.getUrl().getHost());}
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String p=r.getUrl().getPath();if(!HOST.equals(r.getUrl().getHost())||!"https".equals(r.getUrl().getScheme())||p==null)return missing();String name=p.substring(1);String mime;switch(name){case "index.html":mime="text/html";break;case "style.css":mime="text/css";break;case "tracker.js":mime="application/javascript";break;case "tracker.wasm":mime="application/wasm";break;default:return missing();}try{return new WebResourceResponse(mime,name.endsWith(".wasm")?null:"UTF-8",getAssets().open(name));}catch(IOException e){return missing();}}
 private WebResourceResponse missing(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
 });web.loadUrl("https://"+HOST+"/index.html"); }
}

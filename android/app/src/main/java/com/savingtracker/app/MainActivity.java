package com.savingtracker.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.view.View;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
 private static final String HOST="appassets.androidplatform.net";
 private static final int EXPORT=101, IMPORT=102, MAX_BYTES=2*1024*1024;
 private WebView web;
 private String pendingExport;
 private boolean pickerOpen;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  if(state!=null){pendingExport=state.getString("pendingExport");pickerOpen=state.getBoolean("pickerOpen");}
  android.view.Window w=getWindow();
  w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
  w.setStatusBarColor(0xfff4f6f2); w.setNavigationBarColor(0xfff4f6f2);
  w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (android.os.Build.VERSION.SDK_INT>=26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
  if(android.os.Build.VERSION.SDK_INT>=29){w.setStatusBarContrastEnforced(false);w.setNavigationBarContrastEnforced(false);}
  if(android.os.Build.VERSION.SDK_INT>=30)w.setDecorFitsSystemWindows(false);
  android.widget.FrameLayout frame=new android.widget.FrameLayout(this);frame.setBackgroundColor(0xfff4f6f2);
  web=new WebView(this);frame.addView(web,new android.widget.FrameLayout.LayoutParams(-1,-1));setContentView(frame);
  frame.setOnApplyWindowInsetsListener((v,i)->{
   if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets b=i.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout() | android.view.WindowInsets.Type.ime());v.setPadding(b.left,b.top,b.right,b.bottom);}
   else v.setPadding(0,0,0,0);return i;
  });frame.requestApplyInsets();
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  web.addJavascriptInterface(new BackupFiles(),"Three65Files");
  web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !trusted(r.getUrl())||!"/index.html".equals(r.getUrl().getPath());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,String url){Uri u=Uri.parse(url);return !trusted(u)||!"/index.html".equals(u.getPath());}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    String p=r.getUrl().getPath();if(!trusted(r.getUrl())||p==null)return missing();String name=p.substring(1);String mime;
    switch(name){case "index.html":mime="text/html";break;case "style.css":mime="text/css";break;case "tracker.js":mime="application/javascript";break;case "tracker.wasm":mime="application/wasm";break;default:return missing();}
    try{return new WebResourceResponse(mime,name.endsWith(".wasm")?null:"UTF-8",getAssets().open(name));}catch(IOException e){return missing();}
   }
   private WebResourceResponse missing(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
  });web.loadUrl("https://"+HOST+"/index.html");
 }
 private static boolean trusted(Uri u){return u!=null&&"https".equals(u.getScheme())&&HOST.equals(u.getHost())&&(u.getPort()==-1||u.getPort()==443);}
 private void callback(String fn,String text){if(web!=null)web.evaluateJavascript("window."+fn+" && window."+fn+"("+JSONObject.quote(text)+")",null);}
 private void status(String text){callback("three65BackupStatus",text);}
 private class BackupFiles {
  @JavascriptInterface public void exportBackup(String json,String filename){runOnUiThread(()->{
   if(pickerOpen)return;
   if(json==null||json.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES){status("Backup is too large.");return;}
   pendingExport=json;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,filename!=null&&filename.matches("Three65-backup-[0-9-]+\\.json")?filename:"Three65-backup.json");
   try{pickerOpen=true;startActivityForResult(i,EXPORT);}catch(Exception e){pickerOpen=false;pendingExport=null;status("Could not open the save picker.");}
  });}
  @JavascriptInterface public void importBackup(){runOnUiThread(()->{
   if(pickerOpen)return;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
   try{pickerOpen=true;startActivityForResult(i,IMPORT);}catch(Exception e){pickerOpen=false;status("Could not open the file picker.");}
  });}
 }
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putBoolean("pickerOpen",pickerOpen);if(pendingExport!=null&&pendingExport.length()<100000)out.putString("pendingExport",pendingExport);}
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);if(request!=EXPORT&&request!=IMPORT)return;pickerOpen=false;
  final String payload=pendingExport;pendingExport=null;
  if(result!=RESULT_OK||data==null||data.getData()==null){status("File selection cancelled.");return;}
  final Uri uri=data.getData();
  new Thread(()->{
   try{
    if(request==EXPORT){
     if(payload==null)throw new IOException("Backup interrupted; please export again.");
     try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException();out.write(payload.getBytes(StandardCharsets.UTF_8));}
     runOnUiThread(()->status("Backup saved successfully. Keep this file safe."));
    }else{
     ByteArrayOutputStream bytes=new ByteArrayOutputStream();
     try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(bytes.size()+n>MAX_BYTES)throw new IOException("Backup is too large.");bytes.write(buf,0,n);}}
     final String raw=new String(bytes.toByteArray(),StandardCharsets.UTF_8);runOnUiThread(()->callback("three65ReceiveBackup",raw));
    }
   }catch(Exception e){runOnUiThread(()->status("Could not complete the backup operation. Check the file and try again."));}
  }).start();
 }
}

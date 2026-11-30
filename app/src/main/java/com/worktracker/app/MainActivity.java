package com.worktracker.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import android.net.Uri;
import android.widget.Toast;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> chooser; String pending;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); FrameLayout frame=new FrameLayout(this); frame.addView(web,new FrameLayout.LayoutParams(-1,-1)); setContentView(frame); frame.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;}); frame.requestApplyInsets();
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setBlockNetworkLoads(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
 web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");try{startActivityForResult(i,11);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}return true;}});
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void save(String name,String data,String type){runOnUiThread(()->{pending=data;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(type);i.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,12);});}},"AndroidFiles");web.loadUrl("file:///android_asset/index.html"); }
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==11&&chooser!=null){chooser.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);chooser=null;}if(req==12){if(result==RESULT_OK&&data!=null&&pending!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(pending.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"Backup exported",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Export failed",Toast.LENGTH_LONG).show();}}pending=null;}}
}

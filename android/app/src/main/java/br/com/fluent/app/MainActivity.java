package br.com.fluent.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.*;
import android.net.Uri;
import java.util.Locale;
import java.util.ArrayList;
import org.json.JSONObject;

public class MainActivity extends Activity {
  private WebView web;
  private TextToSpeech tts;
  private boolean ready=false;
  private String active="";
  private String recognition="";
  private void js(String code){runOnUiThread(()->{if(web!=null)web.evaluateJavascript(code,null);});}
  private void done(String id,boolean ok){js("window.fluentVoiceDone("+JSONObject.quote(id)+","+ok+")");}
  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    web=new WebView(this); setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.getSettings().setAllowFileAccess(false);
    web.getSettings().setAllowContentAccess(false);
    web.addJavascriptInterface(new Voice(),"FluentNative");
    web.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
        Uri u=r.getUrl();
        if("https".equals(u.getScheme())&&"fluent.local".equals(u.getHost())){
          try{
            String path=u.getPath(); if("/".equals(path))path="/index.html";
            if(!"/index.html".equals(path))return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",java.util.Collections.emptyMap(),new java.io.ByteArrayInputStream(new byte[0]));
            return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));
          }catch(Exception e){return null;}
        }return null;
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
        if(!r.isForMainFrame())return false;
        Uri u=r.getUrl();
        if("https".equals(u.getScheme())&&"fluent.local".equals(u.getHost()))return false;
        if("https".equals(u.getScheme())||"http".equals(u.getScheme()))try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}
        return true;
      }
    });
    tts=new TextToSpeech(this,status->{ready=status==TextToSpeech.SUCCESS;});
    tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
      public void onStart(String id){}
      public void onDone(String id){done(id,true);}
      public void onError(String id){done(id,false);}
    });
    web.loadUrl("https://fluent.local/index.html");
  }
  public class Voice{
    @JavascriptInterface public void speak(String id,String text,String lang,float rate){
      runOnUiThread(()->{
        if(!ready){done(id,false);return;}
        if(tts.setLanguage(Locale.forLanguageTag(lang))<0){done(id,false);return;}
        active=id;tts.setSpeechRate(rate);
        if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR)done(id,false);
      });
    }
    @JavascriptInterface public void cancel(){runOnUiThread(()->{if(tts!=null)tts.stop();if(!active.isEmpty())done(active,false);active="";});}
    @JavascriptInterface public void listen(String id,String lang){
      runOnUiThread(()->{
        if(!recognition.isEmpty()){js("window.fluentRecognitionDone("+JSONObject.quote(id)+",null)");return;}
        recognition=id;
        try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
          i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
          i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang);i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
          startActivityForResult(i,101);
        }catch(Exception e){recognition="";js("window.fluentRecognitionDone("+JSONObject.quote(id)+",null)");}
      });
    }
  }
  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if(request!=101)return;
    String id=recognition;recognition="";String said=null;
    if(result==RESULT_OK&&data!=null){ArrayList<String> a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())said=a.get(0);}
    js("window.fluentRecognitionDone("+JSONObject.quote(id)+","+(said==null?"null":JSONObject.quote(said))+")");
  }
  @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}if(web!=null){web.removeJavascriptInterface("FluentNative");web.destroy();web=null;}super.onDestroy();}
}
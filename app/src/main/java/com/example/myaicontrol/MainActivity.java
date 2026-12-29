package com.example.myaicontrol;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    WebView web;
    TextToSpeech tts;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        tts = new TextToSpeech(this, s -> tts.setLanguage(new Locale("ur", "PK")));
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/my-ai-control.html");
    }

    void jawab(String t) {
        runOnUiThread(() -> web.evaluateJavascript("window.onJawab(" + JSONObject.quote(t) + ")", null));
    }

    public class Bridge {
        @JavascriptInterface
        public void poocho(String key, String sawal) {
            new Thread(() -> {
                try {
                    URL u = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + key.trim());
                    HttpURLConnection c = (HttpURLConnection) u.openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(30000);
                    c.setDoOutput(true);
                    String body = "{\"contents\":[{\"parts\":[{\"text\":" + JSONObject.quote("Tum meri dost ho. Hamesha Urdu script mein jawab do, Roman mein bilkul nahi. Doston wali mazaydar aasan zubaan, kitab wali nahi. Sirf 2-3 chhotay jumlay. Sawal: : " + sawal) + "}]}]}";
                    OutputStream os = c.getOutputStream();
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                    os.close();
                    int code = c.getResponseCode();
                    InputStream in = code < 300 ? c.getInputStream() : c.getErrorStream();
                    BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                    if (code >= 300) { jawab("Ghalti " + code + ": " + sb); return; }
                    JSONObject j = new JSONObject(sb.toString());
                    jawab(j.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text"));
                } catch (Exception e) {
                    jawab("Ghalti: " + e);
                }
            }).start();
        }

        @JavascriptInterface
        public void sunna() {
            runOnUiThread(() -> {
                Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK");
                startActivityForResult(i, 2);
            });
        }

        @JavascriptInterface
        public void bolna(String t) {if(tts!=null){tts.setSpeechRate(0.95f);tts.setPitch(1.1f);}
            tts.speak(t.replaceAll("[*#`_>/]"," "), TextToSpeech.QUEUE_FLUSH, null, "j");
        }@JavascriptInterface public void kholo(String u){runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(u)));}catch(Exception e){}});}
@JavascriptInterface public void call(String n){runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_CALL,android.net.Uri.parse("tel:"+n)));}catch(Exception e){try{startActivity(new Intent(Intent.ACTION_DIAL,android.net.Uri.parse("tel:"+n)));}catch(Exception x){}}});}
@JavascriptInterface public void alarm(int h,int m){runOnUiThread(()->{try{Intent i=new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);i.putExtra(android.provider.AlarmClock.EXTRA_HOUR,h);i.putExtra(android.provider.AlarmClock.EXTRA_MINUTES,m);i.putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI,true);startActivity(i);}catch(Exception e){}});}
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 2 && res == RESULT_OK && data != null) {
            ArrayList<String> list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (list != null && !list.isEmpty())
                web.evaluateJavascript("window.onSuna(" + JSONObject.quote(list.get(0)) + ")", null);
        }
    }
}

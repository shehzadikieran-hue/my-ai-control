package com.example.myaicontrol;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.speech.*;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import java.util.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    WebView web;
    TextToSpeech tts;
    SpeechRecognizer sr;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1);
        tts = new TextToSpeech(this, s -> tts.setLanguage(new Locale("ur", "PK")));
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void listen() { runOnUiThread(() -> startListen()); }
            @JavascriptInterface
            public void speak(String t) { tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "1"); }
        }, "Android");
        web.loadUrl("file:///android_asset/my-ai-control.html");
        setContentView(web);
    }

    void startListen() {
        if (sr != null) sr.destroy();
        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(new RecognitionListener() {
            public void onResults(Bundle r) {
                ArrayList<String> a = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                String t = (a != null && !a.isEmpty()) ? a.get(0) : "";
                web.evaluateJavascript("onHeard(" + JSONObject.quote(t) + ")", null);
            }
            public void onError(int e) { web.evaluateJavascript("onHeard('')", null); }
            public void onReadyForSpeech(Bundle p) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] buf) {}
            public void onEndOfSpeech() {}
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK");
        sr.startListening(i);
    }
}

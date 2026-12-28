package com.example.myaicontrol;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new Bridge(), "MyAIAndroidBridge");

        tts = new TextToSpeech(this, this);

        requestPermissions(new String[]{
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_PHONE_STATE
        }, 100);

        webView.loadUrl("file:///android_asset/my-ai-control.html");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true;
            speak("Assalam o Alaikum, main hazir hoon");
        }
    }

    public void speak(String text) {
        if (!ttsReady) return;
        boolean urdu = false;
        for (char c : text.toCharArray()) {
            if (c >= '\u0600' && c <= '\u06FF') { urdu = true; break; }
        }
        tts.setLanguage(urdu ? new Locale("ur", "PK") : Locale.US);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "myai");
    }

    public class Bridge {

        @JavascriptInterface
        public void speak(String text) {
            runOnUiThread(() -> MainActivity.this.speak(text));
        }

        @JavascriptInterface
        public void startNativeVoice(String lang) {
            runOnUiThread(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                        lang != null && lang.startsWith("ur") ? "ur-PK" : "en-US");
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Boliye...");
                startActivityForResult(intent, 200);
            });
        }

        @JavascriptInterface
        public void openApp(String packageName) {
            runOnUiThread(() -> {
                Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
                if (intent != null) startActivity(intent);
                else speak("Ye app mobile mein nahi mili");
            });
        }

        @JavascriptInterface
        public void callNumber(String number) {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.CALL_PHONE)
                        == PackageManager.PERMISSION_GRANTED) {
                    startActivity(new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number)));
                } else {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number)));
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String heard = results.get(0).replace("'", "\\'");
                webView.evaluateJavascript(
                        "window.MyAIControlNative.onNativeSpeechResult('" + heard + "')", null);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}

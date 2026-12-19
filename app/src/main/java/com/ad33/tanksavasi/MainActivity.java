package com.ad33.tanksavasi;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String TAG = "TankSavasi";
    private WebView gameView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.e(TAG, "FATAL CRASH", throwable);
            runOnUiThread(() -> showErrorScreen(throwable));
        });
        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            applyImmersiveMode();
            gameView = new WebView(this);
            gameView.setBackgroundColor(0xFF0E1410);
            gameView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            WebSettings settings = gameView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setAllowFileAccess(true);
            settings.setAllowContentAccess(true);
            settings.setAllowFileAccessFromFileURLs(true);
            settings.setAllowUniversalAccessFromFileURLs(true);
            settings.setLoadsImagesAutomatically(true);
            settings.setBlockNetworkImage(false);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setSupportMultipleWindows(false);
            settings.setSupportZoom(false);
            settings.setBuiltInZoomControls(false);
            settings.setDisplayZoomControls(false);
            settings.setMediaPlaybackRequiresUserGesture(true);
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

            gameView.setWebViewClient(new WebViewClient() {
                // Android'de harita parcasi okumayi XMLHttpRequest'e cevir.
                // Web surumundeki index.html ve fetch tabanli yukleme degismez.
                @Override
                public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                    if ("file:///android_asset/index.html".equals(url)) {
                        try (InputStream input = getAssets().open("index.html");
                             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                            byte[] chunk = new byte[8192];
                            int count;
                            while ((count = input.read(chunk)) != -1) output.write(chunk, 0, count);
                            String html = output.toString("UTF-8");
                            String loaderMarker = "const cityLoader=new THREE.GLTFLoader();";
                            String xhrLoader =
                                    "function loadCityPart(url, partName) {\n" +
                                    "  return new Promise((resolve, reject) => {\n" +
                                    "    const xhr = new XMLHttpRequest();\n" +
                                    "    xhr.open('GET', url, true);\n" +
                                    "    xhr.responseType = 'arraybuffer';\n" +
                                    "    xhr.timeout = 30000;\n" +
                                    "    xhr.onload = () => {\n" +
                                    "      const ok = (xhr.status >= 200 && xhr.status < 300) || xhr.status === 0;\n" +
                                    "      if (!ok || !xhr.response || xhr.response.byteLength === 0) {\n" +
                                    "        reject(new Error('Android dosya okuma hatasi: ' + partName + ' (HTTP ' + xhr.status + ')'));\n" +
                                    "        return;\n" +
                                    "      }\n" +
                                    "      resolve(xhr.response);\n" +
                                    "    };\n" +
                                    "    xhr.onerror = () => reject(new Error('Android dosya erisim hatasi: ' + partName));\n" +
                                    "    xhr.ontimeout = () => reject(new Error('Dosya zaman asimina ugradi: ' + partName));\n" +
                                    "    xhr.send();\n" +
                                    "  });\n" +
                                    "}\n" + loaderMarker;
                            if (!html.contains(loaderMarker)) throw new IllegalStateException("Harita yukleyici isaretcisi bulunamadi (index.html)");
                            html = html.replace(loaderMarker, xhrLoader);

                            String oldRead =
                                    "const res=await fetch(cityPartsBase+partName);\n" +
                                    "        if(!res.ok) throw new Error('Parca alinamadi: '+partName+' ('+res.status+')');\n" +
                                    "        buffers.push(await res.arrayBuffer());";
                            String newRead = "buffers.push(await loadCityPart(cityPartsBase+partName,partName));";
                            if (!html.contains(oldRead)) throw new IllegalStateException("Dokuz parca okuma blogu bulunamadi (index.html)");
                            html = html.replace(oldRead, newRead);

                            String integrityMarker = "let total=0; buffers.forEach(b=>{ total+=b.byteLength; });";
                            String integrityCheck =
                                    "const expectedPartSizes=[3000000,3000000,3000000,3000000,3000000,3000000,3000000,3000000,1505780];\n" +
                                    "      buffers.forEach((b,i)=>{ if(b.byteLength!==expectedPartSizes[i]) throw new Error('Harita parcasi boyutu hatali: city_map.part'+String(i).padStart(2,'0')+'.bin ('+b.byteLength+' byte)'); });\n" +
                                    integrityMarker;
                            if (!html.contains(integrityMarker)) throw new IllegalStateException("Harita butunluk kontrolu noktasi bulunamadi (index.html)");
                            html = html.replace(integrityMarker, integrityCheck);

                            String parseMarker = "cityLoader.parse(combined.buffer,'',gltf=>{";
                            String parseCheck =
                                    "if(total<12 || combined[0]!==0x67 || combined[1]!==0x6c || combined[2]!==0x54 || combined[3]!==0x46) throw new Error('Birlesen harita GLB basligi gecersiz'); " +
                                    "const declaredLength=(combined[8]|(combined[9]<<8)|(combined[10]<<16)|(combined[11]<<24))>>>0; " +
                                    "if(declaredLength!==total) throw new Error('Harita dosya uzunlugu uyusmuyor: '+declaredLength+' / '+total);\n      " +
                                    parseMarker;
                            if (!html.contains(parseMarker)) throw new IllegalStateException("GLB parse noktasi bulunamadi (index.html)");
                            html = html.replace(parseMarker, parseCheck);
                            Log.i(TAG, "Android harita yukleyici yamasi etkin: 9 parca / XMLHttpRequest");
                            return new WebResourceResponse("text/html", "UTF-8",
                                    new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
                        } catch (Exception e) {
                            Log.e(TAG, "Android index.html harita uyumluluk yamasi uygulanamadi", e);
                        }
                    }
                    return super.shouldInterceptRequest(view, url);
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    super.onReceivedError(view, request, error);
                    if (request.isForMainFrame()) Log.e(TAG, "WebView yukleme hatasi: " + error.getDescription() + " url=" + request.getUrl());
                }
            });
            gameView.setWebChromeClient(new WebChromeClient() {
                @Override
                public boolean onConsoleMessage(ConsoleMessage cm) {
                    Log.d(TAG, "JS[" + cm.messageLevel() + "] " + cm.message() + " -- " + cm.sourceId() + ":" + cm.lineNumber());
                    return true;
                }
            });
            setContentView(gameView);
            gameView.loadUrl("file:///android_asset/index.html");
        } catch (Throwable t) {
            Log.e(TAG, "onCreate hatasi", t);
            showErrorScreen(t);
        }
    }

    private void showErrorScreen(Throwable t) {
        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.BLACK);
        tv.setTextColor(Color.RED);
        tv.setTextSize(12);
        tv.setGravity(Gravity.TOP | Gravity.START);
        tv.setPadding(24, 48, 24, 24);
        tv.setText("Oyun baslatilamadi, hata:\n\n" + Log.getStackTraceString(t));
        tv.setMovementMethod(ScrollingMovementMethod.getInstance());
        setContentView(tv);
    }

    private void applyImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
    }

    @Override
    public void onBackPressed() {
        if (gameView != null && gameView.canGoBack()) gameView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (gameView != null) {
            gameView.stopLoading();
            gameView.loadUrl("about:blank");
            gameView.destroy();
            gameView = null;
        }
        super.onDestroy();
    }
}

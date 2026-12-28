package com.bloxfruits.calculator;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private static final String PREFS_NAME = "BloxFruitsPrefs";
    private static final String KEY_OTA_URL = "ota_url";
    private static final String DEFAULT_OTA_URL = "https://mazenwasef611-create.github.io/blox-fruits-calculator/";
    private static final String LOCAL_FALLBACK = "file:///android_asset/index.html";

    private WebView webView;
    private SharedPreferences prefs;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0F1419"));

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0F1419"));

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setAllowFileAccess(true);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame() && !LOCAL_FALLBACK.equals(view.getUrl())) {
                    view.loadUrl(LOCAL_FALLBACK);
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                if (request.isForMainFrame() && errorResponse.getStatusCode() >= 400 && !LOCAL_FALLBACK.equals(view.getUrl())) {
                    view.loadUrl(LOCAL_FALLBACK);
                }
            }
        });

        root.addView(webView);
        setContentView(root);

        loadApp();
    }

    private void loadApp() {
        String url = prefs.getString(KEY_OTA_URL, DEFAULT_OTA_URL);
        if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
            webView.clearCache(true);
            webView.loadUrl(url);
        } else {
            webView.loadUrl(LOCAL_FALLBACK);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public String getOtaUrl() {
            return prefs.getString(KEY_OTA_URL, DEFAULT_OTA_URL);
        }

        @JavascriptInterface
        public void setOtaUrl(String url) {
            prefs.edit().putString(KEY_OTA_URL, url != null ? url.trim() : "").apply();
            runOnUiThread(() -> loadApp());
        }

        @JavascriptInterface
        public void reloadApp() {
            runOnUiThread(() -> loadApp());
        }
    }
}

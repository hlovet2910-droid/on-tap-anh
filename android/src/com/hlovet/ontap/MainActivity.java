package com.hlovet.ontap;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final String HOST = "hlovet2910-droid.github.io";
    private static final String START_URL = "https://" + HOST + "/on-tap-anh/";
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0f1117"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (ActivityNotFoundException ignored) {
                }
                return true;
            }
        });
        setContentView(web);
        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(START_URL);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    // Back: đóng viewer ảnh nếu đang mở, không thì lùi lịch sử web, hết thì thoát app.
    @Override
    public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){var v=document.getElementById('viewer');if(v&&!v.hidden){document.getElementById('vclose').click();return '1';}return '0';})()",
            new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String value) {
                    if ("\"1\"".equals(value)) return;
                    if (web.canGoBack()) web.goBack();
                    else MainActivity.super.onBackPressed();
                }
            });
    }
}

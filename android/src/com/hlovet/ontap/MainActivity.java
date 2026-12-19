package com.hlovet.ontap;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String HOST = "hlovet2910-droid.github.io";
    private static final String START_URL = "https://" + HOST + "/on-tap-anh/";
    private static final int REQ_PICK_IMAGES = 1001;
    private static final int REQ_CAPTURE = 1002;
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private Uri camUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // dọn ảnh chụp tạm còn sót (quá 1 ngày)
        File[] olds = PhotoProvider.dir(this).listFiles();
        if (olds != null) {
            long now = System.currentTimeMillis();
            for (File f : olds) if (now - f.lastModified() > 86400000L) f.delete();
        }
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
        // WebView không tự mở trình chọn file -> phải override onShowFileChooser (nút "＋ Ảnh").
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                // input có capture -> mở camera; không thì mở thư viện ảnh.
                if (params.isCaptureEnabled()) {
                    try {
                        File f = new File(PhotoProvider.dir(MainActivity.this), "cam-" + System.currentTimeMillis() + ".jpg");
                        camUri = PhotoProvider.uriFor(MainActivity.this, f);
                        Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cam.putExtra(MediaStore.EXTRA_OUTPUT, camUri);
                        cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivityForResult(cam, REQ_CAPTURE);
                        return true;
                    } catch (ActivityNotFoundException e) {
                        // không có app camera -> rơi xuống mở thư viện
                    }
                }
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                try {
                    startActivityForResult(Intent.createChooser(i, "Chọn ảnh"), REQ_PICK_IMAGES);
                    return true;
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    return false;
                }
            }
        });
        web.addJavascriptInterface(new Bridge(), "AndroidSave");
        setContentView(web);
        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(START_URL);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_CAPTURE) {
            if (fileCallback == null) return;
            File f = camUri == null ? null : PhotoProvider.fileFor(this, camUri);
            Uri[] uris = (resultCode == RESULT_OK && f != null && f.length() > 0) ? new Uri[]{camUri} : null;
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
            camUri = null;
            return;
        }
        if (requestCode == REQ_PICK_IMAGES) {
            if (fileCallback == null) return;
            Uri[] uris = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null && data.getClipData().getItemCount() > 0) {
                    int n = data.getClipData().getItemCount();
                    uris = new Uri[n];
                    for (int i = 0; i < n; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    uris = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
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

    // Cầu nối cho nút "Lưu về máy" của file PDF: JS gọi begin(name) -> write(base64 nhiều lần) -> end().
    private class Bridge {
        private OutputStream os;
        private String name;

        @JavascriptInterface
        public boolean begin(String n) {
            close();
            name = n == null ? "OnTap.pdf" : n.replaceAll("[^A-Za-z0-9._-]", "_");
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    v.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                    v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) return false;
                    os = getContentResolver().openOutputStream(uri);
                } else {
                    File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (dir == null) return false;
                    os = new FileOutputStream(new File(dir, name));
                }
                return os != null;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public boolean write(String b64) {
            if (os == null) return false;
            try {
                os.write(Base64.decode(b64, Base64.DEFAULT));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public String end() {
            boolean ok = os != null;
            close();
            if (!ok) return "";
            if (Build.VERSION.SDK_INT >= 29) return "Downloads/" + name;
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            return dir == null ? name : new File(dir, name).getAbsolutePath();
        }

        private void close() {
            try {
                if (os != null) os.close();
            } catch (Exception ignored) {
            }
            os = null;
        }
    }
}

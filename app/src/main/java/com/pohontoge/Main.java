package com.pohontoge;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

public class Main extends Activity {

    /** URL website utama. GANTI bagian ini ke website kamu. */
    private static final String HOME_URL = "https://rajawalikuastro.com";

    private WebView webView;
    private String allowedHost = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Uri home = Uri.parse(HOME_URL);
        if (home.getHost() != null) {
            allowedHost = home.getHost().toLowerCase();
        }

        try {
            webView = new WebView(this);
        } catch (Throwable t) {
            // WebView sistem rusak / tidak tersedia: tampilkan pesan, jangan force close
            TextView tv = new TextView(this);
            tv.setText("WebView tidak tersedia di perangkat ini.");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(48, 48, 48, 48);
            setContentView(tv);
            return;
        }

        setupWebView(webView);
        setContentView(webView);
        webView.loadUrl(HOME_URL);
    }

    private void setupWebView(WebView wv) {
        wv.setBackgroundColor(Color.WHITE);

        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        wv.setWebViewClient(new GuardClient());
    }

    /** Hanya izinkan http/https ke domain utama (dan subdomain). Selebihnya ditahan. */
    private boolean isAllowed(String url) {
        if (url == null || allowedHost.isEmpty()) return false;
        Uri u = Uri.parse(url);
        String scheme = u.getScheme();
        if (scheme == null) return false;
        if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) return false;
        String host = u.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        return host.equals(allowedHost) || host.endsWith("." + allowedHost);
    }

    private class GuardClient extends WebViewClient {

        // true = navigasi dibatalkan (user tetap di halaman sekarang)
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return !isAllowed(url);
        }

        // Dipanggil di Android 7.0+ (API 24+)
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (request == null || request.getUrl() == null) return true;
            return !isAllowed(request.getUrl().toString());
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            // Tangkap redirect server-side / JS yang lolos dari shouldOverrideUrlLoading
            if (url != null
                    && !url.startsWith("about:")
                    && !url.startsWith("data:")
                    && !isAllowed(url)) {
                view.stopLoading();
            }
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

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            ViewGroup parent = (ViewGroup) webView.getParent();
            if (parent != null) parent.removeView(webView);
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

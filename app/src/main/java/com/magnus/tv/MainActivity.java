package com.magnus.tv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.webkit.ConsoleMessage;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String TAG = "MagnusTV";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        setupWebView();

        // Load the bundled React app
        webView.loadUrl("file:///android_asset/www/index.html");

        Log.i(TAG, "Magnus TV started - React app loading");
    }

    private void setupWebView() {
        WebSettings settings = webView.getSettings();

        // Enable JavaScript (required for React)
        settings.setJavaScriptEnabled(true);

        // Enable DOM storage (required for localStorage)
        settings.setDomStorageEnabled(true);

        // Enable database storage
        settings.setDatabaseEnabled(true);

        // Allow file access from file URLs (for loading local assets)
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);

        // Enable mixed content (HTTPS API from local file)
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        // Performance optimizations
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setRenderPriority(WebSettings.RenderPriority.HIGH);

        // Set user agent to identify as Android TV
        String userAgent = settings.getUserAgentString();
        settings.setUserAgentString(userAgent + " MagnusTV/1.0 AndroidTV");

        // WebViewClient to handle navigation
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Allow all URLs (React Router handles internal navigation)
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.i(TAG, "Page loaded: " + url);
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                Log.e(TAG, "WebView error: " + description + " (" + errorCode + ") - URL: " + failingUrl);
            }
        });

        // WebChromeClient for console messages
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d(TAG, "JS Console: " + consoleMessage.message() +
                    " (Line " + consoleMessage.lineNumber() + " of " + consoleMessage.sourceId() + ")");
                return true;
            }
        });

        // Add JavaScript interface for Android-specific features
        webView.addJavascriptInterface(new AndroidBridge(), "Android");

        // Enable remote debugging in debug builds
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Handle back button
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }

        // Handle D-pad navigation (inject into React app)
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                injectKeyEvent("ArrowUp");
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                injectKeyEvent("ArrowDown");
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                injectKeyEvent("ArrowLeft");
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                injectKeyEvent("ArrowRight");
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                injectKeyEvent("Enter");
                return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    private void injectKeyEvent(String key) {
        String js = String.format(
            "window.dispatchEvent(new KeyboardEvent('keydown', {key: '%s', bubbles: true}));",
            key
        );
        webView.evaluateJavascript(js, null);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    /**
     * JavaScript Interface for Android-specific features
     */
    public class AndroidBridge {
        @JavascriptInterface
        public void showToast(String message) {
            runOnUiThread(() ->
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show()
            );
        }

        @JavascriptInterface
        public String getDeviceInfo() {
            return "AndroidTV/" + android.os.Build.VERSION.RELEASE +
                   " Model/" + android.os.Build.MODEL;
        }

        @JavascriptInterface
        public void log(String message) {
            Log.i(TAG, "JS: " + message);
        }
    }
}

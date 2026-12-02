package com.akramhossain.quranulkarim;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.webkit.JavascriptInterface;
import android.view.HapticFeedbackConstants;
import android.webkit.JsResult;
import androidx.appcompat.app.AlertDialog;

public class DhikrReflectionActivity extends AppCompatActivity {

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_dhikr_reflection);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        webView = findViewById(R.id.webView);

        webView.setBackgroundColor(
                Color.parseColor("#0D1521")
        );

        webView.setLayerType(
                View.LAYER_TYPE_HARDWARE, null
        );

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);

        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        settings.setTextZoom(100);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public boolean onJsConfirm(
                    WebView view,
                    String url,
                    String message,
                    JsResult result
            ) {

                AlertDialog dialog = new AlertDialog.Builder(
                        DhikrReflectionActivity.this
                )
                        .setTitle("Reset counter?")
                        .setMessage(
                                "Your current dhikr progress will be reset to zero."
                        )
                        .setPositiveButton("Reset", (d, which) -> {
                            result.confirm();
                        })
                        .setNegativeButton("Cancel", (d, which) -> {
                            result.cancel();
                        })
                        .setOnCancelListener(d -> {
                            result.cancel();
                        })
                        .create();

                dialog.show();

                int gold = Color.parseColor("#E9C46A");

                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(gold);

                dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .setTextColor(Color.parseColor("#A9B5C7"));

                return true;
            }
        });

        webView.addJavascriptInterface(
                new DhikrBridge(),
                "Android"
        );

        webView.loadUrl(
                "file:///android_asset/dhikr/index.html"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    protected void onPause() {

        if (webView != null) {
            webView.onPause();
        }

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }

    private class DhikrBridge {

        @JavascriptInterface
        public void vibrate() {
            runOnUiThread(() -> {
                if (webView != null) {
                    webView.performHapticFeedback(
                            HapticFeedbackConstants.CLOCK_TICK
                    );
                }
            });
        }
    }
}


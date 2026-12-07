package com.solver.app;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "http://127.0.0.1:8080";

    private WebView webView;
    private ProgressBar progressBar;
    private LinearLayout splashView;
    private LinearLayout errorView;
    private TextView errorDetails;
    private boolean hasPageError = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#090d16"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#090d16"));
        webView.setAlpha(0f);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setVisibility(View.GONE);
        progressBar.getProgressDrawable().setColorFilter(
                Color.parseColor("#38bdf8"),
                android.graphics.PorterDuff.Mode.SRC_IN
        );
        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(3),
                Gravity.TOP
        );

        splashView = buildSplashView();
        errorView = buildErrorView();
        errorView.setVisibility(View.GONE);

        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        root.addView(progressBar, barParams);
        root.addView(errorView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        root.addView(splashView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        setContentView(root);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setProgress(100);
                    progressBar.postDelayed(() -> progressBar.setVisibility(View.GONE), 220);
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                hasPageError = false;
                errorView.setVisibility(View.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!hasPageError) {
                    revealContent();
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    hasPageError = true;
                    showErrorScreen(error.getDescription() != null
                            ? error.getDescription().toString()
                            : "تعذر الاتصال بالسيرفر المحلي (127.0.0.1:8080)");
                }
            }
        });

        animateSplashEntrance();
        new Handler(Looper.getMainLooper()).postDelayed(() -> webView.loadUrl(TARGET_URL), 650);
    }

    private LinearLayout buildSplashView() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#090d16"));
        layout.setPadding(dp(24), dp(24), dp(24), dp(24));

        TextView icon = new TextView(this);
        icon.setText("💎");
        icon.setTextSize(46);
        icon.setGravity(Gravity.CENTER);

        TextView title = new TextView(this);
        title.setText("Solver Pro");
        title.setTextColor(Color.parseColor("#38bdf8"));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(4));

        TextView subtitle = new TextView(this);
        subtitle.setText("جاري الاتصال بالواجهة التفاعلية...");
        subtitle.setTextColor(Color.parseColor("#94a3b8"));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);

        layout.addView(icon);
        layout.addView(title);
        layout.addView(subtitle);
        return layout;
    }

    private LinearLayout buildErrorView() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#090d16"));
        layout.setPadding(dp(28), dp(28), dp(28), dp(28));

        TextView title = new TextView(this);
        title.setText("السيرفر المحلي غير متاح حالياً");
        title.setTextColor(Color.parseColor("#f8fafc"));
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);

        errorDetails = new TextView(this);
        errorDetails.setText("تأكد من تشغيل app.py داخل Termux على المنفذ 8080");
        errorDetails.setTextColor(Color.parseColor("#94a3b8"));
        errorDetails.setTextSize(13);
        errorDetails.setGravity(Gravity.CENTER);
        errorDetails.setPadding(0, dp(8), 0, dp(20));

        Button retryBtn = new Button(this);
        retryBtn.setText("🔄 إعادة المحاولة");
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setTextSize(15);
        retryBtn.setPadding(dp(24), dp(12), dp(24), dp(12));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#0284c7"));
        bg.setCornerRadius(dp(12));
        retryBtn.setBackground(bg);

        retryBtn.setOnClickListener(v -> {
            ObjectAnimator pulse = ObjectAnimator.ofFloat(retryBtn, "scaleX", 1f, 0.96f, 1f);
            pulse.setDuration(180);
            pulse.start();

            hasPageError = false;
            errorView.setVisibility(View.GONE);
            splashView.setVisibility(View.VISIBLE);
            splashView.setAlpha(1f);
            webView.setAlpha(0f);
            webView.loadUrl(TARGET_URL);
        });

        layout.addView(title);
        layout.addView(errorDetails);
        layout.addView(retryBtn);
        return layout;
    }

    private void animateSplashEntrance() {
        splashView.setAlpha(0f);
        splashView.setScaleX(0.92f);
        splashView.setScaleY(0.92f);

        splashView.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void revealContent() {
        webView.setAlpha(0f);
        webView.animate()
                .alpha(1f)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        splashView.animate()
                .alpha(0f)
                .scaleX(1.04f)
                .scaleY(1.04f)
                .setDuration(280)
                .withEndAction(() -> splashView.setVisibility(View.GONE))
                .start();
    }

    private void showErrorScreen(String message) {
        errorDetails.setText(message);
        errorView.setVisibility(View.VISIBLE);
        errorView.setAlpha(0f);
        errorView.animate().alpha(1f).setDuration(220).start();

        splashView.animate()
                .alpha(0f)
                .setDuration(200)
                .withEndAction(() -> splashView.setVisibility(View.GONE))
                .start();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

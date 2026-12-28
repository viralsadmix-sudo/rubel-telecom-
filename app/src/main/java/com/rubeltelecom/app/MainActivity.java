package com.rubeltelecom.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.webkit.WebViewAssetLoader;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://appassets.androidplatform.net/assets/index.html";
    private static final String BASE_URL = "https://appassets.androidplatform.net/assets/";
    private WebViewAssetLoader assetLoader;
    private static final int FILE_CHOOSER_REQUEST = 4102;

    private final int navy = Color.rgb(6, 17, 38);
    private final int panel = Color.rgb(13, 31, 59);
    private final int blue = Color.rgb(8, 124, 240);
    private final int cyan = Color.rgb(0, 184, 213);
    private final int white = Color.rgb(239, 247, 255);
    private final int muted = Color.rgb(177, 198, 224);

    private WebView webView;
    private ProgressBar progressBar;
    private ValueCallback<Uri[]> fileCallback;
    private View nativeHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(7, 21, 47));
        getWindow().setNavigationBarColor(navy);
        buildAppShell();
        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
            if (webView.getUrl() != null) showWebView();
            else showNativeHome();
        } else {
            showNativeHome();
        }
        String requestedUrl = getIntent().getStringExtra("open_url");
        if (requestedUrl != null && !requestedUrl.isEmpty()) openInApp(requestedUrl);
    }

    private void buildAppShell() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(navy);

        webView = new WebView(this);
        assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setLoadsImagesAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setUserAgentString(settings.getUserAgentString() + " RubelTelecomAndroid/1.1");
        webView.setBackgroundColor(navy);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                return assetLoader.shouldInterceptRequest(Uri.parse(url));
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return routeUrl(request.getUrl());
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return routeUrl(Uri.parse(url));
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    Intent intent = params.createIntent();
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                    return true;
                } catch (ActivityNotFoundException | SecurityException e) {
                    fileCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
            }
        });

        nativeHome = buildNativeHome();
        root.addView(webView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ));
        root.addView(nativeHome, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(cyan));
        progressBar.setBackgroundColor(Color.TRANSPARENT);
        progressBar.setVisibility(View.GONE);
        FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(3), Gravity.TOP
        );
        root.addView(progressBar, progressParams);
        setContentView(root);
        showNativeHome();
    }

    private View buildNativeHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(navy);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(20), dp(36), dp(20), dp(28));

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        brandRow.addView(logo, new LinearLayout.LayoutParams(dp(58), dp(58)));
        TextView name = text("Rubel Telecom", 24, white, true);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-2, -2);
        nameParams.leftMargin = dp(12);
        brandRow.addView(name, nameParams);
        page.addView(brandRow);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(22), dp(30), dp(22), dp(28));
        hero.setBackground(roundedGradient(new int[]{Color.rgb(20, 67, 125), Color.rgb(6, 17, 38)}, dp(24), Color.rgb(75, 156, 255)));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.topMargin = dp(34);
        page.addView(hero, heroParams);

        TextView icon = text("🗳️", 48, white, true);
        icon.setGravity(Gravity.CENTER);
        hero.addView(icon);
        TextView heading = text("ভোটার স্লিপ সিস্টেম", 25, white, true);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(-1, -2);
        headingParams.topMargin = dp(12);
        hero.addView(heading, headingParams);
        TextView description = text("PDF আপলোডের পর প্রকাশিত তালিকায় নাম, ক্রমিক নম্বর ও ঠিকানা খুঁজে ৩×৫ বা ৪×৬ ইঞ্চির স্লিপ ডাউনলোড করুন।", 14, muted, false);
        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(-1, -2);
        descParams.topMargin = dp(9);
        hero.addView(description, descParams);

        TextView primary = text("🔎   ভোটার তালিকা খুলুন", 17, Color.WHITE, true);
        primary.setGravity(Gravity.CENTER);
        primary.setPadding(dp(14), dp(16), dp(14), dp(16));
        primary.setBackground(roundedGradient(new int[]{blue, cyan}, dp(14), Color.rgb(77, 220, 255)));
        primary.setOnClickListener(v -> openInApp(BASE_URL + "voter-search.html"));
        LinearLayout.LayoutParams primaryParams = new LinearLayout.LayoutParams(-1, -2);
        primaryParams.topMargin = dp(22);
        hero.addView(primary, primaryParams);

        TextView admin = text("⚙️   অ্যাডমিন: তালিকা ও প্রার্থীর তথ্য পরিচালনা", 14, Color.rgb(190, 220, 255), true);
        admin.setGravity(Gravity.CENTER);
        admin.setPadding(dp(12), dp(16), dp(12), dp(12));
        admin.setOnClickListener(v -> openInApp(BASE_URL + "admin.html"));
        LinearLayout.LayoutParams adminParams = new LinearLayout.LayoutParams(-1, -2);
        adminParams.topMargin = dp(12);
        hero.addView(admin, adminParams);

        TextView footer = text("শুধু ভোটার তালিকা ও স্লিপের প্রয়োজনীয় সুবিধা", 12, muted, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(22);
        page.addView(footer, footerParams);

        scroll.addView(page);
        return scroll;
    }

    private Tile tile(String emoji, String title, String subtitle, String url) {
        return new Tile(emoji, title, subtitle, url);
    }

    private void addTileRow(LinearLayout parent, Tile left, Tile right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
        rowParams.bottomMargin = dp(10);
        parent.addView(row, rowParams);
        row.addView(makeTile(left), new LinearLayout.LayoutParams(0, dp(112), 1));
        View gap = new View(this);
        row.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        row.addView(makeTile(right), new LinearLayout.LayoutParams(0, dp(112), 1));
    }

    private View makeTile(Tile item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(10), dp(12));
        card.setBackground(roundedGradient(new int[]{Color.rgb(17, 43, 78), panel}, dp(17), Color.rgb(36, 72, 113)));
        TextView icon = text(item.emoji, 22, white, true);
        TextView title = text(item.title, 14, white, true);
        TextView subtitle = text(item.subtitle, 11, muted, false);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(5);
        card.addView(icon);
        card.addView(title, titleParams);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(2);
        card.addView(subtitle, subParams);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> openInApp(item.url));
        return card;
    }

    private void openInApp(String url) {
        showWebView();
        webView.loadUrl(url);
    }

    private void showWebView() {
        nativeHome.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
    }

    private void showNativeHome() {
        webView.setVisibility(View.GONE);
        nativeHome.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);
    }

    private boolean routeUrl(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme();
        if ("sabbir".equalsIgnoreCase(scheme)) {
            startActivity(new Intent(this, SabbirVoiceActivity.class));
            return true;
        }
        if ("https".equalsIgnoreCase(scheme) && "appassets.androidplatform.net".equalsIgnoreCase(uri.getHost())) {
            return false;
        }
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)
                || "mailto".equalsIgnoreCase(scheme) || "tel".equalsIgnoreCase(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException ignored) { }
            return true;
        }
        return true;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        view.setIncludeFontPadding(true);
        return view;
    }

    private GradientDrawable roundedGradient(int[] colors, int radiusDp, int strokeColor) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        shape.setCornerRadius(dp(radiusDp));
        shape.setStroke(dp(1), strokeColor);
        return shape;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && fileCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            fileCallback.onReceiveValue(results);
            fileCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.getVisibility() == View.VISIBLE) {
            if (webView.canGoBack()) webView.goBack();
            else showNativeHome();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }

    private static class Tile {
        final String emoji, title, subtitle, url;
        Tile(String emoji, String title, String subtitle, String url) {
            this.emoji = emoji;
            this.title = title;
            this.subtitle = subtitle;
            this.url = url;
        }
    }
}

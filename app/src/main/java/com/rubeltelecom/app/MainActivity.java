package com.rubeltelecom.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import android.util.Base64;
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
            // Use the already-authorized Appwrite Web hostname as the local asset origin.
            // The /assets/ paths are still served from the APK, not fetched from GitHub Pages.
            .setDomain("viralsadmix-sudo.github.io")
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
        LinearLayout webShell = new LinearLayout(this);
        webShell.setOrientation(LinearLayout.VERTICAL);
        webShell.setBackgroundColor(Color.rgb(239, 245, 241));

        LinearLayout appNav = new LinearLayout(this);
        appNav.setOrientation(LinearLayout.HORIZONTAL);
        appNav.setGravity(Gravity.CENTER_VERTICAL);
        appNav.setPadding(dp(10), dp(5), dp(10), dp(5));
        appNav.setBackgroundColor(Color.rgb(5, 91, 67));

        TextView navHome = text("⌂  হোম", 15, Color.WHITE, true);
        navHome.setGravity(Gravity.CENTER);
        navHome.setPadding(dp(15), dp(9), dp(15), dp(9));
        navHome.setBackground(roundedGradient(new int[]{Color.rgb(14, 100, 73), Color.rgb(5, 70, 53)}, dp(10), Color.rgb(180, 230, 210)));
        navHome.setOnClickListener(v -> showNativeHome());
        appNav.addView(navHome);

        TextView navBack = text("←  পেছনে", 14, Color.WHITE, true);
        navBack.setGravity(Gravity.CENTER);
        navBack.setPadding(dp(14), dp(9), dp(14), dp(9));
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-2, -2);
        backParams.leftMargin = dp(8);
        appNav.addView(navBack, backParams);
        navBack.setOnClickListener(v -> {
            if (webView != null && webView.canGoBack()) webView.goBack();
            else showNativeHome();
        });

        webShell.addView(appNav, new LinearLayout.LayoutParams(-1, -2));
        webShell.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(webShell, new FrameLayout.LayoutParams(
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
        scroll.setBackgroundColor(Color.rgb(239, 245, 241));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(28));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(20), dp(28), dp(20), dp(28));
        hero.setBackground(roundedGradient(new int[]{Color.rgb(14, 100, 73), Color.rgb(5, 70, 53)}, dp(25), Color.rgb(185, 38, 59)));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.bottomMargin = dp(20);
        page.addView(hero, heroParams);

        ImageView logo = new ImageView(this);
        try (java.io.InputStream photoStream = getAssets().open("profile-photo.jpg.b64")) {
            java.io.ByteArrayOutputStream photoBytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = photoStream.read(buffer)) != -1) photoBytes.write(buffer, 0, count);
            byte[] decodedPhoto = Base64.decode(photoBytes.toByteArray(), Base64.DEFAULT);
            logo.setImageBitmap(BitmapFactory.decodeByteArray(decodedPhoto, 0, decodedPhoto.length));
        } catch (Exception ignored) {
            logo.setImageResource(R.drawable.ic_launcher);
        }
        logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable logoBorder = new GradientDrawable();
        logoBorder.setShape(GradientDrawable.OVAL);
        logoBorder.setColor(Color.WHITE);
        logo.setBackground(logoBorder);
        logo.setClipToOutline(true);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(112), dp(112));
        logoParams.bottomMargin = dp(10);
        hero.addView(logo, logoParams);

        TextView heading = text("নির্বাচনী অফিস", 27, Color.WHITE, true);
        heading.setGravity(Gravity.CENTER);
        hero.addView(heading);
        TextView sub = text("ভোটার স্লিপ সেবা", 17, Color.rgb(229, 248, 239), false);
        sub.setGravity(Gravity.CENTER);
        hero.addView(sub);
        TextView credit = text("অ্যাপ তৈরি: সাব্বির আহমেদ রুবেল", 14, Color.rgb(229, 248, 239), false);
        credit.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams creditParams = new LinearLayout.LayoutParams(-1, -2);
        creditParams.topMargin = dp(5);
        hero.addView(credit, creditParams);

        addTileRow(page,
            tile("🔎", "ভোটার খুঁজুন", "নাম দিয়ে অনুসন্ধান", BASE_URL + "voter-search.html"),
            tile("📂", "তালিকা আপলোড", "PDF তালিকা যুক্ত করুন", BASE_URL + "admin.html#voterPdf"));
        addTileRow(page,
            tile("⚙️", "প্রার্থীর প্রোফাইল", "নাম ও প্রতীক সংরক্ষণ", BASE_URL + "admin.html#candidateForm"),
            tile("❓", "ব্যবহারবিধি", "কীভাবে ব্যবহার করবেন", "help"));
        
        TextView about = text("👤  আমার পরিচিতি", 17, Color.WHITE, true);
        about.setGravity(Gravity.CENTER);
        about.setPadding(dp(14), dp(14), dp(14), dp(14));
        about.setBackground(roundedGradient(new int[]{Color.rgb(14, 100, 73), Color.rgb(5, 91, 67)}, dp(12), Color.rgb(14, 100, 73)));
        LinearLayout.LayoutParams aboutParams = new LinearLayout.LayoutParams(-1, -2);
        aboutParams.topMargin = dp(2);
        page.addView(about, aboutParams);
        about.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("আমার পরিচিতি")
            .setMessage("নির্বাচনী অফিস — ভোটার স্লিপ সেবা।\nঅ্যাপ তৈরি: সাব্বির আহমেদ রুবেল।")
            .setPositiveButton("ঠিক আছে", null).show());

        TextView status = text("ভোটার তালিকা আপলোডের পর অনুসন্ধান শুরু করুন", 14, Color.rgb(30, 48, 39), true);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(18);
        statusParams.bottomMargin = dp(18);
        page.addView(status, statusParams);

        TextView home = text("←  হোমে ফিরুন", 16, Color.rgb(32, 48, 40), false);
        home.setGravity(Gravity.CENTER);
        home.setPadding(dp(12), dp(14), dp(12), dp(14));
        home.setBackground(roundedGradient(new int[]{Color.WHITE, Color.rgb(250, 252, 250)}, dp(11), Color.rgb(207, 218, 211)));
        page.addView(home);
        home.setOnClickListener(v -> showNativeHome());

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
        card.setBackground(roundedGradient(new int[]{Color.WHITE, Color.rgb(250, 252, 250)}, dp(17), Color.rgb(207, 218, 211)));
        card.setElevation(dp(2));
        View topAccent = new View(this);
        topAccent.setBackgroundColor(Color.rgb(14, 100, 73));
        TextView icon = text(item.emoji, 22, Color.rgb(14, 100, 73), true);
        TextView title = text(item.title, 16, Color.rgb(25, 39, 31), true);
        TextView subtitle = text(item.subtitle, 11, Color.rgb(95, 112, 101), false);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(5);
        card.addView(icon);
        card.addView(title, titleParams);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(2);
        card.addView(subtitle, subParams);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            if ("help".equals(item.url)) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("ব্যবহারবিধি")
                    .setMessage("১. তালিকা আপলোড থেকে PDF দিন।\n২. প্রার্থীর প্রোফাইলে নাম, পদ ও প্রতীক সংরক্ষণ করুন।\n৩. ভোটার খুঁজুন থেকে নাম লিখে ভোটার নির্বাচন করুন।\n৪. ৩×৫ বা ৪×৬ ইঞ্চি স্লিপ PNG হিসেবে ডাউনলোড করুন।")
                    .setPositiveButton("বুঝেছি", null).show();
            } else openInApp(item.url);
        });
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
        if ("https".equalsIgnoreCase(scheme) && "viralsadmix-sudo.github.io".equalsIgnoreCase(uri.getHost())) {
            return false;
        }
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            // Keep web navigation inside the app's WebView instead of launching an external browser.
            if (webView != null) webView.loadUrl(uri.toString());
            return true;
        }
        if ("mailto".equalsIgnoreCase(scheme) || "tel".equalsIgnoreCase(scheme)) {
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

package com.baegdusan.booxfamilydashboard;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 봉담 가족 대시보드 — Boox Poke 3 (Android 10 / API 29) 전용 WebView 앱.
 *
 * 외부 라이브러리 없이 android.app.Activity + android.webkit.WebView 만 사용한다.
 * 화면 전체는 assets/index.html 에 구현되어 있으며, Open-Meteo API 는 페이지 안의
 * JavaScript(fetch)가 직접 호출하고 결과를 localStorage 에 저장한다.
 */
public class MainActivity extends Activity {

    private static final String DASHBOARD_URL = "file:///android_asset/index.html";

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        // 대시보드 상시 표시용: 화면 꺼짐 방지 + 상태 표시줄 숨김
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_FULLSCREEN);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        webView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        // localStorage(날씨 캐시 + 사용자 일정) 사용
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        // assets/index.html 을 file:///android_asset/ 로 읽기 위함
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        // 시스템 글자 크기 설정과 무관하게 1072x1448 화면에 맞춘 레이아웃 유지
        settings.setTextZoom(100);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // window.confirm() 등 JS 대화상자 표시용 (일정 삭제 확인)
        webView.setWebChromeClient(new WebChromeClient());

        // 대시보드는 로컬 페이지 하나만 표시한다. 외부 링크 이동은 차단한다.
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return true;
            }
        });

        setContentView(webView);

        if (savedInstanceState == null) {
            webView.loadUrl(DASHBOARD_URL);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.resumeTimers();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
            webView.pauseTimers();
        }
        super.onPause();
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
    protected void onDestroy() {
        if (webView != null) {
            if (webView.getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) webView.getParent()).removeView(webView);
            }
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

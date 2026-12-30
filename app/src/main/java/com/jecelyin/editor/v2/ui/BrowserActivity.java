package com.jecelyin.editor.v2.ui;
import android.content.*; import android.graphics.Bitmap; import android.net.Uri;
import android.os.*; import android.support.annotation.Nullable; import android.support.v7.widget.Toolbar;
import android.view.*; import android.webkit.*; import android.widget.ProgressBar;
import com.jecelyin.common.utils.SysUtils; import com.jecelyin.editor.v2.*;
public class BrowserActivity extends BaseActivity {
    private String url;
    public static void startActivity(Context c, String title, String url) {
        c.startActivity(new Intent(c, BrowserActivity.class).putExtra("title", title).putExtra("url", url));
    }
    @Override protected void onCreate(@Nullable Bundle b) {
        super.onCreate(b); setContentView(R.layout.browser_activity);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Intent it = getIntent(); getSupportActionBar().setTitle(it.getStringExtra("title"));
        final ProgressBar pb = (ProgressBar) findViewById(R.id.progressBar);
        WebView wv = (WebView) findViewById(R.id.webView);
        wv.getSettings().setUserAgentString("Android/" + Build.VERSION.SDK_INT + ", 920 Text Editor/" + SysUtils.getVersionName(this));
        pb.setMax(100);
        wv.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) { pb.setProgress(p); }
        });
        wv.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String u, Bitmap f) { super.onPageStarted(v, u, f); pb.setVisibility(View.VISIBLE); pb.setProgress(0); }
            @Override public void onPageFinished(WebView v, String u) { super.onPageFinished(v, u); pb.setVisibility(View.GONE); }
        });
        url = it.getStringExtra("url"); wv.loadUrl(url);
    }
    @Override public boolean onCreateOptionsMenu(Menu m) { getMenuInflater().inflate(R.menu.browser_menu, m); return super.onCreateOptionsMenu(m); }
    @Override public boolean onOptionsItemSelected(MenuItem i) {
        if (i.getItemId() == R.id.open_with_browser) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); return true; }
        return super.onOptionsItemSelected(i);
    }
}
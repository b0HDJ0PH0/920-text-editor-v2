package com.jecelyin.editor.v2.ui;
import android.content.*; import android.os.Bundle; import android.support.annotation.Nullable;
import android.support.v7.widget.Toolbar; import android.util.Log; import android.view.*;
import com.jecelyin.common.utils.UIUtils; import com.jecelyin.editor.v2.*;
public class FeedbackActivity extends BaseActivity {
    public static void startActivity(Context c, Exception e) {
        c.startActivity(new Intent(c, FeedbackActivity.class).putExtra("exception", e == null ? "" : Log.getStackTraceString(e)));
    }
    @Override protected void onCreate(@Nullable Bundle b) {
        super.onCreate(b); setContentView(R.layout.feedback_activity);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
    @Override public boolean onCreateOptionsMenu(Menu m) { getMenuInflater().inflate(R.menu.feedback_menu, m); return super.onCreateOptionsMenu(m); }
    @Override public boolean onOptionsItemSelected(MenuItem i) {
        if (i.getItemId() == R.id.send) { UIUtils.toast(this, "Disabled"); return true; }
        return super.onOptionsItemSelected(i);
    }
}
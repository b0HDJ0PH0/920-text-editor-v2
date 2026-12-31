package com.jecelyin.android.file_explorer;
import android.app.Activity; import android.content.Intent; import android.os.Bundle;
import android.support.annotation.*; import android.support.v4.view.ViewPager; import android.support.v7.widget.Toolbar;
import android.text.TextUtils; import android.view.*; import android.widget.*;
import com.jecelyin.common.widget.ModernDialog; import com.jecelyin.android.file_explorer.adapter.FileListPagerAdapter;
import com.jecelyin.android.file_explorer.io.*; import com.jecelyin.android.file_explorer.listener.OnClipboardDataChangedListener;
import com.jecelyin.android.file_explorer.util.FileListSorter; import com.jecelyin.common.app.JecApp;
import com.jecelyin.common.utils.*; import com.jecelyin.common.utils.command.ShellDaemon;
import com.jecelyin.editor.v2.*; import java.io.File; import java.nio.charset.Charset; import java.util.*;

public class FileExplorerActivity extends FullScreenActivity implements View.OnClickListener, OnClipboardDataChangedListener {
    private EditText fnEt; private TextView encTv; private ViewPager vp;
    private static final int MODE_PICK_FILE = 1, MODE_PICK_PATH = 2;
    private int mode; private String fileEncoding, lastPath; private FileClipboard fc; private MenuItem pasteMenu;
    public static void startPickFileActivity(Activity a, String d, int r) { a.startActivityForResult(new Intent(a, FileExplorerActivity.class).putExtra("mode", MODE_PICK_FILE).putExtra("dest_file", d), r); }
    public static void startPickPathActivity(Activity a, String d, String f, String e, int r) { a.startActivityForResult(new Intent(a, FileExplorerActivity.class).putExtra("mode", MODE_PICK_PATH).putExtra("dest_file", d).putExtra("filename", f).putExtra("encoding", e), r); }
    @NonNull public static String getFile(Intent it) { return it.getStringExtra("file"); }
    @Nullable public static String getFileEncoding(Intent it) { return it.getStringExtra("encoding"); }
    @Override protected void onDestroy() { super.onDestroy(); ((JecApp)getApplication()).watch(this); ShellDaemon.getShell().reset(); }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.file_explorer_activity);
        fnEt = (EditText) findViewById(R.id.filename_editText); encTv = (TextView) findViewById(R.id.file_encoding_textView); vp = (ViewPager) findViewById(R.id.viewPager);
        Intent it = getIntent(); mode = it.getIntExtra("mode", MODE_PICK_FILE);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar)); getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(mode == MODE_PICK_FILE ? R.string.open_file : R.string.save_file);
        lastPath = Pref.getInstance(this).getLastOpenPath(); if (TextUtils.isEmpty(lastPath)) lastPath = SysUtils.getInternalStorageDirectory();
        String dp = it.getStringExtra("dest_file"), fn = it.getStringExtra("filename");
        if (!TextUtils.isEmpty(dp)) { File d = new File(dp); lastPath = d.isFile() ? d.getParent() : d.getPath(); fnEt.setText(d.getName()); }
        else fnEt.setText(TextUtils.isEmpty(fn) ? getString(R.string.untitled_file_name) : fn + ".txt");
        FileListPagerAdapter ad = new FileListPagerAdapter(getSupportFragmentManager()); ad.addPath(new LocalFile(lastPath)); vp.setAdapter(ad);
        findViewById(R.id.save_btn).setOnClickListener(this); encTv.setOnClickListener(this);
        fileEncoding = it.getStringExtra("encoding"); encTv.setText(TextUtils.isEmpty(fileEncoding) ? getString(R.string.auto_detection_encoding) : fileEncoding);
        findViewById(R.id.filename_layout).setVisibility(mode == MODE_PICK_FILE ? View.GONE : View.VISIBLE);
        getFileClipboard().setOnClipboardDataChangedListener(this);
    }
    private void updateSortMenuTitles(Menu m, Pref p) {
        if (m == null) return;
        int cur = p.getFileSortType();
        String arrow = p.isFileSortAsc() ? " ↑" : " ↓";
        int[] ids = {R.id.sort_by_name_menu, R.id.sort_by_datetime_menu, R.id.sort_by_size_menu, R.id.sort_by_type_menu};
        int[] types = {FileListSorter.SORT_NAME, FileListSorter.SORT_DATE, FileListSorter.SORT_SIZE, FileListSorter.SORT_TYPE};
        int[] strs = {R.string.sort_by_name, R.string.sort_by_datetime, R.string.sort_by_size, R.string.sort_by_type};
        for (int k = 0; k < ids.length; k++) {
            MenuItem mi = m.findItem(ids[k]);
            if (mi != null) {
                boolean active = (cur == types[k]);
                mi.setChecked(active);
                mi.setTitle(getString(strs[k]) + (active ? arrow : ""));
            }
        }
    }
    private Menu optionsMenuRef;
    @Override public boolean onCreateOptionsMenu(Menu m) {
        this.optionsMenuRef = m;
        getMenuInflater().inflate(R.menu.explorer_menu, m); Pref p = Pref.getInstance(this);
        m.findItem(R.id.show_hidden_files_menu).setChecked(p.isShowHiddenFiles()); pasteMenu = m.findItem(R.id.paste_menu);
        updateSortMenuTitles(m, p);
        return super.onCreateOptionsMenu(m);
    }
    @Override public boolean onOptionsItemSelected(MenuItem i) {
        Pref p = Pref.getInstance(this); int id = i.getItemId();
        if (id == R.id.show_hidden_files_menu) { i.setChecked(!i.isChecked()); p.setShowHiddenFiles(i.isChecked()); }
        else if (id == R.id.sort_by_name_menu || id == R.id.sort_by_datetime_menu || id == R.id.sort_by_size_menu || id == R.id.sort_by_type_menu) {
            int targetType = id == R.id.sort_by_datetime_menu ? FileListSorter.SORT_DATE : id == R.id.sort_by_size_menu ? FileListSorter.SORT_SIZE : id == R.id.sort_by_type_menu ? FileListSorter.SORT_TYPE : FileListSorter.SORT_NAME;
            if (p.getFileSortType() == targetType) {
                p.setFileSortAsc(!p.isFileSortAsc());
            } else {
                p.setFileSortType(targetType);
                p.setFileSortAsc(true);
            }
            updateSortMenuTitles(optionsMenuRef, p);
        }
        return super.onOptionsItemSelected(i);
    }
    boolean onSelectFile(JecFile f) {
        if (f.isFile()) { if (mode == MODE_PICK_FILE) { setResult(RESULT_OK, new Intent().putExtra("file", f.getPath()).putExtra("encoding", fileEncoding)); finish(); } else fnEt.setText(f.getName()); return true; }
        else if (f.isDirectory()) lastPath = f.getPath(); return false;
    }
    @Override public void onClick(View v) { if (v.getId() == R.id.save_btn) onSave(); else if (v.getId() == R.id.file_encoding_textView) onShowEncodingList(); }
    private void onShowEncodingList() {
        String[] modern = {"UTF-8", "UTF-16LE", "UTF-16BE", "Windows-1251", "KOI8-R", "ISO-8859-1"};
        int sel = 0, i = 1; String[] ns = new String[modern.length + 1]; ns[0] = getString(R.string.auto_detection_encoding);
        for (String n : modern) { if (n.equalsIgnoreCase(fileEncoding)) sel = i; ns[i++] = n; }
        try { new ModernDialog.Builder(this).title(R.string.file_encoding).items(ns).itemsCallbackSingleChoice(sel, (d, v, idx, cs) -> { encTv.setText(cs); fileEncoding = idx > 0 ? cs.toString() : null; return true; }).show(); } catch (Exception e) {}
    }
    private void onSave() {
        String fn = fnEt.getText().toString().trim(); if (TextUtils.isEmpty(fn) || IOUtils.isInvalidFilename(fn) || TextUtils.isEmpty(lastPath)) return;
        File f = new File(lastPath); if (f.isFile()) f = f.getParentFile(); final File nf = new File(f, fn);
        if (nf.exists()) UIUtils.showConfirmDialog(getContext(), getString(R.string.override_file_prompt, fn), new UIUtils.OnClickCallback() { @Override public void onOkClick() { saveAndFinish(nf); } }); else saveAndFinish(nf);
    }
    private void saveAndFinish(File f) { setResult(RESULT_OK, new Intent().putExtra("file", f.getPath()).putExtra("encoding", fileEncoding)); finish(); }
    public FileClipboard getFileClipboard() { if (fc == null) fc = new FileClipboard(); return fc; }
    @Override public void onClipboardDataChanged() { if (pasteMenu != null) pasteMenu.setVisible(getFileClipboard().canPaste()); }
}
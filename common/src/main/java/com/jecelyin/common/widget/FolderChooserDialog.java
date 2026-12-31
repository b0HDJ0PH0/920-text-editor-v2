package com.jecelyin.common.widget;

import android.content.Context;
import android.os.Environment;
import android.support.annotation.NonNull;
import android.view.View;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class FolderChooserDialog {
    public interface FolderCallback {
        void onFolderSelection(@NonNull FolderChooserDialog dialog, @NonNull File folder);
    }

    public static class Builder {
        private final Context context;
        private File initialPath = Environment.getExternalStorageDirectory();
        public Builder(@NonNull Context context) { this.context = context; }
        public Builder initialPath(String path) { if (path != null) this.initialPath = new File(path); return this; }
        public Builder chooseButton(int res) { return this; }
        public Builder cancelButton(int res) { return this; }
        public FolderChooserDialog build() { return new FolderChooserDialog(context, initialPath); }
        public FolderChooserDialog show() { FolderChooserDialog d = build(); d.show(); return d; }
    }

    private final Context context;
    private File currentDir;

    public FolderChooserDialog(Context context, File startDir) {
        this.context = context;
        this.currentDir = (startDir != null && startDir.isDirectory()) ? startDir : Environment.getExternalStorageDirectory();
    }

    public void show() {
        final List<File> dirs = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        if (currentDir.getParentFile() != null) {
            dirs.add(currentDir.getParentFile());
            names.add(".. (Назад)");
        }
        File[] children = currentDir.listFiles();
        if (children != null) {
            Arrays.sort(children, new Comparator<File>() {
                @Override public int compare(File a, File b) { return a.getName().compareToIgnoreCase(b.getName()); }
            });
            for (File f : children) {
                if (f.isDirectory() && !f.getName().startsWith(".")) {
                    dirs.add(f);
                    names.add("📁 " + f.getName());
                }
            }
        }
        new ModernDialog.Builder(context)
                .title(currentDir.getAbsolutePath())
                .items(names)
                .itemsCallback(new ModernDialog.ListCallback() {
                    @Override
                    public void onSelection(ModernDialog dialog, View itemView, int position, CharSequence text) {
                        currentDir = dirs.get(position);
                        show();
                    }
                })
                .positiveText("Выбрать эту папку")
                .negativeText(android.R.string.cancel)
                .onPositive(new ModernDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull ModernDialog dialog, @NonNull ModernDialog.Action which) {
                        if (context instanceof FolderCallback) {
                            ((FolderCallback) context).onFolderSelection(FolderChooserDialog.this, currentDir);
                        }
                    }
                })
                .show();
    }
}

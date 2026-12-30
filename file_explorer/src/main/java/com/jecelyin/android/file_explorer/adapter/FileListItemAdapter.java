package com.jecelyin.android.file_explorer.adapter;
import android.content.res.Resources; import android.support.v7.widget.RecyclerView;
import android.text.TextUtils; import android.util.SparseIntArray; import android.view.*; import android.widget.*;
import com.jecelyin.android.file_explorer.R; import com.jecelyin.android.file_explorer.io.JecFile;
import com.jecelyin.android.file_explorer.util.*; import com.jecelyin.android.file_explorer.widget.IconImageView;
import com.jecelyin.common.adapter.BindingViewHolder; import com.jecelyin.common.listeners.OnItemClickListener;
import com.jecelyin.common.utils.StringUtils; import java.text.SimpleDateFormat; import java.util.*;

public class FileListItemAdapter extends RecyclerView.Adapter<BindingViewHolder> implements SectionIndexer {
    private JecFile[] data, mOriginalValues; private final String year;
    private final SparseIntArray checkedArray = new SparseIntArray();
    private OnCheckedChangeListener onCheckedChangeListener; private OnItemClickListener onItemClickListener;
    private int itemCount; private ArrayList<Integer> mSectionPositions;
    public FileListItemAdapter() { year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR)); }
    public void setData(JecFile[] d) { data = d; itemCount = d.length; mOriginalValues = d.clone(); notifyDataSetChanged(); }
    public void filter(CharSequence ft) {
        if (mOriginalValues == null) return;
        if (TextUtils.isEmpty(ft)) { data = mOriginalValues; itemCount = mOriginalValues.length; notifyDataSetChanged(); return; }
        data = new JecFile[mOriginalValues.length]; String q = ft.toString().toLowerCase(); int idx = 0;
        for (JecFile p : mOriginalValues) if (p.getName().toLowerCase().contains(q)) data[idx++] = p;
        itemCount = idx; notifyDataSetChanged();
    }
    @Override public int getSectionForPosition(int p) { return 0; }
    @Override public Object[] getSections() {
        if (data == null) return new String[0];
        List<String> s = new ArrayList<>(27); mSectionPositions = new ArrayList<>(27);
        for (int i = 0; i < data.length; i++) {
            JecFile f = getItem(i); if (f == null) continue; char c = f.getName().charAt(0);
            String sec = (f.isDirectory() ? "/" : "") + (Character.isLetterOrDigit(c) ? String.valueOf(c).toUpperCase() : "#");
            if (!s.contains(sec)) { s.add(sec); mSectionPositions.add(i); }
        }
        return s.toArray(new String[0]);
    }
    @Override public int getPositionForSection(int si) { return (mSectionPositions == null || mSectionPositions.size() <= si) ? 0 : mSectionPositions.get(si); }
    public JecFile getItem(int p) { return data[p]; }
    public void setOnCheckedChangeListener(OnCheckedChangeListener l) { onCheckedChangeListener = l; }
    public void setOnItemClickListener(OnItemClickListener l) { onItemClickListener = l; }
    @Override public int getItemCount() { return itemCount; }
    @Override public BindingViewHolder onCreateViewHolder(ViewGroup p, int vt) {
        return new BindingViewHolder<>(LayoutInflater.from(p.getContext()).inflate(R.layout.file_list_item, p, false));
    }
    @Override public void onBindViewHolder(final BindingViewHolder h, final int pos) {
        JecFile path = data[pos]; MimeTypes mt = MimeTypes.getInstance(); Resources res = h.itemView.getResources();
        int color = R.color.type_file, icon = TextUtils.isEmpty(path.getExtension()) ? R.drawable.file_type_file : 0;
        if (path.isDirectory()) { color = R.color.type_folder; icon = R.drawable.file_type_folder; }
        else if (mt.isImageFile(path)) { color = R.color.type_media; icon = R.drawable.file_type_image; }
        else if (mt.isVideoFile(path)) { color = R.color.type_media; icon = R.drawable.file_type_video; }
        else if (mt.isAudioFile(path)) { color = R.color.type_media; icon = R.drawable.file_type_audio; }
        else if (mt.isAPKFile(path)) { color = R.color.type_apk; icon = R.drawable.file_type_apk; }
        else if (mt.isArchive(path)) { color = R.color.type_archive; icon = R.drawable.file_type_archive; }
        else if (mt.isCodeFile(path)) { color = R.color.type_code; icon = R.drawable.file_type_code; }
        else if (mt.isTextFile(path)) { color = R.color.type_text; icon = R.drawable.file_type_text; }
        IconImageView iv = (IconImageView) h.itemView.findViewById(R.id.iconImageView);
        TextView extTv = (TextView) h.itemView.findViewById(R.id.extTextView);
        iv.setDefaultImageResource(icon); iv.setDefaultBackgroundColor(res.getColor(color));
        extTv.setText(icon == 0 && color == R.color.type_file ? path.getExtension() : "");
        ((TextView) h.itemView.findViewById(R.id.nameTextView)).setText(path.getName());
        String d = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(path.lastModified());
        ((TextView) h.itemView.findViewById(R.id.dateTextView)).setText(d.substring(0, 4).equals(year) ? d.substring(5) : d);
        ((TextView) h.itemView.findViewById(R.id.secondLineTextView)).setText(path.isFile() ? StringUtils.formatSize(path.length()) : "");
        iv.setOnClickListener(v -> toggleChecked(pos, h.itemView, iv, extTv));
        h.itemView.setOnLongClickListener(v -> { toggleChecked(pos, h.itemView, iv, extTv); return true; });
        h.itemView.setOnClickListener(v -> { if (checkedArray.size() > 0) toggleChecked(pos, h.itemView, iv, extTv); else if (onItemClickListener != null) onItemClickListener.onItemClick(pos, v); });
        setViewCheckedStatus(isChecked(pos), h.itemView, iv, extTv);
    }
    private void setViewCheckedStatus(boolean c, View root, IconImageView iv, TextView ext) {
        iv.setChecked(c); root.setSelected(c); ext.setVisibility(c ? View.INVISIBLE : View.VISIBLE);
    }
    private void toggleChecked(int pos, View root, IconImageView iv, TextView ext) {
        boolean c = isChecked(pos); if (c) checkedArray.delete(pos); else checkedArray.put(pos, 1);
        setViewCheckedStatus(!c, root, iv, ext);
        if (onCheckedChangeListener != null) { onCheckedChangeListener.onCheckedChanged(getItem(pos), pos, !c); onCheckedChangeListener.onCheckedChanged(checkedArray.size()); }
    }
    public boolean isChecked(int pos) { return checkedArray.get(pos) == 1; }
    public void checkAll(boolean c) {
        if (c) for (int i = 0; i < getItemCount(); i++) checkedArray.put(i, 1); else checkedArray.clear();
        if (onCheckedChangeListener != null) onCheckedChangeListener.onCheckedChanged(checkedArray.size());
        notifyDataSetChanged();
    }
}
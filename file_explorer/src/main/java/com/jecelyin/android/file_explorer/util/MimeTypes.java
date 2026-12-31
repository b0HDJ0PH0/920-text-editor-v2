package com.jecelyin.android.file_explorer.util;

import android.webkit.MimeTypeMap;

import com.jecelyin.android.file_explorer.io.JecFile;

import java.util.HashMap;
import java.util.Map;

public class MimeTypes {

    private Map<String, String> mMimeTypes;
    private Map<String, Integer> mIcons;

    private static MimeTypes instance = null;

    public static MimeTypes getInstance() {
        if(instance == null)
            instance = new MimeTypes();
        return instance;
    }

    public MimeTypes() {
        mMimeTypes = new HashMap<String, String>();
        mIcons = new HashMap<String, Integer>();
    }

    public void put(String type, String extension, int icon) {
        put(type, extension);
        mIcons.put(extension, icon);
    }

    public void put(String type, String extension) {
        
        extension = extension.toLowerCase();

        mMimeTypes.put(type, extension);
    }

    public static String getExtension(String uri) {
        if (uri == null) {
            return null;
        }

        int dot = uri.lastIndexOf(".");
        if (dot >= 0) {
            return uri.substring(dot);
        } else {
            
            return "";
        }
    }

    public String getMimeType(String filename) {

        String extension = getExtension(filename);

        if(extension == null) return null;
        if (extension.length() > 0) {
            String webkitMimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                    extension.substring(1));

            if (webkitMimeType != null) {
                
                return webkitMimeType;
            }
        }

        extension = extension.toLowerCase();

        String mimetype = mMimeTypes.get(extension);

        if (mimetype == null)
            mimetype = "*/*";

        return mimetype;
    }

    public int getIcon(String mimetype) {
        Integer iconResId = mIcons.get(mimetype);
        if (iconResId == null)
            return 0; 
        return iconResId;
    }

    public boolean isTextFile(JecFile file) {
        return !file.isDirectory() && isMimeText(getMimeType(file.getPath()));
    }

    public static boolean isMimeText(String mime)
    {
        return mime.startsWith("text");
    }

    public boolean isImageFile(JecFile file) {
        return !file.isDirectory() && isImageFile(file.getName());
    }

    public static boolean isImageFile(String file) {
        String ext = file.substring(file.lastIndexOf(".") + 1);
        if (MimeTypes.getInstance().getMimeType(file).startsWith("image/"))
            return true;
        return ext.equalsIgnoreCase("png") || ext.equalsIgnoreCase("jpg")
                || ext.equalsIgnoreCase("jpeg") || ext.equalsIgnoreCase("gif")
                || ext.equalsIgnoreCase("tiff") || ext.equalsIgnoreCase("tif");

    }

    public boolean isAPKFile(JecFile file) {
        return !file.isDirectory() && isAPKFile(file.getName());
    }

    public static boolean isAPKFile(String file) {
        file = file.substring(file.lastIndexOf("/") + 1);
        if (file.indexOf(".") > -1)
            file = file.substring(file.lastIndexOf(".") + 1);

        return file.equalsIgnoreCase("apk");

    }

    public boolean isArchive(JecFile file) {
        return file.getExtension().equalsIgnoreCase("zip");
    }

    public boolean isVideoFile(JecFile file) {
        return !file.isDirectory() && isVideoFile(file.getName());
    }

    public static boolean isVideoFile(String path) {
        if (MimeTypes.getInstance().getMimeType(path).startsWith("video/"))
            return true;

        String ext = path.substring(path.lastIndexOf(".") + 1);
        return ext.equalsIgnoreCase("mp4") || ext.equalsIgnoreCase("3gp")
                || ext.equalsIgnoreCase("avi") || ext.equalsIgnoreCase("webm")
                || ext.equalsIgnoreCase("m4v");
    }

    public boolean isAudioFile(JecFile file) {
        return !file.isDirectory() && isAudioFile(file.getName());
    }

    public static boolean isAudioFile(String path) {
        if (MimeTypes.getInstance().getMimeType(path).startsWith("audio/"))
            return true;

        String ext = path.substring(path.lastIndexOf(".") + 1);
        return ext.equalsIgnoreCase("mp3") || ext.equalsIgnoreCase("wma") || ext.equalsIgnoreCase("flac")
                || ext.equalsIgnoreCase("wav") || ext.equalsIgnoreCase("aac")
                || ext.equalsIgnoreCase("ogg") || ext.equalsIgnoreCase("m4a");
    }

    public boolean isCodeFile(JecFile file) {

        return false; 
    }
}

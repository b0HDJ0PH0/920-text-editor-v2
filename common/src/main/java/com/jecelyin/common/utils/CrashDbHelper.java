package com.jecelyin.common.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CrashDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "crash.db";
    private static final int DATABASE_VERSION = 1; 
    private final SQLiteDatabase writeDb;
    private final SQLiteDatabase readDb;
    private final int version;

    public static CrashDbHelper getInstance(Context context) {
        return new CrashDbHelper(context.getApplicationContext());
    }

    public CrashDbHelper(Context context) {
        this(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public CrashDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        this(context, name, factory, version, null);
    }

    public CrashDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version, DatabaseErrorHandler errorHandler) {
        super(context, name, factory, version, errorHandler);
        writeDb = getWritableDatabase();
        readDb = getReadableDatabase();
        this.version = version;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE \"errors\" (\n" +
                " \"id\" INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,\n" +
                " \"committed\" integer NOT NULL DEFAULT 0,\n" +
                " \"sign\" text NOT NULL,\n" +
                " \"trace\" text NOT NULL,\n" +
                "CONSTRAINT \"sign\" UNIQUE (sign) )");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }

    @Override
    public synchronized void close() {
        super.close();
        writeDb.close();
        readDb.close();
    }

    public void insertCrash(String trace) {
        String key = StringUtils.md5(trace + version);

        writeDb.execSQL("replace into errors (committed, sign, trace) values(?, ?, ?)"
                , new Object[]{0, key, trace});
    }

    public void crashToString(StringBuilder sb) {
        Cursor cursor = readDb.query("errors", new String[]{"trace"}, "committed=?", new String[]{"0"}, null, null, null, "30");
        if(cursor == null)
            return;
        while (cursor.moveToNext()) {
            sb.append(cursor.getString(0));
        }
        cursor.close();
    }

    public void updateCrashCommitted() {
        ContentValues cv = new ContentValues();
        cv.put("committed", 1);
        writeDb.update("errors", cv, null, null);
    }
}

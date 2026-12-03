package com.example.agriculture01;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class ChatHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "ChatDB";
    public static final int DB_VERSION = 2;

    public ChatHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS messages(id INTEGER PRIMARY KEY AUTOINCREMENT, message TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS status(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "file TEXT, " +
                "type TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS messages");
        db.execSQL("DROP TABLE IF EXISTS status");
        onCreate(db);
    }

    // Insert message
    public boolean insertMessage(String msg) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("message", msg);

        long result = db.insert("messages", null, values);
        return result != -1;
    }

    // Get all messages
    public Cursor getMessages() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM messages", null);
    }

    // Clear all messages
    public void clearMessages() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("messages", null, null);
    }

    // Delete single message
    public void deleteMessage(String msg) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("messages", "message=?", new String[]{msg});
    }

    public boolean insertStatus(String filePath, String type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("file", filePath);
        values.put("type", type); // "image" or "video"
        long result = db.insert("status", null, values);
        return result != -1;
    }

    public Cursor getStatus() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM status", null);
    }
}

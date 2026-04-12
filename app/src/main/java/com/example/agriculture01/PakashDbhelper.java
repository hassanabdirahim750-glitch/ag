package com.example.agriculture01;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class PakashDbhelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="UserDB.db";
    public static final String TABLE_NAME="users";
    public static final String  COL_ID="id";
    public static final String COL_EMAIL="email";
    public static final String Col_PASSWORD="password";
    public  PakashDbhelper(Context context){
        super(context,DATABASE_NAME,null,1);

}

    public void onCreate(SQLiteDatabase db){
        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "email TEXT UNIQUE, " +
                        "password TEXT)"
        );

    }
    @Override
    public void onUpgrade(SQLiteDatabase db,int oldversion,int newVersion){
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_NAME);
        onCreate(db);
    }
    public boolean registerUser(String email,String password){
        SQLiteDatabase db =this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL,email);
        values.put(Col_PASSWORD,password);

        long result=db.insert(TABLE_NAME,null,values);
        return result !=-1;


    }
    public boolean checkuser(String email, String password){
        SQLiteDatabase db=this.getReadableDatabase();
        Cursor cursor=db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE email=? AND password=?"
                , new String[]{email,password});
        boolean exists=cursor.getCount()>0;
        cursor.close();
        return exists;
    }
    }

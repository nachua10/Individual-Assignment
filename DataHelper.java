package com.example.individualassignment_2024222592;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    //Database Name
    private static final String DATABASE_NAME = "electricitybill.db";
    //Database Version
    private static final int DATABASE_VERSION = 1;

    public DataHelper(Context context){
        super(context, DATABASE_NAME,null,DATABASE_VERSION);
    }

    @Override
    //Create Table
    public void onCreate(SQLiteDatabase db) {

        String sql = "create table billhistory(" +
                "id integer primary key autoincrement, " +
                "month text null, " +
                "usage real, " +
                "totalCharges real, " +
                "rebateAmount real, " +
                "finalCost real);";

        Log.d("Data", "onCreate: " + sql);

        db.execSQL(sql);
    }

    //Create method to upgrade database version if database exists
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS billhistory");
        onCreate(db);
    }
}


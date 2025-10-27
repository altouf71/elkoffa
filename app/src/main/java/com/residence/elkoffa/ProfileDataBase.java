package com.residence.elkoffa;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileDataBase extends SQLiteOpenHelper {

    private static final String TAG = ProfileDataBase.class.getSimpleName();

    private static final String TABLE_PROFILE = "profile";
    private static final String COL_ID = "ID";
    private static final String COL_IDENT = "Ident";
    private static final String COL_PSEUDO = "Pseudo";
    private static final String COL_PHOTO = "Photo";
    private static final String COL_PASSWORD = "Password";
    private static final String COL_TOKEN = "Token";
    private static final String COL_FIRTOKEN = "FirToken";
    private static final String COL_TIME = "Time";
    private static final String COL_DATE = "Date";

    private static final String CREATE_BDD = "CREATE TABLE IF NOT EXISTS " + TABLE_PROFILE + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COL_IDENT + " TEXT NOT NULL,"
            + COL_PSEUDO + " TEXT NOT NULL,"
            + COL_PHOTO + " TEXT NOT NULL,"
            + COL_PASSWORD + " TEXT NOT NULL,"
            + COL_TOKEN + " TEXT NOT NULL,"
            + COL_FIRTOKEN + " TEXT NOT NULL,"
            + COL_TIME + " TEXT NOT NULL,"
            + COL_DATE + " TEXT NOT NULL );";

    private SimpleDateFormat time;
    private SimpleDateFormat day;


    //public void setOnpdateDataBase(OnUpdateDataBase dataBase){
    //    updateDataBase = dataBase;
    //}

    //public void setOnDataBaseNewUpdate(OnDataBaseNewUpdate newUpdate){dataBaseNewUpdate = newUpdate;}


    public ProfileDataBase(@Nullable Context context) {
        super(context, "messages", null, 3);
        time = new SimpleDateFormat("hh:mm:ss", Locale.FRANCE);
        day = new SimpleDateFormat("dd-MM-yyyy",Locale.FRANCE);
    }




    @Override
    public void onCreate(SQLiteDatabase db) {
        //on crée la table à partir de la requête écrite dans la variable CREATE_BDD
        db.execSQL(CREATE_BDD);
    }




    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS profile");
        onCreate(db);
    }




    public boolean insertProfileData (JSONObject jsonProfile) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        String currentTime = time.format(new Date());
        String currentDay = day.format(new Date());

        try {
            contentValues.put(COL_IDENT, jsonProfile.getString("Ident"));
            contentValues.put(COL_PSEUDO, jsonProfile.getString("Pseudo"));
            contentValues.put(COL_PHOTO, jsonProfile.getString("Photo"));
            contentValues.put(COL_PASSWORD, jsonProfile.getString("Password"));
            contentValues.put(COL_TOKEN, jsonProfile.getString("Token"));
            contentValues.put(COL_FIRTOKEN, jsonProfile.getString("FirToken"));
            contentValues.put(COL_TIME, currentTime);
            contentValues.put(COL_DATE, currentDay);

        }catch (JSONException e){
            e.printStackTrace();
        }

        db.insert(TABLE_PROFILE, null, contentValues);
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "message inseted");
        }
        db.close();
        return true;
    }










    public String getIdent() {
        String ident = "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from profile where " + COL_ID + " = 1 ", null );
        res.moveToFirst();

        while(!res.isAfterLast()){
            ident = res.getString(res.getColumnIndexOrThrow(COL_IDENT));
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "message date : " + res.getString(res.getColumnIndexOrThrow(COL_IDENT)));
            }
            res.moveToNext();
        }

        res.close();
        db.close();
        return ident;
    }






    public String getToken() {
        String token = "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from profile where " + COL_ID + " = 1 ", null );
        res.moveToFirst();

        while(!res.isAfterLast()){
            token = res.getString(res.getColumnIndexOrThrow(COL_TOKEN));
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "message date : " + res.getString(res.getColumnIndexOrThrow(COL_TOKEN)));
            }
            res.moveToNext();
        }

        res.close();
        db.close();
        return token;
    }





    public String getFirToken() {
        String token = "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from profile where " + COL_ID + " = 1 ", null );
        res.moveToFirst();

        while(!res.isAfterLast()){
            token = res.getString(res.getColumnIndexOrThrow(COL_FIRTOKEN));
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "message date : " + res.getString(res.getColumnIndexOrThrow(COL_FIRTOKEN)));
            }
            res.moveToNext();
        }

        res.close();
        db.close();
        return token;
    }






    public Cursor getData() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from " + TABLE_PROFILE , null );
        db.close();
        return res;
    }



    public boolean isProfile(){
        SQLiteDatabase db = this.getReadableDatabase();
        int count = (int) DatabaseUtils.queryNumEntries(db, TABLE_PROFILE);
        if (count > 0)
            return true;
        else
            return false;
    }







    public boolean updateToken (String token) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        boolean ismessage = false;

                contentValues.put("Token", token);
                db.update(TABLE_PROFILE, contentValues, COL_ID + " = 1" ,null);
                ismessage = true;

        db.close();
        return ismessage;
    }





    public boolean updateFirToken (String firToken) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        boolean ismessage = false;

            contentValues.put("FirToken", firToken);
            db.update(TABLE_PROFILE, contentValues, COL_ID + " = 1" ,null);
            ismessage = true;

            Log.d(TAG, "firebase token updated : " + firToken);
        db.close();
        return ismessage;
    }






    public JSONObject getProfileData() {
        JSONObject object = new JSONObject();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from profile "  , null);
        res.moveToFirst();

            while (!res.isAfterLast()) {
                try {
                object.put("Id", res.getInt(res.getColumnIndexOrThrow(COL_ID)));
                object.put("Pseudo", res.getString(res.getColumnIndexOrThrow(COL_PSEUDO)));
                object.put("Ident", res.getString(res.getColumnIndexOrThrow(COL_IDENT)));
                object.put("Photo", res.getString(res.getColumnIndexOrThrow(COL_PHOTO)));
                object.put("Password", res.getString(res.getColumnIndexOrThrow(COL_PASSWORD)));
                object.put("Token", res.getString(res.getColumnIndexOrThrow(COL_TOKEN)));
                object.put("FirToken", res.getString(res.getColumnIndexOrThrow(COL_FIRTOKEN)));
                object.put("Time", res.getString(res.getColumnIndexOrThrow(COL_TIME)));
                object.put("Date", res.getString(res.getColumnIndexOrThrow(COL_DATE)));
                }catch (JSONException e){
                    e.getMessage();
                }
                res.moveToNext();
            }

        res.close();
        db.close();
        return object;
    }




    public Integer deleteProfileData (Integer id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("profile",
                "Id = 1 ", null);
    }



    public int numberOfProfils(){
        SQLiteDatabase db = this.getReadableDatabase();
        return (int) DatabaseUtils.queryNumEntries(db, TABLE_PROFILE);
    }


}

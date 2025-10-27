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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProduitsDatabase extends SQLiteOpenHelper {

    private static final String TAG = ProduitsDatabase.class.getSimpleName();


    private static final String TABLE_PRODUITS = "produits";
    private static final String COL_ID = "ID";
    private static final String COL_COMMANDEID = "CommandeId";
    private static final String COL_TOTALE_G = "Totale_g";
    //private static final String COL_MONTANT = "Montant";
    private static final String COL_NOM = "Nom";
    private static final String COL_PRIX = "Prix";
    private static final String COL_QUANTITE = "Quantite";
    private static final String COL_TOTALE = "Totale";
    private static final String COL_COURSE = "Course";

    private static final String COL_TIME = "Time";
    private static final String COL_DATE = "Date";
    private static final String COL_MOIS = "Mois";
    private static final String COL_ANNEE = "Annees";


    private static final String CREATE_BDD = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUITS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COL_COMMANDEID + " TEXT NOT NULL,"
            + COL_TOTALE_G + " TEXT NOT NULL,"
            //+ COL_MONTANT + " TEXT NOT NULL,"
            + COL_COURSE + " TEXT NOT NULL,"
            + COL_NOM + " TEXT NOT NULL,"
            + COL_PRIX + " TEXT NOT NULL,"
            + COL_QUANTITE + " TEXT NOT NULL,"
            + COL_TOTALE + " TEXT NOT NULL,"

            + COL_TIME + " TEXT NOT NULL,"
            + COL_DATE + " TEXT NOT NULL);";
    //+ COL_MOIS + " TEXT NOT NULL,"
    //+ COL_ANNEE + " TEXT NOT NULL);";

    private SimpleDateFormat time;
    private SimpleDateFormat day;
    private SimpleDateFormat mois;
    private SimpleDateFormat annee;

/*
    public void setOnpdateDataBase(OnUpdateDataBase dataBase){
        updateDataBase = dataBase;
    }

    public void setOnDataBaseNewUpdate(OnDataBaseNewUpdate newUpdate){dataBaseNewUpdate = newUpdate;}
*/


    public ProduitsDatabase(@Nullable Context context) {
        super(context, TABLE_PRODUITS, null, 1);
        time = new SimpleDateFormat("hh:mm:ss", Locale.FRANCE);
        day = new SimpleDateFormat("dd-MM-yyyy",Locale.FRANCE);
        mois = new SimpleDateFormat("MMMM",Locale.FRANCE);
        annee = new SimpleDateFormat("yyyy",Locale.FRANCE);
    }




    @Override
    public void onCreate(SQLiteDatabase db) {
        //on crée la table à partir de la requête écrite dans la variable CREATE_BDD
        db.execSQL(CREATE_BDD);
    }




    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS produits");
        onCreate(db);
    }




    public boolean insertProduit (JSONObject message) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        String currentTime = time.format(new Date());
        String currentDay = day.format(new Date());

        try {
            //JSONObject clientObject = message.getJSONObject("Client");
            JSONObject courseObject = message.getJSONObject("Course");

            JSONArray produits = message.getJSONArray("Produits");
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "longeur des produits : " + produits.length());
            }

            for(int i = 0 ; i < produits.length() ; i++) {

                JSONObject produit = produits.getJSONObject(i);

                contentValues.put(COL_COMMANDEID, message.getString("CommandeId"));
                contentValues.put(COL_TOTALE_G, message.getString("Totale"));
                //contentValues.put(COL_MONTANT, message.getString("Montant"));
                contentValues.put(COL_COURSE, courseObject.getString("Course"));

                contentValues.put(COL_NOM, produit.getString("Nom"));
                contentValues.put(COL_PRIX, produit.getString("Prix"));
                contentValues.put(COL_QUANTITE, produit.getString("Qtt"));
                contentValues.put(COL_TOTALE, produit.getString("Totale"));

                contentValues.put(COL_TIME, currentTime);
                contentValues.put(COL_DATE, currentDay);

                db.insert(TABLE_PRODUITS, null, contentValues);
            }
        }catch (JSONException e){
            e.printStackTrace();
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "message inseted");
        }
        db.close();

        return true;
    }







    public boolean insertProduit (JSONArray produits, String commandeId) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        String currentTime = time.format(new Date());
        String currentDay = day.format(new Date());

        try {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "longeur des produits : " + produits.length());
            }

            for(int i = 0 ; i < produits.length() ; i++) {

                JSONObject produit = produits.getJSONObject(i);

                contentValues.put(COL_COMMANDEID, commandeId);
                contentValues.put(COL_TOTALE_G, produit.getInt("Totale_g"));
                //contentValues.put(COL_MONTANT, produit.getString("Montant"));
                contentValues.put(COL_COURSE, produit.getString("Course"));

                contentValues.put(COL_NOM, produit.getString("Nom"));
                contentValues.put(COL_PRIX, produit.getString("Prix"));
                contentValues.put(COL_QUANTITE, produit.getString("Quantite"));
                contentValues.put(COL_TOTALE, produit.getString("Totale"));

                contentValues.put(COL_TIME, produit.getString("Time"));
                contentValues.put(COL_DATE, produit.getString("Date"));

                db.insert(TABLE_PRODUITS, null, contentValues);
            }
        }catch (JSONException e){
            e.printStackTrace();
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "message inseted");
        }
        db.close();

        return true;
    }







    public JSONArray getJsonProduits(String commandeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        JSONArray jsonCommande = new JSONArray();
        Cursor res =  db.rawQuery( "select * from produits where CommandeId= ?" ,  new String[]{commandeId} );
        try {
            int i = 0;
            res.moveToFirst();
            while(!res.isAfterLast()) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "le nombres de row : " + res.getCount());
                    Log.d(TAG, "la position de i : " + i);
                }
                //i++;
                JSONObject object = new JSONObject();
                object.put("CommandeId", res.getString(res.getColumnIndexOrThrow(COL_COMMANDEID)));
                object.put("Totale_g", res.getString(res.getColumnIndexOrThrow(COL_TOTALE_G)));
                //object.put("Montant", res.getString(res.getColumnIndexOrThrow(COL_MONTANT)));
                object.put("Course", res.getString(res.getColumnIndexOrThrow(COL_COURSE)));

                object.put("Nom", res.getString(res.getColumnIndexOrThrow(COL_NOM)));
                object.put("Prix", res.getString(res.getColumnIndexOrThrow(COL_PRIX)));
                object.put("Quantite", res.getString(res.getColumnIndexOrThrow(COL_QUANTITE)));
                object.put("Totale", res.getString(res.getColumnIndexOrThrow(COL_TOTALE)));
                object.put("Time", res.getString(res.getColumnIndexOrThrow(COL_TIME)));
                object.put("Date", res.getString(res.getColumnIndexOrThrow(COL_DATE)));
                jsonCommande.put(i,object);
                i++;
                res.moveToNext();
            }
        }catch (JSONException e){
            e.printStackTrace();
        }
        res.close();
        db.close();
        return jsonCommande;
    }




    public int numberOfProduits(){
        SQLiteDatabase db = this.getReadableDatabase();
        int resultat = (int) DatabaseUtils.queryNumEntries(db, TABLE_PRODUITS);
        db.close();
        return resultat;
    }




    public Integer deleteCommande (String commandeid) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUITS,
                "CommandeId = ? ",
                new String[] { commandeid });
    }



    public Integer deleteAllData(){
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUITS, "1", null);
    }

}

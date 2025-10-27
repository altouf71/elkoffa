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
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class CourseDatabase extends SQLiteOpenHelper {

    private static final String TAG = CourseDatabase.class.getSimpleName();

    /*
        private OnUpdateDataBase updateDataBase;
        private OnDataBaseNewUpdate dataBaseNewUpdate;
    */
    private ArrayList<Integer> array_id = new ArrayList<Integer>();
    private ArrayList<String> array_commandeId = new ArrayList<String>();
    private ArrayList<String> array_status = new ArrayList<String>();
    private ArrayList<String> array_client = new ArrayList<String>();
    private ArrayList<String> array_client_id = new ArrayList<String>();
    private ArrayList<String> array_profilesStars = new ArrayList<String>();
    private ArrayList<String> array_telephone = new ArrayList<String>();
    private ArrayList<String> array_photo = new ArrayList<String>();
    private ArrayList<String> array_latitude = new ArrayList<String>();
    private ArrayList<String> array_longitude = new ArrayList<String>();
    private ArrayList<String> array_end = new ArrayList<String>();
    private ArrayList<String> array_start = new ArrayList<String>();
    private ArrayList<String> array_duree = new ArrayList<String>();
    private ArrayList<String> array_distance = new ArrayList<String>();
    private ArrayList<String> array_course = new ArrayList<String>();
    private ArrayList<String> array_totale_g = new ArrayList<String>();
    private ArrayList<String> array_montant = new ArrayList<String>();

    private ArrayList<String> array_time = new ArrayList<String>();
    private ArrayList<String> array_date = new ArrayList<String>();
    private ArrayList<String> array_mois = new ArrayList<String>();
    private ArrayList<String> array_annee = new ArrayList<String>();



    private static final String TABLE_COMMANDES = "commandes";

    private static final String COL_ID = "ID";
    private static final String COL_COMMANDEID = "CommandeId";
    private static final String COL_STATUS = "Status";

    private static final String COL_CLIENT = "Client";
    private static final String COL_CLIENT_ID = "Client_Id";
    private static final String COL_PROFILESTARS = "ProfilesStars";
    private static final String COL_VOTES = "Votes";
    private static final String COL_TELEPHONE = "Telephone";
    private static final String COL_PHOTOPROFILE = "PhotoProfile";

    private static final String COL_LIVREUR = "Livreur";
    private static final String COL_LIVREUR_ID = "Livreur_Id";
    private static final String COL_LIVREUR_PROFILESTARS = "Livreur_ProfilesStars";
    private static final String COL_LIVREUR_VOTES = "Livreur_Votes";
    private static final String COL_LIVREUR_TELEPHONE = "Livreur_Telephone";
    private static final String COL_LIVREUR_PHOTOPROFILE = "Livreur_PhotoProfile";

    private static final String COL_ETABLISSEMENT = "Etablissement";
    private static final String COL_ETABLISSEMENT_ID = "Etablissement_Id";
    private static final String COL_ETABLISSEMENT_PROFILESTARS = "Etablissement_ProfilesStars";
    private static final String COL_ETABLISSEMENT_VOTES = "Etablissement_Votes";
    private static final String COL_ETABLISSEMENT_TELEPHONE = "Etablissement_Telephone";
    private static final String COL_ETABLISSEMENT_LOGO = "Etablissement_Logo";

    private static final String COL_LATITUDE = "Latitude";
    private static final String COL_LONGITUDE = "Longitude";
    private static final String COL_END = "End_Destination";
    private static final String COL_START = "Star_Destination";
    private static final String COL_DUREE = "Duree";
    private static final String COL_DISTANCE = "Distance";
    private static final String COL_COURSE = "Course";
    private static final String COL_TOTALEG = "Totale_g";
    private static final String COL_MONTANT = "Montant";

    private static final String COL_TIME = "Time";
    private static final String COL_DATE = "Date";
    private static final String COL_MOIS = "Mois";
    private static final String COL_ANNEE = "Annee";


    private static final String CREATE_BDD = "CREATE TABLE IF NOT EXISTS " + TABLE_COMMANDES + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COL_COMMANDEID + " TEXT NOT NULL,"
            + COL_STATUS + " TEXT NOT NULL,"

            + COL_CLIENT + " TEXT NOT NULL,"
            + COL_CLIENT_ID + " TEXT NOT NULL,"
            + COL_PROFILESTARS + " INTEGER NOT NULL,"
            + COL_VOTES + " INTEGER NOT NULL,"
            + COL_TELEPHONE + " TEXT NOT NULL,"
            + COL_PHOTOPROFILE + " TEXT NOT NULL,"
/*
            + COL_LIVREUR + " TEXT NOT NULL,"
            + COL_LIVREUR_ID + " TEXT NOT NULL,"
            + COL_LIVREUR_PROFILESTARS + " INTEGER NOT NULL,"
            + COL_LIVREUR_VOTES + " INTEGER NOT NULL,"
            + COL_LIVREUR_TELEPHONE + " TEXT NOT NULL,"
            + COL_LIVREUR_PHOTOPROFILE + " TEXT NOT NULL,"
*/
            + COL_ETABLISSEMENT + " TEXT NOT NULL,"
            + COL_ETABLISSEMENT_ID + " TEXT NOT NULL,"
            + COL_ETABLISSEMENT_PROFILESTARS + " INTEGER NOT NULL,"
            + COL_ETABLISSEMENT_VOTES + " INTEGER NOT NULL,"
            + COL_ETABLISSEMENT_TELEPHONE + " TEXT NOT NULL,"
            + COL_ETABLISSEMENT_LOGO + " TEXT NOT NULL,"

            + COL_LATITUDE + " TEXT NOT NULL,"
            + COL_LONGITUDE + " TEXT NOT NULL,"
            + COL_END + " TEXT NOT NULL,"
            + COL_START + " TEXT NOT NULL,"
            + COL_DUREE + " TEXT NOT NULL,"
            + COL_DISTANCE + " TEXT NOT NULL,"
            + COL_COURSE + " TEXT NOT NULL,"
            + COL_TOTALEG + " TEXT NOT NULL,"
            //+ COL_MONTANT + " TEXT NOT NULL,"
            + COL_TIME + " TEXT NOT NULL,"
            + COL_DATE + " TEXT NOT NULL,"
            + COL_MOIS + " TEXT NOT NULL,"
            + COL_ANNEE + " TEXT NOT NULL);";

    private SimpleDateFormat time;
    private SimpleDateFormat day;
    private SimpleDateFormat mois;
    private SimpleDateFormat annee;

    private static String[] moisAnnee = {"Janvier", "Fevrier", "Mars", "Avril", "Mai", "Juin", "Juillet", "Aout", "Septembre", "Octobre", "Novembre", "Decembre"};
    private static String[] joursSemaine = {"Samedi", "Dimanche", "Lundi", "Madi", "Mercredi", "Jeudi", "Vendredi"};

    private boolean multipleMois;
    private boolean multipleAnnee;
    private String ce_mois;
    private String firstMois ;
    private String firstAnnee ;

    private int totale;
    private String lemois = "";
    private String precedantmois = "";


/*
    public void setOnpdateDataBase(OnUpdateDataBase dataBase){
        updateDataBase = dataBase;
    }

    public void setOnDataBaseNewUpdate(OnDataBaseNewUpdate newUpdate){dataBaseNewUpdate = newUpdate;}
*/


    public CourseDatabase(@Nullable Context context) {
        super(context, "commandes", null, 1);
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "getting data base course......");
        }

        time = new SimpleDateFormat("hh:mm:ss", Locale.FRANCE);
        day = new SimpleDateFormat("dd-MM-yyyy",Locale.FRANCE);
        mois = new SimpleDateFormat("MMMM", Locale.FRANCE);
        annee = new SimpleDateFormat("yyyy",Locale.FRANCE);
        multipleAnnee = false;
        multipleMois = false;
    }




    @Override
    public void onCreate(SQLiteDatabase db) {
        //on crée la table à partir de la requête écrite dans la variable CREATE_BDD
        db.execSQL(CREATE_BDD);
    }




    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "updating data base....");
        }
        db.execSQL("DROP TABLE IF EXISTS commandes");
        onCreate(db);
    }




    public boolean insertCommande (JSONObject message) {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "insert Commande data base ......");
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        String currentTime = time.format(new Date());
        String currentDay = day.format(new Date());
        String currentMois = mois.format(new Date());
        String currentAnnee = annee.format(new Date());
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "insert Commande data base ......");
        }

        try {

            JSONObject clientObject = message.getJSONObject("Client");
            JSONObject courseObject = message.getJSONObject("Course");
            JSONObject livreurObject = message.getJSONObject("Livreur");

            if (BuildConfig.DEBUG) {
            Log.d(TAG,"CommandeId : " + message.getString("CommandeId"));
            /*
            //Log.d(TAG,"Client : " + clientObject.getString("Pseudo"));
            Log.d(TAG,"Client : " + clientObject.getString("Pseudo"));
            //Log.d(TAG,"Identifiant : " + clientObject.getString("Identifiant"));
            Log.d(TAG,"Identifiant : " + clientObject.getString("Identifiant"));
            //Log.d(TAG,"ProfilesStars : " + clientObject.getInt("ProfileStars"));
            Log.d(TAG,"ProfilesStars : " + clientObject.getInt("ProfileStars"));
            Log.d(TAG,"Votes : " + clientObject.getInt("Votes"));
            //Log.d(TAG,"Votes : " + clientObject.getInt("Votes"));
            Log.d(TAG,"Telephone : " + message.getString("Contact"));
            //Log.d(TAG,"Telephone : " + clientObject.getString("Telephone"));
            Log.d(TAG,"PhotoProfile : " + clientObject.getString("PhotoProfile"));
            //Log.d(TAG,"Photo : " + clientObject.getString("Photo"));
            //Log.d(TAG,"Latitude : " + courseObject.getString("Latitude"));
            */

                Log.d(TAG, "Latitude : " + courseObject.getString("Latitude"));
                Log.d(TAG, "Longitude : " + courseObject.getString("Longitude"));
                //Log.d(TAG,"Longitude : " + courseObject.getString("Longitude"));
                Log.d(TAG, "End : " + courseObject.getString("End"));
                //Log.d(TAG,"End : " + courseObject.getString("End"));
                Log.d(TAG, "Start : " + courseObject.getString("Start"));
                //Log.d(TAG,"Start : " + courseObject.getString("Start"));
                Log.d(TAG, "Duree : " + courseObject.getString("Duree"));
                //Log.d(TAG,"Duree : " + courseObject.getString("Duree"));
                Log.d(TAG, "Distance : " + courseObject.getString("Distance"));
                //Log.d(TAG,"Distance : " + courseObject.getString("Distance"));
                Log.d(TAG, "Course : " + courseObject.getString("Course"));
                //Log.d(TAG,"Course : " + courseObject.getString("Course"));
                Log.d(TAG, "Totale : " + message.getString("Totale"));

                //Log.d(TAG,"Montant : " + message.getString("Montant"));

                Log.d(TAG, "insert Commande data base ......");
            }
            contentValues.put(COL_COMMANDEID, message.getString("CommandeId"));
            contentValues.put(COL_STATUS, "Archiver");
            /*
            contentValues.put(COL_CLIENT, clientObject.getString("Pseudo"));
            //contentValues.put(COL_CLIENT_ID, clientObject.getString("Identifiant"));
            contentValues.put(COL_CLIENT_ID, clientObject.getString("Identifiant"));
            //contentValues.put(COL_PROFILESTARS, clientObject.getInt("ProfileStars"));
            contentValues.put(COL_PROFILESTARS, clientObject.getInt("ProfileStars"));
            //contentValues.put(COL_VOTES, clientObject.getInt("Votes"));
            contentValues.put(COL_VOTES, clientObject.getInt("Votes"));
            //contentValues.put(COL_TELEPHONE, clientObject.getString("Telephone"));
            contentValues.put(COL_TELEPHONE, message.getString("Contact"));
            //contentValues.put(COL_PHOTO, clientObject.getString("Photo"));
            contentValues.put(COL_PHOTOPROFILE, clientObject.getString("PhotoProfile"));
*/
            contentValues.put(COL_LIVREUR, livreurObject.getString("Nom") + " " + livreurObject.getString("Prenom"));
            contentValues.put(COL_LIVREUR_ID, livreurObject.getString("Identifiant"));
            contentValues.put(COL_LIVREUR_PROFILESTARS, livreurObject.getInt("ProfileStars"));
            contentValues.put(COL_LIVREUR_VOTES, livreurObject.getInt("Votes"));
            contentValues.put(COL_LIVREUR_TELEPHONE, livreurObject.getString("Telephone"));
            contentValues.put(COL_LIVREUR_PHOTOPROFILE, livreurObject.getString("PhotoProfile"));

            contentValues.put(COL_ETABLISSEMENT, livreurObject.getString("Etablissement"));
            contentValues.put(COL_ETABLISSEMENT_ID, livreurObject.getString("Identifiant"));
            contentValues.put(COL_ETABLISSEMENT_PROFILESTARS, livreurObject.getInt("ProfileStars"));
            contentValues.put(COL_ETABLISSEMENT_VOTES, livreurObject.getInt("Votes"));
            contentValues.put(COL_ETABLISSEMENT_TELEPHONE, livreurObject.getString("Telephone"));
            contentValues.put(COL_ETABLISSEMENT_LOGO, livreurObject.getString("Logo"));

            contentValues.put(COL_LATITUDE, courseObject.getString("Latitude"));
            contentValues.put(COL_LONGITUDE, courseObject.getString("Longitude"));
            contentValues.put(COL_END, courseObject.getString("End"));
            contentValues.put(COL_START, courseObject.getString("Start"));
            contentValues.put(COL_DUREE, courseObject.getString("Duree"));
            contentValues.put(COL_DISTANCE, courseObject.getString("Distance"));
            contentValues.put(COL_COURSE, courseObject.getString("Course"));

            contentValues.put(COL_TOTALEG, message.getString("Totale"));

            //contentValues.put(COL_MONTANT, message.getString("Montant"));

            contentValues.put(COL_TIME, currentTime);
            contentValues.put(COL_DATE, currentDay);
            contentValues.put(COL_MOIS, currentMois);
            contentValues.put(COL_ANNEE, currentAnnee);

            if (BuildConfig.DEBUG) {
                Log.d(TAG, "insert Commande data base ......");
            }

        }catch (JSONException e){
            e.printStackTrace();
        }

        db.insert(TABLE_COMMANDES, null, contentValues);
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "message inseted");
        }
        db.close();
        return true;
    }








    public JSONObject getJsonCommande(String commandeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        JSONObject jsonCommande = new JSONObject();
        Cursor res =  db.rawQuery( "select * from commandes where CommandeId= ?" ,  new String[]{commandeId} );
        res.moveToFirst();

        try {
            while(!res.isAfterLast()) {

                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "Commande database : " + res.getString(res.getColumnIndexOrThrow(COL_COMMANDEID)));
                }
                jsonCommande.put("CommandeId", res.getString(res.getColumnIndexOrThrow(COL_COMMANDEID)));

                //jsonCommande.put("Client", res.getString(res.getColumnIndexOrThrow(COL_CLIENT)));
                //jsonCommande.put("ClientId", res.getString(res.getColumnIndexOrThrow(COL_CLIENT_ID)));
                //jsonCommande.put("ProfileStars", res.getInt(res.getColumnIndexOrThrow(COL_PROFILESTARS)));
                //jsonCommande.put("Votes", res.getInt(res.getColumnIndexOrThrow(COL_VOTES)));
                //jsonCommande.put("Telephone", res.getString(res.getColumnIndexOrThrow(COL_TELEPHONE)));
                //jsonCommande.put("Photo", res.getString(res.getColumnIndexOrThrow(COL_PHOTOPROFILE)));

                jsonCommande.put("Etablissement", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT)));
                jsonCommande.put("EtablissementId", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_ID)));
                jsonCommande.put("EtablissementLogo", res.getInt(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_LOGO)));
                jsonCommande.put("EtablissementVotes", res.getInt(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_VOTES)));
                jsonCommande.put("EtablissementTelephone", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_TELEPHONE)));
                jsonCommande.put("EtablissementProfilstars", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_PROFILESTARS)));

                jsonCommande.put("Livreur", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR)));
                jsonCommande.put("LivreurId", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR_ID)));
                jsonCommande.put("LivreurProfileStars", res.getInt(res.getColumnIndexOrThrow(COL_LIVREUR_PROFILESTARS)));
                jsonCommande.put("LivreurVotes", res.getInt(res.getColumnIndexOrThrow(COL_LIVREUR_VOTES)));
                jsonCommande.put("LivreurTelephone", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR_TELEPHONE)));
                jsonCommande.put("LivreurPhotoProfile", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR_PHOTOPROFILE)));

                jsonCommande.put("Latitude", res.getString(res.getColumnIndexOrThrow(COL_LATITUDE)));
                jsonCommande.put("Longitude", res.getString(res.getColumnIndexOrThrow(COL_LONGITUDE)));
                jsonCommande.put("End", res.getString(res.getColumnIndexOrThrow(COL_END)));
                jsonCommande.put("Start", res.getString(res.getColumnIndexOrThrow(COL_START)));
                jsonCommande.put("Duree", res.getString(res.getColumnIndexOrThrow(COL_DUREE)));
                jsonCommande.put("Distance", res.getString(res.getColumnIndexOrThrow(COL_DISTANCE)));
                jsonCommande.put("Course", res.getString(res.getColumnIndexOrThrow(COL_COURSE)));
                jsonCommande.put("Totale", res.getString(res.getColumnIndexOrThrow(COL_TOTALEG)));
                //jsonCommande.put("Montant", res.getString(res.getColumnIndexOrThrow(COL_MONTANT)));

                jsonCommande.put("Date", res.getString(res.getColumnIndexOrThrow(COL_DATE)));
                jsonCommande.put("Time", res.getString(res.getColumnIndexOrThrow(COL_TIME)));
                jsonCommande.put("Mois", res.getString(res.getColumnIndexOrThrow(COL_MOIS)));
                jsonCommande.put("Annee", res.getString(res.getColumnIndexOrThrow(COL_ANNEE)));

                res.moveToNext();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        res.close();
        db.close();
        return jsonCommande;
    }










    public void getMoisCount() {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "dans la fonction getJsonDates : ");
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from commandes " ,  new String[]{} );

        int i = 0;
        boolean mois = false;
        boolean annee = false;
        res.moveToFirst();

        while(!res.isAfterLast()) {

            if (BuildConfig.DEBUG) {
                Log.d(TAG, "dans la fonction getJsonDates in the while loop :");
            }

            if (i == 0) {
                firstMois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));
                firstAnnee = res.getString(res.getColumnIndexOrThrow(COL_ANNEE));
            }

            if (i > 0) {
                if (!firstMois.equals(res.getString(res.getColumnIndexOrThrow(COL_MOIS))) && !mois) {
                    multipleMois = true;
                    mois = true;
                }

                if (!firstAnnee.equals(res.getString(res.getColumnIndexOrThrow(COL_ANNEE))) && !annee) {
                    multipleAnnee = true;
                    annee = true;
                }
            }

            i++;
            res.moveToNext();
        }

        db.close();
        res.close();
    }







    public Integer getNumberMoisCount() {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "dans la fonction getJsonDates : ");
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from commandes " ,  new String[]{} );

        int i = 0;
        int n = 0;

        res.moveToFirst();

        while(!res.isAfterLast()) {

            if (BuildConfig.DEBUG) {
                Log.d(TAG, "dans la fonction getJsonDates in the while loop :");
            }

            if (i == 0) {
                firstMois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));
                n++;
            }

            if (i > 0) {
                if (!firstMois.equals(res.getString(res.getColumnIndexOrThrow(COL_MOIS)))) {
                    firstMois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));
                    n++;
                }

            }

            i++;
            res.moveToNext();
        }

        db.close();
        res.close();

        return n;
    }







    public ArrayList<String> getListMois() {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "dans la fonction getJsonDates : ");
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from commandes " ,  new String[]{} );
        ArrayList<String> mois = new ArrayList<String>();
        int i = 0;
        res.moveToFirst();

        while(!res.isAfterLast()) {

            if (BuildConfig.DEBUG) {
                Log.d(TAG, "dans la fonction getJsonDates in the while loop :");
            }

            if (i == 0) {
                firstMois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));
                mois.add(res.getString(res.getColumnIndexOrThrow(COL_MOIS)));
            }

            if (i > 0) {
                if (!firstMois.equals(res.getString(res.getColumnIndexOrThrow(COL_MOIS)))) {
                    firstMois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));
                    mois.add(res.getString(res.getColumnIndexOrThrow(COL_MOIS)));
                }

            }

            i++;
            res.moveToNext();
        }

        db.close();
        res.close();

        return mois;
    }












    public JSONArray getAllJsonMois(){

        SQLiteDatabase db = this.getReadableDatabase();
        JSONArray jsonCommande = new JSONArray();
        Cursor res =  db.rawQuery( "select * from commandes " ,  new String[]{} );

        try {

            int i = 0;
            int montant = 0;
            lemois = "";
            JSONObject object = null;

            res.moveToFirst();

            while(!res.isAfterLast()) {

                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "le nombres de row : " + res.getCount());
                    Log.d(TAG, "la position de i : " + i);
                }

                if(!lemois.isEmpty() && !lemois.equalsIgnoreCase(res.getString(res.getColumnIndexOrThrow(COL_MOIS)))){

                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "la je suis dans le compartiment precedant : ");
                        Log.d(TAG, "lemois precedant : " + lemois);
                        //Log.d(TAG, "precedant mois : " + precedantmois);
                        Log.d(TAG, "ce mois precedant : " + res.getString(res.getColumnIndexOrThrow(COL_MOIS)));
                        Log.d(TAG, "Totale precedant : " + totale);
                    }
                    totale = 0;
                }


                lemois = res.getString(res.getColumnIndexOrThrow(COL_MOIS));

                if(lemois.equalsIgnoreCase(res.getString(res.getColumnIndexOrThrow(COL_MOIS)))){

                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "le mois actuellement en histoire vrais : ");
                    }

                    montant = Integer.parseInt(res.getString(res.getColumnIndexOrThrow(COL_MONTANT)));
                    totale = totale + montant ;

                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "montant mois : " + totale);
                        Log.d(TAG, "ce mois : " + lemois);
                    }

                    object = new JSONObject();
                    object.put("Totale", totale);
                    object.put("Mois", lemois);
                    //precedantmois = res.getString(res.getColumnIndex(COL_MOIS));
                    //Log.d(TAG,"precedant mois : " + precedantmois);
                }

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








    public JSONArray getJsonMois(){
        JSONArray jsonArray = new JSONArray();
        JSONObject jsonResult ;
        JSONObject object ;
        String mois = "";
        int y = 0;

        JSONArray jsonArrayMois = null;
        jsonArrayMois = getAllJsonMois();
        int allmois = jsonArrayMois.length();

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "allmois length :: " + allmois);
        }

        try {

            mois = jsonArrayMois.getJSONObject(0).getString("Mois");

            for(int i = 0 ; i < allmois ; i++){

                object = jsonArrayMois.getJSONObject(i);

                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "mois de get mois : " + mois);
                    Log.d(TAG, "Mois : " + object.getString("Mois"));
                    Log.d(TAG, "Totale : " + object.getString("Totale"));
                }

                if(!mois.equalsIgnoreCase(object.getString("Mois"))){
                    mois = object.getString("Mois");
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "valeur de i : " + i);
                    }
                    jsonResult = new JSONObject();
                    jsonResult.put("Mois", jsonArrayMois.getJSONObject(i-1).getString("Mois"));
                    jsonResult.put("Totale", jsonArrayMois.getJSONObject(i-1).getString("Totale"));
                    jsonArray.put(y, jsonResult);
                    y++;
                }


                if(i == allmois-1){
                    jsonResult = new JSONObject();
                    jsonResult.put("Mois", jsonArrayMois.getJSONObject(i).getString("Mois"));
                    jsonResult.put("Totale", jsonArrayMois.getJSONObject(i).getString("Totale"));
                    jsonArray.put(y, jsonResult);
                }

            }

        }catch (JSONException e){
            e.printStackTrace();
        }

        return jsonArray;
    }







    public JSONArray getCommandeMois(String mois) {
        int id = 0;
        JSONArray jsonCommande = new JSONArray();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "select * from commandes where " + COL_MOIS + " = ? ", new String[]{mois} );
        res.moveToFirst();
        int i = 0 ;
        while(!res.isAfterLast()) {
            JSONObject object = new JSONObject();
            try {
                object.put("Client", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT)));
                object.put("EtablissementId", res.getString(res.getColumnIndexOrThrow(COL_ETABLISSEMENT_ID)));

                object.put("Livreur", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR)));
                object.put("LivreurId", res.getString(res.getColumnIndexOrThrow(COL_LIVREUR_ID)));

                object.put("Date", res.getString(res.getColumnIndexOrThrow(COL_DATE)));

                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "time : " + res.getString(res.getColumnIndexOrThrow(COL_TIME)));
                    Log.d(TAG, "day : " + res.getString(res.getColumnIndexOrThrow(COL_DATE)));
                    Log.d(TAG, "mois : " + res.getString(res.getColumnIndexOrThrow(COL_MOIS)));
                    Log.d(TAG, "annee : " + res.getString(res.getColumnIndexOrThrow(COL_ANNEE)));
                }

                object.put("Totale", res.getString(res.getColumnIndexOrThrow(COL_TOTALEG)));
                object.put("CommandeId", res.getString(res.getColumnIndexOrThrow(COL_COMMANDEID)));
                object.put("Mois", res.getString(res.getColumnIndexOrThrow(COL_MOIS)));

                jsonCommande.put(i, object);
                i++;
            }catch (JSONException e){
                e.printStackTrace();
            }
            res.moveToNext();
        }

        res.close();
        db.close();

        return jsonCommande;
    }





    public int numberOfCommandes(){
        SQLiteDatabase db = this.getReadableDatabase();
        return (int) DatabaseUtils.queryNumEntries(db, TABLE_COMMANDES);
    }






    public Integer deleteCommande (String commandeid) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_COMMANDES,
                COL_COMMANDEID + " = ? ",
                new String[] { commandeid });
    }




    public Integer deleteAllData(){
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_COMMANDES, "1", null);
    }





    public ArrayList<Integer> getArray_id(){
        return array_id;
    }

    public ArrayList<String> getArray_commadesId(){
        return array_commandeId;
    }

    public ArrayList<String> getArray_status(){
        return array_status;
    }

    public ArrayList<String> getArray_client(){
        return array_client;
    }

    public ArrayList<String> getArray_client_id(){
        return array_client_id;
    }

    public ArrayList<String> getArray_profilesStars(){
        return array_profilesStars;
    }

    public ArrayList<String> getArray_telephone(){
        return array_telephone;
    }

    public ArrayList<String> getArray_photo(){
        return array_photo;
    }

    public ArrayList<String> getArray_latitude(){
        return array_latitude;
    }

    public ArrayList<String> getArray_longitude(){
        return array_longitude;
    }

    public ArrayList<String> getArray_end(){
        return array_end;
    }

    public ArrayList<String> getArray_start(){
        return array_start;
    }

    public ArrayList<String> getArray_duree(){
        return array_duree;
    }

    public ArrayList<String> getArray_distance(){
        return array_distance;
    }

    public ArrayList<String> getArray_course(){
        return array_course;
    }

    public ArrayList<String> getArray_totale_g(){
        return array_totale_g;
    }

    public ArrayList<String> getArray_montant(){
        return array_montant;
    }

    public ArrayList<String> getArray_time(){
        return array_time;
    }

    public ArrayList<String> getArray_date(){
        return array_date;
    }

    public ArrayList<String> getArray_mois(){
        return array_mois;
    }
    public ArrayList<String> getArray_annee(){
        return array_annee;
    }

    public boolean getMultipleMois(){
        return multipleMois;
    }

    public boolean getMultipleAnnee(){
        return multipleAnnee;
    }

    public String getFirstMois(){
        return firstMois;
    }

    public String getFirstAnnee(){
        return firstAnnee;
    }

}

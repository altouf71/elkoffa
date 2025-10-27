package com.residence.elkoffa;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Historique_Achats_Init_Activity extends AppCompatActivity {

    private static final String TAG = Historique_Achats_Init_Activity.class.getSimpleName();

    private FrameLayout progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.historique_achats_init_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("ACHATS");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }

        progressBar = (FrameLayout) findViewById(R.id.initProgressBar);

        progressBar.setVisibility(View.VISIBLE);

        initAchats();

    }



    private void initAchats(){

        String ident = "";
        String pseudo = "";
        String token = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            pseudo = profileDataBase.getProfileData().getString("Pseudo");
            token = profileDataBase.getProfileData().getString("Token");
        }catch (JSONException e){
            e.printStackTrace();
        }

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token" , token)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_historique_achats")
                .post(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if(BuildConfig.DEBUG) {
                    Log.d("BELKACEM", "connexion failed to succeed");
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            new AlertDialog.Builder(Historique_Achats_Init_Activity.this)
                                    .setTitle("Login")
                                    .setMessage("Une erreure de connexion")
                                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            //Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                            //startActivity(reloging);
                                            finish();
                                        }
                                    }).create().show();
                        }
                    });

                }
            }


            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    String resultHistorique = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            if(BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "succeed");
                                Log.d(TAG, "response : " + resultHistorique);
                            }

                            try {
                                JSONObject jsonOb = new JSONObject(resultHistorique);
                                if (jsonOb.has("success")) {
                                    if(jsonOb.getBoolean("success")) {

                                        //JSONArray resultat = jsonOb.getJSONArray("result");

                                        if(jsonOb.getInt("mois") < 2){
                                            Intent historyUnMois = new Intent(getApplicationContext(), HistoriqueAchatsMoisActivity.class);
                                            historyUnMois.putExtra("achats", jsonOb.toString());
                                            startActivity(historyUnMois);
                                            finish();
                                        }else{
                                            Intent historyMultiMois = new Intent(getApplicationContext(), HistoriqueAchatsAnneeActivity.class);
                                            historyMultiMois.putExtra("achats", jsonOb.toString());
                                            startActivity(historyMultiMois);
                                            finish();
                                        }


                                        /*
                                        for(int i = 0 ; i < resultat.length() ; i ++ ){

                                            JSONObject object = resultat.getJSONObject(i);
                                            Log.d(TAG, "commande id : " + object.getString("CommandeId"));
                                            //Log.d(TAG, "date : " + object.getString("Date"));

                                        }
                                        */
                                    }else{
                                        finish();
                                    }

                                } else {
                                    Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        }
                    });

                }

            }
        });


    }





    private void update(JSONObject row){

        try {

            String str_date = row.getString("Date");
            SimpleDateFormat myDate = new SimpleDateFormat("yyyy-MM-dd'T'hh:mm:ss'.000Z'");

            Date date = myDate.parse(str_date);

            //String actualTime = (String) DateFormat.format("HH:mm:ss", date);
            //String actualDate = (String) DateFormat.format("dd/MM/yyyy", date);
            //String jourDeSemaine = (String) DateFormat.format("EEEE", date); // Thursday
            String jourDuMois = (String) DateFormat.format("dd", date); // 20
            String moisString = (String) DateFormat.format("MMMM", date); // Jun
            //String moisNumber = (String) DateFormat.format("MM", date); // 06
            String annees = (String) DateFormat.format("yyyy", date); // 2013

            //Log.d(TAG, "La Date Daujourdhui : " + actualDate);
            //Log.d(TAG, "Heure actual : " + actualTime);
            //Log.d(TAG, "jour de la semaine : " + jourDeSemaine);
            Log.d(TAG, "jour du mois : " + jourDuMois);
            Log.d(TAG, "le mois : " + moisString);
            //Log.d(TAG, "Le mois de annees : " + moisNumber);
            Log.d(TAG, "Annees : " + annees);


            String ident = "";
            String pseudo = "";
            String token = "";

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            try{
                ident = profileDataBase.getProfileData().getString("Ident");
                pseudo = profileDataBase.getProfileData().getString("Pseudo");
                token = profileDataBase.getProfileData().getString("Token");
            }catch (JSONException e){
                e.printStackTrace();
            }

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("pseudo", pseudo)
                    .addFormDataPart("ident", ident)
                    .addFormDataPart("token" , token)
                    .addFormDataPart("id", String.valueOf(row.getInt("Id")))
                    .addFormDataPart("jour", jourDuMois)
                    .addFormDataPart("mois", moisString)
                    .addFormDataPart("annee", annees)
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_historique_database_update")
                    .post(requestBody)
                    .build();


            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    if(BuildConfig.DEBUG) {
                        Log.d("BELKACEM", "connexion failed to succeed");
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                new AlertDialog.Builder(Historique_Achats_Init_Activity.this)
                                        .setTitle("Login")
                                        .setMessage("Une erreure de connexion")
                                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                //Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                                //startActivity(reloging);
                                                finish();
                                            }
                                        }).create().show();
                            }
                        });

                    }
                }


                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if(response.isSuccessful()) {
                        String resultupdate = response.body().string();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                if(BuildConfig.DEBUG) {
                                    Log.d("BELKACEM", "succeed");
                                    Log.d(TAG, "response : " + resultupdate);
                                }

                                try {
                                    JSONObject jsonOb = new JSONObject(resultupdate);
                                    if (jsonOb.has("success")) {
                                        if(jsonOb.getBoolean("success")) {
                                            //JSONArray resultat = jsonOb.getJSONArray("result");
                                            //Intent historyMultiMois

                                            Log.d(TAG, "response : success" );



                                        }else{
                                            Log.d(TAG, "response : failed" );

                                        }

                                    } else {
                                        Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                        });

                    }

                }
            });



        }catch (ParseException | JSONException e){
            e.fillInStackTrace();
        }


    }




    }

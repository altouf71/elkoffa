package com.residence.elkoffa;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.residence.elkoffa.EtablissementActivity.etablissementActivity;

import com.google.android.datatransport.runtime.BuildConfig;

public class LivraisonActivity extends AppCompatActivity {


    private ImageView livraison_normal;
    private ImageView livraison_express;
    private String modeLivraison;
    private JSONObject etablissementObject;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.livraison_activity);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        //View include = (View) findViewById(R.id.include_livraison_navigator);
        //LinearLayout nav_layout = (LinearLayout) include.findViewById(R.id.navigator_layout);
        //nav_layout.setVisibility(View.VISIBLE);

        livraison_express = (ImageView) findViewById(R.id.livraison_express_image);
        livraison_normal = (ImageView) findViewById(R.id.livraison_normal_image);

        try {
            etablissementObject = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("etablissement")));
        }catch (JSONException e){
            e.getMessage();
        }

        init_livraison();

    }







    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_livraison_left_label:
                if(v.getId() == R.id.menubar_livraison_left_label) {

                    //Intent magasin = new Intent(this, EtablissementActivity.class);
                    //startActivity(magasin);
                    finish();

                    //break;
                }

            //case R.id.menubar_livraison_right_label:
                if(v.getId() == R.id.menubar_livraison_right_label) {

                    Intent adresse = new Intent(this, AdresseActivity.class);
                    adresse.putExtra("etablissement", etablissementObject.toString());
                    startActivity(adresse);
                    finish();

                    //break;
                }


            //case R.id.livraison_normal:
                if(v.getId() == R.id.livraison_normal) {
                    livraison_normal.setVisibility(View.VISIBLE);
                    livraison_express.setVisibility(View.GONE);
                    modeLivraison = "normal";

                    //break;
                }

            //case R.id.livraison_express:
                if(v.getId() == R.id.livraison_express) {
                    livraison_express.setVisibility(View.VISIBLE);
                    livraison_normal.setVisibility(View.GONE);
                    modeLivraison = "express";

                    //break;
                }

            //case R.id.livraison_valider_button:
                if(v.getId() == R.id.livraison_valider_button) {
                    sendModeLivraisonToServer();
                    //break;
                }

        //}

    }






    public void init_livraison() {

        FrameLayout progress = (FrameLayout) findViewById(R.id.livraisonProgressBar);
        progress.setVisibility(View.VISIBLE);

        //String bdd = "";
        //String etablissement = "";
        String token = "";
        //String etablissementRef = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("Etablissement");

            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPrequest", "server response : 1");
            }

        } catch (JSONException e) {
            e.getMessage();
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();


        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("token", token)
                .addFormDataPart("etablissement", etablissement)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_livraison")
                .post(requestBody)
                .build();

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "server response : 2");
        }

        new Thread(new Runnable() {
            @Override
            public void run() {

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NotNull Call call, IOException e) {
                        if (BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "failed to connect to server");
                        }
                        e.printStackTrace();
                    }

                    @Override
                    public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                        assert response.body() != null;
                        String myresponse = URLDecoder.decode(response.body().string(), "UTF-8");



                        if (BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "server response : " + myresponse);
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    JSONObject object = new JSONObject(myresponse);

                                    if(object.getString("livraison").equals("normal")){
                                        livraison_normal.setVisibility(View.VISIBLE);
                                        livraison_express.setVisibility(View.GONE);
                                        modeLivraison = "normal";
                                    }else{
                                        livraison_normal.setVisibility(View.GONE);
                                        livraison_express.setVisibility(View.VISIBLE);
                                        modeLivraison = "express";
                                    }

                                    progress.setVisibility(View.GONE);
                                    navigator_menu(object);
                                }catch (JSONException e){
                                    e.getMessage();

                                }
                            }
                        });
                        /*
                        try{
                            JSONObject object = new JSONObject(myresponse);
                            if(object.getString("livraison").equals("normal")){
                                livraison_normal.setVisibility(View.VISIBLE);
                                livraison_express.setVisibility(View.GONE);
                                modeLivraison = "normal";
                            }else{
                                livraison_normal.setVisibility(View.GONE);
                                livraison_express.setVisibility(View.VISIBLE);
                                modeLivraison = "express";
                            }
                        }catch (JSONException e){
                            e.getMessage();

                        }
                        */
                    }
                });
            }
        }).start();

    }









    public void sendModeLivraisonToServer() {

        FrameLayout progress = (FrameLayout) findViewById(R.id.livraisonProgressBar);
        progress.setVisibility(View.VISIBLE);


        try {
            ProfileDataBase profileDataBase = new ProfileDataBase(getApplicationContext());
            String token = profileDataBase.getProfileData().getString("Token");

            String etablissement = etablissementObject.getString("Etablissement");

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();


            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("token", token)
                    .addFormDataPart("livraison", modeLivraison)
                    .addFormDataPart("etablissement", etablissement)
                    //.addFormDataPart("etablissement", object.getString("Etablissement"))
                    .build();


            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_ajouter_livraison")
                    .post(requestBody)
                    .build();


            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NotNull Call call, IOException e) {
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "failed to connect to server");
                    }
                    e.printStackTrace();
                }

                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                    assert response.body() != null;
                    final String myresponse = URLDecoder.decode(response.body().string(), "UTF-8");

                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : " + myresponse);
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progress.setVisibility(View.GONE);
                        }
                    });



                    //JSONObject finalUpdateObject = updateObject;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject object = new JSONObject(myresponse);
                                if (object.getBoolean("success")) {
                                    new AlertDialog.Builder(LivraisonActivity.this)
                                            .setTitle("Commande")
                                            .setMessage("Mode de livraison enregistrer.!")
                                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface arg0, int arg1) {

                                                    Intent adresse = new Intent(getApplicationContext(), AdresseActivity.class);
                                                    adresse.putExtra("etablissement", etablissementObject.toString());
                                                    startActivity(adresse);
                                                    finish();

                                                }//end onClick()
                                            }).create().show();
                                }else{
                                    new AlertDialog.Builder(LivraisonActivity.this)
                                            .setTitle("Commande")
                                            .setMessage("Un problem et survenu.!")
                                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface arg0, int arg1) {


                                                }//end onClick()
                                            }).create().show();
                                }
                            }catch (JSONException e){
                                e.printStackTrace();
                            }
                        }
                    });


                }
            });



        } catch (JSONException e) {
            e.getMessage();
        }
    }







    public void navigator_menu(JSONObject navObject) {

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "navigator : " + navObject.toString());
        }

        boolean adresse = false;
        boolean livraison = false;
        boolean contact = false;
        boolean panier = false;


        LinearLayout navigator_layout = (LinearLayout) findViewById(R.id.navigator_layout);
        TextView navigator_panier = (TextView) findViewById(R.id.navigator_panier);
        TextView navigator_livraison = (TextView) findViewById(R.id.navigator_livraison);
        TextView navigator_adresse = (TextView) findViewById(R.id.navigator_adresse);
        TextView navigator_contact = (TextView) findViewById(R.id.navigator_contact);
        TextView navigator_validation = (TextView) findViewById(R.id.navigator_validation);


        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "dans navogator 2 : ");
        }


        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "navigator 4 : ");
        }
        try {

            if (navObject.getJSONArray("produits").length() > 0) {
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "navigator produits : ");
                }
                navigator_panier.setBackgroundColor(Color.GREEN);
                panier = true;
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "navigator produits 2 :");
                }
            } else {
                navigator_panier.setBackgroundColor(Color.RED);
                panier = false;
            }
            if (navObject.getString("livraison").equals("normal") || navObject.getString("livraison").equals("express")) {
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "navigator livraison : ");
                }
                livraison = true;
                navigator_livraison.setBackgroundColor(Color.GREEN);
            } else {
                livraison = false;
                navigator_livraison.setBackgroundColor(Color.RED);
            }
            if (navObject.has("course")) {
                adresse = true;
                navigator_adresse.setBackgroundColor(Color.GREEN);
            } else {
                adresse = false;
                navigator_adresse.setBackgroundColor(Color.RED);
            }
            if (navObject.has("client")) {
                contact = true;
                navigator_contact.setBackgroundColor(Color.GREEN);
            } else {
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "navigator contact : ");
                }
                contact = false;
                navigator_contact.setBackgroundColor(Color.RED);
            }

            navigator_validation.setBackgroundColor(Color.RED);


            // if (navObject.getInt("totale") > 0) {
            navigator_layout.setVisibility(View.VISIBLE);


            boolean finalPanier = panier;
            navigator_panier.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent panier = new Intent();
                }
            });
            boolean finalPanier1 = panier;
            navigator_livraison.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(finalPanier1) {

                        Intent livraison = new Intent(getApplicationContext(), LivraisonActivity.class);
                        livraison.putExtra("etablissement", etablissementObject.toString());
                        startActivity(livraison);

                    }else{
                        new AlertDialog.Builder(LivraisonActivity.this)
                                .setMessage("Votre panier et vide!")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                    }//end onClick()
                                }).create().show();
                    }
                }
            });
            boolean finalLivraison1 = livraison;
            navigator_adresse.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(finalLivraison1) {
                        Intent adresse = new Intent(getApplicationContext(), AdresseActivity.class);
                        adresse.putExtra("etablissement", etablissementObject.toString());
                        startActivity(adresse);

                    }else{
                        new AlertDialog.Builder(LivraisonActivity.this)
                                .setMessage("Le mode de livraison nest encore selectionner")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                    }//end onClick()
                                }).create().show();
                    }
                }
            });
            boolean finalAdresse1 = adresse;
            navigator_contact.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(finalAdresse1) {
                        Intent contact = new Intent(getApplicationContext(), ContactActivity.class);
                        contact.putExtra("etablissement", etablissementObject.toString());
                        startActivity(contact);
                    }else{
                        new AlertDialog.Builder(LivraisonActivity.this)
                                .setMessage("Selectioner dabord une adresee pour la livraison")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                    }//end onClick()
                                }).create().show();
                    }
                }
            });
            boolean finalContact1 = contact;
            navigator_validation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(finalContact1) {
                        Intent validation = new Intent(getApplicationContext(), ValidationActivity.class);
                        validation.putExtra("etablissement", etablissementObject.toString());
                        startActivity(validation);
                    }else{
                        new AlertDialog.Builder(LivraisonActivity.this)
                                .setMessage("Selectionner un numero de contact!")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                    }//end onClick()
                                }).create().show();
                    }
                }
            });


        }catch (JSONException e){
            e.getMessage();
        }



        }






    }

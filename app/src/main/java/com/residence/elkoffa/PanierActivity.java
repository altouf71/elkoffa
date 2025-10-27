package com.residence.elkoffa;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.datatransport.runtime.BuildConfig;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PanierActivity extends AppCompatActivity implements
                                        AdapterView.OnItemClickListener,
                                        AdapterView.OnItemLongClickListener
                                        //OnButtonsListener
        {

    private static final String TAG = PanierActivity.class.getSimpleName();

    private JSONObject etablissementObject;
    public static PanierActivity panierActivity;

    private ListView myListView;
    private List<HashMap<String, String>> list;
    private PanierAdapter panierAdapter;

    private OnButtonsListener buttonsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.panier_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }


        panierActivity = this;


        try {
            etablissementObject = new JSONObject(getIntent().getStringExtra("etablissement"));
        }catch (JSONException e){
            e.getMessage();
        }

        myListView = (ListView) findViewById(R.id.panierListview);

        myListView.setOnItemClickListener(this);
        myListView.setOnItemLongClickListener(this);


        init_panier();


    }



    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_validation_left_label:
                if(v.getId() == R.id.menubar_validation_left_label) {
                    finish();
                    //break;
                }


            //case R.id.effacerInvoice:
                if(v.getId() == R.id.effacerInvoice) {
                    effacerLaCommande();

                    //break;
                }


            //case R.id.validerInvoide:
                if(v.getId() == R.id.validerInvoide) {
                    //break;
                }

        //}

    }






    public void init_panier(){



        FrameLayout progress = (FrameLayout) findViewById(R.id.panierProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("etablissement");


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
                .url("https://elkoffa.com/android_commande")
                .post(requestBody)
                .build();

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

                                    JSONArray array = object.getJSONArray("produits");
                                    list = new ArrayList<HashMap<String, String>>();
                                    HashMap<String, String> element;



                                    for (int i = 0; i < array.length() ; i++) {

                                        JSONObject produit = array.getJSONObject(i);

                                        element = new HashMap<String, String>();
                                        //element.put("Time", produit.getString(""));
                                        //element.put("Day", produit.getString());
                                        element.put("Produit", produit.getString("Nom"));
                                        element.put("Quantite",String.valueOf(produit.getInt("Qtt")));
                                        element.put("Prix", String.valueOf(produit.getInt("Prix")));
                                        element.put("Montant", String.valueOf(produit.getInt("Totale")));
                                        list.add(element);
                                    }

                                    TextView prixapayer = (TextView) findViewById(R.id.prixAPayer);
                                    TextView prixcourse = (TextView) findViewById(R.id.prixCourse);
                                    TextView totaleinvoice = (TextView) findViewById(R.id.totaleInvoice);

                                    prixapayer.setText(String.valueOf(object.getString("montant")));
                                    if(object.has("course")) {
                                        prixcourse.setText(String.valueOf(object.getJSONObject("course").getString("Course")));
                                    }
                                    totaleinvoice.setText(String.valueOf(object.getInt("totale")));




                                    final String[] from = {"Produit", "Quantite" , "Prix" , "Montant", "Modifier","Effacer"};
                                    final int[] to = {R.id.produit, R.id.qtt, R.id.prix, R.id.montant, R.id.modifier, R.id.effacer};

                                    panierAdapter = new PanierAdapter(getApplicationContext(), list, R.layout.panier_activity, from, to);
                                    panierAdapter.setOnButtonsListener(new OnButtonsListener() {
                                        @Override
                                        public void onButtonsLitener(JSONObject produit, String status) {
                                            buttonsListener(produit,status);
                                        }
                                    });
                                    myListView.setAdapter(panierAdapter);
                                    //myListView.setOnItemClickListener(this);
                                    //myListView.setOnItemLongClickListener(this);


                                    progress.setVisibility(View.GONE);
                                    navigator_menu(object);

                                }catch (JSONException e){
                                    e.getMessage();

                                }
                            }
                        });

                    }
                });
            }
        }).start();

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
                        new AlertDialog.Builder(panierActivity)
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
                        new AlertDialog.Builder(panierActivity)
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
                        new AlertDialog.Builder(panierActivity)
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
                        new AlertDialog.Builder(panierActivity)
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


            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                /*
                new AlertDialog.Builder(panierActivity)
                        .setMessage("Selectionner un numero de contact!")
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {

                            }//end onClick()
                        }).create().show();

                HashMap<String, String> element = (HashMap<String, String>) myListView.getItemAtPosition(position);
                //element.

                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "on click item  : " + position);
                    Log.e("ClientHTTPrequest", "on click item  : " + element.get("Produit"));
                    Log.e("ClientHTTPrequest", "on click item from list : " + list.get(position).get("Produit"));
                }

                //list.get(position);
                */


            }

            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                return false;
            }






            public void effacerLaCommande(){

                FrameLayout progress = (FrameLayout) findViewById(R.id.panierProgressBar);
                progress.setVisibility(View.VISIBLE);

                String token = "";
                String etablissement = "";
                try {

                    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                    token = profileDataBase.getProfileData().getString("Token");

                    etablissement = etablissementObject.getString("etablissement");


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
                        .url("https://elkoffa.com/android_effacer_commande")
                        .post(requestBody)
                        .build();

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

                                            if(object.getInt("ok") == 1){

                                                //Intent etablissement = new Intent(getApplicationContext(), EtablissementActivity.class);
                                                //etablisse
                                                finish();

                                            }

                                            progress.setVisibility(View.GONE);
                                            navigator_menu(object);

                                        }catch (JSONException e){
                                            e.getMessage();

                                        }
                                    }
                                });

                            }
                        });
                    }
                }).start();



            }









            public void effacerLeProduit(String nom){

                FrameLayout progress = (FrameLayout) PanierActivity.panierActivity.findViewById(R.id.panierProgressBar);
                progress.setVisibility(View.VISIBLE);

                String token = "";
                String etablissement = "";
                try {

                    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                    token = profileDataBase.getProfileData().getString("Token");

                    etablissement = etablissementObject.getString("etablissement");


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
                        .addFormDataPart("nom", nom)
                        .addFormDataPart("etablissement", etablissement)
                        .build();


                Request request = new Request.Builder()
                        .url("https://elkoffa.com/android_effacer_produit")
                        .post(requestBody)
                        .build();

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

                                PanierActivity.panierActivity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            JSONObject object = new JSONObject(myresponse);

                                            if(object.getInt("ok") == 1){

                                                new AlertDialog.Builder(PanierActivity.panierActivity)
                                                        .setMessage("Produit effacer!")
                                                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                            @Override
                                                            public void onClick(DialogInterface arg0, int arg1) {

                                                            }//end onClick()
                                                        }).create().show();

                                            }

                                            progress.setVisibility(View.GONE);
                                            //navigator_menu(object);

                                        }catch (JSONException e){
                                            e.getMessage();

                                        }
                                    }
                                });

                            }
                        });
                    }
                }).start();



            }






            public void modifierLeProduit(JSONObject produit){

                FrameLayout progress = (FrameLayout) PanierActivity.panierActivity.findViewById(R.id.panierProgressBar);
                progress.setVisibility(View.VISIBLE);

                String token = "";
                String etablissement = "";
                String nom = "";
                String qtt = "";
                String totale = "";

                try {

                    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                    token = profileDataBase.getProfileData().getString("Token");

                    etablissement = etablissementObject.getString("etablissement");


                    qtt = produit.getString("Qtt");
                    totale = produit.getString("Totale");
                    nom = produit.getString("Produit");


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
                        .addFormDataPart("nom", nom)
                        .addFormDataPart("qtt", qtt)
                        .addFormDataPart("totale", totale)
                        .addFormDataPart("etablissement", etablissement)

                        .build();


                Request request = new Request.Builder()
                        .url("https://elkoffa.com/android_effacer_produit")
                        .post(requestBody)
                        .build();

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

                                PanierActivity.panierActivity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            JSONObject object = new JSONObject(myresponse);

                                            if(object.getInt("ok") == 1){

                                                new AlertDialog.Builder(PanierActivity.panierActivity)
                                                        .setMessage("Produit effacer!")
                                                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                            @Override
                                                            public void onClick(DialogInterface arg0, int arg1) {

                                                            }//end onClick()
                                                        }).create().show();

                                            }

                                            progress.setVisibility(View.GONE);
                                            //navigator_menu(object);

                                        }catch (JSONException e){
                                            e.getMessage();

                                        }
                                    }
                                });

                            }
                        });
                    }
                }).start();

            }








            public void buttonsListener(JSONObject produit, String status) {

                //String  = "";

                try{
                 produit.getString("Produit");
                }catch (JSONException e){
                    e.getMessage();
                }

                if(status.equals("modifier")){

                    ConstraintLayout choixQtt = (ConstraintLayout) findViewById(R.id.quantite_layout);
                    choixQtt.setVisibility(View.VISIBLE);

                    NumberPicker choix = (NumberPicker) findViewById(R.id.quantite_choix);
                    TextView prix = (TextView) findViewById(R.id.quantite_prix);
                    TextView nom = (TextView) findViewById(R.id.quantite_nom);

                    try {

                        prix.setText(produit.getString("Prix"));
                        nom.setText(produit.getString("Produit"));
                        choix.setValue(Integer.parseInt(produit.getString("Qtt")));
                        //choix.setValue();

                    }catch (JSONException e){
                        e.getMessage();
                    }

                    Button okButton = (Button) findViewById(R.id.quantite_ok_button);
                    Button cancelButton = (Button) findViewById(R.id.quantite_cancel_button);

                    okButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    });

                    cancelButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            choixQtt.setVisibility(View.GONE);
                        }
                    });

                    cancelButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    });

                    okButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //modifierLeProduit();
                        }
                    });


                }

                if(status.equals("effacer")){

                    new AlertDialog.Builder(panierActivity)
                            .setMessage("Vous lé vous effacer ce produit?")
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface arg0, int arg1) {
                                    try {
                                        effacerLeProduit(produit.getString("Produit"));
                                    }catch (JSONException e){
                                        e.getMessage();
                                    }
                                }//end onClick()
                            })
                            .setNegativeButton("Non", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            }).create().show();

                }
            }



        }
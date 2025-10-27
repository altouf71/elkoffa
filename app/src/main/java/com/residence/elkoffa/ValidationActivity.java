package com.residence.elkoffa;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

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
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ValidationActivity extends AppCompatActivity implements
                                            AdapterView.OnItemClickListener
                                            ,AdapterView.OnItemLongClickListener
                                            ,OnSocketIoDeconnectionListener
                                            ,OnPongListener
                                            ,OnSocketIoNewMessageListener
                                            ,OnSocketIoConnexionListener
                                            {


    private static final String TAG = ValidationActivity.class.getSimpleName();
    private JSONObject etablissementObject;
    private ValidationActivity validationActivity;

    private ListView myListView;
    private List<HashMap<String, String>> list;
    private ValidationAdapter validationAdapter;
    private SocketIO socketIO;
    private String id;



    private JSONObject maCommande;
    private JSONObject lacommande;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.validation_activity);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        validationActivity = this;

        try {
            etablissementObject = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("etablissement")));

            if (BuildConfig.DEBUG) {
                Log.d("ACCEUIL", "etablissement : " + etablissementObject.toString());
            }

        }catch (JSONException e){
            e.getMessage();
        }

        myListView = (ListView) findViewById(R.id.invoiceListview);

        myListView.setOnItemClickListener(this);
        myListView.setOnItemLongClickListener(this);

        init_validation();






    }











    public String generateId() {

         String chars = "abcdefghijklmnopqrstuvwxyz1234567890"; // Tu supprimes les lettres dont tu ne veux pas
         StringBuilder pass = new StringBuilder();

         for(int x = 0 ; x < 9 ; x++)   {
             int i = (int) Math.floor(Math.random() * 35); // Si tu supprimes des lettres tu diminues ce nb
             pass.append(chars.charAt(i));
         }

         long time = System.currentTimeMillis();

         String id = pass.toString() + '_' + time;

         System.out.println(id);

         return id;
    }









     @Override
     public void onResume() {

        if (BuildConfig.DEBUG) {
            Log.d("ACCEUIL", "onResume");
            Log.d("ACCEUIL", "myboun service on or off : ");
        }

         super.onResume();
     }








    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_validation_left_label:
                if(v.getId() == R.id.menubar_validation_left_label) {
                    Intent contact = new Intent(getApplicationContext(), ContactActivity.class);
                    contact.putExtra("etablissement", etablissementObject.toString());
                    startActivity(contact);
                    finish();
                    //break;
                }


            //case R.id.effacerInvoice:
                if(v.getId() == R.id.effacerInvoice) {
                    effacerLaCommande();

                }


            //case R.id.validerInvoide:
                if(v.getId() == R.id.validerInvoide) {


                    new AlertDialog.Builder(validationActivity)
                            .setMessage("Voulez-Vous valider cette commande?")
                            .setPositiveButton("Oui", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface arg0, int arg1) {
                                    validerLaCommande();
                                }//end onClick()
                            })
                            .setNegativeButton("Annuler", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            })
                            .create().show();

                    //validerLaCommande();

                    //break;
                }

        //}

    }







    private void validerLaCommande(){

        FrameLayout progress = (FrameLayout) findViewById(R.id.validationProgressBar);
        progress.setVisibility(View.VISIBLE);

        String pseudo = "";
        String token = "";
        id = generateId();
        JSONObject course = null;
        String totale = "";
        String livraison = "";
        String etablissement = "";
        String ref = "";
        String tel = "";

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);

            pseudo = profileDataBase.getProfileData().getString("Pseudo");
            token = profileDataBase.getProfileData().getString("Token");

            course = maCommande.getJSONObject("Course");
            totale = String.valueOf(maCommande.getInt("Totale"));
            livraison = maCommande.getString("Livraison");
            etablissement = etablissementObject.getString("Etablissement");
            ref = etablissementObject.getString("Ref");
            tel = maCommande.getJSONObject("Client").getString("Telephone");



        }catch (JSONException e){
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
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("commandeId", id)
                .addFormDataPart("telephone", tel)
                .addFormDataPart("commande", maCommande.toString())
                .addFormDataPart("course", course.toString())
                .addFormDataPart("totale", totale)
                .addFormDataPart("livraison", livraison)
                .addFormDataPart("etablissement", ref)
                .addFormDataPart("etablissement_name", etablissement)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_nouvelle_commande")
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

                                    if(object.getString("resultat").equals("ok")){

                                        ProfileDataBase profileDataBase = new ProfileDataBase(getApplicationContext());
                                        socketIO = new SocketIO(getApplicationContext(), profileDataBase.getProfileData().getString("Pseudo"));

                                        socketIO.setOnSocketIoNewMessageListener(ValidationActivity.this);
                                        socketIO.setOnPongListener(ValidationActivity.this);
                                        socketIO.setOnSocketIoDeconnectionListener(ValidationActivity.this);
                                        socketIO.setOnSocketIoConnexionListener(ValidationActivity.this);

                                    }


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











    public void init_validation(){


        FrameLayout progress = (FrameLayout) findViewById(R.id.validationProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("Etablissement");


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

                                    maCommande = new JSONObject();

                                    maCommande.put("Produits", object.getJSONArray("produits"));
                                    maCommande.put("Course", object.getJSONObject("course"));
                                    maCommande.put("Etablissement", etablissementObject);
                                    maCommande.put("Client", object.getJSONObject("client"));
                                    maCommande.put("Contact", object.getJSONObject("client").getString("Telephone"));
                                    maCommande.put("Livraison", object.getString("livraison"));
                                    maCommande.put("Totale", object.getInt("totale"));
                                    maCommande.put("Montant", object.getInt("montant"));
                                    maCommande.put("Articles", object.getInt("articles"));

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
                                    prixcourse.setText(String.valueOf(object.getJSONObject("course").getString("Course")));
                                    totaleinvoice.setText(String.valueOf(object.getInt("totale")));




                                    final String[] from = {"Produit", "Quantite" , "Prix" , "Montant"};
                                    final int[] to = {R.id.produit, R.id.qtt, R.id.prix, R.id.montant};

                                    validationAdapter = new ValidationAdapter(getApplicationContext(), list, R.layout.validation_for_activity, from, to);

                                    myListView.setAdapter(validationAdapter);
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
                        new AlertDialog.Builder(validationActivity)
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
                        new AlertDialog.Builder(validationActivity)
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
                        new AlertDialog.Builder(validationActivity)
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
                        new AlertDialog.Builder(validationActivity)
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

    }

    @Override
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
           return false;
    }





    public void effacerLaCommande(){

        FrameLayout progress = (FrameLayout) findViewById(R.id.validationProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("Etablissement");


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
                                        progress.setVisibility(View.GONE);
                                        //finish();
                                        Intent main_activity = new Intent(getApplicationContext(), MapsActivity.class);
                                        startActivity(main_activity);
                                    }

                                    //progress.setVisibility(View.GONE);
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






    @Override
    public void onPongListener(long latence) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "latence : " + latence);
        }
        if(latence < 30 )
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "excelante connexion ");
            }
        if(latence < 50 && latence > 30)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "tres bonne connexion ");
            }
        if(latence < 70 && latence > 50)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "bonne connexion ");
            }
        if(latence < 100 && latence > 70)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "moyenne connexion ");
            }
        if(latence < 150 && latence > 100)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "passable connexion ");
            }
        if(latence>150)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "mauvaise connexion ");
            }

    }






    @Override
    public void onSocketIoDeconnectionListener(boolean connect) {

    }







    @Override
    public void onSocketIoNewMessageListener(JSONObject message) {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "message decrypter arrivé : " + message.toString());
        }

        try {
            if (message.getInt("code") == 121) {
                effacerLaCommande();
            }

        }catch (JSONException e){
            e.getMessage();
        }

    }






   @Override
   public void onSocketConnexionListener(boolean connected) {


       lacommande = new JSONObject();

       String pseudo = "";

       try {

           ProfileDataBase profileDataBase = new ProfileDataBase(this);

           pseudo = profileDataBase.getProfileData().getString("Pseudo");

           lacommande.put("Commande", maCommande);
           lacommande.put("Client", pseudo);
           lacommande.put("CommandeId", id);
           lacommande.put("Etablissement", etablissementObject.getString("Ref"));

           socketIO.nouvelleCommande(lacommande);

       }catch (JSONException e){
           e.getMessage();
       }
       //progress.setVisibility(View.GONE);

   }



}

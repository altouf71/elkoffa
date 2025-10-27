package com.residence.elkoffa;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.residence.elkoffa.MapsActivity.getRoundedCornerBitmap;

import com.google.android.datatransport.runtime.BuildConfig;

public class HistoriqueAchatsCommandeActivity extends AppCompatActivity implements AdapterView.OnItemClickListener {

    private static final String TAG = HistoriqueAchatsCommandeActivity.class.getSimpleName();

    private FrameLayout progressBar;
    private ListView listView;
    private List<HashMap<String, String>> list;
    private HistoriqueAchatsCommandeAdapter adapter;
    private Bitmap bitmapEtablissement;
    private Bitmap bitmapLivreur;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.historique_achats_commande_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("ACHATS");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }


        Intent intent = getIntent();
        String commandeId = intent.getStringExtra("CommandeId");

        initCommande(commandeId);

    }



    private void initCommande(String commandeId){

        String ident = "";
        String pseudo = "";
        String token = "";
        String mois = "";
        String annee = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            pseudo = profileDataBase.getProfileData().getString("Pseudo");
            token = profileDataBase.getProfileData().getString("Token");
            //mois = jsonObject.getString("Mois");
            //annee = jsonObject.getString("Annee");
        }catch (JSONException e){
            e.printStackTrace();
        }

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token" , token)
                .addFormDataPart("commandeid", commandeId)
                //.addFormDataPart("annee", annee)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_historique_commande")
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
                            new AlertDialog.Builder(HistoriqueAchatsCommandeActivity.this)
                                    .setTitle("Commande")
                                    .setMessage("Une erreure de connexion au serveur, refaire operation")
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
                    String resultat = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            if(BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "succeed");
                                Log.d(TAG, "response : " + resultat);
                            }

                            try {
                                JSONObject jsonOb = new JSONObject(resultat);
                                JSONObject commande = jsonOb.getJSONObject("commande");
                                JSONObject maCommande = commande.optJSONObject("Commande");
                                JSONObject jsonCourse = maCommande.optJSONObject("Course");
                                JSONObject jsonLivreur = commande.optJSONObject("Livreur");
                                JSONObject jsonEtablissement = maCommande.optJSONObject("Etablissement");

                                final String urlLivreur = jsonLivreur.getString("PhotoProfile");
                                String str = jsonEtablissement.getString("Logo").substring(1);
                                Log.d(TAG, "str : " + str);
                                final String urlEtablissement = "https://elkoffa.com" + str;
/*
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
*/
                                    new Thread(() -> {
                                        // do your stuff
                                        if(urlEtablissement != null) {

                                            try {


                                                URL myurl = new URL(urlEtablissement);
                                                bitmapEtablissement = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                            } catch (IOException e) {
                                                e.getMessage();
                                                bitmapEtablissement = BitmapFactory.decodeResource(getResources(), R.drawable.ic_user_profile);
                                            }

                                        }else{
                                            bitmapEtablissement = BitmapFactory.decodeResource(getResources(), R.drawable.ic_user_profile);
                                        }

                                        HistoriqueAchatsCommandeActivity.this.runOnUiThread(() -> {
                                            // do onPostExecute stuff
                                            ImageView imageEtablissement = (ImageView) findViewById(R.id.commande_contact_image_etablissement);
                                            imageEtablissement.setImageBitmap(getRoundedCornerBitmap(bitmapEtablissement, 25));

                                            TextView nomEtablissement = (TextView) findViewById(R.id.commande_contact_name_etablissement);
                                            try {
                                                nomEtablissement.setText(jsonEtablissement.getString("Etablissement"));
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        });
                                    }).start();


                                        new Thread(() -> {
                                            // do your stuff
                                            if(urlLivreur != null) {
                                                try {

                                                    URL myurl = new URL(urlLivreur);
                                                    bitmapLivreur = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                                } catch (IOException e) {
                                                    e.getMessage();
                                                    bitmapLivreur = BitmapFactory.decodeResource(getResources(), R.drawable.ic_user_profile);
                                                }
                                            }else{
                                                bitmapLivreur = BitmapFactory.decodeResource(getResources(), R.drawable.ic_user_profile);
                                            }
                                            HistoriqueAchatsCommandeActivity.this.runOnUiThread(() -> {
                                                // do onPostExecute stuff
                                                ImageView imageLivreur = (ImageView) findViewById(R.id.commande_contact_image_livreur);
                                                imageLivreur.setImageBitmap(getRoundedCornerBitmap(bitmapLivreur, 25));

                                                TextView nomLivreur = (TextView) findViewById(R.id.commande_contact_name_livreur);
                                                try {
                                                    nomLivreur.setText(jsonLivreur.getString("Nom") + " " + jsonLivreur.getString("Nom"));
                                                } catch (JSONException e) {
                                                    e.printStackTrace();
                                                }
                                            });
                                        }).start();
/*
                                    }
                                });
*/
                                JSONArray arrayProduits = maCommande.getJSONArray("Produits");
                                if (jsonOb.has("success")) {
                                    if(jsonOb.getBoolean("success")) {

                                        listView = (ListView) findViewById(R.id.historique_commande_listview);

                                        list = new ArrayList<HashMap<String, String>>();
                                        HashMap<String, String> element;

                                        for (int i = 0 ; i < arrayProduits.length() ; i++) {

                                            JSONObject object = new JSONObject();

                                            object = arrayProduits.getJSONObject(i);
                                            element = new HashMap<String, String>();
                                            element.put("Nom", object.getString("Nom"));
                                            element.put("Prix", object.getString("Prix"));
                                            element.put("Qtt", object.getString("Qtt"));
                                            element.put("Totale", object.getString("Totale"));

                                            list.add(element);

                                        }

                                        final String[] from = {"Nom","Prix","Qtt", "Totale"};
                                        final int[] to = {R.id.historique_commande_nom, R.id.historique_commande_prix, R.id.historique_commande_qtt, R.id.historique_commande_totale};

                                        adapter = new HistoriqueAchatsCommandeAdapter(getApplicationContext(), list, R.layout.historique_achats_commande_adapter, from, to);

                                        listView.setAdapter(adapter);

                                        listView.setOnItemClickListener(HistoriqueAchatsCommandeActivity.this);

                                    }else{
                                        new AlertDialog.Builder(HistoriqueAchatsCommandeActivity.this)
                                                .setTitle("Mois")
                                                .setMessage("Une erreure c\'est produite, refaire operation")
                                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which) {
                                                        //Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                                        //startActivity(reloging);
                                                        //finish();
                                                        initCommande(commandeId);
                                                    }
                                                }).create().show();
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


    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

    }
}


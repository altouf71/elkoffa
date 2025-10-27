package com.residence.elkoffa;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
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

public class HistoriqueAchatsMoisActivity extends AppCompatActivity implements AdapterView.OnItemClickListener {

    private static final String TAG = Historique_Achats_Init_Activity.class.getSimpleName();

    private FrameLayout progressBar;
    private ListView listView;
    private List<HashMap<String, String>> list;
    private HistoriqueAchatsMoisAdapter adapter;
    private JSONObject jsonMois;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.historique_achats_mois_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("ACHATS");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }


        Intent intent = getIntent();
        String mois = intent.getStringExtra("mois");

        try {

            jsonMois = new JSONObject(mois);
            //JSONArray jsonMois = jsonObject.getJSONArray("sum");
            initMois(jsonMois);

        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    private void initMois(JSONObject jsonObject){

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
            mois = jsonObject.getString("Mois");
            annee = jsonObject.getString("Annee");
        }catch (JSONException e){
            e.printStackTrace();
        }

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token" , token)
                .addFormDataPart("mois", mois)
                .addFormDataPart("annee", annee)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_historique_mois")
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
                            new AlertDialog.Builder(HistoriqueAchatsMoisActivity.this)
                                    .setTitle("Mois")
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
                    String commandesMois = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            if(BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "succeed");
                                Log.d(TAG, "response : " + commandesMois);
                            }

                            try {
                                JSONObject jsonOb = new JSONObject(commandesMois);
                                JSONArray arrayMois = jsonOb.getJSONArray("mois");
                                if (jsonOb.has("success")) {
                                    if(jsonOb.getBoolean("success")) {

                                        listView = (ListView) findViewById(R.id.historique_view_listview);

                                        list = new ArrayList<HashMap<String, String>>();
                                        HashMap<String, String> element;

                                        for (int i = 0 ; i < arrayMois.length() ; i++) {

                                            JSONObject object = new JSONObject();

                                            object = arrayMois.getJSONObject(i);
                                            element = new HashMap<String, String>();
                                            element.put("CommandeId", object.getString("CommandeId"));
                                            element.put("Etablissement", object.getString("Nom_Partenaire"));
                                            element.put("Date", object.getString("Jour") +"-"+ object.getString("Mois") +"-"+ object.getString("Annee"));
                                            element.put("Montant", object.getString("Totale"));

                                            list.add(element);

                                        }

                                        final String[] from = {"Etablissement", "CommandeId", "Date", "Montant"};
                                        final int[] to = {R.id.historique_achats_mois_etablissement, R.id.historique_achats_mois_date, R.id.historique_achats_mois_montant, R.id.historique_achats_mois_commandeid};

                                        adapter = new HistoriqueAchatsMoisAdapter(getApplicationContext(), list, R.layout.historique_achats_mois_adapter, from, to);

                                        listView.setAdapter(adapter);

                                        listView.setOnItemClickListener(HistoriqueAchatsMoisActivity.this);

                                    }else{
                                        new AlertDialog.Builder(HistoriqueAchatsMoisActivity.this)
                                                .setTitle("Mois")
                                                .setMessage("Une erreure c\'est produite, refaire operation")
                                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which) {
                                                        //Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                                        //startActivity(reloging);
                                                        //finish();
                                                        initMois(jsonMois);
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


        String commandeId = list.get(position).get("CommandeId");
        Intent commande = new Intent(getApplicationContext(), HistoriqueAchatsCommandeActivity.class);
        commande.putExtra("CommandeId", commandeId);
        startActivity(commande);

    }
}

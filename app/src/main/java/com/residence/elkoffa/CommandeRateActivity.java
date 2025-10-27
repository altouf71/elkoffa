package com.residence.elkoffa;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CommandeRateActivity extends AppCompatActivity implements View.OnClickListener{


    private static final String TAG = CommandeRateActivity.class.getSimpleName();

    private static int QUATRIEMEETAPE = 4;
    private String commande;
    private EtoilesSelection etoilesSelection;
    //private JSONObject object;
    private EditText message;
    private String client;
    private SharedPreferences sharedPreferences;
    private FrameLayout progressBar;
    private String commandeid;
    private int evaluation = 1 ;



    BroadcastReceiver broadcastRateClient = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equalsIgnoreCase("killRateClient")) {

                Intent killActivity = new Intent();
                killActivity.putExtra("rateactivity", "finirleprocess");
                CommandeRateActivity.this.setResult(Activity.RESULT_OK, killActivity);
                finish();

            }
        }
    };



    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.commande_rate_activity);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setTitle("EVALUÉ COMMANDE");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        //ajouter les filtre brodcast de cette activity
        IntentFilter intentFilter = new IntentFilter("killRateClient");
        registerReceiver(broadcastRateClient, intentFilter);

        progressBar = (FrameLayout) findViewById(R.id.rate_progressbar);


        Intent i = getIntent();

        commande = i.getStringExtra("commande");
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "commande : " + commande);
        }

        try {

            JSONObject object = new JSONObject(commande);

            commandeid = object.getString("CommandeId");

            initiat(object.getString("CommandeId"));

        }catch (JSONException e){
            e.printStackTrace();
        }

    }




    @Override
    public void onDestroy(){
        super.onDestroy();
        unregisterReceiver(broadcastRateClient);
    }






    private void initiat(String commandeId){

        try {
            Thread.sleep(200);
        }catch (InterruptedException e){
            e.printStackTrace();
        }

        try {

            ProfileDataBase dataBase = new ProfileDataBase(this);
            JSONObject object = dataBase.getProfileData();

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("ident", object.getString("Ident"))
                    .addFormDataPart("token", object.getString("Token"))
                    .addFormDataPart("pseudo", object.getString("Pseudo"))
                    .addFormDataPart("commandeid", commandeId)
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_rate_commande_details")
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "failed to succeed");
                    }
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {

                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "successfull response");
                        }
                            final String result = response.body().string();
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "server response : " + result);
                        }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {

                                    try {

                                        JSONObject jsonObject = new JSONObject(result);
                                        JSONObject jsonLivreur = jsonObject.getJSONObject("Livreur");

                                        message = (EditText) findViewById(R.id.rate_massage);

                                        Button valider = (Button) findViewById(R.id.rate_valider);
                                        valider.setOnClickListener(CommandeRateActivity.this);

                                        Button annuler = (Button) findViewById(R.id.rate_annuler);
                                        annuler.setOnClickListener(CommandeRateActivity.this);

                                        ImageView image = (ImageView) findViewById(R.id.rate_image_livreur);

                                        String url = jsonLivreur.getString("PhotoProfile");

                                        if (!url.isEmpty()) {
                                            url = "https://elkoffa.com" + url;
                                            new RoundedImageView(
                                                    CommandeRateActivity.this,
                                                    getApplicationContext(),
                                                    url,
                                                    image
                                            );

                                        }
                                        TextView identifiant = (TextView) findViewById(R.id.rate_identifiant_livreur);
                                        identifiant.setText(jsonLivreur.getString("Ref"));

                                        TextView pseudo = (TextView) findViewById(R.id.rate_pseudo_livreur);
                                        pseudo.setText(jsonLivreur.getString("Nom") + " " + jsonLivreur.getString("Prenom"));

                                        LinearLayout rate_client = (LinearLayout) findViewById(R.id.rate_rate_etoiles);
                                        EtoilesSelection etoilesClient = new EtoilesSelection(getApplicationContext());
                                        etoilesClient.setEtoiles(rate_client, jsonLivreur.getInt("ProfileStars"), jsonLivreur.getInt("Votes"));

                                        LinearLayout rate_layout = (LinearLayout) findViewById(R.id.rate_layout);
                                        etoilesSelection = new EtoilesSelection(getApplicationContext(), rate_layout, "rien");
                                        etoilesSelection.initiation();

                                    }catch (JSONException e){
                                        e.printStackTrace();
                                    }

                                }
                            });

                    }//

                }
            });

        }catch (JSONException e){
            e.printStackTrace();
        }


    }







    @Override
    public void onClick(View v) {
        //switch (v.getId()){

            //case R.id.rate_valider:
            if(v.getId() == R.id.rate_valider) {
                progressBar.setVisibility(View.VISIBLE);

                try {

                    int etoiles = etoilesSelection.getNombreEtoiles();
                    EditText editMessage = (EditText) findViewById(R.id.rate_massage);
                    String message = editMessage.getText().toString();

                    ProfileDataBase dataBase = new ProfileDataBase(this);
                    JSONObject object = dataBase.getProfileData();

                    OkHttpClient client = new OkHttpClient();
                    RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                            .addFormDataPart("ident", object.getString("Ident"))
                            .addFormDataPart("token", object.getString("Token"))
                            .addFormDataPart("pseudo", object.getString("Pseudo"))
                            .addFormDataPart("commandeid", commandeid)
                            .addFormDataPart("etoiles", String.valueOf(etoiles))
                            .addFormDataPart("message", message)
                            .build();

                    Request request = new Request.Builder()
                            .url("https://elkoffa.com/android_rate_livreur_evaluer")
                            .post(requestBody)
                            .build();

                    client.newCall(request).enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "failed to succeed");
                            }
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            if (response.isSuccessful()) {

                                if (BuildConfig.DEBUG) {
                                    Log.d(TAG, "successfull response");
                                }
                                final String result = response.body().string();
                                if (BuildConfig.DEBUG) {
                                    Log.d(TAG, "server response : " + result);
                                }

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        progressBar.setVisibility(View.GONE);
                                        try {
                                            JSONObject object1 = new JSONObject(result);
                                            if (object1.getBoolean("success")) {
                                                Intent fin = new Intent(Quick.ACTION_FIN_COMMANDE);
                                                sendBroadcast(fin);
                                                finish();
                                            }
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });

                            }
                        }
                    });

                } catch (JSONException e) {
                    e.printStackTrace();
                }


                //break;
            }



            //case R.id.rate_annuler:
                if(v.getId() == R.id.rate_annuler) {
                    progressBar.setVisibility(View.VISIBLE);

                    try {

                        ProfileDataBase dataBase = new ProfileDataBase(this);
                        JSONObject object = dataBase.getProfileData();

                        OkHttpClient client = new OkHttpClient();
                        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                                .addFormDataPart("ident", object.getString("Ident"))
                                .addFormDataPart("token", object.getString("Token"))
                                .addFormDataPart("pseudo", object.getString("Pseudo"))
                                .addFormDataPart("commandeid", commandeid)
                                .build();

                        Request request = new Request.Builder()
                                .url("https://elkoffa.com/android_rate_livreur_annuler")
                                .post(requestBody)
                                .build();

                        client.newCall(request).enqueue(new Callback() {
                            @Override
                            public void onFailure(Call call, IOException e) {
                                if (BuildConfig.DEBUG) {
                                    Log.d(TAG, "failed to succeed");
                                }
                            }

                            @Override
                            public void onResponse(Call call, Response response) throws IOException {
                                if (response.isSuccessful()) {

                                    if (BuildConfig.DEBUG) {
                                        Log.d(TAG, "successfull response");
                                    }
                                    final String result = response.body().string();
                                    if (BuildConfig.DEBUG) {
                                        Log.d(TAG, "server response : " + result);
                                    }

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {

                                            progressBar.setVisibility(View.GONE);

                                            try {
                                                JSONObject object1 = new JSONObject(result);
                                                if (object1.getBoolean("success")) {
                                                    Intent fin = new Intent(Quick.ACTION_FIN_COMMANDE);
                                                    sendBroadcast(fin);
                                                    finish();
                                                }
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }

                                        }
                                    });
                                }
                            }
                        });

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }


                    //break;
                }

        //}
    }


}

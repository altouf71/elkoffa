package com.residence.elkoffa;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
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

public class CommandeAnnulerActivity extends AppCompatActivity implements View.OnClickListener {

    private final static String TAG = CommandeAnnulerActivity.class.getSimpleName();
    private Button ok;
    private FrameLayout progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.commande_annuler_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        progressBar = (FrameLayout) findViewById(R.id.progressbar);
        ok = (Button) findViewById(R.id.annuler_ok);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                progressBar.setVisibility(View.VISIBLE);
                annulercommande();
            }
        });
    }



    private void annulercommande(){

        try {

            ProfileDataBase dataBase = new ProfileDataBase(this);
            JSONObject object = dataBase.getProfileData();

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("ident", object.getString("Ident"))
                    .addFormDataPart("token", object.getString("Token"))
                    .addFormDataPart("pseudo",object.getString("Pseudo"))
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_annuler_commande")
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
                        try {
                            JSONObject object1 = new JSONObject(result);
                            if(object1.getBoolean("success")){
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                       new AlertDialog.Builder(CommandeAnnulerActivity.this)
                                               .setTitle("Annulation")
                                               .setMessage("Commande annulé, Vous pouvez faire une nouvelle commande.!")
                                               .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                                   @Override
                                                   public void onClick(DialogInterface dialog, int which) {
                                                       Intent reinit = new Intent();
                                                       reinit.putExtra("message", "init");
                                                       setResult(RESULT_OK, reinit);
                                                       finish();
                                                   }
                                               })
                                               .create().show();
                                    }
                                });

                            }
                        }catch (JSONException e){
                            e.printStackTrace();
                        }
                    }
                }


            });





            }catch (JSONException e){
            e.printStackTrace();
        }

    }


    @Override
    public void onClick(View v) {

    }
}

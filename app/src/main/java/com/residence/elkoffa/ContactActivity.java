package com.residence.elkoffa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.datatransport.runtime.BuildConfig;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ContactActivity extends AppCompatActivity {

    private static final String TAG = ContactActivity.class.getSimpleName();

    private JSONObject etablissementObject;

    private EditText editTelephone;

    private boolean telephoneValide;

    private int codeConfirmation;

    private String mobilNumber;

    public static ContactActivity contactActivity;
    private IntentFilter intentFilter;

    BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if(intent.getAction().equalsIgnoreCase("validerNumero")){
                try{
                    JSONObject object = new JSONObject(intent.getStringExtra("data"));
                    ProfileDataBase profileDataBase = new ProfileDataBase(getApplicationContext());
                    if(object.getString("sender").equals(mobilNumber) &&
                            object.getString("pseudo").equals(profileDataBase.getProfileData().getString("Pseudo"))){
                        Log.d(TAG, intent.getStringExtra("data"));
                        checkConfirmationCode();
                    }
                }catch (JSONException e){
                    e.printStackTrace();
                }
            }
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.contact_activity);

        contactActivity = this;

        intentFilter = new IntentFilter("validerNumero");

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        try {
            etablissementObject = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("etablissement")));
        }catch (JSONException e){
            e.getMessage();
        }

        init_contact();

        editTelephone = (EditText) findViewById(R.id.contatc_telephone);

        editTelephone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                Pattern mPattern = Pattern.compile("^[0]{1}[^0-4]{1}[0-9]{8}$");
                Matcher matcher = mPattern.matcher(s.toString());
                if(matcher.find()){
                    editTelephone.setTextColor(Color.GREEN);
                    telephoneValide = true;
                }else{
                    editTelephone.setTextColor(Color.RED);
                    telephoneValide = false;
                }
            }
        });


    }



    @Override
    protected void onStart(){
        registerReceiver(receiver, intentFilter);
        super.onStart();
    }



    @Override
    protected void onDestroy(){
        unregisterReceiver(receiver);
        super.onDestroy();
    }




    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_contact_right_label:
                if(v.getId() == R.id.menubar_contact_right_label) {
                    Intent validation = new Intent(getApplicationContext(), ValidationActivity.class);
                    validation.putExtra("etablissement", etablissementObject.toString());
                    startActivity(validation);
                    finish();

                    //break;
                }

            //case R.id.menubar_contact_left_label:
                if(v.getId() == R.id.menubar_contact_left_label) {
                    Intent adresse = new Intent(getApplicationContext(), AdresseActivity.class);
                    adresse.putExtra("etablissement", etablissementObject.toString());
                    startActivity(adresse);
                    finish();

                    //break;
                }

            //case R.id.contact_button_envoi:
                if(v.getId() == R.id.contact_button_envoi) {
                    //sendsms();
                    //swift_animation();
                    pendingNumber();
                    //break;
                }

                /*
            case R.id.contact_button_code:
                checkConfirmationCode();
                break;
                */
        //}

    }






    public void init_contact(){

        FrameLayout progress = (FrameLayout) findViewById(R.id.contactProgressBar);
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

                                    if(object.has("client")){
                                        JSONObject clientobject = object.getJSONObject("client");
                                        //deploy_saved_contact();
                                        String savedphone = clientobject.getString("Telephone");
                                        savedphone = savedphone.trim();
                                        if (BuildConfig.DEBUG) {
                                            Log.e(TAG, "saved phone response : " + savedphone);
                                        }
                                        String a = "";
                                        if(savedphone.startsWith("213")) {
                                            a = "0" + savedphone.substring(3);
                                            System.out.println("" + a);
                                        }else if(savedphone.startsWith("+213")){
                                            a = "0" + savedphone.substring(4);
                                            System.out.println("" + a);
                                        }else{
                                            System.out.println("" + savedphone);
                                            a = savedphone;
                                        }
                                        //savedphone = "0" + savedphone.substring(0, 3);
                                        if (BuildConfig.DEBUG) {
                                            Log.e(TAG, "saved phone apres response : " + a);
                                        }

                                        editTelephone.setText(a);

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








    public void deploy_saved_contact(){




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
                        new AlertDialog.Builder(contactActivity)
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
                        new AlertDialog.Builder(contactActivity)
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
                        new AlertDialog.Builder(contactActivity)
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
                        new AlertDialog.Builder(contactActivity)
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







    public void swift_animation(){
        animationTele();
    }





    public void animationTele(){

        Button envoi = (Button) findViewById(R.id.contact_button_envoi);

        ConstraintLayout telephone_layout = (ConstraintLayout) findViewById(R.id.contact_telephone_layout);

        Animation animation = AnimationUtils.loadAnimation(this, R.anim.swift_layout_left);

        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }
            @Override
            public void onAnimationEnd(Animation animation) {
                telephone_layout.setVisibility(View.GONE);
                envoi.setVisibility(View.GONE);
                animationCode();
            }
            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        telephone_layout.startAnimation(animation);

    }






    public void animationCode(){

        //Button buttoncode = (Button) findViewById(R.id.contact_button_code);

        ConstraintLayout code_layout = (ConstraintLayout) findViewById(R.id.contact_code_layout);
        //Button codeButton = (Button) findViewById(R.id.contact_button_code);

        //codeButton.setVisibility(View.VISIBLE);



        Animation animationCode = AnimationUtils.loadAnimation(this, R.anim.swift_layout_from_right);

        code_layout.setVisibility(View.VISIBLE);

        code_layout.startAnimation(animationCode);

        animationCode.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {

            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

    }






/*

    public void sendsms(){

        if(!telephoneValide){
            new AlertDialog.Builder(this)
                    .setMessage("Numéro de mobil non valide!")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface arg0, int arg1) {

                        }//end onClick()
                    }).create().show();
            return;
        }

        FrameLayout progress = (FrameLayout) findViewById(R.id.contactProgressBar);
        progress.setVisibility(View.VISIBLE);

        Random random = new Random();
        codeConfirmation = random.nextInt(899999 + 100000+1)+100000;

        String token = "";
        String etablissement = "";
        String telephone = editTelephone.getText().toString();
        telephone = telephone.trim();
        mobilNumber = "+213" + telephone.substring(1);
        if (BuildConfig.DEBUG) {
            Log.e(TAG, "contact number : " + mobilNumber);
        }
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
                .addFormDataPart("sender", "ELKOFFA")
                .addFormDataPart("mobile", mobilNumber)
                .addFormDataPart("content", "Votre code de confirmation : " + codeConfirmation)
                .build();


        Request request = new Request.Builder()
                .url("https://api.releans.com/v2/message")
                .post(requestBody)
                .addHeader("Authorization", "Bearer 15f55b118a086818ca0dea3351d7b248")
                .build();


        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "telephone : " + editTelephone.getText().toString());
            Log.e("ClientHTTPrequest", "telephone replaced : " + mobilNumber);
            Log.e("ClientHTTPrequest", "random number : " + codeConfirmation);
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

                                    if(object.has("dlr_status")){

                                        if(object.getString("dlr_status").equals("sent")) {

                                            swift_animation();

                                        }

                                    }

                                    progress.setVisibility(View.GONE);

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

*/





    public  void pendingNumber(){


        String token = "";
        String pseudo = "";
        //String etablissement = "";
        String telephone = editTelephone.getText().toString();
        telephone = telephone.trim();
        mobilNumber = "+213" + telephone.substring(1);

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getFirToken();
            pseudo = profileDataBase.getProfileData().getString("Pseudo");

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
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("token", token)
                .addFormDataPart("sender", mobilNumber)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_pending_number")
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
                                    if (object.getBoolean("success")) {
                                        swift_animation();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                        });

                    }
                });

            }
        }).start();



                    }









    public void checkConfirmationCode(){

        //EditText code = (EditText) findViewById(R.id.contatc_code);

        //String actuelCode = code.getText().toString();
/*
        if(actuelCode.length() == 0){

            new AlertDialog.Builder(this)
                    .setMessage("Code de confirmation obligatoire!")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface arg0, int arg1) {
                            code.setFocusable(true);
                        }//end onClick()
                    }).create().show();
        }

        if(!actuelCode.equals(String.valueOf(codeConfirmation))){
            new AlertDialog.Builder(this)
                    .setMessage("Erreure du code de conformation!")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface arg0, int arg1) {
                            code.setText("");
                            code.setFocusable(true);
                        }//end onClick()
                    }).create().show();
        }else{
*/
            sendToServer();

       // }

    }









    public void sendToServer(){

        FrameLayout progress = (FrameLayout) findViewById(R.id.contactProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";

        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");
            etablissement = etablissementObject.getString("Etablissement");

            JSONObject profileclient = new JSONObject();
            profileclient.put("Pseudo", profileDataBase.getProfileData().getString("Pseudo"));
            profileclient.put("Telephone", mobilNumber);
            profileclient.put("PhotoProfile", profileDataBase.getProfileData().getString("Photo"));
            profileclient.put("MyDate", currentDate);


        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();


        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("etablissement", etablissement)
                .addFormDataPart("client", profileclient.toString())
                .addFormDataPart("token", token)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_valider_numero_telephone")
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


                                    //if(object.getInt("ok") == 1) {
                                    if(object.getInt("matchedCount") == 1) {

                                        new AlertDialog.Builder(contactActivity)
                                                .setMessage("Contact enregistrer!")
                                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface arg0, int arg1) {

                                                        Intent validation = new Intent(getApplicationContext(), ValidationActivity.class);
                                                        validation.putExtra("etablissement", etablissementObject.toString());
                                                        startActivity(validation);
                                                        finish();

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

        } catch (JSONException e) {
            e.getMessage();
        }
    }








}

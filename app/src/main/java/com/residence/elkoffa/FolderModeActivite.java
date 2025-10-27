package com.residence.elkoffa;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.datatransport.runtime.BuildConfig;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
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

public class FolderModeActivite extends AppCompatActivity {

    private static final String TAG = FolderModeActivite.class.getSimpleName();
    private Button valider;
    private TextView nom;
    private TextView content;
    private ImageView image;
    private TextView prix;
    private TextView taille;
    private JSONObject object;
    private Bitmap myBitmap;// = null;
    private Bitmap principalBitmap;
    private Button retour;
    private static final String DEFAULTIMAGE = "/default_image.png";
    private JSONObject etablissementObject;

    private LinearLayout couleursLayout;
    private LinearLayout taillesLayout;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.folder_mode_activite);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        image = (ImageView) findViewById(R.id.image_produit);
        valider = (Button) findViewById(R.id.valider_produit);
        prix = (TextView) findViewById(R.id.prix_paroduit);
        content = (TextView) findViewById(R.id.content_produit);
        nom = (TextView) findViewById(R.id.nom_produit);
        taille = (TextView) findViewById(R.id.taille_produit);
        retour = (Button) findViewById(R.id.retour_produit);

        couleursLayout = (LinearLayout) findViewById(R.id.couleurs_produit);
        taillesLayout = (LinearLayout) findViewById(R.id.tailles_produit);


/*
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
*/
        try{

            //etablissementObject = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("etablissement")));
            //Log.d(TAG,"etablissement : " + etablissementObject.toString());

            object = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("produit")));
            nom.setText(object.getString("Nom"));
            prix.setText(object.getString("Prix") + " Da");
            content.setText(object.getString("Contenu"));
            taille.setText(object.getString("Taille"));
            String photo = object.getString("Photo");
            String myphoto = photo.substring(1);

            //getimages(myphoto);

            new Thread(() -> {
                // do your stuff

                try {
                    Log.d(TAG, "path image principal : " + "https://elkoffa.com" + myphoto + DEFAULTIMAGE);
                    URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULTIMAGE);
                    principalBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());


                }catch (IOException e){
                    e.getMessage();
                }

                runOnUiThread(() -> {
                    // do onPostExecute stuff
                    if (BuildConfig.DEBUG) {
                        Log.e(TAG, "image principal server response : ");
                    }

                    //ScrollView scrollView = (ScrollView) findViewById(R.id.folder_scroll);
                    //scrollView.getLayoutParams().height = myBitmap.getHeight();
                    image.setImageBitmap(principalBitmap);
                    //Log.d(TAG, "path image principal : " + );

                });
            }).start();
                        getimages(myphoto);
                    }catch (JSONException e){
                        e.getMessage();
                    }
/*
                }
            });
            */

        valider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //try {
                Intent result = new Intent();
                result.putExtra("produit", object.toString());
                setResult(RESULT_OK, result);
                finish();
                //}catch (JSONException e){
                //    e.getMessage();
                //}

            }
        });

        retour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent result = new Intent();
                result.putExtra("produit", object.toString());
                setResult(RESULT_CANCELED, result);
                finish();
            }
        });


        getCouleursTailles();


    }






    void getimages(String photo){

        myBitmap = null;

        String etablissement = "";
        String token = "";
        String etablissementRef = "";
        String ident = "";
        //pageActuel = pageActuel++;

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");
            ident = profileDataBase.getProfileData().getString("Ident");


            etablissement =  object.getString("Etablissement");
            //bdd =  object.getString("Bdd");
            etablissementRef = object.getString("Ref");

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
                .addFormDataPart("ident", ident)
                .addFormDataPart("path", photo)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/get_images")
                .post(requestBody)
                .build();

        new Thread(new Runnable() {
            @Override
            public void run() {


                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NotNull Call call, IOException e) {
                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "failed to connect to server");
                        }
                        e.printStackTrace();
                    }

                    @Override
                    public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                        assert response.body() != null;
                        String myresponses = URLDecoder.decode(response.body().string(), "UTF-8");
                        final String myresponse = myresponses.replaceAll("%", "");

                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "server response : " + myresponse);
                        }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                try {

                                    //int[] image_ids = {R.id.image1, R.id.image2, R.id.image3, R.id.image4, R.id.image5};

                                    LinearLayout linearLayout = (LinearLayout) findViewById(R.id.folder_images_layout);

                                    linearLayout.removeAllViews();

                                    JSONArray array = new JSONArray(myresponse);

                                    for (int i = 0; i < array.length(); i++) {

                                        Log.e(TAG, "images : " + array.get(i).toString());

                                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                                RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);

                                        ImageView imageView = new ImageView(getApplicationContext());
                                        imageView.setAdjustViewBounds(true);
                                        imageView.setLayoutParams(params);

                                        final int x = i;

                                        Glide.with(getApplicationContext())
                                                .asBitmap()
                                                .load("https://elkoffa.com" + photo + "/" + array.get(x))
                                                .into(new CustomTarget<Bitmap>() {
                                                    @Override
                                                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                                        imageView.setImageBitmap(resource);
                                                    }

                                                    @Override
                                                    public void onLoadCleared(@Nullable Drawable placeholder) {

                                                    }

                                                });

                                        linearLayout.addView(imageView);
                                        imageView.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                Bitmap bm = ((BitmapDrawable)imageView.getDrawable()).getBitmap();
                                                image.setImageBitmap(bm);
                                            }
                                        });
/*
                                        new Thread(() -> {
                                            // do your stuff
                                            //Bitmap bitmap = null;

                                            try {

                                                URL myurl = new URL("https://elkoffa.com" + photo + "/" + array.get(x));
                                                Log.e(TAG, "image path : " + myurl);
                                                //myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());
                                                //final Bitmap bitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());
                                                //Bitmap.createScaledBitmap(bitmap, 400, 467, false);

                                            runOnUiThread(() -> {
                                                // do onPostExecute stuff
                                                if (com.google.android.datatransport.runtime.BuildConfig.DEBUG) {
                                                    Log.e(TAG, "server response : ");
                                                }

                                                //ImageView imageView = (ImageView) findViewById(image_ids[x]);
                                                //imageView.setImageBitmap(myBitmap);
                                                //imageView.setImageBitmap(bitmap);
                                                //imageView.setVisibility(View.VISIBLE);
                                                linearLayout.addView(imageView);
                                                imageView.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        Bitmap bm = ((BitmapDrawable)imageView.getDrawable()).getBitmap();
                                                        image.setImageBitmap(bm);
                                                    }
                                                });

                                            });
                                            //getCouleursTailles();
                                            } catch (IOException | JSONException e) {
                                                e.getMessage();
                                            }

                                        }).start();
*/


                                    }

                                } catch (JSONException  e) {
                                    e.printStackTrace();
                                }

                                //getCouleursTailles();

                            }

                        });
                    }

                });

            }
        }).start();


    }









    void getCouleursTailles(){

        String etablissement = "";
        String token = "";
        String etablissementRef = "";
        String ident = "";
        //pageActuel = pageActuel++;
        String macouleur = "";
        String mataille = "";
        String choix_id = "";
        String taille_id = "";
        String bdd = "";

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");
            ident = profileDataBase.getProfileData().getString("Ident");


            //etablissement =  object.getString("Etablissement");
            bdd =  object.getString("Bdd");
            //etablissementRef = object.getString("Ref");

            macouleur = object.getString("Couleur_Choix");
            Log.d(TAG, "couleur : " + macouleur);
            mataille = object.getString("Taille_Choix");
            Log.d(TAG, "taille : "  + mataille);
            choix_id = object.getString("Choix_Id");
            Log.d(TAG, "taille_id : "  + taille_id);
            taille_id = object.getString("Taille_Id");
            Log.d(TAG, "couleur_id : "  + choix_id);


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
                .addFormDataPart("ident", ident)
                //.addFormDataPart("path", photo)
                .addFormDataPart("bdd", bdd)
                .addFormDataPart("couleur",macouleur)
                .addFormDataPart("taille",mataille)
                .addFormDataPart("choix_id",choix_id)
                .addFormDataPart("taille_id", taille_id)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android-produits-deux-choix")
                .post(requestBody)
                .build();



        new Thread(new Runnable() {
            @Override
            public void run() {


                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NotNull Call call, IOException e) {
                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "failed to connect to server");
                        }
                        e.printStackTrace();
                    }

                    @Override
                    public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                        assert response.body() != null;
                        String myresponses = URLDecoder.decode(response.body().string(), "UTF-8");
                        final String myresponse = myresponses.replaceAll("%", "");

                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "server response : " + myresponse);
                        }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                try {

                                    JSONObject myReault = new JSONObject(myresponse);

                                    JSONArray couleurs = myReault.getJSONArray("Couleur");

                                    JSONArray tailles = myReault.getJSONArray("Taille");

                                    Log.d(TAG, "couleurs : " + couleurs.toString());

                                    Log.d(TAG, "tailles : " + tailles.toString());

                                    for(int i = 0 ; i < couleurs.length() ; i++){

                                        LinearLayout.LayoutParams viewCouleur = new LinearLayout.LayoutParams(
                                                RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                                        viewCouleur.height = 50;
                                        viewCouleur.width = 50;
                                        viewCouleur.leftMargin = 15;
                                        //viewCouleur.addRule(RelativeLayout.CENTER_VERTICAL);
                                        //viewCouleur.addRule(RelativeLayout.CENTER_HORIZONTAL);

                                        View view = new View(getApplicationContext());
                                        view.setLayoutParams(viewCouleur);
                                        view.setBackgroundColor(Color.parseColor("#" + couleurs.getJSONObject(i).getString("Couleur")));
                                        final int ii = i;
                                        view.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                try {
                                                    changeCouleur(couleurs.getJSONObject(ii), tailles.getJSONArray(ii));
                                                }catch (JSONException e){
                                                    e.printStackTrace();
                                                }

                                            }
                                        });

                                        couleursLayout.addView(view);

                                    }

                                    for(int i = 0 ; i < tailles.getJSONArray(0).length() ; i ++){

                                        JSONObject object = tailles.getJSONArray(0).getJSONObject(i);
                                        LinearLayout.LayoutParams viewTaille = new LinearLayout.LayoutParams(
                                                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                        viewTaille.leftMargin = 15;

                                        TextView textView = new TextView(getApplicationContext());
                                        textView.setLayoutParams(viewTaille);
                                        textView.setText(object.getString("Taille"));

                                        textView.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                try {
                                                    prix.setText(object.getString("Prix"));
                                                    content.setText(object.getString("Contenu"));
                                                    nom.setText(object.getString("Nom"));
                                                    taille.setText(object.getString("Taille"));
                                                }catch (JSONException e){
                                                    e.printStackTrace();
                                                }
                                            }
                                        });

                                        final int version = Build.VERSION.SDK_INT;
                                        if (version >= 21) {
                                            textView.setBackground(getDrawable(R.drawable.text_view_rounded_corner));
                                        }else{
                                            textView.setBackgroundResource(R.drawable.text_view_rounded_corner);
                                        }

                                        taillesLayout.addView(textView);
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








    void changeCouleur(JSONObject myObject, JSONArray myArray){

        myBitmap = null;
        principalBitmap = null;
        taillesLayout.removeAllViews();

        try{

            nom.setText(myObject.getString("Nom"));
            prix.setText(myObject.getString("Prix") + " Da");
            content.setText(myObject.getString("Contenu"));
            String photo = myObject.getString("Photo");
            String myphoto = photo.substring(1);



            new Thread(() -> {
                // do your stuff
                try {
                    Log.d(TAG, "path image principal : " + "https://elkoffa.com" + myphoto + DEFAULTIMAGE);
                    URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULTIMAGE);
                    principalBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());
                    Bitmap.createScaledBitmap(principalBitmap, 400, 467, false);
                }catch (IOException e){
                    e.getMessage();
                }

                runOnUiThread(() -> {
                    // do onPostExecute stuff
                    if (BuildConfig.DEBUG) {
                        Log.e(TAG, "image principal server response : ");
                    }
                    image.setImageBitmap(principalBitmap);
                });
            }).start();

            getimages(myphoto);

        }catch (JSONException e){
            e.getMessage();
        }

        for(int i = 0 ; i < myArray.length() ; i++){

            try {

                JSONObject tailleObject = myArray.getJSONObject(i);
                LinearLayout.LayoutParams viewTaille = new LinearLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                viewTaille.leftMargin = 15;

                TextView textView = new TextView(getApplicationContext());
                textView.setLayoutParams(viewTaille);
                textView.setText(tailleObject.getString("Taille"));

                textView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            prix.setText(tailleObject.getString("Prix"));
                            content.setText(tailleObject.getString("Contenu"));
                            nom.setText(tailleObject.getString("Nom"));
                            taille.setText(tailleObject.getString("Taille"));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });


                final int version = Build.VERSION.SDK_INT;
                if (version >= 21) {
                    textView.setBackground(getDrawable(R.drawable.text_view_rounded_corner));
                } else {
                    textView.setBackgroundResource(R.drawable.text_view_rounded_corner);
                }

                taillesLayout.addView(textView);

            }catch (JSONException e){
                e.printStackTrace();
            }

        }

    }




}


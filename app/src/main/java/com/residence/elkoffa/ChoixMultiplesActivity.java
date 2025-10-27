package com.residence.elkoffa;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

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

public class ChoixMultiplesActivity extends AppCompatActivity {

    private static final String TAG = ChoixMultiplesActivity.class.getSimpleName();
    private int REQUEST_PRODUIT = 1001;
    private JSONObject object;
    private int widthPixels;
    private int heightPixels;
    Bitmap myBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choix_multiples_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        try {
            object = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("produit")));
        }catch (JSONException e){
             e.getMessage();
        }

        init_choix();

    }






    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == REQUEST_PRODUIT && resultCode == RESULT_OK && data!=null){

            try {
                JSONObject object = new JSONObject(Objects.requireNonNull(data.getStringExtra("produit")));
                if (BuildConfig.DEBUG) {
                    Log.e(TAG, "result from detail activity : " + object.toString());
                }
                Intent result = new Intent();
                result.putExtra("produit", object.toString());
                setResult(RESULT_OK, result);
                finish();
                //ajouterProduitDansLePanier(object);
            }catch (JSONException e){
                e.getMessage();
            }

        }else{
            Intent result = new Intent();
            //result.putExtra("produit", object.toString());
            setResult(RESULT_CANCELED, result);
            finish();
        }
        /*
        else if(requestCode == REQUEST_CHOIX && resultCode == RESULT_OK && data!=null){

            try {
                JSONObject object = new JSONObject(Objects.requireNonNull(data.getStringExtra("produit")));
                if (BuildConfig.DEBUG) {
                    Log.e(TAG, "result from detail activity : " + object.toString());
                }
                //ajouterProduitDansLePanier(object);

            }catch (JSONException e){
                e.getMessage();
            }

        }
        */


    }






    private void init_choix(){

        FrameLayout progress = (FrameLayout) findViewById(R.id.etablissementProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        String ref = "";
        String choix_id = "";
        String bdd = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = object.getString("etablissement");
            ref = object.getString("ref");
            choix_id = object.getString("Choix_Id");
            bdd = object.getString("bdd");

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
                .addFormDataPart("ref", ref)
                .addFormDataPart("choix_id", choix_id)
                .addFormDataPart("bdd", bdd)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_choix_multiples")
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

                                    JSONArray objectArray = new JSONArray(myresponse);

                                    afficherLesProduit(objectArray);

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








    private void afficherLesProduit(JSONArray produit){


        WindowManager w = (WindowManager) this
                .getSystemService(Context.WINDOW_SERVICE);

        assert w != null;
        Display d = w.getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        d.getMetrics(metrics);
        Point realSize = new Point();

        try {
            Display.class.getMethod("getRealSize", Point.class).invoke(d, realSize);
            widthPixels = realSize.x;
            heightPixels = realSize.y;
        }catch (Exception e){
            e.printStackTrace();
        }
        double wd = (double) widthPixels*30/100;
        int width = (int) wd;
        int imageWidth = width - 20;
        int imageHeight = (int) (imageWidth * 1.66);


        GridLayout _gridLayout = (GridLayout) findViewById(R.id.produits_view);

        _gridLayout.removeAllViews();


        int column = 0 ;
        int rows = 0 ;

        for(int i = 0 ; i < produit.length() ; i++) {

            if (rows == 3) {
                rows = 0;
                column++;
            }


            try {

                JSONObject object = produit.getJSONObject(i);

                if (!object.getString("Stock").equals("Out")) {
                    if (!object.getString("Produit").equals("Standard")) {

                        GridLayout.LayoutParams relativeView =
                                new GridLayout.LayoutParams(GridLayout.spec(column), GridLayout.spec(rows));
                        relativeView.width = width;
                        relativeView.height = width + 250;
                        //relativeView.setGravity(Gravity.TOP | Gravity.START);

                        RelativeLayout mainRelativeContainer = new RelativeLayout(this);
                        mainRelativeContainer.setLayoutParams(relativeView);
                        mainRelativeContainer.setClickable(false);
                        mainRelativeContainer.setFocusable(false);

                        RelativeLayout.LayoutParams mainContainerParameter =
                                new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT,
                                        RelativeLayout.LayoutParams.MATCH_PARENT);

                        LinearLayout mainContaierProduit = new LinearLayout(this);
                        mainContaierProduit.setOrientation(LinearLayout.VERTICAL);
                        //mainContaierProduit.setLayoutParams(relativeView);
                        mainContaierProduit.setLayoutParams(mainContainerParameter);
                        //mainContaierProduit.setId(object.getInt("Id"));
                        mainContaierProduit.setId(i);
                        mainContaierProduit.setClickable(false);
                        mainContaierProduit.setFocusable(false);
                        mainContaierProduit.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                try {
                                    if (object.getString("Stock").equals("Disponible")) {

                                        if (BuildConfig.DEBUG) {
                                            Log.e(TAG, "server on click : " + view.getId());
                                            Log.e(TAG, "produit : " + produit.getJSONObject(view.getId()).toString());
                                        }

                                        Intent produitIntent = new Intent(getApplicationContext(), DetailProduitActivity.class);
                                        produitIntent.putExtra("produit", produit.getJSONObject(view.getId()).toString());
                                        startActivityForResult(produitIntent, REQUEST_PRODUIT);

                                    }
                                } catch (JSONException e) {
                                    e.getMessage();
                                }
                            }
                        });

                        String photo = object.getString("Photo");
                        String myphoto = photo.substring(1);

                        RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        //LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);

                        imageParameter.width = imageWidth;
                        imageParameter.height = imageHeight;
                        imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);
                        imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                        ImageView imageProduit = new ImageView(this);
                        imageProduit.setId(View.generateViewId());
                        imageProduit.setLayoutParams(imageParameter);

                        rows++;

                        new Thread(() -> {
                            // do your stuff

                            try {

                                URL myurl = new URL("https://elkoffa.com" + myphoto);
                                myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                            } catch (IOException e) {
                                e.getMessage();
                            }
                            runOnUiThread(() -> {
                                // do onPostExecute stuff
                                if (BuildConfig.DEBUG) {
                                    Log.e("ClientHTTPrequest", "server response : ");
                                }
                                //imageProduit.setBackgroundResource(0);
                                imageProduit.setImageBitmap(myBitmap);
                            });
                        }).start();


                        RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        //LinearLayout.LayoutParams nameParameter = new LinearLayout.LayoutParams(
                        //        LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                        nameParameter.addRule(RelativeLayout.BELOW, imageProduit.getId());
                        nameParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                        if (BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "server response : " + object.getString("Detail"));
                        }

                        TextView nameText = new TextView(this);
                        nameText.setLayoutParams(nameParameter);
                        nameText.setId(View.generateViewId());
                        nameText.setSingleLine(true);
                        nameText.setText(object.getString("Nom"));


                        RelativeLayout.LayoutParams lesPrixlauoutParameter = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.MATCH_PARENT,
                                RelativeLayout.LayoutParams.WRAP_CONTENT);
                        //lesPrixlauoutParameter.

                        LinearLayout lesPrixLayout = new LinearLayout(this);
                        lesPrixLayout.setOrientation(LinearLayout.HORIZONTAL);
                        lesPrixLayout.setLayoutParams(lesPrixlauoutParameter);
                        lesPrixLayout.setWeightSum(2);


                        LinearLayout.LayoutParams promoPrixParameter = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        promoPrixParameter.width = 0;
                        promoPrixParameter.topMargin = 5;
                        //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                        //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                        promoPrixParameter.weight = 1;

                        TextView promoPrixText = new TextView(this);
                        promoPrixText.setLayoutParams(promoPrixParameter);
                        promoPrixText.setId(R.id.prixid);
                        promoPrixText.setText(object.getString("PrixPromo") + " Da");
                        promoPrixText.setGravity(Gravity.END);
                        promoPrixText.setTextSize(15);
                        promoPrixText.setTextColor(Color.RED);
                        promoPrixText.setVisibility(View.INVISIBLE);

                        lesPrixLayout.addView(promoPrixText);


                        LinearLayout.LayoutParams prixParameter = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        prixParameter.width = 0;
                        prixParameter.topMargin = 5;
                        //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                        //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                        prixParameter.weight = 1;

                        TextView prixText = new TextView(this);
                        prixText.setLayoutParams(prixParameter);
                        prixText.setId(R.id.prixid);
                        prixText.setText(object.getString("Prix") + " Da");
                        prixText.setGravity(Gravity.END);
                        prixText.setTextSize(15);
                        prixText.setTextColor(Color.RED);

                        lesPrixLayout.addView(prixText);


                        RelativeLayout.LayoutParams panierParameter = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        //panierParameter.width = 100width - 20;
                        //panierParameter.topMargin = 5;
                        panierParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                        panierParameter.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                        panierParameter.addRule(RelativeLayout.BELOW, R.id.prixid);

                        Button panierButton = new Button(this);
                        panierButton.setId(i);
                        panierButton.setLayoutParams(panierParameter);
                        panierButton.setText("Panier");
                        panierButton.setBackgroundColor(Color.GREEN);
                        panierButton.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {

                                try {
                                    if (object.getString("Stock").equals("Disponible")) {

                                        Intent result = new Intent();
                                        result.putExtra("produit", object.toString());
                                        setResult(RESULT_OK, result);
                                        finish();

                                    }
                                } catch (JSONException e) {
                                    e.getMessage();
                                }
                                //}
                            }
                        });


                        //Log.e("ClientHTTPrequest", "server response : " + object.getString("Stock"));

                        imageProduit.setPadding(0, 0, 0, 0);
                        mainContaierProduit.addView(imageProduit);

                        nameText.setPadding(0, 0, 0, 0);
                        mainContaierProduit.addView(nameText);

                        //prixText.setPadding(0, 0, 0, 0);
                        //mainContaierProduit.addView(prixText);
                        mainContaierProduit.addView(lesPrixLayout);

                        panierButton.setPadding(0, 0, 0, 0);
                        mainContaierProduit.addView(panierButton);

                        mainRelativeContainer.addView(mainContaierProduit);


                        if (object.getString("Promotion").equals("Oui")) {

                            prixText.setTextColor(getResources().getColor(R.color.quantum_grey));
                            prixText.setTextSize(12);
                            prixText.setPaintFlags(prixText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                            promoPrixText.setVisibility(View.VISIBLE);

                        }


                        if (object.getString("Stock").equals("Rupture")) {

                            RelativeLayout.LayoutParams ruptureParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                            ruptureParameter.addRule(RelativeLayout.ALIGN_PARENT_START);
                            ruptureParameter.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
                            ruptureParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                            RelativeLayout relativeLayout = new RelativeLayout(this);
                            relativeLayout.setLayoutParams(ruptureParameter);
                            relativeLayout.setBackgroundColor(getResources().getColor(R.color.whitetransparent));
                            relativeLayout.setClickable(false);
                            relativeLayout.setFocusable(false);
                            relativeLayout.setDuplicateParentStateEnabled(false);


                            RelativeLayout.LayoutParams ruptureText = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                            ruptureText.addRule(RelativeLayout.CENTER_VERTICAL);
                            ruptureText.addRule(RelativeLayout.CENTER_HORIZONTAL);


                            TextView textRupture = new TextView(this);
                            textRupture.setLayoutParams(ruptureText);
                            textRupture.setText("En Rupture");
                            textRupture.setGravity(Gravity.CENTER);
                            textRupture.setClickable(false);
                            textRupture.setFocusable(false);
                            textRupture.setDuplicateParentStateEnabled(false);
                            //textRupture.bringToFront();
                            //textRupture.setBackgroundColor(_context.getResources().getColor(R.color.whitetransparent));

                            relativeLayout.addView(textRupture);
                            relativeLayout.setPadding(0, 0, 0, 0);
                            mainRelativeContainer.addView(relativeLayout);

                        }


                        _gridLayout.addView(mainRelativeContainer);
                    }
                }


            } catch (JSONException e) {
                e.getMessage();
            }

        }




    }








}

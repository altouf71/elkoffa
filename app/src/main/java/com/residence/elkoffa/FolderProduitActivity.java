package com.residence.elkoffa;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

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

public class FolderProduitActivity  extends AppCompatActivity {

    private static final String TAG = FolderProduitActivity.class.getSimpleName();
    private Button valider;
    private TextView nom;
    private TextView content;
    private ImageView image;
    private TextView prix;
    private JSONObject object;
    private Bitmap myBitmap;// = null;
    private Button retour;
    private static final String DEFAULTIMAGE = "/default_image.jpg";





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.folder_produit_activity);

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
        retour = (Button) findViewById(R.id.retour_produit);

        try{
            object = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("produit")));
            nom.setText(object.getString("Nom"));
            prix.setText(object.getString("Prix") + " Da");
            content.setText(object.getString("Contenu"));
            String photo = object.getString("Photo");
            String myphoto = photo.substring(1);

            getimages(myphoto);

            new Thread(() -> {
                // do your stuff

                try {

                    URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULTIMAGE);
                    myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                }catch (IOException e){
                    e.getMessage();
                }

                runOnUiThread(() -> {
                            // do onPostExecute stuff
                            if (BuildConfig.DEBUG) {
                                Log.e(TAG, "server response : ");
                            }

                    ScrollView scrollView = (ScrollView) findViewById(R.id.folder_scroll);
                    scrollView.getLayoutParams().height = myBitmap.getHeight();
                    image.setImageBitmap(myBitmap);

                });
            }).start();

        }catch (JSONException e){
            e.getMessage();
        }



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


    }




    void getimages(String photo){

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

                                    int[] image_ids = {R.id.image1, R.id.image2, R.id.image3, R.id.image4, R.id.image5};

                                    LinearLayout linearLayout = (LinearLayout) findViewById(R.id.folder_images_layout);

                                    JSONArray array = new JSONArray(myresponse);

                                    for (int i = 0; i < array.length(); i++) {

                                /*
                                Glide.with(rowView)
                                        .load(url)
                                        .circleCrop()
                                        .placeholder(R.drawable.ic_user_profile)
                                        .into(holder.imageViewProfile
                                        );
                                        */
                                        Log.e(TAG, "images : " + array.get(i).toString());

                                        //AfficherFolderImages folderImages = new AfficherFolderImages(FolderProduitActivity.this, FolderProduitActivity.this, linearLayout);
                                        //folderImages.afficher(photo, array.get(i).toString(), i);

                                        final int x = i;

                                        ImageView imageView = (ImageView) findViewById(image_ids[x]);

                                new Thread(() -> {
                                    // do your stuff

                                    try {

                                        URL myurl = new URL("https://elkoffa.com" + photo + "/" + array.get(x));
                                        Log.e(TAG, "image path : " + myurl);
                                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                    } catch (IOException | JSONException e) {
                                        e.getMessage();
                                    }

                                    runOnUiThread(() -> {
                                        // do onPostExecute stuff
                                        if (com.google.android.datatransport.runtime.BuildConfig.DEBUG) {
                                            Log.e(TAG, "server response : ");
                                        }

                                        //ImageView imageView = (ImageView) findViewById(image_ids[x]);
                                        imageView.setImageBitmap(myBitmap);
                                        imageView.setVisibility(View.VISIBLE);
                                        imageView.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                Bitmap bm = ((BitmapDrawable)imageView.getDrawable()).getBitmap();
                                                image.setImageBitmap(bm);
                                            }
                                        });

                                    });
                                }).start();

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




}

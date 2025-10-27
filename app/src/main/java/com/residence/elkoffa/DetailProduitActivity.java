package com.residence.elkoffa;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public class DetailProduitActivity extends AppCompatActivity {

    private static final String TAG = DetailProduitActivity.class.getSimpleName();
    private Button valider;
    private TextView nom;
    private TextView content;
    private ImageView image;
    private TextView prix;
    private JSONObject object;
    private Bitmap myBitmap;// = null;
    private Button retour;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detail_produit_activity);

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

            new Thread(() -> {
                // do your stuff

                try {

                    URL myurl = new URL("https://elkoffa.com" + myphoto);
                    myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                }catch (IOException e){
                    e.getMessage();
                }
                EtablissementActivity.etablissementActivity.runOnUiThread(() -> {
                    // do onPostExecute stuff
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : ");
                    }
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

}

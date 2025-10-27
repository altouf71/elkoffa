package com.residence.elkoffa;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.datatransport.runtime.BuildConfig;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AfficherLesProduits {

    private static final String TAG = AfficherLesProduits.class.getSimpleName();
    private RelativeLayout _layout;
    private Context _context;
    private JSONArray _produits;
    private int widthPixels;
    private int heightPixels;
    private int width;
    private Bitmap myBitmap;
    private Activity _activity;
    private RelativeLayout mainRelativeContainer;
    private LinearLayout mainContaierProduit;
    private GridLayout _gridLayout;
    private TextView nameText;
    private TextView prixText;
    private int imageWidth;
    private int imageHeight;
    private OnPanierButtonClickListener panierButtonListener;
    private OnMainLayoutClickListener mainLayoutClickListener;
    private int REQUEST_PRODUIT = 1001;
    private int REQUEST_CHOIX = 1002;
    private static final String DEFAULT_IMAGE = "/default_image.png";
    private EtablissementActivity etablissementActivity;
    private String _etb_activity;
    private int widthSpecial;
    private int specialImageWidth;
    private int specialImageHeight;


    public void setOnButtonClickListener(OnPanierButtonClickListener listener){
        panierButtonListener = listener;
    }

    public  void setOnMainLayoutClickListener(OnMainLayoutClickListener listener){
        mainLayoutClickListener = listener;
    }


    public AfficherLesProduits(Activity activity, Context cntxt, RelativeLayout layout, JSONArray array) {
        _layout = layout;
        _context = cntxt;
        _produits = array;
        _activity = activity;
        WindowManager w = (WindowManager) _context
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
        double wd = (double) widthPixels*33/100;
        width = (int) wd;
    }




    public AfficherLesProduits(EtablissementActivity activity, Context cntxt, GridLayout gridv, JSONArray array, String etb_activity) {
        _gridLayout = gridv;
        _context = cntxt;
        _produits = array;
        etablissementActivity = activity;
        _etb_activity = etb_activity;

        WindowManager w = (WindowManager) _context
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
        width = (int) wd;
        widthSpecial = (int) widthPixels*48/100;
        imageWidth = width - 20;
        specialImageWidth = widthSpecial -20 ;
        specialImageHeight = (int) (specialImageWidth * 1.66);
        imageHeight = (int) (imageWidth * 1.66);

    }







    public void afficher(){

        _gridLayout.removeAllViews();

        int column = 0 ;
        int rows = 0 ;

        for(int i = 0 ; i < _produits.length() ; i++){

            //if( _etb_activity.equals("kabyle")  ||  _etb_activity.equals("Algeroise") || _etb_activity.equals( "Constantinoise") || _etb_activity.equals("styliste")){
                if(_etb_activity.equals("styliste")){
                if (rows == 2) {
                    rows = 0;
                    column++;
                }
                width = widthSpecial;
                imageWidth = specialImageWidth;
                imageHeight = specialImageHeight;
            }else{
                if (rows == 3) {
                    rows = 0;
                    column++;
                }
            }

            Log.d(TAG, "activite de etablissement : " + _etb_activity);

            try {

                JSONObject object = _produits.getJSONObject(i);

                if(!object.getString("Stock").equals("Out")) {
                    if(!object.getString("Produit").equals("Ensemble")) {

                        if (object.getString("Couleur_Choix").equals("Oui") && object.getString("Taille_Choix").equals("Oui")) {
                            if (object.getString("Id").equals(object.getString("Choix_Id")) && object.getString("Id").equals(object.getString("Taille_Id"))) {


                                GridLayout.LayoutParams relativeView =
                                        new GridLayout.LayoutParams(GridLayout.spec(column), GridLayout.spec(rows));

                                relativeView.width = width;
                                if(_etb_activity.equals("styliste")){
                                    relativeView.height = width + 350;
                                    if(i == _produits.length()){
                                        relativeView.height = width + 400;
                                    }
                                }else {
                                    relativeView.height = width + 250;
                                    if(i == _produits.length()){
                                        relativeView.height = width + 300;
                                    }
                                }
                                //relativeView.setGravity(Gravity.TOP | Gravity.START);

                                mainRelativeContainer = new RelativeLayout(_context);
                                mainRelativeContainer.setLayoutParams(relativeView);
                                mainRelativeContainer.setClickable(false);
                                mainRelativeContainer.setFocusable(false);

                                RelativeLayout.LayoutParams mainContainerParameter =
                                        new RelativeLayout.LayoutParams(
                                                RelativeLayout.LayoutParams.MATCH_PARENT,
                                                RelativeLayout.LayoutParams.MATCH_PARENT);

                                mainContaierProduit = new LinearLayout(_context);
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
                                                    Log.e(TAG, "produit : " + _produits.getJSONObject(view.getId()).toString());
                                                }

                                                mainLayoutClickListener.onMainLayoutClickListener(_produits.getJSONObject(view.getId()));

                                            }
                                        } catch (JSONException e) {
                                            e.getMessage();
                                        }
                                    }
                                });

                                String photo = object.getString("Photo");
                                String myphoto = photo.substring(1);

                                String[] splitPath = myphoto.split("\\.");

                                RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);

                                imageParameter.width = imageWidth;
                                imageParameter.height = imageHeight;
                                imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);
                                imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                                ImageView imageProduit = new ImageView(_context);
                                imageProduit.setId(View.generateViewId());
                                imageProduit.setLayoutParams(imageParameter);

                                rows++;

                                if(splitPath.length == 1){


                                    try {
                                        URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                        AploadImageProduit aploadImageProduit =
                                                new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                    }catch (IOException e) {
                                        e.getMessage();
                                    }
                           /*
                                //if (object.getString("Produit").equals("Detailed")) {

                                    new Thread(() -> {
                                        // do your stuff

                                        try {

                                            URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                            AploadImageProduit aploadImageProduit =
                                                    new AploadImageProduit(imageProduit,myurl,etablissementActivity);
                                            myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                            Log.d(TAG, "path : " + myphoto);

                                        } catch (IOException e) {
                                            e.getMessage();
                                        }
                                        etablissementActivity.runOnUiThread(() -> {
                                            // do onPostExecute stuff
                                            if (BuildConfig.DEBUG) {
                                                Log.e("ClientHTTPrequest", "server response : ");
                                            }
                                            //imageProduit.setBackgroundResource(0);
                                            imageProduit.setImageBitmap(myBitmap);
                                        });
                                    }).start();
*/
                                } else {

                                    //lesPhoto(myphoto);
                                    try {
                                        URL myurl = new URL("https://elkoffa.com" + myphoto);
                                        AploadImageProduit aploadImageProduit =
                                                new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                    }catch (IOException e) {
                                        e.getMessage();
                                    }
/*
                                    new Thread(() -> {
                                        // do your stuff

                                        try {

                                            URL myurl = new URL("https://elkoffa.com" + myphoto);
                                            myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                            Log.d(TAG, "path : " + myphoto);

                                        } catch (IOException e) {
                                            e.getMessage();
                                        }
                                        etablissementActivity.runOnUiThread(() -> {
                                            // do onPostExecute stuff
                                            if (BuildConfig.DEBUG) {
                                                Log.e("ClientHTTPrequest", "server response : ");
                                            }
                                            //imageProduit.setBackgroundResource(0);
                                            imageProduit.setImageBitmap(myBitmap);
                                        });
                                    }).start();
*/

                                }


                                RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //LinearLayout.LayoutParams nameParameter = new LinearLayout.LayoutParams(
                                //        LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                                nameParameter.addRule(RelativeLayout.BELOW, imageProduit.getId());
                                nameParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                                Log.e("ClientHTTPrequest", "server response : " + object.getString("Detail"));

                                nameText = new TextView(_context);
                                nameText.setLayoutParams(nameParameter);
                                nameText.setId(View.generateViewId());
                                nameText.setSingleLine(true);
                                nameText.setText(object.getString("Nom"));


                                RelativeLayout.LayoutParams lesPrixlauoutParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT,
                                        RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //lesPrixlauoutParameter.

                                LinearLayout lesPrixLayout = new LinearLayout(_context);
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

                                TextView promoPrixText = new TextView(_context);
                                promoPrixText.setLayoutParams(promoPrixParameter);
                                promoPrixText.setId(R.id.prixid);
                                promoPrixText.setText(object.getString("PrixPromo") + " Da");
                                promoPrixText.setGravity(Gravity.END);
                                promoPrixText.setTextSize(15);
                                promoPrixText.setTextColor(Color.RED);
                                promoPrixText.setVisibility(View.INVISIBLE);
                                promoPrixText.setSingleLine(true);

                                lesPrixLayout.addView(promoPrixText);

                                LinearLayout.LayoutParams prixParameter = new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                                prixParameter.width = 0;
                                prixParameter.topMargin = 5;
                                //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                                //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                prixParameter.weight = 1;

                                prixText = new TextView(_context);
                                prixText.setLayoutParams(prixParameter);
                                prixText.setId(R.id.prixid);
                                prixText.setText(object.getString("Prix") + " Da");
                                prixText.setGravity(Gravity.END);
                                prixText.setTextSize(15);
                                prixText.setTextColor(Color.RED);
                                prixText.setSingleLine(true);

                                lesPrixLayout.addView(prixText);


                                RelativeLayout.LayoutParams panierParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //panierParameter.width = 100width - 20;
                                //panierParameter.topMargin = 5;
                                panierParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                panierParameter.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                panierParameter.addRule(RelativeLayout.BELOW, R.id.prixid);

                                Button panierButton = new Button(_context);
                                panierButton.setId(i);
                                panierButton.setLayoutParams(panierParameter);
                                panierButton.setText("Panier");
                                panierButton.setBackgroundColor(Color.GREEN);
                                panierButton.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {

                                        try {
                                            if (object.getString("Stock").equals("Disponible")) {
                                                //if(object.getString("Produit").equals("Standard")) {
                                                panierButtonListener.onPanierButtonClickListener(_produits.getJSONObject(view.getId()));
                                                //}else {
                                                //Intent choix = new Intent(_context, ChoixMultiplesActivity.class);
                                                //choix.putExtra("produit", _produits.getJSONObject(view.getId()).toString());
                                                //_activity.startActivityForResult(choix, REQUEST_CHOIX);
                                                //}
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

                                    prixText.setTextColor(_context.getResources().getColor(R.color.quantum_grey));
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

                                    RelativeLayout relativeLayout = new RelativeLayout(_context);
                                    relativeLayout.setLayoutParams(ruptureParameter);
                                    relativeLayout.setBackgroundColor(_context.getResources().getColor(R.color.whitetransparent));
                                    relativeLayout.setClickable(false);
                                    relativeLayout.setFocusable(false);
                                    relativeLayout.setDuplicateParentStateEnabled(false);


                                    RelativeLayout.LayoutParams ruptureText = new RelativeLayout.LayoutParams(
                                            RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                                    ruptureText.addRule(RelativeLayout.CENTER_VERTICAL);
                                    ruptureText.addRule(RelativeLayout.CENTER_HORIZONTAL);


                                    TextView textRupture = new TextView(_context);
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

                        } else {

                            Log.d(TAG, "produit standard : ");

                            GridLayout.LayoutParams relativeView =
                                    new GridLayout.LayoutParams(GridLayout.spec(column), GridLayout.spec(rows));
                            relativeView.width = width;

                            if(_etb_activity.equals("styliste")){
                                relativeView.height = width + 350;
                            }else {
                                relativeView.height = width + 250;
                            }

                            //relativeView.height = width + 250;
                            //relativeView.setGravity(Gravity.TOP | Gravity.START);

                            mainRelativeContainer = new RelativeLayout(_context);
                            mainRelativeContainer.setLayoutParams(relativeView);
                            mainRelativeContainer.setClickable(false);
                            mainRelativeContainer.setFocusable(false);

                            RelativeLayout.LayoutParams mainContainerParameter =
                                    new RelativeLayout.LayoutParams(
                                            RelativeLayout.LayoutParams.MATCH_PARENT,
                                            RelativeLayout.LayoutParams.MATCH_PARENT);

                            mainContaierProduit = new LinearLayout(_context);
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
                                                Log.e(TAG, "produit : " + _produits.getJSONObject(view.getId()).toString());
                                            }

                                            mainLayoutClickListener.onMainLayoutClickListener(_produits.getJSONObject(view.getId()));

                                        }
                                    } catch (JSONException e) {
                                        e.getMessage();
                                    }
                                }
                            });

                            String photo = object.getString("Photo");
                            String myphoto = photo.substring(1);

                            String[] splitPath = myphoto.split("\\.");

                            Log.d(TAG, "longeur du path : " + splitPath.length);
                            Log.d(TAG, "path photo : " + photo);
                            Log.d(TAG, "path myphoto : " + myphoto);

                            RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);

                            imageParameter.width = imageWidth;
                            imageParameter.height = imageHeight;
                            imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);
                            imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                            ImageView imageProduit = new ImageView(_context);
                            imageProduit.setId(View.generateViewId());
                            imageProduit.setLayoutParams(imageParameter);

                            rows++;

                            if(splitPath.length == 1){

                            //if (object.getString("Produit").equals("Detailed")) {

                                Log.d(TAG, "path : " + myphoto);

                                try {
                                    URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                    AploadImageProduit aploadImageProduit =
                                            new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                }catch (IOException e) {
                                    e.getMessage();
                                }

/*
                                new Thread(() -> {
                                    // do your stuff

                                    try {

                                        URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                    } catch (IOException e) {
                                        e.getMessage();
                                    }
                                    etablissementActivity.runOnUiThread(() -> {
                                        // do onPostExecute stuff
                                        if (BuildConfig.DEBUG) {
                                            Log.e("ClientHTTPrequest", "server response : ");
                                        }
                                        //imageProduit.setBackgroundResource(0);
                                        imageProduit.setImageBitmap(myBitmap);
                                    });
                                }).start();
*/

                            } else {

                                //lesPhoto(myphoto);
                                try {
                                    URL myurl = new URL("https://elkoffa.com" + myphoto);
                                    AploadImageProduit aploadImageProduit =
                                            new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                }catch (IOException e) {
                                    e.getMessage();
                                }
/*
                                new Thread(() -> {
                                    // do your stuff

                                    try {

                                        URL myurl = new URL("https://elkoffa.com" + myphoto);
                                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                        Log.d(TAG, "path : " + myphoto);

                                    } catch (IOException e) {
                                        e.getMessage();
                                    }

                                    etablissementActivity.runOnUiThread(() -> {
                                        // do onPostExecute stuff
                                        if (BuildConfig.DEBUG) {
                                            Log.e("ClientHTTPrequest", "server response : ");
                                        }
                                        //imageProduit.setBackgroundResource(0);
                                        imageProduit.setImageBitmap(myBitmap);
                                    });
                                }).start();
*/

                            }


                            RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //LinearLayout.LayoutParams nameParameter = new LinearLayout.LayoutParams(
                            //        LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                            nameParameter.addRule(RelativeLayout.BELOW, imageProduit.getId());
                            nameParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                            Log.e("ClientHTTPrequest", "server response : " + object.getString("Detail"));

                            nameText = new TextView(_context);
                            nameText.setLayoutParams(nameParameter);
                            nameText.setId(View.generateViewId());
                            nameText.setSingleLine(true);
                            nameText.setText(object.getString("Nom"));


                            RelativeLayout.LayoutParams lesPrixlauoutParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT,
                                    RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //lesPrixlauoutParameter.

                            LinearLayout lesPrixLayout = new LinearLayout(_context);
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

                            TextView promoPrixText = new TextView(_context);
                            promoPrixText.setLayoutParams(promoPrixParameter);
                            promoPrixText.setId(R.id.prixid);
                            promoPrixText.setText(object.getString("PrixPromo") + " Da");
                            promoPrixText.setGravity(Gravity.END);
                            promoPrixText.setTextSize(15);
                            promoPrixText.setTextColor(Color.RED);
                            promoPrixText.setVisibility(View.INVISIBLE);
                            promoPrixText.setSingleLine(true);

                            lesPrixLayout.addView(promoPrixText);

                            LinearLayout.LayoutParams prixParameter = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            prixParameter.width = 0;
                            prixParameter.topMargin = 5;
                            //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                            //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            prixParameter.weight = 1;

                            prixText = new TextView(_context);
                            prixText.setLayoutParams(prixParameter);
                            prixText.setId(R.id.prixid);
                            prixText.setText(object.getString("Prix") + " Da");
                            prixText.setGravity(Gravity.END);
                            prixText.setTextSize(15);
                            prixText.setTextColor(Color.RED);
                            prixText.setSingleLine(true);

                            lesPrixLayout.addView(prixText);


                            RelativeLayout.LayoutParams panierParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //panierParameter.width = 100width - 20;
                            //panierParameter.topMargin = 5;
                            panierParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            panierParameter.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                            panierParameter.addRule(RelativeLayout.BELOW, R.id.prixid);

                            Button panierButton = new Button(_context);
                            panierButton.setId(i);
                            panierButton.setLayoutParams(panierParameter);
                            panierButton.setText("Panier");
                            panierButton.setBackgroundColor(Color.GREEN);
                            panierButton.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {

                                    try {
                                        if (object.getString("Stock").equals("Disponible")) {
                                            //if(object.getString("Produit").equals("Standard")) {
                                            panierButtonListener.onPanierButtonClickListener(_produits.getJSONObject(view.getId()));
                                            //}else {
                                            //Intent choix = new Intent(_context, ChoixMultiplesActivity.class);
                                            //choix.putExtra("produit", _produits.getJSONObject(view.getId()).toString());
                                            //_activity.startActivityForResult(choix, REQUEST_CHOIX);
                                            //}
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

                                prixText.setTextColor(_context.getResources().getColor(R.color.quantum_grey));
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

                                RelativeLayout relativeLayout = new RelativeLayout(_context);
                                relativeLayout.setLayoutParams(ruptureParameter);
                                relativeLayout.setBackgroundColor(_context.getResources().getColor(R.color.whitetransparent));
                                relativeLayout.setClickable(false);
                                relativeLayout.setFocusable(false);
                                relativeLayout.setDuplicateParentStateEnabled(false);


                                RelativeLayout.LayoutParams ruptureText = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                                ruptureText.addRule(RelativeLayout.CENTER_VERTICAL);
                                ruptureText.addRule(RelativeLayout.CENTER_HORIZONTAL);


                                TextView textRupture = new TextView(_context);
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
            }


            }catch (JSONException e){
                e.getMessage();
            }
        }
    }




















    public void ajouterPage(JSONArray plusProduits, int pageActuel){

        //_gridLayout.removeAllViews();
        //_gridLayout.getColumnCount();
        //int column =
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "coloummn count : " + _gridLayout.getColumnCount());
            Log.d(TAG, "rows coun : " + _gridLayout.getRowCount());
        }
        int rows = ( pageActuel * 8 ) + 1 ;
        int column = 0 ;

        for(int i = 0 ; i < plusProduits.length() ; i++){

            if(column == 3){
                column = 0 ;
                rows++;
            }


            try {

                JSONObject object = plusProduits.getJSONObject(i);

                if(!object.getString("Stock").equals("Out")) {
                    if(!object.getString("Produit").equals("Ensemble")){

                        if (object.getString("Couleur_Choix").equals("Oui") && object.getString("Taille_Choix").equals("Oui")) {
                            if (object.getString("Id").equals(object.getString("Choix_Id")) && object.getString("Id").equals(object.getString("Taille_Id"))) {




                                GridLayout.LayoutParams relativeView =
                                        //new GridLayout.LayoutParams(GridLayout.spec(column), GridLayout.spec(rows));
                                        new GridLayout.LayoutParams(GridLayout.spec(rows), GridLayout.spec(column) );

                                relativeView.width = width;
                                if(_etb_activity.equals("styliste")){
                                    relativeView.height = width + 350;
                                }else {
                                    relativeView.height = width + 250;
                                }
                                //relativeView.height = width + 250;
                                //relativeView.setGravity(Gravity.TOP | Gravity.START);

                                mainRelativeContainer = new RelativeLayout(_context);
                                mainRelativeContainer.setLayoutParams(relativeView);
                                mainRelativeContainer.setClickable(false);
                                mainRelativeContainer.setFocusable(false);

                                RelativeLayout.LayoutParams mainContainerParameter =
                                        new RelativeLayout.LayoutParams(
                                                RelativeLayout.LayoutParams.MATCH_PARENT,
                                                RelativeLayout.LayoutParams.MATCH_PARENT);

                                mainContaierProduit = new LinearLayout(_context);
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
                                                    Log.e(TAG, "produit : " + plusProduits.getJSONObject(view.getId()).toString());
                                                }

                                                mainLayoutClickListener.onMainLayoutClickListener(plusProduits.getJSONObject(view.getId()));

                                            }
                                        } catch (JSONException e) {
                                            e.getMessage();
                                        }
                                    }
                                });

                                String photo = object.getString("Photo");
                                String myphoto = photo.substring(1);

                                String[] splitPath = myphoto.split("\\.");

                                RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);

                                imageParameter.width = imageWidth;
                                imageParameter.height = imageHeight;
                                imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);
                                imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                                ImageView imageProduit = new ImageView(_context);
                                imageProduit.setId(View.generateViewId());
                                imageProduit.setLayoutParams(imageParameter);

                                column++;

                                if(splitPath.length == 1){
                                    //if(object.getString("Produit").equals("Detailed")) {

                                    try {
                                        URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                        AploadImageProduit aploadImageProduit =
                                                new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                    }catch (IOException e) {
                                        e.getMessage();
                                    }
/*
                                    new Thread(() -> {
                                        // do your stuff

                                        try {

                                            URL myurl = new URL("https://elkoffa.com" + myphoto + DEFAULT_IMAGE);
                                            myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                        } catch (IOException e) {
                                            e.getMessage();
                                        }
                                        etablissementActivity.runOnUiThread(() -> {

                                            // do onPostExecute stuff
                                            if (BuildConfig.DEBUG) {
                                                Log.e("ClientHTTPrequest", "server response : ");
                                            }
                                            //imageProduit.setBackgroundResource(0);
                                            imageProduit.setImageBitmap(myBitmap);
                                        });
                                    }).start();
*/
                                }else{

                                    try {
                                        URL myurl = new URL("https://elkoffa.com" + myphoto);
                                        AploadImageProduit aploadImageProduit =
                                                new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                    }catch (IOException e) {
                                        e.getMessage();
                                    }
/*
                                    new Thread(() -> {
                                        // do your stuff

                                        try {

                                            URL myurl = new URL("https://elkoffa.com" + myphoto);
                                            myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                        } catch (IOException e) {
                                            e.getMessage();
                                        }
                                        etablissementActivity.runOnUiThread(() -> {

                                            // do onPostExecute stuff
                                            if (BuildConfig.DEBUG) {
                                                Log.e("ClientHTTPrequest", "server response : ");
                                            }
                                            //imageProduit.setBackgroundResource(0);
                                            imageProduit.setImageBitmap(myBitmap);
                                        });
                                    }).start();
*/
                                }

                                RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //LinearLayout.LayoutParams nameParameter = new LinearLayout.LayoutParams(
                                //        LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                                nameParameter.addRule(RelativeLayout.BELOW, imageProduit.getId());
                                nameParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                                if (BuildConfig.DEBUG) {
                                    Log.e("ClientHTTPrequest", "server response : " + object.getString("Detail"));
                                }

                                nameText = new TextView(_context);
                                nameText.setLayoutParams(nameParameter);
                                nameText.setId(View.generateViewId());
                                nameText.setSingleLine(true);
                                nameText.setText(object.getString("Nom"));


                                RelativeLayout.LayoutParams lesPrixlauoutParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT,
                                        RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //lesPrixlauoutParameter.

                                LinearLayout lesPrixLayout = new LinearLayout(_context);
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

                                TextView promoPrixText = new TextView(_context);
                                promoPrixText.setLayoutParams(promoPrixParameter);
                                promoPrixText.setId(R.id.prixid);
                                promoPrixText.setText(object.getString("PrixPromo") + " Da");
                                promoPrixText.setGravity(Gravity.END);
                                promoPrixText.setTextSize(15);
                                promoPrixText.setTextColor(Color.RED);
                                promoPrixText.setVisibility(View.INVISIBLE);
                                promoPrixText.setSingleLine(true);

                                lesPrixLayout.addView(promoPrixText);

                                LinearLayout.LayoutParams prixParameter = new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                                prixParameter.width = 0;
                                prixParameter.topMargin = 5;
                                //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                                //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                prixParameter.weight = 1;

                                prixText = new TextView(_context);
                                prixText.setLayoutParams(prixParameter);
                                prixText.setId(R.id.prixid);
                                prixText.setText(object.getString("Prix") + " Da");
                                prixText.setGravity(Gravity.END);
                                prixText.setTextSize(15);
                                prixText.setTextColor(Color.RED);
                                prixText.setSingleLine(true);

                                lesPrixLayout.addView(prixText);


                                RelativeLayout.LayoutParams panierParameter = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                                //panierParameter.width = 100width - 20;
                                //panierParameter.topMargin = 5;
                                panierParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                panierParameter.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                panierParameter.addRule(RelativeLayout.BELOW, R.id.prixid);

                                Button panierButton = new Button(_context);
                                panierButton.setId(i);
                                panierButton.setLayoutParams(panierParameter);
                                panierButton.setText("Panier");
                                panierButton.setBackgroundColor(Color.GREEN);
                                panierButton.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {

                                        try {
                                            if (object.getString("Stock").equals("Disponible")) {
                                                //if(object.getString("Produit").equals("Standard")) {
                                                panierButtonListener.onPanierButtonClickListener(_produits.getJSONObject(view.getId()));
                                                //}else {
                                                //Intent choix = new Intent(_context, ChoixMultiplesActivity.class);
                                                //choix.putExtra("produit", _produits.getJSONObject(view.getId()).toString());
                                                //_activity.startActivityForResult(choix, REQUEST_CHOIX);
                                                //}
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

                                    prixText.setTextColor(_context.getResources().getColor(R.color.quantum_grey));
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

                                    RelativeLayout relativeLayout = new RelativeLayout(_context);
                                    relativeLayout.setLayoutParams(ruptureParameter);
                                    relativeLayout.setBackgroundColor(_context.getResources().getColor(R.color.whitetransparent));
                                    relativeLayout.setClickable(false);
                                    relativeLayout.setFocusable(false);
                                    relativeLayout.setDuplicateParentStateEnabled(false);


                                    RelativeLayout.LayoutParams ruptureText = new RelativeLayout.LayoutParams(
                                            RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                                    ruptureText.addRule(RelativeLayout.CENTER_VERTICAL);
                                    ruptureText.addRule(RelativeLayout.CENTER_HORIZONTAL);


                                    TextView textRupture = new TextView(_context);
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
                        }else {

                            GridLayout.LayoutParams relativeView =
                                    //new GridLayout.LayoutParams(GridLayout.spec(column), GridLayout.spec(rows));
                                    new GridLayout.LayoutParams(GridLayout.spec(rows), GridLayout.spec(column));

                            relativeView.width = width;
                            if (_etb_activity.equals("styliste")) {
                                relativeView.height = width + 350;
                            } else {
                                relativeView.height = width + 250;
                            }
                            //relativeView.height = width + 250;
                            //relativeView.setGravity(Gravity.TOP | Gravity.START);

                            mainRelativeContainer = new RelativeLayout(_context);
                            mainRelativeContainer.setLayoutParams(relativeView);
                            mainRelativeContainer.setClickable(false);
                            mainRelativeContainer.setFocusable(false);

                            RelativeLayout.LayoutParams mainContainerParameter =
                                    new RelativeLayout.LayoutParams(
                                            RelativeLayout.LayoutParams.MATCH_PARENT,
                                            RelativeLayout.LayoutParams.MATCH_PARENT);

                            mainContaierProduit = new LinearLayout(_context);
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
                                                Log.e(TAG, "produit : " + plusProduits.getJSONObject(view.getId()).toString());
                                            }

                                            mainLayoutClickListener.onMainLayoutClickListener(plusProduits.getJSONObject(view.getId()));

                                        }
                                    } catch (JSONException e) {
                                        e.getMessage();
                                    }
                                }
                            });

                            String photo = object.getString("Photo");
                            String myphoto = photo.substring(1);

                            String[] splitPath = myphoto.split("\\.");

                            RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);

                            imageParameter.width = imageWidth;
                            imageParameter.height = imageHeight;
                            imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);
                            imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);

                            ImageView imageProduit = new ImageView(_context);
                            imageProduit.setId(View.generateViewId());
                            imageProduit.setLayoutParams(imageParameter);

                            column++;

                            if (splitPath.length == 1) {
                                //if(object.getString("Produit").equals("Detailed")) {

                                try {
                                    URL myurl = new URL("https://elkoffa.com" + myphoto +  DEFAULT_IMAGE);
                                    AploadImageProduit aploadImageProduit =
                                            new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                }catch (IOException e) {
                                    e.getMessage();
                                }
/*
                                new Thread(() -> {
                                    // do your stuff

                                    try {

                                        URL myurl = new URL("https://elkoffa.com" + myphoto +  DEFAULT_IMAGE);
                                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                    } catch (IOException e) {
                                        e.getMessage();
                                    }
                                    etablissementActivity.runOnUiThread(() -> {

                                        // do onPostExecute stuff
                                        if (BuildConfig.DEBUG) {
                                            Log.e("ClientHTTPrequest", "server response : ");
                                        }
                                        //imageProduit.setBackgroundResource(0);
                                        imageProduit.setImageBitmap(myBitmap);
                                    });
                                }).start();
*/
                            } else {

                                try {
                                    URL myurl = new URL("https://elkoffa.com" + myphoto);
                                    AploadImageProduit aploadImageProduit =
                                            new AploadImageProduit(imageProduit, myurl, etablissementActivity);
                                }catch (IOException e) {
                                    e.getMessage();
                                }
                  /*
                                new Thread(() -> {
                                    // do your stuff

                                    try {

                                        URL myurl = new URL("https://elkoffa.com" + myphoto);
                                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                                    } catch (IOException e) {
                                        e.getMessage();
                                    }
                                    etablissementActivity.runOnUiThread(() -> {

                                        // do onPostExecute stuff
                                        if (BuildConfig.DEBUG) {
                                            Log.e("ClientHTTPrequest", "server response : ");
                                        }
                                        //imageProduit.setBackgroundResource(0);
                                        imageProduit.setImageBitmap(myBitmap);
                                    });
                                }).start();
*/
                            }

                            RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //LinearLayout.LayoutParams nameParameter = new LinearLayout.LayoutParams(
                            //        LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                            nameParameter.addRule(RelativeLayout.BELOW, imageProduit.getId());
                            nameParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

                            if (BuildConfig.DEBUG) {
                                Log.e("ClientHTTPrequest", "server response : " + object.getString("Detail"));
                            }

                            nameText = new TextView(_context);
                            nameText.setLayoutParams(nameParameter);
                            nameText.setId(View.generateViewId());
                            nameText.setSingleLine(true);
                            nameText.setText(object.getString("Nom"));


                            RelativeLayout.LayoutParams lesPrixlauoutParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.MATCH_PARENT,
                                    RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //lesPrixlauoutParameter.

                            LinearLayout lesPrixLayout = new LinearLayout(_context);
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

                            TextView promoPrixText = new TextView(_context);
                            promoPrixText.setLayoutParams(promoPrixParameter);
                            promoPrixText.setId(R.id.prixid);
                            promoPrixText.setText(object.getString("PrixPromo") + " Da");
                            promoPrixText.setGravity(Gravity.END);
                            promoPrixText.setTextSize(15);
                            promoPrixText.setTextColor(Color.RED);
                            promoPrixText.setVisibility(View.INVISIBLE);
                            promoPrixText.setSingleLine(true);

                            lesPrixLayout.addView(promoPrixText);

                            LinearLayout.LayoutParams prixParameter = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            prixParameter.width = 0;
                            prixParameter.topMargin = 5;
                            //prixParameter.addRule(RelativeLayout.BELOW, nameText.getId());
                            //prixParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            prixParameter.weight = 1;

                            prixText = new TextView(_context);
                            prixText.setLayoutParams(prixParameter);
                            prixText.setId(R.id.prixid);
                            prixText.setText(object.getString("Prix") + " Da");
                            prixText.setGravity(Gravity.END);
                            prixText.setTextSize(15);
                            prixText.setTextColor(Color.RED);
                            prixText.setSingleLine(true);

                            lesPrixLayout.addView(prixText);


                            RelativeLayout.LayoutParams panierParameter = new RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                            //panierParameter.width = 100width - 20;
                            //panierParameter.topMargin = 5;
                            panierParameter.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            panierParameter.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                            panierParameter.addRule(RelativeLayout.BELOW, R.id.prixid);

                            Button panierButton = new Button(_context);
                            panierButton.setId(i);
                            panierButton.setLayoutParams(panierParameter);
                            panierButton.setText("Panier");
                            panierButton.setBackgroundColor(Color.GREEN);
                            panierButton.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {

                                    try {
                                        if (object.getString("Stock").equals("Disponible")) {
                                            //if(object.getString("Produit").equals("Standard")) {
                                            panierButtonListener.onPanierButtonClickListener(_produits.getJSONObject(view.getId()));
                                            //}else {
                                            //Intent choix = new Intent(_context, ChoixMultiplesActivity.class);
                                            //choix.putExtra("produit", _produits.getJSONObject(view.getId()).toString());
                                            //_activity.startActivityForResult(choix, REQUEST_CHOIX);
                                            //}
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

                            lesPrixLayout.setPadding(0, 0, 0, 0);
                            //mainContaierProduit.addView(prixText);
                            mainContaierProduit.addView(lesPrixLayout);

                            panierButton.setPadding(0, 0, 0, 0);
                            mainContaierProduit.addView(panierButton);

                            mainRelativeContainer.addView(mainContaierProduit);


                            if (object.getString("Promotion").equals("Oui")) {

                                prixText.setTextColor(_context.getResources().getColor(R.color.quantum_grey));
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

                                RelativeLayout relativeLayout = new RelativeLayout(_context);
                                relativeLayout.setLayoutParams(ruptureParameter);
                                relativeLayout.setBackgroundColor(_context.getResources().getColor(R.color.whitetransparent));
                                relativeLayout.setClickable(false);
                                relativeLayout.setFocusable(false);
                                relativeLayout.setDuplicateParentStateEnabled(false);


                                RelativeLayout.LayoutParams ruptureText = new RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
                                ruptureText.addRule(RelativeLayout.CENTER_VERTICAL);
                                ruptureText.addRule(RelativeLayout.CENTER_HORIZONTAL);


                                TextView textRupture = new TextView(_context);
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
                }


            }catch (JSONException e){
                e.getMessage();
            }

            if(i == (plusProduits.length()-1)){

            }
        }
    }






void lesPhoto(String path) {


    String etablissement = "";
    String token = "";
    String etablissementRef = "";
    //pageActuel = pageActuel++;

    try {

        ProfileDataBase profileDataBase = new ProfileDataBase(_context);
        token = profileDataBase.getProfileData().getString("Token");

        //etablissement = object.getString("Etablissement");
        //bdd =  object.getString("Bdd");
        //etablissementRef = object.getString("Ref");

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
            .addFormDataPart("path", path)
            //.addFormDataPart("categorie", categorie)
            //.addFormDataPart("rayon", rayon)
            //.addFormDataPart("sous_rayon", sous_rayon)
            //.addFormDataPart("etablissement", etablissement)
            //.addFormDataPart("bdd", bdd)
            //.addFormDataPart("etablissementRef", etablissementRef)
            //.addFormDataPart("page", String.valueOf(pageActuel))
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
                        Log.e("ClientHTTPrequest", "failed to connect to server");
                    }
                    e.printStackTrace();
                }

                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                    assert response.body() != null;
                    String myresponse = URLDecoder.decode(response.body().string(), "UTF-8");
                    myresponse = myresponse.replaceAll("%", "");

                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : " + myresponse);
                    }


                }

            });

        }

    });


}





/*

    public class ImageAdapterGridView extends BaseAdapter {
        private Context mContext;
        private JSONArray mJsonArray;
        private ImageView mImageView;
        private TextView mnameText;
        private String myphoto;
        private RelativeLayout mRelativeLayout;
        private JSONObject object;

        public ImageAdapterGridView(Context c, JSONArray array) {
            mContext = c;
            mJsonArray = array;
        }

        public int getCount() {
            return mJsonArray.length();
        }

        public Object getItem(int position) {
            return null;
        }

        public long getItemId(int position) {
            return 0;
        }

        public View getView(int position, View convertView, ViewGroup parent) {
            //RelativeLayout relativeLayout;
            //ImageView imageView = null;
            //TextView nameText ;
            int height = width + 150;
            //JSONObject object = null;


            try {
                object = mJsonArray.getJSONObject(position);
                String photo = object.getString("Photo");
                myphoto = photo.substring(1);
            }catch (JSONException e){
                e.getMessage();
            }

            if (convertView == null) {
                mRelativeLayout = new RelativeLayout(mContext);
                mRelativeLayout.setLayoutParams(new GridView.LayoutParams(width, height));
                mRelativeLayout.setPadding(16, 16, 16, 16);


                RelativeLayout.LayoutParams imageParameter = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT,RelativeLayout.LayoutParams.WRAP_CONTENT);
                imageParameter.width = width - 20;
                imageParameter.height = width;
                //imageParameter.width = 50;
                //imageParameter.height = 50;
                imageParameter.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                imageParameter.addRule(RelativeLayout.CENTER_HORIZONTAL);

                mImageView = new ImageView(mContext);
                mImageView.setId(R.id.imageid);
                mImageView.setLayoutParams(imageParameter);

                RelativeLayout.LayoutParams nameParameter = new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.MATCH_PARENT,RelativeLayout.LayoutParams.WRAP_CONTENT);
                nameParameter.addRule(RelativeLayout.BELOW, R.id.imageid);

                mnameText = new TextView(mContext);
                mnameText.setLayoutParams(nameParameter);
                mnameText.setId(R.id.nameid);
                mnameText.setSingleLine(true);





            } else {

                //mRelativeLayout = (RelativeLayout) convertView;
                mImageView = (ImageView) convertView;
            }
            try {
                Log.e("ClientHTTPrequest", "server response bourour : " + object.getString("Detail"));
            }catch (JSONException e){
                e.getMessage();
            }

            //nameText.setMaxLines(1);
            try {
                mnameText.setText(object.getString("Nom"));
            }catch (JSONException e){
                e.getMessage();
            }

            //mRelativeLayout.addView(mImageView);
            //mRelativeLayout.addView(mnameText);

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
                    Log.e("ClientHTTPrequest", "server response : ");
                    mImageView.setImageBitmap(myBitmap);
                });
            }).start();

            //return mRelativeLayout;
            return mImageView;
        }
    }

*/
}

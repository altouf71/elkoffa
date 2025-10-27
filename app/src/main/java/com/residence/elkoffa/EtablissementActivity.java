package com.residence.elkoffa;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.AnimationDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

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

//@RequiresApi(api = Build.VERSION_CODES.M)
public class EtablissementActivity extends AppCompatActivity implements View.OnTouchListener
                            //, ScrollView.OnScrollChangeListener
                            ,ViewTreeObserver.OnScrollChangedListener{

    private static final String TAG = EtablissementActivity.class.getSimpleName();
    private LinearLayout epicerie_salee;
    private LinearLayout epicerie_sucree;
    private LinearLayout surgeles;
    private LinearLayout nettoyages;
    private LinearLayout hygienne;
    private LinearLayout baute;
    private LinearLayout bebe;
    private LinearLayout maison;
    private LinearLayout mode;
    private LinearLayout artisanat;

    private LinearLayout bijouterie;
    private LinearLayout poterie;
    private LinearLayout couturier;
    private LinearLayout vannerie;
    private LinearLayout dinanderie;
    private LinearLayout ebenisterie;
    private LinearLayout tapisserie;
    private LinearLayout styliste;
    private LinearLayout kabyle;
    private LinearLayout algeroise;
    private LinearLayout constantinoise;

    private LinearLayout viandes;
    private LinearLayout boucherie;
    private LinearLayout volailles;
    private LinearLayout fruitsetlegumes;
    private LinearLayout bio;
    private LinearLayout miels;
    private LinearLayout dattes;
    private LinearLayout poissons;
    private LinearLayout patisserie;

    private LinearLayout pizza;
    private LinearLayout burgers;
    private LinearLayout sandwitch;
    private LinearLayout plats;
    private LinearLayout dessers;
    private LinearLayout boissons_food;


    private ScrollView categorie_epicerie;
    private LinearLayout categorie_epicerie_sucree;
    private LinearLayout categorie_surgeles;
    private ScrollView categorie_nettoyages;
    private ScrollView categorie_hygienne;
    private ScrollView categorie_baute;
    private LinearLayout categorie_bebe;
    private LinearLayout categorie_maison;
    private LinearLayout categorie_mode;
    private LinearLayout categorie_artisanat;

    private LinearLayout categorie_bijouterie;
    private LinearLayout categorie_poterie;
    private LinearLayout categorie_couturier;
    private LinearLayout categorie_vannerie;
    private LinearLayout categorie_dinanderie;
    private LinearLayout categorie_ebenisterie;
    private LinearLayout categorie_tapisserie;
    private LinearLayout categorie_styliste;
    private LinearLayout categorie_kabyle;
    private LinearLayout categorie_algeroise;
    private LinearLayout categorie_constantinoise;

    private LinearLayout categorie_viandes;
    private LinearLayout categorie_boucherie;
    private LinearLayout categorie_volailles;
    private LinearLayout categorie_fruitsetlegumes;
    private LinearLayout categorie_bio;

    private LinearLayout categorie_dattes;
    private LinearLayout categorie_miels;
    private LinearLayout categorie_poissons;

    private LinearLayout categorie_patisserie;

    private LinearLayout categorie_pizza;
    private LinearLayout categorie_plats;
    private LinearLayout categorie_boissons;
    private LinearLayout categorie_dessers;
    private LinearLayout categorie_sandwitch;
    private LinearLayout categorie_burgers;

    private ScrollView menu_categorie;
    private LinearLayout menu_rayon;
    private LinearLayout menu_sous_rayon;

    private TextView sucree_retour_categorie;
    private TextView surgeles_retour_categorie;
    private TextView nettoyages_retour_categorie;
    private TextView hygienne_retour_categorie;
    private TextView baute_retour_categorie;
    private TextView bebe_retour_categorie;
    private TextView maison_retour_categorie;
    private TextView mode_retour_categorie;
    private TextView artisanat_retour_categorie;

    private TextView bijouterie_retour_categorie;
    private TextView poterie_retour_categorie;
    private TextView couturier_retour_categorie;
    private TextView vannerie_retour_categorie;
    private TextView dinanderie_retour_categorie;
    private TextView ebenisterie_retour_categorie;
    private TextView tapisserie_retour_categorie;
    private TextView styliste_retour_categorie;

    private TextView viandes_retour_categorie;
    private TextView boucherie_retour_categorie;
    private TextView volailles_retour_categorie;
    private TextView fruitsetlegumes_retour_categorie;
    private TextView patisserie_retour_categorie;

    private TextView kabyle_retour_categorie;
    private TextView algeroise_retour_categorie;
    private TextView constantinoise_retour_categorie;

    private TextView dattes_retour_categorie;
    private TextView miels_retour_categorie;
    private TextView poissons_retour_categorie;

    private LinearLayout rayon_feculents;
    private LinearLayout rayon_cafe;
    private LinearLayout rayon_frais;
    private LinearLayout rayon_boissons;
    private LinearLayout rayon_salees;
    private LinearLayout rayon_huiles_sauces;

    private LinearLayout rayon_produits_patisserie;
    private LinearLayout rayon_cereals;
    private LinearLayout rayon_confiserie;

    private LinearLayout rayon_produits_nettoyants;
    private LinearLayout rayon_lessive;
    private LinearLayout rayon_vaisselle;
    private LinearLayout rayon_accessoires_menages;

    private LinearLayout rayon_hygienne_cheveux;
    private LinearLayout rayon_hygienne_corps;

    private LinearLayout rayon_baute_mains_pieds;
    private LinearLayout rayon_baute_visage;
    private LinearLayout rayon_baute_corps;
    private LinearLayout rayon_baute_cheveux;
    private LinearLayout rayon_baute_homme;

    private LinearLayout rayon_cuisine;

    private LinearLayout rayon_bijoux_boucles;
    private LinearLayout rayon_bijoux_coliers;
    private LinearLayout rayon_bijoux_parures;
    private LinearLayout rayon_bijoux_bracellets;
    private LinearLayout rayon_bijoux_bagues;

    private LinearLayout rayon_viandes_bovine;
    private LinearLayout rayon_viandes_ovine;
    private LinearLayout rayon_viandes_divers;

    private LinearLayout rayon_volailles_divers;

    private TextView feculents_retour_rayon;
    private TextView cafe_retour_rayon;
    private TextView frais_retour_rayon;
    private TextView boissons_retour_rayon;
    private TextView salees_retour_rayon;
    private TextView huiles_sauces_retour_rayon;

    private TextView produits_patisserie_retour_rayon;
    private TextView cereals_retour_rayon;
    private TextView confiserie_retour_rayon;

    private TextView produits_nettoyants_retour_rayon;



    private String categorie, rayon, sous_rayon;
    private JSONObject object;

    //private RelativeLayout produits_view;
    private ScrollView produits_scroll;
    private GridLayout produits_view;
    private LinearLayout menu_view;
    private Activity activity;

    private Bitmap profileBitmap = null;
    private boolean commande_status;
    private boolean magasin_status;
    private TextView menubar_horaire;
    private TextView menubar_panier_up;

    private JSONObject etablissementObject;

    private boolean premiereRecherche = false;

    private int REQUEST_PRODUIT = 1001;
    private int REQUEST_CHOIX = 1002;
    private String promotion;

    public static EtablissementActivity etablissementActivity;

    private ImageView suivi_icon;

    private boolean artisanat_shared_bdd;
    private boolean viandes_shared_bdd;
    private boolean fruitsetlegumes_shared_bdd;
    private boolean bio_shared_bdd;
    private boolean miels_shared_bdd;
    private boolean dattes_shared_bdd;
    private boolean poissons_shared_bdd;
    private String bdd;
    private int pageActuel;
    private int numPages;
    private AfficherLesProduits afficherLesProduits;
    private boolean prete = true ;


    // You can do the assignment inside onAttach or onCreate, i.e, before the activity is displayed
    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {

                    if(result.getResultCode() == RESULT_OK && result.getData()!=null){

                        try {
                            JSONObject object = new JSONObject(Objects.requireNonNull(result.getData().getStringExtra("produit")));
                            if (BuildConfig.DEBUG) {
                                Log.e(TAG, "result from detail activity : " + object.toString());
                            }
                            ajouterProduitDansLePanier(object);
                        }catch (JSONException e){
                            e.getMessage();
                        }
                    }else if(result.getResultCode() == RESULT_OK && result.getData()!=null){

                        try {
                            JSONObject object = new JSONObject(Objects.requireNonNull(result.getData().getStringExtra("produit")));
                            if (BuildConfig.DEBUG) {
                                Log.e(TAG, "result from detail activity : " + object.toString());
                            }
                            ajouterProduitDansLePanier(object);
                        }catch (JSONException e){
                            e.getMessage();
                        }

                    }
                }
            });




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.etablissement);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        //pageActuel = 0;

        etablissementActivity = this;

        activity = this;

        suivi_icon = (ImageView) findViewById(R.id.suivi_icon);

        menubar_horaire = (TextView) findViewById(R.id.menubar_horaire);

        menubar_panier_up = (TextView) findViewById(R.id.menubar_panier_up);

        epicerie_salee = (LinearLayout) findViewById(R.id.epicerie);
        epicerie_sucree = (LinearLayout) findViewById(R.id.epicerie_sucree);
        surgeles = (LinearLayout) findViewById(R.id.surgeles);
        nettoyages = (LinearLayout) findViewById(R.id.nettoyages);
        hygienne = (LinearLayout) findViewById(R.id.hygienne);
        baute = (LinearLayout) findViewById(R.id.baute);
        bebe = (LinearLayout) findViewById(R.id.bebe);
        maison = (LinearLayout) findViewById(R.id.maison);
        mode = (LinearLayout) findViewById(R.id.mode);
        artisanat = (LinearLayout) findViewById(R.id.artisanat);

        bijouterie = (LinearLayout) findViewById(R.id.bijouterie);
        poterie = (LinearLayout) findViewById(R.id.poterie);
        couturier = (LinearLayout) findViewById(R.id.coututrier);
        vannerie = (LinearLayout) findViewById(R.id.vannerie);
        dinanderie = (LinearLayout) findViewById(R.id.dinanderie);
        ebenisterie = (LinearLayout) findViewById(R.id.ebenisterie);
        tapisserie = (LinearLayout) findViewById(R.id.tapisserie);
        styliste = (LinearLayout) findViewById(R.id.styliste);
        kabyle = (LinearLayout) findViewById(R.id.kabyle);
        algeroise = (LinearLayout) findViewById(R.id.algeroise);
        constantinoise = (LinearLayout) findViewById(R.id.constantinoise);

        bio = (LinearLayout) findViewById(R.id.bio);
        poissons = (LinearLayout) findViewById(R.id.poissons);
        dattes = (LinearLayout) findViewById(R.id.dattes);
        miels = (LinearLayout) findViewById(R.id.miels);

        //viandes = (LinearLayout) findViewById(R.id.viandes);
        boucherie = (LinearLayout) findViewById(R.id.boucherie);
        volailles = (LinearLayout) findViewById(R.id.volailles);
        fruitsetlegumes = (LinearLayout) findViewById(R.id.fruits_et_legumes);
        patisserie = (LinearLayout) findViewById(R.id.patisserie);
        //patisserie = (LinearLayout) findViewById(R.id.patisserie);

        pizza = (LinearLayout) findViewById(R.id.pizza);
        burgers = (LinearLayout) findViewById(R.id.burgers);
        sandwitch = (LinearLayout) findViewById(R.id.sandwitch);
        plats = (LinearLayout) findViewById(R.id.plats);
        dessers = (LinearLayout) findViewById(R.id.dessers);
        boissons_food = (LinearLayout) findViewById(R.id.boissons_food);

        categorie_epicerie = (ScrollView) findViewById(R.id.categorie_epicerie);
        categorie_epicerie_sucree = (LinearLayout) findViewById(R.id.categorie_epicerie_sucree);
        categorie_surgeles = (LinearLayout) findViewById(R.id.categorie_surgeles);
        categorie_nettoyages = (ScrollView) findViewById(R.id.categorie_nettoyages);
        categorie_hygienne = (ScrollView) findViewById(R.id.categorie_hygienne);
        categorie_baute = (ScrollView) findViewById(R.id.categorie_baute);
        categorie_bebe = (LinearLayout) findViewById(R.id.categorie_bebe);
        categorie_maison = (LinearLayout) findViewById(R.id.categorie_maison);
        categorie_mode = (LinearLayout) findViewById(R.id.categorie_mode);
        categorie_artisanat = (LinearLayout) findViewById(R.id.categorie_atisanat);

        categorie_bijouterie = (LinearLayout) findViewById(R.id.categorie_bijouterie);
        categorie_poterie = (LinearLayout) findViewById(R.id.categorie_poterie);
        categorie_couturier = (LinearLayout) findViewById(R.id.categorie_couturier);
        categorie_vannerie = (LinearLayout) findViewById(R.id.categorie_vannerie);
        categorie_dinanderie = (LinearLayout) findViewById(R.id.categorie_dinanderie);
        categorie_ebenisterie = (LinearLayout) findViewById(R.id.categorie_ebenisterie);
        categorie_tapisserie = (LinearLayout) findViewById(R.id.categorie_tapisserie);
        categorie_styliste = (LinearLayout) findViewById(R.id.categorie_styliste);
        categorie_kabyle = (LinearLayout) findViewById(R.id.categorie_kabyle);
        categorie_algeroise = (LinearLayout) findViewById(R.id.categorie_algeroise);
        categorie_constantinoise = (LinearLayout) findViewById(R.id.categorie_constantinoise);

        categorie_viandes = (LinearLayout) findViewById(R.id.categorie_viandes);
        categorie_boucherie = (LinearLayout) findViewById(R.id.categorie_boucherie);
        categorie_volailles = (LinearLayout) findViewById(R.id.categorie_volailles);
        categorie_fruitsetlegumes = (LinearLayout) findViewById(R.id.categorie_fruitsetlegumes);
        categorie_bio = (LinearLayout) findViewById(R.id.categorie_bio);
        categorie_patisserie = (LinearLayout) findViewById(R.id.categorie_patisserie);

        categorie_dattes = (LinearLayout) findViewById(R.id.categorie_dattes);
        categorie_miels = (LinearLayout) findViewById(R.id.categorie_miels);
        categorie_poissons = (LinearLayout) findViewById(R.id.categorie_poissons);


        menu_categorie = (ScrollView) findViewById(R.id.menu_categorie);
        menu_rayon = (LinearLayout) findViewById(R.id.menu_rayon);
        menu_sous_rayon = (LinearLayout) findViewById(R.id.menu_sous_rayon);

        sucree_retour_categorie = (TextView) findViewById(R.id.sucree_retour_categorie);
        surgeles_retour_categorie = (TextView) findViewById(R.id.surgeles_retour_categorie);
        nettoyages_retour_categorie = (TextView) findViewById(R.id.nettoyages_retour_categorie);
        hygienne_retour_categorie = (TextView) findViewById(R.id.hygienne_retour_categorie);
        baute_retour_categorie = (TextView) findViewById(R.id.baute_retour_categorie);
        bebe_retour_categorie = (TextView) findViewById(R.id.bebe_retour_categorie);
        maison_retour_categorie = (TextView) findViewById(R.id.maison_retour_categorie);
        mode_retour_categorie = (TextView) findViewById(R.id.mode_retour_categorie);
        artisanat_retour_categorie = (TextView) findViewById(R.id.artisanat_retour_categorie);

        bijouterie_retour_categorie = (TextView) findViewById(R.id.bijouterie_retour_categorie);
        poterie_retour_categorie = (TextView) findViewById(R.id.poterie_retour_categorie);
        couturier_retour_categorie = (TextView) findViewById(R.id.couturier_retour_categorie);
        vannerie_retour_categorie = (TextView) findViewById(R.id.vannerie_retour_categorie);
        dinanderie_retour_categorie = (TextView) findViewById(R.id.dinanderie_retour_categorie);
        ebenisterie_retour_categorie = (TextView) findViewById(R.id.ebenisterie_retour_categorie);
        tapisserie_retour_categorie = (TextView) findViewById(R.id.tapisserie_retour_categorie);
        styliste_retour_categorie = (TextView) findViewById(R.id.styliste_retour_categorie);
        kabyle_retour_categorie = (TextView) findViewById(R.id.kabyle_retour_categorie);
        algeroise_retour_categorie = (TextView) findViewById(R.id.algeroise_retour_categorie);
        constantinoise_retour_categorie = (TextView) findViewById(R.id.constantinoise_retour_categorie);

        viandes_retour_categorie = (TextView) findViewById(R.id.viandes_retour_categorie);
        boucherie_retour_categorie = (TextView) findViewById(R.id.boucherie_retour_categorie);
        volailles_retour_categorie = (TextView) findViewById(R.id.volailles_retour_categorie);
        fruitsetlegumes_retour_categorie = (TextView) findViewById(R.id.fruitsetlegumes_retour_categorie);
        patisserie_retour_categorie = (TextView) findViewById(R.id.patisserie_retour_categorie);

        dattes_retour_categorie = (TextView) findViewById(R.id.dattes_retour_categorie);
        miels_retour_categorie = (TextView) findViewById(R.id.miels_retour_categorie);
        poissons_retour_categorie = (TextView) findViewById(R.id.poissons_retour_categorie);

        rayon_feculents = (LinearLayout) findViewById(R.id.rayon_feculents);
        rayon_cafe = (LinearLayout) findViewById(R.id.rayon_cafe);
        rayon_frais = (LinearLayout) findViewById(R.id.rayon_frais);
        rayon_boissons = (LinearLayout) findViewById(R.id.rayon_boissons);
        rayon_salees = (LinearLayout) findViewById(R.id.rayon_salees);
        rayon_huiles_sauces = (LinearLayout) findViewById(R.id.rayon_huiles_sauces);

        rayon_produits_patisserie = (LinearLayout) findViewById(R.id.rayon_produits_patisserie);
        rayon_cereals = (LinearLayout) findViewById(R.id.rayon_cereals);
        rayon_confiserie = (LinearLayout) findViewById(R.id.rayon_confiserie);

        rayon_produits_nettoyants = (LinearLayout) findViewById(R.id.rayon_produits_nettoyants);
        rayon_lessive = (LinearLayout) findViewById(R.id.rayon_lessive);
        rayon_vaisselle = (LinearLayout) findViewById(R.id.rayon_vaisselle);
        rayon_accessoires_menages = (LinearLayout) findViewById(R.id.rayon_accessoires_menages);

        rayon_hygienne_cheveux = (LinearLayout) findViewById(R.id.rayon_hygienne_cheveux);
        rayon_hygienne_corps = (LinearLayout) findViewById(R.id.rayon_hygienne_corps);

        rayon_baute_mains_pieds = (LinearLayout) findViewById(R.id.rayon_baute_mains_pieds);
        rayon_baute_visage = (LinearLayout) findViewById(R.id.rayon_baute_visage);
        rayon_baute_corps = (LinearLayout) findViewById(R.id.rayon_baute_corps);
        rayon_baute_homme = (LinearLayout) findViewById(R.id.rayon_baute_homme);
        rayon_baute_cheveux = (LinearLayout) findViewById(R.id.rayon_baute_cheveux);

        rayon_cuisine = (LinearLayout) findViewById(R.id.rayon_cuisine);

        feculents_retour_rayon = (TextView) findViewById(R.id.feculents_retour_rayon);
        cafe_retour_rayon = (TextView) findViewById(R.id.cafe_retour_rayon);
        frais_retour_rayon = (TextView) findViewById(R.id.feculents_retour_rayon);
        salees_retour_rayon = (TextView) findViewById(R.id.salees_retour_rayon);
        huiles_sauces_retour_rayon = (TextView) findViewById(R.id.huiles_sauces_retour_rayon);

        produits_patisserie_retour_rayon = (TextView) findViewById(R.id.produits_patisserie_retour_rayon);
        cereals_retour_rayon = (TextView) findViewById(R.id.cereals_retour_rayon);
        confiserie_retour_rayon = (TextView) findViewById(R.id.confiserie_retour_rayon);
        produits_nettoyants_retour_rayon = (TextView) findViewById(R.id.produits_nettoyants_retour_rayon);
/*
        rayon_bijoux_boucles = (LinearLayout) findViewById(R.id.rayon_baute_mains_pieds);
        rayon_bijoux_coliers = (LinearLayout) findViewById(R.id.rayon_baute_visage);
        rayon_bijoux_parures = (LinearLayout) findViewById(R.id.rayon_baute_corps);
        rayon_bijoux_bracellets = (LinearLayout) findViewById(R.id.rayon_baute_homme);
        rayon_bijoux_bagues = (LinearLayout) findViewById(R.id.rayon);
*/
        produits_scroll = (ScrollView) findViewById(R.id.produits_scroll);
        produits_view = (GridLayout) findViewById(R.id.produits_view);
        menu_view = (LinearLayout) findViewById(R.id.menu_view);

        String fromIntent = getIntent().getStringExtra("etablissement");

        if (BuildConfig.DEBUG) {
            Log.d("event", "etablissement : " + fromIntent);// always 0
        }

        try {
            etablissementObject = new JSONObject();
            object = new JSONObject(fromIntent);

            etablissementObject = object;
            //etablissementObject.put("etablissement", object.getString("Etablissement"));
            //etablissementObject.put("latitude", object.getDouble("Latitude"));
            //etablissementObject.put("longitude", object.getDouble("Longitude"));
            //etablissementObject.put("distance", object.getInt("Distance"));


        }catch (JSONException e){
            e.getMessage();
        }

        //ViewTreeObserver viewTreeObserver = null;
        //produits_scroll.setOnScrollChangeListener(this);
        produits_scroll.getViewTreeObserver().addOnScrollChangedListener(this);

            mettreEnPlaceEtablissement();
            //mettreEnPlaceSharedEtablissement();
            mettreEnPlaceProfile();
            setProfileImage();
            premierPost();

            ImageView plus_magasin = (ImageView) findViewById(R.id.imageview_plus_magasin);
            plus_magasin.bringToFront();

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
                ajouterProduitDansLePanier(object);
            }catch (JSONException e){
                e.getMessage();
            }
        }else if(requestCode == REQUEST_CHOIX && resultCode == RESULT_OK && data!=null){

            try {
                JSONObject object = new JSONObject(Objects.requireNonNull(data.getStringExtra("produit")));
                if (BuildConfig.DEBUG) {
                    Log.e(TAG, "result from detail activity : " + object.toString());
                }
                ajouterProduitDansLePanier(object);
            }catch (JSONException e){
                e.getMessage();
            }

        }


    }





    public void onClickButtonMenu(View v){
       // switch(v.getId()){

            //case R.id.menubar_home:
                if(v.getId() == R.id.menubar_home) {
                    Intent homeActivity = new Intent(this, MapsActivity.class);
                    startActivity(homeActivity);
                    finish();

                    //break;
                }

            //case R.id.menubar_menu:
                if(v.getId() == R.id.menubar_menu) {
                    if (menu_view.getVisibility() == View.VISIBLE)// || menu_categorie.getVisibility() == View.VISIBLE || menu_rayon.getVisibility() == View.VISIBLE || menu_sous_rayon.getVisibility() == View.VISIBLE)
                    {
                        menu_categorie.setVisibility(View.GONE);
                        menu_rayon.setVisibility(View.GONE);
                        menu_sous_rayon.setVisibility(View.GONE);
                        menu_view.setVisibility(View.GONE);
                        rinitMenu();
                    } else {
                        menu_categorie.setVisibility(View.VISIBLE);
                        menu_rayon.setVisibility(View.GONE);
                        menu_sous_rayon.setVisibility(View.GONE);
                        menu_view.setVisibility(View.VISIBLE);
                    }
                    //break;
                }

            //case R.id.menubar_panier:
                if(v.getId() == R.id.menubar_panier) {
                    Intent panierActivity = new Intent(this, PanierActivity.class);
                    panierActivity.putExtra("etablissement", etablissementObject.toString());
                    startActivity(panierActivity);

                    //break;
                }

            //case R.id.menubar_profile:
                if(v.getId() == R.id.menubar_profile) {
                    Intent profileActivity = new Intent(this, ProfileActivity.class);
                    startActivity(profileActivity);

                    //break;
                }

            //case R.id.menubar_horaire:
                if(v.getId() == R.id.menubar_horaire) {

                    //break;
                }


            //case R.id.suivi_icon:
                if(v.getId() == R.id.suivi_icon) {
                    Intent suivi = new Intent(this, SuiviActivity.class);
                    //Intent suivi = new Intent(this, TrakingCommandeActivity.class);
                    startActivity(suivi);


                    //break;
                }


            //case R.id.imageview_plus_magasin:
                if(v.getId() == R.id.imageview_plus_magasin) {
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "magasin plus a la liste");
                    }

                    String magasin = "";
                    try {
                        magasin = etablissementObject.getString("Etablissement");
                    } catch (JSONException e) {
                        e.getMessage();
                    }
                    new AlertDialog.Builder(etablissementActivity)
                            .setMessage("Ajouter cette Etablissement " + magasin + " sur vôtre liste des Magasins preferer!")
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface arg0, int arg1) {
                                    addEtablissement();
                                }//end onClick()
                            }).setNegativeButton("Annuler", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            }).create().show();

                    //break;
                }

        //}
    }






    private void rinitMenu(){

        categorie_epicerie.setVisibility(View.GONE);
        categorie_epicerie_sucree.setVisibility(View.GONE);
        categorie_surgeles.setVisibility(View.GONE);
        categorie_nettoyages.setVisibility(View.GONE);
        categorie_hygienne.setVisibility(View.GONE);
        categorie_baute.setVisibility(View.GONE);
        categorie_bebe.setVisibility(View.GONE);
        categorie_maison.setVisibility(View.GONE);
        categorie_mode.setVisibility(View.GONE);
        categorie_artisanat.setVisibility(View.GONE);

        categorie_bijouterie.setVisibility(View.GONE);
        categorie_poterie.setVisibility(View.GONE);
        categorie_couturier.setVisibility(View.GONE);
        categorie_vannerie.setVisibility(View.GONE);
        categorie_dinanderie.setVisibility(View.GONE);
        categorie_ebenisterie.setVisibility(View.GONE);
        categorie_tapisserie.setVisibility(View.GONE);
        categorie_styliste.setVisibility(View.GONE);
        categorie_kabyle.setVisibility(View.GONE);
        categorie_algeroise.setVisibility(View.GONE);
        categorie_constantinoise.setVisibility(View.GONE);

        categorie_viandes.setVisibility(View.GONE);
        categorie_boucherie.setVisibility(View.GONE);
        categorie_volailles.setVisibility(View.GONE);
        categorie_fruitsetlegumes.setVisibility(View.GONE);
        categorie_bio.setVisibility(View.GONE);
        categorie_patisserie.setVisibility(View.GONE);

        categorie_dattes.setVisibility(View.GONE);
        categorie_miels.setVisibility(View.GONE);
        categorie_poissons.setVisibility(View.GONE);


    }






    public void onClickImageAcceuil(View v){


    }









    public void premierPost(){

        //promotion = "Oui";
        //ProfileDataBase profileDataBase = new ProfileDataBase(this);
        try {
            bdd = object.getString("Bdd");
        }catch (JSONException e){
            e.getMessage();
        }
        categorie = "Promotion";
        rayon = "";
        sous_rayon = "";
        premiereRecherche = true;
        recherche_produits();

    }





    public void addEtablissement() {

        try {

        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        //String ref = "";
        String etablissement = "";
        String etablissementRef = "";
        String devanture = "";
        String telephone = "";
        String monactivity = "";
        String ident = "";
        String token = "";
        String etablissementPseudo = "";
        String etablissement_bdd = "";
        Double etablissement_lat = 0.0;
        Double etablissement_lng = 0.0;

            //token = profileDataBase.getProfileData().getString("Token");
            //ref = etablissementObject.getString("Ref");
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "etablissement object : " + etablissementObject.toString());
                Log.d(TAG, "profile object : " + profileDataBase.getProfileData().toString());
            }
            etablissement = etablissementObject.getString("Etablissement");
            etablissementPseudo = etablissementObject.getString("Pseudo");
            etablissementRef = etablissementObject.getString("Ref");
            etablissement_bdd = etablissementObject.getString("Bdd");
            etablissement_lat = etablissementObject.getDouble("Latitude");
            etablissement_lng = etablissementObject.getDouble("Longitude");
            telephone = etablissementObject.getString("Telephone");
            monactivity = etablissementObject.getString("Activite");
            devanture = etablissementObject.getString("Devanture");
            ident = profileDataBase.getProfileData().getString("Ident");
            token = profileDataBase.getProfileData().getString("Token");
            String pseudo = profileDataBase.getProfileData().getString("Pseudo");


        Log.d(TAG, "token : " + token);
        Log.d(TAG,"ident : " + ident);
        Log.d(TAG, "pseudo : " + pseudo);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();


        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("token", token)
                .addFormDataPart("pseudoRef", ident)
                .addFormDataPart("pseudo", pseudo)
                .addFormDataPart("etablissement", etablissement)
                .addFormDataPart("etablissementPseudo", etablissementPseudo)
                .addFormDataPart("etablissementRef", etablissementRef)
                .addFormDataPart("etablissementBdd", etablissement_bdd)
                .addFormDataPart("etablissementLat", String.valueOf(etablissement_lat))
                .addFormDataPart("etablissementLng", String.valueOf(etablissement_lng))
                .addFormDataPart("monactivity", monactivity)
                .addFormDataPart("devanture", devanture)
                .addFormDataPart("telephone", telephone)
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_add_etablissement")
                .post(requestBody)
                .build();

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
                        String myrespons = myresponse.replaceAll("%", "");

                        if (BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "server response : " + myrespons);
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                        try{
                            JSONObject resultObject = new JSONObject(myrespons);
                            if(resultObject.getBoolean("success")){
                                new AlertDialog.Builder(etablissementActivity)
                                        .setMessage("Etablissement enregistrer sur votre liste preferer")
                                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface arg0, int arg1) {

                                            }//end onClick()
                                        }).create().show();
                            }else{
                                new AlertDialog.Builder(etablissementActivity)
                                        .setMessage("Une erreure cest produite reessayer plutard.")
                                        .setNegativeButton("Fermer", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface arg0, int arg1) {

                                            }//end onClick()
                                        }).create().show();
                            }
                        }catch (JSONException e){
                            e.getMessage();
                        }

                            }
                        });
                    }

                });

           // }

        //});

        } catch (JSONException e) {
            e.getMessage();
        }
    }




    public void mettreEnPlaceProfile(){

        try {

            if (object.getString("Status").toString().equals("fermer")){

                menubar_horaire.setText(getString(R.string.magasin_fermer));
                menubar_horaire.setBackgroundColor(Color.RED);
                menubar_horaire.setTextColor(Color.WHITE);
                magasin_status = false;

            }else{

                menubar_horaire.setText(getString(R.string.magasin_ouvert));
                menubar_horaire.setBackgroundColor(Color.GREEN);
                menubar_horaire.setTextColor(Color.BLACK);
                magasin_status = true;

            }


        }catch (JSONException e){
            e.getMessage();
        }

    }





    public void setProfileImage(){

        new Thread(() -> {
            // do your stuff

            try {

                ProfileDataBase profileDataBase = new ProfileDataBase(this);
                //profileDataBase.getProfileData();

                URL myurl = new URL(profileDataBase.getProfileData().getString("Photo"));

                profileBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

            }catch (IOException | JSONException e){
                e.printStackTrace();
            }
            runOnUiThread(() -> {
                if(profileBitmap != null) {
                    // do onPostExecute stuff

                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : ");
                    }

                    ImageView menubar_profile = (ImageView) findViewById(R.id.menubar_profile);
                    menubar_profile.setImageBitmap(imageProfilInCircle(profileBitmap));
                }
            });
        }).start();
    }






    public Bitmap imageProfilInCircle(Bitmap mp){

        int width=125;
        int height=125;
        float scale;
        Bitmap circelBitmap = null;

        if(mp.getWidth() < mp.getHeight()){
            scale = (float) width/(float) mp.getWidth();
            height = Math.round(mp.getHeight()*scale);

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,height,false);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1,0,0,125,125);

            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setColor(color);


            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());

            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2,paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();




        }else if(mp.getWidth() > mp.getHeight()){

            scale = (float) 125/(float) mp.getHeight();
            width = Math.round(mp.getWidth()*scale);

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,125,false);
            int xposition = Math.round((width-125)/2);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1, xposition, 0, 125, 125);
            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
            paint.setAntiAlias(true);
            paint.setColor(color);

            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2,paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));

            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();

        }else{

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,height,false);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1,0,0,125,125);

            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
            paint.setAntiAlias(true);
            paint.setColor(color);
            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2,paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();

        }
        return circelBitmap;
    }








    public void mettreEnPlaceEtablissement(){

            try{
                if( object.getString("Epicerie_Salee").toString().equals("true"))
                    epicerie_salee.setVisibility(View.VISIBLE);
                    //imagepates.setVisibility(View.VISIBLE);
                if( object.getString("Epicerie_Sucree").toString().equals("true"))
                    epicerie_sucree.setVisibility(View.VISIBLE);
                    //imagesucree.setVisibility(View.VISIBLE);
                if( object.getString("Surgeles").toString().equals("true"))
                    surgeles.setVisibility(View.VISIBLE);

                if( object.getString("Nettoyages").toString().equals("true"))
                    nettoyages.setVisibility(View.VISIBLE);
                    //imagenettoyages.setVisibility(View.VISIBLE);
                if( object.getString("Hygienne").toString().equals("true"))
                    hygienne.setVisibility(View.VISIBLE);
                    //imagehygiene.setVisibility(View.VISIBLE);
                if( object.getString("Baute").toString().equals("true"))
                    baute.setVisibility(View.VISIBLE);
                    //imagebaute.setVisibility(View.VISIBLE);
                if( object.getString("Bebe").toString().equals("true"))
                    bebe.setVisibility(View.VISIBLE);

                if( object.getString("Maison").toString().equals("true"))
                    maison.setVisibility(View.VISIBLE);

                if( object.getString("Mode").toString().equals("true"))
                    mode.setVisibility(View.VISIBLE);
                    //imagemode.setVisibility(View.VISIBLE);
                if( object.getString("Artisanat").toString().equals("true"))
                    artisanat.setVisibility(View.VISIBLE);
                    //imageartisanat.setVisibility(View.VISIBLE);

                if( object.getString("Bijouterie").toString().equals("true"))
                    bijouterie.setVisibility(View.VISIBLE);

                if( object.getString("Poterie").toString().equals("true"))
                    poterie.setVisibility(View.VISIBLE);
                //imagenettoyages.setVisibility(View.VISIBLE);
                if( object.getString("Couturier").toString().equals("true"))
                    couturier.setVisibility(View.VISIBLE);
                //imagehygiene.setVisibility(View.VISIBLE);
                if( object.getString("Vannerie").toString().equals("true"))
                    vannerie.setVisibility(View.VISIBLE);
                //imagebaute.setVisibility(View.VISIBLE);
                if( object.getString("Dinanderie").toString().equals("true"))
                    dinanderie.setVisibility(View.VISIBLE);

                if( object.getString("Ebenisterie").toString().equals("true"))
                    ebenisterie.setVisibility(View.VISIBLE);

                if( object.getString("Tapisserie").toString().equals("true"))
                    tapisserie.setVisibility(View.VISIBLE);
                //imagemode.setVisibility(View.VISIBLE);
                if( object.getString("Styliste").toString().equals("true"))
                    styliste.setVisibility(View.VISIBLE);

                if( object.getString("Kabyle").toString().equals("true"))
                    kabyle.setVisibility(View.VISIBLE);

                if( object.getString("Algeroise").toString().equals("true"))
                    algeroise.setVisibility(View.VISIBLE);

                if( object.getString("Constantinoise").toString().equals("true"))
                    constantinoise.setVisibility(View.VISIBLE);

                if( object.getString("Bio").toString().equals("true"))
                    bio.setVisibility(View.VISIBLE);

                if( object.getString("Miels").toString().equals("true"))
                    miels.setVisibility(View.VISIBLE);

                if( object.getString("Dattes").toString().equals("true"))
                    dattes.setVisibility(View.VISIBLE);

                if( object.getString("Viandes").toString().equals("true"))
                    viandes.setVisibility(View.VISIBLE);
                if( object.getString("Boucherie").toString().equals("true"))
                    boucherie.setVisibility(View.VISIBLE);
                if( object.getString("Volailles").toString().equals("true"))
                    volailles.setVisibility(View.VISIBLE);
                    //imageboucherie.setVisibility(View.VISIBLE);
                if( object.getString("Poissons").toString().equals("true"))
                    poissons.setVisibility(View.VISIBLE);

                if( object.getString("FruitsEtLegumes").toString().equals("true"))
                    fruitsetlegumes.setVisibility(View.VISIBLE);
                    //imageafruitslegumes.setVisibility(View.VISIBLE);

                if( object.getString("Bio").toString().equals("true"))
                    bio.setVisibility(View.VISIBLE);
                //imageafruitslegumes.setVisibility(View.VISIBLE);

                if( object.getString("Patisserie").toString().equals("true"))
                    patisserie.setVisibility(View.VISIBLE);
                //imageafruitslegumes.setVisibility(View.VISIBLE);

                if( object.getString("Pizza").toString().equals("true"))
                    pizza.setVisibility(View.VISIBLE);

                if( object.getString("Burgers").toString().equals("true"))
                    burgers.setVisibility(View.VISIBLE);

                if( object.getString("Sandwitch").toString().equals("true"))
                    sandwitch.setVisibility(View.VISIBLE);

                if( object.getString("Plats").toString().equals("true"))
                    plats.setVisibility(View.VISIBLE);

                if( object.getString("Dessers").toString().equals("true"))
                    dessers.setVisibility(View.VISIBLE);

                if( object.getString("Boissons").toString().equals("true"))
                    boissons_food.setVisibility(View.VISIBLE);

            }catch (JSONException e){
                e.getMessage();
            }


    }







    public void lescategorie(View v) {

        categorie = "";
        rayon = "";
        sous_rayon = "";
        try {
            bdd = object.getString("Bdd");
        }catch (JSONException e){
            e.getMessage();
        }
        //if(v.getId())
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 100ms


        //switch (v.getId()) {

            //case R.id.promotion:
            if (v.getId() == R.id.promotion) {
                categorie = "Promotion";
                rayon = "";
                sous_rayon = "";
                recherche_produits();

                //break;
            }


            //case R.id.epicerie:
            if (v.getId() == R.id.epicerie) {
                Log.i(TAG, "button pressed epicerie ");
                categorie_epicerie.setVisibility(View.VISIBLE);
                menu_categorie.setVisibility(View.GONE);
                menu_rayon.setVisibility(View.VISIBLE);
                categorie = "Epicerie";
                //break;
            }

            //case R.id.epicerie_sucree:
            if (v.getId() == R.id.epicerie_sucree) {
                categorie_epicerie_sucree.setVisibility(View.VISIBLE);
                menu_categorie.setVisibility(View.GONE);
                menu_rayon.setVisibility(View.VISIBLE);
                categorie = "Epicerie-Sucree";
                //break;
            }

            //case R.id.surgeles:
            if (v.getId() == R.id.surgeles) {
                categorie_surgeles.setVisibility(View.VISIBLE);
                menu_categorie.setVisibility(View.GONE);
                menu_rayon.setVisibility(View.VISIBLE);
                categorie = "Surgeles";

                //break;
            }

            //case R.id.nettoyages:
                if(v.getId() == R.id.nettoyages) {
                    categorie_nettoyages.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Nettoyages";

                    //break;
                }

            //case R.id.hygienne:
            if (v.getId() == R.id.hygienne) {
                categorie_hygienne.setVisibility(View.VISIBLE);
                menu_categorie.setVisibility(View.GONE);
                menu_rayon.setVisibility(View.VISIBLE);
                categorie = "Hygienne";

                //break;
            }

            //case R.id.baute:
            if (v.getId() == R.id.baute) {
                categorie_baute.setVisibility(View.VISIBLE);
                menu_categorie.setVisibility(View.GONE);
                menu_rayon.setVisibility(View.VISIBLE);
                categorie = "Baute";

                //break;
            }

            //case R.id.bebe:
                if(v.getId() == R.id.bebe) {
                    categorie_bebe.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Bebe";

                    //break;
                }

            //case R.id.maison:
                if(v.getId() == R.id.maison) {
                    categorie_maison.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Maison";

                    //break;
                }

            //case R.id.mode:
                if(v.getId() == R.id.mode) {
                    categorie_mode.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Mode";

                    //break;
                }

            //case R.id.artisanat:
                if(v.getId() == R.id.artisanat) {
                    categorie_artisanat.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Artisanat";

                    //break;
                }


            //case R.id.bijouterie:
                if(v.getId() == R.id.bijouterie) {
                    categorie_bijouterie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Bijouterie";

                    //break;
                }

            //case R.id.poterie:
                if(v.getId() == R.id.poterie) {
                    categorie_poterie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Poterie";

                    //break;
                }

            //case R.id.coututrier:
                if(v.getId() == R.id.coututrier) {
                    categorie_couturier.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Couturier";

                    //break;
                }

            //case R.id.vannerie:
                if(v.getId() == R.id.vannerie) {
                    categorie_vannerie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Vannerie";

                    //break;
                }

            //case R.id.dinanderie:
                if(v.getId() == R.id.dinanderie) {
                    categorie_dinanderie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Dinanderie";

                    //break;
                }

            //case R.id.ebenisterie:
                if(v.getId() == R.id.ebenisterie) {
                    categorie_ebenisterie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Ebenisterie";

                    //break;
                }

            //case R.id.tapisserie:
                if(v.getId() == R.id.tapisserie) {
                    categorie_tapisserie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Tapisserie";

                    //break;
                }

            //case R.id.styliste:
                if(v.getId() == R.id.styliste) {
                    categorie_styliste.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Styliste";

                    //break;
                }


            //case R.id.kabyle:
                if(v.getId() == R.id.kabyle) {
                    categorie_kabyle.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Kabyle";

                    //break;
                }


            //case R.id.algeroise:
                if(v.getId() == R.id.algeroise) {
                    categorie_algeroise.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Algeroise";

                    //break;
                }



            //case R.id.constantinoise:
                if(v.getId() == R.id.constantinoise) {
                    categorie_constantinoise.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Constantinoise";

                    //break;
                }


            //case R.id.dattes:
                if(v.getId() == R.id.dattes) {
                    categorie_dattes.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Dattes";
                    //break;
                }

            //case R.id.miels:
                if(v.getId() == R.id.miels) {
                    categorie_miels.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Miels";
                    //break;
                }
/*
            case R.id.viandes:
                    categorie_viandes.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Viandes";

                break;
*/
            //case R.id.boucherie:
                if(v.getId() == R.id.boucherie) {
                    categorie_boucherie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Boucherie";

                    //break;
                }


            //case R.id.volailles
                if(v.getId() == R.id.volailles) {
                    categorie_volailles.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Volailles";
                    //break;
                }

            //case R.id.poissons:
                if(v.getId() == R.id.poissons) {
                    categorie_poissons.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Poissons";
                    //break;
                }

            //case R.id.fruits_et_legumes:
                if(v.getId() == R.id.fruits_et_legumes) {
                    categorie_fruitsetlegumes.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "fruitsetlegumes";
                    //break;
                }


            //case R.id.bio:
                if(v.getId() == R.id.bio) {
                    if (bio_shared_bdd) {
                        TextView bio_shared_textview = (TextView) findViewById(R.id.bio_shared_bdd);
                        bdd = bio_shared_textview.getText().toString();
                    }
                    categorie_bio.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Bio";
                    //break;
                }


            //case R.id.patisserie:
                if(v.getId() == R.id.patisserie) {
                    //if(bio_shared_bdd) {
                    //    TextView bio_shared_textview = (TextView) findViewById(R.id.bio_shared_bdd);
                    //    bdd = bio_shared_textview.getText().toString();
                    //}
                    categorie_patisserie.setVisibility(View.VISIBLE);
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Patisserie";
                    //break;
                }


            //case R.id.pizza:
                if(v.getId() == R.id.pizza) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Pizza";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }


            //case R.id.burgers:
                if(v.getId() == R.id.burgers) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Burgers";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }


            //case R.id.sandwitch:
                if(v.getId() == R.id.sandwitch) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Sandwitch";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }


            //case R.id.plats:
                if(v.getId() == R.id.plats) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Plats";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }


            //case R.id.dessers:
                if(v.getId() == R.id.dessers) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Dessers";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }


            //case R.id.boissons_food:
                if(v.getId() == R.id.boissons_food) {
                    menu_categorie.setVisibility(View.GONE);
                    //menu_rayon.setVisibility(View.VISIBLE);
                    categorie = "Boissons";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    //break;
                }

        //}

            }
        }, 500);


    }










    public void lesrayons(View v) {

        rayon = "";
        sous_rayon="";

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 100ms


        //switch (v.getId()) {



            /*-----------------------------------categorie epicerie----------------------------------*/

            //case R.id.epicerie_retour_categorie:
                if(v.getId() == R.id.epicerie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_epicerie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }


            //case R.id.tout_epicerie:
                if(v.getId() == R.id.tout_epicerie) {
                    categorie = "Epicerie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie.setVisibility(View.GONE);

                    //break;
                }

            //case R.id.feculents:
                if(v.getId() == R.id.feculents) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_feculents.setVisibility(View.VISIBLE);
                    rayon = "Feculents";
                    //break;
                }

            //case R.id.pains:
                if(v.getId() == R.id.pains) {
                    rayon = "Pains";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie.setVisibility(View.GONE);

                    //break;
                }

            //case R.id.cafe_the:
                if(v.getId() == R.id.cafe_the) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_cafe.setVisibility(View.VISIBLE);
                    rayon = "Cafe-The";

                    //break;
                }

           // case R.id.frais:
                if(v.getId() == R.id.frais) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_frais.setVisibility(View.VISIBLE);
                    rayon = "Frais";

                    //break;
                }

            //case R.id.boissons:
                if(v.getId() == R.id.boissons) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_boissons.setVisibility(View.VISIBLE);
                    rayon = "Boissons";

                   // break;
                }

            //case R.id.conserves:
                if(v.getId() == R.id.conserves) {
                    rayon = "Conserves";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie.setVisibility(View.GONE);

                    //break;
                }

            //case R.id.salees:
                if(v.getId() == R.id.salees) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_salees.setVisibility(View.VISIBLE);
                    rayon = "Salees";

                    //break;
                }

            //case R.id.sel:
                if(v.getId() == R.id.sel) {
                    rayon = "Sel";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie.setVisibility(View.GONE);
                   // break;
                }

            //case R.id.huiles_sauces:
                if(v.getId() == R.id.huiles_sauces) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_huiles_sauces.setVisibility(View.VISIBLE);
                    rayon = "Huiles-Sauces";

                    //break;
                }



/*---------------------------------------epicerie sucree-----------------------------------------*/



            //case R.id.sucree_retour_categorie:
                if(v.getId() == R.id.sucree_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_epicerie_sucree:
                if(v.getId() == R.id.tout_epicerie_sucree) {
                    categorie = "Epicerie-Sucree";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie_sucree.setVisibility(View.GONE);

                }

            //case R.id.produits_patisserie:
                if(v.getId() == R.id.produits_patisserie) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_produits_patisserie.setVisibility(View.VISIBLE);
                    rayon = "Produits-Patisserie";
                    //break;
                }

            //case R.id.cereals:
                if(v.getId() == R.id.cereals) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_cereals.setVisibility(View.VISIBLE);
                    rayon = "Cereals";
                    //break;
                }

            //case R.id.biscuits:
                if(v.getId() == R.id.biscuits) {
                    rayon = "Biscuits";
                    //rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.confiserie:
                if(v.getId() == R.id.confiserie) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_confiserie.setVisibility(View.VISIBLE);
                    rayon = "Confiserie";
                    //break;
                }

            //case R.id.confitures:
                if(v.getId() == R.id.confitures) {
                    rayon = "confitures";
                    //rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.pates_a_tartiner:
                if(v.getId() == R.id.pates_a_tartiner) {
                    rayon = "Pates-a-Tartiner";
                    //rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_epicerie_sucree.setVisibility(View.GONE);
                    //break;
                }




/*-------------------------------------surgeles------------------------------------------*/




            //case R.id.surgeles_retour_categorie:
                if(v.getId() == R.id.surgeles_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_surgeles.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_surgeles:
                if(v.getId() == R.id.tout_surgeles) {
                    categorie = "Surgeles";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_surgeles.setVisibility(View.GONE);

                    //break;
                }

            //case R.id.divers:
                if(v.getId() == R.id.divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_surgeles.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.glaces:
                if(v.getId() == R.id.glaces) {
                    rayon = "Glaces";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_surgeles.setVisibility(View.GONE);
                    //break;
                }



/*-------------------------------------nettoyages-------------------------------------*/



            //case R.id.nettoyages_retour_categorie:
                if(v.getId() == R.id.nettoyages_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_nettoyages:
                if(v.getId() == R.id.tout_nettoyages) {
                    categorie = "Nettoyages";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_nettoyages.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.produits_nettoyages:
                if(v.getId() == R.id.produits_nettoyages) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_produits_nettoyants.setVisibility(View.VISIBLE);
                    rayon = "Divers";
                    //break;
                }

            //case R.id.essuie_tout:
                if(v.getId() == R.id.essuie_tout) {
                    rayon = "Papier";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_nettoyages.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.lessive:
                if(v.getId() == R.id.lessive) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_lessive.setVisibility(View.VISIBLE);
                    rayon = "Lessive";
                    //break;
                }

            //case R.id.vaisselle:
                if(v.getId() == R.id.vaisselle) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_vaisselle.setVisibility(View.VISIBLE);
                    rayon = "Vaisselle";
                    //break;
                }

            //case R.id.desodorisants:
                if(v.getId() == R.id.desodorisants) {
                    rayon = "Desodorisants";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_nettoyages.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.insecticides:
                if(v.getId() == R.id.insecticides) {
                    rayon = "Insecticides";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_nettoyages.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.accessoires:
                if(v.getId() == R.id.accessoires) {
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_accessoires_menages.setVisibility(View.VISIBLE);
                    rayon = "Accessoires";
                    //break;
                }




/*--------------------------------------hygienne---------------------------------------*/




            //case R.id.hygienne_retour_categorie:
                if(v.getId() == R.id.hygienne_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_hygienne.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_hygienne:
                if(v.getId() == R.id.tout_hygienne) {
                    categorie = "Hygienne";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_hygienne.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.covid19:
                if(v.getId() == R.id.covid19) {
                    rayon = "Covid19";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_hygienne.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.dentaire:
                if(v.getId() == R.id.dentaire) {
                    rayon = "Dentaire";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_hygienne.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.cheveux:
                if(v.getId() == R.id.cheveux) {
                    rayon = "Cheveux";
                    //sous_rayon = "";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_hygienne_cheveux.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.corp:
                if(v.getId() == R.id.corp) {
                    rayon = "Corp";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_nettoyages.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_hygienne_corps.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.feminine:
                if(v.getId() == R.id.feminine) {
                    rayon = "Feminine";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_hygienne.setVisibility(View.GONE);
                    //break;
                }




    /*------------------------------------------baute------------------------------------------------*/




            //case R.id.baute_retour_categorie:
                if(v.getId() == R.id.baute_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_baute.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }


            //case R.id.tout_baute:
                if(v.getId() == R.id.tout_baute) {
                    categorie = "Baute";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_baute.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.coffrets:
                if(v.getId() == R.id.coffrets) {
                    rayon = "Coffrets";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_baute.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.homme:
                if(v.getId() == R.id.homme) {
                    rayon = "Homme";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_baute.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_baute_homme.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.deo_homme:
                if(v.getId() == R.id.deo_homme) {
                    rayon = "Deo_Homme";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_baute.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.deo_femme:
                if(v.getId() == R.id.deo_femme) {
                    rayon = "Deo_Femme";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_baute.setVisibility(View.GONE);
                    //break;
                }

           // case R.id.les_cheveux:
                if(v.getId() == R.id.les_cheveux) {
                    rayon = "Cheveux";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_baute.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_baute_cheveux.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.le_corps:
                if(v.getId() == R.id.le_corps) {
                    rayon = "Corps";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_baute.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_baute_corps.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.le_visage:
                if(v.getId() == R.id.le_visage) {
                    rayon = "Visage";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_baute.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_baute_visage.setVisibility(View.VISIBLE);
                    //break;
                }

            //case R.id.mains_pieds:
                if(v.getId() == R.id.mains_pieds) {
                    rayon = "Mains-Pieds";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_baute.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_baute_mains_pieds.setVisibility(View.VISIBLE);
                    //break;
                }


/*------------------------------------- bebe ----------------------------------------*/




            //case R.id.bebe_retour_categorie:
                if(v.getId() == R.id.bebe_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_bebe.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_bebe:
                if(v.getId() == R.id.tout_bebe) {
                    categorie = "Bebe";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bebe.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.lait:
                if(v.getId() == R.id.lait) {
                    rayon = "Lait";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bebe.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.couche:
                if(v.getId() == R.id.couche) {
                    rayon = "Couches";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bebe.setVisibility(View.GONE);
                    //break;
                }
            //case R.id.toilette:
                if(v.getId() == R.id.toilette) {
                    rayon = "Toilette";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bebe.setVisibility(View.GONE);
                    //break;
                }



/*-------------------------------------- maison ------------------------------------------*/



            //case R.id.maison_retour_categorie:
                if(v.getId() == R.id.maison_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_maison.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_maison:
                if(v.getId() == R.id.tout_maison) {
                    categorie = "Maison";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_maison.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.cuisine:
                if(v.getId() == R.id.cuisine) {
                    rayon = "Cuisine";
                    menu_categorie.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.GONE);
                    categorie_maison.setVisibility(View.GONE);
                    menu_sous_rayon.setVisibility(View.VISIBLE);
                    rayon_cuisine.setVisibility(View.VISIBLE);
                    //break;
                }



/*----------------------------------------- mode ------------------------------------------*/




            //case R.id.mode_retour_categorie:
                if(v.getId() == R.id.mode_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_mode.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_mode:
                if(v.getId() == R.id.tout_mode) {
                    categorie = "Mode";
                    rayon = "";
                    sous_rayon = "";
                    //break;
                }

            //case R.id.mode_femme:
                if(v.getId() == R.id.mode_femme) {
                    rayon = "Femme";
                    //break;
                }

            //case R.id.mode_homme:
                if(v.getId() == R.id.mode_homme) {
                    rayon = "Homme";
                    //break;
                }


/*------------------------------------------- artisanat -----------------------------------------*/



            //case R.id.artisanat_retour_categorie:
                if(v.getId() == R.id.artisanat_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_artisanat.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_artisanat:
                if(v.getId() == R.id.tout_artisanat) {
                    categorie = "Artisanat";
                    rayon = "";
                    sous_rayon = "";
                    //break;
                }

            //case R.id.poterie:
                if(v.getId() == R.id.poterie) {
                    rayon = "Poterie";
                    //break;
                }

            //case R.id.tapis:
                if(v.getId() == R.id.tapis) {
                    rayon = "Tapis";
                    //break;
                }

            //case R.id.bijoux:
                if(v.getId() == R.id.bijoux) {
                    rayon = "Bijoux";
                    //break;
                }





            /*------------------------------------------ bijouterie ------------------------------------------*/



           // case R.id.bijouterie_retour_categorie:
                if(v.getId() == R.id.bijouterie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_bijouterie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_bijouterie:
                if(v.getId() == R.id.tout_bijouterie) {
                    categorie = "Bijouterie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.boucles:
                if(v.getId() == R.id.boucles) {
                    rayon = "Boucles";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.coliers:
                if(v.getId() == R.id.coliers) {
                    rayon = "Coliers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.parures:
                if(v.getId() == R.id.parures) {
                    rayon = "Parures";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.bracellets:
                if(v.getId() == R.id.bracellets) {
                    rayon = "Bracellets";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }//

            //case R.id.bagues:
                if(v.getId() == R.id.bagues) {
                    rayon = "Bagues";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bijouterie.setVisibility(View.GONE);
                    //break;
                }






            /*--------------------------------------- poterie ---------------------------------------------*/



            //case R.id.poterie_retour_categorie:
                if(v.getId() == R.id.poterie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_poterie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_poterie:
                if(v.getId() == R.id.tout_poterie) {
                    categorie = "Poterie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_poterie.setVisibility(View.GONE);
                    //break;
                }





            /*--------------------------------------------couturier----------------------------------------*/



            //case R.id.couturier_retour_categorie:
                if(v.getId() == R.id.couturier_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_couturier.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_couturier:
                if(v.getId() == R.id.tout_couturier) {
                    categorie = "Couturier";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_couturier.setVisibility(View.GONE);
                    //break;
                }



            /*------------------------------------------ vannerie ------------------------------------------*/



            //case R.id.vannerie_retour_categorie:
                if(v.getId() == R.id.vannerie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_vannerie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_vannerie:
                if(v.getId() == R.id.tout_vannerie) {
                    categorie = "Vannerie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_vannerie.setVisibility(View.GONE);
                    //break;
                }




            /*-------------------------------------- dinanderie ----------------------------------------------*/



            //case R.id.dinanderie_retour_categorie:
                if(v.getId() == R.id.dinanderie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_dinanderie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_dinanderie:
                if(v.getId() == R.id.tout_dinanderie) {
                    categorie = "Dinanderie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_dinanderie.setVisibility(View.GONE);
                    //break;
                }



            /*---------------------------------------- ebenisterie --------------------------------------------*/



            //case R.id.ebenisterie_retour_categorie:
                if(v.getId() == R.id.ebenisterie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_ebenisterie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_ebenisterie:
                if(v.getId() == R.id.tout_ebenisterie) {
                    categorie = "Ebenisterie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_ebenisterie.setVisibility(View.GONE);
                    //break;
                }



            /*----------------------------------------- tapisserie -------------------------------------------*/



            //case R.id.tapisserie_retour_categorie:
                if(v.getId() == R.id.tapisserie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_tapisserie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_tapisserie:
                if(v.getId() == R.id.tout_tapisserie) {
                    categorie = "Tapisserie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_tapisserie.setVisibility(View.GONE);
                    //break;
                }



            /*---------------------------------------- styliste --------------------------------------------*/



            //case R.id.styliste_retour_categorie:
                if(v.getId() == R.id.styliste_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_styliste.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_styliste:
                if(v.getId() == R.id.tout_styliste) {
                    categorie = "Styliste";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_styliste.setVisibility(View.GONE);
                    //break;
                }





            /*---------------------------------------- kabyle --------------------------------------------*/



            //case R.id.kabyle_retour_categorie:
                if(v.getId() == R.id.kabyle_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_kabyle.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_kabyle:
                if(v.getId() == R.id.tout_kabyle) {
                    categorie = "Kabyle";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_kabyle.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.robe_kabyle:
                if(v.getId() == R.id.robe_kabyle) {
                    rayon = "Robe";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_kabyle.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.robe_de_fete:
                if(v.getId() == R.id.robe_de_fete) {
                    rayon = "Robe-De-Fete";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_kabyle.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.kabyle_divers:
                if(v.getId() == R.id.kabyle_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_kabyle.setVisibility(View.GONE);
                    //break;
                }







            /*---------------------------------------- algeroise ------------------------------------------*/


            //case R.id.algeroise_retour_categorie:
                if(v.getId() == R.id.algeroise_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_algeroise.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_algeroise:
                if(v.getId() == R.id.tout_algeroise) {
                    categorie = "Algeroise";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_algeroise.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.algeroise_divers:
                if(v.getId() == R.id.algeroise_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_algeroise.setVisibility(View.GONE);
                    //break;
                }





            /*---------------------------------------- Constantinoise ------------------------------------------*/




            //case R.id.constantinoise_retour_categorie:
                if(v.getId() == R.id.constantinoise_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_constantinoise.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_constantinoise:
                if(v.getId() == R.id.tout_constantinoise) {
                    categorie = "Constantinoise";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_constantinoise.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.constantinoise_divers:
                if(v.getId() == R.id.constantinoise_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_constantinoise.setVisibility(View.GONE);
                    //break;
                }






            /*---------------------------------------- viandes ------------------------------------------*/



/*
            case R.id.viandes_retour_categorie:
                menu_categorie.setVisibility(View.VISIBLE);
                categorie_viandes.setVisibility(View.GONE);
                rayon = "";
                break;

            case R.id.tout_viandes:
                categorie = "Viandes";
                rayon = "";
                sous_rayon = "";
                menu_view.setVisibility(View.GONE);
                produits_scroll.setVisibility(View.VISIBLE);
                recherche_produits();
                categorie_viandes.setVisibility(View.GONE);
                break;

            case R.id.viandes_rouge:
                rayon = "Viandes-Rouge";
                sous_rayon = "";
                menu_view.setVisibility(View.GONE);
                produits_scroll.setVisibility(View.VISIBLE);
                recherche_produits();
                categorie_viandes.setVisibility(View.GONE);
                break;

            case R.id.volailles:
                rayon = "Volailles";
                sous_rayon = "";
                menu_view.setVisibility(View.GONE);
                produits_scroll.setVisibility(View.VISIBLE);
                recherche_produits();
                categorie_viandes.setVisibility(View.GONE);
                break;

*/

            /*---------------------------------------boucherie-------------------------------------------*/



            //case R.id.boucherie_retour_categorie:
                if(v.getId() == R.id.boucherie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_boucherie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_boucherie:
                if(v.getId() == R.id.tout_boucherie) {
                    categorie = "Boucherie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_boucherie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.viandes_ovine:
                if(v.getId() == R.id.viandes_ovine) {
                    rayon = "Ovine";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_boucherie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.viandes_bovine:
                if(v.getId() == R.id.viandes_bovine) {
                    rayon = "Bovine";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_boucherie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.boucherie_divers:
                if(v.getId() == R.id.boucherie_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_boucherie.setVisibility(View.GONE);
                    //break;
                }




            /*---------------------------------------volailles-------------------------------------------*/




            //case R.id.volailles_retour_categorie:
                if(v.getId() == R.id.volailles_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_volailles.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_volailles:
                if(v.getId() == R.id.tout_volailles) {
                    categorie = "Volailles";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_volailles.setVisibility(View.GONE);
                    //break;
                }



                //case R.id.poulet:
                if(v.getId() == R.id.poulet) {
                    rayon = "Poulet";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_volailles.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.dinde:
                if(v.getId() == R.id.dinde) {
                    rayon = "Dinde";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_volailles.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.volailles_divers:
                if(v.getId() == R.id.volailles_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_volailles.setVisibility(View.GONE);
                    //break;
                }





            /*---------------------------------------datterie-------------------------------------------*/



            //case R.id.dattes_retour_categorie:
                if(v.getId() == R.id.dattes_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_dattes.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_dattes:
                if(v.getId() == R.id.tout_dattes) {
                    categorie = "Dattes";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_dattes.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.dattes:
                if(v.getId() == R.id.dattes) {
                    rayon = "Dattes";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_dattes.setVisibility(View.GONE);
                    //break;
                }


                //case R.id.dattes_derives:
                if(v.getId() == R.id.dattes_derives) {
                    rayon = "Derives";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_dattes.setVisibility(View.GONE);
                    //break;
                }






            /*---------------------------------------miellerie-------------------------------------------*/



            //case R.id.miels_retour_categorie:
                if(v.getId() == R.id.miels_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_miels.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_miels:
                if(v.getId() == R.id.tout_miels) {
                    categorie = "Miels";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_miels.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.miels:
                if(v.getId() == R.id.miels) {
                    rayon = "Miels";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_miels.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.miels_derives:
                if(v.getId() == R.id.miels_derives) {
                    rayon = "Derives";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_miels.setVisibility(View.GONE);
                    //break;
                }





            /*---------------------------------------- fruits et legumes ----------------------------------------------*/



            //case R.id.fruitsetlegumes_retour_categorie:
                if(v.getId() == R.id.fruitsetlegumes_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_fruitsetlegumes:
                if(v.getId() == R.id.tout_fruitsetlegumes) {
                    categorie = "FruitsetLegumes";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.fruits:
                if(v.getId() == R.id.fruits) {
                    rayon = "Fruits";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.legumes:
                if(v.getId() == R.id.legumes) {
                    rayon = "Legumes";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.epices:
                if(v.getId() == R.id.epices) {
                    rayon = "Epices";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.saumures:
                if(v.getId() == R.id.saumures) {
                    rayon = "Saumures";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_fruitsetlegumes.setVisibility(View.GONE);
                    //break;
                }




            /*---------------------------------------- patisserie ----------------------------------------------*/



            //case R.id.patisserie_retour_categorie:
                if(v.getId() == R.id.patisserie_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_patisserie.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_patisserie:
                if(v.getId() == R.id.tout_patisserie) {
                    categorie = "Patisserie";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_patisserie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.patisserie:
                if(v.getId() == R.id.patisserie) {
                    rayon = "Patisserie";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_patisserie.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.viennoiserie:
                if(v.getId() == R.id.viennoiserie) {
                    rayon = "Vienoiserie";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_patisserie.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.gateaux_secs:
                if(v.getId() == R.id.gateaux_secs) {
                    rayon = "Gateaux-Secs";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_patisserie.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.patisserie_divers:
                if(v.getId() == R.id.patisserie_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_patisserie.setVisibility(View.GONE);
                    //break;
                }




        /*---------------------------------------- bio ----------------------------------------------*/



            //case R.id.bio_retour_categorie:
                if(v.getId() == R.id.bio_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_bio.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_bio:
                if(v.getId() == R.id.tout_bio) {
                    categorie = "Bio";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_bio.setVisibility(View.GONE);
                    //break;
                }






            /*---------------------------------------- poissons ----------------------------------------------*/



            //case R.id.poissons_retour_categorie:
                if(v.getId() == R.id.poissons_retour_categorie) {
                    menu_categorie.setVisibility(View.VISIBLE);
                    categorie_poissons.setVisibility(View.GONE);
                    rayon = "";
                    //break;
                }

            //case R.id.tout_poissons:
                if(v.getId() == R.id.tout_poissons) {
                    categorie = "Poissons";
                    rayon = "";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_poissons.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.poissons_poissons:
                if(v.getId() == R.id.poissons_poissons) {
                    rayon = "Poissons";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_poissons.setVisibility(View.GONE);
                    //break;
                }

            //case R.id.fruits_de_mer:
                if(v.getId() == R.id.fruits_de_mer) {
                    rayon = "Fruits-De-Mer";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_poissons.setVisibility(View.GONE);
                    //break;
                }


            //case R.id.poissons_divers:
                if(v.getId() == R.id.poissons_divers) {
                    rayon = "Divers";
                    sous_rayon = "";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    categorie_poissons.setVisibility(View.GONE);
                    //break;
                }



        //}

            }
        }, 1000);


    }










    public void les_sous_rayons(View v){

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 100ms

                //switch (v.getId()) {

                    //case R.id.feculents_retour_rayon:
                        if(v.getId() == R.id.feculents_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }

                    //case R.id.feculents_pates:
                        if(v.getId() == R.id.feculents_pates) {
                            Log.e("ClientHTTPrequest", "l");
                            sous_rayon = "Pates";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.feculents_riz:
                        if(v.getId() == R.id.feculents_riz) {
                            sous_rayon = "Riz";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.feculents_couscous:
                        if(v.getId() == R.id.feculents_couscous) {
                            sous_rayon = "Couscous";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.feculents_nouilles:
                        if(v.getId() == R.id.feculents_nouilles) {
                            sous_rayon = "Nouilles";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.feculents_legumes_secs:
                        if(v.getId() == R.id.feculents_legumes_secs) {
                            sous_rayon = "Legumes-secs";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.feculents_purees:
                        if(v.getId() == R.id.feculents_purees) {
                            sous_rayon = "Purees";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_feculents.setVisibility(View.GONE);
                            //break;
                        }


/*------------------------------------------- frais -----------------------------------------*/


                    //case R.id.frais_retour_rayon:
                        if(v.getId() == R.id.frais_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }

                    //case R.id.frais_oeufs:
                        if(v.getId() == R.id.frais_oeufs) {
                            sous_rayon = "Oeufs";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.frais_laits:
                        if(v.getId() == R.id.frais_laits) {
                            sous_rayon = "Laits";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.frais_fromages:
                        if(v.getId() == R.id.frais_fromages) {
                            sous_rayon = "Fromages";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.frais_cremes:
                        if(v.getId() == R.id.frais_cremes) {
                            sous_rayon = "Cremes";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.frais_yaourts:
                        if(v.getId() == R.id.frais_yaourts) {
                            sous_rayon = "Yaourts";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.frais_beurres:
                        if(v.getId() == R.id.frais_beurres) {
                            sous_rayon = "Beurres";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_frais.setVisibility(View.GONE);
                            //break;
                        }


                    //case R.id.cafe_retour_rayon:
                        if(v.getId() == R.id.cafe_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }

                    //case R.id.cafe_moulu:
                        if(v.getId() == R.id.cafe_moulu) {
                            sous_rayon = "Moulu";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            //get_request_recherche();
                            rayon_cafe.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.cafe_capsule:
                        if(v.getId() == R.id.cafe_capsule) {
                            sous_rayon = "Capsule";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_cafe.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.cafe_instantane:
                        if(v.getId() == R.id.cafe_instantane) {
                            sous_rayon = "Instantane";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_cafe.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.cafe_the:
                        if(v.getId() == R.id.cafe_the) {
                            sous_rayon = "The";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_cafe.setVisibility(View.GONE);
                            //break;
                        }


/*------------------------------------------------- boissons ------------------------------------------------*/


                    //case R.id.boissons_retour_rayon:
                        if(v.getId() == R.id.boissons_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }

                    //case R.id.boissons_eau:
                        if(v.getId() == R.id.boissons_eau) {
                            sous_rayon = "Eau";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_boissons.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.boissons_jus:
                        if(v.getId() == R.id.boissons_jus) {
                            sous_rayon = "Jus";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            //get_request_recherche();
                            rayon_boissons.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.boissons_gazeuse:
                        if(v.getId() == R.id.boissons_gazeuse) {
                            sous_rayon = "Gazeuse";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_boissons.setVisibility(View.GONE);
                            //break;
                        }


/*---------------------------------------- salee -----------------------------------------------*/


                    //case R.id.salees_retour_rayon:
                        if(v.getId() == R.id.salees_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }

                    //case R.id.salees_chips:
                        if(v.getId() == R.id.salees_chips) {
                            sous_rayon = "Chips";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_salees.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.salees_fruits_secs:
                        if(v.getId() == R.id.salees_fruits_secs) {
                            sous_rayon = "Fruits-Secs";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_salees.setVisibility(View.GONE);
                            //break;
                        }



/*------------------------------------------ huiles -------------------------------------------------*/




                    //case R.id.huiles_sauces_retour_rayon:
                        if(v.getId() == R.id.huiles_sauces_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.huiles:
                        if(v.getId() == R.id.huiles) {
                            sous_rayon = "Huiles";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_huiles_sauces.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.sauces:
                        if(v.getId() == R.id.sauces) {
                            sous_rayon = "Sauces";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_huiles_sauces.setVisibility(View.GONE);
                            //break;
                        }




/*------------------------------------------ patisserie --------------------------------------------*/




                    //case R.id.produits_patisserie_retour_rayon:
                        if(v.getId() == R.id.produits_patisserie_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie_sucree.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.farines:
                        if(v.getId() == R.id.farines) {
                            sous_rayon = "Farines";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_patisserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.assila:
                        if(v.getId() == R.id.assila) {
                            sous_rayon = "Sucres";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_patisserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.fruits_secs:
                        if(v.getId() == R.id.fruits_secs) {
                            sous_rayon = "Fruits-Secs";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_patisserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.flans:
                        if(v.getId() == R.id.flans) {
                            sous_rayon = "Flans";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_patisserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.aide_patisserie:
                        if(v.getId() == R.id.aide_patisserie) {
                            sous_rayon = "Aide";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_patisserie.setVisibility(View.GONE);
                            //break;
                        }




/*--------------------------------------------- cereals --------------------------------------------*/




                    //case R.id.cereals_retour_rayon:
                        if(v.getId() == R.id.cereals_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie_sucree.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.cereals_adult:
                        if(v.getId() == R.id.cereals_adult) {
                            sous_rayon = "Adult";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_cereals.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.cereals_enfant:
                        if(v.getId() == R.id.cereals_enfant) {
                            sous_rayon = "Enfant";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_cereals.setVisibility(View.GONE);
                            //break;
                        }




/*------------------------------------------- confiserie --------------------------------------------*/




                    //case R.id.confiserie_retour_rayon:
                        if(v.getId() == R.id.confiserie_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_epicerie_sucree.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.tablettes:
                        if(v.getId() == R.id.tablettes) {
                            sous_rayon = "Chocolat";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_confiserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.oriental:
                        if(v.getId() == R.id.oriental) {
                            sous_rayon = "Oriental";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_confiserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.confiserie_chocolate:
                        if(v.getId() == R.id.confiserie_chocolate) {
                            sous_rayon = "Confiserie-Chocolate";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_confiserie.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.bonbon:
                        if(v.getId() == R.id.bonbon) {
                            sous_rayon = "Bonbon";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_confiserie.setVisibility(View.GONE);
                            //break;
                        }




    /*--------------------------------------- netoyants --------------------------------------*/




                    //case R.id.produits_nettoyants_retour_rayon:
                        if(v.getId() == R.id.produits_nettoyants_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_feculents.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_nettoyages.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.multi_usages:
                        if(v.getId() == R.id.multi_usages) {
                            sous_rayon = "Multi-Usages";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.sol:
                        if(v.getId() == R.id.sol) {
                            sous_rayon = "Sol";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.vitres_meubles:
                        if(v.getId() == R.id.vitres_meubles) {
                            sous_rayon = "Vitres";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.produits_cuisine:
                        if(v.getId() == R.id.produits_cuisine) {
                            sous_rayon = "Cuisine";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.produits_wc:
                        if(v.getId() == R.id.produits_wc) {
                            sous_rayon = "wc";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.deboucheurs:
                        if(v.getId() == R.id.deboucheurs) {
                            sous_rayon = "Deboucheurs";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_produits_nettoyants.setVisibility(View.GONE);
                            //break;
                        }




     /*----------------------------------- vaisselle ------------------------------------*/




                    //case R.id.vaisselle_retour_rayon:
                        if(v.getId() == R.id.vaisselle_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_vaisselle.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_nettoyages.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.vaisselle_mains:
                        if(v.getId() == R.id.vaisselle_mains) {
                            sous_rayon = "Mains";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_vaisselle.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.vaisselle_machine:
                        if(v.getId() == R.id.vaisselle_machine) {
                            sous_rayon = "Machine";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_vaisselle.setVisibility(View.GONE);
                            //break;
                        }





                    /*------------------------------------ lessive -----------------------------------*/





                    //case R.id.lessive_retour_rayon:
                        if(v.getId() == R.id.lessive_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_lessive.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_nettoyages.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.lessive_mains:
                        if(v.getId() == R.id.lessive_mains) {
                            sous_rayon = "Mains";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_lessive.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.lessive_machine:
                        if(v.getId() == R.id.lessive_machine) {
                            sous_rayon = "Machine";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_lessive.setVisibility(View.GONE);
                            //break;
                        }







                    /*-----------------------------------------------------------------------*/




                    //case R.id.accessoires_menages_retour_rayon:
                        if(v.getId() == R.id.accessoires_menages_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_accessoires_menages.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_nettoyages.setVisibility(View.VISIBLE);

                            //break;
                        }


                    //case R.id.ballais_serpilleres:
                        if(v.getId() == R.id.ballais_serpilleres) {
                            sous_rayon = "Serpilleres";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_accessoires_menages.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.sacs_poubelle:
                        if(v.getId() == R.id.sacs_poubelle) {
                            sous_rayon = "Poubelle";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_accessoires_menages.setVisibility(View.GONE);
                            //break;
                        }




                    /*--------------------------------hygienne cheveux ---------------------------------------*/




                    //case R.id.hygienne_cheveux_retour_rayon:
                        if(v.getId() == R.id.hygienne_cheveux_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_hygienne_cheveux.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_hygienne.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.shampoings:
                        if(v.getId() == R.id.shampoings) {
                            sous_rayon = "Shampoings";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.apres_shampoings:
                        if(v.getId() == R.id.apres_shampoings) {
                            sous_rayon = "Apres-Shampoings";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.masques_huiles:
                        if(v.getId() == R.id.masques_huiles) {
                            sous_rayon = "Masques-Huiles";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.shampoings_homme:
                        if(v.getId() == R.id.shampoings_homme) {
                            sous_rayon = "Shampoings-Homme";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_cheveux.setVisibility(View.GONE);
                            //break;
                        }



                    /*-------------------------------------baute corps----------------------------------*/



                    //case R.id.hygienne_corps_retour_rayon:
                        if(v.getId() == R.id.hygienne_corps_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_hygienne.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.savon:
                        if(v.getId() == R.id.savon) {
                            sous_rayon = "Savon";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.gels_douches:
                        if(v.getId() == R.id.gels_douches) {
                            sous_rayon = "Gel-Douche";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.gels_douches_homme:
                        if(v.getId() == R.id.gels_douches_homme) {
                            sous_rayon = "Gel-Douche-Homme";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.gels_douches_enfant:
                        if(v.getId() == R.id.gels_douches_enfant) {
                            sous_rayon = "Gel-Douche-Enfant";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            //break;
                        }



                    /*------------------------------------baute homme-----------------------------------*/



                    //case R.id.baute_homme_retour_rayon:
                        if(v.getId() == R.id.baute_homme_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_baute_homme.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_baute.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.baute_homme_creme:
                        if(v.getId() == R.id.baute_homme_creme) {
                            sous_rayon = "Creme";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_homme.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.baute_homme_cheveux:
                        if(v.getId() == R.id.baute_homme_cheveux) {
                            sous_rayon = "Cheveux";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_homme.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.baute_homme_rasage:
                        if(v.getId() == R.id.baute_homme_rasage) {
                            sous_rayon = "Rasage";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_homme.setVisibility(View.GONE);
                            //break;
                        }



                    /*------------------------------------baute cheveux -----------------------------------*/



                    //case R.id.baute_cheveux_retour_rayon:
                        if(v.getId() == R.id.baute_cheveux_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_baute.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.huiles_masques:
                        if(v.getId() == R.id.huiles_masques) {
                            sous_rayon = "Huiles";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.mousses_laques:
                        if(v.getId() == R.id.mousses_laques) {
                            sous_rayon = "Masques";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.coloration_cheveux:
                        if(v.getId() == R.id.coloration_cheveux) {
                            sous_rayon = "Coloration";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_cheveux.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.cheveux_accessoires:
                        if(v.getId() == R.id.cheveux_accessoires) {
                            sous_rayon = "Accessoires";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_cheveux.setVisibility(View.GONE);
                            //break;
                        }




                    /*------------------------------------baute corps -----------------------------------*/




                    //case R.id.baute_corps_retour_rayon:
                        if(v.getId() == R.id.baute_corps_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_baute.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.epilation_rasages:
                        if(v.getId() == R.id.epilation_rasages) {
                            sous_rayon = "Epilation";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.produits_solaires:
                        if(v.getId() == R.id.produits_solaires) {
                            sous_rayon = "Solaire";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.laits_hydratants:
                        if(v.getId() == R.id.laits_hydratants) {
                            sous_rayon = "Laits-Hydratants";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_corps.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.eau_de_toilette:
                        if(v.getId() == R.id.eau_de_toilette) {
                            sous_rayon = "Eau-Rose";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_corps.setVisibility(View.GONE);
                            //break;
                        }




                    /*-----------------------------------baute visage ------------------------------------*/




                    //case R.id.baute_visage_retour_rayon:
                        if(v.getId() == R.id.baute_visage_retour_rayon) {
                            menu_sous_rayon.setVisibility(View.GONE);
                            rayon_hygienne_corps.setVisibility(View.GONE);
                            menu_rayon.setVisibility(View.VISIBLE);
                            categorie_baute.setVisibility(View.VISIBLE);
                            //break;
                        }


                    //case R.id.demaquillants_nettoyants:
                        if(v.getId() == R.id.demaquillants_nettoyants) {
                            sous_rayon = "Demaquillants";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_visage.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.masques_gommages:
                        if(v.getId() == R.id.masques_gommages) {
                            sous_rayon = "Masques";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_visage.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.soin_visage:
                        if(v.getId() == R.id.soin_visage) {
                            sous_rayon = "Visage";
                            menu_view.setVisibility(View.GONE);
                            produits_scroll.setVisibility(View.VISIBLE);
                            recherche_produits();
                            rayon_baute_visage.setVisibility(View.GONE);
                            //break;
                        }

                    //case R.id.maquillages:
                if(v.getId() == R.id.maquillages) {
                    sous_rayon = "Maquillage";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    rayon_baute_visage.setVisibility(View.GONE);
                    //break;
                }




                    /*-----------------------------baute main et pieds ------------------------------------------*/




                    //case R.id.baute_mains_pieds_retour_rayon:
                if(v.getId() == R.id.baute_mains_pieds_retour_rayon) {
                    menu_sous_rayon.setVisibility(View.GONE);
                    rayon_hygienne_corps.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie_baute.setVisibility(View.VISIBLE);
                    //break;
                }


                    //case R.id.ongles:
                if(v.getId() == R.id.ongles) {
                    sous_rayon = "Ongles";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    rayon_baute_mains_pieds.setVisibility(View.GONE);
                    //break;
                }



                    /*---------------------------- maison cuisine -------------------------------------------*/



                    //case R.id.cuisine_retour_rayon:
                if(v.getId() == R.id.cuisine_retour_rayon) {
                    menu_sous_rayon.setVisibility(View.GONE);
                    rayon_cuisine.setVisibility(View.GONE);
                    menu_rayon.setVisibility(View.VISIBLE);
                    categorie_maison.setVisibility(View.VISIBLE);
                    //break;
                }


                    //case R.id.amballages:
                if(v.getId() == R.id.amballages) {
                    sous_rayon = "Amballages";
                    menu_view.setVisibility(View.GONE);
                    produits_scroll.setVisibility(View.VISIBLE);
                    recherche_produits();
                    rayon_baute_mains_pieds.setVisibility(View.GONE);
                    //break;
                }



                //}

            }

        }, 1000);

    }









    public void recherche_produits() {

        FrameLayout progress = (FrameLayout) findViewById(R.id.etablissementProgressBar);
        progress.setVisibility(View.VISIBLE);

        pageActuel = 1;

        //premiereRecherche = false;

        //if (!premiereRecherche){
            //ScrollView acceuil = (ScrollView) findViewById(R.id.scroll_acceuil);
            //acceuil.setVisibility(View.GONE);
        //}

        //premiereRecherche = false;

        //String bdd = "";
        String etablissement = "";
        String token = "";
        String etablissementRef = "";
        //pageActuel = pageActuel++;
        String activite = "";

        Request myrequest = null;

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

           etablissement =  object.getString("Etablissement");
           //bdd =  object.getString("Bdd");
           etablissementRef = object.getString("Ref");

          activite = object.getString("Activite");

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
                //.addFormDataPart("promotion", promotion)
                .addFormDataPart("categorie", categorie)
                .addFormDataPart("rayon", rayon)
                .addFormDataPart("sous_rayon", sous_rayon)
                .addFormDataPart("etablissement", etablissement)
                .addFormDataPart("bdd", bdd)
                .addFormDataPart("etablissementRef", etablissementRef)
                .addFormDataPart("page", String.valueOf(pageActuel))
                .build();

        if(activite.equals("styliste")){
            myrequest = new Request.Builder()
                    .url("https://elkoffa.com/android_produits_styliste")
                    .post(requestBody)
                    .build();
        } else {
            myrequest = new Request.Builder()
                    .url("https://elkoffa.com/android_produits")
                    .post(requestBody)
                    .build();
        }

        final Request request = myrequest;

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

                        try {

                            JSONObject resultObject = new JSONObject(myresponse);

                            numPages = resultObject.getInt("numPages");

                            JSONArray produitsArray = resultObject.getJSONArray("produits");

                            if (BuildConfig.DEBUG) {
                                Log.e("ClientHTTPrequest", "produits lenght : " + produitsArray.length());

                                Log.e("ClientHTTPrequest", "produits array : " + produitsArray.toString());
                            }

                            JSONArray sharedArray = resultObject.getJSONArray("shared");
                            JSONArray heartArray = resultObject.getJSONArray("heart_list_db");

                            if(sharedArray.length() > 0){
                                sharedEtablissement(sharedArray);
                            }

                            if(heartArray.length() > 0){
                                heartProduits(heartArray);
                            }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {

                                    TextView textView = (TextView) findViewById(R.id.aucun_resultat);

                                    if(produitsArray.length() == 0){
                                        textView.setVisibility(View.VISIBLE);
                                    }else{
                                        textView.setVisibility(View.GONE);
                                    }

                                    try {

                                        if(resultObject.getString("macommande").length() == 2){

                                        }else{
                                            JSONObject macommandeObject = resultObject.getJSONObject("macommande");
                                            if(macommandeObject.has("totale")) {
                                                int totalePanier = macommandeObject.getInt("totale");
                                                menubar_panier_up.setText(String.valueOf(totalePanier));
                                                navigator_menu(macommandeObject);
                                            }
                                        }

                                        if (resultObject.getString("magasin_status").equals("ouvert")) {

                                            menubar_horaire.setText(getString(R.string.magasin_ouvert));
                                            menubar_horaire.setBackgroundColor(Color.GREEN);
                                            menubar_horaire.setTextColor(Color.BLACK);
                                            magasin_status = true;

                                        } else {

                                            menubar_horaire.setText(getString(R.string.magasin_fermer));
                                            menubar_horaire.setBackgroundColor(Color.RED);
                                            menubar_horaire.setTextColor(Color.WHITE);
                                            magasin_status = false;

                                        }

                                        if(resultObject.getString("commande_status").equals("Libre")){

                                            commande_status = true;
                                            suivi_icon.setVisibility(View.GONE);

                                        }else{

                                            commande_status = false;
                                            suivi_icon.setBackgroundResource(R.drawable.animation_list);
                                            AnimationDrawable animationDrawable = (AnimationDrawable) suivi_icon.getBackground();
                                            animationDrawable.start();
                                            suivi_icon.setVisibility(View.VISIBLE);

                                        }

                                    }catch (JSONException e){
                                        e.getMessage();
                                    }

                                    //if(produitsArray.length() > 0) {

                                        //AfficherLesProduits
                                    String etb_activity = "";
                                    try{
                                        etb_activity = object.getString("Activite").toString();
                                    }catch (JSONException e){
                                        e.printStackTrace();
                                    }
                                                afficherLesProduits =
                                                new AfficherLesProduits(etablissementActivity,
                                                        getApplicationContext(),
                                                        produits_view,
                                                        produitsArray,
                                                        etb_activity
                                                );
                                        afficherLesProduits.afficher();
                                        progress.setVisibility(View.GONE);
                                        afficherLesProduits.setOnMainLayoutClickListener(new OnMainLayoutClickListener() {
                                            @Override
                                            public void onMainLayoutClickListener(JSONObject produitDansPAnier) {


                                                try {

                                                    Log.d(TAG,"activite : " + etablissementObject.getString("Activite"));
                                                    Log.d(TAG, "produit" + produitDansPAnier.getString("Produit"));

                                                    produitDansPAnier.put("etablissement", etablissementObject.getString("Etablissement"));
                                                    produitDansPAnier.put("ref", etablissementObject.getString("Ref"));
                                                    produitDansPAnier.put("bdd", etablissementObject.getString("Bdd"));

                                                    if (produitDansPAnier.getString("Produit").equals("Standard")) {
                                                        Intent produit = new Intent(getApplicationContext(), DetailProduitActivity.class);
                                                        produit.putExtra("produit", produitDansPAnier.toString());
                                                        //startActivityForResult(produit, REQUEST_PRODUIT);
                                                        activityResultLauncher.launch(produit);

                                                    }
                                                    else if (produitDansPAnier.getString("Produit").equals("Detailed")) {
                                                        Intent detailed = new Intent(getApplicationContext(), FolderProduitActivity.class);
                                                        detailed.putExtra("produit", produitDansPAnier.toString());
                                                        //startActivityForResult(detailed, REQUEST_PRODUIT);
                                                        activityResultLauncher.launch(detailed);

                                                    }
                                                    else if (produitDansPAnier.getString("Produit").equals("Choix")
                                                            && etablissementObject.getString("Activite").equals("styliste")) {
                                                        Intent mode = new Intent(getApplicationContext(), FolderModeActivite.class);
                                                        produitDansPAnier.put("Bdd",etablissementObject.getString("Bdd"));
                                                        mode.putExtra("produit", produitDansPAnier.toString());
                                                        //startActivityForResult(detailed, REQUEST_PRODUIT);
                                                        activityResultLauncher.launch(mode);

                                                    }
                                                    else {
                                                        Intent choix = new Intent(getApplicationContext(), ChoixMultiplesActivity.class);
                                                        choix.putExtra("produit", produitDansPAnier.toString());
                                                        //startActivityForResult(choix, REQUEST_CHOIX);
                                                        activityResultLauncher.launch(choix);
                                                    }

                                                }catch (JSONException e){
                                                    e.getMessage();
                                                }

                                            }
                                        });

                                        afficherLesProduits.setOnButtonClickListener(new OnPanierButtonClickListener() {
                                            @Override
                                            public void onPanierButtonClickListener(JSONObject produitDansPanier) {

                                                try {

                                                    if (produitDansPanier.getString("Produit").equals("Standard")) {

                                                        if (BuildConfig.DEBUG) {
                                                            Log.e(TAG, "produit dans le panier : " + produitDansPanier.toString());
                                                            Log.e(TAG, "magasin status : " + magasin_status);
                                                        }

                                                        if (!magasin_status) {
                                                            Log.e(TAG, "dans if magasin status : ");

                                                            new AlertDialog.Builder(etablissementActivity)
                                                                    .setTitle("Magasin")
                                                                    .setMessage("Le magasin et actuellement fermer et ne peut pas prendre de commande.")
                                                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                                        @Override
                                                                        public void onClick(DialogInterface arg0, int arg1) {
                                                                            try {

                                                                            }//end try
                                                                            catch (Exception e) {
                                                                                Toast.makeText(getBaseContext(), "", Toast.LENGTH_LONG).show();
                                                                            }//end catch
                                                                        }//end onClick()
                                                                    }).create().show();


                                                        } else {

                                                            if (!commande_status) {
                                                                new AlertDialog.Builder(etablissementActivity)
                                                                        .setMessage("Vous avez deja une commande en Attente vous devez attendre la finalisation de la commande")
                                                                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                                            @Override
                                                                            public void onClick(DialogInterface arg0, int arg1) {
                                                                                try {

                                                                                }//end try
                                                                                catch (Exception e) {
                                                                                    Toast.makeText(getBaseContext(), "", Toast.LENGTH_LONG).show();
                                                                                }//end catch
                                                                            }//end onClick()
                                                                        }).create().show();
                                                            } else {

                                                                ajouterProduitDansLePanier(produitDansPanier);

                                                            }
                                                        }
                                                    } else {

                                                        produitDansPanier.put("etablissement", etablissementObject.getString("Etablissement"));
                                                        produitDansPanier.put("ref", etablissementObject.getString("Ref"));
                                                        produitDansPanier.put("bdd", etablissementObject.getString("Bdd"));

                                                        Intent choix = new Intent(getApplicationContext(), ChoixMultiplesActivity.class);
                                                        choix.putExtra("produit", produitDansPanier.toString());
                                                        startActivityForResult(choix, REQUEST_CHOIX);

                                                    }
                                                }catch(JSONException e){
                                                    e.getMessage();
                                                }
                                            }
                                        });

                                }
                            });
                        }catch (JSONException e){
                            e.getMessage();
                        }
                    }
                });
            }
        }).start();

    }











    void recherche_produits_pages(){



        String etablissement = "";
        String token = "";
        String etablissementRef = "";
        //pageActuel = pageActuel++;

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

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
                //.addFormDataPart("promotion", promotion)
                .addFormDataPart("categorie", categorie)
                .addFormDataPart("rayon", rayon)
                .addFormDataPart("sous_rayon", sous_rayon)
                .addFormDataPart("etablissement", etablissement)
                .addFormDataPart("bdd", bdd)
                .addFormDataPart("etablissementRef", etablissementRef)
                .addFormDataPart("page", String.valueOf(pageActuel))
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_produits")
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

                        try {

                            JSONObject resultObject = new JSONObject(myresponse);

                            numPages = resultObject.getInt("numPages");

                            JSONArray produitsArray = resultObject.getJSONArray("produits");
                            if (BuildConfig.DEBUG) {
                                Log.e("ClientHTTPrequest", "produits lenght : " + produitsArray.length());

                                Log.e("ClientHTTPrequest", "produits array : " + produitsArray.toString());
                            }

                            JSONArray sharedArray = resultObject.getJSONArray("shared");
                            JSONArray heartArray = resultObject.getJSONArray("heart_list_db");

                            if(sharedArray.length() > 0){
                                sharedEtablissement(sharedArray);
                            }

                            if(heartArray.length() > 0){
                                heartProduits(heartArray);
                            }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {

                                    RelativeLayout plus_layout = (RelativeLayout) findViewById(R.id.plus_de_produits_layout);
                                    plus_layout.setVisibility(View.GONE);
                                try {

                                        if(resultObject.getString("macommande").length() == 2){

                                        }else{
                                            JSONObject macommandeObject = resultObject.getJSONObject("macommande");
                                            if(macommandeObject.has("totale")) {
                                                int totalePanier = macommandeObject.getInt("totale");
                                                menubar_panier_up.setText(String.valueOf(totalePanier));
                                                navigator_menu(macommandeObject);
                                            }
                                        }

                                        if (resultObject.getString("magasin_status").equals("ouvert")) {

                                            menubar_horaire.setText(getString(R.string.magasin_ouvert));
                                            menubar_horaire.setBackgroundColor(Color.GREEN);
                                            menubar_horaire.setTextColor(Color.BLACK);
                                            magasin_status = true;

                                        } else {

                                            menubar_horaire.setText(getString(R.string.magasin_fermer));
                                            menubar_horaire.setBackgroundColor(Color.RED);
                                            menubar_horaire.setTextColor(Color.WHITE);
                                            magasin_status = false;

                                        }

                                        if(resultObject.getString("commande_status").equals("Libre")){

                                            commande_status = true;
                                            suivi_icon.setVisibility(View.GONE);

                                        }else{

                                            commande_status = false;
                                            suivi_icon.setBackgroundResource(R.drawable.animation_list);
                                            AnimationDrawable animationDrawable = (AnimationDrawable) suivi_icon.getBackground();
                                            animationDrawable.start();
                                            suivi_icon.setVisibility(View.VISIBLE);

                                        }

                                    }catch (JSONException e){
                                        e.getMessage();
                                    }

                                    //if(produitsArray.length() > 0) {

                                    //AfficherLesProduits afficherLesProduits =
                                    //        new AfficherLesProduits(activity, getApplicationContext(), produits_view, produitsArray);
                                    afficherLesProduits.ajouterPage(produitsArray, pageActuel);
                                    //progress.setVisibility(View.GONE);
                                    prete = true;
                                    afficherLesProduits.setOnMainLayoutClickListener(new OnMainLayoutClickListener() {
                                        @Override
                                        public void onMainLayoutClickListener(JSONObject produitDansPAnier) {

                                            try {

                                                produitDansPAnier.put("etablissement", etablissementObject.getString("Etablissement"));
                                                produitDansPAnier.put("ref", etablissementObject.getString("Ref"));
                                                produitDansPAnier.put("bdd", etablissementObject.getString("Bdd"));

                                                if (produitDansPAnier.getString("Produit").equals("Standard")) {
                                                    Intent produit = new Intent(getApplicationContext(), DetailProduitActivity.class);
                                                    produit.putExtra("produit", produitDansPAnier.toString());
                                                    startActivityForResult(produit, REQUEST_PRODUIT);
                                                } else {
                                                    Intent choix = new Intent(getApplicationContext(), ChoixMultiplesActivity.class);
                                                    choix.putExtra("produit", produitDansPAnier.toString());
                                                    startActivityForResult(choix, REQUEST_CHOIX);
                                                }

                                            }catch (JSONException e){
                                                e.getMessage();
                                            }

                                        }
                                    });

                                    afficherLesProduits.setOnButtonClickListener(new OnPanierButtonClickListener() {
                                        @Override
                                        public void onPanierButtonClickListener(JSONObject produitDansPanier) {

                                            try {

                                                if (produitDansPanier.getString("Produit").equals("Standard")) {

                                                    if (BuildConfig.DEBUG) {
                                                        Log.e("ClientHTTPrequest", "produit dans le panier : " + produitDansPanier.toString());
                                                        Log.e("ClientHTTPrequest", "magasin status : " + magasin_status);
                                                    }

                                                    if (!magasin_status) {
                                                        Log.e("ClientHTTPrequest", "dans if magasin status : ");

                                                        new AlertDialog.Builder(etablissementActivity)
                                                                .setTitle("Magasin")
                                                                .setMessage("Le magasin et actuellement fermer et ne peut pas prendre de commande.")
                                                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                                    @Override
                                                                    public void onClick(DialogInterface arg0, int arg1) {
                                                                        try {

                                                                        }//end try
                                                                        catch (Exception e) {
                                                                            Toast.makeText(getBaseContext(), "", Toast.LENGTH_LONG).show();
                                                                        }//end catch
                                                                    }//end onClick()
                                                                }).create().show();


                                                    } else {

                                                        if (!commande_status) {
                                                            new AlertDialog.Builder(etablissementActivity)
                                                                    .setMessage("Vous avez deja une commande en Attente vous devez attendre la finalisation de la commande")
                                                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                                        @Override
                                                                        public void onClick(DialogInterface arg0, int arg1) {
                                                                            try {

                                                                            }//end try
                                                                            catch (Exception e) {
                                                                                Toast.makeText(getBaseContext(), "", Toast.LENGTH_LONG).show();
                                                                            }//end catch
                                                                        }//end onClick()
                                                                    }).create().show();
                                                        } else {

                                                            ajouterProduitDansLePanier(produitDansPanier);

                                                        }
                                                    }
                                                } else {

                                                    produitDansPanier.put("etablissement", etablissementObject.getString("Etablissement"));
                                                    produitDansPanier.put("ref", etablissementObject.getString("Ref"));
                                                    produitDansPanier.put("bdd", etablissementObject.getString("Bdd"));

                                                    Intent choix = new Intent(getApplicationContext(), ChoixMultiplesActivity.class);
                                                    choix.putExtra("produit", produitDansPanier.toString());
                                                    startActivityForResult(choix, REQUEST_CHOIX);

                                                }
                                            }catch(JSONException e){
                                                e.getMessage();
                                            }
                                        }
                                    });

                                }
                            });
                        }catch (JSONException e){
                            e.getMessage();
                        }
                    }
                });
            }
        }).start();





    }









    private void sharedEtablissement(JSONArray array){

        for(int i = 0 ; i < array.length() ; i++){
            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPrequest", "shared array length : " + array.length());
            }
            try {


                JSONObject sharedObject = array.getJSONObject(i);
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "shared activite : " + sharedObject.getString("Activite"));
                }

                if(sharedObject.getString("Activite").equals("fruitsetlegumes")){
                    fruitsetlegumes.setVisibility(View.VISIBLE);
                }else{
                    fruitsetlegumes.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("boucherie")){
                    boucherie.setVisibility(View.VISIBLE);
                }else{
                    boucherie.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("artisanat")){
                    artisanat.setVisibility(View.VISIBLE);
                }else{
                    artisanat.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("dattier")){
                    dattes.setVisibility(View.VISIBLE);
                }else{
                    dattes.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("miellerie")){
                    miels.setVisibility(View.VISIBLE);
                }else{
                    miels.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("poissonerie")){
                    poissons.setVisibility(View.VISIBLE);
                }else{
                    poissons.setVisibility(View.GONE);
                }
                if(sharedObject.getString("Activite").equals("bio_cosmetiques")){

                    bio_shared_bdd = true;
                    TextView bio_shared_bdd = (TextView) findViewById(R.id.bio_shared_bdd);
                    bio_shared_bdd.setText(sharedObject.getString("Bdd"));
                    bio.setVisibility(View.VISIBLE);
                }else{
                    bio_shared_bdd = false;
                    bio.setVisibility(View.GONE);
                }

            }catch (JSONException e){
                e.getMessage();
            }

        }

    }








    private void heartProduits(JSONArray array){

    }








public void ajouterProduitDansLePanier(JSONObject produitObject){

        TextView nom = (TextView) findViewById(R.id.quantite_nom);
        TextView prix = (TextView) findViewById(R.id.quantite_prix);
        NumberPicker quantitePicker = (NumberPicker) findViewById(R.id.quantite_choix);
        quantitePicker.setMinValue(1);
        quantitePicker.setMaxValue(10);
        quantitePicker.setValue(1);
        quantitePicker.setWrapSelectorWheel(true);
        Button panierButton = (Button) findViewById(R.id.quantite_ok_button);
        Button annulerButton = (Button) findViewById(R.id.quantite_cancel_button);
        ConstraintLayout quantiteLayout = (ConstraintLayout) findViewById(R.id.quantite_layout);
        //FrameLayout frameLayout = (FrameLayout) findViewById(R.id.frame_panier);

        try {

            nom.setText(produitObject.getString("Nom"));
            prix.setText(produitObject.getString("Prix") + " Da");

        }catch (JSONException e){
            e.getMessage();
        }

        quantiteLayout.bringToFront();
        quantiteLayout.setVisibility(View.VISIBLE);
        //frameLayout.setVisibility(View.VISIBLE);

        panierButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ProfileDataBase profileDataBase = new ProfileDataBase(getApplicationContext());
                    String token = profileDataBase.getProfileData().getString("Token");
                    int quantitePicked = quantitePicker.getValue();
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "quantite picked : " + quantitePicked);
                    }
                    JSONObject produitPanier = new JSONObject();
                    int prix = produitObject.getInt("Prix");
                    int totale = prix * quantitePicked;
                    produitPanier.put("Nom", produitObject.getString("Detail"));
                    produitPanier.put("Prix", produitObject.getInt("Prix"));
                    produitPanier.put("Qtt", quantitePicked);
                    produitPanier.put("Totale", totale);

                    sendProduitToServer(produitPanier);

                    quantiteLayout.setVisibility(View.GONE);
                    //frameLayout.setVisibility(View.GONE);

                }catch (JSONException e){
                    e.getMessage();
                }
            }
        });

        annulerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                quantiteLayout.setVisibility(View.GONE);
            }
        });
}









public void sendProduitToServer(JSONObject monProduit) {


    try {
        ProfileDataBase profileDataBase = new ProfileDataBase(getApplicationContext());
        String token = profileDataBase.getProfileData().getString("Token");


        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();


        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("token", token)
                .addFormDataPart("produit", monProduit.toString())
                .addFormDataPart("magasin", object.getString("Etablissement"))
                .addFormDataPart("etablissement", object.getString("Etablissement"))
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_ajouter_produit")
                .post(requestBody)
                .build();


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
                final String myresponse = URLDecoder.decode(response.body().string(), "UTF-8");

                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "server response : " + myresponse);
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        new AlertDialog.Builder(etablissementActivity)
                                .setMessage("Produit ajouter au panier")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {
                                        try {
                                            JSONObject responseObject = new JSONObject(myresponse);
                                            JSONObject updateObject = responseObject.getJSONObject("produit");
                                            menubar_panier_up.setText(String.valueOf(updateObject.getInt("totale")));

                                            LinearLayout navigator_layout = (LinearLayout) findViewById(R.id.navigator_layout);
                                            Button suivant_button = (Button) findViewById(R.id.button_suivant);

                                            if(navigator_layout.getVisibility() == View.GONE){
                                                suivant_button.setVisibility(View.VISIBLE);
                                            }else{
                                                suivant_button.setVisibility(View.GONE);
                                            }

                                            suivant_button.setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {

                                                        Intent livraison = new Intent(getApplicationContext(), LivraisonActivity.class);
                                                        livraison.putExtra("etablissement", etablissementObject.toString());
                                                        startActivity(livraison);

                                                }
                                            });

                                        }//end try
                                        catch (JSONException e) {
                                            Toast.makeText(getBaseContext(), "", Toast.LENGTH_LONG).show();
                                        }//end catch
                                    }//end onClick()
                                }).create().show();
                        /*
                        try {
                                JSONObject updateObject = new JSONObject(myresponse);
                                menubar_panier_up.setText(String.valueOf(updateObject.getInt("totale")));
                            }catch (JSONException e){
                                e.getMessage();
                            }
                        */
                    }
                });

            }
        });



    } catch (JSONException e) {
        e.printStackTrace();
    }
}








    public void navigator_menu(JSONObject navObject){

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

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "dans navogator 2 : ");
        }


            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPrequest", "navigator 4 : ");
            }try {

                if(navObject.getJSONArray("produits").length() > 0){
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "navigator produits : ");
                    }
                    navigator_panier.setBackgroundColor(Color.GREEN);
                    panier = true;
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "navigator produits 2 :");
                    }
                }else{
                    navigator_panier.setBackgroundColor(Color.RED);
                    panier = false;
                }
                if(navObject.getString("livraison").equals("normal") || navObject.getString("livraison").equals("express")){
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "navigator livraison : ");
                    }
                    livraison = true;
                    navigator_livraison.setBackgroundColor(Color.GREEN);
                }else{
                    livraison = false;
                    navigator_livraison.setBackgroundColor(Color.RED);
                }
                if(navObject.has("course")){
                    adresse = true;
                    navigator_adresse.setBackgroundColor(Color.GREEN);
                }else{
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "navigator adresse : ");
                    }
                    adresse = false;
                    navigator_adresse.setBackgroundColor(Color.RED);
                }
                if(navObject.has("client")){
                    contact = true;
                    navigator_contact.setBackgroundColor(Color.GREEN);
                }else{
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "navigator contact : ");
                    }
                    contact = false;
                    navigator_contact.setBackgroundColor(Color.RED);
                }

                navigator_validation.setBackgroundColor(Color.RED);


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
                            new AlertDialog.Builder(etablissementActivity)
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
                            new AlertDialog.Builder(etablissementActivity)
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
                            new AlertDialog.Builder(etablissementActivity)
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
                            new AlertDialog.Builder(etablissementActivity)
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
            e.printStackTrace();
        }


    }






    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return true;
    }


/*
    @Override
    public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        // Grab the last child placed in the ScrollView, we need it to determinate the bottom position.
        View view = (View) produits_scroll.getChildAt(0);
        // We take the last son in the scrollview
        //View view = (View) v.getChildAt(v.getChildCount() - 1);
        int diff = (view.getBottom() - (v.getHeight() + v.getScrollY()));

        Log.d(TAG, "scrollview get bottom : " + v.getBottom());
        Log.d(TAG, "scrollview getScrollY : " + v.getScaleY());
        Log.d(TAG, "scrollview getScrollX : " + v.getScaleX());
        Log.d(TAG, "scrollview getScrollX : " + v.getScrollX());
        Log.d(TAG, "scrollview getScrollY : " + v.getScrollY());
        Log.d(TAG, "scrollview ScrollX : " + scrollX);
        Log.d(TAG, "scrollview ScrollY : " + scrollY);
        Log.d(TAG, "scrollview oldScrollX : " + oldScrollX);
        Log.d(TAG, "scrollview oldScrollY : " + oldScrollY);

        // if diff is zero, then the bottom has been reached
        if (diff == 0) {
            // do stuff
            Log.d(TAG, "MyScrollView: Bottom has been reached on view");
        }


    }
    */

    @Override
    public void onScrollChanged() {

        if(prete){

        Button triggering = (Button) findViewById(R.id.buttonplusdeproduits);

        if (produits_scroll.getChildAt(0).getBottom()
                <= (produits_scroll.getHeight() + produits_scroll.getScrollY())) {
            //scroll view is at bottom
            if(pageActuel < numPages) {
                //produits_scroll.scrollTo(100, produits_scroll.getTop());
                produits_scroll.post(new Runnable() {
                    @Override
                    public void run() {
                        //produits_scroll.fullScroll(ScrollView.FOCUS_UP);

                        produits_scroll.scrollTo(100, produits_scroll.getTop());
                    }
                });

                triggering.performClick();

                triggering.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        prete = false;

                        triggering.setClickable(false);

                        pageActuel++;
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "MyScrollView: Bottom has been reached");
                            Log.d(TAG, "Page actuel : " + pageActuel);
                        }
                        RelativeLayout plus_layout = (RelativeLayout) findViewById(R.id.plus_de_produits_layout);
                        plus_layout.setVisibility(View.VISIBLE);
                        //produits_scroll.setScrollY(100);

                        recherche_produits_pages();

                    }
                });

            }


            }
        } else {
            //scroll view is not at bottom
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "MyScrollView: Bottom has not been reached");
            }
        }



    }
}

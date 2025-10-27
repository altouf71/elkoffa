package com.residence.elkoffa;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.datatransport.runtime.BuildConfig;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class TrakingCommandeActivity extends FragmentActivity implements
        OnMapReadyCallback
        //,View.OnClickListener
        , GoogleMap.OnMyLocationButtonClickListener
        , GoogleMap.OnMyLocationClickListener
        , ActivityCompat.OnRequestPermissionsResultCallback
{

    private static final String TAG = TrakingCommandeActivity.class.getSimpleName();
    private View mapView;
    private GoogleMap mMap;
    private IntentFilter traking;

    private ImageView livreur_profile;
    private TextView livreur_pseudo;
    private ImageView etablissement_profile;
    private TextView etablissement_pseudo;
    private static final int PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;
    private boolean locationPermissionGranted;


    BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if (Objects.equals(intent.getAction(), Quick.ACTION_TACKING_GEO)) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "traking commande activity");
                }

                trak_commande(intent.getDoubleExtra("latitude", 0),
                        intent.getDoubleExtra("longitude", 0));

            }
            if (Objects.equals(intent.getAction(), Quick.ACTION_TACKING_ETAPE)) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "tracking etape activity");

                }


                String status = intent.getStringExtra("Status");
                //status = "Picket";

                if (status.equals("Attente")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(true);

                } else if (status.equals("Prete")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(false);
                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));


                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                    progressPrete.setIndeterminate(true);

                } else if (status.equals("Picket")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(false);
                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                    progressPrete.setIndeterminate(false);
                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView routePis = (ImageView) findViewById(R.id.icon_route_bis);
                    routePis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                    progressRoute.setIndeterminate(true);


                } else if (status.equals("Route")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(false);
                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                    progressPrete.setIndeterminate(false);
                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                    progressRoute.setIndeterminate(false);
                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                    progressArriver.setIndeterminate(true);


                } else if (status.equals("Arriver")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(false);
                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                    progressPrete.setIndeterminate(false);
                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                    progressRoute.setIndeterminate(false);
                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                    progressArriver.setIndeterminate(false);
                    progressArriver.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView caisseBis = (ImageView) findViewById(R.id.icon_caisse_bis);
                    caisseBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));

                    ImageView caisse = (ImageView) findViewById(R.id.icon_caisse);
                    caisse.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));
                    ProgressBar progressCaisse = (ProgressBar) findViewById(R.id.progress_caisse);
                    progressArriver.setIndeterminate(true);


                } else if (status.equals("Encaisser")) {

                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                    progressStore.setIndeterminate(false);
                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                    progressPrete.setIndeterminate(false);
                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                    progressRoute.setIndeterminate(false);
                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                    progressArriver.setIndeterminate(false);
                    progressArriver.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView caisseBis = (ImageView) findViewById(R.id.icon_caisse_bis);
                    caisseBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));

                    ImageView caisse = (ImageView) findViewById(R.id.icon_caisse);
                    caisse.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));
                    ProgressBar progressCaisse = (ProgressBar) findViewById(R.id.progress_caisse);
                    progressArriver.setIndeterminate(false);
                    progressCaisse.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                    ImageView fin = (ImageView) findViewById(R.id.icon_fin);
                    fin.setImageDrawable(getResources().getDrawable(R.drawable.ic_fin_orange));

                } else if (status.equals("Annuler")) {
                    finish();
                }


            }

        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.traking_commande_activity);

        traking = new IntentFilter(Quick.ACTION_TACKING_GEO);
        traking.addAction(Quick.ACTION_TACKING_ETAPE);

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_traking);
        assert mapFragment != null;
        mapView = mapFragment.getView();
        mapFragment.getMapAsync(this);


        Button sortir = (Button) findViewById(R.id.track_terminer);
        sortir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setResult(RESULT_OK);
                finish();
            }
        });

        //String commandeid = getIntent().getStringExtra("commandeId");
        //initTracking(commandeid);

    }


    @Override
    protected void onStart() {
        registerReceiver(receiver, traking);
        super.onStart();
    }


    @Override
    protected void onDestroy() {
        unregisterReceiver(receiver);
        super.onDestroy();
    }


    @Override
    public void onBackPressed() {
        setResult(RESULT_OK);
        finish();
        super.onBackPressed();  // optional depending on your needs
    }


    @Override
    public boolean onMyLocationButtonClick() {
        return false;
    }


    @Override
    public void onMyLocationClick(@NonNull Location location) {

    }


    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        mMap.setMyLocationEnabled(true);
        //mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.setOnMyLocationButtonClickListener(this);
        mMap.setOnMyLocationClickListener(this);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        //mMap.setOnCameraIdleListener(this);
        //mMap.setOnMapLongClickListener(this);
        //mMap.setOnMarkerClickListener(this);
        //mMap.setOnCameraMoveStartedListener(this);

        double latitude = getIntent().getDoubleExtra("latitude",0);
        double longitude = getIntent().getDoubleExtra("longitude",0);
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "latitude : " + latitude);
            Log.d(TAG, "longitude : " + longitude);
        }

        // Add a marker in Sydney and move the camera
        LatLng traking = new LatLng(latitude, longitude);
        // Add a marker for the selected place, with an info window
        // showing information about that place.
        mMap.addMarker(new MarkerOptions()
                        .title("traking")
                        .position(traking)
                        //.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_time_to_leave))
                        .icon(BitmapDescriptorFactory.fromBitmap(generateSmallIcon()))
                        //.snippet(markerSnippet)
        );

        mMap.moveCamera(CameraUpdateFactory.newLatLng(traking));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(10));

        String commandeid = getIntent().getStringExtra("commandeId");
        initTracking(commandeid);

    }





    private void trak_commande(double latitude, double longitude){

        mMap.clear();
        // Add a marker in Sydney and move the camera
        LatLng traking = new LatLng(latitude, longitude);
        // Add a marker for the selected place, with an info window
        // showing information about that place.
        mMap.addMarker(new MarkerOptions()
                        .title("traking")
                        .position(traking)
                        //.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_time_to_leave))
                        .icon(BitmapDescriptorFactory.fromBitmap(generateSmallIcon()))
        );

        //mMap.moveCamera(CameraUpdateFactory.newLatLng(traking));
        //mMap.animateCamera(CameraUpdateFactory.zoomTo(10));

    }








    private Bitmap generateSmallIcon(){
        int height = 50 ;
        int width = 50 ;
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ic_time_to_leave);
        return Bitmap.createScaledBitmap(bitmap, width, height, false);
    }







    void initTracking(String commandeId){

        try {
            Thread.sleep(200);
        }catch (InterruptedException e){
            e.printStackTrace();
        }

        String token = "";
        String ident = "";
        String pseudo = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);

        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            token = profileDataBase.getProfileData().getString("Token");
            //pseudo = profileDataBase.getProfileData().getString("Pseudo");
        }catch (JSONException e){
            e.getMessage();
        }


        OkHttpClient client = new OkHttpClient();

        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token", token)
                .addFormDataPart("commandeId", commandeId)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_get_track_details")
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

                            JSONObject object = null;
                            try {
                                object = new JSONObject(result);

                                String livreur_url = object.getString("LivreurPhoto");
                                String livreur_text = object.getString("LivreurNom") + " " + object.getString("LivreurPrenom");
                                //new RoundedImageView(getApplicationContext(), livreur_url, );
                                livreur_pseudo = (TextView) findViewById(R.id.track_livreur_pseudo);
                                livreur_pseudo.setText(livreur_text);

                                livreur_profile = (ImageView) findViewById(R.id.track_livreur_profile);
                                if(!livreur_url.isEmpty()) {
                                    livreur_url = "https://elkoffa.com" + livreur_url;
                                    new RoundedImageView(
                                            TrakingCommandeActivity.this,
                                            getApplicationContext(),
                                            livreur_url,
                                            livreur_profile
                                    );

                                }else{
                                    livreur_profile.setImageDrawable(getResources().getDrawable(R.drawable.ic_user_profile));
                                }

                                String etablissement_url = "https://elkoffa.com" +  object.getString("EtablissementLogo").substring(1);
                                etablissement_profile = (ImageView) findViewById(R.id.track_etablissement_profile);
                                new RoundedImageView(
                                        TrakingCommandeActivity.this
                                        ,getApplicationContext()
                                        ,etablissement_url
                                        ,etablissement_profile
                                );
                                String etablissement_text = object.getString("Etablissement");
                                etablissement_pseudo = (TextView) findViewById(R.id.track_etablissement_pseudo);
                                etablissement_pseudo.setText(etablissement_text);





                                String status = object.getString("Status");
                                //status = "Picket";
                                if(status.equals("Attente")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(true);

                                }else if(status.equals("Prete")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(false);
                                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));


                                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                                    progressPrete.setIndeterminate(true);

                                }else if(status.equals("Picket")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(false);
                                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                                    progressPrete.setIndeterminate(false);
                                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView routePis = (ImageView) findViewById(R.id.icon_route_bis);
                                    routePis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                                    progressRoute.setIndeterminate(true);


                                }else if(status.equals("Route")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(false);
                                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                                    progressPrete.setIndeterminate(false);
                                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                                    progressRoute.setIndeterminate(false);
                                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                                    progressArriver.setIndeterminate(true);


                                }else if(status.equals("Arriver")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(false);
                                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                                    progressPrete.setIndeterminate(false);
                                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                                    progressRoute.setIndeterminate(false);
                                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                                    progressArriver.setIndeterminate(false);
                                    progressArriver.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView caisseBis = (ImageView) findViewById(R.id.icon_caisse_bis);
                                    caisseBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));

                                    ImageView caisse = (ImageView) findViewById(R.id.icon_caisse);
                                    caisse.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));
                                    ProgressBar progressCaisse = (ProgressBar) findViewById(R.id.progress_caisse);
                                    progressArriver.setIndeterminate(true);



                                }else if(status.equals("Encaisser")){

                                    ImageView store = (ImageView) findViewById(R.id.icon_store);
                                    store.setImageDrawable(getResources().getDrawable(R.drawable.ic_store_orange));
                                    ProgressBar progressStore = (ProgressBar) findViewById(R.id.progress_store);
                                    progressStore.setIndeterminate(false);
                                    progressStore.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView prete = (ImageView) findViewById(R.id.icon_picket);
                                    prete.setImageDrawable(getResources().getDrawable(R.drawable.ic_directions_walk_orange));
                                    ProgressBar progressPrete = (ProgressBar) findViewById(R.id.progress_picket);
                                    progressPrete.setIndeterminate(false);
                                    progressPrete.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView routeBis = (ImageView) findViewById(R.id.icon_route_bis);
                                    routeBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));

                                    ImageView route = (ImageView) findViewById(R.id.icon_route);
                                    route.setImageDrawable(getResources().getDrawable(R.drawable.ic_livreur_orange));
                                    ProgressBar progressRoute = (ProgressBar) findViewById(R.id.progress_route);
                                    progressRoute.setIndeterminate(false);
                                    progressRoute.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView arriverBis = (ImageView) findViewById(R.id.icon_home_bis);
                                    arriverBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));

                                    ImageView arriver = (ImageView) findViewById(R.id.icon_home);
                                    arriver.setImageDrawable(getResources().getDrawable(R.drawable.ic_home_orange));
                                    ProgressBar progressArriver = (ProgressBar) findViewById(R.id.progress_home);
                                    progressArriver.setIndeterminate(false);
                                    progressArriver.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView caisseBis = (ImageView) findViewById(R.id.icon_caisse_bis);
                                    caisseBis.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));

                                    ImageView caisse = (ImageView) findViewById(R.id.icon_caisse);
                                    caisse.setImageDrawable(getResources().getDrawable(R.drawable.ic_caisse_orange));
                                    ProgressBar progressCaisse = (ProgressBar) findViewById(R.id.progress_caisse);
                                    progressArriver.setIndeterminate(false);
                                    progressCaisse.setProgressDrawable(getResources().getDrawable(R.drawable.custom_progress_blue));

                                    ImageView fin = (ImageView) findViewById(R.id.icon_fin);
                                    fin.setImageDrawable(getResources().getDrawable(R.drawable.ic_fin_orange));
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
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        locationPermissionGranted = false;
        if (requestCode
                == PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION) {// If request is cancelled, the result arrays are empty.
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                locationPermissionGranted = true;
            }
        } else {
           // super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
        //updateLocationUI();
    }



}

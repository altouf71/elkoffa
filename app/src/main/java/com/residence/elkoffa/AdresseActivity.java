package com.residence.elkoffa;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.datatransport.runtime.BuildConfig;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.model.TypeFilter;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.maps.DirectionsApi;
import com.google.maps.DirectionsApiRequest;
import com.google.maps.GeoApiContext;
import com.google.maps.android.collections.MarkerManager;
import com.google.maps.model.DirectionsLeg;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.DirectionsRoute;
import com.google.maps.model.DirectionsStep;
import com.google.maps.model.EncodedPolyline;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AdresseActivity extends AppCompatActivity implements
        OnMapReadyCallback,
        //,View.OnClickListener
        GoogleMap.OnMyLocationButtonClickListener,
        GoogleMap.OnMyLocationClickListener,
        ActivityCompat.OnRequestPermissionsResultCallback,
        GoogleMap.OnCameraIdleListener,
        GoogleMap.OnMapLongClickListener,
        GoogleMap.OnMarkerClickListener,
        GoogleMap.OnCameraMoveStartedListener,
        GoogleMap.OnMarkerDragListener
{

    private static final String TAG = AdresseActivity.class.getSimpleName();

    private int DEFAULT_PADDING ;

    private GoogleMap mMap;
    //private Button ma_position;

    private  CameraPosition  cameraPosition;

    // The entry point to the Places API.
    private PlacesClient placesClient;

    // The entry point to the Fused Location Provider.
    private FusedLocationProviderClient fusedLocationProviderClient;

    private static final int PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;

    // A default location (Sydney, Australia) and default zoom to use when location permission is
    // not granted.
    private final LatLng defaultLocation = new LatLng(-33.8523341, 151.2106085);
    private static final int DEFAULT_ZOOM = 15;
    private boolean locationPermissionGranted;

    // Used for selecting the current place.
    private static final int M_MAX_ENTRIES = 5;
    private String[] likelyPlaceNames;
    private String[] likelyPlaceAddresses;
    private List[] likelyPlaceAttributions;
    private LatLng[] likelyPlaceLatLngs;

    // The geographical location where the device is currently located. That is, the last-known
    // location retrieved by the Fused Location Provider.
    private Location lastKnownLocation;

    private static final String KEY_CAMERA_POSITION = "camera_position";
    private static final String KEY_LOCATION = "location";

    private View mapView;

    private JSONObject etablissementObject;
    private Double etablissementLat;
    private Double etablissementLng;
    private Marker adresseMarker;
    private Marker etablissementMarker;

    private MarkerManager.Collection collection;

    private TextView course_distance;
    private TextView course_tarif;
    private ConstraintLayout adresse_course_view;
    private TextView valide_course_adresse;
    private TextView distance_de_livraison;
    private TextView duree_de_livraison;

    private AdresseActivity adresseActivity;

    //@RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.adresse_activity);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        adresseActivity = this;

        int width = getResources().getDisplayMetrics().widthPixels;
        int height = getResources().getDisplayMetrics().heightPixels;

        DEFAULT_PADDING = (int) (height * 0.20);


        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_adresse);
        mapView = mapFragment.getView();
        mapFragment.getMapAsync(this);

        adresse_course_view = (ConstraintLayout) findViewById(R.id.adresse_course_view);
        course_distance = (TextView) findViewById(R.id.adresse_course_distance);
        course_tarif = (TextView) findViewById(R.id.tarif_course);
        valide_course_adresse = (TextView) findViewById(R.id.valide_course_adresse);
        distance_de_livraison = (TextView) findViewById(R.id.adresse_etablissement_distance);
        duree_de_livraison = (TextView) findViewById(R.id.tarif_duree);

            // Construct a PlacesClient
        //Places.initialize(getApplicationContext(), getString(R.string.google_maps_key));
        Places.initialize(getApplicationContext(), getString(R.string.google_maps_api_key));

        placesClient = Places.createClient(this);

        // Construct a FusedLocationProviderClient.
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // Retrieve location and camera position from saved instance state.
        if (savedInstanceState != null) {
            lastKnownLocation = savedInstanceState.getParcelable(KEY_LOCATION);
            cameraPosition = savedInstanceState.getParcelable(KEY_CAMERA_POSITION);

        }


        // Initialize the AutocompleteSupportFragment.
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment_adresse);

        // Specify the types of place data to return.
        assert autocompleteFragment != null;
        autocompleteFragment
                .setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG))
                .setTypeFilter(TypeFilter.GEOCODE)
                .setCountry("DZ");

        // Set up a PlaceSelectionListener to handle the response.
        autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(@NonNull Place place) {
                // TODO: Get info about the selected place.
                if (BuildConfig.DEBUG) {
                    Log.i(TAG, "Place : " + place.getName() + ", " + place.getId());
                    Log.i(TAG, "Adresse : " + place.getAddress());
                    Log.i(TAG, "lat lng : " + place.getLatLng());
                }
                LatLngBounds.Builder builder = LatLngBounds.builder();
                // Add a marker in Sydney and move the camera
                mMap.clear();
                adresseMarker =
                mMap.addMarker(new MarkerOptions()
                        .position(place.getLatLng())
                        .draggable(true)
                        .title("Marker"));
                builder.include(adresseMarker.getPosition());
                etablissementMarker = mMap.addMarker(new MarkerOptions()
                        .position(new LatLng(etablissementLat, etablissementLng))
                        .draggable(false)
                        .title("etablissement"));
                builder.include(etablissementMarker.getPosition());
                LatLngBounds bounds = builder.build();
                CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, DEFAULT_PADDING);
                mMap.animateCamera(cu);
                //mMap.moveCamera(CameraUpdateFactory.newLatLng(place.getLatLng()));
                //mMap.animateCamera(CameraUpdateFactory.zoomTo(DEFAULT_ZOOM));

                setPolylines(place.getLatLng().latitude, place.getLatLng().longitude);

                autocompleteFragment.setText("");

            }


            @Override
            public void onError(@NonNull Status status) {
                // TODO: Handle the error.
                if (BuildConfig.DEBUG) {
                    Log.i(TAG, "An error occurred: " + status);
                }
            }
        });





        try {
            etablissementObject = new JSONObject(getIntent().getStringExtra("etablissement"));
            etablissementLat = etablissementObject.getDouble("Latitude");
            etablissementLng = etablissementObject.getDouble("Longitude");
        }catch (JSONException e){
            e.getMessage();
        }

        init_adresse();

    }




    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (mMap != null) {
            outState.putParcelable(KEY_CAMERA_POSITION, mMap.getCameraPosition());
            outState.putParcelable(KEY_LOCATION, lastKnownLocation);
        }
        super.onSaveInstanceState(outState);
    }





    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @SuppressLint("PotentialBehaviorOverride")
    @Override
    public void onMapReady(@NotNull GoogleMap googleMap) {

        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.setMaxZoomPreference(15);
        mMap.setMinZoomPreference(4);
        //mMap.setMyLocationEnabled(true);
        //mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.setOnMyLocationButtonClickListener(this);
        mMap.setOnMyLocationClickListener(this);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.setOnCameraIdleListener(this);

        mMap.setOnMapLongClickListener(this);
        mMap.setOnMarkerClickListener(this);
        mMap.setOnCameraMoveStartedListener(this);
        mMap.setOnMarkerDragListener(this);

        View myLocationButton = mapView.findViewWithTag("GoogleMapMyLocationButton");

        // and next place it, for exemple, on bottom right (as Google Maps app)
        RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams)     myLocationButton.getLayoutParams();
        // position on right bottom
        rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, 0);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
        // Update margins, set to 10dp
        final int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120,
                getResources().getDisplayMetrics());
        rlp.bottomMargin = margin;


        // Add a marker in Sydney and move the camera
        LatLng algerie = new LatLng(30.308456, 3.355892);
        etablissementMarker =
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(etablissementLat, etablissementLng))
                .title("Marker")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        );
        //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(algerie, 4));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(algerie));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(4));

        getLocationPermission();

        // Turn on the My Location layer and the related control on the map.
        updateLocationUI();

        // Get the current location of the device and set the position of the map.
        //getDeviceLocation();
    }








    private void updateLocationUI() {
        if (mMap == null) {
            return;
        }
        try {
            if (locationPermissionGranted) {
                mMap.setMyLocationEnabled(true);
                mMap.getUiSettings().setMyLocationButtonEnabled(true);
                //mMap.setOnMyLocationButtonClickListener(this);
                //mMap.setOnMyLocationClickListener(this);
            } else {
                mMap.setMyLocationEnabled(false);
                mMap.getUiSettings().setMyLocationButtonEnabled(false);
                lastKnownLocation = null;
                getLocationPermission();
            }
        } catch (SecurityException e)  {
            if (BuildConfig.DEBUG) {
                Log.e("Exception: %s", e.getMessage());
            }
        }
    }








    private void getDeviceLocation() {
        /*
         * Get the best and most recent location of the device, which may be null in rare
         * cases when a location is not available.
         */

        //StaticMapsRequest.Markers markers;
        LatLngBounds.Builder builder = LatLngBounds.builder();

        try {
            if (locationPermissionGranted) {
                Task<Location> locationResult = fusedLocationProviderClient.getLastLocation();
                locationResult.addOnCompleteListener(this, new OnCompleteListener<Location>() {
                    @Override
                    public void onComplete(@NonNull Task<Location> task) {
                        if (task.isSuccessful()) {
                            // Set the map's camera position to the current location of the device.
                            lastKnownLocation = task.getResult();
                            if (lastKnownLocation != null) {
                                mMap.clear();
                                adresseMarker =
                                mMap.addMarker(new MarkerOptions()
                                        .position(new LatLng(lastKnownLocation.getLatitude(),
                                        lastKnownLocation.getLongitude()))
                                        .title("Marker").draggable(true));
                                builder.include(new LatLng(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude()));
                                etablissementMarker =
                                        mMap.addMarker(new MarkerOptions()
                                                .position(new LatLng(etablissementLat, etablissementLng))
                                                .draggable(false)
                                                .title("titre"));
                                builder.include(new LatLng(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude()));
                                LatLngBounds bounds = builder.build();
                                CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, DEFAULT_PADDING);
                                mMap.animateCamera(cu);

                                setPolylines(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude());

                            }
                        } else {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "Current location is null. Using defaults.");
                                Log.e(TAG, "Exception: %s", task.getException());
                            }
                            mMap.clear();
                            adresseMarker =
                            mMap.addMarker(new MarkerOptions().position(defaultLocation)
                                    .title("Marker").draggable(true));
                            builder.include(defaultLocation);
                            etablissementMarker =
                                    mMap.addMarker(new MarkerOptions()
                                            .position(new LatLng(etablissementLat, etablissementLng))
                                            .draggable(false)
                                            .title("title"));
                            builder.include(etablissementMarker.getPosition());
                            LatLngBounds bounds = builder.build();
                            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, DEFAULT_PADDING);
                            mMap.animateCamera(cu);
                            mMap.getUiSettings().setMyLocationButtonEnabled(false);

                            setPolylines(defaultLocation.latitude, defaultLocation.longitude);
                        }
                    }
                });
            }
        } catch (SecurityException e)  {
            Log.e("Exception: %s", e.getMessage(), e);
        }
    }








    private void getLocationPermission() {
        /*
         * Request location permission, so that we can get the location of the
         * device. The result of the permission request is handled by a callback,
         * onRequestPermissionsResult.
         */
        if (ContextCompat.checkSelfPermission(this.getApplicationContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationPermissionGranted = true;
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION);
        }
    }







    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        locationPermissionGranted = false;
        if (requestCode
                == PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION) {// If request is cancelled, the result arrays are empty.
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                locationPermissionGranted = true;
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
        updateLocationUI();
    }









    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_adresee_left_label:
                if(v.getId() == R.id.menubar_adresee_left_label) {
                    Intent livraison = new Intent(this, LivraisonActivity.class);
                    livraison.putExtra("etablissement", etablissementObject.toString());
                    startActivity(livraison);
                    finish();
                    //break;
                }

            //case R.id.menubar_adresse_right_label:
                if(v.getId() == R.id.menubar_adresse_right_label) {
                    Intent contact = new Intent(this, ContactActivity.class);
                    contact.putExtra("etablissement", etablissementObject.toString());
                    startActivity(contact);
                    finish();
                    //break;
                }
        //}

    }




    @Override
    public void onCameraIdle() {

    }




    @Override
    public void onCameraMoveStarted(int i) {

    }




    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {

    }




    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        return false;
    }





    @Override
    public boolean onMyLocationButtonClick() {
        // Get the current location of the device and set the position of the map.
        getDeviceLocation();

        return false;
    }





    @Override
    public void onMyLocationClick(@NonNull Location location) {
        // Get the current location of the device and set the position of the map.
        getDeviceLocation();
    }










    public void init_adresse() {

        FrameLayout progress = (FrameLayout) findViewById(R.id.adresseProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("Etablissement");

            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPrequest", "server response : 1");
            }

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

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "server response : 2");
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

                                    if(object.has("course")){

                                        if (BuildConfig.DEBUG) {
                                            Log.e("ClientHTTPrequest", "commande has course : ");
                                        }

                                        deploy_saved_course(object.getJSONObject("course"));


                                    }else{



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
                        new AlertDialog.Builder(getApplicationContext())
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
                        new AlertDialog.Builder(getApplicationContext())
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
                        new AlertDialog.Builder(getApplicationContext())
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
                        new AlertDialog.Builder(getApplicationContext())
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






    @Override
    public void onMarkerDrag(@NonNull Marker marker) {

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPreque   ", "on marker drag  latitude: "  + marker.getPosition().latitude);
        }

    }




    @Override
    public void onMarkerDragEnd(@NonNull Marker marker) {

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPreque   ", "on marker drag end : ");
        }

        double lat = marker.getPosition().latitude;
        double lng = marker.getPosition().longitude;

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPreque   ", "on marker drag end latitude : " + lat);
            Log.e("ClientHTTPreque   ", "on marker drag end longitude : " + lng);
        }

        LatLngBounds.Builder builder = LatLngBounds.builder();
        // Add a marker in Sydney and move the camera
        mMap.clear();
        adresseMarker =
                mMap.addMarker(new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .draggable(true)
                        .title("Marker"));
        builder.include(new LatLng(lat, lng));
        etablissementMarker = mMap.addMarker(new MarkerOptions()
                .position(new LatLng(etablissementLat, etablissementLng))
                .draggable(false)
                .title("etablissement")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        );
        builder.include(new LatLng(etablissementLat, etablissementLng));
        LatLngBounds bounds = builder.build();
        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, DEFAULT_PADDING);
        mMap.animateCamera(cu);



        setPolylines(lat,lng);

    }




    @Override
    public void onMarkerDragStart(@NonNull Marker marker) {

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPreque   ", "on marker drag start latitude: "  + marker.getPosition().latitude);
        }
        adresse_course_view.setVisibility(View.VISIBLE);

    }









    public void setPolylines(double lat, double lng){

        //Define list to get all latlng for the route
        ArrayList path = new ArrayList();

        //Execute Directions API request
        GeoApiContext context = new GeoApiContext.Builder()
                .apiKey(getString(R.string.google_maps_key))
                .build();

        DirectionsApiRequest req = DirectionsApi.getDirections(context, etablissementLat + "," + etablissementLng , lat + "," + lng);
        try {

            DirectionsResult res = req.await();


            JSONObject course = new JSONObject();
            DirectionsRoute courseRoute = res.routes[0];
            DirectionsLeg courseLegs = courseRoute.legs[0];
            int tarifCourse = new TarifCourse(res.routes[0].legs[0].distance.inMeters).getTarif();
            course.put("Course", tarifCourse);
            course.put("Distance", courseLegs.distance.humanReadable);
            course.put("Metres", courseLegs.distance.inMeters);
            course.put("Duree", courseLegs.duration.humanReadable);
            course.put("Start", courseLegs.startAddress);
            course.put("End", courseLegs.endAddress);
            course.put("Latitude", courseLegs.endLocation.lat);
            course.put("Longitude",courseLegs.endLocation.lng);



            //Loop through legs and steps to get encoded polylines of each step
            if (res.routes != null && res.routes.length > 0) {
                DirectionsRoute route = res.routes[0];

                if (route.legs !=null) {
                    for(int i=0; i<route.legs.length; i++) {
                        DirectionsLeg leg = route.legs[i];
                        if (leg.steps != null) {
                            for (int j=0; j<leg.steps.length;j++){
                                DirectionsStep step = leg.steps[j];
                                if (step.steps != null && step.steps.length >0) {
                                    for (int k=0; k<step.steps.length;k++){
                                        DirectionsStep step1 = step.steps[k];
                                        EncodedPolyline points1 = step1.polyline;
                                        if (points1 != null) {
                                            //Decode polyline and add points to list of route coordinates
                                            List<com.google.maps.model.LatLng> coords1 = points1.decodePath();
                                            for (com.google.maps.model.LatLng coord1 : coords1) {
                                                path.add(new LatLng(coord1.lat, coord1.lng));
                                            }
                                        }
                                    }
                                } else {
                                    EncodedPolyline points = step.polyline;
                                    if (points != null) {
                                        //Decode polyline and add points to list of route coordinates
                                        List<com.google.maps.model.LatLng> coords = points.decodePath();
                                        for (com.google.maps.model.LatLng coord : coords) {
                                            path.add(new LatLng(coord.lat, coord.lng));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPreque   ", "distance de livraison : "  + etablissementObject.getInt("Distance"));
                Log.e("ClientHTTPreque   ", "course metres : "  + course.getInt("Metres"));

            }

            Button button_valider = (Button) findViewById(R.id.valider_button_adresse);

            course_tarif.setText(String.valueOf(course.getInt("Course")) + " Da");
            course_distance.setText(course.getString("Distance"));
            distance_de_livraison.setText(String.valueOf(etablissementObject.getInt("Distance")) + " Km");
            duree_de_livraison.setText(course.getString("Duree"));
            adresse_course_view.setVisibility(View.VISIBLE);
            if((etablissementObject.getInt("Distance") * 1000) < (int) course.getInt("Metres")) {
                valide_course_adresse.setText(getResources().getString(R.string.invalide_adresse_course_text));
                valide_course_adresse.setTextColor(Color.RED);
                button_valider.setClickable(false);
            }else{
                valide_course_adresse.setText(getResources().getString(R.string.valide_adresse_course_text));
                valide_course_adresse.setTextColor(Color.GREEN);
                button_valider.setClickable(true);
            }

            button_valider.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    sendAdresseToServer(course);

                }
            });

        } catch(Exception ex) {
            Log.e(TAG, Objects.requireNonNull(ex.getLocalizedMessage()));
        }

        //Draw the polyline
        if (path.size() > 0) {
            PolylineOptions opts = new PolylineOptions().addAll(path).color(Color.BLUE).width(6);
            mMap.addPolyline(opts);
        }


    }







    public void sendAdresseToServer(JSONObject course){

        FrameLayout progress = (FrameLayout) findViewById(R.id.adresseProgressBar);
        progress.setVisibility(View.VISIBLE);

        String token = "";
        String etablissement = "";
        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            token = profileDataBase.getProfileData().getString("Token");

            etablissement = etablissementObject.getString("Etablissement");

            if (BuildConfig.DEBUG) {
                Log.e("ClientHTTPrequest", "server response : 1");
            }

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
                .addFormDataPart("course", course.toString())
                .build();


        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_valider_la_course")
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

                                    //navigator_menu(object);
                                    TextView navigator_adresse = (TextView) findViewById(R.id.navigator_adresse);
                                    navigator_adresse.setTextColor(Color.GREEN);


                                    progress.setVisibility(View.GONE);

                                    if(object.getInt("ok") == 1){

                                        new AlertDialog.Builder(adresseActivity)
                                                .setMessage("Adresse de la livraison enregistrer, poursuivez vers Contact")
                                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface arg0, int arg1) {

                                                        Intent contact = new Intent(getApplicationContext(), ContactActivity.class);
                                                        contact.putExtra("etablissement", etablissementObject.toString());
                                                        startActivity(contact);
                                                        finish();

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
            }
        }).start();

    }






    public void deploy_saved_course(JSONObject course)throws JSONException{


        double lat = course.getDouble("Latitude");
        double lng = course.getDouble("Longitude");

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPreque   ", "on marker drag end latitude : " + lat);
            Log.e("ClientHTTPreque   ", "on marker drag end longitude : " + lng);
        }

        LatLngBounds.Builder builder = LatLngBounds.builder();
        // Add a marker in Sydney and move the camera
        mMap.clear();
        adresseMarker =
                mMap.addMarker(new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .draggable(true)
                        .title("Marker")
                );
        builder.include(new LatLng(lat, lng));
        etablissementMarker = mMap.addMarker(new MarkerOptions()
                .position(new LatLng(etablissementLat, etablissementLng))
                .draggable(false)
                .title("etablissement")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        );
        builder.include(new LatLng(etablissementLat, etablissementLng));
        LatLngBounds bounds = builder.build();
        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, DEFAULT_PADDING);
        mMap.animateCamera(cu);

        if (BuildConfig.DEBUG) {
            Log.e("ClientHTTPrequest", "commande deploy saved course : ");
            Log.e("ClientHTTPrequest", "commande deploy saved course : " + course.toString());

        }

        //try {
            setPolylines(course.getDouble("Latitude"), course.getDouble("Longitude"));
        //}catch (JSONException e){
        //    e.getMessage();
       // }

    }





}

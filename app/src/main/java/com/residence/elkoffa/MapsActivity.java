package com.residence.elkoffa;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.AnimationDrawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.model.TypeFilter;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.installations.FirebaseInstallations;
import com.google.firebase.installations.InstallationTokenResult;
import com.google.firebase.messaging.FirebaseMessaging;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import javax.annotation.Nonnull;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MapsActivity extends FragmentActivity implements
        OnMapReadyCallback,
        //,View.OnClickListener
        GoogleMap.OnMyLocationButtonClickListener,
        GoogleMap.OnMyLocationClickListener,
        ActivityCompat.OnRequestPermissionsResultCallback,
        GoogleMap.OnCameraIdleListener,
        GoogleMap.OnMapLongClickListener,
        GoogleMap.OnMarkerClickListener,
        GoogleMap.OnCameraMoveStartedListener,
        AdapterView.OnItemClickListener,
        AdapterView.OnItemLongClickListener
        ,OnSocketIoDeconnectionListener
        ,OnPongListener
        ,OnSocketIoNewMessageListener
        ,OnSocketIoConnexionListener
        ,OnSocketIoCommandeValiderListener
        ,OnSocketIoTrakingListener
        ,OnSocketIoCommandeArriverListener
        ,OnSocketIoCommandeEncaisserListener
        ,OnSocketIoCommandeAnnulerListener
        ,OnSocketIoCommandePreteListener
        ,OnSocketIoCommandePicketListener
        ,OnInternetStatusChangeListener
        ,OnLostInternetConnectionListener
        ,OnRecoveryInternetConnectionListener
{
    private static final String TAG = MapsActivity.class.getSimpleName();

    private GoogleMap mMap;
    //private Button ma_position;

    private CameraPosition cameraPosition;

    // The entry point to the Places API.
    private PlacesClient placesClient;

    // The entry point to the Fused Location Provider.
    private FusedLocationProviderClient fusedLocationProviderClient;

    // A default location (Sydney, Australia) and default zoom to use when location permission is
    // not granted.
    private final LatLng defaultLocation = new LatLng(29.098051, 3.204280);
    private static final int DEFAULT_ZOOM = 9;
    private static final int PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;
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

    private static int AUTOCOMPLETE_REQUEST_CODE = 1;

    private String[] markers;

    private HashMap<String, JSONObject> myHash;
    private ImageView imageviewlogo;
    private ImageView imageview;
    private TextView etablissement;
    private TextView activite;
    private TextView telephone;
    private RelativeLayout relative_etablissement;
    private Button visiter_etablissement;
    private View mapView;
    private JSONArray etablissementPreferer;

    private ListView myListView;
    private List<HashMap<String, String>> list;
    private EtablissementPrefererAdapter prefererAdapter;

    private MapsActivity mapsActivity;

    private int preferer_count = 0 ;

    private boolean ma_commande_valider;

    private JSONObject jsonCommandeValider;

    private SocketIO socketIO;

    private boolean traking;
    private double lastLatitude;
    private double lastLongitude;
    private InternetConnectivityChecking connectivityChecking;
    private CoordinatorLayout coordinatorLayout;
    private int lostCount = 0 ;
    private int recoveryCount = 0 ;

    private FrameLayout progressBar;

    private SharedPreferences sharedPreferences;
    private IntentFilter intentFilter;

    private boolean internet_connected;
    private int reconnecter;
    private int deconnecter;
    private String actualCommandeId;


    // You can do the assignment inside onAttach or onCreate, i.e, before the activity is displayed
    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        // There are no request codes
                        Intent data = result.getData();
                        if(Objects.equals(data.getStringExtra("message"), "init")){
                            LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                            traking_layout.setVisibility(View.GONE);
                        }

                        //traking = false;

                    }
                }
            });



     BroadcastReceiver receiver = new BroadcastReceiver() {
         @Override
         public void onReceive(Context context, Intent intent) {

             if(intent.getAction().equals(Quick.ACTION_FIN_COMMANDE)){
                 LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                 traking_layout.setVisibility(View.GONE);
             }

         }
     };



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        mapsActivity = this;
        ma_commande_valider = false;
        traking = false;
        internet_connected = true;
        reconnecter = 0 ;
        deconnecter = 0 ;
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.coordinator);
        intentFilter = new IntentFilter(Quick.ACTION_FIN_COMMANDE);


        if(getIntent().hasExtra("message")){
            try{
                ma_commande_valider = true;
                jsonCommandeValider = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("message")));
            }catch (JSONException e){
                e.getMessage();
            }
        }
        if(getIntent().hasExtra("visiter")){
            try{
                //ma_commande_valider = true;
                JSONObject visiter = new JSONObject(Objects.requireNonNull(getIntent().getStringExtra("visiter")));
                Intent etablissementActivity = new Intent(getApplicationContext(), EtablissementActivity.class);
                etablissementActivity.putExtra("etablissement", visiter.toString());
                startActivity(etablissementActivity);
            }catch (JSONException e){
                e.getMessage();
            }
        }

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        assert mapFragment != null;
        mapView = mapFragment.getView();
        mapFragment.getMapAsync(this);

        connectivityChecking = new InternetConnectivityChecking();
        connectivityChecking.setOnInternetStatusChangeListener(this);
        connectivityChecking.setOnInternetLostConnectionListener(this);
        connectivityChecking.setOnInternetRecoveryConnectionListener(this);
        connectivityChecking.callDoEvent();


        // Construct a PlacesClient
        Places.initialize(getApplicationContext(), getString(R.string.google_maps_key));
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
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment);
        //getChildFragmentManager().findFragmentById(R.id.autocomplete_fragment);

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
                autocompleteFragment.setText("");
                // Add a marker in Sydney and move the camera
                mMap.clear();
                mMap.addMarker(new MarkerOptions().position(place.getLatLng()).title("Marker"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(place.getLatLng(), DEFAULT_ZOOM));



            }


            @Override
            public void onError(@NonNull Status status) {
                // TODO: Handle the error.
                if (BuildConfig.DEBUG) {
                    Log.i(TAG, "An error occurred: " + status);
                }
            }
        });
        /*
        // Set the fields to specify which types of place data to
        // return after the user has made a selection.
        List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG);

        // Start the autocomplete intent.
        Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                .build(MapsActivity.this);
        startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
        */

        activite = (TextView) findViewById(R.id.activite);
        telephone = (TextView) findViewById(R.id.telephone);
        etablissement = (TextView) findViewById(R.id.etablissement);
        imageview = (ImageView) findViewById(R.id.imageview);
        imageviewlogo = (ImageView) findViewById(R.id.imageviewlogo);
        relative_etablissement = (RelativeLayout) findViewById(R.id.relative_etablissement);
        visiter_etablissement = (Button) findViewById(R.id.visiter_etablissement);
        progressBar = (FrameLayout)  findViewById(R.id.progressbar);



        //auto initiation du Firebase token initiation
        FirebaseMessaging.getInstance().setAutoInitEnabled(true);

        /*
        FirebaseInstallations.getInstance().delete()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d("Installations", "Installation deleted");
                        } else {
                            Log.e("Installations", "Unable to delete Installation");
                        }
                    }
                });
         */

        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
            if (!TextUtils.isEmpty(token)) {
                Log.d(TAG, "retrieve token successful : " + token);
            } else{
                Log.w(TAG, "token should not be null...");
            }
        }).addOnFailureListener(e -> {
            //handle e
        }).addOnCanceledListener(() -> {
            //handle cancel
        }).addOnCompleteListener(task -> {
            Log.v(TAG, "This is the token : " + task.getResult());
            String token = task.getResult();

            sendRegistrationToServer(token);

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            profileDataBase.updateFirToken(token);

        });

        //instantiation du Firebase Messaging service
        FirebaseInstallations.getInstance().getId()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@Nonnull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "getInstanceId failed", task.getException());
                            return;
                        }

                        // Get new Instance ID token
                        String id = task.getResult();

                        // Log and toast
                        //String msg = getString(R.string.msg_token_fmt, token);
                        Log.d(TAG, "installation id : " + id);
                    }
                });



        FirebaseInstallations.getInstance().getToken(true)
                .addOnCompleteListener(new OnCompleteListener<InstallationTokenResult>() {
                    @Override
                    public void onComplete(@Nonnull Task<InstallationTokenResult> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            Log.d("Installations", "Installation auth token: " + task.getResult().getToken());
                            String token = task.getResult().getToken();

                            // Log and toast
                            //String msg = getString(R.string.msg_token_fmt, token);
                            Log.d(TAG, "installation token : " + token);
                            //sendRegistrationToServer(token);

                        } else {
                            Log.e("Installations", "Unable to get Installation auth token");
                        }
                    }
                });
/*
        //auto initiation du Firebase token initiation
        FirebaseMessaging.getInstance().setAutoInitEnabled(true);

        //instantiation du Firebase Messaging service
        FirebaseInstallations.getInstance().getId()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            if (BuildConfig.DEBUG) {
                                Log.w(TAG, "getInstanceId failed", task.getException());
                            }
                            return;
                        }

                        // Get new Instance ID token
                        String id = task.getResult();

                        // Log and toast
                        //String msg = getString(R.string.msg_token_fmt, token);
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "installation id : " + id);
                        }
                        //Toast.makeText(MapsActivity.this, id, Toast.LENGTH_SHORT).show();

                            //ClientSendTokenToServer save = new ClientSendTokenToServer(getApplication());
                            //save.setOnTokenToServerResponse(MainActivity.this);
                            //save.tokenToServer(sharedPreferences.getString(QuiqueStartPrefrences.LOGIN_PSEUDO, ""), token);
                    }
                });

        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
            if (!TextUtils.isEmpty(token)) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "retrieve token successful : " + token);
                }
            } else{
                if (BuildConfig.DEBUG) {
                    Log.w(TAG, "token should not be null...");
                }
            }
        }).addOnFailureListener(e -> {
            //handle e
        }).addOnCanceledListener(() -> {
            //handle cancel
        }).addOnCompleteListener(task -> {
            if (BuildConfig.DEBUG) {
                Log.v(TAG, "This is the token : " + task.getResult());
            }

            String token = task.getResult();

            sendRegistrationToServer(token);

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            profileDataBase.updateFirToken(token);

        });


        FirebaseInstallations.getInstance().getToken(false)
                .addOnCompleteListener(new OnCompleteListener<InstallationTokenResult>() {
                    @Override
                    public void onComplete(@NonNull Task<InstallationTokenResult> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            if (BuildConfig.DEBUG) {
                                Log.d("Installations", "Installation auth token: " + task.getResult().getToken());
                            }
                            String token = task.getResult().getToken();
                            Log.d(TAG, "token: " + task.getResult().getToken());
                            // Log and toast
                            //String msg = getString(R.string.msg_token_fmt, token);
                            //Log.d(TAG, "installation token : " + token);
                            //Toast.makeText(MapsActivity.this, token, Toast.LENGTH_SHORT).show();
                            //new Handler(Looper.getMainLooper()).post(new Runnable() {
                            //    @Override
                            //    public void run() {
                                    //sendRegistrationToServer(token);
                            //    }
                            //});
                        } else {
                            if (BuildConfig.DEBUG) {
                                Log.e("Installations", "Unable to get Installation auth token");
                            }
                        }
                    }
                });
        */


        ProfileDataBase dataBase = new ProfileDataBase(this);
        try {
            Log.e(TAG, "firebase token database  : " + dataBase.getFirToken());
            Log.e(TAG, "firebase token database  : " + dataBase.getProfileData().getString("FirToken"));
            Log.e(TAG, " token number profils  : " + dataBase.numberOfProfils());
            Log.e(TAG, "id profile  : " + dataBase.getProfileData().getString("Id"));
        }catch (JSONException e){
            e.printStackTrace();
        }
        //initEtablissementPreferer();
        initProfile();

        try {
            Thread.sleep(200);
        }catch (InterruptedException e){
            e.printStackTrace();
        }

        iniStateProfile();

        try {

        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Ident"));
        socketIO.setOnSocketIoNewMessageListener(this);
        socketIO.setOnPongListener(this);
        socketIO.setOnSocketIoDeconnectionListener(this);
        socketIO.setOnSocketIoConnexionListener(this);
        socketIO.setOnSocketIoCommandeAnnulerListener(this);
        socketIO.setOnSocketIoCommandePreteListener(this);
        socketIO.setOnSocketIoCommandePicketListener(this);
        socketIO.setOnSocketIoCommandeValiderListener(this);
        socketIO.setOnSocketIoCommandeArriverListener(this);
        socketIO.setOnSocketIoCommandeEncaisserListener(this);
        socketIO.setOnSocketIoTrakingListener(this);

        }catch (JSONException e){
            e.getMessage();
        }

    }




    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onStart(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, RECEIVER_NOT_EXPORTED);
        } else{
            registerReceiver(receiver, intentFilter);
        }
        super.onStart();
    }



    @Override
    protected void onDestroy(){
        unregisterReceiver(receiver);
        super.onDestroy();
    }







    /*
    private void askNotificationPermission() {
       // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                  PackageManager.PERMISSION_GRANTED) {
                  // FCM SDK (and your app) can post notifications.
             } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                  // TODO: display an educational UI explaining to the user the features that will be enabled
                   //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                   //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                    //       If the user selects "No thanks," allow the user to continue without notifications.
                    } else {
                         // Directly ask for the permission
                         requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                     }
                 }
             }
*/





    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == AUTOCOMPLETE_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                Place place = Autocomplete.getPlaceFromIntent(data);
                if (BuildConfig.DEBUG) {
                    Log.i(TAG, "Place from intent : " + place.getName() + ", " + place.getId());
                    Log.i(TAG, "Adresse from intent : " + place.getAddress());
                    Log.i(TAG, "lat lng from intent : " + place.getLatLng());
                }

                // Add a marker in Sydney and move the camera
                mMap.clear();
                mMap.addMarker(new MarkerOptions().position(place.getLatLng()).title("Marker"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(place.getLatLng(), DEFAULT_ZOOM));
                //autocompleteFragment.setText("");

            } else if (resultCode == AutocompleteActivity.RESULT_ERROR) {
                // TODO: Handle the error.
                Status status = Autocomplete.getStatusFromIntent(data);
                Log.i(TAG, status.getStatusMessage());
            } else if (resultCode == RESULT_CANCELED) {
                // The user canceled the operation.
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }









    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (mMap != null) {
            outState.putParcelable(KEY_CAMERA_POSITION, mMap.getCameraPosition());
            outState.putParcelable(KEY_LOCATION, lastKnownLocation);
        }
        super.onSaveInstanceState(outState);
    }










    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        //if (item.getItemId() == R.id.option_get_place) {
            //showCurrentPlace();
        //}
        return true;
    }





    void iniStateProfile(){

        String token = "";
        String ident = "";
        String pseudo = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);

        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            token = profileDataBase.getProfileData().getString("Token");
            pseudo = profileDataBase.getProfileData().getString("Pseudo");
        }catch (JSONException e){
            e.getMessage();
        }

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token", token)
                .addFormDataPart("pseudo",pseudo)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_get_state_profile")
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
                        Log.d(TAG, "server response profile state : " + result);
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            progressBar.setVisibility(View.GONE);

                            try {

                                JSONObject object = new JSONObject(result);

                                if (object.getBoolean("success")) {
                                    String commandid = object.getString("CommandeId");
                                    actualCommandeId = commandid;
                                    if (object.has("Status")) {
                                        if (object.getString("Status").equals("Attente")) {
                                            //if(object.has("CommandeStatus")) {
                                            if (object.getString("CommandeStatus").equals("Route")
                                                    || object.getString("CommandeStatus").equals("Arriver")) {

                                                LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                                                traking_layout.setVisibility(View.VISIBLE);
                                                traking_layout.bringToFront();
                                                ImageView traking_imageView = (ImageView) findViewById(R.id.traking_commande);
                                                traking_imageView.setBackgroundResource(R.drawable.animation_list);
                                                AnimationDrawable progressAnimation = (AnimationDrawable) traking_imageView.getBackground();
                                                progressAnimation.start();

                                                //ImageView traking_button = (ImageView) findViewById(R.id.traking_commande);
                                                traking_layout.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        Log.d(TAG, "button traking clicked");
                                                        traking = true;
                                                        Intent traking_intent = new Intent(getApplicationContext(), TrakingCommandeActivity.class);
                                                        traking_intent.putExtra("latitude", lastLatitude);
                                                        traking_intent.putExtra("longitude", lastLongitude);
                                                        traking_intent.putExtra("commandeId", commandid);
                                                        //activityResultLauncher.launch(traking_intent);
                                                        startActivity(traking_intent);
                                                    }
                                                });

                                            } else if (object.getString("CommandeStatus").equals("Encaisser")
                                                    || object.getString("CommandeStatus").equals("Fin")
                                            ) {

                                                LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                                                traking_layout.setVisibility(View.GONE);
                                                Intent rate_intent = new Intent(getApplicationContext(),
                                                        CommandeRateActivity.class);
                                                rate_intent.putExtra("commande", object.toString());
                                                //activityResultLauncher.launch(traking_intent);
                                                //activityResultLauncher.launch(rate_intent);
                                                startActivity(rate_intent);

                                            } else if (object.getString("CommandeStatus").equals("Annuler")) {

                                                Intent annuler_intent = new Intent(getApplicationContext(), CommandeAnnulerActivity.class);
                                                annuler_intent.putExtra("commandeId", commandid);
                                                //activityResultLauncher.launch(traking_intent);
                                                activityResultLauncher.launch(annuler_intent);

                                            } else if (object.getString("CommandeStatus").equals("Attente")
                                                    || object.getString("CommandeStatus").equals("Prete")
                                                    || object.getString("CommandeStatus").equals("Picket")
                                            ) {

                                                LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                                                traking_layout.setVisibility(View.VISIBLE);
                                                traking_layout.bringToFront();
                                                ImageView traking_imageView = (ImageView) findViewById(R.id.traking_commande);
                                                traking_imageView.setBackgroundResource(R.drawable.animation_list);
                                                AnimationDrawable progressAnimation = (AnimationDrawable) traking_imageView.getBackground();
                                                progressAnimation.start();

                                                //ImageView traking_button = (ImageView) findViewById(R.id.traking_commande);
                                                traking_layout.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        Log.d(TAG, "button traking clicked");
                                                        traking = true;
                                                        Intent traking_intent = new Intent(getApplicationContext(), TrakingCommandeActivity.class);
                                                        traking_intent.putExtra("latitude", lastLatitude);
                                                        traking_intent.putExtra("longitude", lastLongitude);
                                                        traking_intent.putExtra("commandeId", commandid);
                                                        //activityResultLauncher.launch(traking_intent);
                                                        startActivity(traking_intent);
                                                    }
                                                });

                                            }
                                            //}
                                        } else if (object.getString("Status").equals("Libre")) {

                                            LinearLayout traking_layout = (LinearLayout) findViewById(R.id.traking_commande_layout);
                                            traking_layout.setVisibility(View.GONE);

                                        }
                                    }
                                }
                            }catch (JSONException e){
                                e.printStackTrace();
                            }
                        }
                    });



                }
            }
        });


    }





    void initProfile(){

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            String url = profileDataBase.getProfileData().getString("Photo");
            //Bitmap myBitmap = null;

            new Thread(() -> {
                // do your stuff
                Bitmap myBitmap = null;
                try {

                    URL myurl = new URL(url);
                    myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                }catch (IOException e){
                    e.getMessage();
                }
                Bitmap finalMyBitmap = myBitmap;
                runOnUiThread(() -> {
                    // do onPostExecute stuff
                    ImageView profileImage = (ImageView) findViewById(R.id.imageview_profile);
                    assert finalMyBitmap != null;
                    profileImage.setImageBitmap(getRoundedCornerBitmap(finalMyBitmap, 50));
                });
            }).start();

        }catch (JSONException e){
            e.getMessage();
        }


    }




    public void initEtablissementPreferer(){

        String token = "";
        String ident = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);

        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            token = profileDataBase.getProfileData().getString("Token");
        }catch (JSONException e){
            e.getMessage();
        }


        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token", token)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_get_etablissement_preferer")
                .post(requestBody)
                .build();


                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        if (BuildConfig.DEBUG) {
                            Log.d("BELKACEM", "failed to succeed");
                        }
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        if (response.isSuccessful()) {
                            if (BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "successfull response");
                            }
                            String resultPhone = response.body().string();
                            if (BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "server response : " + resultPhone);
                            }
                            try {
                                JSONArray jsonArray = new JSONArray(resultPhone);
                                preferer_count = jsonArray.length();
                                //if (jsonArray.length() == 0) {
                                //    afficher_etablissement_preferer(preferer_count);
                                //} else {
                                //    afficher_etablissement_preferer(preferer_count);
                                //}
                                View view = (View) findViewById(R.id.include_preferer);
                                myListView = (ListView) view.findViewById(R.id.prefererListview);
                                myListView.setOnItemClickListener(mapsActivity);
                                myListView.setOnItemLongClickListener(mapsActivity);

                                list = new ArrayList<HashMap<String, String>>();
                                HashMap<String, String> element;

                                for (int i = 0; i < jsonArray.length(); i++) {

                                    JSONObject etablissement = jsonArray.getJSONObject(i);

                                    element = new HashMap<String, String>();
                                    element.put("Etablissement", etablissement.getString("Etablissement"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Etablissement : " + etablissement.getString("Etablissement"));
                                    }
                                    element.put("Telephone", etablissement.getString("Telephone"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Telephone : " + etablissement.getString("Telephone"));
                                    }
                                    element.put("Activite", etablissement.getString("Activite"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Activite : " + etablissement.getString("Activite"));
                                    }
                                    element.put("Pseudo", etablissement.getString("Etablissement_pseudo"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Pseudo : " + etablissement.getString("Etablissement_pseudo"));
                                    }

                                    element.put("Ref", etablissement.getString("Etablissement_ref"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Ref : " + etablissement.getString("Etablissement_ref"));
                                    }
                                    element.put("Bdd", etablissement.getString("Etablissement_bdd"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Bdd : " + etablissement.getString("Etablissement_bdd"));
                                    }
                                    element.put("Latitude", etablissement.getString("Etablissement_lat"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Latitude : " + etablissement.getString("Etablissement_lat"));
                                    }
                                    element.put("Longitude", etablissement.getString("Etablissement_lng"));
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "Longitude : " + etablissement.getString("Etablissement_lng"));
                                    }
                                    //element.put("Status", String.valueOf(etablissement.getInt("Status")));
                                    list.add(element);
                                }

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {

                                        final String[] from = {"Etablissement", "Telephone", "Activite", "Status"};
                                        final int[] to = {R.id.etablissement_preferer, R.id.telephone_preferer, R.id.activite_preferer, R.id.status_preferer};

                                        prefererAdapter = new EtablissementPrefererAdapter(getApplicationContext(), list, R.layout.activity_maps, from, to);
                                        myListView.setAdapter(prefererAdapter);

                                        if(ma_commande_valider){
                                            ma_commande_valider = false;
                                            new AlertDialog.Builder(mapsActivity)
                                                    .setMessage("Votre Commande est prie en charge, un livreur est en chemin vers chez vous.!")
                                                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {

                                                        }
                                                    }).create().show();
                                        }

                                        if (jsonArray.length() == 0) {
                                            afficher_etablissement_preferer(preferer_count);
                                        } else {
                                            afficher_etablissement_preferer(preferer_count);
                                        }

                                   }
                                });

                            } catch (JSONException e) {
                                e.getMessage();
                            }

                        }
                    }
                });

            //}

        //}).start();

    }












    public void afficher_etablissement_preferer(int count){

        if (count != 0) {
            View preferer = (View) findViewById(R.id.include_preferer);
            if (preferer.getVisibility() == View.GONE) {
                preferer.setVisibility(View.VISIBLE);
            } else {
                preferer.setVisibility(View.GONE);
            }
        } else {
            new AlertDialog.Builder(mapsActivity)
                    .setMessage("Aucun Etablissement dans votre liste preferer")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface arg0, int arg1) {

                        }//end onClick()
                    }).create().show();
        }



    }







    public void effacerEtablissementPreferer(JSONObject object, int position){


        String token = "";
        String ident = "";
        String etablissement = "";
        String ref = "";

        ProfileDataBase profileDataBase = new ProfileDataBase(this);

        try{
            ident = profileDataBase.getProfileData().getString("Ident");
            token = profileDataBase.getProfileData().getString("Token");
            etablissement = object.getString("Etablissement");
            ref = object.getString("Ref");
        }catch (JSONException e){
            e.getMessage();
        }


        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("ident", ident)
                .addFormDataPart("token", token)
                .addFormDataPart("etablissement", etablissement)
                .addFormDataPart("ref", ref)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_effacer_etablissement_preferer")
                .post(requestBody)
                .build();



        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (BuildConfig.DEBUG) {
                    Log.d("BELKACEM", "failed to succeed");
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        new AlertDialog.Builder(mapsActivity)
                                .setTitle("ERREURE")
                                .setMessage("une erreure c'est produite")
                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                    }
                                }).create().show();
                    }
                });

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    if (BuildConfig.DEBUG) {
                        Log.d("BELKACEM", "successfull response");
                    }
                    String resultPhone = response.body().string();
                    if (BuildConfig.DEBUG) {
                        Log.d("BELKACEM", "server response : " + resultPhone);
                    }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    JSONObject jsonObject = new JSONObject(resultPhone);
                                    if(jsonObject.getBoolean("success")){
                                        new AlertDialog.Builder(mapsActivity)
                                        .setMessage("Etablissement effacer avec success")
                                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface arg0, int arg1) {
                                                list.remove(position);
                                                prefererAdapter.notifyDataSetChanged();
                                            }//end onClick()
                                        }).create().show();
                        }else{
                            new AlertDialog.Builder(mapsActivity)
                                    .setMessage("une erreure cest produite, refaire operation ulterierement.")
                                    .setNegativeButton("Fermer", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface arg0, int arg1) {

                                        }//end onClick()
                                    }).create().show();
                        }
                                } catch (JSONException e) {
                                    e.getMessage();
                                }
                            }
                        });

                }
            }
        });

    }







    public void onClickIcon(View v){

        //switch(v.getId()) {

            //case R.id.imageview_profile:
                if(v.getId() == R.id.imageview_profile) {
                    Intent profile = new Intent(this, ProfileActivity.class);
                    startActivity(profile);
                 //   break;
                }


            //case R.id.imageview_history:
                if(v.getId() == R.id.imageview_history) {
                    //Intent hystory = new Intent(this, HistoryCommandeViewActivity.class);
                    //hystory.putExtra("CommandeId", actualCommandeId);
                    Intent historyInit = new Intent(this, Historique_Achats_Init_Activity.class);
                    startActivity(historyInit);
                  //  break;
                }


            //case R.id.imageview_magasin_preferer:
                if(v.getId() == R.id.imageview_magasin_preferer) {
                    initEtablissementPreferer();
                    /*
                    if (preferer_count != 0) {
                        View preferer = (View) findViewById(R.id.include_preferer);
                        if (preferer.getVisibility() == View.GONE) {
                            preferer.setVisibility(View.VISIBLE);
                        } else {
                            preferer.setVisibility(View.GONE);
                        }
                    } else {
                        new AlertDialog.Builder(mapsActivity)
                                .setMessage("Aucun Etablissement dans votre liste preferer")
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                    }//end onClick()
                                }).create().show();
                    }
*/
                  //  break;
                }


            //case R.id.fermer_preferer:
                if(v.getId() == R.id.fermer_preferer) {
                    View view = (View) findViewById(R.id.include_preferer);
                    view.setVisibility(View.GONE);
               //     break;
                }



       // }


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
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        //mMap.setMyLocationEnabled(true);
        //mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.setOnMyLocationButtonClickListener(this);
        mMap.setOnMyLocationClickListener(this);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.setOnCameraIdleListener(this);

        mMap.setOnMapLongClickListener(this);
        mMap.setOnMarkerClickListener(this);
        mMap.setOnCameraMoveStartedListener(this);


        View myLocationButton = mapView.findViewWithTag("GoogleMapMyLocationButton");
        //View myZoomControlsButton = mapView.findViewWithTag("GoogleMapZoomControlsButton");

        // and next place it, for exemple, on bottom right (as Google Maps app)
        //RelativeLayout.LayoutParams rzp = (RelativeLayout.LayoutParams)     myZoomControlsButton.getLayoutParams();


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
        LatLng algerie = new LatLng(36.750190, 3.471263);
        //mMap.addMarker(new MarkerOptions().position(algerie).title("Marker"));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(algerie));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(8));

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
                                mMap.addMarker(new MarkerOptions().position(new LatLng(lastKnownLocation.getLatitude(),
                                            lastKnownLocation.getLongitude())).title("Marker"));

                                CameraUpdate cu = CameraUpdateFactory.
                                        newLatLngZoom(new LatLng(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude()), DEFAULT_ZOOM);

                                mMap.animateCamera(cu);
;
                            }
                        } else {

                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "Current location is null. Using defaults.");
                                Log.e(TAG, "Exception: %s", task.getException());
                            }

                            CameraUpdate cu = CameraUpdateFactory.
                                    newLatLngZoom(defaultLocation, DEFAULT_ZOOM);
                            mMap.animateCamera(cu);
                            mMap.getUiSettings().setMyLocationButtonEnabled(false);
                        }
                    }
                });
            }
        } catch (SecurityException e)  {
            if (BuildConfig.DEBUG) {
                Log.e("Exception: %s", e.getMessage(), e);
            }
        }
    }







/*
    private void showCurrentPlace() {
        if (mMap == null) {
            return;
        }

        if (locationPermissionGranted) {
            // Use fields to define the data types to return.
            List<Place.Field> placeFields = Arrays.asList(Place.Field.NAME, Place.Field.ADDRESS,
                    Place.Field.LAT_LNG);

            // Use the builder to create a FindCurrentPlaceRequest.
            FindCurrentPlaceRequest request =
                    FindCurrentPlaceRequest.newInstance(placeFields);

            // Get the likely places - that is, the businesses and other points of interest that
            // are the best match for the device's current location.
            @SuppressWarnings("MissingPermission") final
            Task<FindCurrentPlaceResponse> placeResult =
                    placesClient.findCurrentPlace(request);
            placeResult.addOnCompleteListener (new OnCompleteListener<FindCurrentPlaceResponse>() {
                @Override
                public void onComplete(@NonNull Task<FindCurrentPlaceResponse> task) {
                    if (task.isSuccessful() && task.getResult() != null) {
                        FindCurrentPlaceResponse likelyPlaces = task.getResult();

                        // Set the count, handling cases where less than 5 entries are returned.
                        int count;
                        if (likelyPlaces.getPlaceLikelihoods().size() < M_MAX_ENTRIES) {
                            count = likelyPlaces.getPlaceLikelihoods().size();
                        } else {
                            count = M_MAX_ENTRIES;
                        }

                        int i = 0;
                        likelyPlaceNames = new String[count];
                        likelyPlaceAddresses = new String[count];
                        likelyPlaceAttributions = new List[count];
                        likelyPlaceLatLngs = new LatLng[count];

                        for (PlaceLikelihood placeLikelihood : likelyPlaces.getPlaceLikelihoods()) {
                            // Build a list of likely places to show the user.
                            likelyPlaceNames[i] = placeLikelihood.getPlace().getName();
                            likelyPlaceAddresses[i] = placeLikelihood.getPlace().getAddress();
                            likelyPlaceAttributions[i] = placeLikelihood.getPlace()
                                    .getAttributions();
                            likelyPlaceLatLngs[i] = placeLikelihood.getPlace().getLatLng();

                            i++;
                            if (i > (count - 1)) {
                                break;
                            }
                        }

                        // Show a dialog offering the user the list of likely places, and add a
                        // marker at the selected place.
                        MapsActivity.this.openPlacesDialog();
                    }
                    else {
                        Log.e(TAG, "Exception: %s", task.getException());
                    }
                }
            });
        } else {
            // The user has not granted permission.
            Log.i(TAG, "The user did not grant location permission.");

            // Add a default marker, because the user hasn't selected a place.
            mMap.addMarker(new MarkerOptions()
                    .title("titre")//getString(R.string.default_info_title))
                    .position(defaultLocation)
                    .snippet("snippet"));//getString(R.string.default_info_snippet)));

            // Prompt the user for permission.
            getLocationPermission();
        }
    }
*/






    private void openPlacesDialog() {
        // Ask the user to choose the place where they are now.
        DialogInterface.OnClickListener listener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // The "which" argument contains the position of the selected item.
                LatLng markerLatLng = likelyPlaceLatLngs[which];
                String markerSnippet = likelyPlaceAddresses[which];
                if (likelyPlaceAttributions[which] != null) {
                    markerSnippet = markerSnippet + "\n" + likelyPlaceAttributions[which];
                }

                // Add a marker for the selected place, with an info window
                // showing information about that place.
                mMap.addMarker(new MarkerOptions()
                        .title(likelyPlaceNames[which])
                        .position(markerLatLng)
                        .snippet(markerSnippet));

                // Position the map's camera at the location of the marker.
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(markerLatLng,
                        DEFAULT_ZOOM));
            }
        };

        // Display the dialog.
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("titre")//R.string.pick_place)
                .setItems(likelyPlaceNames, listener)
                .show();
    }










/*
    public void ma_position_actuel(){

    }


    @Override
    public void onClick(View view) {

    }
*/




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






    @Override
    public boolean onMyLocationButtonClick() {
        // Turn on the My Location layer and the related control on the map.
        //updateLocationUI();

        // Get the current location of the device and set the position of the map.
        getDeviceLocation();

        return false;
    }






    @Override
    public void onMyLocationClick(@NonNull Location location) {
        getDeviceLocation();
    }







    public void rechercheEtablissementsSurMap(){

        if(mMap.getCameraPosition().zoom < 8){
            return;
        }
        String token = "";
        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        try {
            token = profileDataBase.getProfileData().getString("Token");
        }catch (JSONException e){
            e.getMessage();
        }
        mMap.clear();

        LatLngBounds bounds = mMap.getProjection().getVisibleRegion().latLngBounds;

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("token", token)
                .addFormDataPart("latmax", String.valueOf(bounds.northeast.latitude))
                .addFormDataPart("lngmax", String.valueOf(bounds.northeast.longitude))
                .addFormDataPart("latmin", String.valueOf(bounds.southwest.latitude))
                .addFormDataPart("lngmin", String.valueOf(bounds.southwest.longitude))
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_explorations")
                .post(requestBody)
                .build();

        new Thread(new Runnable() {
            @Override
            public void run() {

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        if(BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "failed to connect to server" );
                        }
                        e.printStackTrace();
                        //erreureConnexion(call);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                        new AlertDialog.Builder(mapsActivity)
                                .setTitle("ERREURE")
                                .setMessage("une erreur est survenue")
                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                    }
                                }).create().show();
                            }
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        final String myresponse = URLDecoder.decode(response.body().string(),"UTF-8");

                        if(BuildConfig.DEBUG) {
                            Log.e("ClientHTTPrequest", "server response : " + myresponse);
                        }

                        try {

                            myHash = new HashMap<String, JSONObject>();

                            JSONObject jsonResponse = new JSONObject(myresponse);

                            JSONArray arrayResponse = jsonResponse.getJSONArray("rslt");// = JsonArray(myresponse);

                            //mMap.clear();

                            for(int i = 0 ; i < arrayResponse.length() ; i++){

                                JSONObject object = arrayResponse.getJSONObject(i);

                                if (BuildConfig.DEBUG) {
                                    Log.e("ClientHTTPrequest", "pseudo : " + object.getString("Pseudo"));
                                    Log.e("ClientHTTPrequest", "telephone : " + object.getString("Telephone"));
                                    Log.e("ClientHTTPrequest", "etablissement : " + object.getString("Etablissement"));
                                    Log.e("ClientHTTPrequest", "activite : " + object.getString("Activite"));
                                    Log.e("ClientHTTPrequest", "latitude : " + object.getDouble("Latitude"));
                                    Log.e("ClientHTTPrequest", "longitude : " + object.getDouble("Longitude"));
                                    Log.e("ClientHTTPrequest", "devanture : " + object.getString("Devanture"));
                                    Log.e("ClientHTTPrequest", "logo : " + object.getString("Logo"));
                                }

                                //mMap.clear();
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            MarkerOptions options = new MarkerOptions().
                                                    position(new LatLng(object.getDouble("Latitude"),
                                                    object.getDouble("Longitude"))).
                                                    title(object.getString("Etablissement"));
                                                    if(object.getString("Activite").toString().equals("superette"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_superette));
                                                    else if(object.getString("Activite").toString().equals("parfumerie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_parfumerie));
                                                    else if(object.getString("Activite").toString().equals("datterie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_dattes));
                                                    else if(object.getString("Activite").toString().equals("miellerie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_miels));
                                                    else if(object.getString("Activite").toString().equals("boucherie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_boucher));
                                                    else if(object.getString("Activite").toString().equals("poissonnerie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_poissonnier));
                                                    else if(object.getString("Activite").toString().equals("voleilles"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_volailles));
                                                    else if(object.getString("Activite").toString().equals("fruitsetlegumes"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_fruitsetlegumes));
                                                    else if(object.getString("Activite").toString().equals("artisanat"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_marker_artisanat));
                                                    else if(object.getString("Activite").toString().equals("bijouterie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_bijouterie));
                                                    else if(object.getString("Activite").toString().equals("poterie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_poterie));
                                                    else if(object.getString("Activite").toString().equals("couturier"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_styliste));
                                                    else if(object.getString("Activite").toString().equals("vannerie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_vannerie));
                                                    else if(object.getString("Activite").toString().equals("ebenisterie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_ebenisterie));
                                                    else if(object.getString("Activite").toString().equals("tapisserie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_tapisserie));
                                                    else if(object.getString("Activite").toString().equals("styliste"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_styliste));
                                                    //else if(object.getString("Activite").toString().equals("kabyle"))
                                                    //    options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_styliste));
                                                    //else if(object.getString("Activite").toString().equals("algeroise"))
                                                    //    options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_styliste));
                                                    //else if(object.getString("Activite").toString().equals("constantinoise"))
                                                    //    options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_styliste));
                                                    else if(object.getString("Activite").toString().equals("bio_cosmetiques"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_bio_marker));
                                                    else if(object.getString("Activite").toString().equals("patisserie"))
                                                        options.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_emplacement_patisserie));
                                            myHash.put(object.getString("Etablissement"), object);
                                            Marker marker ;
                                            marker = mMap.addMarker(options);

                                        }catch (JSONException e){
                                            e.getMessage();
                                        }
                                    }
                                });

                            }

                        }catch (JSONException e){
                            e.getMessage();
                        }
                        //messageFromServer = myresponse;
                        //tokenToServerResponse.onTokenToServerResponse(messageFromServer);
                    }
                });
            }
        }).start();

    }






    @Override
    public void onCameraIdle() {

        rechercheEtablissementsSurMap();

    }




    @Override
    public void onCameraMoveStarted(int i) {
        relative_etablissement.setVisibility(View.GONE);
    }




    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {

    }








    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        marker.showInfoWindow();

        JSONObject object = myHash.get(marker.getTitle());

        try {

            if (BuildConfig.DEBUG) {

                Log.e("ClientHTTPrequest", "pseudo : " + object.getString("Pseudo"));
                Log.e("ClientHTTPrequest", "telephone : " + object.getString("Telephone"));
                Log.e("ClientHTTPrequest", "etablissement : " + object.getString("Etablissement"));
                Log.e("ClientHTTPrequest", "activite : " + object.getString("Activite"));
                Log.e("ClientHTTPrequest", "latitude : " + object.getDouble("Latitude"));
                Log.e("ClientHTTPrequest", "longitude : " + object.getDouble("Longitude"));
                Log.e("ClientHTTPrequest", "devanture : " + object.getString("Devanture"));
                Log.e("ClientHTTPrequest", "logo : " + object.getString("Logo"));

            }

            String logoUrl = object.getString("Logo").substring(1);
            String devUrl = object.getString("Devanture").substring(1);

            String finalLogoUrl = "https://elkoffa.com" + logoUrl;
            String finalDevUrl = "https://elkoffa.com" + devUrl;

            new UploadPhotoFromUrl(this).uploadPhoto( MapsActivity.this, finalDevUrl, imageview);
            new UploadPhotoFromUrl(this).uploadPhoto( MapsActivity.this, finalLogoUrl, imageviewlogo);

            activite.setText(object.getString("Activite"));
            telephone.setText(object.getString("Telephone"));
            etablissement.setText(object.getString("Etablissement"));
            relative_etablissement.setVisibility(View.VISIBLE);

            visiter_etablissement.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent etablissementActivity = new Intent(getApplicationContext(), EtablissementActivity.class);
                    etablissementActivity.putExtra("etablissement", object.toString());
                    startActivity(etablissementActivity);
                }
            });

            Button ajouterEtablissement = (Button) findViewById(R.id.ajouter_etablissement);
            ajouterEtablissement.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addEtablissementPreferer(object);
                }
            });


        }catch (JSONException e){
            e.getMessage();
        }

        return true;
    }









    public void sendRegistrationToServer(String token){



        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        JSONObject object = profileDataBase.getProfileData();
        try {
            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("pseudo", object.getString("Pseudo"))
                    .addFormDataPart("token", object.getString("Token"))
                    .addFormDataPart("androidToken", token)
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_save_token")
                    .post(requestBody)
                    .build();


            //new Thread(new Runnable() {
            //    @Override
            //    public void run() {


                    client.newCall(request).enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            if (BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "failed to succeed");
                            }
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            if (response.isSuccessful()) {
                                String resultPhone = response.body().string();

                                try {
                                    JSONObject jsonOb = new JSONObject(resultPhone);
                                    if (jsonOb.has("result")) {
                                        String resultat = jsonOb.getString("result");

                                    } else {
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }

                        }
                    });

                //}
            //}).start();


        }catch (JSONException e){
            e.printStackTrace();
        }

    }




    public static Bitmap getRoundedCornerBitmap(Bitmap bitmap, int pixels) {
        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap
                .getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);
        final float roundPx = bitmap.getWidth() / 2;

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }






    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

        if (BuildConfig.DEBUG) {
            Log.e(TAG, "on click item from list : " + list.get(position).get("Etablissement"));
        }

        JSONObject object = new JSONObject();
        try{
            object.put("Pseudo",list.get(position).get("Pseudo"));
            object.put("Etablissement",list.get(position).get("Etablissement"));
            object.put("Ref",list.get(position).get("Ref"));
            object.put("Activite",list.get(position).get("Activite"));
            object.put("Telephone",list.get(position).get("Telephone"));
            object.put("Bdd",list.get(position).get("Bdd"));
            object.put("Latitude",list.get(position).get("Latitude"));
            object.put("Longitude",list.get(position).get("Longitude"));

        }catch (JSONException e){
            e.getMessage();
        }

        new AlertDialog.Builder(mapsActivity)
                .setMessage("Visitez Etablissement")
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface arg0, int arg1) {
                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "on click item from list : " + list.get(position).get("Etablissement"));
                        }
                        //Intent etablissementActivity = new Intent(MapsActivity.this, EtablissementActivity.class);
                        Intent etablissementActivity = new Intent(getApplicationContext(), EtablissementActivity.class);

                        etablissementActivity.putExtra("etablissement", object.toString());
                        startActivity(etablissementActivity);
                    }//end onClick()
                }).setNegativeButton("Fermer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        }).create().show();

    }








    public void addEtablissementPreferer(JSONObject object) {

        try {

            ProfileDataBase profileDataBase = new ProfileDataBase(this);
            //String ref = "";
            String etablissement = "";
            String etablissementRef = "";
            String devanture = "";
            String logo = "";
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
                Log.d(TAG, "etablissement object : " + object.toString());
                Log.d(TAG, "profile object : " + profileDataBase.getProfileData().toString());
            }
            etablissement = object.getString("Etablissement");
            etablissementPseudo = object.getString("Pseudo");
            etablissementRef = object.getString("Ref");
            etablissement_bdd = object.getString("Bdd");
            etablissement_lat = object.getDouble("Latitude");
            etablissement_lng = object.getDouble("Longitude");
            telephone = object.getString("Telephone");
            monactivity = object.getString("Activite");
            devanture = object.getString("Devanture");
            logo = object.getString("Logo");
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
                    .addFormDataPart("logo", logo)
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
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            new AlertDialog.Builder(mapsActivity)
                                    .setTitle("ERREURE")
                                    .setMessage("Une erreure c'est produite.")
                                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {

                                        }
                                    }).create().show();
                        }
                    });
                }

                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                    assert response.body() != null;
                    String myresponse = URLDecoder.decode(response.body().string(), "UTF-8");
                    final String myrespons = myresponse.replaceAll("%", "");

                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : " + myrespons);
                    }


                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try{
                                    JSONObject resultObject = new JSONObject(myrespons);
                                    if(resultObject.getBoolean("success")){

                                        new AlertDialog.Builder(mapsActivity)
                                            .setMessage("Etablissement enregistrer sur votre liste preferer")
                                            .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface arg0, int arg1) {
                                                try {
                                                    HashMap<String, String> element = new HashMap<String, String>();
                                                    element.put("Etablissement", object.getString("Etablissement"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Etablissement : " + object.getString("Etablissement"));
                                                    }
                                                    element.put("Telephone", object.getString("Telephone"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Telephone : " + object.getString("Telephone"));
                                                    }
                                                    element.put("Activite", object.getString("Activite"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Activite : " + object.getString("Activite"));
                                                    }
                                                    element.put("Pseudo", object.getString("Pseudo"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Pseudo : " + object.getString("Pseudo"));
                                                    }

                                                    element.put("Ref", object.getString("Ref"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Ref : " + object.getString("Ref"));
                                                    }
                                                    element.put("Bdd", object.getString("Bdd"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Bdd : " + object.getString("Bdd"));
                                                    }
                                                    element.put("Latitude", object.getString("Latitude"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Latitude : " + object.getString("Latitude"));
                                                    }
                                                    element.put("Longitude", object.getString("Longitude"));
                                                    if (BuildConfig.DEBUG) {
                                                        Log.w(TAG, "Longitude : " + object.getString("Longitude"));
                                                    }
                                                    //element.put("Status", String.valueOf(etablissement.getInt("Status")));
                                                    list.add(element);
                                                    prefererAdapter.notifyDataSetChanged();

                                                    //RelativeLayout layout = (RelativeLayout) findViewById(R.id.relative_etablissement);
                                                    relative_etablissement.setVisibility(View.GONE);
                                                }catch (JSONException e){
                                                    e.getMessage();
                                                }


                                        }//end onClick()
                                    }).create().show();
                        }else{
                            new AlertDialog.Builder(mapsActivity)
                                    .setMessage("Une cest produite veuillez reessayer plus tard.")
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


        } catch (JSONException e) {
            e.getMessage();
        }
    }








    @Override
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

        JSONObject object = new JSONObject();
        try{
            object.put("Etablissement",list.get(position).get("Etablissement"));
            object.put("Ref",list.get(position).get("Ref"));
        }catch (JSONException e){
            e.getMessage();
        }

        new AlertDialog.Builder(mapsActivity)
                .setMessage("Voulez-vous vraiment effacer cet Etablissement?")
                .setPositiveButton("Oui", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface arg0, int arg1) {
                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "on click item from list : " + list.get(position).get("Etablissement"));
                        }
                        effacerEtablissementPreferer(object, position);
                    }//end onClick()
                }).setNegativeButton("Fermer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        }).create().show();
        return true;
    }

    @Override
    public void onPongListener(long latence) {

    }

    @Override
    public void onSocketConnexionListener(boolean connected) {

    }

    @Override
    public void onSocketIoDeconnectionListener(boolean connect) {

    }

    @Override
    public void onSocketIoNewMessageListener(JSONObject message) {

    }





    @Override
    public void osSocketIoCommandePicketListener(JSONObject jsonPicket) {

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

        if(MyApplication.isInterestingActivityVisible()) {

            Intent encaisser = new Intent(Quick.ACTION_TACKING_ETAPE);
            encaisser.putExtra("Status", "Picket");
            sendBroadcast(encaisser);

            Snackbar.make(coordinatorLayout ,"Commande est prete", Snackbar.LENGTH_LONG)

                    .setAction("Ok", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    }).show();

        }else{
            SendNotification send = new SendNotification(this);
            send.picket();
        }


    }





    @Override
    public void onSocketIoCommandePreteListener(JSONObject jsonPrete) {

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

        if(MyApplication.isInterestingActivityVisible()) {

            Intent encaisser = new Intent(Quick.ACTION_TACKING_ETAPE);
            encaisser.putExtra("Status", "Prete");
            sendBroadcast(encaisser);

            Snackbar.make(coordinatorLayout ,"Commande est prete", Snackbar.LENGTH_LONG)

                    .setAction("Ok", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    }).show();

        }else {

            SendNotification send = new SendNotification(this);
            send.prete();

        }

    }





    @Override
    public void onSocketIoCommandeValiderListener(JSONObject object) {

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

        if(MyApplication.isInterestingActivityVisible()) {

            Intent encaisser = new Intent(Quick.ACTION_TACKING_ETAPE);
            encaisser.putExtra("Status", "Route");
            sendBroadcast(encaisser);

            Snackbar.make(coordinatorLayout ,"Commande est sur la route", Snackbar.LENGTH_LONG)

                    .setAction("Ok", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                        }
                    }).show();

        }else{

            SendNotification send = new SendNotification(this);
            send.route();

        }


    }





    @Override
    public void onSocketIoTrakingListener(JSONObject trakingObject) {

        try {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "traking commande latitude : " + trakingObject.getDouble("Latitude"));

                Log.d(TAG, "traking commande longitude : " + trakingObject.getDouble("Longitude"));
            }

            lastLatitude = trakingObject.getDouble("Latitude");
            lastLongitude = trakingObject.getDouble("Longitude");

        }catch (JSONException e){
            e.getMessage();
        }

        if(MyApplication.isInterestingActivityVisible()) {
            //if (traking) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "traking........commande.....");
            }
                Intent traking_broadcast = new Intent(Quick.ACTION_TACKING_GEO);
                traking_broadcast.putExtra("latitude", lastLatitude);
                traking_broadcast.putExtra("longitude", lastLongitude);
                sendBroadcast(traking_broadcast);
            //}
        }

    }



    @Override
    public void onSocketIoCommandeArriverListener(JSONObject jsonArriver) {

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

        if(MyApplication.isInterestingActivityVisible()) {

            Intent encaisser = new Intent(Quick.ACTION_TACKING_ETAPE);
            encaisser.putExtra("Status", "Arriver");
            sendBroadcast(encaisser);

        }else{

            SendNotification send = new SendNotification(this);
            send.arriver();

        }

        Snackbar.make(coordinatorLayout ,"Votre Commande est Arrivée", Snackbar.LENGTH_LONG)

                .setAction("Ok", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                    }
                }).show();

    }






    @Override
    public void onSocketIoCommandeEncaisserListener(JSONObject jsonEncaisser) {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "on commande encaisser listener : " + jsonEncaisser.toString());
        }

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

        if(MyApplication.isInterestingActivityVisible()) {

            Intent encaisser = new Intent(Quick.ACTION_TACKING_ETAPE);
            encaisser.putExtra("Status", "Encaisser");
            sendBroadcast(encaisser);

            Intent rate = new Intent(this, CommandeRateActivity.class);
            rate.putExtra("commande", jsonEncaisser.toString());
            startActivity(rate);


        }else{

            SendNotification send = new SendNotification(this);
            send.encaisser();

        }

        Snackbar.make(coordinatorLayout ,"Commande est Encaissé", Snackbar.LENGTH_LONG)

                .setAction("Ok", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                    }
                }).show();
        
    }





    @Override
    public void onInternetStatusChange(boolean internet) {
        Log.d(TAG, "Connection Internet : " + internet);

        if (!internet) {
            //deconnecter = true;
            internet_connected = false;
            if(deconnecter == 0) {
                reconnecter = 0;
                //View coordinatorLayout = (View) findViewById(R.id.activity_main);
                Snackbar.make(coordinatorLayout,
                        "Probleme de connection a internet",
                        Snackbar.LENGTH_LONG
                ).show();
            }
            deconnecter++;
            Log.d(TAG, "Connection Internet : " + internet);

        } else {

            internet_connected = true;
            if(reconnecter == 0) {
                deconnecter = 0;
                //View coordinatorLayout = (View) findViewById(R.id.activity_main);
                Snackbar.make(coordinatorLayout,
                        "Connection internet retablie",
                        Snackbar.LENGTH_LONG
                ).show();
            }
            reconnecter++;
        }
    }



    @Override
    public void onLostInternetConnectionListener(boolean lost) {
        if(lost){
            if(lostCount == 0) {
                Snackbar.make(
                        coordinatorLayout
                        , "La connection a internet est perdue"
                        , Snackbar.LENGTH_LONG
                ).show();
                recoveryCount = 0 ;
            }
            lostCount++;
            //connectivityChecking.callDoEvent();
        }
    }



    @Override
    public void onRecoveryInternetConnectionListener(boolean recovered) {
        if(recovered){
            if(recoveryCount == 0) {
                Snackbar.make(
                        coordinatorLayout
                        , "La connection a internet est retablie"
                        , Snackbar.LENGTH_LONG
                ).show();
                lostCount = 0 ;
            }
            recoveryCount++;
            //connectivityChecking.callDoEvent();
        }

    }




    @Override
    public void onSocketIoCommandeAnnulerListener(JSONObject commandeAnnuler) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Commande Annuler : " + commandeAnnuler);
        }

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();

  //      if(MyApplication.isInterestingActivityVisible()) {

            Intent annuler = new Intent(Quick.ACTION_TACKING_ETAPE);
            annuler.putExtra("Status", "Annuler");
            sendBroadcast(annuler);

            Intent intentAnnuler = new Intent(this, CommandeAnnulerActivity.class);
            activityResultLauncher.launch(intentAnnuler);
/*
        }else{

            SendNotification send = new SendNotification(this);
            send.annuler();

        }
        */
/*
        Snackbar.make(coordinatorLayout ,"Votre commande est annulée", Snackbar.LENGTH_LONG)

                .setAction("Ok", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                    }
                }).show();
*/

    }


}
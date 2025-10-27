package com.residence.elkoffa;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.android.datatransport.runtime.BuildConfig;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import static androidx.core.content.ContextCompat.checkSelfPermission;

public class MyLocation implements
        com.google.android.gms.location.LocationListener,
        LocationListener,
        ActivityCompat.OnRequestPermissionsResultCallback {

    private static final int MY_PERMISSIONS_REQUEST_ACCESS_LOCATION = 1;
    private static final String TAG = MyLocation.class.getSimpleName();
    private Location mLastLocation;
    private LocationRequest mLocationRequest;
    double lat, lng;
    private MyLocationCallback mLocationCallback;
    private Context context;
    private LocationManager locationManager;
    private Resources _resources;
    private Activity _activity;
    private FusedLocationProviderClient locationProviderClient;
    private String provider;
    private SettingsClient mSettingsClient;
    private LocationCallback locationCallback;
    private LocationSettingsRequest mLocationSettingsRequest;
    private Boolean mRequestingLocationUpdates;
    private static final int REQUEST_CHECK_SETTINGS = 0x1;





    public abstract interface MyLocationCallback {
        public void handleNewLocation(Location location);
    }

    public void setOnLocationChanged(MyLocationCallback lcallback) {
        mLocationCallback = lcallback;
    }


    public MyLocation(Context cntxt, Resources resources, Activity activity) {

        _resources = resources;
        this.context = cntxt;
        this._activity = activity;
        mRequestingLocationUpdates = false;

        locationProviderClient = LocationServices.getFusedLocationProviderClient(context);
        mSettingsClient = LocationServices.getSettingsClient(context);

        createLocationCallback();
        createLocationRequest();
        buildLocationSettingsRequest();

        if (Build.VERSION.SDK_INT < 22) {
            if (!checkPermission()) {
                if (BuildConfig.DEBUG) {
                    Log.d("LOCATIONPROVIDER", "le resultat de la permission : " + checkPermission());
                }
                dialogAlert();
            }
        }

        if (Build.VERSION.SDK_INT > 22) {
            startLocationUpdates();
        }

        if (Build.VERSION.SDK_INT < 23) {
            startUpdateSdkVer23();
        }
    }


    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                super.onLocationResult(locationResult);
                mLastLocation = locationResult.getLastLocation();
                mLocationCallback.handleNewLocation(mLastLocation);
            }
        };
    }


    private void createLocationRequest() {
        mLocationRequest = LocationRequest.create();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY);
        mLocationRequest.setInterval(1000 * 60 * 3); // Update location every seconde.
        mLocationRequest.setFastestInterval(1000 * 5);
        mLocationRequest.setSmallestDisplacement(20);
    }


    private void buildLocationSettingsRequest() {
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
        builder.addLocationRequest(mLocationRequest);
        mLocationSettingsRequest = builder.build();
        //task = mSettingsClient.checkLocationSettings(builder.build());

    }


    /**
     * Requests location updates from the FusedLocationApi. Note: we don't call this unless location
     * runtime permission has been granted.
     */

    private void startLocationUpdates() {
/*
        if(Build.VERSION.SDK_INT >= 22){
            startUpdateSDK22();
        }
*/
        if (checkSelfPermission(this.context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(this.context, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(_activity,
                    android.Manifest.permission.ACCESS_FINE_LOCATION)) {
                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
            } else {
                // No explanation needed; request the permission
                ActivityCompat.requestPermissions(_activity,
                        new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                        MY_PERMISSIONS_REQUEST_ACCESS_LOCATION);

                // MY_PERMISSIONS_REQUEST_READ_CONTACTS is an
                // app-defined int constant. The callback method gets the
                // result of the request.
            }
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        } else {

            locationProviderClient.requestLocationUpdates(mLocationRequest, locationCallback, Looper.myLooper());
        }
    }




    private boolean checkPermission() {

        if (checkSelfPermission(this.context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(this.context,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return false;
        } else {
            return true;
        }

    }


    private void startUpdateSdkVer23() {

        // Begin by checking if the device has the necessary location settings.
        mSettingsClient.checkLocationSettings(mLocationSettingsRequest)
                .addOnSuccessListener(_activity, new OnSuccessListener<LocationSettingsResponse>() {
                    @Override
                    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
                        if (BuildConfig.DEBUG) {
                            Log.i(TAG, "All location settings are satisfied.");
                        }

                        //noinspection MissingPermission

                        if(checkPermission())
                            locationProviderClient.requestLocationUpdates(mLocationRequest,
                                    locationCallback, Looper.myLooper());

                    }
                })

                .addOnFailureListener(_activity, new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        int statusCode = ((ApiException) e).getStatusCode();
                        switch (statusCode) {
                            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                                if(BuildConfig.DEBUG) {
                                    Log.i(TAG, "Location settings are not satisfied. Attempting to upgrade " +

                                            "location settings ");
                                }
                                try {
                                    //Show the dialog by calling startResolutionForResult(), and check the
                                    //result in onActivityResult().
                                    ResolvableApiException rae = (ResolvableApiException) e;
                                    rae.startResolutionForResult(_activity, REQUEST_CHECK_SETTINGS);
                                } catch (IntentSender.SendIntentException sie) {
                                    if (BuildConfig.DEBUG) {
                                        Log.i(TAG, "PendingIntent unable to execute request.");
                                    }
                                }

                                break;

                            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                String errorMessage = "Location settings are inadequate, and cannot be " +
                                        "fixed here. Fix in Settings.";
                                if(BuildConfig.DEBUG) {
                                    Log.e(TAG, errorMessage);
                                }
                                Toast.makeText(_activity, errorMessage, Toast.LENGTH_LONG).show();
                                mRequestingLocationUpdates = false;
                        }

                        //restartUpdate();
                    }
                });
    }




/*
    private void restartUpdate(){
        startUpdateSdkVer23();
    }
*/




    private void dialogAlert(){

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this.context);
        alertDialogBuilder.setMessage(_resources.getString(R.string.newLocationProvider1));

        alertDialogBuilder.setPositiveButton(_resources.getString(R.string.newLocationProviderActiver),
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent callGPSseting = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        context.startActivity(callGPSseting);
                        //System.exit(0);
                    }
                });

        alertDialogBuilder.setNegativeButton(_resources.getString(R.string.newLocationProviderAnnuler),
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //Log.d("NewLocationProvider : ","locatiosation pas activer");
                        System.exit(0);
                    }

                });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();

    }



    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[],
                                           int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_ACCESS_LOCATION: {
                //if (grantResults.length > 0
                if((permissions[0].equals(android.Manifest.permission.ACCESS_FINE_LOCATION) &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED) &&
                        (permissions[1].equals(android.Manifest.permission.ACCESS_FINE_LOCATION) &&
                                grantResults[1] == PackageManager.PERMISSION_GRANTED)){
                    // La permission est garantie
                }else {
                    // La permission est refusée
                    ActivityCompat.requestPermissions(_activity,new String[]{Manifest.permission.ACCESS_FINE_LOCATION},MY_PERMISSIONS_REQUEST_ACCESS_LOCATION);
                }
                return;
            }
        }
    }





    @Override
    public void onLocationChanged(Location location) {
        lat = location.getLatitude();
        lng = location.getLongitude();
        mLocationCallback.handleNewLocation(location);
    }



    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {
        if(BuildConfig.DEBUG) {
            Log.d("BELKACEM", "onstatuschanged aficher le string : " + s);
            Log.d("BELKACEM", "onstatuschanged aficher le int : " + s);
        }
    }



    @Override
    public void onProviderEnabled(String s) {
        if(BuildConfig.DEBUG) {
            Log.d("BELKACEM", "on provider enabled : " + s);
        }if(checkPermission())
            locationProviderClient.requestLocationUpdates(mLocationRequest,locationCallback ,Looper.myLooper() );
    }




    @Override
    public void onProviderDisabled(String provider) {
        if(BuildConfig.DEBUG) {
            Log.d("BELKACEM", "on provider disabaled : " + provider);
        }
        locationProviderClient.removeLocationUpdates(locationCallback);
    }



}

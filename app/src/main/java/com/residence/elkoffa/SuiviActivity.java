package com.residence.elkoffa;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.AnimationDrawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;

public class SuiviActivity extends AppCompatActivity implements ConnectionService.Callbacks {

    private static final String TAG = SuiviActivity.class.getSimpleName();
    AnimationDrawable rocketAnimation;
    private ConnectionService myService;
    private boolean myBoundService;
    private ServiceConnection myServiceConnection;
    private ConnectionService.MyBinder myBinder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.suivi_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        ImageView rocketImage = (ImageView) findViewById(R.id.image_anim);
        rocketImage.setBackgroundResource(R.drawable.animation_list);
        rocketAnimation = (AnimationDrawable) rocketImage.getBackground();
        rocketAnimation.start();
        //rocketImage.setOnClickListener(new View.OnClickListener() {
        //    @Override
        //    public void onClick(View view) {
                //rocketAnimation.start();
        //    }
        //});

        myServiceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                myBinder = (ConnectionService.MyBinder) service;
                myService = myBinder.getService();
                myService.registerClient(SuiviActivity.this);
                Intent intent = new Intent(getApplicationContext(),ConnectionService.class);
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                }else{
                    startService(intent);
                }
                bindService(intent,myServiceConnection ,BIND_AUTO_CREATE);
                myBoundService = true;
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                myBinder = null;
                myBoundService = false;
            }
        };


    }





    @Override
    public void onResume() {

        if (BuildConfig.DEBUG) {
            Log.d("ACCEUIL", "onResume");
            Log.d("ACCEUIL", "myboun service on or off : " + myBoundService);
        }
        if (!isMyServiceRunning(myServiceConnection.getClass())) {
            try {
                Intent intent = new Intent(this, ConnectionService.class);
                ProfileDataBase profileDataBase = new ProfileDataBase(this);
                intent.putExtra("mylogingpseudo", profileDataBase.getProfileData().getString("Pseudo"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
                bindService(intent, myServiceConnection, Context.BIND_AUTO_CREATE);
            }catch (JSONException e){
                e.getMessage();
            }
        }
        super.onResume();
    }









    public void onClickButtonMenu(View v) {
        //switch (v.getId()) {

            //case R.id.menubar_suivi_left_label:
                if(v.getId() == R.id.menubar_suivi_left_label) {
                    //Intent  = new Intent(getApplicationContext(), ContactActivity.class);
                    //contact.putExtra("etablissement",etablissementObject.toString());
                    //startActivity(contact);
                    finish();
                    ///break;
                }

        //}

    }











    private boolean isMyServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                if (BuildConfig.DEBUG) {
                    Log.i("ACCEUIL? : ", true + "");
                }
                return true;
            }
        }
        if (BuildConfig.DEBUG) {
            Log.i("ACCEUIL? : ", false + "");
        }
        return false;
    }







    @Override
    public void updateClient(String data) {

    }



    @Override
    public void internetStatus(boolean isOnline) {

    }



    @Override
    public void socketConnecxionErreur(boolean erreur) {

    }



    @Override
    public void networkChanged(boolean network) {

    }



    @Override
    public void handleNewLocation(Location location) {

    }











}
package com.residence.elkoffa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class RelogingActivity extends AppCompatActivity implements
            OnRecoveryInternetConnectionListener
            ,OnLostInternetConnectionListener
            ,OnInternetStatusChangeListener
                {

    private InternetConnectivityChecking connectivityChecking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.reloging_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("RELOGING");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }

        connectivityChecking = new InternetConnectivityChecking();
        connectivityChecking.callDoEvent();
        connectivityChecking.setOnInternetRecoveryConnectionListener(this);
        connectivityChecking.setOnInternetLostConnectionListener(this);
        connectivityChecking.setOnInternetStatusChangeListener(this);


        Button reloging = (Button) findViewById(R.id.reloging_button);
        reloging.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), UserLoging.class);
                startActivity(intent);
                finish();
            }
        });


    }

    @Override
    public void onInternetStatusChange(boolean internet) {

    }

    @Override
    public void onLostInternetConnectionListener(boolean lost) {

    }

    @Override
    public void onRecoveryInternetConnectionListener(boolean recovered) {

    }
}

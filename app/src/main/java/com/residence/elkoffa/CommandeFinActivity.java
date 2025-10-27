package com.residence.elkoffa;

import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class CommandeFinActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.commande_fin_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        ImageView okImage = (ImageView) findViewById(R.id.fin_ok_anim);
        okImage.setBackgroundResource(R.drawable.aimation_ok);
        final AnimationDrawable progressAnimation = (AnimationDrawable) okImage.getBackground();
        progressAnimation.start();

        ClientHandleSoundsEffect soundsEffect = new ClientHandleSoundsEffect(this);
        soundsEffect.ringgingPhone();


        Button fin = (Button)findViewById(R.id.fin_ok);
        fin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent sendFin = new Intent(Quick.ACTION_FIN_COMMANDE);
                sendBroadcast(sendFin);
                finish();

            }
        });

    }
}

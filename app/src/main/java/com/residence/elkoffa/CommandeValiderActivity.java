package com.residence.elkoffa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class CommandeValiderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.commande_valider_activity);

        Button merci = (Button) findViewById(R.id.merci_button);

        merci.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent merci = new Intent(CommandeValiderActivity.this, EtablissementActivity.class);
                startActivity(merci);
                finish();
            }
        });
    }
}

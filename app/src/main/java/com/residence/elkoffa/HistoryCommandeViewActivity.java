package com.residence.elkoffa;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class HistoryCommandeViewActivity extends AppCompatActivity implements View.OnClickListener{


    private final static String TAG = HistoryCommandeViewActivity.class.getSimpleName();

    private ListView listView;
    private List<HashMap<String, String>> list;
    //private ProgressBar progressBar;
    //private TextView listamis_vide;
    private HistoryCommandeViewAdapter adapter;
    private String commande_mois;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.history_commande_view_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("LIVRAISON");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }

        Intent intent = getIntent();
        String commandeId = intent.getStringExtra("CommandeId");

        listView = (ListView) findViewById(R.id.commande_view_listview);

        list = new ArrayList<HashMap<String, String>>();
        HashMap<String, String> element;

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "apres cette list array list hash map");

            Log.d(TAG, "la je suis dans la activity commande");
        }

        CourseDatabase coursesDataBase = new CourseDatabase(this);
        JSONObject jsonObject = null;
        jsonObject = coursesDataBase.getJsonCommande(commandeId);

        try {
            Button course = (Button) findViewById(R.id.history_commande_view_course);
            course.setText(jsonObject.getString("Course") + " Da");

            Button totale = (Button) findViewById(R.id.history_commande_view_totale);
            totale.setText(jsonObject.getString("Totale") + " Da");

            Button montant = (Button) findViewById(R.id.history_commande_view_montant);
            montant.setText(jsonObject.getString("Montant") + " Da");

        }catch (JSONException e){
            e.printStackTrace();
        }


        JSONArray jsonArray = null;
        ProduitsDatabase produitsDataBase = new ProduitsDatabase(this);
        jsonArray = produitsDataBase.getJsonProduits(commandeId);

        for (int i = 0 ; i < jsonArray.length() ; i++) {

            JSONObject object = new JSONObject();
            try {
                object = jsonArray.getJSONObject(i);
                element = new HashMap<String, String>();
                element.put("Nom", object.getString("Nom"));
                element.put("Prix", object.getString("Prix"));
                element.put("Qtt", object.getString("Quantite"));
                element.put("Totale", object.getString("Totale"));
                list.add(element);
            }catch (JSONException e){
                e.printStackTrace();
            }
        }


        final String[] from = {"Nom","Prix","Qtt", "Totale"};
        final int[] to = {R.id.commande_view_nom, R.id.commande_view_prix, R.id.commande_view_qtt, R.id.commande_view_totale};

        adapter = new HistoryCommandeViewAdapter(getApplicationContext(), list, R.layout.history_commande_view_adapter, from, to);

        listView.setAdapter(adapter);



    }



/*
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.mymenu, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.retour:
                Intent intent = new Intent();
                setResult(Activity.RESULT_OK, intent);
                finish();
                break;
            //return true;
        }
        return super.onOptionsItemSelected(item);
    }

    */

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent();
        setResult(Activity.RESULT_CANCELED, intent);
        finish();
        //moveTaskToBack(true);
    }





    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent intent = new Intent();
            setResult(Activity.RESULT_CANCELED, intent);
            finish();
            //moveTaskToBack(true);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }





    @Override
    public void onClick(View v) {

    }
}

package com.residence.elkoffa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class HistoriqueAchatsAnneeActivity extends AppCompatActivity implements
        View.OnClickListener
    , AdapterView.OnItemClickListener
{


    private final static String TAG = HistoriqueAchatsAnneeActivity.class.getSimpleName();

    private ListView listView;
    private List<HashMap<String, String>> list;
    private ProgressBar progressBar;
    //private TextView listamis_vide;
    private HistoriqueAchatsAnneeAdapter adapter;
    private String commande_mois;
    private TextView resultatVide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.historique_achats_annee_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("MES ACHATS");
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(true);
        }

        Intent intent = getIntent();
        String achats = intent.getStringExtra("achats");

        resultatVide = (TextView) findViewById(R.id.achats_annee_textvide);

        try {

            JSONObject jsonObject = new JSONObject(achats);
            JSONArray jsonMois = jsonObject.getJSONArray("sum");

            if(jsonMois.length() == 0){
                resultatVide.setVisibility(View.VISIBLE);
            }
            listView = (ListView) findViewById(R.id.historique_view_listview);

            list = new ArrayList<HashMap<String, String>>();
            HashMap<String, String> element;

            boolean visibilite = true;
            String anneeCheck = "";

            for (int i = 0 ; i < jsonMois.length() ; i++) {

                JSONObject object = new JSONObject();

                    object = jsonMois.getJSONObject(i);
                    element = new HashMap<String, String>();
                    element.put("Annee", object.getString("Annee"));
                    element.put("Mois", object.getString("Mois"));
                    element.put("Totale", object.getString("Totale"));
                    if(anneeCheck.equals("")){
                        element.put("Visibilite", "true");
                        anneeCheck = object.getString("Annee");
                    }
                    else if(anneeCheck.equals(object.getString("Annee"))){
                        element.put("Visibilite", "false");
                    }
                    else if(!anneeCheck.equals(object.getString("Annee"))){
                        element.put("Visibilite", "true");
                        anneeCheck = object.getString("Annee");
                    }

                    //element.put("Totale", object.getString("Totale"));
                    list.add(element);

            }

        }catch (JSONException e){
            e.printStackTrace();
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "apres cette list array list hash map");

            Log.d(TAG, "la je suis dans la activity commande");
        }

        final String[] from = {"Annee", "Mois", "Totale"};
        final int[] to = {R.id.historique_achats_annee, R.id.historique_achats_mois, R.id.historique_achats_montant};

        adapter = new HistoriqueAchatsAnneeAdapter(getApplicationContext(), list, R.layout.historique_achats_annee_adapter, from, to);

        listView.setAdapter(adapter);

        listView.setOnItemClickListener(this);

    }



    @Override
    public void onClick(View v) {

    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

        Log.d(TAG, "la je suis dans la activity commande");

        try {

            JSONObject object = new JSONObject();
            object.put("Mois", list.get(position).get("Mois"));
            object.put("Annee", list.get(position).get("Annee"));

            Intent intentMois = new Intent(getApplicationContext(), HistoriqueAchatsMoisActivity.class);
            intentMois.putExtra("mois", object.toString());
            startActivity(intentMois);

        }catch (JSONException e){
            e.printStackTrace();
        }

    }
}

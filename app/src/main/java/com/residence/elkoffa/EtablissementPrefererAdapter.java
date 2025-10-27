package com.residence.elkoffa;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EtablissementPrefererAdapter extends SimpleAdapter {



    /**
     * Constructor
     *
     * @param context  The context where the View associated with this SimpleAdapter is running
     * @param data     A List of Maps. Each entry in the List corresponds to one row in the list. The
     *                 Maps contain the data for each row, and should include all the entries specified in
     *                 "from"
     * @param resource Resource identifier of a view layout that defines the views for this list
     *                 item. The layout file should include at least those named views defined in "to"
     * @param from     A list of column names that will be added to the Map associated with each
     *                 item.
     * @param to       The views that should display column in the "from" parameter. These should all be
     *                 TextViews. The first N views in this list are given the values of the first N columns
     */
    private static final String TAG = EtablissementPrefererAdapter.class.getSimpleName();

    private Context _context;
    private List<? extends Map<String,?>> _data;
    private String[] _from;
    private int[] _to;
    private int _resource;
    LayoutInflater _inflter;
    private EtablissementPrefererAdapter.ViewHolder holder;
    private SharedPreferences sr;
    //private MyXmlFileInvoice myXmlFileInvoice;
    private OnButtonsListener buttonsListener;


    //public void setOnButtonsListener(OnButtonsListener listener){
     //   buttonsListener = listener;
    //}


    public EtablissementPrefererAdapter(Context context, List<? extends Map<String,?>> data, int resource, String[] from, int[] to) {
        super(context, data, resource, from, to);
        this._data = new ArrayList<HashMap<String, String>>();
        this._resource = resource;
        this._to = to;
        this._from = from;
        this._context = context;
        this._data = data;

        //myXmlFileInvoice = new MyXmlFileInvoice(context);
        //sr= PreferenceManager.getDefaultSharedPreferences(_context);

        _inflter = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount(){
        return this._data.size();
    }

    @Override
    public Object getItem(int i){
        return this._data.get(i);
    }

    @Override
    public long getItemId(int i){
        return i;

    }


    @Override
    public View getView(final int position, View view, final ViewGroup viewGroup) {
        View rowView = view;
        holder = new EtablissementPrefererAdapter.ViewHolder();
        if (rowView == null) {
            rowView = _inflter.inflate(R.layout.etablissement_preferer_adapter, viewGroup, false);
            holder.textViewTitre = (TextView) rowView.findViewById(R.id.etablissement_preferer);
            holder.textViewTelephone = (TextView) rowView.findViewById(R.id.telephone_preferer);
            holder.textViewActivite = (TextView) rowView.findViewById(R.id.activite_preferer);
            holder.textViewStatus = (TextView) rowView.findViewById(R.id.status_preferer);
            rowView.setTag(holder);
        } else {
            holder = (EtablissementPrefererAdapter.ViewHolder) rowView.getTag();
        }

        holder.textViewTitre.setText( _data.get(position).get("Etablissement").toString());
        holder.textViewTelephone.setText(_data.get(position).get("Telephone").toString());
        holder.textViewActivite.setText(_data.get(position).get("Activite").toString());
        holder.textViewStatus.setText("status");//_data.get(position).get("Status").toString());

        if (position % 2 == 0) {
            rowView.setBackgroundColor(Color.parseColor("#eeeeee"));
        } else {
            rowView.setBackgroundColor(Color.parseColor("#eeeeee"));
        }
        /*
        holder.imageModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e(TAG,"on holder image click position: " + position);
                JSONObject object = new JSONObject();
                try{
                    object.put("Produit", _data.get(position).get("Produit").toString());
                    object.put("Qtt", _data.get(position).get("Quantite").toString());
                    object.put("Totale", _data.get(position).get("Montant").toString());
                    object.put("Prix", _data.get(position).get("Prix").toString());
                }catch (JSONException e){
                    e.getMessage();
                }
                buttonsListener.onButtonsLitener(object, "modifier");

            }
        });
        */
        /*
        holder.imageEffacer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e(TAG,"on holder image click position: " + position);
                JSONObject object = new JSONObject();
                try{
                    object.put("Produit", _data.get(position).get("Produit").toString());
                    object.put("Qtt", _data.get(position).get("Quantite").toString());
                    object.put("Totale", _data.get(position).get("Montant").toString());
                    object.put("Prix", _data.get(position).get("Prix").toString());
                }catch (JSONException e){
                    e.getMessage();
                }
                buttonsListener.onButtonsLitener(object, "effacer");

            }
        });
        */
        return rowView;
    }


    private static class ViewHolder {
        TextView textViewTitre;
        TextView textViewTelephone;
        TextView textViewActivite;
        TextView textViewStatus ;
        //ImageView imageEffacer;
        //ImageView imageModifier;
        int position;
    }



}

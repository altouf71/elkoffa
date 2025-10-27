package com.residence.elkoffa;

import android.content.Context;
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

public class HistoriqueAchatsMoisAdapter extends SimpleAdapter {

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

    private Context _context;
    private List<? extends Map<String,?>> _data;
    private String[] _from;
    private int[] _to;
    private int _resource;
    private LayoutInflater _inflter;
    private HistoriqueAchatsMoisAdapter.ViewHolder holder;



    public HistoriqueAchatsMoisAdapter(Context context, List<? extends Map<String,?>> data, int resource, String[] from, int[] to) {
        super(context, data, resource, from, to);
        this._data = new ArrayList<HashMap<String, String>>();
        this._resource = resource;
        this._to = to;
        this._from = from;
        this._context = context;
        this._data = data;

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
        holder = new HistoriqueAchatsMoisAdapter.ViewHolder();
        if (rowView == null) {
            rowView = _inflter.inflate(R.layout.historique_achats_mois_adapter, viewGroup, false);
            holder.etablissement = (TextView) rowView.findViewById(R.id.historique_achats_mois_etablissement);
            holder.date = (TextView) rowView.findViewById(R.id.historique_achats_mois_date);
            holder.commandeid = (TextView) rowView.findViewById(R.id.historique_achats_mois_commandeid);
            holder.montant = (TextView) rowView.findViewById(R.id.historique_achats_mois_montant);

            rowView.setTag(holder);
        } else {
            holder = (HistoriqueAchatsMoisAdapter.ViewHolder) rowView.getTag();
        }

        holder.etablissement.setText(_data.get(position).get("Etablissement").toString());
        holder.date.setText(_data.get(position).get("Date").toString());
        holder.commandeid.setText(_data.get(position).get("CommandeId").toString());
        holder.montant.setText(_data.get(position).get("Montant").toString() + " Da");

        if (position % 2 == 0) {
            rowView.setBackgroundColor(Color.parseColor("#eeeeee"));
        } else {
            rowView.setBackgroundColor(Color.parseColor("#FFFFE0"));
        }
        return rowView;
    }


    private static class ViewHolder {
        TextView etablissement;
        TextView commandeid;
        TextView date;
        TextView montant;
        int position;
    }
}


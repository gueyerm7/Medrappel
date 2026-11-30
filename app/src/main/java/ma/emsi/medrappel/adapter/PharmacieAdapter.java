/*
 * Projet       : MedRappel
 * Fichier      : PharmacieAdapter.java
 * Description  : Adaptateur personnalisé de la liste des pharmacies
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

import ma.emsi.medrappel.R;
import ma.emsi.medrappel.model.Pharmacie;

public class PharmacieAdapter extends BaseAdapter {

    private final Context context;
    private final List<Pharmacie> pharmacies;

    public PharmacieAdapter(Context context, List<Pharmacie> pharmacies) {
        this.context = context;
        this.pharmacies = pharmacies;
    }

    @Override
    public int getCount() {
        return pharmacies.size();
    }

    @Override
    public Pharmacie getItem(int position) {
        return pharmacies.get(position);
    }

    @Override
    public long getItemId(int position) {
        return pharmacies.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_pharmacie, parent, false);
            holder = new ViewHolder();
            holder.nom = convertView.findViewById(R.id.tvNom);
            holder.adresse = convertView.findViewById(R.id.tvAdresse);
            holder.distance = convertView.findViewById(R.id.tvDistance);
            holder.garde = convertView.findViewById(R.id.tvGarde);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Pharmacie pharmacie = pharmacies.get(position);

        holder.nom.setText(pharmacie.getNom());
        holder.adresse.setText(pharmacie.getAdresse());
        holder.distance.setText(pharmacie.getDistance());
        holder.garde.setVisibility(pharmacie.isDeGarde() ? View.VISIBLE : View.GONE);

        return convertView;
    }

    private static class ViewHolder {
        TextView nom;
        TextView adresse;
        TextView distance;
        TextView garde;
    }
}

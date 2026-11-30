/*
 * Projet       : MedRappel
 * Fichier      : PriseAdapter.java
 * Description  : Adaptateur personnalisé de l'historique des prises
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

import androidx.core.content.ContextCompat;

import java.util.List;

import ma.emsi.medrappel.R;
import ma.emsi.medrappel.model.Prise;

public class PriseAdapter extends BaseAdapter {

    private final Context context;
    private final List<Prise> prises;

    public PriseAdapter(Context context, List<Prise> prises) {
        this.context = context;
        this.prises = prises;
    }

    @Override
    public int getCount() {
        return prises.size();
    }

    @Override
    public Prise getItem(int position) {
        return prises.get(position);
    }

    @Override
    public long getItemId(int position) {
        return prises.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_prise, parent, false);
            holder = new ViewHolder();
            holder.jour = convertView.findViewById(R.id.tvJour);
            holder.mois = convertView.findViewById(R.id.tvMois);
            holder.nom = convertView.findViewById(R.id.tvNomMedicament);
            holder.heure = convertView.findViewById(R.id.tvHeure);
            holder.statut = convertView.findViewById(R.id.tvStatut);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Prise prise = prises.get(position);

        holder.jour.setText(prise.getJourTexte());
        holder.mois.setText(prise.getMoisTexte());
        holder.nom.setText(prise.getNomMedicament());
        holder.heure.setText(prise.getDateTexte() + " • " + prise.getHeureTexte());

        switch (prise.getStatut()) {
            case Prise.STATUT_MANQUEE:
                holder.statut.setText(R.string.statut_manquee);
                holder.statut.setBackgroundResource(R.drawable.bg_chip_low);
                holder.statut.setTextColor(ContextCompat.getColor(context, R.color.danger));
                break;
            case Prise.STATUT_REPORTEE:
                holder.statut.setText(R.string.statut_reportee);
                holder.statut.setBackgroundResource(R.drawable.bg_chip_warn);
                holder.statut.setTextColor(ContextCompat.getColor(context, R.color.accent_dark));
                break;
            default:
                holder.statut.setText(R.string.statut_prise);
                holder.statut.setBackgroundResource(R.drawable.bg_chip_ok);
                holder.statut.setTextColor(ContextCompat.getColor(context, R.color.success));
                break;
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView jour;
        TextView mois;
        TextView nom;
        TextView heure;
        TextView statut;
    }
}

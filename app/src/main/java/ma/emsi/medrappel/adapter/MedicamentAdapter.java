/*
 * Projet       : MedRappel
 * Fichier      : MedicamentAdapter.java
 * Description  : Adaptateur personnalisé de la liste des médicaments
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
import ma.emsi.medrappel.model.Medicament;

public class MedicamentAdapter extends BaseAdapter {

    private final Context context;
    private final List<Medicament> medicaments;

    public MedicamentAdapter(Context context, List<Medicament> medicaments) {
        this.context = context;
        this.medicaments = medicaments;
    }

    @Override
    public int getCount() {
        return medicaments.size();
    }

    @Override
    public Medicament getItem(int position) {
        return medicaments.get(position);
    }

    @Override
    public long getItemId(int position) {
        return medicaments.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_medicament, parent, false);
            holder = new ViewHolder();
            holder.nom = convertView.findViewById(R.id.tvNom);
            holder.details = convertView.findViewById(R.id.tvDetails);
            holder.stock = convertView.findViewById(R.id.tvStock);
            holder.peremption = convertView.findViewById(R.id.tvPeremption);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Medicament medicament = medicaments.get(position);

        holder.nom.setText(medicament.getNom());
        holder.details.setText(medicament.getForme() + " • " + medicament.getDosage());
        holder.stock.setText(context.getString(R.string.stock_restant, medicament.getQuantite()));
        holder.peremption.setText(context.getString(R.string.peremption_label, medicament.getDatePeremption()));

        if (medicament.isStockBas()) {
            holder.stock.setBackgroundResource(R.drawable.bg_chip_low);
            holder.stock.setTextColor(ContextCompat.getColor(context, R.color.danger));
        } else {
            holder.stock.setBackgroundResource(R.drawable.bg_chip_ok);
            holder.stock.setTextColor(ContextCompat.getColor(context, R.color.success));
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView nom;
        TextView details;
        TextView stock;
        TextView peremption;
    }
}

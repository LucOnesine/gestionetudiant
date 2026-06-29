package com.example.gestionetudiants;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.util.List;

public class EtudiantAdapter extends BaseAdapter {
    private Context context;
    private List<Etudiant> list;

    public EtudiantAdapter(Context context, List<Etudiant> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int position) { return list.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_etudiant, parent, false);
        }

        Etudiant e = list.get(position);

        TextView tvInitial = convertView.findViewById(R.id.tvInitial);
        TextView tvNom = convertView.findViewById(R.id.tvNom);
        TextView tvNumEt = convertView.findViewById(R.id.tvNumEt);
        TextView tvMath = convertView.findViewById(R.id.tvMath);
        TextView tvPhys = convertView.findViewById(R.id.tvPhys);
        TextView tvMoyenne = convertView.findViewById(R.id.tvMoyenne);
        TextView tvStatusLabel = convertView.findViewById(R.id.tvStatusLabel);

        // Set Initial
        if (e.getNom() != null && !e.getNom().isEmpty()) {
            tvInitial.setText(e.getNom().substring(0, 1).toUpperCase());
        } else {
            tvInitial.setText("?");
        }

        tvNom.setText(e.getNom());
        tvNumEt.setText("ID: " + String.format("%04d", e.getNumEt()));
        tvMath.setText("Math: " + e.getNoteMath());
        tvPhys.setText("Phys: " + e.getNotePhys());
        
        double moyenne = e.getMoyenne();
        tvMoyenne.setText(String.format("%.2f", moyenne));

        // Ergonomic colors for status
        if (moyenne >= 10) {
            tvStatusLabel.setText("ADMIS");
            tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_admis));
            tvMoyenne.getBackground().setTint(ContextCompat.getColor(context, R.color.status_admis));
        } else {
            tvStatusLabel.setText("REDOUBLANT");
            tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_redoublant));
            tvMoyenne.getBackground().setTint(ContextCompat.getColor(context, R.color.status_redoublant));
        }

        return convertView;
    }
}

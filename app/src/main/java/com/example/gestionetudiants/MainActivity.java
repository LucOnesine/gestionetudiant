package com.example.gestionetudiants;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.github.mikephil.charting.charts.*;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.*;


import java.util.*;

public class MainActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://172.20.10.7/api/";

    private ListView listView;
    private TextView tvMoyenneClasse, tvMoyMin, tvMoyMax, tvAdmis, tvRedoublants;
    private BarChart barChart;
    private ImageButton btnRefresh;
    private FloatingActionButton btnNouveau;
    private TabLayout tabLayout;
    private View layoutListe, layoutHistogramme;

    private List<Etudiant> etudiantList = new ArrayList<>();
    private EtudiantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupTabs();
        
        adapter = new EtudiantAdapter(this, etudiantList);
        listView.setAdapter(adapter);

        loadEtudiants();

        btnRefresh.setOnClickListener(v -> loadEtudiants());
        btnNouveau.setOnClickListener(v -> showAddDialog());

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Etudiant etudiant = etudiantList.get(position);
            showOptionsDialog(etudiant);
            return true;
        });
    }

    private void initViews() {
        listView = findViewById(R.id.listView);
        tvMoyenneClasse = findViewById(R.id.tvMoyenneClasse);
        tvMoyMin = findViewById(R.id.tvMoyMin);
        tvMoyMax = findViewById(R.id.tvMoyMax);
        tvAdmis = findViewById(R.id.tvAdmis);
        tvRedoublants = findViewById(R.id.tvRedoublants);
        barChart = findViewById(R.id.barChart);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnNouveau = findViewById(R.id.btnNouveau);
        tabLayout = findViewById(R.id.tabLayout);
        layoutListe = findViewById(R.id.layoutListe);
        layoutHistogramme = findViewById(R.id.layoutHistogramme);
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    layoutListe.setVisibility(View.VISIBLE);
                    layoutHistogramme.setVisibility(View.GONE);
                } else {
                    layoutListe.setVisibility(View.GONE);
                    layoutHistogramme.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadEtudiants() {
        String url = BASE_URL + "read.php";
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            etudiantList.clear();
                            JSONArray array = json.getJSONArray("etudiants");
                            for (int i = 0; i < array.length(); i++) {
                                JSONObject obj = array.getJSONObject(i);
                                etudiantList.add(new Etudiant(
                                        obj.getInt("numEt"),
                                        obj.getString("nom"),
                                        obj.getDouble("note_math"),
                                        obj.getDouble("note_phys"),
                                        obj.getDouble("moyenne")
                                ));
                            }
                            Collections.sort(etudiantList, (e1, e2) -> Integer.compare(e2.getNumEt(), e1.getNumEt()));
                            adapter.notifyDataSetChanged();
                            afficherStatistiques(json.getJSONObject("stats"));
                            updateCharts(json.getJSONObject("stats"));
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur format de données", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur connexion API", Toast.LENGTH_LONG).show()
        );
        Volley.newRequestQueue(this).add(request);
    }

    private void afficherStatistiques(JSONObject stats) throws JSONException {
        tvMoyenneClasse.setText(String.format(Locale.getDefault(), "Moyenne : %.2f", stats.getDouble("moyenne_classe")));
        tvMoyMin.setText(String.format(Locale.getDefault(), "%.2f", stats.getDouble("min_moy")));
        tvMoyMax.setText(String.format(Locale.getDefault(), "%.2f", stats.getDouble("max_moy")));
        tvAdmis.setText(String.valueOf(stats.getInt("admis")));
        tvRedoublants.setText(String.valueOf(stats.getInt("redoublants")));
    }

    private void updateCharts(JSONObject stats) throws JSONException {
        float moy = (float) stats.getDouble("moyenne_classe");
        float min = (float) stats.getDouble("min_moy");
        float max = (float) stats.getDouble("max_moy");

        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, moy));
        entries.add(new BarEntry(1, min));
        entries.add(new BarEntry(2, max));

        BarDataSet ds = new BarDataSet(entries, "Performance Classe");
        ds.setColors(new int[]{
                ContextCompat.getColor(this, R.color.colorPrimary),
                ContextCompat.getColor(this, R.color.status_redoublant),
                ContextCompat.getColor(this, R.color.status_admis)
        });

        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true);
        int textColor = typedValue.data;

        ds.setValueTextColor(textColor);
        ds.setValueTextSize(12f);

        BarData data = new BarData(ds);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.setExtraBottomOffset(15f); // Espace pour la légende

        // Configuration de la Légende en BAS
        Legend legend = barChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextColor(textColor);
        legend.setTextSize(12f);
        legend.setYOffset(5f);

        // Axe X (Référence lisible)
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Moyenne", "Min", "Max"}));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(textColor);
        xAxis.setTextSize(11f);

        // Axe Y (Échelle de 0 à 20)
        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(20.5f);
        leftAxis.setTextColor(textColor);
        
        barChart.getAxisRight().setEnabled(false);
        
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void showAddDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Nouvel Étudiant");
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 20);
        
        final EditText etNomInput = new EditText(this); 
        etNomInput.setHint("Nom"); 
        layout.addView(etNomInput);
        
        final EditText etMathInput = new EditText(this); 
        etMathInput.setHint("Math ");
        etMathInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL); 
        layout.addView(etMathInput);
        
        final EditText etPhysInput = new EditText(this); 
        etPhysInput.setHint("Phys ");
        etPhysInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL); 
        layout.addView(etPhysInput);
        
        builder.setView(layout);
        builder.setPositiveButton("Ajouter", null);
        builder.setNegativeButton("Annuler", null);
        
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();
        
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nom = etNomInput.getText().toString().trim();
            String mathStr = etMathInput.getText().toString().trim();
            String physStr = etPhysInput.getText().toString().trim();
            
            if (nom.isEmpty()) {
                etNomInput.setError("Le nom est requis");
                return;
            }
            
            try {
                double math = mathStr.isEmpty() ? 0 : Double.parseDouble(mathStr.replace(',', '.'));
                double phys = physStr.isEmpty() ? 0 : Double.parseDouble(physStr.replace(',', '.'));
                
                if (math < 0 || math > 20) {
                    etMathInput.setError("La note doit être entre 0 et 20");
                    return;
                }
                if (phys < 0 || phys > 20) {
                    etPhysInput.setError("La note doit être entre 0 et 20");
                    return;
                }
                
                ajouterEtudiant(nom, String.valueOf(math), String.valueOf(phys));
                dialog.dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Format de note invalide", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void ajouterEtudiant(String nom, String math, String phys) {
        String url = BASE_URL + "create.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            Toast.makeText(this, "Ajout réussi ✅", Toast.LENGTH_SHORT).show();
                            loadEtudiants();
                        } else {
                            Toast.makeText(this, "Échec de l'ajout ❌", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur ajout", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nom", nom);
                params.put("note_math", math);
                params.put("note_phys", phys);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void showOptionsDialog(Etudiant etudiant) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(etudiant.getNom())
                .setItems(new String[]{"Modifier", "Supprimer"}, (dialog, which) -> {
                    if (which == 0) showEditDialog(etudiant);
                    else showDeleteConfirmationDialog(etudiant);
                }).show();
    }

    private void showEditDialog(Etudiant etudiant) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Modifier l'étudiant");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 10);
        
        final EditText en = new EditText(this); 
        en.setText(etudiant.getNom()); 
        en.setHint("Nom");
        layout.addView(en);
        
        final EditText em = new EditText(this); 
        em.setText(String.valueOf(etudiant.getNoteMath())); 
        em.setHint("Math (0-20)");
        em.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(em);
        
        final EditText ep = new EditText(this); 
        ep.setText(String.valueOf(etudiant.getNotePhys())); 
        ep.setHint("Phys (0-20)");
        ep.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(ep);
        
        builder.setView(layout);
        builder.setPositiveButton("Mettre à jour", null);
        builder.setNegativeButton("Annuler", null);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nom = en.getText().toString().trim();
            String mathStr = em.getText().toString().trim();
            String physStr = ep.getText().toString().trim();

            if (nom.isEmpty()) {
                en.setError("Le nom est obligatoire");
                return;
            }

            try {
                double math = mathStr.isEmpty() ? 0 : Double.parseDouble(mathStr.replace(',', '.'));
                double phys = physStr.isEmpty() ? 0 : Double.parseDouble(physStr.replace(',', '.'));

                if (math < 0 || math > 20) {
                    em.setError("La note Math doit être entre 0 et 20");
                    return;
                }
                if (phys < 0 || phys > 20) {
                    ep.setError("La note Phys doit être entre 0 et 20");
                    return;
                }

                modifierEtudiant(etudiant.getNumEt(), nom, String.valueOf(math), String.valueOf(phys));
                dialog.dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Format de note invalide", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void modifierEtudiant(int numEt, String nom, String math, String phys) {
        String url = BASE_URL + "update.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            Toast.makeText(this, "Modification réussie ✅", Toast.LENGTH_SHORT).show();
                            loadEtudiants();
                        } else {
                            Toast.makeText(this, "Échec de modification ❌", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur modification", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("numEt", String.valueOf(numEt));
                params.put("nom", nom);
                params.put("note_math", math);
                params.put("note_phys", phys);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void showDeleteConfirmationDialog(Etudiant etudiant) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer ?")
                .setMessage("Confirmer la suppression de " + etudiant.getNom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> supprimerEtudiant(etudiant.getNumEt()))
                .setNegativeButton("Non", (dialog, which) -> {
                    Toast.makeText(this, "Suppression annulée ❎", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void supprimerEtudiant(int numEt) {
        String url = BASE_URL + "delete.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            Toast.makeText(this, "Suppression réussie 🗑️", Toast.LENGTH_SHORT).show();
                            loadEtudiants();
                        } else {
                            Toast.makeText(this, "Échec suppression ❌", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur suppression", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("numEt", String.valueOf(numEt));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}

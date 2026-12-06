/*
 * Projet : IA Market
 * Fichier : PanierActivity.java
 * Description : Interface du panier : liste des outils choisis (ListView + ArrayAdapter), total,
 *               suppression avec confirmation (AlertDialog) et passage à la commande
 * Responsable(s) :
 * - BENGANA Amine
 */
package com.emsi.iamarket.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.ArticlePanier;
import com.emsi.iamarket.utils.EcranUtils;

public class PanierActivity extends AppCompatActivity {

    /** Nom de l'outil ajouté, transmis par DetailOutilActivity. */
    public static final String EXTRA_NOM_OUTIL = "com.emsi.iamarket.NOM_OUTIL";
    /** Formule choisie (mensuelle ou annuelle), transmise par DetailOutilActivity. */
    public static final String EXTRA_FORMULE = "com.emsi.iamarket.FORMULE";

    private ArrayAdapter<ArticlePanier> adapter;
    private TextView tvTotal;
    private Button btnCommander;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_panier);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.titre_panier);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        tvTotal = findViewById(R.id.tvTotal);
        btnCommander = findViewById(R.id.btnCommander);

        // ArrayAdapter sur la liste du panier (deux lignes : nom de l'outil, formule et prix)
        adapter = new ArrayAdapter<ArticlePanier>(this, android.R.layout.simple_list_item_2,
                android.R.id.text1, MarketData.getPanier()) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View vue = super.getView(position, convertView, parent);
                ArticlePanier article = getItem(position);
                if (article != null) {
                    TextView ligne1 = vue.findViewById(android.R.id.text1);
                    TextView ligne2 = vue.findViewById(android.R.id.text2);
                    String formule = getString(article.isAnnuel()
                            ? R.string.formule_annuelle : R.string.formule_mensuelle);
                    ligne1.setText(article.getOutil().getNom());
                    ligne2.setText(getString(R.string.format_ligne_panier, formule, article.getPrix()));
                }
                return vue;
            }
        };

        ListView lvPanier = findViewById(R.id.lvPanier);
        lvPanier.setAdapter(adapter);
        lvPanier.setEmptyView(findViewById(R.id.tvPanierVide));
        lvPanier.setOnItemClickListener((parent, vue, position, id) -> confirmerRetrait(position));

        btnCommander.setOnClickListener(v -> commander());

        // Données reçues de DetailOutilActivity (affichées une seule fois, pas après une rotation)
        String nomOutil = getIntent().getStringExtra(EXTRA_NOM_OUTIL);
        String formule = getIntent().getStringExtra(EXTRA_FORMULE);
        if (savedInstanceState == null && nomOutil != null && formule != null) {
            Toast.makeText(this, getString(R.string.format_ajoute_panier_formule, nomOutil, formule),
                    Toast.LENGTH_SHORT).show();
        }

        majTotal();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
        majTotal();
    }

    /** Actualise le total et active ou désactive le bouton « Commander ». */
    private void majTotal() {
        tvTotal.setText(getString(R.string.format_prix, MarketData.getTotalPanier()));
        btnCommander.setEnabled(MarketData.getNombreArticles() > 0);
    }

    /** AlertDialog de confirmation avant de retirer un outil du panier. */
    private void confirmerRetrait(int position) {
        ArticlePanier article = adapter.getItem(position);
        if (article == null) {
            return;
        }
        String nom = article.getOutil().getNom();
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_retirer)
                .setMessage(getString(R.string.format_confirmer_retrait, nom))
                .setPositiveButton(R.string.retirer, (dialog, which) -> {
                    MarketData.retirerDuPanier(position);
                    adapter.notifyDataSetChanged();
                    majTotal();
                    Toast.makeText(this, getString(R.string.format_outil_retire, nom),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void commander() {
        // Navigation vers la commande en transmettant le total et le nombre d'outils
        Intent intent = new Intent(this, CommandeActivity.class);
        intent.putExtra(CommandeActivity.EXTRA_TOTAL, MarketData.getTotalPanier());
        intent.putExtra(CommandeActivity.EXTRA_NOMBRE_OUTILS, MarketData.getNombreArticles());
        startActivity(intent);
    }

    // ------------------------------------------------------------- Menu d'options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_panier, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_vider) {
            confirmerVidage();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmerVidage() {
        if (MarketData.getNombreArticles() == 0) {
            Toast.makeText(this, R.string.msg_panier_deja_vide, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_vider_panier)
                .setMessage(R.string.msg_confirmer_vider)
                .setPositiveButton(R.string.vider, (dialog, which) -> {
                    MarketData.viderPanier();
                    adapter.notifyDataSetChanged();
                    majTotal();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

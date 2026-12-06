/*
 * Projet : IA Market
 * Fichier : AjouterOutilActivity.java
 * Description : Interface de publication d'un nouvel outil par un vendeur ; l'outil saisi est renvoyé
 *               à AccueilActivity qui l'ajoute au catalogue et actualise la liste
 * Responsable(s) :
 * - BENGANA Amine
 */
package com.emsi.iamarket.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.utils.EcranUtils;

public class AjouterOutilActivity extends AppCompatActivity {

    /** Nom du vendeur, transmis par AccueilActivity. */
    public static final String EXTRA_NOM_VENDEUR = "com.emsi.iamarket.NOM_VENDEUR";

    /** Clés des informations du nouvel outil renvoyées à AccueilActivity. */
    public static final String EXTRA_NOM = "com.emsi.iamarket.NOM";
    public static final String EXTRA_DESCRIPTION = "com.emsi.iamarket.DESCRIPTION";
    public static final String EXTRA_CATEGORIE = "com.emsi.iamarket.CATEGORIE";
    public static final String EXTRA_PRIX = "com.emsi.iamarket.PRIX";
    public static final String EXTRA_ESSAI_GRATUIT = "com.emsi.iamarket.ESSAI_GRATUIT";
    public static final String EXTRA_API_DISPONIBLE = "com.emsi.iamarket.API_DISPONIBLE";

    private EditText etNomOutil;
    private EditText etDescriptionOutil;
    private EditText etPrixOutil;
    private Spinner spCategorieOutil;
    private CheckBox cbEssaiGratuit;
    private CheckBox cbApiDisponible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_ajouter_outil);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.titre_publier);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // Donnée reçue de AccueilActivity
        String vendeur = getIntent().getStringExtra(EXTRA_NOM_VENDEUR);
        TextView tvVendeur = findViewById(R.id.tvVendeurPublication);
        tvVendeur.setText(getString(R.string.format_publie_par,
                vendeur != null ? vendeur : getString(R.string.invite)));

        etNomOutil = findViewById(R.id.etNomOutil);
        etDescriptionOutil = findViewById(R.id.etDescriptionOutil);
        etPrixOutil = findViewById(R.id.etPrixOutil);
        cbEssaiGratuit = findViewById(R.id.cbEssaiGratuit);
        cbApiDisponible = findViewById(R.id.cbApiDisponible);

        // Spinner des catégories (ArrayAdapter sur le tableau MarketData.CATEGORIES)
        spCategorieOutil = findViewById(R.id.spCategorieOutil);
        ArrayAdapter<String> adapterCategories = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MarketData.CATEGORIES);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategorieOutil.setAdapter(adapterCategories);

        Button btnPublier = findViewById(R.id.btnPublier);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);
        btnPublier.setOnClickListener(v -> publier());
        btnAnnuler.setOnClickListener(v -> annuler());
    }

    private void publier() {
        String nom = etNomOutil.getText().toString().trim();
        String description = etDescriptionOutil.getText().toString().trim();
        String prixTexte = etPrixOutil.getText().toString().trim().replace(',', '.');

        if (TextUtils.isEmpty(nom)) {
            afficherErreur(etNomOutil, R.string.err_champ_obligatoire);
            return;
        }
        if (TextUtils.isEmpty(description)) {
            afficherErreur(etDescriptionOutil, R.string.err_champ_obligatoire);
            return;
        }
        double prix;
        try {
            prix = Double.parseDouble(prixTexte);
        } catch (NumberFormatException e) {
            afficherErreur(etPrixOutil, R.string.err_prix_invalide);
            return;
        }
        if (prix <= 0) {
            afficherErreur(etPrixOutil, R.string.err_prix_invalide);
            return;
        }

        // Renvoi du nouvel outil à AccueilActivity
        Intent resultat = new Intent();
        resultat.putExtra(EXTRA_NOM, nom);
        resultat.putExtra(EXTRA_DESCRIPTION, description);
        resultat.putExtra(EXTRA_CATEGORIE, String.valueOf(spCategorieOutil.getSelectedItem()));
        resultat.putExtra(EXTRA_PRIX, prix);
        resultat.putExtra(EXTRA_ESSAI_GRATUIT, cbEssaiGratuit.isChecked());
        resultat.putExtra(EXTRA_API_DISPONIBLE, cbApiDisponible.isChecked());
        setResult(RESULT_OK, resultat);
        finish();
    }

    /** Demande confirmation (AlertDialog) si des informations ont déjà été saisies. */
    private void annuler() {
        boolean saisieEnCours = etNomOutil.length() > 0 || etDescriptionOutil.length() > 0
                || etPrixOutil.length() > 0;
        if (!saisieEnCours) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_abandonner)
                .setMessage(R.string.msg_abandonner_saisie)
                .setPositiveButton(R.string.abandonner, (dialog, which) -> finish())
                .setNegativeButton(R.string.continuer, null)
                .show();
    }

    private void afficherErreur(EditText champ, int messageRes) {
        champ.setError(getString(messageRes));
        champ.requestFocus();
    }

    @Override
    public boolean onSupportNavigateUp() {
        annuler();
        return true;
    }
}

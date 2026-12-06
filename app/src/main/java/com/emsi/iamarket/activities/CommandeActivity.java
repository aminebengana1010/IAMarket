/*
 * Projet : IA Market
 * Fichier : CommandeActivity.java
 * Description : Interface de validation de la commande : récapitulatif, mode de paiement (Spinner),
 *               facturation, acceptation des conditions et confirmation (AlertDialog)
 * Responsable(s) :
 * - BENGANA Amine
 */
package com.emsi.iamarket.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Utilisateur;
import com.emsi.iamarket.utils.EcranUtils;

import java.util.Random;

public class CommandeActivity extends AppCompatActivity {

    /** Total à payer (double), transmis par PanierActivity. */
    public static final String EXTRA_TOTAL = "com.emsi.iamarket.TOTAL";
    /** Nombre d'outils commandés (int), transmis par PanierActivity. */
    public static final String EXTRA_NOMBRE_OUTILS = "com.emsi.iamarket.NOMBRE_OUTILS";

    private double total;
    private int nombreOutils;
    private Spinner spModePaiement;
    private EditText etNomFacture;
    private EditText etEmailFacture;
    private CheckBox cbConditionsVente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_commande);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.titre_commande);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // Données reçues de PanierActivity
        total = getIntent().getDoubleExtra(EXTRA_TOTAL, 0);
        nombreOutils = getIntent().getIntExtra(EXTRA_NOMBRE_OUTILS, 0);

        TextView tvRecapNombre = findViewById(R.id.tvRecapNombre);
        TextView tvRecapTotal = findViewById(R.id.tvRecapTotal);
        tvRecapNombre.setText(getResources().getQuantityString(
                R.plurals.nombre_outils_commandes, nombreOutils, nombreOutils));
        tvRecapTotal.setText(getString(R.string.format_prix, total));

        spModePaiement = findViewById(R.id.spModePaiement);
        etNomFacture = findViewById(R.id.etNomFacture);
        etEmailFacture = findViewById(R.id.etEmailFacture);
        cbConditionsVente = findViewById(R.id.cbConditionsVente);
        Button btnConfirmerAchat = findViewById(R.id.btnConfirmerAchat);

        // Pré-remplissage avec le compte connecté
        Utilisateur utilisateur = MarketData.getUtilisateurConnecte();
        if (savedInstanceState == null && utilisateur != null) {
            etNomFacture.setText(utilisateur.getNom());
            etEmailFacture.setText(utilisateur.getEmail());
        }

        btnConfirmerAchat.setOnClickListener(v -> verifierCommande());
    }

    private void verifierCommande() {
        String nom = etNomFacture.getText().toString().trim();
        String email = etEmailFacture.getText().toString().trim();

        if (TextUtils.isEmpty(nom)) {
            etNomFacture.setError(getString(R.string.err_champ_obligatoire));
            etNomFacture.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailFacture.setError(getString(R.string.err_email_invalide));
            etEmailFacture.requestFocus();
            return;
        }
        if (!cbConditionsVente.isChecked()) {
            Toast.makeText(this, R.string.err_conditions_vente, Toast.LENGTH_SHORT).show();
            return;
        }

        String modePaiement = String.valueOf(spModePaiement.getSelectedItem());
        String message = getResources().getQuantityString(R.plurals.confirmer_commande,
                nombreOutils, nombreOutils, total, modePaiement);

        // AlertDialog de confirmation de l'achat
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_confirmer_achat)
                .setMessage(message)
                .setPositiveButton(R.string.confirmer, (dialog, which) -> validerCommande(email))
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void validerCommande(String email) {
        String numero = getString(R.string.format_numero_commande, 10000 + new Random().nextInt(90000));
        MarketData.viderPanier();

        // Retour à l'accueil (l'instance existante) avec un message de confirmation
        Intent intent = new Intent(this, AccueilActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(AccueilActivity.EXTRA_MESSAGE,
                getString(R.string.format_commande_confirmee, numero, email));
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

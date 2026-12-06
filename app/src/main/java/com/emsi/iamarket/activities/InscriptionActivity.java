/*
 * Projet : IA Market
 * Fichier : InscriptionActivity.java
 * Description : Interface de création de compte (nom, e-mail, mot de passe, type de compte)
 * Responsable(s) :
 * - AHMICH Houssam
 */
package com.emsi.iamarket.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Utilisateur;
import com.emsi.iamarket.utils.EcranUtils;

public class InscriptionActivity extends AppCompatActivity {

    /** Clé de l'e-mail renvoyé à LoginActivity après l'inscription. */
    public static final String EXTRA_EMAIL = "com.emsi.iamarket.EMAIL";

    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 4;

    private EditText etNom;
    private EditText etEmail;
    private EditText etMotDePasse;
    private EditText etConfirmation;
    private RadioGroup rgTypeCompte;
    private CheckBox cbConditions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_inscription);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.titre_inscription);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmailInscription);
        etMotDePasse = findViewById(R.id.etMotDePasseInscription);
        etConfirmation = findViewById(R.id.etConfirmation);
        rgTypeCompte = findViewById(R.id.rgTypeCompte);
        cbConditions = findViewById(R.id.cbConditions);
        Button btnInscrire = findViewById(R.id.btnInscrire);

        btnInscrire.setOnClickListener(v -> sInscrire());
    }

    private void sInscrire() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();
        String confirmation = etConfirmation.getText().toString();

        if (TextUtils.isEmpty(nom)) {
            afficherErreur(etNom, R.string.err_champ_obligatoire);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            afficherErreur(etEmail, R.string.err_email_invalide);
            return;
        }
        if (MarketData.emailExiste(email)) {
            afficherErreur(etEmail, R.string.err_email_existe);
            return;
        }
        if (motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            afficherErreur(etMotDePasse, R.string.err_mot_de_passe_court);
            return;
        }
        if (!motDePasse.equals(confirmation)) {
            afficherErreur(etConfirmation, R.string.err_mots_de_passe_differents);
            return;
        }
        if (!cbConditions.isChecked()) {
            Toast.makeText(this, R.string.err_conditions, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean vendeur = rgTypeCompte.getCheckedRadioButtonId() == R.id.rbVendeur;
        MarketData.ajouterUtilisateur(new Utilisateur(nom, email, motDePasse, vendeur));

        // Retour vers LoginActivity avec l'e-mail du nouveau compte
        Intent resultat = new Intent();
        resultat.putExtra(EXTRA_EMAIL, email);
        setResult(RESULT_OK, resultat);
        finish();
    }

    private void afficherErreur(EditText champ, int messageRes) {
        champ.setError(getString(messageRes));
        champ.requestFocus();
    }

    /** Flèche de retour de la Toolbar. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

/*
 * Projet : IA Market
 * Fichier : LoginActivity.java
 * Description : Interface de connexion : saisie et vérification de l'e-mail et du mot de passe,
 *               accès au catalogue et lien vers la création de compte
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Utilisateur;
import com.emsi.iamarket.utils.EcranUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etMotDePasse;
    private CheckBox cbSouvenir;

    /** Reçoit l'e-mail du compte créé dans InscriptionActivity pour pré-remplir le champ. */
    private final ActivityResultLauncher<Intent> inscriptionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultat -> {
                Intent donnees = resultat.getData();
                if (resultat.getResultCode() == RESULT_OK && donnees != null) {
                    etEmail.setText(donnees.getStringExtra(InscriptionActivity.EXTRA_EMAIL));
                    etMotDePasse.setText("");
                    etMotDePasse.requestFocus();
                    Toast.makeText(this, R.string.msg_compte_cree, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_login);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        cbSouvenir = findViewById(R.id.cbSouvenir);
        Button btnConnexion = findViewById(R.id.btnConnexion);
        TextView tvCreerCompte = findViewById(R.id.tvCreerCompte);

        // « Se souvenir de moi » : on pré-remplit l'e-mail mémorisé
        String emailMemorise = MarketData.getEmailMemorise();
        if (savedInstanceState == null && emailMemorise != null) {
            etEmail.setText(emailMemorise);
            cbSouvenir.setChecked(true);
        }

        btnConnexion.setOnClickListener(v -> seConnecter());
        tvCreerCompte.setOnClickListener(v ->
                inscriptionLauncher.launch(new Intent(this, InscriptionActivity.class)));
    }

    private void seConnecter() {
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();

        if (TextUtils.isEmpty(email)) {
            afficherErreur(etEmail, R.string.err_champ_obligatoire);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            afficherErreur(etEmail, R.string.err_email_invalide);
            return;
        }
        if (TextUtils.isEmpty(motDePasse)) {
            afficherErreur(etMotDePasse, R.string.err_champ_obligatoire);
            return;
        }

        Utilisateur utilisateur = MarketData.connecter(email, motDePasse);
        if (utilisateur == null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.titre_echec_connexion)
                    .setMessage(R.string.msg_identifiants_incorrects)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return;
        }

        MarketData.setEmailMemorise(cbSouvenir.isChecked() ? email : null);

        // Navigation vers l'accueil en transmettant le nom de l'utilisateur
        Intent intent = new Intent(this, AccueilActivity.class);
        intent.putExtra(AccueilActivity.EXTRA_NOM_UTILISATEUR, utilisateur.getNom());
        startActivity(intent);
        finish();
    }

    private void afficherErreur(EditText champ, int messageRes) {
        champ.setError(getString(messageRes));
        champ.requestFocus();
    }
}

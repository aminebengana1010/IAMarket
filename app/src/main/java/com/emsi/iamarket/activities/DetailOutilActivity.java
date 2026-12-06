/*
 * Projet : IA Market
 * Fichier : DetailOutilActivity.java
 * Description : Interface de détails d'un outil : informations, choix de la formule,
 *               réservation d'une démo (DatePickerDialog + TimePickerDialog) et ajout au panier
 * Responsable(s) :
 * - GACIMI Taha
 */
package com.emsi.iamarket.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Outil;
import com.emsi.iamarket.utils.EcranUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DetailOutilActivity extends AppCompatActivity {

    /** Identifiant de l'outil à afficher, transmis par AccueilActivity. */
    public static final String EXTRA_ID_OUTIL = "com.emsi.iamarket.ID_OUTIL";

    private static final String ETAT_DEMO = "etat_demo";

    private Outil outil;
    private RadioGroup rgFormule;
    private TextView tvPrixChoisi;
    private TextView tvDemoReservee;
    private final Calendar dateDemo = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_detail_outil);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));

        // Donnée reçue de AccueilActivity
        int idOutil = getIntent().getIntExtra(EXTRA_ID_OUTIL, -1);
        outil = MarketData.getOutilParId(idOutil);
        if (outil == null) {
            Toast.makeText(this, R.string.err_outil_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.titre_details);
            actionBar.setSubtitle(outil.getNom());
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        afficherInformations();

        // Choix de la formule
        rgFormule = findViewById(R.id.rgFormule);
        RadioButton rbMensuelle = findViewById(R.id.rbMensuelle);
        RadioButton rbAnnuelle = findViewById(R.id.rbAnnuelle);
        rbMensuelle.setText(getString(R.string.format_formule_mensuelle, outil.getPrixMensuel()));
        rbAnnuelle.setText(getString(R.string.format_formule_annuelle, outil.getPrixAnnuel()));
        tvPrixChoisi = findViewById(R.id.tvPrixChoisi);
        rgFormule.setOnCheckedChangeListener((groupe, idCoche) -> majPrixChoisi());
        majPrixChoisi();

        // Démo réservée (restaurée après une rotation)
        tvDemoReservee = findViewById(R.id.tvDemoReservee);
        if (savedInstanceState != null) {
            String demo = savedInstanceState.getString(ETAT_DEMO);
            if (demo != null) {
                tvDemoReservee.setText(demo);
                tvDemoReservee.setVisibility(View.VISIBLE);
            }
        }

        Button btnReserverDemo = findViewById(R.id.btnReserverDemo);
        Button btnAjouterPanier = findViewById(R.id.btnAjouterPanier);
        btnReserverDemo.setOnClickListener(v -> choisirDateDemo());
        btnAjouterPanier.setOnClickListener(v -> ajouterAuPanier());
    }

    private void afficherInformations() {
        ImageView ivIcone = findViewById(R.id.ivIconeDetail);
        TextView tvNom = findViewById(R.id.tvNomDetail);
        TextView tvVendeur = findViewById(R.id.tvVendeurDetail);
        TextView tvCategorie = findViewById(R.id.tvCategorieDetail);
        TextView tvDescription = findViewById(R.id.tvDescriptionDetail);

        ivIcone.setImageResource(MarketData.iconePourCategorie(outil.getCategorie()));
        tvNom.setText(outil.getNom());
        tvVendeur.setText(getString(R.string.format_par_vendeur, outil.getVendeur()));
        tvCategorie.setText(outil.getCategorie());
        tvDescription.setText(outil.getDescription());

        // Tableau des caractéristiques (TableLayout)
        TextView tvValCategorie = findViewById(R.id.tvValCategorie);
        TextView tvValPrixMensuel = findViewById(R.id.tvValPrixMensuel);
        TextView tvValPrixAnnuel = findViewById(R.id.tvValPrixAnnuel);
        TextView tvValEssai = findViewById(R.id.tvValEssai);
        TextView tvValApi = findViewById(R.id.tvValApi);

        tvValCategorie.setText(outil.getCategorie());
        tvValPrixMensuel.setText(getString(R.string.format_prix, outil.getPrixMensuel()));
        tvValPrixAnnuel.setText(getString(R.string.format_prix, outil.getPrixAnnuel()));
        tvValEssai.setText(outil.isEssaiGratuit() ? R.string.oui : R.string.non);
        tvValApi.setText(outil.isApiDisponible() ? R.string.oui : R.string.non);
    }

    private boolean formuleAnnuelle() {
        return rgFormule.getCheckedRadioButtonId() == R.id.rbAnnuelle;
    }

    private void majPrixChoisi() {
        double prix = formuleAnnuelle() ? outil.getPrixAnnuel() : outil.getPrixMensuel();
        tvPrixChoisi.setText(getString(R.string.format_prix_a_payer, prix));
    }

    // -------------------------------------------------- Réservation d'une démo

    private void choisirDateDemo() {
        Calendar maintenant = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            dateDemo.set(Calendar.YEAR, annee);
            dateDemo.set(Calendar.MONTH, mois);
            dateDemo.set(Calendar.DAY_OF_MONTH, jour);
            choisirHeureDemo();
        }, maintenant.get(Calendar.YEAR), maintenant.get(Calendar.MONTH),
                maintenant.get(Calendar.DAY_OF_MONTH));
        // Impossible de choisir une date passée
        dialog.getDatePicker().setMinDate(maintenant.getTimeInMillis() - 1000);
        dialog.show();
    }

    private void choisirHeureDemo() {
        TimePickerDialog dialog = new TimePickerDialog(this, (vue, heure, minute) -> {
            dateDemo.set(Calendar.HOUR_OF_DAY, heure);
            dateDemo.set(Calendar.MINUTE, minute);
            dateDemo.set(Calendar.SECOND, 0);
            if (dateDemo.before(Calendar.getInstance())) {
                Toast.makeText(this, R.string.err_date_passee, Toast.LENGTH_SHORT).show();
                return;
            }
            confirmerDemo();
        }, 10, 0, true);
        dialog.show();
    }

    /** AlertDialog de confirmation de la démo choisie. */
    private void confirmerDemo() {
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(dateDemo.getTime());
        String heure = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(dateDemo.getTime());

        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_reserver_demo)
                .setMessage(getString(R.string.format_confirmer_demo, outil.getNom(), date, heure))
                .setPositiveButton(R.string.confirmer, (dialog, which) -> {
                    tvDemoReservee.setText(getString(R.string.format_demo_reservee, date, heure));
                    tvDemoReservee.setVisibility(View.VISIBLE);
                    Toast.makeText(this, R.string.msg_demo_reservee, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    // ------------------------------------------------------------------ Panier

    private void ajouterAuPanier() {
        boolean annuel = formuleAnnuelle();
        MarketData.ajouterAuPanier(outil, annuel);

        // Navigation vers le panier en transmettant le nom de l'outil et la formule
        Intent intent = new Intent(this, PanierActivity.class);
        intent.putExtra(PanierActivity.EXTRA_NOM_OUTIL, outil.getNom());
        intent.putExtra(PanierActivity.EXTRA_FORMULE,
                getString(annuel ? R.string.formule_annuelle : R.string.formule_mensuelle));
        startActivity(intent);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (tvDemoReservee != null && tvDemoReservee.getVisibility() == View.VISIBLE) {
            outState.putString(ETAT_DEMO, tvDemoReservee.getText().toString());
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

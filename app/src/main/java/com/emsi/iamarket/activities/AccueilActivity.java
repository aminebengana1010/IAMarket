/*
 * Projet : IA Market
 * Fichier : AccueilActivity.java
 * Description : Interface d'accueil : catalogue des outils IA (ListView + ArrayAdapter),
 *               filtre par catégorie (Spinner), menu d'options, PopupMenu et cycle de vie
 * Responsable(s) :
 * - GACIMI Taha
 */
package com.emsi.iamarket.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import com.emsi.iamarket.R;
import com.emsi.iamarket.adapters.OutilAdapter;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Outil;
import com.emsi.iamarket.models.Utilisateur;
import com.emsi.iamarket.utils.EcranUtils;

import java.util.ArrayList;
import java.util.Collections;

public class AccueilActivity extends AppCompatActivity {

    /** Nom de l'utilisateur connecté, transmis par LoginActivity. */
    public static final String EXTRA_NOM_UTILISATEUR = "com.emsi.iamarket.NOM_UTILISATEUR";
    /** Message de confirmation transmis par CommandeActivity. */
    public static final String EXTRA_MESSAGE = "com.emsi.iamarket.MESSAGE";

    /** Filtre Logcat pour suivre le cycle de vie : tag « CycleDeVie ». */
    private static final String TAG = "CycleDeVie";
    private static final String ETAT_CATEGORIE = "etat_categorie";

    private final ArrayList<Outil> outilsAffiches = new ArrayList<>();
    private final ArrayList<String> categories = new ArrayList<>();
    private OutilAdapter adapter;
    private Spinner spCategories;
    private TextView tvNombreOutils;
    private String nomUtilisateur;

    /** Reçoit le nouvel outil saisi dans AjouterOutilActivity. */
    private final ActivityResultLauncher<Intent> publicationLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultat -> {
                Intent donnees = resultat.getData();
                if (resultat.getResultCode() == RESULT_OK && donnees != null) {
                    ajouterOutilPublie(donnees);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EcranUtils.activerEdgeToEdge(this);
        setContentView(R.layout.activity_accueil);
        EcranUtils.appliquerMargesSysteme(findViewById(R.id.main));
        Log.d(TAG, "AccueilActivity : onCreate()");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        // Donnée reçue de LoginActivity
        nomUtilisateur = getIntent().getStringExtra(EXTRA_NOM_UTILISATEUR);
        if (nomUtilisateur == null) {
            nomUtilisateur = getString(R.string.invite);
        }
        TextView tvBienvenue = findViewById(R.id.tvBienvenue);
        tvBienvenue.setText(getString(R.string.format_bienvenue, nomUtilisateur));
        tvNombreOutils = findViewById(R.id.tvNombreOutils);

        // Spinner des catégories (ArrayAdapter)
        categories.add(getString(R.string.toutes_categories));
        Collections.addAll(categories, MarketData.CATEGORIES);
        spCategories = findViewById(R.id.spCategories);
        ArrayAdapter<String> adapterCategories =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategories.setAdapter(adapterCategories);

        // ListView des outils (ArrayAdapter personnalisé)
        ListView lvOutils = findViewById(R.id.lvOutils);
        adapter = new OutilAdapter(this, outilsAffiches, this::afficherPopupMenu);
        lvOutils.setAdapter(adapter);
        lvOutils.setEmptyView(findViewById(R.id.tvListeVide));
        lvOutils.setOnItemClickListener((parent, vue, position, id) ->
                ouvrirDetails(outilsAffiches.get(position)));

        if (savedInstanceState != null) {
            // Après une rotation de l'écran : on restaure la catégorie choisie
            spCategories.setSelection(savedInstanceState.getInt(ETAT_CATEGORIE, 0));
            Toast.makeText(this, R.string.msg_etat_restaure, Toast.LENGTH_SHORT).show();
        }

        spCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View vue, int position, long id) {
                filtrerOutils();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Rien à faire
            }
        });

        filtrerOutils();
    }

    /** Met à jour la liste selon la catégorie choisie et actualise l'affichage. */
    private void filtrerOutils() {
        int position = spCategories.getSelectedItemPosition();
        String categorie = position <= 0 ? null : categories.get(position);
        outilsAffiches.clear();
        outilsAffiches.addAll(MarketData.getOutilsParCategorie(categorie));
        adapter.notifyDataSetChanged();
        int nombre = outilsAffiches.size();
        tvNombreOutils.setText(getResources().getQuantityString(R.plurals.nombre_outils, nombre, nombre));
    }

    private void ouvrirDetails(Outil outil) {
        Intent intent = new Intent(this, DetailOutilActivity.class);
        intent.putExtra(DetailOutilActivity.EXTRA_ID_OUTIL, outil.getId());
        startActivity(intent);
    }

    /** PopupMenu associé au bouton « ⋮ » de chaque outil. */
    private void afficherPopupMenu(View ancre, Outil outil) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup_outil, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                ouvrirDetails(outil);
                return true;
            } else if (id == R.id.popup_ajouter_panier) {
                boolean ajoute = MarketData.ajouterAuPanier(outil, false);
                int message = ajoute ? R.string.format_ajoute_panier : R.string.format_deja_panier;
                Toast.makeText(this, getString(message, outil.getNom()), Toast.LENGTH_SHORT).show();
                invalidateOptionsMenu();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void ajouterOutilPublie(Intent donnees) {
        String nom = donnees.getStringExtra(AjouterOutilActivity.EXTRA_NOM);
        String description = donnees.getStringExtra(AjouterOutilActivity.EXTRA_DESCRIPTION);
        String categorie = donnees.getStringExtra(AjouterOutilActivity.EXTRA_CATEGORIE);
        double prix = donnees.getDoubleExtra(AjouterOutilActivity.EXTRA_PRIX, 0);
        boolean essai = donnees.getBooleanExtra(AjouterOutilActivity.EXTRA_ESSAI_GRATUIT, false);
        boolean api = donnees.getBooleanExtra(AjouterOutilActivity.EXTRA_API_DISPONIBLE, false);

        MarketData.ajouterOutil(nom, nomUtilisateur, categorie, description, prix, essai, api);
        spCategories.setSelection(0);
        filtrerOutils();
        Toast.makeText(this, getString(R.string.format_outil_publie, nom), Toast.LENGTH_LONG).show();
    }

    // ------------------------------------------------------------- Menu d'options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        // « Publier un outil » n'est visible que pour les comptes vendeur
        Utilisateur utilisateur = MarketData.getUtilisateurConnecte();
        menu.findItem(R.id.action_publier).setVisible(utilisateur != null && utilisateur.isVendeur());
        menu.findItem(R.id.action_panier).setTitle(
                getString(R.string.format_menu_panier, MarketData.getNombreArticles()));
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_panier) {
            startActivity(new Intent(this, PanierActivity.class));
            return true;
        } else if (id == R.id.action_publier) {
            Intent intent = new Intent(this, AjouterOutilActivity.class);
            intent.putExtra(AjouterOutilActivity.EXTRA_NOM_VENDEUR, nomUtilisateur);
            publicationLauncher.launch(intent);
            return true;
        } else if (id == R.id.action_a_propos) {
            new AlertDialog.Builder(this)
                    .setIcon(R.drawable.ic_info)
                    .setTitle(R.string.titre_a_propos)
                    .setMessage(R.string.msg_a_propos)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_deconnexion) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** AlertDialog de confirmation avant la déconnexion. */
    private void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_deconnexion)
                .setTitle(R.string.titre_deconnexion)
                .setMessage(R.string.msg_confirmer_deconnexion)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    MarketData.deconnecter();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    /** Appelée quand CommandeActivity revient à l'accueil (FLAG_ACTIVITY_CLEAR_TOP). */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        if (message != null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.titre_merci)
                    .setMessage(message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        }
    }

    // ------------------------------------------------------------- Cycle de vie

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "AccueilActivity : onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "AccueilActivity : onResume()");
        // Le catalogue ou le panier ont pu changer dans un autre écran : on actualise
        filtrerOutils();
        invalidateOptionsMenu();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "AccueilActivity : onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "AccueilActivity : onStop()");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "AccueilActivity : onRestart()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "AccueilActivity : onDestroy()");
    }

    /** Sauvegarde de l'état avant la destruction (ex. : changement d'orientation). */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ETAT_CATEGORIE, spCategories.getSelectedItemPosition());
        Log.d(TAG, "AccueilActivity : onSaveInstanceState()");
    }
}

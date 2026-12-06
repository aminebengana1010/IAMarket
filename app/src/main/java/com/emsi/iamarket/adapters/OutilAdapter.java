/*
 * Projet : IA Market
 * Fichier : OutilAdapter.java
 * Description : ArrayAdapter personnalisé qui affiche chaque outil IA dans la ListView de l'accueil
 * Responsable(s) :
 * - GACIMI Taha
 */
package com.emsi.iamarket.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.emsi.iamarket.R;
import com.emsi.iamarket.data.MarketData;
import com.emsi.iamarket.models.Outil;

import java.util.List;

public class OutilAdapter extends ArrayAdapter<Outil> {

    /** Appelé quand l'utilisateur touche le bouton « ⋮ » d'un outil. */
    public interface OnMenuOutilListener {
        void onMenuOutil(View ancre, Outil outil);
    }

    private final LayoutInflater inflater;
    private final OnMenuOutilListener listener;

    public OutilAdapter(@NonNull Context context, @NonNull List<Outil> outils,
                        @Nullable OnMenuOutilListener listener) {
        super(context, R.layout.item_outil, outils);
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View vue = convertView;
        ViewHolder holder;
        if (vue == null) {
            vue = inflater.inflate(R.layout.item_outil, parent, false);
            holder = new ViewHolder(vue);
            vue.setTag(holder);
        } else {
            holder = (ViewHolder) vue.getTag();
        }

        Outil outil = getItem(position);
        if (outil != null) {
            Context context = getContext();
            holder.ivIcone.setImageResource(MarketData.iconePourCategorie(outil.getCategorie()));
            holder.tvNom.setText(outil.getNom());
            holder.tvInfos.setText(context.getString(R.string.format_vendeur_categorie,
                    outil.getVendeur(), outil.getCategorie()));
            holder.tvPrix.setText(context.getString(R.string.format_prix_mois, outil.getPrixMensuel()));
            holder.tvEssai.setVisibility(outil.isEssaiGratuit() ? View.VISIBLE : View.GONE);
            holder.btnMenu.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMenuOutil(v, outil);
                }
            });
        }
        return vue;
    }

    /** Garde les références des vues d'une ligne pour éviter des findViewById répétés. */
    private static class ViewHolder {
        final ImageView ivIcone;
        final TextView tvNom;
        final TextView tvInfos;
        final TextView tvPrix;
        final TextView tvEssai;
        final ImageButton btnMenu;

        ViewHolder(View vue) {
            ivIcone = vue.findViewById(R.id.ivIconeOutil);
            tvNom = vue.findViewById(R.id.tvNomOutil);
            tvInfos = vue.findViewById(R.id.tvInfosOutil);
            tvPrix = vue.findViewById(R.id.tvPrixOutil);
            tvEssai = vue.findViewById(R.id.tvEssaiOutil);
            btnMenu = vue.findViewById(R.id.btnMenuOutil);
        }
    }
}

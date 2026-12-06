/*
 * Projet : IA Market
 * Fichier : EcranUtils.java
 * Description : Outils d'affichage communs (marges des barres système et du clavier)
 * Responsable(s) :
 * - AHMICH Houssam
 */
package com.emsi.iamarket.utils;

import android.graphics.Color;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class EcranUtils {

    /** Voile semi-transparent sous la barre de navigation des anciens Android (7.x). */
    private static final int VOILE_NAVIGATION = Color.argb(0x80, 0x1b, 0x1b, 0x1b);

    private EcranUtils() {
    }

    /**
     * Active l'affichage plein écran (edge-to-edge) avec des icônes sombres dans les barres
     * système, car le fond de l'application est clair (même si le téléphone est en mode sombre).
     */
    public static void activerEdgeToEdge(ComponentActivity activite) {
        EdgeToEdge.enable(activite,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, VOILE_NAVIGATION));
    }

    /**
     * Ajoute à la vue racine une marge égale à la taille des barres système
     * (barre d'état, barre de navigation) et du clavier, pour que le contenu
     * ne passe jamais dessous (mode « edge-to-edge » d'Android 15).
     */
    public static void appliquerMargesSysteme(View racine) {
        ViewCompat.setOnApplyWindowInsetsListener(racine, (v, insets) -> {
            Insets barres = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barres.left, barres.top, barres.right, barres.bottom);
            return insets;
        });
    }
}

/*
 * Projet : IA Market
 * Fichier : Outil.java
 * Description : Modèle représentant un outil d'intelligence artificielle vendu sur la marketplace
 * Responsable(s) :
 * - GACIMI Taha
 */
package com.emsi.iamarket.models;

public class Outil {

    /** Un abonnement annuel coûte 10 mois (2 mois offerts). */
    public static final int MOIS_FACTURES_PAR_AN = 10;

    private final int id;
    private final String nom;
    private final String vendeur;
    private final String categorie;
    private final String description;
    private final double prixMensuel;
    private final boolean essaiGratuit;
    private final boolean apiDisponible;

    public Outil(int id, String nom, String vendeur, String categorie, String description,
                 double prixMensuel, boolean essaiGratuit, boolean apiDisponible) {
        this.id = id;
        this.nom = nom;
        this.vendeur = vendeur;
        this.categorie = categorie;
        this.description = description;
        this.prixMensuel = prixMensuel;
        this.essaiGratuit = essaiGratuit;
        this.apiDisponible = apiDisponible;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getVendeur() {
        return vendeur;
    }

    public String getCategorie() {
        return categorie;
    }

    public String getDescription() {
        return description;
    }

    public double getPrixMensuel() {
        return prixMensuel;
    }

    public double getPrixAnnuel() {
        return prixMensuel * MOIS_FACTURES_PAR_AN;
    }

    public boolean isEssaiGratuit() {
        return essaiGratuit;
    }

    public boolean isApiDisponible() {
        return apiDisponible;
    }

    @Override
    public String toString() {
        return nom;
    }
}

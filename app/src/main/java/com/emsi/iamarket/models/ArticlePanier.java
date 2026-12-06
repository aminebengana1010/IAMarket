/*
 * Projet : IA Market
 * Fichier : ArticlePanier.java
 * Description : Ligne du panier : un outil et la formule choisie (mensuelle ou annuelle)
 * Responsable(s) :
 * - BENGANA Amine
 */
package com.emsi.iamarket.models;

public class ArticlePanier {

    private final Outil outil;
    private boolean annuel;

    public ArticlePanier(Outil outil, boolean annuel) {
        this.outil = outil;
        this.annuel = annuel;
    }

    public Outil getOutil() {
        return outil;
    }

    public boolean isAnnuel() {
        return annuel;
    }

    public void setAnnuel(boolean annuel) {
        this.annuel = annuel;
    }

    /** Prix de la ligne selon la formule choisie. */
    public double getPrix() {
        return annuel ? outil.getPrixAnnuel() : outil.getPrixMensuel();
    }

    @Override
    public String toString() {
        return outil.getNom();
    }
}

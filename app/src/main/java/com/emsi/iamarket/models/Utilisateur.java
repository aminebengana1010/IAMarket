/*
 * Projet : IA Market
 * Fichier : Utilisateur.java
 * Description : Modèle représentant un compte utilisateur (acheteur ou vendeur)
 * Responsable(s) :
 * - AHMICH Houssam
 */
package com.emsi.iamarket.models;

public class Utilisateur {

    private final String nom;
    private final String email;
    private final String motDePasse;
    private final boolean vendeur;

    public Utilisateur(String nom, String email, String motDePasse, boolean vendeur) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.vendeur = vendeur;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public boolean isVendeur() {
        return vendeur;
    }

    /** Vérifie l'e-mail (sans tenir compte des majuscules) et le mot de passe. */
    public boolean verifier(String emailSaisi, String motDePasseSaisi) {
        return email.equalsIgnoreCase(emailSaisi) && motDePasse.equals(motDePasseSaisi);
    }
}

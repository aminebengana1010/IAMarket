/*
 * Projet : IA Market
 * Fichier : MarketData.java
 * Description : Données fictives de l'application (outils, utilisateurs, panier) stockées en mémoire
 *               dans des collections Java. Elles seront remplacées par une base de données au TP suivant.
 * Responsable(s) :
 * - GACIMI Taha
 * - AHMICH Houssam
 */
package com.emsi.iamarket.data;

import com.emsi.iamarket.R;
import com.emsi.iamarket.models.ArticlePanier;
import com.emsi.iamarket.models.Outil;
import com.emsi.iamarket.models.Utilisateur;

import java.util.ArrayList;
import java.util.List;

public final class MarketData {

    /** Catégories d'outils proposées sur la marketplace. */
    public static final String[] CATEGORIES = {"Chatbot", "Image", "Texte", "Audio", "Code"};

    private static final ArrayList<Outil> OUTILS = new ArrayList<>();
    private static final ArrayList<Utilisateur> UTILISATEURS = new ArrayList<>();
    private static final ArrayList<ArticlePanier> PANIER = new ArrayList<>();

    private static Utilisateur utilisateurConnecte;
    private static String emailMemorise;
    private static int prochainId = 1;

    static {
        // Comptes de démonstration
        UTILISATEURS.add(new Utilisateur("Vendeur Démo", "vendeur@iamarket.ma", "1234", true));
        UTILISATEURS.add(new Utilisateur("Acheteur Démo", "acheteur@iamarket.ma", "1234", false));

        // Catalogue fictif
        creerOutil("ChatPro Assistant", "NeoLabs", "Chatbot",
                "Assistant conversationnel pour répondre aux questions de vos clients 24h/24, "
                        + "en français, en arabe et en anglais.", 149, true, true);
        creerOutil("SupportBot Atlas", "Atlas AI", "Chatbot",
                "Chatbot de service client qui s'intègre à votre site web et à WhatsApp, "
                        + "avec transfert vers un agent humain.", 299, false, true);
        creerOutil("PixelDream", "Studio Lumière", "Image",
                "Génère des illustrations et des visuels marketing à partir d'une simple description.",
                99, true, false);
        creerOutil("LogoForge IA", "BrandForge", "Image",
                "Crée des propositions de logos et de chartes graphiques pour votre entreprise.",
                79, true, false);
        creerOutil("RédacPlus", "Plume IA", "Texte",
                "Rédige et corrige vos articles, e-mails et publications pour les réseaux sociaux.",
                89, true, true);
        creerOutil("Traduction Darija", "Maghreb NLP", "Texte",
                "Traduit entre la darija, l'arabe, le français et l'anglais en gardant le ton du message.",
                59, false, true);
        creerOutil("VoixClaire", "SonicMind", "Audio",
                "Transforme un texte en voix naturelle pour vos vidéos, podcasts et annonces.",
                129, false, true);
        creerOutil("TranscriptIA", "EchoSoft", "Audio",
                "Transcrit automatiquement vos réunions et cours en texte, avec résumé des points clés.",
                69, true, false);
        creerOutil("CodeMentor", "DevBrain", "Code",
                "Explique, complète et corrige votre code Java, Python et JavaScript.",
                199, true, true);
        creerOutil("SQL Wizard", "DataNest", "Code",
                "Écrit des requêtes SQL à partir d'une question posée en langage naturel.",
                49, false, false);
    }

    private MarketData() {
    }

    // ------------------------------------------------------------------ Outils

    private static Outil creerOutil(String nom, String vendeur, String categorie, String description,
                                    double prix, boolean essai, boolean api) {
        Outil outil = new Outil(prochainId++, nom, vendeur, categorie, description, prix, essai, api);
        OUTILS.add(outil);
        return outil;
    }

    /** Ajoute un nouvel outil en tête du catalogue (publication par un vendeur). */
    public static Outil ajouterOutil(String nom, String vendeur, String categorie, String description,
                                     double prix, boolean essai, boolean api) {
        Outil outil = new Outil(prochainId++, nom, vendeur, categorie, description, prix, essai, api);
        OUTILS.add(0, outil);
        return outil;
    }

    /** Retourne les outils d'une catégorie, ou tous les outils si la catégorie est nulle. */
    public static List<Outil> getOutilsParCategorie(String categorie) {
        ArrayList<Outil> resultat = new ArrayList<>();
        for (Outil outil : OUTILS) {
            if (categorie == null || outil.getCategorie().equals(categorie)) {
                resultat.add(outil);
            }
        }
        return resultat;
    }

    public static Outil getOutilParId(int id) {
        for (Outil outil : OUTILS) {
            if (outil.getId() == id) {
                return outil;
            }
        }
        return null;
    }

    /** Icône (drawable) correspondant à une catégorie. */
    public static int iconePourCategorie(String categorie) {
        if ("Chatbot".equals(categorie)) {
            return R.drawable.ic_cat_chatbot;
        } else if ("Image".equals(categorie)) {
            return R.drawable.ic_cat_image;
        } else if ("Texte".equals(categorie)) {
            return R.drawable.ic_cat_texte;
        } else if ("Audio".equals(categorie)) {
            return R.drawable.ic_cat_audio;
        } else if ("Code".equals(categorie)) {
            return R.drawable.ic_cat_code;
        }
        return R.drawable.ic_cat_chatbot;
    }

    // ------------------------------------------------------------ Utilisateurs

    /** Retourne l'utilisateur correspondant aux identifiants, ou null s'ils sont incorrects. */
    public static Utilisateur connecter(String email, String motDePasse) {
        for (Utilisateur utilisateur : UTILISATEURS) {
            if (utilisateur.verifier(email, motDePasse)) {
                utilisateurConnecte = utilisateur;
                return utilisateur;
            }
        }
        return null;
    }

    public static boolean emailExiste(String email) {
        for (Utilisateur utilisateur : UTILISATEURS) {
            if (utilisateur.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    public static void ajouterUtilisateur(Utilisateur utilisateur) {
        UTILISATEURS.add(utilisateur);
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static void deconnecter() {
        utilisateurConnecte = null;
        PANIER.clear();
    }

    public static String getEmailMemorise() {
        return emailMemorise;
    }

    public static void setEmailMemorise(String email) {
        emailMemorise = email;
    }

    // ------------------------------------------------------------------ Panier

    /** Liste du panier (la même instance est utilisée par l'adaptateur de PanierActivity). */
    public static List<ArticlePanier> getPanier() {
        return PANIER;
    }

    /**
     * Ajoute un outil au panier. S'il y est déjà, sa formule est mise à jour.
     *
     * @return true si l'outil a été ajouté, false s'il était déjà dans le panier
     */
    public static boolean ajouterAuPanier(Outil outil, boolean annuel) {
        for (ArticlePanier article : PANIER) {
            if (article.getOutil().getId() == outil.getId()) {
                article.setAnnuel(annuel);
                return false;
            }
        }
        PANIER.add(new ArticlePanier(outil, annuel));
        return true;
    }

    public static void retirerDuPanier(int position) {
        if (position >= 0 && position < PANIER.size()) {
            PANIER.remove(position);
        }
    }

    public static void viderPanier() {
        PANIER.clear();
    }

    public static int getNombreArticles() {
        return PANIER.size();
    }

    public static double getTotalPanier() {
        double total = 0;
        for (ArticlePanier article : PANIER) {
            total += article.getPrix();
        }
        return total;
    }
}

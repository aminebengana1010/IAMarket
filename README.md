# IA Market

Marketplace Android d'outils d'intelligence artificielle : les acheteurs parcourent un catalogue d'outils IA (chatbots, génération d'images, texte, audio, code), les ajoutent à leur panier et passent commande ; les vendeurs publient leurs propres outils.

**Module :** Développement Mobile · EMSI · 2026-2027
**TP 1 :** Conception et développement des interfaces graphiques
**Groupe 6 :** AHMICH Houssam · GACIMI Taha · BENGANA Amine

## Comptes de démonstration

| Compte | E-mail | Mot de passe |
|---|---|---|
| Vendeur (peut publier un outil) | `vendeur@iamarket.ma` | `1234` |
| Acheteur | `acheteur@iamarket.ma` | `1234` |

Un nouveau compte peut aussi être créé depuis l'écran d'inscription. Les données sont fictives et restent en mémoire : elles sont réinitialisées au redémarrage de l'application. La base de données sera ajoutée au TP suivant.

## Ouvrir le projet et générer l'APK

1. Android Studio → **File › Open** → choisir le dossier `IAMarket`.
2. Attendre la fin de la synchronisation Gradle (la première fois, Android Studio télécharge Gradle et les bibliothèques).
3. Lancer l'application sur un émulateur ou un téléphone avec ▶ **Run 'app'**.
4. Générer l'APK : **Build › Build App Bundle(s) / APK(s) › Build APK(s)**.
   Le fichier se trouve ensuite dans `app/build/outputs/apk/debug/app-debug.apk`.

En cas d'erreur de synchronisation liée à la version de Java, choisir un JDK 17 ou 21 dans **Settings › Build, Execution, Deployment › Build Tools › Gradle › Gradle JDK**. Si Android Studio propose de mettre à jour le plugin Android Gradle (« AGP Upgrade Assistant »), la mise à jour peut être acceptée.

## Publier sur GitHub

Dans Android Studio : **VCS › Share Project on GitHub** (ou **Git › GitHub › Share Project on GitHub**), puis choisir le nom du dépôt. En ligne de commande :

```bash
git init
git add .
git commit -m "TP1 : interfaces graphiques de IA Market"
git branch -M main
git remote add origin https://github.com/<votre-compte>/IAMarket.git
git push -u origin main
```

## Écrans (7 activités)

| Activité | Rôle |
|---|---|
| `LoginActivity` | Connexion, vérification des champs, « Se souvenir de moi » |
| `InscriptionActivity` | Création de compte, choix Acheteur / Vendeur |
| `AccueilActivity` | Catalogue, filtre par catégorie, menu d'options, PopupMenu, cycle de vie |
| `DetailOutilActivity` | Détails d'un outil, choix de la formule, réservation d'une démo |
| `PanierActivity` | Panier, total, suppression avec confirmation |
| `CommandeActivity` | Récapitulatif, mode de paiement, confirmation de l'achat |
| `AjouterOutilActivity` | Publication d'un nouvel outil (vendeur) |

## Où trouver chaque exigence du TP

| Exigence | Emplacement |
|---|---|
| TextView, EditText, Button, ImageView, RadioButton, CheckBox, Spinner | Tous les écrans (RadioButton : inscription et détails ; Spinner : accueil, commande, publication) |
| LinearLayout, ConstraintLayout, FrameLayout, TableLayout | `activity_login.xml` (ConstraintLayout + FrameLayout), `activity_detail_outil.xml` (TableLayout), LinearLayout partout |
| Données fictives dans des collections Java | `data/MarketData.java` |
| ListView / Spinner + ArrayAdapter | `adapters/OutilAdapter.java` (ArrayAdapter personnalisé), Spinner des catégories, ListView du panier |
| Sélection d'un élément et affichage de ses informations | Clic sur un outil → `DetailOutilActivity` |
| Actualisation après modification | Suppression dans le panier, vidage du panier, publication d'un outil (`notifyDataSetChanged()`) |
| Navigation par Intent + `putExtra()` / `getStringExtra()` | Nom de l'utilisateur (Login → Accueil), nom de l'outil et formule (Détails → Panier), total (Panier → Commande), etc. |
| Boutons de retour | Flèche de la Toolbar sur chaque écran (`onSupportNavigateUp()`) |
| strings.xml, colors.xml, thème | `res/values/` (`strings.xml`, `colors.xml`, `themes.xml`, `dimens.xml`, `arrays.xml`) |
| Ressources shape | `res/drawable/bg_*.xml` (boutons, champs, cartes, badges, cercles, dégradés) |
| Toolbar | `layout/toolbar.xml`, incluse dans chaque écran |
| Menu d'options (≥ 2 actions) | `menu/menu_accueil.xml` : Panier, Publier un outil, À propos, Déconnexion ; `menu/menu_panier.xml` : Vider le panier |
| PopupMenu | Bouton « ⋮ » de chaque outil (`menu/menu_popup_outil.xml`) |
| AlertDialog | Échec de connexion, déconnexion, à propos, démo, retrait du panier, vidage, achat, abandon de la publication |
| DatePickerDialog + TimePickerDialog | « Réserver une démo » dans `DetailOutilActivity` |
| Cycle de vie (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`) | `AccueilActivity` : messages dans le Logcat avec le filtre `CycleDeVie` |
| Changement d'orientation | `AccueilActivity.onSaveInstanceState()` conserve la catégorie choisie (un Toast le confirme) ; `DetailOutilActivity` conserve la démo réservée |

### Tester le cycle de vie

1. Ouvrir le Logcat dans Android Studio et filtrer avec `tag:CycleDeVie`.
2. Se connecter : `onCreate → onStart → onResume`.
3. Ouvrir un outil : `onPause → onStop`. Revenir : `onRestart → onStart → onResume`.
4. Choisir une catégorie puis tourner l'écran : `onPause → onStop → onSaveInstanceState → onDestroy → onCreate → onStart → onResume`. La catégorie choisie est conservée.

## Organisation du code

```
app/src/main/java/com/emsi/iamarket/
├── activities/   7 activités (un écran chacune)
├── adapters/     OutilAdapter (ArrayAdapter personnalisé)
├── data/         MarketData (données fictives : outils, comptes, panier)
├── models/       Outil, Utilisateur, ArticlePanier
└── utils/        EcranUtils (affichage plein écran)
```

## Répartition du travail

| Membre | Fichiers |
|---|---|
| AHMICH Houssam | Connexion et inscription (`LoginActivity`, `InscriptionActivity`, `Utilisateur`, `EcranUtils` et leurs layouts) |
| GACIMI Taha | Catalogue et détails (`AccueilActivity`, `DetailOutilActivity`, `OutilAdapter`, `Outil`, `MarketData`, menus de l'accueil) |
| BENGANA Amine | Panier, commande et publication (`PanierActivity`, `CommandeActivity`, `AjouterOutilActivity`, `ArticlePanier`, menu du panier) |
| Les trois | Ressources communes (`strings.xml`, `colors.xml`, `themes.xml`, `dimens.xml`, `toolbar.xml`, `AndroidManifest.xml`) |

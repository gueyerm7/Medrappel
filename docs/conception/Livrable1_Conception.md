# Livrable 1 — Conception (MedRappel / Pharmeo)

## 1. Présentation brève du projet
**MedRappel (Pharmeo)** est une application Android qui aide l’utilisateur à gérer son armoire à pharmacie au quotidien. Elle permet d’enregistrer ses médicaments, de suivre les stocks et les dates de péremption, de programmer des rappels de prise et de retrouver facilement une pharmacie à proximité ou de garde.

**Objectif :** simplifier le suivi des traitements, éviter les oublis de prise et anticiper les ruptures de stock ou les péremptions.

## 2. Acteurs
- **Utilisateur** : gère ses médicaments, consulte l’historique, reçoit des alertes et recherche une pharmacie.

## 3. Fonctionnalités principales (périmètre initial)
- **Gestion des médicaments (CRUD)** : ajouter, afficher, modifier, supprimer un médicament (nom, forme, dosage, quantité, date de péremption, posologie).
- **Ajout rapide par scan** : scanner le code-barres d’une boîte via la caméra pour préremplir les informations.
- **Rappels de prise** : programmer des horaires de prise et recevoir des notifications/rappels.
- **Suivi de stock** : mise à jour du stock après prise, alerte en cas de stock bas.
- **Historique des prises** : consulter les prises effectuées/manquées.
- **Pharmacies à proximité** : localiser une pharmacie proche via la géolocalisation / une carte (Intent implicite).
- **Infos médicament (réseau)** : récupération d’informations depuis une API REST (JSON) avec gestion des erreurs de connexion.

## 4. Correspondance avec les contraintes du projet
| Contrainte | Réponse prévue dans MedRappel |
|---|---|
| Interfaces & widgets/layouts | Écrans ergonomiques, `TextView`, `EditText`, `Button`, `ImageView`, sélecteurs (date/heure/spinner), au moins 2 `ViewGroup` (ex. `LinearLayout`, `ConstraintLayout`). |
| Listes et adaptateurs | Liste dynamique des médicaments/historique avec `ListView` + adaptateur (simple ou personnalisé). |
| Navigation & événements | Plusieurs `Activity`, `Intent` explicites avec transmission de données, gestion clics/validations. |
| Menus & dialogues | Menu (tri/filtre/options) + boîte de dialogue de confirmation (suppression, prise, etc.). |
| Persistance & CRUD | Base locale **Room/SQLite** pour médicaments, posologies, péremptions et historique. Données conservées après fermeture. |
| Multithreading | Traitements longs en arrière-plan (sync/vérification stock/appel API) via thread secondaire, avec `ProgressBar`. |
| API Android native | **Caméra** (scan code-barres) et/ou **géolocalisation/notifications** selon besoins. |
| Intent implicite & BroadcastReceiver | Intent implicite vers application de carte ; `BroadcastReceiver` pour alertes (ex. stock bas / rappel). |
| Réseau | Consommation d’une **API REST** (JSON) + gestion des erreurs réseau/timeout. |
| Sécurité & déploiement | Validation des saisies, permissions (caméra, localisation, notifications), tests et APK installable. |

## 5. Choix techniques (proposition)
- **Langage/UI** : Java + XML (selon cadre du cours).
- **Base locale** : Room (ou SQLite) pour la persistance et le CRUD.
- **Réseau** : appel REST (ex. Retrofit/HttpURLConnection selon avancement) + parsing JSON.
- **Tâches en arrière-plan** : thread secondaire / mécanisme adapté pour ne pas bloquer l’UI, avec indicateur de chargement.
- **Architecture simple** : séparation par écrans (Activities), accès données via une couche DAO/Repository simple.

## 6. Diagrammes fournis (PlantUML)
- `usecase.puml` : cas d’utilisation principaux.
- `classes.puml` : modèle de données simplifié.
- `navigation.puml` : navigation principale entre écrans.

> Remarque : les diagrammes sont volontairement simples et lisibles (style esquisse) pour ce premier livrable de conception.

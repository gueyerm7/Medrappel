# MedRappel — Pharmeo

Application Android de gestion d'une armoire à pharmacie et de rappels de prise de médicaments.

Projet réalisé dans le cadre du **TP1 Android — 4IIR (EMSI)** : activités multiples, `ListView`
avec adaptateur personnalisé, menus, dialogues et cycle de vie.

---

## Suivi des étapes (développement progressif)

Le cahier des charges exige un dépôt GitHub mis à jour après chaque séance et un APK
installable remis à chaque étape. Le planning prévisionnel est celui du dossier de conception
(`docs/conception/`, § 8).

| Étape | Contenu prévisionnel | Livrable associé | État |
|---|---|---|---|
| **1. Conception** | Analyse, UML, maquettes, architecture, modèle de données | `docs/conception/` | ✅ livré |
| **2. Interface & navigation** | Écrans, layouts, listes/adaptateurs, menus, dialogues | [`APK/MedRappel-etape2.apk`](APK/MedRappel-etape2.apk) + commit dédié | ✅ livré |
| Suite TP1 | Activités, Intents explicites, passage de données, cycle de vie | [`APK/MedRappel-v1.0.apk`](APK/MedRappel-v1.0.apk) | ✅ livré |
| 3. Persistance & CRUD | Room/SQLite, entités, CRUD complet | [`APK/MedRappel-etape3.apk`](APK/MedRappel-etape3.apk) + commit `dc0f430` | ✅ livré |
| 4. Fonctionnalités natives & réseau | Caméra, géolocalisation, API REST/JSON, BroadcastReceiver | [`APK/MedRappel-etape4.apk`](APK/MedRappel-etape4.apk) + commit `5b71625` | ✅ livré |
| 5. Finalisation | Multithreading, ProgressBar, tests, permissions, démo | [`APK/MedRappel-v1.0-release.apk`](APK/MedRappel-v1.0-release.apk) + commit `f203da4` | ✅ livré |

> L'APK intermédiaire de l'étape 2 ne contient que les interfaces et une navigation minimale ;
> l'APK `MedRappel-v1.0.apk` contient l'application TP1 complète ; l'APK
> `MedRappel-v1.0-release.apk` contient le projet complet (Room, notifications quotidiennes,
> scan réel, géolocalisation, API REST, validations et tests) en variante **release signée**.

---

## Aperçu

| Accueil | Ajout / modification | Détail |
|---|---|---|
| ![Accueil](screenshots/01-accueil.png) | ![Ajout](screenshots/03-ajout.png) | ![Détail](screenshots/04-detail.png) |

| Historique des prises | Pharmacies | Menu d'options |
|---|---|---|
| ![Historique](screenshots/05-historique.png) | ![Pharmacies](screenshots/06-pharmacies.png) | ![Menu](screenshots/02-menu-options.png) |

---

## Fonctionnalités

- **Armoire à pharmacie** : liste des médicaments (nom, forme, dosage, stock, péremption),
  indicateur visuel de stock bas.
- **Ajout / modification** d'un médicament : formulaire complet avec validation, `Spinner`
  (forme galénique), `DatePickerDialog` (péremption), `TimePickerDialog` (rappel),
  `RadioGroup` (moment de prise), `CheckBox` (rappel actif) et scan de code-barres simulé.
- **Fiche détaillée** : toutes les informations du médicament, modification et suppression
  (avec `AlertDialog` de confirmation).
- **Historique des prises** : liste chronologique, statuts (prise / manquée / reportée),
  ajout d'une prise (sélection du médicament puis date + heure), suppression par appui long,
  tri par date ou par nom.
- **Pharmacies à proximité** : liste de pharmacies, badge « de garde », ouverture de la carte
  (`geo:`) et appel téléphonique (`tel:`).
- **Menu contextuel** (appui long sur un médicament) et **menu d'options** (débordement de la
  barre d'application) sur chaque écran.

---

## Correspondance avec les consignes du TP1

| Consigne | Mise en œuvre |
|---|---|
| Projet « Empty Views Activity », Java, XML | `app/src/main/java/ma/emsi/medrappel`, layouts XML |
| En-tête Projet / Fichier / Description / Responsable(s) | présent en tête de **chaque** fichier `.java` et `.xml` |
| Widgets + au moins 2 `ViewGroup` | `LinearLayout`, `CoordinatorLayout`, `ScrollView`, `CardView`, `ConstraintLayout` (via Material) |
| `ListView` + `ArrayAdapter` (données statiques) | `ListView` + adaptateurs `BaseAdapter` (`MedicamentAdapter`, `PriseAdapter`, `PharmacieAdapter`), données en mémoire |
| Activités multiples + `Intent` explicites + passage de données | 5 activités, `putExtra` / `getIntExtra` (`EXTRA_ID`, `EXTRA_NOM`) |
| `strings.xml`, `colors.xml`, `drawable`, `shape` | `res/values/*`, `res/drawable/bg_*.xml` (formes, dégradés, pastilles) |
| Toolbar + OptionsMenu (≥ 2 actions) | `menu_accueil.xml`, `menu_ajout.xml`, `menu_detail.xml`, `menu_historique.xml`, `menu_pharmacie.xml` |
| PopupMenu | appui long sur un élément de la liste (`menu_item_medicament.xml`) |
| AlertDialog | confirmation de suppression, « À propos », choix du médicament, scan simulé |
| DatePicker / TimePicker | date de péremption et heure de rappel, date/heure d'une prise |
| Cycle de vie (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`) | redéfinis et journalisés (`Log.d("CycleVie", …)`) dans `AccueilActivity` |
| Test de la rotation | l'état du formulaire est sauvegardé/restauré via `onSaveInstanceState` |

---

## Structure du projet

```
MedRappel/
├─ APK/
│  ├─ MedRappel-etape2.apk             APK intermédiaire : interfaces et navigation
│  └─ MedRappel-v1.0.apk               APK final du TP1 (variante debug)
├─ docs/conception/                   livrable 1 : UML, maquettes, architecture
├─ screenshots/                       captures d'écran de l'application
├─ app/src/main/
│  ├─ java/ma/emsi/medrappel/
│  │  ├─ AccueilActivity.java
│  │  ├─ AjoutMedicamentActivity.java
│  │  ├─ DetailMedicamentActivity.java
│  │  ├─ HistoriqueActivity.java
│  │  ├─ PharmacieActivity.java
│  │  ├─ adapter/                     MedicamentAdapter, PriseAdapter, PharmacieAdapter
│  │  ├─ data/                        dépôts en mémoire (médicaments, prises, pharmacies)
│  │  └─ model/                       Medicament, Prise, Pharmacie
│  ├─ res/
│  │  ├─ layout/                      5 écrans + 3 layouts d'élément de liste
│  │  ├─ menu/                        6 menus
│  │  ├─ drawable/                    icônes vectorielles + formes (`bg_*.xml`)
│  │  └─ values/                      strings, colors, themes, dimens, arrays
│  └─ AndroidManifest.xml
├─ app/build.gradle
├─ build.gradle
└─ settings.gradle
```

---

## Prérequis

- **Android Studio** récent (AGP 9.4.1 / Gradle 9.6.0)
- **JDK 17** (le JDK embarqué d'Android Studio convient)
- **Android SDK Platform 37** (compilation) — l'application s'exécute à partir d'**Android 7.0 (API 24)**

Configuration Gradle :

| Paramètre | Valeur |
|---|---|
| `namespace` / `applicationId` | `ma.emsi.medrappel` |
| `compileSdk` / `targetSdk` | 37 |
| `minSdk` | 24 |
| Java | 17 |

---

## Compiler et lancer

### Avec Android Studio

1. `File ▸ Open…` puis sélectionner le dossier **MedRappel**.
2. Laisser Gradle synchroniser le projet.
3. Brancher un appareil ou démarrer un émulateur, puis `Run ▸ Run 'app'`.

### En ligne de commande

```powershell
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`, puis copié sous le nom
`APK/MedRappel-v1.0.apk` pour la livraison (variante *debug*, signée automatiquement, donc
installable sans configuration supplémentaire).

### Installation des APK fournis

```bash
# Étape 2 — interfaces et navigation uniquement
adb install -r APK/MedRappel-etape2.apk

# TP1 final — application complète
adb install -r APK/MedRappel-v1.0.apk
```

Les deux fichiers sont des variantes *debug* signées automatiquement : ils s'installent
directement, sans configuration supplémentaire.

> Le fichier `local.properties` contient le chemin du SDK local : il est propre à chaque
> machine et ne doit pas être publié (voir `.gitignore`).

---

## Données de démonstration

Les données sont **statiques et conservées en mémoire** (aucune base de données pour ce TP) :

- 5 médicaments : Doliprane, Amoxicilline, Vitamine D, Sirop Toux, Ventoline ;
- 4 prises dans l'historique (une par statut) ;
- 4 pharmacies autour de Casablanca.

Les médicaments et les prises sont **persistés dans une base Room locale** (`medrappel.db`) :
au premier lancement, 5 médicaments de démonstration et 4 prises sont insérés si la base est
vide. Les pharmacies de démonstration restent en secours hors ligne ; en ligne, l'écran
Pharmacies affiche de vrais résultats OpenStreetMap autour de la position courante.

Les modifications (ajout, modification, suppression, tri) sont donc **conservées après la
fermeture de l'application**, y compris après un redémarrage de l'appareil.

---

## État du projet / limites connues

Étapes 1 à 5 livrées et testées (Room, notifications quotidiennes reprogrammées après chaque
déclenchement et après redémarrage, scan réel CameraX/ML Kit avec repli simulation,
géolocalisation + API REST Nominatim avec repli démonstration hors ligne, validations
renforcées couvertes par 10 tests unitaires JUnit, APK release signé).

Limites restantes :

- Le décodage d'un vrai code-barres doit être validé sur un téléphone réel (preview vérifiée
  sur émulateur avec caméra virtuelle).
- Thème sombre et tests instrumentés Espresso : non implémentés.

---

## Auteurs

- **MOUHAMED GUEYE**
- **OUSSAMA NIGRO**
- **ASMA MGHIMIMI**
- **KHAOULA BENADDI**

Projet Android — 4IIR, EMSI.

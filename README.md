# SEG2505 Laboratoire 6 SQLite

Application Android native en Java : ajouter, rechercher et supprimer des produits dans SQLite, avec conservation des données après fermeture. Le projet Android se trouve dans `SEG2505_Labo6_SQLite`.

## Exécution

Ouvrir ce dossier de projet dans Android Studio, configurer le SDK local, puis lancer l’application sur Android API 26 ou ultérieur. Configuration vérifiée : Java 21, Gradle 8.6, Android Gradle Plugin 8.4.2, SDK 34, émulateur Medium Phone API 31.

```sh
cd SEG2505_Labo6_SQLite
sh gradlew assembleDebug lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n ca.uottawa.seg2505.labo6/.MainActivity
```

## Implémentation

- `Product` représente l’identifiant généré, le nom et le SKU numérique.
- `MyDBHandler` étend `SQLiteOpenHelper`. La base `productDB.db` contient `products(_id INTEGER PRIMARY KEY, productname TEXT NOT NULL UNIQUE, SKU INTEGER NOT NULL CHECK (SKU >= 0))`.
- `addProduct` utilise `ContentValues`, `findProduct` utilise `Cursor`, et la recherche et la suppression utilisent des paramètres `?`.
- `MainActivity` affiche les résultats et valide les saisies. Un exécuteur à un fil réalise les accès SQLite hors du fil principal. Les curseurs et connexions sont fermés.
- La politique `onUpgrade` suit le cours : suppression et recréation de la table lors d’une hausse de version. Elle effacerait les anciennes données. La fermeture ordinaire de l’application ne change pas la version et conserve les données.

## Démonstration au TA

1. Saisir un nom inédit et un SKU entier positif, puis Ajouter.
2. Rechercher le même nom et vérifier son ID et son SKU.
3. Fermer complètement l’application puis la relancer ; saisir le même nom et rechercher.
4. Supprimer le produit puis rechercher : aucun produit trouvé.

La démonstration au TA reste à effectuer.

## Preuves et inspection

`preuves/` contient les captures ADB authentiques, les hiérarchies d’interface, les journaux de compilation et de tests, le rapport XML Lint et les copies réelles de la base extraites avec `adb exec-out run-as` après arrêt de l’application. Les fichiers `inspection*.txt` donnent les résultats de `SELECT` et `PRAGMA integrity_check` sur ces copies, lus avec le module SQLite de Python. Database Inspector n’a pas été utilisé.

Le scénario `preuves/verifier_adb.py` documente les commandes exécutées ; il suppose une installation de test sans données et un écran 1080 × 2400. Son chemin ADB doit être adapté à l’environnement. Les bases de preuve contiennent uniquement le produit fictif Clavier, SKU 1001.

## Documentation officielle

- [Enregistrer des données avec SQLite](https://developer.android.com/training/data-storage/sqlite?hl=fr)
- [Tester et déboguer votre base de données](https://developer.android.com/studio/inspect/database?hl=fr)

Le second tutoriel décrit Database Inspector ; pour les preuves automatisées de ce laboratoire, l’inspection a été réalisée par extraction ADB et requêtes SQLite sur les fichiers extraits.

# Vérifications réelles

Compilation assembleDebug et analyse lintDebug réussies : zéro erreur, quatre avertissements consignés dans lint-results-debug.xml.

Douze états de l’interface sont vérifiés dans resultats.json, avec leurs captures PNG et hiérarchies XML. Les opérations d’ajout, de recherche, de suppression et les deux redémarrages ont été exécutés sur Medium Phone API 31. Le test de recherche paramétrée utilise exactement le nom `Clavier' OR 1=1--`.

Trois copies réelles SQLite sont conservées : après ajout (une ligne), après suppression (zéro ligne) et pour la démonstration (une ligne). Chaque PRAGMA integrity_check renvoie ok.

Le premier scénario a rencontré un délai de démarrage de l’émulateur. Le journal tests.log conserve cet arrêt du script ; la reprise avec am start -W et une vérification de disponibilité de l’interface a permis de valider la suite. Ce délai ne constituait pas un résultat de test de persistance ; la persistance a ensuite été vérifiée après un nouvel arrêt complet.

Les captures GitHub et du journal d’inspection sont fournies par l’utilisatrice et recadrées sans modification du contenu ; les originaux sont conservés. Les captures Android sont produites par ADB. Les résultats d’inspection SQLite sont fournis sous forme de fichiers texte et de copies réelles de la base. Database Inspector n’a pas été utilisé. La démonstration au TA reste à effectuer.

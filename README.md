[<img src="https://www.ensicaen.fr/wp-content/uploads/2017/02/LogoEnsicaen.gif" width="256" >](https://www.ensicaen.fr)

# Jumeau Numérique d'Atelier

## Présentation du projet

Ce logiciel est un **jumeau numérique d'une ligne de production industrielle**, développé en Java avec la bibliothèque graphique **JavaFX** dans le cadre du cours de Génie Logiciel à l'ENSICAEN.

L'application permet de modéliser, configurer et simuler en temps réel le fonctionnement d'un atelier automatisé avant sa mise en service réelle afin d'identifier les goulets d'étranglement et d'optimiser les flux :

* **Postes d'usinage (`M1`, `M2`, `M3`) :** Chaque type de machine possède son propre temps de traitement, une capacité limitée (1 lot en cours d'usinage, 1 lot en attente) et un taux de panne configurable.
* **Gestion des pannes :** À chaque pas de temps d'usinage, une machine peut tomber en panne aléatoirement selon son taux de panne. Une panne peut aussi être activée ou désactivée manuellement. Une machine en panne n'usine plus et n'appelle plus le robot.
* **Gestion des stocks (`StockBrut`, `StockFini`) :** Chaque machine est associée à un bac d'entrée et un bac de sortie bornés strictement à 2 lots maximum.
* **Robot mobile autonome :** Un robot unique se déplace le long de la ligne pour alimenter les machines en matières premières et évacuer les pièces finies selon différentes stratégies d'ordonnancement (`R1`, `R2`, `R3`, `R4`, `R5`) :
  * `R1` : priorité à la machine la plus à gauche ;
  * `R2` : priorité à la machine la plus à droite ;
  * `R3` : priorité à la machine la plus proche du robot ;
  * `R4` : priorité à la machine la plus éloignée du robot ;
  * `R5` : choix aléatoire parmi les machines en attente.
* **Interface multilingue :** L'application est disponible en **Français** et en **Anglais**.

## Architecture logicielle

Le projet repose sur une architecture **MVP** stricte :
* **Modèle :** Contient l'intégralité de la logique métier de l'usine en Java pur, sans aucune dépendance à JavaFX. Les algorithmes de décision du robot s'appuient sur le patron de conception *Stratégie*.
* **Vue :** Gère uniquement l'affichage graphique (fenêtre de paramétrage et tableau de bord temps réel de l'atelier) et l'internationalisation via des fichiers de ressources.
* **Presenter :** Assure la liaison entre le Modèle et la Vue et cadence la boucle de simulation tick par tick sans bloquer le thread graphique.

## Compilation, tests et exécution

Le projet utilise **Gradle** (Java 17+ / JavaFX 17). Toutes les commandes s'exécutent à la racine du dépôt :

* **Lancer l'application :**
  ```bash
  ./gradlew run


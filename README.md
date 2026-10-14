[<img src="https://www.ensicaen.fr/wp-content/uploads/2017/02/LogoEnsicaen.gif" width="256" >](https://www.ensicaen.fr)

# Projet de Jumeau numérique
==========================

## Description du projet

Ce projet contient un exemple d'une application graphique écrite en Java avec
la bibliothèque graphique JavaFX. Elle est basée sur le patron d'architecture
Modèle-Vue-Présentation.

Le projet est géré par le moteur de production 'gradle'.

## Description du logiciel

This project is the modeling of a factory process to create new production lines.

## Organisation du projet
 
Le projet a la structure suivante :

    .
    │
    ├── build.gradle, settings.gradle, gradle.properties
    │
    ├── .gitlab-ci.yml
    │
    └── src
        ├── main
        │   ├── java
        │   │      ├── fr.ensicaen.genielogiciel.project/*.java
        │   │      ├── fr.ensicaen.genielogiciel.project.model/*.java
        │   │      ├── fr.ensicaen.genielogiciel.project.presenter/*.java
        │   │      └── fr.ensicaen.genielogiciel.project.view/*.java
        │   │
        │   └── resources
        │          ├── fr.ensicaen.genielogiciel.project/view/*.fxml
        │          ├── fr.ensicaen.genielogiciel.project/view/*.css
        │          └── fr.ensicaen.genielogiciel.project/MessageBundle_*.properties
        ├── test
            ├── java
            │      └── fr.ensicaen.genielogiciel.project/*.java
            └── resources

## Repartition des roles

#### Chef de projet : Arkam Yanis

#### Responsable de version : Camille Corbière, Schlosser Alban

#### Architecte :

#### Développeur :
- Abdourahamane-Alhassane Abdoul-Kader
- Corbiere Camille
- Dridi Jamel-Eddine
- Ebnou Abderrahman
- Kugathasan Sajeevan
- Schlosser Alban
- Sekkaoui Hamza

package fr.ensicaen.genielogiciel.project.model;

public interface Stock {
    void ajouterLot( Lot lot );
    Lot retirerLot();
    boolean estPlein();
    boolean estVide();
    int getTaille();
}

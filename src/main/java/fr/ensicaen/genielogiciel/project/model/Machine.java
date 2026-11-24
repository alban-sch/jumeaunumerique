package fr.ensicaen.genielogiciel.project.model;

public interface Machine {
    String getType();

    boolean appelleRobot();

    void usinerUnTick();

    void chargerLot( Lot lot );

    Lot evacuerLot();
    
    boolean estEnPanne();

    void basculerPanne();
}

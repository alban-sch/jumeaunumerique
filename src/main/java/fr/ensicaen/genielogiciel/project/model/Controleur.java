package fr.ensicaen.genielogiciel.project.controller;

import fr.ensicaen.genielogiciel.project.model.ChaineProduction;
import fr.ensicaen.genielogiciel.project.model.Machine;
import fr.ensicaen.genielogiciel.project.model.RobotMobile;

public class Controleur {
    private final ChaineProduction _chaineProduction;
    private final RobotMobile _robot;
    private int _tempsGlobal;

    public Controleur(ChaineProduction chaineProduction, RobotMobile robot) {
        _chaineProduction = chaineProduction;
        _robot = robot;
        _tempsGlobal = 0;
    }

    public void avancerUnTick() {
        _tempsGlobal++;

  
        for (Machine machine : _chaineProduction.getMachines()) {
            machine.usinerUnTick();
        }

        _robot.agirUnTick(_chaineProduction.getMachines());
    }


    public void simulerEnContinu(int nombreDeTicks) {
        for (int i = 0; i < nombreDeTicks; i++) {
            avancerUnTick();
        }
    }

    public int getTempsGlobal() {
        return _tempsGlobal;
    }
}
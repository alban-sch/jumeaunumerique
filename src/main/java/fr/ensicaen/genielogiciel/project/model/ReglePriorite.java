package fr.ensicaen.genielogiciel.project.model;

import java.util.List;
import java.util.OptionalInt;

public interface ReglePriorite {
    OptionalInt choisirMachineCible( List<Machine> machines, int positionRobot );
}
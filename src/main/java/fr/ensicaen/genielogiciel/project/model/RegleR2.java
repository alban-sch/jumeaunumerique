package fr.ensicaen.genielogiciel.project.model;

import java.util.List;
import java.util.OptionalInt;

public final class RegleR2 implements ReglePriorite {

    @Override
    public OptionalInt choisirMachineCible( List<Machine> machines, int positionRobot ) {
        for (int i = machines.size() - 1; i >= 0; i--) {
            if (machines.get(i).appelleRobot()) {
                return OptionalInt.of(i);
            }
        }
        return OptionalInt.empty();
    }
}

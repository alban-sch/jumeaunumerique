package fr.ensicaen.genielogiciel.project.model;

import java.util.List;
import java.util.OptionalInt;

public final class RegleR4 implements ReglePriorite {

    @Override
    public OptionalInt choisirMachineCible( List<Machine> machines, int positionRobot ) {
        int meilleurIndice = -1;
        int meilleureDistance = -1;
        for (int i = 0; i < machines.size(); i++) {
            if (machines.get(i).appelleRobot()) {
                int distance = Math.abs(i - positionRobot);
                if (distance > meilleureDistance) {
                    meilleureDistance = distance;
                    meilleurIndice = i;
                }
            }
        }
        if (meilleurIndice == -1) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(meilleurIndice);
    }
}

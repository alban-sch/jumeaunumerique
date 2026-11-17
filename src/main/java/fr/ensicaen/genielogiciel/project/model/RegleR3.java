package fr.ensicaen.genielogiciel.project.model;

import java.util.List;
import java.util.OptionalInt;

public final class RegleR3 implements ReglePriorite {

    @Override
    public OptionalInt choisirMachineCible( List<Machine> machines, int positionRobot ) {
        int meilleurIndice = -1;
        int meilleureDistance = Integer.MAX_VALUE;
        for (int i = 0; i < machines.size(); i++) {
            if (machines.get(i).appelleRobot()) {
                int distance = Math.abs(i - positionRobot);
                if (distance < meilleureDistance) {
                    meilleureDistance = distance;
                    meilleurIndice = i;
                }
            }
        }
        return meilleurIndice == -1 ? OptionalInt.empty() : OptionalInt.of(meilleurIndice);
    }
}

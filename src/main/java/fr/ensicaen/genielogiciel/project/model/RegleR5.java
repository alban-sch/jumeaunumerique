package fr.ensicaen.genielogiciel.project.model;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

public final class RegleR5 implements ReglePriorite {
    private final Random _random;

    public RegleR5() {
        this(new Random());
    }

    public RegleR5( Random random ) {
        _random = random;
    }

    @Override
    public OptionalInt choisirMachineCible( List<Machine> machines, int positionRobot ) {
        List<Integer> machinesQuiAppellent = new ArrayList<>();
        for (int i = 0; i < machines.size(); i++) {
            if (machines.get(i).appelleRobot()) {
                machinesQuiAppellent.add(i);
            }
        }
        if (machinesQuiAppellent.isEmpty()) {
            return OptionalInt.empty();
        }
        int tirage = _random.nextInt(machinesQuiAppellent.size());
        return OptionalInt.of(machinesQuiAppellent.get(tirage));
    }
}

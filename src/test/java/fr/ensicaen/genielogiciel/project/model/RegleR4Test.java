package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RegleR4Test {

    private List<Machine> creerMachines( int... indicesQuiAppellent ) {
        List<Machine> machines = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            Machine machine = mock(Machine.class);
            when(machine.appelleRobot()).thenReturn(false);
            machines.add(machine);
        }
        for (int indice : indicesQuiAppellent) {
            when(machines.get(indice).appelleRobot()).thenReturn(true);
        }
        return machines;
    }

    @Test
    void should_choose_farthest_machine_on_the_left() {
        List<Machine> machines = creerMachines(1, 5);
        OptionalInt choix = new RegleR4().choisirMachineCible(machines, 6);
        assertEquals(OptionalInt.of(1), choix);
    }

    @Test
    void should_choose_farthest_machine_on_the_right() {
        List<Machine> machines = creerMachines(2, 6);
        OptionalInt choix = new RegleR4().choisirMachineCible(machines, 1);
        assertEquals(OptionalInt.of(6), choix);
    }

    @Test
    void should_choose_the_only_calling_machine_even_if_robot_is_on_it() {
        List<Machine> machines = creerMachines(4);
        OptionalInt choix = new RegleR4().choisirMachineCible(machines, 4);
        assertEquals(OptionalInt.of(4), choix);
    }

    @Test
    void should_choose_leftmost_machine_when_distances_are_equal() {
        List<Machine> machines = creerMachines(0, 6);
        OptionalInt choix = new RegleR4().choisirMachineCible(machines, 3);
        assertEquals(OptionalInt.of(0), choix);
    }

    @Test
    void should_choose_nothing_when_no_machine_calls() {
        List<Machine> machines = creerMachines();
        OptionalInt choix = new RegleR4().choisirMachineCible(machines, 3);
        assertFalse(choix.isPresent());
    }

    @Test
    void robot_should_move_towards_farthest_calling_machine() {
        List<Machine> machines = creerMachines(2, 5);
        RobotMobile robot = new RobotMobile(new RegleR4());
        robot.agirUnTick(machines);
        assertEquals(5, robot.getCible());
        assertEquals(1, robot.getPosition());
    }
}

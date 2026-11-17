package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RegleR2Test {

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
    void should_choose_rightmost_machine_when_two_machines_call() {
        List<Machine> machines = creerMachines(2, 5);
        OptionalInt choix = new RegleR2().choisirMachineCible(machines, 0);
        assertEquals(OptionalInt.of(5), choix);
    }

    @Test
    void should_choose_rightmost_machine_even_if_robot_is_closer_to_another() {
        List<Machine> machines = creerMachines(1, 5);
        OptionalInt choix = new RegleR2().choisirMachineCible(machines, 0);
        assertEquals(OptionalInt.of(5), choix);
    }

    @Test
    void should_choose_the_only_calling_machine() {
        List<Machine> machines = creerMachines(0);
        OptionalInt choix = new RegleR2().choisirMachineCible(machines, 6);
        assertEquals(OptionalInt.of(0), choix);
    }

    @Test
    void should_choose_nothing_when_no_machine_calls() {
        List<Machine> machines = creerMachines();
        OptionalInt choix = new RegleR2().choisirMachineCible(machines, 3);
        assertFalse(choix.isPresent());
    }

    @Test
    void robot_should_move_towards_rightmost_calling_machine() {
        List<Machine> machines = creerMachines(2, 5);
        RobotMobile robot = new RobotMobile(new RegleR2());
        robot.agirUnTick(machines);
        assertEquals(5, robot.getCible());
        assertEquals(1, robot.getPosition());
    }
}

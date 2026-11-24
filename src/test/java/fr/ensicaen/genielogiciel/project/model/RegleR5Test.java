package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegleR5Test {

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
    void should_choose_machine_given_by_random_draw() {
        Random random = mock(Random.class);
        when(random.nextInt(3)).thenReturn(1);
        List<Machine> machines = creerMachines(1, 3, 5);
        OptionalInt choix = new RegleR5(random).choisirMachineCible(machines, 0);
        assertEquals(OptionalInt.of(3), choix);
    }

    @Test
    void should_choose_first_and_last_calling_machines_when_drawn() {
        Random random = mock(Random.class);
        when(random.nextInt(3)).thenReturn(0, 2);
        List<Machine> machines = creerMachines(1, 3, 5);
        RegleR5 regle = new RegleR5(random);
        assertEquals(OptionalInt.of(1), regle.choisirMachineCible(machines, 0));
        assertEquals(OptionalInt.of(5), regle.choisirMachineCible(machines, 0));
    }

    @Test
    void should_choose_nothing_and_not_draw_when_no_machine_calls() {
        Random random = mock(Random.class);
        List<Machine> machines = creerMachines();
        OptionalInt choix = new RegleR5(random).choisirMachineCible(machines, 3);
        assertFalse(choix.isPresent());
        verify(random, never()).nextInt(anyInt());
    }

    @Test
    void should_always_choose_a_calling_machine_with_real_random() {
        List<Machine> machines = creerMachines(2, 5);
        RegleR5 regle = new RegleR5();
        for (int i = 0; i < 100; i++) {
            int choix = regle.choisirMachineCible(machines, 0).getAsInt();
            assertTrue(choix == 2 || choix == 5);
        }
    }

    @Test
    void robot_should_move_towards_randomly_chosen_machine() {
        Random random = mock(Random.class);
        when(random.nextInt(2)).thenReturn(1);
        List<Machine> machines = creerMachines(2, 5);
        RobotMobile robot = new RobotMobile(new RegleR5(random));
        robot.agirUnTick(machines);
        assertEquals(5, robot.getCible());
        assertEquals(1, robot.getPosition());
    }
}

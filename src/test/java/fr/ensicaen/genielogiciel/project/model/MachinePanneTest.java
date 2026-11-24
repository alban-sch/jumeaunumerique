package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MachinePanneTest {

    private AbstractMachine creerMachine( double tauxPanne, Random random ) {
        return new AbstractMachine("TEST", 2, tauxPanne, random) {
        };
    }

    @Test
    void should_not_be_broken_at_creation() {
        AbstractMachine machine = creerMachine(0.5, mock(Random.class));
        assertFalse(machine.estEnPanne());
    }

    @Test
    void should_break_when_random_draw_is_below_failure_rate() {
        Random random = mock(Random.class);
        when(random.nextDouble()).thenReturn(0.1);
        AbstractMachine machine = creerMachine(0.5, random);
        machine.chargerLot(new Lot(1));
        machine.usinerUnTick();
        assertTrue(machine.estEnPanne());
    }

    @Test
    void should_not_break_when_random_draw_is_above_failure_rate() {
        Random random = mock(Random.class);
        when(random.nextDouble()).thenReturn(0.9);
        AbstractMachine machine = creerMachine(0.5, random);
        machine.chargerLot(new Lot(1));
        machine.usinerUnTick();
        assertFalse(machine.estEnPanne());
    }

    @Test
    void should_never_break_with_zero_failure_rate() {
        AbstractMachine machine = creerMachine(0.0, new Random());
        machine.chargerLot(new Lot(1));
        for (int i = 0; i < 1000; i++) {
            machine.usinerUnTick();
            assertFalse(machine.estEnPanne());
        }
    }

    @Test
    void should_not_draw_when_machine_is_empty() {
        Random random = mock(Random.class);
        AbstractMachine machine = creerMachine(0.5, random);
        machine.usinerUnTick();
        verify(random, never()).nextDouble();
    }

    @Test
    void should_stop_machining_while_broken_and_resume_after_repair() {
        Random random = mock(Random.class);
        when(random.nextDouble()).thenReturn(0.1, 0.9);
        AbstractMachine machine = creerMachine(0.5, random);
        Lot lot = new Lot(1);
        machine.chargerLot(lot);
        machine.usinerUnTick();
        machine.usinerUnTick();
        machine.usinerUnTick();
        assertFalse(machine.appelleRobot());
        machine.basculerPanne();
        machine.usinerUnTick();
        machine.usinerUnTick();
        assertTrue(machine.appelleRobot());
        assertSame(lot, machine.evacuerLot());
    }

    @Test
    void should_not_call_robot_when_broken() {
        AbstractMachine machine = creerMachine(0.0, new Random());
        assertTrue(machine.appelleRobot());
        machine.basculerPanne();
        assertFalse(machine.appelleRobot());
    }

    @Test
    void should_toggle_failure_manually() {
        AbstractMachine machine = creerMachine(0.0, new Random());
        machine.basculerPanne();
        assertTrue(machine.estEnPanne());
        machine.basculerPanne();
        assertFalse(machine.estEnPanne());
    }

    @Test
    void should_refuse_invalid_failure_rate() {
        assertThrows(IllegalArgumentException.class, () -> creerMachine(-0.1, new Random()));
        assertThrows(IllegalArgumentException.class, () -> creerMachine(1.5, new Random()));
    }
}

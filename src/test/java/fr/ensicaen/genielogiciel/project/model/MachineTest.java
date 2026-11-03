package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineTest {
    private AbstractMachine _machine;

    @BeforeEach
    void setUp() {
        // Machine de test avec un temps d'usinage de 2 ticks
        _machine = new AbstractMachine("TEST", 2) {
        };
    }

    @Test
    void should_call_robot_when_empty() {
        assertTrue(_machine.appelleRobot());
    }

    @Test
    void should_refuse_third_lot() {
        _machine.chargerLot(new Lot(1));
        _machine.chargerLot(new Lot(2));
        assertThrows(IllegalStateException.class, () -> _machine.chargerLot(new Lot(3)));
    }

    @Test
    void should_call_robot_when_lot_is_finished() {
        Lot lot = new Lot(1);
        _machine.chargerLot(lot);
        _machine.usinerUnTick();
        assertFalse(_machine.appelleRobot());
        _machine.usinerUnTick();
        assertTrue(_machine.appelleRobot());
        assertSame(lot, _machine.evacuerLot());
    }

    @Test
    void should_block_until_finished_lot_is_evacuated() {
        Lot lot1 = new Lot(1);
        Lot lot2 = new Lot(2);
        _machine.chargerLot(lot1);
        _machine.chargerLot(lot2);
        for (int i = 0; i < 4; i++) {
            _machine.usinerUnTick();
        }
        assertSame(lot1, _machine.evacuerLot());
        assertSame(lot2, _machine.evacuerLot());
        assertEquals(0, _machine.getNombreDeLots());
    }

    @Test
    void should_fail_when_nothing_to_evacuate() {
        assertThrows(IllegalStateException.class, () -> _machine.evacuerLot());
    }

    @Test
    void should_return_machine_type() {
        assertEquals("M1", new MachineM1().getType());
        assertEquals("M2", new MachineM2().getType());
        assertEquals("M3", new MachineM3().getType());
    }
}
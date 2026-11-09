package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RobotMobileTest {
    @Test
    void should_move_raw_lot_to_machine_then_finished_stock() {
        Machine machine = new MachineM1();
        RobotMobile robot = new RobotMobile(new RegleR1());
        StockBrut stockBrut = new StockBrut();
        StockFini stockFini = new StockFini();
        stockBrut.ajouterLot(new Lot(1));

        robot.agirUnTick(List.of(machine), stockBrut, stockFini);
        assertTrue(stockBrut.estVide());
        assertEquals(1, machine.getNombreDeLots());

        for (int tick = 0; tick < 5; tick++) {
            machine.usinerUnTick();
        }
        robot.agirUnTick(List.of(machine), stockBrut, stockFini);

        assertEquals(0, machine.getNombreDeLots());
        assertEquals(1, stockFini.getTaille());
        assertEquals(1, stockFini.retirerLot().getId());
    }
}

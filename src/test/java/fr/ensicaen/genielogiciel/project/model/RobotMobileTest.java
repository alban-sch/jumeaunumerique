package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RobotMobileTest {

    @Test
    void should_stay_idle_when_no_machine_calls() {
        Machine m0 = mock(Machine.class);
        when(m0.appelleRobot()).thenReturn(false);

        RobotMobile robot = new RobotMobile(new RegleR1());
        robot.agirUnTick(List.of(m0));

        assertEquals(0, robot.getPosition());
        assertNull(robot.getCible());
        assertEquals(0, robot.getTicksOccupe());
    }

    @Test
    void should_move_toward_target_and_retarget_if_machine_stops_calling() {
        Machine m0 = mock(Machine.class);
        Machine m1 = mock(Machine.class);
        Machine m2 = mock(Machine.class);
        when(m0.appelleRobot()).thenReturn(false);
        when(m1.appelleRobot()).thenReturn(false);
        when(m2.appelleRobot()).thenReturn(true);

        List<Machine> machines = List.of(m0, m1, m2);
        RobotMobile robot = new RobotMobile(new RegleR1());

        robot.agirUnTick(machines);
        assertEquals(1, robot.getPosition());
        assertEquals(2, robot.getCible());
        assertEquals(1, robot.getTicksOccupe());

        when(m2.appelleRobot()).thenReturn(false);
        when(m0.appelleRobot()).thenReturn(true);

        robot.agirUnTick(machines);
        assertEquals(0, robot.getPosition());
        assertEquals(0, robot.getCible());
        assertEquals(2, robot.getTicksOccupe());
    }

    @Test
    void should_evacuate_finished_lot_and_load_raw_lot_when_on_target() {
        Machine m0 = mock(Machine.class);
        Lot lotFini = new Lot(1);
        Lot lotBrut = new Lot(2);
        when(m0.appelleRobot()).thenReturn(true);
        when(m0.evacuerLot()).thenReturn(lotFini);

        StockBrut stockBrut = new StockBrut();
        stockBrut.ajouterLot(lotBrut);
        StockFini stockFini = new StockFini();

        RobotMobile robot = new RobotMobile(new RegleR1());
        robot.agirUnTick(List.of(m0), List.of(stockBrut), List.of(stockFini));

        verify(m0, times(1)).evacuerLot();
        verify(m0, times(1)).chargerLot(lotBrut);
        assertEquals(1, stockFini.getTaille());
        assertSame(lotFini, stockFini.retirerLot());
        assertTrue(stockBrut.estVide());
        assertNull(robot.getCible());
        assertEquals(1, robot.getTicksOccupe());
    }

    @Test
    void should_not_crash_when_serving_empty_machine_and_load_raw_lot() {
        Machine m0 = mock(Machine.class);
        Lot lotBrut = new Lot(5);
        when(m0.appelleRobot()).thenReturn(true);
        when(m0.evacuerLot()).thenThrow(new IllegalStateException("Aucun lot usiné à évacuer"));

        StockBrut stockBrut = new StockBrut();
        stockBrut.ajouterLot(lotBrut);
        StockFini stockFini = new StockFini();

        RobotMobile robot = new RobotMobile(new RegleR1());
        assertDoesNotThrow(() -> robot.agirUnTick(List.of(m0), List.of(stockBrut), List.of(stockFini)));

        verify(m0, times(1)).chargerLot(lotBrut);
        assertTrue(stockBrut.estVide());
        assertTrue(stockFini.estVide());
    }

    @Test
    void should_restore_raw_lot_in_stock_when_machine_is_full() {
        Machine m0 = mock(Machine.class);
        Lot lotBrut = new Lot(7);
        when(m0.appelleRobot()).thenReturn(true);
        when(m0.evacuerLot()).thenThrow(new IllegalStateException("Aucun lot usiné à évacuer"));
        doThrow(new IllegalStateException("La machine est pleine")).when(m0).chargerLot(lotBrut);

        StockBrut stockBrut = new StockBrut();
        stockBrut.ajouterLot(lotBrut);
        StockFini stockFini = new StockFini();

        RobotMobile robot = new RobotMobile(new RegleR1());
        assertDoesNotThrow(() -> robot.agirUnTick(List.of(m0), List.of(stockBrut), List.of(stockFini)));

        assertEquals(1, stockBrut.getTaille());
        assertSame(lotBrut, stockBrut.retirerLot());
    }

    @Test
    void should_apply_new_priority_rule_when_updated() {
        Machine m0 = mock(Machine.class);
        Machine m1 = mock(Machine.class);
        when(m0.appelleRobot()).thenReturn(true);
        when(m1.appelleRobot()).thenReturn(true);

        RobotMobile robot = new RobotMobile(new RegleR1());
        robot.setPosition(0);
        robot.setReglePriorite(new RegleR2());
        robot.agirUnTick(List.of(m0, m1));

        assertEquals(1, robot.getCible());
        assertEquals(1, robot.getPosition());
    }
}
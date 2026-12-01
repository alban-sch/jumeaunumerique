package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockTest {

    @Test
    void stock_brut_should_be_empty_at_creation() {
        Stock stock = new StockBrut();
        assertTrue(stock.estVide());
        assertFalse(stock.estPlein());
        assertEquals(0, stock.getTaille());
        assertNull(stock.retirerLot());
    }

    @Test
    void stock_brut_should_respect_fifo_and_capacity_of_two() {
        Stock stock = new StockBrut();
        Lot lot1 = new Lot(1);
        Lot lot2 = new Lot(2);
        Lot lot3 = new Lot(3);

        stock.ajouterLot(lot1);
        assertFalse(stock.estVide());
        assertFalse(stock.estPlein());
        assertEquals(1, stock.getTaille());

        stock.ajouterLot(lot2);
        assertTrue(stock.estPlein());
        assertEquals(2, stock.getTaille());

        assertThrows(IllegalStateException.class, () -> stock.ajouterLot(lot3));

        assertSame(lot1, stock.retirerLot());
        assertFalse(stock.estPlein());
        assertSame(lot2, stock.retirerLot());
        assertTrue(stock.estVide());
    }

    @Test
    void stock_fini_should_be_empty_at_creation() {
        Stock stock = new StockFini();
        assertTrue(stock.estVide());
        assertFalse(stock.estPlein());
        assertEquals(0, stock.getTaille());
        assertNull(stock.retirerLot());
    }

    @Test
    void stock_fini_should_respect_fifo_and_capacity_of_two() {
        Stock stock = new StockFini();
        Lot lot1 = new Lot(10);
        Lot lot2 = new Lot(20);
        Lot lot3 = new Lot(30);

        stock.ajouterLot(lot1);
        stock.ajouterLot(lot2);
        assertTrue(stock.estPlein());
        assertThrows(IllegalStateException.class, () -> stock.ajouterLot(lot3));

        assertSame(lot1, stock.retirerLot());
        assertSame(lot2, stock.retirerLot());
        assertTrue(stock.estVide());
    }
}
package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ChaineProductionTest {

    @Test
    void should_initialize_c1_configuration_with_7_machines_in_order() {
        ChaineProduction chaine = new ChaineProduction();
        chaine.initialiserConfigurationC1();

        List<Machine> machines = chaine.getMachines();
        assertEquals(7, machines.size());
        assertEquals("M1", machines.get(0).getType());
        assertEquals("M1", machines.get(1).getType());
        assertEquals("M2", machines.get(2).getType());
        assertEquals("M2", machines.get(3).getType());
        assertEquals("M3", machines.get(4).getType());
        assertEquals("M3", machines.get(5).getType());
        assertEquals("M3", machines.get(6).getType());
    }

    @Test
    void should_advance_simulation_on_tick_without_exception() {
        ChaineProduction chaine = new ChaineProduction();
        chaine.initialiserConfigurationC1();
        chaine.executerUnTick();

        assertEquals(1, chaine.getTicksTotaux());
        assertNotNull(chaine.getRobot());
        assertEquals(1, chaine.getStocksBruts().get(0).getTaille());
    }
}
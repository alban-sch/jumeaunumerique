package fr.ensicaen.genielogiciel.project.controller;

import fr.ensicaen.genielogiciel.project.model.ChaineProduction;
import fr.ensicaen.genielogiciel.project.model.Machine;
import fr.ensicaen.genielogiciel.project.model.RobotMobile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ControleurTest {

    @Mock
    private ChaineProduction _chaineMock;
    @Mock
    private RobotMobile _robotMock;
    @Mock
    private Machine _machineMock1;
    @Mock
    private Machine _machineMock2;

    private Controleur _controleur;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        List<Machine> machines = Arrays.asList(_machineMock1, _machineMock2);
        when(_chaineMock.getMachines()).thenReturn(machines);

        _controleur = new Controleur(_chaineMock, _robotMock);
    }

    @Test
    void unTick_devrait_declencher_usinage_et_action_robot() {
        _controleur.avancerUnTick();

        assertEquals(1, _controleur.getTempsGlobal(), "Le temps global doit augmenter de 1");
        
        verify(_machineMock1, times(1)).usinerUnTick();
        verify(_machineMock2, times(1)).usinerUnTick();
        
        verify(_robotMock, times(1)).agirUnTick(_chaineMock.getMachines());
    }
}
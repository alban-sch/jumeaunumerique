package fr.ensicaen.genielogiciel.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class ControleurTest {

    @Mock
    private ChaineProduction _chaineMock;
    @Mock
    private RobotMobile _robotMock;

    private Controleur _controleur;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        _controleur = new Controleur(_chaineMock, _robotMock);
    }

    @Test
    void unTick_devrait_declencher_executerUnTick_sur_chaine() {
        _controleur.avancerUnTick();

        assertEquals(1, _controleur.getTempsGlobal(), "Le temps global doit augmenter de 1");
        verify(_chaineMock, times(1)).executerUnTick();
    }
}
package fr.ensicaen.genielogiciel.project.model;

public final class MachineM1 extends AbstractMachine {
    private static final int TEMPS_USINAGE = 5;
    private static final double TAUX_PANNE = 0.02;

    public MachineM1() {
        super("M1", TEMPS_USINAGE,TAUX_PANNE);
    }
}

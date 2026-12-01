package fr.ensicaen.genielogiciel.project.model;

public final class MachineM2 extends AbstractMachine {
    private static final int TEMPS_USINAGE = 8;
    private static final double TAUX_PANNE = 0.03;

    public MachineM2() {
        super("M2", TEMPS_USINAGE,TAUX_PANNE);
    }
}

package fr.ensicaen.genielogiciel.project.model;

public final class MachineM3 extends AbstractMachine {
    private static final int TEMPS_USINAGE = 6;
    private static final double TAUX_PANNE = 0.01;

    public MachineM3() {
        super("M3", TEMPS_USINAGE,TAUX_PANNE);
    }
}

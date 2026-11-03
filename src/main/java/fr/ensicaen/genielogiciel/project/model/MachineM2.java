package fr.ensicaen.genielogiciel.project.model;

public final class MachineM2 extends AbstractMachine {
    private static final int TEMPS_USINAGE = 8;

    public MachineM2() {
        super("M2", TEMPS_USINAGE);
    }
}
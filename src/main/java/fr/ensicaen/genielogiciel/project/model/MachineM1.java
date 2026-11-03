package fr.ensicaen.genielogiciel.project.model;

public final class MachineM1 extends AbstractMachine {
    private static final int TEMPS_USINAGE = 5;

    public MachineM1() {
        super("M1", TEMPS_USINAGE);
    }
}
package fr.ensicaen.genielogiciel.project.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ChaineProduction {
    private final List<Machine> _machines;
    private final List<StockBrut> _stocksBruts;
    private final List<StockFini> _stocksFinis;
    private final RobotMobile _robot;
    private int _ticksTotaux = 0;

    public ChaineProduction() {
        _machines = new ArrayList<>();
        _stocksBruts = new ArrayList<>();
        _stocksFinis = new ArrayList<>();
        _robot = new RobotMobile(new RegleR1());
    }

    public ChaineProduction( List<Machine> machines, List<StockBrut> stocksBruts, List<StockFini> stocksFinis, RobotMobile robot ) {
        _machines = new ArrayList<>(machines);
        _stocksBruts = new ArrayList<>(stocksBruts);
        _stocksFinis = new ArrayList<>(stocksFinis);
        _robot = robot;
    }

    public void initialiserConfigurationC1() {
        _machines.clear();
        _stocksBruts.clear();
        _stocksFinis.clear();
        _ticksTotaux = 0;

        List<Machine> configurationC1 = List.of(
                new MachineM1(),
                new MachineM1(),
                new MachineM2(),
                new MachineM2(),
                new MachineM3(),
                new MachineM3(),
                new MachineM3()
        );

        int idLotInitial = 1;
        for (Machine machine : configurationC1) {
            _machines.add(machine);
            StockBrut stockBrut = new StockBrut();
            // Pré-remplissage du StockBrut (2 lots max) pour que la simulation démarre[cite: 3]
            stockBrut.ajouterLot(new Lot(idLotInitial++));
            stockBrut.ajouterLot(new Lot(idLotInitial++));
            _stocksBruts.add(stockBrut);
            _stocksFinis.add(new StockFini());
        }
    }

    public void executerUnTick() {
        _ticksTotaux++;
        for (Machine machine : _machines) {
            machine.usinerUnTick();
        }
        _robot.agirUnTick(_machines, _stocksBruts, _stocksFinis);
    }

    public List<Machine> getMachines() {
        return Collections.unmodifiableList(_machines);
    }

    public List<StockBrut> getStocksBruts() {
        return Collections.unmodifiableList(_stocksBruts);
    }

    public List<StockFini> getStocksFinis() {
        return Collections.unmodifiableList(_stocksFinis);
    }

    public RobotMobile getRobot() {
        return _robot;
    }

    public int getTicksTotaux() {
        return _ticksTotaux;
    }
}
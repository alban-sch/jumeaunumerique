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
    private int _prochainIdLot = 1;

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
        initialiserConfiguration(7);
    }

    public void initialiserConfiguration( int nbMachines ) {
        _machines.clear();
        _stocksBruts.clear();
        _stocksFinis.clear();
        _ticksTotaux = 0;

        List<Machine> machinesACreer = new ArrayList<>();
        if (nbMachines == 7) {
            machinesACreer.addAll(List.of(
                    new MachineM1(),
                    new MachineM1(),
                    new MachineM2(),
                    new MachineM2(),
                    new MachineM3(),
                    new MachineM3(),
                    new MachineM3()
            ));
        } else {
            for (int i = 0; i < nbMachines; i++) {
                switch (i % 3) {
                    case 0:
                        machinesACreer.add(new MachineM1());
                        break;
                    case 1:
                        machinesACreer.add(new MachineM2());
                        break;
                    default:
                        machinesACreer.add(new MachineM3());
                        break;
                }
            }
        }

        for (Machine machine : machinesACreer) {
            _machines.add(machine);
            StockBrut stockBrut = new StockBrut();
            stockBrut.ajouterLot(new Lot(_prochainIdLot++));
            stockBrut.ajouterLot(new Lot(_prochainIdLot++));
            _stocksBruts.add(stockBrut);
            _stocksFinis.add(new StockFini());
        }
    }

    public void executerUnTick() {
        _ticksTotaux++;
        entretenirStocks();

        for (Machine machine : _machines) {
            machine.usinerUnTick();
        }

        _robot.agirUnTick(_machines, _stocksBruts, _stocksFinis);
    }

    private void entretenirStocks() {
        for (StockBrut stockBrut : _stocksBruts) {
            if (stockBrut.estVide()) {
                while (!stockBrut.estPlein()) {
                    stockBrut.ajouterLot(new Lot(_prochainIdLot++));
                }
            }
        }
        for (StockFini stockFini : _stocksFinis) {
            if (stockFini.estPlein()) {
                while (!stockFini.estVide()) {
                    stockFini.retirerLot();
                }
            }
        }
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
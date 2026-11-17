package fr.ensicaen.genielogiciel.project.model;

import java.util.List;
import java.util.OptionalInt;

public final class RobotMobile {
    private int _position = 0;
    private Integer _cible = null;
    private ReglePriorite _reglePriorite;
    private int _ticksOccupe = 0;
    private int _compteurLotsCrees = 1;

    public RobotMobile( ReglePriorite reglePriorite ) {
        _reglePriorite = reglePriorite;
    }

    public void agirUnTick( List<Machine> machines ) {
        agirUnTick(machines, null, null);
    }

    public void agirUnTick( List<Machine> machines, List<StockBrut> stocksBruts, List<StockFini> stocksFinis ) {
        if (_cible == null || !machines.get(_cible).appelleRobot()) {
            OptionalInt choix = _reglePriorite.choisirMachineCible(machines, _position);
            _cible = choix.isPresent() ? choix.getAsInt() : null;
        }

        if (_cible == null) {
            return;
        }

        _ticksOccupe++;

        if (_position < _cible) {
            _position++;
        } else if (_position > _cible) {
            _position--;
        } else {
            StockBrut sb = (stocksBruts != null && _cible < stocksBruts.size()) ? stocksBruts.get(_cible) : null;
            StockFini sf = (stocksFinis != null && _cible < stocksFinis.size()) ? stocksFinis.get(_cible) : null;
            servirMachine(machines.get(_cible), sb, sf);
            _cible = null;
        }
    }

    private void servirMachine( Machine machine, StockBrut stockBrut, StockFini stockFini ) {
        if (stockFini == null || !stockFini.estPlein()) {
            try {
                Lot lotUsine = machine.evacuerLot();
                if (stockFini != null) {
                    stockFini.ajouterLot(lotUsine);
                }
            } catch (IllegalStateException ignored) {
            }
        }

        if (stockBrut != null) {
            if (!stockBrut.estVide()) {
                Lot lotBrut = stockBrut.retirerLot();
                try {
                    machine.chargerLot(lotBrut);
                } catch (IllegalStateException ignored) {
                    stockBrut.ajouterLot(lotBrut);
                }
            }
        } else {
            try {
                machine.chargerLot(new Lot(_compteurLotsCrees++));
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public int getPosition() {
        return _position;
    }

    public void setPosition( int position ) {
        _position = position;
    }

    public Integer getCible() {
        return _cible;
    }

    public int getTicksOccupe() {
        return _ticksOccupe;
    }

    public void setReglePriorite( ReglePriorite reglePriorite ) {
        _reglePriorite = reglePriorite;
    }
}

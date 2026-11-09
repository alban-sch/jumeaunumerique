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
            servirMachine(machines.get(_cible));
            _cible = null;
        }
    }

    private void servirMachine( Machine machine ) {
    if (machine.getNombreDeLots() == 0) {
        machine.chargerLot(new Lot(_compteurLotsCrees++));
    } else {
        machine.evacuerLot();
    }
}

    public int getPosition() {
        return _position;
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
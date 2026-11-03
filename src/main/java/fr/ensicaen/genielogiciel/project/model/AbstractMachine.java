package fr.ensicaen.genielogiciel.project.model;

public abstract class AbstractMachine implements Machine {
    private static final int CAPACITE = 2;
    private final String _type;
    private final int _tempsUsinage;
    private int _tempsRestant;
    private Lot _lotEnCours;
    private Lot _lotEnAttente;
    private Lot _lotTermine;

    protected AbstractMachine( String type, int tempsUsinage ) {
        if (tempsUsinage <= 0) {
            throw new IllegalArgumentException("Le temps d'usinage doit être positif");
        }
        _type = type;
        _tempsUsinage = tempsUsinage;
    }

    @Override
    public String getType() {
        return _type;
    }

    @Override
    public boolean appelleRobot() {
        // Le robot doit venir : soit pour évacuer un lot fini, soit pour alimenter une machine vide
        return _lotTermine != null || getNombreDeLots() == 0;
    }

    @Override
    public void usinerUnTick() {
        if (_lotEnCours == null) {
            return;
        }
        if (_tempsRestant > 0) {
            _tempsRestant--;
        }
        if (_tempsRestant == 0 && _lotTermine == null) {
            terminerUsinage();
        }
    }

    @Override
    public void chargerLot( Lot lot ) {
        if (lot == null) {
            throw new IllegalArgumentException("Le lot ne peut pas être null");
        }
        if (getNombreDeLots() >= CAPACITE) {
            throw new IllegalStateException("La machine est pleine");
        }
        if (_lotEnCours == null) {
            demarrerUsinage(lot);
        } else {
            _lotEnAttente = lot;
        }
    }

    @Override
    public Lot evacuerLot() {
        if (_lotTermine == null) {
            throw new IllegalStateException("Aucun lot usiné à évacuer");
        }
        Lot lot = _lotTermine;
        _lotTermine = null;
        // Si la machine était bloquée avec un lot déjà fini, on le libère
        if (_lotEnCours != null && _tempsRestant == 0) {
            terminerUsinage();
        }
        return lot;
    }

    public int getNombreDeLots() {
        int nombre = 0;
        if (_lotEnCours != null) {
            nombre++;
        }
        if (_lotEnAttente != null) {
            nombre++;
        }
        if (_lotTermine != null) {
            nombre++;
        }
        return nombre;
    }

    private void demarrerUsinage( Lot lot ) {
        _lotEnCours = lot;
        _tempsRestant = _tempsUsinage;
    }

    private void terminerUsinage() {
        _lotTermine = _lotEnCours;
        _lotEnCours = null;
        if (_lotEnAttente != null) {
            Lot suivant = _lotEnAttente;
            _lotEnAttente = null;
            demarrerUsinage(suivant);
        }
    }
}
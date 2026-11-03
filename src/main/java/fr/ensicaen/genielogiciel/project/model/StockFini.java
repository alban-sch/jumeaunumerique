package fr.ensicaen.genielogiciel.project.model;

import java.util.ArrayDeque;
import java.util.Queue;

public class StockFini implements Stock {
    private static final int CAPACITY = 2;
    private final Queue<Lot> _lots = new ArrayDeque<>(CAPACITY);

    @Override
    public void ajouterLot( Lot lot ) {
        if (estPlein()) {
            throw new IllegalStateException("StockFini plein");
        }
        _lots.add(lot);
    }

    @Override
    public Lot retirerLot() {
        return _lots.poll();
    }

    @Override
    public boolean estPlein() {
        return _lots.size() >= CAPACITY;
    }

    @Override
    public boolean estVide() {
        return _lots.isEmpty();
    }

    @Override
    public int getTaille() {
        return _lots.size();
    }
}
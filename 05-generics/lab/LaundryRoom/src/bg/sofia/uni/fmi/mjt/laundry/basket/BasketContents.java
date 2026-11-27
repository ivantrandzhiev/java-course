package bg.sofia.uni.fmi.mjt.laundry.basket;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;

final class BasketContents<G extends Garment> {

    private final Deque<G> garments = new ArrayDeque<>();
    private double weightKg;

    int size() {
        return garments.size();
    }

    double getWeightKg() {
        return weightKg;
    }

    void add(G garment) {
        garments.addFirst(garment);
        weightKg += garment.getWeightKg();
    }

    void addAll(Collection<? extends G> toAdd) {
        for (G garment : toAdd) {
            add(garment);
        }
    }

    G removeTop() {
        G top = garments.removeFirst();
        weightKg -= top.getWeightKg();

        if (garments.isEmpty()) {
            weightKg = 0;
        }

        return top;
    }

    void moveAllTo(BasketContents<? super G> other) {
        Iterator<G> bottomToTop = garments.descendingIterator();

        while (bottomToTop.hasNext()) {
            other.add(bottomToTop.next());
        }

        garments.clear();
        weightKg = 0;
    }

    Iterator<G> iterator() {
        return Collections.unmodifiableCollection(garments).iterator();
    }
}

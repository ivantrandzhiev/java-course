package bg.sofia.uni.fmi.mjt.laundry.basket;

import bg.sofia.uni.fmi.mjt.laundry.exception.BasketOverloadedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyBasketException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public class LaundryBasket<G extends Garment> implements Iterable<G> {

    private final String owner;
    private final double capacityKg;
    private final BasketContents<G> contents = new BasketContents<>();

    public LaundryBasket(String owner, double capacityKg) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner cannot be null or blank");
        }

        if (!Double.isFinite(capacityKg) || capacityKg <= 0) {
            throw new IllegalArgumentException("Capacity must be positive and finite");
        }

        this.owner = owner;
        this.capacityKg = capacityKg;
    }

    public String getOwner() {
        return owner;
    }

    public double getCapacityKg() {
        return capacityKg;
    }

    public double getWeightKg() {
        return contents.getWeightKg();
    }

    public int size() {
        return contents.size();
    }

    public void add(G garment) {
        validateGarment(garment);
        validateCapacity(garment.getWeightKg());
        contents.add(garment);
    }

    public void addAll(Collection<? extends G> garments) {
        List<G> toAdd = validatedCopy(garments);
        double additionalWeight = 0;

        for (G garment : toAdd) {
            additionalWeight += garment.getWeightKg();
        }

        validateCapacity(additionalWeight);
        contents.addAll(toAdd);
    }

    public int moveAllTo(LaundryBasket<? super G> other) {
        if (other == null || other == this) {
            throw new IllegalArgumentException("Invalid target basket");
        }

        other.validateCapacity(getWeightKg());

        int movedCount = size();
        contents.moveAllTo(other.contents);

        return movedCount;
    }

    public G takeTop() {
        if (size() == 0) {
            throw new EmptyBasketException("Basket is empty");
        }

        return contents.removeTop();
    }

    @Override
    public Iterator<G> iterator() {
        return contents.iterator();
    }

    private List<G> validatedCopy(Collection<? extends G> garments) {
        if (garments == null) {
            throw new IllegalArgumentException("Garments cannot be null");
        }

        List<G> toAdd = new ArrayList<>();

        for (G garment : garments) {
            validateGarment(garment);
            toAdd.add(garment);
        }

        return toAdd;
    }

    private void validateGarment(G garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment cannot be null");
        }
    }

    private void validateCapacity(double additionalWeight) {
        if (getWeightKg() + additionalWeight > capacityKg) {
            throw new BasketOverloadedException("Basket capacity exceeded");
        }
    }
}
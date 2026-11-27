package bg.sofia.uni.fmi.mjt.laundry;

import bg.sofia.uni.fmi.mjt.laundry.basket.LaundryBasket;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;
import bg.sofia.uni.fmi.mjt.laundry.program.WashProgram;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LaundryRoom implements LaundryRoomAPI {

    private final WashQueue queue = new WashQueue();
    private final Map<String, Integer> tokensSpent = new HashMap<>();

    public LaundryRoom() {
    }

    @Override
    public <G extends Garment> WashJob<G> scheduleWash(LaundryBasket<G> basket, WashProgram<? super G> program) {

        if (basket == null || program == null) {
            throw new IllegalArgumentException("Basket and program cannot be null");
        }

        if (basket.size() == 0) {
            throw new IllegalArgumentException("Cannot schedule an empty basket");
        }

        WashJob<G> job = new WashJob<>(basket, program);
        queue.add(job);

        return job;
    }

    @Override
    public boolean cancelWash(LaundryBasket<?> basket) {
        if (basket == null) {
            throw new IllegalArgumentException("Basket cannot be null");
        }

        return queue.cancel(basket);
    }

    @Override
    public WashJob<?> runNext() {
        WashJob<?> next = queue.takeNext();
        next.wash();

        String owner = next.basket().getOwner();
        registerToken(owner);

        return next;
    }

    @Override
    public List<WashJob<?>> getScheduledWashes() {
        return queue.snapshot();
    }

    @Override
    public int getTokensSpent(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner cannot be null or blank");
        }

        return tokensSpent.getOrDefault(owner, 0);
    }

    private void registerToken(String owner) {
        int spent = tokensSpent.getOrDefault(owner, 0);
        tokensSpent.put(owner, spent + 1);
    }
}

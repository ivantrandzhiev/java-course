package bg.sofia.uni.fmi.mjt.laundry;

import bg.sofia.uni.fmi.mjt.laundry.basket.LaundryBasket;
import bg.sofia.uni.fmi.mjt.laundry.exception.AlreadyQueuedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyQueueException;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

final class WashQueue {

    private final Queue<WashJob<?>> jobs = new ArrayDeque<>();

    void add(WashJob<?> job) {
        if (containsBasket(job.basket())) {
            throw new AlreadyQueuedException("Basket is already queued");
        }

        jobs.add(job);
    }

    boolean cancel(LaundryBasket<?> basket) {
        Iterator<WashJob<?>> iterator = jobs.iterator();

        while (iterator.hasNext()) {
            WashJob<?> job = iterator.next();

            if (job.basket() == basket) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    WashJob<?> takeNext() {
        WashJob<?> next = jobs.poll();

        if (next == null) {
            throw new EmptyQueueException("No scheduled washes");
        }

        return next;
    }

    List<WashJob<?>> snapshot() {
        return List.copyOf(jobs);
    }

    private boolean containsBasket(LaundryBasket<?> basket) {
        for (WashJob<?> job : jobs) {
            if (job.basket() == basket) {
                return true;
            }
        }

        return false;
    }
}

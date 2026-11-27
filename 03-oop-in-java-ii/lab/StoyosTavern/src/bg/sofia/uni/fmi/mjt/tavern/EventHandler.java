package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.guest.GuestSession;

final class EventHandler {

    private final GuestRegistry registry;
    private final ConflictResolver conflictResolver;
    private final int rakiaPrice;

    EventHandler(GuestRegistry registry, int rakiaPrice) {
        this.registry = registry;
        this.rakiaPrice = rakiaPrice;
        this.conflictResolver = new ConflictResolver(registry);
    }

    void handle(Event event) {
        if (event instanceof Drink drink) {
            handleDrink(drink);
        } else if (event instanceof Pay pay) {
            handlePay(pay);
        } else if (event instanceof Leave leave) {
            handleLeave(leave);
        } else if (event instanceof Insult insult) {
            conflictResolver.handle(insult);
        } else if (event instanceof Cheat cheat) {
            conflictResolver.handle(cheat);
        }
    }

    private void handleDrink(Drink event) {
        GuestSession session = registry.getSession(event.guest());
        session.drink(event.rakias(), rakiaPrice);
    }

    private void handlePay(Pay event) {
        GuestSession session = registry.getSession(event.guest());
        session.pay(event.amount());
    }

    private void handleLeave(Leave event) {
        GuestSession session = registry.getSession(event.guest());

        int remainingTab = session.getTab();

        registry.remove(event.guest());

        if (remainingTab > 0) {
            registry.ban(event.guest());

            throw new UnpaidTabException(
                    event.guest(), remainingTab
            );
        }
    }
}
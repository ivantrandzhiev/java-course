package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;
import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public class TavernAPIImpl implements TavernAPI {

    private final GuestRegistry registry;
    private final EventHandler eventHandler;

    public TavernAPIImpl(int rakiaPrice) {
        if (rakiaPrice <= 0) {
            throw new IllegalArgumentException(
                    "Rakia price must be positive"
            );
        }

        this.registry = new GuestRegistry();
        this.eventHandler = new EventHandler(registry, rakiaPrice);
    }

    @Override
    public void admit(Guest guest) {
        registry.admit(guest);
    }

    @Override
    public void handle(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        eventHandler.handle(event);
    }

    @Override
    public Mood moodOf(String name) {
        NameValidator.validate(name, "name");
        return registry.getSession(name).getMood();
    }

    @Override
    public int tabOf(String name) {
        NameValidator.validate(name, "name");
        return registry.getSession(name).getTab();
    }

    @Override
    public String[] guestsInside() {
        return registry.guestsInside();
    }

    @Override
    public String[] bannedGuests() {
        return registry.bannedGuests();
    }
}
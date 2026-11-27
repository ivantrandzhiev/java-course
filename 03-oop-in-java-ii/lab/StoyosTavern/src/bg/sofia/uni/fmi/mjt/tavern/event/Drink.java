package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public record Drink(String guest, int rakias) implements Event {

    public Drink {
        NameValidator.validate(guest, "guest");

        if (rakias <= 0) {
            throw new IllegalArgumentException("Rakias must be positive");
        }
    }
}
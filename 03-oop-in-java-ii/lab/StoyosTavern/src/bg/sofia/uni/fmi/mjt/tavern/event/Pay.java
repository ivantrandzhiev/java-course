package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public record Pay(String guest, int amount) implements Event {

    public Pay {
        NameValidator.validate(guest, "guest");

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public record Leave(String guest) implements Event {

    public Leave {
        NameValidator.validate(guest, "guest");
    }
}

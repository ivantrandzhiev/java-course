package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public record Insult(String from, String to) implements Event {

    public Insult {
        NameValidator.validate(from, "from");
        NameValidator.validate(to, "to");

        if (from.equals(to)) {
            throw new IllegalArgumentException(
                    "A guest cannot insult themselves"
            );
        }
    }
}
package bg.sofia.uni.fmi.mjt.tavern.event;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public record Cheat(String cheater, String victim) implements Event {

    public Cheat {
        NameValidator.validate(cheater, "cheater");
        NameValidator.validate(victim, "victim");

        if (cheater.equals(victim)) {
            throw new IllegalArgumentException(
                    "A guest cannot cheat themselves"
            );
        }
    }
}

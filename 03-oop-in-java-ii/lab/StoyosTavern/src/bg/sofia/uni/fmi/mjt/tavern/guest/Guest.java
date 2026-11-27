package bg.sofia.uni.fmi.mjt.tavern.guest;

import bg.sofia.uni.fmi.mjt.tavern.validation.NameValidator;

public abstract class Guest {

    private final String name;

    public Guest(String name) {
        NameValidator.validate(name, "name");
        this.name = name;
    }

    public final String getName() {
        return name;
    }

    public abstract Mood reactToInsult(Mood currentMood);

    public abstract Mood reactToCheat(Mood currentMood);

    public Mood intervene(Mood affectedMood) {
        return affectedMood;
    }

    protected abstract int getDrunkThreshold();

    public final boolean isDrunk(int rakiasDrunk) {
        return rakiasDrunk >= getDrunkThreshold();
    }
}

package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Peacemaker extends Guest {

    private static final int DRUNK_THRESHOLD = 5;

    public Peacemaker(String name) {
        super(name);
    }

    @Override
    public Mood reactToInsult(Mood currentMood) {
        return currentMood;
    }

    @Override
    public Mood reactToCheat(Mood currentMood) {
        return currentMood;
    }

    @Override
    public Mood intervene(Mood affectedMood) {
        return affectedMood.calmDown();
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }
}

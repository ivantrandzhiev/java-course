package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Hothead extends Guest {

    private static final int DRUNK_THRESHOLD = 4;

    public Hothead(String name) {
        super(name);
    }

    @Override
    public Mood reactToInsult(Mood currentMood) {
        return Mood.BRAWLING;
    }

    @Override
    public Mood reactToCheat(Mood currentMood) {
        return currentMood.escalate().escalate();
    }

    @Override
    public Mood intervene(Mood affectedMood) {
        return affectedMood.escalate();
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }
}

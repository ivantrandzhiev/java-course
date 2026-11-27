package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Cheater extends Guest {

    private static final int DRUNK_THRESHOLD = 3;

    public Cheater(String name) {
        super(name);
    }

    @Override
    public Mood reactToInsult(Mood currentMood) {
        return currentMood.escalate();
    }

    @Override
    public Mood reactToCheat(Mood currentMood) {
        return currentMood.calmDown();
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }
}

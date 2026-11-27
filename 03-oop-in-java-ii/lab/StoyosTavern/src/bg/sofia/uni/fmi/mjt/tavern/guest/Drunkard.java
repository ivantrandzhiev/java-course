package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Drunkard extends Guest {

    private static final int DRUNK_THRESHOLD = 2;

    public Drunkard(String name) {
        super(name);
    }

    @Override
    public Mood reactToInsult(Mood currentMood) {
        return currentMood.escalate();
    }

    @Override
    public Mood reactToCheat(Mood currentMood) {
        return currentMood;
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }
}

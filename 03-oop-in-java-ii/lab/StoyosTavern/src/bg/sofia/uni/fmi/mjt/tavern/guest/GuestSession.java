package bg.sofia.uni.fmi.mjt.tavern.guest;

public class GuestSession {

    private final Guest guest;
    private Mood mood;
    private int rakiasDrunk;
    private int tab;

    public GuestSession(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }

        this.guest = guest;
        this.mood = Mood.CALM;
        this.rakiasDrunk = 0;
        this.tab = 0;
    }

    public Guest getGuest() {
        return guest;
    }

    public Mood getMood() {
        return mood;
    }

    public int getTab() {
        return tab;
    }

    public void setMood(Mood mood) {
        if (mood == null) {
            throw new IllegalArgumentException("Mood cannot be null");
        }

        this.mood = mood;
    }

    public boolean isDrunk() {
        return guest.isDrunk(rakiasDrunk);
    }

    public void drink(int rakias, int rakiaPrice) {
        if (rakias <= 0 || rakiaPrice <= 0) {
            throw new IllegalArgumentException("Invalid rakias or price");
        }

        rakiasDrunk += rakias;
        tab += rakias * rakiaPrice;
    }

    public void pay(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        tab = Math.max(0, tab - amount);
    }
}

package bg.sofia.uni.fmi.mjt.tavern.exception;

public class CheatingException extends ProvocationException {

    public CheatingException(String cheater, String victim) {
        super(cheater + " cheated on " + victim);
    }
}

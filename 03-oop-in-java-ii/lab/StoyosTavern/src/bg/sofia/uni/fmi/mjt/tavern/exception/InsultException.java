package bg.sofia.uni.fmi.mjt.tavern.exception;

public class InsultException extends ProvocationException {

    public InsultException(String from, String to) {
        super(from + " insulted " + to);
    }
}

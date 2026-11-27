package bg.sofia.uni.fmi.mjt.tavern.exception;

public class NoSuchGuestException extends RuntimeException {

    public NoSuchGuestException(String guest) {
        super("Guest " + guest + " is not inside the tavern");
    }
}

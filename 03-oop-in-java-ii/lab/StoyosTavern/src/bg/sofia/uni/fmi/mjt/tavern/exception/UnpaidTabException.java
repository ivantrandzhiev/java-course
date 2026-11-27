package bg.sofia.uni.fmi.mjt.tavern.exception;

public class UnpaidTabException extends RuntimeException {

    public UnpaidTabException(String guest, int remainingTab) {
        super(guest + " left with an unpaid tab of " + remainingTab + " cents");
    }
}

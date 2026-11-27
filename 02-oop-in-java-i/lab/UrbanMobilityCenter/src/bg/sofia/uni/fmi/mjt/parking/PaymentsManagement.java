package bg.sofia.uni.fmi.mjt.parking;

import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import java.time.LocalDateTime;

public class PaymentsManagement {

    private static final int INITIAL_CAPACITY = 16;
    private static final int CAPACITY_MULTIPLIER = 2;

    private Payment[] history = new Payment[INITIAL_CAPACITY];
    private int paymentCount = 0;

    public void register(String smsNumber, LicensePlate plate, LocalDateTime time) {
        ensureCapacity();

        history[paymentCount] = new Payment(smsNumber, plate, time);
        paymentCount++;
    }

    public boolean isPaid(String smsNumber, LicensePlate plate, LocalDateTime time) {
        for (int i = 0; i < paymentCount; i++) {
            if (history[i].covers(smsNumber, plate, time)) {
                return true;
            }
        }

        return false;
    }

    private void ensureCapacity() {
        if (paymentCount < history.length) {
            return;
        }

        Payment[] expanded = new Payment[history.length * CAPACITY_MULTIPLIER];
        System.arraycopy(history, 0, expanded, 0, paymentCount);
        history = expanded;
    }
}

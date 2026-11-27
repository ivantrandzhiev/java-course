package bg.sofia.uni.fmi.mjt.parking;

import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import java.time.LocalDateTime;

public class Payment {
    private final String smsNumber;
    private final LicensePlate licensePlate;
    private final LocalDateTime startTime;

    public Payment(String smsNumber, LicensePlate licensePlate, LocalDateTime startTime) {
        this.smsNumber = smsNumber;
        this.licensePlate = licensePlate;
        this.startTime = startTime;
    }

    public boolean covers(String zoneNumber, LicensePlate plate, LocalDateTime time) {
        if (!smsNumber.equals(zoneNumber)) {
            return false;
        }

        if (!licensePlate.equals(plate)) {
            return false;
        }

        LocalDateTime endTime = startTime.plusHours(1);

        return !time.isBefore(startTime) && !time.isAfter(endTime);
    }
}

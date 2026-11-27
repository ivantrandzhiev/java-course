package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class Jeep extends AbstractVehicle {
    private static final int SURCHARGE = 20;

    public Jeep(LicensePlate licensePlate) {
        super(licensePlate, SURCHARGE);
    }
}

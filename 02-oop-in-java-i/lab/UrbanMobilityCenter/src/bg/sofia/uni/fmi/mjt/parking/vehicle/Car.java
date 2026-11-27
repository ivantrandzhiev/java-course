package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class Car extends AbstractVehicle{

    private static final int SURCHARGE = 15;

    public Car(LicensePlate licensePlate) {
        super(licensePlate, SURCHARGE);
    }
}

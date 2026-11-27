package bg.sofia.uni.fmi.mjt.parking.sanction;

import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;

public class TowAway extends AbstractSanction {
    private static final int BASE_AMOUNT = 30;

    public TowAway(Vehicle vehicle, ParkingZone zone) {
        super(vehicle, zone, BASE_AMOUNT);
    }
}

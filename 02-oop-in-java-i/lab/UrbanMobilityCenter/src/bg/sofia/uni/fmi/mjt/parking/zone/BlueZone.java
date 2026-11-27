package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public class BlueZone extends AbstractParkingZone {

   private static final String SMS_NUMBER = "1302";

    private final double radius;

    public BlueZone(String name, Location center, double radius) {
        super(name,SMS_NUMBER, center);
        this.radius = radius;
    }

    @Override
    protected boolean containsDistance(double distance) {
        return distance <= radius;
    }
}

package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public class GreenZone extends AbstractParkingZone{
    private static final String SMS_NUMBER = "1303";

    private final double innerRadius;
    private final double outerRadius;

    public GreenZone(String name, Location center, double innerRadius, double outerRadius) {
        super(name,SMS_NUMBER, center);
        this.innerRadius = innerRadius;
        this.outerRadius = outerRadius;
    }

    @Override
    protected boolean containsDistance(double distance) {
        return distance > innerRadius && distance <= outerRadius;
    }
}

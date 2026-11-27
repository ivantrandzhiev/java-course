package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public abstract class AbstractParkingZone implements ParkingZone {

    private final String name;
    private final String smsNumber;
    private final Location center;

    protected AbstractParkingZone (String name, String smsNumber,Location center)
    {
        this.name = name;
        this.smsNumber = smsNumber;
        this.center= center;
    }

    protected double findDistance(Location location)
    {
        double dx = location.getX() - center.getX();
        double dy = location.getY() - center.getY();

        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getSmsNumber() {
        return this.smsNumber;
    }

    @Override
    public boolean contains(Location location){
        if (location == null) {
            return false;
        }

        return containsDistance(findDistance(location));
    }

    protected abstract boolean containsDistance(double distance);
}
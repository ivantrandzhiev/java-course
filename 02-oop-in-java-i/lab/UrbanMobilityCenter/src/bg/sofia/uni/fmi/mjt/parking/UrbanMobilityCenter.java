package bg.sofia.uni.fmi.mjt.parking;

import bg.sofia.uni.fmi.mjt.parking.location.Location;
import bg.sofia.uni.fmi.mjt.parking.sanction.Sanction;
import bg.sofia.uni.fmi.mjt.parking.sanction.TowAway;
import bg.sofia.uni.fmi.mjt.parking.sanction.WheelClamp;
import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.zone.BlueZone;
import bg.sofia.uni.fmi.mjt.parking.zone.GreenZone;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;

import java.time.LocalDateTime;

public class UrbanMobilityCenter implements ParkingClientAPI, ParkingInspectorAPI {

    private final ParkingZone[] zones;
    private final PaymentsManagement paymentsManagement;

    public UrbanMobilityCenter(BlueZone blueZone, GreenZone greenZone) {
        zones = new ParkingZone[]{blueZone, greenZone};
        paymentsManagement = new PaymentsManagement();
    }

    @Override
    public boolean sendSms(String smsNumber, String plate, LocalDateTime moment) {
        if (smsNumber == null || plate == null || moment == null) {
            return false;
        }

        LicensePlate licensePlate = LicensePlate.parse(plate);
        if (licensePlate == null) {
            return false;
        }

        ParkingZone zone = findZoneBySms(smsNumber);
        if (zone == null) {
            return false;
        }

        paymentsManagement.register(smsNumber, licensePlate, moment);
        return true;
    }

    @Override
    public Sanction inspect(Vehicle vehicle, Location location, LocalDateTime moment) {
        if (vehicle == null || location == null || moment == null) {
            return null;
        }

        ParkingZone zone = findZoneByLocation(location);
        if (zone == null) {
            return null;
        }

        LicensePlate plate = vehicle.getLicensePlate();

        if (paymentsManagement.isPaid(zone.getSmsNumber(), plate, moment)) {
            return null;
        }

        if (zone instanceof BlueZone) {
            return new TowAway(vehicle, zone);
        }

        return new WheelClamp(vehicle, zone);
    }

    private ParkingZone findZoneBySms(String smsNumber) {
        for (ParkingZone zone : zones) {
            if (zone.getSmsNumber().equals(smsNumber)) {
                return zone;
            }
        }

        return null;
    }

    private ParkingZone findZoneByLocation(Location location) {
        for (ParkingZone zone : zones) {
            if (zone.contains(location)) {
                return zone;
            }
        }

        return null;
    }
}

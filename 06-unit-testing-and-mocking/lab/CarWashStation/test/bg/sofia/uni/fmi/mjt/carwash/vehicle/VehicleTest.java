package bg.sofia.uni.fmi.mjt.carwash.vehicle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleTest {

    @Test
    void testConstructorWithValidArguments() {
        String registrationNumber = "CB1234AB";
        VehicleType type = VehicleType.CAR;

        Vehicle vehicle = new Vehicle(registrationNumber, type);

        assertEquals(registrationNumber, vehicle.registrationNumber(),
                "Registration number should match the provided value");

        assertEquals(type, vehicle.type(), "Vehicle type should match the provided value");
    }

    @Test
    void testConstructorWithNullRegistrationNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(null, VehicleType.CAR),
                "Constructor should reject a null registration number");
    }

    @Test
    void testConstructorWithEmptyRegistrationNumber() {
        String registrationNumber = "";

        assertThrows(IllegalArgumentException.class, () -> new Vehicle(registrationNumber, VehicleType.CAR),
                "Constructor should reject an empty registration number");
    }

    @Test
    void testConstructorWithNullVehicleType() {
        String registrationNumber = "CB1234AB";

        assertThrows(IllegalArgumentException.class, () -> new Vehicle(registrationNumber, null),
                "Constructor should reject a null vehicle type");
    }

    @Test
    void testRegistrationNumberIsPreservedExactly() {
        String registrationNumber = "  cb1234ab  ";

        Vehicle vehicle = new Vehicle(registrationNumber, VehicleType.CAR);

        assertEquals(registrationNumber, vehicle.registrationNumber(),
                "Registration number should be stored without modifications");
    }

    @Test
    void testVehiclesWithSameComponentsAreEqual() {
        Vehicle firstVehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        Vehicle secondVehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        assertEquals(firstVehicle, secondVehicle,
                "Vehicles with identical components should be equal");
    }

    @Test
    void testVehiclesWithDifferentRegistrationNumbersAreNotEqual() {
        Vehicle firstVehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        Vehicle secondVehicle = new Vehicle("CB5678AB", VehicleType.CAR);

        assertNotEquals(firstVehicle, secondVehicle,
                "Vehicles with different registration numbers should not be equal");
    }

    @Test
    void testConstructorWithBlankRegistrationNumber() {
        String registrationNumber = "   ";

        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(registrationNumber, VehicleType.CAR),
                "Constructor should reject a whitespace-only registration number");
    }

}



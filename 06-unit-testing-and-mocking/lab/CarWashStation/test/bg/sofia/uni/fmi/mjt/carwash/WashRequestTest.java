package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashRequestTest {

    @Test
    void testConstructorWithValidArguments() {
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        WashPlan plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE));

        WashRequest request = new WashRequest(vehicle, plan);

        assertSame(vehicle, request.vehicle(), "Request should retain the provided vehicle");

        assertSame(plan, request.plan(), "Request should retain the provided wash plan");
    }

    @Test
    void testConstructorWithNullVehicle() {
        WashPlan plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO));

        assertThrows(IllegalArgumentException.class, () -> new WashRequest(null, plan),
                "Constructor should reject a null vehicle");
    }

    @Test
    void testConstructorWithNullPlan() {
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        assertThrows(IllegalArgumentException.class, () -> new WashRequest(vehicle, null),
                "Constructor should reject a null wash plan");
    }

    @Test
    void testEqualRequests() {
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        WashPlan plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO));

        WashRequest firstRequest = new WashRequest(vehicle, plan);
        WashRequest secondRequest = new WashRequest(vehicle, plan);

        assertEquals(firstRequest, secondRequest, "Requests with equal components should be equal");

        assertEquals(firstRequest.hashCode(), secondRequest.hashCode(),
                "Equal requests should have equal hash codes");
    }

    @Test
    void testRequestsWithDifferentComponents() {
        Vehicle firstVehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        Vehicle secondVehicle = new Vehicle("CB5678CD", VehicleType.CAR);

        WashPlan firstPlan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO));
        WashPlan secondPlan = new WashPlan("Premium", 1000, List.of(WashStep.WAX));

        WashRequest original = new WashRequest(firstVehicle, firstPlan);

        assertNotEquals(original, new WashRequest(secondVehicle, firstPlan),
                "Requests with different vehicles should not be equal");

        assertNotEquals(original, new WashRequest(firstVehicle, secondPlan),
                "Requests with different plans should not be equal");
    }
}
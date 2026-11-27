package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class BasicWashPackageTest {

    @Test
    void testCreatePlanWithSupportedVehicle() {
        BasicWashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertEquals("Basic", plan.packageName(), "Basic package should have the correct name");

        assertEquals(600, plan.priceCents(),
                "Basic package should cost 600 cents");

        assertEquals(List.of(WashStep.SHAMPOO, WashStep.RINSE), plan.steps(),
                "Basic package should contain the correct wash steps");
    }

    @Test
    void testCreatePlanWithNullVehicle() {
        BasicWashPackage washPackage = new BasicWashPackage();

        assertThrows(IllegalArgumentException.class, () -> washPackage.createPlan(null),
                "Basic package should reject a null vehicle");
    }

    @Test
    void testCreatePlanWithUnsupportedVehicle() {
        BasicWashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.VAN);

        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(vehicle),
                "Basic package should reject unsupported vehicle types");
    }

    @Test
    void testCreatePlanReturnsUnmodifiableSteps() {
        BasicWashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);
        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.DRY),
                "Wash steps in the created plan should be unmodifiable");
    }

    @Test
    void testCreatePlanReturnsIndependentPlans() {
        BasicWashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        assertNotSame(firstPlan, secondPlan, "Each call should create a different plan instance");

        assertEquals(firstPlan, secondPlan, "Plans created by the same package should have equal values");
    }
}
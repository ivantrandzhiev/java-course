package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VanWashPackageTest {

    @Test
    void testCreatePlanWithSupportedVehicle() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.VAN);

        WashPlan plan = washPackage.createPlan(vehicle);

        List<WashStep> expectedSteps = List.of(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.DRY);

        assertEquals("Van", plan.packageName(), "Van package should have the correct name");

        assertEquals(1500, plan.priceCents(), "Van package should cost 1500 cents");

        assertEquals(expectedSteps, plan.steps(), "Van package should contain the correct wash steps");
    }

    @Test
    void testCreatePlanWithNullVehicle() {
        VanWashPackage washPackage = new VanWashPackage();

        assertThrows(IllegalArgumentException.class, () -> washPackage.createPlan(null),
                "Van package should reject a null vehicle");
    }

    @Test
    void testCreatePlanWithUnsupportedVehicle() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(vehicle),
                "Van package should reject unsupported vehicle types");
    }

    @Test
    void testCreatePlanReturnsUnmodifiableSteps() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.VAN);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.WAX),
                "Wash steps in the created plan should be unmodifiable");
    }

    @Test
    void testCreatePlanReturnsIndependentPlans() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.VAN);

        List<WashStep> expectedSteps = List.of(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.DRY);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        assertNotSame(firstPlan, secondPlan, "Each call should create a different plan instance");

        assertEquals(expectedSteps, firstPlan.steps(), "First plan should contain the correct wash steps");

        assertEquals(expectedSteps, secondPlan.steps(), "Repeated calls should not accumulate wash steps");
    }
}
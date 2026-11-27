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

class PremiumWashPackageTest {

    @Test
    void testCreatePlanWithSupportedVehicle() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        List<WashStep> expectedSteps = List.of(
                WashStep.PREWASH, WashStep.SHAMPOO,
                WashStep.RINSE, WashStep.WAX, WashStep.DRY
        );

        assertEquals("Premium", plan.packageName(), "Premium package should have the correct name");

        assertEquals(1000, plan.priceCents(), "Premium package should cost 1000 cents");

        assertEquals(expectedSteps, plan.steps(), "Premium package should contain the correct wash steps");
    }

    @Test
    void testCreatePlanWithNullVehicle() {
        PremiumWashPackage washPackage = new PremiumWashPackage();

        assertThrows(IllegalArgumentException.class, () -> washPackage.createPlan(null),
                "Premium package should reject a null vehicle");
    }

    @Test
    void testCreatePlanWithUnsupportedVehicle() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.VAN);

        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(vehicle),
                "Premium package should reject unsupported vehicle types");
    }

    @Test
    void testCreatePlanReturnsUnmodifiableSteps() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.DRY),
                "Wash steps in the created plan should be unmodifiable");
    }

    @Test
    void testCreatePlanReturnsIndependentPlans() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        assertNotSame(firstPlan, secondPlan, "Each call should create a different plan instance");

        assertEquals(firstPlan, secondPlan, "Plans created by the same package should have equal values");
    }
}
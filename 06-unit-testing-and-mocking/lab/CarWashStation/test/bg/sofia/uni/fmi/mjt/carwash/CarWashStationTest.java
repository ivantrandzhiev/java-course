package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

class CarWashStationTest {

    private WashController controller;
    private WashPackage washPackage;
    private Vehicle vehicle;
    private WashPlan plan;
    private CarWashStation station;

    @BeforeEach
    void setUp() {
        controller = mock(WashController.class);
        washPackage = mock(WashPackage.class);

        vehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE));

        station = new CarWashStation(1000, controller);
    }

    @Test
    void testConstructorWithValidArguments() {
        assertEquals(1000, station.getCreditCents(), "Initial credit should match the provided value");

        assertTrue(station.getAcceptedWashes().isEmpty(), "New station should have an empty history");

        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWhenControllerAccepts() {
        WashRequest request = new WashRequest(vehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(true);

        boolean accepted = station.requestWash(vehicle, washPackage);

        assertTrue(accepted, "Station should accept a successful wash request");

        assertEquals(400, station.getCreditCents(), "Accepted wash should deduct 600 cents");

        assertEquals(List.of(request), station.getAcceptedWashes(),
                "Accepted wash should be added to station history");

        verify(washPackage).createPlan(vehicle);
        verify(controller).submit(request);
    }

    @Test
    void testConstructorWithNegativeCredit() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(-1, controller),
                "Constructor should reject negative initial credit");

        verifyNoInteractions(controller);
    }

    @Test
    void testConstructorWithNullController() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(1000, null),
                "Constructor should reject a null controller");
    }

    @Test
    void testConstructorWithZeroCredit() {
        CarWashStation emptyStation = new CarWashStation(0, controller);

        assertEquals(0, emptyStation.getCreditCents(), "Constructor should allow zero initial credit");

        assertTrue(emptyStation.getAcceptedWashes().isEmpty(), "New station should have an empty history");

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditWithPositiveAmount() {
        station.addCredit(500);

        assertEquals(1500, station.getCreditCents(),
                "Adding positive credit should increase the balance");

        assertTrue(station.getAcceptedWashes().isEmpty(),
                "Adding credit should not change wash history");

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditWithZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(0),
                "Adding zero credit should throw an exception");

        assertEquals(1000, station.getCreditCents(),
                "Invalid credit addition should preserve the original balance");

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(-100),
                "Adding negative credit should throw an exception");

        assertEquals(1000, station.getCreditCents(),
                "Invalid credit addition should preserve the original balance");

        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWithNullVehicle() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(null, washPackage),
                "Station should reject a null vehicle");

        assertEquals(1000, station.getCreditCents(), "Invalid request should not change credit");

        assertTrue(station.getAcceptedWashes().isEmpty(), "Invalid request should not change history");

        verifyNoInteractions(washPackage, controller);
    }

    @Test
    void testRequestWashWithNullWashPackage() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(vehicle, null),
                "Station should reject a null wash package");

        assertEquals(1000, station.getCreditCents(), "Invalid request should not change credit");

        assertTrue(station.getAcceptedWashes().isEmpty(), "Invalid request should not change history");

        verifyNoInteractions(washPackage, controller);
    }

    @Test
    void testRequestWashWithUnsupportedVehicle() {
        when(washPackage.createPlan(vehicle)).thenThrow(new UnsupportedVehicleException("Unsupported vehicle"));

        boolean accepted = station.requestWash(vehicle, washPackage);

        assertFalse(accepted, "Station should reject an unsupported vehicle");

        assertEquals(1000, station.getCreditCents(), "Unsupported vehicle should not change credit");

        assertTrue(station.getAcceptedWashes().isEmpty(), "Unsupported vehicle should not be recorded");

        verify(washPackage).createPlan(vehicle);
        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWithInsufficientCredit() {
        station = new CarWashStation(500, controller);
        when(washPackage.createPlan(vehicle)).thenReturn(plan);

        boolean accepted = station.requestWash(vehicle, washPackage);

        assertFalse(accepted,
                "Station should reject a wash with insufficient credit");

        assertEquals(500, station.getCreditCents(),
                "Rejected wash should not change credit");

        assertTrue(station.getAcceptedWashes().isEmpty(),
                "Rejected wash should not be recorded");

        verify(washPackage).createPlan(vehicle);
        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWhenControllerRejects() {
        WashRequest request = new WashRequest(vehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(false);

        boolean accepted = station.requestWash(vehicle, washPackage);

        assertFalse(accepted,
                "Station should reject a wash refused by the controller");

        assertEquals(1000, station.getCreditCents(),
                "Controller refusal should not deduct credit");

        assertTrue(station.getAcceptedWashes().isEmpty(),
                "Refused wash should not be recorded");

        verify(washPackage).createPlan(vehicle);
        verify(controller).submit(request);
    }

    @Test
    void testRequestWashWhenControllerThrows() {
        station = new CarWashStation(2000, controller);
        WashRequest request = new WashRequest(vehicle, plan);
        WashUnavailableException exception = new WashUnavailableException("Controller unavailable");

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(true).thenThrow(exception);

        assertTrue(station.requestWash(vehicle, washPackage), "First wash should be accepted");

        WashUnavailableException thrown = assertThrows(WashUnavailableException.class,
                () -> station.requestWash(vehicle, washPackage),
                "Second wash should propagate the controller exception");

        assertSame(exception, thrown, "Station should propagate the original exception");

        assertEquals(1400, station.getCreditCents(), "Failed second wash should not change credit");

        assertEquals(List.of(request), station.getAcceptedWashes(), "Failed second wash should not change history");

        verify(controller, times(2)).submit(request);
    }

    @Test
    void testRepeatedAcceptedWashesAreRecordedSeparately() {
        station = new CarWashStation(1200, controller);
        WashRequest request = new WashRequest(vehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(true);

        boolean firstAccepted = station.requestWash(vehicle, washPackage);
        boolean secondAccepted = station.requestWash(vehicle, washPackage);

        assertTrue(firstAccepted, "First wash should be accepted");
        assertTrue(secondAccepted, "Second wash should be accepted");

        assertEquals(0, station.getCreditCents(), "Both washes should be charged separately");

        assertEquals(List.of(request, request), station.getAcceptedWashes(),
                "Both accepted washes should appear in history");

        verify(washPackage, times(2)).createPlan(vehicle);
        verify(controller, times(2)).submit(request);
    }

    @Test
    void testAcceptedWashesPreserveOrder() {
        station = new CarWashStation(1500, controller);

        Vehicle secondVehicle = new Vehicle("CB5678CD", VehicleType.CAR);
        WashRequest firstRequest = new WashRequest(vehicle, plan);
        WashRequest secondRequest = new WashRequest(secondVehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(washPackage.createPlan(secondVehicle)).thenReturn(plan);

        when(controller.submit(firstRequest)).thenReturn(true);
        when(controller.submit(secondRequest)).thenReturn(true);

        station.requestWash(vehicle, washPackage);
        station.requestWash(secondVehicle, washPackage);

        assertEquals(List.of(firstRequest, secondRequest), station.getAcceptedWashes(),
                "Accepted washes should preserve submission order");

        assertEquals(300, station.getCreditCents(),
                "Both accepted washes should deduct their prices");
    }

    @Test
    void testAcceptedWashesCannotBeModified() {
        WashRequest request = new WashRequest(vehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(true);

        station.requestWash(vehicle, washPackage);

        assertThrows(UnsupportedOperationException.class, () -> station.getAcceptedWashes().clear(),
                "Accepted washes history should be unmodifiable");

        assertEquals(List.of(request), station.getAcceptedWashes(),
                "Attempted modification should not affect the history");
    }

    @Test
    void testAcceptedWashesReturnsSnapshot() {
        station = new CarWashStation(1500, controller);

        Vehicle secondVehicle = new Vehicle("CB5678CD", VehicleType.CAR);
        WashRequest firstRequest = new WashRequest(vehicle, plan);
        WashRequest secondRequest = new WashRequest(secondVehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(washPackage.createPlan(secondVehicle)).thenReturn(plan);

        when(controller.submit(firstRequest)).thenReturn(true);
        when(controller.submit(secondRequest)).thenReturn(true);

        station.requestWash(vehicle, washPackage);
        List<WashRequest> snapshot = station.getAcceptedWashes();

        station.requestWash(secondVehicle, washPackage);

        assertEquals(List.of(firstRequest), snapshot, "Previous history snapshot should remain unchanged");

        assertEquals(List.of(firstRequest, secondRequest), station.getAcceptedWashes(),
                "Current history should include both accepted washes");
    }

    @Test
    void testRequestWashWithExactCredit() {
        station = new CarWashStation(600, controller);
        WashRequest request = new WashRequest(vehicle, plan);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(controller.submit(request)).thenReturn(true);

        boolean accepted = station.requestWash(vehicle, washPackage);

        assertTrue(accepted, "Wash should be accepted when credit exactly matches the price");

        assertEquals(0, station.getCreditCents(),
                "Accepted wash should consume the entire available credit");

        assertEquals(List.of(request), station.getAcceptedWashes(),
                "Accepted wash should be recorded in history");

        verify(controller).submit(request);
    }


}
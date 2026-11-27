package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryWashControllerTest {

    private InMemoryWashController controller;

    private WashRequest createRequest(String registrationNumber, WashStep... steps) {
        Vehicle vehicle = new Vehicle(registrationNumber, VehicleType.CAR);
        WashPlan plan = new WashPlan("Test", 600, List.of(steps));

        return new WashRequest(vehicle, plan);
    }

    @BeforeEach
    void setUp() {
        controller = new InMemoryWashController(new WashSupplies(100, 100, 50));
    }

    @Test
    void testConstructorWithNullSupplies() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryWashController(null),
                "Constructor should reject null initial supplies");
    }

    @Test
    void testSubmitWithSufficientSupplies() {
        Vehicle vehicle = new Vehicle("CB1234AB", VehicleType.CAR);
        WashPlan plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE));
        WashRequest request = new WashRequest(vehicle, plan);

        boolean accepted = controller.submit(request);

        assertTrue(accepted, "Controller should accept a request with sufficient supplies");

        assertEquals(new WashSupplies(80, 80, 50), controller.getSupplies(),
                "Accepted wash should consume the correct supplies");

        assertEquals(List.of(request), controller.getAcceptedWashes(),
                "Accepted wash should be added to the history");
    }

    @Test
    void testConstructorWithValidSupplies() {
        WashSupplies initialSupplies = new WashSupplies(100, 100, 50);

        assertEquals(initialSupplies, controller.getSupplies(),
                "Controller should preserve the initial supplies");

        assertEquals(List.of(), controller.getAcceptedWashes(),
                "New controller should have an empty history");
    }

    @Test
    void testSubmitWithNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> controller.submit(null),
                "Controller should reject a null wash request");
    }

    @Test
    void testSubmitWithNullRequestWhenNotOperational() {
        controller.setOperational(false);

        assertThrows(IllegalArgumentException.class, () -> controller.submit(null),
                "Null request should be rejected before operational status is checked");
    }

    @Test
    void testSubmitWithInsufficientWater() {
        controller = new InMemoryWashController(new WashSupplies(9, 100, 50));
        WashRequest request = createRequest("CB1234AB", WashStep.PREWASH);

        boolean accepted = controller.submit(request);

        assertFalse(accepted, "Controller should reject a wash with insufficient water");

        assertEquals(new WashSupplies(9, 100, 50), controller.getSupplies(),
                "Rejected wash should not consume supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(),
                "Rejected wash should not appear in history");
    }

    @Test
    void testSubmitWithInsufficientShampoo() {
        controller = new InMemoryWashController(new WashSupplies(100, 19, 50));
        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO);

        boolean accepted = controller.submit(request);

        assertFalse(accepted, "Controller should reject a wash with insufficient shampoo");

        assertEquals(new WashSupplies(100, 19, 50), controller.getSupplies(),
                "Rejected wash should not consume supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(),
                "Rejected wash should not appear in history");
    }

    @Test
    void testSubmitWithInsufficientWax() {
        controller = new InMemoryWashController(
                new WashSupplies(100, 100, 9));
        WashRequest request = createRequest("CB1234AB", WashStep.WAX);

        boolean accepted = controller.submit(request);

        assertFalse(accepted, "Controller should reject a wash with insufficient wax");

        assertEquals(new WashSupplies(100, 100, 9), controller.getSupplies(),
                "Rejected wash should not consume supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(), "Rejected wash should not appear in history");
    }

    @Test
    void testRejectedWashDoesNotConsumeSupplies() {
        controller = new InMemoryWashController(new WashSupplies(10, 20, 0));
        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO, WashStep.RINSE);

        boolean accepted = controller.submit(request);

        assertFalse(accepted, "Controller should reject a plan without enough total water");

        assertEquals(new WashSupplies(10, 20, 0), controller.getSupplies(),
                "Failed wash should restore all original supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(),
                "Failed wash should not be recorded");
    }

    @Test
    void testSubmitWithRepeatedSteps() {
        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO, WashStep.SHAMPOO);

        boolean accepted = controller.submit(request);

        assertTrue(accepted, "Controller should accept repeated steps with sufficient supplies");

        assertEquals(new WashSupplies(90, 60, 50), controller.getSupplies(),
                "Each occurrence of a step should consume its own supplies");

        assertEquals(List.of(request), controller.getAcceptedWashes(), "Accepted request should be recorded once");
    }

    @Test
    void testSubmitMultipleAcceptedRequests() {
        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO, WashStep.RINSE);

        boolean firstAccepted = controller.submit(request);
        boolean secondAccepted = controller.submit(request);

        assertTrue(firstAccepted, "First request should be accepted");
        assertTrue(secondAccepted, "Second request should be accepted");

        assertEquals(new WashSupplies(60, 60, 50), controller.getSupplies(),
                "Both accepted washes should consume supplies");

        assertEquals(List.of(request, request), controller.getAcceptedWashes(),
                "Repeated submissions should be recorded separately");
    }

    @Test
    void testSetOperationalRestoresAvailability() {
        controller.setOperational(false);
        controller.setOperational(true);

        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO);

        assertTrue(controller.submit(request),
                "Controller should accept requests after becoming operational");

        assertEquals(new WashSupplies(95, 80, 50), controller.getSupplies(),
                "Accepted request should consume the correct supplies");
    }

    @Test
    void testRefillWithValidSupplies() {
        WashSupplies additionalSupplies = new WashSupplies(20, 30, 40);

        controller.refill(additionalSupplies);

        assertEquals(new WashSupplies(120, 130, 90),
                controller.getSupplies(),
                "Refill should add the provided amounts to existing supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(),
                "Refill should not change wash history");
    }

    @Test
    void testRefillWithNullSupplies() {
        assertThrows(IllegalArgumentException.class, () -> controller.refill(null),
                "Refill should reject null supplies");

        assertEquals(new WashSupplies(100, 100, 50), controller.getSupplies(),
                "Invalid refill should not change supplies");
    }

    @Test
    void testAcceptedWashesPreserveOrder() {
        WashRequest firstRequest = createRequest("CB1234AB", WashStep.SHAMPOO);
        WashRequest secondRequest = createRequest("CB5678CD", WashStep.WAX);
        WashRequest thirdRequest = createRequest("CB9999EF", WashStep.PREWASH);

        controller.submit(firstRequest);
        controller.submit(secondRequest);
        controller.submit(thirdRequest);

        assertEquals(List.of(firstRequest, secondRequest, thirdRequest), controller.getAcceptedWashes(),
                "Accepted requests should preserve submission order");
    }

    @Test
    void testAcceptedWashesCannotBeModified() {
        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO);
        controller.submit(request);

        assertThrows(UnsupportedOperationException.class, () -> controller.getAcceptedWashes().add(request),
                "Accepted washes history should be unmodifiable");
    }

    @Test
    void testGetSuppliesReturnsSnapshot() {
        WashSupplies snapshot = controller.getSupplies();
        WashRequest request = createRequest("CB1234AB", WashStep.RINSE);

        controller.submit(request);

        assertEquals(new WashSupplies(100, 100, 50), snapshot,
                "Previously obtained supplies should remain unchanged");

        assertEquals(new WashSupplies(85, 100, 50), controller.getSupplies(),
                "Current supplies should reflect the accepted wash");
    }

    @Test
    void testSubmitWhenNotOperational() {
        controller.setOperational(false);

        WashRequest request = createRequest("CB1234AB", WashStep.SHAMPOO);

        assertThrows(WashUnavailableException.class, () -> controller.submit(request),
                "Controller should throw when not operational");

        assertEquals(new WashSupplies(100, 100, 50), controller.getSupplies(),
                "Unavailable controller should not consume supplies");

        assertTrue(controller.getAcceptedWashes().isEmpty(),
                "Unavailable controller should not record requests");
    }
}
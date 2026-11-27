package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashPlanTest {

    @Test
    void testConstructorWithValidArguments() {
        String packageName = "Basic";
        int priceCents = 600;
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        WashPlan plan = new WashPlan(packageName, priceCents, steps);

        assertEquals(packageName, plan.packageName(), "Package name should match the provided value");

        assertEquals(priceCents, plan.priceCents(), "Price should match the provided value");

        assertEquals(steps, plan.steps(), "Wash steps should match the provided list");
    }

    @Test
    void testConstructorWithNegativePrice() {
        int priceCents = -1;
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        assertThrows(IllegalArgumentException.class, () -> new WashPlan("Basic", priceCents, steps),
                "Constructor should reject a negative price");
    }

    @Test
    void testConstructorWithNullPackageName() {
        String packageName = null;
        int priceCents = 600;
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        assertThrows(IllegalArgumentException.class, () -> new WashPlan(packageName, priceCents, steps),
                "Constructor should reject a null package name");
    }

    @Test
    void testConstructorWithEmptyPackageName() {
        String packageName = "";
        int priceCents = 600;
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        assertThrows(IllegalArgumentException.class, () -> new WashPlan(packageName, priceCents, steps),
                "Constructor should reject an empty package name");
    }

    @Test
    void testConstructorWithBlankPackageName() {
        String packageName = "   ";
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        assertThrows(IllegalArgumentException.class,
                () -> new WashPlan(packageName, 600, steps),
                "Constructor should reject a blank package name");
    }

    @Test
    void testConstructorWithZeroPrice() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        assertThrows(IllegalArgumentException.class,
                () -> new WashPlan("Basic", 0, steps),
                "Constructor should reject a zero price");
    }

    @Test
    void testConstructorWithNullSteps() {
        assertThrows(IllegalArgumentException.class,
                () -> new WashPlan("Basic", 600, null),
                "Constructor should reject a null steps list");
    }

    @Test
    void testConstructorWithEmptySteps() {
        List<WashStep> steps = List.of();

        assertThrows(IllegalArgumentException.class, () -> new WashPlan("Basic", 600, steps),
                "Constructor should reject an empty steps list");
    }

    @Test
    void testConstructorWithNullStepInList() {
        List<WashStep> steps = Arrays.asList(WashStep.SHAMPOO, null);

        assertThrows(IllegalArgumentException.class, () -> new WashPlan("Basic", 600, steps),
                "Constructor should reject a list containing null steps");
    }

    @Test
    void testStepsPreserveOriginalOrder() {
        List<WashStep> steps = List.of(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE);

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertEquals(steps, plan.steps(), "Wash steps should preserve their original order");
    }

    @Test
    void testStepsAllowDuplicates() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE, WashStep.SHAMPOO);

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertEquals(steps, plan.steps(), "Wash steps should preserve duplicate occurrences");
    }

    @Test
    void testModifyingOriginalListDoesNotAffectPlan() {
        List<WashStep> expectedSteps = List.of(WashStep.SHAMPOO, WashStep.RINSE);
        List<WashStep> originalSteps = new ArrayList<>(expectedSteps);

        WashPlan plan = new WashPlan("Basic", 600, originalSteps);

        originalSteps.add(WashStep.DRY);

        assertEquals(expectedSteps, plan.steps(),
                "Modifying the original list should not affect the wash plan");
    }

    @Test
    void testStepsCannotBeModified() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.DRY),
                "Wash steps should be unmodifiable");
    }
}
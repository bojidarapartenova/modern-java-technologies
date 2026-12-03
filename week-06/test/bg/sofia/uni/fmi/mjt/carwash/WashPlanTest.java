package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WashPlanTest {
    @Test
    void testWashPlanWithNullPackageNameThrowsException() {
        List<WashStep> validSteps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(null, 100, validSteps));
    }

    @Test
    void testWashPlanWithBlankPackageNameThrowsException() {
        List<WashStep> validSteps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(" ", 100, validSteps));
    }

    @Test
    void testWashPlanWithNonPositivePriceCentsThrowsException() {
        List<WashStep> validSteps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        assertThrows(IllegalArgumentException.class, () -> new WashPlan("Basic", 0, validSteps));
    }


    @Test
    void testWashPlanWithNullStepsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 100, null));
    }

    @Test
    void testWashPlanWithEmptyStepsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 100, new ArrayList<>()));
    }

    @Test
    void testWashPlanWithNullStepThrowsException() {
        List<WashStep> invalidSteps = new ArrayList<>();
        invalidSteps.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 100, invalidSteps));
    }

    @Test
    void testWashPlanWithValidArgumentCreatesPlan() {
        List<WashStep> validSteps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        WashPlan plan = new WashPlan("Basic", 100, validSteps);

        assertEquals("Basic", plan.packageName());
        assertEquals(100, plan.priceCents());
        assertEquals(validSteps, plan.steps());
    }

    @Test
    void testWashPlanStepsAreUnmodifiable() {
        List<WashStep> validSteps = new ArrayList<>(List.of(WashStep.RINSE, WashStep.SHAMPOO));

        WashPlan plan = new WashPlan("Basic", 100, validSteps);

        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.DRY));
    }
}

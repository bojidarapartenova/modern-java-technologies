package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.PremiumWashPackage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PremiumWashPackageTest {
    private final PremiumWashPackage washPackage = new PremiumWashPackage();

    @Test
    void testCreatePlanWithNullVehicleThrows() {
        assertThrows(IllegalArgumentException.class, () -> washPackage.createPlan(null));
    }

    @Test
    void testCreatePlanWithVanThrows() {
        Vehicle vehicle = new Vehicle("123", VehicleType.VAN);
        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(vehicle));
    }

    @Test
    void testCreatePlanWithCarCreatesCorrectPlan() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertNotNull(plan);
        assertEquals("Premium", plan.packageName());
        assertEquals(1000, plan.priceCents());
        assertEquals(5, plan.steps().size());
    }

    @Test
    void testCreateWashPlanWithCarCreatesCorrectWashSteps() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertEquals(
            List.of(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.WAX, WashStep.DRY),
            plan.steps()
        );
    }
}

package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BasicWashPackageTest {
    private final BasicWashPackage washPackage = new BasicWashPackage();

    @Test
    void testCreateWashPlanWithNullVehicleThrows() {
        assertThrows(IllegalArgumentException.class, () -> washPackage.createPlan(null));
    }

    @Test
    void testCreateWashPlanWithVanThrows() {
        Vehicle vehicle = new Vehicle("123", VehicleType.VAN);
        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(vehicle));
    }

    @Test
    void testCreateWashPlanWithCarCreatesCorrectWashPlan() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertNotNull(plan);
        assertEquals("Basic", plan.packageName());
        assertEquals(600, plan.priceCents());
        assertEquals(2, plan.steps().size());
    }

    @Test
    void testCreateWashPlanWithCarCreatesCorrectWashSteps() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertEquals(
            List.of(WashStep.SHAMPOO, WashStep.RINSE),
            plan.steps()
        );
    }
}

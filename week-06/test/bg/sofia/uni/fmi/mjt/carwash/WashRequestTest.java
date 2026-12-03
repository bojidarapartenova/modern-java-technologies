package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WashRequestTest {
    @Test
    void testWashRequestWithNullVehicleThrowsException() {
        List<WashStep> steps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        WashPlan plan = new WashPlan("Basic", 100, steps);

        assertThrows(IllegalArgumentException.class, ()->new WashRequest(null, plan));
    }

    @Test
    void testWashRequestWithNullPlanThrowsException() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        assertThrows(IllegalArgumentException.class, ()->new WashRequest(vehicle, null));
    }

    @Test
    void testWashRequestWithValidArguments() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        List<WashStep> steps = List.of(WashStep.RINSE, WashStep.SHAMPOO);
        WashPlan plan = new WashPlan("Basic", 100, steps);

        WashRequest request = new WashRequest(vehicle, plan);

        assertEquals(vehicle, request.vehicle());
        assertEquals(plan, request.plan());
    }
}

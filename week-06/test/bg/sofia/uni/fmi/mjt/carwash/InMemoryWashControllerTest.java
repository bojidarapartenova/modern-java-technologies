package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.InMemoryWashController;
import bg.sofia.uni.fmi.mjt.carwash.controller.WashSupplies;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class InMemoryWashControllerTest {
    private InMemoryWashController controller = new InMemoryWashController(new WashSupplies(100, 1000, 1000));
    @Test
    void testInMemoryWashControllerWithNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryWashController(null));
    }

    @Test
    void testSubmitWithNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.submit(null));
    }

    @Test
    void testSubmitWhenNotOperationalThrows() {
        controller.setOperational(false);

        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertThrows(WashUnavailableException.class, () -> controller.submit(request));
    }

    @Test
    void testSubmitWorksAfterControllerBecomesOperationalAgain() {
        controller.setOperational(false);

        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertThrows(WashUnavailableException.class, () -> controller.submit(request));

        controller.setOperational(true);

        assertTrue(controller.submit(request));
        assertEquals(1, controller.getAcceptedWashes().size());
    }

    @Test
    void testSubmitWithSufficientSuppliesReturnsTrue() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertTrue(controller.submit(request));
    }

    @Test
    void testSubmitWithUnsufficientSuppliesReturnsFalse() {
        controller = new InMemoryWashController(new WashSupplies(0, 0, 0));

        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertFalse(controller.submit(request));
    }

    @Test
    void testSubmitWithUnsufficientSuppliesDoesNotConsumeAnySupplies() {
        controller = new InMemoryWashController(new WashSupplies(5, 1000, 1000));

        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        WashSupplies initialSupplies = controller.getSupplies();

        assertFalse(controller.submit(request));

        assertEquals(initialSupplies, controller.getSupplies());
        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    void testSubmitConsumesCorrectAmountOfSupplies() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertTrue(controller.submit(request));

        assertEquals(80, controller.getSupplies().waterLitres());
        assertEquals(980, controller.getSupplies().shampooMl());
        assertEquals(1000, controller.getSupplies().waxMl());
    }

    @Test
    void testSubmitAddsRequestToAcceptedWashes() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);
        WashPlan plan = new BasicWashPackage().createPlan(vehicle);
        WashRequest request = new WashRequest(vehicle, plan);

        assertTrue(controller.submit(request));

        assertEquals(1, controller.getAcceptedWashes().size());
        assertEquals(request, controller.getAcceptedWashes().get(0));
    }

    @Test
    void testRefillWithNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.refill(null));
    }

    @Test
    void testRefillIncreasesAdditionalSupplies() {
        controller.refill(new WashSupplies(10, 100, 200));

        assertEquals(110, controller.getSupplies().waterLitres());
        assertEquals(1100, controller.getSupplies().shampooMl());
        assertEquals(1200, controller.getSupplies().waxMl());
    }

    @Test
    void testGetAcceptedWashesReturnsImmutableList() {
        assertThrows(
            UnsupportedOperationException.class,
            () -> controller.getAcceptedWashes().add(mock(WashRequest.class))
        );
    }
}

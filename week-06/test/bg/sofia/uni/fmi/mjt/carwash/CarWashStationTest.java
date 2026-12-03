package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class CarWashStationTest {
    WashController controller = mock();
    Vehicle vehicle = mock();
    WashPackage washPackage = mock();
    CarWashStation station = new CarWashStation(1000, controller);

    @Test
    void testCarWashStationWithNegativeCentsThrows() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(-1, controller));
    }

    @Test
    void testCarWashStationWithNullControllerThrows() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(1, null));
    }

    @Test
    void testAddCreditWithNegativeCentsThrows() {
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(-1));
        assertEquals(1000, station.getCreditCents());
    }

    @Test
    void testAddCreditWithZeroCentsThrows() {
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(0));
        assertEquals(1000, station.getCreditCents());
    }


    @Test
    void testAddCreditAddsToTheBalance() {
        station.addCredit(40);
        assertEquals(1040, station.getCreditCents());
    }

    @Test
    void testAddCreditDoesNotChangeHistory() {
        station.addCredit(40);
        assertTrue(station.getAcceptedWashes().isEmpty());
        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWithNullVehicleThrows() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(null, washPackage));
    }

    @Test
    void testRequestWashWithNullWashPackageThrows() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(vehicle, null));
    }

    @Test
    void testRequestWashSuccessfullyChargesAndRecordsWash() {
        WashPlan plan = mock(WashPlan.class);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(plan.priceCents()).thenReturn(600);
        when(controller.submit(any(WashRequest.class))).thenReturn(true);

        assertTrue(station.requestWash(vehicle, washPackage));

        assertEquals(400, station.getCreditCents());
        assertEquals(1, station.getAcceptedWashes().size());

        verify(controller).submit(any(WashRequest.class));
    }

    @Test
    void testRequestWashWithNotEnoughBalance() {
        WashPlan plan = mock(WashPlan.class);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(plan.priceCents()).thenReturn(1200);

        assertFalse(station.requestWash(vehicle, washPackage));

        assertEquals(1000, station.getCreditCents());
        assertEquals(0, station.getAcceptedWashes().size());

        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWhenControllerRejectsReturnsFalse() {
        WashPlan plan = mock(WashPlan.class);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(plan.priceCents()).thenReturn(600);
        when(controller.submit(any(WashRequest.class))).thenReturn(false);

        assertFalse(station.requestWash(vehicle, washPackage));

        assertEquals(1000, station.getCreditCents());
        assertEquals(0, station.getAcceptedWashes().size());

        verify(controller).submit(any(WashRequest.class));
    }

    @Test
    void testRequestWashWhenControllerThrowsException() {
        WashPlan plan = mock(WashPlan.class);

        when(washPackage.createPlan(vehicle)).thenReturn(plan);
        when(plan.priceCents()).thenReturn(600);


        when(controller.submit(any(WashRequest.class)))
            .thenThrow(new WashUnavailableException("Wash unavailable"));

        assertThrows(WashUnavailableException.class, ()->station.requestWash(vehicle, washPackage));

        assertEquals(1000, station.getCreditCents());
        assertEquals(0, station.getAcceptedWashes().size());

        verify(controller).submit(any(WashRequest.class));
    }

    @Test
    void testRequestWashWithUnsupportedVehicleReturnsFalse() {
        when(washPackage.createPlan(vehicle)).thenThrow(new UnsupportedVehicleException("Unsupported vehicle"));

        assertFalse(station.requestWash(vehicle, washPackage));

        assertEquals(1000, station.getCreditCents());
        assertEquals(0, station.getAcceptedWashes().size());

        verifyNoInteractions(controller);
    }

    @Test
    void testGetAcceptedWashesReturnsImmutableList() {
        assertThrows(UnsupportedOperationException.class,
            () -> station.getAcceptedWashes().add(mock(WashRequest.class)));
    }
}
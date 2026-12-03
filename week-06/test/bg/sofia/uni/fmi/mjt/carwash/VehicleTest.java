package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class VehicleTest {
    @Test
    void testVehicleWithNullRegistrationNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new Vehicle(null, VehicleType.CAR));
    }

    @Test
    void testVehicleWithBlankRegistrationNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new Vehicle(" ", VehicleType.CAR));
    }

    @Test
    void testVehicleWithNullTypeThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new Vehicle("123", null));
    }

    @Test
    void testVehicleWithValidArguments() {
        Vehicle vehicle = new Vehicle("123", VehicleType.CAR);

        assertEquals("123", vehicle.registrationNumber());
        assertEquals(VehicleType.CAR, vehicle.type());
    }
}

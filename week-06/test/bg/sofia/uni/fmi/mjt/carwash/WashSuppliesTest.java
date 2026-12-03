package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashSupplies;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WashSuppliesTest {
    @Test
    void testWashSuppliesWithNegativeWaterThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new WashSupplies(-1, 100, 100));
    }

    @Test
    void testWashSuppliesWithNegativeShampooThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new WashSupplies(100, -1, 100));
    }

    @Test
    void testWashSuppliesWithNegativeWaxThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->new WashSupplies(100, 100, -1));
    }

    @Test
    void testWashSuppliesWithValidArguments() {
        WashSupplies supplies = new WashSupplies(50, 100, 150);

        assertEquals(50, supplies.waterLitres());
        assertEquals(100, supplies.shampooMl());
        assertEquals(150, supplies.waxMl());
    }
}

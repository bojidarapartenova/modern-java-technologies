
package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WashStepTest {

    @Test
    void testPrewashResourceAmounts() {
        assertEquals(10, WashStep.PREWASH.getWaterLitres());
        assertEquals(0, WashStep.PREWASH.getShampooMl());
        assertEquals(0, WashStep.PREWASH.getWaxMl());
    }

    @Test
    void testShampooResourceAmounts() {
        assertEquals(5, WashStep.SHAMPOO.getWaterLitres());
        assertEquals(20, WashStep.SHAMPOO.getShampooMl());
        assertEquals(0, WashStep.SHAMPOO.getWaxMl());
    }

    @Test
    void testRinseResourceAmounts() {
        assertEquals(15, WashStep.RINSE.getWaterLitres());
        assertEquals(0, WashStep.RINSE.getShampooMl());
        assertEquals(0, WashStep.RINSE.getWaxMl());
    }

    @Test
    void testWaxResourceAmounts() {
        assertEquals(0, WashStep.WAX.getWaterLitres());
        assertEquals(0, WashStep.WAX.getShampooMl());
        assertEquals(10, WashStep.WAX.getWaxMl());
    }

    @Test
    void testDryResourceAmounts() {
        assertEquals(0, WashStep.DRY.getWaterLitres());
        assertEquals(0, WashStep.DRY.getShampooMl());
        assertEquals(0, WashStep.DRY.getWaxMl());
    }
}

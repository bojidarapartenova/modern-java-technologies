package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsTest {
    @Test
    void testFleetStatisticsWithNegativeTotalModelsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(-1, Capability.CODING, Capability.AUDIO,
                "m1", 1));
    }

    @Test
    void testFleetStatisticsWithNullMostCommonCapabilityIsValid() {
        FleetStatistics fleetStatistics = new FleetStatistics(1, null,
            Capability.AUDIO, "m1", 1);

        assertNull(fleetStatistics.mostCommonCapability());
    }

    @Test
    void testFleetStatisticsWithNullMostDemandedCapabilityIsValid() {
        FleetStatistics fleetStatistics = new FleetStatistics(1, Capability.CODING,
            null, "m1", 1);

        assertNull(fleetStatistics.mostDemandedCapability());
    }

    @Test
    void testFleetStatisticsWithNullCheapestModelIdIsValid() {
        FleetStatistics fleetStatistics = new FleetStatistics(1, Capability.CODING,
            Capability.AUDIO, null, 1);

        assertNull(fleetStatistics.cheapestModelId());
    }

    @Test
    void testFleetStatisticsWithBlankCheapestModelIdThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(1, Capability.CODING,
                Capability.AUDIO, " ", 1));
    }

    @Test
    void testFleetStatisticsWithNegativeAverageContextWindowThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(1, Capability.CODING,
                Capability.AUDIO, "m1", -1));
    }

    @Test
    void testFleetStatisticsWithPositiveInfinityAverageContextWindowThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(1, Capability.CODING,
                Capability.AUDIO, "m1", Double.POSITIVE_INFINITY));
    }

    @Test
    void testFleetStatisticsWithNegativeInfinityAverageContextWindowThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(1, Capability.CODING,
                Capability.AUDIO, "m1", Double.NEGATIVE_INFINITY));
    }

    @Test
    void testFleetStatisticsWithNaNAverageContextWindowThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(1, Capability.CODING,
                Capability.AUDIO, "m1", Double.NaN));
    }

    @Test
    void testFleetStatisticsWithEmptyArgumentsIsValid() {
        FleetStatistics fleetStatistics = new FleetStatistics(0, null,
            null, null, 0);

        assertEquals(0, fleetStatistics.totalModels());
        assertNull(fleetStatistics.mostCommonCapability());
        assertNull(fleetStatistics.mostDemandedCapability());
        assertNull(fleetStatistics.cheapestModelId());
        assertEquals(0, fleetStatistics.averageContextWindow());
    }

    @Test
    void testFleetStatisticsWithValidArguments() {
        FleetStatistics fleetStatistics = new FleetStatistics(1, Capability.CODING,
            Capability.AUDIO, "m1", 1);

        assertEquals(1, fleetStatistics.totalModels());
        assertEquals(Capability.CODING, fleetStatistics.mostCommonCapability());
        assertEquals(Capability.AUDIO, fleetStatistics.mostDemandedCapability());
        assertEquals("m1", fleetStatistics.cheapestModelId());
        assertEquals(1, fleetStatistics.averageContextWindow());
    }
}

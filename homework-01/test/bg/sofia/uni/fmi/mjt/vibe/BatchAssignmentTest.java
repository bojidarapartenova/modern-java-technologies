package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BatchAssignmentTest {
    @Test
    void testBatchAssignmentWithNullPromptToModelThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(null, createValidUnassignedPromptIds(), 1));
    }

    @Test
    void testBatchAssignmentWithNullPromptToModelKeyThrowsException() {
        Map<String, String> invalidPromptToModel = createValidPromptToModel();
        invalidPromptToModel.put(null, "m3");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(invalidPromptToModel, createValidUnassignedPromptIds(), 1));
    }

    @Test
    void testBatchAssignmentWithBlankPromptToModelKeyThrowsException() {
        Map<String, String> invalidPromptToModel = createValidPromptToModel();
        invalidPromptToModel.put(" ", "m3");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(invalidPromptToModel, createValidUnassignedPromptIds(), 1));
    }

    @Test
    void testBatchAssignmentWithNullPromptToModelValueThrowsException() {
        Map<String, String> invalidPromptToModel = createValidPromptToModel();
        invalidPromptToModel.put("p3", null);

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(invalidPromptToModel, createValidUnassignedPromptIds(), 1));
    }

    @Test
    void testBatchAssignmentWithBlankPromptToModelValueThrowsException() {
        Map<String, String> invalidPromptToModel = createValidPromptToModel();
        invalidPromptToModel.put("p3", " ");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(invalidPromptToModel, createValidUnassignedPromptIds(), 1));
    }

    @Test
    void testBatchAssignmentWithNullUnassignedPromptIdsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), null, 1));
    }

    @Test
    void testBatchAssignmentWithUnassignedPromptIdsContainingNullThrowsException() {
        List<String> invalidUnassignedPromptIds = new ArrayList<>();
        invalidUnassignedPromptIds.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), invalidUnassignedPromptIds, 1));
    }

    @Test
    void testBatchAssignmentWithUnassignedPromptIdsContainingBlankThrowsException() {
        List<String> invalidUnassignedPromptIds = new ArrayList<>();
        invalidUnassignedPromptIds.add(" ");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), invalidUnassignedPromptIds, 1));
    }

    @Test
    void testBatchAssignmentWithNegativeTotalScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), createValidUnassignedPromptIds(), -1));
    }

    @Test
    void testBatchAssignmentWithPositiveInfinityTotalScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), createValidUnassignedPromptIds(),
                Double.POSITIVE_INFINITY));
    }

    @Test
    void testBatchAssignmentWithNegativeInfinityTotalScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), createValidUnassignedPromptIds(),
                Double.NEGATIVE_INFINITY));
    }

    @Test
    void testBatchAssignmentWithNaNTotalScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(createValidPromptToModel(), createValidUnassignedPromptIds(),
                Double.NaN));
    }

    @Test
    void testBatchAssignmentWithEmptyCollectionsAndZeroTotalScoreIsValid() {
        Map<String, String> emptyPromptToModel = new HashMap<>();
        List<String> emptyUnassignedPromptIds = new ArrayList<>();

        BatchAssignment batchAssignment = new BatchAssignment(emptyPromptToModel,
            emptyUnassignedPromptIds, 0);

        assertTrue(batchAssignment.promptToModel().isEmpty());
        assertTrue(batchAssignment.unassignedPromptIds().isEmpty());
        assertEquals(0, batchAssignment.totalScore());
    }

    @Test
    void testBatchAssignmentWithValidArguments() {
        BatchAssignment batchAssignment = new BatchAssignment(createValidPromptToModel(),
            createValidUnassignedPromptIds(), 1);

        assertEquals(createValidPromptToModel(), batchAssignment.promptToModel());
        assertEquals(createValidUnassignedPromptIds(), batchAssignment.unassignedPromptIds());
        assertEquals(1, batchAssignment.totalScore());
    }

    @Test
    void testBatchAssignmentMakesDefensiveCopyOfPromptToModel() {
        Map<String, String> promptToModel = createValidPromptToModel();

        BatchAssignment batchAssignment = new BatchAssignment(promptToModel,
            createValidUnassignedPromptIds(), 1);

        promptToModel.put("p3", "m3");

        assertEquals(2, batchAssignment.promptToModel().size());
    }

    @Test
    void testBatchAssignmentReturnsUnmodifiableMapPromptToModel() {
        BatchAssignment batchAssignment = new BatchAssignment(createValidPromptToModel(),
            createValidUnassignedPromptIds(), 1);

        Map<String, String> promptToModel = batchAssignment.promptToModel();

        assertThrows(UnsupportedOperationException.class,
            () -> promptToModel.put("p3", "m3"));
    }

    @Test
    void testBatchAssignmentMakesDefensiveCopyOfUnassignedPromptIds() {
        List<String> unassignedPromptIds = createValidUnassignedPromptIds();

        BatchAssignment batchAssignment = new BatchAssignment(createValidPromptToModel(),
            unassignedPromptIds, 1);

        unassignedPromptIds.add("p5");

        assertEquals(2, batchAssignment.unassignedPromptIds().size());
    }

    @Test
    void testBatchAssignmentReturnsUnmodifiableListOfUnassignedPromptIds() {
        BatchAssignment batchAssignment = new BatchAssignment(createValidPromptToModel(),
            createValidUnassignedPromptIds(), 1);

        List<String> unassignedPromptIds = batchAssignment.unassignedPromptIds();

        assertThrows(UnsupportedOperationException.class,
            () -> unassignedPromptIds.add("p5"));
    }

    private Map<String, String> createValidPromptToModel() {
        Map<String, String> promptToModel = new HashMap<>();
        promptToModel.put("p1", "m1");
        promptToModel.put("p2", "m2");

        return promptToModel;
    }

    private List<String> createValidUnassignedPromptIds() {
        List<String> unassignedPromptIds = new ArrayList<>();
        unassignedPromptIds.add("p3");
        unassignedPromptIds.add("p4");

        return unassignedPromptIds;
    }
}

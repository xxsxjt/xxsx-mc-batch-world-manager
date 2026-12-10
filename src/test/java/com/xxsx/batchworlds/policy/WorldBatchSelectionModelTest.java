package com.xxsx.batchworlds.policy;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class WorldBatchSelectionModelTest {

    @Test
    void ctrlToggleAndAnchorWorkCleanly() {
        WorldBatchSelectionModel model = new WorldBatchSelectionModel();
        assertTrue(model.isEmpty());

        assertTrue(model.toggle("world_a"));
        assertTrue(model.isSelected("world_a"));
        assertEquals("world_a", model.getAnchorId());
        assertEquals(1, model.count());

        assertTrue(model.toggle("world_c"));
        assertEquals(2, model.count());
        assertEquals("world_c", model.getAnchorId());

        assertFalse(model.toggle("world_a"));
        assertFalse(model.isSelected("world_a"));
        assertEquals(1, model.count());
    }

    @Test
    void shiftRangeSelectsForwardBackwardAndAdditive() {
        List<String> visible = List.of("w1", "w2", "w3", "w4", "w5");
        WorldBatchSelectionModel model = new WorldBatchSelectionModel();

        model.setAnchor("w2");
        model.selectRange(visible, "w4", false);
        assertEquals(List.of("w2", "w3", "w4"), model.getOrderedSelectedIds(visible));

        model.selectRange(visible, "w1", false);
        assertEquals(List.of("w1", "w2"), model.getOrderedSelectedIds(visible));

        model.toggle("w4");
        model.selectRange(visible, "w5", true);
        assertEquals(List.of("w1", "w2", "w4", "w5"), model.getOrderedSelectedIds(visible));
    }

    @Test
    void toggleSelectAllAndRetainExistingHandleReloadsAndFiltering() {
        List<String> visible = List.of("a", "b", "c");
        WorldBatchSelectionModel model = new WorldBatchSelectionModel();

        assertTrue(model.toggleSelectAll(visible));
        assertEquals(3, model.count());
        assertTrue(model.areAllVisibleSelected(visible));

        assertFalse(model.toggleSelectAll(visible));
        assertTrue(model.isEmpty());

        model.toggleSelectAll(visible);
        model.retainExisting(List.of("a", "c"));
        assertEquals(List.of("a", "c"), model.getOrderedSelectedIds(List.of("a", "c")));
    }
}

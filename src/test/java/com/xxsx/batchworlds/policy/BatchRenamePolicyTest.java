package com.xxsx.batchworlds.policy;

import static org.junit.jupiter.api.Assertions.*;

import com.xxsx.batchworlds.policy.BatchRenamePolicy.Mode;
import com.xxsx.batchworlds.policy.BatchRenamePolicy.RenameEntry;
import com.xxsx.batchworlds.policy.BatchRenamePolicy.WorldRef;
import java.util.List;
import org.junit.jupiter.api.Test;

class BatchRenamePolicyTest {

    private static final List<WorldRef> SAMPLE = List.of(
        new WorldRef("new_world", "New World", true),
        new WorldRef("new_world_1", "New World", true),
        new WorldRef("locked_save", "Locked World", false)
    );

    @Test
    void templateModeExpandsPlaceholdersAndRespectsEditableFlag() {
        List<RenameEntry> plan = BatchRenamePolicy.plan(SAMPLE, Mode.TEMPLATE, "测试档_{0n} ({name})", "", 1);
        assertEquals(3, plan.size());
        assertEquals("测试档_01 (New World)", plan.get(0).newName());
        assertEquals("测试档_02 (New World)", plan.get(1).newName());
        assertTrue(plan.get(0).willChange());
        assertTrue(plan.get(1).willChange());
        assertFalse(plan.get(2).willChange(), "Locked/non-editable world must not report willChange");
        assertEquals(2, BatchRenamePolicy.countChanges(plan));
    }

    @Test
    void affixAndReplaceModesTransformCleanly() {
        List<RenameEntry> affix = BatchRenamePolicy.plan(SAMPLE, Mode.AFFIX, "[26.1.2] ", " - 备份", 1);
        assertEquals("[26.1.2] New World - 备份", affix.get(0).newName());
        assertEquals(2, BatchRenamePolicy.countChanges(affix));

        List<RenameEntry> replace = BatchRenamePolicy.plan(SAMPLE, Mode.REPLACE, "New", "Survival", 1);
        assertEquals("Survival World", replace.get(0).newName());
        assertEquals("Survival World", replace.get(1).newName());
        assertEquals(2, BatchRenamePolicy.countChanges(replace));

        List<RenameEntry> noOp = BatchRenamePolicy.plan(SAMPLE, Mode.REPLACE, "", "Ignored", 1);
        assertEquals(0, BatchRenamePolicy.countChanges(noOp));
    }

    @Test
    void sanitizeClampsLengthAndStripsControlChars() {
        String longName = "A".repeat(100);
        assertEquals(BatchRenamePolicy.MAX_WORLD_NAME_LENGTH, BatchRenamePolicy.sanitizeName(longName, "fb").length());
        assertEquals("Clean Name", BatchRenamePolicy.sanitizeName("  Clean\nName\t ", "fb"));
        assertEquals("Fallback", BatchRenamePolicy.sanitizeName("   ", "Fallback"));
    }
}

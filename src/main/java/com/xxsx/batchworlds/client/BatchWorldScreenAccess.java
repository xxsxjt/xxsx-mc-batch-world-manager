package com.xxsx.batchworlds.client;

import com.xxsx.batchworlds.policy.WorldBatchSelectionModel;
import java.util.List;
import net.minecraft.world.level.storage.LevelSummary;

public interface BatchWorldScreenAccess {
    WorldBatchSelectionModel xxsx$getSelectionModel();
    List<String> xxsx$getVisibleLevelIds();
    List<LevelSummary> xxsx$getSelectedSummaries();
    void xxsx$syncBatchButtons();
    void xxsx$openBatchDeleteConfirm();
    void xxsx$openBatchRenameScreen();
    boolean xxsx$isSearchFocused();
}

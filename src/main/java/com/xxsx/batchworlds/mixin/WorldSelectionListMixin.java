package com.xxsx.batchworlds.mixin;

import com.xxsx.batchworlds.client.BatchWorldScreenAccess;
import com.xxsx.batchworlds.client.WorldSelectionListAccess;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldSelectionList.class)
public abstract class WorldSelectionListMixin implements WorldSelectionListAccess {

    @Shadow @Final private Screen screen;
    @Shadow @Nullable private List<LevelSummary> currentlyDisplayedLevels;

    @Override
    public List<LevelSummary> xxsx$getAllLoadedLevels() {
        return this.currentlyDisplayedLevels == null ? List.of() : this.currentlyDisplayedLevels;
    }

    @Inject(method = "fillLevels", at = @At("TAIL"))
    private void xxsx$onFillLevels(String filter, List<LevelSummary> levels, CallbackInfo ci) {
        if (this.screen instanceof BatchWorldScreenAccess access) {
            List<String> existingIds = levels.stream().map(LevelSummary::getLevelId).toList();
            access.xxsx$getSelectionModel().retainExisting(existingIds);
            access.xxsx$syncBatchButtons();
        }
    }
}

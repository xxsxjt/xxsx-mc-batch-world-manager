package com.xxsx.batchworlds.client;

import com.xxsx.batchworlds.BatchWorldManagerMod;
import com.xxsx.batchworlds.policy.BatchRenamePolicy;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;

public final class BatchWorldOperations {
    public record OperationReport(int succeeded, int skipped) {}

    private BatchWorldOperations() {}

    public static OperationReport deleteWorlds(Minecraft minecraft, List<LevelSummary> targets) {
        int deleted = 0;
        int skipped = 0;
        LevelStorageSource storage = minecraft.getLevelSource();
        for (LevelSummary summary : targets) {
            if (!summary.canDelete() || summary.isLocked()) {
                skipped++;
                continue;
            }
            try (LevelStorageSource.LevelStorageAccess access = storage.createAccess(summary.getLevelId())) {
                access.deleteLevel();
                deleted++;
            } catch (IOException ex) {
                BatchWorldManagerMod.LOGGER.error("Failed to delete world '{}'", summary.getLevelId(), ex);
                SystemToast.onWorldDeleteFailure(minecraft, summary.getLevelId());
                skipped++;
            }
        }
        SystemToast.add(
            minecraft.getToastManager(),
            SystemToast.SystemToastId.WORLD_BACKUP,
            Component.translatable("gui.xxsx_batch_worlds.toast.deleted_title"),
            Component.translatable("gui.xxsx_batch_worlds.toast.deleted_body", deleted, skipped)
        );
        return new OperationReport(deleted, skipped);
    }

    public static OperationReport applyRenamePlan(Minecraft minecraft, List<BatchRenamePolicy.RenameEntry> plan) {
        int renamed = 0;
        int skipped = 0;
        LevelStorageSource storage = minecraft.getLevelSource();
        for (BatchRenamePolicy.RenameEntry entry : plan) {
            if (!entry.willChange()) {
                skipped++;
                continue;
            }
            try (LevelStorageSource.LevelStorageAccess access = storage.createAccess(entry.levelId())) {
                access.renameLevel(entry.newName());
                renamed++;
            } catch (IOException ex) {
                BatchWorldManagerMod.LOGGER.error("Failed to rename world '{}'", entry.levelId(), ex);
                SystemToast.onWorldAccessFailure(minecraft, entry.levelId());
                skipped++;
            }
        }
        SystemToast.add(
            minecraft.getToastManager(),
            SystemToast.SystemToastId.WORLD_BACKUP,
            Component.translatable("gui.xxsx_batch_worlds.toast.renamed_title"),
            Component.translatable("gui.xxsx_batch_worlds.toast.renamed_body", renamed, skipped)
        );
        return new OperationReport(renamed, skipped);
    }
}

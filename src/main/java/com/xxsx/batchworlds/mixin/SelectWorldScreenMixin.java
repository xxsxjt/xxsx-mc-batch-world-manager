package com.xxsx.batchworlds.mixin;

import com.xxsx.batchworlds.client.BatchRenameWorldsScreen;
import com.xxsx.batchworlds.client.BatchWorldOperations;
import com.xxsx.batchworlds.client.BatchWorldScreenAccess;
import com.xxsx.batchworlds.client.WorldSelectionListAccess;
import com.xxsx.batchworlds.policy.WorldBatchSelectionModel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectWorldScreen.class)
public abstract class SelectWorldScreenMixin extends Screen implements BatchWorldScreenAccess {

    @Shadow protected EditBox searchBox;
    @Shadow private WorldSelectionList list;

    @Unique private final WorldBatchSelectionModel xxsx$selection = new WorldBatchSelectionModel();
    @Unique private Button xxsx$selectAllButton;
    @Unique private Button xxsx$batchRenameButton;
    @Unique private Button xxsx$batchDeleteButton;

    protected SelectWorldScreenMixin(Component title) {
        super(title);
    }

    @Override
    public WorldBatchSelectionModel xxsx$getSelectionModel() {
        return this.xxsx$selection;
    }

    @Override
    public boolean xxsx$isSearchFocused() {
        return this.searchBox != null && this.searchBox.isFocused();
    }

    @Override
    public List<String> xxsx$getVisibleLevelIds() {
        List<String> ids = new ArrayList<>();
        if (this.list != null) {
            for (WorldSelectionList.Entry entry : this.list.children()) {
                if (entry instanceof WorldSelectionList.WorldListEntry worldEntry) {
                    ids.add(worldEntry.getLevelSummary().getLevelId());
                }
            }
        }
        return ids;
    }

    @Override
    public List<LevelSummary> xxsx$getSelectedSummaries() {
        Map<String, LevelSummary> byId = new LinkedHashMap<>();
        List<String> visibleIds = new ArrayList<>();
        if (this.list != null) {
            if (this.list instanceof WorldSelectionListAccess listAccess) {
                for (LevelSummary summary : listAccess.xxsx$getAllLoadedLevels()) {
                    byId.put(summary.getLevelId(), summary);
                }
            }
            for (WorldSelectionList.Entry entry : this.list.children()) {
                if (entry instanceof WorldSelectionList.WorldListEntry worldEntry) {
                    LevelSummary summary = worldEntry.getLevelSummary();
                    byId.put(summary.getLevelId(), summary);
                    visibleIds.add(summary.getLevelId());
                }
            }
        }
        List<LevelSummary> selected = new ArrayList<>();
        for (String id : this.xxsx$selection.getOrderedSelectedIds(visibleIds)) {
            LevelSummary summary = byId.get(id);
            if (summary != null) {
                selected.add(summary);
            }
        }
        return selected;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void xxsx$initBatchToolbar(CallbackInfo ci) {
        this.xxsx$selectAllButton = Button.builder(
            Component.translatable("gui.xxsx_batch_worlds.select_all"),
            btn -> {
                this.xxsx$selection.toggleSelectAll(xxsx$getVisibleLevelIds());
                xxsx$syncBatchButtons();
            }
        ).bounds(0, 0, 68, 20).build();

        this.xxsx$batchRenameButton = Button.builder(
            Component.translatable("gui.xxsx_batch_worlds.batch_rename"),
            btn -> xxsx$openBatchRenameScreen()
        ).bounds(0, 0, 74, 20).build();

        this.xxsx$batchDeleteButton = Button.builder(
            Component.translatable("gui.xxsx_batch_worlds.batch_delete_idle"),
            btn -> xxsx$openBatchDeleteConfirm()
        ).bounds(0, 0, 78, 20).build();

        this.addRenderableWidget(this.xxsx$selectAllButton);
        this.addRenderableWidget(this.xxsx$batchRenameButton);
        this.addRenderableWidget(this.xxsx$batchDeleteButton);

        xxsx$layoutBatchButtons();
        xxsx$syncBatchButtons();
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void xxsx$onReposition(CallbackInfo ci) {
        xxsx$layoutBatchButtons();
    }

    @Inject(method = "updateButtonStatus", at = @At("TAIL"))
    private void xxsx$onUpdateButtonStatus(LevelSummary summary, CallbackInfo ci) {
        xxsx$syncBatchButtons();
    }

    @Unique
    private void xxsx$layoutBatchButtons() {
        if (this.searchBox == null || this.xxsx$selectAllButton == null) {
            return;
        }
        int barY = this.searchBox.getY();
        int searchX = this.searchBox.getX();
        int searchW = this.searchBox.getWidth();
        int gap = 4;

        int leftAvail = searchX - gap - 6;
        int rightStart = searchX + searchW + gap;
        int rightAvail = this.width - rightStart - 6;

        if (leftAvail >= 60 && rightAvail >= 136) {
            int selW = Math.min(74, leftAvail);
            int renW = Math.min(78, (rightAvail - gap) / 2);
            int delW = Math.min(82, rightAvail - renW - gap);
            this.xxsx$selectAllButton.setPosition(searchX - gap - selW, barY);
            this.xxsx$selectAllButton.setWidth(selW);

            this.xxsx$batchRenameButton.setPosition(rightStart, barY);
            this.xxsx$batchRenameButton.setWidth(renW);

            this.xxsx$batchDeleteButton.setPosition(rightStart + renW + gap, barY);
            this.xxsx$batchDeleteButton.setWidth(delW);
        } else {
            int totalW = Math.max(240, this.width - 16);
            int selW = 54;
            int renW = 64;
            int delW = 64;
            int compactSearchW = Math.max(80, totalW - selW - renW - delW - gap * 3);
            int startX = (this.width - (selW + compactSearchW + renW + delW + gap * 3)) / 2;

            this.xxsx$selectAllButton.setPosition(startX, barY);
            this.xxsx$selectAllButton.setWidth(selW);

            this.searchBox.setX(startX + selW + gap);
            this.searchBox.setWidth(compactSearchW);

            int afterSearch = this.searchBox.getX() + compactSearchW + gap;
            this.xxsx$batchRenameButton.setPosition(afterSearch, barY);
            this.xxsx$batchRenameButton.setWidth(renW);

            this.xxsx$batchDeleteButton.setPosition(afterSearch + renW + gap, barY);
            this.xxsx$batchDeleteButton.setWidth(delW);
        }
    }

    @Override
    public void xxsx$syncBatchButtons() {
        if (this.xxsx$selectAllButton == null) {
            return;
        }
        List<String> visible = xxsx$getVisibleLevelIds();
        int count = this.xxsx$selection.count();
        boolean hasVisible = !visible.isEmpty();

        this.xxsx$selectAllButton.active = hasVisible || count > 0;
        if (count > 0 && this.xxsx$selection.areAllVisibleSelected(visible)) {
            this.xxsx$selectAllButton.setMessage(Component.translatable("gui.xxsx_batch_worlds.clear_selection", count));
        } else {
            this.xxsx$selectAllButton.setMessage(Component.translatable("gui.xxsx_batch_worlds.select_all"));
        }

        this.xxsx$batchRenameButton.active = count > 0;
        this.xxsx$batchDeleteButton.active = count > 0;
        if (count > 0) {
            this.xxsx$batchDeleteButton.setMessage(
                Component.translatable("gui.xxsx_batch_worlds.batch_delete", count).withStyle(ChatFormatting.RED));
        } else {
            this.xxsx$batchDeleteButton.setMessage(Component.translatable("gui.xxsx_batch_worlds.batch_delete_idle"));
        }
    }

    @Override
    public void xxsx$openBatchDeleteConfirm() {
        List<LevelSummary> selected = xxsx$getSelectedSummaries();
        if (selected.isEmpty() || this.minecraft == null) {
            return;
        }
        StringBuilder preview = new StringBuilder();
        int limit = Math.min(5, selected.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                preview.append(", ");
            }
            preview.append("'").append(selected.get(i).getLevelName()).append("'");
        }
        if (selected.size() > limit) {
            preview.append(" ")
                .append(Component.translatable("gui.xxsx_batch_worlds.delete_confirm.more", selected.size() - limit).getString());
        }

        SelectWorldScreen self = (SelectWorldScreen) (Object) this;
        this.minecraft.setScreen(new ConfirmScreen(
            confirmed -> {
                if (confirmed) {
                    BatchWorldOperations.deleteWorlds(this.minecraft, selected);
                    this.xxsx$selection.clear();
                    if (this.list != null) {
                        this.list.reloadWorldList();
                    }
                }
                this.minecraft.setScreen(self);
                xxsx$syncBatchButtons();
            },
            Component.translatable("gui.xxsx_batch_worlds.delete_confirm.title", selected.size()),
            Component.translatable("gui.xxsx_batch_worlds.delete_confirm.body", preview.toString()),
            Component.translatable("gui.xxsx_batch_worlds.delete_confirm.yes", selected.size()),
            CommonComponents.GUI_CANCEL
        ));
    }

    @Override
    public void xxsx$openBatchRenameScreen() {
        List<LevelSummary> selected = xxsx$getSelectedSummaries();
        if (selected.isEmpty() || this.minecraft == null) {
            return;
        }
        SelectWorldScreen self = (SelectWorldScreen) (Object) this;
        this.minecraft.setScreen(new BatchRenameWorldsScreen(self, selected, () -> {
            if (this.list != null) {
                this.list.reloadWorldList();
            }
            xxsx$syncBatchButtons();
        }));
    }
}

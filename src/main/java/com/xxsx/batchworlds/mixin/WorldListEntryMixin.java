package com.xxsx.batchworlds.mixin;

import com.xxsx.batchworlds.client.BatchWorldScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldSelectionList.WorldListEntry.class)
public abstract class WorldListEntryMixin extends WorldSelectionList.Entry {

    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private Screen screen;
    @Shadow @Final private LevelSummary summary;

    @Unique private static final int CHECKBOX_SIZE = 12;

    @Unique
    private int xxsx$checkboxX() {
        return this.getContentRight() - CHECKBOX_SIZE - 4;
    }

    @Unique
    private int xxsx$checkboxY() {
        return this.getContentYMiddle() - (CHECKBOX_SIZE / 2);
    }

    @Unique
    private boolean xxsx$isOverCheckbox(double mouseX, double mouseY) {
        int cx = xxsx$checkboxX();
        int cy = xxsx$checkboxY();
        return mouseX >= cx - 3 && mouseX <= cx + CHECKBOX_SIZE + 3
            && mouseY >= cy - 3 && mouseY <= cy + CHECKBOX_SIZE + 3;
    }

    @Inject(method = "extractContent", at = @At("TAIL"))
    private void xxsx$renderCheckboxAndHighlight(
        GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean isHovering, float partialTick, CallbackInfo ci
    ) {
        if (!(this.screen instanceof SelectWorldScreen) || !(this.screen instanceof BatchWorldScreenAccess access)) {
            return;
        }
        String levelId = this.summary.getLevelId();
        boolean checked = access.xxsx$getSelectionModel().isSelected(levelId);

        int x0 = this.getContentX();
        int y0 = this.getContentY();
        int w = this.getContentWidth();
        int h = this.getContentHeight();

        if (checked) {
            graphics.fill(x0 - 2, y0 - 1, x0 + w + 2, y0 + h + 1, 0x333B82F6);
            graphics.outline(x0 - 2, y0 - 1, w + 4, h + 2, 0xCC60A5FA);
        }

        int cx = xxsx$checkboxX();
        int cy = xxsx$checkboxY();
        boolean hoveredCb = xxsx$isOverCheckbox(mouseX, mouseY);

        int bg = checked ? 0xE62563EB : (hoveredCb ? 0xCC334155 : 0xAA1E293B);
        int border = checked ? 0xFF93C5FD : (hoveredCb ? 0xFFE2E8F0 : 0xFF94A3B8);
        graphics.fill(cx, cy, cx + CHECKBOX_SIZE, cy + CHECKBOX_SIZE, bg);
        graphics.outline(cx, cy, CHECKBOX_SIZE, CHECKBOX_SIZE, border);

        if (checked) {
            graphics.fill(cx + 2, cy + 6, cx + 4, cy + 8, 0xFFFFFFFF);
            graphics.fill(cx + 4, cy + 8, cx + 6, cy + 10, 0xFFFFFFFF);
            graphics.fill(cx + 5, cy + 7, cx + 7, cy + 9, 0xFFFFFFFF);
            graphics.fill(cx + 6, cy + 5, cx + 8, cy + 7, 0xFFFFFFFF);
            graphics.fill(cx + 7, cy + 4, cx + 9, cy + 6, 0xFFFFFFFF);
            graphics.fill(cx + 8, cy + 3, cx + 10, cy + 5, 0xFFFFFFFF);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void xxsx$handleBatchMouseClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != 0) {
            return;
        }
        if (!(this.screen instanceof SelectWorldScreen) || !(this.screen instanceof BatchWorldScreenAccess access)) {
            return;
        }

        String levelId = this.summary.getLevelId();
        boolean overCheckbox = xxsx$isOverCheckbox(event.x(), event.y());
        boolean ctrl = event.hasControlDown();
        boolean shift = event.hasShiftDown();

        if (overCheckbox) {
            access.xxsx$getSelectionModel().toggle(levelId);
            access.xxsx$syncBatchButtons();
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            cir.setReturnValue(true);
            return;
        }

        if (shift) {
            access.xxsx$getSelectionModel().selectRange(access.xxsx$getVisibleLevelIds(), levelId, ctrl);
            access.xxsx$syncBatchButtons();
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            cir.setReturnValue(true);
            return;
        }

        if (ctrl) {
            access.xxsx$getSelectionModel().toggle(levelId);
            access.xxsx$syncBatchButtons();
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            cir.setReturnValue(true);
            return;
        }

        access.xxsx$getSelectionModel().setAnchor(levelId);
    }
}

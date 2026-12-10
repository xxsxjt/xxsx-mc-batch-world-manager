package com.xxsx.batchworlds;

import com.xxsx.batchworlds.client.BatchWorldScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

public final class BatchWorldKeyHandler {
    private BatchWorldKeyHandler() {}

    public static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof SelectWorldScreen screen)) {
            return;
        }
        if (!(screen instanceof BatchWorldScreenAccess access)) {
            return;
        }
        if (access.xxsx$isSearchFocused()) {
            return;
        }

        var keyEvent = event.getKeyEvent();
        if (keyEvent.isSelectAll()) {
            access.xxsx$getSelectionModel().toggleSelectAll(access.xxsx$getVisibleLevelIds());
            access.xxsx$syncBatchButtons();
            event.setCanceled(true);
            return;
        }

        if (keyEvent.key() == GLFW.GLFW_KEY_DELETE && !access.xxsx$getSelectionModel().isEmpty()) {
            access.xxsx$openBatchDeleteConfirm();
            event.setCanceled(true);
            return;
        }

        if (keyEvent.key() == GLFW.GLFW_KEY_ESCAPE && !access.xxsx$getSelectionModel().isEmpty()) {
            access.xxsx$getSelectionModel().clear();
            access.xxsx$syncBatchButtons();
            event.setCanceled(true);
        }
    }

    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof SelectWorldScreen screen)) {
            return;
        }
        if (!(screen instanceof BatchWorldScreenAccess access)) {
            return;
        }
        int count = access.xxsx$getSelectionModel().count();
        if (count <= 0) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        Component hint = Component.translatable("gui.xxsx_batch_worlds.hint", count);
        int textW = font.width(hint);
        int titleRight = (screen.width / 2) + (font.width(screen.getTitle()) / 2) + 12;
        if (screen.width - titleRight >= textW + 14) {
            int hx = screen.width - textW - 10;
            int hy = 6;
            graphics.fill(hx - 4, hy - 1, hx + textW + 4, hy + 9, 0xCC0F172A);
            graphics.outline(hx - 4, hy - 1, textW + 8, 10, 0xCC3B82F6);
            graphics.text(font, hint, hx, hy, 0xFF93C5FD, false);
        } else {
            Component shortBadge = Component.literal("[" + count + "]");
            int sw = font.width(shortBadge);
            int hx = screen.width - sw - 8;
            int hy = 6;
            graphics.fill(hx - 3, hy - 1, hx + sw + 3, hy + 9, 0xCC0F172A);
            graphics.text(font, shortBadge, hx, hy, 0xFF93C5FD, false);
        }
    }
}

package com.xxsx.batchworlds.client;

import com.xxsx.batchworlds.policy.BatchRenamePolicy;
import com.xxsx.batchworlds.policy.BatchRenamePolicy.Mode;
import com.xxsx.batchworlds.policy.BatchRenamePolicy.RenameEntry;
import com.xxsx.batchworlds.policy.BatchRenamePolicy.WorldRef;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

public final class BatchRenameWorldsScreen extends Screen {
    private static final int MAX_PREVIEW_ROWS = 6;

    private final Screen parent;
    private final List<WorldRef> targets;
    private final Runnable onApplied;

    private Mode mode = Mode.TEMPLATE;
    private String primaryText = "{name}_{0n}";
    private String secondaryText = "";
    private String startIndexText = "1";

    private Button modeButton;
    private EditBox primaryBox;
    private EditBox secondaryBox;
    private EditBox startIndexBox;
    private Button applyButton;

    private List<RenameEntry> currentPlan = List.of();

    public BatchRenameWorldsScreen(Screen parent, List<LevelSummary> summaries, Runnable onApplied) {
        super(Component.translatable("gui.xxsx_batch_worlds.rename.title", summaries.size()));
        this.parent = parent;
        this.targets = summaries.stream()
            .map(s -> new WorldRef(s.getLevelId(), s.getLevelName(), s.canEdit() && !s.isLocked()))
            .toList();
        this.onApplied = onApplied;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(360, this.width - 32);
        int left = (this.width - panelWidth) / 2;
        int top = 36;

        this.modeButton = Button.builder(modeLabel(this.mode), btn -> {
            this.mode = this.mode.next();
            if (this.mode == Mode.TEMPLATE && this.primaryText.isEmpty()) {
                this.primaryText = "{name}_{0n}";
            } else if ((this.mode == Mode.AFFIX || this.mode == Mode.REPLACE) && "{name}_{0n}".equals(this.primaryText)) {
                this.primaryText = "";
            }
            this.rebuildWidgets();
        }).bounds(left, top, panelWidth, 20).build();
        this.addRenderableWidget(this.modeButton);

        int inputY = top + 36;
        if (this.mode == Mode.TEMPLATE) {
            int startW = 64;
            int mainW = panelWidth - startW - 8;
            this.primaryBox = new EditBox(this.font, left, inputY, mainW, 20,
                Component.translatable("gui.xxsx_batch_worlds.rename.label.template"));
            this.primaryBox.setMaxLength(64);
            this.primaryBox.setValue(this.primaryText);
            this.primaryBox.setResponder(v -> {
                this.primaryText = v;
                refreshPlan();
            });
            this.addRenderableWidget(this.primaryBox);

            this.startIndexBox = new EditBox(this.font, left + mainW + 8, inputY, startW, 20,
                Component.translatable("gui.xxsx_batch_worlds.rename.start_index"));
            this.startIndexBox.setMaxLength(5);
            this.startIndexBox.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
            this.startIndexBox.setValue(this.startIndexText);
            this.startIndexBox.setResponder(v -> {
                this.startIndexText = v;
                refreshPlan();
            });
            this.addRenderableWidget(this.startIndexBox);
            this.secondaryBox = null;
        } else {
            int half = (panelWidth - 8) / 2;
            Component firstLabel = this.mode == Mode.AFFIX
                ? Component.translatable("gui.xxsx_batch_worlds.rename.label.prefix")
                : Component.translatable("gui.xxsx_batch_worlds.rename.label.find");
            Component secondLabel = this.mode == Mode.AFFIX
                ? Component.translatable("gui.xxsx_batch_worlds.rename.label.suffix")
                : Component.translatable("gui.xxsx_batch_worlds.rename.label.replace");

            this.primaryBox = new EditBox(this.font, left, inputY, half, 20, firstLabel);
            this.primaryBox.setMaxLength(64);
            this.primaryBox.setValue(this.primaryText);
            this.primaryBox.setResponder(v -> {
                this.primaryText = v;
                refreshPlan();
            });
            this.addRenderableWidget(this.primaryBox);

            this.secondaryBox = new EditBox(this.font, left + half + 8, inputY, panelWidth - half - 8, 20, secondLabel);
            this.secondaryBox.setMaxLength(64);
            this.secondaryBox.setValue(this.secondaryText);
            this.secondaryBox.setResponder(v -> {
                this.secondaryText = v;
                refreshPlan();
            });
            this.addRenderableWidget(this.secondaryBox);
            this.startIndexBox = null;
        }

        int btnY = this.height - 32;
        int btnW = (panelWidth - 8) / 2;
        this.applyButton = Button.builder(
            Component.translatable("gui.xxsx_batch_worlds.rename.apply", 0),
            btn -> {
                if (this.minecraft != null) {
                    BatchWorldOperations.applyRenamePlan(this.minecraft, this.currentPlan);
                    this.minecraft.setScreen(this.parent);
                    if (this.onApplied != null) {
                        this.onApplied.run();
                    }
                }
            }
        ).bounds(left, btnY, btnW, 20).build();
        this.addRenderableWidget(this.applyButton);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> this.onClose())
            .bounds(left + btnW + 8, btnY, panelWidth - btnW - 8, 20)
            .build());

        this.setInitialFocus(this.primaryBox);
        refreshPlan();
    }

    private void refreshPlan() {
        int startIdx = 1;
        if (this.startIndexText != null && !this.startIndexText.isBlank()) {
            try {
                startIdx = Integer.parseInt(this.startIndexText);
            } catch (NumberFormatException ignored) {
                startIdx = 1;
            }
        }
        this.currentPlan = BatchRenamePolicy.plan(
            this.targets, this.mode, this.primaryText, this.secondaryText, startIdx);
        int changes = BatchRenamePolicy.countChanges(this.currentPlan);
        if (this.applyButton != null) {
            this.applyButton.setMessage(Component.translatable("gui.xxsx_batch_worlds.rename.apply", changes));
            this.applyButton.active = changes > 0;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int panelWidth = Math.min(360, this.width - 32);
        int left = (this.width - panelWidth) / 2;

        int titleX = (this.width - this.font.width(this.title)) / 2;
        graphics.text(this.font, this.title, titleX, 16, 0xFFFFFFFF);

        int labelY = 61;
        if (this.mode == Mode.TEMPLATE) {
            graphics.text(this.font, Component.translatable("gui.xxsx_batch_worlds.rename.label.template"),
                left, labelY, 0xFFB8C0CC);
            if (this.startIndexBox != null) {
                graphics.text(this.font, Component.translatable("gui.xxsx_batch_worlds.rename.start_index"),
                    this.startIndexBox.getX(), labelY, 0xFFB8C0CC);
            }
        } else {
            Component firstLabel = this.mode == Mode.AFFIX
                ? Component.translatable("gui.xxsx_batch_worlds.rename.label.prefix")
                : Component.translatable("gui.xxsx_batch_worlds.rename.label.find");
            Component secondLabel = this.mode == Mode.AFFIX
                ? Component.translatable("gui.xxsx_batch_worlds.rename.label.suffix")
                : Component.translatable("gui.xxsx_batch_worlds.rename.label.replace");
            graphics.text(this.font, firstLabel, left, labelY, 0xFFB8C0CC);
            if (this.secondaryBox != null) {
                graphics.text(this.font, secondLabel, this.secondaryBox.getX(), labelY, 0xFFB8C0CC);
            }
        }

        int previewTop = 102;
        int previewBottom = Math.max(previewTop + 40, this.height - 42);
        graphics.fill(left, previewTop, left + panelWidth, previewBottom, 0x9910141A);
        graphics.outline(left, previewTop, panelWidth, previewBottom - previewTop, 0xAA4D5A6E);

        graphics.text(this.font, Component.translatable("gui.xxsx_batch_worlds.rename.preview"),
            left + 8, previewTop + 7, 0xFFE2E8F0);

        int changes = BatchRenamePolicy.countChanges(this.currentPlan);
        int y = previewTop + 22;
        int maxRows = Math.min(MAX_PREVIEW_ROWS, Math.max(1, (previewBottom - y - 14) / 13));
        if (changes == 0) {
            graphics.text(this.font, Component.translatable("gui.xxsx_batch_worlds.rename.no_changes"),
                left + 8, y, 0xFF94A3B8);
        } else {
            int shown = Math.min(maxRows, this.currentPlan.size());
            for (int i = 0; i < shown; i++) {
                RenameEntry entry = this.currentPlan.get(i);
                String line = entry.oldName() + "  ->  " + entry.newName();
                String trimmed = this.font.plainSubstrByWidth(line, panelWidth - 16);
                int color = entry.willChange() ? 0xFF86EFAC : 0xFF94A3B8;
                graphics.text(this.font, trimmed, left + 8, y, color);
                y += 13;
            }
            if (this.currentPlan.size() > shown) {
                graphics.text(this.font,
                    Component.translatable("gui.xxsx_batch_worlds.rename.preview_more", this.currentPlan.size() - shown),
                    left + 8, y, 0xFF94A3B8);
            }
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static Component modeLabel(Mode m) {
        return switch (m) {
            case TEMPLATE -> Component.translatable("gui.xxsx_batch_worlds.rename.mode.template");
            case AFFIX -> Component.translatable("gui.xxsx_batch_worlds.rename.mode.affix");
            case REPLACE -> Component.translatable("gui.xxsx_batch_worlds.rename.mode.replace");
        };
    }
}

package com.xxsx.batchworlds.policy;

import java.util.ArrayList;
import java.util.List;

public final class BatchRenamePolicy {
    public static final int MAX_WORLD_NAME_LENGTH = 64;

    public enum Mode {
        TEMPLATE,
        AFFIX,
        REPLACE;

        public Mode next() {
            Mode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public record WorldRef(String levelId, String currentName, boolean editable) {}

    public record RenameEntry(String levelId, String oldName, String newName, boolean editable) {
        public boolean willChange() {
            return editable && !newName.isBlank() && !newName.equals(oldName);
        }
    }

    private BatchRenamePolicy() {}

    public static List<RenameEntry> plan(
        List<WorldRef> worlds,
        Mode mode,
        String primaryInput,
        String secondaryInput,
        int startIndex
    ) {
        if (worlds == null || worlds.isEmpty()) {
            return List.of();
        }
        String p1 = primaryInput == null ? "" : primaryInput;
        String p2 = secondaryInput == null ? "" : secondaryInput;
        int safeStart = Math.max(0, startIndex);
        int totalDigits = Math.max(2, Integer.toString(safeStart + worlds.size() - 1).length());
        String zeroPadFormat = "%0" + totalDigits + "d";

        List<RenameEntry> plan = new ArrayList<>(worlds.size());
        for (int i = 0; i < worlds.size(); i++) {
            WorldRef w = worlds.get(i);
            String oldName = w.currentName() == null ? "" : w.currentName();
            String rawTarget;
            switch (mode) {
                case TEMPLATE -> {
                    if (p1.isBlank()) {
                        rawTarget = oldName;
                    } else {
                        int num = safeStart + i;
                        String padded = String.format(zeroPadFormat, num);
                        rawTarget = p1
                            .replace("{name}", oldName)
                            .replace("{id}", w.levelId() == null ? "" : w.levelId())
                            .replace("{0n}", padded)
                            .replace("{n}", Integer.toString(num));
                    }
                }
                case AFFIX -> rawTarget = p1 + oldName + p2;
                case REPLACE -> rawTarget = p1.isEmpty() ? oldName : oldName.replace(p1, p2);
                default -> rawTarget = oldName;
            }
            String sanitized = sanitizeName(rawTarget, oldName);
            plan.add(new RenameEntry(w.levelId(), oldName, sanitized, w.editable()));
        }
        return List.copyOf(plan);
    }

    public static String sanitizeName(String candidate, String fallback) {
        if (candidate == null) {
            return fallback == null ? "" : fallback;
        }
        String cleaned = candidate.replaceAll("[\\r\\n\\t]", " ").trim();
        if (cleaned.isEmpty()) {
            return fallback == null ? "" : fallback;
        }
        if (cleaned.length() > MAX_WORLD_NAME_LENGTH) {
            cleaned = cleaned.substring(0, MAX_WORLD_NAME_LENGTH).trim();
        }
        return cleaned.isEmpty() ? (fallback == null ? "" : fallback) : cleaned;
    }

    public static int countChanges(List<RenameEntry> entries) {
        if (entries == null) {
            return 0;
        }
        int c = 0;
        for (RenameEntry e : entries) {
            if (e.willChange()) {
                c++;
            }
        }
        return c;
    }
}

package com.xxsx.batchworlds.policy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class WorldBatchSelectionModel {
    private final LinkedHashSet<String> selectedIds = new LinkedHashSet<>();
    private String anchorId;

    public boolean isSelected(String levelId) {
        return levelId != null && selectedIds.contains(levelId);
    }

    public int count() {
        return selectedIds.size();
    }

    public boolean isEmpty() {
        return selectedIds.isEmpty();
    }

    public String getAnchorId() {
        return anchorId;
    }

    public Set<String> getSelectedIdsView() {
        return Collections.unmodifiableSet(selectedIds);
    }

    public List<String> getOrderedSelectedIds(List<String> visibleIds) {
        List<String> ordered = new ArrayList<>(selectedIds.size());
        Set<String> seen = new HashSet<>();
        if (visibleIds != null) {
            for (String id : visibleIds) {
                if (selectedIds.contains(id) && seen.add(id)) {
                    ordered.add(id);
                }
            }
        }
        for (String id : selectedIds) {
            if (seen.add(id)) {
                ordered.add(id);
            }
        }
        return ordered;
    }

    public void setAnchor(String levelId) {
        this.anchorId = levelId;
    }

    public void clear() {
        selectedIds.clear();
    }

    public boolean toggle(String levelId) {
        if (levelId == null || levelId.isBlank()) {
            return false;
        }
        this.anchorId = levelId;
        if (selectedIds.contains(levelId)) {
            selectedIds.remove(levelId);
            return false;
        } else {
            selectedIds.add(levelId);
            return true;
        }
    }

    public int selectRange(List<String> visibleIds, String targetId, boolean additive) {
        if (visibleIds == null || visibleIds.isEmpty() || targetId == null) {
            return selectedIds.size();
        }
        int targetIdx = visibleIds.indexOf(targetId);
        if (targetIdx < 0) {
            return selectedIds.size();
        }
        int anchorIdx = anchorId != null ? visibleIds.indexOf(anchorId) : -1;
        if (anchorIdx < 0) {
            anchorIdx = targetIdx;
            anchorId = targetId;
        }
        int start = Math.min(anchorIdx, targetIdx);
        int end = Math.max(anchorIdx, targetIdx);
        if (!additive) {
            selectedIds.clear();
        }
        for (int i = start; i <= end; i++) {
            selectedIds.add(visibleIds.get(i));
        }
        return selectedIds.size();
    }

    public boolean toggleSelectAll(List<String> visibleIds) {
        if (visibleIds == null || visibleIds.isEmpty()) {
            selectedIds.clear();
            return false;
        }
        boolean allAlreadySelected = areAllVisibleSelected(visibleIds);
        if (allAlreadySelected) {
            selectedIds.removeAll(visibleIds);
            return false;
        } else {
            selectedIds.addAll(visibleIds);
            if (anchorId == null) {
                anchorId = visibleIds.get(0);
            }
            return true;
        }
    }

    public boolean areAllVisibleSelected(List<String> visibleIds) {
        if (visibleIds == null || visibleIds.isEmpty()) {
            return false;
        }
        for (String id : visibleIds) {
            if (!selectedIds.contains(id)) {
                return false;
            }
        }
        return true;
    }

    public void retainExisting(Collection<String> existingIds) {
        if (existingIds == null) {
            selectedIds.clear();
            anchorId = null;
            return;
        }
        Set<String> valid = new HashSet<>(existingIds);
        selectedIds.retainAll(valid);
        if (anchorId != null && !valid.contains(anchorId)) {
            anchorId = null;
        }
    }
}

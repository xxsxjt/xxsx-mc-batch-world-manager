[English](README.md) | [简体中文](README.zh-CN.md)

# Batch World Manager (`xxsx_batch_worlds`)

Pure client-side quality-of-life mod for **Minecraft 26.1.2 / NeoForge 26.1.2.124** that brings desktop file-manager multi-selection and batch operations directly to the Singleplayer world list.

> **License**: Licensed under **GNU Affero General Public License v3.0 (`AGPL-3.0-only`)**. See [`LICENSE`](./LICENSE).

## Features (`v0.1.0`)
- **Checkboxes & Desktop Multi-Select**:
  - Click the checkbox on the right of any world row to toggle selection.
  - **`Ctrl + Left Click`** (`Cmd + Click` on macOS): toggle individual worlds without accidentally launching them.
  - **`Shift + Left Click`**: select a contiguous range from the last clicked anchor world (`Ctrl + Shift + Click` adds a range to your existing selection).
  - **`Ctrl + A`**: select all visible worlds (press again to clear); **`Esc`** clears selection first; **`Delete`** opens batch delete confirmation.
- **Batch Rename Screen (Live Preview)**:
  - **Template Mode**: supports `{name}`, `{n}`, `{0n}`, `{id}` with custom start index (e.g., `Test_{0n}` -> `Test_01`, `Test_02`...).
  - **Prefix / Suffix Mode**: batch tag worlds (e.g., `[26.1.2] ` or ` (Backup)`).
  - **Find & Replace Mode**: replace substrings across all selected worlds.
  - Shows real-time `Old Name -> New Name` previews before touching `level.dat`.
- **Safe Batch Delete**:
  - Dedicated confirmation screen listing selected world names before permanent deletion, skipping locked worlds cleanly and reporting results via a Toast notification.

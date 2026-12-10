# Changelog

## [0.1.0] - 2026-12-10
### Added
- Initial client-side release for Minecraft 26.1.2 / NeoForge 26.1.2.124.
- Per-entry checkboxes, selection highlight, `Ctrl+Click` multi-select, `Shift+Click` range select, `Ctrl+Shift+Click` additive range, `Ctrl+A` select-all, `Esc` clear selection, and `Delete` hotkey in `SelectWorldScreen`.
- Dedicated `BatchRenameWorldsScreen` with Template (`{name}`, `{n}`, `{0n}`, `{id}`), Prefix/Suffix, and Find & Replace modes plus live before/after preview.
- Full-list resolution for selected worlds even when a search filter is active, non-overlapping top-right status pill via `ScreenEvent.Render.Post`, and safe batch delete confirmation dialog with Toast completion report.
- Pure-Java JUnit 5 unit tests (`WorldBatchSelectionModelTest`, `BatchRenamePolicyTest`) + Gradle resource/language parity verification.

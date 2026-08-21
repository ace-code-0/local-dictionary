<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# local-dictionary Changelog

## [Unreleased]

## [1.0.2] - 2026-08-21

### Fixed

- Make the Marketplace description start with Latin characters as required by the validator.

## [1.0.1] - 2026-08-21

### Added

- Clarify that the current dictionary translates English identifiers to Chinese.
- Remove the cached dictionary database when the plugin is uninstalled.

### Fixed

- Keep the plugin name as `Local Dictionary` until additional dictionary semantics are supported.

## [1.0.0] - 2026-08-15

### Added

- Offline ECDICT lookup for camelCase, PascalCase, and snake_case identifiers.
- Quick Documentation integration based on the IDE-provided file offset.
- Caret and selection lookup results in the IDE status bar.
- Independent Quick Documentation and status bar output settings.

### Fixed

- Support documentation-oriented files such as Markdown.
- Ignore cancelled IDE lookup jobs instead of reporting them as errors.
- Clear stale status bar results when the editor loses focus.

[Unreleased]: https://github.com/ace-code-0/local-dictionary/compare/1.0.2...HEAD
[1.0.2]: https://github.com/ace-code-0/local-dictionary/compare/1.0.1...1.0.2
[1.0.1]: https://github.com/ace-code-0/local-dictionary/compare/1.0.0...1.0.1
[1.0.0]: https://github.com/ace-code-0/local-dictionary/commits/1.0.0

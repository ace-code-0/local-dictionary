<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# local-dictionary Changelog

## [Unreleased]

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

[Unreleased]: https://github.com/ace-code-0/local-dictionary/compare/1.0.0...HEAD
[1.0.0]: https://github.com/ace-code-0/local-dictionary/commits/1.0.0

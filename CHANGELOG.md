# Changelog

All notable changes to this patch layer are documented here. Versions track the base PinataParty release.

## [Unreleased]

### Changed
- Default config split from one 607-line `config.yml` into themed files (`language.yml`, `placeholders.yml`, `locations.yml`, `commands.yml`, `pinata.yml`, `abilities.yml`, `pool.yml` + trimmed main `config.yml`) with every original line preserved verbatim (verified by line-multiset equality against the stock config). Extra files merge into the live config as defaults at enable and on `reloadConfig()`; values already present in an existing server `config.yml` always win.
- Initial Folia patch layer: decompile with Vineflower, patch scheduling to direct Folia API, remove shaded FoliaLib + bStats and the update-checker schedule, repackage as a 2-layer fat JAR. Ported from the AdvancedEnchantments patch-layer layout (`/root/plugin/ae`).

# Changelog

## Unreleased (feature/liquid-glass)

- `MeniscusNavBar(glass = MeniscusGlass(backdrop))`: the bar as liquid glass over the content behind it (blur, edge lens, lit rim; the selected pill tinted with the selected container colour), through the shared engine `Cohesion`. Without `glass` the bar is unchanged.
- Depends on `Cohesion` (built from `../cohesion` until it is published); Android Gradle Plugin 9.2.1.
- `MeniscusNavItem(label, icon, selectedIcon)` (resource or `ImageVector`): an optional icon for the selected pill, such as the filled version of an outlined icon; it cross-fades with the plain one as the pill moves.
- `MeniscusNavBar(height = ...)`: a size option (at least `MeniscusNavBarDefaults.MinHeight`, 52 dp); the selected pill keeps its proportions.
- `MeniscusNavBar(badges = listOf(null, "3", ""))`: a badge per tab (a short count, or an empty string for a dot) on the icon's top end, read out with the tab's name; colours `badgeColor` and `badgeContentColor` (default: the theme's error colours).
- Showcase: Liquid glass switch and clear-to-tinted slider on the Tune screen (glass on by default on this branch).

## 0.1.0 (2026-11-15)

- First public release, extracted from ZnKeyboard and Krewd where the bar has shipped since October 2026.
- `MeniscusNavBar` with 1 to 6 tabs, drawable-resource or `ImageVector` icons, Material 3 `colors()` and label style.
- Pure-Kotlin spring and capillary-bridge engine with JVM tests; AGSL signed-distance renderer.
- Outer corners concentric with the screen's rounded corners, TalkBack tab semantics, RTL, system animation scale.

# Meniscus

**A Jetpack Compose bottom navigation bar whose selected tab pinches off like a drop of liquid.**

[![CI](https://github.com/zainbits/meniscus/actions/workflows/ci.yml/badge.svg)](https://github.com/zainbits/meniscus/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.zainbits/meniscus)](https://central.sonatype.com/artifact/io.github.zainbits/meniscus)
![API 33+](https://img.shields.io/badge/API-33%2B-brightgreen)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

<p align="center">
  <img src="docs/meniscus-bar.gif" width="720" alt="The selected tab pinches off its group like a liquid drop and merges back when you leave it">
</p>

When you switch tabs, the new tab stretches away from its neighbours, the liquid neck between them thins and snaps, and the old tab flows back into the group. It is not a canned animation: the shape is computed every frame from spring physics and drawn by a single AGSL shader.

A *meniscus* is the curved surface of a liquid bridge between two drops. That curve is exactly what this library draws.

<table>
  <tr>
    <td align="center"><img src="docs/meniscus-demo.gif" width="300" alt="Showcase app: content scrolls behind the floating bar while tabs change"><br><sub>Showcase app</sub></td>
    <td align="center"><img src="docs/meniscus-slowmo.gif" width="480" alt="Slow motion: the liquid neck stretches, thins and snaps"><br><sub>4x slow motion (system animation scale)</sub></td>
  </tr>
</table>

## What's new in 0.2.0

<p align="center">
  <img src="docs/meniscus-glass.gif" width="720" alt="Liquid glass mode with the default tint: the bar bends and blurs the tiles scrolling behind it while the selected tab pinches off"><br>
  <sub>Glass with the default tint (<code>clarity = 0.35f</code>)</sub>
</p>

<p align="center">
  <img src="docs/meniscus-glass-clear.gif" width="720" alt="Fully clear liquid glass: text and tiles behind the bar bend at its edges as they scroll"><br>
  <sub>Fully clear glass (<code>clarity = 0f</code>): the content bends at the edges</sub>
</p>

- **Liquid glass mode.** Pass `glass = MeniscusGlass(backdrop)` and the bar bends, blurs and tints the content that scrolls behind it, with a lit rim. The pills, the necks and the pinching drop keep the same outline. Without `glass` the bar is drawn exactly as before.
- **Selected icons.** An optional second icon per tab, such as the filled version of an outlined icon, cross-fades in as the pill moves.
- **Badges.** A count or a dot per tab; a count is read out with the tab's name.
- **Bar height.** `height` from 52 dp up; the selected pill keeps its proportions.

Code written for 0.1.0 compiles unchanged. The full list is in the [changelog](CHANGELOG.md).

## Why another nav bar

Android's shape morphing turns one outline into another. A drop pinching off goes from **one shape to two**, which morphing cannot express, and the common blur-and-threshold "gooey" trick softens the edges and the icons. Meniscus draws the liquid bridge itself:

- **Real capillary-bridge geometry.** The neck between pills is made of circular fillets tangent to both caps, the shape a 2D liquid bridge takes. It thins faster just before it snaps, and a new bridge grows fast at first when two pills merge.
- **Frame-rate independent physics.** Exact closed-form damped springs on a fixed 500 Hz step, so the motion is identical on 60, 90 and 120 Hz screens. Tap another tab mid-animation and it continues from wherever it is.
- **Crisp rendering.** One AGSL signed-distance pass draws every pill, every neck and a 1 px outline that follows the neck, with analytic anti-aliasing. Icons and labels are normal composables above the shape, so they stay sharp. The draw path reuses its buffers instead of allocating each frame.
- **Fits the device.** The bar's outer bottom corners share a centre with the phone's physical rounded screen corners.
- **Accessible and international.** TalkBack announces tabs as tabs (`Role.Tab`, selectable group), RTL layouts mirror the bar, and the system animator duration scale is respected (0 jumps straight to the end state).
- **Small.** About 63 KB, plus the shared engine [Cohesion](https://github.com/zainbits/cohesion) (about 105 KB) that draws the glass mode. Beyond that it depends only on Compose UI, Foundation and Material 3.

## Production use

Meniscus was extracted from two apps in daily use, where the same code has shipped since October 2026, and both now build against the library:

- [ZnKeyboard](https://github.com/zainbits/zn-keyboard), a privacy-respecting Android keyboard (settings app).
- Krewd, a self-hosted AI agent team with an Android client.

The engine is covered by JVM tests (spring accuracy against the closed-form solution, bridge tangency, 60/90/120 Hz equivalence, settling, interruption continuity and the animation-scale-0 snap), CI builds every change, and the public API is small and checked with Kotlin's explicit API mode.

## How it compares

There are good animated nav bars for Compose already. Here is where Meniscus differs, and where others are the better pick (checked November 2026).

| | Meniscus | Typical animated bars (exyte, canopas, SmoothBottomBar) | Blur-and-threshold "gooey" demos | Reactify | Glass libraries (Kyant Backdrop, Glasmio) |
| --- | --- | --- | --- | --- | --- |
| What moves | The selected pill detaches from the group; the neck thins and snaps | One indicator slides | Blurred blobs merge | Blob indicator blends into place | Glass lens follows the selection |
| Neck shape | Circular fillets tangent to both pills (2D liquid bridge) | None | Gaussian blur | Polynomial smooth-min | None |
| Edges and icons | Analytic 1 px edges, sharp icons | Sharp | Soft edges, blurred layer | Analytic edges | Sharp, refracted backdrop |
| Motion | Damped springs on a fixed 500 Hz step, velocity kept when interrupted | Time-based tweens | Varies | 450 ms linear tween, restarts on interrupt | Varies |
| Form | Complete bar | Complete bar | Demo code | Indicator on Material's bar | Framework or sample code |
| Min SDK | 33 | 24 to 32 | Varies | 24 | 21 to 33 |
| AAR size | about 63 KB + 105 KB engine | 124 to 137 KB | n/a | 168 KB | 131 KB to 5 MB |

Choose something else if you need Android 12 or older, Compose Multiplatform, hide-on-scroll, or a glass toolkit for components other than the nav bar. Choose Meniscus if you want the pinch-off itself, drawn crisply or as glass, in a small drop-in bar.

## Install

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.zainbits:meniscus:0.2.0")
}
```

Requires `minSdk 33` (Android 13, the first version with `RuntimeShader`) and Jetpack Compose.

## Use

```kotlin
val items = listOf(
    MeniscusNavItem("Home", Icons.Outlined.Home),
    MeniscusNavItem("Explore", Icons.Outlined.Explore),
    MeniscusNavItem("Inbox", R.drawable.ic_inbox),   // drawable resources work too
    MeniscusNavItem("Profile", Icons.Outlined.Person),
)
var selected by rememberSaveable { mutableIntStateOf(0) }

Box(Modifier.fillMaxSize()) {
    Content(selected)

    MeniscusNavBar(
        items = items,
        selectedIndex = selected,
        onSelect = { selected = it },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(
                start = MeniscusNavBarDefaults.SideMargin,
                end = MeniscusNavBarDefaults.SideMargin,
                bottom = MeniscusNavBarDefaults.BottomGap,
            ),
    )
}
```

The bar floats, so let content scroll behind it and pad the end of lists by `MeniscusNavBarDefaults.Height + MeniscusNavBarDefaults.BottomGap` plus the navigation bar inset.

### Customise

```kotlin
MeniscusNavBar(
    items = items,
    selectedIndex = selected,
    onSelect = { selected = it },
    colors = MeniscusNavBarDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContentColor = MaterialTheme.colorScheme.onPrimary,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
    ),
    labelStyle = MaterialTheme.typography.labelMedium,
)
```

Defaults follow your Material 3 theme, including dynamic color and dark mode.

### Liquid glass

The bar can be drawn as glass over the content behind it. Record that content with `glassSource` and hand the same backdrop to the bar:

```kotlin
val backdrop = rememberGlassBackdrop()

ProvideGlass(clarity = 0.35f, dark = isSystemInDarkTheme()) {   // 0 = clear, 1 = fully tinted
    Box(Modifier.fillMaxSize()) {
        // What the bar shows through. The bar itself stays outside it.
        Box(Modifier.fillMaxSize().glassSource(backdrop)) {
            Content(selected)
        }

        MeniscusNavBar(
            items = items,
            selectedIndex = selected,
            onSelect = { selected = it },
            glass = remember(backdrop) { MeniscusGlass(backdrop) },
            modifier = Modifier.align(Alignment.BottomCenter),   // plus the padding shown above
        )
    }
}
```

`rememberGlassBackdrop`, `glassSource` and `ProvideGlass` come from Cohesion, which Meniscus brings in. The selected pill is tinted with `selectedContainerColor`. With `ProvideGlass`, the bar falls back to a plain tinted shape in battery saver or when the phone is hot. Leave `glass` out and nothing changes from the solid bar.

### Selected icons, badges and height

```kotlin
val items = listOf(
    MeniscusNavItem("Home", Icons.Outlined.Home, Icons.Filled.Home),   // second icon shows in the selected pill
    MeniscusNavItem("Inbox", Icons.Outlined.Inbox, Icons.Filled.Inbox),
    MeniscusNavItem("Profile", Icons.Outlined.Person),
)

MeniscusNavBar(
    items = items,
    selectedIndex = selected,
    onSelect = { selected = it },
    badges = listOf(null, "3", ""),   // none, a count, a dot
    height = 56.dp,                   // at least MeniscusNavBarDefaults.MinHeight (52 dp)
)
```

Badge colours are `badgeColor` and `badgeContentColor` in `MeniscusNavBarDefaults.colors()`; they default to the theme's error colours.

## Showcase app and playground

- `sample/` is a small app with realistic screens behind the bar and live controls for tab count, palettes, dark theme, RTL and liquid glass (a switch and a clear-to-tinted slider). Run `./master.sh sample` with a phone connected.
- [`playground/index.html`](playground/index.html) runs the same engine and shader in a browser, for tuning the motion.

## How it works

1. `MeniscusModel` (pure Kotlin, no Android imports) lays out the pills and steps four kinds of springs: pill edges, the neck while it holds, the fast pinch after it breaks, and the color blend. Bonds break when a gap stretches past 60 % of its resting width and re-form below 70 % (hysteresis).
2. Each frame it writes slot edges and bridge geometry into two float arrays.
3. `MeniscusNavBar` passes them as uniforms to an AGSL shader that evaluates the union of rounded slots and capillary bridges as a signed distance field, then derives fill, outline and accent blend from it.
4. In glass mode the same distance field goes to Cohesion's glass pass instead. From the outline and its normal the pass computes the lens at the edge (Snell's law), the reflection at the rim (Schlick's approximation of Fresnel reflectance) and the highlight, over a blurred copy of the recorded content.

## Research and how it was built

Meniscus started from the physics of liquids, not from an animation brief. [Zain Shaikh](https://github.com/zainbits) based the design on published fluid-dynamics research on capillary bridges, drop pinch-off and coalescence, and on a review of how existing animated and "gooey" nav bars are built. The model in this library follows from that work:

- The neck is a pair of circular (constant-curvature) fillets tangent to both pills, the form a two-dimensional liquid bridge takes.
- A stretched neck thins slowly and then collapses fast once it lets go, and a new bridge grows fastest at first contact, as described for pinch-off and coalescence.
- A bridge breaks and re-forms at different gaps (hysteresis), so it never flickers at the threshold.
- The glass mode uses standard optics: Snell's law for the lens at the edge and Schlick's approximation of Fresnel reflectance at the rim.

It is a geometric model driven by exact damped springs and informed by that physics. It is not a fluid simulation.

The code was written with AI coding agents (OpenAI Codex and Anthropic's Claude Code) to that design. Zain set the physical model and the constraints, directed and reviewed the implementation, and tested it on real devices in two apps in daily use. Issues and pull requests are reviewed by a human.

## License

```
Copyright 2026 Zain Shaikh

Licensed under the Apache License, Version 2.0
```

See [LICENSE](LICENSE).

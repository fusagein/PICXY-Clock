# PICXY Clock

Part of the **PICXY Suite** (`Utilities`) — a 100% native Android clock app crafted with **Kotlin** & **Jetpack Compose**.

- Liquid Glass UI powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + new PICXY color palette (`#080808` → `#F4F4F0`)
- Inter typography with tabular figures (`tnum`)
- 100% official **Tabler Icons**
- Complete Settings, Custom Alert Backgrounds (presets + gallery photo), Lock-Screen Full-Screen Alerts for Alarms & Timers
- Built, tested, linted, and signed 100% on GitHub Actions

---

## Features
- **Liquid Glass UI** powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + new PICXY color palette (`#080808` → `#F4F4F0`)
- **Clock, alarm, stopwatch & hourglass** modes with monochrome Tabler icons
- **OLED-friendly themes** including true-black minimalism

## 🎨 Color Palette

| Role | Hex |
| :--- | :--- |
| Main Background | `#080808` |
| Secondary Background | `#151515` |
| Cards & Panels | `#1B1B1B` |
| Inner Surface | `#202020` |
| Primary White | `#F4F4F0` |
| Secondary White | `#EDEDE8` |
| Soft White | `#E3E3DC` |

## 🏗 Architecture
Compose clock/alarm UI over AlarmManager; pure time/parse logic in `ClockLogic` (unit-tested).

## 🔐 Permissions
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.VIBRATE`
- `android.permission.WAKE_LOCK`
- `android.permission.DISABLE_KEYGUARD`
- `android.permission.USE_FULL_SCREEN_INTENT`
- `android.permission.SYSTEM_ALERT_WINDOW`
- `android.permission.RECEIVE_BOOT_COMPLETED`
- `android.permission.SCHEDULE_EXACT_ALARM`
- `android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`
- `android.permission.ACCESS_NOTIFICATION_POLICY`

All permissions are requested at runtime with an explanation; nothing is uploaded — every operation is local to the device.

## ✅ Testing
- `./gradlew testDebugUnitTest` — time parsing and alarm math — pure JVM, no device needed.
- CI on every push: debug + release assemble, `bundleRelease`, non-blocking osv-scanner dependency report, and SHA-256 checksums published with the GitHub release.

## Liquid Glass UI

Luxury-minimal identity: hairline liquid-glass toggles, dialogs and chrome with generous spacing.

- Shared design system in `ui/theme/` (`PicxyColors`, `PicxyTypography`, `PicxyShapes`, `PicxyDimensions`, `PicxyMotion`) and `ui/glass/PicxyGlass.kt` (`GlassSurface`, `GlassButton` variants, `GlassIconButton`, `GlassToggle`, `GlassChip`, `GlassProgress`, `GlassToolbar`, `GlassTabBar`, `GlassDialog`, `glassSheet`, `GlassScrim`).
- Real backdrop rendering via [Kyant0/AndroidLiquidGlass `backdrop` 1.0.0](https://github.com/Kyant0/AndroidLiquidGlass): one `rememberLayerBackdrop` host per activity, `drawBackdrop { vibrancy + blur + lens }` in every glass component — no fake translucency, no generic blur rectangles.
- Every control keeps a **functional opaque fallback** when no backdrop is present; 48dp touch targets, TalkBack roles, reduced-motion springs.
- Monochrome 9-hex palette, Inter typeface, Tabler Outline icons only (see `STANDARDS.md` in the suite).

## License

Licensed under the [GNU General Public License v3.0](LICENSE) — see [LICENSE](LICENSE) for the full text.

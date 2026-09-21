---
description: Design system — accent, neutrals, frost, dividers, modals, spacing
alwaysApply: true
---

# Alpha Chat — Design System

Agent guidelines for the Alpha Chat UI layer in **alpha-chat** (formerly polli-chat). Intentionally minimal — only patterns this app actually uses.

## Code locations

| What | File |
|------|------|
| Neutrals | `polli-ui/.../theme/PolliColors.kt` (`PolliColorScheme`) |
| Spacing & stroke | `polli-ui/.../theme/PolliDimens.kt` |
| Theme + accent | `polli-ui/.../theme/PolliTheme.kt`, `AccentThemes.kt` |
| Frosted chrome | `PolliBackdrop.kt` (Android), `PolliChrome.kt` (KMP) |
| Dividers | `ShellDivider` |
| Modals | `AppModal` |

## Theme mode

**Light or Dark only** (`ThemeMode` in prefs → Profiles → Appearance). No system / AMOLED modes.

## Neutrals (semantic)

Opacity ladder: **100%** (plain), **66%**, **33%**, then **16 / 11 / 8 / 4**. **No 85% step.**

| Token | Dark | Light | Use |
|-------|------|-------|-----|
| `Background` | `#0A0A0A` + accent tint | `#F2F2F4` + accent tint | App canvas |
| `Foreground` | solid `#232323` | solid `#FFFFFF` | Opaque elevated chrome |
| `Foreground66` | `#333333` @ 66% | `#FFFFFF` @ 66% | **Frost tint** (modals, composer, back btn) |
| `Foreground33` | `#333` @ 33% | `#FFF` @ 33% | Lighter frost / washes |
| `Text` | `#FFFFFF` | `#000000` | Primary text / icons |
| `Text66` … `Text4` | white alphas | black alphas | Secondary → whisper |
| `Border` / `Divider` | white @ 11% / 8% | black @ 11% / 8% | Chrome edges |
| `Overlay66` … `Overlay8` | black alphas | black alphas | Scrims (always dark) |
| `White` | always `#FFFFFF` | always `#FFFFFF` | On-accent / outgoing bubble body |

Access via `PolliColors.Background`, `PolliColors.Text`, `PolliColors.Foreground66`, etc. Values flip with theme automatically.

## Accent color

One accent per user (`accent()` / `LocalAccentPalette`). Story rings, selected tabs, primary CTAs, outgoing bubbles. Do not hardcode accent hex.

## Frosted chrome (required pattern)

Modals, chat composer / bottom bar, frosted back buttons, bubble overlays share **one** recipe:

1. Tint = `PolliColors.Foreground66` (dark: `#333`@66%, light: `#FFF`@66%)
2. Blur = `FrostedChromeSurface` + `polliHazeStyle` (preserves the 66% alpha)
3. Border = `PolliColors.Border`

Do not invent modal-only colors or bump frost to ~90% opaque. Opaque look-alikes without blur still use `Foreground66` (or solid `Foreground` when truly solid).

## Dividers

`ShellDivider` — height `ShellDividerWidth`, color `PolliColors.Divider`.

## Modals

1. `.hazeSource(hazeState)` on screen body  
2. `PolliScreenScrim` for dim (no blur on scrim)  
3. Sheet = `FrostedChromeSurface` + `polliModalSheetHazeStyle()`  

## Horizontal scroll rows

Pad the row, not a clipping parent. No `clipToBounds()` on the direct parent of horizontal scroll.

## Spacing

| Token | Value | Use |
|-------|-------|-----|
| `HomeBarPadding` | 14dp | Default horizontal inset |
| `TabSectionGap` | 14dp | Home chrome blocks |
| `HomeBottomNavHPadding` | 10dp | Floating bottom nav side inset (same as composer) |
| `HomeBottomNavBottomMin` | 10dp | Floating bottom nav above safe area (`max` with nav inset) |

## Home bottom nav

Floating frosted pill (`FrostedChromeSurface` + `Foreground66`), fully rounded. Three tabs: **Posts · Chats · Mail**. Same dock math as the chat composer: horizontal `HomeBottomNavHPadding`, bottom `max(HomeBottomNavBottomMin, navigationBarBottom())`.

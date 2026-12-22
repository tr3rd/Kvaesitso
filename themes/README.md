# Nors Launcher theme packs

All `.kvtheme` files here are Kvaesitso theme bundles.

## Import

1. Copy a `.kvtheme` file to the phone (or open it from a file manager).
2. In Nors Launcher: **Settings → Appearance → Color Scheme → ⋮ menu → Import**
   (or open the file directly — the app registers an import activity).
3. Pick the file → **Import** → select it in the list.

Use light mode with **Solarized Light** and **Catppuccin Latte**; dark mode with everything else.

## File formats (verified against `ThemeBundle.fromJson`)

- **Color bundles** (`catppuccin-*.kvtheme`, `nord`, `monokai`, …): legacy format —
  top-level `name` + `darkColorScheme`/`lightColorScheme`, **no** `version` field.
  A bundle with only a dark scheme is valid; the light scheme falls back to the default.
- **Shapes / transparencies bundles** (`nors-clean-*.kvtheme`): must carry `"version": 2`
  and nest the section (`shapes` / `transparencies`). Without `version: 2` the legacy
  parser silently drops those sections.

## Regenerate

`python3 tools/make_kvtheme.py` rewrites the non-Catppuccin color bundles from the
palettes in that script. Tweak a palette there and re-run — never hand-edit the
generated JSON. The Catppuccin files come from https://github.com/catppuccin/kvaesitso (MIT).

## Recommended minimal "Nors Clean" setup

1. Theme: import any color bundle here (e.g. `nord.kvtheme`).
2. Settings → Grid & icons: icon shape → Extra round; **Label size** slider → 10.
3. Import `nors-clean-shapes.kvtheme` + `nors-clean-transparency.kvtheme` and select both
   (Settings → Appearance → Shapes / Transparencies).
4. Settings → Homescreen → **Nors extras**: widget size → Compact (widgets live in the
   panel; keep "Widgets on home screen" off).
5. Settings → Homescreen → Nors extras → Refresh rate → 90 Hz (or 60 to save battery).

## Nors quick triggers (type these in search)

| Trigger | Action |
|---|---|
| `! anything` | **Capture in Bloom** — opens Bloom's capture screen |
| `# anything` | **Search Bloom for "anything"** — opens Bloom with the search already run |
| `dc` | **Open Discord** — launches the app, or discord.com if not installed |

Bloom deep links verified against Bloom source (`bloom://capture`, `bloom://search/<query>`;
package `com.rrajath.grove`, legacy `grove://` scheme also works).

## Already built in (no code needed)

- **Grid layout:** Settings → Grid & icons — icon size (32–64), columns (3–12),
  list style, list icons, labels, **label size** (nors addition, 8–20 sp), icon shape.
- **Icon packs:** any ADW-format pack works (Lawnicons, Arcticons — enable "Themed icons"
  for one-colour tinted icons).
- **Per-item custom icon:** long-press any app/result → **Customize** → tap the icon
  badge → icon picker (packs + custom icons). Label override and tags live in the same sheet.
- **App aliases:** Settings → App aliases — type e.g. `yt` to find YouTube
  (Commander-style; aliases bypass the fuzzy-match threshold).
- **Custom fonts:** Settings → Appearance → Typography → (font picker) → **Import font…**
  — drop in any `.ttf`/`.otf` (e.g. JetBrains Mono Nerd), tap to use, trash icon to remove.
- **All-apps drawer:** swipe left on the home screen (configurable in Settings → Gestures).
- **Nors extras:** Settings → Homescreen → Nors extras — refresh rate (Auto/60/90/120)
  and widget size (Compact/Normal/Spacious).

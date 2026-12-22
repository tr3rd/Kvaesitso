#!/usr/bin/env python3
"""Generate Kvaesitso .kvtheme files (ThemeBundle v2) from palettes.
Usage: python3 tools/make_kvtheme.py   (writes ./themes/*.kvtheme)"""
import json, os

ROLE_ORDER = [
    "primary", "onPrimary", "primaryContainer", "onPrimaryContainer",
    "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer",
    "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer",
    "error", "onError", "errorContainer", "onErrorContainer",
    "surface", "onSurface", "onSurfaceVariant", "outline", "outlineVariant",
    "inverseSurface", "inverseOnSurface", "inversePrimary",
    "surfaceDim", "surfaceBright", "surfaceContainerLowest", "surfaceContainerLow",
    "surfaceContainer", "surfaceContainerHigh", "surfaceContainerHighest",
    "background", "onBackground", "surfaceTint", "scrim", "surfaceVariant",
]

def hexrgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def enc(h):
    r, g, b = hexrgb(h)
    return ["#", f"#ff{r:02x}{g:02x}{b:02x}"]

def scheme(p, overrides=None):
    overrides = overrides or {}
    out = {}
    for role in ROLE_ORDER:
        if role in overrides:
            out[role] = overrides[role]
        elif role in p:
            out[role] = enc(p[role])
    return out

def build(name, mode, p):
    # derive containers/onContainers/surroundings from the palette's base entries
    derived = {
        "primaryContainer": p.get("container_primary", p["primary"]),
        "onPrimaryContainer": p.get("on_container_primary", p["on_primary"]),
        "secondaryContainer": p.get("container_secondary", p["secondary"]),
        "onSecondaryContainer": p.get("on_container_secondary", p["on_secondary"]),
        "tertiaryContainer": p.get("container_tertiary", p["tertiary"]),
        "onTertiaryContainer": p.get("on_container_tertiary", p["on_tertiary"]),
        "errorContainer": p.get("container_error", p["error"]),
        "onErrorContainer": p.get("on_container_error", p["on_error"]),
        "background": p["surface"],
        "onBackground": p["text"],
        "surfaceVariant": p.get("surface_variant", p["surface"]),
        "surfaceTint": p["primary"],
        "scrim": "#000000",
        "surfaceContainerLowest": p.get("surface_dim", p["surface"]),
        "surfaceContainerLow": p.get("surface_dim", p["surface"]),
        "surfaceContainer": p["surface"],
        "surfaceContainerHigh": p.get("surface_bright", p["surface"]),
        "surfaceContainerHighest": p.get("surface_bright", p["surface"]),
        "inverseOnSurface": p.get("inverse_text", p["text"]),
        # palette keys are snake_case but roles are camelCase — map the rest explicitly
        "onPrimary": p.get("on_primary", p["primary"]),
        "onSecondary": p.get("on_secondary", p["secondary"]),
        "onTertiary": p.get("on_tertiary", p["tertiary"]),
        "onError": p.get("on_error", p["error"]),
        "onSurface": p.get("text", p["surface"]),
        "onSurfaceVariant": p.get("on_surface_variant", p["text"]),
        "outlineVariant": p.get("outline_variant", p.get("outline", "#888888")),
        "inverseSurface": p.get("inverse_surface", p["text"]),
        "inversePrimary": p.get("inverse_primary", p["primary"]),
        "surfaceDim": p.get("surface_dim", p["surface"]),
        "surfaceBright": p.get("surface_bright", p["surface"]),
    }
    merged = {**p, **derived}
    merged.pop("text", None); merged.pop("surface_dim", None)
    merged.pop("surface_bright", None)
    key = "darkColorScheme" if mode == "dark" else "lightColorScheme"
    bundle = {"name": name, key: scheme(merged)}
    return bundle

PALETTES = [
    # (filename, display name, mode, palette)  — hex values are curated approximations
    # of the official palettes; eyeball and tweak to taste after first import.
    ("nord", "Nord", "dark", {
        "surface": "#2E3440", "surface_dim": "#272C36", "surface_bright": "#3B4252",
        "text": "#ECEFF4", "outline": "#4C566A", "outline_variant": "#3B4252",
        "primary": "#88C0D0", "on_primary": "#2E3440",
        "secondary": "#A3BE8C", "on_secondary": "#2E3440",
        "tertiary": "#B48EAD", "on_tertiary": "#2E3440",
        "error": "#BF616A", "on_error": "#2E3440",
        "inverse_surface": "#E5E9F0", "inverse_text": "#2E3440", "inverse_primary": "#88C0D0",
    }),
    ("monokai", "Monokai", "dark", {
        "surface": "#272822", "surface_dim": "#1F201B", "surface_bright": "#3E3D32",
        "text": "#F8F8F2", "outline": "#75715E", "outline_variant": "#3E3D32",
        "primary": "#AE81FF", "on_primary": "#272822",
        "secondary": "#A6E22E", "on_secondary": "#272822",
        "tertiary": "#66D9EF", "on_tertiary": "#272822",
        "error": "#F92672", "on_error": "#272822",
        "inverse_surface": "#F8F8F2", "inverse_text": "#272822", "inverse_primary": "#AE81FF",
    }),
    ("rose-pine", "Rosé Pine", "dark", {
        "surface": "#1F1D2E", "surface_dim": "#191724", "surface_bright": "#26233A",
        "text": "#E0DEF4", "outline": "#403D52", "outline_variant": "#26233A",
        "primary": "#C4A7E7", "on_primary": "#191724",
        "secondary": "#9CCFD8", "on_secondary": "#191724",
        "tertiary": "#EBBCBA", "on_tertiary": "#191724",
        "error": "#EB6F92", "on_error": "#191724",
        "inverse_surface": "#E0DEF4", "inverse_text": "#191724", "inverse_primary": "#C4A7E7",
    }),
    ("tokyo-night", "Tokyo Night", "dark", {
        "surface": "#1A1B26", "surface_dim": "#16161E", "surface_bright": "#24283B",
        "text": "#A9B1D6", "outline": "#3B4261", "outline_variant": "#292E42",
        "primary": "#7AA2F7", "on_primary": "#1A1B26",
        "secondary": "#9ECE6A", "on_secondary": "#1A1B26",
        "tertiary": "#BB9AF7", "on_tertiary": "#1A1B26",
        "error": "#F7768E", "on_error": "#1A1B26",
        "inverse_surface": "#DFE4F7", "inverse_text": "#1A1B26", "inverse_primary": "#7AA2F7",
    }),
    ("gruvbox", "Gruvbox", "dark", {
        "surface": "#282828", "surface_dim": "#1D2021", "surface_bright": "#3C3831",
        "text": "#EBDBB2", "outline": "#665C54", "outline_variant": "#504945",
        "primary": "#FE8019", "on_primary": "#282828",
        "secondary": "#B8BB26", "on_secondary": "#282828",
        "tertiary": "#83A598", "on_tertiary": "#282828",
        "error": "#FB4934", "on_error": "#282828",
        "inverse_surface": "#D5C4A1", "inverse_text": "#282828", "inverse_primary": "#FE8019",
    }),
    ("everforest", "Everforest", "dark", {
        "surface": "#2B3339", "surface_dim": "#21272B", "surface_bright": "#3D484D",
        "text": "#D3C6AA", "outline": "#868D80", "outline_variant": "#566066",
        "primary": "#7FBBB3", "on_primary": "#2B3339",
        "secondary": "#A7C080", "on_secondary": "#2B3339",
        "tertiary": "#D699B6", "on_tertiary": "#2B3339",
        "error": "#E67E80", "on_error": "#2B3339",
        "inverse_surface": "#E5E1D0", "inverse_text": "#2B3339", "inverse_primary": "#7FBBB3",
    }),
    ("solarized-light", "Solarized Light", "light", {
        "surface": "#FDF6E3", "surface_dim": "#EEE8D5", "surface_bright": "#FFFBF0",
        "text": "#657B83", "outline": "#93A1A1", "outline_variant": "#A8B8B8",
        "primary": "#268BD2", "on_primary": "#FDF6E3",
        "secondary": "#2AA198", "on_secondary": "#FDF6E3",
        "tertiary": "#859900", "on_tertiary": "#FDF6E3",
        "error": "#DC322F", "on_error": "#FDF6E3",
        "inverse_surface": "#073642", "inverse_text": "#FDF6E3", "inverse_primary": "#268BD2",
    }),
]

def main():
    os.makedirs("themes", exist_ok=True)
    for fname, name, mode, palette in PALETTES:
        bundle = build(name, mode, palette)
        path = f"themes/{fname}.kvtheme"
        with open(path, "w") as f:
            json.dump(bundle, f, indent=2)
        roles = bundle["darkColorScheme"] if "darkColorScheme" in bundle else bundle["lightColorScheme"]
        print(f"{path}: {name} ({mode}) — {len(roles)} roles")

if __name__ == "__main__":
    main()
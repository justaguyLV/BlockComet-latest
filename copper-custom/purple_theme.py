#!/usr/bin/env python3
"""purple_theme.py <res-dir> <java-dir>

Phase 3a: BlockComet's purple look. Rewrites the Material 3 colour tokens of both palettes (light and dark) and makes the
dark mode the default. Everything else (Color Studio, surface styles, fonts) still works on top of these tokens.
"""
import glob
import os
import re
import sys

res, java = sys.argv[1:3]

DARK = {
    "md_primary": "#8B5CF6", "md_on_primary": "#FFFFFF",
    "md_primary_container": "#3B1F7A", "md_on_primary_container": "#E9DDFF",
    "md_inverse_primary": "#6D28D9",
    "md_secondary": "#C4B5FD", "md_on_secondary": "#2A1A5E",
    "md_secondary_container": "#2E2450", "md_on_secondary_container": "#E4DBFF",
    "md_background": "#0F0B1E", "md_on_background": "#EDE9FE",
    "md_surface": "#0F0B1E", "md_on_surface": "#EDE9FE",
    "md_surface_variant": "#241C3D", "md_on_surface_variant": "#C4B8E0",
    "md_surface_dim": "#0B0818", "md_surface_bright": "#2A2148",
    "md_surface_container_lowest": "#0B0818", "md_surface_container_low": "#131029",
    "md_surface_container": "#1A1530", "md_surface_container_high": "#211A3B",
    "md_surface_container_highest": "#291F47",
    "md_outline": "#7C6FA3", "md_outline_variant": "#3A2F5C",
}
LIGHT = {
    "md_primary": "#6D28D9", "md_on_primary": "#FFFFFF",
    "md_primary_container": "#EADDFF", "md_on_primary_container": "#21005D",
    "md_inverse_primary": "#CFBCFF",
    "md_secondary": "#625B71", "md_on_secondary": "#FFFFFF",
    "md_secondary_container": "#E8DEF8", "md_on_secondary_container": "#1D192B",
    "md_surface_variant": "#E4DDF3", "md_on_surface_variant": "#4A4458",
    "md_surface_container_low": "#F8F5FF", "md_surface_container": "#F1ECFC",
    "md_surface_container_high": "#EBE5F8", "md_surface_container_highest": "#E4DDF3",
    "md_outline": "#7A7289", "md_outline_variant": "#CCC4DB",
}

for path, table in ((os.path.join(res, "values", "colors.xml"), LIGHT),
                    (os.path.join(res, "values-night", "colors.xml"), DARK)):
    text = open(path, encoding="utf-8").read()
    done = set()

    def repl(m):
        token = m.group(1)
        if token in table:
            done.add(token)
            return '<color name="%s">%s</color>' % (token, table[token])
        return m.group(0)

    new = re.sub(r'<color name="(md_[a-z_]+)">#[0-9A-Fa-f]+</color>', repl, text)
    assert "md_primary" in done, "primary colour not found in " + path
    open(path, "w", encoding="utf-8").write(new)
    print(os.path.basename(os.path.dirname(path)), "palette: %d of %d tokens set" % (len(done), len(table)))

# dark is the default mode (the user can still pick light or system in Settings)
tm = os.path.join(java, "utils", "ThemeManager.java")
s = open(tm, encoding="utf-8").read()
assert 'PREF_THEME_MODE, "light")' in s, "theme mode default not found"
open(tm, "w", encoding="utf-8").write(s.replace('PREF_THEME_MODE, "light")', 'PREF_THEME_MODE, "dark")', 1))
xp = os.path.join(res, "xml", "pref_appearance.xml")
s = open(xp, encoding="utf-8").read()
old = 'android:defaultValue="light"\n            android:key="theme_mode"'
assert old in s, "theme mode preference default not found"
open(xp, "w", encoding="utf-8").write(s.replace(old, 'android:defaultValue="dark"\n            android:key="theme_mode"', 1))

# Color Studio's built-in default accent (and any other place that used the old blue accent)
changed = 0
for pattern in (os.path.join(java, "**", "*.java"), os.path.join(res, "**", "*.xml")):
    for f in glob.glob(pattern, recursive=True):
        if os.path.basename(f) == "ic_launcher_background.xml":
            continue
        t = open(f, encoding="utf-8").read()
        if "#1E88E5" in t:
            open(f, "w", encoding="utf-8").write(t.replace("#1E88E5", "#8B5CF6"))
            changed += 1
print("old accent replaced in %d files; dark mode is now the default" % changed)

"""Generate Madhva Dvija launcher and notification assets from the brand bundle's SVG sources.

Input:  brand bundle icons (read only).
Output: Android resources under the given repo path, and PNG renders for legacy launchers and the Play store.
"""
import math
import os
import re
import sys
import xml.etree.ElementTree as ET

from PIL import Image, ImageDraw

BUNDLE = sys.argv[1]          # extracted brand bundle root
REPO = sys.argv[2]            # Dvija resource root (dvija/src/main/res)
DOCS = sys.argv[3]            # docs/split/brand output folder

BURNT = "#8C2F06"  # board: Burnt Orange
LIGHT = "#F59E0B"  # board: Amber Orange
IVORY = "#FFF8E8"  # board: Ivory

NS = "{http://www.w3.org/2000/svg}"


def parse_transform(text):
    """Return a 2x3 affine matrix (a, b, c, d, e, f) for the SVG transform list used by the bundle."""
    m = (1.0, 0.0, 0.0, 1.0, 0.0, 0.0)
    if not text:
        return m
    for name, args in re.findall(r"(translate|rotate|scale)\(([^)]*)\)", text):
        v = [float(x) for x in re.split(r"[ ,]+", args.strip()) if x]
        if name == "translate":
            t = (1.0, 0.0, 0.0, 1.0, v[0], v[1] if len(v) > 1 else 0.0)
        elif name == "scale":
            s = v[0]
            t = (s, 0.0, 0.0, v[1] if len(v) > 1 else s, 0.0, 0.0)
        else:
            a = math.radians(v[0])
            t = (math.cos(a), math.sin(a), -math.sin(a), math.cos(a), 0.0, 0.0)
        m = mul(m, t)
    return m


def mul(p, q):
    """Compose affine matrices: result = p * q (apply q first, then p)."""
    a1, b1, c1, d1, e1, f1 = p
    a2, b2, c2, d2, e2, f2 = q
    return (
        a1 * a2 + c1 * b2,
        b1 * a2 + d1 * b2,
        a1 * c2 + c1 * d2,
        b1 * c2 + d1 * d2,
        a1 * e2 + c1 * f2 + e1,
        b1 * e2 + d1 * f2 + f1,
    )


def apply(m, x, y):
    a, b, c, d, e, f = m
    return (a * x + c * y + e, b * x + d * y + f)


PETAL = [(0.0, -35.0), (29.0, -13.0), (0.0, 0.0), (-29.0, -13.0), (0.0, -35.0)]  # M, Q(c1,end1), Q(c2,end2)


def load_geometry():
    root = ET.parse(os.path.join(BUNDLE, "icons", "adaptive_foreground.svg")).getroot()
    circle = None
    petals = []   # each: list of 3 quadratic segments in 1024 space, as points [start, c1, e1, c2, e2]
    for child in root:
        tag = child.tag.replace(NS, "")
        if tag == "circle":
            circle = (float(child.get("cx")), float(child.get("cy")), float(child.get("r")), child.get("fill"))
        elif tag == "g":
            outer = parse_transform(child.get("transform"))
            for path in child:
                inner = parse_transform(path.get("transform"))
                m = mul(outer, inner)
                pts = [apply(m, x, y) for (x, y) in PETAL]
                petals.append((pts, path.get("fill")))
    return circle, petals


def load_symbol():
    """Master symbol (icons/symbol.svg): full-size disk and petals, used for the legacy and Play icons."""
    root = ET.parse(os.path.join(BUNDLE, "icons", "symbol.svg")).getroot()
    circle = None
    petals = []
    for child in root:
        tag = child.tag.replace(NS, "")
        if tag == "circle":
            circle = (float(child.get("cx")), float(child.get("cy")), float(child.get("r")), child.get("fill"))
        elif tag == "path" and child.get("transform"):
            m = parse_transform(child.get("transform"))
            pts = [apply(m, x, y) for (x, y) in PETAL]
            petals.append((pts, child.get("fill")))
    return circle, petals


def path_data(pts):
    """Quadratic petal path from transformed points: M p0 Q p1 p2 Q p3 p4 Z."""
    p = pts
    return (f"M{p[0][0]:.2f},{p[0][1]:.2f} "
            f"Q{p[1][0]:.2f},{p[1][1]:.2f} {p[2][0]:.2f},{p[2][1]:.2f} "
            f"Q{p[3][0]:.2f},{p[3][1]:.2f} {p[4][0]:.2f},{p[4][1]:.2f} Z")


def write_foreground(circle, petals):
    cx, cy, r, fill = circle
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- Generated from the Madhva Dvija brand bundle (icons/adaptive_foreground.svg). Do not hand-edit. -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="108dp" android:height="108dp"',
           '    android:viewportWidth="1024" android:viewportHeight="1024">',
           f'    <path android:fillColor="{LIGHT}" android:pathData="M{cx - r:.0f},{cy:.0f} '
           f'a{r:.0f},{r:.0f} 0 1,0 {2 * r:.0f},0 a{r:.0f},{r:.0f} 0 1,0 {-2 * r:.0f},0 Z" />']
    for pts, color in petals:
        out.append(f'    <path android:fillColor="{color}" android:pathData="{path_data(pts)}" />')
    out.append('</vector>')
    return "\n".join(out) + "\n"


def write_notification(src_svg, dst):
    root = ET.parse(src_svg).getroot()
    d = None
    for el in root.iter(NS + "path"):
        d = el.get("d")
    assert d, "no path in notification svg"
    text = ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!-- Generated from the Madhva Dvija brand bundle (icons/notification_monochrome.svg). Do not hand-edit. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="24dp" android:height="24dp"\n'
            '    android:viewportWidth="24" android:viewportHeight="24">\n'
            f'    <path android:fillColor="#FFFFFFFF" android:pathData="{d}" />\n'
            '</vector>\n')
    with open(dst, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def render(size, circle, petals, round_mask=False):
    """Supersampled PNG of the full legacy icon: burnt background, light disk, ivory petals."""
    ss = 4
    s = size * ss
    scale = s / 1024.0
    img = Image.new("RGBA", (s, s), BURNT)
    draw = ImageDraw.Draw(img)
    cx, cy, r, _ = circle
    draw.ellipse([(cx - r) * scale, (cy - r) * scale, (cx + r) * scale, (cy + r) * scale], fill=LIGHT)
    for pts, _color in petals:
        poly = []
        seg = [pts[0], pts[1], pts[2], pts[3], pts[4]]
        for i in range(2):
            p0 = seg[2 * i]
            c = seg[2 * i + 1]
            p1 = seg[2 * i + 2]
            for k in range(0, 25):
                t = k / 24.0
                x = (1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * c[0] + t * t * p1[0]
                y = (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * c[1] + t * t * p1[1]
                poly.append((x * scale, y * scale))
        draw.polygon(poly, fill=IVORY)
    img = img.resize((size, size), Image.LANCZOS)
    if round_mask:
        mask = Image.new("L", (size, size), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, size - 1, size - 1], fill=255)
        img.putalpha(mask)
    return img


def main():
    circle, petals = load_geometry()
    sym_circle, sym_petals = load_symbol()
    drawable = os.path.join(REPO, "drawable")
    os.makedirs(drawable, exist_ok=True)
    with open(os.path.join(drawable, "ic_brand_foreground.xml"), "w", encoding="utf-8", newline="\n") as f:
        f.write(write_foreground(circle, petals))
    write_notification(os.path.join(BUNDLE, "icons", "notification_monochrome.svg"),
                       os.path.join(drawable, "ic_stat_madhva_dvija.xml"))

    anydpi = os.path.join(REPO, "mipmap-anydpi-v26")
    os.makedirs(anydpi, exist_ok=True)
    adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n'
                '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
                '    <background android:drawable="@color/brand_launcher_background" />\n'
                '    <foreground android:drawable="@drawable/ic_brand_foreground" />\n'
                '</adaptive-icon>\n')
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(anydpi, name), "w", encoding="utf-8", newline="\n") as f:
            f.write(adaptive)

    # Legacy PNGs for API 25 (minSdk is 25; adaptive icons need API 26).
    densities = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for dens, px in densities.items():
        folder = os.path.join(REPO, f"mipmap-{dens}")
        os.makedirs(folder, exist_ok=True)
        render(px, sym_circle, sym_petals).save(os.path.join(folder, "ic_launcher.png"))
        render(px, sym_circle, sym_petals, round_mask=True).save(os.path.join(folder, "ic_launcher_round.png"))

    os.makedirs(DOCS, exist_ok=True)
    render(512, sym_circle, sym_petals).save(os.path.join(DOCS, "play_icon_512.png"))
    print("ok")


if __name__ == "__main__":
    main()

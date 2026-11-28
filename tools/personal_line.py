"""Writes your own line (for example "Love you always") and a heart or an emoji onto the family theme's three
wallpapers, into a personal theme folder you push like any other theme.

    tools/venv/bin/python -I tools/personal_line.py "Love you always"
    tools/venv/bin/python -I tools/personal_line.py "Love you always" --emoji none
    tools/venv/bin/python -I tools/personal_line.py "Good night" --emoji "\N{SPARKLES}" --out work/personal-family
    TV_HOST=<tv ip> tools/theme.sh work/personal-family

On Windows: tools\\venv\\Scripts\\python.exe -I tools\\personal_line.py "Love you always", then
tools\\theme.ps1 -TvHost <tv ip> work\\personal-family.

The family theme (themes/family) is read and never changed. The output folder (work/personal-family unless --out
says otherwise) gets the theme's config.json and CREDITS.md and the three wallpapers, morning.jpg,
evening.jpg and night.jpg, with the line written at the top left, under the clock (x=230, y=236 on the
1920x1080 pictures). work/ is listed in .gitignore: what you write there stays on this computer.

The line is set in a flowing script font when one is installed (Segoe Script or Gabriola on Windows,
Snell Roundhand or Apple Chancery on macOS, whatever fontconfig calls "cursive" on Linux), otherwise in the
launcher's own Outfit; --font names another .ttf/.otf/.ttc. It is cream (#EDE3CC) with a soft black shadow.
Its width is measured, and the font is made smaller when the line would run into the drawing.

After the text comes, by default, a pink (#F48FB1) heart drawn as a shape, so no emoji font is needed.
--emoji none leaves it out. --emoji with any other emoji draws that one instead, but only when a colour emoji
font is installed (Segoe UI Emoji on Windows, Apple Color Emoji on macOS, Noto Color Emoji on Linux); without
one the tool says so and writes the line without it.

Needs Pillow in tools/venv: tools/venv/bin/pip install -r tools/requirements-photos.txt
"""
import argparse
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFilter, ImageFont
except ImportError:  # pragma: no cover - the message is the point
    sys.exit("Pillow is missing: tools/venv/bin/pip install -r tools/requirements-photos.txt")

ROOT = Path(__file__).resolve().parent.parent
FAMILY = ROOT / "themes" / "family"
WALLPAPERS = ("morning.jpg", "evening.jpg", "night.jpg")
DEFAULT_OUT = ROOT / "work" / "personal-family"
OUTFIT = ROOT / "launcher" / "app" / "src" / "main" / "res" / "font" / "outfit.ttf"

X, Y = 230, 236            # top-left of the line on the 1920x1080 wallpapers
RIGHT_LIMIT = 1000         # the drawing starts a little to the right of this
CREAM = (0xED, 0xE3, 0xCC)
PINK = (0xF4, 0x8F, 0xB1)
MAX_KB = 300               # what themes/README.md asks of a wallpaper

HEART_WORDS = {"heart", "\u2764", "\u2764\ufe0f", "\u2665", "\u2665\ufe0f", "\U0001F497", "\U0001F496",
               "\U0001F495", "\U0001FA77", "\U0001F49F"}

SCRIPT_FONTS = [
    # Windows
    r"C:\Windows\Fonts\segoesc.ttf", r"C:\Windows\Fonts\Gabriola.ttf",
    # macOS
    "/System/Library/Fonts/Supplemental/SnellRoundhand.ttc",
    "/System/Library/Fonts/Supplemental/Apple Chancery.ttf",
    "/Library/Fonts/SnellRoundhand.ttc",
    # Linux, common packages
    "/usr/share/fonts/truetype/dancing-script/DancingScript-Regular.ttf",
    "/usr/share/fonts/opentype/urw-base35/Z003-MediumItalic.otf",
    "/usr/share/fonts/urw-base35/Z003-MediumItalic.otf",
]
EMOJI_FONTS = [
    r"C:\Windows\Fonts\seguiemj.ttf",
    "/System/Library/Fonts/Apple Color Emoji.ttc",
    "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf",
    "/usr/share/fonts/noto/NotoColorEmoji.ttf",
    "/usr/share/fonts/google-noto-emoji/NotoColorEmoji.ttf",
]


def find_script_font():
    for path in SCRIPT_FONTS:
        if os.path.isfile(path):
            return path
    try:  # Linux and other fontconfig systems
        out = subprocess.run(["fc-match", "-f", "%{file}", "cursive"], capture_output=True, text=True,
                             timeout=10).stdout.strip()
        if out and os.path.isfile(out) and "DejaVu" not in out:
            return out
    except (OSError, subprocess.SubprocessError):
        pass
    return str(OUTFIT)


def find_emoji_font():
    for path in EMOJI_FONTS:
        if os.path.isfile(path):
            return path
    return None


def heart_mask(height, scale=4):
    """A heart shape of the given height, antialiased by drawing it large and shrinking it."""
    import math
    h = height * scale
    w = int(h * 1.1)
    pts = []
    for i in range(360):
        t = 2 * math.pi * i / 360
        x = 16 * math.sin(t) ** 3
        y = 13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)
        pts.append((w / 2 + x * w / 34, h * 0.42 - y * h / 31))
    mask = Image.new("L", (w, h), 0)
    ImageDraw.Draw(mask).polygon(pts, fill=255)
    return mask.resize((max(1, w // scale), max(1, height)), Image.LANCZOS)


def emoji_image(char, font_path, height):
    """The emoji as an RGBA image of about the given height, or None when the font cannot draw it."""
    for size in (height, 109, 136, 160, 64):
        try:
            font = ImageFont.truetype(font_path, size)
        except OSError:
            continue
        try:
            probe = ImageDraw.Draw(Image.new("RGBA", (1, 1)))
            box = probe.textbbox((0, 0), char, font=font, embedded_color=True)
            if box[2] - box[0] <= 0:
                return None
            img = Image.new("RGBA", (box[2] - box[0] + 4, box[3] - box[1] + 4), (0, 0, 0, 0))
            ImageDraw.Draw(img).text((2 - box[0], 2 - box[1]), char, font=font, embedded_color=True)
        except (OSError, ValueError):
            continue
        if img.getbbox() is None:
            return None
        img = img.crop(img.getbbox())
        if img.height != height:
            img = img.resize((max(1, round(img.width * height / img.height)), height), Image.LANCZOS)
        return img
    return None


def with_shadow(base, layer, offset=(3, 4), blur=6, strength=0.75):
    """Pastes layer (RGBA, full size) over base with a soft black shadow under it."""
    alpha = layer.getchannel("A")
    shadow_alpha = alpha.filter(ImageFilter.GaussianBlur(blur)).point(lambda a: int(a * strength))
    shadow = Image.new("RGBA", base.size, (0, 0, 0, 0))
    shadow.putalpha(shadow_alpha)
    moved = Image.new("RGBA", base.size, (0, 0, 0, 0))
    moved.paste(shadow, offset)
    out = Image.alpha_composite(base.convert("RGBA"), moved)
    return Image.alpha_composite(out, layer)


def build_layer(size, line, font_path, font_size, extra):
    """The text, and after it the heart or emoji, on a transparent layer. Returns (layer, right edge)."""
    font = ImageFont.truetype(font_path, font_size)
    layer = Image.new("RGBA", size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(layer)
    draw.text((X, Y), line, font=font, fill=CREAM + (255,), anchor="la")
    box = draw.textbbox((X, Y), line, font=font, anchor="la")
    right = box[2]
    ascent, _ = font.getmetrics()
    # Middle of the lower-case letters, where a heart sits naturally beside them.
    xh = draw.textbbox((0, 0), "x", font=font, anchor="ls")
    middle = Y + ascent + (xh[1] + xh[3]) / 2
    gap = max(10, font_size // 3)
    if extra == "heart":
        height = max(12, round(font_size * 0.55))
        mask = heart_mask(height)
        left = right + gap
        top = round(middle - height / 2)
        pink = Image.new("RGBA", mask.size, PINK + (255,))
        pink.putalpha(mask)
        layer.alpha_composite(pink, (left, top))
        right = left + mask.width
    elif isinstance(extra, Image.Image):
        height = extra.height
        left = right + gap
        top = round(middle - height / 2)
        layer.alpha_composite(extra, (left, max(0, top)))
        right = left + extra.width
    return layer, right


def save_jpeg(img, path):
    for quality in (92, 88, 84, 80, 76, 72):
        img.save(path, "JPEG", quality=quality, optimize=True, progressive=True)
        if path.stat().st_size <= MAX_KB * 1024:
            return
    print(f"note: {path.name} is {path.stat().st_size // 1024} KB, over the {MAX_KB} KB themes/README.md asks for")


def main(argv=None):
    ap = argparse.ArgumentParser(description="Write your own line onto the family theme's wallpapers.")
    ap.add_argument("line", help='the line to write, for example "Love you always"')
    ap.add_argument("--emoji", default="heart",
                    help='"heart" (default, a pink heart drawn as a shape), "none", or one emoji')
    ap.add_argument("--out", default=str(DEFAULT_OUT), help="the personal theme folder to write (work/personal-family)")
    ap.add_argument("--font", help="a .ttf/.otf/.ttc to use instead of the script font found on this computer")
    ap.add_argument("--size", type=int, default=72, help="font size in pixels on the 1920x1080 pictures (72)")
    args = ap.parse_args(argv)

    line = " ".join(args.line.split())
    if not line:
        ap.error("the line is empty")
    if len(line) > 60:
        ap.error("keep the line to 60 characters or fewer: it has to fit beside the drawing")
    out = Path(args.out).resolve()
    if out == FAMILY.resolve() or FAMILY.resolve() in out.parents:
        ap.error("the output folder cannot be themes/family itself: pick another, such as work/personal-family")

    font_path = args.font or find_script_font()
    if args.font and not os.path.isfile(args.font):
        ap.error(f"no font at {args.font}")
    print(f"font: {font_path}" + ("  (no script font found, using the launcher's own)" if font_path == str(OUTFIT) else ""))

    choice = args.emoji.strip()
    extra = None
    if choice.lower() == "none" or not choice:
        extra = None
    elif choice.lower() in HEART_WORDS or choice in HEART_WORDS:
        extra = "heart"
    else:
        emoji_font = find_emoji_font()
        if not emoji_font:
            print(f"No colour emoji font is installed on this computer, so {choice!r} cannot be drawn; the line is "
                  "written without it. Use --emoji heart for the drawn heart, which needs no font.")
        else:
            img = emoji_image(choice, emoji_font, max(16, round(args.size * 0.7)))
            if img is None:
                print(f"The emoji font {emoji_font} could not draw {choice!r}; the line is written without it.")
            else:
                extra = img

    out.mkdir(parents=True, exist_ok=True)
    (out / "wallpapers").mkdir(exist_ok=True)
    config = json.loads((FAMILY / "config.json").read_text(encoding="utf-8"))
    (out / "config.json").write_text(json.dumps(config, indent=2) + "\n", encoding="utf-8")
    shutil.copyfile(FAMILY / "CREDITS.md", out / "CREDITS.md")

    for name in WALLPAPERS:
        base = Image.open(FAMILY / "wallpapers" / name).convert("RGB")
        size = args.size
        while True:
            emoji = extra
            if isinstance(extra, Image.Image) and size != args.size:
                h = max(16, round(size * 0.7))
                emoji = extra.resize((max(1, round(extra.width * h / extra.height)), h), Image.LANCZOS)
            layer, right = build_layer(base.size, line, font_path, size, emoji)
            if right <= RIGHT_LIMIT or size <= 32:
                break
            size -= 4
        if right > RIGHT_LIMIT:
            print(f"note: the line still reaches x={right} on {name} and may touch the drawing; a shorter one fits better")
        result = with_shadow(base, layer).convert("RGB")
        save_jpeg(result, out / "wallpapers" / name)
        print(f"wrote {out / 'wallpapers' / name} (font size {size})")

    shown = Path(os.path.relpath(out, ROOT)).as_posix() if ROOT in out.parents else str(out)
    print(f"\nPush it: TV_HOST=<tv ip> tools/theme.sh {shown}")
    print(f"Windows: tools\\theme.ps1 -TvHost <tv ip> {shown.replace('/', chr(92))}")
    return 0


if __name__ == "__main__":
    sys.exit(main())

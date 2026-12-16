"""Copy the Material Glass kit into an Android project under its own package.

Usage: python install-kit.py <java-source-root> <base.package>
Example: python install-kit.py app/src/main/java com.example.app
Also copies the font to the res folder next to <java-source-root>. Existing files are never overwritten.
"""
import sys
from pathlib import Path

OLD = "com.materialglass.showcase"


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    root, package = Path(sys.argv[1]), sys.argv[2]
    kit = Path(__file__).resolve().parent.parent / "assets" / "kit"
    target = root.joinpath(*package.split("."))
    sources = sorted(kit.rglob("*.kt"))
    if not sources:
        print(f"No kit files found in {kit}")
        return 1
    pairs = [(s, target / s.relative_to(kit)) for s in sources]
    res = root.parent / "res"
    fonts = [(f, res / "font" / f.name) for f in sorted((kit / "res" / "font").glob("*.ttf"))]
    clashes = [to for _, to in pairs + fonts if to.exists()]
    if clashes:
        print("Nothing copied; these files already exist:")
        for to in clashes:
            print(f"  {to}")
        return 1
    for source, destination in pairs:
        destination.parent.mkdir(parents=True, exist_ok=True)
        text = source.read_text(encoding="utf-8").replace(OLD, package)
        destination.write_text(text, encoding="utf-8", newline="\n")
        print(destination)
    for font, destination in fonts:
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(font.read_bytes())
        print(destination)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

"""Writes fastlane/metadata/android/<locale>/{title,short_description,full_description}.txt, changelogs/6.txt and store-assets/LISTING_COUNTS.md."""
import importlib.util, os, shutil
here = os.path.dirname(os.path.abspath(__file__)); root = os.path.join(here, "..", "..")
spec = importlib.util.spec_from_file_location("listings", os.path.join(here, "listings.py")); m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
base = os.path.join(root, "fastlane", "metadata", "android")
rows = ["| Locale | Title (max 30) | Short (max 80) | Full (max 4000) | Release notes (max 500) |", "|---|---|---|---|---|"]; bad = []
banned = ["best", "#1", "free", "top "]
for loc, d in m.L.items():
    p = os.path.join(base, loc); os.makedirs(os.path.join(p, "changelogs"), exist_ok=True)
    for name, key in (("title.txt", "title"), ("short_description.txt", "short"), ("full_description.txt", "full")):
        open(os.path.join(p, name), "w", encoding="utf-8", newline="\n").write(d[key].strip() + "\n")
    open(os.path.join(p, "changelogs", "6.txt"), "w", encoding="utf-8", newline="\n").write(d["notes"].strip() + "\n")
    t, s, f, n = len(d["title"]), len(d["short"]), len(d["full"].strip()), len(d["notes"])
    if t > 30 or s > 80 or f > 4000 or n > 500: bad.append((loc, t, s, f, n))
    low = (d["title"] + d["short"]).lower()
    if any(b in low for b in banned): bad.append((loc, "banned word"))
    rows.append("| %s | %d | %d | %d | %d |" % (loc, t, s, f, n))
open(os.path.join(root, "store-assets", "LISTING_COUNTS.md"), "w", encoding="utf-8", newline="\n").write("# Listing character counts (counted by tools/aso/gen_listings.py)\n\n" + "\n".join(rows) + "\n")
print("\n".join(rows)); print("PROBLEMS:", bad)

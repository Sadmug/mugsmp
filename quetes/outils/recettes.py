import zipfile, json, os, re, sys
mods = os.path.join(os.environ["APPDATA"], "PrismLauncher", "instances", "MugSMP-S3-test", "minecraft", "mods")
pats = [re.compile(p) for p in sys.argv[1:]]
for j in sorted(os.listdir(mods)):
    if not j.endswith(".jar"): continue
    try: z = zipfile.ZipFile(os.path.join(mods, j))
    except Exception: continue
    for n in z.namelist():
        m = re.match(r"data/([^/]+)/recipes?/(.+)\.json$", n)
        if not m: continue
        try: d = json.loads(z.read(n))
        except Exception: continue
        res = d.get("result") or d.get("results") or d.get("output") or ""
        s = json.dumps(res)
        ids = re.findall(r'"(?:id|item)": "([a-z0-9_.:/-]+)"', s) or ([res] if isinstance(res, str) else [])
        if any(p.search(i) for i in ids for p in pats):
            print(f"## {m.group(1)}:{m.group(2)}  [{d.get('type')}]  -> {ids}")
            print("   ", json.dumps({k: v for k, v in d.items() if k in ('pattern','key','ingredients','sequence','ingredient','transitional_item','base','addition','template')})[:420])

import re, os, pathlib
base = pathlib.Path('assessment')
text = (base / 'contract-qa-readiness-report.md').read_text(encoding='utf-8')
links = re.findall(r'\[[^\]]+\]\(([^)]+)\)', text)
missing = []
for l in links:
    if l.startswith(('http://', 'https://', '#')):
        continue
    p = (base / l).resolve()
    if not p.exists():
        missing.append((l, str(p)))
print('links', len(links), 'missing', len(missing))
for m in missing:
    print('MISSING', m)

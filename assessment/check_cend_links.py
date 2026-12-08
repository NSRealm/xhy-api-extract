import json, glob
links = json.load(open('frontend-analyzer/out/api-index/frontend-backend-links.json', encoding='utf-8'))
used = set()
for page, edges in links.get('pageToBackend', {}).items():
    for e in edges:
        rid = e.get('backendRouteId')
        if rid:
            used.add(rid)
bcs = [json.load(open(p, encoding='utf-8')) for p in glob.glob('contract-analyzer/out/contracts/*/routes/*.json')]
cend = [b for b in bcs if b['route']['resolvedPath'].startswith(('/mina/', '/mms/', '/pcWeb/'))]
used_cend = [b for b in cend if b['routeId'] in used]
print('C-end-prefixed routes:', len(cend), 'used by console links:', len(used_cend))
print('samples:', [(b['route']['resolvedPath']) for b in used_cend[:8]])

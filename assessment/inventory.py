import json, glob, os, collections

def jload(p):
    with open(p, encoding='utf-8') as f:
        return json.load(f)

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
fe = os.path.join(root, 'frontend-analyzer', 'out')
be = os.path.join(root, 'contract-analyzer', 'out')

# frontend page contracts
pcs = [jload(p) for p in glob.glob(os.path.join(fe, 'pages', 'contracts', '*.json'))]
kinds = collections.Counter(p['route']['routeKind'] for p in pcs)
complexity = collections.Counter(p.get('complexity') for p in pcs)
flows = [len(p.get('apiCalls', [])) for p in pcs]
print('FE page contracts:', len(pcs), dict(kinds), dict(complexity))
print('FE apiCalls total:', sum(flows), 'pages with 0:', sum(1 for x in flows if x == 0))

# narratives
ns = [jload(p) for p in glob.glob(os.path.join(fe, 'pages', 'narratives', '*.json'))]
gen = collections.Counter(n.get('generationMode') for n in ns)
nflows = collections.Counter(len(n.get('userFlows', [])) for n in ns)
unc = sum(len(n.get('uncertainties', [])) for n in ns)
print('FE narratives:', len(ns), dict(gen), 'userFlows total:', sum(len(n.get('userFlows', [])) for n in ns))
print('FE narrative flow-count distribution (0/1/2/3+):', sum(1 for n in ns if len(n.get('userFlows', [])) == 0), sum(1 for n in ns if len(n.get('userFlows', [])) == 1), sum(1 for n in ns if len(n.get('userFlows', [])) == 2), sum(1 for n in ns if len(n.get('userFlows', [])) >= 3))
print('FE narrative uncertainties total:', unc, 'mean:', round(unc / len(ns), 2))

# frontend contracts: backend match status
match = collections.Counter()
unmatched_paths = []
for p in pcs:
    for c in p.get('apiCalls', []):
        st = c.get('backendMatch', {}).get('status')
        match[st] += 1
        if st != 'MATCHED_EXACT':
            unmatched_paths.append((p['pageId'], c.get('normalizedPath'), st))
print('FE apiCall backend match:', dict(match))
print('FE unmatched examples:', unmatched_paths[:8])

# backend route contracts
bcs = []
for p in glob.glob(os.path.join(be, 'contracts', '*', 'routes', '*.json')):
    bcs.append(jload(p))
print('BE route contracts:', len(bcs))
svc = collections.Counter(b['service']['module'] for b in bcs)
auth = collections.Counter(b.get('authLevel') for b in bcs)
bcomplex = collections.Counter(b.get('behaviorClosure', {}).get('complexity') for b in bcs)
print('BE services:', dict(svc))
print('BE auth levels:', dict(auth))
print('BE complexity:', dict(bcomplex))
print('BE with write tables:', sum(1 for b in bcs if b.get('behaviorClosure', {}).get('tablesWritten')))
print('BE with outbound feign:', sum(1 for b in bcs if b.get('behaviorClosure', {}).get('outboundFeign')))
print('BE with request params:', sum(1 for b in bcs if b.get('request', {}).get('parameters')))

# backend narratives
bns = [jload(p) for p in glob.glob(os.path.join(be, 'contracts', '*', 'narratives', '*.json'))]
print('BE narratives:', len(bns))
bunc = sum(len(n.get('uncertainties', [])) for n in bns)
print('BE narrative uncertainties total:', bunc, 'mean:', round(bunc / len(bns), 2))
print('BE narrative steps total:', sum(len(n.get('steps', [])) for n in bns), 'mean:', round(sum(len(n.get('steps', [])) for n in bns) / len(bns), 2))
print('BE narratives with 0 sideEffects:', sum(1 for n in bns if not n.get('sideEffects')))
print('BE narratives with >=3 uncertainties:', sum(1 for n in bns if len(n.get('uncertainties', [])) >= 3))

# enum dict
enum = jload(os.path.join(fe, 'consumer-fields', 'ui-enum-dictionary.json'))
print('UI enum groups:', enum['counts']['totalEnumGroups'], 'entries:', sum(len(e['entries']) for e in enum['entries']))
owners = collections.Counter(e['ownerType'] for e in enum['entries'])
print('UI enum owners:', dict(owners))

# domain journeys
for p in glob.glob(os.path.join(fe, 'domains', '*', 'JOURNEYS.md')):
    print('journey:', os.path.basename(os.path.dirname(p)), os.path.getsize(p))

import json, glob, collections
bcs = [json.load(open(p, encoding='utf-8')) for p in glob.glob(r'contract-analyzer/out/contracts/*/routes/*.json')]
params = [p for b in bcs for p in b.get('request', {}).get('parameters', [])]
print('params', len(params), 'with doc', sum(1 for p in params if p.get('doc')))
rs = [r for b in bcs for r in b.get('responses', []) if r.get('trigger') == 'return']
print('return responses', len(rs))
generic = withprops = arraydata = scalar = other = 0
for r in rs:
    data = (r.get('bodySchema') or {}).get('properties', {}).get('data') or {}
    if not isinstance(data, dict):
        other += 1
    elif data.get('additionalProperties') is True and not data.get('properties'):
        generic += 1
    elif data.get('properties'):
        withprops += 1
    elif data.get('type') == 'array':
        arraydata += 1
    else:
        scalar += 1
print('generic object', generic, 'with explicit props', withprops, 'array', arraydata, 'scalar/other', scalar, other)
# request bodies
bodies = [b for b in bcs if b.get('request', {}).get('body')]
print('routes with request body', len(bodies))
# fields descriptions in request body schema
def walk(schema):
    n = 0
    props = (schema or {}).get('properties') or {}
    for k, v in props.items():
        if isinstance(v, dict):
            n += 1 if v.get('description') else 0
            n += walk(v)
    return n
print('request body described props', sum(walk(b.get('request', {}).get('body')) for b in bodies))
# response explicit property descriptions
print('response described props', sum(walk(r.get('bodySchema')) for r in rs))

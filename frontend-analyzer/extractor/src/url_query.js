function constantBinding(node, scope) {
  if (node?.type !== 'Identifier') return null;
  const binding = scope?.getBinding(node.name);
  if (!binding?.constant || !binding.path.isVariableDeclarator()) return null;
  const init = binding.path.node.init;
  return init && init.end < node.start ? binding : null;
}

function queryKeys(text) {
  const query = text.slice(text.indexOf('?') + 1).split('#', 1)[0];
  return [...new Set([...query.matchAll(/(?:^|&)([A-Za-z_$][\w.$-]*)=/g)].map((match) => match[1]))];
}

function stringPatterns(node, scope) {
  switch (node?.type) {
    case 'StringLiteral':
      return [node.value];
    case 'TemplateLiteral':
      return [node.quasis.map((part) => part.value.cooked).join('{*}')];
    case 'BinaryExpression':
      if (node.operator === '+') {
        const right = stringPatterns(node.right, scope);
        return stringPatterns(node.left, scope).flatMap((left) => right.map((part) => left + part));
      }
      break;
    case 'ConditionalExpression':
      return [...stringPatterns(node.consequent, scope), ...stringPatterns(node.alternate, scope)];
    case 'Identifier': {
      const binding = constantBinding(node, scope);
      if (binding) return stringPatterns(binding.path.node.init, binding.path.scope);
      break;
    }
  }
  return ['{*}'];
}

function staticQueryFields(node, scope) {
  const patterns = stringPatterns(node, scope);
  if (!patterns.every((pattern) => pattern.startsWith('?'))) return null;
  const keys = patterns.map(queryKeys);
  return keys[0].filter((key) => keys.every((branch) => branch.includes(key)));
}

function queryArguments(args, scope) {
  return args.flatMap((arg, index) => {
    const fields = staticQueryFields(arg, scope);
    if (fields !== null) return [{ index, fields }];

    const binding = constantBinding(arg, scope);
    if (binding?.referencePaths.some((ref) => ref.node.start < arg.start)) return [];
    const object = binding ? binding.path.node.init : arg;
    const objectScope = binding ? binding.path.scope : scope;
    if (object.type !== 'ObjectExpression' || object.properties.some((p) => p.type !== 'ObjectProperty' || p.computed)) {
      return [];
    }

    const properties = new Map();
    for (const prop of object.properties) {
      const name = prop.key.name ?? prop.key.value;
      properties.set(name, staticQueryFields(prop.value, objectScope));
    }
    return [...properties].filter(([, keys]) => keys !== null)
      .map(([property, keys]) => ({ index, property, fields: keys }));
  });
}

module.exports = { queryArguments, queryKeys, staticQueryFields };

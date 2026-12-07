# `/project/declarationNumberingRules` — 项目评审 > 申报编号规则配置

- **`pageId`**：`project__declarationNumberingRules` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/declarationNumberingRules.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3498-L3505`

## 一、页面概览

「申报编号规则配置」页（/project/declarationNumberingRules）位于「项目评审 -> 申报编号规则配置」，是一个薄壳页：模板只有共享组件 no-rule（comp__components__noRule__noRule），把固定的 title="申报编号规则"、:no-rule-type="6"、:tag-type="14"、:display-types="[1, 2, 3, 5]" 与 created 中从 $route.query.id 取得的 :extend-id（申报ID）透传给它，编号规则的增删改查及配套下拉数据均由该组件内部发起（组件 apiCallCount=11，并非全部在进入页面时下发），本页自身不直接发起任何后端请求。created 在缺少 id 时仅 $message.error('缺少申报id')，既不跳转也不阻断渲染。左侧菜单显隐由后端 res.path 动态重算，路由要求登录态且无 meta.adminPerm 硬权限限制。本页没有自有按钮、表单或事件绑定，userFlows 为空。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 申报编号规则配置」进入 /project/declarationNumberingRules；实际入口通常是项目申报设置页（declarationSetting.vue 的 goDeclarationNumberingRules）以 query.id 携带申报ID跳转；登录后也可直接输入 URL 访问（缺 id 时页面提示「缺少申报id」）。
- **URL 参数**：id=申报ID：created 中读取 this.$route.query.id 赋给 this.declarationId，作为 no-rule 组件的 :extend-id 透传；为空时 $message.error('缺少申报id')，页面继续渲染

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/declarationNumberingRules`） · 静态隐藏：`False`
- 静态路由表该项未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden: false、hardcodedHiddenOverrides 为空）
- 左侧导航显隐由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /project/declarationNumberingRules 时左侧菜单显示，未下发时隐藏
- 上述 hidden 只作用于左侧菜单渲染，不改变 loadChamberRoutes 中 asyncRouterMap 的全量 addRoutes 注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 名单内且 requiresLogin 为 true：permission.js 第 158 行只对 whiteList 路径直接 next()，本路由不命中；第 160 行在 shId / adminId / Authorization 任一缺失时 next({ path: '/login' })，未登录访问会被重定向到登录页
- 登录后 loadChamberRoutes 把 asyncRouterMap 全量 addRoutes 注册，beforeEach 不按后端菜单路径裁剪 URL 直达；本路由没有 meta.adminPerm，第 173–176 行「非超管重定向 /dashboard/home」不会作用到本页

### 2.3 页内控件门控（`uiElementGuards`）
- 页面无自有按钮、搜索框、Tab 或表单：<template> 中只有一个 <no-rule> 组件节点，所有可见控件（规则列表、新增/编辑/删除入口等）均由 no-rule 内部渲染
- no-rule 接收固定属性 title="申报编号规则"、:no-rule-type="6"、:tag-type="14"，以及计算属性 computedDisplayTypes（恒为 [1, 2, 3, 5]：1 固定、2 递增、3 变量(年/月/日)、5 固定-分类；源码注释说明序号仍共用一套、不开放按类型递增）
- :extend-id="declarationId"：declarationId 初值为空串，只在 created 读到 $route.query.id 后才有值，因此缺 id 时组件以空 extend-id 挂载；本页无 loading/空态守卫

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 读取 this.$route.query.id 赋给 this.declarationId（随后作为 no-rule 的 :extend-id 传入），并判断 if (!this.declarationId) 成立时执行 this.$message.error('缺少申报id')；本页没有 getList 之类的请求方法，模板随即挂载唯一的 no-rule 组件（computedDisplayTypes 同期求值为 [1, 2, 3, 5]）。；结果：no-rule 以 extend-id=申报ID 挂载并自行加载该申报的编号规则（组件内部的 11 个接口由共享组件发起）；缺少 id 时组件仍照常渲染，只是 extend-id 为空，并弹出一次「缺少申报id」错误提示。 （证据：`src/views/project/declaration/declarationNumberingRules.vue#L27-L32`, `src/views/project/declaration/declarationNumberingRules.vue#L3-L4`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__noRule__noRule`（`src/components/noRule/noRule.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__noRule__noRule（no-rule）`：页面唯一主体为共享编号规则组件 no-rule：title="申报编号规则"、:no-rule-type="6"、:tag-type="14"、:display-types="computedDisplayTypes"、:extend-id="declarationId"；规则查询与新增/编辑/删除等接口（getMemberNoRules、getNoRuleDetail、memberJobList、getNoJobLevelRoleList、projectTypes、delMemberNoRule 等；组件 apiCallCount=11）全部由组件内部发起，且并非全部在挂载时下发：getMemberNoRules、getVarFields 随组件 created 无条件调用，projectTypes 仅在带 extend-id 时调用，getNoRuleDetail、新增/编辑/删除、memberJobList 需用户操作触发，类型 4 的 getNoJobLevelRoleList 在本页 display-types=[1,2,3,5] 下不会被选到。（`src/views/project/declaration/declarationNumberingRules.vue#L1-L6`）

- **边界/异常**：URL 未携带 id（this.$route.query.id 为空串或 undefined） → created 中 if (!this.declarationId) 成立，弹出 $message.error('缺少申报id')；页面不跳转、不阻断渲染，no-rule 仍以空 extend-id 挂载，编号规则无法关联到具体申报对象。（`src/views/project/declaration/declarationNumberingRules.vue#L27-L32`, `src/views/project/declaration/declarationNumberingRules.vue#L3-L4`）
- **边界/异常**：从地址栏直达 /project/declarationNumberingRules 且缺少 id → 本页只提示一次「缺少申报id」并留在当前路由，没有像上游 declarationSetting.vue 那样 $router.push 回 /project/declarationList 的兜底跳转，用户需自行返回。（`src/views/project/declaration/declarationNumberingRules.vue#L28-L31`, `src/views/project/declaration/declarationSetting.vue#L69-L73`）
- **边界/异常**：computedDisplayTypes 无任何输入依赖，恒返回 [1, 2, 3, 5] → no-rule 只开放固定、递增、变量(年/月/日)、固定-分类四类编号段类型；源码注释明确「序号仍共用一套，不开放按类型递增」，其余编号段类型在本页不可配置。（`src/views/project/declaration/declarationNumberingRules.vue#L21-L25`）
- **边界/异常**：mounted 钩子与 methods 均为空实现 → 本页没有自有交互逻辑、没有死代码方法，也没有任何页面级 loading/空态处理；所有按钮、弹窗与请求行为都由 no-rule 组件内部承担，页面本身在 created 完成后只剩属性透传。（`src/views/project/declaration/declarationNumberingRules.vue#L33-L37`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 no-rule（comp__components__noRule__noRule，apiCallCount=11）的内部实现未在入口切片内展开：规则列表查询、新增/编辑/删除弹窗、分页与失败提示均由组件自身完成，本页只负责透传 title / no-rule-type / tag-type / display-types / extend-id 五个属性，因此组件内部交互的完整细节（如弹窗、分页、失败提示文案）未在本页展开，本页仅记录可静态确认的接口调用点清单。（`src/views/project/declaration/declarationNumberingRules.vue#L3-L4`, `src/views/project/declaration/declarationNumberingRules.vue#L9-L14`）
- **[runtime_dependent]**（`refId=None`）：本页编号规则完全依赖 URL query.id：缺少 id 时只弹出一次「缺少申报id」错误提示、不跳转，也没有默认申报来源，组件以空 extend-id 工作，最终表现为空列表还是组件内报错取决于 no-rule 对空 extendId 的处理，本页切片无法确定。（`src/views/project/declaration/declarationNumberingRules.vue#L28-L31`, `src/views/project/declaration/declarationNumberingRules.vue#L3-L4`）

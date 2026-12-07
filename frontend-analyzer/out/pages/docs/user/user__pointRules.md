# `/user/pointRules` — 会员管理 > 积分规则

- **`pageId`**：`user__pointRules` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/active/pointRules.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1263-L1271`

## 一、页面概览

「积分规则」页面位于「会员管理 → 积分规则」（路由 `/user/pointRules`），用于管理用户积分、会员积分与专家积分三类积分规则的新增、编辑与删除，支持固定积分、积分范围、按身份设置（含会费缴纳日期权重）及自定义设置四种计分规则类型。该路由静态配置 `meta.hidden: true` 且受后端 `res.path` 控制菜单显隐，但 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达。页面首屏读取路由查询参数 `pointType`，并发拉取规则分页列表与协会会员等级列表，通过弹窗完成规则提交与校验。

## 二、四层权限与入口约束

- **访问入口**：通常从会员积分/活跃度管理页携带 `?pointType=1|2|3` 跳转进入，或由已登录管理员直接通过 URL `/user/pointRules` 访问（左侧菜单静态隐藏）。
- **URL 参数**：pointType（query，可选）：初始选中的积分类型（`1` 用户积分、`2` 会员积分、`3` 专家积分），在 `created` 中通过 `Number(this.$route.query.pointType) ?? 1` 读取。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/pointRules`） · 静态隐藏：`True`
- 路由配置 `meta.hidden = true`（静态隐藏），且位于 `asyncRouterMap` 受后端 `res.path`（`/user/pointRules`）控制左侧菜单显隐，仅影响左侧导航展示。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 无 `meta.adminPerm` 级别限制，无 `proRouter` 物理路由裁剪，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 编辑已有规则时（`!!ruleObj.id`），弹窗内「规则类型」下拉框禁用不可修改。
- 「按身份设置」（`scoreRuleType === 3`）选项仅在弹窗「积分类型」为会员积分（`ruleObj.pointType === 2`）时显示；切换为 `pointType === 1` 时会自动清空已选的 `scoreRuleType === 3`。
- 弹窗表单项按 `ruleObj.scoreRuleType` 条件渲染：`1` 渲染固定积分分值、`2` 渲染最小/最大积分范围、`3` 渲染各职务/单位员工分值及日期权重规则列表、`99` 渲染自定义描述-分值键值对列表。
- 权重规则列表中，开始日期始终禁用（首段固定 `01-01`，后续段取上一段截止日）；仅最后一段的截止日期选择器可编辑且显示「删除」按钮；仅当列表为空或最后一段截止日不为 `12-31` 时显示新增按钮及「剩余日期权重不变」提示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（共 5 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `$route.query.pointType` 解析初始 `pointType`，调用 `getPointRuleList()` 请求 `pointRuleList({ shId, page, size, pointType })` 加载当前类型积分规则分页列表。（覆盖 `callId`: user__pointRules__c001__pointRuleList）；结果：成功时将 `data.list` 和 `data.total` 写入 `ruleList` 与 `total`；失败时弹出 warning 提示。 （证据：`src/views/member/memberList/active/pointRules.vue#L269-L274`, `src/views/member/memberList/active/pointRules.vue#L283-L296`）
2. **[created]** 条件：无条件 → 调用 `getJobList()` 请求 `memberJobList({ shId, forbidden: false })` 拉取协会未禁用的职务/会员等级列表，供「按身份设置」规则类型表单项使用。（覆盖 `callId`: user__pointRules__c002__memberJobList）；结果：成功时将 `data.list` 写入 `jobList`；失败时弹出 warning 提示。 （证据：`src/views/member/memberList/active/pointRules.vue#L273`, `src/views/member/memberList/active/pointRules.vue#L306-L310`）

## 四、用户核心交互流

### 切换积分类型筛选与分页查询规则（`filter_and_paginate`）
- **触发入口**：`积分类型下拉框 / 分页器` / `@change="handleChangeType" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/memberList/active/pointRules.vue#L6-L10`, `src/views/member/memberList/active/pointRules.vue#L76-L78`）
  1. 条件：切换积分类型或每页条数时重置 `page = 1`，翻页时保持当前筛选 → 调用 `getPointRuleList()` 重新请求 `GET /admin/point/ruleList`。（`callId`: user__pointRules__c001__pointRuleList） → 结果：刷新当前积分类型下的规则列表与总数。 （`src/views/member/memberList/active/pointRules.vue#L283-L296`, `src/views/member/memberList/active/pointRules.vue#L321-L328`, `src/views/member/memberList/active/pointRules.vue#L474-L477`）

### 新增或编辑积分规则（含按身份权重与自定义规则项）（`add_or_edit_point_rule`）
- **触发入口**：`添加规则 / 编辑 / 确 定` / `@click="addRule" / @click="updateRule(scope.row)" / @click="submit()"`（`src/views/member/memberList/active/pointRules.vue#L14`, `src/views/member/memberList/active/pointRules.vue#L70`, `src/views/member/memberList/active/pointRules.vue#L217`）
- **前置条件**：必须填写 `pointType`、`title`、`scoreRuleType`，`scoreLimit` 不可为 `0`。；不同 `scoreRuleType` 需满足各自校验：固定积分 `score` 非空非 0；范围积分 `maxScore > minScore`；按身份设置若配置了权重段则末段 `deadline` 必填且后段截止日须大于前段；自定义设置至少一条且描述与分值均必填。
  1. 条件：点击「添加规则」或行内「编辑」按钮 → 新增时初始化 `ruleObj`（沿用当前筛选 `pointType`、`limitType = 2`）及各职务/`employee` 分值映射；编辑时回填行数据、`scoreRuleConfig`、`memberFeeWeightList` 或 `scoreRuleConfigList`，并打开弹窗 `updateVis = true`。表单内可动态增删权重时间段（`addMemberFeeRuleWeight`/`delMemberFeeRuleWeight`/`changeFeeWeight`）或自定义规则项（`addScoreRuleConfigList`/`delScoreRuleConfig`），所有数值输入通过 `editInput` 限制最多两位小数。 → 结果：打开「添加积分规则」或「编辑积分规则」弹窗并完成表单编辑与前置输入约束。 （`src/views/member/memberList/active/pointRules.vue#L277-L281`, `src/views/member/memberList/active/pointRules.vue#L298-L303`, `src/views/member/memberList/active/pointRules.vue#L329-L377`, `src/views/member/memberList/active/pointRules.vue#L435-L490`）
  2. 条件：点击「确 定」并通过前端校验 → 执行 `submit()` 组装参数 JSON，依据 `params.id` 是否存在动态选用 `pointRuleUpdate` 或 `pointRuleAdd` 提交；成功后调用 `getPointRuleList()` 并关闭弹窗。（`callId`: user__pointRules__c001__pointRuleList, user__pointRules__c004__pointRuleAdd, user__pointRules__c005__pointRuleUpdate） → 结果：若保存返回 `errno !== 0` 则弹出 warning 并保留弹窗；成功时关闭弹窗并刷新规则列表。 （`src/views/member/memberList/active/pointRules.vue#L379-L433`）

### 删除积分规则（`delete_point_rule`）
- **触发入口**：`删除` / `@click="delRule(scope.row)"`（`src/views/member/memberList/active/pointRules.vue#L71`）
- **前置条件**：需通过 `$confirm('确认要删除吗?')` 二次确认。
  1. 条件：用户确认删除 → 调用 `pointRuleDel({ id: row.id })` 执行删除。（`callId`: user__pointRules__c003__pointRuleDel） → 结果：按返回 `errno` 弹出成功或警告提示。 （`src/views/member/memberList/active/pointRules.vue#L312-L315`）
  2. 条件：仅在 `res.errno === 0` 成立时 → 若当前 `page > 1` 且本页仅剩 1 条记录则先 `page -= 1`，再调用 `getPointRuleList()` 刷新列表。（`callId`: user__pointRules__c001__pointRuleList） → 结果：列表刷新并避免末页删除后停留空页。 （`src/views/member/memberList/active/pointRules.vue#L316-L319`）

### 返回上一页（`return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberList/active/pointRules.vue#L15`）
  1. 条件：无条件 → 调用混入方法 `returnBack()` 关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：关闭当前视图页签并返回来源页面。 （`src/views/member/memberList/active/pointRules.vue#L15`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__pointRules__c001__pointRuleList` | getPointRuleList | `GET /admin/point/ruleList` | `36c190292db3f772f3588ce4a05f74374815b86e6ba37b191282a40b6cdf7263` | - | `src/views/member/memberList/active/pointRules.vue#L290` |
| `user__pointRules__c002__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/active/pointRules.vue#L307` |
| `user__pointRules__c003__pointRuleDel` | 删除 | `POST /admin/point/deleteRule` | `facd6781bb69acb9d4055a1662a05d176e01e2e89f12edc1dee7acfab966b280` | - | `src/views/member/memberList/active/pointRules.vue#L314` |
| `user__pointRules__c004__pointRuleAdd` | 确 定 | `POST /admin/point/addRule` | `cc96ab13bf79c10d4ae9ca11c11ae0bec7a66819a1e13730518b941b52dbdc43` | else of if (params.id) | `src/views/member/memberList/active/pointRules.vue#L429` |
| `user__pointRules__c005__pointRuleUpdate` | 确 定 | `POST /admin/point/updateRule` | `b46463a19443291fde0d5f0d659926313bc021380f07884d64bc661ee0270768` | if (params.id) | `src/views/member/memberList/active/pointRules.vue#L429` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__pointRules__c001__pointRuleList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/active/pointRules.vue#L293` |
| `user__pointRules__c001__pointRuleList` | `data.total` | `total` | 是 | - | `src/views/member/memberList/active/pointRules.vue#L294` |
| `user__pointRules__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/active/pointRules.vue#L309` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/point/deleteRule`：删除指定 `id` 的积分规则并刷新规则分页列表。（`src/views/member/memberList/active/pointRules.vue#L312-L320`）
- **[api_mutation]** `src/api/point.js#pointRuleAdd / src/api/point.js#pointRuleUpdate`：通过条件引用 `const api = params.id ? pointRuleUpdate : pointRuleAdd` 提交新增或更新后的积分规则 JSON。（`src/views/member/memberList/active/pointRules.vue#L427-L433`）

- **边界/异常**：URL 未传 `pointType` 查询参数时直达 `/user/pointRules` → `created` 中执行 `Number(this.$route.query.pointType) ?? 1`，由于 `Number(undefined)` 为 `NaN` 且 `??` 仅兜底 `null/undefined`，会导致 `this.pointType` 变为 `NaN` 并传入首次 `pointRuleList` 查询。（`src/views/member/memberList/active/pointRules.vue#L270-L271`, `src/views/member/memberList/active/pointRules.vue#L288`）
- **边界/异常**：新增规则弹窗在编辑过「按身份设置」规则后再次打开 → `addRule()` 重置了 `ruleObj`、`scoreRuleConfig`、`scoreRuleConfigList`，但未重置 `memberFeeWeightList`，可能导致上次编辑的权重段残留至新增弹窗。（`src/views/member/memberList/active/pointRules.vue#L329-L355`, `src/views/member/memberList/active/pointRules.vue#L446`）
- **边界/异常**：权重规则选择的截止日期早于或等于开始日期（首段为 `01-01`，后续段为前一段 `deadline`），或权重值超出 `0~10` → `changeFeeWeight` 清空该段 `deadline` 并提示「选择时间要大于开始时间！」；权重输入框通过内联 `oninput` 将输入截断在 `[0, 10]`。（`src/views/member/memberList/active/pointRules.vue#L183-L185`, `src/views/member/memberList/active/pointRules.vue#L478-L490`）

## 八、待核实项与不确定性

- 无显式不确定项。

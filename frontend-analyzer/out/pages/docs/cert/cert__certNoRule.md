# `/cert/certNoRule` — 证书管理 > 证书编号规则

- **`pageId`**：`cert__certNoRule` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certNoRule.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3231-L3238`

## 一、页面概览

「证书编号规则」页（/cert/certNoRule）位于「证书管理 -> 证书编号规则」，是单个证书模板的编号分段规则配置入口。页面本身只有 39 行：没有任何后端调用、没有自有按钮，仅在 created 中从 URL query 读取 certId / certName，用 computed title 拼出「证书模板：<certName>」，再把 certId 作为 extendId 交给共享组件 no-rule 承载整页内容；规则的列表、添加分段、编辑、删除、返回等交互与该组件的 11 个接口都发生在组件内部。左侧菜单显隐由后端 res.path 动态重算（仅影响导航展示），但登录后可直接 URL 直达，且本路由无 meta.adminPerm 级别限制。

## 二、四层权限与入口约束

- **访问入口**：主要由「证书管理 -> 证书模板」列表页（cert__certList）中 shId !== 0 的非默认证书行、操作列的「字段」按钮进入 cert__certSet 后，再点该页字段表格操作列里 fieldProperty === 'certNo'（证书编号）那一行的「规则」按钮跳转（携带 certId、certName）；也可通过左侧导航「证书管理 -> 证书编号规则」进入，或由已登录管理员直接输入 URL 访问。
- **URL 参数**：certId=证书模板 ID（this.$route.query.certId，写入 data.certId 并作为 no-rule 组件的 extendId → subjectId）；certName=证书模板名称（写入 data.certName，computed title 以此拼出「证书模板：<certName>」）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certNoRule`） · 静态隐藏：`False`
- 静态路由表中该子路由只声明了 path / name / component / meta.title（「证书编号规则」），没有静态隐藏标记（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色菜单重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, path)，即后端菜单返回 /cert/certNoRule 时左侧显示、未返回时隐藏；该计算只改导航展示，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在白名单 whiteList 内且 requiresLogin: true，未登录时 permission.js 第 160–168 行判断 !getShId() || !getAdminId() || !getAuthorization() 成立，重定向至 /login（本地 hiddenXhy === '1' 时附带 query.type=1）
- 登录后 beforeEach 先经 loadChamberRoutes 取回角色菜单，再由 getAddRoute 把 asyncRouterMap 全量 addRoutes 注册，守卫只按登录态与 to.matched[].meta.adminPerm 拦截，不按后端菜单路径拦截 URL 直达
- 本路由没有 meta.adminPerm（adminPermGuardLevel: None），getAddRoute 也不做 proRouter 物理裁剪，因此任何已登录管理员都可直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页面自身不渲染任何按钮 / 区块 / 弹窗：模板只有一个 div 包着 <no-rule>，无 v-if / v-show / :disabled 条件
- 共享组件以固定参数挂载：:title="title"（computed）、:noRuleType="1"、:displayTypes="[1, 2, 3]"、:extendId="certId"，未做权限或数据状态判断
- 页面标题由 computed title 计算为 '证书模板：' + this.certName；created 把 $route.query.certName 直接赋给 data（data 初值 '' 会被覆盖），query 未携带 certName 时该值为 undefined，标题会渲染成「证书模板：undefined」；只有 query 显式为空串（?certName=）时才显示「证书模板：」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中执行 let {certId, certName} = this.$route.query，再分别赋值 this.certId = certId、this.certName = certName；本页没有其他钩子（无 mounted / activated / watch），也不调用任何接口。；结果：computed title 变为「证书模板：<certName>」，并把 certId 通过 :extendId 传给 no-rule，组件据此以 subjectId 过滤对应证书模板的编号分段（无规则 CRUD 由组件内部自行加载）。 （证据：`src/views/cert/certNoRule.vue#L30-L34`, `src/views/cert/certNoRule.vue#L25-L29`, `src/views/cert/certNoRule.vue#L3-L8`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__noRule__noRule`（`src/components/noRule/noRule.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__noRule__noRule`：整页主体由共享组件 no-rule（src/components/noRule/noRule.vue）承担：以 title=「证书模板：<certName>」、noRuleType=1、displayTypes=[1,2,3]、extendId=certId 挂载后，由组件内部渲染编号分段表格与「添加分段」「返回」（returnBack() 先 this.$closeTagView() 再 this.$router.go(-1)）等按钮；组件内部共 apiCallCount=11 个接口调用点，但首屏挂载只会发出其中 3 个：组件 async created 依次 await getVarFields（getCategoryFields，displayTypes 含 3 时）→ getMemberNoRules（getList）→ projectTypes（getProjectTypeList，tagType=14 且 extendId 非空时）；其余 getNoRuleDetail、memberJobList、getNoJobLevelRoleList、delMemberNoRule、addMemberNoRule / updateMemberNoRule、updateNoRuleSort 等由编辑 / 删除 / 确定 / 拖拽排序按条件触发。（`src/views/cert/certNoRule.vue#L3-L8`, `src/components/noRule/noRule.vue#L8-L9`, `src/components/noRule/noRule.vue#L479-L482`）
- **[other]** `no-rule 组件的 extendId → subjectId 过滤`：组件 getList() 中 assemble 的 query 为 {shId, noRuleType, page: 1, size: 0, ...(extendId && {subjectId: extendId})}，即本页传入的 certId 只有在非空时才会作为 subjectId 上送，决定规则是「某证书模板专属」还是「全局无主体」。（`src/components/noRule/noRule.vue#L282-L290`）

- **边界/异常**：URL 未携带 certId 或 certName（例如手动清空 query 直达 /cert/certNoRule） → created 无条件把 $route.query 的 certId / certName 赋给 data（data 初值 '' 被覆盖），query 缺失时二者为 undefined：computed title 渲染成「证书模板：undefined」；no-rule 的 extendId 收到 undefined 时按 prop 默认值变成空串，组件 getList 时 ...(extendId && {subjectId: extendId}) 不生效，规则请求不带 subjectId；本页 created 没有任何兜底请求或提示。（`src/views/cert/certNoRule.vue#L20-L23`, `src/views/cert/certNoRule.vue#L30-L34`, `src/components/noRule/noRule.vue#L282-L290`）
- **边界/异常**：页面 data 中声明了 certFormId: ''，但模板与脚本均未使用 → 属历史遗留死数据，不影响任何行为。（`src/views/cert/certNoRule.vue#L18-L24`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页契约 apiCalls 为 0 条：规则列表、添加分段、编辑、删除与「返回」全部封装在共享组件 no-rule 内（组件自带 11 个接口，含 getMemberNoRules / getNoRuleDetail / memberJobList / getNoJobLevelRoleList / projectTypes / delMemberNoRule），未展开在入口切片中；页面模板本身没有任何 @click / @change / @submit 绑定，因此本页 userFlows 为空数组。（`src/views/cert/certNoRule.vue#L1-L10`, `src/components/noRule/noRule.vue#L8-L9`）
- **[runtime_dependent]**（`refId=None`）：页面可用性完全依赖上游跳转携带的 certId：created 只做 $route.query 赋值，没有校验、没有兜底接口、也没有空态提示；从 cert__certSet 的「规则」按钮正常进入时 query 会带上该值，但若 cert__certSet 自身以缺 id 的地址打开（其 certId 为空串）或直接输入本页地址，则 certId 缺失、data.certId 变成 undefined。（`src/views/cert/certNoRule.vue#L30-L34`, `src/views/cert/certSet.vue#L277-L286`）

# `/form/subFormList` — 子表单设置

- **`pageId`**：`form__subFormList` · **菜单域**：`form` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/form/subFormList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L313-L321`

## 一、页面概览

「子表单设置」页（/form/subFormList，asyncRouterMap 中 /form 下的隐藏子路由）是共享组件 xhy-form 的纯参数壳页：全部数据读取与字段/子表单配置能力都由 xhy-form 内部发起（组件目录记录其 25 个接口调用点），本页自身没有任何 apiCalls，因此第四层后端鉴权摘要为 null。页面在 created 中把 $route.query 的 refForm / title / showType / openEdit / showFieldId 分别写入 data.formId / showTitle / showType / openEdit / showFieldId；模板只把 formId、showTitle、openEdit 与由 showType 计算的 formTypes 作为 props 传给 xhy-form，另以静态属性 hasSubForm、showFieldId 传入（data.showFieldId 并未绑定），其中 showType === 2 时 formTypes 返回 ['input', 'inputNum', 'selectMoreTile']，否则返回空数组。该路由静态声明 hidden: true 但没有 meta.adminPerm，左侧菜单是否出现由 permission.js 按后端 res.path 动态重算；它与白名单入口 /subFormList（constantRouterMap，路径无 /form 前缀、复用同一组件）是两个独立注册项，本路由须登录后才能直达。

## 二、四层权限与入口约束

- **访问入口**：没有固定的左侧菜单入口保证：asyncRouterMap 的 /form/subFormList 是否出现在菜单由后端 res.path 是否下发决定。实际进入来自共享表单组件 xhy-form 字段列表操作列的「子表单」按钮（v-if="paramType === 'subForm'" @click.stop="setSubForm(row)"，src/components/xhyForm/xhyForm.vue#L250）；setSubForm 先判 !row.refForm 直接 return（src/components/xhyForm/xhyForm.vue#L2432），否则在顶层窗口 $router.push({path: '/form/subFormList', query: {title: row.fieldName, refForm: row.refForm, showType: this.currentPageShowType || 1, openEdit: this.openEdit || '', showFieldId: this.showFieldId || ''}})；在 iframe 内（window.self !== window.top）则改为打开白名单路径 /subFormList，二者复用同一组件文件。
- **URL 参数**：refForm=子表单的表单ID（赋给 data.formId 后作为 xhy-form 的 :form-id 传入）；title=展示标题（赋给 data.showTitle 后作为 xhy-form 的 :show-title 传入）；showType=调用方 xhy-form 当前页的展示类型（1 常规排列 / 2 表格形式；本页对其取 Number 只用于计算 formTypes，并未把 showType 作为 prop 传给 xhy-form；等于 2 时 formTypes 返回 ['input', 'inputNum', 'selectMoreTile']，否则返回 []）；openEdit=是否可编辑（Boolean(openEdit) 后绑定 :openEdit；query 是字符串，任意非空字符串含 'false' 都会转成 true，未传或空字符串时为 false（setSubForm 在调用方 openEdit 为 false 时正是传 ''））；showFieldId=（Boolean(showFieldId) 赋给 data.showFieldId，但模板以静态属性 showFieldId 传入 xhy-form，因此该 query 参数不改变实际传入值）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/form/subFormList`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js#L313-L321），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：因 child.meta.adminPerm 为空，取 !checkPathExistence(role, route[i].path, menuPath(route[i], child))，即 !checkPathExistence(role, '/form', '/form/subFormList')（第三个参数由 menuPath 拼成绝对路径，不是裸的 'subFormList'）；后端菜单数据返回该路径时左侧菜单显示、未返回时隐藏；该计算只影响左侧导航显隐，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 /form/subFormList 不在 permission.js 第 135 行的 whiteList 免登录白名单内，进入前须通过登录态校验，缺少 shId / adminId / Authorization 时由第 160–168 行重定向至 /login
- 同名路由 /subFormList 由 constantRouterMap 静态注册（src/router/index.js#L266-L273），它与 asyncRouterMap 中的本路由 /form/subFormList 是两个独立注册项：前者在 whiteList 免登录白名单内，本路由不在其中、须登录后访问
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按后端菜单路径拦截 URL 直达，且本路由没有 meta.adminPerm 级别限制：登录态不足时由第 160–168 行重定向 /login，登录后第 170–178 行仅在命中 meta.adminPerm 且当前管理员级别不足时才改跳 /dashboard/home

### 2.3 页内控件门控（`uiElementGuards`）
- xhy-form 没有 v-if 守卫、恒渲染；:form-id="formId" 直接来自 $route.query.refForm（未做空值兜底），:show-title="showTitle" 来自 $route.query.title
- xhy-form 以静态布尔属性 hasSubForm、showFieldId 传入（无值属性经 Boolean prop 转换为真值），:form-types="formTypes"（computed）、:openEdit="openEdit" 来自 data
- formTypes 计算属性：仅在 this.showType === 2 时返回 ['input', 'inputNum', 'selectMoreTile']，否则返回 []；空数组在 xhy-form 中表示「不套白名单」——formTypes.length === 0 走全量分支（当前页非表格形态时列出全部可添加字段类型），只有非空白名单且 xhy-form 自身当前页 showType !== 2 时才按白名单过滤（xhy-form 判断用的是自身 pagesList 的 currentPageShowType，不是本页 query 的 showType）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中从 $route.query 解构 refForm / title / showType / openEdit / showFieldId，并分别赋值：this.formId = refForm、this.showTitle = title、this.showType = Number(showType)、this.openEdit = Boolean(openEdit)、this.showFieldId = Boolean(showFieldId)；随后模板把 formId / showTitle / formTypes（computed）/ openEdit 绑定到 xhy-form，并以静态属性 hasSubForm、showFieldId 传入。；结果：xhy-form 以 query 指定的子表单 ID 与标题渲染；未传 refForm 时 formId 为 undefined，组件拿不到有效表单上下文。 （证据：`src/views/form/subFormList.vue#L1-L5`, `src/views/form/subFormList.vue#L28-L35`, `src/views/form/subFormList.vue#L36-L43`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面唯一内容是共享表单配置组件 xhy-form（hasSubForm 模式）；组件目录记录其 25 个接口调用点（getDataList、classificationList、branchList、previewStatFields、openDefaultPages、getDataSourceOptions 等），覆盖子表单字段的读取与配置写操作，调用点包含页面初始化读取以及选项/数据源查询、保存、映射、导入等由组件内部操作触发的请求，本页不直接发任何请求。（`src/views/form/subFormList.vue#L1-L15`）

- **边界/异常**：URL 未带 refForm → data.formId 被赋为 undefined，:form-id 绑定值为 undefined，xhy-form 的 formId prop 因此回落默认空字符串 ''（src/components/xhyForm/xhyForm.vue#L798-L801），没有有效子表单上下文（页面呈空壳，需由上游 setSubForm(row) 携带 refForm 进入）。（`src/views/form/subFormList.vue#L30-L30`, `src/views/form/subFormList.vue#L3-L3`, `src/components/xhyForm/xhyForm.vue#L798-L801`）
- **边界/异常**：query.openEdit 传字符串 'false' → Boolean('false') === true，页面仍按可编辑处理；只有未传 openEdit（undefined）或传空字符串时 this.openEdit 才为 false（setSubForm 在调用方 openEdit 为 false 时传的就是空字符串 ''）。（`src/views/form/subFormList.vue#L33-L33`, `src/views/form/subFormList.vue#L3-L3`）
- **边界/异常**：query.showFieldId 取任意值（含不传、传 'false'） → data.showFieldId 虽按 Boolean(showFieldId) 计算，但模板以静态属性 showFieldId（而非 :showFieldId）传给 xhy-form；该静态属性对应 Boolean prop，传入值恒为 true，data.showFieldId 的计算结果不影响渲染，该 query 参数不改变实际传入值。（`src/views/form/subFormList.vue#L34-L34`, `src/views/form/subFormList.vue#L3-L3`）
- **边界/异常**：query.showType 缺失或不是数字（Number(showType) 为 NaN / 0） → formTypes 计算属性返回 []，与 showType 未传时一致；但空数组不是「禁用」：传入 xhy-form 后走 formTypes.length === 0 的全量分支（当前页非表格形态时列出全部可添加类型），并不等于只开放 ['input', 'inputNum', 'selectMoreTile'] 三类子表单字段。（`src/views/form/subFormList.vue#L36-L43`）
- **边界/异常**：同一组件被两种入口打开：顶层窗口进入 /form/subFormList，iframe 内进入 /subFormList → 顶层窗口走 asyncRouterMap 的 /form/subFormList（须登录、菜单显隐受 res.path 控制），iframe 内走 constantRouterMap 的白名单 /subFormList（permission.js 第 158 行直接放行）；两条路径复用同一个 src/views/form/subFormList.vue 组件。（`src/components/xhyForm/xhyForm.vue#L2431-L2443`, `src/router/index.js#L266-L273`, `src/permission.js#L135-L135`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 条自有 apiCalls，业务请求均由挂载的共享组件 xhy-form 发起（组件目录记录其 25 个接口调用点，实际发起取决于组件内各调用点守卫与用户操作），故第四层后端鉴权摘要在本页为 null；这些接口的鉴权要求应在 xhy-form 组件自身的行为说明中给出。（`src/views/form/subFormList.vue#L1-L15`）
- **[other]**（`refId=None`）：data.showFieldId 由 query.showFieldId 计算，但模板用静态属性 showFieldId 传入 xhy-form，导致该 query 参数未真正生效；属既有实现细节，本页入口切片内没有其它消费点。（`src/views/form/subFormList.vue#L3-L3`, `src/views/form/subFormList.vue#L34-L34`）

# `/set/branchLabel` — 设置管理 > 分支机构分类

- **`pageId`**：`set__branchLabel` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/branch/branchTagLabel.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3713-L3720`

## 一、页面概览

「分支机构分类」页（/set/branchLabel）位于「设置管理 -> 分支机构分类」，是只做装配的壳容器：模板仅一行 <Tag :type="2"></Tag>，把分支机构分类的列表、新增、编辑、删除、排序与分页全部委托给共享组件 tagComponents/Tag（type=2 对应 tagMap「分支机构分类」）。页面自身没有任何 apiCalls、路由参数、Vuex/Storage 读写与模板事件绑定，连 created/mounted 钩子都不存在，首屏数据由 Tag 组件自身的 created→requestList 发起。左侧菜单显隐由后端 res.path 是否下发 /set/branchLabel 决定，但本路由无 meta.adminPerm，登录后可直接通过 URL 访问。由于本页不直连后端接口，契约未匹配到任何后端路由，故不给出后端鉴权摘要。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 分支机构分类」进入 /set/branchLabel；父级路由 /set（name=set，meta.title「设置管理」）承载左侧框架。另一条真实入边来自「分支机构」设置页 /set/branchSet：顶部「分支机构设置」下拉里的「分类设置」项触发 morePage('set') → this.$router.push('/set/branchLabel')（src/views/set/branchSet.vue#L27-L36、#L544-L550）。本路由与 /set/branchSet 是两个不同页面，此处是分支机构「分类标签」的维护入口。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/branchLabel`） · 静态隐藏：`False`
- 路由静态声明于 asyncRouterMap，未设 hidden、未设 meta.adminPerm（src/router/index.js#L3713-L3720）
- 左侧菜单显隐由 permission.js 第 42-44 行在 ChamberDetail 返回后重算：meta.adminPerm 为空时按 !checkPathExistence(role, '/set', '/set/branchLabel') 赋值 child.meta.hidden —— 后端菜单数据含 /set/branchLabel 时左侧显示，未含时隐藏（仅影响左侧导航，不影响路由注册）
- 父级 /set 的 meta.hidden 由子菜单是否全部隐藏汇总得出（permission.js 第 45-49 行）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内；缺少 shId / adminId / authorization 任一凭证时会被重定向到 /login（permission.js#L158-L168）
- 登录后 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截地址栏直达，本路由无 adminPerm 级别限制，登录用户可直接输入 /set/branchLabel 访问
- proRouter 物理裁剪依赖 productNot 黑名单（当前为空数组）且只作用于会员诚信路由，不裁剪本路由（permission.js#L11-L28）

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板只渲染 <Tag :type="2"></Tag>，自身不含任何 v-if / v-show / :disabled / v-permission 权限判定，只向组件透传 type=2
- 「分类数量：{{ total }}」标题（type !== 15 时文案为「分类」）与主按钮由 Tag 内部渲染：v-if="type === 15" 时为「添加分组」，v-else 时为「添加分类」——本页 type=2 因此显示「添加分类」
- Tag 的「是否显示」开关列仅 v-if="type === 1||type === 16" 渲染，本页 type=2 不渲染该列；「小程序二维码」列仅 v-if="type === 5"，本页也不渲染
- Tag 的「返回」按钮受 config.returnBack 控制，config 默认值为 { returnBack: true }，本页未传 config 因此按钮按默认值渲染
- 「操作」列内的「编辑」「删除」由 Tag 固定渲染（「添加子分类」仅 subCategoryEnabled && isParentRow 时出现，「查询配置」仅 type === 13 时出现），本页不做条件裁剪

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

无首屏初始化动作。

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：本页把分支机构分类的全部交互委托给共享组件 Tag（:type="2"）：顶栏「分类数量」、主按钮「添加分类」、「编辑」「删除」列与 el-pagination 分页均由组件内部渲染；组件自身 created() 调 requestList() 以 {page, size, type: 2, shId} 请求 classificationList 填充表格，属组件内部调用，未计入本页 apiCalls。（`src/views/branch/branchTagLabel.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L233-L238`, `src/components/tagComponents/Tag.vue#L372-L397`）
- **[route_navigation]** `this.$router.go(-1)（Tag 组件 returnBack 内的回退）`：Tag 顶栏「返回」按钮（config.returnBack 默认为 true 时渲染）点击后先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到上一页；该跳转发生在共享组件内部，不计入本页 outboundNavigations。（`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：共享组件 Tag 按 type 分支渲染：type === 15 显示「添加分组」，否则显示「添加分类」；「是否显示」开关列仅 type === 1||type === 16 渲染；「小程序二维码」列仅 type === 5 渲染；「查询配置」仅 type === 13 渲染 → 本页传入 type=2（tagMap 中「分支机构分类」），因此主按钮为「添加分类」，且不出现「是否显示」「小程序二维码」「查询配置」这些列；表头名称取 tagMap[2] = 分支机构分类。（`src/components/tagComponents/Tag.vue#L9-L10`, `src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L61-L74`, `src/components/tagComponents/Tag.vue#L210-L229`）
- **边界/异常**：Tag 的 config 属性未由本页传入 → config 取 props 默认值 { returnBack: true }，因此「返回」按钮会渲染并走 $closeTagView + $router.go(-1)；本页自身没有任何返回/回退调用。（`src/components/tagComponents/Tag.vue#L145-L150`, `src/components/tagComponents/Tag.vue#L11`, `src/views/branch/branchTagLabel.vue#L1-L3`）
- **边界/异常**：分类列表为空（classificationList 返回 errno=0 且 data.list 为空数组、data.total 为 0 或缺失） → 「分类数量」显示 0，表格无数据行，行内「编辑」「删除」按钮随之不渲染；本页自身没有空态提示逻辑，全部由 Tag 组件承担。（`src/components/tagComponents/Tag.vue#L6-L7`, `src/components/tagComponents/Tag.vue#L75-L85`, `src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：shared 组件 Tag 的引用方式：本页只做 <Tag :type="2"></Tag> 装配，不传 apiMethods 覆盖 → 组件的 apiHelper 退回默认实现（addClassification / deleteClassification / classificationList / classificationTree / updateClassification），即本页的分类增删改查全部落到默认接口；这些请求不在本页 apiCalls 内，本页契约的 0-API 结论仅针对页面自身代码。（`src/views/branch/branchTagLabel.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L181-L186`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页的全部业务能力（分类列表查询、添加/编辑分类弹窗、删除二次确认、拖拽排序、分页）都封装在共享组件 tagComponents/Tag 内部，其内部接口（如 classificationList，以及组件 topApiExports 中的 freshCode / getWxCode / changeIsShowStatus——三者分别只在 type=15 表决二维码、type=5 文件库二维码、type=1/16「是否显示」开关的分支下才会被调用，本页 type=2 下均不可达）未在本页源码中展开，本说明只覆盖本页壳容器层的行为。（`src/views/branch/branchTagLabel.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L95-L116`, `src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L38-L59`, `src/components/tagComponents/Tag.vue#L61-L74`）
- **[other]**（`refId=None`）：本页模板不含任何 api 调用，契约 apiCalls 为 0、未匹配到后端路由，故 backendAuthSummary 为 null；实际发往 /admin/... 的分类接口均由挂载的共享组件 Tag 发起，其鉴权与入参见组件侧说明。（`src/views/branch/branchTagLabel.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L233-L238`）

# `/expert/expertDrawNumber` — 专家管理 > 抽取编号

- **`pageId`**：`expert__expertDrawNumber` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertDraw/expertDrawNumber.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3380-L3387`

## 一、页面概览

「抽取编号」页（/expert/expertDrawNumber）位于「专家管理 -> 抽取编号」，是专家抽签现场的取号作业页：左侧展示已产生的抽签结果表格（专家分类 / 专家编号 / 抽取方 / 正式-候补）并支持一键清空、单条移除与导出，右侧设置专家分类、正式/候补、抽取方后点「开始抽签 / 停止抽签」。开始抽签时先用 60ms 定时器让大号数字随机滚动，同时异步请求 /admin/expertExtract/drawOneNumber 取真实编号；再次点击停止时以返回的 resultId 调 /admin/expertExtract/saveDrawResult 落库并刷新列表。左侧菜单显隐由后端 res.path 重算（仅影响导航），已登录用户可直接用 URL 直达；页面不引用任何共享组件，导出成功后 $router.push 跳转导出任务列表 constant__dashboard__exportTaskList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 抽取编号」进入 /expert/expertDrawNumber（异步路由表 asyncRouterMap 注册）；从专家抽签列表页（/expert/expertDrawList，「专家管理 -> 专家抽签」）行内点「抽取编号」按钮（drawNumber）进入时以 query 传入 id（抽取任务 ID）与 title（抽签标题）；已登录用户也可在地址栏直接输入该 URL 进入，此时若无 id 则 extractId 为空。
- **URL 参数**：id=抽取任务 ID，赋值给 this.extractId（来自 $route.query.id）；title=抽签标题，渲染页头「{{ title }} - 抽取编号」并作为导出文件名前缀（来自 $route.query.title，缺省为 ''）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertDrawNumber`） · 静态隐藏：`False`
- 路由静态未隐藏：router/index.js 中该路由的 meta 只声明 title: '抽取编号'（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 重算：无 meta.adminPerm 时取 child.meta.hidden = !checkPathExistence(role, '/expert', '/expert/expertDrawNumber')（L42-L44），即后端 ChamberDetail 下发的 res.path 里含该二级路径时左侧菜单显示，未下发时隐藏；父级「专家管理」目录的 hidden 由子项聚合决定（L45-L49）
- 该重算只影响左侧导航显隐，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入前端 whiteList（permission.js L158 的 whiteList.includes(to.path) 判断不成立），进入前必须有登录态
- 未登录时（getShId / getAdminId / getAuthorization 任一为空）由 L160-L168 重定向到 /login，hiddenXhy === '1' 时附带 query.type=1；已登录则继续
- 已登录后 loadChamberRoutes 按 ChamberDetail 结果把 asyncRouterMap 全量注册（L180-L182 next({ ...to, replace: true })），beforeEach 只用 to.matched[].meta.adminPerm 做管理员级别拦截（L173-L176）；本路由未声明 meta.adminPerm，因此后端是否下发该菜单路径都不影响地址栏直达
- 无针对本路由的物理裁剪门禁（physicalRoutePruningGates 为空），动态路由注册完成后即可直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「一键清空」按钮受 :disabled="!drawResults.length" 控制，抽签结果为空时不可点（expertDrawNumber.vue L16）
- 「开始抽签 / 停止抽签」按钮文案由 isRolling 决定（{{ isRolling ? '停止抽签' : '开始抽签' }}），并受 :disabled="!drawSetting.formalType || !drawSetting.drawParty" 控制（L70-L77）；但 formalType 初值 1、该下拉没有 clearable 无法清空，!drawSetting.formalType 实际恒为 false，真正会触发禁用的只有抽取方为空
- 「导出」按钮模板上未加禁用条件，无数据时由方法内 if (!this.drawResults.length) 前置拦截（L17、L252）
- 表格「正式/候补」列按行数据显示彩色标签：row.formalType === 1 显示「正式」，row.formalType === 2 显示「候补」，其它值不渲染标签（L30-L35）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 条 /admin/expertExtract/* 接口在后端 v1 契约中均匹配到 xhy-api 服务路由，鉴权链为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；令牌由全局 Axios 封装在顶层窗口注入 Authorization 头，并按 FE-HTTP-02/FE-HTTP-03 自动附加 shId 公共参数与 MD5 sign + signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 $route.query 解构 { id, title }，把 id 赋给 this.extractId、title 赋给 this.title（缺省 ''），然后调用 loadDrawResults()：以 GET /admin/expertExtract/drawResults 传 shId=this.$getShId() 与 extractId，errno === 0 时把 res.data?.list || [] 写入 this.drawResults。（覆盖 `callId`: expert__expertDrawNumber__c001__expertExtractDrawResults）；结果：左侧「抽签结果」表格渲染已抽签记录（tagName / drawCode / drawParty / formalType），列表为空时表格无行且「一键清空」按钮保持禁用。 （证据：`src/views/expert/expertDraw/expertDrawNumber.vue#L119-L125`, `src/views/expert/expertDraw/expertDrawNumber.vue#L132-L140`）
2. **[created]** 条件：无条件（与第 1 步在 created 内按源码顺序先后同步发起，两处调用均未 await，请求异步并发完成） → 调用 loadTagOptions()：以 GET /admin/expertExtract/resultList 传 shId、extractId、page: 1、size: 99999 拉取全部结果，把每行 tagName 与 tagIds 按逗号拆分后同下标配对，用 Map 按 tagId 去重生成 this.tagOptions，供右侧「专家分类」下拉的 el-option 使用。（覆盖 `callId`: expert__expertDrawNumber__c002__expertExtractResultlist）；结果：「专家分类」下拉列出结果集中出现过的分类（item.tagName / item.id）；errno !== 0 时方法直接 return，tagOptions 保持空数组，下拉无选项。 （证据：`src/views/expert/expertDraw/expertDrawNumber.vue#L142-L161`, `src/views/expert/expertDraw/expertDrawNumber.vue#L49-L53`）

## 四、用户核心交互流

### 开始抽签并停止取号（滚动数字 → 落库中签编号）（`flow_start_or_stop_draw`）
- **触发入口**：`{{ isRolling ? '停止抽签' : '开始抽签' }}` / `@click="toggleDraw"`（`src/views/expert/expertDraw/expertDrawNumber.vue#L70-L77`）
- **前置条件**：按钮可点：:disabled="!drawSetting.formalType || !drawSetting.drawParty" 不成立；其中 formalType 初值 1 且下拉不可清空、!drawSetting.formalType 恒为 false，实际门槛是抽取方 drawParty 非空；toggleDraw 依据 this.isRolling 分流：false 走 startDraw()，true 走 stopDraw()
  1. 条件：仅在 this.isRolling 为 false（首次点击「开始抽签」）时 → startDraw()：置 isRolling = true、drawnResult = null，启动 setInterval 每 60ms 把 displayNumber 改为 Math.floor(Math.random() * 999) + 1 做滚动动画，同时发起 GET /admin/expertExtract/drawOneNumber，参数 shId、extractId、tagId: this.drawSetting.tagId || undefined（未选分类时不带 tagId）。（`callId`: expert__expertDrawNumber__c003__expertExtractDrawOneNumber） → 结果：右侧大号「专家编号」区域进入 rolling 状态（红色 #f56c6c）快速跳动，抽签请求在后台等待后端返回编号。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L163-L169`, `src/views/expert/expertDraw/expertDrawNumber.vue#L171-L182`, `src/views/expert/expertDraw/expertDrawNumber.vue#L65-L68`）
  2. 条件：仅在 drawOneNumber 返回 errno === 0 时 → 把 res.data 存入 this.drawnResult（内含 drawCode 与 resultId），滚动定时器继续运行，等待用户点击「停止抽签」。 → 结果：此时再点「停止抽签」即可用该 resultId 落库；若提前点击，stopDraw 会以「正在获取随机编号」提示拦截。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L182-L185`）
  3. 条件：仅在 this.isRolling 为 true（点击「停止抽签」）且 drawnResult 非空时 → stopDraw()：先 clearInterval 停止滚动，取 drawnResult.drawCode 显示、isRolling = false，再以 POST /admin/expertExtract/saveDrawResult 传 resultId: this.drawnResult.resultId、formalType: this.drawSetting.formalType、drawParty: this.drawSetting.drawParty 落库。（`callId`: expert__expertDrawNumber__c004__expertExtractSaveDrawResult） → 结果：errno === 0 时提示「抽中编号：{{ drawCode }}」并调用 loadDrawResults() 重新拉取列表，新记录出现在左侧表格；errno !== 0 时只 warning(res.errmsg)，列表不刷新。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L197-L220`）

### 一键清空全部抽签结果（`flow_clear_all_draw_results`）
- **触发入口**：`一键清空` / `@click="clearAllDrawResults"`（`src/views/expert/expertDraw/expertDrawNumber.vue#L16`）
- **前置条件**：按钮可点：:disabled="!drawResults.length" 不成立（列表非空）；点击后弹出 $confirm(`确定清空全部 ${this.drawResults.length} 条抽签结果吗？此操作不可恢复。`, '一键清空', { type: 'warning' })
  1. 条件：仅在确认框被确认后 → 以 POST /admin/expertExtract/clearAllDrawResults 传 shId=this.$getShId()、extractId 清空该抽取任务下的全部结果。（`callId`: expert__expertDrawNumber__c005__expertExtractClearAllDrawResults） → 结果：errno === 0 时提示「已清空抽签结果」并再次 loadDrawResults() 刷新为空表格；否则 warning(res.errmsg)。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L222-L234`）
  2. 条件：在确认框上点取消或右上角关闭时 → $confirm 的 reject 被外层 try/catch (e) {} 静默捕获，不发起清空请求。 → 结果：列表保持不变，界面无任何提示。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L223-L235`）

### 移除单条中签编号（`flow_remove_one_result`）
- **触发入口**：`移除` / `@click="removeResult(row)"`（`src/views/expert/expertDraw/expertDrawNumber.vue#L36-L40`）
- **前置条件**：操作列按钮在每一行抽签结果上渲染，无额外显隐条件；点击后弹出 $confirm(`确定移除编号 ${row.drawCode} 吗？`, '提示', { type: 'warning' })
  1. 条件：仅在确认框被确认后 → 以 POST /admin/expertExtract/removeDrawResult 传 resultId: row.id 移除该条结果。（`callId`: expert__expertDrawNumber__c006__expertExtractRemoveDrawResult） → 结果：errno === 0 时提示「已移除」并 loadDrawResults() 重新拉取列表；否则 warning(res.errmsg)。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L238-L249`）

### 导出中签编号名单并跳转导出任务列表（`flow_export_draw_results`）
- **触发入口**：`导出` / `@click="exportDrawResults"`（`src/views/expert/expertDraw/expertDrawNumber.vue#L17`）
- **前置条件**：方法内前置校验：if (!this.drawResults.length) return this.$message.warning('暂无数据可导出')；模板上的「导出」按钮未绑定禁用条件，是否可导出完全由方法内校验决定
  1. 条件：仅在 drawResults 非空时 → 以 POST /admin/expertExtract/exportResult（JSON 请求体）传 shId、extractId、type: 'drawResults'、exportTitle: (this.title || '专家抽签') + ' - 中签编号名单'，由后端创建导出任务。（`callId`: expert__expertDrawNumber__c007__expertExtractExportResult） → 结果：errno !== 0 时 warning(res.errmsg || '导出失败') 并 return；errno === 0 时提示「导出任务已创建，请到导出列表查看」。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L251-L260`）
  2. 条件：仅在导出接口 errno === 0 后 → 执行 this.$router.push({ path: '/dashboard/exportTaskList' })，跳到导出任务列表页 constant__dashboard__exportTaskList 查看导出进度。 → 结果：页面离开抽取编号页进入导出任务列表（导出文件由后端异步生成，前端不直接下载文件）。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L261-L265`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"（mixin 方法）`（`src/views/expert/expertDraw/expertDrawNumber.vue#L6`, `src/common/mixin.js#L422-L426`）
- **前置条件**：页头左侧返回按钮无条件渲染，无 guardExpr
  1. 条件：无条件 → 调用 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前多标签页，再 this.$router.go(-1) 回退到进入本页之前的页面。 → 结果：关闭「抽取编号」标签并返回到上一页（通常是抽签详情/列表），未保存的抽签设置不保留。 （`src/views/expert/expertDraw/expertDrawNumber.vue#L6`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertDrawNumber__c001__expertExtractDrawResults` | loadDrawResults | `GET /admin/expertExtract/drawResults` | `95e7537b5ea3eb502dae6007445ee88264e56c6c8b5b94f43c8df06bc32c8442` | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L133-L136` |
| `expert__expertDrawNumber__c002__expertExtractResultlist` | loadTagOptions | `GET /admin/expertExtract/resultList` | `9ced305ce8ed6afd5ee9736f02c365dc3f91d1ba68fe4196c25f0b49069f44e1` | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L143-L148` |
| `expert__expertDrawNumber__c003__expertExtractDrawOneNumber` | startDraw | `GET /admin/expertExtract/drawOneNumber` | `2bb0465fc42c1a71be8bc4cca326a52437a72a6be60601c51a315c5086f123e1` | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L178-L182` |
| `expert__expertDrawNumber__c004__expertExtractSaveDrawResult` | stopDraw | `POST /admin/expertExtract/saveDrawResult` | `47e017dcf9170b3813b8cef4076779d5d7b34a1e4c1ad86ecbdbe4f63d117376` | if (!this.drawnResult) { this.$message.warning('正在获取随机编号，请稍后再点击停止'); return; } | `src/views/expert/expertDraw/expertDrawNumber.vue#L208-L212` |
| `expert__expertDrawNumber__c005__expertExtractClearAllDrawResults` | 一键清空 | `POST /admin/expertExtract/clearAllDrawResults` | `416cf6e3933e8c90a7f3e0c7f92bae8333b0e7598567f6c6a848064fa94a0f95` | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L225-L228` |
| `expert__expertDrawNumber__c006__expertExtractRemoveDrawResult` | 移除 | `POST /admin/expertExtract/removeDrawResult` | `cb98d15b9f64254d885a1fde0872b07225cb74a4fbe1396791ef5ea22e88cef9` | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L241` |
| `expert__expertDrawNumber__c007__expertExtractExportResult` | 导出 | `POST /admin/expertExtract/exportResult` | `5b8f7ce57193717fa0a77b6712f58d3612bec14991a6f06b11048df4dbaf2cbd` | if (!this.drawResults.length) return this.$message.warning('暂无数据可导出'); | `src/views/expert/expertDraw/expertDrawNumber.vue#L254-L259` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertDrawNumber__c001__expertExtractDrawResults` | `data.list` | `list` | 是 | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L138` |
| `expert__expertDrawNumber__c002__expertExtractResultlist` | `data.list` | `list` | 是 | - | `src/views/expert/expertDraw/expertDrawNumber.vue#L150` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/expert/expertDraw/expertDrawNumber.vue#L262`）

## 七、副作用与异常边界

- **[timer_poll]** `setInterval(…, 60)（displayNumber 随机数滚动动画）`：开始抽签时启动 60ms 定时器，把右侧大号数字改为 Math.floor(Math.random() * 999) + 1；停止抽签、接口 errno !== 0 或请求 catch 时 clearInterval，beforeDestroy 再做一次兜底清理，避免离开页面后定时器常驻。（`src/views/expert/expertDraw/expertDrawNumber.vue#L174-L176`, `src/views/expert/expertDraw/expertDrawNumber.vue#L127-L129`, `src/views/expert/expertDraw/expertDrawNumber.vue#L188`, `src/views/expert/expertDraw/expertDrawNumber.vue#L198`）
- **[route_navigation]** `constant__dashboard__exportTaskList（/dashboard/exportTaskList）`：导出成功后 $router.push({ path: '/dashboard/exportTaskList' }) 跳转到导出任务列表页面查看导出任务进度。（`src/views/expert/expertDraw/expertDrawNumber.vue#L262`）
- **[route_navigation]** `$router.go(-1)（历史回退到上一页）`：mixin 的 returnBack 先 $closeTagView() 关闭当前页签再 $router.go(-1) 返回上一页，页头「返回」按钮即触发该回退。（`src/common/mixin.js#L422-L426`, `src/views/expert/expertDraw/expertDrawNumber.vue#L6`）
- **[api_mutation]** `/admin/expertExtract/saveDrawResult`：页面自身承担三类中转写操作：saveDrawResult 保存中签编号与正式/候补、抽取方，removeDrawResult 移除单条结果，clearAllDrawResults 清空全部结果；三者成功后都会重新调用 loadDrawResults 刷新左侧表格。（`src/views/expert/expertDraw/expertDrawNumber.vue#L208-L216`, `src/views/expert/expertDraw/expertDrawNumber.vue#L225-L231`, `src/views/expert/expertDraw/expertDrawNumber.vue#L241-L244`）

- **边界/异常**：点击「开始抽签」时未选择专家分类（drawSetting.tagId 为 null） → tagId 以 undefined 传参（tagId: this.drawSetting.tagId || undefined），即不按专家分类过滤，等价于全分类抽签；而正式/候补或抽取方为空时按钮本身被 :disabled="!drawSetting.formalType || !drawSetting.drawParty" 禁用，点不到。（`src/views/expert/expertDraw/expertDrawNumber.vue#L70-L77`, `src/views/expert/expertDraw/expertDrawNumber.vue#L178-L182`）
- **边界/异常**：drawOneNumber 尚未返回（drawnResult 仍为 null）时就点「停止抽签」 → stopDraw 先 clearInterval 停止滚动，再提示「正在获取随机编号，请稍后再点击停止」并 return；该分支没有把 isRolling 复位为 false，按钮文案仍停留在「停止抽签」，需等本次请求返回后才能正常停止落库。（`src/views/expert/expertDraw/expertDrawNumber.vue#L197-L203`）
- **边界/异常**：drawOneNumber 返回 errno !== 0 → warning(res.errmsg)，isRolling 复位 false、clearInterval，displayNumber 置 '-'，本次不产生中签结果。（`src/views/expert/expertDraw/expertDrawNumber.vue#L183-L190`）
- **边界/异常**：drawOneNumber 请求被 reject（网络/鉴权异常） → catch 分支只复位 isRolling 并清理定时器，页面自身不弹任何提示，界面表现为数字停在当前值；网络/服务异常时全局 axios 拦截器仍会弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 会话失效则弹「登录过期，请重新登录！」并触发登出。（`src/views/expert/expertDraw/expertDrawNumber.vue#L191-L194`）
- **边界/异常**：saveDrawResult 请求被 reject（网络/会话异常） → stopDraw 的 await expertExtractSaveDrawResult 没有 try/catch：异常在 await 处抛出后方法中断，$message.success 与 loadDrawResults 都不执行（左侧列表不刷新），已定住的 displayNumber 不回滚；该 rejection 也没有被 toggleDraw 捕获（toggleDraw 未 await stopDraw），控制台出现未处理的 Promise 拒绝，网络/登录过期提示由全局 axios 拦截器统一弹出。（`src/views/expert/expertDraw/expertDrawNumber.vue#L208-L219`, `src/views/expert/expertDraw/expertDrawNumber.vue#L163-L169`）
- **边界/异常**：created 中加载抽签结果与专家分类的两个请求失败 → loadDrawResults / loadTagOptions 都没有 try/catch，created 里也未 await：errno !== 0 时静默返回（drawResults / tagOptions 保持空，表格无行、「专家分类」下拉无选项、「一键清空」保持禁用）；请求被 reject 时产生未捕获 rejection，控制台报错，界面同样保持空表格与空下拉，网络异常另有全局 axios 错误提示。（`src/views/expert/expertDraw/expertDrawNumber.vue#L119-L125`, `src/views/expert/expertDraw/expertDrawNumber.vue#L132-L140`, `src/views/expert/expertDraw/expertDrawNumber.vue#L142-L161`）
- **边界/异常**：saveDrawResult 返回 errno !== 0 → warning(res.errmsg)，已显示的 drawCode 不回滚，但左侧列表不刷新，该次抽签未入库。（`src/views/expert/expertDraw/expertDrawNumber.vue#L214-L219`）
- **边界/异常**：「移除」的确认框被取消或关闭 → $confirm 的 reject 被 try/catch 静默捕获（catch 体为空），不发起 removeDrawResult，列表不变且无提示。（`src/views/expert/expertDraw/expertDrawNumber.vue#L238-L248`）
- **边界/异常**：抽签结果为空时点「导出」 → 方法内 if (!this.drawResults.length) 直接 warning「暂无数据可导出」并 return，不发起 exportResult 请求（模板未对该按钮加 :disabled）。（`src/views/expert/expertDraw/expertDrawNumber.vue#L17`, `src/views/expert/expertDraw/expertDrawNumber.vue#L251-L252`）
- **边界/异常**：exportResult 返回 errno !== 0 或请求抛错 → errno !== 0 时 warning(res.errmsg || '导出失败') 并 return，不跳转；抛错时 catch 里对 e !== 'close' && e !== 'cancel' 的情况提示 error「导出失败」（导出流程没有 $confirm，'close'/'cancel' 实际不会出现，任何抛错都会触发该 error 提示）。（`src/views/expert/expertDraw/expertDrawNumber.vue#L260-L265`）
- **边界/异常**：路由 query 未携带 id（extractId 为空字符串） → created 没有对 id 做非空校验，仍会以空 extractId 发起 drawResults 与 resultList 请求，表格与「专家分类」下拉取决于后端对该参数的处理结果。（`src/views/expert/expertDraw/expertDrawNumber.vue#L119-L125`, `src/views/expert/expertDraw/expertDrawNumber.vue#L133-L136`, `src/views/expert/expertDraw/expertDrawNumber.vue#L143-L148`）
- **边界/异常**：组件销毁（离开本页）时仍有滚动定时器 → beforeDestroy 中 if (this.rollTimer) clearInterval(this.rollTimer) 兜底清理，不会残留轮询。（`src/views/expert/expertDraw/expertDrawNumber.vue#L127-L129`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：中签编号的真实来源是后端 /admin/expertExtract/drawOneNumber：前端只用 60ms 定时器滚动 Math.random() 生成视觉数字，停止时才把后端返回的 drawCode 定住并以 resultId 落库；编号的生成规则、唯一性与并发互斥完全由后端决定，前端无法推断。（`src/views/expert/expertDraw/expertDrawNumber.vue#L171-L182`, `src/views/expert/expertDraw/expertDrawNumber.vue#L205-L212`）
- **[other]**（`refId=None`）：导出文件由后端 exportResult 按 type: 'drawResults' 与 exportTitle 异步生成，前端只负责创建任务并跳转导出任务列表，导出的表格列与文件名后缀不在本页源码内。（`src/views/expert/expertDraw/expertDrawNumber.vue#L254-L262`）

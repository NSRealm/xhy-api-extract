# `/project/expertReviewWorkDetail` — 项目评审 > 专家评审工作

- **`pageId`**：`project__expertReviewWorkDetail` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3457-L3465`

## 一、页面概览

「专家评审工作」详情页（/project/expertReviewWorkDetail）位于「项目评审 -> 专家评审工作」，按 URL 上的 declarationId + expertUserId 查看某位专家在某个申报项目上的评审明细：顶部专家基本信息、评审记录列表，以及逐条查看只读的表单答卷。该路由是 asyncRouterMap 子路由，左侧菜单显隐由 permission.js 按后端返回的 res.path 动态重算，但不限制已登录用户的地址栏直达，也无 adminPerm 级别限制。created 中仅当 query 的 declarationId 与 expertUserId 同时存在时才通过 loadData 调用 GET /admin/declaration/expert/expertStatDetail 拉取 userInfo 与 statList；「详情」先经 FormUtils.getFormPageList 取表单分页数据，再在弹窗内以 el-tabs + edit-form-answer 只读渲染答卷（评审记录列表由页面主体的 xhy-table 渲染，不在弹窗内），「返回」执行 $closeTagView() 后 $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 专家评审工作」进入 /project/expertReviewWorkDetail；真实上游入口为「专家评审管理」页（/project/expertReviewPage）的「专家工作汇总」Tab（src/views/project/declaration/expertReviewComponents/ReviewSummaryTab.vue）：其操作列「详情」按钮 viewDetail(row) 以 {path: '/project/expertReviewWorkDetail', query: {declarationId: this.declarationId, expertUserId: row.userId}} 跳转进入；URL 必须同时携带 declarationId 与 expertUserId 两个 query，缺少任一时页面提示「缺少必要参数」并立即 $router.back() 返回来源页。
- **URL 参数**：declarationId=申报项目（申报记录）ID，取自 this.$route.query.declarationId 并写入 this.declarationId，作为 expertStatDetail 的 declareId 入参；expertUserId=评审专家用户 ID，取自 this.$route.query.expertUserId 并写入 this.expertUserId，作为 expertStatDetail 的 userId 入参（即被查看评审工作的专家）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/expertReviewWorkDetail`） · 静态隐藏：`True`
- 该路由是 asyncRouterMap 中 /project 的子路由（path: 'expertReviewWorkDetail'），meta 只声明 title「专家评审工作」与 hidden: true，没有配置 meta.adminPerm
- 因为没有 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，运行时由 permission.js 第 42–44 行按后端返回的 res.path 重新计算子菜单 meta.hidden：后端返回该路径时左侧菜单显示，未返回时该菜单项隐藏（该判定只影响左侧导航显隐，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）；缺少 shId / adminId / Authorization 时，beforeEach 第 160–168 行会重定向到 /login（hiddenXhy 为 1 时附带 type=1）
- 登录后 loadChamberRoutes 一次性 router.addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此不影响已登录用户的地址栏直达（后端菜单路径只作用于第一层菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部三块信息无条件渲染，但取值为空时用 `{{ expertInfo.userName || '--' }}`、`{{ expertInfo.companyName || '--' }}`、`{{ expertInfo.mobile || '--' }}` 显示「--」占位
- 评审分数列按 `row.auditStatus === -1 || row.score == null ? '--' : row.score` 渲染，被驳回或未出分的行统一显示「--」
- 评审状态列用 getStatusText / getStatusColor 映射：-1 驳回(red)、0 待评审(#E6A23C)、1 已评审(#67C23A)、2 已结束(#909399)，未命中映射时文案「--」、颜色 #606266；该列 sortable，排序函数 sortByStatus 把 auditStatus 为 null 或 0 的行按 999 处理排到最后
- 评审表单详情弹窗内容整体受 `v-if="detailVisible && currentRecord"` 控制，内部 el-tabs 仅在 `v-if="formPageList.length"` 为真时渲染，否则显示「暂无表单数据」
- 页签内答卷只在 `v-if="String(activeName) === String(index)"` 且在 `getPageFirstFields(item).length` 非空时挂载 edit-form-answer，并以 `:disabled="true"` 强制只读（不支持在本页修改专家答卷）
- 「详情」按钮位于表格操作列（fixed="right"），每行无条件渲染，是否真正取到表单由方法内的 `if (row.formId && row.processLogId)` 决定

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-declare-service 后端接口契约（GET /admin/declaration/expert/expertStatDetail），受 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId / branchId 并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（先读 query，再按 declarationId 与 expertUserId 是否同时存在分流） → created 从 `this.$route.query` 解构 {declarationId, expertUserId}；`if (declarationId && expertUserId)` 成立时把两者分别写入 this.declarationId / this.expertUserId 并调用 this.loadData()；不成立时提示「缺少必要参数」并执行 this.$router.back() 立即离开本页，后续不再发任何请求。；结果：参数齐备时进入 loadData 加载流程；缺任一参数时仅弹出一条 warning 并回退上一页，页面不发起任何接口调用。 （证据：`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L123-L133`）
2. **[created]** 条件：仅在 declarationId 与 expertUserId 均非空时（且 loadData 内 `if (!this.declarationId || !this.expertUserId) return;` 不成立） → loadData() 置 this.loading = true，组装 {shId: this.$getShId(), declareId: this.declarationId, userId: this.expertUserId} 调用 getExpertStatDetail 请求 GET /admin/declaration/expert/expertStatDetail；`res.errno === 0` 时把 `data.userInfo` 写入 expertInfo（空时兜底 {userName:'',companyName:'',mobile:''}）、`data.statList` 写入 list。该请求为首屏唯一的接口调用，无并发请求。（覆盖 `callId`: project__expertReviewWorkDetail__c001__getExpertStatDetail）；结果：顶部渲染专家姓名/单位名称/联系方式，表格渲染该专家的评审记录；errno 非 0 时提示 `res.errmsg || '获取数据失败'` 并把 expertInfo 置 {}、list 置 []；抛异常时 console.error 后提示「获取数据失败」并同样清空；finally 复位 loading。 （证据：`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L137-L166`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L148-L152`）

## 四、用户核心交互流

### 查看某条评审记录的表单答卷（`flow_view_form_detail`）
- **触发入口**：`详情` / `@click="viewDetail(row)"`（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L45-L49`）
- **前置条件**：操作列每行无条件渲染「详情」按钮，无额外显隐或禁用条件；行数据必须同时带 formId 与 processLogId（方法内 `if (row.formId && row.processLogId)`），否则只提示「暂无表单数据」且不打开弹窗
  1. 条件：仅在 `if (row.formId && row.processLogId)` 成立时 → viewDetail(row) 先记录 this.currentRecord = row、清空 formPageList、把 activeName 重置为 '0'，然后 `await FormUtils.getFormPageList({formId: row.formId, recordId: row.processLogId})`：src/utils/formUtils.js 因未传 sourceType/declareId 而走 else 分支 pageWithAnswer 请求 /admin/form/pageWithAnswer，取回表单分页与字段答案后组装为 formPageList；await 返回后无论有无数据都会置 detailVisible = true 打开「评审表单详情」弹窗——若该接口返回 errno !== 0，getFormPageList 内部会先 ELEMENT.Message 报错并 return []（不抛异常），弹窗仍会打开并显示「暂无表单数据」；只有请求 reject（网络/HTTP 异常）才进入 catch、detailVisible 保持 false。 → 结果：弹出 600px 宽弹窗，按 formPageList 逐项生成 el-tabs 页签（label 取 item.pageName），页签内以 edit-form-answer 只读渲染该页第一层字段（:record-id 取 currentRecord.processLogId、:disabled="true"）。 （`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L199-L219`, `src/utils/formUtils.js#L129-L166`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L54-L89`）
  2. 条件：仅在 formPageList 非空、页签已渲染时 → 点击页签触发 @tab-click="handleFormTabClick"，把 this.activeName 设为 tab.name；模板再通过 `v-if="String(activeName) === String(index)"` 只挂载当前页签对应的 edit-form-answer，其余页签的答卷不渲染。 → 结果：切换到该表单页的字段答案视图；因 :disabled="true"，所有字段均为只读展示。 （`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L63-L80`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L227-L229`）

### 关闭评审表单详情弹窗（`flow_close_detail_dialog`）
- **触发入口**：`关 闭` / `@click="closeDetailDialog"`（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L86-L88`）
  1. 条件：无条件 → closeDetailDialog() 依次置 detailVisible = false、currentRecord = null、formPageList = []、activeName = '0'，彻底清空上次查看的答卷数据。 → 结果：弹窗关闭且内容被清空；再次点「详情」会重新请求表单数据而不是复用旧答卷。 （`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L232-L237`）
  2. 条件：无论点底部「关 闭」按钮还是右上角 ×（Element el-dialog 在 visible 由 true 变为 false 时都会 emit close） → 弹窗 @close="handleDetailClose" 被调用，同样把 currentRecord 置 null、formPageList 置 []、activeName 重置为 '0'（不重复修改 detailVisible，由 :visible.sync 负责）；因此点「关 闭」时该回调会在 closeDetailDialog 之后紧接着再执行一次，结果幂等。 → 结果：两种关闭路径下弹窗状态一致，不会残留上一条记录的 formPageList。 （`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L54-L60`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L240-L244`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="handleBack"`（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L20`）
  1. 条件：无条件 → handleBack() 先调用 this.$closeTagView() 关闭当前页签（src/common/index.js 的 closeTagView 会 commit SET_NEED_REFRESH 并 dispatch delVisitedViews 移除 tagsView 中同 path/name 的页签），再执行 this.$router.go(-1) 回退浏览器历史返回上一页。 → 结果：页签被移除并回到来源页；本路由 keepAlive=false，返回后页面状态不保留（重新进入需再次请求 expertStatDetail）。 （`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L247-L250`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__expertReviewWorkDetail__c001__getExpertStatDetail` | loadData | `GET /admin/declaration/expert/expertStatDetail` | `d0729f06074587628eb64858a87df804e4662beed786a6df5bbb62979fede4c5` | if (!this.declarationId \|\| !this.expertUserId) return; | `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L148` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__expertReviewWorkDetail__c001__getExpertStatDetail` | `data.userInfo` | `userInfo` | 是 | - | `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L151` |
| `project__expertReviewWorkDetail__c001__getExpertStatDetail` | `data.statList` | `statList` | 是 | - | `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L152` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L249`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体列表使用共享表格组件 xhy-table（:data="list"、:loading="loading"、:row-key="row => row.id"、highlight-current-row stripe border），列定义经 #column 插槽注入 9 列（序号/待评对象/评审时间/评审节点/评审分数/评审结果/评审意见/评审状态/操作）。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L25-L51`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：「详情」弹窗在页签命中且该页第一层字段非空时动态挂载 edit-form-answer，传入 :form-list-data / :record-id="currentRecord.processLogId || ''" / item-class="field-item" / :disabled="true"，以只读方式渲染专家提交的表单答卷。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L69-L77`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：handleBack 调用 $closeTagView()（Vue.prototype.$closeTagView = closeTagView）：闭掉当前路由对应的 visitedViews 页签，并 commit SET_NEED_REFRESH 为 true 以触发后续路由刷新。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L248`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：「返回」按钮先关页签再执行浏览器历史回退；created 内缺少 query 参数时则改用 $router.back() 返回来源页。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L249`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L131`）

- **边界/异常**：URL 上缺少 declarationId 或 expertUserId（`if (declarationId && expertUserId)` 不成立） → 提示「缺少必要参数」并执行 this.$router.back() 返回来源页；不调用 getExpertStatDetail，页面不会出现任何接口请求。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L123-L133`）
- **边界/异常**：/admin/declaration/expert/expertStatDetail 返回 errno !== 0 → 提示 `res.errmsg || '获取数据失败'`，expertInfo 置 {}、list 置 []，顶部三项回落为「--」、表格为空，loading 在 finally 中复位。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L149-L157`）
- **边界/异常**：expertStatDetail 请求抛异常（网络错误、超时等） → catch 中 console.error('获取专家评审工作详情失败:', error) 并 $message.error('获取数据失败')，同样清空 expertInfo 与 list。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L158-L165`）
- **边界/异常**：点击「详情」的行缺少 formId 或 processLogId → 不请求表单分页数据，仅提示「暂无表单数据」；detailVisible 保持 false，弹窗不会打开。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L205-L218`）
- **边界/异常**：FormUtils.getFormPageList 抛异常（/admin/form/pageWithAnswer 失败等） → catch 中 console.error('获取表单详情失败:', error) 并提示「获取表单详情失败」；detailVisible 未被置 true，弹窗保持关闭。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L206-L215`）
- **边界/异常**：表单分页数据为空（formPageList.length === 0） → 弹窗内 el-tabs 不渲染，改为显示「暂无表单数据」占位文案。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L61-L85`）
- **边界/异常**：评审状态值不在 -1/0/1/2 映射表中（如后端新增状态） → getStatusText 返回「--」、getStatusColor 返回 #606266；sortByStatus 只对 auditStatus 的假值（null / undefined / 0）按 999 处理排到最后，未知的非零状态值按其数值本身参与排序、不会变成 999。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L169-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「详情」弹窗的答卷渲染完全委托给共享组件 edit-form-answer（其内部含 getDataList、previewStatFields、regionList、classificationList、branchList 等 7 条接口调用）与 src/utils/formUtils.js 的表单分页/字段答案组装逻辑；这些内部请求不在本页 apiCalls 清单内，字段、子表单、选项回显细节未在本页切片展开，formPageList 的实际结构取决于 /admin/form/pageWithAnswer 的返回。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L69-L77`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L199-L215`, `src/utils/formUtils.js#L129-L166`）
- **[runtime_dependent]**（`refId=None`）：列表各列（declarer / auditTime / nodeName / score / auditResult / auditRemark / auditStatus）直接透传 expertStatDetail 返回的行字段，本页未做二次转换；实际展示字段集合与是否有值取决于后端返回，前端只对评审分数与评审状态做展示兜底。（`src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L28-L44`, `src/views/project/declaration/expertReviewComponents/ExpertReviewWorkDetail.vue#L150-L152`）

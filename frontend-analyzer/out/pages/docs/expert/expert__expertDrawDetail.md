# `/expert/expertDrawDetail` — 专家管理 > 专家抽签详情

- **`pageId`**：`expert__expertDrawDetail` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertDraw/expertDrawDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3373-L3380`

## 一、页面概览

「专家抽签详情」页（/expert/expertDrawDetail）位于「专家管理 -> 专家抽签详情」，用于审阅并处理某次专家抽签的结果名单：顶部 6 张统计卡片中前 5 张（抽签总数/同意人数/待确认/已拒绝/已回避）可点击按状态筛选，「空缺」卡片只展示 toDraw 计数、无点击事件，表格支持单条「更改」状态、「回避 / 取消回避」、多选「批量回避」、「生成抽签编号」、「消息通知」与 4 种异步导出。首屏 created 解析 $route.query 的 id/status/tagName 后请求 GET /admin/expertExtract/resultList。左侧菜单显隐由后端 res.path 匹配动态重算，已登录管理员可直接按 URL 直达、无 meta.adminPerm 限制。可达的写操作（updateStatus / markAvoided / batchMarkAvoided / generateDrawCodes / exportResult / pushMessage）均走 Bearer Token 鉴权链路，导出成功后跳转「导出列表」页（/dashboard/exportTaskList），点击姓名跳转「专家详情」页（expertEdit）。

## 二、四层权限与入口约束

- **访问入口**：由「专家管理 -> 专家抽签」列表页（/expert/expertDrawList）的「抽签结果」按钮、抽签数/同意数链接跳转进入并携带 id/status/tagName；路由同时挂在左侧「专家管理」分组下，已登录管理员可直接按 URL 访问该详情路由。
- **URL 参数**：id=抽签事项 ID（取自 $route.query.id，写入 this.extractId，作为 resultList 等接口的 extractId）；status=初始筛选状态（取自 $route.query.status，经 status?.trim() && Number(status) 转为数字；空串表示不过滤）；tagName=专家分类名（取自 $route.query.tagName，写入 this.tagName；该 data 字段未被任何模板绑定引用，表格「专家分类」列展示的是行数据 row.tagName，与 query 无关）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertDrawDetail`） · 静态隐藏：`False`
- 静态路由未声明隐藏（staticHidden: false）且未配置 meta.adminPerm，仅声明 meta.title「专家抽签详情」
- 左侧菜单显隐由 permission.js 第 42–44 行按后端 ChamberDetail 下发的 role 路由与本地 asyncRouterMap 比对后重算 child.meta.hidden：后端返回 /expert/expertDrawDetail 时左侧菜单显示，未返回时隐藏（只影响左侧菜单展示，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「消息通知」按钮仅在 status === 0 时渲染（v-if="status === 0"；此处 status 是当前筛选状态，不是行状态）
- 「批量回避」按钮在 selectedAvoidableRows.length 为 0 时禁用（:disabled="!selectedAvoidableRows.length"），按钮文案随选中数追加 (N)
- 表格多选列 :selectable="row => row.status !== -2"，已回避行不可勾选
- 抽签编号仅在 row.drawCode 存在且 row.status !== -2 时显示（v-if="row.drawCode && row.status !== -2"）
- 状态列按 row.status 渲染：=== 0「待确认」/ === 1「已同意」/ === -1「已拒绝」/ === -2「已回避」（已回避用 el-tooltip 展示 row.avoidReason || '已回避'）
- 操作列在 row.status !== -2 时显示「更改」「回避」，否则只显示「取消回避」（v-else）
- 统计卡片前 5 张可点击切换筛选状态并带 :class="{ active: status === X }" 高亮，「空缺」卡片无 @click
- 4 个弹窗（更改状态 / 继续抽签提示 / 标记回避 / 批量标记回避）均设 :close-on-click-modal="false"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 7 条已匹配的 xhy-api 后端路由契约（/admin/expertExtract/resultList、pushMessage、updateStatus、markAvoided、batchMarkAvoided、generateDrawCodes、exportResult），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 与 MD5 请求签名。其中「继续抽签」调用的 /admin/expertExtract/extract 在契约中标记为 UNMATCHED_FRONTEND_ONLY（未匹配到对应后端路由），但同样经过全局 Bearer Token 与签名链路。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：仅在 Vuex pageCommonState 中存在以 $route.fullPath 为键的缓存时回填字段（无缓存时只记录 currentRouteName） → pageStateMixin 的 created 先于组件自身 created 执行：把 $route.fullPath 记入 currentRouteName，读取 store.state.pageCommonState[currentRouteName]，把缓存中的 page/size 回填到本页 data。；结果：若同一 fullPath（含同样的 id/status/tagName 查询串）曾被访问，则恢复上次的页码与每页条数；本步骤只读 Vuex，不发包。 （证据：`src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件 → created 先设置 needSetDataKeyMixin = ['page','size']，再解析 $route.query：extractId = id、tagName = tagName、status = status?.trim() && Number(status)，最后调用 requestList() 组装 shId/extractId/size/page（status !== '' 时附带 status，keyword 非空时附带 keyword）发起 GET /admin/expertExtract/resultList。（覆盖 `callId`: expert__expertDrawDetail__c002__expertExtractResultlist）；结果：写入 list、total、passExpertNum、todoNum、rejectNum、avoidedNum、toDraw 与 expertExtract.title/selectNum，渲染统计卡片与表格并复位 tableLoading。 （证据：`src/views/expert/expertDraw/expertDrawDetail.vue#L263-L272`, `src/views/expert/expertDraw/expertDrawDetail.vue#L311-L337`）

## 四、用户核心交互流

### 点击统计卡片按状态筛选名单（`flow_filter_by_status_card`）
- **触发入口**：`统计卡片（抽签总数 / 同意人数 / 待确认 / 已拒绝 / 已回避）` / `@click="filterByStatus('')" / filterByStatus(1) / filterByStatus(0) / filterByStatus(-1) / filterByStatus(-2)`（`src/views/expert/expertDraw/expertDrawDetail.vue#L15-L34`）
- **前置条件**：仅前 5 张卡片可点击，「空缺」卡片（toDraw）无 @click；筛选状态保存在 this.status，'' 表示全部
  1. 条件：无条件 → filterByStatus(statusValue)：把 this.status 设为对应值（'' / 1 / 0 / -1 / -2），随后 seachList() 把 page 置 1 并 requestList()；requestList 中 `if (this.status !== '') params.status = this.status` 决定是否携带 status 过滤参数。（`callId`: expert__expertDrawDetail__c002__expertExtractResultlist） → 结果：名单按所选状态过滤并回到第 1 页，卡片 active 高亮与「消息通知」按钮（v-if status === 0）随状态联动。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L15-L34`, `src/views/expert/expertDraw/expertDrawDetail.vue#L301-L321`）

### 按姓名/手机号/单位名称搜索审核名单（`flow_search_by_keyword`）
- **触发入口**：`搜索框「搜索姓名、手机号、单位名称」与追加放大镜按钮` / `@keyup.enter.native="seachList" / @clear="seachList" / @click="seachList"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L45-L48`）
- **前置条件**：搜索框 clearable，输入值写入 this.keyword
  1. 条件：无条件 → seachList()：page 置 1 后 requestList()；requestList 在 `if (this.keyword)` 成立时把 keyword 加入请求参数（与 status、extractId、shId、page、size 一起请求 /admin/expertExtract/resultList）。（`callId`: expert__expertDrawDetail__c002__expertExtractResultlist） → 结果：按关键字重新查询第 1 页，统计数字仍由同一响应刷新。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L301-L304`, `src/views/expert/expertDraw/expertDrawDetail.vue#L314-L323`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@current-change="requestList" / @size-change="seachList"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L137-L146`）
- **前置条件**：current-page.sync 绑定 page、page-size.sync 绑定 size，page-sizes 取自 mixin 的 pageSizeArrayMixin
  1. 条件：仅在切换页码或每页条数时 → 切换页码直接 requestList()（保留 page/size）；切换每页条数先 seachList() 把 page 置 1 再 requestList()；均复用同一份筛选参数重新请求 /admin/expertExtract/resultList。（`callId`: expert__expertDrawDetail__c002__expertExtractResultlist） → 结果：按新的 page/size 刷新名单与统计数字。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L137-L146`）

### 向待确认专家推送抽签消息（`flow_push_message`）
- **触发入口**：`消息通知` / `@click="pushMessage()"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L7`）
- **前置条件**：顶部筛选状态 status === 0（待确认）时按钮才渲染（v-if="status === 0"）；二次确认框「确定要推送抽签消息给待确认的专家吗？」，确认按钮文案「确定推送」
  1. 条件：仅在 status === 0 且用户在确认框点击「确定推送」时 → 以 {shId: this.$getShId(), extractId: this.extractId} 以 application/x-www-form-urlencoded POST /admin/expertExtract/pushMessage。（`callId`: expert__expertDrawDetail__c001__pushMessage） → 结果：errno === 0 时 success('推送成功')，否则 warning(res.errmsg || '推送失败')；不刷新列表。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L275-L299`, `src/views/expert/expertDraw/expertDrawDetail.vue#L7`）

### 更改单条专家抽签状态（`flow_update_draw_status`）
- **触发入口**：`更改` / `@click="updateDraw(row)"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L130`）
- **前置条件**：row.status !== -2 才渲染「更改」按钮；更改状态弹窗 :visible.sync="drawVis"，状态下拉固定三档：0 待确认 / 1 已同意 / -1 已拒绝
  1. 条件：无条件 → updateDraw(row)：drawExpert 置为 {id: row.id || '', status: row.status ?? '', username: row.username || ''}，并置 drawVis = true 打开弹窗。 → 结果：弹窗回显该专家姓名与当前状态，可选择新状态。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L356-L363`, `src/views/expert/expertDraw/expertDrawDetail.vue#L150-L162`）
  2. 条件：仅在点击「确定保存」且 drawExpert.status 有值（0 视为合法值）时 → save()：先执行 `if (!this.drawExpert.status && this.drawExpert.status !== 0) return this.$message.warning('请选择抽签状态！')`；通过后以 {id: this.drawExpert.id, status: this.drawExpert.status} POST /admin/expertExtract/updateStatus。（`callId`: expert__expertDrawDetail__c004__expertExtractUpdateStatus） → 结果：errno === 0 时 success(res.errmsg)、requestList() 刷新名单并关闭弹窗；否则 warning(res.errmsg)。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L376-L388`, `src/views/expert/expertDraw/expertDrawDetail.vue#L164-L167`）

### 标记单条专家回避（`flow_avoid_single`）
- **触发入口**：`回避` / `@click="showAvoidDialog(row)"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L131`）
- **前置条件**：row.status !== -2 才渲染「回避」按钮；标记回避弹窗可填回避理由（可选，placeholder「请输入回避理由（可选）」）
  1. 条件：无条件 → showAvoidDialog(row)：avoidExpert 置为 {id: row.id, username: row.username, avoidReason: ''}，并置 avoidVis = true 打开弹窗。 → 结果：弹窗展示待回避专家姓名与理由输入框。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L391-L398`, `src/views/expert/expertDraw/expertDrawDetail.vue#L187-L196`）
  2. 条件：仅在点击「确定回避」时 → confirmAvoid() 以 {resultId: avoidExpert.id, avoided: true, avoidReason: avoidExpert.avoidReason || ''} 以 form-urlencoded POST /admin/expertExtract/markAvoided。（`callId`: expert__expertDrawDetail__c005__expertExtractMarkAvoided） → 结果：errno === 0 时 success('已标记回避')、关闭弹窗并 requestList() 刷新；否则 warning(res.errmsg)。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L400-L414`, `src/views/expert/expertDraw/expertDrawDetail.vue#L194`）

### 取消单条专家的回避标记（`flow_cancel_avoid`）
- **触发入口**：`取消回避` / `@click="cancelAvoid(row)"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L132`）
- **前置条件**：仅 row.status === -2 的行渲染「取消回避」（v-else 分支）；二次确认框「确定取消专家"{row.username}"的回避状态吗？」
  1. 条件：仅在确认框点击确定（$confirm resolve）时 → cancelAvoid(row) 以 {resultId: row.id, avoided: false}（不带 avoidReason）以 form-urlencoded POST /admin/expertExtract/markAvoided。（`callId`: expert__expertDrawDetail__c007__expertExtractMarkAvoided） → 结果：errno === 0 时 success('已取消回避') 并 requestList() 刷新；否则 warning(res.errmsg)；用户取消确认时被 catch 静默吞掉。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L445-L460`）

### 批量标记选中专家回避（`flow_batch_avoid`）
- **触发入口**：`批量回避` / `@click="showBatchAvoidDialog"（:disabled="!selectedAvoidableRows.length"）`（`src/views/expert/expertDraw/expertDrawDetail.vue#L51-L53`）
- **前置条件**：表格已勾选至少 1 位非回避专家（handleSelectionChange 从 selection 中过滤 row.status !== -2 得到 selectedAvoidableRows）；批量标记回避弹窗可填统一回避理由（可选，将应用于所有选中专家）
  1. 条件：仅在 selectedAvoidableRows 为空时（按钮已被 :disabled 禁用，正常无法点击） → showBatchAvoidDialog() 首行 `if (!this.selectedAvoidableRows.length) return this.$message.warning('请先选择要回避的专家')`，不打开弹窗。 → 结果：提示「请先选择要回避的专家」。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L421-L427`, `src/views/expert/expertDraw/expertDrawDetail.vue#L51-L53`）
  2. 条件：仅在已选专家、打开弹窗后点击「确定回避」时 → confirmBatchAvoid()：selectedAvoidableRows.map(r => r.id).join(',') 得到逗号串，以 {resultIds: ids, avoidReason: this.batchAvoidReason || ''} 以 form-urlencoded POST /admin/expertExtract/batchMarkAvoided。（`callId`: expert__expertDrawDetail__c006__expertExtractBatchMarkAvoided） → 结果：errno === 0 时 success(`已批量标记 ${selectedAvoidableRows.length} 位专家回避`)、关闭弹窗、this.$refs.Table.clearSelection() 清空勾选并 requestList()；否则 warning(res.errmsg)。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L429-L443`, `src/views/expert/expertDraw/expertDrawDetail.vue#L198-L208`）

### 为未编号专家生成抽签编号（`flow_generate_draw_codes`）
- **触发入口**：`生成抽签编号` / `@click="genDrawCodes()"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L54`）
- **前置条件**：二次确认框「将对尚未编号的非回避专家按顺序生成抽签编号，已有编号不受影响。确定继续？」
  1. 条件：仅在确认框点击确定后 → 先开启 lock 全屏 loading（文案「正在生成编号...」），再以 {shId: this.$getShId(), extractId: this.extractId} POST /admin/expertExtract/generateDrawCodes，随后 loading.close()。（`callId`: expert__expertDrawDetail__c008__expertExtractGenerateDrawCodes） → 结果：errno === 0 时 success('抽签编号生成成功') 并 requestList() 刷新（抽签编号列出现值）；否则 warning(res.errmsg)；用户在确认框取消时 catch 静默且不创建 loading。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L462-L479`）

### 导出回避名单/编号对照表/中签名单或打包资料（`flow_export_result`）
- **触发入口**：`导出下拉菜单（打包下载 / 导出回避名单 / 导出编号对照表 / 导出中签编号名单）` / `@command="handleExport"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L55-L76`）
- **前置条件**：导出为异步任务：本页接口只负责创建任务；任务生成进度与结果文件需到「导出列表」页（/dashboard/exportTaskList）查看——该页点「刷新」按钮手动拉取，任务处理成功后才会出现「下载」链接；command 取值 bundle / avoid / codes / drawResults
  1. 条件：无条件 → handleExport(command)：按 command 生成标题后缀（avoid→「回避专家名单」、codes→「抽签编号对照表」、drawResults→「中签编号名单」、bundle→「抽签资料打包」），以 JSON POST /admin/expertExtract/exportResult，参数 {shId, extractId, type: command, exportTitle: `${baseTitle} - ${suffix}`}，baseTitle = this.title || '专家抽签'。（`callId`: expert__expertDrawDetail__c009__expertExtractExportResult） → 结果：errno !== 0 时 warning(res.errmsg || '导出失败') 且不跳转；成功时 success('导出任务已创建，请到导出列表查看')。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L481-L503`）
  2. 条件：仅在导出任务创建成功（errno === 0）后 → this.$router.push({path: '/dashboard/exportTaskList'}) 跳转「导出列表」页（默认打开 taskType=1 的「导出任务」页签）。 → 结果：离开抽签详情，进入「导出列表」页；该页不自动轮询任务进度（需点「刷新」重新拉取），任务状态为「处理成功」时可点「下载」链接获取结果文件。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L502-L503`）

### 点击姓名查看专家资料（`flow_look_expert`）
- **触发入口**：`姓名列专家姓名链接` / `@click="lookExpert(row)"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L106`）
  1. 条件：无条件 → lookExpert(row) 执行 this.$router.push({path: '/expert/expertEdit', query: {id: row.expertId || '', userId: row.userId}})。 → 结果：进入「专家详情」页（expertEdit）查看/编辑该专家资料。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L365-L374`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L8`）
  1. 条件：无条件 → returnBack() 来自 src/common/mixin.js：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退到上一页（通常为专家抽签列表）。 → 结果：回退到来源页；无历史记录时 go(-1) 不产生实际跳转。 （`src/common/mixin.js#L422-L426`, `src/views/expert/expertDraw/expertDrawDetail.vue#L8`）

### 继续抽签（弹窗内确认）（`flow_continue_draw`）
- **触发入口**：`继续抽签` / `@click="continueDraw()"`（`src/views/expert/expertDraw/expertDrawDetail.vue#L183`）
- **前置条件**：continueDrawVis === true（「继续抽签提示」弹窗可见）；模板中不存在打开该弹窗的入口：continueDrawing() 未被任何模板事件绑定，因此本流程在当前版本实际不可达（见 edgeCasesAndErrors 第 1 条）
  1. 条件：仅在 continueDrawVis 为 true（弹窗可见）时 → continueDraw() 以 {shId: this.$getShId(), extractId: this.extractId} 以 form-urlencoded POST /admin/expertExtract/extract。（`callId`: expert__expertDrawDetail__c003__expertExtractExtract） → 结果：按 res.errno 选择 $message 类型并展示 res.errmsg；errno === 0 时 requestList() 刷新并关闭弹窗。 （`src/views/expert/expertDraw/expertDrawDetail.vue#L343-L354`, `src/views/expert/expertDraw/expertDrawDetail.vue#L182-L184`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertDrawDetail__c001__pushMessage` | 消息通知 | `POST /admin/expertExtract/pushMessage` | `68b31ae6c83c1f4c1b24c6530088c62418bebb36aa5b449d26753288200dbf71` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L283-L286` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | requestList | `GET /admin/expertExtract/resultList` | `9ced305ce8ed6afd5ee9736f02c365dc3f91d1ba68fe4196c25f0b49069f44e1` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L323` |
| `expert__expertDrawDetail__c003__expertExtractExtract` | 继续抽签 | `POST /admin/expertExtract/extract` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L348` |
| `expert__expertDrawDetail__c004__expertExtractUpdateStatus` | 确定保存 | `POST /admin/expertExtract/updateStatus` | `948d78732383634036d8882f868ea517573fa6adfefda2c5382bb735319c9fa7` | if (!this.drawExpert.status && this.drawExpert.status !== 0) return this.$message.warning('请选择抽签状态！') | `src/views/expert/expertDraw/expertDrawDetail.vue#L379-L382` |
| `expert__expertDrawDetail__c005__expertExtractMarkAvoided` | 确定回避 | `POST /admin/expertExtract/markAvoided` | `eecb159b4e4b71eb34fb947c75c58324ad6fb325df6c79bdb00d841d325aa10c` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L402-L406` |
| `expert__expertDrawDetail__c006__expertExtractBatchMarkAvoided` | 确定回避 | `POST /admin/expertExtract/batchMarkAvoided` | `fa3642a8bc5452743a5e739204e4cfd1faba0f7a57227400c9d8267c9ce2b596` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L431-L434` |
| `expert__expertDrawDetail__c007__expertExtractMarkAvoided` | 取消回避 | `POST /admin/expertExtract/markAvoided` | `eecb159b4e4b71eb34fb947c75c58324ad6fb325df6c79bdb00d841d325aa10c` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L449-L452` |
| `expert__expertDrawDetail__c008__expertExtractGenerateDrawCodes` | 生成抽签编号 | `POST /admin/expertExtract/generateDrawCodes` | `c1690f2390296ea81b4a7c7198b3195d23d461434881ed94d4c79e0edaa11d7e` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L467-L470` |
| `expert__expertDrawDetail__c009__expertExtractExportResult` | 导出 打包下载 将回避名单、编号对照表、抽取编号结果合并为一份 Excel（三个工作表），便于一次性存档或报送。 导出回 | `POST /admin/expertExtract/exportResult` | `5b8f7ce57193717fa0a77b6712f58d3612bec14991a6f06b11048df4dbaf2cbd` | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L495-L500` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.list` | `list` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L325` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.total` | `total` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L326` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.passExpertNum` | `passExpertNum` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L328` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.todoNum` | `todoNum` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L329` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.rejectNum` | `rejectNum` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L330` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.avoidedNum` | `avoidedNum` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L331` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.toDraw` | `toDraw` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L332` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.expertExtract.title` | `expertExtract.title` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L333` |
| `expert__expertDrawDetail__c002__expertExtractResultlist` | `data.expertExtract.selectNum` | `expertExtract.selectNum` | 是 | - | `src/views/expert/expertDraw/expertDrawDetail.vue#L334` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `expert__expertEdit`（参数：id, userId，`src/views/expert/expertDraw/expertDrawDetail.vue#L367-L373`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/expert/expertDraw/expertDrawDetail.vue#L503`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 在 beforeDestroy 按 needSetDataKeyMixin（本页为 ['page','size']）把 page/size 以 $route.fullPath 为键 commit('PAGE_COMMON_STATE') 缓存，下次进入本路由时由 created 回填。（`src/common/pageStateMixin.js#L22-L39`, `src/views/expert/expertDraw/expertDrawDetail.vue#L263-L264`）
- **[api_mutation]** `/admin/expertExtract/updateStatus`：「更改」弹窗的「确定保存」写操作，更新单条抽签结果的 status（0/1/-1），成功后刷新名单。（`src/views/expert/expertDraw/expertDrawDetail.vue#L379-L382`）
- **[api_mutation]** `/admin/expertExtract/markAvoided`：单条回避（avoided: true + avoidReason）与取消回避（avoided: false）共用同一接口，两个独立调用点，成功后均刷新名单。（`src/views/expert/expertDraw/expertDrawDetail.vue#L402-L406`, `src/views/expert/expertDraw/expertDrawDetail.vue#L449-L452`）
- **[api_mutation]** `/admin/expertExtract/batchMarkAvoided`：批量回避写操作，resultIds 为选中结果 id 的逗号拼接串，成功后清空表格勾选并刷新名单。（`src/views/expert/expertDraw/expertDrawDetail.vue#L430-L434`）
- **[api_mutation]** `/admin/expertExtract/generateDrawCodes`：批量生成抽签编号的写操作，执行期间以 lock 全屏 loading 遮挡交互，成功后刷新名单。（`src/views/expert/expertDraw/expertDrawDetail.vue#L466-L470`）
- **[file_export]** `/admin/expertExtract/exportResult`：异步导出：按 type（bundle/avoid/codes/drawResults）创建导出任务并返回 errno，文件生成不在本页完成，需到「导出列表」页查看任务状态并在处理成功后点「下载」。（`src/views/expert/expertDraw/expertDrawDetail.vue#L495-L500`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出任务创建成功后 push /dashboard/exportTaskList 跳转「导出列表」页（默认 taskType=1 导出任务页签）。（`src/views/expert/expertDraw/expertDrawDetail.vue#L502-L503`）
- **[route_navigation]** `expert__expertEdit`：点击表格中专家姓名 → lookExpert → push /expert/expertEdit（query: id=expertId、userId）。（`src/views/expert/expertDraw/expertDrawDetail.vue#L365-L374`）
- **[route_navigation]** `上一页（$router.go(-1)）`：右上「返回」按钮调用 mixin 的 returnBack：$closeTagView() 关闭标签页后 $router.go(-1) 回退到来源页。（`src/common/mixin.js#L422-L426`, `src/views/expert/expertDraw/expertDrawDetail.vue#L8`）

- **边界/异常**：continueDrawing() 在模板中没有任何事件绑定（无 @click 入口），continueDrawVis 只能由该方法置 true → 「继续抽签提示」弹窗无法从界面打开，continueDrawing 属于死代码、无入口、不可达；continueDraw() 虽然绑定在弹窗按钮上，但弹窗永不出现，因此 /admin/expertExtract/extract 在当前版本实际不会被本页触发。（`src/views/expert/expertDraw/expertDrawDetail.vue#L339-L341`, `src/views/expert/expertDraw/expertDrawDetail.vue#L171-L185`）
- **边界/异常**：save() 时 drawExpert.status 为空且不为 0 → return this.$message.warning('请选择抽签状态！')，不调用 updateStatus，弹窗保持打开。（`src/views/expert/expertDraw/expertDrawDetail.vue#L376-L377`）
- **边界/异常**：未选择任何专家时触发「批量回避」 → 按钮已被 :disabled="!selectedAvoidableRows.length" 禁用；即使被触发，showBatchAvoidDialog 也会 warning('请先选择要回避的专家') 并 return。（`src/views/expert/expertDraw/expertDrawDetail.vue#L51-L53`, `src/views/expert/expertDraw/expertDrawDetail.vue#L421-L424`）
- **边界/异常**：confirmAvoid / confirmBatchAvoid 返回 errno !== 0 → warning(res.errmsg)；弹窗不关闭、表格勾选不清空、列表不刷新。（`src/views/expert/expertDraw/expertDrawDetail.vue#L407-L413`, `src/views/expert/expertDraw/expertDrawDetail.vue#L435-L442`）
- **边界/异常**：handleExport 返回 errno !== 0 或抛异常 → errno !== 0 时 warning(res.errmsg || '导出失败') 且不跳转；catch 中仅当错误不是 'close'/'cancel' 时才 error('导出失败')。（`src/views/expert/expertDraw/expertDrawDetail.vue#L501-L506`）
- **边界/异常**：pushMessage 的确认框被取消 → catch 中 error === 'cancel' 时直接 return（源码注释「用户取消操作，不显示错误信息」）；若点「确定推送」后请求层 reject，或用户用右上角关闭/ESC 让 $confirm 以 'close' reject，都会落入 else 执行 error(error.message || '推送失败')（'close' 是字符串、无 message，会误提示「推送失败」）。（`src/views/expert/expertDraw/expertDrawDetail.vue#L292-L298`）
- **边界/异常**：requestList 的响应异常（res.data 缺失或请求层 reject） → requestList 没有 try/catch、也不判断 res.errno：`this.list = res?.data.list || []` 只对 res 做可选链，res.data 为 undefined 时会抛 TypeError；请求层 reject 或上述 TypeError 都会让 tableLoading 停在 true（表格持续 loading），且返回的 Promise rejection 没有被任何调用方捕获（created 直接调用 this.requestList()，各写操作成功后的 requestList() 也未 await/catch）；业务 errno !== 0 但响应仍带 data 时会照常覆盖 list 与统计数字、不提示失败（网络/HTTP 层错误由全局 axios 响应拦截器统一提示）。（`src/views/expert/expertDraw/expertDrawDetail.vue#L311-L337`, `src/views/expert/expertDraw/expertDrawDetail.vue#L323-L334`）
- **边界/异常**：从列表页点击「抽签结果」/抽签数链接进入（query.status 为 ''） → this.status = status?.trim() && Number(status) 结果为 ''；requestList 中 `this.status !== ''` 不成立、不携带 status 参数，展示全部状态，且「消息通知」按钮（v-if status === 0）不显示。（`src/views/expert/expertDraw/expertDrawDetail.vue#L266-L270`, `src/views/expert/expertDraw/expertDrawDetail.vue#L320`, `src/views/expert/expertDraw/expertDrawDetail.vue#L7`）
- **边界/异常**：「取消回避」与「生成抽签编号」的 $confirm 被用户取消 → 两处均为 try/catch 静默处理（catch 体为空或仅注释），不发请求、无错误提示。（`src/views/expert/expertDraw/expertDrawDetail.vue#L447-L459`, `src/views/expert/expertDraw/expertDrawDetail.vue#L464-L478`）
- **边界/异常**：genDrawCodes 在开启全屏 loading 后 expertExtractGenerateDrawCodes 请求 reject（网络/HTTP 层失败） → catch(e) 为空体：既不提示也不复位；loading.close() 在 await 之后，永远不会执行，全屏 lock 遮罩保持锁定、页面无法继续操作。用户在确认框取消时发生在创建 loading 之前，同样被空 catch 静默吞掉。（`src/views/expert/expertDraw/expertDrawDetail.vue#L464-L478`, `src/views/expert/expertDraw/expertDrawDetail.vue#L466-L470`）
- **边界/异常**：save / confirmAvoid / confirmBatchAvoid / continueDraw 的写请求 reject → 这四个方法都没有 try/catch：请求层失败时无本页提示（网络/HTTP 层错误由全局 axios 响应拦截器统一提示），弹窗保持打开，返回的 Promise rejection 未被捕获；cancelAvoid 与 genDrawCodes 虽有 try/catch 但为空体，同样静默吞掉异常。（`src/views/expert/expertDraw/expertDrawDetail.vue#L376-L388`, `src/views/expert/expertDraw/expertDrawDetail.vue#L400-L414`, `src/views/expert/expertDraw/expertDrawDetail.vue#L429-L443`, `src/views/expert/expertDraw/expertDrawDetail.vue#L343-L354`, `src/views/expert/expertDraw/expertDrawDetail.vue#L445-L460`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：c003 对应的 /admin/expertExtract/extract 在后端路由匹配中为 UNMATCHED_FRONTEND_ONLY（未找到对应后端契约）；直接调用它的 continueDraw 绑定在「继续抽签」弹窗按钮上，而打开该弹窗的 continueDrawing 未在模板绑定，故该接口当前不可达；若后续补上入口，需要重新核对后端路由与参数。（`src/views/expert/expertDraw/expertDrawDetail.vue#L339-L354`）
- **[runtime_dependent]**（`refId=None`）：导出是异步任务：/admin/expertExtract/exportResult 仅创建任务并返回 errno，实际 Excel 由服务端异步生成；跳转后的 /dashboard/exportTaskList（「导出列表」）仅按页拉取任务列表、不自动轮询（需点「刷新」），任务处理成功后才出现「下载」链接，生成逻辑不在本页切片范围内。（`src/views/expert/expertDraw/expertDrawDetail.vue#L481-L506`）

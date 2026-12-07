# `/expert/expertDrawList` — 专家管理 > 专家抽签

- **`pageId`**：`expert__expertDrawList` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/expertDraw/expertDrawList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3366-L3373`

## 一、页面概览

「专家抽签」列表页（/expert/expertDrawList）位于「专家管理 -> 专家抽签」，用表格列出全部抽签事项及其抽签数、同意数，支持行内编辑抽签事项标题与抽签数、查看抽签结果/抽取编号，以及删除抽签事项。左侧菜单显隐由后端 res.path 匹配动态重算，但已登录管理员可直接按 URL 直达、无 meta.adminPerm 级别限制。首屏 created 发起 GET /admin/expertExtract/list；标题与抽签数两个行内编辑调用点分别复用 POST /admin/expertExtract/save（两个独立 callId），删除走 POST /admin/expertExtract/delete。页面通过 pageStateMixin 把 page/size 写入 Vuex PAGE_COMMON_STATE 缓存，跨页跳转由 drawResults（抽签详情）与 drawNumber（抽取编号）完成。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 专家抽签」进入 /expert/expertDrawList；行内「抽签结果」按钮、抽签数/同意数链接跳 /expert/expertDrawDetail，「抽取编号」按钮跳 /expert/expertDrawNumber；已登录管理员也可直接按 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertDrawList`） · 静态隐藏：`False`
- 静态路由未声明隐藏（staticHidden: false）且未配置 meta.adminPerm，仅声明 meta.title「专家抽签」
- 左侧菜单显隐由 permission.js 第 42–44 行按后端 ChamberDetail 下发的 role 路由与本地 asyncRouterMap 比对后重算 child.meta.hidden：后端返回 /expert/expertDrawList 时左侧菜单显示，未返回时隐藏（只影响左侧菜单展示，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 抽签事项列在 row.isEditing 为 true 时切换为 el-input 编辑态（v-if="row.isEditing"），否则显示标题文本与铅笔图标（v-else）；两条分支互斥
- 抽签数列在 row.isEditingNum 为 true 时切换为 type=number 输入框（v-if="row.isEditingNum"，:min="1"、:max="999"），否则显示可点击的 selectNum 链接 +「编辑抽签数」铅笔图标
- 编辑输入框的失焦 @blur 与输入 @input 是 el-input 真实 emit 的事件：标题/抽签数输入框失焦触发 saveEdit/saveNumEdit 保存，抽签数输入时 @input 触发 handleNumInput；而 @keyup.enter、@keyup.esc 虽写在模板上，但作为组件监听未加 .native，Element UI 2.15.3 的 el-input（public/index.html#L33 引入）只 emit input/focus/blur/change/clear，不 emit keyup、也不转发 $listeners，因此「回车保存」「Esc 取消」在运行时都不会触发；startEdit 只把其它行的 isEditing 置 false、startNumEdit 只把其它行的 isEditingNum 置 false，两种编辑态互不清除，同一时刻同一列只有一行处于编辑
- 操作列「抽签结果」「抽取编号」「删除」三个按钮逐行常显，无 v-if / :disabled 守卫
- 头部「数量：{{ total }}」展示接口返回的 data.total，无筛选区

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约（/admin/expertExtract/list、/admin/expertExtract/save、/admin/expertExtract/delete），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：仅在 Vuex pageCommonState 中存在以 $route.fullPath 为键的缓存时回填字段（无缓存时只记录 currentRouteName） → pageStateMixin 的 created 先于组件自身 created 执行：把 $route.fullPath 记入 currentRouteName，读取 store.state.pageCommonState[currentRouteName]，把缓存中的 page/size 回填到本页 data。；结果：再次进入本页时可恢复上次的页码与每页条数；本步骤只读 Vuex，不发包。 （证据：`src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件 → created 先设置 needSetDataKeyMixin = ['page', 'size']（供 beforeDestroy 写入缓存），随后调用 requestList()：组装 shId、size、page 后以 GET 请求 /admin/expertExtract/list，发包前 tableLoading 置 true。（覆盖 `callId`: expert__expertDrawList__c001__expertExtract）；结果：errno === 0 时 list = res?.data?.list || []、total = res?.data?.total || 0；errno !== 0 时 warning(res.errmsg)；请求异常时 catch 内只复位 tableLoading。 （证据：`src/views/expert/expertDraw/expertDrawList.vue#L121-L124`, `src/views/expert/expertDraw/expertDrawList.vue#L132-L150`）

## 四、用户核心交互流

### 行内编辑抽签事项标题并保存（`flow_edit_title`）
- **触发入口**：`抽签事项列的铅笔图标（title=编辑）` / `@click="startEdit(row)"，保存仅由输入框失焦 @blur="saveEdit(row)" 真实触发（模板另设 @keyup.enter="saveEdit(row)"，但未加 .native，el-input 不 emit keyup，运行时不触发）`（`src/views/expert/expertDraw/expertDrawList.vue#L20-L35`）
- **前置条件**：该行处于展示态（v-else 分支才渲染铅笔图标）；标题仅做「非空」校验，无长度/格式前置校验
  1. 条件：无条件 → startEdit(row)：遍历 list 把其它行的 isEditing 置 false，再 $set(row,'isEditing',true) 与 $set(row,'editTitle',row.title)，并在 $nextTick + setTimeout(100ms) 后聚焦 ref="editInput"（ref 可能是数组，代码取第一个）。 → 结果：该行抽签事项切换为输入框编辑态并获得焦点。 （`src/views/expert/expertDraw/expertDrawList.vue#L153-L177`）
  2. 条件：仅在输入框失焦（@blur）时（回车不会触发保存，见 uiElementRules） → saveEdit(row)：若 !row.editTitle || row.editTitle.trim() === '' 则 warning('抽签事项不能为空') 并 return；若 row.editTitle.trim() === row.title 则 cancelEdit(row) 不发请求；否则以 {id: row.id, title: row.editTitle.trim(), tagId: row.tagId, selectNum: row.selectNum} JSON POST /admin/expertExtract/save。（`callId`: expert__expertDrawList__c002__expertExtractSave） → 结果：errno === 0 时 success('保存成功')、回写 row.title = row.editTitle.trim() 并退出编辑态；否则 warning(res.errmsg || '保存失败')；异常时 error('保存失败')。 （`src/views/expert/expertDraw/expertDrawList.vue#L180-L211`, `src/views/expert/expertDraw/expertDrawList.vue#L24-L25`）

### 行内编辑抽签数并保存（`flow_edit_select_num`）
- **触发入口**：`抽签数列的铅笔图标（title=编辑抽签数）` / `@click="startNumEdit(row)"，保存仅由输入框失焦 @blur="saveNumEdit(row)" 真实触发（模板另设 @keyup.enter="saveNumEdit(row)"，但未加 .native，el-input 不 emit keyup，运行时不触发）`（`src/views/expert/expertDraw/expertDrawList.vue#L42-L60`）
- **前置条件**：该行处于展示态（v-else 分支才渲染「编辑抽签数」图标）；输入框 type="number" 且 :min="1"、:max="999"
  1. 条件：无条件 → startNumEdit(row)：把其它行的 isEditingNum 置 false，再 $set(row,'isEditingNum',true) 与 $set(row,'editSelectNum',row.selectNum)，$nextTick + setTimeout(100ms) 后聚焦 ref="editNumInput"。 → 结果：该行抽签数切换为数字输入框并聚焦。 （`src/views/expert/expertDraw/expertDrawList.vue#L220-L244`）
  2. 条件：仅在输入过程中（@input="handleNumInput(row)"） → handleNumInput(row)：取 row.editSelectNum，空值直接返回；parseInt 后 isNaN 则置 ''，numValue < 1 置 1，numValue > 999 置 999，否则写回 numValue。 → 结果：输入值被实时钳制在 1~999 区间。 （`src/views/expert/expertDraw/expertDrawList.vue#L287-L309`, `src/views/expert/expertDraw/expertDrawList.vue#L52`）
  3. 条件：仅在输入框失焦（@blur）时（回车不会触发保存，见 uiElementRules） → saveNumEdit(row)：若 !row.editSelectNum || row.editSelectNum < 1 则 warning('抽签数必须大于0') 并 return；若 row.editSelectNum === row.selectNum（严格相等、不做数字转换）则 cancelNumEdit(row) 不发请求；否则以 {id: row.id, title: row.title, tagId: row.tagId, selectNum: row.editSelectNum} JSON POST /admin/expertExtract/save。（`callId`: expert__expertDrawList__c003__expertExtractSave） → 结果：errno === 0 时 success('保存成功')、回写 row.selectNum = row.editSelectNum 并退出编辑态；否则 warning(res.errmsg || '保存失败')；异常时 error('保存失败')。 （`src/views/expert/expertDraw/expertDrawList.vue#L247-L278`, `src/views/expert/expertDraw/expertDrawList.vue#L49-L50`）

### 查看抽签结果详情（`flow_draw_results`）
- **触发入口**：`抽签数链接、同意数链接与「抽签结果」按钮` / `@click="drawResults(row)" / @click="drawResults(row, 1)"`（`src/views/expert/expertDraw/expertDrawList.vue#L59`, `src/views/expert/expertDraw/expertDrawList.vue#L67`, `src/views/expert/expertDraw/expertDrawList.vue#L74`）
- **前置条件**：无状态前置校验，任意行均可查看
  1. 条件：无条件 → drawResults(row, status) 执行 this.$router.push({path: '/expert/expertDrawDetail', query: {id: row.id, status: status ?? '', tagName: row.tagName || ''}})；「抽签结果」按钮与抽签数链接不传 status（落为 ''，展示全部），同意数链接传 1（已同意）。 → 结果：进入专家抽签详情页，按 query 中的 status 预置筛选条件。 （`src/views/expert/expertDraw/expertDrawList.vue#L312-L321`）

### 查看抽取编号（`flow_draw_number`）
- **触发入口**：`抽取编号` / `@click="drawNumber(row)"`（`src/views/expert/expertDraw/expertDrawList.vue#L75`）
  1. 条件：无条件 → drawNumber(row) 执行 this.$router.push({path: '/expert/expertDrawNumber', query: {id: row.id, title: row.title || ''}})。 → 结果：进入抽取编号页并携带抽签事项 id 与标题。 （`src/views/expert/expertDraw/expertDrawList.vue#L324-L332`）

### 删除抽签事项（`flow_delete_draw`）
- **触发入口**：`删除` / `@click="deleteDraw(row)"`（`src/views/expert/expertDraw/expertDrawList.vue#L76`）
- **前置条件**：二次确认框「删除抽签事项」，文案提示删除后该事项不再显示且不可恢复
  1. 条件：仅在用户在确认框点击确定（$confirm resolve）时 → 以 {shId: this.$getShId(), extractId: row.id} 以 application/x-www-form-urlencoded POST /admin/expertExtract/delete。（`callId`: expert__expertDrawList__c004__expertExtractDelete） → 结果：errno !== 0 时 warning(res.errmsg || '删除失败') 并结束；errno === 0 时 success('删除成功') 并 await requestList() 刷新列表。 （`src/views/expert/expertDraw/expertDrawList.vue#L337-L361`）
  2. 条件：仅在删除成功（errno === 0）后 → await this.requestList() 重新请求 /admin/expertExtract/list，被删事项从表格移除。（`callId`: expert__expertDrawList__c001__expertExtract） → 结果：列表与「数量」总数同步刷新。 （`src/views/expert/expertDraw/expertDrawList.vue#L356-L357`, `src/views/expert/expertDraw/expertDrawList.vue#L132-L150`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@current-change="requestList" / @size-change="seachList"`（`src/views/expert/expertDraw/expertDrawList.vue#L81-L84`）
- **前置条件**：current-page.sync 绑定 page、page-size.sync 绑定 size，page-sizes 取自 mixin 的 pageSizeArrayMixin
  1. 条件：仅在用户切换页码或每页条数时 → 切换页码直接 requestList()（保留 page/size）；切换每页条数先由 seachList() 把 page 置 1 再 requestList()；两者都以 {shId: this.$getShId(), size: this.size, page: this.page} GET /admin/expertExtract/list。（`callId`: expert__expertDrawList__c001__expertExtract） → 结果：按新的 page/size 重新加载列表并刷新 total。 （`src/views/expert/expertDraw/expertDrawList.vue#L81-L84`, `src/views/expert/expertDraw/expertDrawList.vue#L127-L150`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertDrawList__c001__expertExtract` | requestList | `GET /admin/expertExtract/list` | `f7849245d70fb771badf2a79efe02b1f093992310337d193f051f5e55e056ac2` | - | `src/views/expert/expertDraw/expertDrawList.vue#L142` |
| `expert__expertDrawList__c002__expertExtractSave` | saveEdit | `POST /admin/expertExtract/save` | `e78b8d596e1eb6ea70cc349c1ced9d2653a349d9f5cab7eeb453d4b2db928e3d` | if (!row.editTitle \|\| row.editTitle.trim() === '') { this.$message.warning('抽签事项不能为空'); return; ; if (row.editTitle.trim() === row.title) { // 内容没有变化，直接取消编辑 this.cancelEdit(row)... | `src/views/expert/expertDraw/expertDrawList.vue#L194-L199` |
| `expert__expertDrawList__c003__expertExtractSave` | saveNumEdit | `POST /admin/expertExtract/save` | `e78b8d596e1eb6ea70cc349c1ced9d2653a349d9f5cab7eeb453d4b2db928e3d` | if (!row.editSelectNum \|\| row.editSelectNum < 1) { this.$message.warning('抽签数必须大于0'); return; } ; if (row.editSelectNum === row.selectNum) { // 内容没有变化，直接取消编辑 this.cancelNumEdit(... | `src/views/expert/expertDraw/expertDrawList.vue#L261-L266` |
| `expert__expertDrawList__c004__expertExtractDelete` | 删除 | `POST /admin/expertExtract/delete` | `07d40e6db1bf223cc2f85098a75697ead796eb55e34ddb6cc0ef2a09e3617f9f` | - | `src/views/expert/expertDraw/expertDrawList.vue#L349-L352` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertDrawList__c001__expertExtract` | `data.list` | `list` | 是 | - | `src/views/expert/expertDraw/expertDrawList.vue#L145` |
| `expert__expertDrawList__c001__expertExtract` | `data.total` | `total` | 是 | - | `src/views/expert/expertDraw/expertDrawList.vue#L146` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `expert__expertDrawDetail`（参数：id, status, tagName，`src/views/expert/expertDraw/expertDrawList.vue#L313-L320`）
  - `push` → `expert__expertDrawNumber`（参数：id, title，`src/views/expert/expertDraw/expertDrawList.vue#L325-L331`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 在 beforeDestroy 按 needSetDataKeyMixin（本页为 ['page','size']）把 page/size 以 $route.fullPath 为键 commit('PAGE_COMMON_STATE') 缓存，下次进入本路由时由 created 回填。（`src/common/pageStateMixin.js#L22-L39`, `src/views/expert/expertDraw/expertDrawList.vue#L121-L124`）
- **[route_navigation]** `expert__expertDrawDetail`：drawResults → push /expert/expertDrawDetail（query: id、status、tagName）。（`src/views/expert/expertDraw/expertDrawList.vue#L312-L321`）
- **[route_navigation]** `expert__expertDrawNumber`：drawNumber → push /expert/expertDrawNumber（query: id、title）。（`src/views/expert/expertDraw/expertDrawList.vue#L324-L332`）
- **[api_mutation]** `/admin/expertExtract/save`：行内编辑标题与抽签数共用同一个保存接口（c002 传 id/title/tagId/selectNum，c003 传 id/title/tagId/selectNum），成功后只回写当前行字段、不重新拉列表。（`src/views/expert/expertDraw/expertDrawList.vue#L194-L199`, `src/views/expert/expertDraw/expertDrawList.vue#L261-L266`）

- **边界/异常**：saveEdit 时标题为空或全为空白字符 → warning('抽签事项不能为空') 后 return，不发请求，且不会自动退出编辑态（行仍停留在 isEditing）。（`src/views/expert/expertDraw/expertDrawList.vue#L181-L184`）
- **边界/异常**：saveEdit 时 trim 后的标题与原 row.title 相同 → 调用 cancelEdit(row) 直接退出编辑态、跳过保存请求（源码注释「内容没有变化，直接取消编辑」）。（`src/views/expert/expertDraw/expertDrawList.vue#L186-L190`）
- **边界/异常**：saveNumEdit 时 editSelectNum 为空 / 为 0 / 小于 1 → warning('抽签数必须大于0') 后 return，不发请求，行仍停留在编辑态。（`src/views/expert/expertDraw/expertDrawList.vue#L248-L251`）
- **边界/异常**：saveNumEdit 时 row.editSelectNum === row.selectNum（严格相等、不做 Number 转换） → 调用 cancelNumEdit(row) 直接退出编辑态、跳过保存请求；由于不做 Number 转换，若 row.selectNum 与 row.editSelectNum 类型不同（例如接口返回字符串 "10"、输入后 handleNumInput 已 parseInt 成数字 10），即便数值相同也判定不相等，仍会继续发保存请求。（`src/views/expert/expertDraw/expertDrawList.vue#L253-L257`）
- **边界/异常**：保存接口返回 errno !== 0 或请求抛异常 → errno !== 0 时 warning(res.errmsg || '保存失败')；异常时 error('保存失败')；两种分支都不复位 isEditing/isEditingNum，行保持编辑态以便重试。（`src/views/expert/expertDraw/expertDrawList.vue#L201-L210`, `src/views/expert/expertDraw/expertDrawList.vue#L268-L277`）
- **边界/异常**：用户在「删除抽签事项」确认框点击取消 → $confirm reject 后 catch 内直接 return，不发删除请求、无提示。（`src/views/expert/expertDraw/expertDrawList.vue#L339-L347`）
- **边界/异常**：/admin/expertExtract/list 返回 errno !== 0 或请求异常 → errno !== 0 时先复位 tableLoading 再 warning(res.errmsg)；请求异常（网络/HTTP 层 reject）时 catch 只复位 tableLoading，本页不再额外提示，列表与 total 保持旧值——该场景由全局 axios 响应拦截器统一提示/处理（非登录过期类错误弹「后台不能连接…」，401/556 走登录过期流程）。（`src/views/expert/expertDraw/expertDrawList.vue#L141-L149`）
- **边界/异常**：handleNumInput 收到无法解析为数字的输入 → isNaN(numValue) 成立时把 row.editSelectNum 置为 ''，不保留非法字符。（`src/views/expert/expertDraw/expertDrawList.vue#L294-L299`）
- **边界/异常**：模板在编辑输入框上写了 @keyup.esc="cancelEdit(row)" / @keyup.esc="cancelNumEdit(row)"（标题/抽签数各一处），但未加 .native → Element UI 2.15.3 的 el-input 不 emit keyup、也不转发 $listeners，Esc 取消在运行时不可达（原「Esc 取消编辑」流程不成立）；cancelEdit 只能由 saveEdit 在「trim 后标题与原 row.title 相同」时内部调用，cancelNumEdit 同理只在 saveNumEdit 判等时内部调用。（`src/views/expert/expertDraw/expertDrawList.vue#L26`, `src/views/expert/expertDraw/expertDrawList.vue#L51`, `src/views/expert/expertDraw/expertDrawList.vue#L186-L190`, `src/views/expert/expertDraw/expertDrawList.vue#L253-L257`, `src/views/expert/expertDraw/expertDrawList.vue#L214-L217`, `public/index.html#L33`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：pageStateMixin 只缓存 page/size；list 数据与行内编辑态（isEditing/isEditingNum/editTitle/editSelectNum 通过 $set 动态挂到行对象上）不进入缓存，刷新或重新进入本页后会按 page/size 重新请求 /admin/expertExtract/list 并重建行对象，未保存的编辑内容会丢失。（`src/common/pageStateMixin.js#L22-L39`, `src/views/expert/expertDraw/expertDrawList.vue#L153-L177`）

# `/new/tag` — 信息发布 > 文章分类标签

- **`pageId`**：`new__tag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/news/tag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L764-L771`

## 一、页面概览

「文章分类标签」页（/new/tag）位于「信息发布 -> 文章分类标签」，是文章分类标签维护的壳页面：入口模板只有一行 `<Tag :type="9"></Tag>`，列表渲染、增删改、拖拽排序与分页全部由共享组件 comp__components__tagComponents__Tag 承担（type=9 对应 tagMap 中的「分类标签」）。路由未声明静态隐藏，左侧菜单显隐由 permission.js 按后端返回的 res.path 动态重算；本路由不在免登录白名单内、无 meta.adminPerm 级别限制，登录后可直接通过 URL 直达。本页入口组件自身不发起任何后端请求（页面契约 apiCalls 为 0），业务接口由 Tag 内部发起：created 阶段发起 classificationList（分页列表），mounted 阶段仅调用 initDraggableUtil(moveTagSort) 绑定拖拽（拖拽结束时才发起 moveTagSort），以及弹窗提交时的 addClassification / updateClassification 与删除时的 deleteClassification。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 文章分类标签」进入 /new/tag；已登录管理员也可直接在地址栏访问 /new/tag（本路由无 query/params 依赖）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/tag`） · 静态隐藏：`False`
- 静态路由表未为该路由声明 meta.hidden（src/router/index.js 第 764–771 行只有 title），也没有配置 meta.adminPerm
- 本路由不在 permission.js 的硬编码隐藏名单内，meta.hidden 由 permission.js 第 42–44 行按后端返回的角色路径重算：checkPathExistence 在「信息发布」下命中 tag 时 hidden=false（左侧菜单显示），后端未下发该路径时 hidden=true（隐藏）
- 这层只决定左侧导航是否展示，不参与路由注册，也不影响 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内（permission.js 第 158 行只对 whiteList 中的路径直接放行），进入前必须通过登录态校验
- 缺少 shId / adminId / Authorization 时 permission.js 第 160–168 行重定向到 /login
- 动态路由已注册后，beforeEach 只按 to.matched 中的 meta.adminPerm 拦截（第 170–178 行）；本路由无 adminPerm，登录后可直接通过 URL 直达，不存在按后端菜单路径拦截 URL 直达的逻辑
- 无物理路由裁剪门禁：动态路由全量 addRoutes 注册，本路由不会被删除

### 2.3 页内控件门控（`uiElementGuards`）
- 入口模板不含任何 v-if / v-show / :disabled 权限指令，全页可见性直接继承 Tag 组件（第 1–2 行）
- Tag 顶部按钮由 type 决定：type === 15 显示「添加分组」，否则显示「添加分类」（本页 type=9，显示「添加分类」）
- 「返回」按钮受 config.returnBack 控制（v-if="config.returnBack"），父级未传 config 时取默认 {returnBack: true}，故本页显示「返回」
- 「是否显示」开关列仅 v-if="type === 1||type === 16"、文件库小程序码列仅 v-if="type === 5"、表决分组列仅 v-if="type === 15"、查询配置按钮仅 v-if="type === 13"——本页 type=9 时这些列/按钮都不渲染
- 拖拽排序列仅 v-if="showSort && !subCategoryEnabled"，本页 showSort 默认 true 且 subCategoryEnabled 默认 false，故显示；「添加子分类」按钮需 subCategoryEnabled && isParentRow(scope.row) 同时成立（本页 subCategoryEnabled 默认 false），故不渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 入口组件 tag.vue 自身没有 created/mounted 等钩子，渲染即挂载共享组件 Tag（固定 :type="9"）；由 Tag 的 created 调用 requestList()——subCategoryEnabled 为 false 时走分页分支，以 {page, size, type: 9, shId} 调用 apiHelper.classificationList 拉取列表，回填 tableData = res.data.list 与 total = res.data.total；errno !== 0 时仅 warning。；结果：渲染「分类数量：{total}」与分页表格（列：序号、分类标签、操作），此时无页面级 callId 需要计入。 （证据：`src/views/publish/news/tag.vue#L1-L4`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件 → Tag 的 mounted 调用 initializeSortable()：initDraggableUtil({context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList}) 为「序号」前的拖拽列绑定行拖拽排序，排序结果通过 moveTagSort 写回后端。；结果：列表行可拖拽调整顺序，拖拽完成后回调 requestList 重新拉取列表。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L17-L19`）

## 四、用户核心交互流

### 新增文章分类标签（`flow_add_category`）
- **触发入口**：`「添加分类」` / `@click="openAddTopCategory"`（`src/components/tagComponents/Tag.vue#L10-L10`）
- **前置条件**：type !== 15（本页 type=9，走 v-else 的「添加分类」分支）
  1. 条件：无条件 → openAddTopCategory() 把 selectObj 重置为 {id: 0, tagName: '', sortOrder: 0, parentId: null} 并置 dialogVisible = true。 → 结果：弹出标题为「添加分类」的弹窗（selectObj.id > 0 才显示「修改分类」）。 （`src/components/tagComponents/Tag.vue#L352-L355`, `src/components/tagComponents/Tag.vue#L95-L116`）
  2. 条件：仅在 add() 内两项校验通过后 → 点「确 定」触发 add()：校验 tagName 非空且不等于「其他」，组装 params = {shId, type: 9, id: selectObj.id} 并写入 tagName（subCategoryEnabled 为 false 时不带 parentId），因 selectObj.id 为 0 而调用 apiHelper.addClassification(params)。 → 结果：res.errno === 0 时关闭弹窗、重置 selectObj 并 requestList() 刷新列表；否则 $message.warning(res.errmsg) 保留弹窗。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 修改文章分类标签名称（`flow_edit_category`）
- **触发入口**：`「编辑」` / `@click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L79-L79`）
- **前置条件**：type !== 15（本页 type=9，直接就地开弹窗；type=15 时 update 会转跳表决分组编辑页）；该行在操作列始终渲染「编辑」按钮（无 v-if 守卫）
  1. 条件：无条件 → update(e) 把 selectObj.tagName = e[tagName]、selectObj.id = e.id、selectObj.sortOrder = e.sortOrder、selectObj.parentId = e.parentId ? e.parentId : null，再置 dialogVisible = true。 → 结果：弹窗标题变为「修改分类」并回填当前行名称。 （`src/components/tagComponents/Tag.vue#L339-L350`）
  2. 条件：仅在 add() 内两项校验通过后 → 点「确 定」触发同一 add()：因 selectObj.id > 0，改调 apiHelper.updateClassification(params)，params 中 id 为当前行 id。 → 结果：成功提示后关闭弹窗并 requestList() 刷新；失败仅 warning 并保留弹窗便于重试。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 删除文章分类标签（`flow_delete_category`）
- **触发入口**：`「删除」` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81-L81`）
- **前置条件**：操作列所有行都渲染「删除」按钮（无 v-if 守卫）；删除前必须通过 $confirm 二次确认
  1. 条件：无条件 → del(e) 弹出 $confirm「您确定要删除该分类标签吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」（type: warning），点「取消」则 Promise 的 then 不执行。 → 结果：取消后无任何请求发出，列表不变。 （`src/components/tagComponents/Tag.vue#L266-L280`）
  2. 条件：仅在用户确认删除后 → 以 {shId: this.$getShId(), id: e.id} 调用 apiHelper.deleteClassification(params)，随后按 res.errno 用 success/warning 弹出 res.errmsg。 → 结果：res.errno === 0 时先 delUpdatePage 修正页码（删除当前页最后一条时回退一页），再 requestList() 刷新列表。 （`src/components/tagComponents/Tag.vue#L268-L279`）

### 拖拽调整分类顺序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄（DraggedSvg 图标列）` / `initDraggableUtil({listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList})`（`src/components/tagComponents/Tag.vue#L17-L19`, `src/components/tagComponents/Tag.vue#L258-L265`）
- **前置条件**：showSort 为 true（默认）且 subCategoryEnabled 为 false（本页 type=9 满足），拖拽列才渲染
  1. 条件：无条件 → 拖拽结束后由 initDraggableUtil 以 moveTagSort 写回新的顺序，成功后执行 callback（requestList）重新拉取列表。 → 结果：列表顺序按后端结果重新渲染。 （`src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L372-L397`）

### 翻页与切换每页条数（`flow_paging`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/components/tagComponents/Tag.vue#L88-L91`）
- **前置条件**：v-if="!subCategoryEnabled" 成立（本页 subCategoryEnabled 默认 false），分页器才渲染
  1. 条件：无条件 → handleSizeChange(val) 置 size = val、handleCurrentChange() 沿用 current-page 同步后的 page，两者都调用 requestList() 以新的 page/size 重新请求 classificationList（type 恒为 9）。 → 结果：按新页码或每页条数刷新列表与总数。 （`src/components/tagComponents/Tag.vue#L365-L371`, `src/components/tagComponents/Tag.vue#L382-L397`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/components/tagComponents/Tag.vue#L11-L11`）
- **前置条件**：v-if="config.returnBack" 成立；本页未传 config，取组件默认 {returnBack: true}，故按钮可见
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退。 → 结果：返回/回退到上一页；本页无其他 outbound 跳转。 （`src/components/tagComponents/Tag.vue#L398-L401`, `src/components/tagComponents/Tag.vue#L145-L150`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面全部内容来自共享组件 Tag（:type="9"）：列表、分页、新增/编辑弹窗、删除、拖拽排序都在组件内部完成；组件 created 会发起 classificationList 请求，mounted 只调用 initializeSortable 绑定拖拽、不发起请求，moveTagSort 需用户拖拽结束才发起。（`src/views/publish/news/tag.vue#L1-L4`, `src/components/tagComponents/Tag.vue#L233-L238`）
- **[route_navigation]** `go(-1)（$router.go(-1)）`：点「返回」→ returnBack：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 回退上一页。（`src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：新增/修改时分类标签名为空（!selectObj.tagName） → 提示「分类标签名不能为空！」并 return，不发出保存请求（提示文案由 tagMap[9] = '分类标签' 拼出）。（`src/components/tagComponents/Tag.vue#L407-L407`, `src/components/tagComponents/Tag.vue#L210-L229`）
- **边界/异常**：分类标签名恰好为「其他」（selectObj.tagName === '其他'） → 提示「分类标签名不能为 其他 ！」并 return，属于业务保留名的硬校验。（`src/components/tagComponents/Tag.vue#L408-L408`）
- **边界/异常**：classificationList 返回 res.errno !== 0 → $message.warning(res.errmsg) 后 return，tableData 与 total 保持上一次的值，页面显示旧列表而非空表。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：删除确认框点「取消」 → $confirm 的 then 不执行，deleteClassification 不会被调用，列表保持不变；但该 .then 链没有 catch，取消动作会在控制台留下未捕获的 Promise rejection。（`src/components/tagComponents/Tag.vue#L268-L279`）
- **边界/异常**：列表/保存/删除请求发生 HTTP 层失败（axios reject，而非业务 errno !== 0） → http 封装返回的 Promise 直接 reject，requestList、add、del 内的 .then 链均无 catch，故产生未捕获的 Promise rejection；全局 axios 拦截器会弹出「后台不能连接，请检查网络或联系协会易系统管理员」，页面不上屏业务提示，tableData 与弹窗状态保持原样。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`）
- **边界/异常**：本页 type 固定为 9（文章分类标签） → 「是否显示」开关列（type 1/16）、文件库小程序码列（type 5）、表决分组列（type 15）、查询配置按钮（type 13）均不渲染，因此 changeIsShowStatus / getWxCode / freshCode 等组件内能力在本页不会被触发。（`src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L61-L74`, `src/components/tagComponents/Tag.vue#L82-L82`）
- **边界/异常**：subCategoryEnabled 为 false（本页未开启二级分类） → requestList 走分页分支（classificationList）而非树接口（classificationTree），不渲染「添加子分类」按钮，同时「序号」列与分页器正常显示。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L78-L78`, `src/components/tagComponents/Tag.vue#L88-L91`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 个 callId：列表、增删改、排序、分页全部由共享组件 Tag 内部实现（classificationList / classificationTree / addClassification / updateClassification / deleteClassification / moveTagSort / changeIsShowStatus / getWxCode / freshCode 等），组件内部请求细节未展开在本页入口切片内，故页面契约 apiCalls 为空。（`src/views/publish/news/tag.vue#L1-L15`, `src/components/tagComponents/Tag.vue#L125-L133`）
- **[other]**（`refId=None`）：入口模板除把 type=9 传给 Tag 外不含任何事件绑定与逻辑，因此本说明的 lifecycleInit / userFlows 步骤 coveredCallIds 全为空是契约口径（apiCalls: 0）而非漏报；交互细节的证据行号均取自共享组件 src/components/tagComponents/Tag.vue。（`src/views/publish/news/tag.vue#L1-L15`, `src/components/tagComponents/Tag.vue#L135-L150`）

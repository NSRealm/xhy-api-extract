# `/new/projectInvestTag` — 信息发布 > 项目地图分类

- **`pageId`**：`new__projectInvestTag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/projectInvest/projectInvestTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L651-L659`

## 一、页面概览

「项目地图分类」页（/new/projectInvestTag，路由 name projectInvestTag）位于「信息发布 -> 项目地图分类」，是项目地图分类的壳容器页面：模板只有一行组件调用，渲染共享分类管理组件 comp__components__tagComponents__Tag 并固定传入 :type="17"，页面自身 options 没有 created / mounted 逻辑、也没有任何直接接口调用。分类的分页列表、新增、编辑、删除、拖拽排序与「返回」上一页全部由该共享组件承担，组件内部通过 src/api/tag.js 的 classificationList / addClassification / updateClassification / deleteClassification / moveTagSort 访问后端。左侧菜单显隐由 permission.js 按后端返回的 res.path 动态重算，但不影响已登录管理员通过 URL 直达；本页直连后端契约数为 0，故 backendAuthSummary 为 null。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 项目地图分类」进入 /new/projectInvestTag（asyncRouterMap 动态路由，路径由父级 /new 与子级 projectInvestTag 拼成），已登录管理员也可直接在地址栏访问；页面内「返回」按钮通过 this.$closeTagView() 关闭当前标签页后 this.$router.go(-1) 回退到上一页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/projectInvestTag`） · 静态隐藏：`True`
- 静态路由表声明了隐藏标记（meta.hidden: true，本路由 meta 为 { title: '项目地图分类', hidden: true }）
- 该路由没有配置 meta.adminPerm，故 permission.js 第 42–44 行按后端菜单数据重算 hidden 时走 !checkPathExistence(role, route[i].path, path) 分支：后端返回的菜单路径包含 /new/projectInvestTag 时左侧菜单显示，未返回时隐藏；静态隐藏标记会被后端结果覆盖，此重算仅影响左侧导航显隐
- 该路由不在 permission.js 的硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空），菜单显隐不依赖前端写死的开关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为真且不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 中 whiteList.includes(to.path) 不成立，缺少 shId / adminId / Authorization 任一项时强制 next({path: '/login'})
- 登录后由 loadChamberRoutes → router.addRoutes 全量注册动态路由；beforeEach 只做两处拦截，一是登录态，二是 to.matched[].meta.adminPerm 低于当前管理员级别时 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，故已登录管理员可直达，不依据后端菜单路径拦截 URL 直达
- physicalRoutePruningGates 为空：路由表未按产品级别或分会做物理裁剪，任何已登录管理员都能到达本路由

### 2.3 页内控件门控（`uiElementGuards`）
- 页首主按钮在 type === 15 时渲染为「添加分组」（v-if="type === 15"），本页固定 :type="17"，因此走 v-else 分支显示「添加分类」
- 「返回」按钮仅在 config.returnBack 为真时渲染（v-if="config.returnBack"）；本页未传 config，使用组件默认值 () => ({ returnBack: true })，故返回按钮常显
- 「是否显示」列（含 el-switch 显隐开关，@change="changeTagIsShowStatus(scope.row)"）仅在 type === 1 || type === 16 时渲染，type=17 的项目地图分类不出现该列与开关
- 拖拽排序列（DraggedSvg）仅在 showSort && !subCategoryEnabled 时渲染；本页未开启二级分类（subCategoryEnabled 默认 false、showSort 默认 true），故显示拖拽列与序号列，并渲染分页器（v-if="!subCategoryEnabled"）
- 「查询配置」按钮仅在 type === 13（证书分类）时出现，本页 type=17 不渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 页面自身 options 只声明 name 与 components，没有 created / mounted / activated 钩子，因此进入路由时页面脚本不发起任何请求；首屏数据由子组件 Tag 的 created 钩子承担：调用 requestList()，以 props 的 type=17 与 this.$getShId() 组装 {page, size, type, shId} 后调用 classificationList 拉取分类分页列表（subCategoryEnabled 为 false，走分页分支；type 不在 [15] 内故不附加 sortField / sortType）。；结果：成功时把 res.data.list 写入 tableData、res.data.total 写入 total（页首展示「分类数量：N」）；errno !== 0 时仅 $message.warning(res.errmsg)，不覆盖已有列表与总数。 （证据：`src/views/publish/projectInvest/projectInvestTag.vue#L5-L12`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件 → 子组件 Tag 的 mounted 钩子执行 initializeSortable()，调用 initDraggableUtil({context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList})，为表格行启用拖拽排序（本页 showSort 默认 true 且 subCategoryEnabled 为 false，拖拽列渲染）。；结果：拖动行结束后由 moveTagSort 保存新的排序，成功后回调 requestList() 重新拉取列表以核对顺序。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L17-L19`）

## 四、用户核心交互流

### 新增项目地图分类（`flow_add_category`）
- **触发入口**：`添加分类` / `@click="openAddTopCategory"`（`src/components/tagComponents/Tag.vue#L10`）
- **前置条件**：type !== 15（本页固定 type=17），按钮文案为「添加分类」；弹窗内分类名称必填（maxlength=32），且不允许填写保留名「其他」
  1. 条件：无条件 → 点击「添加分类」执行 openAddTopCategory()，把 selectObj 重置为 {id: 0, tagName: '', sortOrder: 0, parentId: null} 并置 dialogVisible = true，打开标题为「添加分类」的弹窗（selectObj.id > 0 才显示「修改分类」）。 → 结果：弹出分类名称输入框，此时尚未提交任何请求。 （`src/components/tagComponents/Tag.vue#L352-L355`, `src/components/tagComponents/Tag.vue#L95-L116`）
  2. 条件：仅在 selectObj.tagName 非空且不等于「其他」时继续 → 点击「确定」执行 add()：组装 params = {shId: this.$getShId(), type: 17, id: this.selectObj.id, tagName}，当 selectObj.id 为 0 时调用 addClassification。 → 结果：errno === 0 时提示成功、关闭弹窗并清空 selectObj，随后 requestList() 刷新列表与「分类数量」；errno !== 0 时提示 res.errmsg 并保持弹窗内容。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 编辑项目地图分类名称（`flow_edit_category`）
- **触发入口**：`编辑（操作列）` / `@click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：行数据存在 id；type !== 15（type=15 时操作列的编辑会先转跳 /activitySet/resolveGroupEdit，本页不触发该分支）
  1. 条件：无条件 → 点击行内「编辑」执行 update(row)：把 row 的 tagName / id / sortOrder 与 parentId（为空时置 null 以便下拉显示 placeholder）回填到 selectObj，并置 dialogVisible = true。 → 结果：弹窗标题变为「修改分类」并以当前分类名回显，等待修改。 （`src/components/tagComponents/Tag.vue#L339-L350`, `src/components/tagComponents/Tag.vue#L95-L110`）
  2. 条件：仅在 selectObj.tagName 非空且不等于「其他」时 → 「确定」仍执行 add()，因 selectObj.id > 0 走 updateClassification 分支提交 {shId, type: 17, id, tagName}。 → 结果：errno === 0 时提示成功、关闭弹窗并 requestList() 重新拉取列表；errno !== 0 时提示 res.errmsg。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 删除项目地图分类（`flow_delete_category`）
- **触发入口**：`删除（操作列）` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：二次确认 el-messagebox：文案「您确定要删除该{tagMap[type]}吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，type=17 时拼接为「项目地图分类」
  1. 条件：仅在确认框点击「确定」后（Promise.then 分支） → 组装 params = {shId: this.$getShId(), id: row.id}（idName 取 this.idName，默认 'id'），调用 deleteClassification 删除该分类。 → 结果：无论结果如何都弹出 $message.success / $message.warning(res.errmsg)；仅 errno === 0 时才用 delUpdatePage 修正当前页码（删空末页时回退）并 requestList() 刷新列表。 （`src/components/tagComponents/Tag.vue#L266-L280`）

### 拖拽调整分类顺序（`flow_drag_sort`）
- **触发入口**：`序号/拖拽列拖行排序` / `mounted 中 initDraggableUtil 绑定的拖拽结束回调（apiMethod: moveTagSort）`（`src/components/tagComponents/Tag.vue#L17-L19`, `src/components/tagComponents/Tag.vue#L258-L265`）
- **前置条件**：showSort 为 true 且 subCategoryEnabled 为 false（本页成立，拖拽列渲染）；列表已有至少两行数据
  1. 条件：仅在用户拖动行并释放后 → initDraggableUtil 在拖拽结束时调用 apiMethod=moveTagSort 保存新的 sortOrder 序列，并以 callback=requestList 回调刷新列表。 → 结果：排序结果落库后重新拉取 classificationList，表格顺序与序号同步更新。 （`src/components/tagComponents/Tag.vue#L258-L265`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/components/tagComponents/Tag.vue#L11`）
- **前置条件**：config.returnBack 为真（本页未传 config，使用组件默认 { returnBack: true }）
  1. 条件：无条件 → 点击「返回」执行 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退浏览历史。 → 结果：离开项目地图分类页，回退到打开本页之前的标签页/页面。 （`src/components/tagComponents/Tag.vue#L398-L401`, `src/components/tagComponents/Tag.vue#L145-L150`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面唯一子组件，承担分类分页列表、新增/编辑/删除、拖拽排序与返回；组件内部通过 src/api/tag.js 的 classificationList / addClassification / updateClassification / deleteClassification / moveTagSort 访问后端。（`src/views/publish/projectInvest/projectInvestTag.vue#L1-L12`）
- **[api_mutation]** `src/api/tag.js#addClassification / updateClassification / deleteClassification`：共享组件内的三个写接口，分别对应新增分类、修改分类名与删除分类，均携带 shId 与 type=17，成功后统一回调 requestList() 刷新列表。（`src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`）
- **[route_navigation]** `$router.go(-1)（返回上一页）`：组件「返回」按钮先关闭当前标签页再回退浏览历史。（`src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：add() 时 selectObj.tagName 为空 → 提前 $message.warning(`项目地图分类名不能为空！`) 并 return，不发起 addClassification / updateClassification 请求，弹窗保持打开。（`src/components/tagComponents/Tag.vue#L407`）
- **边界/异常**：add() 时 selectObj.tagName === '其他' → 提前 $message.warning(`项目地图分类名不能为 其他 ！`) 并 return，禁止使用保留名「其他」。（`src/components/tagComponents/Tag.vue#L408`）
- **边界/异常**：classificationList 返回 errno !== 0 → $message.warning(res.errmsg) 后提前 return，tableData 与 total 保持原值，不渲染错误返回的数据；若请求是技术性失败（axios 响应错误拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject），requestList 的 .then 没有 catch，会产生未捕获的 Promise rejection。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：deleteClassification 返回 errno !== 0 → 仅提示 $message.warning(res.errmsg)；因刷新动作在 errno === 0 分支内，列表保持删除前状态，不执行页码修正。（`src/components/tagComponents/Tag.vue#L273-L278`）
- **边界/异常**：「是否显示」开关 changeTagIsShowStatus 在本页无入口 → 该 el-switch 所在列 v-if="type === 1||type === 16"，type=17 时整列不渲染，changeIsShowStatus 接口在本页不可达（仅 type=1/16 页面触发）。（`src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L432-L441`）
- **边界/异常**：在删除确认框点击「取消」（未确认删除） → el-messagebox 的 Promise 以 'cancel' reject，del() 只有 .then、没有 .catch，因此不会调用 deleteClassification，也不会刷新列表，但会留下未捕获的 Promise rejection（控制台可见 'cancel'）。（`src/components/tagComponents/Tag.vue#L266-L280`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面模板只透传 :type="17"，分类的增删改查、拖拽排序与返回全部实现在共享组件 comp__components__tagComponents__Tag 内；该组件另含按 type 条件触发的接口（freshCode 仅 type=15 表决分组、getWxCode 仅 type=5 文件库分类、changeIsShowStatus 仅 type=1/16），在本页 type=17 下均不触发，这些组件内部调用未计入本页 apiCalls；本页 matchedBackendRouteCount 为 0，故 backendAuthSummary 为 null，实际鉴权由全局 Axios 注入 Bearer Token 完成。（`src/views/publish/projectInvest/projectInvestTag.vue#L1-L2`, `src/components/tagComponents/Tag.vue#L123-L134`）
- **[other]**（`refId=None`）：tagMap 中 type 17 映射为「项目地图分类」，与路由 meta.title「项目地图分类」一致；弹窗标题、删除确认文案与必填提示文案均由该映射与 this.type 拼出，故本页不存在写死的其他分类名称。（`src/components/tagComponents/Tag.vue#L210-L229`, `src/components/tagComponents/Tag.vue#L266-L270`）

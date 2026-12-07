# `/training/examClassification` — 在线培训 > 考试分类管理

- **`pageId`**：`training__examClassification` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/exam/examClassification.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3055-L3063`

## 一、页面概览

「考试分类管理」页（/training/examClassification）是从「在线考试」页「分类管理」按钮进入的考试分类维护页，本页路由组件只是一个薄壳：模板仅一行 <Tag :type="18">，分类列表、新增/编辑、删除、拖拽排序、分页与「返回」等业务能力均由共享组件 Tag 承担。本页自身不直接发起任何后端接口，契约匹配到的后端路由数为 0；真实请求由 Tag 组件内部按 src/api/tag.js 的 classificationList / addClassification / updateClassification / deleteClassification / moveTagSort 发起，不计入本页 apiCalls，因此页级不做后端鉴权结论。静态路由声明了 meta.hidden: true，但运行时仍由 permission.js 按后端 res.path 重算菜单显隐；本路由需登录、无 meta.adminPerm 限制，登录后可直接通过地址栏访问。

## 二、四层权限与入口约束

- **访问入口**：「在线考试」页（/training/exam）工具栏的「分类管理」按钮（v-if="!hasRace"）执行 $router.push('/training/examClassification') 进入本页；也可由已登录管理员直接输入地址访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/examClassification`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true，但未配置 meta.adminPerm、也不在 permission.js 的硬编码隐藏名单内；运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden（非 adminPerm 分支取 !checkPathExistence(role, 父级 path, '/training/examClassification')），后端下发该菜单路径时左侧菜单显示，未下发时隐藏
- 该计算结果只影响左侧导航显隐，不改变路由注册与地址栏可达性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 158 行的 whiteList 数组内，属于需登录路由：shId / adminId / Authorization 任一缺失时被重定向到 /login（第 160–168 行）
- 登录后由 loadChamberRoutes 拉取后端菜单并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（第 170–178 行）；本路由未配置 meta.adminPerm，不会触发第 173–176 行的非超管重定向 /dashboard/home，也不按后端菜单的 res.path 对地址栏直达做拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板无任何 v-if / v-show / :disabled（只有 <Tag :type="18"></Tag>），页内可见性完全由 Tag 组件内部决定
- 以 type=18 渲染时：「添加分类」按钮显示（v-else 分支，type !== 15）、「添加分组」按钮不显示（v-if="type === 15" 不成立）
- Tag 的 config prop 未传入，取默认值 { returnBack: true }，因此页面上始终显示「返回」按钮（点击 returnBack → $closeTagView + $router.go(-1)）
- 「是否显示」列仅在 type === 1 || type === 16 时渲染，本页 type=18 不渲染该列
- 「删除」前有 $confirm 二次确认（文案按 tagMap[18]='考试分类' 生成：您确定要删除该考试分类吗？删除后关联数据会丢失且不可恢复）
- 「添加子分类」按钮、上级分类下拉、树形子行与 classificationTree 接口均由 subCategoryEnabled 控制（默认 false），本页不渲染也不调用；拖拽手柄列由 showSort（默认 true）且 !subCategoryEnabled 决定，本页渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 路由组件仅渲染 <Tag :type="18">；子组件 Tag 的 created 钩子调用 requestList()，以 page / size / type=18 / shId 调 classificationList 拉取考试分类（tagMap[18]='考试分类'），成功后写入 tableData 与 total。本页未启用二级分类（subCategoryEnabled 默认 false），走分页列表分支而非 classificationTree。；结果：渲染「分类数量：N」与分类列表（拖拽手柄列、序号、分类名称、操作列），分页默认每页 10 条。 （证据：`src/views/onlineTraining/exam/examClassification.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件 → Tag 的 mounted 钩子调用 initializeSortable()，用 initDraggableUtil({ context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList }) 为表格行启用拖拽排序，拖拽结束调用 moveTagSort 持久化顺序并重新 requestList()。；结果：支持拖拽调整考试分类顺序并写回后端，随后刷新列表。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`）

## 四、用户核心交互流

### 新增/编辑考试分类（`flow_add_or_edit_category`）
- **触发入口**：`添加分类 / 编辑` / `@click="openAddTopCategory" / @click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L10`, `src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：本页类型固定为 type=18，对话框标题与校验文案取 tagMap[18]='考试分类'；新增与编辑复用同一个 el-dialog（:visible.sync="dialogVisible"）
  1. 条件：无条件 → 「添加分类」把 selectObj 重置为 { id: 0, tagName: '', sortOrder: 0, parentId: null } 后打开弹窗；「编辑」把该行的 tagName / id / sortOrder / parentId 填入 selectObj 后打开弹窗。 → 结果：展示考试分类名称输入弹窗（输入框 placeholder 为空，点「取 消」关闭并重置 selectObj）。 （`src/components/tagComponents/Tag.vue#L339-L355`, `src/components/tagComponents/Tag.vue#L95-L116`）
  2. 条件：仅在 selectObj.tagName 非空且不等于 '其他' 时 → 点击弹窗「确 定」触发 add()：selectObj.id 为空时调 addClassification，否则调 updateClassification（参数 shId、type=18、id、tagName）；errno===0 时关闭弹窗、重置 selectObj 并 requestList() 刷新。 → 结果：列表出现新分类或被编辑后的分类名；名称为空提示「考试分类名不能为空！」，名称等于「其他」提示「考试分类名不能为 其他 ！」。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 删除考试分类（`flow_delete_category`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：$confirm 二次确认（删除后关联数据会丢失且不可恢复）
  1. 条件：仅在确认弹窗点击确定后 → del(e) 以 { shId: this.$getShId() } 加上 id 调 deleteClassification（POST /classification/deleteOne），errno===0 时先用 delUpdatePage 回退页码，再 requestList() 刷新。 → 结果：分类从列表移除，分类数量与分页同步刷新。 （`src/components/tagComponents/Tag.vue#L266-L280`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面唯一主体：挂载共享分类管理组件 Tag 并固定传 :type="18"，由其内部承担分类列表、增删改与拖拽排序的全部交互与请求。（`src/views/onlineTraining/exam/examClassification.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L233-L238`）
- **[api_mutation]** `src/api/tag.js#moveTagSort（POST /admin/classification/move）`：拖拽排序结束由 initDraggableUtil 回调 moveTagSort 写回分类顺序，成功后重新拉取列表。（`src/components/tagComponents/Tag.vue#L258-L265`）
- **[route_navigation]** `history:$router.go(-1)（Tag 组件「返回」按钮）`：config.returnBack 默认为 true，点击「返回」执行 returnBack()：$closeTagView() 关闭当前页签后 $router.go(-1) 回退上一页。（`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：本页没有直接的后端接口调用 → 契约 matchedBackendRouteCount = 0，页级 apiCalls 为空、backendAuthSummary 为 null；所有分类读写请求由共享组件 Tag 在组件内部发起，页级不推断鉴权结论。（`src/views/onlineTraining/exam/examClassification.vue#L1-L17`）
- **边界/异常**：分类列表请求失败（errno !== 0） → requestList 只 $message.warning(res.errmsg) 并 return，tableData / total 保留上一次数据，页面不会清空。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：type=18 时的接口来源 → 本页未传 apiMethods，Tag 的 apiHelper 直接取 src/api/tag.js 默认的 addClassification / deleteClassification / classificationList / classificationTree / updateClassification，因此请求落在 /admin/classification/*；type=15 的「添加分组」分支与 type===13 的「查询配置」按钮在本页均不出现。（`src/components/tagComponents/Tag.vue#L151-L154`, `src/components/tagComponents/Tag.vue#L181-L186`, `src/components/tagComponents/Tag.vue#L9-L10`）
- **边界/异常**：分类列表/新增/删除接口在 HTTP 层失败（reject）或删除二次确认被取消 → 全局 axios 响应拦截器先提示（网络类错误弹「后台不能连接，请检查网络或联系协会易系统管理员」）后 reject；Tag 内 requestList、add、del 的 .then 均无 .catch（del 的 $confirm(...) 也直接 .then），因此 await 之后的提示与刷新不执行并产生未捕获的 Promise rejection：requestList 失败时 tableData/total 保留旧值；del 取消确认或删除请求 reject 时列表不刷新；add 请求 reject 时弹窗保持打开。（`src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L392-L396`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面全部业务交互由共享组件 Tag（type=18）承担，其分类增删改查、拖拽排序与分页逻辑未展开在本页入口切片内；组件内另有 freshCode、getWxCode、changeIsShowStatus 三处调用，分别只绑定在 type=15 的表决二维码、type=5 的小程序码与 type∈{1,16} 的「是否显示」开关列上，本页 type=18 分支不会触发。（`src/components/tagComponents/Tag.vue#L288-L295`, `src/components/tagComponents/Tag.vue#L307-L327`, `src/components/tagComponents/Tag.vue#L432-L435`）
- **[runtime_dependent]**（`refId=None`）：分类列表的实际排序取决于后端 /admin/classification/getList 的默认顺序：Tag 仅在 type=[15] 时附加 sortField='sort_order' / sortType='desc'，本页不附加；分页器 :page-size 固定为字面量 10（未绑定 this.size），@size-change 只把所选条数写入 this.size 供下一次请求使用，分页器每页条数显示不回显；total 取 res.data.total。（`src/components/tagComponents/Tag.vue#L382-L396`, `src/components/tagComponents/Tag.vue#L88-L91`, `src/components/tagComponents/Tag.vue#L365-L368`）

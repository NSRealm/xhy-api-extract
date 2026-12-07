# `/new/journalTag` — 信息发布 > 电子会刊分类

- **`pageId`**：`new__journalTag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/journal/journalTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L581-L589`

## 一、页面概览

「电子会刊分类」页（/new/journalTag）是「信息发布 -> 电子会刊分类」下的二级路由，入口模板只有一行 <Tag :type="4">，页面自身不直接发起任何后端请求（0-API）。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定，路由准入只校验登录态、不按后端菜单路径拦截 URL 直达。会刊分类的数量统计、添加/编辑/删除、分页与拖拽排序全部由共享组件 comp__components__tagComponents__Tag（type=4 会刊分类）内部完成；进入路径为「电子会刊」列表页顶部「会刊分类」按钮，组件「返回」按钮点击后 $closeTagView 关闭页签并 $router.go(-1) 回退到来源页（通常为「电子会刊」列表）。

## 二、四层权限与入口约束

- **访问入口**：由「信息发布 -> 电子会刊」列表页 journalList.vue 顶部「会刊分类」按钮触发 jumpToTag()，执行 this.$router.push({ path: '/new/journalTag' }) 进入；也可由已登录管理员通过 URL 直达。左侧菜单归属「信息发布 -> 电子会刊分类」。
- **URL 参数**：本页不读取 $route.query / $route.params 参数；组件所需分类类型由固定 prop :type="4" 传入，列表页码与每页条数由 Tag 组件内部 data（page=1、size=10）维护。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/journalTag`） · 静态隐藏：`True`
- 静态路由元信息声明 hidden: true（staticHidden），但未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此该静态 hidden 不是最终结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/journalTag') 判断后端返回的 res.path 是否包含本路径——后端菜单返回 /new/journalTag 时左侧显示「信息发布 -> 电子会刊分类」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 loadChamberRoutes 拉取协会详情后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板为单行 <Tag :type="4"></Tag>，无 v-if / v-show 条件，也没有页面级按钮；全部操作按钮由共享组件按 type 分支决定。
- 组件顶部按钮按 type 分支渲染：type !== 15 时显示「添加分类」（openAddTopCategory），本页 type=4 走该分支；type === 15 的「添加分组」在本页不可达。
- 「返回」按钮由组件 config.returnBack 控制，本页未传 config，取默认值 { returnBack: true }，因此该按钮会渲染。
- 表格「是否显示」开关列仅在 type === 1 || type === 16 时渲染，本页 type=4 不出现该列；「序号」列与分页器仅在 subCategoryEnabled 为 false 时渲染，本页未开启二级分类故均出现。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 共享组件 Tag 以固定属性 :type="4"（会刊分类）渲染；其 created 钩子立即调用 requestList() 发起首个分类列表请求，页面层 journalTag.vue 自身没有 created/mounted 钩子，不追加任何初始化请求。；结果：渲染「分类数量：{{ total }}」统计、会刊分类表格与顶部「添加分类」「返回」按钮；分类数据由组件内部 classificationList 携带 type=4、page、size、shId 调用 /admin/classification/getList 获取。 （证据：`src/views/publish/journal/journalTag.vue#L1-L2`, `src/views/publish/journal/journalTag.vue#L5-L13`, `src/components/tagComponents/Tag.vue#L3-L13`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件：Tag 组件 mounted 钩子必然调用 initializeSortable()（拖拽手柄列的渲染条件才是 showSort && !subCategoryEnabled，本页 showSort 默认 true、subCategoryEnabled 默认 false，故该列显示） → 组件 mounted 钩子调用 initializeSortable()，通过 initDraggableUtil({ context, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList }) 绑定表格行拖拽排序。；结果：表格首列出现拖拽手柄（DraggedSvg）；拖拽结束按 shId + id + sortOrder 提交 moveTagSort（POST /admin/classification/move），errno === 0 时才回调 requestList() 重新拉取；失败时工具把 tableData 还原为拖拽前快照并提示 errmsg，不刷新列表；另有一次 3 秒节流，节流期内的再次拖拽只提示「操作过于频繁」并还原列表。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L17-L19`, `src/utils/sortOrder.js#L82-L126`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：本页唯一内容为共享组件 Tag（src/components/tagComponents/Tag.vue），由其渲染「分类数量」统计、会刊分类名列、操作列「编辑」「删除」、顶部「添加分类」与「返回」、分页器与拖拽排序；新增/编辑共用一个 el-dialog，标题按 selectObj.id > 0 显示「修改分类」或「添加分类」。（`src/views/publish/journal/journalTag.vue#L1-L2`, `src/components/tagComponents/Tag.vue#L93-L117`）
- **[api_mutation]** `GET /admin/classification/getList、POST /admin/classification/addOne、POST /admin/classification/updateOne、POST /admin/classification/deleteOne、POST /admin/classification/move`：会刊分类的列表查询与增删改、拖拽排序接口全部由共享组件 Tag 内部发起（本页契约未单独解析这些调用点），页面包装层不发包：新增走 addClassification、编辑走 updateClassification、删除走 deleteClassification、排序走 moveTagSort。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/api/tag.js#L5-L28`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：组件「返回」按钮（config.returnBack 默认 true 时渲染）触发 returnBack()：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退到来源页（通常为「信息发布 -> 电子会刊」列表）。（`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 内部执行 store.commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由)，把本页从多页签访问记录中移除。（`src/common/index.js#L250-L260`）

- **边界/异常**：分类名称为空或等于「其他」时点击弹窗「确 定」 → add() 直接 $message.warning 并 return（文案模板为 `${this.tagMap[this.type]}名不能为空！` / `${this.tagMap[this.type]}名不能为 其他 ！`，本页 type=4 渲染为「会刊分类名不能为空！」「会刊分类名不能为 其他 ！」），不发起 addClassification / updateClassification 请求。（`src/components/tagComponents/Tag.vue#L406-L414`）
- **边界/异常**：点击操作列「删除」 → del() 先弹 $confirm「您确定要删除该会刊分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，确认后才调用 deleteClassification；成功时按 delUpdatePage 修正页码并 requestList() 刷新。点「取消」时 $confirm 返回 rejected Promise，del() 未追加 .catch，故不发起请求也不刷新列表（该 rejection 未被捕获）。（`src/components/tagComponents/Tag.vue#L266-L280`）
- **边界/异常**：分类接口发生网络级失败（HTTP 错误或超时），而非业务 errno 非 0 → 组件只在 .then 中处理业务 errno、未追加 .catch：axios 响应拦截器先统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」，随后 Promise rejection 未被捕获；requestList 不更新 tableData/total，add() 的弹窗保持打开（仅 errno === 0 才关闭并重置表单），del() 不清页码。（`src/components/tagComponents/Tag.vue#L392-L396`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：分类列表为空（total=0） → 表格显示暂无数据，但顶部「添加分类」按钮无 v-if 条件仍可点击（openAddTopCategory 会重置 selectObj 并打开弹窗），可新增首个会刊分类。（`src/components/tagComponents/Tag.vue#L9-L10`, `src/components/tagComponents/Tag.vue#L352-L355`）
- **边界/异常**：后端 /admin/classification/getList 返回 errno !== 0 → requestList() 直接 $message.warning(res.errmsg) 返回，tableData / total 不更新（保持上一次的值，首屏时 tableData 为 []、total 为 0），分类数量按现有 total 显示。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：组件选项声明 name: "trainingTag"，与路由配置 name: "journalTag" 不一致 → 本路由 keepAlive 为 false，常规访问不受影响；若后续开启按路由名缓存，<keep-alive> 无法按 journalTag 命中该组件。（`src/views/publish/journal/journalTag.vue#L7-L11`, `src/router/index.js#L581-L589`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页行为 100% 委托给共享组件 Tag（src/components/tagComponents/Tag.vue）：会刊分类的列表加载、新增/编辑/删除、拖拽排序、分页均在其内部实现，实际可达的接口为 classificationList / addClassification / updateClassification / deleteClassification / moveTagSort；同文件还 import 了 classificationTree（仅 subCategoryEnabled 为真时调用）与 changeIsShowStatus（仅 type === 1 || type === 16 的「是否显示」开关触发），在本页 type=4、未开启二级分类的条件下两者均为死分支不可达。以上都未展开在本页入口切片内；因此 userFlows 为空数组（入口模板 <Tag :type="4"> 无任何 @click / @change / @submit 绑定），实际交互入口全部位于该共享组件内部。（`src/views/publish/journal/journalTag.vue#L1-L12`, `src/components/tagComponents/Tag.vue#L233-L265`, `src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L372-L428`）

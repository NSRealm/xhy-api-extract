# `/new/ChamberGuide` — 信息发布 > 社团介绍

- **`pageId`**：`new__ChamberGuide` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/chamberGuide/chamberGuide.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L362-L370`

## 一、页面概览

「社团介绍」页（/new/ChamberGuide）挂在左侧「信息发布 -> 社团介绍」下，是本会/分会社团介绍栏目的列表管理页：顶部展示「介绍上线：onlineCount/num」，表格列出栏目配图、栏目、内容、发布时间与发布状态，并提供新增/编辑（跳转 new__ChamberGuideModify）、删除、上线/下线、上轮播、排序号点改与拖拽排序。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，但不限制已登录管理员通过 URL 直达。首屏在 mounted 中先调用 /admin/infoApp/chamber_guide/list 拉列表，再初始化以共享组件 DraggedSvg 为拖拽手柄的 Sortable；写操作分别打到 /admin/infoApp/chamber_guide/delete、/admin/infoApp/chamber_guide/online、/admin/infoApp/category/move 与 /admin/infoApp/homeSlide/add。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 社团介绍」进入 /new/ChamberGuide；该路由是 /new 父路由（component: Home，redirect 指向 /new/ChamberGuide）的二级子路由，也可由已登录管理员在地址栏直接访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/ChamberGuide`） · 静态隐藏：`False`
- 静态路由表里该路由只声明了 meta.title「社团介绍」与 meta.icon 'sign'，没有 meta.hidden、也没有 meta.adminPerm
- 该路由未配置 meta.adminPerm，permission.js 第 42–44 行 getAddRoute 用 !checkPathExistence(role, '/new', '/new/ChamberGuide') 重新赋值 child.meta.hidden：后端菜单接口返回该路径时左侧导航显示，未返回时隐藏；这一层只影响左侧菜单显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 第 158 行 whiteList.includes(to.path) 对本路由不成立，缺少 shId/adminId/authorization 时统一 next({ path: '/login' })
- 登录后 loadChamberRoutes 依据后端菜单全量 router.addRoutes 注册动态路由，beforeEach 只在 to.matched 命中 meta.adminPerm 且当前管理员级别不足时改道 /dashboard/home；本路由没有 meta.adminPerm，因此不存在按管理员级别拦截 URL 直达的规则

### 2.3 页内控件门控（`uiElementGuards`）
- 分支机构下拉框仅在 !branchIdMixin && haveBranch 时渲染（branchIdMixin/haveBranch 由 mixin 读取 localStorage 的 branchId/haveBranch 得到）
- 「添加介绍」按钮仅在 !branchIdMixin && !branchId 时渲染：只有本会身份且未选中任何分支机构时才可新增介绍栏目
- 行内「删除」按钮仅当 scope.row.categorySn*1 >= 1150 时渲染，内置栏目（categorySn 小于 1150）不显示删除入口
- 行内「上轮播」按钮仅当 scope.row.publishStatus === 1 时渲染
- 「序号」列联动 updateSortOrderObj.categoryId === scope.row.id：命中时该行渲染 el-input（v-focus、@input=sortOrderInput、@blur=confirmSortOrder、@keyup.enter.native 触发 blur），否则渲染可点击的排序号文本
- 顶部统计文案「介绍上线：{{ onlineCount || 0 }}/{{ num || 0 }}」随列表接口返回的 onlineCount 与 count 变化

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 5 条 xhy-info-service 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 在发包前自动注入 shId/branchId 并附加 MD5 签名（sign 与 signTimeStamp）。

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → mounted 首句调用 requestList(1)：以 { shId: this.$getShId(), page: 1, limit: 10 } 组装参数，this.branchId 有值时再追加 branchId，调用 GET /admin/infoApp/chamber_guide/list。（覆盖 `callId`: new__ChamberGuide__c002__getChamberGuideList）；结果：errno === 0 时逐行补 index（(val - 1) * 10 + i + 1）、把 foreword 的 &nbsp; 替换为空格并追加「...」、按 publishStatus === 1 生成 publishShow，随后写入 tableData，并回填 num = res.count、onlineCount = res.onlineCount、nextMaxSort；若之前有 selectedRow 则按 id 重新定位并 toggleRowSelection 恢复高亮。 （证据：`src/views/publish/chamberGuide/chamberGuide.vue#L180-L183`, `src/views/publish/chamberGuide/chamberGuide.vue#L290-L336`）
2. **[mounted]** 条件：无条件 → 紧接着调用 initializeSortable()，用 initDraggableUtil 在 .el-table__body-wrapper tbody 上创建 Sortable（handle 固定为 '.draggedSvg'，listName 'tableData'，apiMethod = updateChamberGuideSort，getId = item => item.categoryId，callback = () => this.requestList(this.val)）；与步骤 1 的列表请求按源码顺序同步发起、无 await 阻塞、异步并发完成。；结果：表格首列的 DraggedSvg 成为唯一拖拽手柄（handle 类名 draggedSvg），拖拽落点确定后会以 categoryId 为准调用 POST /admin/infoApp/category/move 并回调刷新列表。 （证据：`src/views/publish/chamberGuide/chamberGuide.vue#L180-L183`, `src/views/publish/chamberGuide/chamberGuide.vue#L233-L241`, `src/utils/sortOrder.js#L75-L104`）

## 四、用户核心交互流

### 新增介绍栏目（跳转编辑社团介绍页新增态）（`flow_add_chamber_guide`）
- **触发入口**：`添加介绍` / `@click="popupDialog_add()"`（`src/views/publish/chamberGuide/chamberGuide.vue#L19-L21`）
- **前置条件**：按钮仅在 !branchIdMixin && !branchId 时渲染（本会身份且未选中分支机构）
  1. 条件：无条件 → 先把 { maxNum: this.num } 提交到 Vuex 的 selectChaItem，再 $router.push({ path: '/new/ChamberGuideModify', query: { maxNum: this.num } }) 跳转到新增页。 → 结果：进入 new__ChamberGuideModify 的新增态（无 query.id），目标页据此用 maxNum 计算默认排序号 maxNum+1。 （`src/views/publish/chamberGuide/chamberGuide.vue#L367-L378`）

### 编辑已有介绍栏目（`flow_modify_chamber_guide`）
- **触发入口**：`编辑` / `@click="popupDialog_modify(scope.row)"`（`src/views/publish/chamberGuide/chamberGuide.vue#L108-L121`）
- **前置条件**：行数据由表格 scope.row 直接传入，无额外汇总条件
  1. 条件：仅在 row 为真值时（模板始终传入 scope.row） → 先 commit('selectChaItem', { id: row.id, maxNum: this.num })，再 $router.push({ path: '/new/ChamberGuideModify', query: { maxNum: this.num, id: row.id } })。 → 结果：进入编辑态，目标页 created 中因 id 非空而调用 /admin/infoApp/chamber_guide/{id}/detail 回填表单。 （`src/views/publish/chamberGuide/chamberGuide.vue#L380-L394`）

### 删除介绍栏目（`flow_delete_chamber_guide`）
- **触发入口**：`删除` / `@click="popupDialog_delete(scope.row)"`（`src/views/publish/chamberGuide/chamberGuide.vue#L111-L113`）
- **前置条件**：行满足 scope.row.categorySn*1 >= 1150（内置栏目不渲染删除按钮）；删除前必须通过「栏目删除」弹窗二次确认（:close-on-click-modal="false"）
  1. 条件：无条件 → popupDialog_delete(row) 先置 dialogVisible_delete = true、selectedRow = row，再用 deleteMsgTemplate 把 %CATEGORY% 替换为 row.category 生成弹窗正文。 → 结果：弹出「栏目删除」确认框，提示删除后该栏目将不在前端小程序界面显示。 （`src/views/publish/chamberGuide/chamberGuide.vue#L25-L32`, `src/views/publish/chamberGuide/chamberGuide.vue#L396-L402`）
  2. 条件：点击弹窗内「确 定」（按钮绑定 v-prevent-re-click 防重复提交） → submit_delete() 先把 dialogVisible_delete 置 false，再调用 requestDelete()：deleteChamberGuide({ shId: this.$store.state.shId, categoryId: this.selectedRow.categoryId || '' }) → POST /admin/infoApp/chamber_guide/delete。（`callId`: new__ChamberGuide__c003__deleteChamberGuide） → 结果：res.errno == '0' 时以 requestList(this.val) 重新拉取列表（删除的栏目立即从表格消失），否则 $message.warning(res.errmsg)。 （`src/views/publish/chamberGuide/chamberGuide.vue#L339-L350`, `src/views/publish/chamberGuide/chamberGuide.vue#L453-L456`）

### 栏目上线 / 下线（`flow_toggle_chamber_guide_status`）
- **触发入口**：`「下线」/「上线」（按 scope.row.publishStatus === 1 ? "下线" : "上线" 动态显示）` / `@click="popupDialog_offline(scope.row)"`（`src/views/publish/chamberGuide/chamberGuide.vue#L114-L116`）
- **前置条件**：行数据的 publishStatus 决定走「栏目下线」还是「栏目上线」分支
  1. 条件：仅在 row.publishStatus === 1 时（下线分支） → 用 offlineMsgTemplate 生成 offlineMsg 并置 dialogVisible_offline = true。 → 结果：弹出「栏目下线」二次确认。 （`src/views/publish/chamberGuide/chamberGuide.vue#L34-L42`, `src/views/publish/chamberGuide/chamberGuide.vue#L404-L408`）
  2. 条件：仅在 row.publishStatus !== 1 时（上线分支） → 用 onlineMsgTemplate 生成 onlineMsg 并置 dialogVisible_online = true。 → 结果：弹出「栏目上线」二次确认。 （`src/views/publish/chamberGuide/chamberGuide.vue#L44-L52`, `src/views/publish/chamberGuide/chamberGuide.vue#L408-L411`）
  3. 条件：点击对应弹窗的「确 定」 → submit_offline() 调用 stateChange(0)、submit_online() 调用 stateChange(1)，随后把对应 dialogVisible_* 置 false；stateChange(status) 以 { shId: this.$getShId(), id: this.selectedRow.id, publishStatus: status } POST /admin/infoApp/chamber_guide/online。（`callId`: new__ChamberGuide__c004__chamberGuideOnline） → 结果：errno === 0 时以 $message.warning('操作成功') 提示并 requestList(this.val) 刷新「已发布/未发布」与顶部上线数；否则 warning(res.errmsg)。 （`src/views/publish/chamberGuide/chamberGuide.vue#L352-L365`, `src/views/publish/chamberGuide/chamberGuide.vue#L443-L451`）

### 把介绍栏目上首页轮播（`flow_add_to_home_slide`）
- **触发入口**：`上轮播` / `@click="popupDialog_slide(scope.row)"`（`src/views/publish/chamberGuide/chamberGuide.vue#L117-L119`）
- **前置条件**：仅已发布（scope.row.publishStatus === 1）的行渲染「上轮播」按钮；必须通过「添加轮播」弹窗二次确认
  1. 条件：无条件 → popupDialog_slide(row) 生成 `您确定要【${row.category}】添加至轮播吗？添加后请在轮播列表进行下一步操作，请谨慎操作！` 并置 dialogVisible_slide = true。 → 结果：弹出「添加轮播」确认框。 （`src/views/publish/chamberGuide/chamberGuide.vue#L54-L62`, `src/views/publish/chamberGuide/chamberGuide.vue#L414-L417`）
  2. 条件：点击「确 定」（按钮绑定 v-preventReClick） → submit_slide() 组装 { articleId: selectedRow.id, infoType: selectedRow.categorySn, parentSn: Math.floor(selectedRow.categorySn / 100), shId: this.$getShId(), slideImg: selectedRow.thumbImg, slideTitle: selectedRow.category, publishStatus: 1, slideType: 0 }，先 if (!params.articleId) return，再 if (!params.slideImg) return this.$message.warning('请上传配图！')，校验通过后 POST /admin/infoApp/homeSlide/add。（`callId`: new__ChamberGuide__c005__addHomeSlide） → 结果：errno === 0 提示「操作成功」，否则 warning(res.errmsg)；无论成功失败都会把 dialogVisible_slide 置 false 关闭弹窗。 （`src/views/publish/chamberGuide/chamberGuide.vue#L419-L441`）

### 就地修改栏目排序号（`flow_edit_sort_order`）
- **触发入口**：`序号列的可点击排序号文本` / `@click="updateSortOrder(scope.row)"`（`src/views/publish/chamberGuide/chamberGuide.vue#L77-L83`）
- **前置条件**：行必须有 id（updateSortOrder 首行 if (!row.id) return）
  1. 条件：无条件 → updateSortOrder(row) 把 updateSortOrderObj 置为 { categoryId: row.id, sortOrder: row.sortOrder }，该行序号列的 el-input 因 updateSortOrderObj.categoryId === scope.row.id 而渲染出来。 → 结果：排序号进入就地编辑态，输入框自动聚焦。 （`src/views/publish/chamberGuide/chamberGuide.vue#L70-L86`, `src/views/publish/chamberGuide/chamberGuide.vue#L187-L193`）
  2. 条件：输入过程中（@input=sortOrderInput） → sortOrderInput(val)：isNaN(val * 1)（非数字）时截掉最后一位后递归调用自身再次校验；负数（val * 1 < 0）或含小数点时只截掉最后一位、不再递归（例如一次性输入/粘贴「1.5」会只剩「1.」）；typeof (val * 1) !== 'number' 这一前置判断对数字运算结果恒为 false，实际不生效。 → 结果：大多非法字符被即时截断，但负数/小数点分支不递归，仍可能残留「-」「1.」这类非整数文本，并会原样进入 confirmSortOrder 的提交参数。 （`src/views/publish/chamberGuide/chamberGuide.vue#L195-L204`）
  3. 条件：输入框失焦或按键回车（@keyup.enter.native="$event.target.blur()" 触发 blur） → confirmSortOrder()：!this.updateSortOrderObj.sortOrder 时 warning('请输入正确的排序号！') 并 return；按 categoryId 在 tableData 中找行；item.sortOrder === updateSortOrderObj.sortOrder 时清空 categoryId 后 return；item.categoryId 为空时直接 return；否则以 { shId: this.$getShId(), sortOrder: updateSortOrderObj.sortOrder, id: categoryId } POST /admin/infoApp/category/move。（`callId`: new__ChamberGuide__c001__updateChamberGuideSort） → 结果：errno === 0 时提示成功、requestList(this.val) 重拉列表并清空编辑态；否则仅 warning(res.errmsg)，编辑态保留。 （`src/views/publish/chamberGuide/chamberGuide.vue#L206-L231`）

### 拖拽手柄调整栏目顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg，内部 class 为 draggedSvg）` / `Sortable onEnd（handle: '.draggedSvg'）`（`src/views/publish/chamberGuide/chamberGuide.vue#L64-L69`, `src/utils/sortOrder.js#L75-L78`）
- **前置条件**：mounted 中 initializeSortable 已成功找到 .el-table__body-wrapper tbody 并创建 Sortable；onEnd 触发时 isThrottled 必须为 false——该标志同时被拖拽过程中的 onMove 自动滚动节流（100ms）与上一次成功提交后的 3 秒冷却置位
  1. 条件：拖拽结束且 oldIndex !== newIndex → initDraggableUtil 的 onEnd 以 { shId: context.$getShId(), [idParamKey='id']: getId(oldItem) 即 oldItem.categoryId, sortOrder: newItem.sortOrder } 调用传入的 apiMethod = updateChamberGuideSort（POST /admin/infoApp/category/move）。（`callId`: new__ChamberGuide__c001__updateChamberGuideSort） → 结果：errno !== 0 时深拷贝 tableData 后清空重推，强制还原表格行顺序；errno === 0 时执行 callback（() => this.requestList(this.val)）重拉列表。 （`src/utils/sortOrder.js#L93-L117`, `src/views/publish/chamberGuide/chamberGuide.vue#L233-L241`）
  2. 条件：onEnd 触发时 isThrottled 已为 true（距上一次成功提交的拖拽不足 3 秒，或本次拖拽中 onMove 的 100ms 自动滚动节流尚未释放） → onEnd 命中 isThrottled 分支：提示「操作过于频繁，请过3秒再试」，把 tableData 深拷贝、清空后重新 push 以强制还原表格行顺序，然后 return，不发起排序请求。 → 结果：避免高频排序请求打满后端。 （`src/utils/sortOrder.js#L82-L92`）

### 切换分支机构查看不同分会的介绍栏目（`flow_change_branch`）
- **触发入口**：`请选择分支机构(默认本会)` / `@change="handleChangeBranch"`（`src/views/publish/chamberGuide/chamberGuide.vue#L7-L15`）
- **前置条件**：下拉框仅在 !branchIdMixin && haveBranch 时渲染；选项来自 mixin 的 branchListMixin，clearable 支持清空回本会
  1. 条件：无条件 → handleChangeBranch(val) 只做一件事：requestList(1)，即按新的 this.branchId（有值时作为 branchId 参数）重新请求 GET /admin/infoApp/chamber_guide/list 的第 1 页。（`callId`: new__ChamberGuide__c002__getChamberGuideList） → 结果：表格切换为该分支机构的介绍栏目，顶部 onlineCount/num 同步刷新；清空选择后回到本会列表。 （`src/views/publish/chamberGuide/chamberGuide.vue#L243-L245`, `src/views/publish/chamberGuide/chamberGuide.vue#L290-L298`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__ChamberGuide__c001__updateChamberGuideSort` | confirmSortOrder | `POST /admin/infoApp/category/move` | `726a6645d429a69a755944b88d87aaf0ca35e9cd243563580f5acc0ea750866c` | if (item.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.categoryId = ''; r ; if(!categoryId) return; | `src/views/publish/chamberGuide/chamberGuide.vue#L220-L224` |
| `new__ChamberGuide__c002__getChamberGuideList` | requestList | `GET /admin/infoApp/chamber_guide/list` | `371cf397a3b1fb31bdd4c4452708d35b54c6278a94a86343e81fa1fbb33973df` | - | `src/views/publish/chamberGuide/chamberGuide.vue#L298` |
| `new__ChamberGuide__c003__deleteChamberGuide` | requestDelete | `POST /admin/infoApp/chamber_guide/delete` | `d2a766f3843e4bfd10877ab83465e6464d83cd5a312ded0567a5f37566e50f4d` | - | `src/views/publish/chamberGuide/chamberGuide.vue#L340-L343` |
| `new__ChamberGuide__c004__chamberGuideOnline` | stateChange | `POST /admin/infoApp/chamber_guide/online` | `46c9691d845050a06eedb2353745d5fad85f4b7f33dbec84955c362ad7fe50b2` | - | `src/views/publish/chamberGuide/chamberGuide.vue#L353-L357` |
| `new__ChamberGuide__c005__addHomeSlide` | 确 定 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/publish/chamberGuide/chamberGuide.vue#L433` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__ChamberGuide__c002__getChamberGuideList` | `data.list` | `list` | 是 | - | `src/views/publish/chamberGuide/chamberGuide.vue#L304` |
| `new__ChamberGuide__c002__getChamberGuideList` | `data.count` | `count` | 是 | - | `src/views/publish/chamberGuide/chamberGuide.vue#L319` |
| `new__ChamberGuide__c002__getChamberGuideList` | `data.onlineCount` | `onlineCount` | 是 | - | `src/views/publish/chamberGuide/chamberGuide.vue#L320` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__ChamberGuideModify`（参数：maxNum，`src/views/publish/chamberGuide/chamberGuide.vue#L372-L377`）
  - `push` → `new__ChamberGuideModify`（参数：maxNum, id，`src/views/publish/chamberGuide/chamberGuide.vue#L386-L392`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列渲染无接口的 DraggedSvg 作为拖拽手柄（内部 div 的 class 为 draggedSvg），Sortable 以 handle: '.draggedSvg' 限定只能从该手柄拖动整行来调整栏目顺序。（`src/views/publish/chamberGuide/chamberGuide.vue#L64-L69`, `src/components/column/DraggedSvg.vue#L2-L4`, `src/utils/sortOrder.js#L75-L78`）
- **[vuex_write]** `Vuex:selectChaItem`：点击「添加介绍」时 commit('selectChaItem', { maxNum: this.num })，把当前栏目总数交给目标编辑页用于计算新增栏目的默认排序号。（`src/views/publish/chamberGuide/chamberGuide.vue#L367-L371`）
- **[vuex_write]** `Vuex:selectChaItem`：点击行内「编辑」时 commit('selectChaItem', { id: row.id, maxNum: this.num })，除 maxNum 外把待编辑栏目 ID 一并交接。（`src/views/publish/chamberGuide/chamberGuide.vue#L380-L385`）
- **[route_navigation]** `new__ChamberGuideModify`：新增与编辑都通过 $router.push 跳到 /new/ChamberGuideModify，唯一区别是编辑分支额外携带 query.id；页面自身可通过父级 redirect 进入。（`src/views/publish/chamberGuide/chamberGuide.vue#L372-L377`, `src/views/publish/chamberGuide/chamberGuide.vue#L386-L392`）

- **边界/异常**：模板里没有任何分页组件（只有 el-table，无 el-pagination），requestList(val) 的 val 只可能传 1（mounted 传 1、切换分支机构传 1、删除/上下线/改排序后统一用 this.val） → 列表固定请求 /admin/infoApp/chamber_guide/list 的 page=1、limit=10，即只渲染前 10 条；总数与上线数通过返回的 count/onlineCount 显示在顶部「介绍上线：onlineCount/num」，超出 10 条的栏目在本页无翻页入口。（`src/views/publish/chamberGuide/chamberGuide.vue#L5`, `src/views/publish/chamberGuide/chamberGuide.vue#L180-L183`, `src/views/publish/chamberGuide/chamberGuide.vue#L290-L298`）
- **边界/异常**：行的 categorySn*1 < 1150（内置栏目） → 「删除」按钮不渲染（v-if 不成立），该行只能编辑、上下线或上轮播，无法删除内置栏目。（`src/views/publish/chamberGuide/chamberGuide.vue#L111-L113`）
- **边界/异常**：confirmSortOrder 中 item.categoryId 为空（后端行没有 categoryId），或输入的新排序号与旧值相同 → 前者直接 return，后者只清空 updateSortOrderObj.categoryId，两种情况都不会发起 /admin/infoApp/category/move。（`src/views/publish/chamberGuide/chamberGuide.vue#L212-L219`）
- **边界/异常**：submit_slide 中 params.slideImg 为空（该行 thumbImg 缺失） → 提示「请上传配图！」并 return，不发起 /admin/infoApp/homeSlide/add；若 articleId 为空则更早静默 return，弹窗保持原状。（`src/views/publish/chamberGuide/chamberGuide.vue#L425-L431`）
- **边界/异常**：GET /admin/infoApp/chamber_guide/list 返回 errno !== 0 → $message.warning(res.errmsg) 提示，tableData 保持上次数据；tableLoading 在 then 末尾被无条件复位为 false（本页复位语句在 if/else 之外）。（`src/views/publish/chamberGuide/chamberGuide.vue#L332-L336`）
- **边界/异常**：上线/下线接口 errno === 0 → 提示级别是 $message.warning('操作成功')（源码即用 warning 而非 success），随后 requestList(this.val) 刷新「已发布/未发布」列与顶部上线数。（`src/views/publish/chamberGuide/chamberGuide.vue#L358-L360`）
- **边界/异常**：任一接口返回的 Promise 被 HTTP 层 reject（网络异常、超时等；本页 5 个接口调用点均只写了 .then，未写 .catch） → 全局 Axios 响应拦截器会先统一 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走登录过期处理、COS 地址 404 静默）；各调用的 .then 内业务提示不会执行，requestList 的 tableLoading 只在 .then 内复位，reject 后 v-loading 遮罩会一直停留；删除、上下线、改排序、上轮播也都没有 .catch 兜底，属于未捕获的 Promise 拒绝（拖拽排序由 initDraggableUtil 内部发起，那里只有 console.error 兜底）。（`src/views/publish/chamberGuide/chamberGuide.vue#L290-L336`, `src/views/publish/chamberGuide/chamberGuide.vue#L220-L230`, `src/views/publish/chamberGuide/chamberGuide.vue#L339-L350`, `src/views/publish/chamberGuide/chamberGuide.vue#L352-L365`, `src/views/publish/chamberGuide/chamberGuide.vue#L433-L440`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序的最终落地顺序由 Sortable 运行时计算：initDraggableUtil 依赖 DOM 选择器 .el-table__body-wrapper tbody，找不到元素时只 console.error 并返回 null（拖拽静默失效）；onEnd 还带 3 秒节流，拖拽后实际提交的 sortOrder 与后端重排结果需运行时核对。（`src/utils/sortOrder.js#L39-L48`, `src/utils/sortOrder.js#L82-L92`）
- **[other]**（`refId=None`）：顶部「介绍上线」统计口径完全取自列表接口返回的 count/onlineCount，页面不做二次统计；分支机构下拉是否出现取决于登录身份（mixin 从 localStorage 读取 branchId/haveBranch），本页切片无法判定具体协会的分会配置。（`src/common/mixin.js#L25-L26`, `src/views/publish/chamberGuide/chamberGuide.vue#L5`）

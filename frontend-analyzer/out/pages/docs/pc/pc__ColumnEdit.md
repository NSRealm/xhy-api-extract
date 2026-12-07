# `/pc/ColumnEdit` — 平台官网 > 编辑栏目

- **`pageId`**：`pc__ColumnEdit` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/pc/columnSet/columnEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3645-L3653`

## 一、页面概览

「编辑栏目」页（/pc/ColumnEdit）位于「平台官网 -> 编辑栏目」，是某个一级栏目下「二级栏目」的配置与管理页：列表、新增、修改、上下线与删除都在本页弹窗内完成。左侧菜单显隐由后端返回的 res.path 动态重算，但不限制已登录管理员通过 URL 直达本页，也没有 adminPerm 级别限制。核心能力包括：按路由 query 的 categorySn（写入 parentSn 后）拉取二级栏目列表、弹窗新增/修改栏目（文章列表样式、时间显示、列表标题样式、COS 栏目配图）、上线/下线切换、删除非默认栏目，以及按父栏目类型跳转到活动管理（/activitySet/ChamberActivity）或新闻动态（/new/NewsEvents）。序号列复用共享组件 sort-order-update 发出排序号修改请求并在成功后回刷列表。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台官网 -> 编辑栏目」对应本路由；实际入口是上游「平台官网 -> 功能模块」页 src/views/pc/category/moduleList.vue#L194-L202 的「查看」按钮 categoryLook（row.categorySn 命中 [22] 时），以及「平台版块 -> 党建中心」页 src/views/column/partyCenter/partyCenter.vue#L219-L227 顶部「协会党建 ... 去修改」按钮的 goEdit，二者都以 router.push({path:'/pc/ColumnEdit', query:{categoryName, categorySn}}) 携带父栏目名称与编号进入；也支持已登录管理员直接通过 URL 访问。
- **URL 参数**：categoryName=父栏目名称，取自 $route.query.categoryName，赋给 parentName 后渲染在页面左上角标题；categorySn=父栏目编号，取自 $route.query.categorySn，赋给 parentSn 后作为 parent_list 的 parentSn 请求参数，并决定「查看列表」跳转分支（14 活动、22 党建）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/ColumnEdit`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js#L3645-L3653），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 逐个子路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)（src/permission.js#L42-L44）；即后端菜单数据返回该路径时左侧菜单显示、未返回时隐藏，显隐完全由后端菜单数据动态计算

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true 且 isWhiteList=false：未登录（缺 shId/adminId/Authorization）时 beforeEach 直接 next({path:'/login'}) 重定向到登录页（src/permission.js#L158-L168）
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 决定放行或重定向（src/permission.js#L170-L178）；本路由无 adminPerm 级别限制、physicalRoutePruningGates 为空，因此后端菜单路径只影响左侧导航显隐，不会阻断通过 URL 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「查看列表」按钮仅当 v-if="scope.row.isExtend || parentSn*1 === 14" 成立时渲染（非默认栏目，或父栏目为 14 活动栏目）
- 表格「删除」按钮仅当 v-if="scope.row.isExtend === 1" 成立时渲染；「默认栏目」列按 isExtend === 1 ? '否' : '是' 展示，故仅非默认（自建）栏目可删
- 上下线按钮文案随行数据切换：{{ scope.row.online ? '下线' : '上线' }}；「是否上线」列 online === 1 显示「上线」，否则橙色「下线」
- 弹窗内「文章列表样式」与「时间显示配置」仅在 categoryObj.isList === 1 时渲染；「列表标题配置」额外要求 categoryObj.listStyle === 2；栏目配图右上角删除按钮仅在 categoryObj.categoryImg 非空时出现
- 弹窗「确 定」按钮带 v-prevent-re-click 指令，防止重复提交；弹窗本身 :close-on-click-modal="false"，点击遮罩不会关闭

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条后端接口契约（POST /admin/infoApp/category/add、POST /admin/infoApp/category/update、GET /admin/infoApp/category/parent_list、POST /admin/infoApp/category/delete，均由 xhy-info-service 承载），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 公共参数并附加 MD5 签名（sign + signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行（本路由 keepAlive=false，每次进入都重新执行）；但列表请求只在 parentSn 为真时发起 → 从 this.$route.query 解构出 categoryName 与 categorySn，分别写入 this.parentName 与 this.parentSn（源码注释：14 活动、22 党建）；随后执行 if (this.parentSn) this.requestList()，由 requestList() 调用 this.$http.get('/infoApp/category/parent_list') 并携带 {shId: this.$getShId(), page: 1, parentSn: this.parentSn, limit: 100}。（覆盖 `callId`: pc__ColumnEdit__c003__parent_list）；结果：返回后按 res.data.list 依次补 list[i].index = i + 1，写入 tableData；num = res.count || 0、uplineCount = res.uplineCount || 0，页面左上角按 `${tableData.length ? `${uplineCount}/${num}` : ''}` 展示上线数/总数；nextMaxSort = tableData.length + 1；并在 $nextTick 里调用 this.$refs.Table.clearSelection()。errno !== 0 时仅 $message.warning(res.errmsg) 并提前 return，tableData / num / uplineCount 均保持原值（首屏时为空白）。 （证据：`src/views/pc/columnSet/columnEdit.vue#L179-L185`, `src/views/pc/columnSet/columnEdit.vue#L284-L318`, `src/views/pc/columnSet/columnEdit.vue#L5-L8`）

## 四、用户核心交互流

### 添加二级栏目（`flow_add_sub_column`）
- **触发入口**：`添加二级栏目` / `@click="popupDialog_add()"`（`src/views/pc/columnSet/columnEdit.vue#L10`）
- **前置条件**：已从上游携带 query.categorySn（父栏目编号）进入，否则 parentSn 为空、列表本身就是空的；按钮无额外的 v-if / :disabled 权限守卫
  1. 条件：无条件 → popupDialog_add() 打开弹窗：categoryVis = true、categoryTit = '添加二级栏目'，并把 categoryObj 重置为 {shId: this.$getShId(), categoryName: '', parentSn: this.parentSn, isList: this.parentSn * 1 === 11 ? 0 : 1, listStyle: 1, sortType: 1, showTime: true, titleStyle: 1, categoryImg: this.categoryObj.categoryImg}。 → 结果：弹窗标题显示「添加二级栏目」；父栏目为 11 时 isList 默认 0（单篇文章），否则默认 1（文章列表），并据此决定「文章列表样式」「时间显示配置」表单项是否出现。 （`src/views/pc/columnSet/columnEdit.vue#L229-L246`, `src/views/pc/columnSet/columnEdit.vue#L86-L101`）
  2. 条件：无条件（点击弹窗「确 定」），但 categoryObj.categoryName 为空时提前 return → opt() 先校验栏目名称：if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称')；再注入 this.categoryObj.branchId = this.branchIdMixin || 0（branchIdMixin 取自 mixin 对 localStorage branchId 的读取）；因 categoryTit === '添加二级栏目' 而调用 add()，add() 以 categoryAdd(JSON.stringify(params)) 提交表单对象。（`callId`: pc__ColumnEdit__c001__categoryAdd） → 结果：errno === 0 时 $message.success('添加成功')、categoryVis = false 关闭弹窗并调用 requestList() 重新拉取 parent_list 刷新列表；errno !== 0 时仅 $message.warning(res.errmsg)，弹窗保持打开、列表不变。 （`src/views/pc/columnSet/columnEdit.vue#L248-L269`, `src/views/pc/columnSet/columnEdit.vue#L130-L132`）

### 配置（修改）二级栏目（`flow_modify_sub_column`）
- **触发入口**：`配置` / `@click="popupDialog_modify(scope.row)"`（`src/views/pc/columnSet/columnEdit.vue#L63`）
- **前置条件**：列表已有数据（parent_list 返回非空）；按钮无 v-if / :disabled 守卫，所有行都可点
  1. 条件：无条件 → popupDialog_modify(row) 把行数据回填到 categoryObj：id、shId、categoryName、parentSn（本页 parentSn 而非行的 parentSn）、isList、listStyle、sortType: row.sortType || 1、showTime、titleStyle、categoryImg；categoryTit 置为「修改二级栏目」并置 categoryVis = true。 → 结果：弹窗以「修改二级栏目」标题打开，各表单项按回填的 isList / listStyle 展示当前取值。 （`src/views/pc/columnSet/columnEdit.vue#L320-L337`, `src/views/pc/columnSet/columnEdit.vue#L77-L78`）
  2. 条件：无条件（点击弹窗「确 定」），但 categoryObj.categoryName 为空时提前 return → opt() 校验名称非空并注入 branchId 后，因 categoryTit === '修改二级栏目' 调用 edit()，edit() 执行 categoryUpdate(JSON.stringify(params)) 提交整份 categoryObj。（`callId`: pc__ColumnEdit__c002__categoryUpdate） → 结果：errno === 0 时 $message.success('修改成功')、关闭弹窗并调用 requestList() 重新拉取列表；errno !== 0 时仅 $message.warning(res.errmsg)，弹窗保持打开。 （`src/views/pc/columnSet/columnEdit.vue#L254-L256`, `src/views/pc/columnSet/columnEdit.vue#L271-L282`）

### 切换二级栏目上线/下线（`flow_toggle_column_online`）
- **触发入口**：`{{ scope.row.online ? '下线' : '上线' }}` / `@click="popupDialog_offline(scope.row)"`（`src/views/pc/columnSet/columnEdit.vue#L67-L69`）
- **前置条件**：必须先通过 $confirm 二次确认（type: 'warning'），点「取消」不会发出请求
  1. 条件：无条件 → popupDialog_offline(row) 依 row.online 拼提示文案（上线：「您确定要上线【X】吗？，请谨慎操作！」；下线：「您确定要将【X】下线吗？，请谨慎操作！」），$confirm 确认后按 row.online 调用 stateChange('downLine', row.id) 或 stateChange('online', row.id)。 → 结果：确认后进入 stateChange；$confirm 的 reject 分支未捕获，点取消时后续请求不发出。 （`src/views/pc/columnSet/columnEdit.vue#L339-L354`）
  2. 条件：无条件 → stateChange(path, id) 用 this.$http.post 请求 '/infoApp/category/' + path（path 为 online 或 downLine），请求体带 {shId: this.$getShId(), id}（application/x-www-form-urlencoded）。（`callId`: pc__ColumnEdit__c004_____） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示，且仅在 errno === 0 时调用 requestList() 刷新列表。 （`src/views/pc/columnSet/columnEdit.vue#L356-L364`）

### 删除二级栏目（`flow_delete_sub_column`）
- **触发入口**：`删除` / `@click="popupDialog_delete(scope.row)"（渲染条件 v-if="scope.row.isExtend === 1"）`（`src/views/pc/columnSet/columnEdit.vue#L70-L72`）
- **前置条件**：仅非默认栏目可删：按钮由 v-if="scope.row.isExtend === 1" 控制；必须先通过 $confirm 二次确认（文案含「删除后不可恢复，请谨慎操作！」）
  1. 条件：无条件（确认对话框点「确定」后） → popupDialog_delete(row) 先 $confirm('确定删除【' + row.categoryName + '】类别吗? 删除后不可恢复，请谨慎操作！')，确认后调用 categoryDetele({shId: this.$getShId(), id: row.id, parentSn: row.parentSn, orderSort: row.orderSort})。（`callId`: pc__ColumnEdit__c005__categoryDetele） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示，errno === 0 时调用 requestList() 重新拉取 parent_list 刷新列表；取消确认则因 reject 未捕获而不发请求。 （`src/views/pc/columnSet/columnEdit.vue#L366-L382`）

### 查看列表：按父栏目类型跳转活动管理或新闻动态（`flow_view_list_jump`）
- **触发入口**：`查看列表` / `@click="update(scope.row)"（渲染条件 v-if="scope.row.isExtend || parentSn*1 === 14"）`（`src/views/pc/columnSet/columnEdit.vue#L64-L66`）
- **前置条件**：该行必须已上线：update() 内 if (!row.online) return this.$message.warning('请先上线！') 会拦截
  1. 条件：仅在 this.parentSn * 1 === 14（活动栏目）时 → 先校验 if (!row.online) return this.$message.warning('请先上线！')；通过后把 this.$router.categorySn = row.categorySn（挂在 router 实例上的临时字段）并 this.$router.push({path: '/activitySet/ChamberActivity'})，不携带 query。 → 结果：跳转到活动管理页 activitySet__ChamberActivity；行未上线时只弹出「请先上线！」提示并停留在本页。 （`src/views/pc/columnSet/columnEdit.vue#L210-L217`）
  2. 条件：仅在 this.parentSn * 1 === 22（党建栏目）时 → 同样先校验 if (!row.online) return this.$message.warning('请先上线！')；通过后执行 row.categorySn && this.$store.commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: row.categorySn}])，再 this.$router.push({path: '/new/NewsEvents'})。 → 结果：把当前栏目编号写入 Vuex 的 PAGE_COMMON_STATE.NewsEvents.lastCategorySn 供目标页读取，然后跳转到新闻动态列表页 new__NewsEvents。 （`src/views/pc/columnSet/columnEdit.vue#L217-L226`）

### 修改二级栏目排序号（`flow_change_sort_order`）
- **触发入口**：`序号列（点击序号编辑）` / `<sort-order-update @changeSortOrder="changeSortOrder">`（`src/views/pc/columnSet/columnEdit.vue#L16-L20`）
- **前置条件**：行数据必须有 id（组件内 if (!row.id) return 会拦截）；排序号新值需通过组件校验：不能为空/负数、不能超过 list.length、与原值相同则不请求
  1. 条件：无条件 → 共享组件 sort-order-update 内点击序号进入编辑态（el-input v-model="updateSortOrderObj.orderSort" v-focus），失焦或回车触发 confirmSortOrder()；组件内部调用 src/api/pc.js#categoryMove，入参 {id: this.updateSortOrderObj.id, sortOrder: this.updateSortOrderObj.orderSort}。 → 结果：errno === 0 时 $message.success(res.errmsg) 并 emit('changeSortOrder', {sortOrder})，否则仅 warning 提示且不改动列表。 （`src/views/pc/columnSet/columnEdit.vue#L18`, `src/components/util/sortOrderUpdate.vue#L8-L18`, `src/components/util/sortOrderUpdate.vue#L89-L137`）
  2. 条件：仅在排序接口返回 errno === 0 触发 changeSortOrder 事件时 → 父组件 changeSortOrder() 直接调用 requestList()，重新请求 /admin/infoApp/category/parent_list 重排整张表格（与首屏同一个接口、同一套参数）。 → 结果：表格按后端最新 orderSort 重新渲染，序号与后端保持一致。 （`src/views/pc/columnSet/columnEdit.vue#L188-L190`）

### 上传/清除栏目配图（COS）（`flow_upload_column_image`）
- **触发入口**：`栏目配图（点击上传）` / `:http-request="httpRequestCos"（el-upload，accept=".jpg,.jpeg,.png"）`（`src/views/pc/columnSet/columnEdit.vue#L111-L119`）
- **前置条件**：需先打开新增或修改弹窗（categoryObj 已初始化）；:before-upload="beforeUploadMixin" 会先校验文件类型与大小
  1. 条件：仅在 beforeUploadMixin 校验通过时 → mixin 的 beforeUploadMixin 校验 acceptImgMixin 白名单类型（JPG/JPEG/PNG/BMP/GIF）与 file.size / 1024 / 1024 > 20；通过后 httpRequestCos({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'expand', type: 'pcBg'}) 上传到 COS，成功后 onSuccess(res) 触发 handleCategoryImgSuccess(res, file)。 → 结果：handleCategoryImgSuccess 把 COS 返回的地址写入 this.categoryObj.categoryImg 并即时回显缩略图（经 cosW(200) 滤镜）；此时尚未落库，需再点「确 定」随表单提交。 （`src/views/pc/columnSet/columnEdit.vue#L192-L204`, `src/views/pc/columnSet/columnEdit.vue#L112-L119`, `src/common/mixin.js#L433-L444`）
  2. 条件：仅在 categoryObj.categoryImg 非空时（删除按钮 v-if="categoryObj.categoryImg"） → 点击右上角 el-icon-circle-close 触发 delCategoryImg()，把 this.categoryObj.categoryImg 置为空字符串。 → 结果：配图从弹窗中清空并回退到「+」占位符；仅清空前端表单值，同样需点「确 定」才会写回后端。 （`src/views/pc/columnSet/columnEdit.vue#L120-L125`, `src/views/pc/columnSet/columnEdit.vue#L206-L208`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/pc/columnSet/columnEdit.vue#L11`）
- **前置条件**：无任何守卫，未保存的弹窗修改会直接丢弃
  1. 条件：无条件 → returnBack() 由 mixin 提供：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退。 → 结果：关闭本页页签并返回上一页（即进入时的「功能模块」页 /pc/moduleList 或「党建中心」页 /column/partyCenter）。 （`src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__ColumnEdit__c001__categoryAdd` | add | `POST /admin/infoApp/category/add` | `d0961dc4d15110b1685a788a03be93ca2f0c70c788cb5bd44360363c9ecdec63` | - | `src/views/pc/columnSet/columnEdit.vue#L260` |
| `pc__ColumnEdit__c002__categoryUpdate` | edit | `POST /admin/infoApp/category/update` | `8a222859450312aef609962110c04e24e2c6c7639319d8c5a0a2455a2745265c` | - | `src/views/pc/columnSet/columnEdit.vue#L273` |
| `pc__ColumnEdit__c003__parent_list` | requestList | `GET /admin/infoApp/category/parent_list` | `909a2518d9f29585268f4a443a414c52c6eec4dc4a4eee641c763606f5234058` | - | `src/views/pc/columnSet/columnEdit.vue#L285-L290` |
| `pc__ColumnEdit__c004_____` | stateChange | `POST /admin/infoApp/category/{*}` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/pc/columnSet/columnEdit.vue#L357-L360` |
| `pc__ColumnEdit__c005__categoryDetele` | 删除 | `POST /admin/infoApp/category/delete` | `63f649d3870df703514ef7c53ed5befd5468f02b09af091c45a01402340652c6` | - | `src/views/pc/columnSet/columnEdit.vue#L372-L377` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `pc__ColumnEdit__c003__parent_list` | `data.list` | `list` | 是 | - | `src/views/pc/columnSet/columnEdit.vue#L297` |
| `pc__ColumnEdit__c003__parent_list` | `data.count` | `count` | 是 | - | `src/views/pc/columnSet/columnEdit.vue#L304` |
| `pc__ColumnEdit__c003__parent_list` | `data.uplineCount` | `uplineCount` | 是 | - | `src/views/pc/columnSet/columnEdit.vue#L305` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__ChamberActivity`（参数：无，`src/views/pc/columnSet/columnEdit.vue#L214-L216`）
  - `push` → `new__NewsEvents`（参数：无，`src/views/pc/columnSet/columnEdit.vue#L223-L225`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：表格「序号」列每行渲染共享组件 sort-order-update（tag: sort-order-update），组件内部负责排序号输入校验并直接调用 src/api/pc.js#categoryMove 提交排序，成功后 emit changeSortOrder 驱动父页重新拉取 parent_list。（`src/views/pc/columnSet/columnEdit.vue#L16-L20`, `src/components/util/sortOrderUpdate.vue#L89-L137`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：update() 在 parentSn * 1 === 22（党建）分支里、跳转前执行 this.$store.commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: row.categorySn}])，把当前栏目编号交给新闻动态页读取。（`src/views/pc/columnSet/columnEdit.vue#L219-L221`）
- **[route_navigation]** `activitySet__ChamberActivity`：parentSn * 1 === 14 且行已上线时 this.$router.push({path: '/activitySet/ChamberActivity'}) 跳转活动管理页，跳转前先把 row.categorySn 挂到 this.$router.categorySn。（`src/views/pc/columnSet/columnEdit.vue#L211-L216`）
- **[route_navigation]** `new__NewsEvents`：parentSn * 1 === 22 且行已上线时 this.$router.push({path: '/new/NewsEvents'}) 跳转新闻动态页。（`src/views/pc/columnSet/columnEdit.vue#L223-L225`）
- **[route_navigation]** `router.go(-1)`：「返回」按钮走 mixin 的 returnBack()：$closeTagView() 关闭页签后 $router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`）
- **[file_upload_cos]** `COS:expand/pcBg`：栏目配图经 el-upload 的 :http-request 走 cosUploadFileObj({filePath, typeName:'expand', type:'pcBg'}) 直传 COS，成功后把返回地址写入 categoryObj.categoryImg。（`src/views/pc/columnSet/columnEdit.vue#L192-L204`）

- **边界/异常**：直接输入 /pc/ColumnEdit 或上游未携带 query.categorySn 进入 → created 中 if (this.parentSn) 不成立，requestList() 不执行，页面左上角 parentName 为空、计数为空白、表格无数据，且本页没有其他兜底请求。（`src/views/pc/columnSet/columnEdit.vue#L179-L185`）
- **边界/异常**：parentSn 既不是 14 也不是 22（例如直接在 URL 查询串里把 categorySn 改成其它值进入） → update(row) 的两个 if 分支都不命中，点击「查看列表」既不跳转也不提示，属静默无响应。（`src/views/pc/columnSet/columnEdit.vue#L210-L227`）
- **边界/异常**：新增或修改接口返回 errno !== 0 → 只执行 $message.warning(res.errmsg)，弹窗保持打开、列表不刷新；添加成功才 requestList()，修改成功才 requestList()。（`src/views/pc/columnSet/columnEdit.vue#L260-L268`, `src/views/pc/columnSet/columnEdit.vue#L273-L281`）
- **边界/异常**：上下线或删除的 $confirm 被用户点「取消」 → $confirm 的 reject 未被 catch，后续 stateChange / categoryDetele 请求不会发出，界面与数据保持不变。（`src/views/pc/columnSet/columnEdit.vue#L343-L353`, `src/views/pc/columnSet/columnEdit.vue#L367-L381`）
- **边界/异常**：排序号输入非法（空值、负数、超过当前列表长度） → 组件 sort-order-update 会先对非数字/负数/小数做截断，确认时 orderSort 空或 < 0 提示「请输入正确的排序号！」，orderSort > list.length 提示「请输入正确的排序号，已超出！」，与原值相同则直接收起输入框不发请求。（`src/components/util/sortOrderUpdate.vue#L77-L117`）
- **边界/异常**：上传非 JPG/JPEG/PNG/BMP/GIF 格式或单张超过 20M 的配图 → beforeUploadMixin 直接 $message.warning 并 return false，不上传、不改写 categoryObj.categoryImg。（`src/common/mixin.js#L433-L444`）
- **边界/异常**：parent_list 返回 errno !== 0 → 仅 $message.warning(res.errmsg) 后终止该次 then 回调，tableData / num / uplineCount 均保持原值（首屏时为空白）。（`src/views/pc/columnSet/columnEdit.vue#L290-L291`）
- **边界/异常**：列表 / 新增 / 修改 / 上下线 / 删除请求在网络层失败（promise reject） → 各调用链只有 .then 成功回调、没有 catch：全局 axios 响应拦截器会先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（登录过期等分支除外），随后 reject 无人处理（未捕获 rejection）；列表不刷新、弹窗保持原状，本页没有 loading 需要复位。（`src/plugins/axios.js#L177-L196`, `src/views/pc/columnSet/columnEdit.vue#L284-L318`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：序号列共享组件 sort-order-update 内部直接调用 src/api/pc.js#categoryMove 完成排序写操作，该调用归属组件自身（契约中该组件 apiCallCount=0），未进入本页 apiCalls 清单，其接口字段与后端契约未在本页切片内展开。（`src/views/pc/columnSet/columnEdit.vue#L18`, `src/components/util/sortOrderUpdate.vue#L118-L136`）
- **[runtime_dependent]**（`refId=None`）：页面左上角计数 `${uplineCount}/${num}` 中 num 取自 parent_list 的 data.count、uplineCount 取自 data.uplineCount，两者业务口径（已上线子栏目数 / 子栏目总数）由后端定义，前端仅做直接渲染与 `|| 0` 兜底。（`src/views/pc/columnSet/columnEdit.vue#L5-L8`, `src/views/pc/columnSet/columnEdit.vue#L303-L306`）

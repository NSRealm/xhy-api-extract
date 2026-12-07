# `/set/minaBox` — 设置管理 > 盒子配置

- **`pageId`**：`set__minaBox` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/homeIcon/minaBox.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3729-L3737`

## 一、页面概览

「盒子配置」页（/set/minaBox）是首页工具栏「小程序盒子」入口（typeName='minaBox'，按 query.id 归属到具体工具栏项）下小程序卡片的配置管理页，从「设置管理 -> 首页工具栏」列表的「去编辑」携带 query.id 进入。左侧菜单显隐由后端 res.path 动态重算（静态路由声明 hidden: true，运行时会被覆盖），本路由需登录后访问、不在登录白名单内，无 meta.adminPerm 级别限制。页面 created 先读取 this.$route.query.id，仅在 id 存在时请求 /admin/homeIcon/box/list 加载该盒子下的小程序列表，随后请求 /admin/homeIcon/boxCategory/list 加载小程序类别；提供单行选择后的上移/下移排序（/admin/homeIcon/box/move）、上线/下线（/admin/homeIcon/box/online）、删除（/admin/homeIcon/box/delete）、弹窗新增/编辑（logo 经 COS 直传后提交 /admin/homeIcon/box/create 或 /admin/homeIcon/box/update），并可跳转「盒子小程序类型」页 set__minaBoxCategory、或关闭标签页并返回上一页。

## 二、四层权限与入口约束

- **访问入口**：从「设置管理 -> 首页工具栏」（/set/homeIcon）列表中 typeName === 'minaBox' 的行点击「去编辑」：goMinaBoxList(row) 执行 this.$router.push({path: '/set/minaBox', query: {id: row.id}}) 进入（src/views/set/homeIcon/homeIcon.vue 第 80 行的按钮与第 1162–1168 行的方法）；左侧菜单中该路由静态声明 hidden，需后端菜单返回 /set/minaBox 才显示。
- **URL 参数**：id=首页工具栏项（小程序盒子）ID，来自 this.$route.query.id，赋值给 this.iconId 后作为 /admin/homeIcon/box/list 的 iconId 参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/minaBox`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（src/router/index.js 第 3729–3737 行），但运行时 permission.js 第 42–44 行会对未配置 meta.adminPerm 的子路由按后端返回的 res.path 重算并覆盖该静态值：child.meta.hidden = !checkPathExistence(role, '/set', '/set/minaBox')
- 因此后端菜单返回 /set/minaBox 时左侧「盒子配置」显示，未返回时隐藏；父级 /set 的 meta.hidden 由子级是否有可见项汇总得出（permission.js 第 45–49 行）
- 本路由未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，显隐完全由后端菜单路径决定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login'})
- 登录后由 loadChamberRoutes 依据后端 res.path 计算菜单隐藏并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；后端菜单路径仅用于左侧菜单显隐，不参与 URL 直达判定
- 本路由无 meta.adminPerm，非超管身份也可通过地址栏直接访问

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「上移」「下移」按钮 :disabled="bind"，排序请求发出前置 bind = true、响应后复位为 false
- 顶部工具栏与「添加小程序」弹窗内各有一个「设置类型」按钮，均 @click="goBoxType()"
- 表格行操作列常驻三个 text 按钮：编辑 / {{ scope.row.online ? ("下线") : ("上线") }} / 删除
- 「状态」列按 scope.row.online 渲染「已上线」/「未上线」，未上线时行内样式 color: orange；logo 列仅 scope.row.logo 存在时渲染 img（经 cosW(100) 处理）
- 顶部展示「数量： {{ list.length || 0 }}」；弹窗标题按 mallObj.id 切换为「编辑小程序」/「添加小程序」，logo 预览区 v-if='mallObj.logo'
- 列表仅在 URL 携带 query.id 时加载：created 中 this.iconId && this.getList()

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子中从 this.$route.query 解构 id（let {id} = this.$route.query）并赋给 this.iconId。；结果：iconId 记录当前盒子（首页工具栏项）ID；若 URL 未带 id 则为 undefined，后续列表请求被短路。 （证据：`src/views/set/homeIcon/minaBox.vue#L154-L157`）
2. **[created]** 条件：仅在 this.iconId 为真（URL 携带 query.id）时 → 执行 this.iconId && this.getList()：调用 listBoxMina({shId: this.$getShId(), iconId: this.iconId}) 请求 /admin/homeIcon/box/list。（覆盖 `callId`: set__minaBox__c002__listBoxMina）；结果：res.errno === 0 时 this.list = res.data || []；若 selectedRow 已有 id，则按 id 在新列表中重新定位 selectedRow；errno 非 0 时仅 $message.warning(res.errmsg)，列表保持原值。 （证据：`src/views/set/homeIcon/minaBox.vue#L157`, `src/views/set/homeIcon/minaBox.vue#L172-L184`, `src/api/homeIcon.js#L12-L14`）
3. **[created]** 条件：无条件（与第 2 步在同一次 created 内按源码顺序连续发起、无 await 互相阻塞、异步并发完成） → created 钩子紧接着调用 this.getMinaBoxCategoryList()：minaBoxCategoryList({shId: this.$getShId()}) 请求 /admin/homeIcon/boxCategory/list。（覆盖 `callId`: set__minaBox__c001__minaBoxCategoryList）；结果：res.errno === 0 时 this.minaCategoryList = res.data || []，作为「添加/编辑小程序」弹窗中「小程序类别」下拉（v-for="item in minaCategoryList"）的数据源；errno 非 0 时仅 $message.warning(res.errmsg)。 （证据：`src/views/set/homeIcon/minaBox.vue#L159`, `src/views/set/homeIcon/minaBox.vue#L163-L170`, `src/views/set/homeIcon/minaBox.vue#L82-L91`, `src/api/homeIcon.js#L29-L31`）

## 四、用户核心交互流

### 单选表格行（排序前置条件）（`flow_select_row`）
- **触发入口**：`表格行 / 行首勾选框 / 表头全选框` / `@row-click="row => selectCheckBox(row)"、@select="(selection, row) => { selectCheckBox(row) }"、@select-all="cancelSelectAll"`（`src/views/set/homeIcon/minaBox.vue#L14-L16`）
  1. 条件：无条件 → selectCheckBox(row)：先 this.$refs.Table.clearSelection() 清空其余勾选，再 this.$refs.Table.toggleRowSelection(row)，并把 this.selectedRow 置为 row（页面只允许单行选中）。 → 结果：selectedRow 指向当前行，上移/下移据此做边界校验与提交，删除/上下线仍按各自行参数执行。 （`src/views/set/homeIcon/minaBox.vue#L197-L202`）
  2. 条件：点击表头全选框时 → cancelSelectAll()：clearSelection() 清空勾选并把 selectedRow 置为 null。 → 结果：全选被取消，selectedRow 复位，此时点击上移/下移会提示先选择记录。 （`src/views/set/homeIcon/minaBox.vue#L15`, `src/views/set/homeIcon/minaBox.vue#L204-L207`）

### 上移 / 下移小程序排序（`flow_move_row`）
- **触发入口**：`上移 / 下移` / `@click="moveRow(true)" / @click="moveRow(false)"（:disabled="bind"）`（`src/views/set/homeIcon/minaBox.vue#L6-L7`）
- **前置条件**：必须先选中一行（selectedRow 非空）；上移时 Number(selectedRow.sortOrder) <= 1 不执行；下移时 Number(selectedRow.sortOrder) >= this.list.length 不执行；bind 为 true（上一次排序请求进行中）时按钮 disabled，不可点击
  1. 条件：无条件（每次点击都先做校验） → moveRow(toUp) 依次校验：!this.selectedRow → $message.warning('请先选择一条记录')；toUp && Number(this.selectedRow.sortOrder) <= 1 → $message.warning('该记录已移到首位')；!toUp && Number(this.selectedRow.sortOrder) >= (this.list.length) → $message.warning('该记录已移到末尾')；校验通过后置 this.bind = true 并调用 this.requestMove(toUp)。 → 结果：任一校验失败即 return，不发请求、bind 不变；通过后按钮进入禁用态直至请求返回。 （`src/views/set/homeIcon/minaBox.vue#L209-L217`）
  2. 条件：仅在校验通过后 → requestMove(toUp) 调用 moveBoxMina({boxId: this.selectedRow.id, upDown: toUp ? 1 : -1}) 请求 /admin/homeIcon/box/move。（`callId`: set__minaBox__c003__moveBoxMina） → 结果：按 res.errno === 0 提示 success / warning(res.errmsg)，只要收到业务响应（errno 是否为 0 均）就把 bind 复位为 false，且仅 errno === 0 时调用 getList() 重新拉取排序后的列表；若请求 Promise 被拒绝（网络/HTTP 异常，页面未写 .catch），.then 不执行、bind 保持 true，上移/下移按钮会一直处于禁用态。 （`src/views/set/homeIcon/minaBox.vue#L219-L228`）

### 跳转小程序类型设置页（`flow_set_box_type`）
- **触发入口**：`设置类型（顶部工具栏 / 弹窗内类别下拉旁）` / `@click="goBoxType()"`（`src/views/set/homeIcon/minaBox.vue#L8`, `src/views/set/homeIcon/minaBox.vue#L89`）
  1. 条件：无条件 → goBoxType() 执行 this.$router.push({path: '/set/minaBoxCategory'}) 跳转「盒子小程序类型」页。 → 结果：浏览器路由切换到 set__minaBoxCategory，本页不做关闭或数据刷新，返回时需重新进入本页加载列表。 （`src/views/set/homeIcon/minaBox.vue#L186-L190`）

### 新增小程序盒子内容（`flow_add_box`）
- **触发入口**：`添加` / `@click="popupDialog_add()"`（`src/views/set/homeIcon/minaBox.vue#L9`）
- **前置条件**：新增提交以 iconId: this.iconId 归属到具体盒子；URL 未携带 query.id 时 iconId 为 undefined，JSON.stringify 后请求体不含 iconId 字段，页面也没有前端拦截（归属是否成功取决于后端处理）；提交前须已上传 logo 并填写小程序名称、appId、选择小程序类别
  1. 条件：无条件 → popupDialog_add()：遍历 this.mallObj 各字段置空，设置 this.mallObj.sortOrder = this.list.length + 1，再置 dialogVisible_add = true 打开「添加小程序」弹窗。 → 结果：弹窗以空表单打开，排序号默认取当前列表长度 + 1。 （`src/views/set/homeIcon/minaBox.vue#L47-L48`, `src/views/set/homeIcon/minaBox.vue#L230-L236`）
  2. 条件：选择文件后 → el-upload（accept=.jpg,.jpeg,.png、:show-file-list="false"）先执行 :before-upload="beforeUpload" 校验类型与大小，通过后由 :http-request="httpRequestCos" 调用 cosUploadFile(file, 'mall', 'logo') 直传 COS，成功回写 this.mallObj.logo。 → 结果：logo 预览区（v-if='mallObj.logo'）显示上传成功的图片地址；不符合格式或超过 10M 时 warning 并 return false 阻止上传。 （`src/views/set/homeIcon/minaBox.vue#L50-L62`, `src/views/set/homeIcon/minaBox.vue#L283-L298`）
  3. 条件：仅在四项校验全部通过后 → 点击「确 定」触发 mall_add()：先依次校验 logo、name、appId、categoryId（appPath 的校验在源码中已被注释，属选填），再以 this.mallObj.id 选择接口——新增时调用 createBoxMina(JSON.stringify(params))，params 为 {...this.mallObj, shId: this.$getShId(), iconId: this.iconId}。（`callId`: set__minaBox__c004__createBoxMina） → 结果：res.errno === 0 时 getList() 刷新列表并关闭弹窗，否则仅提示 res.errmsg；该 create 接口未出现在本页契约 apiCalls 中（5 条已匹配接口不含它），故不登记 coveredCallIds。 （`src/views/set/homeIcon/minaBox.vue#L98-L101`, `src/views/set/homeIcon/minaBox.vue#L238-L259`, `src/api/homeIcon.js#L4-L6`）

### 编辑已有小程序盒子内容（`flow_edit_box`）
- **触发入口**：`编辑（行操作列）` / `@click="popupDialog_modify(scope.row)"`（`src/views/set/homeIcon/minaBox.vue#L37`）
- **前置条件**：行数据 mallObj.id 存在时弹窗标题与提交接口才会按「编辑」处理
  1. 条件：无条件 → popupDialog_modify(row)：this.mallObj = Object.assign({}, row) 回填整行（含 id、logo、name、note、noteColor、appId、categoryId、appPath），dialogVisible_add = true 打开弹窗；因 mallObj.id 存在，标题显示「编辑小程序」。 → 结果：弹窗以该行数据回填（logo 直接展示已有地址），用户可修改后提交。 （`src/views/set/homeIcon/minaBox.vue#L47-L48`, `src/views/set/homeIcon/minaBox.vue#L261-L264`）
  2. 条件：仅在四项校验全部通过后 → mall_add() 中因 this.mallObj.id 存在而走 updateBoxMina 分支，提交 /admin/homeIcon/box/update。（`callId`: set__minaBox__c005__updateBoxMina） → 结果：res.errno === 0 时 getList() 刷新并关闭弹窗，否则仅提示 res.errmsg；该 update 接口同样未出现在契约 apiCalls 中，故不登记 coveredCallIds。 （`src/views/set/homeIcon/minaBox.vue#L250-L258`, `src/api/homeIcon.js#L20-L22`）

### 小程序上线 / 下线（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.online ? ("下线") : ("上线") }}` / `@click="popupDialog_offline(scope.row)"`（`src/views/set/homeIcon/minaBox.vue#L38-L40`）
- **前置条件**：row.id 必须存在，否则方法直接 return
  1. 条件：仅在 row.id 存在时 → popupDialog_offline(row)：row.id 为空直接 return；否则 await this.$confirm(`您确定要${row.online ? '下线' : '上线'}【 ${row.name} 】吗？`, '提示', {type: 'warning'}) 做二次确认。 → 结果：确认后进入下一步；取消时 $confirm 抛出 reject，后续接口不发起。 （`src/views/set/homeIcon/minaBox.vue#L274-L276`）
  2. 条件：仅在二次确认通过后 → 调用 onlineBoxMina({boxId: row.id, online: row.online ^ 1}) 请求 /admin/homeIcon/box/online（online 与 1 按位异或，0/1 互换）。（`callId`: set__minaBox__c007__onlineBoxMina） → 结果：按 res.errno === 0 提示 success / warning(res.errmsg)，成功后 getList() 刷新列表，状态列切换为「已上线」或「未上线」。 （`src/views/set/homeIcon/minaBox.vue#L277-L279`）

### 删除小程序盒子内容（`flow_delete_box`）
- **触发入口**：`删除（行操作列）` / `@click="popupDialog_delete(scope.row)"`（`src/views/set/homeIcon/minaBox.vue#L41`）
- **前置条件**：row.id 必须存在，否则方法直接 return
  1. 条件：仅在 row.id 存在时 → popupDialog_delete(row)：row.id 为空直接 return；否则 await this.$confirm(`您确定要删除【 ${row.name} 】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', {type: 'warning'}) 做二次确认。 → 结果：确认后进入下一步；取消时 $confirm 抛出 reject，删除请求不发起。 （`src/views/set/homeIcon/minaBox.vue#L266-L268`）
  2. 条件：仅在二次确认通过后 → 调用 deleteBoxMina({boxId: row.id}) 请求 /admin/homeIcon/box/delete。（`callId`: set__minaBox__c006__deleteBoxMina） → 结果：按 res.errno === 0 提示 success / warning(res.errmsg)，成功后 getList() 刷新列表。 （`src/views/set/homeIcon/minaBox.vue#L269-L271`）

### 返回上一页（关闭当前标签）（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/set/homeIcon/minaBox.vue#L10`）
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 关闭当前标签页（内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews 从 visitedViews 中移除本页），再执行 this.$router.go(-1) 返回上一页。 → 结果：当前标签被移出浏览记录并回退到上一页（通常为「首页工具栏」列表页）。 （`src/views/set/homeIcon/minaBox.vue#L192-L195`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__minaBox__c001__minaBoxCategoryList` | getMinaBoxCategoryList | `GET /admin/homeIcon/boxCategory/list` | `0e1afe1908543cf1f35710aa476aa9a43a6a78a70cbc7824116d7805bd89edb5` | - | `src/views/set/homeIcon/minaBox.vue#L164-L166` |
| `set__minaBox__c002__listBoxMina` | 初始化/加载 | `GET /admin/homeIcon/box/list` | `954125fca4ebf44c3e14a6e842858d07fddcf51a1a57d8ea3cbe29e8b8fc9fb6` | - | `src/views/set/homeIcon/minaBox.vue#L173-L176` |
| `set__minaBox__c003__moveBoxMina` | requestMove | `POST /admin/homeIcon/box/move` | `19abc54417f72794705957728cbffdceb0c25d8c32fdf9b996d48b14969ab5be` | - | `src/views/set/homeIcon/minaBox.vue#L220-L223` |
| `set__minaBox__c004__createBoxMina` | 确 定 | `POST /admin/homeIcon/box/create` | `dcc8b448897277b5ce9ffabbe092aaec4c7711d9f5c0ffd660c740f0ce097950` | else of if (this.mallObj.id) ; if (!params.appId) return this.$message.warning('请输入小程序appId！'); ; if (!params.categoryId) return this.$message.warning('请选择小程序类别！'); | `src/views/set/homeIcon/minaBox.vue#L252` |
| `set__minaBox__c005__updateBoxMina` | 确 定 | `POST /admin/homeIcon/box/update` | `82cdb1a80244dfda938a1daf429c9f798767d85a19774f9314b4887317241ea7` | if (this.mallObj.id) ; if (!params.appId) return this.$message.warning('请输入小程序appId！'); ; if (!params.categoryId) return this.$message.warning('请选择小程序类别！'); | `src/views/set/homeIcon/minaBox.vue#L252` |
| `set__minaBox__c006__deleteBoxMina` | 删除 | `POST /admin/homeIcon/box/delete` | `4a34adcd4277134e04519d2fd925d7f1e8c57c0a3e94112589cb2fd732cccf65` | if (!row.id) return; | `src/views/set/homeIcon/minaBox.vue#L269` |
| `set__minaBox__c007__onlineBoxMina` | {{ scope.row.online ? ("下线") : ("上线") }} | `POST /admin/homeIcon/box/online` | `ba6e8d2aeeaed97aead935d9afbc8280c118c69b12c1eddf6e3d7de0f26ac8e9` | if (!row.id) return; | `src/views/set/homeIcon/minaBox.vue#L277` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `set__minaBoxCategory`（参数：无，`src/views/set/homeIcon/minaBox.vue#L187-L189`）
  - `go` → `-1`（参数：无，`src/views/set/homeIcon/minaBox.vue#L194`）

## 七、副作用与异常边界

- **[route_navigation]** `set__minaBoxCategory`：点击「设置类型」经 goBoxType() 以 this.$router.push({path: '/set/minaBoxCategory'}) 跳转到盒子小程序类型页。（`src/views/set/homeIcon/minaBox.vue#L186-L190`）
- **[route_navigation]** `router.go(-1)`：点击「返回」经 returnBack() 调用 this.$router.go(-1) 回退到上一页。（`src/views/set/homeIcon/minaBox.vue#L192-L195`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：returnBack() 中的 $closeTagView() 会 commit SET_NEED_REFRESH=true 并 dispatch delVisitedViews 把当前路由从多标签浏览记录中移除。（`src/views/set/homeIcon/minaBox.vue#L193`, `src/common/index.js#L250-L260`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：「添加/编辑小程序」弹窗的 logo 通过 el-upload 自定义 http-request → cosUploadFile(file, 'mall', 'logo') 直传 COS，成功后把返回地址写回 this.mallObj.logo。（`src/views/set/homeIcon/minaBox.vue#L56-L60`, `src/views/set/homeIcon/minaBox.vue#L294-L297`, `src/api/cos.js#L16-L23`）

- **边界/异常**：URL 未携带 query.id（this.iconId 为空） → created 中 this.iconId && this.getList() 短路，不请求 /admin/homeIcon/box/list，列表为空、顶部显示「数量： 0」，但小程序类别列表仍会加载。（`src/views/set/homeIcon/minaBox.vue#L154-L159`）
- **边界/异常**：未选中任何行就点击「上移」或「下移」 → $message.warning('请先选择一条记录') 并 return，bind 不变、不发起排序请求。（`src/views/set/homeIcon/minaBox.vue#L210`）
- **边界/异常**：上移时 sortOrder <= 1，或下移时 sortOrder >= list.length → 分别提示「该记录已移到首位」/「该记录已移到末尾」并 return，不发起排序请求。（`src/views/set/homeIcon/minaBox.vue#L212-L213`）
- **边界/异常**：排序请求返回 errno 非 0 → 仅 $message.warning(res.errmsg)，bind 仍被复位为 false，列表不重新拉取、排序保持原样（仅 errno === 0 才 getList）。（`src/views/set/homeIcon/minaBox.vue#L224-L226`）
- **边界/异常**：删除 / 上下线的二次确认弹窗被取消 → await this.$confirm 抛出的 reject 未被捕获（popupDialog_delete / popupDialog_offline 无 try/catch），deleteBoxMina / onlineBoxMina 不发起。（`src/views/set/homeIcon/minaBox.vue#L268-L269`, `src/views/set/homeIcon/minaBox.vue#L276-L277`）
- **边界/异常**：行数据 row.id 为空时点击删除或上下线 → popupDialog_delete / popupDialog_offline 首行 if (!row.id) return，既不弹确认框也不发请求。（`src/views/set/homeIcon/minaBox.vue#L267`, `src/views/set/homeIcon/minaBox.vue#L275`）
- **边界/异常**：mall_add 提交时 logo / name / appId / categoryId 任一为空 → 依次提示「请上传logo！」「请输入小程序名称！」「请输入小程序appId！」「请选择小程序类别！」并 return，不调用创建/更新接口；小程序路径（appPath）的校验在源码中已被注释，可留空。（`src/views/set/homeIcon/minaBox.vue#L244-L250`）
- **边界/异常**：logo 上传文件类型不是 jpg/jpeg/png，或文件大小超过 10M → beforeUpload 分别提示「只能上传jpg，png格式的图片！」或「单张照片不能超过10M！」并 return false，阻止上传请求发出。（`src/views/set/homeIcon/minaBox.vue#L283-L292`）
- **边界/异常**：/admin/homeIcon/boxCategory/list 返回 errno 非 0 → 仅 $message.warning(res.errmsg)，this.minaCategoryList 保持空数组，弹窗「小程序类别」下拉无选项且无法通过类别校验。（`src/views/set/homeIcon/minaBox.vue#L166-L169`）
- **边界/异常**：接口请求 Promise 被 reject（网络/HTTP 异常，而非业务 errno 非 0） → 全局响应拦截器统一弹错（非 401/556 时提示「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理）；页面各调用点（getList、getMinaBoxCategoryList、requestMove、mall_add、popupDialog_delete、popupDialog_offline）以及 logo 的 cosUploadFile().then 都未写 .catch / try-catch，拒绝不会被页面捕获：列表与类别数据不刷新、新增/编辑弹窗不关闭、排序请求的 bind 不复位（上移/下移保持禁用），删除/上下线的 await 链产生未捕获 rejection。（`src/views/set/homeIcon/minaBox.vue#L223-L227`, `src/views/set/homeIcon/minaBox.vue#L269-L279`, `src/views/set/homeIcon/minaBox.vue#L294-L297`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：上移/下移的首末位判定直接用 Number(selectedRow.sortOrder) <= 1 与 >= this.list.length，依赖后端返回的 sortOrder 为从 1 起且连续的序号；若后端 sortOrder 非连续或存在分页，边界提示会与真实可移动性不一致。（`src/views/set/homeIcon/minaBox.vue#L212-L213`）

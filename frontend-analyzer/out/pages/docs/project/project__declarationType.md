# `/project/declarationType` — 项目评审 > 申报类型

- **`pageId`**：`project__declarationType` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/declarationType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3490-L3497`

## 一、页面概览

「申报类型」页（/project/declarationType）位于「项目评审 -> 申报类型」，维护项目申报的两级分类数据（分类 type = 14）：一级「申报类型」及其下的二级选项。页面 created 中不 await 地连续发起两批数据加载——一级类型列表 GET /admin/classification/getList（parentId=0）与流程表单列表 POST /admin/process/formList（后者仅存入 data，模板未引用）。核心交互围绕一级类型行内「添加选项/编辑/删除」与「选项列表」弹窗内的二级选项维护：新增/编辑经 this.isAdd 动态选择 /admin/classification/addOne 或 /admin/classification/updateOne 提交，删除固定走 /admin/classification/deleteOne；「返回」关闭当前标签页并 router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：左侧菜单「项目评审 -> 申报类型」直达；业务入口为「项目评审 -> 项目申报」列表页「添加/编辑」进入的「编辑项目申报」路由页 declarationDetail.vue（第 326-333 行在「申报表单」页签内以 <declaration-setting> 内嵌），其内嵌的申报设置组件 declarationSetting.vue 的字段来源设置插槽 sourceSetSlot 中「设置」按钮（第 24 行）调用 goDeclarTypeSet() 执行 $router.push({ path: '/project/declarationType' })，不携带 query/params。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/declarationType`） · 静态隐藏：`False`
- 静态路由表只声明了 path/name/component 与 meta.title（第 3490-3497 行），未设置 meta.hidden，也未设置 meta.adminPerm，因此不进入「写死权限」分支
- 该路由属于 asyncRouterMap，运行时由 permission.js 的 getAddRoute 在第 42-44 行按后端返回的 res.path 重算 child.meta.hidden：checkPathExistence(role, '/project', '/project/declarationType') 命中时左侧菜单显示，未命中时隐藏
- 父级菜单 /project（第 3399-3408 行）的 meta.hidden 由「所有子路由是否全部隐藏」推导（第 45-49 行），子路由全部隐藏时「项目评审」一级菜单才隐藏
- 不在 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（该数组仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），第 158 行的 whiteList.includes(to.path) 对本路由不成立
- 须登录：第 160 行在 !getShId() || !getAdminId() || !getAuthorization() 成立时 next({ path: '/login' })，未取得协会/管理员/令牌三要素无法停留在本页
- 登录后由 loadChamberRoutes 动态注册全部 asyncRouterMap 路由（addRoutes），beforeEach 的第 170-178 行只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未声明 adminPerm，后端菜单路径只参与左侧菜单显隐计算，不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部工具条常驻：「总数：{{ count }}」直接展示一级列表接口返回的 total，右侧「添加」与「返回」两个按钮均无 v-if / :disabled 守卫
- 一级类型表格 :data="declarTypeList" 常驻渲染，列依次为序号 prop="index"、类型名称 prop="tagName"、操作；行内「添加选项」「编辑」「删除」三个按钮均带 @click.stop（阻止冒泡触发 highlight-current-row）
- 「选项列表」弹窗 el-dialog :visible.sync="dTypeVis"、:close-on-click-modal="false"、title="选项列表"，仅由 getSonList 在 res.errno === 0 时置 dTypeVis = true 打开；弹窗内表格 :data="declarSonTypeList" 固定 height="550"
- 新增/编辑弹窗 el-dialog :title="tit" :visible.sync="dialogVis"、:close-on-click-modal="false"，表单按 parentId 分支：v-if="parentId" 时渲染只读「类型名称:」（v-model="parentTagName"，disabled）+ 可编辑「选项名称:」（v-model="item.tagName"）；v-else 时仅渲染可编辑「类型名称:」（v-model="item.tagName"）
- 两个名称输入框均为 maxlength="100"，页面未配置 el-form rules 与手动判空（formValidationRules 为空），空值校验完全依赖后端
- 分页器 :current-page.sync="page"、:page-size="10"（静态 prop，未 .sync）、:total="count"，layout="total, sizes, prev, pager, next" 含 sizes；切换每页条数时 handleSizeChange 更新 this.limit 并重新 getList()，el-pagination 内部 internalPageSize 同步为用户所选值并据此展示条数与计算页数，故选中的每页条数与实际请求参数一致，只有父级 :page-size 绑定恒为 10

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 处前端调用点全部命中后端契约（对应 5 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 第 103 行，源码中先于 getProcessFormList 发起；两处在 created 中都未被 await——getList 本身不是 async、内部走 .then，getProcessFormList 是 async 但调用处未 await——按顺序同步发起、异步并发完成） → 调用 getList()：以 GET 请求 /admin/classification/getList，参数 { shId: this.$getShId(), page: this.page（初始 1）, size: this.limit（初始 10）, type: 14, parentId: 0 }；.then 回调中 res.errno === 0 时把 res.data.list 逐行补 item.index = (this.page - 1) * this.limit + index + 1 后写入 declarTypeList，并 this.count = res.total || 0，否则 this.$message.warning(res.errmsg)。（覆盖 `callId`: project__declarationType__c002__classificationList）；结果：一级申报类型列表与「总数」渲染完成；由于未 await，本次请求与下一步的流程表单请求并行进行。 （证据：`src/views/project/declaration/declarationType.vue#L102-L105`, `src/views/project/declaration/declarationType.vue#L126-L148`, `src/api/tag.js#L5-L7`）
2. **[created]** 条件：无条件（created 第 104 行，与 getList 并发，互不阻塞） → 调用 async getProcessFormList()：POST /admin/process/formList，参数 { shId: this.$getShId(), page: 1, size: 1000 }，api 封装内部固定补 params.useTo ??= 2；res.errno !== 0 时 this.$message.warning(res.errmsg) 后 return，否则 this.processList = res?.data?.list || []。（覆盖 `callId`: project__declarationType__c001__formListProcess）；结果：流程表单列表（最多 1000 条）缓存进 this.processList；当前模板未引用 processList，因此本步骤无可视渲染结果，属预留数据。 （证据：`src/views/project/declaration/declarationType.vue#L104`, `src/views/project/declaration/declarationType.vue#L110-L119`, `src/api/process.js#L240-L243`）

## 四、用户核心交互流

### 打开某申报类型的「选项列表」弹窗（`flow_view_option_list`）
- **触发入口**：`添加选项（一级类型行内）` / `@click.stop="catSonList(scope.row)"`（`src/views/project/declaration/declarationType.vue#L17`）
- **前置条件**：一级类型表格已由 created 的 getList 返回数据行；按钮文案是「添加选项」，但绑定的 catSonList 并不直接新增，作用是展开该类型下的选项列表
  1. 条件：无条件 → catSonList(row = {})：以 row?.id 是否存在决定 parentId（缺失则取 ''）赋给 this.parentId，row.tagName 赋给 this.parentTagName，随后调用 getSonList()。 → 结果：确定要展开选项的父类型上下文（parentId + 父类型名称）。 （`src/views/project/declaration/declarationType.vue#L173-L178`）
  2. 条件：无条件（紧接 catSonList 调用） → getSonList()：GET /admin/classification/getList，参数 { shId: this.$getShId(), page: 1, size: 100, type: 14, parentId: this.parentId }；res.errno === 0 时 this.declarSonTypeList = res.list || [] 并置 this.dTypeVis = true 打开弹窗，否则 this.$message.warning(res.errmsg) 且弹窗不打开。（`callId`: project__declarationType__c003__classificationList） → 结果：「选项列表」弹窗以 100 条/页的固定参数渲染该父类型下的选项行（选项名称 + 编辑/删除）。 （`src/views/project/declaration/declarationType.vue#L150-L169`, `src/views/project/declaration/declarationType.vue#L30-L45`）

### 新增或编辑申报类型（一级）（`flow_save_type`）
- **触发入口**：`添加（顶部）/ 编辑（一级类型行内）` / `@click="add"、@click.stop="update(scope.row)"`（`src/views/project/declaration/declarationType.vue#L8`, `src/views/project/declaration/declarationType.vue#L18`）
- **前置条件**：编辑时 row.id 必须存在：update 内第一句 if (!row.id) return 会直接中止；弹窗无 el-form rules 校验，tagName 为空也会提交，合法性依赖后端
  1. 条件：点击顶部「添加」（add() 无参，type 为 ''）时 → add('')：因 !type 成立先清空 this.parentId 与 this.parentTagName，再执行 this.parentId = ''（type 非 'dType'）、this.tit = '添加类型'、this.dialogVis = true，并按 this.item = { tagName: '', sortOrder: this.count + 1 || '', parentId: this.parentId } 重置表单、this.isAdd = true。 → 结果：弹窗以标题「添加类型」打开；parentId 为空使表单走 v-else 分支，只显示一个「类型名称」输入框。 （`src/views/project/declaration/declarationType.vue#L189-L204`, `src/views/project/declaration/declarationType.vue#L57-L61`）
  2. 条件：点击一级类型行「编辑」且 row.id 存在时 → update(row, '')：this.tit = '编辑类型'，this.item = { id: row.id, tagName: row.tagName, parentId: row.parentId }，this.isAdd = false，this.dialogVis = true。 → 结果：弹窗以标题「编辑类型」打开并回填当前类型名称，提交时走更新分支。 （`src/views/project/declaration/declarationType.vue#L206-L217`）
  3. 条件：在弹窗中点击「确 定」触发 submit() 时 → submit()：组装 params = { shId: this.$getShId(), type: 14, ...this.item }，按 let API = this.isAdd ? addClassification : updateClassification 动态选接口——新增 POST /admin/classification/addOne、编辑 POST /admin/classification/updateOne；res.errno === 0 时 $message.success(res.errmsg)、this.dialogVis = false，随后按 if (this.parentId) return this.getSonList(); this.getList() 分支刷新：一级「添加」分支里 add('') 已把 this.parentId 置空，故走 getList() 刷新一级列表；失败则仅 $message.warning(res.errmsg) 且弹窗保持打开。（`callId`: project__declarationType__c002__classificationList, project__declarationType__c004__addClassification, project__declarationType__c005__updateClassification） → 结果：类型保存成功：弹窗关闭；一级「添加」路径（parentId 已被 add('') 清空）下按当前页码刷新一级列表与「总数」（复用初始化时的 getList 调用点），若 this.parentId 仍非空则改为刷新并重开选项列表（见 edgeCasesAndErrors 的 parentId 残留边界）。 （`src/views/project/declaration/declarationType.vue#L219-L236`, `src/views/project/declaration/declarationType.vue#L63-L66`, `src/api/tag.js#L14-L23`）

### 在「选项列表」弹窗内新增或编辑选项（二级）（`flow_save_option`）
- **触发入口**：`添加（选项列表弹窗内）/ 编辑（选项行内）` / `@click="add('dType')"、@click.stop="update(scope.row,'dType')"`（`src/views/project/declaration/declarationType.vue#L33`, `src/views/project/declaration/declarationType.vue#L39`）
- **前置条件**：「选项列表」弹窗已打开（dTypeVis），行数据来自 getSonList 返回的 declarSonTypeList；this.parentId 已由 catSonList 写入选中一级类型 ID
  1. 条件：点击选项列表弹窗内「添加」时 → add('dType')：type === 'dType' 故 this.parentId 保持当前一级类型 ID 不被清空，this.tit = '添加选项'，this.dialogVis = true，this.item = { tagName: '', sortOrder: this.count + 1 || '', parentId: this.parentId }，this.isAdd = true。 → 结果：弹窗以标题「添加选项」打开；parentId 非空使表单走 v-if 分支：上方「类型名称」只读显示 parentTagName，下方填写「选项名称」。 （`src/views/project/declaration/declarationType.vue#L189-L204`, `src/views/project/declaration/declarationType.vue#L49-L56`）
  2. 条件：点击选项行「编辑」时（row.id 必须存在） → update(row, 'dType')：if (!row.id) return 先行拦截，随后 this.tit = '编辑选项'，this.item = { id: row.id, tagName: row.tagName, parentId: row.parentId }，this.isAdd = false，this.dialogVis = true。 → 结果：弹窗以标题「编辑选项」打开并回填选项名称，提交时按 isAdd=false 走更新分支。 （`src/views/project/declaration/declarationType.vue#L206-L217`）
  3. 条件：点击「确 定」触发 submit() 且 this.parentId 非空时 → submit() 提交 POST /admin/classification/addOne 或 /admin/classification/updateOne（params 含 shId、type: 14 与 item）；res.errno === 0 时关闭 dialogVis，并执行 if (this.parentId) return this.getSonList()，以 { page: 1, size: 100, type: 14, parentId: this.parentId } 重新拉取子选项列表并再次置 dTypeVis = true。（`callId`: project__declarationType__c003__classificationList） → 结果：选项保存成功：「选项列表」弹窗刷新为最新选项数据，并且因为该 return 语句本次不会刷新一级类型列表。 （`src/views/project/declaration/declarationType.vue#L219-L236`, `src/views/project/declaration/declarationType.vue#L150-L169`）

### 删除申报类型或其下的选项（`flow_delete`）
- **触发入口**：`删除（一级类型行内）/ 删除（选项行内）` / `@click.stop="del(scope.row)"、@click.stop="del(scope.row, 'dType')"`（`src/views/project/declaration/declarationType.vue#L19`, `src/views/project/declaration/declarationType.vue#L40`）
- **前置条件**：必须先在 $confirm 二次确认弹窗中点击确定；点「取消」或关闭确认框时 .then 不执行、不发请求
  1. 条件：无条件（点击删除按钮即刻弹出确认框） → del(row, type)：调用 this.$confirm 弹出 warning 类型确认框，文案为 `确定要删除该${type ? '选项' : '类型'}吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`——一级类型行不传 type 得到「类型」，选项行传 'dType' 得到「选项」。 → 结果：等待用户在确认框中二次确认，未确认前不产生任何后端请求。 （`src/views/project/declaration/declarationType.vue#L238-L241`）
  2. 条件：仅在确认框点击确定后（.then 回调）执行 → 调用 deleteClassification 以表单方式 POST /admin/classification/deleteOne，参数 { shId: this.$getShId(), id: row.id }；res.errno === 0 时 $message.success(res.errmsg) 并按 type 分支刷新——传了 type 则 this.getSonList() 刷新选项列表，否则 this.getList() 刷新一级列表；失败时 $message.warning(res.errmsg) 且不刷新。（`callId`: project__declarationType__c006__deleteClassification） → 结果：删除成功：对应层级列表刷新（复用 getList / getSonList 的既有调用点）；若删掉的是当前页最后一条，代码未做页码回退，页面会停留在原页码的空列表上。 （`src/views/project/declaration/declarationType.vue#L241-L252`, `src/api/tag.js#L22-L24`）

### 分页浏览申报类型列表（`flow_browse_pagination`）
- **触发入口**：`分页器页码 / 每页条数选择` / `@current-change="handleCurrentChange"、@size-change="handleSizeChange"`（`src/views/project/declaration/declarationType.vue#L24-L26`）
- **前置条件**：一级列表已加载、this.count 已由 getList 写入
  1. 条件：点击页码时 → handleCurrentChange(val)：this.page = val 后调用 getList()，以新 page、原 limit 重新请求 /admin/classification/getList；行 index 按 (this.page - 1) * this.limit + index + 1 重算。（`callId`: project__declarationType__c002__classificationList） → 结果：表格切换到目标页的类型数据，序号从新页码起连续。 （`src/views/project/declaration/declarationType.vue#L180-L183`, `src/views/project/declaration/declarationType.vue#L138-L141`）
  2. 条件：切换每页条数时 → handleSizeChange(val)：this.limit = val 后调用 getList()，以新的 limit 重新取数；模板 :page-size="10" 是静态绑定、非 .sync，但 el-pagination 的 Sizes 组件会把用户所选条数同步进自身 internalPageSize 并按它展示与计算页数，父级 this.page 保持不变（不归 1）。（`callId`: project__declarationType__c002__classificationList） → 结果：按新的 limit 重新请求并渲染，分页器展示的每页条数同步为所选值（不再固定为 10）；页码保持当前值，不回到第 1 页。 （`src/views/project/declaration/declarationType.vue#L184-L187`, `src/views/project/declaration/declarationType.vue#L24-L26`）

### 返回上一页并关闭当前标签页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/project/declaration/declarationType.vue#L9`）
- **前置条件**：无前置条件：按钮没有 v-if / :disabled 守卫，始终可点击
  1. 条件：无条件 → 执行 returnBack() 的第一句 this.$closeTagView()：从 Vuex tagsView.visitedViews 中按 path + name 匹配当前视图，commit SET_NEED_REFRESH 并 dispatch delVisitedViews 删除该标签页。 → 结果：当前「申报类型」标签页从顶部标签栏移除。 （`src/views/project/declaration/declarationType.vue#L255-L258`, `src/common/index.js#L250-L260`）
  2. 条件：无条件（紧随 closeTagView 之后同步执行） → 执行 this.$router.go(-1) 返回上一页，走浏览器历史回退，不携带 query/params。 → 结果：回退到跳转来源页（正常链路为申报设置 declarationSetting）；若本页是历史栈首条（外部直达），go(-1) 不产生跳转。 （`src/views/project/declaration/declarationType.vue#L257`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__declarationType__c001__formListProcess` | getProcessFormList | `POST /admin/process/formList` | `d1d8b850c268579b9210e546b92fcc44de94797aabe260b603845d239487b043` | - | `src/views/project/declaration/declarationType.vue#L111-L115` |
| `project__declarationType__c002__classificationList` | 初始化/加载 | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/project/declaration/declarationType.vue#L135` |
| `project__declarationType__c003__classificationList` | getSonList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/project/declaration/declarationType.vue#L159` |
| `project__declarationType__c004__addClassification` | 确 定 | `POST /admin/classification/addOne` | `faa75d5eae0e5e0523c24ff6df42e5c4e527ffe16dafc1370425a83ea485afa0` | if (this.isAdd) | `src/views/project/declaration/declarationType.vue#L227` |
| `project__declarationType__c005__updateClassification` | 确 定 | `POST /admin/classification/updateOne` | `bb6e421b87a9ebadbdb31e15c7858d8fc8320c12b9261b89fb39226ff468df0a` | else of if (this.isAdd) | `src/views/project/declaration/declarationType.vue#L227` |
| `project__declarationType__c006__deleteClassification` | 删除 | `POST /admin/classification/deleteOne` | `6522b244a2f0159a901baff5cc10e4cbb83bdd0cd3e138dc60a02e375be5742e` | - | `src/views/project/declaration/declarationType.vue#L242-L245` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__declarationType__c001__formListProcess` | `data.list` | `list` | 是 | - | `src/views/project/declaration/declarationType.vue#L118` |
| `project__declarationType__c002__classificationList` | `data.list` | `list` | 是 | - | `src/views/project/declaration/declarationType.vue#L138` |
| `project__declarationType__c002__classificationList` | `data.total` | `total` | 是 | - | `src/views/project/declaration/declarationType.vue#L143` |
| `project__declarationType__c003__classificationList` | `data.list` | `list` | 是 | - | `src/views/project/declaration/declarationType.vue#L163` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/project/declaration/declarationType.vue#L257`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：点击「返回」时 $closeTagView() 对 Vuex 做两次写操作：commit SET_NEED_REFRESH 与 dispatch delVisitedViews，删除当前路由对应的标签页。（`src/views/project/declaration/declarationType.vue#L255-L258`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `this.$router.go(-1)`：「返回」在关闭标签页后执行历史回退（-1），回到来源页（申报设置 / 项目评审菜单来源）；不写 localStorage、不刷新页面。（`src/views/project/declaration/declarationType.vue#L257`）

- **边界/异常**：submit() 提交时 tagName 为空字符串 → 代码既无 el-form rules 也无手动判空，仍会发起 /admin/classification/addOne 或 /admin/classification/updateOne；后端返回非 0 时仅 $message.warning(res.errmsg)，弹窗保持打开等待修正。（`src/views/project/declaration/declarationType.vue#L219-L236`, `src/views/project/declaration/declarationType.vue#L48-L62`）
- **边界/异常**：在新增/编辑弹窗中点击「取 消」 → 只执行内联表达式 dialogVis = false 关闭弹窗，不触发任何接口、不重置 this.item 与 this.isAdd；再次打开弹窗时会先被 add/update 重新赋值覆盖。（`src/views/project/declaration/declarationType.vue#L63-L66`）
- **边界/异常**：删除确认框被取消或被关闭 → $confirm 返回的 Promise 只挂了 .then 未挂 .catch，取消分支不发请求、列表不变，但控制台会留下未捕获的 Promise rejection；页面上无额外提示。（`src/views/project/declaration/declarationType.vue#L238-L253`）
- **边界/异常**：在当前页最后一条数据上执行删除成功 → del 成功后只按当前 this.page 复用 getList()，未调用全局 delUpdatePage 做页码回退，列表会停在已越界的页码上显示空表格。（`src/views/project/declaration/declarationType.vue#L247-L250`）
- **边界/异常**：GET /admin/classification/getList 返回 res.errno !== 0 → getList 仅 $message.warning(res.errmsg)，declarTypeList 与 count 保留上一次的值（不清空、不重置页码），页面继续展示旧数据；若 errno 为 401/556，全局响应拦截器还会先触发 handleSessionExpiration 清会话并在 1 秒后跳 /login。（`src/views/project/declaration/declarationType.vue#L135-L147`）
- **边界/异常**：catSonList 传入的行数据 row.id 缺失（row?.id 为空） → this.parentId 被置为 ''，getSonList 仍以 parentId='' 发起请求；仅当 res.errno === 0 时才打开弹窗，此时可能渲染空的选项列表。（`src/views/project/declaration/declarationType.vue#L173-L177`, `src/views/project/declaration/declarationType.vue#L159-L168`）
- **边界/异常**：POST /admin/process/formList 返回的流程表单列表 → this.processList 赋值后再无任何读取点（全文件仅第 97 行初始化与第 118 行赋值），模板不渲染该数据，当前版本对界面无影响。（`src/views/project/declaration/declarationType.vue#L97`, `src/views/project/declaration/declarationType.vue#L118`）
- **边界/异常**：用户想就地新增某个类型的选项而点击行内「添加选项」 → 该按钮实际只调用 catSonList 打开「选项列表」弹窗，不会直接新增；必须再在弹窗内点「添加」触发 add('dType') 才能真正新建选项。（`src/views/project/declaration/declarationType.vue#L17`, `src/views/project/declaration/declarationType.vue#L173-L178`, `src/views/project/declaration/declarationType.vue#L33`）
- **边界/异常**：在分页器上切换每页条数（如 20/50/100） → handleSizeChange 会更新 this.limit 并重新取数，el-pagination 内部 internalPageSize 同步为所选值，分页器展示与实际请求参数一致；但模板 :page-size="10" 仍是静态 prop、未 .sync，且该操作不把 this.page 归 1（页码保持当前值）。（`src/views/project/declaration/declarationType.vue#L24-L26`, `src/views/project/declaration/declarationType.vue#L184-L187`）
- **边界/异常**：先点过某一级类型行的「添加选项」打开过选项列表（this.parentId 已写入该类型 ID），随后再对一级类型点「编辑」并保存 → update(row, '') 不会重置 this.parentId：编辑弹窗的 v-if="parentId" 分支会按旧的 parentTagName 渲染只读「类型名称」、并把可编辑项显示为「选项名称」；提交成功后也因 this.parentId 非空而执行 this.getSonList() 重新打开该选项列表，一级类型列表反而不刷新。（`src/views/project/declaration/declarationType.vue#L206-L217`, `src/views/project/declaration/declarationType.vue#L47-L62`, `src/views/project/declaration/declarationType.vue#L219-L236`）
- **边界/异常**：接口在 HTTP 层失败（网络异常/超时/5xx 等） → http.get / http.post 返回的 Promise 会 reject：getList 的 classificationList(params).then(...) 没有 .catch，created 中未 await 的 async getProcessFormList 也没有调用方 catch，均产生未捕获的 Promise rejection（列表保持旧数据或空数组）；全局响应拦截器对非 401/556 先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，HTTP 状态 401/556 则直接走 handleSessionExpiration 清会话并在 1 秒后跳 /login。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L177-L196`, `src/views/project/declaration/declarationType.vue#L102-L105`, `src/views/project/declaration/declarationType.vue#L110-L119`, `src/views/project/declaration/declarationType.vue#L135-L147`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本页通过 mixins: [mixin]（第 79 行）引入 src/common/mixin.js，但未使用该 mixin 的任何字段或方法（pickerOptionsToday/Future、branchIdMixin、orderTypeOptionsMixin 等均无引用）；created 拉取的 processList 同样无视图使用点，二者属统一模板引入与预留数据，不影响运行时行为。（`src/views/project/declaration/declarationType.vue#L73-L79`, `src/views/project/declaration/declarationType.vue#L96-L99`）

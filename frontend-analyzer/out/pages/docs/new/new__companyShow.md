# `/new/companyShow` — 信息发布 > 企业展示

- **`pageId`**：`new__companyShow` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/companyShow/companyShow.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L591-L598`

## 一、页面概览

「企业展示」页（/new/companyShow）位于「信息发布 -> 企业展示」，是单位会员企业展示的管理列表页：表格按列展示企业配图、企业名称、企业地址、联系电话与状态，列表页本身不录入资料（配图、地址、简介、小程序跳转在详情页 new__companyShowDetail 维护），并支撑审核、上下线、轮播投放。左侧菜单显隐由后端 res.path 动态重算，页面直达只受登录态与 meta.adminPerm 约束，不按后端菜单显隐拦截直达。页面支撑状态筛选与单位名称关键字即时搜索、分页、行拖拽与序号内联修改排序、「展示设置」弹窗写入展示文案与展示样式、上线/下线切换、删除确认，以及「上轮播」把企业写入首页轮播。后端主要调用 /admin/companyShow/list、/admin/companyShow/delete、/admin/companyShow/online、/admin/chamberConfig/minaStyleConfig、/admin/chamberConfig/updateMinaStyleConfig、/admin/infoApp/homeSlide/add；列表序号与拖拽排序复用共享组件 sort-order 与 DraggedSvg，行内「审核/编辑」与顶部「代发布」都会跳转 new__companyShowDetail（/new/companyShowDetail）。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「信息发布 -> 企业展示」进入 /new/companyShow；已登录管理员也可直接在地址栏输入该路径访问；本页「代发布」与行内「审核/编辑」会跳转到 /new/companyShowDetail，保存成功后在提示框里点「返回上级」（或直接点「返 回」）经 returnBack 的 $router.go(-1) 回到本页。
- **URL 参数**：status=状态筛选值：created 中 let {status} = this.$route.query; if (status) this.status = Number(status)，存在时覆盖默认值 -2（全部）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/companyShow`） · 静态隐藏：`False`
- 静态路由（asyncRouterMap 子路由）未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42-44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该路径时菜单项显示，未返回时隐藏；该计算只决定左侧导航是否出现，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList；permission.js 的 beforeEach 要求 getShId() 与 getAdminId() 与 getAuthorization() 同时存在，否则 next({path: '/login', query}) 重定向登录页
- 动态路由未就绪时，permission.js 第 180-182 行先等 loadChamberRoutes()（其内部第 117 行 router.addRoutes 全量注册动态路由）再 next({...to, replace: true}) 重入守卫，随后守卫只按登录态与 to.matched[].meta.adminPerm（第 173-175 行）拦截；本路由 meta 中无 adminPerm，且 proRouter 的 productNot 为空、实际不裁剪任何路由，因此后端菜单路径不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列三段判定：span v-if="scope.row.auditStatus === 0" 显示「待审核」（橙色），v-else-if="scope.row.auditStatus === -1" 显示「已拒绝」（红色），其余走 v-else 按 scope.row.publishStatus 显示「已上线」/「已下线」
- 操作列首按钮文案为 scope.row.auditStatus === 0 ? '审核' : '编辑'
- 操作列「上轮播」按钮仅在 v-if="scope.row.publishStatus && scope.row.auditStatus === 1" 时渲染（已上线且审核通过）
- 「企业配图」列 el-image 仅在 scope.row.thumbImg 非空时渲染，点击可预览原图
- 「展示设置」弹窗由 :visible.sync="adVis" 控制并设置 :close-on-click-modal="false"；「确 定」按钮带 v-prevent-re-click 防重复提交
- 顶部「企业数量：{{ total || 0 }}」显示列表总条数，状态筛选与单位名称输入框均无可见性条件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 条后端契约接口分属两个服务：xhy-api 5 条（/admin/chamberConfig/minaStyleConfig、/admin/chamberConfig/updateMinaStyleConfig、/admin/companyShow/list、/admin/companyShow/delete、/admin/companyShow/online），xhy-info-service 1 条（/admin/infoApp/homeSlide/add）；它们都由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装会在参数缺失时自动补 shId（以及存在分会身份时的 branchId）并附加 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中先执行 let {status} = this.$route.query; if (status) this.status = Number(status) 覆盖默认状态 -2，随后同步调用 this.getCompantShowList()：params 组装 shId（this.$getShId()）、page、size、keyword，仅在 this.status !== -2 时附带 status；请求期间把 tableLoading 置 true。（覆盖 `callId`: new__companyShow__c004__getCompantShowList）；结果：请求成功后（按源码顺序同步发起、无 await 阻塞、异步完成后才渲染）赋值 this.list 与 this.total，并 $nextTick 调用 this.$refs.Table.clearSelection() 清空选中态、把 tableLoading 复位为 false。 （证据：`src/views/publish/companyShow/companyShow.vue#L133-L137`, `src/views/publish/companyShow/companyShow.vue#L207-L229`）
2. **[mounted]** 条件：无条件 → mounted 调用 initializeSortable()，执行 initDraggableUtil({context: this, apiMethod: updateCompanyShowSort, callback: this.getCompantShowList})：取 .el-table__body-wrapper tbody 元素并以 handle: '.draggedSvg' 创建 Sortable 实例，拖拽结束按新顺序提交排序接口后回调刷新列表。；结果：表格每行首列出现可拖拽把手，拖拽排序能力就绪；若 DOM 中找不到 tbody，则 initDraggableUtil 仅 console.error 并返回 null（拖拽不可用）。 （证据：`src/views/publish/companyShow/companyShow.vue#L138-L140`, `src/views/publish/companyShow/companyShow.vue#L143-L149`, `src/utils/sortOrder.js#L39-L43`, `src/utils/sortOrder.js#L75-L127`）

## 四、用户核心交互流

### 按状态筛选企业展示列表（`flow_status_filter`）
- **触发入口**：`状态筛选` / `@change="search"（el-select 选项：-2 全部 / 0 待审核 / 2 已上线 / 1 已下线 / -1 已拒绝）`（`src/views/publish/companyShow/companyShow.vue#L6-L12`）
- **前置条件**：筛选下拉带 clearable：点清空后 v-model 变成空值（不是 -2），但代码判定的是 this.status !== -2，清空态仍会走「附带 status」分支而不是「全部」分支；只有显式选中值为 -2 的「全部」选项才会不附带 status；筛选会重置页码，不会保留当前页
  1. 条件：无条件 → search() 先把 this.page 置 1，再调用 this.getCompantShowList()；params 中 this.status !== -2 时才附带 status 字段。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：列表按所选状态重新拉取第 1 页数据，total 与「企业数量」同步刷新。 （`src/views/publish/companyShow/companyShow.vue#L231-L234`, `src/views/publish/companyShow/companyShow.vue#L207-L229`）

### 按单位名称关键字搜索企业展示（`flow_keyword_search`）
- **触发入口**：`请输入单位名称` / `@input="search"`（`src/views/publish/companyShow/companyShow.vue#L15-L17`）
- **前置条件**：输入框带 clearable，maxlength=100；输入事件无防抖：每输入一个字符就立即触发一次 search()
  1. 条件：无条件 → search() 置 page = 1 后调用 getCompantShowList()，把 this.keyword 作为 keyword 参数提交。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：列表按单位名称关键字过滤并回到第 1 页。 （`src/views/publish/companyShow/companyShow.vue#L15-L17`, `src/views/publish/companyShow/companyShow.vue#L231-L234`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@current-change="getCompantShowList" / @size-change="handleSizeChange"`（`src/views/publish/companyShow/companyShow.vue#L69-L72`）
- **前置条件**：:current-page.sync="page" 双向同步；:page-size="size" 是单向绑定（没有 .sync），切换每页条数时 this.size 由 handleSizeChange 显式写回；:page-sizes="pageSizeArrayMixin" 取自全局 mixin 的 [10, 20, 50, 100]
  1. 条件：点击页码时 → @current-change 直接把当前页号传给 getCompantShowList（该函数不接收参数，页码由 :current-page.sync 写回 this.page）后重新请求列表。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：表格切换到目标页数据。 （`src/views/publish/companyShow/companyShow.vue#L69-L72`, `src/views/publish/companyShow/companyShow.vue#L207-L229`）
  2. 条件：切换每页条数时 → handleSizeChange(val) 先把 this.page 置 1、this.size 置 val，再调用 getCompantShowList() 重新拉取。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：回到第 1 页并按新条数分页展示。 （`src/views/publish/companyShow/companyShow.vue#L201-L205`, `src/common/mixins/commonMixins.js#L7-L13`）

### 打开「展示设置」读取展示文案与展示样式（`flow_ad_setting_open`）
- **触发入口**：`展示设置` / `@click="adDesc()"`（`src/views/publish/companyShow/companyShow.vue#L18`）
- **前置条件**：弹窗由 :visible.sync="adVis" 控制，点击遮罩不会关闭（:close-on-click-modal="false"）
  1. 条件：无条件 → adDesc() 以 {shId: this.$getShId()} 调用 minaStyleConfig；res.errno !== 0 时仅 this.$message.warning(res.errmsg) 并 return；成功时取 res.data || {}，把 data.adDesc 写入 adDescMsg、data.companyShowStyleType 写入 companyShowStyleType（res?.companyShowStyleType ?? 0），最后 adVis = true 打开弹窗。（`callId`: new__companyShow__c001__minaStyleConfig） → 结果：弹窗回显展示文案文本框（maxlength=500）与展示样式下拉（0 小图展示 / 1 大图展示）。 （`src/views/publish/companyShow/companyShow.vue#L150-L160`, `src/views/publish/companyShow/companyShow.vue#L74-L97`）

### 保存或关闭展示设置弹窗（`flow_ad_setting_save`）
- **触发入口**：`确 定` / `@click="saveAd"（按钮带 v-prevent-re-click）`（`src/views/publish/companyShow/companyShow.vue#L95`）
- **前置条件**：需先点「展示设置」完成 minaStyleConfig 读取并打开弹窗；弹窗内文案与展示样式分别绑定 adDescMsg、companyShowStyleType
  1. 条件：点击「确 定」 → saveAd() 组装 {adDesc: this.adDescMsg, shId: this.$getShId(), companyShowStyleType: this.companyShowStyleType} 调用 updateMinaStyleConfig，并按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg。（`callId`: new__companyShow__c002__updateMinaStyleConfig） → 结果：保存成功（errno === 0）时关闭弹窗；失败仅提示并保持弹窗打开以便修改。 （`src/views/publish/companyShow/companyShow.vue#L162-L172`）
  2. 条件：点击「取 消」 → 仅执行 adVis = false 关闭弹窗。 → 结果：不发送任何请求，展示设置保持原值。 （`src/views/publish/companyShow/companyShow.vue#L94`）

### 将企业加入首页轮播（`flow_slide_up`）
- **触发入口**：`上轮播` / `@click="slideUp(scope.row)"（v-if="scope.row.publishStatus && scope.row.auditStatus === 1"）`（`src/views/publish/companyShow/companyShow.vue#L62-L64`）
- **前置条件**：按钮仅在 scope.row.publishStatus && scope.row.auditStatus === 1 时渲染；方法首行 if (!row.id) return; 做兜底；$confirm 二次确认文案「您确定要该企业添加至轮播吗？添加后请在轮播列表进行下一步操作，请谨慎操作！」
  1. 条件：二次确认通过后 → 组装 params：articleId = row.id、infoType = 2、slideType = 0、parentSn = Math.floor(row.categorySn / 100)、publishStatus = 1、shId = this.$getShId()、slideImg = row.thumbImg、slideTitle = row.companyName、wxPath = row.appId，POST addHomeSlide。（`callId`: new__companyShow__c003__addHomeSlide） → 结果：errno === 0 时 this.$message.success('操作成功')；否则 warning(res.errmsg)；轮播本身需再进入轮播列表做后续操作。 （`src/views/publish/companyShow/companyShow.vue#L174-L199`）

### 上线或下线单个企业展示（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.publishStatus ? "下线" : "上线" }}` / `@click="online(scope.row)"`（`src/views/publish/companyShow/companyShow.vue#L59-L61`）
- **前置条件**：$confirm 二次确认，文案为 `您确定要${row.publishStatus ? '下线' : '上线'}吗？`；取消确认时 Promise reject，接口不会被调用
  1. 条件：二次确认通过后 → online(row) 以 {id: row.id, publishStatus: row.publishStatus ^ 1} 调用 compantShowOnline（按位异或把 0/1 取反），再按 res.errno === 0 ? 'success' : 'warning' 提示。（`callId`: new__companyShow__c006__compantShowOnline） → 结果：errno === 0 时通过 res.errno === 0 && this.getCompantShowList() 立即刷新列表，行状态列随之切换「已上线」/「已下线」。 （`src/views/publish/companyShow/companyShow.vue#L246-L251`）

### 删除企业展示记录（`flow_delete`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/publish/companyShow/companyShow.vue#L58`）
- **前置条件**：$confirm 文案「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」；取消确认时 Promise reject，接口不会被调用
  1. 条件：二次确认通过后 → del(row) 调用 compantShowDelete({id: row.id})，按 res.errno === 0 ? 'success' : 'warning' 提示。（`callId`: new__companyShow__c005__compantShowDelete） → 结果：删除成功后先按 this.delUpdatePage({oldPage: this.page, data: this.list}) 调整页码（当前页仅剩 1 条且 page > 1 时页码减 1），再刷新列表。 （`src/views/publish/companyShow/companyShow.vue#L236-L244`, `src/common/mixins/commonMixins.js#L67-L73`）

### 拖拽行调整企业展示排序（`flow_sort_drag`）
- **触发入口**：`行首拖拽把手（DraggedSvg）` / `initDraggableUtil 创建 Sortable（handle: '.draggedSvg'）的 onEnd 回调`（`src/views/publish/companyShow/companyShow.vue#L24-L26`, `src/views/publish/companyShow/companyShow.vue#L143-L149`）
- **前置条件**：mounted 已执行 initializeSortable，且页面存在 .el-table__body-wrapper tbody；3 秒节流：节流窗口内再次拖拽只提示「操作过于频繁，请过3秒再试」并把本地顺序回滚；oldIndex === newIndex 时不发请求
  1. 条件：拖拽结束且位置发生变化 → onEnd 中以 apiMethod({shId: context.$getShId(), id: getId(oldItem), sortOrder: newItem.sortOrder}) 调用 updateCompanyShowSort（initDraggableUtil 的 idParamKey 默认取 'id'），成功后执行 callback（this.getCompantShowList）刷新；res.errno !== 0 时把 list 深拷贝回滚到拖拽前顺序，而请求异常只走 .catch 里的 console.error('排序操作失败:', err)、不做回滚。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：排序号保存成功并按新顺序刷新列表；updateCompanyShowSort 由工具函数参数动态传入，未收录在本页契约 apiCalls 中（见 uncertainties）。 （`src/utils/sortOrder.js#L79-L127`, `src/views/publish/companyShow/companyShow.vue#L143-L149`）

### 点击序号内联修改排序号（`flow_sort_input`）
- **触发入口**：`序号列 sort-order（点击序号数字后出现输入框）` / `@blur="confirmSortOrder" / @keyup.enter.native 失焦提交（sort-order 组件内）`（`src/views/publish/companyShow/companyShow.vue#L27-L31`）
- **前置条件**：点击序号后原地渲染 el-input（v-if="updateSortOrderObj.id === row.id"）；sortOrderInput 会逐字剔除非数字、负数与含小数点的输入；新序号为空或 < 0 时提示「请输入正确的排序号！」且不提交；新序号与当前 row.sortOrder 相同则不提交
  1. 条件：失焦或回车提交时 → confirmSortOrder 通过组件内 apiMap['updateCompanyShowSort'] 调用 src/api/sortOrder.js#updateCompanyShowSort({id, sortOrder})，成功后 $emit('success') 触发父组件 getCompantShowList；失败或异常时回填原 sortOrder。（`callId`: new__companyShow__c004__getCompantShowList） → 结果：排序号保存成功并刷新列表行顺序。 （`src/components/util/sortOrder.vue#L61-L101`, `src/views/publish/companyShow/companyShow.vue#L27-L31`）

### 进入企业展示编辑/审核页与代发布页（`flow_goto_detail`）
- **触发入口**：`审核/编辑 与 代发布` / `@click="update(scope.row)" / @click="add()"`（`src/views/publish/companyShow/companyShow.vue#L55-L57`, `src/views/publish/companyShow/companyShow.vue#L19`）
- **前置条件**：行内首按钮文案由 scope.row.auditStatus === 0 ? '审核' : '编辑' 决定
  1. 条件：点击行内「审核/编辑」 → update(row) 执行 this.$router.push({path: '/new/companyShowDetail', query: {id: row.id}})，携带企业展示记录 id。 → 结果：跳转 new__companyShowDetail（/new/companyShowDetail）并进入编辑/审核模式回显详情。 （`src/views/publish/companyShow/companyShow.vue#L253-L258`）
  2. 条件：点击顶部「代发布」 → add() 执行 this.$router.push({path: '/new/companyShowDetail'})，不携带 id。 → 结果：跳转 new__companyShowDetail 的新增模式（created 不请求详情，提交时走创建接口）。 （`src/views/publish/companyShow/companyShow.vue#L260-L262`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__companyShow__c001__minaStyleConfig` | 展示设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/publish/companyShow/companyShow.vue#L151-L153` |
| `new__companyShow__c002__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/publish/companyShow/companyShow.vue#L168` |
| `new__companyShow__c003__addHomeSlide` | 上轮播 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!row.id) return; | `src/views/publish/companyShow/companyShow.vue#L192` |
| `new__companyShow__c004__getCompantShowList` | getCompantShowList | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/publish/companyShow/companyShow.vue#L217` |
| `new__companyShow__c005__compantShowDelete` | 删除 | `POST /admin/companyShow/delete` | `b7954ad92d868d7a46f066e003e24538462c73342588bffeb3b5363872ba35ae` | - | `src/views/publish/companyShow/companyShow.vue#L238` |
| `new__companyShow__c006__compantShowOnline` | {{ scope.row.publishStatus ? "下线" : "上线" }} | `POST /admin/companyShow/online` | `2eee8088c5e54683aa035450531e6d6a347be7406437cf5f11a20d9403ef1ea4` | - | `src/views/publish/companyShow/companyShow.vue#L248` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__companyShow__c001__minaStyleConfig` | `data.adDesc` | `adDesc` | 是 | - | `src/views/publish/companyShow/companyShow.vue#L156` |
| `new__companyShow__c001__minaStyleConfig` | `data.companyShowStyleType` | `companyShowStyleType` | 是 | - | `src/views/publish/companyShow/companyShow.vue#L157` |
| `new__companyShow__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/publish/companyShow/companyShow.vue#L225` |
| `new__companyShow__c004__getCompantShowList` | `data.total` | `total` | 是 | - | `src/views/publish/companyShow/companyShow.vue#L226` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__util__sortOrder`（`src/components/util/sortOrder.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__companyShowDetail`（参数：id，`src/views/publish/companyShow/companyShow.vue#L254-L257`）
  - `push` → `new__companyShowDetail`（参数：无，`src/views/publish/companyShow/companyShow.vue#L261`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列每行渲染 DraggedSvg 拖拽把手（内部元素 class 为 draggedSvg），作为 initDraggableUtil 中 Sortable 的拖拽 handle。（`src/views/publish/companyShow/companyShow.vue#L24-L26`, `src/components/column/DraggedSvg.vue#L3-L17`）
- **[shared_component_open]** `comp__components__util__sortOrder`：序号列复用 sort-order 组件（:row="row" api="updateCompanyShowSort" @success="getCompantShowList"），承担点击序号 → 输入 → 失焦提交的排序号编辑。（`src/views/publish/companyShow/companyShow.vue#L27-L31`, `src/components/util/sortOrder.vue#L1-L10`）
- **[api_mutation]** `src/api/sortOrder.js#updateCompanyShowSort`：行拖拽（initDraggableUtil 的 apiMethod）与序号内联修改（sort-order 组件 apiMap）最终都调用 updateCompanyShowSort 更新排序号；该接口由工具函数/共享组件动态传入，未出现在本页契约 apiCalls 中。（`src/views/publish/companyShow/companyShow.vue#L107`, `src/views/publish/companyShow/companyShow.vue#L143-L149`, `src/components/util/sortOrder.vue#L74-L88`）
- **[route_navigation]** `new__companyShowDetail`：update()/add() 通过 this.$router.push 进入 /new/companyShowDetail，分别对应携带 query.id 的编辑/审核模式与无 id 的「代发布」新增模式。（`src/views/publish/companyShow/companyShow.vue#L253-L262`）

- **边界/异常**：列表接口返回 res.errno !== 0 → getCompantShowList 在 return this.$message.warning(res.errmsg) 之前已把 tableLoading 置 true，该分支之后不再复位，表格 loading 遮罩会一直保留到下一次成功请求；该调用只挂 .then 没有 .catch，HTTP/网络层 reject 时同样跳过复位（仅由全局拦截器统一提示）。（`src/views/publish/companyShow/companyShow.vue#L216-L228`）
- **边界/异常**：「展示设置」的 minaStyleConfig / updateMinaStyleConfig 在 HTTP/网络层被 reject → 两个调用都只挂 .then 未挂 .catch：业务失败（errno !== 0）仍走各自的 warning 分支，但请求被拒绝时 then 不执行、也无本地 catch，adDesc 不会打开弹窗、saveAd 不会关闭弹窗，异常表现为未捕获的 rejected Promise（全局拦截器另提示「后台不能连接…」）。（`src/views/publish/companyShow/companyShow.vue#L150-L160`, `src/views/publish/companyShow/companyShow.vue#L162-L172`）
- **边界/异常**：关键字输入框触发 @input="search" 且无防抖 → 每输入一个字符就置 page = 1 并重新请求 /admin/companyShow/list，连续快速输入会产生多次并发请求。（`src/views/publish/companyShow/companyShow.vue#L15-L17`, `src/views/publish/companyShow/companyShow.vue#L231-L234`）
- **边界/异常**：this.status === -2（默认「全部」） → getCompantShowList 的 params 不携带 status；若 URL 带入 query.status（0/1/2/-1），created 中 Number(status) 会覆盖默认值并按该状态筛选。（`src/views/publish/companyShow/companyShow.vue#L214`, `src/views/publish/companyShow/companyShow.vue#L134-L135`）
- **边界/异常**：「上轮播」二次确认被取消，或行缺少 id → await this.$confirm 抛错后 addHomeSlide 不会执行（slideUp 同样无 try/catch，取消会留下未捕获的 rejected Promise）；row.id 为空时 slideUp 首行 if (!row.id) return; 直接终止。（`src/views/publish/companyShow/companyShow.vue#L174-L179`）
- **边界/异常**：轮播入参 parentSn 由 Math.floor(row.categorySn / 100) 计算 → 若列表行未返回 categorySn，则 parentSn 为 NaN（JSON 序列化后为 null），需以 /admin/companyShow/list 实际返回字段为准。（`src/views/publish/companyShow/companyShow.vue#L184`）
- **边界/异常**：「删除」「上线/下线」的 $confirm 被取消 → await 抛错中断方法体，compantShowDelete / compantShowOnline 均不会发送请求，列表保持不变；del / online 都没有 try/catch，取消时产生的 rejected Promise 未被捕获，控制台会报 Uncaught (in promise)，页面本身不做提示。（`src/views/publish/companyShow/companyShow.vue#L236-L238`, `src/views/publish/companyShow/companyShow.vue#L246-L248`）
- **边界/异常**：模板未绑定的方法 renderTime(date) → renderTime 在模板与脚本中都没有任何调用入口，属不可达死代码；同时 compantShowMove 从 @/api/companyShow.js 导入后未被使用。（`src/views/publish/companyShow/companyShow.vue#L264-L270`, `src/views/publish/companyShow/companyShow.vue#L103`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：序号列 sort-order 与拖拽工具 initDraggableUtil 内部对 updateCompanyShowSort 的调用是动态派发（apiMap / apiMethod 参数），因此该排序接口未计入本页契约 apiCalls，也不在 coveredCallIds 中单列。（`src/views/publish/companyShow/companyShow.vue#L27-L31`, `src/utils/sortOrder.js#L98-L104`）
- **[runtime_dependent]**（`refId=None`）：拖拽排序依赖 mounted 时 DOM 中已存在 .el-table__body-wrapper tbody；initDraggableUtil 在该选择器取不到元素时仅打印 console.error 并返回 null，此时页面无拖拽能力但不报用户可见错误。（`src/utils/sortOrder.js#L39-L43`）

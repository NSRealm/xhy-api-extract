# `/training/swiper` — 在线培训 > 课程轮播

- **`pageId`**：`training__swiper` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/swiper.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3097-L3104`

## 一、页面概览

「课程轮播」页（/training/swiper）路由名 swiper，位于「在线培训 -> 课程轮播」，用于维护课程模块（moduleType=2）在小程序 / 官网的轮播图。首屏 created 中先同步发起分类接口再发起轮播列表接口（无 await，异步并发完成），mounted 再初始化拖拽排序。核心能力：按上线状态下拉筛选与翻页、新增（图片先经 COS 上传再提交 /admin/banner/create）、编辑、删除、上线/下线，以及通过行首 DraggedSvg 手柄拖拽改写排序（POST /admin/banner/move）。左侧菜单显隐由后端 res.path 重算，但登录后仍可直接 URL 直达，且无 adminPerm 级别限制；6 条接口均需 Bearer Token。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「在线培训 -> 课程轮播」进入 /training/swiper；已登录管理员也可直接以 URL 打开。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/swiper`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（meta 仅含 title「课程轮播」，无 meta.adminPerm，controller 侧 staticHidden=false）
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，因此 hidden = !checkPathExistence(role, '/training', '/training/swiper')——后端菜单返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内：permission.js 第 158 行仅对白名单路径直接 next() 放行，本路由须携带 shId / adminId / Authorization，否则第 160–168 行重定向至 /login
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm、physicalRoutePruningGates 为空），后端菜单路径只影响左侧导航显隐，不做 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部计数文案随筛选联动：online === '' 显示「总数」，online === 1 显示「已上线」，否则显示「已下线」
- 状态列按 scope.row.online 显示「已上线」/「未上线」，未上线时把文字染成 orange
- 操作列三个按钮常驻：编辑、删除（@click.stop）、以及 scope.row.online ? '下线' : '上线' 的单按钮切换
- 轮播图弹窗标题与底部主按钮按 id 切换：:title="id ? '轮播编辑' : '添加轮播'"，v-if="id" 时「确 定」绑 confirmUpdate()，否则绑 _add()
- 弹窗内轮播图预览仅在 slideObj.banner 非空时渲染 el-image（v-if='slideObj.banner'），上传按钮始终可用
- 表格首列（width=30）固定渲染 <DraggedSvg/> 作为拖拽手柄，Sortable 的 handle 选择器即 .draggedSvg

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条后端接口契约：/admin/banner/list、/admin/banner/create、/admin/banner/update、/admin/banner/delete、/admin/banner/online 由 xhy-api 提供，/admin/infoApp/category/categoryList 由 xhy-info-service 提供；全部落在 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路上，逐个接口都要求携带身份令牌；发包时由全局 Axios 封装自动注入 shId / branchId 并追加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先调用 this.newsCategoryList()（未 await），以 shId=this.$getShId()、parentSn=22 请求 GET /admin/infoApp/category/categoryList；res.errno !== 0 时 this.$message.warning(res.errmsg) 后 return，成功则把 res.data 赋给 this.categoryList。（覆盖 `callId`: training__swiper__c001__newsCategoryList）；结果：分类数据落到 this.categoryList；本页模板没有任何分类筛选项消费该数据，属仅赋值未渲染。 （证据：`src/views/onlineTraining/swiper.vue#L151-L154`, `src/views/onlineTraining/swiper.vue#L167-L175`）
2. **[created]** 条件：无条件（紧接 newsCategoryList 同步发起，两者均无 await 阻塞，异步并发完成） → 调用 this.getList()：组装 params = {shId, moduleType: 2, page: this.page, size: this.size, online: this.online}，当 this.online === '' 时 delete params.online（清空筛选不带该参数），并置 tableLoading=true 后请求 GET /admin/banner/list；成功时取 res = res.data 并写 this.list = res.list、this.count = res.total、tableLoading=false。（覆盖 `callId`: training__swiper__c002__bannerList）；结果：表格渲染轮播图缩略图（cosW(100) 过滤器）、轮播标题、创建时间、状态与操作列，分页总数由 res.total 提供。 （证据：`src/views/onlineTraining/swiper.vue#L151-L154`, `src/views/onlineTraining/swiper.vue#L177-L195`）
3. **[mounted]** 条件：无条件 → mounted 调用 initializeSortable() → initDraggableUtil({context: this, apiMethod: updateBannerSort})：在 .el-table__body-wrapper tbody 上创建 Sortable（handle 为 '.draggedSvg'、animation 100），onEnd 时以 {shId, id, sortOrder} 调用 apiMethod 即 POST /admin/banner/move，成功回调默认 context.getList。；结果：列表可按住行首 DraggedSvg 手柄拖拽调整顺序，拖拽结果直接落库；该排序接口未进入本页契约 apiCalls，故不产生 callId。 （证据：`src/views/onlineTraining/swiper.vue#L156-L166`, `src/utils/sortOrder.js#L75-L114`, `src/api/sortOrder.js#L31-L33`）

## 四、用户核心交互流

### 按上线状态筛选轮播（`flow_filter_online`）
- **触发入口**：`请选择（下拉选项：上线 / 下线）` / `@change="changeOnline"`（`src/views/onlineTraining/swiper.vue#L6-L10`）
- **前置条件**：el-select 带 clearable，清空后 this.online 变为 ''，请求不带 online 参数
  1. 条件：无条件（下拉值变化即触发） → changeOnline(value) 先把 this.page 重置为 1，再调用 this.getList() 以新的 online 值重新请求 GET /admin/banner/list（online === '' 时 delete params.online）。（`callId`: training__swiper__c002__bannerList） → 结果：列表按已上线 / 已下线过滤并从第一页开始，顶部计数文案同步切换为「已上线」/「已下线」（清空后回到「总数」）。 （`src/views/onlineTraining/swiper.vue#L202-L205`, `src/views/onlineTraining/swiper.vue#L177-L195`）

### 翻页查看轮播（`flow_pagination`）
- **触发入口**：`底部分页器（layout=total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange"`（`src/views/onlineTraining/swiper.vue#L53-L55`）
- **前置条件**：每页条数由 :page-size="10" 固定，data 中的 size 亦为 10
  1. 条件：仅在点击页码触发 current-change 时 → handleCurrentChange(page)：先 this.page = page，再调用 this.getList() 以该页码请求 GET /admin/banner/list。（`callId`: training__swiper__c002__bannerList） → 结果：加载对应页的轮播数据，list 与 count 整体刷新。 （`src/views/onlineTraining/swiper.vue#L197-L200`）

### 新增轮播（含图片 COS 上传）（`flow_add_banner`）
- **触发入口**：`新增` / `@click="add()"`（`src/views/onlineTraining/swiper.vue#L11`）
- **前置条件**：轮播图为必填：表单 item 带 required 样式，且 _add 入口先用 !this.slideObj.banner 拦截；图片格式只允许 jpg / jpeg / png，大小不超过 10MB
  1. 条件：无条件 → add()：把 this.id 置空（表示新增态）、this.vis = true 打开弹窗，并把 this.slideObj 重置为 {banner: '', title: ''}。 → 结果：弹出标题为「添加轮播」的 el-dialog（close-on-click-modal=false，宽 666px），底部主按钮为「确 定」绑 _add()。 （`src/views/onlineTraining/swiper.vue#L58-L60`, `src/views/onlineTraining/swiper.vue#L225-L232`）
  2. 条件：仅在 beforeUpload 校验通过（file.type 是 image/jpg、image/jpeg、image/png 之一，且 file.size / 1024 / 1024 <= 10）时 → el-upload 以 :http-request="httpRequestCos" 接管上传，调 cosUploadFile(file, 'module', 'banner')，成功回调把返回的 URL 写入 this.slideObj.banner。 → 结果：上传成功后返回的 COS URL 写入 slideObj.banner（调用的是 cosUploadFile(file, 'module', 'banner')，但实现里只把 typeName='module' 随上传凭证请求 requestCosAuth 上送、由服务端生成对象键，第三个参数 'banner' 在本次调用链中未被使用），弹窗内因 slideObj.banner 非空而渲染可放大的 el-image 缩略图；上传失败或校验不通过时 slideObj.banner 保持原值（新增流程下为初始空串）。 （`src/views/onlineTraining/swiper.vue#L76-L81`, `src/views/onlineTraining/swiper.vue#L208-L223`）
  3. 条件：仅在 this.slideObj.banner 非空时（否则提示「请上传轮播图！」并 return，不发请求） → _add()：把 slideObj 与 shId、moduleType: 2 合并后 JSON.stringify，置 loading=true 并调用 POST /admin/banner/create；按 res.errno === 0 决定 $message.success 还是 warning。（`callId`: training__swiper__c003__bannerCreate） → 结果：成功时调用 getList() 刷新列表并关闭弹窗；失败时弹窗保留并展示 res.errmsg；loading 在 setTimeout 1000ms 后复位。 （`src/views/onlineTraining/swiper.vue#L234-L255`）

### 编辑轮播（`flow_edit_banner`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/views/onlineTraining/swiper.vue#L43`）
- **前置条件**：行数据 row 含 id（用于弹窗标题与 update 接口定位）
  1. 条件：无条件 → update(row)：this.id = row.id、this.vis = true，并把 slideObj 回填为 {banner: row.banner, title: row.title}。 → 结果：弹窗标题变为「轮播编辑」，底部主按钮由 v-if="id" 判定为 confirmUpdate()。 （`src/views/onlineTraining/swiper.vue#L257-L264`, `src/views/onlineTraining/swiper.vue#L100-L102`）
  2. 条件：仅在用户改动后点「确 定」（id 非空分支） → confirmUpdate()：把 slideObj 与 shId、moduleType: 2、id 合并后 JSON.stringify，置 loading=true 并调用 POST /admin/banner/update。（`callId`: training__swiper__c004__update） → 结果：errno === 0 时 $message.success(res.errmsg) → getList() 刷新 → 关闭弹窗；否则 warning 提示并保留弹窗；loading 在 setTimeout 1000ms 后复位。 （`src/views/onlineTraining/swiper.vue#L266-L286`）

### 删除轮播（`flow_delete_banner`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/onlineTraining/swiper.vue#L44`）
- **前置条件**：必须在 $confirm('您确定要删除该轮播吗？请谨慎操作！', '提示', {type: 'warning'}) 中点确定
  1. 条件：无条件 → del(row) 先弹出 $confirm 二次确认，确认后组装 {id: row.id} 并调用 POST /admin/banner/delete。（`callId`: training__swiper__c005__bannerDelete） → 结果：errno === 0 时提示成功并 getList() 刷新列表；否则 warning(res.errmsg) 且列表不变。 （`src/views/onlineTraining/swiper.vue#L288-L302`）

### 轮播上线 / 下线（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.online ? "下线" : "上线" }}` / `@click="_online(scope.row)"`（`src/views/onlineTraining/swiper.vue#L45-L47`）
- **前置条件**：必须在 $confirm 中点确定，确认文案随当前状态变为「您确定要下线该轮播吗？」或「您确定要上线该轮播吗？」
  1. 条件：无条件 → _online(row)：先 $confirm 二次确认，通过后组装 {id: row.id, online: row.online ^ 1}（按当前 online 取反）调用 POST /admin/banner/online。（`callId`: training__swiper__c006__bannerOnline） → 结果：errno === 0 时提示成功并 getList() 刷新，按钮文案与状态列随之翻转；失败只 warning 提示。 （`src/views/onlineTraining/swiper.vue#L304-L319`）

### 拖拽调整轮播顺序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄（首列 width=30 的 DraggedSvg）` / `Sortable onEnd → updateBannerSort({shId, id, sortOrder})`（`src/views/onlineTraining/swiper.vue#L16-L18`, `src/utils/sortOrder.js#L75-L114`）
- **前置条件**：表格 tbody 已渲染，否则 initDraggableUtil 打 console.error 并 return null（拖拽不生效）；节流标记 isThrottled 未生效：该标记被 onMove 的 100ms 自动滚动节流与 onEnd 落位后的 3 秒窗口共用，任一生效期内落位都会被 onEnd 首行判为「操作过于频繁」并将列表还原（提示文案固定按 throttleTimeout=3 写「请过3秒再试」）
  1. 条件：仅在 oldIndex !== newIndex（确实换了位置）时 → 取新位置行的 sortOrder 作为目标顺序，调用 apiMethod({shId: this.$getShId(), id: getId(oldItem), sortOrder: newSortOrder})，即 POST /admin/banner/move（src/api/sortOrder.js#updateBannerSort）。 → 结果：errno === 0 时提示成功并回调默认的 context.getList() 重新拉列表；失败时把 list 深拷贝后重置以还原拖拽前顺序，并 warning 提示 errmsg。 （`src/views/onlineTraining/swiper.vue#L161-L166`, `src/utils/sortOrder.js#L93-L118`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__swiper__c001__newsCategoryList` | newsCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/onlineTraining/swiper.vue#L168-L171` |
| `training__swiper__c002__bannerList` | 初始化/加载 | `GET /admin/banner/list` | `51a928fda42b6228c1748e3a1d5d86fb2cd83fd17ee9ad7a373b154d9a0b9892` | - | `src/views/onlineTraining/swiper.vue#L187` |
| `training__swiper__c003__bannerCreate` | 确 定 | `POST /admin/banner/create` | `bec92da57527a0190b2e7de99170e864cff66e5be7cd21e5795cb5949134a8b3` | if (!this.slideObj.banner) return this.$message.warning('请上传轮播图！'); | `src/views/onlineTraining/swiper.vue#L244` |
| `training__swiper__c004__update` | 确 定 | `POST /admin/banner/update` | `3592dc47a387f74da2237bb422c6b590fd61e0daac52e135ede999528ac19021` | - | `src/views/onlineTraining/swiper.vue#L275` |
| `training__swiper__c005__bannerDelete` | 删除 | `POST /admin/banner/delete` | `a6be660428b79ac79f079007463d1da4cdf5e80d6454fa65720d2eef23e6d2a6` | - | `src/views/onlineTraining/swiper.vue#L295` |
| `training__swiper__c006__bannerOnline` | {{ scope.row.online ? "下线" : "上线" }} | `POST /admin/banner/online` | `4528076c7fc482a6856f463f4a32d9c6187adb20c80e03d747e1bbdc821b9b58` | - | `src/views/onlineTraining/swiper.vue#L312` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__swiper__c002__bannerList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/swiper.vue#L191` |
| `training__swiper__c002__bannerList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/swiper.vue#L193` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列固定渲染 DraggedSvg 作为拖拽手柄；Sortable 的 handle 选择器 .draggedSvg 依赖该组件的根类名，是本页拖拽排序的唯一起点。（`src/views/onlineTraining/swiper.vue#L16-L18`, `src/utils/sortOrder.js#L75-L78`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：轮播图不经过后端表单上传，而是在 el-upload 的 :http-request=httpRequestCos 中直接调 cosUploadFile(file, 'module', 'banner')，只把返回的 COS URL 存进 slideObj.banner 后再随 create / update 提交。（`src/views/onlineTraining/swiper.vue#L219-L223`, `src/views/onlineTraining/swiper.vue#L76-L81`）
- **[api_mutation]** `/admin/banner/move（src/api/sortOrder.js#updateBannerSort）`：拖拽结束即向 /admin/banner/move 写入 {shId, id, sortOrder} 改库排序；成功回调 getList，失败回滚前端顺序。该接口未进入本页契约 apiCalls。（`src/api/sortOrder.js#L31-L33`, `src/utils/sortOrder.js#L93-L118`）
- **[api_mutation]** `/admin/banner/create|/admin/banner/update|/admin/banner/delete|/admin/banner/online`：四个写接口分别承担新增、编辑、删除与上下线；请求体均为 JSON.stringify 后的字符串（delete / online 为表单参数 {id} 与 {id, online}），成功后统一以 getList() 重拉列表。（`src/views/onlineTraining/swiper.vue#L234-L255`, `src/views/onlineTraining/swiper.vue#L266-L319`）

- **边界/异常**：上传文件类型不是 image/jpg、image/jpeg、image/png → beforeUpload 提示「只能上传jpg，png格式的图片！」并 return false，阻止本次上传（slideObj.banner 不变）。（`src/views/onlineTraining/swiper.vue#L208-L212`）
- **边界/异常**：COS 上传失败（cosUploadFile reject：文件为空、文件名不合规、不支持 svg/html、图片超 32M、上传失败、获取上传凭证失败等） → httpRequestCos 只给 cosUploadFile 挂了 .then、没有 .catch：失败时回调不执行、slideObj.banner 保持原值，并产生未捕获 Promise rejection（用户看到的错误提示来自 cosUploadFile 内部的 ELEMENT.Message）；该方法还解构了 onSuccess 却从不调用，el-upload 内部的上传成功/失败回调不会被触发（本次 show-file-list=false，文件列表隐藏，无可见影响）。（`src/views/onlineTraining/swiper.vue#L219-L223`, `src/api/cos.js#L41-L47`, `src/api/cos.js#L175-L182`）
- **边界/异常**：上传文件大小 file.size / 1024 / 1024 > 10 → beforeUpload 提示「单张照片不能超过10M！」并 return false，阻止上传。（`src/views/onlineTraining/swiper.vue#L213-L216`）
- **边界/异常**：新增时未上传轮播图（this.slideObj.banner 为空） → 提示「请上传轮播图！」并 return，不组装参数、不调用 /admin/banner/create。（`src/views/onlineTraining/swiper.vue#L235`）
- **边界/异常**：/admin/banner/list 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后提前 return，this.list / this.count 不更新，且 this.tableLoading 不会被复位为 false——表格 loading 遮罩会一直停留在页面上，直到下一次成功的 getList。（`src/views/onlineTraining/swiper.vue#L186-L194`）
- **边界/异常**：删除或上下线的 $confirm 被用户取消 / 关闭 → del 与 _online 只写了 .then，没有 .catch：确认框的 reject 未被消费，界面无任何变化也没有提示（控制台可能出现未处理的 Promise reject）。（`src/views/onlineTraining/swiper.vue#L288-L302`, `src/views/onlineTraining/swiper.vue#L304-L319`）
- **边界/异常**：在分页器上切换每页条数 → el-pagination 只绑定了 @current-change，:page-size 固定为 10 且既没有 :page-sizes 也没有 @size-change，layout 里的 sizes 选择器点了也不会改变查询（size 恒为 10）。（`src/views/onlineTraining/swiper.vue#L53-L55`）
- **边界/异常**：在 onMove 的 100ms 自动滚动节流期或上次落位后的 3 秒节流窗口内再次拖拽排序 → initDraggableUtil 的 onEnd 先判共享节流标记 isThrottled，命中则提示「操作过于频繁，请过3秒再试」并把 list 深拷贝后重置，撤销本次拖拽的视觉位移；isThrottled 同时被 onMove 的 throttle 占用（置位 100ms），因此快速拖拽在 100ms 内落位同样会被拒。（`src/utils/sortOrder.js#L45-L56`, `src/utils/sortOrder.js#L79-L91`）
- **边界/异常**：newsCategoryList 返回成功 → 结果只写进 this.categoryList，模板中没有任何分类筛选控件消费它（data 里的 activeName 同样未被模板使用），属仅赋值未渲染的预留数据。（`src/views/onlineTraining/swiper.vue#L167-L175`, `src/views/onlineTraining/swiper.vue#L146-L147`）
- **边界/异常**：查看脚本导入 → 从 @/api/moduleBanner.js 导入的 bannerMove 在本页脚本中未被任何方法调用（实际拖拽走 src/api/sortOrder.js 的 updateBannerSort），属于未使用的导入。（`src/views/onlineTraining/swiper.vue#L109`, `src/views/onlineTraining/swiper.vue#L116`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序的行为封装在 src/utils/sortOrder.js + sortablejs 内：POST /admin/banner/move 不在本页契约 apiCalls 中，其节流标记 isThrottled（onMove 100ms 自动滚动节流与落位后 3 秒窗口共用）、边缘自动滚动与失败回滚均由工具函数决定，本页只传 context 与 apiMethod。（`src/utils/sortOrder.js#L75-L118`, `src/views/onlineTraining/swiper.vue#L161-L166`）
- **[other]**（`refId=None`）：分类接口 /admin/infoApp/category/categoryList 的返回仅存入 this.categoryList，当前模板无消费点，无法从页面行为上确认其展示用途（疑为后续按分类筛选课程轮播的预留）。（`src/views/onlineTraining/swiper.vue#L167-L175`, `src/views/onlineTraining/swiper.vue#L3-L13`）

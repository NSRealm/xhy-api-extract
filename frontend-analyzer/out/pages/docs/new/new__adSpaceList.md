# `/new/adSpaceList` — 信息发布 > 广告列表

- **`pageId`**：`new__adSpaceList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/adSpace/adSpaceList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L688-L695`

## 一、页面概览

「广告列表」页（/new/adSpaceList，左侧导航「信息发布 -> 广告列表」）维护本协会小程序广告位：顶栏展示已上线数量「广告上线：n/total」与展现方式下拉（水平轮播 / 垂直平铺），表格列出序号（sortOrder）、广告图、广告标题、发布时间与上线状态。菜单显隐由 permission.js 按后端 res.path 动态重算，路由不按菜单路径拦截 URL 直达。首屏 created 中同步并发请求 GET /admin/adSpace/list 与 GET /admin/chamberConfig/minaStyleConfig，mounted 中为表格挂载基于 DraggedSvg 手柄的 Sortable 拖拽排序（落库 /admin/adSpace/move）。行内「编辑」与顶栏「添加广告位」都跳转 new__adSpaceEdit（带/不带 id），「删除」「上线/下线」则通过 adSpaceUpdate 提交 deleted / online。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 广告列表」进入 /new/adSpaceList；编辑完成或取消后由 new__adSpaceEdit 回退到此页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/adSpaceList`） · 静态隐藏：`False`
- 静态路由未声明隐藏（meta 仅含 title「广告列表」，无 meta.hidden、无 meta.adminPerm），也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回 /new/adSpaceList 时显示该菜单，未返回时隐藏；该计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login）
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm，不按后端菜单路径拦截 URL 直达
- 无 proRouter 物理裁剪等注册门槛，已登录用户可直接以 /new/adSpaceList 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶栏统计「广告上线：{{ uplineCount || 0 }}/{{ list.length || 0 }}」由 computed uplineCount = this.list.filter(item => item.online).length || 0 实时算出
- 展现方式 el-select 固定两项：:value="1" 水平轮播、:value="2" 垂直平铺，v-model="adShowType"，@change="updateShowType"
- 表格行首列固定渲染 <DraggedSvg/> 拖拽手柄（class="draggedSvg"、cursor: move），配合 mounted 中 Sortable 的 handle 选择器生效
- 广告图单元格仅在 v-if="scope.row.bannerImg" 时渲染缩略图（:src="scope.row.bannerImg | cosW(100)"），点击触发 lookImg 预览
- 状态列按 scope.row.online 显示「已上线 / 未上线」，未上线行整格 :style 置 color: orange；操作列第三个按钮文案为 {{ scope.row.online ? "下线" : "上线" }}
- 图片预览弹窗 el-dialog 绑定 :visible.sync="lookImgVis"、:before-close="handleClose"、:close-on-click-modal="false"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端路由（GET /admin/adSpace/list、GET /admin/chamberConfig/minaStyleConfig、POST /admin/chamberConfig/updateMinaStyleConfig、POST /admin/adSpace/update），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 自动注入 shId / branchId 与 MD5 签名（sign、signTimeStamp）及 X-CONSOLE-VERSION 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 先调用 getList()：adSpaceList({shId: this.$getShId()}) 请求 /admin/adSpace/list，errno !== 0 时 $message.warning(res.errmsg)，成功则 this.list = res.data || []。与第 2 步的 getStyle() 按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: new__adSpaceList__c001__adSpaceList）；结果：广告位列表就绪，表格与「广告上线：n/total」统计随之渲染。 （证据：`src/views/publish/adSpace/adSpaceList.vue#L96-L99`, `src/views/publish/adSpace/adSpaceList.vue#L112-L119`）
2. **[created]** 条件：无条件（与第 1 步同一 tick 顺序发起，不等待 getList 返回） → 紧接调用 getStyle()：minaStyleConfig({shId: this.$getShId()}) 请求 /admin/chamberConfig/minaStyleConfig，errno !== 0 时仅告警，成功则 this.adShowType = res.adShowType ? Number(res.adShowType) : 1。（覆盖 `callId`: new__adSpaceList__c002__minaStyleConfig）；结果：展现方式下拉回显协会已保存的 adShowType（缺省为 1 水平轮播）。 （证据：`src/views/publish/adSpace/adSpaceList.vue#L121-L129`, `src/api/chamber.js#L191-L192`）
3. **[mounted]** 条件：无条件 → initDraggable() 调用 initDraggableUtil({context: this, apiMethod: updateAdSpaceSort})：在 .el-table__body-wrapper tbody 上创建 Sortable（handle: '.draggedSvg'、animation: 100，并带 onMove 自动滚动与 3 秒节流）；拖拽结束且 oldIndex !== newIndex 时调用 updateAdSpaceSort({shId, id, sortOrder}) 请求 /admin/adSpace/move，成功后回调 context.getList() 重新拉列表。；结果：表格行获得拖拽排序能力，排序变化即持久化并按新顺序刷新列表。 （证据：`src/views/publish/adSpace/adSpaceList.vue#L100-L110`, `src/utils/sortOrder.js#L75-L115`）

## 四、用户核心交互流

### 修改广告展现方式（`flow_update_show_type`）
- **触发入口**：`展现方式下拉（水平轮播 / 垂直平铺）` / `@change="updateShowType"`（`src/views/publish/adSpace/adSpaceList.vue#L6-L9`）
- **前置条件**：el-select 的 v-model="adShowType" 在 change 触发前已先被置为所选值；弹出 `$confirm('确认修改展现方式吗？', '提示', {type: 'warning'})` 并点「确定」
  1. 条件：无条件 → `await this.$confirm('确认修改展现方式吗？', '提示', {type: 'warning'})` 二次确认；取消使 await 抛错，函数中断、不发包。 → 结果：未确认则不写库（但下拉框已先显示新值，刷新页面后由 getStyle 回读真实值）。 （`src/views/publish/adSpace/adSpaceList.vue#L131-L132`）
  2. 条件：仅在二次确认通过后 → 调用 updateMinaStyleConfig({shId: this.$getShId(), adShowType: Number(val)}) 请求 POST /admin/chamberConfig/updateMinaStyleConfig，回调按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg；成功时再调用 this.getStyle() 回读配置。（`callId`: new__adSpaceList__c003__updateMinaStyleConfig） → 结果：协会广告展现方式落库，成功后下拉框以服务端返回值重新对齐。 （`src/views/publish/adSpace/adSpaceList.vue#L134-L136`, `src/api/chamber.js#L195-L197`）

### 新增广告位（`flow_add_ad`）
- **触发入口**：`添加广告位` / `@click="popupDialog_add()"`（`src/views/publish/adSpace/adSpaceList.vue#L12`）
  1. 条件：无条件 → popupDialog_add() 执行 this.$router.push({path: '/new/adSpaceEdit'})，不带 query，进入新增广告态。 → 结果：跳转到「编辑广告」页的新增模式（编辑页 getDetail 因 adId 为空而直接展示空表单）。 （`src/views/publish/adSpace/adSpaceList.vue#L146-L150`）

### 编辑已有广告位（`flow_edit_ad`）
- **触发入口**：`编辑` / `@click="popupDialog_modify(scope.row)"`（`src/views/publish/adSpace/adSpaceList.vue#L47`）
- **前置条件**：该行数据存在（list 由 /admin/adSpace/list 返回）
  1. 条件：无条件 → popupDialog_modify(row) 执行 this.$router.push({path: '/new/adSpaceEdit', query: {id: row.id}})，把当前行 id 作为 query 传入。 → 结果：跳转到「编辑广告」页并携带 id，编辑页据此请求 /admin/adSpace/detail 回填。 （`src/views/publish/adSpace/adSpaceList.vue#L139-L143`）

### 删除广告位（`flow_delete_ad`）
- **触发入口**：`删除` / `@click.stop="popupDialog_delete(scope.row)"`（`src/views/publish/adSpace/adSpaceList.vue#L48-L49`）
- **前置条件**：弹出 `$confirm(`您确定要删除此广告吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`)` 并点「确定」
  1. 条件：无条件 → `await this.$confirm(...)` 二次确认，取消则函数中断、不发包。 → 结果：未确认不产生任何删除动作。 （`src/views/publish/adSpace/adSpaceList.vue#L153`）
  2. 条件：仅在确认后 → 调用 adSpaceUpdate({id: row.id, deleted: 1}) 请求 POST /admin/adSpace/update（json 体），按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: new__adSpaceList__c004__adSpaceUpdate） → 结果：广告位被逻辑删除落库。 （`src/views/publish/adSpace/adSpaceList.vue#L155-L160`）
  3. 条件：仅在 res.errno === 0 时 → 执行 `res.errno === 0 && this.getList()` 重新拉取 /admin/adSpace/list 刷新表格与「广告上线」统计。 → 结果：被删广告从列表消失，统计同步更新。 （`src/views/publish/adSpace/adSpaceList.vue#L161`）

### 上线 / 下线广告位（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.online ? "下线" : "上线" }}` / `@click="popupDialog_offline(scope.row)"`（`src/views/publish/adSpace/adSpaceList.vue#L50-L52`）
- **前置条件**：按钮文案随行状态变化：已上线行显示「下线」，未上线行显示「上线」；弹出 `$confirm(`您确定要${row.online ? '下线' : '上线'}此广告吗？`)` 并点「确定」
  1. 条件：无条件 → `await this.$confirm(...)` 二次确认，取消则中断。 → 结果：未确认不改变上线状态。 （`src/views/publish/adSpace/adSpaceList.vue#L165`）
  2. 条件：仅在确认后 → 调用 adSpaceUpdate({id: row.id, online: row.online ^ 1}) 请求 POST /admin/adSpace/update：online 用按位异或取反（1 变 0、0 变 1），再按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: new__adSpaceList__c005__adSpaceUpdate） → 结果：该广告上线状态在服务端翻转。 （`src/views/publish/adSpace/adSpaceList.vue#L167-L172`）
  3. 条件：仅在 res.errno === 0 时 → 执行 `res.errno === 0 && this.getList()` 重新拉取列表，刷新状态列、「上线/下线」按钮文案与顶栏统计。 → 结果：列表与统计反映新的上线状态。 （`src/views/publish/adSpace/adSpaceList.vue#L173`）

### 查看广告大图（`flow_look_image`）
- **触发入口**：`广告图缩略图（img）` / `@click.stop="lookImg(scope.row.bannerImg)"，渲染条件 v-if="scope.row.bannerImg"`（`src/views/publish/adSpace/adSpaceList.vue#L24-L26`）
- **前置条件**：该行 bannerImg 非空（为空时 img 不渲染、无法点击）
  1. 条件：仅在 src 非空时 → lookImg(src) 首行 `if (!src) return`，随后依次置 this.lookImgVis = true、this.imgSrc = src，打开 650px 宽的 el-dialog 展示原图。 → 结果：弹窗内以原始地址展示整张广告图。 （`src/views/publish/adSpace/adSpaceList.vue#L58-L61`, `src/views/publish/adSpace/adSpaceList.vue#L181-L185`）
  2. 条件：关闭弹窗时 → handleClose() 先清空 this.imgSrc 再置 this.lookImgVis = false（弹窗同时禁止点击遮罩关闭）。 → 结果：预览状态被清理，可继续查看其它行图片。 （`src/views/publish/adSpace/adSpaceList.vue#L176-L179`）

### 拖拽调整广告排序（`flow_drag_sort`）
- **触发入口**：`表格行首拖拽手柄（DraggedSvg）` / `Sortable handle: '.draggedSvg'（mounted 中 initDraggable 绑定 onEnd）`（`src/views/publish/adSpace/adSpaceList.vue#L16-L20`, `src/utils/sortOrder.js#L75-L77`）
- **前置条件**：mounted 中 initDraggableUtil 已成功在 .el-table__body-wrapper tbody 上创建 Sortable（元素不存在时仅 console.error 并返回 null）；未处于 3 秒节流窗口内
  1. 条件：无条件 → 拖动结束后 onEnd 先判断节流：isThrottled 为真时提示「操作过于频繁，请过3秒再试」，并把 context.list 复制、清空、$nextTick 后回填以还原顺序，直接 return；随后 `if (oldIndex === newIndex) return` 忽略原地拖动。 → 结果：频繁拖动或拖回原位都不产生写请求，列表顺序被还原。 （`src/utils/sortOrder.js#L82-L94`）
  2. 条件：仅在 oldIndex !== newIndex 时 → 调用 apiMethod({shId: context.$getShId(), id: oldItem.id, sortOrder: newItem.sortOrder})，即 updateAdSpaceSort → POST /admin/adSpace/move；回调先按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg，errno !== 0 时把本地 list 复制-清空-回填以回滚顺序，成功（errno === 0）则执行 callback()（默认 context.getList）刷新列表。 → 结果：新的排序值持久化，列表按服务端数据重新排序。 （`src/utils/sortOrder.js#L93-L117`, `src/views/publish/adSpace/adSpaceList.vue#L105-L110`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__adSpaceList__c001__adSpaceList` | 初始化/加载 | `GET /admin/adSpace/list` | `534786af04d4b9645e11ec4df12d611a9a0247260a64da8609deb682b1097603` | - | `src/views/publish/adSpace/adSpaceList.vue#L113-L115` |
| `new__adSpaceList__c002__minaStyleConfig` | getStyle | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/publish/adSpace/adSpaceList.vue#L122-L124` |
| `new__adSpaceList__c003__updateMinaStyleConfig` | el-select | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/publish/adSpace/adSpaceList.vue#L134` |
| `new__adSpaceList__c004__adSpaceUpdate` | 删除 | `POST /admin/adSpace/update` | `5cac8cb46e67743433f67bb5895cfb3d1b3466c3c18bcbb4b4c3dac1f1b25cec` | - | `src/views/publish/adSpace/adSpaceList.vue#L155-L158` |
| `new__adSpaceList__c005__adSpaceUpdate` | {{ scope.row.online ? "下线" : "上线" }} | `POST /admin/adSpace/update` | `5cac8cb46e67743433f67bb5895cfb3d1b3466c3c18bcbb4b4c3dac1f1b25cec` | - | `src/views/publish/adSpace/adSpaceList.vue#L167-L170` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__adSpaceList__c002__minaStyleConfig` | `data.adShowType` | `adShowType` | 是 | - | `src/views/publish/adSpace/adSpaceList.vue#L127` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__adSpaceEdit`（参数：id，`src/views/publish/adSpace/adSpaceList.vue#L140-L143`）
  - `push` → `new__adSpaceEdit`（参数：无，`src/views/publish/adSpace/adSpaceList.vue#L147-L149`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格第一列固定渲染拖拽手柄组件 DraggedSvg（6 个圆点 SVG + class="draggedSvg" + cursor: move），作为 Sortable 的 handle 唯一可拖拽区域，组件本身无接口调用。（`src/views/publish/adSpace/adSpaceList.vue#L18-L20`, `src/components/column/DraggedSvg.vue#L1-L19`）
- **[api_mutation]** `src/api/sortOrder.js#updateAdSpaceSort (/admin/adSpace/move)`：拖拽结束写入排序：updateAdSpaceSort({shId, id, sortOrder}) → POST /admin/adSpace/move，成功后回读 /admin/adSpace/list；该写接口由 utils/sortOrder.js 统一发起，不在页面 apiCalls 清单内。（`src/views/publish/adSpace/adSpaceList.vue#L105-L110`, `src/utils/sortOrder.js#L93-L117`, `src/api/sortOrder.js#L15-L17`）
- **[route_navigation]** `new__adSpaceEdit`：「编辑」与「添加广告位」都以 this.$router.push 打开编辑广告页 /new/adSpaceEdit：编辑带 query.id=row.id，新增不带参数；本页不直接改写广告内容。（`src/views/publish/adSpace/adSpaceList.vue#L139-L150`）

- **边界/异常**：用户在「确认修改展现方式吗？」或删除 / 上线下线的二次确认弹窗点取消 → updateShowType、popupDialog_delete、popupDialog_offline 的 await this.$confirm 抛错即中断，对应写请求都不发起；updateShowType 的 el-select v-model 已先更新为所选值，界面显示新值而服务端未变更，刷新页面后由 getStyle 回读真实配置；三处 await 均无 try/catch 承接，reject 冒泡为未捕获的 Promise rejection（控制台报错）。（`src/views/publish/adSpace/adSpaceList.vue#L6`, `src/views/publish/adSpace/adSpaceList.vue#L131-L137`, `src/views/publish/adSpace/adSpaceList.vue#L153`, `src/views/publish/adSpace/adSpaceList.vue#L165`）
- **边界/异常**：首屏加载时 /admin/adSpace/list 或 /admin/chamberConfig/minaStyleConfig 返回 errno !== 0 → 分别只执行 $message.warning(res.errmsg)：getList 不赋值 this.list（首屏仍为空数组，由删除 / 上下线触发的刷新失败则保留上一次数据），adShowType 保持默认 1；首屏表格为空并显示「广告上线：0/0」。（`src/views/publish/adSpace/adSpaceList.vue#L116-L117`, `src/views/publish/adSpace/adSpaceList.vue#L125-L127`）
- **边界/异常**：列表数据为空（list.length === 0） → computed uplineCount 返回 0，顶栏显示「广告上线：0/0」，表格无行、无操作按钮可点。（`src/views/publish/adSpace/adSpaceList.vue#L5`, `src/views/publish/adSpace/adSpaceList.vue#L89-L94`）
- **边界/异常**：某行 bannerImg 为空 → 广告图单元格因 v-if="scope.row.bannerImg" 不渲染 img，用户无法点开大图预览，但该行仍可编辑/删除/上下线。（`src/views/publish/adSpace/adSpaceList.vue#L22-L28`）
- **边界/异常**：删除或上下线请求返回 errno !== 0 → 仅提示 res.errmsg，不执行 getList() 刷新（刷新受 `res.errno === 0 && this.getList()` 保护），列表保持原状。（`src/views/publish/adSpace/adSpaceList.vue#L160-L161`, `src/views/publish/adSpace/adSpaceList.vue#L172-L173`）
- **边界/异常**：3 秒内重复拖拽排序（initDraggableUtil 默认 enableThrottle=true） → onEnd 提示「操作过于频繁，请过3秒再试」并复制-清空-回填 context.list 以还原顺序，本次拖动不发请求。（`src/utils/sortOrder.js#L82-L91`）
- **边界/异常**：页面 DOM 中不存在 .el-table__body-wrapper tbody（例如表格尚未渲染） → initDraggableUtil 仅 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，拖拽排序功能静默失效、不抛异常，其余功能正常。（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：已导入的 adSpaceMove（src/api/adSpace.js#adSpaceMove） → 本页 import 了但从未调用，属未绑定死代码/无入口；排序写库实际走 updateAdSpaceSort，二者最终都是 POST /admin/adSpace/move。（`src/views/publish/adSpace/adSpaceList.vue#L68`, `src/api/adSpace.js#L15-L17`）
- **边界/异常**：lookImg 收到的 src 为空 → 方法首行 `if (!src) return`，不打开预览弹窗、不改动 lookImgVis。（`src/views/publish/adSpace/adSpaceList.vue#L181-L182`）
- **边界/异常**：网络 / HTTP 层失败（全局 axios 响应拦截器统一弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject） → adSpaceList / minaStyleConfig 只有 .then 无 .catch，updateShowType、popupDialog_delete、popupDialog_offline 的 await 也无 try/catch：reject 后业务回调与后续语句（errno 提示、`res.errno === 0 && this.getList()` 刷新）都不执行，并冒泡为未捕获的 Promise rejection；拖拽排序的 .catch 仅 console.error('排序操作失败:', err)，不提示、不回滚本地顺序。（`src/views/publish/adSpace/adSpaceList.vue#L112-L119`, `src/views/publish/adSpace/adSpaceList.vue#L131-L137`, `src/views/publish/adSpace/adSpaceList.vue#L155-L161`, `src/views/publish/adSpace/adSpaceList.vue#L167-L173`, `src/utils/sortOrder.js#L115-L117`, `src/plugins/axios.js#L189-L194`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序依赖运行时真实渲染的 el-table tbody 与 sortablejs：若表格在 mounted 时尚未生成 .el-table__body-wrapper tbody，仅打印 console.error 且不建立 Sortable 实例；此外 onEnd 里的 sortOrder 取自目标行已有的 newItem.sortOrder，其取值语义依赖后端 /admin/adSpace/list 返回的 sortOrder 序列。（`src/utils/sortOrder.js#L39-L43`, `src/utils/sortOrder.js#L93-L103`）

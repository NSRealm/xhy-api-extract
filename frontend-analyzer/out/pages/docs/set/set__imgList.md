# `/set/imgList` — 设置管理 > 常用图片

- **`pageId`**：`set__imgList` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/imgList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3784-L3792`

## 一、页面概览

「常用图片」页（/set/imgList）位于「设置管理 -> 常用图片」，是协会素材库中图片备注与「常用图片」标记的维护页。左侧菜单显隐由后端 res.path 动态重算（静态路由虽声明 hidden: true，但运行时会被覆盖），本路由不在登录白名单内、需登录后访问，且无 meta.adminPerm 级别限制，登录用户可通过地址栏直达。页面在 created 中以默认「常用」分组（commonlyUsed: 1）请求 /admin/CosInfo/getFileListByShId 加载分页列表，提供分组切换、备注关键字防抖搜索、批量或单行「加入常用 / 移除」、行内编辑备注等操作，列表主体与跨页勾选由共享组件 xhy-table 承载；加入/移除/改备注分别调用 /admin/CosInfo/addCommonlyUsedList、/admin/CosInfo/removeCommonlyUsedList、/admin/CosInfo/updateRemark。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 常用图片」进入 /set/imgList（后端菜单返回该路径时菜单项才显示）；console-main/console/src 内未发现其他页面主动跳转该路由的入口，实际入口为菜单点击或已登录用户地址栏直达。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/imgList`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true，但运行时 permission.js 第 42–44 行会对未配置 meta.adminPerm 的子路由按后端返回的 res.path 重算并覆盖该静态值：child.meta.hidden = !checkPathExistence(role, '/set', '/set/imgList')
- 因此后端菜单返回 /set/imgList 时左侧「常用图片」显示，未返回时隐藏；父级 /set 的 meta.hidden 由子级是否有可见项汇总得出（permission.js 第 45–49 行）
- 本路由未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，显隐完全由后端菜单路径决定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login'})
- 登录后由 loadChamberRoutes 依据后端 res.path 计算菜单隐藏并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；后端菜单路径仅用于左侧菜单显隐，不参与 URL 直达判定
- 本路由无 meta.adminPerm，非超管身份也可通过地址栏直接访问

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「常用 / 所有」为 el-radio-group 绑定 v-model="commonlyUsed"，默认值 1（常用），切换即触发 @change="search"
- 批量区（xhy-table 的 #batch 具名插槽）本身受组件计算属性 showBatch = selectedRows.length && $slots.batch && $slots.batch.length 控制，必须先勾选至少一行（含 reserve-selection 跨页保留的勾选）才会渲染；渲染后再按分组显隐：v-if="commonlyUsed === 0" 显示「加入常用」、v-if="commonlyUsed === 1" 显示「移除」
- 行内操作列按行数据显隐：v-if="!scope.row.commonlyUsed" 显示「加入常用」，v-if="scope.row.commonlyUsed" 显示「移除」
- 时间列标题与取值随分组切换：commonlyUsed === 1 时标题「加入时间」取 joinCommTime，否则标题「最后修改时间」取 lastModified
- xhy-table 绑定 :loading="tableLoading"（初始 true）与 :data="list"，行勾选经 @selection-change="handleSelectionChange" 收集到 multipleSelection；分页器 :current-page.sync="page"、:page-size.sync="size"、:page-sizes="pageSizeArrayMixin"（由 main.js 第 63 行 Vue.mixin 全局注册的 src/common/mixins/commonMixins.js 提供，值为 [10, 20, 50, 100]），@size-change="search"、@current-change="getList"
- 缩略图与小图地址用 cosW 处理（src/common/mixin.js 同时通过 filters.cosW 与 methods.cosW 两份同逻辑实现混入本页）：url 为空或非字符串返回空串；含 shanghuiyi.com 或 data:image/png 时原样返回；否则先 replaceCDN 归一化域名，再按「已有 ? 时用 | 否则用 ?」追加 imageView2/2/w/{宽度}|imageMogr2/auto-orient 缩放参数（模板中 :src 用过滤器写法 url | cosW(100)，:preview-src-list 用方法调用 cosW(scope.row.url, 600)）
- 图片列 el-image 依赖 :preview-src-list="[cosW(scope.row.url, 600)]" 提供内置点击放大预览，其外层 div 的 @click.stop="() => {}" 为空实现，仅阻止事件冒泡

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（/admin/CosInfo/getFileListByShId、/admin/CosInfo/addCommonlyUsedList、/admin/CosInfo/removeCommonlyUsedList、/admin/CosInfo/updateRemark），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数，并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 this.getList()：先把 tableLoading 置 true，再按 {page: this.page, size: this.size, shId: this.$getShId(), remark: this.remark || '', commonlyUsed: this.commonlyUsed} 发起 getFileListByShId 请求。初始状态 page=1、size=10、commonlyUsed=1、remark=''，即首屏默认落在「常用」分组第一页。（覆盖 `callId`: set__imgList__c001__getFileListByShId）；结果：res.errno === 0 时把 res.data.list 写入 this.list、res.data.total 写入 this.total 并复位 tableLoading，xhy-table 渲染图片/备注/时间/操作列；errno !== 0 时 return this.$message.warning(res.errmsg)（失败分支未复位 tableLoading；errno 为 401/556 时全局拦截器另触发会话过期处理）。 （证据：`src/views/set/imgList.vue#L123-L125`, `src/views/set/imgList.vue#L137-L153`, `src/api/cosInfo.js#L8-L10`）

## 四、用户核心交互流

### 切换「常用 / 所有」图片分组（`flow_switch_group`）
- **触发入口**：`常用 / 所有（el-radio-button）` / `@change="search"`（`src/views/set/imgList.vue#L5-L8`）
  1. 条件：无条件 → search() 先将 this.page 重置为 1，再调用 getList()，以新的 commonlyUsed 值重新请求列表（同一次 getList 调用，见 lifecycleInit 第 1 步对应的 src/views/set/imgList.vue#L137-L153）。 → 结果：列表按新分组重新拉取、分页回到第 1 页；时间列标题与取值同步切换；若表格已有勾选使 xhy-table 的 showBatch 为真、批量区可见，其按钮随 commonlyUsed 切换为「加入常用」或「移除」（无勾选时批量区不渲染）。 （`src/views/set/imgList.vue#L5-L8`, `src/views/set/imgList.vue#L132-L135`）

### 按备注关键字搜索图片（`flow_search_remark`）
- **触发入口**：`请输入备注搜索（el-input）` / `@input="searchIpt"（debounce 包装 search）`（`src/views/set/imgList.vue#L12-L13`）
  1. 条件：无条件 → 输入备注触发防抖函数 searchIpt（debounce(function () { this.search() })），停抖后执行 search()：page 置 1 并携带 this.remark || '' 作为 remark 参数重新请求 /admin/CosInfo/getFileListByShId。 → 结果：列表按备注关键字过滤后重新渲染，分页回到第 1 页；clearable 清空输入框同样触发一次防抖搜索。 （`src/views/set/imgList.vue#L12-L13`, `src/views/set/imgList.vue#L128-L135`）

### 把图片加入常用图片（`flow_add_commonly`）
- **触发入口**：`加入常用（批量区 span / 行内 el-button）` / `@click="add()" 与 @click.stop="add(scope.row)"`（`src/views/set/imgList.vue#L22`, `src/views/set/imgList.vue#L62-L63`）
- **前置条件**：批量入口（「加入常用」span）位于 xhy-table 的 #batch 具名插槽内，仅当 xhy-table 的 showBatch = selectedRows.length && $slots.batch && $slots.batch.length 为真（表格已勾选至少一行）且 commonlyUsed === 0（「所有」分组）时才渲染；行内入口仅在 !scope.row.commonlyUsed 时渲染；因此 add() 开头的 if (!this.multipleSelection.length) return this.$message.warning('请先选择图片！') 在正常 UI 路径下不可达（批量区无勾选不显示、行内入口已传入 row），仅作防御性兜底
  1. 条件：无条件 → add(row) 先确定 ids：传入 row 时取 row.id；否则校验 this.multipleSelection.length，为空则 $message.warning('请先选择图片！') 并 return，非空则 map(item => item.id).join(',')。随后 await this.$confirm('确定加入到常用图片中吗？', '提示', {type: 'warning'}) 做二次确认。 → 结果：用户确认后进入下一步请求；点击「取消」时 $confirm 返回 reject，add 为 async 且未捕获异常，后续接口不发起。 （`src/views/set/imgList.vue#L159-L168`）
  2. 条件：仅在二次确认通过后 → 调用 addCommonlyUsedList({shId: this.$getShId(), ids}) 请求 /admin/CosInfo/addCommonlyUsedList。（`callId`: set__imgList__c002__addCommonlyUsedList） → 结果：按 res.errno === 0 选择 success / warning 提示 res.errmsg；成功时 this.$refs.Table?.clearSelection() 清空勾选并调用 getList() 刷新列表，失败则不再刷新。 （`src/views/set/imgList.vue#L170-L175`）

### 把图片移出常用图片（`flow_remove_commonly`）
- **触发入口**：`移除（批量区 span / 行内 el-button）` / `@click="remove()" 与 @click.stop="remove(scope.row)"`（`src/views/set/imgList.vue#L23`, `src/views/set/imgList.vue#L64-L65`）
- **前置条件**：批量入口（「移除」span）同样位于 xhy-table 的 #batch 具名插槽内，仅当 showBatch 为真（表格已勾选至少一行）且 commonlyUsed === 1（「常用」分组）时才渲染；行内入口仅在 scope.row.commonlyUsed 为真时渲染；因此 remove() 中同款 if (!this.multipleSelection.length) return this.$message.warning('请先选择图片！') 在正常 UI 路径下同样不可达，仅作防御性兜底
  1. 条件：无条件 → remove(row) 以与 add 相同的方式确定 ids（传入 row 取 row.id，否则取 multipleSelection 的 id 逗号串），再 await this.$confirm('确定从常用图片中移除吗？', '提示', {type: 'warning'}) 二次确认。 → 结果：确认后进入下一步请求；取消时后续接口不发起。 （`src/views/set/imgList.vue#L178-L187`）
  2. 条件：仅在二次确认通过后 → 调用 removeCommonlyUsedList({shId: this.$getShId(), ids}) 请求 /admin/CosInfo/removeCommonlyUsedList。（`callId`: set__imgList__c003__removeCommonlyUsedList） → 结果：按 res.errno === 0 提示 success / warning；成功时清空表格勾选并 getList() 刷新，失败则不刷新。 （`src/views/set/imgList.vue#L189-L194`）

### 编辑图片备注（`flow_edit_remark`）
- **触发入口**：`备注列铅笔按钮 / 弹窗「确定」` / `@click.stop="updateRemark(scope.row)" 打开弹窗，@click="confirmRemark" 提交`（`src/views/set/imgList.vue#L47-L49`, `src/views/set/imgList.vue#L87`）
- **前置条件**：铅笔按钮只出现在「备注」列（el-table-column label="备注"）的行内模板中；confirmRemark 在 this.currentRow.id 为空时直接 return，不发起请求
  1. 条件：无条件 → updateRemark(row) 记录 this.currentRow = row、this.remarkEdit = row.remark || ''，并置 remarkVis = true 打开「编辑备注」弹窗（textarea，maxlength=50，:close-on-click-modal="false"）。 → 结果：弹窗回显该行当前备注，等待用户修改。 （`src/views/set/imgList.vue#L78-L90`, `src/views/set/imgList.vue#L197-L201`）
  2. 条件：仅在 this.currentRow.id 存在时 → confirmRemark() 组装 {id: this.currentRow.id, remark: this.remarkEdit || ''} 并 JSON.stringify 后调用从 @/api/cosInfo 导入的 updateRemark 函数（与同名页面方法 methods.updateRemark 不同，后者只负责打开编辑弹窗；这里传入的是 JSON 字符串），即 POST /admin/CosInfo/updateRemark。（`callId`: set__imgList__c004__updateRemark） → 结果：按 res.errno === 0 提示 success / warning；成功时 remarkVis = false 关闭弹窗并 getList() 刷新列表备注，失败则弹窗保持打开、列表不刷新。 （`src/views/set/imgList.vue#L94-L98`, `src/views/set/imgList.vue#L203-L215`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__imgList__c001__getFileListByShId` | 初始化/加载 | `GET /admin/CosInfo/getFileListByShId` | `6ae2e07ac8985be035b97f8a43f654acb5f6f5f157fa84e2ae6e41363e0f1ef6` | - | `src/views/set/imgList.vue#L146` |
| `set__imgList__c002__addCommonlyUsedList` | 加入常用 | `GET /admin/CosInfo/addCommonlyUsedList` | `de46bd2c68954905e477090d935e651aaea5d97e052ca0ccc96b8f37dede28ce` | - | `src/views/set/imgList.vue#L170` |
| `set__imgList__c003__removeCommonlyUsedList` | 移除 | `GET /admin/CosInfo/removeCommonlyUsedList` | `2a7832ca09466662add4f6933a613cd0f6892b7e0a88dd109173bcd9a75ce995` | - | `src/views/set/imgList.vue#L189` |
| `set__imgList__c004__updateRemark` | 确定 | `POST /admin/CosInfo/updateRemark` | `62685d107c41300bea222d23c94478cb8e4d8aa4afa4cc5454fcc5ab7ed35c7f` | if (!this.currentRow.id) return; | `src/views/set/imgList.vue#L209` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__imgList__c001__getFileListByShId` | `data.list` | `list` | 是 | - | `src/views/set/imgList.vue#L149` |
| `set__imgList__c001__getFileListByShId` | `data.total` | `total` | 是 | - | `src/views/set/imgList.vue#L151` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体挂载共享组件 xhy-table（src/components/xhyTable/xhyTable.vue），页面通过 #batch 与 #column 插槽注入批量按钮、勾选列（reserve-selection 跨页保留）以及序号/图片/备注/时间/操作列，并以 :loading 控制加载态。（`src/views/set/imgList.vue#L18-L69`）

- **边界/异常**：/admin/CosInfo/getFileListByShId 返回 errno !== 0 → 先 return this.$message.warning(res.errmsg)，tableLoading 在失败分支未复位，表格停留在加载态；若 errno 为 401/556，全局 axios 响应拦截器还会先触发会话过期处理（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login），页面这条 warning 仍会执行。（`src/views/set/imgList.vue#L145-L152`, `src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L172-L175`）
- **边界/异常**：批量「加入常用」或「移除」时 multipleSelection 为空（防御性分支：未勾选时 xhy-table 的 showBatch 为假，#batch 批量区本身不渲染，正常点击路径下没有该入口） → add() / remove() 首行判断 if (!this.multipleSelection.length) return this.$message.warning('请先选择图片！') 直接拦截，不弹二次确认、不发起接口。（`src/views/set/imgList.vue#L164`, `src/views/set/imgList.vue#L183`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
- **边界/异常**：加入常用 / 移除的 $confirm 弹窗被取消 → await this.$confirm 抛出的 reject 未被捕获（add / remove 无 try/catch），后续 addCommonlyUsedList / removeCommonlyUsedList 不发起，控制台出现未处理的 Promise 拒绝。（`src/views/set/imgList.vue#L168-L170`, `src/views/set/imgList.vue#L187-L189`）
- **边界/异常**：四个接口的请求层失败（网络错误或非 401/556 的 HTTP 异常） → 各调用点只挂 .then、没有 .catch：业务提示不出现，getList 的 tableLoading 同样停在 true；未处理的 Promise 拒绝抛到控制台，用户只能看到 axios 响应拦截器的全局错误提示「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/set/imgList.vue#L146-L152`, `src/views/set/imgList.vue#L170-L175`, `src/views/set/imgList.vue#L189-L194`, `src/views/set/imgList.vue#L209-L214`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：编辑备注弹窗在 this.currentRow.id 为空时点击「确定」 → confirmRemark 直接 return，不发起 POST /admin/CosInfo/updateRemark，弹窗仍保持打开。（`src/views/set/imgList.vue#L203-L204`）
- **边界/异常**：编辑备注弹窗点击「取消」 → remarkVis = false 关闭弹窗，本次输入的 remarkEdit 被丢弃，不发起任何请求。（`src/views/set/imgList.vue#L88`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：表格渲染、勾选（reserve-selection 跨页保留）与 #batch / #column 插槽的组装逻辑位于共享组件 xhy-table（src/components/xhyTable/xhyTable.vue）内部，本页切片未展开其实现；该组件在本页不发起任何后端调用（契约 apiCallCount=0）。（`src/views/set/imgList.vue#L18-L69`）
- **[other]**（`refId=None`）：行内图片的大图预览由 Element el-image 的 preview-src-list 内置能力实现（预览地址经 cosW(scope.row.url, 600) 计算），预览层的翻页/缩放交互不在本页源码内，故不登记为独立交互流。（`src/views/set/imgList.vue#L36-L39`）

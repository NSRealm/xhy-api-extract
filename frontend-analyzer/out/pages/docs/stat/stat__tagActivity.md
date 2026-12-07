# `/stat/tagActivity` — 统计报表 > 活动统计

- **`pageId`**：`stat__tagActivity` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/stat/tagActivity.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4061-L4068`

## 一、页面概览

「活动统计」页（/stat/tagActivity）位于「统计报表 -> 活动统计」，是上游「活动标签统计」页（/stat/statActivity）点击某个活动标签后的明细页：先按 URL query tagId 在 /admin/activityTag/list 的标签列表中定位标签名，再按标签名分页查询 /admin/stat/activityStat 展示活动报名与签到明细（checkStatus === 1 显示「已签到」，否则「未签到」）。左侧菜单显隐由后端 res.path 动态重算，但不影响已登录管理员通过 URL 直达，也无 meta.adminPerm 级别限制。页面提供「导出」（/admin/stat/activityStatExport 返回地址后 window.location.href 跳转下载）与「返回」（$router.push 回 /stat/statActivity，即 stat__statActivity 页）两项操作，并支持分页与每页条数切换；无共享组件、无全局抽屉。

## 二、四层权限与入口约束

- **访问入口**：由上游「活动标签统计」页（/stat/statActivity）点击某个活动标签的统计入口，携带 tagId 跳转进入；该路由本身也挂在左侧导航「统计报表 -> 活动统计」（父路由 /stat，component: Home）下，已登录管理员可直接访问。
- **URL 参数**：tagId=活动标签 ID（来自 this.$route.query.tagId，用于在 /admin/activityTag/list 返回的标签数组中定位 tagName）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/tagActivity`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 的 /stat 父路由下（path 'tagActivity'、meta.title「活动统计」），未设置静态隐藏（staticHidden: false）、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏覆盖名单内
- 左侧导航菜单显隐由 permission.js 的 getAddRoute 在 ChamberDetail 返回后重算 child.meta.hidden：第 42–44 行未配置 adminPerm 时取 !checkPathExistence(role, '/stat', '/stat/tagActivity')，即后端返回的菜单里存在该路径时左侧菜单显示、未返回时隐藏；该计算只决定菜单展示，不改动路由注册与 URL 直达能力

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 登录白名单数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，缺少 shId / adminId / Authorization 时 beforeEach 统一重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 标题栏「活动标签：{{ tagName }}」常显，tagName 未能从标签列表解析到时显示为空白
- 「签到状态」列按 scope.row.checkStatus === 1 渲染「已签到」，v-else 渲染「未签到」（即 0 / 2 / null 等一切非 1 值都落到「未签到」）
- 表格绑定 v-loading="tableLoading"：fetchActivityData 进入时置 true，finally 中置 false；列表列为活动标题、开始/结束时间、地址、标签、报名时间、签到状态、用户名、手机号、公司名称、单位职务共 11 列
- 分页器 layout="total, sizes, prev, pager, next"、page-sizes [10, 20, 30, 40]、:current-page.sync="pageNum"、:total="total"（Number(response.data.total)），@size-change="handleSizeChange"、@current-change="fetchActivityData"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口（/admin/activityTag/list、/admin/stat/activityStat、/admin/stat/activityStatExport），均处于 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 登录态校验之下；全局 Axios 拦截器统一注入 Authorization 头、公共参数 shId / branchId 与 MD5 请求签名（sign + signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（await 串行第一段） → async created 中先 await this.fetchTagName()：以 { shId: this.$getShId(), type: 1 } 请求 /admin/activityTag/list（activityTagList），随后执行 response.data.find(tag => tag.id === this.$route.query.tagId) 在标签数组中按 URL query 精确匹配，命中时把 tag.tagName 赋给 this.tagName。（覆盖 `callId`: stat__tagActivity__c001__activityTagList）；结果：解析出当前活动标签名并显示在标题栏；find 未命中时 tag 为 undefined，`if (tag)` 不成立，tagName 保持初始空字符串；请求异常被 try/catch 捕获，仅 console.error('获取活动标签失败:', error)，不阻断后续步骤。 （证据：`src/views/stat/tagActivity.vue#L58-L60`, `src/views/stat/tagActivity.vue#L66-L79`）
2. **[created]** 条件：仅在 await this.fetchTagName() 完成后（有 await 阻塞，串行串接） → await this.fetchActivityData()：先置 tableLoading = true，再以 { shId, tagName: this.tagName, pageNum: this.pageNum（默认 1）, pageSize: this.pageSize（默认 10）} 请求 /admin/stat/activityStat（activityStat），成功后 this.activities = response.data.list、this.total = Number(response.data.total)。（覆盖 `callId`: stat__tagActivity__c002__activityStat）；结果：渲染活动明细表（11 列）与分页总条数；finally 中 tableLoading = false 关闭加载态；异常时仅 console.error('获取活动数据失败:', error)，列表保持原值。 （证据：`src/views/stat/tagActivity.vue#L58-L61`, `src/views/stat/tagActivity.vue#L80-L97`）

## 四、用户核心交互流

### 导出当前活动标签的活动统计明细（`flow_export_activity_stat`）
- **触发入口**：`导出` / `@click="clickExport"`（`src/views/stat/tagActivity.vue#L7`）
- **前置条件**：tagName 由首屏 fetchTagName 解析；未解析到时为空字符串，导出仍会携带空 tagName 提交；页面无二次确认，点击即进入导出流程
  1. 条件：无条件 → clickExport() 组装 { shId: this.$getShId(), tagName: this.tagName }，先弹出 duration: 0 的常驻 $notify（title「提示」、message「文件正在导出中.....」、type 'success'），再请求 /admin/stat/activityStatExport（activityStatExport）。（`callId`: stat__tagActivity__c003__activityStatExport） → 结果：请求期间常驻通知不会自动消失，用户看到「文件正在导出中.....」。 （`src/views/stat/tagActivity.vue#L98-L110`）
  2. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg) 并 return，不再执行后续跳转。 → 结果：弹出后端错误信息，页面停留在当前列表，不触发下载。 （`src/views/stat/tagActivity.vue#L111-L114`）
  3. 条件：仅在 res.errno === 0 时 → window.location.href = res.data，直接把浏览器当前位置指向导出文件地址。 → 结果：浏览器跳转到该地址完成下载（当前窗口被导航）。 （`src/views/stat/tagActivity.vue#L115`）
  4. 条件：无条件（finally，无论成功或抛错） → this.$notify.close(nowNotify.$root.id, callback)，回调内 setTimeout(..., 0) 后 instance.dom.remove() 移除通知 DOM；若请求抛错则 catch 分支先 console.error('导出活动数据失败:', error) 再 $message.error('导出失败')。 → 结果：常驻通知被清理，页面不会残留「文件正在导出中.....」提示。 （`src/views/stat/tagActivity.vue#L116-L125`）

### 返回上游「活动标签统计」页（`flow_back_to_tag_stat`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/stat/tagActivity.vue#L8`）
  1. 条件：无条件 → goBack() 执行 this.$router.push({ path: '/stat/statActivity' })，跳回上游「活动标签统计」页（stat__statActivity）。 → 结果：离开本页进入活动标签统计列表页；注意此处是 push 而非 go(-1)，会新增一条历史记录。 （`src/views/stat/tagActivity.vue#L63-L65`）

### 分页与每页条数切换加载活动统计（`flow_paging_activity_stat`）
- **触发入口**：`分页器（每页条数下拉 / 页码）` / `@size-change="handleSizeChange"、@current-change="fetchActivityData"`（`src/views/stat/tagActivity.vue#L29-L39`）
- **前置条件**：page-sizes 为 [10, 20, 30, 40]，当前 pageSize 默认 10、pageNum 默认 1；total 来自首屏 /admin/stat/activityStat 的 Number(response.data.total)
  1. 条件：仅在切换每页条数（size-change）时 → handleSizeChange(size) 把 this.pageSize = size、this.pageNum 重置为 1，再调用 this.fetchActivityData() 重新请求 /admin/stat/activityStat。（`callId`: stat__tagActivity__c002__activityStat） → 结果：以新页长从第 1 页重新拉取列表，表格替换为新一页数据。 （`src/views/stat/tagActivity.vue#L36`, `src/views/stat/tagActivity.vue#L127-L131`）
  2. 条件：仅在切换页码（current-change）时 → 分页器以 :current-page.sync="pageNum" 先同步页码，再由 @current-change="fetchActivityData" 直接以新 pageNum 请求 /admin/stat/activityStat。（`callId`: stat__tagActivity__c002__activityStat） → 结果：表格切换到目标页数据，tableLoading 在请求前后由 true 复位为 false。 （`src/views/stat/tagActivity.vue#L34-L37`, `src/views/stat/tagActivity.vue#L80-L96`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__tagActivity__c001__activityTagList` | fetchTagName | `GET /admin/activityTag/list` | `71d32ec50b451a1dcbfca52ba2cf0741a8d0d153d656ceb10e02875cf708062b` | - | `src/views/stat/tagActivity.vue#L68-L71` |
| `stat__tagActivity__c002__activityStat` | fetchActivityData | `GET /admin/stat/activityStat` | `a8b8ca9333ea3f3ac2e11dc93045291b7540f5bb20fa3235c9fc4ba58855bc41` | - | `src/views/stat/tagActivity.vue#L89` |
| `stat__tagActivity__c003__activityStatExport` | 导出 | `GET /admin/stat/activityStatExport` | `1fd14e84f4aed198831a771538bea1410eac7d0603dbd327cd7882c4b42e1cec` | - | `src/views/stat/tagActivity.vue#L110` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `stat__tagActivity__c002__activityStat` | `data.list` | `list` | 是 | - | `src/views/stat/tagActivity.vue#L90` |
| `stat__tagActivity__c002__activityStat` | `data.total` | `total` | 是 | - | `src/views/stat/tagActivity.vue#L91` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `stat__statActivity`（参数：无，`src/views/stat/tagActivity.vue#L64`）

## 七、副作用与异常边界

- **[external_link]** `res.data（/admin/stat/activityStatExport 返回的导出文件地址）`：导出成功（res.errno === 0）后直接赋值 window.location.href = res.data，浏览器离开当前页去访问该地址完成文件下载。（`src/views/stat/tagActivity.vue#L115`）
- **[route_navigation]** `stat__statActivity（/stat/statActivity）`：点击「返回」执行 this.$router.push({ path: '/stat/statActivity' }) 回到上游活动标签统计页。（`src/views/stat/tagActivity.vue#L63-L65`）

- **边界/异常**：URL 未携带 tagId，或返回的标签数组中不存在与之严格相等的 id → response.data.find(tag => tag.id === this.$route.query.tagId) 返回 undefined，`if (tag)` 不成立，this.tagName 保持空字符串；标题栏显示「活动标签：」空白，后续 fetchActivityData 以空 tagName 查询 /admin/stat/activityStat。（`src/views/stat/tagActivity.vue#L72-L75`, `src/views/stat/tagActivity.vue#L83-L89`）
- **边界/异常**：URL query tagId 为字符串，而后端返回的标签 id 为数字类型 → 严格相等 `tag.id === this.$route.query.tagId` 不成立（源码未做 Number/String 归一化），标签名解析失败、tagName 为空；URL query 值在地址栏中恒为字符串，只有后端返回的 id 同为字符串时该匹配才成立，上游传数字 id 也无法避免该归一化。（`src/views/stat/tagActivity.vue#L72`）
- **边界/异常**：/admin/activityTag/list 请求异常 → catch 仅 console.error('获取活动标签失败:', error)，既无用户提示也不中断流程，created 中后续 await fetchActivityData() 仍会执行（按空 tagName 查询）。（`src/views/stat/tagActivity.vue#L76-L79`, `src/views/stat/tagActivity.vue#L58-L60`）
- **边界/异常**：/admin/stat/activityStat 请求异常 → catch 仅 console.error('获取活动数据失败:', error)，activities / total 不更新（保留上一次分页数据或初始空数组），finally 仍把 tableLoading 置回 false。（`src/views/stat/tagActivity.vue#L92-L96`）
- **边界/异常**：导出接口返回 errno !== 0 或抛错 → errno !== 0 时 $message.warning(res.errmsg)；抛错时 $message.error('导出失败')；两种情况都不执行 window.location.href 跳转，且 finally 始终关闭常驻通知。（`src/views/stat/tagActivity.vue#L111-L125`）
- **边界/异常**：签到状态字段取非 1 的其它值（0、2、null 等） → 模板只有 `v-if="scope.row.checkStatus === 1"` 与 `v-else` 两态，所有非 1 值统一显示「未签到」，页面不区分「未签到 / 已取消」等更细状态。（`src/views/stat/tagActivity.vue#L18-L23`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：导出落盘方式完全依赖 /admin/stat/activityStatExport 返回的 res.data 是否为可直接访问的下载地址（代码只做 window.location.href = res.data）；若后端仍为异步生成任务，该赋值只会打开占位页，需运行时确认。（`src/views/stat/tagActivity.vue#L110-L115`）
- **[other]**（`refId=None`）：页面为纯展示 + 导出的单表结构，除 created 两个串行请求、导出、返回、分页外没有其它写操作或隐藏交互；表格列字段（title / activityStartTime / registrationTime / companyJob 等）直接取后端返回，未见前端二次转换。（`src/views/stat/tagActivity.vue#L11-L28`, `src/views/stat/tagActivity.vue#L88-L91`）

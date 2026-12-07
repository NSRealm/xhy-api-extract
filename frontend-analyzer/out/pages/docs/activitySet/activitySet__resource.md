# `/activitySet/resource` — 活动管理 > 资源列表

- **`pageId`**：`activitySet__resource` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/banquet/resource.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2015-L2023`

## 一、页面概览

该页面为「活动管理 / 资源列表」管理页（`/activitySet/resource`），静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，路由守卫 `beforeEach` 仅要求已登录态且不按 `res.path` 拦截 URL 直达。首屏读取 `query.id` 与 `query.title`，并行拉取活动资源列表（`GET /admin/banquet/resourceList`）与可选活动环节（`GET /admin/activity/needChosenAgenda`），支持切换资源的组间/组内可见性（`POST /admin/banquet/updateResource`）、通过共享地图弹窗 `map-dialog` 定位选点更新经纬度（`POST /admin/banquet/updateResource`）、新增或编辑资源（含远端检索引导文章 `GET /admin/infoApp/article/getDistinctList` 与按 ID 回显文章 `GET /admin/infoApp/article/getListByIds`）、跳转资源排座分配页（`/activitySet/activityBanquet`）以及返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 资源列表」（`/activitySet/resource`），静态配置 `meta.hidden: true`，通常由活动列表操作入口携带 `query.id` 与 `query.title` 跳转进入。
- **URL 参数**：`query.id`：目标活动 ID（写入 `activityId`），用于查询资源列表、活动环节以及新建/编辑资源提交。；`query.title`：目标活动名称（写入 `activityName`），展示在页面左上角，并在跳转分配资源页时通过 `...this.$route.query` 透传。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/resource`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/resource` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 新增/编辑弹窗标题根据 `row.id ? '编辑' : '添加'` 动态切换；「选择活动环节」下拉固定包含「默认(全员报名)」（`:value="-1"`）及后端返回的 `agendaList` 选项。
- 表格「组间可见」「组内可见」两列使用受控 `<el-switch :value="!!row.groupVisible">` / `<el-switch :value="!!row.groupInsideVisible">`，由外层 `<span @click.stop>` 拦截点击先弹出二次确认框，确认且接口成功后才更新状态。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 处前端调用点全部命中后端契约（对应 6 条去重后端路由，属跨 2 个后端服务：`xhy-api`（4 条）、`xhy-info-service`（2 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `$route.query` 提取 `id` 与 `title` 分别赋值给 `activityId` 和 `activityName`，调用 `getList()` 传入 `shId` 与 `activityId` 请求 `resourceList` 拉取该活动的资源分配列表。（覆盖 `callId`: activitySet__resource__c001__resourceList）；结果：若 `res.errno === 0`，更新表格 `list`；失败时提示警告。 （证据：`src/views/activity/activityList/banquet/resource.vue#L112-L130`）
2. **[created]** 条件：无条件 → 同步调用 `getNeedChosenAgenda()` 传入 `activityId` 请求 `needChosenAgenda` 获取可供资源绑定的活动环节列表，并在模板底部挂载共享地图选点弹窗 `map-dialog`（`comp__components__mapDialog__mapSelect`）。（覆盖 `callId`: activitySet__resource__c002__needChosenAgenda）；结果：填充弹窗内可选活动环节 `agendaList`，就绪地图选点弹窗组件。 （证据：`src/views/activity/activityList/banquet/resource.vue#L68`, `src/views/activity/activityList/banquet/resource.vue#L118`, `src/views/activity/activityList/banquet/resource.vue#L132-L139`）

## 四、用户核心交互流

### 切换资源的组间可见或组内可见状态（`toggle_resource_visibility`）
- **触发入口**：`组间可见开关 / 组内可见开关` / `@click.stop="hasGroupVisible(row, $index)" / @click.stop="hasGroupInsideVisible(row, $index)"`（`src/views/activity/activityList/banquet/resource.vue#L15-L28`）
- **前置条件**：需通过 `$confirm` 二次确认开启或关闭对应可见性。
  1. 条件：用户确认切换操作后 → `toggleVisibility` 构造 `{ id: row.id, [propName]: !row[propName] }`（`propName` 为 `groupVisible` 或 `groupInsideVisible`）并调用 `updateResource` 提交变更。（`callId`: activitySet__resource__c003__updateResource, activitySet__resource__c008__updateResource） → 结果：展示返回消息；若 `res.errno === 0`，使用 `this.$set(this.list, index, ...)` 原地更新该行开关状态。 （`src/views/activity/activityList/banquet/resource.vue#L141-L165`）

### 通过地图选点弹窗更新资源定位经纬度（`set_resource_map_location`）
- **触发入口**：`定位选点 / 地图选点确认` / `@click="setAdress(scope.row)" / @confirm="confirm"`（`src/views/activity/activityList/banquet/resource.vue#L33`, `src/views/activity/activityList/banquet/resource.vue#L68`）
- **前置条件**：目标行必须存在 `row.id`。
  1. 条件：点击「定位选点」且 `row.id` 存在时 → `setAdress(row)` 将 `row.id`、`latitude`（默认 `0`）、`longitude`（默认 `0`）写入 `dialogObj` 并置 `dialogObj.mapVis = true` 打开共享地图弹窗 `map-dialog`。 → 结果：弹出地图选点界面并定位至原坐标。 （`src/views/activity/activityList/banquet/resource.vue#L68`, `src/views/activity/activityList/banquet/resource.vue#L167-L173`）
  2. 条件：在 `map-dialog` 确认选点触发 `@confirm` 时 → `confirm(val)` 携带 `latitude`、`longitude` 与 `id: dialogObj.id` 调用 `updateResource` 保存定位坐标。（`callId`: activitySet__resource__c004__updateResource） → 结果：弹出结果消息；若 `res.errno === 0`，关闭地图弹窗（`mapVis = false`）。 （`src/views/activity/activityList/banquet/resource.vue#L175-L189`）
  3. 条件：仅在 `updateResource` 返回 `res.errno === 0` 时 → 调用 `getList()` 刷新资源列表。（`callId`: activitySet__resource__c001__resourceList） → 结果：列表同步更新最新定位经纬度。 （`src/views/activity/activityList/banquet/resource.vue#L184-L187`）

### 弹窗添加或编辑活动资源（含引导文章搜索与回显）（`add_or_edit_resource`）
- **触发入口**：`添加资源 / 编辑 / 资源引导链接远程搜索 / 确 定` / `@click="edit()" / @click="edit(scope.row)" / :remote-method="querySearchAsync" / @click="submit()"`（`src/views/activity/activityList/banquet/resource.vue#L6`, `src/views/activity/activityList/banquet/resource.vue#L31`, `src/views/activity/activityList/banquet/resource.vue#L39-L66`）
- **前置条件**：点击「编辑」且原记录已绑定 `row.resourceLink` 时会自动回显对应文章标题；远程搜索引导文章需输入非空白关键词。
  1. 条件：点击「编辑」且 `row.resourceLink` 存在时 → `edit(row)` 回填 `id`、`resourceName`、`agendaId`（`'0'` 转为 `-1`）与 `resourceLink`，并调用 `getArticleListByIds()` 传入 `shId` 与 `ids: row.resourceLink` 请求 `articleListByIds` 回显关联文章选项。（`callId`: activitySet__resource__c006__articleListByIds） → 结果：将返回文章的 `id` 转为 `Number` 后填充 `articleList`，使下拉框正确显示已选文章标题。 （`src/views/activity/activityList/banquet/resource.vue#L191-L207`, `src/views/activity/activityList/banquet/resource.vue#L227-L241`）
  2. 条件：在弹窗「资源引导链接」下拉框输入非空文章标题关键词时 → `querySearchAsync(queryString)` 清空旧列表，传入 `shId`、`page=1`、`limit=100`、`title: queryString` 与 `publishStatus=1` 调用 `getDistinctList` 远程搜索已发布文章。（`callId`: activitySet__resource__c005__getDistinctList） → 结果：更新 `articleList` 候选列表供管理员选择绑定引导文章。 （`src/views/activity/activityList/banquet/resource.vue#L54-L60`, `src/views/activity/activityList/banquet/resource.vue#L209-L225`）
  3. 条件：点击弹窗「确 定」（带 `v-prevent-re-click`）提交保存时 → `submit()` 组装参数（空 `resourceLink` 转为 `0`，`agendaId === -1` 转为 `'0'`），根据 `params.id` 是否存在动态调用 `updateResource`（编辑）或 `createResource`（新增）。（`callId`: activitySet__resource__c007__createResource） → 结果：弹出操作结果提示；成功时关闭弹窗（`vis = false`）。 （`src/views/activity/activityList/banquet/resource.vue#L243-L260`）
  4. 条件：仅在新增或编辑提交返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新资源表格。（`callId`: activitySet__resource__c001__resourceList） → 结果：列表同步展示新建或更新后的资源记录。 （`src/views/activity/activityList/banquet/resource.vue#L255-L258`）

### 跳转资源排座分配页或返回上一页（`navigate_allocation_or_return`）
- **触发入口**：`分配资源 / 返回` / `@click="goAllocation(scope.row)" / @click="returnBark"`（`src/views/activity/activityList/banquet/resource.vue#L7`, `src/views/activity/activityList/banquet/resource.vue#L32`）
- **前置条件**：无特殊前置条件。
  1. 条件：点击「分配资源」或「返回」按钮时 → 点击「分配资源」执行 `goAllocation(row)` 跳转至 `/activitySet/activityBanquet`（透传当前 `$route.query` 并追加 `resourceId: row.id`、`resourceName: row.resourceName`、`unallocatedSeat: row.unallocatedSeat`）；点击「返回」执行 `returnBark()` 关闭当前页签并 `$router.go(-1)`。 → 结果：进入具体资源的宴会/席位分配页，或退回上游活动列表页。 （`src/views/activity/activityList/banquet/resource.vue#L262-L277`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__resource__c001__resourceList` | 初始化/加载 | `GET /admin/banquet/resourceList` | `7609d6db009183592c6af6aa929ab46b37b8b5378ff414a6333d2ee5cac7bffd` | - | `src/views/activity/activityList/banquet/resource.vue#L123-L126` |
| `activitySet__resource__c002__needChosenAgenda` | getNeedChosenAgenda | `GET /admin/activity/needChosenAgenda` | `cd0931a2fb8a652142d88593c5ce68ef0f009752b1ffe1ee78115e6cc77db5c0` | - | `src/views/activity/activityList/banquet/resource.vue#L133-L135` |
| `activitySet__resource__c003__updateResource` | toggleVisibility | `POST /admin/banquet/updateResource` | `becaf324caa9808cbf4fbe2ce37260463125654f1f1c3466ca164ba7bd7580a3` | - | `src/views/activity/activityList/banquet/resource.vue#L148` |
| `activitySet__resource__c004__updateResource` | map-dialog | `POST /admin/banquet/updateResource` | `becaf324caa9808cbf4fbe2ce37260463125654f1f1c3466ca164ba7bd7580a3` | - | `src/views/activity/activityList/banquet/resource.vue#L182` |
| `activitySet__resource__c005__getDistinctList` | querySearchAsync | `GET /admin/infoApp/article/getDistinctList` | `d6410cee7076e153a9237b6abc277ab8d98f29a982df2b87e642a148bab02c19` | if (!queryString.trim()) return; | `src/views/activity/activityList/banquet/resource.vue#L221` |
| `activitySet__resource__c006__articleListByIds` | getArticleListByIds | `GET /admin/infoApp/article/getListByIds` | `65b2107502a2113cac4bec97e7b6242581a4db2dbfd860cfb47358f634fbdf5f` | if(!this.row.resourceLink) return | `src/views/activity/activityList/banquet/resource.vue#L229` |
| `activitySet__resource__c007__createResource` | 确 定 | `POST /admin/banquet/createResource` | `7e43d9156d327022366c5e58c2ce21d5c6fd422366f2eb41007aad10de2df268` | else of if (params.id) | `src/views/activity/activityList/banquet/resource.vue#L253` |
| `activitySet__resource__c008__updateResource` | 确 定 | `POST /admin/banquet/updateResource` | `becaf324caa9808cbf4fbe2ce37260463125654f1f1c3466ca164ba7bd7580a3` | if (params.id) | `src/views/activity/activityList/banquet/resource.vue#L253` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__resource__c005__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/resource.vue#L223` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__mapDialog__mapSelect`（`src/components/mapDialog/mapSelect.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `activitySet__activityBanquet`（参数：resourceId, resourceName, unallocatedSeat，`src/views/activity/activityList/banquet/resource.vue#L263-L271`）
  - `go` → `-1`（参数：无，`src/views/activity/activityList/banquet/resource.vue#L276`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/banquet/updateResource`：切换组间/组内可见性、地图选点确认或编辑资源弹窗保存时更新资源属性。（`src/views/activity/activityList/banquet/resource.vue#L148`, `src/views/activity/activityList/banquet/resource.vue#L182`, `src/views/activity/activityList/banquet/resource.vue#L252-L253`）
- **[api_mutation]** `src/api/banquet.js#createResource`：添加资源弹窗确认时创建新的活动资源分配项。（`src/views/activity/activityList/banquet/resource.vue#L252-L253`）
- **[shared_component_open]** `comp__components__mapDialog__mapSelect`：点击行操作「定位选点」后打开地图选点弹窗。（`src/views/activity/activityList/banquet/resource.vue#L68`, `src/views/activity/activityList/banquet/resource.vue#L167-L173`）
- **[route_navigation]** `activitySet__activityBanquet`：点击行操作「分配资源」跳转至 `/activitySet/activityBanquet`，传入 `resourceId`、`resourceName` 与 `unallocatedSeat` 及原路由 query。（`src/views/activity/activityList/banquet/resource.vue#L262-L272`）

- **边界/异常**：资源新增/编辑弹窗提交前未做前端必填校验 → `submit()` 未校验 `row.resourceName` 是否为空，空名称将直接发往后端由接口返回 `errmsg` 提示。（`src/views/activity/activityList/banquet/resource.vue#L243-L260`）
- **边界/异常**：远程搜索文章仅输入空白字符、定位选点行缺少 `row.id` 或回显文章缺少 `row.resourceLink` → `querySearchAsync`、`setAdress`、`getArticleListByIds` 均提前 `return` 不发起请求或弹窗。（`src/views/activity/activityList/banquet/resource.vue#L168`, `src/views/activity/activityList/banquet/resource.vue#L211`, `src/views/activity/activityList/banquet/resource.vue#L228`）
- **边界/异常**：切换可见性确认弹窗中点击取消 → `await this.$confirm(...)` 位于 `try` 块之外，取消操作不会触发 `updateResource`（但可能在控制台产生未捕获 Promise 拒绝）。（`src/views/activity/activityList/banquet/resource.vue#L145-L156`）

## 八、待核实项与不确定性

- 无显式不确定项。

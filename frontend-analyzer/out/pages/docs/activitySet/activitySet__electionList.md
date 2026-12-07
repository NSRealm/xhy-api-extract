# `/activitySet/electionList` — 活动管理 > 差额选举

- **`pageId`**：`activitySet__electionList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/election/electionList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2311-L2318`

## 一、页面概览

该页面为「活动管理 / 差额选举」列表管理页（`/activitySet/electionList`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且无超管级别拦截。首屏自动调用 `GET /admin/election/list` 分页展示差额选举列表（复用共享表格组件 `comp__components__xhyTable__xhyTable`），支持新建/编辑选举跳转（`/activitySet/electionEdit`）、查看选举结果跳转（`/activitySet/electionRes`），以及行内发送选举通知（`GET /admin/election/sendMessage`）、复制选举（`POST /admin/election/copy`）和删除选举（`POST /admin/election/delete`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 差额选举」（`/activitySet/electionList`），当后端返回菜单路径包含 `/activitySet/electionList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/electionList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/electionList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「选举二维码」列在 `v-if="scope.row.qrCode"` 时渲染支持预览放大的 `<el-image>`（经 `cosW(100)` 过滤），否则显示 `—`。
- 「状态」列按客户端当前时间与起止时间比较结果动态渲染：`!isExpiration(scope.row.startTime)` 显示橙色「待选举」，否则 `!isExpiration(scope.row.endTime)` 显示绿色「进行中」，其余显示灰色「已结束」。
- 行内消息通知图标按钮及操作列「编辑 / 结果 / 复制 / 删除」与顶部「添加选举」按钮均无额外 `v-perm` 或状态隐藏门禁。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getList()`，携带 `page=1`、`size=10`、`shId` 请求 `electionList` 拉取差额选举分页数据，并渲染到共享表格组件 `xhy-table`。（覆盖 `callId`: activitySet__electionList__c001__electionList）；结果：当 `res.errno === 0` 时更新表格 `list` 与总条数 `count`；非 0 时弹出 warning 提示。 （证据：`src/views/activity/election/electionList.vue#L9-L61`, `src/views/activity/election/electionList.vue#L92-L94`, `src/views/activity/election/electionList.vue#L102-L113`）

## 四、用户核心交互流

### 分页浏览差额选举列表（`paginate_election_list`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/election/electionList.vue#L63-L66`）
- **前置条件**：页面已加载分页器，且通过 `:current-page.sync="page"` 与 `:page-size.sync="size"` 双向同步分页参数。
  1. 条件：切换页码（`handleCurrentChange`）或切换每页条数（`handleSizeChange`，会重置 `page = 1`）时 → 重新调用 `getList()` 发起 `electionList` 分页查询。（`callId`: activitySet__electionList__c001__electionList） → 结果：刷新表格列表 `list` 与总数 `count`。 （`src/views/activity/election/electionList.vue#L102-L113`, `src/views/activity/election/electionList.vue#L178-L187`）

### 新增或编辑差额选举（`navigate_add_or_edit_election`）
- **触发入口**：`添加选举 / 编辑` / `@click="add()" / @click.stop="update(scope.row)"`（`src/views/activity/election/electionList.vue#L5`, `src/views/activity/election/electionList.vue#L53`）
- **前置条件**：无额外按钮权限门禁。
  1. 条件：点击「添加选举」不带参数跳转；点击行内「编辑」携带 `query: { id: row.id }` 跳转 → 调用 `this.$router.push` 跳转至 `/activitySet/electionEdit`。 → 结果：进入差额选举新增或编辑页面。 （`src/views/activity/election/electionList.vue#L163-L176`）

### 查看差额选举结果（`navigate_to_election_result`）
- **触发入口**：`结果` / `@click.stop="electionRes(scope.row)"`（`src/views/activity/election/electionList.vue#L54`）
- **前置条件**：无额外按钮权限门禁。
  1. 条件：点击行内「结果」按钮时 → 调用 `this.$router.push` 跳转至 `/activitySet/electionRes`，携带 `id: row.id` 与 `title: row.title`。 → 结果：进入对应选举的统计结果页。 （`src/views/activity/election/electionList.vue#L153-L161`）

### 向投票人发送选举通知（`send_election_notification`）
- **触发入口**：`通知图标按钮（状态列消息图标）` / `@click.stop="sendMsg(scope.row)"`（`src/views/activity/election/electionList.vue#L44-L46`）
- **前置条件**：需通过 `$confirm('确定要发送选举通知给投票人吗？')` 二次确认。
  1. 条件：用户在确认弹窗点击确定后 → 调用 `sendElection` 携带 `shId` 与 `electionId: row.id` 触发选举通知发送。（`callId`: activitySet__electionList__c004__sendElection） → 结果：按 `res.errno === 0` 展示成功或警告提示。 （`src/views/activity/election/electionList.vue#L189-L193`）

### 复制差额选举（`copy_election`）
- **触发入口**：`复制` / `@click.stop="copyElection(scope.row)"`（`src/views/activity/election/electionList.vue#L55`）
- **前置条件**：需通过 `$confirm('您确定要复制选举【...】吗？')` 二次确认。
  1. 条件：用户确认复制后 → 开启全屏 loading（「复制中……」），调用 `electionCopy({ electionId: row.id })` 提交复制请求。（`callId`: activitySet__electionList__c002__electionCopy） → 结果：关闭 loading 并展示成功或警告提示；发生异常时在 `catch` 中关闭 loading。 （`src/views/activity/election/electionList.vue#L115-L137`）
  2. 条件：仅在 `electionCopy` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新选举列表。（`callId`: activitySet__electionList__c001__electionList） → 结果：列表刷新显示复制出的新选举记录。 （`src/views/activity/election/electionList.vue#L131-L133`）

### 删除差额选举（`delete_election`）
- **触发入口**：`删除` / `@click.stop="delElection(scope.row)"`（`src/views/activity/election/electionList.vue#L56`）
- **前置条件**：需通过 `$confirm('确认删除此条选举吗？')` 二次确认。
  1. 条件：用户确认删除后 → 调用 `electionDelete({ electionId: row.id })` 执行删除。（`callId`: activitySet__electionList__c003__electionDelete） → 结果：按 `res.errno === 0` 展示成功或警告提示。 （`src/views/activity/election/electionList.vue#L139-L145`）
  2. 条件：仅在 `electionDelete` 返回 `res.errno === 0` 时 → 通过 `delUpdatePage` 修正删除末页唯一记录后的页码，再调用 `getList()` 刷新列表。（`callId`: activitySet__electionList__c001__electionList） → 结果：列表同步移除已删除选举并更新分页。 （`src/views/activity/election/electionList.vue#L146-L149`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__electionList__c001__electionList` | 初始化/加载 | `GET /admin/election/list` | `97556b092a36a5a020d7cfcc8b2c3f779a67ef6e863c811688314fe77215a22c` | - | `src/views/activity/election/electionList.vue#L103-L107` |
| `activitySet__electionList__c002__electionCopy` | 复制 | `POST /admin/election/copy` | `768af74f36b5cc52986a5f34f417d61e891eca816a593735f846e8d4d916befc` | - | `src/views/activity/election/electionList.vue#L127` |
| `activitySet__electionList__c003__electionDelete` | 删除 | `POST /admin/election/delete` | `e1c7eed99bda8015407890c3ea265dffcfa22f36a4787837c57ef10b70187c31` | - | `src/views/activity/election/electionList.vue#L143` |
| `activitySet__electionList__c004__sendElection` | el-button | `GET /admin/election/sendMessage` | `5e3759f939d7aba7ad01350bd757f5133f80cef2faa6caa3ce5f78215e88b5a3` | - | `src/views/activity/election/electionList.vue#L191` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__electionList__c001__electionList` | `data.list` | `list` | 是 | - | `src/views/activity/election/electionList.vue#L110` |
| `activitySet__electionList__c001__electionList` | `data.count` | `count` | 是 | - | `src/views/activity/election/electionList.vue#L111` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `activitySet__electionRes`（参数：id, title，`src/views/activity/election/electionList.vue#L154-L160`）
  - `push` → `activitySet__electionEdit`（参数：id，`src/views/activity/election/electionList.vue#L164-L169`）
  - `push` → `activitySet__electionEdit`（参数：无，`src/views/activity/election/electionList.vue#L173-L175`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体使用共享表格组件 `xhy-table` 渲染差额选举列表。（`src/views/activity/election/electionList.vue#L9-L61`）
- **[route_navigation]** `activitySet__electionEdit`：点击「添加选举」或「编辑」跳转至 `/activitySet/electionEdit`（编辑时携带 `query.id`）。（`src/views/activity/election/electionList.vue#L163-L176`）
- **[route_navigation]** `activitySet__electionRes`：点击「结果」跳转至 `/activitySet/electionRes`，携带 `id` 与 `title`。（`src/views/activity/election/electionList.vue#L153-L161`）
- **[api_mutation]** `POST /admin/election/copy`：复制指定差额选举记录。（`src/views/activity/election/electionList.vue#L127`）
- **[api_mutation]** `POST /admin/election/delete`：删除指定差额选举记录。（`src/views/activity/election/electionList.vue#L143`）
- **[api_mutation]** `GET /admin/election/sendMessage`：向投票人下发差额选举通知消息。（`src/views/activity/election/electionList.vue#L191`）

- **边界/异常**：`handleCurrentChange(val)` 中误将页码赋值给未声明的 `this.pager` 而非 `this.page` → 因模板 `<el-pagination :current-page.sync="page">` 已通过 `.sync` 更新 `this.page`，翻页请求仍能携带新页码，但 `this.pager = val` 为冗余笔误赋值。（`src/views/activity/election/electionList.vue#L63`, `src/views/activity/election/electionList.vue#L178-L181`）
- **边界/异常**：在复制、删除或发送通知的 `$confirm` 弹窗点击取消 → `await this.$confirm(...)` 抛出 rejection，流程中止且不发起后端请求（未显式 catch，控制台可能出现未捕获 cancel rejection）。（`src/views/activity/election/electionList.vue#L116-L118`, `src/views/activity/election/electionList.vue#L140-L142`, `src/views/activity/election/electionList.vue#L190`）

## 八、待核实项与不确定性

- 无显式不确定项。

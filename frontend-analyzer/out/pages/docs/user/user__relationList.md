# `/user/relationList` — 会员管理 > 会员关系

- **`pageId`**：`user__relationList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/relation/relationList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1368-L1375`

## 一、页面概览

该页面为「会员管理 / 会员关系」管理页（`/user/relationList`），左侧菜单显隐受后端 `res.path` 动态控制，路由直达仅要求已登录态且不按后端菜单路径拦截。首屏并行拉取会员关系绑定分页列表（`GET /admin/relation/user/relations`）与关系类型定义列表（`GET /admin/relation/list`），支持通过共享会员选择器组件 `chose-member-user`（`comp__components__util__choseMemberUser`）新建 A/B 双方会员关系（`POST /admin/relation/user/create`）、删除会员关系（`POST /admin/relation/user/delete`），以及在「设置关系」弹窗中新增/编辑/逻辑删除关系定义与双方称谓（`POST /admin/relation/update` 与 `relationCreate`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员关系」（`/user/relationList`），当后端返回的菜单路径包含 `/user/relationList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/relationList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/relationList` 动态控制左侧导航菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 主表格「A方姓名」「B方姓名」列仅在 `v-if="scope.row.r1Name"` / `v-if="scope.row.r2Name"` 非空时在姓名后追加括号称谓。
- 「添加关系」弹窗中 A 方与 B 方的 `<chose-member-user>` 会员选择器均受 `:disabled="!relationUser.relationId"` 控制（必须先选定关系类型才可搜索选择会员）；右侧称谓预览分别受 `v-if="relationUserShow(1)"` 与 `v-if="relationUserShow(2)"` 控制。
- 「设置关系」内的子编辑弹窗标题按 `relation.id ? '编辑' : '添加'` 动态切换；「添加关系」与「添加/编辑关系定义」弹窗的「确 定」按钮均附带 `v-preventReClick` 防重复提交指令。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（对应 6 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getList()`，携带 `query`（`keyword=''`、`page=1`、`size=10`、`total=0`）与 `shId` 调用 `relationUserList` 拉取会员关系绑定分页列表。（覆盖 `callId`: user__relationList__c001__relationUserList）；结果：接口返回 `errno === 0` 时更新主表格 `list` 与总数量 `query.total`；否则弹出 `res.errmsg` 警告。 （证据：`src/views/member/relation/relationList.vue#L194-L197`, `src/views/member/relation/relationList.vue#L216-L227`）
2. **[created]** 条件：无条件 → 并行执行 `getRelationList()`，携带 `rQuery`（`page=1`、`size=100000000`）与 `shId` 调用 `relationList` 拉取全部关系类型定义列表。（覆盖 `callId`: user__relationList__c004__relationList）；结果：更新 `relationList` 与 `rQuery.total`，用于「添加关系」弹窗下拉选项与「设置关系」弹窗表格展示。 （证据：`src/views/member/relation/relationList.vue#L194-L197`, `src/views/member/relation/relationList.vue#L282-L297`）

## 四、用户核心交互流

### 调整分页条数或翻页浏览会员关系列表（`paginate_member_relations`）
- **触发入口**：`底部分页器` / `@current-change="getList" / @size-change="_search"`（`src/views/member/relation/relationList.vue#L44-L48`）
  1. 条件：调整每页条数时先将 `query.page` 重置为 1；翻页时按新页码请求 → 调用 `getList()` 请求 `relationUserList` 获取对应页码的会员关系记录。（`callId`: user__relationList__c001__relationUserList） → 结果：刷新表格数据 `list` 与总条数 `query.total`。 （`src/views/member/relation/relationList.vue#L216-L232`）

### 新增两位会员之间的关系绑定（`create_member_relation_binding`）
- **触发入口**：`添加关系 -> 选择关系/A方/B方 -> 确 定` / `@click="addRelationUser()" / @change="v => handleChange(v, 1|2)" / @click="saveRelationUser"`（`src/views/member/relation/relationList.vue#L9-L11`, `src/views/member/relation/relationList.vue#L50-L80`）
- **前置条件**：必须先选择关系定义 `relationUser.relationId`，随后才可启用 A 方与 B 方的 `chose-member-user` 组件搜索并选择会员。；A 方（`r1`）与 B 方（`r2`）均不能为空且不能为同一会员。
  1. 条件：点击「添加关系」并依次选择关系与 A/B 双方会员时 → 重置 `relationUser` 并打开弹窗 `addUserVis = true`；通过共享组件 `chose-member-user`（`comp__components__util__choseMemberUser`）按姓名/手机号搜索并回填 `r1`、`r2`（若双方相同则提示「A方和B方不能是同一对象！」并调用组件 `reset()`）。 → 结果：完成关系类型及 A/B 双方 `userId` 选择。 （`src/views/member/relation/relationList.vue#L59-L73`, `src/views/member/relation/relationList.vue#L206-L213`, `src/views/member/relation/relationList.vue#L251-L258`）
  2. 条件：点击「确 定」且 `relationId`、`r1`、`r2` 均已填写时 → 调用 `saveRelationUser()` 将包含 `relationId`、`r1`、`r2`、`shId` 的 JSON 字符串提交至 `relationUserCreate`，并重置两个 `chose-member-user` 子组件状态。（`callId`: user__relationList__c003__relationUserCreate） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗 `addUserVis = false`。 （`src/views/member/relation/relationList.vue#L260-L280`）
  3. 条件：仅在 `relationUserCreate` 返回 `res.errno === 0` 时 → 调用 `getList()` 重新拉取会员关系分页列表。（`callId`: user__relationList__c001__relationUserList） → 结果：主表格同步显示新建立的会员关系记录。 （`src/views/member/relation/relationList.vue#L275-L278`, `src/views/member/relation/relationList.vue#L216-L227`）

### 删除单条会员关系绑定（`delete_member_relation_binding`）
- **触发入口**：`删除（主表格操作列）` / `@click="delUserRelation(scope.row)"`（`src/views/member/relation/relationList.vue#L39`）
- **前置条件**：需在 `$confirm` 二次确认弹窗中点击确定。
  1. 条件：用户确认删除后 → 调用 `relationUserDelete({ id })` 删除该条会员关系绑定。（`callId`: user__relationList__c002__relationUserDelete） → 结果：提示操作成功或失败信息；成功时经 `delUpdatePage` 修正当前页码。 （`src/views/member/relation/relationList.vue#L235-L248`）
  2. 条件：仅在 `relationUserDelete` 返回 `res.errno === 0` 时 → 调用 `getList()` 重新拉取会员关系分页列表。（`callId`: user__relationList__c001__relationUserList） → 结果：表格移除已删除记录并更新总数。 （`src/views/member/relation/relationList.vue#L241-L244`, `src/views/member/relation/relationList.vue#L216-L227`）

### 在「设置关系」弹窗中新增、编辑或删除关系类型定义（`manage_relation_type_definitions`）
- **触发入口**：`设置关系 -> 添加 / 编辑 / 删除 -> 确 定` / `@click="relationSetVis()" / @click="add(scope)" / @click="update(scope.row)" / @click="saveRelation" / @click="delr(scope.row)"`（`src/views/member/relation/relationList.vue#L8`, `src/views/member/relation/relationList.vue#L82-L133`）
- **前置条件**：新增/编辑关系定义时必须填写「关系定义」`relationName`，且「A方称谓」「B方称谓」至少填写一个。；删除关系定义需在 `$confirm` 警示弹窗中确认（会同步删除已绑定的会员关系）。
  1. 条件：点击「设置关系」后点击表头「添加」或行「编辑」，校验通过后点击子弹窗「确 定」 → 执行 `saveRelation()`，依据 `this.relation.id` 是否存在动态选择 `relationUpdate` 或 `relationCreate` 提交关系定义与双方称谓；成功时关闭子弹窗并刷新 `getRelationList()`（编辑模式下同时调用 `getList()` 刷新主表）。（`callId`: user__relationList__c004__relationList, user__relationList__c001__relationUserList, user__relationList__c005__relationCreate） → 结果：关系类型列表即时更新；若修改了既有关系名称或称谓，主表中的关系展示也同步刷新。 （`src/views/member/relation/relationList.vue#L299-L335`, `src/views/member/relation/relationList.vue#L357-L365`）
  2. 条件：在「设置关系」弹窗中点击行「删除」并确认 `$confirm` 警示弹窗后 → 执行 `delr()`，将 `{ id, r1, r2, relationName, deleted: 1 }` 提交至 `relationUpdate` 执行逻辑删除；成功时若当前页仅剩 1 条且页码大于 1 则页码减一，并同步调用 `getRelationList()` 与 `getList()`。（`callId`: user__relationList__c007__relationUpdate, user__relationList__c004__relationList, user__relationList__c001__relationUserList, user__relationList__c006__relationUpdate） → 结果：目标关系类型被删除，关联的会员关系绑定同步清除，两个列表刷新。 （`src/views/member/relation/relationList.vue#L337-L355`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__relationList__c001__relationUserList` | 初始化/加载 | `GET /admin/relation/user/relations` | `05154a079e9eee0b01a983be1a6bb648bcb1cf1b1e83986b0d2ddef41364bdb9` | - | `src/views/member/relation/relationList.vue#L222` |
| `user__relationList__c002__relationUserDelete` | 删除 | `POST /admin/relation/user/delete` | `fe3ed66faea37fe311f7f59051b257aa21468fd2b75134a65ec4541eed65fd02` | - | `src/views/member/relation/relationList.vue#L239` |
| `user__relationList__c003__relationUserCreate` | 确 定 | `POST /admin/relation/user/create` | `afbee9ca147dffe37c7528e458259d25cdf0a8904c9b0f798c092cc6024241db` | if (!params.r1) return this.$message.warning('请选择A方！') ; if (!params.r2) return this.$message.warning('请选择B方！') | `src/views/member/relation/relationList.vue#L270` |
| `user__relationList__c004__relationList` | getRelationList | `GET /admin/relation/list` | `7f10fa3e783680c16bce57561ec34a0289b140070f82daecc3694dd0c88e743a` | - | `src/views/member/relation/relationList.vue#L288` |
| `user__relationList__c005__relationCreate` | 确 定 | `POST /admin/relation/create` | `517e421d8ae78f19f00c926714d5a09697fe7edf3dcf3979a7c2998ec480acbb` | else of if (this.relation.id) ; if (!this.relation.relationName) return this.$message.warning('请输入关系定义！'); ; if (!this.relation.r1 && !this.relation.r2) return this.$message.warning('A方或B方称谓至少填写一个！'); | `src/views/member/relation/relationList.vue#L312` |
| `user__relationList__c006__relationUpdate` | 确 定 | `POST /admin/relation/update` | `e9e38f8df0e4a382c0ed462de3461cb07cbddbde7bf2ca775fcb5cb9ce668968` | if (this.relation.id) ; if (!this.relation.relationName) return this.$message.warning('请输入关系定义！'); ; if (!this.relation.r1 && !this.relation.r2) return this.$message.warning('A方或B方称谓至少填写一个！'); | `src/views/member/relation/relationList.vue#L312` |
| `user__relationList__c007__relationUpdate` | 删除 | `POST /admin/relation/update` | `e9e38f8df0e4a382c0ed462de3461cb07cbddbde7bf2ca775fcb5cb9ce668968` | - | `src/views/member/relation/relationList.vue#L342` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__relationList__c001__relationUserList` | `data.list` | `list` | 是 | - | `src/views/member/relation/relationList.vue#L225` |
| `user__relationList__c001__relationUserList` | `data.total` | `total` | 是 | - | `src/views/member/relation/relationList.vue#L226` |
| `user__relationList__c004__relationList` | `data.list` | `list` | 是 | - | `src/views/member/relation/relationList.vue#L291` |
| `user__relationList__c004__relationList` | `data.total` | `total` | 是 | - | `src/views/member/relation/relationList.vue#L292` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__choseMemberUser`：「添加关系」弹窗内挂载两个 `chose-member-user`（`chose-type="user"`）共享组件用于按姓名/手机号搜索选择 A 方与 B 方会员。（`src/views/member/relation/relationList.vue#L59-L73`）
- **[api_mutation]** `POST /admin/relation/user/create`：创建两位会员之间的关系绑定记录。（`src/views/member/relation/relationList.vue#L270`）
- **[api_mutation]** `POST /admin/relation/user/delete`：删除单条会员关系绑定记录。（`src/views/member/relation/relationList.vue#L239`）
- **[api_mutation]** `POST /admin/relation/update`：在「设置关系」弹窗中更新关系定义或传 `deleted: 1` 逻辑删除关系定义（连带清除已绑定的会员关系）；新增时通过 `relationCreate` 创建。（`src/views/member/relation/relationList.vue#L310-L312`, `src/views/member/relation/relationList.vue#L341-L342`）

- **边界/异常**：在「添加关系」弹窗中为 A 方与 B 方选择了同一位会员 → `handleChange` 会提示「A方和B方不能是同一对象！」并重置当前 `chose-member-user` 组件 UI，但代码先执行了 `this.relationUser['r' + rType] = v.userId` 且未在冲突时清零该字段，若直接点击确定仍可能将相同 ID 提交至后端。（`src/views/member/relation/relationList.vue#L206-L213`）
- **边界/异常**：在「添加关系」或「添加/编辑关系定义」弹窗中漏填必填项 → `saveRelationUser` 依次校验关系、A方、B方并弹出对应警告；`saveRelation` 校验 `relationName` 以及 `r1`/`r2` 至少填写一个并阻断提交。（`src/views/member/relation/relationList.vue#L266-L268`, `src/views/member/relation/relationList.vue#L306-L307`）
- **边界/异常**：`saveRelation()` 通过三元变量 `let api = this.relation.id ? relationUpdate : relationCreate` 间接调用接口 → 静态契约仅提取了 `delr()` 中的直接 `relationUpdate` 调用，但运行时新增/编辑关系定义还会分别触发 `relationCreate` 与 `relationUpdate`。（`src/views/member/relation/relationList.vue#L139-L141`, `src/views/member/relation/relationList.vue#L310-L312`）

## 八、待核实项与不确定性

- 无显式不确定项。

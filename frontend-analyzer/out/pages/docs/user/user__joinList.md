# `/user/joinList` — 会员管理 > 参评人员

- **`pageId`**：`user__joinList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/assess/joinList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1415-L1423`

## 一、页面概览

该页面为「会员管理 / 参评人员」隐藏子页（`/user/joinList`），静态配置 `meta.hidden: true` 不在左侧导航菜单展示，路由直达仅要求已登录态且不按后端菜单路径拦截。首屏自动拉取诚信公约已加入参评人员分页列表（`GET /admin/honesty/partakeMembers`），支持在「已加入 / 未加入」状态间切换筛选、按姓名或手机号搜索与分页浏览，并支持单条或批量确认后调用 `POST /admin/honesty/userPartake` 将会员加入或退出诚信公约参评名单，以及关闭页签返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 参评人员」（`/user/joinList`），静态配置 `meta.hidden: true`，不显示在左侧菜单中，由诚信评价相关上游页面跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/joinList`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配逻辑控制，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部人数统计文案随筛选值 `partake` 动态切换为「参评人数：num/total」（`partake === 1`）或「未参评人数：num/total」（`partake === 0`）。
- 顶部批量操作按钮文案随 `partake` 动态切换为「批量退出」（`partake === 1`）或「批量加入」（`partake === 0`）。
- 表格「状态」列根据 `scope.row.partakeAssess` 渲染「已加入」/「未加入」，并在右侧对应渲染退出图标（`el-icon-upload2`）或加入图标（`el-icon-download`）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口（`GET /admin/honesty/partakeMembers`、`POST /admin/honesty/userPartake`）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getPartakeMembers()`，默认携带 `partake=1`（已加入）、`key=''`、`page=1`、`size=10` 及 `shId` 拉取诚信公约参评人员分页列表。（覆盖 `callId`: user__joinList__c001__getPartakeMembers）；结果：接口返回 `errno === 0` 时为每条记录计算分页序号 `index`，更新 `list`、`total`（总会员数）与 `num`（当前筛选状态下的人数）；否则弹出 `res.errmsg` 警告。 （证据：`src/views/member/assess/joinList.vue#L74-L88`, `src/views/member/assess/joinList.vue#L95-L115`）

## 四、用户核心交互流

### 筛选参评状态、搜索会员及分页浏览（`filter_search_and_paginate_members`）
- **触发入口**：`参评状态下拉（已加入/未加入） / 姓名或手机号搜索框 / 底部分页器` / `@change="changePartake" / @input="_search" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/assess/joinList.vue#L7-L10`, `src/views/member/assess/joinList.vue#L21-L23`, `src/views/member/assess/joinList.vue#L49-L52`）
- **前置条件**：状态筛选枚举为 `1`（已加入）与 `0`（未加入），搜索框最多输入 20 个字符。
  1. 条件：切换状态筛选（`changePartake`）或输入搜索关键词（`_search`）时先将 `page` 重置为 1；分页切换直接按当前 `page`/`size` 查询 → 调用 `getPartakeMembers()` 请求最新参评/未参评人员列表。（`callId`: user__joinList__c001__getPartakeMembers） → 结果：刷新表格数据、人数统计 `num/total` 及分页总数。 （`src/views/member/assess/joinList.vue#L95-L125`, `src/views/member/assess/joinList.vue#L167-L173`）

### 单个会员加入或退出诚信公约参评（`toggle_single_member_partake`）
- **触发入口**：`状态列加入/退出图标按钮` / `@click="userPartake(scope.row)"`（`src/views/member/assess/joinList.vue#L42-L44`）
- **前置条件**：目标行必须具备有效的 `row.id`。；需在 `$confirm` 二次确认弹窗中点击确定。
  1. 条件：仅在 `row.id` 存在且用户确认二次弹窗后 → 调用 `_partake(row.id, row.partakeAssess)`，通过按位异或 `partake ^ 1` 翻转参评状态并请求 `userPartake` 接口。（`callId`: user__joinList__c002__userPartake） → 结果：根据 `res.errno === 0` 展示成功或警告消息提示。 （`src/views/member/assess/joinList.vue#L127-L134`, `src/views/member/assess/joinList.vue#L147-L157`）
  2. 条件：仅在 `userPartake` 返回 `res.errno === 0` 时 → 重新调用 `getPartakeMembers()` 刷新当前列表与统计人数。（`callId`: user__joinList__c001__getPartakeMembers） → 结果：已切换状态的会员移出当前状态列表并更新 `num/total`。 （`src/views/member/assess/joinList.vue#L155`, `src/views/member/assess/joinList.vue#L95-L115`）

### 批量加入或退出诚信公约参评（`batch_toggle_members_partake`）
- **触发入口**：`批量退出 / 批量加入` / `@click="batchPartake"`（`src/views/member/assess/joinList.vue#L25`, `src/views/member/assess/joinList.vue#L30-L32`）
- **前置条件**：必须至少勾选一条表格记录（`userIds.length > 0`），可通过复选框或点击表格行触发 `selectRow` 勾选。；需在 `$confirm` 二次确认弹窗中点击确定。
  1. 条件：当 `this.userIds.length > 0` 且用户确认弹窗后（未勾选时弹出「请先选择会员！」警告并中止） → 将选中的 `userIds` 以逗号拼接，调用 `_partake(userIds, this.partake)` 向 `userPartake` 提交 `partake ^ 1` 批量变更。（`callId`: user__joinList__c002__userPartake） → 结果：根据 `res.errno === 0` 展示成功或警告提示。 （`src/views/member/assess/joinList.vue#L136-L165`）
  2. 条件：仅在 `userPartake` 返回 `res.errno === 0` 时 → 重新调用 `getPartakeMembers()` 刷新列表。（`callId`: user__joinList__c001__getPartakeMembers） → 结果：表格与顶部参评人数统计同步刷新。 （`src/views/member/assess/joinList.vue#L155`, `src/views/member/assess/joinList.vue#L95-L115`）

### 关闭页签并返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/member/assess/joinList.vue#L26`）
  1. 条件：无条件 → 调用 `$closeTagView()` 关闭当前页签并执行 `$router.go(-1)` 返回上一路由。 → 结果：关闭当前标签页并回退至上游页面。 （`src/views/member/assess/joinList.vue#L175-L178`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__joinList__c001__getPartakeMembers` | getPartakeMembers | `GET /admin/honesty/partakeMembers` | `7d1c5485a3f239d2830c81e273819f158fcd9d6dc224ee6fc5f84f5f1a916e86` | - | `src/views/member/assess/joinList.vue#L103` |
| `user__joinList__c002__userPartake` | _partake | `POST /admin/honesty/userPartake` | `38c748f78a082b92d304af9ad230e8732845381fc7e9904cfed1db0b55e17198` | - | `src/views/member/assess/joinList.vue#L153` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__joinList__c001__getPartakeMembers` | `data.list` | `list` | 是 | - | `src/views/member/assess/joinList.vue#L106` |
| `user__joinList__c001__getPartakeMembers` | `data.total` | `total` | 是 | - | `src/views/member/assess/joinList.vue#L112` |
| `user__joinList__c001__getPartakeMembers` | `data.num` | `num` | 是 | - | `src/views/member/assess/joinList.vue#L113` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/assess/joinList.vue#L177`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/honesty/userPartake`：单个或批量翻转会员的诚信公约参评状态（`partake ^ 1`）。（`src/views/member/assess/joinList.vue#L147-L157`）
- **[route_navigation]** `-1`：点击「返 回」后关闭当前 TagView 并调用 `$router.go(-1)` 返回上一页。（`src/views/member/assess/joinList.vue#L175-L178`）

- **边界/异常**：未勾选任何会员直接点击「批量退出 / 批量加入」 → `batchPartake()` 拦截并弹出「请先选择会员！」警告，不弹出确认框也不请求接口。（`src/views/member/assess/joinList.vue#L136-L138`）
- **边界/异常**：调整分页每页条数（`handleSizeChange`）时当前页码大于 1 → `handleSizeChange()` 未将 `page` 重置为 1，直接按原页码重新请求列表。（`src/views/member/assess/joinList.vue#L171-L173`）
- **边界/异常**：在单行点击状态切换按钮时行数据缺少 `id`，或用户在 `$confirm` 确认弹窗中点击取消 → 缺少 `row.id` 时静默返回；取消 `$confirm` 时由于未附带 `.catch()`，不会调用接口但在控制台可能产生未捕获的 Promise rejection；此外组件声明 `name: 'reviewResult'` 与路由 `name: 'joinList'` 不一致。（`src/views/member/assess/joinList.vue#L63`, `src/views/member/assess/joinList.vue#L127-L145`）

## 八、待核实项与不确定性

- 无显式不确定项。

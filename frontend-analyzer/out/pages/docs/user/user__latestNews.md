# `/user/latestNews` — 会员管理 > 最新动态

- **`pageId`**：`user__latestNews` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/new/latestNews.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1227-L1235`

## 一、页面概览

该页面为「会员管理 / 最新动态」子页（`/user/latestNews`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏读取路由参数 `id`（目标 `memberId`）与 `memberName`，分页拉取该会员参与的各类业务动态记录（`GET /admin/user/userAttendList`），支持按 15 种业务类型、年份、标题/参与者关键词筛选与分页浏览，并利用递增序号 `fetchSeq` 防止异步并发乱序覆盖。表格「操作」列及「删除」按钮仅对超级管理员（`adminInfo && Number(adminInfo.isAdmin) >= 3`）可见，支持经二次确认删除整条动态及其下全部参与者记录（`POST /admin/user/deleteUserAttend`），点击「返回」回退上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 最新动态」（`/user/latestNews`），通常由上游会员详情或会员列表页携带 `id` 与 `memberName` 查询参数跳转进入。
- **URL 参数**：`id`：目标会员 ID，写入 `memberId` 并作为查询与删除接口的核心归属参数。；`memberName`：会员名称，展示在顶部栏左侧。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/latestNews`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格最右侧「操作」列及其中的「删除」按钮受 `v-if="isSuperAdmin"` 控制，仅当 Vuex `adminInfo` 存在且 `Number(this.adminInfo.isAdmin) >= 3`（超级管理员）时渲染。
- 关键词输入框占位提示依据 `subjectType` 动态切换：已选业务类型时为「搜索标题或参与者」，未选类型时为「搜索参与者姓名」。
- 业务类型下拉固定提供 15 项筛选枚举：`1` 现场活动、`2` 考级活动、`3` 抽签活动、`4` 赛事活动、`5` 棋类赛事、`16` 线下培训、`6` 在线培训、`7` 在线考试、`8` 问卷调查、`9` 信息收集、`10` 投票评选、`11` 会员投稿、`12` 供求、`14` 项目合作、`15` 数据上报。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `$route.query` 读取 `id`（若存在则写入 `memberId`）与 `memberName`，随后调用 `getLatestNewsList()` 递增 `fetchSeq` 并请求 `getUserAttendList` 拉取首页动态列表。（覆盖 `callId`: user__latestNews__c001__getUserAttendList）；结果：若返回时 `seq === this.fetchSeq`，更新 `latestNewsList` 与 `total`；若请求异常且仍为最新序号，则清空列表并置 `total = 0`。 （证据：`src/views/member/memberList/new/latestNews.vue#L98-L105`, `src/views/member/memberList/new/latestNews.vue#L124-L157`）

## 四、用户核心交互流

### 按业务类型、年份、关键词筛选与分页查询动态记录（`filter_and_paginate_latest_news`）
- **触发入口**：`选择类型 / 请选择年份 / 关键词输入框 / 底部分页器` / `@change="_search" / @change="yearChange" / @input="_search" / @current-change="getLatestNewsList" / @size-change="_search"`（`src/views/member/memberList/new/latestNews.vue#L8-L34`, `src/views/member/memberList/new/latestNews.vue#L52-L56`）
- **前置条件**：`subjectType`、`year`、`keyword` 均支持清空，仅在非空时附带入请求参数。
  1. 条件：切换业务类型、年份、输入关键词、修改每页条数或翻页时 → 筛选与修改每页条数时通过 `_search` / `yearChange` 重置 `page = 1`，随后调用 `getLatestNewsList()` 发起 `getUserAttendList` 请求并通过 `fetchSeq` 丢弃过期响应。（`callId`: user__latestNews__c001__getUserAttendList） → 结果：表格展示最新筛选条件下的会员动态列表与总条数。 （`src/views/member/memberList/new/latestNews.vue#L114-L157`）

### 超管删除单条会员动态记录（`super_admin_delete_attend_record`）
- **触发入口**：`操作列「删除」` / `@click="handleDelete(scope.row)"`（`src/views/member/memberList/new/latestNews.vue#L45-L49`）
- **前置条件**：当前登录管理员满足 `isSuperAdmin`（`adminInfo && Number(adminInfo.isAdmin) >= 3`）。；`row && row.id` 存在，且需通过 `$confirm` 不可恢复删除确认弹窗。
  1. 条件：超管点击「删除」并在确认弹窗中点击确定时 → 执行 `handleDelete(row)`，携带 `shId`、`id: row.id`、`memberId` 调用 `deleteUserAttend` 删除该条动态及其关联参与者记录。（`callId`: user__latestNews__c002__deleteUserAttend） → 结果：提示「删除成功」并重新拉取动态列表；取消弹窗或接口拒绝时由 `.catch(() => {})` 静默处理。 （`src/views/member/memberList/new/latestNews.vue#L159-L172`）
  2. 条件：仅在 `deleteUserAttend` 成功后 → 调用 `getLatestNewsList()` 刷新最新动态列表。（`callId`: user__latestNews__c001__getUserAttendList） → 结果：已删动态从列表中移除。 （`src/views/member/memberList/new/latestNews.vue#L169-L170`）

### 点击返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberList/new/latestNews.vue#L35`）
  1. 条件：点击顶部「返回」按钮时 → 执行组件自定义 `returnBack()`（覆盖 `mixin` 中同名方法），调用 `this.$router.back()` 退回上一历史记录。 → 结果：浏览器路由返回上一页（不自动关闭顶部 TagView）。 （`src/views/member/memberList/new/latestNews.vue#L110-L112`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__latestNews__c001__getUserAttendList` | getLatestNewsList | `GET /admin/user/userAttendList` | `f2af2bdcc090cda8deae4215e6ea068b1e109a51fe876f3a17587c70c03d96c1` | - | `src/views/member/memberList/new/latestNews.vue#L143` |
| `user__latestNews__c002__deleteUserAttend` | 删除 | `POST /admin/user/deleteUserAttend` | `f87c06038774bc5d5a3fe17353fc00e8d5680890077ef0f96708b234fbd8632b` | if (!row \|\| !row.id) return | `src/views/member/memberList/new/latestNews.vue#L164-L168` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/user/deleteUserAttend`：超管删除指定会员参与动态记录，同时删除该条动态下全部参与者关联记录。（`src/views/member/memberList/new/latestNews.vue#L164-L168`）
- **[route_navigation]** `router.back()`：点击「返回」退回浏览器历史上一页。（`src/views/member/memberList/new/latestNews.vue#L110-L112`）

- **边界/异常**：高频输入关键词或快速切换筛选条件导致多个列表请求并发返回 → 通过递增 `fetchSeq` 对比 `seq !== this.fetchSeq` 丢弃过期响应，避免旧结果覆盖新筛选列表。（`src/views/member/memberList/new/latestNews.vue#L125`, `src/views/member/memberList/new/latestNews.vue#L144-L153`）
- **边界/异常**：`getUserAttendList` 接口请求失败或抛出异常 → `catch` 块记录错误日志并在 `seq === this.fetchSeq` 时清空 `latestNewsList` 与 `total`。（`src/views/member/memberList/new/latestNews.vue#L149-L156`）
- **边界/异常**：`handleDelete` 中 `row` 缺失 `id`，或用户在确认框点击取消 → 缺 `id` 时直接 `return`；取消确认或请求失败由 `.catch(() => {})` 吞掉，不会提示删除成功。（`src/views/member/memberList/new/latestNews.vue#L159-L172`）

## 八、待核实项与不确定性

- 无显式不确定项。

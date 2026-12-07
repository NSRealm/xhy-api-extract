# `/activitySet/activityAudit` — 活动管理 > 发布审核

- **`pageId`**：`activitySet__activityAudit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1818-L1825`

## 一、页面概览

该页面为「活动管理 / 发布审核」列表页（`/activitySet/activityAudit`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏自动分页拉取待审核及历史审核活动列表（`GET /admin/activity/auditList`），支持按审核状态筛选与分页浏览；点击列表行「审核 / 查看」按钮跳转至活动编辑审核页（`/activitySet/ChamberActivityEdit`），同时模板与脚本保留了弹窗内审核通过/驳回并调用 `POST /admin/activity/audit` 的提交逻辑。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 发布审核」（`/activitySet/activityAudit`），当后端返回的菜单路径包含 `/activitySet/activityAudit` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityAudit`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activityAudit` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「所属」分支机构列仅在 `haveBranch && !branchIdMixin`（协会开启分支机构且当前为总会视角）时渲染。
- 列表操作列的「审核 / 查看」按钮受按钮权限指令 `v-perm="'activityAudit.audit'"` 控制，且根据 `row.auditStatus === 0` 动态显示「审核」或「查看」。
- 审核状态列按 `auditStatus` 分别渲染 `0`（待审核）、`-1`（已驳回）、`1`（已通过）。
- 审核弹窗底部操作区：当 `activity.auditStatus === 0` 时显示「通 过」「驳 回」「取 消」按钮；`=== 1` 时仅展示「已通过」状态按钮；`=== -1` 时仅展示「已驳回」状态按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getActivityList()`，清空当前列表并展示全屏 loading，携带 `page=1`、`size=10`、`shId` 及 `auditStatus=null` 调用 `getAuditList` 拉取活动发布审核分页数据。（覆盖 `callId`: activitySet__activityAudit__c001__getAuditList）；结果：关闭 loading，为每条记录计算分页序号 `index` 并按逗号拆分 `thumbImg` 生成 `thumbImgList`，更新表格 `list` 与 `total`（无活动配图时回退展示 Vuex getter `chamberLogo`）。 （证据：`src/views/activity/activityList/activityAudit.vue#L28-L33`, `src/views/activity/activityList/activityAudit.vue#L172`, `src/views/activity/activityList/activityAudit.vue#L174-L176`, `src/views/activity/activityList/activityAudit.vue#L185-L211`）

## 四、用户核心交互流

### 按审核状态筛选与分页查询发布审核列表（`filter_and_paginate_audit_list`）
- **触发入口**：`审核状态下拉选择框 / 底部分页器` / `@change="search" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/activity/activityList/activityAudit.vue#L6-L11`, `src/views/activity/activityList/activityAudit.vue#L95-L100`）
- **前置条件**：筛选下拉提供 `''`（全部）、`0`（待审核）、`-1`（已驳回）、`1`（已通过）四个选项。
  1. 条件：切换审核状态（`search`）、调整每页条数（`handleSizeChange`）或翻页（`handleCurrentChange`）时 → 筛选状态变更时先将 `page` 重置为 1；随后调用 `getActivityList()` 发起 `getAuditList` 请求（当 `auditStatus === ''` 时传 `null`）。（`callId`: activitySet__activityAudit__c001__getAuditList） → 结果：刷新表格数据、分页序号与总数显示。 （`src/views/activity/activityList/activityAudit.vue#L181-L211`, `src/views/activity/activityList/activityAudit.vue#L215-L221`）

### 点击审核或查看跳转活动编辑审核页（`navigate_to_activity_audit_detail`）
- **触发入口**：`审核 / 查看` / `@click.stop="detail(row)"`（`src/views/activity/activityList/activityAudit.vue#L82-L89`）
- **前置条件**：当前账号具备按钮权限 `activityAudit.audit`。；目标行必须同时存在 `row.activityId` 与 `row.auditId`。
  1. 条件：仅在 `row.activityId && row.auditId` 成立时 → 调用 `this.$router.push` 跳转至 `/activitySet/ChamberActivityEdit`，携带 `id: row.activityId`、`isAuditStatus: row.auditStatus === 0` 与 `auditId: row.auditId`。 → 结果：路由切换至活动编辑页，并以审核模式（`isAuditStatus=true`）或只读查看模式展示活动详情。 （`src/views/activity/activityList/activityAudit.vue#L222-L232`）

### 弹窗内提交活动发布审核（通过或驳回）（`submit_inline_audit_decision`）
- **触发入口**：`通 过 / 驳 回 / 取 消` / `@click="submit(true)" / @click="submit(false)" / @click="auditVis = false"`（`src/views/activity/activityList/activityAudit.vue#L133-L137`）
- **前置条件**：审核弹窗 `auditVis` 处于打开状态且 `activity.auditStatus === 0`（待审核）。；选择「驳 回」时必须在 `$prompt` 输入框中填写非空拒绝理由。
  1. 条件：仅在点击「驳 回」（`auditStatus === false`）时 → 循环弹出 `$prompt('请输入拒绝理由')` 要求填写驳回原因；若提交空白内容则弹出 warning 提示并继续要求输入，若用户点击取消或关闭弹窗则直接中止流程。 → 结果：收集到非空 `rejectReason` 并写入请求参数，或在取消弹窗后退出 `submit`。 （`src/views/activity/activityList/activityAudit.vue#L245-L261`）
  2. 条件：点击「通 过」（`auditStatus=1`）或已填写非空驳回理由（`auditStatus=-1`）后 → 调用 `auditActivity` 提交 `shId`、`activityId`、`auditStatus`、`rejectReason` 与 `auditId`。（`callId`: activitySet__activityAudit__c002__auditActivity） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时关闭审核弹窗（`auditVis = false`）并重新调用 `getActivityList()` 刷新审核列表。 （`src/views/activity/activityList/activityAudit.vue#L233-L270`）
  3. 条件：仅在 `auditActivity` 返回 `res.errno === 0` 时 → 重新执行 `getActivityList()` 拉取最新审核列表。（`callId`: activitySet__activityAudit__c001__getAuditList） → 结果：列表同步更新为最新审核状态。 （`src/views/activity/activityList/activityAudit.vue#L264-L267`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityAudit__c001__getAuditList` | getActivityList | `GET /admin/activity/auditList` | `0bf6500fcfcd8c731cd4693f354bcb2f5624ddc19c2e72150e689222e7ade49a` | - | `src/views/activity/activityList/activityAudit.vue#L200` |
| `activitySet__activityAudit__c002__auditActivity` | 通 过 | `POST /admin/activity/audit` | `32bd9b9c3ae827bb0da37be3343d754642ac64afe645d3edb2b87ecc6b9fbf12` | - | `src/views/activity/activityList/activityAudit.vue#L262` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__ChamberActivityEdit`（参数：id, isAuditStatus, auditId，`src/views/activity/activityList/activityAudit.vue#L224-L231`）

## 七、副作用与异常边界

- **[route_navigation]** `activitySet__ChamberActivityEdit`：点击列表行「审核 / 查看」后跳转至 `/activitySet/ChamberActivityEdit`，传入 `id`、`isAuditStatus`、`auditId`。（`src/views/activity/activityList/activityAudit.vue#L224-L231`）
- **[api_mutation]** `POST /admin/activity/audit`：弹窗内点击「通 过」或「驳 回」时变更后端活动发布审核状态并记录驳回理由。（`src/views/activity/activityList/activityAudit.vue#L262-L268`）

- **边界/异常**：行数据缺少 `activityId` 或 `auditId` 时点击「审核 / 查看」 → `detail(row)` 直接 `return`，不触发路由跳转且无错误提示。（`src/views/activity/activityList/activityAudit.vue#L222-L223`）
- **边界/异常**：当前代码中点击表格操作按钮仅跳转至 `/activitySet/ChamberActivityEdit`，未将 `auditVis` 置为 `true` → 页面保留的 `auditVis` 弹窗及 `submit` 审核提交逻辑无直接入口打开，实际审核流转以跳转活动编辑页为主。（`src/views/activity/activityList/activityAudit.vue#L102`, `src/views/activity/activityList/activityAudit.vue#L167`, `src/views/activity/activityList/activityAudit.vue#L222-L232`）
- **边界/异常**：驳回审核时输入纯空格或关闭拒绝理由输入框 → 输入空白时弹出「拒绝理由不能为空！」警告并继续循环弹窗；取消/关闭输入框时捕获异常并直接返回，不调用 `auditActivity`。（`src/views/activity/activityList/activityAudit.vue#L246-L259`）
- **边界/异常**：`getAuditList` 接口发生网络错误或抛出异常 → `getActivityList()` 未使用 `.catch()` 或 `finally` 关闭 `$loading`，若请求失败可能导致全屏 loading 未自动关闭（依赖全局拦截器提示）。（`src/views/activity/activityList/activityAudit.vue#L187-L210`）

## 八、待核实项与不确定性

- 无显式不确定项。

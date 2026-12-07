# `/activitySet/questReport` — 活动管理 > 答卷

- **`pageId`**：`activitySet__questReport` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/question/questReport.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2225-L2233`

## 一、页面概览

该页面为「活动管理 / 答卷」问卷答卷报告打印预览包装页（`/activitySet/questReport`，`meta.hidden: true`），左侧菜单默认隐藏，但路由守卫不按 `res.path` 拦截已登录用户的 URL 直达。首屏在 `created` 读取 `query.id`（作为 `recordId`）与 `query.questionnaireId` 后调用 `GET /admin/questionnaire/questionnaireDetail` 获取问卷标题和关联 `formId`，并在 `formId` 就绪后挂载共享答卷打印/导出组件 `comp__components__recordPrintf__recordPrintf`（`<record-printf>`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的 `/activitySet/questReport`（默认隐藏子页），由答卷列表等上游页面携带 `?id=<答卷记录ID>&questionnaireId=<问卷ID>` 跳转进入。
- **URL 参数**：`id`（query）：答卷记录 ID，赋值给 `recordId` 并透传给 `<record-printf>`。；`questionnaireId`（query）：问卷 ID，作为请求参数 `id` 调用 `detailList` 拉取问卷详情。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/questReport`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，并由 `getAddRoute` 依据后端返回的 `res.path` 决定左侧菜单显隐（默认不在左侧导航栏展示）。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面根节点 `<div v-if="formId">` 仅在 `detailList` 返回有效 `formId` 后渲染，并在内部挂载 `<record-printf :recordId="recordId" :formId="formId" :rTitle="rTitle">`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用 1 个 `xhy-api` 后端接口（`GET /admin/questionnaire/questionnaireDetail`），经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 及 MD5 请求签名。子组件 `record-printf` 内部的导出接口独立鉴权。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 提取 `id`（保存为 `recordId`）和 `questionnaireId`，随后调用 `getDetail()` 请求 `detailList`（携带 `shId` 与 `id: this.questionnaireId`）。（覆盖 `callId`: activitySet__questReport__c001__detailList）；结果：当 `res.errno === 0` 时，写入 `rTitle = res.title || '问卷报告'` 与 `formId = res.formId`；当 `formId` 非空时触发挂载 `<record-printf>` 渲染答卷详情及打印/导出 Word 能力。 （证据：`src/views/activity/question/questReport.vue#L2-L4`, `src/views/activity/question/questReport.vue#L24-L41`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__questReport__c001__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/question/questReport.vue#L32-L35` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__questReport__c001__detailList` | `data.title` | `title` | 是 | - | `src/views/activity/question/questReport.vue#L38` |
| `activitySet__questReport__c001__detailList` | `data.formId` | `formId` | 是 | - | `src/views/activity/question/questReport.vue#L39` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__recordPrintf__recordPrintf`（`src/components/recordPrintf/recordPrintf.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__recordPrintf__recordPrintf`：当 `formId` 加载完成后挂载共享组件 `<record-printf>`，传入 `recordId`、`formId` 与 `rTitle`，由其承接答卷渲染与 Word 导出等交互。（`src/views/activity/question/questReport.vue#L2-L4`）

- **边界/异常**：路由缺少 `questionnaireId` 或 `detailList` 返回 `res.errno !== 0` / 无 `formId` → `created()` 未做前置参数判空即发起请求；当返回非 0 时弹出 `this.$message.warning(res.errmsg)`，`formId` 为空导致 `<record-printf>` 不挂载、页面空白。（`src/views/activity/question/questReport.vue#L24-L40`）

## 八、待核实项与不确定性

- 无显式不确定项。

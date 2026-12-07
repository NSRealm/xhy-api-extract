# `/user/visitQuestion` — 会员管理 > 题目配置

- **`pageId`**：`user__visitQuestion` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/visitRecord/visitQuestion.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1424-L1432`

## 一、页面概览

该页面为「会员管理 / 题目配置」走访表单配置包装页（`/user/visitQuestion`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏自动调用 `GET /admin/chamberConfig/formConfig` 获取当前协会的走访表单 ID（`data.visitForm`），随后在 `formId` 非空时挂载共享动态表单设计器组件 `comp__components__xhyForm__xhyForm`，由该共享组件全权承接走访题目的配置与保存交互。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 题目配置」（`/user/visitQuestion`），静态路由标记 `meta.hidden: true`，通常由会员走访记录模块的配置入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/visitQuestion`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/visitQuestion` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板仅包含 `<xhy-form v-if="formId" :form-id="formId" ref="materialForms"></xhy-form>`，仅在 `getFormConfig()` 成功返回非空 `data.visitForm` 时渲染；其余表单字段配置按钮与显隐逻辑由共享组件 `xhy-form` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 1 个后端接口（`GET /admin/chamberConfig/formConfig`）位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getFormConfig()`，携带 `shId` 调用 `GET /admin/chamberConfig/formConfig` 获取当前协会的动态表单配置映射，从中提取 `res.data.visitForm` 写入 `this.formId`。（覆盖 `callId`: user__visitQuestion__c001__getFormConfig）；结果：当 `formId` 非空时条件挂载共享组件 `xhy-form`（`comp__components__xhyForm__xhyForm`），加载并编辑该协会的走访记录题目配置。 （证据：`src/views/member/visitRecord/visitQuestion.vue#L3`, `src/views/member/visitRecord/visitQuestion.vue#L27-L37`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__visitQuestion__c001__getFormConfig` | getFormConfig | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | - | `src/views/member/visitRecord/visitQuestion.vue#L33` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__visitQuestion__c001__getFormConfig` | `data.visitForm` | `visitForm` | 是 | - | `src/views/member/visitRecord/visitQuestion.vue#L35` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：获取 `data.visitForm` 后条件挂载 `<xhy-form :form-id="formId">`，所有题目增删改查与表单保存副作用均委托给共享组件 `xhy-form` 执行。（`src/views/member/visitRecord/visitQuestion.vue#L3`, `src/views/member/visitRecord/visitQuestion.vue#L32-L36`）

- **边界/异常**：`getFormConfig` 返回失败、数据中缺少 `visitForm` 字段或 `visitForm` 为空字符串 → `this.formId` 保持为 `''`，`v-if="formId"` 不满足，页面呈现空白且无额外错误提示（组件也未校验响应 `errno`）。（`src/views/member/visitRecord/visitQuestion.vue#L3`, `src/views/member/visitRecord/visitQuestion.vue#L32-L36`）
- **边界/异常**：组件脚本中 `name` 声明为 `'visit'`，与路由 `routeName`（`'visitQuestion'`）不一致 → 当前路由未开启 `keepAlive`，不影响正常渲染；若未来启用 `keep-alive` 缓存需注意命名一致性。（`src/router/index.js#L1424-L1432`, `src/views/member/visitRecord/visitQuestion.vue#L12`）

## 八、待核实项与不确定性

- 无显式不确定项。

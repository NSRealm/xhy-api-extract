# `/set/fieldPool` — 设置管理 > 字段池

- **`pageId`**：`set__fieldPool` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/fieldPool.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3684-L3694`

## 一、页面概览

「字段池」页面位于「设置管理 → 字段池」（路由 `/set/fieldPool`），用于维护当前协会的会员字段池、单位字段池与用户字段池三套独立表单定义。该路由配置了 `meta.adminPerm: 3`，不受后端菜单路径 `res.path` 动态裁剪，但路由守卫 `beforeEach` 会校验管理员级别并在非超级管理员直达时重定向至 `/dashboard/home`。页面首屏调用 `GET /admin/chamberConfig/formConfig` 拉取三个字段池的表单 ID，并按当前激活页签条件挂载共享组件 `xhy-form`（`comp__components__xhyForm__xhyForm`）完成字段增删改，同时将接口加载失败与字段池未配置两种状态严格区分。

## 二、四层权限与入口约束

- **访问入口**：已登录且具备超级管理员权限（`adminPerm >= 3`）的用户通过左侧导航「设置管理 → 字段池」或直接访问 `/set/fieldPool` 进入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 路由位于 `asyncRouterMap`，静态配置 `meta.title = '字段池'`、`meta.adminPerm = 3` 且未设 `meta.hidden: true`，不受后端 `res.path` 菜单路径控制（`controlledByBackendMenuPath: false`），仅按管理员级别 >= 3 在左侧菜单展示。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`3`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 路由配置 `meta.adminPerm = 3`，`beforeEach` 守卫对 `to.matched[].meta.adminPerm` 执行权限级别拦截，仅超级管理员（级别 >= 3）可访问，非超管直达该 URL 会被重定向至 `/dashboard/home`。
- 无 `proRouter` 物理路由裁剪，亦不按后端 `res.path` 拦截直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 当 `loadError === true` 时渲染错误提示区块「字段池配置加载失败」与「重试」按钮，并隐藏页签与表单区域（`v-if="loadError"` / `v-else`）。
- 仅当 `currentFormId`（即 `formIds[activeTab]`）非空时渲染 `<xhy-form>`（并绑定 `:key="currentFormId"` 强制切换页签时重建实例）；当 `currentFormId` 为空且 `!loading` 时显示空态提示「当前协会没有配置该字段池表单」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：已匹配 1 条后端 v1 契约路由（`GET /admin/chamberConfig/formConfig`，服务 `xhy-api`），均受 `AuthenticationFilter + TokenAuthenticationManager` 鉴权保护，并由前端 Axios 自动附加 Bearer Token、`X-CONSOLE-VERSION`、MD5 签名与公共参数 `shId`。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `loadFormConfig()`，置 `loading = true`、`loadError = false`，请求 `getFormConfig({ shId: this.$getShId() })` 获取当前协会的字段池表单 ID 配置。（覆盖 `callId`: set__fieldPool__c001__getFormConfig）；结果：若 `res.errno === 0`，将 `data.memberPool`、`data.companyPool`、`data.userPool` 转为字符串写入 `formIds`，默认页签 `activeTab = 'memberPool'` 计算出 `currentFormId` 后挂载 `xhy-form` 编辑对应字段池；若某池为空则展示未配置空态；若失败或异常则置 `loadError = true` 并弹出错误提示，最终关闭 `loading`。 （证据：`src/views/set/fieldPool.vue#L27-L35`, `src/views/set/fieldPool.vue#L52-L67`, `src/views/set/fieldPool.vue#L76-L83`, `src/views/set/fieldPool.vue#L91-L116`）

## 四、用户核心交互流

### 切换字段池页签（会员 / 单位 / 用户）（`switch_pool_tab`）
- **触发入口**：`会员字段池 / 单位字段池 / 用户字段池 页签` / `el-tabs v-model="activeTab"`（`src/views/set/fieldPool.vue#L20-L22`, `src/views/set/fieldPool.vue#L52-L57`）
- **前置条件**：配置接口未处于加载失败态（`!loadError`）。
  1. 条件：点击切换 `activeTab`（`memberPool` / `companyPool` / `userPool`） → 计算属性 `currentFormId` 返回 `formIds[activeTab] || ''`；当 `currentFormId` 非空时通过 `:key="currentFormId"` 卸载旧实例并重新挂载共享组件 `xhy-form`（传入 `allow-edit-field-type=true`、`show-return-btn=false`、`addfield-type=['expand', 'default']`）。 → 结果：切换至目标字段池的表单设计界面且不串状态；若该字段池未配置（`currentFormId` 为空且 `!loading`），则不渲染 `xhy-form` 而提示「当前协会没有配置该字段池表单」。 （`src/views/set/fieldPool.vue#L24-L36`, `src/views/set/fieldPool.vue#L76-L78`）

### 配置加载失败后点击重试（`retry_load_form_config`）
- **触发入口**：`重试` / `@click="loadFormConfig"`（`src/views/set/fieldPool.vue#L14-L17`）
- **前置条件**：首次或前一次加载字段池配置失败（`loadError === true`）。
  1. 条件：无条件 → 重新执行 `loadFormConfig()`，重置 `loadError = false`、`loading = true`，调用 `getFormConfig({ shId: this.$getShId() })`。（`callId`: set__fieldPool__c001__getFormConfig） → 结果：成功时恢复页签视图并按 `currentFormId` 渲染 `xhy-form`；若再次失败则保持 `loadError = true` 并给出 warning/error 提示。 （`src/views/set/fieldPool.vue#L14-L17`, `src/views/set/fieldPool.vue#L91-L116`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__fieldPool__c001__getFormConfig` | 重试 | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | - | `src/views/set/fieldPool.vue#L95` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__fieldPool__c001__getFormConfig` | `data.memberPool` | `memberPool` | 是 | - | `src/views/set/fieldPool.vue#L105` |
| `set__fieldPool__c001__getFormConfig` | `data.companyPool` | `companyPool` | 是 | - | `src/views/set/fieldPool.vue#L106` |
| `set__fieldPool__c001__getFormConfig` | `data.userPool` | `userPool` | 是 | - | `src/views/set/fieldPool.vue#L107` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：当 `currentFormId` 非空时以 `:key="currentFormId"` 挂载 `xhy-form` 表单设计器（允许编辑字段类型、新增 `expand`/`default` 字段、隐藏返回按钮），表单字段查询与保存等后续写操作均由该共享组件内部完成（含 27 处关联 API 调用）。（`src/views/set/fieldPool.vue#L27-L34`）

- **边界/异常**：`getFormConfig` 返回 `!res || res.errno !== 0` 或网络请求抛出异常 → 置 `loadError = true`，分别弹出 `$message.warning(res?.errmsg || '字段池配置加载失败，请重试')` 或 `$message.error('字段池配置加载失败，请重试')`，展示错误重试区块而非误报「未配置」，且刻意不写入 Vuex `formConfig` 缓存以免污染其他依赖 `getFormConfigMixin` 的页面。（`src/views/set/fieldPool.vue#L13-L17`, `src/views/set/fieldPool.vue#L88-L100`, `src/views/set/fieldPool.vue#L109-L113`）
- **边界/异常**：接口成功返回但某字段池对应表单 ID 为空（`!currentFormId`） → 不挂载 `xhy-form`（防止使用空 `formId` 发请求），在 `!loading` 后展示空态提示「当前协会没有配置该字段池表单」。（`src/views/set/fieldPool.vue#L27-L35`, `src/views/set/fieldPool.vue#L71-L78`）
- **边界/异常**：后端返回的表单 ID 为数值型 Long → 前端通过 `String(formConfig.xxxPool || '')` 统一转为字符串后再传给 `xhy-form` 的 `formId` prop，避免 Vue prop 类型告警。（`src/views/set/fieldPool.vue#L103-L108`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面主体编辑能力完全委托给条件挂载的共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`），字段增删改、排序及联动校验等具体交互与 27 处接口调用位于该共享组件内部。（`src/views/set/fieldPool.vue#L27-L34`）

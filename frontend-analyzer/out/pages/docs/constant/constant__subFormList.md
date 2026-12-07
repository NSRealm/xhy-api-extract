# `/subFormList` — /subFormList

- **`pageId`**：`constant__subFormList` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/form/subFormList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L266-L273`

## 一、页面概览

本页是通用子表单配置与管理独立入口（`/subFormList`），挂在 `constantRouterMap` 下且默认隐藏于左侧菜单，属于白名单免登录放行的 iframe/直达页面。页面本身不直接发起业务接口请求，而是从路由 query 解析 `refForm`、`title`、`showType`、`openEdit`、`showFieldId` 参数，透传给共享表单组件 `comp__components__xhyForm__xhyForm`（`xhy-form`），由其承接子表单字段配置、数据查询与编辑交互。

## 二、四层权限与入口约束

- **访问入口**：静态路由 `/subFormList`（不在左侧导航菜单展示），通常由表单设计页/业务模块以独立路由或 iframe 嵌入方式携带 query 参数直达。
- **URL 参数**：refForm：子表单 ID，透传给 `xhy-form` 的 `form-id` 属性。；title：子表单展示标题，透传给 `xhy-form` 的 `show-title` 属性。；showType：展示类型编号（经 `Number(showType)` 转换）；当 `showType === 2` 时，计算属性 `formTypes` 返回 `['input', 'inputNum', 'selectMoreTile']` 以限制可选字段类型，否则返回空数组 `[]`。；openEdit：是否开启编辑态（经 `Boolean(openEdit)` 转换后透传给 `xhy-form` 的 `openEdit` 属性）。；showFieldId：是否展示字段 ID（`created` 中虽经 `Boolean(showFieldId)` 赋值到 data，但模板中以静态布尔属性 `showFieldId` 传给 `xhy-form`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 路由位于 `constantRouterMap` 且声明 `meta.hidden = true`，不在左侧导航栏显示，也不受后端 `res.path` 菜单裁剪控制。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`False` · 白名单：`True` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 仅静态路径 `/subFormList`（`constant__subFormList`，`router/index.js#L266-L273`）命中全局路由守卫 `whiteList` 白名单，免登录直接放行，允许未登录或 iframe 场景通过 URL 直接访问。
- 注意同名路由权限差异：复用同一组件 `subFormList.vue` 且同名 `name: 'subFormList'` 的动态路由 `/form/subFormList`（`form__subFormList`，`router/index.js#L313-L321`）挂在 `asyncRouterMap` 下，不在 `whiteList` 白名单内，进入前须通过登录态校验（缺少登录凭据时重定向至 `/login`），不可将 `/subFormList` 的免登录结论套用于 `/form/subFormList`。
- 本路由无 `meta.adminPerm` 管理员级别拦截，也无 `proRouter` 物理路由裁剪限制。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板仅包含单个共享组件 `xhy-form`，固定传入 `hasSubForm` 与 `showFieldId` 属性；当 `showType === 2` 时将 `form-types` 约束为 `['input', 'inputNum', 'selectMoreTile']`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 解构读取 `refForm`、`title`、`showType`、`openEdit`、`showFieldId`，依次写入组件实例 `formId`、`showTitle`、`showType`（`Number` 转换）、`openEdit`（`Boolean` 转换）与 `showFieldId`（`Boolean` 转换）。；结果：完成子表单上下文参数初始化，驱动计算属性 `formTypes` 计算字段类型限制。 （证据：`src/views/form/subFormList.vue#L28-L43`）
2. **[mounted]** 条件：无条件 → 挂载共享表单组件 `comp__components__xhyForm__xhyForm`（`xhy-form`），透传 `form-id`、`show-title`、`hasSubForm`、`form-types`、`openEdit`、`showFieldId`，并混入 `src/common/mixin.js` 提供的通用工具方法与本地状态。；结果：由 `xhy-form` 内部接管子表单配置拉取、字段增删改及子表单数据渲染。 （证据：`src/views/form/subFormList.vue#L1-L15`）

## 四、用户核心交互流

### 在共享表单组件中配置与维护子表单字段（`flow_subform_delegate_xhy_form`）
- **触发入口**：`xhy-form 子表单配置区域` / `comp__components__xhyForm__xhyForm（组件内部交互）`（`src/views/form/subFormList.vue#L3-L4`）
- **前置条件**：路由 query 已传入有效的 `refForm`（作为 `formId`）。；当 `showType === 2` 时，新增/配置字段类型被限制为 `['input', 'inputNum', 'selectMoreTile']`。
  1. 条件：用户进入 `/subFormList` 并在 `xhy-form` 内执行字段查看、编辑或增删操作 → 宿主页面无自定义事件监听，所有交互与后端读写（如 `getFormConfig`、`getDataList`、`previewStatFields` 等）均委托给共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`）内部处理。 → 结果：完成子表单字段及关联选项的配置与保存。 （`src/views/form/subFormList.vue#L3-L4`, `src/views/form/subFormList.vue#L36-L43`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：挂载共享表单配置组件 `xhy-form`，将 `formId`/`showTitle`/`formTypes`/`openEdit` 及静态标志 `hasSubForm`、`showFieldId` 透传给该组件，其内部包含 27 个表单相关后端 API 调用。（`src/views/form/subFormList.vue#L3-L4`, `src/views/form/subFormList.vue#L9-L15`）

- **边界/异常**：URL query 中传入字符串 `openEdit=false` 或 `openEdit=0` → `created()` 使用 `Boolean(openEdit)` 转换非空字符串会恒为 `true`，无法通过字符串 `'false'` 关闭编辑态；仅当参数缺失或为空串时 `openEdit` 为 `false`。（`src/views/form/subFormList.vue#L29-L34`）
- **边界/异常**：URL query 未传 `showFieldId` 或传入假值 → 模板中写成静态属性 `showFieldId`（而非 `:showFieldId="showFieldId"`），导致 `created()` 解析的 `this.showFieldId` 未实际绑定，`xhy-form` 始终收到真值 `showFieldId`。（`src/views/form/subFormList.vue#L3`, `src/views/form/subFormList.vue#L34`）
- **边界/异常**：URL query 未传 `refForm` → `formId` 为 `undefined`，直接透传给 `xhy-form`，页面自身未做空值拦截或错误提示。（`src/views/form/subFormList.vue#L3`, `src/views/form/subFormList.vue#L29-L30`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页所有业务请求与交互均委托给共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`，内含 27 处 API 调用），具体接口触发时机与校验逻辑取决于该共享组件实现。（`src/views/form/subFormList.vue#L3-L4`）

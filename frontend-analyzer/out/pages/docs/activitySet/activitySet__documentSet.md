# `/activitySet/documentSet` — 活动管理 > 活动文档配置

- **`pageId`**：`activitySet__documentSet` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/pc/documentSet/documentSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L2052-L2060`

## 一、页面概览

该页面为「活动管理 / 活动文档配置」表单设计器包装页（`/activitySet/documentSet`，`meta.hidden: true`），左侧菜单默认隐藏，但路由守卫不按 `res.path` 拦截已登录管理员的 URL 直达。首屏在 `created` 调用局部混入 `requestDataMixins.getFormConfigMixin()`（经 Vuex 缓存与 `RequestCacheDecorator` 请求 `GET /admin/chamberConfig/formConfig`）获取 `activityDocForm` 表单 ID，并在表单 ID 就绪后挂载共享表单设计器组件 `comp__components__xhyForm__xhyForm`（`<xhy-form>`），所有字段增删改查交互均委托给 `<xhy-form>` 完成。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的 `/activitySet/documentSet`（默认隐藏子页），通常由活动文档或配置入口跳转访问。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/documentSet`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，并由 `getAddRoute` 依据后端返回的 `res.path` 决定左侧菜单显隐（默认不在左侧导航栏展示）。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 共享组件 `<xhy-form>` 外层容器仅在 `v-if="formConfig[selectObj.category]"`（即 `formConfig.activityDocForm` 非空）时渲染。
- 挂载 `<xhy-form>` 时固定传入 `:subject-type="0"`、`:showAddFieldBtn="true"`、`:show-columns="[]"`、`:defaultRequired="false"`、`:addfieldType="['expand']"`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页经局部混入 `requestDataMixins` 关联 4 个 `xhy-api` 后端接口（其中首屏实际触发 `GET /admin/chamberConfig/formConfig`），鉴权级别包含 `allowlist` 与 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` Bearer Token 校验；Axios 封装自动注入 `shId` / `branchId` 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件调用 `getFormConfigMixin()`；仅当 Vuex `requestDataObj.formConfig` 缓存未命中时发起后端请求 → 调用 `requestDataMixins.getFormConfigMixin()`，在 Vuex 无缓存时经 `RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1})` 携带 `shId` 请求 `GET /admin/chamberConfig/formConfig`，并将结果写入 Vuex `REQUEST_DATA_Obj`；随后提取 `activityDocForm` 赋值给 `this.formConfig`。（覆盖 `callId`: activitySet__documentSet__c001__getFormConfig）；结果：当返回的 `activityDocForm` 非空时，`v-if="formConfig[selectObj.category]"` 成立，渲染 `<xhy-form>`（`comp__components__xhyForm__xhyForm`）加载并编辑活动文档自定义表单配置。 （证据：`src/views/pc/documentSet/documentSet.vue#L3-L8`, `src/views/pc/documentSet/documentSet.vue#L33-L36`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[mixin_hook]** 条件：仅在通过局部混入 `requestDataMixins` 按需调用 `getAreaPhoneMixin`、`getRegionListMixin` 或 `getMemberLabelListMixin` 且对应 Vuex 缓存未命中时（`documentSet.vue` 页面自身未直接调用这 3 个混入方法） → 由于页面通过 `mixins: [mixin, requestDataMixins]` 引入全局字典混入，组件实例一并挂载了带 1 秒并发去重缓存（`RequestCacheDecorator`）与 Vuex 回填逻辑的国际区号、省市区与会员标签拉取方法。（覆盖 `callId`: activitySet__documentSet__c002__getPhoneArea, activitySet__documentSet__c003__regionList, activitySet__documentSet__c004__getTagGroupList）；结果：若调用则在未命中 Vuex 缓存时请求后端并分别回填 `REQUEST_DATA_Obj`（`phoneOptions`、`memberLabelOptions`）或 `regionList`；本页业务交互本身仅依赖 `getFormConfigMixin` 及 `<xhy-form>` 内部实现。 （证据：`src/views/pc/documentSet/documentSet.vue#L18`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__documentSet__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `activitySet__documentSet__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `activitySet__documentSet__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `activitySet__documentSet__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[vuex_write]** `REQUEST_DATA_Obj`：`getFormConfigMixin()` 在 Vuex 未命中时拉取表单配置并 commit `REQUEST_DATA_Obj` 缓存 `formConfig`。（`src/common/mixins/requestDataMixins.js#L35`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：当 `formConfig.activityDocForm` 存在时挂载共享表单配置组件 `<xhy-form>`（`subjectType=0`，允许新增 `expand` 类型字段）。（`src/views/pc/documentSet/documentSet.vue#L3-L8`）

- **边界/异常**：`getFormConfigMixin()` 返回结果中不包含 `activityDocForm` 或为空字符串 → `formConfig[selectObj.category]` 为假值，`<xhy-form>` 不会挂载，页面呈现空白且无错误提示。（`src/views/pc/documentSet/documentSet.vue#L3-L9`, `src/views/pc/documentSet/documentSet.vue#L33-L36`）
- **边界/异常**：`documentSet.vue` 自身引入 `requestDataMixins` 但未调用其中的 3 个其他字典方法 → `getAreaPhoneMixin`、`getRegionListMixin`、`getMemberLabelListMixin` 仅因局部 mixin 暴露在页面契约中，实际在 `documentSet.vue` 中不会被直接触发。（`src/views/pc/documentSet/documentSet.vue#L18`, `src/views/pc/documentSet/documentSet.vue#L33-L37`）

## 八、待核实项与不确定性

- 无显式不确定项。

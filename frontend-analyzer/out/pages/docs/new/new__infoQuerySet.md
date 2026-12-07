# `/new/infoQuerySet` — 信息发布 > 信息查询模版

- **`pageId`**：`new__infoQuerySet` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/infoQuery/infoQuerySet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L748-L755`

## 一、页面概览

「信息查询模版」页（/new/infoQuerySet）位于「信息发布 -> 信息查询模版」，本身不含任何接口调用，是一个纯容器页：created 中从 $route.query 读取 formId/infoId/title 后，把字段配置能力整体委托给共享组件 xhy-form（:subject-type="17" 固定信息查询主体类型、:form-types="['input','select','date','inputNum']" 限定可配置字段类型、:show-columns="['onShow', 'required']" 只展示显示/必填两列），并在 topRightSlot 中挂载 search-rule-vis（标题「信息查询设置」、subjectId=infoId）负责检索规则配置。左侧菜单显隐由后端 res.path 动态重算，但路由不按菜单路径拦截 URL 直达、也无 meta.adminPerm 限制，未登录一律重定向 /login。业务接口全部由这两个共享组件内部发起（xhy-form 内部 25 条接口调用），本页契约无 callId，backendAuthSummary 为 null。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 信息查询模版」进入 /new/infoQuerySet；实际业务入口是「信息查询」列表页（/new/infoQueryList）行内「配置」按钮 infoQuerySet(row)，携带 formId/infoId/title 跳转而来。
- **URL 参数**：formId=表单 ID（$route.query.formId，绑定 xhy-form 的 :form-id，决定配置哪个表单的字段）；infoId=信息查询模板 ID（$route.query.infoId，作为 search-rule-vis 的 :subjectId，用于绑定该模板的检索规则）；title=标题（$route.query.title，绑定 xhy-form 的 :show-title，同时作为页面语义标题）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/infoQuerySet`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，staticHidden: false，且未配置 meta.adminPerm、不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐在 permission.js 第 42–44 行的 getAddRoute 中按后端返回的 res.path 动态重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)；本路由无 adminPerm，退化为 !checkPathExistence——后端返回 /new/infoQuerySet 时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验；缺少 shId/adminId/Authorization 时 next({path: '/login', query}) 重定向
- 登录后动态路由由 router.addRoutes 全量注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm，adminPermGuardLevel 为 null），不依据后端返回的 res.path 决定 URL 直达是否放行，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 页面自身没有按钮、表单控件与事件绑定（模板只有 div + xhy-form），所有交互都在共享组件内部
- xhy-form 传参固定：:form-id="formId"、:subject-type="17"、:show-title="title"、:form-types="['input','select','date','inputNum']"、:show-columns="['onShow', 'required']"
- 右上角插槽 template v-slot:topRightSlot 没有任何 v-if/v-show 条件，search-rule-vis（title「信息查询设置」、:subjectType="17"、:subjectId="infoId"、class x-mr-10px）始终挂载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 {formId = '', infoId = '', title = ''} 并写入 data（this.formId / this.infoId / this.title）；本组件没有 mounted/activated 钩子，也不发起任何请求，首次渲染即把这三个值作为 props 传给共享组件。；结果：xhy-form 以 form-id 加载对应表单的字段配置（字段增删改/排序/显示与必填），search-rule-vis 以 subjectId=infoId 绑定该信息查询模板的检索规则配置入口。 （证据：`src/views/infoQuery/infoQuerySet.vue#L3-L9`, `src/views/infoQuery/infoQuerySet.vue#L31-L36`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__vis__searchRuleVis`（`src/components/vis/searchRuleVis.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体挂载共享表单配置器 xhy-form，字段增删改查、排序、显示/必填配置与保存等写操作全部由该组件内部承担（契约统计其内部有 25 条接口调用，如 src/api/xhyForm.js#getDataList、#getDataSourceOptions、#openDefaultPages、#previewStatFields 与 src/api/member.js#getPhoneArea、#regionList 等）。（`src/views/infoQuery/infoQuerySet.vue#L3-L9`）
- **[shared_component_open]** `comp__components__vis__searchRuleVis`：topRightSlot 挂载 search-rule-vis，提供「信息查询设置」的检索规则可视化配置入口；该组件自身无接口调用（apiCallCount=0），规则数据的读写由其内部或上层上下文完成。（`src/views/infoQuery/infoQuerySet.vue#L4-L8`）
- **[other]** `route-query（formId / infoId / title）`：页面组件自身不写 Vuex、不写 Storage、无定时器、无全局抽屉与跨页跳转；其 local mixin 在 data() 中通过 getLocal 只读 localStorage 的 branchId/haveBranch，computed 通过 mapGetters 读取 branchListMixin/chamberTypeMixin/chamberDisplayName，均为只读；页面自身的数据来源是 $route.query 的三个参数，分别透传给两个共享组件。（`src/views/infoQuery/infoQuerySet.vue#L31-L36`, `src/common/mixin.js#L25-L26`, `src/common/mixin.js#L286-L290`, `src/common/index.js#L9-L11`）

- **边界/异常**：直接以 URL 访问 /new/infoQuerySet 且未携带 query（无 formId/infoId/title） → created 的解构默认值为空串，formId/infoId/title 全为 ''，xhy-form 与 search-rule-vis 仍以空 props 挂载；页面没有任何前端提示或校验，无法定位具体信息查询模板（组件对空 form-id 的内部处理不在本页切片内）。（`src/views/infoQuery/infoQuerySet.vue#L31-L36`, `src/views/infoQuery/infoQuerySet.vue#L3-L8`）
- **边界/异常**：本页模板中不存在任何 @click/@change/@submit 事件绑定，methods 为空对象 → 页面自身没有可直接操作的用户流程，也没有未绑定的死代码方法；所有保存/取消/字段操作都由 xhy-form 与 search-rule-vis 组件内部的按钮触发。（`src/views/infoQuery/infoQuerySet.vue#L1-L11`, `src/views/infoQuery/infoQuerySet.vue#L41`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：xhy-form 以 conditional 确定性挂载，其内部 25 条接口（如 src/api/xhyForm.js#getDataList、#getDataSourceOptions、src/api/member.js#getPhoneArea 等）以及字段增删改、排序、显隐/必填保存逻辑均未在本页与 bundle 切片内展开；本页 0 个 callId，这些业务接口的鉴权由其内部调用决定。（`src/views/infoQuery/infoQuerySet.vue#L3-L9`）
- **[other]**（`refId=None`）：search-rule-vis（「信息查询设置」）的具体交互与数据读写不在本页模板与 bundle 切片内，契约记录其 apiCallCount 为 0，无法从本页判定其规则保存走哪个后端接口。（`src/views/infoQuery/infoQuerySet.vue#L4-L8`）

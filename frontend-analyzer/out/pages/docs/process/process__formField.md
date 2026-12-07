# `/process/formField` — 流程管理 > 表单设置

- **`pageId`**：`process__formField` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/form/formField.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3935-L3942`

## 一、页面概览

「表单设置」页（/process/formField，路由 name=formField）位于「流程管理 / 表单设置」，是流程表单、节点表单与打分表单的字段配置壳页面：本页模板自身不发起任何后端请求，字段增删改查、分页、用户可见与必填配置以及「模板配置」全部委托共享组件 xhy-form（该组件内部有 25 处接口调用点）。模板按 query 的 useTo 区分形态：useTo === 3（打分表单）开启分页编辑，useTo === 1 且 declarationId、nodeId 均非空时开启节点模板能力（显示字段ID列与「模板配置」按钮）。左侧菜单显隐由后端 res.path 动态重算，但该路由不在免登录 whiteList 内、进入须登录，且无 adminPerm 级别拦截、也不按后端菜单路径拦截 URL 直达。主要入口是「表单管理」列表行的「表单」按钮（携带 title/formId/useTo），证书流程页（/process/certProcessList）与会员「跟进分类」页（/user/memberFollowType）也会跳转进来（只带 title、formId）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 表单设置」进入 /process/formField（父路由 /process 的 meta.title=流程管理）；跨页跳转入口还有：/process/formList 列表行「表单」按钮 goToUpdateForm 携带 title、formId、useTo，/process/certProcessList 行内「表单」按钮 gotoForm（v-if=scope.row.formId）与 /user/memberFollowType「跟进分类」页行内「表单」按钮 goFormId 只携带 title、formId（不带 useTo、declarationId、nodeId）。
- **URL 参数**：formId=表单ID（this.$route.query.formId，直接作为 xhy-form 的 :form-id）；title=表单标题（this.$route.query.title，缺省空串，作为 xhy-form 的 :show-title）；useTo=表单用途（Number(useTo) || '' 归一；3 表示打分表单，可多页填写并开启分页；2 为流程表单，与节点表单一样按单页配置）；declarationId=项目申报ID（this.$route.query.declarationId || ''，仅与 nodeId 一起在 useTo === 1 时启用节点模板能力）；nodeId=流程节点ID（this.$route.query.nodeId || ''，同上，并作为 provide 注入的 nodeTemplateScope 返回值）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/formField`） · 静态隐藏：`False`
- 路由静态声明未加 hidden（meta 只有 title「表单设置」，既无 meta.hidden 也无 meta.adminPerm），其显示与否完全由运行时按后端菜单重算
- permission.js 的 getAddRoute 遍历本地路由树，对无 meta.adminPerm 的子路由按 child.meta.hidden = !checkPathExistence(role, route[i].path, menuPath(route[i], child)) 计算：后端返回的 res.path 命中 /process/formField 时左侧菜单显示，未返回时隐藏；该计算只回写 meta.hidden，仅影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 只对 whiteList.includes(to.path) 直接放行，其余路径要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺任一即 next({path:'/login'}) 重定向
- 登录后 loadChamberRoutes() 拉取后端菜单并 router.addRoutes 全量注册异步路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不存在按管理员级别拦截，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 页面主体只有一个 xhy-form（无 v-if 守卫），:form-id 直接绑定 query.formId，缺省时传空值，组件仍会挂载
- 分页编辑只在打分表单开启：:with-page="useTo === 3"
- 「显示字段ID」(:show-field-id) 与「模板配置」按钮 (:show-word-set) 仅在 nodeTemplateEnabled 为真时开启，nodeTemplateEnabled = useTo === 1 && Boolean(declarationId && nodeId)
- 「模板配置」的按钮文案为 word-set-text="模板配置"，提示为 word-set-tip「模板可同时使用节点表单字段和项目申报表单字段，请按字段模板 ID 配置。」
- provide 注入 nodeTemplateScope（返回函数）：nodeTemplateEnabled 为真时返回 { nodeId: this.nodeId }，否则返回 {}；由 xhy-form 内的「模板配置」弹窗 src/components/xhyForm/formSet/exportWordSet.vue 通过 inject 注入使用，在读取/保存 Word 模板（/form/getDocTemplate、/form/uploadDocTemplate）时把 nodeId 一并传给后端

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 从 this.$route.query 解构 title、formId、useTo 回填 data，并把 this.declarationId = this.$route.query.declarationId || ''、this.nodeId = this.$route.query.nodeId || ''、this.showTitle = title || ''、this.useTo = Number(useTo) || ''；随后渲染 xhy-form 时传入 :form-id="formId"、:show-title="showTitle"、:with-page="useTo === 3"、:use-to="useTo"、:show-field-id / :show-word-set="nodeTemplateEnabled"。；结果：确定 xhy-form 的 formId / showTitle / useTo，并据此决定是否分页（useTo === 3）与是否开放节点模板能力（useTo === 1 且 declarationId、nodeId 均非空），组件挂载后由其内部发起字段配置相关接口（本页自身不发包）。 （证据：`src/views/process/form/formField.vue#L33-L41`, `src/views/process/form/formField.vue#L4-L7`, `src/views/process/form/formField.vue#L29-L31`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面唯一主体是共享组件 xhy-form（src/components/xhyForm/xhyForm.vue），字段新增/编辑/排序/删除、用户可见与必填配置、分页与「模板配置」等全部写操作都由该组件承担，其内部共 25 处接口调用点（如 src/api/xhyForm.js#getDataList、src/api/xhyForm.js#getDataSourceOptions、src/api/member.js#regionList 等，实际发起随交互与条件而定，并非挂载即全部发起）；本页不直接调用任何后端接口。（`src/views/process/form/formField.vue#L4-L7`, `src/views/process/form/formField.vue#L11`）

- **边界/异常**：URL 未携带 formId（如直接在地址栏访问 /process/formField） → this.formId 为 undefined，xhy-form 收到的 :form-id 为空值；本页没有任何校验或提示分支，最终渲染结果完全取决于组件对空 formId 的处理。（`src/views/process/form/formField.vue#L35`, `src/views/process/form/formField.vue#L4`）
- **边界/异常**：URL 未携带 useTo 或 useTo 不是数字（/process/certProcessList 与 /user/memberFollowType 页跳转只带 title、formId） → Number(useTo) || '' 得到空串，:with-page（useTo === 3）为 false，按单页配置渲染；nodeTemplateEnabled 亦为 false，隐藏字段ID列与「模板配置」按钮。（`src/views/process/form/formField.vue#L40`, `src/views/process/form/formField.vue#L29-L31`, `src/views/process/certProcess/certProcessList.vue#L238-L247`）
- **边界/异常**：useTo === 1 但 declarationId 或 nodeId 缺一（节点模板条件不成立） → Boolean(declarationId && nodeId) 为 false，nodeTemplateEnabled 为 false：不显示字段ID列与「模板配置」，provide 的 nodeTemplateScope 返回 {}。（`src/views/process/form/formField.vue#L16-L18`, `src/views/process/form/formField.vue#L29-L31`）
- **边界/异常**：useTo === 3（打分表单） → 开启 with-page（:with-page="useTo === 3"），xhy-form 按多页填写形态渲染（源码注释：3 表示打分表单，可多页填写）。（`src/views/process/form/formField.vue#L3-L4`, `src/views/process/form/formField.vue#L39-L40`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页全部字段配置交互（字段新增/编辑/排序/删除、用户可见与必填、分页、模板配置）都由共享组件 xhy-form 内部实现，其内部按钮、弹窗与 25 处接口调用未在本页入口切片内展开；本页模板没有 @click / @change 绑定，因此不虚构用户操作流。（`src/views/process/form/formField.vue#L1-L9`）
- **[runtime_dependent]**（`refId=None`）：nodeTemplateEnabled 依赖 query.declarationId 与 query.nodeId，但本仓库内三处跳转到 /process/formField 的代码（formListManage、certProcessList、memberFollowType）都没有携带这两个参数，节点表单（useTo=1）的真实入口可能来自仓库外（如 H5 或后端菜单拼接），无法仅凭本页切片确认。（`src/views/process/form/formField.vue#L36-L37`, `src/views/process/form/formField.vue#L29-L31`, `src/views/process/form/formListManage.vue#L190-L197`, `src/views/process/certProcess/certProcessList.vue#L238-L247`, `src/views/member/memberFollow/memberFollowType.vue#L172-L181`）

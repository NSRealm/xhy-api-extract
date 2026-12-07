# `/expert/expertField` — 专家管理 > 专家字段

- **`pageId`**：`expert__expertField` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/expertField.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3303-L3310`

## 一、页面概览

「专家字段」页（/expert/expertField）位于「专家管理 -> 专家字段」，是专家资料表单的字段配置壳容器：created 里通过 getFormConfigMixin 取 /admin/chamberConfig/formConfig 拿到 expertForm（专家表单 ID），再以 :form-id 挂载共享组件 xhy-form，由它承担字段的新增、编辑、排序、显隐与必填配置；顶部插槽在 Number(pageFlag) === 26 的页上挂 sync-apply-info-fields，把入会申请字段同步进专家表单，同步完成事件 @synced 会回调本页 reloadFields → $refs.fieldForm.getConfigList() 刷新当前分页字段。左侧菜单显隐由后端 res.path 重算（只影响导航），已登录用户可直接用 URL 直达；页面自身代码只发起字典级的 formConfig 请求；挂载后的共享组件会自行发起分页/字段列表等内部请求，这些不计入本页 apiCalls。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 专家字段」进入 /expert/expertField（异步路由表 asyncRouterMap 注册，非 iframe 入口）；已登录用户也可在地址栏直接输入该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertField`） · 静态隐藏：`False`
- 路由静态未隐藏：router/index.js 中该路由的 meta 只声明 title: '专家字段'（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 重算：无 meta.adminPerm 时取 child.meta.hidden = !checkPathExistence(role, '/expert', '/expert/expertField')（L42-L44），即后端 ChamberDetail 下发的 res.path 里含该二级路径时左侧菜单显示、未下发时隐藏；父级「专家管理」目录的 hidden 由子项聚合决定（L45-L49）
- 该重算只影响左侧导航显隐，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入前端 whiteList（permission.js L158 的 whiteList.includes(to.path) 判断不成立），进入前必须有登录态
- 未登录时（getShId / getAdminId / getAuthorization 任一为空）由 L160-L168 重定向到 /login，hiddenXhy === '1' 时附带 query.type=1
- 已登录后由 L180 调用 loadChamberRoutes：L74-L77 拉取 ChamberDetail，L100 用 res.path 计算 meta.hidden，L117 把全量 addRouter（asyncRouterMap）注册进路由表；beforeEach 只用 to.matched[].meta.adminPerm 做管理员级别拦截（L173-L176）；本路由未声明 meta.adminPerm，因此后端是否下发该菜单路径都不影响地址栏直达
- 无 proRouter 物理裁剪门槛（productNot 为空），注册后即可直达

### 2.3 页内控件门控（`uiElementGuards`）
- 主体配置器 xhy-form 仅在 formConfig.expertForm 非空时渲染（v-if="formConfig.expertForm"），并固定透传 :form-id、show-title="专家字段"、:with-page="true"、:subject-type="28"、:isRefField="true"、:showAddFieldBtn="true"、:show-columns="['onShow', 'editable', 'required']"、:addfieldType="[]"、:addMemberFieldConfig="{saveWithId: false, ignoreJoin: true}"
- topRightSlot 里的 sync-apply-info-fields 仅在 Number(pageFlag) === 26 的页上渲染，并固定传 :member-type="1"、:form-id="formConfig.expertForm"、:page-id="pageId"（pageId / pageFlag 由 xhy-form 的 topRightSlot 作用域参数提供）
- 页面没有按分会或产品版本裁剪的按钮；页面标题「专家字段」由 xhy-form 的 show-title 透传，不是独立按钮

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联的 1 条接口 /admin/chamberConfig/formConfig 在后端 v1 契约中匹配到 xhy-api 服务路由，鉴权链为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；令牌由全局 Axios 在顶层窗口注入 Authorization 头，并按 FE-HTTP-02/FE-HTTP-03 自动附加 shId 公共参数与 MD5 sign + signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（若 Vuex requestDataObj.formConfig 已有缓存则直接命中，否则才发包请求） → async created 中 await this.getFormConfigMixin() 取 /admin/chamberConfig/formConfig（传 shId=this.$getShId()）：先读 Vuex requestDataObj.formConfig，命中则直接返回不发请求；未命中时经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 请求，res?.data || {} 后 commit('REQUEST_DATA_Obj', {...requestDataObj, formConfig: res}) 回填缓存。随后把返回值映射为 this.formConfig = { userForm: formConfig.userForm || '', expertForm: formConfig.expertForm || '' }。（覆盖 `callId`: expert__expertField__c001__getFormConfig）；结果：expertForm 非空时 v-if="formConfig.expertForm" 成立，共享组件 xhy-form 以该表单 ID 渲染「专家字段」配置界面（开启 onShow / editable / required 三列、分页模式、可新增字段）；expertForm 为空则主体不渲染。 （证据：`src/views/expert/expertField.vue#L1-L6`, `src/views/expert/expertField.vue#L40-L47`, `src/common/mixins/requestDataMixins.js#L27-L37`）

## 四、用户核心交互流

### 同步入会申请字段并刷新专家字段配置（`flow_sync_apply_info_fields`）
- **触发入口**：`sync-apply-info-fields 同步完成事件` / `@synced="reloadFields"`（`src/views/expert/expertField.vue#L7-L15`）
- **前置条件**：xhy-form 已渲染（formConfig.expertForm 非空）且当前页 Number(pageFlag) === 26，否则 topRightSlot 内不渲染该组件；同步动作本身（选 applyTypes、确认同步）由共享组件 sync-apply-info-fields 内部完成，同步成功后向父组件 emit('synced')
  1. 条件：仅在共享组件抛出 synced 事件且 this.$refs.fieldForm 存在时 → 执行 reloadFields()：本页不直接发请求，而是调用子组件方法 this.$refs.fieldForm.getConfigList()，由 xhy-form 按当前分页与 tab 重新拉取字段配置列表。 → 结果：专家字段列表刷新为同步后的最新配置；若 this.$refs.fieldForm 为空（防御性判空，正常链路不可达）则方法内 if 不成立，不做任何刷新。 （`src/views/expert/expertField.vue#L48-L54`, `src/views/expert/expertField.vue#L8-L14`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertField__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__syncApplyInfoFields`（`src/components/xhyForm/syncApplyInfoFields.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体挂载共享表单配置器 xhy-form（ref="fieldForm"），专家字段的新增、编辑、排序、显隐与必填配置等写操作全部由该组件内部承担；组件文件内静态统计有 25 处接口调用点（apiCallCount=25，含字段/分页的增删改与列表、数据源等读取），挂载本页时组件还会在自身 created 里发起 getConfigList 等内部请求，这些调用点均不计入本页 apiCalls（本页只统计页面自身发起点）。（`src/views/expert/expertField.vue#L3-L6`, `src/components/xhyForm/xhyForm.vue#L1385-L1393`）
- **[shared_component_open]** `comp__components__xhyForm__syncApplyInfoFields`：在 Number(pageFlag) === 26 的页上于 xhy-form 的 topRightSlot 挂载入会申请字段同步组件，:member-type="1"、:form-id="formConfig.expertForm"，同步成功后通过 @synced 让父页刷新字段列表。（`src/views/expert/expertField.vue#L7-L15`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 未命中缓存时把 /admin/chamberConfig/formConfig 的返回值 commit 进 Vuex 的 requestDataObj.formConfig，作为跨页共享的全局字典缓存。（`src/common/mixins/requestDataMixins.js#L33-L36`）

- **边界/异常**：/admin/chamberConfig/formConfig 返回里没有 expertForm（expertForm 为空字符串） → formConfig.expertForm 为 '' → v-if="formConfig.expertForm" 不成立，xhy-form 与其中的 sync-apply-info-fields 都不渲染，页面只剩外层空容器。（`src/views/expert/expertField.vue#L3`, `src/views/expert/expertField.vue#L43-L46`）
- **边界/异常**：Vuex requestDataObj.formConfig 已存在（同一会话内已拉过） → getFormConfigMixin 里 if (resData) return resData 直接返回缓存，本次进入页面不再发起 /admin/chamberConfig/formConfig 请求。（`src/common/mixins/requestDataMixins.js#L28-L30`）
- **边界/异常**：当前 tab 的 pageFlag 不是 26（pageFlag 取当前专家表单分页的 flag；专家表单「个人信息」页的 flag 固定为 26，见 expertEdit.vue 的 PERSON_PAGE_FLAG = 26） → topRightSlot 作用域里的 v-if="Number(pageFlag) === 26" 不成立，不同步入会申请字段，只保留字段配置能力。（`src/views/expert/expertField.vue#L7-L9`, `src/views/expert/expertEdit.vue#L131`）
- **边界/异常**：reloadFields 的防御性判空分支（@synced 事件只能由 xhy-form 内部的 sync-apply-info-fields 发出，正常链路下 xhy-form 必然已挂载，该分支实际不可达） → 若 this.$refs.fieldForm 为空（如组件销毁过程中 ref 已置空）则 if 不成立，直接返回，不调用 getConfigList，也不会抛错。（`src/views/expert/expertField.vue#L48-L54`）
- **边界/异常**：getFormConfigMixin 的底层请求失败（网络 / HTTP 异常，含 401、556 会话过期） → 异常先在 axios 响应拦截里处理：网络错误弹「后台不能连接…」，401/556 触发登录过期登出流程；随后 http.get reject。但 RequestCacheDecorator → FetchCache.getData 的 catch 只 console.error 并把异常吞掉，最终 resolve 空数组 []，因此 async created 的 await 不会中断、也没有未捕获 rejection：res?.data || {} 得 {}，created 继续执行，把空对象 {} 作为 formConfig commit 进 Vuex 并把 this.formConfig 置为 { userForm: '', expertForm: '' }，xhy-form 不渲染；由于空对象 {} 为真，同一会话内再次进入会命中该空缓存而不再请求。业务 errno≠0（非 496/401/556）时 http.get 仍 resolve 且不再弹错误提示，直接取 res.data（缺失时为空对象）。（`src/common/mixins/requestDataMixins.js#L32-L36`, `src/api/FetchCache.js#L169-L196`, `src/views/expert/expertField.vue#L40-L47`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：专家字段的增删改查、排序、显隐与必填配置（含 refMethods getConfigList 与组件文件内 25 处接口调用点）全部封装在共享组件 xhy-form 内；入会申请字段同步的 applyTypes / syncApplyInfoFields 两个接口封装在 sync-apply-info-fields 内。二者内部交互未在本页入口切片中展开，本叙述只覆盖到挂载参数与回调链路。（`src/views/expert/expertField.vue#L3-L15`）
- **[other]**（`refId=None`）：页面把 show-columns、addfieldType、addMemberFieldConfig({saveWithId: false, ignoreJoin: true})、isRefField、subject-type=28 等参数透传给 xhy-form，这些开关具体的界面表现（列头、可加字段类型、保存时是否带 id）由组件内部实现决定，本页只有传参证据。（`src/views/expert/expertField.vue#L3-L6`）

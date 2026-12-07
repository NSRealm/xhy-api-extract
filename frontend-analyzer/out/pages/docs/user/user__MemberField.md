# `/user/MemberField` — 会员管理 > 会员字段

- **`pageId`**：`user__MemberField` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/memberField.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1190-L1198`

## 一、页面概览

「会员字段」页（/user/MemberField）位于「会员管理 -> 会员字段」，是协会自定义个人会员与单位会员信息表单字段的壳容器页面。页面在左侧菜单中的显隐受后端 res.path 匹配控制，但不限制已登录用户通过 URL 直达，亦无 adminPerm 级别限制。页面初始化时通过 /admin/chamberConfig/formConfig 获取个人/单位会员对应的 formId，核心字段增删改查与排序能力委托给共享组件 xhy-form，并通过顶部插槽提供会员类型切换以及条件挂载的 sync-apply-info-fields 入会申请字段同步能力。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「会员管理 -> 会员字段」进入 /user/MemberField，也可由已登录用户直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/MemberField`） · 静态隐藏：`False`
- 路由未设置静态隐藏（staticHidden: false）
- 左侧导航菜单显隐由后端接口返回的 res.path 匹配 /user/MemberField 计算 meta.hidden 决定（仅影响左侧菜单展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 主体表单配置器 xhy-form 仅在 formId 非空时渲染（v-if="formId"），并绑定 :key="memberType === 1 ? 'personal' : 'company'"
- 右上角会员类型下拉选项按协会权限裁剪：个人会员受 v-if="$allowMemberType(1)" 控制，单位会员受 v-if="$allowMemberType(2)" 控制
- 「同步入会申请字段」组件 sync-apply-info-fields 仅在 syncMemberType(topRight.pageFlag) 返回非 0 时渲染：仅个人会员的个人信息页（pageFlag===26，返回 1）与单位会员的单位信息页（pageFlag===25，返回 2）显示，代表人信息页等场景返回 0 不显示
- 列头「用户可编辑」后的提示图标（文案：申请会员变更时不受此字段控制）仅在 memberType === 2 && [26, 27].includes(Number(pageFlag)) 时展示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（均来自 requestDataMixins），观察到 allowlist 与 Spring Security Token 鉴权（org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager）；共享组件 xhy-form 与 sync-apply-info-fields 内部另行发起各自的表单字段及同步接口请求。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（若 Vuex requestDataObj.formConfig 已有缓存则直接命中，否则发包请求） → 调用 requestDataMixins 的 getFormConfigMixin 拉取 /admin/chamberConfig/formConfig，提取 companyMemberForm 与 personalMemberForm 两个表单 ID，依据 this.$fixedMemberType() || 1 初始化默认 memberType，并设置当前 formId 以挂载共享组件 xhy-form（及符合条件时的 sync-apply-info-fields）。（覆盖 `callId`: user__MemberField__c001__getFormConfig）；结果：确定当前展示的个人/单位会员 formId，渲染 xhy-form 字段配置界面（开启 onShow/editable/required 三列与分页模式）。 （证据：`src/views/member/memberList/memberField.vue#L3-L18`, `src/views/member/memberList/memberField.vue#L89-L97`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[mixin_hook]** 条件：仅在运行期调用本地混入 requestDataMixins 的其余字典拉取方法且对应 Vuex 缓存未命中时（memberField.vue 入口代码仅直接调用 getFormConfigMixin，以下三项由混入提供按需能力） → 通过 requestDataMixins 提供 getAreaPhoneMixin（/admin/region/allAreaMobileCode）、getRegionListMixin（/admin/region/regionList）与 getMemberLabelListMixin（/admin/tag/groupList），未命中缓存时经 RequestCacheDecorator(cacheTimeSec: 1) 请求后端并写入 Vuex。（覆盖 `callId`: user__MemberField__c002__getPhoneArea, user__MemberField__c003__regionList, user__MemberField__c004__getTagGroupList）；结果：缓存命中直接返回 Vuex 数据，未命中时拉取后端字典并回填 Vuex 供后续复用。 （证据：`src/views/member/memberList/memberField.vue#L63`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 切换个人会员/单位会员字段表单（`flow_switch_member_type`）
- **触发入口**：`会员类型下拉选择（个人会员 / 单位会员）` / `@change="changeMemberType"`（`src/views/member/memberList/memberField.vue#L8-L11`）
- **前置条件**：formId 非空（xhy-form 已挂载）；目标会员类型在 $allowMemberType(1/2) 允许范围内
  1. 条件：无条件 → 先将 this.formId 置空卸载当前 xhy-form，等待 await this.$nextTick() 完成 DOM 更新后，按新的 memberType 重新赋值为 personalMemberFormId 或 companyMemberFormId。 → 结果：触发 xhy-form 重建并加载新会员类型对应的表单分页与字段配置，同时重新计算 sync-apply-info-fields 显示状态与「用户可编辑」提示。 （`src/views/member/memberList/memberField.vue#L3-L34`, `src/views/member/memberList/memberField.vue#L106-L113`）

### 同步入会申请字段并刷新配置列表（`flow_sync_apply_info_fields`）
- **触发入口**：`sync-apply-info-fields 同步完成事件` / `@synced="reloadFields"`（`src/views/member/memberList/memberField.vue#L12-L18`）
- **前置条件**：当前处于个人会员个人信息页（memberType===1 && pageFlag===26）或单位会员单位信息页（memberType===2 && pageFlag===25）
  1. 条件：仅在 this.$refs.fieldForm 存在时 → 监听子组件 sync-apply-info-fields 抛出的 synced 事件，调用 reloadFields() 并执行 this.$refs.fieldForm.getConfigList() 刷新字段配置列表。 → 结果：重新拉取当前分页的会员字段配置，实时呈现同步后的字段列表。 （`src/views/member/memberList/memberField.vue#L12-L18`, `src/views/member/memberList/memberField.vue#L130-L134`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__MemberField__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__MemberField__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__MemberField__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__MemberField__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__syncApplyInfoFields`（`src/components/xhyForm/syncApplyInfoFields.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体挂载共享表单配置组件 xhy-form，承担字段新增、编辑、排序、显隐与必填配置等核心写操作。（`src/views/member/memberList/memberField.vue#L3-L34`）
- **[shared_component_open]** `comp__components__xhyForm__syncApplyInfoFields`：在个人会员 pageFlag=26 或单位会员 pageFlag=25 时挂载入会申请字段同步组件，同步成功后触发父组件刷新字段列表。（`src/views/member/memberList/memberField.vue#L12-L18`, `src/views/member/memberList/memberField.vue#L119-L134`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：首次调用 getFormConfigMixin 未命中缓存时，将 /admin/chamberConfig/formConfig 返回值写入 Vuex 缓存。（`src/common/mixins/requestDataMixins.js#L33-L35`）

- **边界/异常**：/admin/chamberConfig/formConfig 未返回对应会员类型的 formId → this.formId 为空字符串，v-if="formId" 不成立，xhy-form 主体不渲染。（`src/views/member/memberList/memberField.vue#L3`, `src/views/member/memberList/memberField.vue#L92-L96`）
- **边界/异常**：单位会员模式下位于代表人信息页（pageFlag===26）或联络人信息页（pageFlag===27） → syncMemberType 返回 0，隐藏 sync-apply-info-fields 同步按钮（避免误同步）；同时「用户可编辑」表头展示提示「申请会员变更时不受此字段控制」。（`src/views/member/memberList/memberField.vue#L24-L31`, `src/views/member/memberList/memberField.vue#L115-L128`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面核心字段增删改查与入会字段同步逻辑封装在共享组件 xhy-form（含 27 个内部接口调用）与 sync-apply-info-fields（含 applyTypes、syncApplyInfoFields 接口）中，其内部交互细节未展开在本页入口切片内。（`src/views/member/memberList/memberField.vue#L3-L18`）

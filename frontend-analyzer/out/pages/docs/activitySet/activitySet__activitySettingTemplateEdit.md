# `/activitySet/activitySettingTemplateEdit` — 活动管理 > 编辑活动模板配置

- **`pageId`**：`activitySet__activitySettingTemplateEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2070-L2078`

## 一、页面概览

该页面为「活动管理 / 编辑活动模板配置」页（`/activitySet/activitySettingTemplateEdit`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，但页面脚本在 `created` 阶段会拦截分支机构账号（`branchIdMixin` 为真时提示并返回）。首屏依据 `query.id` 并行拉取模板详情、默认配置、标签分组列表及已上线服务窗口列表，通过「参会设置 / 活动报名 / 活动签到 / 活动界面」四大 Tab 及 `set-point-rule`、`xhy-form`、`pay-set`、`RichTextDrawer` 等共享组件完成全量模板配置；支持跳转标签设置与模板工具栏配置页，并经 `POST /admin/activitySettingTemplate/{*}/saveSettings` 持久化保存。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 编辑活动模板配置」（`/activitySet/activitySettingTemplateEdit`），菜单静态隐藏，通常从「活动模板列表」（`/activitySet/activitySettingTemplateList`）携带 `?id=<模板ID>` 跳转进入。
- **URL 参数**：`query.id`：必填，活动配置模板 ID；若 `XhyUtils.isIdEmpty(id)` 成立则提示「模板不存在」并调用 `returnBack()` 关闭页签返回上一页。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activitySettingTemplateEdit`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/activitySettingTemplateEdit` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。
- 页面内部在 `created()` 中执行总会视角门禁：当 `this.branchIdMixin` 为真（分支机构视角）时，弹出 warning「仅总会可配置活动模板」并调用 `this.returnBack()` 退回。

### 2.3 页内控件门控（`uiElementGuards`）
- 「报名设置」单选组与「单位报名」开关仅在 `detail.activityType === 1`（现场活动）时渲染；当 `settings.canCompanyRegister` 开启时额外展示「员工报名被单位审核」开关。
- 「活动可见」及人数/加分规则/报名须知区域仅在 `showAttendPublic`（即 `Number(joinType) !== 4`，非「不用报名」）时渲染；「人数显示」开关仅在 `settings.registrationNum` 有值时渲染。
- 「允许多人报名」与「申领企业码」表单项受全局功能开关 `v-if="!$hasOverseas"` 控制（海外版隐藏）；开启 `settings.canMultiRegister` 时才渲染「限报人数」输入框。
- 「审核后缴费」开关仅在 `showPayAfterAudit`（`Number(settings.needAudit) !== 0`）时渲染。
- 「报名表单」子 Tab 中的 `xhy-form` 仅在 `!XhyUtils.isIdEmpty(detail.formId)` 时渲染；「报名缴费」子 Tab 中的 `pay-set` 仅在 `payReady`（模板详情与默认配置加载完毕）后渲染。
- 「报名缴费」内：开票项目名称输入框受 `v-if="invoiceNameInputVisible"` 切换；「特惠单位」抵扣金额与「单位清单」按钮仅在 `isCompanyDiscountEnabled(paySetObj)` 成立时渲染；「团购优惠」配置面板仅在 `settings.groupDiscountEnable` 为真时渲染，其中折扣输入框仅在 `Number(settings.groupPreferType) === 1` 时渲染。
- 「活动签到」Tab 中：「自动发证条件」仅在 `showCertAwardSettings`（`Number(joinType) !== 4`）时渲染（且仅当 `Number(settings.needSign) === 1` 时追加「签到成功后自动颁发」选项）；签到配置表单仅在 `showCheckInSettings`（`Number(joinType) === 1 && detail.activityType !== 3`）时渲染，否则显示空提示；「签到动作」与「签到定位限制」仅在 `isUserScanSignMethod`（用户扫签到码）时渲染，范围输入框仅在 `Number(settings.gps) === 1` 时渲染；「签退定位限制」仅在 `showCheckoutGps`（`[1, 6].includes(detail.activityType)`）时渲染。
- 「活动界面」Tab 中：「简单展示人员」开关受 `v-show="settings.showRegisters"` 控制；「按钮显示文字」输入框仅在 `settings.memberServiceId` 有值时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.branchIdMixin` 为真时 → 判定为分支机构账号，弹出 warning「仅总会可配置活动模板」并调用 `this.returnBack()` 退回上一页，终止后续所有初始化接口调用。；结果：关闭当前标签页并返回上一路由。 （证据：`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L819-L825`）
2. **[created]** 条件：仅在 `!this.branchIdMixin` 且 `!XhyUtils.isIdEmpty(this.$route.query.id)` 时 → 执行 `loadDetail()`，开启 `pageLoading`，通过 `Promise.all` 并行调用 `activitySettingTemplateDetail(id)` 与 `activitySettingTemplateDefaults()` 拉取模板详情和平台默认配置。（覆盖 `callId`: activitySet__activitySettingTemplateEdit__c001__activitySettingTemplateDetail, activitySet__activitySettingTemplateEdit__c002__activitySettingTemplateDefaults）；结果：合并默认配置与模板快照生成 `this.settings`，执行 `normalizeBooleanSettings()` 将 0/1 开关转为布尔值，初始化 `signUpCardConfig`，置 `payReady = true` 以渲染 `pay-set`，并依据 `detail.formId` 渲染 `xhy-form`；结束时关闭 `pageLoading`。 （证据：`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L826`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L831-L879`）
3. **[created]** 条件：仅在 `!this.branchIdMixin` 时（与 `loadDetail` 并行发起） → 执行 `fetchTagGroups()`（传 `page: 1, size: 0, shId` 调用 `getTagGroupList`）与 `fetchMemberServiceList()`（传 `shId` 调用 `memberServeList`）。（覆盖 `callId`: activitySet__activitySettingTemplateEdit__c003__getTagGroupList, activitySet__activitySettingTemplateEdit__c004__serveList）；结果：填充黑名单标签下拉选项 `tagGroups`（取 `res.data.list`）与关联服务窗口选项 `memberServiceList`（仅保留 `item.publishStatus` 为真的已上线服务窗口）。 （证据：`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L827-L828`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L880-L898`）

## 四、用户核心交互流

### 编辑免责声明、报名通告或取消报名须知（`edit_notice_rich_text`）
- **触发入口**：`点击编辑（免责声明 / 报名通告 / 取消报名须知）` / `@click="openNotice('disclaimer' | 'registrationNotice' | 'cancelNotice')" / RichTextDrawer @confirm="saveNotice"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L175-L206`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L613-L621`）
- **前置条件**：当前位于「活动报名 / 报名设置」子 Tab。
  1. 条件：无条件 → `openNotice(key)` 将当前对应字段内容载入 `noticeDrawer.content` 并打开共享抽屉组件 `RichTextDrawer`（`comp__components__util__RichTextDrawer`）。 → 结果：展示富文本编辑抽屉供管理员修改对应声明或须知内容。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L899-L903`）
  2. 条件：点击抽屉确认触发 `@confirm` 时 → `saveNotice()` 将富文本内容回写到 `this.settings[this.noticeKey]` 并关闭抽屉（暂存至本地表单状态，随整页「保 存」一并提交）。 → 结果：本地 `settings` 对应文案更新且关闭抽屉。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L904-L907`）

### 配置模板通行证样式（`configure_pass_card_dialog`）
- **触发入口**：`通行证设置 / 确 定` / `@click="openPassCardDialog" / @click="savePassCardConfig"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L530`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L623-L639`）
- **前置条件**：当前位于「活动签到 / 通行证」子 Tab。
  1. 条件：无条件 → `openPassCardDialog()` 确保 `signUpCardConfig` 已初始化并拷贝到 `passCardForm`，打开通行证设置弹窗，可调整主题颜色、显示会员身份与显示会费到期开关；点击「确 定」调用 `savePassCardConfig()` 将配置写回 `settings.signUpCardConfig` 并关闭弹窗。 → 结果：仅更新本地模板快照中的通行证配置，不单独调用后端活动接口。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L909-L917`）

### 配置报名缴费、开票项目名称与特惠单位清单（`configure_fee_invoice_and_company_discount`）
- **触发入口**：`+ 添加 / 特惠单位开关 / 单位清单` / `@click="showInvoiceNameInput" / @change="handleCompanyDiscountSwitchChange" / @click="openCompanyListDialog" / @click="confirmCompanyList"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L255-L377`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L641-L652`）
- **前置条件**：`payReady` 为真，共享组件 `pay-set`（`comp__components__xhyPaySet__paySet`）已挂载。
  1. 条件：在 `pay-set` 插槽内增删开票项目名称或调整优惠开关时 → 通过 `showInvoiceNameInput` / `confirmInvoiceName` / `removeInvoiceName` 校验并维护逗号分隔的 `paySetObj.invoiceName`（禁含英文逗号、去重、总长 ≤ 255）；通过 `handleCompanyDiscountSwitchChange` 开关特惠单位（开启恢复 `lastCompanyDiscount`，关闭置 `null`）；点击「单位清单」打开弹窗编辑 `companyListDraft` 并在确认时写回 `paySetObj.companyDiscountCompanies`。 → 结果：更新 `pay-set` 组件内的 `paySetObj` 与本地团购/会员/任职折扣字段，待点击整页「保 存」提交。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L964-L1039`）

### 调整参会/报名规则、加分规则与报名表单（`configure_registration_rules_and_form`）
- **触发入口**：`报名审核下拉 / 活动人数 / 限报人数 / 活动加分规则 / 报名表单` / `@change="handleNeedAuditChange" / @input="handleRegistrationNumChange" / @input="handleMaxMultiRegisterNumChange"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L52-L77`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L104-L130`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L236-L248`）
- **前置条件**：模板详情加载完成。
  1. 条件：修改报名审核、人数限制、积分规则或切换至「报名表单」子 Tab 时 → 当报名审核切换为 `0`（免审）时，`handleNeedAuditChange` 同步将 `settings.payAfterAudit` 清零为 `false`；活动人数校验为正整数且 ≤ 30000，限报人数校验为正整数；通过共享组件 `set-point-rule` 选择加分规则 ID，通过 `xhy-form` 维护模板关联报名表单字段。 → 结果：联动约束本地模板表单字段值，或在 `xhy-form` 内直接维护模板表单配置。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L761-L818`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L938-L960`）

### 跳转标签设置页维护黑名单标签（`navigate_to_tag_management`）
- **触发入口**：`标签设置` / `@click="goLabel"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L228-L230`）
- **前置条件**：当前位于「活动报名 / 报名设置」子 Tab。
  1. 条件：无条件 → 执行 `goLabel()`，调用 `this.$router.push({ name: 'tagManagement' })` 跳转至标签管理页。 → 结果：路由切换至标签管理页。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L918-L920`）

### 跳转活动模板工具栏配置页（`navigate_to_template_icon_list`）
- **触发入口**：`工具栏配置` / `@click="goSetActivityIcon"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L543-L546`）
- **前置条件**：`!XhyUtils.isIdEmpty(this.detail.id)`（模板 ID 存在）。
  1. 条件：仅在 `!XhyUtils.isIdEmpty(this.detail.id)` 时（否则提示「模板不存在」） → 执行 `goSetActivityIcon()`，调用 `this.$router.push` 跳转至 `/activitySet/activityTemplateIconList` 并携带 `query: { id: this.detail.id }`。 → 结果：进入该模板独立的工具栏配置页（工具栏项在目标页内即改即存）。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L922-L933`）

### 校验并保存活动模板配置（`save_template_settings`）
- **触发入口**：`保 存` / `@click="saveSettings"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L608`）
- **前置条件**：已通过 `validateCompanyDiscount()` 校验（开启特惠单位时优惠金额 ≥ 0 且单位清单非空）。
  1. 条件：仅在 `validateCompanyDiscount()` 返回 `true` 时（失败会提示警告并自动切到 `registrationSubTab = 'fee'`） → 置 `saveLoading = true`，经 `buildSaveSettings()` 规范化 `paySet`（同步 `wxPay`、逗号化 `invoiceName` 与 `companyDiscountCompanies`）、清空旧时段 `regPayStartTime`/`regPayEndTime`、删除 `attendScene`、修正整数与免审 `payAfterAudit=false`，调用 `activitySettingTemplateSaveSettings(this.detail.id, { settings })` 保存模板配置。（`callId`: activitySet__activitySettingTemplateEdit__c005__activitySettingTemplateSaveSettings） → 结果：保存成功后提示「保存成功」并调用 `this.returnBack()` 关闭页签返回上一页；异常且非业务错误码时提示「保存失败」，`finally` 关闭 `saveLoading`。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1041-L1124`）

### 取消并返回上一页（`return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L609`）
  1. 条件：无条件 → 调用 mixin 方法 `returnBack()` 关闭当前 TagView 并执行 `this.$router.go(-1)`。 → 结果：返回上游页面（通常为活动模板列表页）。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L609`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activitySettingTemplateEdit__c001__activitySettingTemplateDetail` | 初始化/加载 | `GET /admin/activitySettingTemplate/{*}` | `cf3af1ddce7dabb32253ea9d9b8ef2c7ef34748b0a1179c3b340c47e9633a85d` | if (XhyUtils.isIdEmpty(id)) { this.$message.warning('模板不存在') return this.returnBack() } | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L840` |
| `activitySet__activitySettingTemplateEdit__c002__activitySettingTemplateDefaults` | 初始化/加载 | `GET /admin/activitySettingTemplate/defaults` | `3d0f04f5807262c28ed87c28c043b7c83867c6c606c1a998f38f50e279a6cae3` | if (XhyUtils.isIdEmpty(id)) { this.$message.warning('模板不存在') return this.returnBack() } | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L841` |
| `activitySet__activitySettingTemplateEdit__c003__getTagGroupList` | fetchTagGroups | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L882` |
| `activitySet__activitySettingTemplateEdit__c004__serveList` | fetchMemberServiceList | `GET /admin/member/service/list` | `a5c2af4a4c7ce105a1065ddd802fe9dff8ef9b991a1d7a4aee3bba73e30055a2` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L891` |
| `activitySet__activitySettingTemplateEdit__c005__activitySettingTemplateSaveSettings` | 保 存 | `POST /admin/activitySettingTemplate/{*}/saveSettings` | `79499bab9636fff57b4498e95fc58fa49d8800ba67c3d167033df4732fb85c99` | if (!this.validateCompanyDiscount()) return | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1113-L1115` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activitySettingTemplateEdit__c003__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L884` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__setPointRule`（`src/components/util/setPointRule.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhyPaySet__paySet`（`src/components/xhyPaySet/paySet.vue`，确定性：`conditional`）
  - `comp__components__util__RichTextDrawer`（`src/components/util/RichTextDrawer.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `set__tagManagement`（参数：无，`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L919`）
  - `push` → `activitySet__activityTemplateIconList`（参数：id，`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L927-L932`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/activitySettingTemplate/{*}/saveSettings`：点击「保 存」提交规范化后的完整模板 `settings` JSON 快照并覆盖保存。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1109-L1124`）
- **[route_navigation]** `set__tagManagement`：点击「标签设置」跳转至标签管理页（`name: 'tagManagement'`）。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L918-L920`）
- **[route_navigation]** `activitySet__activityTemplateIconList`：点击「工具栏配置」跳转至 `/activitySet/activityTemplateIconList` 并携带模板 `id`。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L922-L933`）
- **[shared_component_open]** `comp__components__util__RichTextDrawer`：点击免责声明/报名通告/取消报名须知的「点击编辑」时打开富文本编辑抽屉。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L613-L621`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L899-L907`）

- **边界/异常**：分支机构管理员访问本页面（`this.branchIdMixin` 为真） → `created()` 立即弹出 warning「仅总会可配置活动模板」并调用 `returnBack()` 返回上一页，不拉取模板数据。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L820-L825`）
- **边界/异常**：路由缺少 `query.id` 或 `XhyUtils.isIdEmpty(id)` 为真 → `loadDetail()` 弹出 warning「模板不存在」并调用 `returnBack()` 退出页面。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L832-L836`）
- **边界/异常**：开启特惠单位但优惠金额小于 0 或单位清单为空时点击「保 存」 → `validateCompanyDiscount()` 拦截保存，弹出对应警告提示，并将子 Tab 切至 `registrationSubTab = 'fee'` 定位问题项。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1041-L1057`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1110`）
- **边界/异常**：切换报名方式为非签到（`settings.needSign !== 1`）时原自动发证条件为 3（签到成功后自动颁发） → `watch['settings.needSign']` 自动将 `settings.certAwardCondition` 回退重置为 `1`（报名成功后自动颁发）。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L813-L817`）
- **边界/异常**：输入非法活动人数（非正整数或 > 30000）、非法限报人数或包含英文逗号/重复/超长（> 255）的开票项目名称 → 分别弹出 warning 提示并清空非法输入或拒绝添加。（`src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L943-L960`, `src/views/activity/activitySettingTemplate/activitySettingTemplateEdit.vue#L1012-L1033`）

## 八、待核实项与不确定性

- 无显式不确定项。

# `/activitySet/ChamberActivityEdit` — 活动管理 > 编辑活动

- **`pageId`**：`activitySet__ChamberActivityEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/chamberActivityEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1826-L1835`

## 一、页面概览

本页是「活动管理 > 编辑活动」多标签配置页（`/activitySet/ChamberActivityEdit`），同时承担新建活动（两步向导：活动信息 → 参会设置，支持草稿缓存与活动模板预填）、编辑已有活动（7 个功能板块：活动信息含日程/赛事项目、参会设置、活动报名、活动签到、活动界面含海报版可视化排序预览、专家设置、其他设置）以及分会发布审核只读审批三种模式。左侧菜单显隐由 `permission.js` 按后端 `res.path` 动态重算，路由守卫仅校验登录态；编辑态首屏先按活动类型发起证书/组织架构请求并随后发起公共字典请求（无 `await` 并发完成），再调用 `activityDetailV3` 回显活动主数据并联动 `activity-agenda` 同步日程集中显示设置，同步调用 `getSignUpInfo` 回显报名配置，提交时分路径调用 `activityAdd` 或串联 `activityUpdate` + `updateSignInfo`。

## 二、四层权限与入口约束

- **访问入口**：静态隐藏子路由 `/activitySet/ChamberActivityEdit`（配置 `meta.forceRefresh = true`），通常从活动列表页「编辑」或「创建活动」带 query 参数进入，也作为复用视图组件被各类型创建活动页引用。
- **URL 参数**：id：活动 ID；为空时进入新增模式（`isAddMode = true`），非空时进入编辑或审核模式。；type：活动类型编号（1现场活动、2考级活动、3抽签活动、4体育赛事、5棋类赛事、6线下培训）。；isAuditStatus：字符串 `'true'` 时进入分会活动审核只读模式（禁用各表单项并展示底部审核组件 `branch-detail-audit`）。；auditId：分会审核记录 ID，透传给 `branch-detail-audit`。；settingTemplateId：新建模式从活动列表选中的活动模板 ID，用于拉取并预填模板配置且随新建提交给后端。；page：来源活动列表页码，点击「返回」时带回 `/activitySet/ChamberActivity`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/ChamberActivityEdit`） · 静态隐藏：`True`
- 挂在 `asyncRouterMap` 下，虽在静态路由表中声明 `meta.hidden = true`，但未配置 `meta.adminPerm` 且不在 `permission.js` 第 106–111 行硬编码强制隐藏名单（`hiddenPaths`）内；运行时 `permission.js` 第 42–44 行会按后端返回的 `res.path` 重算 `child.meta.hidden`（后端返回 `/activitySet/ChamberActivityEdit` 时可显示在左侧导航，未返回时隐藏）。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，全局前置守卫 `beforeEach` 校验用户登录态（未登录重定向至 `/login`）。
- 无 `meta.adminPerm` 管理员级别限制，`beforeEach` 不按后端 `res.path` 阻断 URL 直达，无 `proRouter` 物理路由裁剪。

### 2.3 页内控件门控（`uiElementGuards`）
- 审核只读门控：`isAuditStatus === true` 时禁用所有主/子表单及子设置组件，底部操作栏仅渲染 `branch-detail-audit` 审批组件。
- 新增态与编辑态 Tab 显隐：新增态（`isAddMode`）仅展示「活动信息」与「参会设置」，其中「活动日程/赛事项目」子 Tab 受 `v-if="activityType !== 5 && (!isAddMode || activityType === 4)"` 控制（体育赛事创建态即展示「赛事项目」，棋类赛事无此 Tab）；「活动报名」受 `!isAddMode && signType !== 4` 控制；「活动签到」受 `!isAddMode && activityItem.needSign` 控制；「活动界面」「其他设置」受 `!isAddMode` 控制；「专家设置」受 `!isAddMode && canViewExpertSettings`（`Number(productId) >= 1`）控制。
- 支付与分会门控：「活动允许赞助」开关受 `:disabled="allowPay === 0"` 控制（未开通微信支付点击给出客服联系提示）；「其他设置」中的 `activity-mange` 独立管理组件受 `v-if="(!branchIdMixin || branchIdMixin === '0') && !isAuditStatus"` 门控，仅总会非审核态可见。
- 底部保存栏受 `showBottomBar` 控制（在「专家设置」Tab 或「活动报名 > 报名表单」子 Tab 时隐藏），「保 存」草稿按钮仅在 `!activity.publishStatus` 时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：18 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联 18 个 `xhy-api` 后端接口，均需经 `AuthenticationFilter + TokenAuthenticationManager` 登录态 Token 鉴权；所有请求由全局 Axios 拦截器注入认证头、公共参数 `shId`/`branchId` 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件解析 `$route.query` 后，按 `activityType` 条件分支发起请求：`[1, 4, 6]` 拉人员/单位证书，`[2, 5]` 拉考级证书，`activityType === 1` 拉组织架构 → 从 `$route.query` 解析 `id`、`type`、`isAuditStatus`、`auditId`，确定 `isAddMode` 与 `activityType`；按源码发起顺序先触发符合 `activityType` 条件分支的异步请求：`getPersonCert()`（`certList`）、`getExamLevelCertList()`（`certListWithLevel`）及 `getOrganizationList()`（`organizationList`），这些请求未加 `await`，会与第 2 步的公共字典请求并发完成。（覆盖 `callId`: activitySet__ChamberActivityEdit__c011__certList, activitySet__ChamberActivityEdit__c010__certListWithLevel, activitySet__ChamberActivityEdit__c018__organizationList）；结果：填充证书下拉 `examLevelList` 与现场活动参会组织架构选项 `organizationOptions`（异步并发完成）。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L906-L919`, `src/views/activity/activityList/chamberActivityEdit.vue#L1282-L1312`, `src/views/activity/activityList/chamberActivityEdit.vue#L2183-L2197`）
2. **[created]** 条件：无条件（紧接第 1 步按源码顺序同步发起，未加 `await`，可与第 1 步请求并发完成） → 依次发起四项公共字典请求：`getQuestList()`（`questionList`）、`getExamList()`（`examinationList`）、`getActivityClassificationList()`（`classificationList`）与 `getMemberServiceList()`（`serveList`，过滤已上线服务窗口）。（覆盖 `callId`: activitySet__ChamberActivityEdit__c016__questionList, activitySet__ChamberActivityEdit__c017__examinationList, activitySet__ChamberActivityEdit__c007__classificationList, activitySet__ChamberActivityEdit__c008__serveList）；结果：填充问卷列表、考试列表、活动分类选项与关联服务窗口下拉数据（与第 1 步并发完成）。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L921-L925`, `src/views/activity/activityList/chamberActivityEdit.vue#L1175-L1198`, `src/views/activity/activityList/chamberActivityEdit.vue#L2152-L2174`）
3. **[created]** 条件：仅在编辑/审核模式（`!this.isAddMode`）成立时 → 调用 `getActivityDetail()` 请求 `activityDetailV3({ shId }, this.id)`（`GET /admin/activity/{*}/detailV3`），拆分回显 `data.activity` 与 `data.signUpInfo`、解析多选分类/标签/封面图及赛事扩展字段，并调用 `setTempAgendaCentralized()` 通过 `this.$refs['activityAgenda'].setActivityAgenda(this.activity.agendaCentralized)` 联动子组件 `comp__components__activity__activityAgenda`（`activity-agenda`）同步日程集中显示态。（覆盖 `callId`: activitySet__ChamberActivityEdit__c012__activityDetailV3）；结果：完成活动主表字段与日程集中态回显，同时确定 `signType` 与 `activityItem`。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L927-L928`, `src/views/activity/activityList/chamberActivityEdit.vue#L1379-L1447`, `src/views/activity/activityList/chamberActivityEdit.vue#L2147-L2149`）
4. **[created]** 条件：仅在编辑/审核模式（`!this.isAddMode`）完成 `getActivityDetail()` 后 → 调用 `getSignUpDetail()` 请求 `getSignUpInfo({ shId, subjectId: this.id, type: 1 })`（`GET /admin/signUp/signInfo`），经 `hydrateSignUpFromApi` 灌入报名规则、折扣配置、专家提交码与 `needCertId`/`expertFormId`，随后调用 `syncAttendSceneFromFields()` 推断参会场景；若当前处于 `interface` Tab 则触发 `loadSeniorEntryList()`。（覆盖 `callId`: activitySet__ChamberActivityEdit__c005__getSignUpInfo）；结果：完成活动报名配置与专家表单上下文回显。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L929-L931`, `src/views/activity/activityList/chamberActivityEdit.vue#L1141-L1164`）
5. **[created]** 条件：仅在新增模式（`this.isAddMode`）成立时 → 调用 `initActivityDetailAdd()` 初始化默认报名方式、主办方名称（读取 `local:branchName` 与 `localStorage.name`）并从 `localStorage` 恢复未提交草稿 `activityAddObj_<shId>[_<type>]`；若路由携带非空 `settingTemplateId`，调用 `applySettingTemplateFromRoute()` 请求 `activitySettingTemplateDetail(templateId)`（`GET /admin/activitySettingTemplate/{*}`）预填模板配置。（覆盖 `callId`: activitySet__ChamberActivityEdit__c009__activitySettingTemplateDetail）；结果：完成新建表单初始化、草稿恢复与所选活动模板的预览预填。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L932-L936`, `src/views/activity/activityList/chamberActivityEdit.vue#L1201-L1279`）
6. **[activated]** 条件：仅在 keepAlive 激活返回本页且 `this.activity.signupSeniorModeEnable` 为真且 `!isAddMode && id` 成立时 → 调用 `loadSeniorEntryList()` 重新拉取海报版入口所需数据（工具栏自定义入口 `getWxHomeIconList`、专家数 `signUpExpertList`、日程数 `agendaList` 及主题色 `minaStyleConfig`），以便从「工具栏配置」返回后立即反映增删变化。（覆盖 `callId`: activitySet__ChamberActivityEdit__c001__getWxHomeIconList, activitySet__ChamberActivityEdit__c002__signUpExpertList, activitySet__ChamberActivityEdit__c003__agendaList, activitySet__ChamberActivityEdit__c004__minaStyleConfig）；结果：刷新海报版入口清单与右侧真机预览组件。 （证据：`src/views/activity/activityList/chamberActivityEdit.vue#L901-L904`, `src/views/activity/activityList/chamberActivityEdit.vue#L956-L1074`）

## 四、用户核心交互流

### 配置活动信息（基本信息/赛事字段/分组/日程）与参会设置并跳转关联页（`flow_edit_basic_agenda_attend_tabs`）
- **触发入口**：`活动信息与参会设置表单、添加/删除赛事字段、日程组件变更、下一步/上一步、邀请/证书跳转` / `change / click -> handleEventCheck / addNewItemToList / deleteItemFromList / agendaChange / changeAgendaCentralized / handleJoinType / handleRegistrationNumChange / goAddNextStep / goAddPrevStep / goMsg / goCert`（`src/views/activity/activityList/chamberActivityEdit.vue#L15-L173`, `src/views/activity/activityList/chamberActivityEdit.vue#L459-L468`）
- **前置条件**：非审核态（`!isAuditStatus`）下可编辑；新增模式点击「下一步」须已选分类、填标题且非抽签/考级时已填地点。
  1. 条件：在「活动信息 > 基本信息」与「活动日程/赛事项目」编辑内容 → 通过子组件 `comp__components__activity__activitySet__activityBasicInfo`（`activity-basic-info`）、`comp__components__util__jumpCard`（`jump-card`，`signType === 3`）、`comp__components__activity__activityGroups`（`activity-groups`，赛事 4/5）维护基础信息与赛事分组；在体育赛事（4）支持增删拖拽 `eventFieldConfigs`（最多 10 项）；在日程 Tab 通过 `comp__components__activity__activityAgenda`（`activity-agenda`）维护日程列表（`agendaChange`）与集中显示开关（`changeAgendaCentralized`）。 → 结果：实时更新本地 `activity`、`agendaList` 与 `groupList` 表单数据。 （`src/views/activity/activityList/chamberActivityEdit.vue#L17-L147`, `src/views/activity/activityList/chamberActivityEdit.vue#L1359-L1377`, `src/views/activity/activityList/chamberActivityEdit.vue#L2105-L2144`）
  2. 条件：在「参会设置」配置报名方式、人数及关联跳转 → 由子组件 `comp__components__activity__activitySet__activityAttendSettings`（`activity-attend-settings`）维护参会与报名规则，触发 `handleJoinType` 联动 `needRegistration`/`needSign` 及免审清空报名时间；触发 `go-msg`（非新增态）跳转 `notice__msgSend`（`/notice/msgSend`，`msgType=2, id`），触发 `go-cert` 跳转 `cert__certList`（`/cert/certList`）。 → 结果：更新参会规则或跳转消息发送/证书列表页；新增态点击邀请时弹出提示「请发布活动后再邀请！」。 （`src/views/activity/activityList/chamberActivityEdit.vue#L156-L172`, `src/views/activity/activityList/chamberActivityEdit.vue#L1314-L1325`, `src/views/activity/activityList/chamberActivityEdit.vue#L1343-L1357`）

### 配置活动报名、活动签到及其他设置（主持人/讲师与独立管理员）（`flow_edit_registration_sign_and_other_tabs`）
- **触发入口**：`活动报名 / 活动签到 / 其他设置 Tab 内子组件事件` / `editor-click / editor-save / go-sign-config / handleHostChange`（`src/views/activity/activityList/chamberActivityEdit.vue#L175-L217`, `src/views/activity/activityList/chamberActivityEdit.vue#L427-L452`）
- **前置条件**：仅编辑/审核态（`!isAddMode`）显示；「活动报名」另需 `signType !== 4`，「活动签到」另需 `activityItem.needSign`。
  1. 条件：操作「活动报名」或「活动签到」Tab → 「活动报名」由 `comp__components__activity__activitySet__activityRegistrationTab`（`activity-registration-tab`）承接费用、折扣、报名表单及免责声明/通告富文本编辑弹窗（`fullTask.getHtmlStr` 加载）；「活动签到」由 `comp__components__activity__activitySet__activitySignSettings`（`activity-sign-settings`）承接签到定位、二维码、问卷/考试关联，并在触发 `go-sign-config` 时调用 `goSignConfig()` 跳转 `activitySet__cardPrintConfig`（`/activitySet/cardPrintConfig`，`query: id`）。 → 结果：维护活动报名/签到扩展配置或跳转胸卡打印配置页。 （`src/views/activity/activityList/chamberActivityEdit.vue#L181-L216`, `src/views/activity/activityList/chamberActivityEdit.vue#L1131-L1139`, `src/views/activity/activityList/chamberActivityEdit.vue#L1327-L1340`）
  2. 条件：操作「其他设置」Tab → 通过 `comp__components__util__choseMemberUser`（`chose-member-user`）选择主持人/讲师并写入 `activity.hostUserId`；总会非审核态下通过 `comp__components__activity__activityManage`（`activity-mange`）配置独立管理开关与活动管理员。 → 结果：更新活动主持人/讲师及独立管理人配置。 （`src/views/activity/activityList/chamberActivityEdit.vue#L439-L450`, `src/views/activity/activityList/chamberActivityEdit.vue#L2175-L2177`）

### 活动界面与海报版入口加载、拖拽排序、恢复默认及工具栏配置跳转（`flow_interface_senior_poster_config`）
- **触发入口**：`切换到「活动界面」Tab / 海报版开关 / 刷新 / 恢复默认 / 工具栏配置 / + 添加自定义入口 / 去工具栏添加` / `tab-click -> handlePrimaryTabClick / change -> onSeniorSwitchChange / click -> reloadSeniorEntries / resetSeniorOrder / goSetActivityIcon`（`src/views/activity/activityList/chamberActivityEdit.vue#L3`, `src/views/activity/activityList/chamberActivityEdit.vue#L219-L375`）
- **前置条件**：仅编辑/审核态（`!isAddMode && id`）可见；「允许赞助」开关在 `allowPay === 0` 时禁用并点击提示开通微信支付。
  1. 条件：切换至「活动界面」、开启海报版开关、点击「刷新」或点击「恢复默认」（先清空 `signupSeniorEntryOrder`） → 调用 `loadSeniorEntryList()`：开启海报版且尚无主题色时调用 `minaStyleConfig({ shId })`（`GET /admin/chamberConfig/minaStyleConfig`），随后依次调用 `getWxHomeIconList({ shId, location: 3, subjectId: id })`（`GET /admin/homeIcon/list`）、`signUpExpertList({ shId, suId, page: 1, size: 1 })`（`GET /admin/signUp/signUpExpertList`，仅 `suId` 非空时）与 `agendaList({ shId, activityId: id })`（`GET /admin/activity/agenda_list`）。（`callId`: activitySet__ChamberActivityEdit__c004__minaStyleConfig, activitySet__ChamberActivityEdit__c001__getWxHomeIconList, activitySet__ChamberActivityEdit__c002__signUpExpertList, activitySet__ChamberActivityEdit__c003__agendaList） → 结果：合成「立即报名（固定第一）+ 已排序内置/自定义入口」完整列表，驱动左侧可拖拽清单与右侧 `activity-senior-preview` 预览组件实时联动；拖拽结束调用 `syncSeniorOrder()` 写回逗号分隔字符串 `signupSeniorEntryOrder`。 （`src/views/activity/activityList/chamberActivityEdit.vue#L339-L371`, `src/views/activity/activityList/chamberActivityEdit.vue#L956-L1129`）
  2. 条件：点击「工具栏配置」「+ 添加自定义入口」或「去工具栏添加」 → 调用 `goSetActivityIcon()` 路由跳转至 `activitySet__activityIconList`（`/activitySet/activityIconList`，`query: { id }`）。 → 结果：进入活动工具栏图标配置页。 （`src/views/activity/activityList/chamberActivityEdit.vue#L227`, `src/views/activity/activityList/chamberActivityEdit.vue#L331`, `src/views/activity/activityList/chamberActivityEdit.vue#L358`, `src/views/activity/activityList/chamberActivityEdit.vue#L941-L949`）

### 专家设置管理与刷新专家提交小程序码（`flow_expert_settings_and_refresh_code`）
- **触发入口**：`专家设置 Tab（活动专家 / 专家提交表单 / 专家提交码 -> 刷新二维码）` / `click -> refreshExpertCommitCode()`（`src/views/activity/activityList/chamberActivityEdit.vue#L378-L425`）
- **前置条件**：仅编辑/审核态且产品版本 `Number(productId) >= 1`（`canViewExpertSettings`）时可见。
  1. 条件：在「活动专家」与「专家提交表单」子 Tab 维护专家数据 → 分别委托共享组件 `comp__components__activity__activitySignUpExpert`（`activity-sign-up-expert`，传 `su-id`）与 `comp__components__xhyForm__xhyForm`（`xhy-form`，`v-if="expertFormId"`，允许新增 `['expert', 'expand']` 字段）维护活动专家名单及专家信息收集表单。 → 结果：独立维护活动专家列表及专家提交表单结构。 （`src/views/activity/activityList/chamberActivityEdit.vue#L384-L400`）
  2. 条件：在「专家提交码」子 Tab 点击「刷新二维码」 → 调用 `refreshExpertCommitCode({ shId, suId: activity.suId })`（`POST /admin/signUp/refreshExpertCommitCode`）。（`callId`: activitySet__ChamberActivityEdit__c006__refreshExpertCommitCode） → 结果：成功时提示「刷新成功」并更新 `signInfo.expertCode` 二维码图片；失败时弹出 warning。 （`src/views/activity/activityList/chamberActivityEdit.vue#L401-L422`, `src/views/activity/activityList/chamberActivityEdit.vue#L1165-L1173`）

### 新增模式保存草稿或提交发布活动（`flow_save_or_publish_add_mode`）
- **触发入口**：`底部栏「保 存」/「发 布」` / `click -> save(0) / save(1) -> submit -> requestAdd`（`src/views/activity/activityList/chamberActivityEdit.vue#L465-L466`）
- **前置条件**：处于新增模式（`isAddMode`）且位于「参会设置」步骤；须依次通过必填字段、报名与活动时间逻辑（`handleSaveCheckTime`）、定位范围、缴费时段、赛事发布分组与项目校验（`validateSportsPublishRequirements`，发布态体育赛事须具备分组与赛事项目、棋类赛事须具备分组）以及二次确认弹窗。
  1. 条件：二次确认点击「确定」（分会发布文案为「确认提交审核吗？」，总会为「确认提交发布吗？」，保存为「确认保存吗？保存不会发布到小程序。」） → 校验自定义单位/赛事字段名称非空，经 `fullTask.setCosUrl` 将 4 项富文本转存 COS，补齐默认 `signUpCardConfig` 与 `settingTemplateId`，调用 `activityAdd(JSON.stringify(params))`（`POST /admin/activity/add_v3`）。（`callId`: activitySet__ChamberActivityEdit__c014__activityAdd） → 结果：成功时若返回 `data.id` 则同步触发子组件票种支付提交 `submitActivityPaySetting(data.id)` 并置 `beforAdd = true`（确保离开时清除新建草稿缓存）。 （`src/views/activity/activityList/chamberActivityEdit.vue#L1480-L1566`, `src/views/activity/activityList/chamberActivityEdit.vue#L1671-L1697`, `src/views/activity/activityList/chamberActivityEdit.vue#L1798-L1838`, `src/views/activity/activityList/chamberActivityEdit.vue#L2030-L2086`）
  2. 条件：新增成功弹出「活动添加成功！是否需要做更多设置？」确认框 → 点击「是的，继续设置」跳转 `activitySet__ChamberActivityEdit`（`/activitySet/ChamberActivityEdit`，`query: { id: res.data.id, type: activityType }`）进入完整编辑态；点击「不用了，返回列表」则执行 `returnBack()` 关闭页签并跳转 `activitySet__ChamberActivity`（`/activitySet/ChamberActivity`，带回 `page`）。 → 结果：按用户选择进入新活动的完整编辑页或返回活动列表页。 （`src/views/activity/activityList/chamberActivityEdit.vue#L1840-L1853`, `src/views/activity/activityList/chamberActivityEdit.vue#L2089-L2098`）

### 编辑模式保存草稿或确定更新活动与报名配置（`flow_save_or_submit_edit_mode`）
- **触发入口**：`底部栏「保 存」/「确 定」/「返 回」` / `click -> save(0) / save(1) -> submit -> requestUpdate + saveSignInfo / returnBack`（`src/views/activity/activityList/chamberActivityEdit.vue#L471-L473`）
- **前置条件**：处于编辑模式（`!isAddMode && !isAuditStatus`）；须依次通过分类/标题/地点、时间规则、独立管理人、定位范围、缴费时段、团购优惠、企业折扣、发票名称及赛事发布要求校验，并确认提交弹窗。
  1. 条件：二次确认点击「确定」 → 调用 `requestUpdate()`：将富文本上传 COS 并经 `filterEditParams` 构造编辑载荷（显式保留可清空字段与空串富文本），调用 `activityUpdate(JSON.stringify(params))`（`POST /admin/activity/update`）。（`callId`: activitySet__ChamberActivityEdit__c015__activityUpdate） → 结果：若活动更新失败则提示 warning 并终止后续步骤；成功则进入票种与报名配置保存。 （`src/views/activity/activityList/chamberActivityEdit.vue#L1698-L1702`, `src/views/activity/activityList/chamberActivityEdit.vue#L1862-L1900`, `src/views/activity/activityList/chamberActivityEdit.vue#L1972-L2009`）
  2. 条件：`requestUpdate()` 成功返回 `true` 且 `this.id && this.activity.suId` 存在 → 先调用 `submitActivityPaySetting(this.id)` 保存票种并缓存发票抬头，再调用 `saveSignInfo()` 复核缴费时段/团购/企业折扣后发起 `updateSignInfo(payload)`（`POST /admin/signUp/updateSignInfo`）；全部成功后提示「修改成功！」并调用 `returnBack()` 跳转 `activitySet__ChamberActivity`。（`callId`: activitySet__ChamberActivityEdit__c013__updateSignInfo） → 结果：完成活动主表与报名表双端更新并返回活动列表；若报名配置保存失败则停留在当前页提示用户前往「活动报名」重新保存。 （`src/views/activity/activityList/chamberActivityEdit.vue#L1702-L1748`, `src/views/activity/activityList/chamberActivityEdit.vue#L2089-L2098`）

### 分会活动审核模式审批并返回审核列表（`flow_branch_audit_mode`）
- **触发入口**：`底部栏分会审核组件（branch-detail-audit）` / `success -> returnBackToActivityAudit`（`src/views/activity/activityList/chamberActivityEdit.vue#L455-L457`, `src/views/activity/activityList/chamberActivityEdit.vue#L2099-L2102`）
- **前置条件**：路由 query `isAuditStatus === 'true'`，所有编辑表单均处于禁用只读态。
  1. 条件：审核组件 `branch-detail-audit` 完成通过/驳回并抛出 `success` 事件 → 由共享组件 `comp__views__activity__activityList__branchDetailAudit`（`branch-detail-audit`）执行审核请求；收到 `@success` 后调用 `returnBackToActivityAudit()` 关闭当前页签并执行 `this.$router.go(-1)` 返回上一页。 → 结果：关闭审批页签并回退到分会活动审核列表。 （`src/views/activity/activityList/chamberActivityEdit.vue#L455-L457`, `src/views/activity/activityList/chamberActivityEdit.vue#L2099-L2102`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__ChamberActivityEdit__c001__getWxHomeIconList` | loadSeniorEntryList | `GET /admin/homeIcon/list` | `c2fbe3f3c38ae131e0278c62a034ad346b2c17492b77603af5024b39725a5a55` | if (this.isAddMode \|\| !this.id) { this.seniorAllEntryList = []; return; } | `src/views/activity/activityList/chamberActivityEdit.vue#L966-L970` |
| `activitySet__ChamberActivityEdit__c002__signUpExpertList` | loadSeniorExpertCount | `GET /admin/signUp/signUpExpertList` | `ccfed2c033077e33e8c59fb1775ceee1dd8b55484cbd10a567def25037f02de5` | if (!suId) return 0; | `src/views/activity/activityList/chamberActivityEdit.vue#L1025-L1030` |
| `activitySet__ChamberActivityEdit__c003__agendaList` | loadSeniorAgendaCount | `GET /admin/activity/agenda_list` | `9d823c2b55f5476686753156a4830872e496601391db3eb8560078d59dd2c06e` | if (!this.id) return 0; | `src/views/activity/activityList/chamberActivityEdit.vue#L1048` |
| `activitySet__ChamberActivityEdit__c004__minaStyleConfig` | loadThemeBrandColor | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | if (this.themeBrandColor) return; | `src/views/activity/activityList/chamberActivityEdit.vue#L1067` |
| `activitySet__ChamberActivityEdit__c005__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1152-L1156` |
| `activitySet__ChamberActivityEdit__c006__refreshExpertCommitCode` | 刷新二维码 | `POST /admin/signUp/refreshExpertCommitCode` | `0cc60b102753d4776ab35832917a37a80e058a752854729ff6baded9a5ca71d6` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1166-L1169` |
| `activitySet__ChamberActivityEdit__c007__classificationList` | getActivityClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1176-L1181` |
| `activitySet__ChamberActivityEdit__c008__serveList` | getMemberServiceList | `GET /admin/member/service/list` | `a5c2af4a4c7ce105a1065ddd802fe9dff8ef9b991a1d7a4aee3bba73e30055a2` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1191` |
| `activitySet__ChamberActivityEdit__c009__activitySettingTemplateDetail` | applySettingTemplateFromRoute | `GET /admin/activitySettingTemplate/{*}` | `cf3af1ddce7dabb32253ea9d9b8ef2c7ef34748b0a1179c3b340c47e9633a85d` | if (isIdEmpty(templateId)) { this.settingTemplateId = '' return } | `src/views/activity/activityList/chamberActivityEdit.vue#L1243` |
| `activitySet__ChamberActivityEdit__c010__certListWithLevel` | getExamLevelCertList | `GET /admin/cert/certListWithLevel` | `f827812cdefa824aa8058d96d64496fd1faa4ded5c4cddad4a3affba47343268` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1283` |
| `activitySet__ChamberActivityEdit__c011__certList` | getPersonCert | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1290` |
| `activitySet__ChamberActivityEdit__c012__activityDetailV3` | 初始化/加载 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1380-L1382` |
| `activitySet__ChamberActivityEdit__c013__updateSignInfo` | saveSignInfo | `POST /admin/signUp/updateSignInfo` | `3e582867a19b7fdf1c8860db5a87dfa833cb040adb0adf6d1756cf26552ce558` | if (!this.validateGroupDiscount()) { return false; } ; if (!this.validateActivityCompanyDiscount()) { return false; } | `src/views/activity/activityList/chamberActivityEdit.vue#L1736-L1742` |
| `activitySet__ChamberActivityEdit__c014__activityAdd` | requestAdd | `POST /admin/activity/add_v3` | `ddaef6bf3c372fadbf7263e6c945e6d7464629be9da743550af4c719d4f8605a` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1834` |
| `activitySet__ChamberActivityEdit__c015__activityUpdate` | requestUpdate | `POST /admin/activity/update` | `9a3c307c9503ba6a4dd21155f188575bfa2eda4ed35ac504d49fa19686760711` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1891` |
| `activitySet__ChamberActivityEdit__c016__questionList` | getQuestList | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L2153-L2159` |
| `activitySet__ChamberActivityEdit__c017__examinationList` | getExamList | `GET /admin/examination/list` | `f3cfea41672fa2e6db1014b904d87d84e63b1bb0dc339337de380d47b734efb4` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L2165-L2170` |
| `activitySet__ChamberActivityEdit__c018__organizationList` | getOrganizationList | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/activity/activityList/chamberActivityEdit.vue#L2185-L2187` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__ChamberActivityEdit__c002__signUpExpertList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1033` |
| `activitySet__ChamberActivityEdit__c003__agendaList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1051` |
| `activitySet__ChamberActivityEdit__c003__agendaList` | `data.list.length` | `list.length` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1051` |
| `activitySet__ChamberActivityEdit__c003__agendaList` | `data.count` | `count` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1052` |
| `activitySet__ChamberActivityEdit__c007__classificationList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1183` |
| `activitySet__ChamberActivityEdit__c012__activityDetailV3` | `data.activity` | `activity` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1389` |
| `activitySet__ChamberActivityEdit__c012__activityDetailV3` | `data.signUpInfo` | `signUpInfo` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1390` |
| `activitySet__ChamberActivityEdit__c014__activityAdd` | `data.id` | `id` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1836` |
| `activitySet__ChamberActivityEdit__c014__activityAdd` | `data.id` | `id` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L1848` |
| `activitySet__ChamberActivityEdit__c016__questionList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L2161` |
| `activitySet__ChamberActivityEdit__c017__examinationList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivityEdit.vue#L2172` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__activity__activitySet__activityBasicInfo`（`src/components/activity/activitySet/activityBasicInfo.vue`，确定性：`conditional`）
  - `comp__components__util__jumpCard`（`src/components/util/jumpCard.vue`，确定性：`conditional`）
  - `comp__components__activity__activityGroups`（`src/components/activity/activityGroups.vue`，确定性：`conditional`）
  - `comp__components__activity__activityAgenda`（`src/components/activity/activityAgenda.vue`，确定性：`conditional`）
  - `comp__components__activity__activitySet__activityAttendSettings`（`src/components/activity/activitySet/activityAttendSettings.vue`，确定性：`conditional`）
  - `comp__components__activity__activitySet__activityRegistrationTab`（`src/components/activity/activitySet/activityRegistrationTab.vue`，确定性：`conditional`）
  - `comp__components__activity__activitySet__activitySignSettings`（`src/components/activity/activitySet/activitySignSettings.vue`，确定性：`conditional`）
  - `comp__views__activity__activityList__components__ActivitySeniorPreview`（`src/views/activity/activityList/components/ActivitySeniorPreview.vue`，确定性：`conditional`）
  - `comp__components__activity__activitySignUpExpert`（`src/components/activity/activitySignUpExpert.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__activity__activityManage`（`src/components/activity/activityManage.vue`，确定性：`conditional`）
  - `comp__views__activity__activityList__branchDetailAudit`（`src/views/activity/activityList/branchDetailAudit.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__activityIconList`（参数：id，`src/views/activity/activityList/chamberActivityEdit.vue#L943-L948`）
  - `push` → `activitySet__cardPrintConfig`（参数：id，`src/views/activity/activityList/chamberActivityEdit.vue#L1133-L1138`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/activity/activityList/chamberActivityEdit.vue#L1316-L1319`）
  - `push` → `cert__certList`（参数：无，`src/views/activity/activityList/chamberActivityEdit.vue#L1322-L1324`）
  - `push` → `activitySet__ChamberActivityEdit`（参数：id, type，`src/views/activity/activityList/chamberActivityEdit.vue#L1846-L1849`）
  - `push` → `activitySet__ChamberActivity`（参数：page，`src/views/activity/activityList/chamberActivityEdit.vue#L2092-L2097`）
  - `go` → `-1`（参数：无，`src/views/activity/activityList/chamberActivityEdit.vue#L2101`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__activity__activitySet__activityBasicInfo / comp__components__util__jumpCard / comp__components__activity__activityGroups / comp__components__activity__activityAgenda / comp__components__activity__activitySet__activityAttendSettings / comp__components__activity__activitySet__activityRegistrationTab / comp__components__activity__activitySet__activitySignSettings / comp__views__activity__activityList__components__ActivitySeniorPreview / comp__components__activity__activitySignUpExpert / comp__components__xhyForm__xhyForm / comp__components__util__choseMemberUser / comp__components__activity__activityManage / comp__views__activity__activityList__branchDetailAudit`：本页按 Tab 与模式挂载 13 个共享/业务子组件，覆盖基本信息、跳转卡片、赛事分组、活动日程（通过 `setActivityAgenda` 联动回显）、参会设置、活动报名、活动签到、海报版预览、活动专家、专家表单、主持人选择器、活动独立管理员及分会审核组件。（`src/views/activity/activityList/chamberActivityEdit.vue#L17-L457`, `src/views/activity/activityList/chamberActivityEdit.vue#L2147-L2149`）
- **[storage_write]** `localStorage:activityAddObj_<shId>[_<activityType>]`：新增模式离开页面触发 `beforeDestroy` 时自动序列化保存草稿至 `localStorage`；若已新增成功（`beforAdd = true`）则随即删除该草稿键。（`src/views/activity/activityList/chamberActivityEdit.vue#L890-L899`, `src/views/activity/activityList/chamberActivityEdit.vue#L1902-L1936`）
- **[file_upload_cos]** `fullTask.setCosUrl(article / disclaimer / registrationNotice / cancelNotice)`：新增与编辑提交前将活动介绍、免责声明、报名通告、取消报名须知 4 个富文本字段上传转存至 COS URL。（`src/views/activity/activityList/chamberActivityEdit.vue#L2059-L2062`）
- **[route_navigation]** `activitySet__activityIconList / activitySet__cardPrintConfig / notice__msgSend / cert__certList / activitySet__ChamberActivityEdit / activitySet__ChamberActivity`：支持跳转工具栏配置、胸卡打印配置、消息通知、证书列表、新建后进入完整编辑页及返回活动列表（审核态 `router.go(-1)`）。（`src/views/activity/activityList/chamberActivityEdit.vue#L943-L948`, `src/views/activity/activityList/chamberActivityEdit.vue#L1133-L1138`, `src/views/activity/activityList/chamberActivityEdit.vue#L1316-L1324`, `src/views/activity/activityList/chamberActivityEdit.vue#L1846-L1849`, `src/views/activity/activityList/chamberActivityEdit.vue#L2092-L2101`）

- **边界/异常**：编辑模式活动更新成功但 `saveSignInfo` 失败（部分成功） → 弹出警告「活动已保存，但报名配置保存失败，请在「活动报名」中重新保存」并停留在当前页面，避免静默丢失报名配置变更。（`src/views/activity/activityList/chamberActivityEdit.vue#L1703-L1707`）
- **边界/异常**：体育/棋类赛事发布（`state === 1`）时缺少赛事分组或（体育赛事）缺少赛事项目 → `validateSportsPublishRequirements` 自动切回「活动信息」对应子 Tab 并聚焦分组/项目区，弹出警告阻止发布。（`src/views/activity/activityList/chamberActivityEdit.vue#L1541-L1566`）
- **边界/异常**：报名缴费时段仅填单边或结束时间早于等于开始时间，或团购人数 < 2 / 团购价为空 / 团购折扣不在 0~10 区间 → `validateRegPayTime` 与 `validateGroupDiscount` 在确认弹窗前即拦截并给出明确 warning 提示，防止半保存。（`src/views/activity/activityList/chamberActivityEdit.vue#L1513-L1521`, `src/views/activity/activityList/chamberActivityEdit.vue#L1754-L1795`）
- **边界/异常**：海报版加载专家数或日程数接口异常 → `loadSeniorExpertCount` 与 `loadSeniorAgendaCount` 捕获异常后返回 `null`，预览逻辑按兜底「有专家/有日程」处理，避免误隐藏入口。（`src/views/activity/activityList/chamberActivityEdit.vue#L587-L588`, `src/views/activity/activityList/chamberActivityEdit.vue#L1021-L1058`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 13 个子组件（如 `activity-agenda`、`activity-sign-settings`、`activity-sign-up-expert`、`xhy-form`、`branch-detail-audit` 等）各自包含独立的后端接口调用与表单交互，本说明仅精确覆盖 `chamberActivityEdit.vue` 自身编排逻辑及其直接调用的 18 个接口。（`src/views/activity/activityList/chamberActivityEdit.vue#L17-L457`）

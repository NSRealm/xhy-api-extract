# `/user/roleList` — 会员管理 > 角色权限

- **`pageId`**：`user__roleList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/authority/roleList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1152-L1159`

## 一、页面概览

「角色权限」页（/user/roleList）位于「会员管理 -> 角色权限」，提供「会员权限」与「会员单位员工权限」两个主页签，分别配置小程序各角色对通讯录/供应/需求/产品展示等资源的访问能力，以及认证/非认证单位员工继承会员权益与会费折扣的规则。页面在左侧菜单中的显隐受后端 res.path 匹配控制，但已登录用户可直接通过 URL 访问且无 adminPerm 拦截。页面初始化并发拉取角色列表与资源列表后再加载首个资源配置，交互覆盖资源子页签切换与保存、供求权限访客联动勾选、员工权限页签懒加载与保存，无共享子组件依赖和跨页路由跳转。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「会员管理 -> 角色权限」进入 /user/roleList，也可由已登录用户直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/roleList`） · 静态隐藏：`False`
- 路由未设置静态隐藏（staticHidden: false）
- 左侧菜单显隐由后端 res.path 匹配 /user/roleList 计算 meta.hidden 决定（仅影响左侧菜单展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「会员权限」主 Tab 下，前端过滤隐藏后端返回的「会员权益」资源子 Tab
- 在「通讯录」资源子 Tab 中，roleCode === 6（未登录访客）的「可进入」复选框禁用，roleCode 为 6/5/4 的「可看手机号」复选框组全部禁用
- 在「供应」与「需求」资源子 Tab 中，roleCode 为 6/5 的「可发布」复选框禁用；在「产品展示」资源子 Tab 中，roleCode 为 6/5/4 的「可发布」复选框禁用
- 「会员单位员工权限」主 Tab 下，非认证员工（role.type !== 1）不适用「全部会员权益」（memberPermission）行，显示占位符「—」而非复选框
- 员工权限表中勾选「全部会员权益」后，除「为单位缴纳会费」（allowCompanyMemberFeePayment，始终可独立勾选）外其余权限复选框及折扣输入框均被禁用；「活动会员折扣」在未勾选「活动会员权益」时禁用；会费折扣 el-input-number（0~1、步长 0.1）仅在勾选「单位员工会费折扣」时显示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：共关联 6 条 xhy-api 后端接口契约，全部需要 Spring Security Token 鉴权（org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager），同时受全局 Axios Authorization 头、shId/branchId 公共参数注入及 MD5 请求加签规则约束。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 init() 并发请求 getRoleList（/admin/role/list）与 getResourceList（/admin/role/resourceList）：获取角色列表并筛选 hasPhone 角色至 rolePhoneList、初始化 checkedList 映射；过滤掉「会员权益」资源并默认选中第一个资源 ID。（覆盖 `callId`: user__roleList__c003__getRoleList, user__roleList__c004__getResourceList）；结果：完成左侧角色列与右侧资源子页签的渲染，并确定默认 resourceId。 （证据：`src/views/authority/roleList.vue#L193-L195`, `src/views/authority/roleList.vue#L266-L300`）
2. **[created]** 条件：仅在 getRoleList 与 getResourceList 的 Promise.all 均 resolve 后 → 调用 getResourceSettings 请求 /admin/role/getResourceSettings（传入 shId 与当前 resourceId），当 resourceId===1（通讯录）时解析逗号分隔的 readRange 写入 checkedList 并设置 canEnterList，否则将 canWrite/canRead/canContact/access 写入各角色 checkedList 对象。（覆盖 `callId`: user__roleList__c005__getResourceSettings）；结果：回显首个资源页签下所有角色的权限勾选状态。 （证据：`src/views/authority/roleList.vue#L270-L272`, `src/views/authority/roleList.vue#L302-L326`）

## 四、用户核心交互流

### 切换会员权限资源子页签（通讯录/供应/需求/产品展示）（`flow_switch_resource_tab`）
- **触发入口**：`资源子页签 el-tabs` / `@tab-click="handleClick"`（`src/views/authority/roleList.vue#L35-L37`）
- **前置条件**：位于「会员权限」（first）主页签下
  1. 条件：无条件 → 按新 resourceId 重置每个角色的 checkedList 结构（resourceId===1 置为数组 []，其余置为对象 {}），随后调用 getResourceSettings 请求 /admin/role/getResourceSettings。（`callId`: user__roleList__c005__getResourceSettings） → 结果：回显新选中资源下各角色的权限配置（未保存的上一资源本地改动会被覆盖）。 （`src/views/authority/roleList.vue#L302-L326`, `src/views/authority/roleList.vue#L357-L367`）

### 调整并保存会员资源角色权限（`flow_toggle_and_save_member_perm`）
- **触发入口**：`可进入 / 可预览 / 可联系 / 保 存` / `@change="handleCheckedChange" / @change="changeSupplyDemand" / @click="save"`（`src/views/authority/roleList.vue#L40-L42`, `src/views/authority/roleList.vue#L59-L64`, `src/views/authority/roleList.vue#L91`）
- **前置条件**：保存前须通过 this.$confirm 二次确认弹窗「您确定要保存吗？」
  1. 条件：在「供应/需求」页签勾选/取消「可预览」或「可联系」时 → 执行 changeSupplyDemand：若勾选 roleCode===6（访客）则同步勾选所有角色的对应权限；若取消任意非访客角色（roleCode!==6）的勾选则自动取消 roleCode===6 的对应勾选。 → 结果：保证供求浏览/联系权限满足访客权限不高于已登录角色的层级约束。 （`src/views/authority/roleList.vue#L59-L64`, `src/views/authority/roleList.vue#L255-L264`）
  2. 条件：点击「保 存」并在二次确认弹窗点击确定时 → 将当前 checkedList 与 canEnterList 回写至 settingList（resourceId===1 时将数组 join(',') 写入 readRange 并回写 access，其余资源回写 canWrite/canRead/canContact/access），序列化 JSON 后调用 /admin/role/updateResourceSetting 提交保存。（`callId`: user__roleList__c006__updateResourceSetting） → 结果：根据 res.errno 弹出 success 或 warning 提示。 （`src/views/authority/roleList.vue#L91`, `src/views/authority/roleList.vue#L328-L355`）

### 切换至「会员单位员工权限」页签加载员工权限列表（`flow_switch_employee_perm_tab`）
- **触发入口**：`会员单位员工权限` / `@tab-click="handleClickType"`（`src/views/authority/roleList.vue#L3`, `src/views/authority/roleList.vue#L94`）
  1. 条件：仅在切换到 val.name === 'second' 时 → 调用 /admin/permission/getPermissionList 拉取当前协会的单位员工权限配置，返回列表逆序排列（认证员工优先）并补齐 enjoyEmployeeDiscount（默认 false）与 employeeDiscount（默认 1）。（`callId`: user__roleList__c001__getPermissionList） → 结果：渲染认证员工与非认证员工的分组权限对照表（经 employeePermSpan 合并分组首列）。 （`src/views/authority/roleList.vue#L104-L143`, `src/views/authority/roleList.vue#L219-L238`）

### 调整并保存会员单位员工权限（`flow_edit_and_save_employee_perm`）
- **触发入口**：`权限勾选框 / 折扣输入框 / 保 存` / `@change="row.onChange && row.onChange(role)" / @click="saveEmployeePermissions"`（`src/views/authority/roleList.vue#L123-L139`, `src/views/authority/roleList.vue#L145`）
- **前置条件**：处于「会员单位员工权限」页签且已加载 employeeRoleList
  1. 条件：勾选「全部会员权益」或取消「活动会员权益」时 → 勾选 memberPermission 时触发 handleMemberPermissionChange 自动全选其余 8 项关联权益（不改动 allowCompanyMemberFeePayment）；取消 enjoyMemberPrice 时触发 handleMemberPriceChange 自动取消 enjoyMemberDiscountPrice。 → 结果：实时联动更新表格内各权限项勾选与禁用状态。 （`src/views/authority/roleList.vue#L179-L183`, `src/views/authority/roleList.vue#L201-L218`）
  2. 条件：点击「保 存」按钮时 → 组装 employeeRoleList（未勾选 enjoyEmployeeDiscount 时强制将 employeeDiscount 归置为 1），序列化 JSON 并附加 query 参数 shId 调用 /admin/permission/updatePermissionList 提交保存。（`callId`: user__roleList__c002__updatePermissionList） → 结果：根据 res.errno 弹出 success 或 warning 提示。 （`src/views/authority/roleList.vue#L145`, `src/views/authority/roleList.vue#L241-L252`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__roleList__c001__getPermissionList` | handleClickType | `GET /admin/permission/getPermissionList` | `1cdc76a1092df27ed9c8ee72b6ac27f5fcf9fac22fc7f6fa75ab52ffb6ae40dc` | if (val.name === 'second') | `src/views/authority/roleList.vue#L229` |
| `user__roleList__c002__updatePermissionList` | 保 存 | `POST /admin/permission/updatePermissionList` | `7a5ad38710dee8cee6be0607c818b07b4bf62f95ddd3e52f9d6058ede0a84b82` | - | `src/views/authority/roleList.vue#L249` |
| `user__roleList__c003__getRoleList` | getRoleList | `GET /admin/role/list` | `d0b11412a10fcaef187b58b5550194a47a6e5eed96e6a7aa4df7ade6a0f55b25` | - | `src/views/authority/roleList.vue#L277` |
| `user__roleList__c004__getResourceList` | getResourceList | `GET /admin/role/resourceList` | `c01a2fb42d39b0ae75d4278472f8fdbf30e85042d1832956c51ce57e227f55a5` | - | `src/views/authority/roleList.vue#L292` |
| `user__roleList__c005__getResourceSettings` | getResourceSettings | `GET /admin/role/getResourceSettings` | `8414dc762cd417d6b02e20cc562c7e72a2d95c42742713a2606137bbb0808ef9` | - | `src/views/authority/roleList.vue#L303-L306` |
| `user__roleList__c006__updateResourceSetting` | updateResourceSetting | `POST /admin/role/updateResourceSetting` | `5a0bb98240cfc39a6c153b17a3ae2d2f12ea1d286fd1c8cb2a32801d2b2845ba` | - | `src/views/authority/roleList.vue#L352` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `/admin/role/updateResourceSetting`：保存指定资源（通讯录/供应/需求/产品展示）下各会员角色的权限配置。（`src/views/authority/roleList.vue#L352`）
- **[api_mutation]** `/admin/permission/updatePermissionList`：保存会员单位认证员工与非认证员工的权益继承、功能访问及会费折扣配置。（`src/views/authority/roleList.vue#L249`）

- **边界/异常**：初始化阶段 /admin/role/list 或 /admin/role/resourceList 返回 errno !== 0 → 对应 Promise 未调用 resolve() 仅弹出 warning 提示，导致 Promise.all 挂起、后续 getResourceSettings 不会执行。（`src/views/authority/roleList.vue#L270-L299`）
- **边界/异常**：切换至「会员单位员工权限」时 /admin/permission/getPermissionList 返回 errno !== 0 → 弹出 res.errmsg warning 提示，不更新 employeeRoleList。（`src/views/authority/roleList.vue#L229-L231`）
- **边界/异常**：会员单位员工权限保存时未勾选「单位员工会费折扣」 → 前端提交前将对应角色的 employeeDiscount 强制重置为 1（无折扣），避免残留历史折扣值。（`src/views/authority/roleList.vue#L242-L246`）

## 八、待核实项与不确定性

- 无显式不确定项。

# `/cert/certSet` — 证书管理 > 配置证书模板

- **`pageId`**：`cert__certSet` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3198-L3205`

## 一、页面概览

「配置证书模板」页（/cert/certSet）位于「证书管理 -> 配置证书模板」，是单个证书模板的字段配置壳页面：页面自身不发起任何后端请求，仅在 created 中读取 URL query 的 id / certName / templateId / formId，把 certFormId 交给共享组件 xhy-form 渲染字段配置主体，并通过 certNoSlot、certLevelOption 两个插槽定制「编号规则」入口与「等级选项」编辑 UI（后者位于 xhy-form 的「修改字段」弹窗内，不在页面正文）。左侧菜单显隐由后端 res.path 动态重算（仅影响导航展示），但登录后可直接 URL 直达，且本路由无 meta.adminPerm 级别限制。等级选项的增删改、默认值单选、批量填值与翻转等操作全部是组件插槽内的纯前端表单状态操作，点击「规则」则跨页跳转 cert__certNoRule 并携带 certId、certName。

## 二、四层权限与入口约束

- **访问入口**：由「证书管理 -> 证书模板」列表页（cert__certList）中 shId !== 0 的非默认证书行、操作列的「字段」按钮跳转进入（携带 id、formId、certName、templateId、certType），也可通过左侧导航「证书管理 -> 配置证书模板」进入或已登录管理员直接输入 URL 访问。
- **URL 参数**：id=证书模板 ID（this.$route.query.id，写入 this.certId 并作为 xhy-form 的 subjectId）；certName=证书模板名称（写入 this.certName 并作为 xhy-form 的 showTitle）；templateId=底板类型（写入 this.templateId = templateId * 1，本页模板与方法均未再使用）；formId=证书模板对应的表单 ID（写入 this.certFormId，决定 xhy-form 是否渲染）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certSet`） · 静态隐藏：`False`
- 静态路由表中该子路由只声明了 path / name / component / meta.title（「配置证书模板」），没有静态隐藏标记（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色菜单重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, path)，即后端菜单返回 /cert/certSet 时左侧显示、未返回时隐藏；该计算只改导航展示，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在白名单 whiteList 内且 requiresLogin: true，未登录时 permission.js 第 160–168 行判断 !getShId() || !getAdminId() || !getAuthorization() 成立，重定向至 /login（本地 hiddenXhy === '1' 时附带 query.type=1）
- 登录后 beforeEach 先经 loadChamberRoutes 取回角色菜单，再由 getAddRoute 把 asyncRouterMap 全量 addRoutes 注册，守卫只按登录态与 to.matched[].meta.adminPerm 拦截，不按后端菜单路径拦截 URL 直达
- 本路由没有 meta.adminPerm（adminPermGuardLevel: None），getAddRoute 也不做 proRouter 物理裁剪，因此任何已登录管理员都可直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页面主体共享组件 xhy-form 仅在 v-if="certFormId" 成立时渲染；certFormId 只来自 URL query 的 formId，本页没有任何兜底接口去补齐
- xhy-form 以 :showTitle="certName"、:form-id="certFormId"、:subjectId="certId"、:addfieldType="['cert', 'expand']"、:formTypes="formTypes"、:showColumns="['onShow', 'editable', 'required']"、isRefField 挂载；formTypes 把「字段类型」下拉白名单限制为 select / radio / input / imgUpload / date / fileUpload 六种（当前字段已落库的 paramType 会被补回下拉以保证回显，其它类型字段仍照常显示）
- 列头文案被插槽覆写：onShow 槽显示「申请证书可见」、editable 槽显示「变更证书可见」，required 列沿用默认文案
- 「规则」按钮由共享组件 xhy-form 的操作列渲染：仅当字段行 fieldProperty === 'certNo'（证书编号）且 openEdit（默认 true）时，在该行「配置」按钮后的 div 内渲染 certNoSlot 插槽；本页在插槽中放了 el-button type="text" @click.stop="certNoRule"（.stop 阻止冒泡）
- 等级选项插槽 certLevelOption 不在页面正文直接显示：需先在字段表格点「证书等级」字段行（fieldProperty === 'certLevel'）的「配置」按钮，xhy-form 打开「修改字段」弹窗并置 updateFormItemType = 'certLevel' 后才渲染该插槽；插槽内 v-if="updateIdx === index" 的编辑行显示两个 el-input，v-else 显示 el-radio（:label="item.t"）与只读等级值；对勾按钮由 v-show="updateIdx === index" 控制；新增选项输入行由 v-if="addIptVis" 控制；「应用」按钮由 v-show="addValue && startValue" 控制

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中从 this.$route.query 解构 {id = '', certName = '', templateId, formId}，分别写入 this.certId = id、this.certName = certName、this.templateId = templateId * 1、this.certFormId = formId；本页不调用任何接口，也没有 mounted / activated 钩子。；结果：certFormId 有值时 v-if="certFormId" 成立，xhy-form 挂载并由组件 created 自行拉取表单页面与字段数据（其 25 个内部接口不属于本页契约；本页未传 withPage，表单页签不渲染）；certFormId 为空时整页只剩空的 #setQuestionEx 容器。 （证据：`src/views/cert/certSet.vue#L192-L198`, `src/views/cert/certSet.vue#L3-L4`）

## 四、用户核心交互流

### 进入该证书模板的编号规则配置（`flow_cert_no_rule`）
- **触发入口**：`字段表格操作列中 fieldProperty === 'certNo' 的证书编号字段行内的「规则」按钮` / `@click.stop="certNoRule"`（`src/views/cert/certSet.vue#L12-L16`, `src/components/xhyForm/xhyForm.vue#L270-L280`）
- **前置条件**：xhy-form 已渲染（v-if="certFormId" 成立）且字段列表中存在 fieldProperty === 'certNo' 的证书编号字段行——「规则」按钮位于该行操作列的 certNoSlot 插槽内
  1. 条件：无条件 → certNoRule() 执行 this.$router.push({path: '/cert/certNoRule', query: {certId: this.certId, certName: this.certName}})。 → 结果：跳转「证书编号规则」页，目标页以 certId 作为 no-rule 组件的 extendId、以 certName 拼出「证书模板：<certName>」标题。 （`src/views/cert/certSet.vue#L14-L14`, `src/views/cert/certSet.vue#L277-L286`）

### 点选等级选项切换默认值（可再次点击取消）（`flow_radio_default`）
- **触发入口**：`xhy-form「修改字段」弹窗内「等级选项」区的单选框（radio 文案为 {{ item.t }}）` / `@click.native.prevent="radioClick(formInfo, item.t)"`（`src/views/cert/certSet.vue#L29-L32`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；该行不处于编辑态（v-else 分支，即 updateIdx !== index）；点击事件被 .native.prevent 接管，不用 el-radio 默认的选中行为
  1. 条件：无条件 → radioClick(formInfo, t) 执行 formInfo.defaultValue = formInfo.defaultValue === t ? '' : t，随后 this.$forceUpdate()。 → 结果：默认值在「当前项」与「空」之间切换；下方「默认值」文案按 formInfo.defaultValue || '无' 实时回显。 （`src/views/cert/certSet.vue#L271-L275`, `src/views/cert/certSet.vue#L89-L93`）

### 就地编辑等级选项的名称与值（`flow_edit_option`）
- **触发入口**：`「修改字段」弹窗「等级选项」区内选项行右侧的铅笔按钮 → 对勾按钮（el-icon-check）` / `@click="updateIdx = index;optionLabelEdit = item.t;optionValueEdit = item.v" / @click="updateCertOption(formInfo)"`（`src/views/cert/certSet.vue#L37-L40`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；对勾按钮由 v-show="updateIdx === index" 控制，只有当前编辑行可见；值输入框 @input="handleValueInput" 只允许整数与负号
  1. 条件：无条件 → 点铅笔：updateIdx = index、optionLabelEdit = item.t、optionValueEdit = item.v，该行切换为两个 el-input（等级名称 / 等级值）编辑态。 → 结果：目标行进入编辑态，其余行仍是 radio 展示态。 （`src/views/cert/certSet.vue#L23-L28`, `src/views/cert/certSet.vue#L39-L40`）
  2. 条件：在等级值输入框输入时 → handleValueInput(value) 执行 this.optionValueEdit = value.replace(/[^\d-]/g, '')，把非数字与非负号字符过滤掉。 → 结果：等级值输入框只保留整数形态字符，但 '-' 可出现在任意位置（正则不校验位置）。 （`src/views/cert/certSet.vue#L26-L26`, `src/views/cert/certSet.vue#L288-L291`）
  3. 条件：仅在 findIndex(item => item.t === this.optionLabelEdit) 的结果 idx >= 0 && idx !== this.updateIdx 时不通过 → updateCertOption(formInfo) 先做重名校验，命中则 return this.$message.warning('请勿重复！') 并保留编辑态。 → 结果：重名时拒绝提交，用户可继续修改名称。 （`src/views/cert/certSet.vue#L235-L237`）
  4. 条件：重名校验通过后 → 取出 formInfo.option[this.updateIdx]，若原标题等于 formInfo.defaultValue 则同步 defaultValue = this.optionLabelEdit；再写 item.t / item.v 并用 formInfo.option.splice(this.updateIdx, 1, item) 替换，最后清空 this.updateIdx 并执行 formInfo.defaultValue = formInfo.defaultValue || this.optionLabelEdit。 → 结果：该选项名称与值就地更新，行回到 radio 展示态；若原本没有默认值则把新名称设为默认值。 （`src/views/cert/certSet.vue#L239-L248`）

### 删除等级选项并修正默认值（`flow_delete_option`）
- **触发入口**：`「修改字段」弹窗「等级选项」区内选项行右侧的删除按钮（el-icon-delete，type="danger"）` / `@click="delOption(formInfo, index)"`（`src/views/cert/certSet.vue#L41-L42`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；该行处于展示态或编辑态均可删除（按钮无 v-show 限制）
  1. 条件：无条件 → delOption(formInfo, index)：若 formInfo.option[index].t === formInfo.defaultValue 先清空 formInfo.defaultValue；再 formInfo.option.splice(index, 1)；最后 formInfo.defaultValue = formInfo.defaultValue || formInfo.option[0]?.t || ''。 → 结果：该项立即从选项列表消失，默认值回退到剩余第一项或空字符串。 （`src/views/cert/certSet.vue#L265-L269`）

### 新增等级选项（`flow_add_option`）
- **触发入口**：`「修改字段」弹窗「等级选项」区的「添加选项」（el-icon-plus）→ 输入行右侧对勾按钮` / `@click="addOptionIpt" / @click="addCertOption(formInfo)"`（`src/views/cert/certSet.vue#L52-L57`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；新增输入行由 v-if="addIptVis" 控制，默认 false 不显示；等级名称 / 值输入框 maxlength="200"
  1. 条件：无条件 → 点「添加选项」→ addOptionIpt() 只执行 this.addIptVis = true，出现「请输入等级名称」「请输入值」两个输入框与对勾按钮。 → 结果：新增输入行展开，等待填写名称与值。 （`src/views/cert/certSet.vue#L47-L57`, `src/views/cert/certSet.vue#L207-L209`）
  2. 条件：仅在 !this.optionName 时 → addCertOption(formInfo) 先把 addIptVis = false、optionValue = '' 然后直接 return（不提示）。 → 结果：名称为空时静默收起输入行，看上去像「点了没反应」。 （`src/views/cert/certSet.vue#L212-L216`）
  3. 条件：仅在 findIndex(item => item.t === this.optionName) 找到已存在项（idx >= 0）时 → warning('请勿重复添加！') 并清空 optionName / optionValue，保持 addIptVis 不变。 → 结果：同名选项被拒绝，输入框清空等待重填。 （`src/views/cert/certSet.vue#L217-L223`）
  4. 条件：名称非空且不重复时 → formInfo.option.push({t: this.optionName, v: this.optionValue})，置 addIptVis = false，formInfo.defaultValue = formInfo.defaultValue || this.optionName，最后清空 optionName / optionValue。 → 结果：新选项追加到选项列表末尾，选项为空时自动成为默认值，输入行收起。 （`src/views/cert/certSet.vue#L224-L233`）

### 按起始值与递增值批量填写等级值（`flow_batch_value`）
- **触发入口**：`「修改字段」弹窗「等级选项」区的「起始值」「递增值」输入框 + 「应用」按钮` / `@click="valueFillSorting(formInfo)"`（`src/views/cert/certSet.vue#L62-L77`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；「应用」按钮由 v-show="addValue && startValue" 控制，两个输入框都有值才显示；输入框无 type 限制，校验只靠方法内正则
  1. 条件：仅在 /^(-?[1-9]\d*|0)$/.test(this.startValue) 不通过时 → this.startValue = null 并 return this.$message.warning('起始值请输入正整数或者负整数')。 → 结果：起始值被清空，选项值未被改写。 （`src/views/cert/certSet.vue#L252-L255`）
  2. 条件：仅在 /^(-?[1-9]\d*|0)$/.test(this.addValue) 不通过时 → this.addValue = null 并 return this.$message.warning('递增值请输入正整数或者负整数')。 → 结果：递增值被清空，选项值未被改写。 （`src/views/cert/certSet.vue#L256-L259`）
  3. 条件：两个正则都通过后 → formInfo.option.forEach((item, index) => { item.v = this.startValue * 1 + index * this.addValue })。 → 结果：每个选项的等级值按「起始值 + 序号 × 递增值」重算（递增值可为负数即递减）。 （`src/views/cert/certSet.vue#L260-L262`, `src/views/cert/certSet.vue#L69-L74`）

### 翻转等级选项顺序（`flow_flip`）
- **触发入口**：`「修改字段」弹窗「等级选项」区的「翻转」按钮（图标随 flipJudge 在 icon-paixujiangxu / icon-paixushengxu 间切换）` / `@click="flipArray(formInfo)"`（`src/views/cert/certSet.vue#L81-L86`）
- **前置条件**：需先在字段表格点「证书等级」字段行的「配置」按钮，打开 xhy-form 的「修改字段」弹窗（certLevelOption 插槽只在 updateFormItemType === 'certLevel' 时渲染）；选项列表非空才有实际效果
  1. 条件：仅在 !formInfo.option.length 时 → return this.$message.warning('选项列表无数据！')，不执行翻转、也不切换 flipJudge。 → 结果：空列表时只提示，图标与顺序都不变。 （`src/views/cert/certSet.vue#L201-L202`）
  2. 条件：选项列表非空时 → formInfo.option.reverse() 就地反转数组，并 this.flipJudge = !this.flipJudge 切换图标方向。 → 结果：选项展示顺序倒置，图标在升序 / 降序之间切换。 （`src/views/cert/certSet.vue#L203-L204`, `src/views/cert/certSet.vue#L81-L86`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `cert__certNoRule`（参数：certId, certName，`src/views/cert/certSet.vue#L279-L285`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体是共享组件 xhy-form（form-id=certFormId、subjectId=certId、addfieldType=['cert','expand']、showColumns=['onShow','editable','required']、isRefField）：字段新增 / 编辑 / 排序 / 显隐 / 必填等写操作与其内部 25 个接口全部由该组件完成，本页只通过 onShow / editable / certNoSlot / certLevelOption 四个插槽注入自定义 UI。（`src/views/cert/certSet.vue#L3-L97`）
- **[route_navigation]** `cert__certNoRule`：certNoRule() 以 query {certId, certName} push /cert/certNoRule，把当前证书模板交给编号规则页。（`src/views/cert/certSet.vue#L277-L286`）
- **[other]** `formInfo.option / formInfo.defaultValue`：等级选项的增删改、默认值单选、批量填值与翻转均只改 xhy-form 传入的 formInfo 响应式对象，不直接调用接口；是否落库由 xhy-form 自身的保存动作决定。（`src/views/cert/certSet.vue#L201-L275`）

- **边界/异常**：URL query 未携带 formId（例如脱离 cert__certList 的「字段」按钮手动拼地址） → this.certFormId 为 undefined（created 解构未给 formId 默认值、data 初值 '' 被覆盖），v-if="certFormId" 不成立，xhy-form 与「规则」按钮都不渲染，页面只剩 #setQuestionEx 空容器，且本页无任何接口兜底获取 formId。（`src/views/cert/certSet.vue#L3-L4`, `src/views/cert/certSet.vue#L192-L198`）
- **边界/异常**：新增选项时「等级名称」为空（只填了值或都没填）就点对勾 → addCertOption 静默把 addIptVis 置 false 并清空 optionValue 后 return，没有任何提示，交互上表现为「点了没反应」。（`src/views/cert/certSet.vue#L212-L216`）
- **边界/异常**：行内编辑时把等级名称改成与另一个选项同名 → updateCertOption 命中 idx >= 0 && idx !== this.updateIdx，warning('请勿重复！') 后保留编辑态，不写入也不退出编辑。（`src/views/cert/certSet.vue#L236-L237`）
- **边界/异常**：批量填值时起始值或递增值输入 1.5 / +3 / 空 等非合法整数 → 对应输入框被置 null 并提示「正整数或者负整数」，选项的 item.v 全部保持原值不变。（`src/views/cert/certSet.vue#L251-L259`）
- **边界/异常**：选项列表为空时点「翻转」 → 只弹出 warning('选项列表无数据！')，数组不反转、flipJudge 也不切换。（`src/views/cert/certSet.vue#L201-L202`）
- **边界/异常**：created 中 this.templateId = templateId * 1，但模板与方法里均未再使用 templateId（data 初值 0） → query 未带 templateId 时该字段为 NaN，属于无人读取的死数据，不产生可见影响。（`src/views/cert/certSet.vue#L185-L198`）
- **边界/异常**：data 中保留 selectedRow / list / count / form / fieldName / previewObj / addOptionType / loading / updateSortOrderObj / optionEdit 等未被引用的历史字段 → 这些字段在模板与脚本中未被引用（本页为纯前端表单壳），属历史遗留死代码，不影响行为。（`src/views/cert/certSet.vue#L113-L190`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面全部字段级能力（字段新增 / 编辑 / 排序 / 显隐 / 必填配置与 25 个内部接口，含 getDataList、branchList、classificationList、getDataSourceOptions 等）都封装在共享组件 xhy-form 内，未展开在本页入口切片中；本页未传 withPage，表单页签不渲染，字段数据仍由组件 created 的页列表接口带回。本页只通过 showColumns、formTypes、addfieldType 参数与四个插槽定制其行为，因此本页契约 apiCalls 为 0 条。（`src/views/cert/certSet.vue#L3-L97`）
- **[other]**（`refId=None`）：本页 mixins 引入 src/common/mixin.js（local scope），该 mixin 只提供 data / computed / filters / methods 辅助（如 branchIdMixin、haveBranch、日期快捷选项等），不含 created / mounted 等生命周期钩子，因此不会向首屏初始化序列追加请求；本页也没有 mounted / activated 钩子。（`src/views/cert/certSet.vue#L102-L111`）

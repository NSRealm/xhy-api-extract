# `/set/setupChecklist` — 设置管理 > 搭建清单

- **`pageId`**：`set__setupChecklist` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/setupChecklist/index.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3839-L3846`

## 一、页面概览

「搭建清单」页（/set/setupChecklist）位于「设置管理 -> 搭建清单」，是新协会官网/小程序搭建材料的分步采集表单，共 5 步：搭建材料、备案材料、管理员列表、会员等级、微信支付。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，但本路由登录后即可直达、无 meta.adminPerm 限制。页面在 created 中按 shId 拉取 /admin/setupChecklist/detail 回填各步骤表单与提交状态，末步「提交／重新提交」用 collectAllData 汇总 5 个子组件数据后一次 POST /admin/setupChecklist/submit。各步骤子组件只做 COS 直传与静态示例文件下载，自身不直接调用 /admin 业务接口；页内无跨页跳转，仅在本页 5 个步骤间切换。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 搭建清单」进入 /set/setupChecklist；页内无跨页跳转，只在步骤条节点与页脚「上一步」「下一步」之间切换本页 5 个步骤。
- **URL 参数**：shId=协会 ID：created 先取 parseInt(this.$route.query.shId)，为空时回退 parseInt(this.$getShId())，两者都取不到时提示「缺少协会参数」并终止初始化

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/setupChecklist`） · 静态隐藏：`False`
- 路由以子路由形式静态声明在 asyncRouterMap 中（src/router/index.js 第 3839–3846 行），staticHidden=false，也未配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色路径重算 child.meta.hidden：checkPathExistence 命中后端下发的 /set/setupChecklist 时显示，未下发时隐藏；该计算只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在登录白名单（isWhiteList=false）。permission.js 第 158–168 行先判白名单，再判登录态：getShId() / getAdminId() / getAuthorization() 任一缺失即重定向至 /login
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm，也没有 proRouter 物理裁剪，后端菜单路径只决定左侧菜单显隐、不用于拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 状态卡：状态文案取 statusText，submitted 或 status === 1 时为「已提交」并用 success 标签，否则「未提交」并用 info 标签；「最近提交时间」行仅在 submitTime 非空时渲染（v-if="submitTime"）
- 页脚按钮按步骤显隐：「上一步」v-if="currentStep > 0"；「下一步」v-if="currentStep < 4"；提交按钮 v-if="currentStep === 4"，文案由 submitButtonText 决定（已提交为「重新提交」，否则「提交」），并绑定 :loading="submitting"
- 5 个步骤内容全部常驻渲染，用 v-show="currentStep === 0" 到 v-show="currentStep === 4" 控制显隐，切换步骤不会重新请求数据
- 步骤条图标状态由 getStepStatus(idx) 计算：idx === currentStep 返回 'process'；否则在子组件 ref.isComplete() 为真时返回 'success'，其余返回 'wait'（该状态只是视觉提示，不阻断提交）
- Step1 注册账号信息按公众号情况切换：v-if="hasOfficialAccount === 1" 显示「邮箱（小程序）/密码（小程序）」，v-else 显示「邮箱（注册公众号）/密码（公众号）/邮箱（注册小程序）/密码（小程序）」
- Step1/Step2/Step5 上传预览：字段非空时渲染预览容器，isImageUrl(url) 为真渲染 <img> 缩略图，否则渲染 <a> 文件链接（文件名由 extractFileNameFromUrl 解码）；例外是 Step2 法人/管理员身份证 4 个上传项固定用 el-image 渲染缩略图并支持点击预览，不做图片类型判断
- Step3「删除」按钮 :disabled="form.adminList.length <= 1"，管理员至少保留 1 行
- Step4「总会」卡片不可删（模板 v-if="branchIdx > 0"）；总会名称用只读 el-input 展示（v-if="branchIdx === 0"），类型下拉 :disabled="branchIdx === 0"；会员等级「删除」按钮 :disabled="branch.jobs.length <= 1"
- Step5 线下照片上传控件与按钮均 :disabled="offlinePhotoList.length >= 2"，按钮文案 {{ offlinePhotoList.length >= 2 ? '已上传2张' : '选择文件' }}；照片删除按钮仅在 offlinePhotoList.length 非空时渲染
- Step5 负责人信息区块与「示例文件」下载入口仅在 v-if="form.paymentNeedAgent === 1"（是否负责人代替法人开关打开）时渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/setupChecklist/detail、POST /admin/setupChecklist/submit），均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解析协会 ID：先取 parseInt(this.$route.query.shId)，为空时回退 parseInt(this.$getShId()) 赋给 this.shId。；结果：this.shId 为空（NaN 或 0）时 $message.error('缺少协会参数') 并 return，不发起任何请求，页面停留在空表单；否则继续执行 checkStatus。 （证据：`src/views/setupChecklist/index.vue#L105-L112`）
2. **[created]** 条件：仅在 this.shId 为真值时（created 第 109–112 行未提前 return） → 调用 checkStatus()：先置 loading=true，再 await getSetupChecklistDetail({ shId: this.shId }) 拉取搭建进度。（覆盖 `callId`: set__setupChecklist__c001__getSetupChecklistDetail）；结果：errno === 0 且 res.data 存在时执行 applyRemoteData：置 submitted = data.status === 1、status、submitTime，并在 $nextTick 中用 restoreFormData 回填 hasOfficialAccount 与 step1~step5 五个子组件的表单字段（通过 $refs 反射调用子组件 restoreData）；首次渲染即用 v-show 挂载全部 5 个步骤组件。 （证据：`src/views/setupChecklist/index.vue#L116-L129`, `src/views/setupChecklist/index.vue#L130-L151`, `src/views/setupChecklist/index.vue#L22-L30`）

## 四、用户核心交互流

### 在 5 个搭建步骤之间切换（`flow_step_navigation`）
- **触发入口**：`步骤条节点 / 「上一步」 / 「下一步」` / `@click.native="currentStep = idx"、@click="prevStep"、@click="nextStep"`（`src/views/setupChecklist/index.vue#L13-L19`, `src/views/setupChecklist/index.vue#L33-L34`）
- **前置条件**：「上一步」仅在 currentStep > 0 时渲染，「下一步」仅在 currentStep < 4 时渲染；5 个步骤内容用 v-show 常驻挂载，切换步骤不重新请求数据、也不触发校验
  1. 条件：无条件 → 点击步骤条任一节点，直接把 this.currentStep 置为该节点下标（不做表单校验、不发接口）。 → 结果：setup-content 内对应步骤显示；非当前步在子组件 isComplete() 为真时步骤条图标显示 success，否则显示 wait。 （`src/views/setupChecklist/index.vue#L12-L20`, `src/views/setupChecklist/index.vue#L162-L169`）
  2. 条件：仅在「上一步」可见（currentStep > 0）时 → prevStep() 执行 if (this.currentStep > 0) this.currentStep--。 → 结果：回退到上一步骤。 （`src/views/setupChecklist/index.vue#L33`, `src/views/setupChecklist/index.vue#L170-L172`）
  3. 条件：仅在「下一步」可见（currentStep < 4）时 → nextStep() 执行 if (this.currentStep < 4) this.currentStep++。 → 结果：前进到下一步骤，第 4 步（currentStep === 4）时页脚按钮切换为提交按钮。 （`src/views/setupChecklist/index.vue#L34`, `src/views/setupChecklist/index.vue#L173-L175`）

### 提交 / 重新提交搭建清单（`flow_submit_checklist`）
- **触发入口**：`{{ submitButtonText }}（未提交时显示「提交」，已提交后显示「重新提交」）` / `@click="handleSubmit"，并绑定 :loading="submitting"`（`src/views/setupChecklist/index.vue#L35`, `src/views/setupChecklist/index.vue#L92-L94`）
- **前置条件**：提交按钮仅在 currentStep === 4（微信支付步骤）时渲染；提交前不调用任一步骤子组件的 validate（各子组件 validate 均为 callback(true)），子表单缺项不会阻断提交，以服务端 errmsg 为准
  1. 条件：无条件 → handleSubmit() 直接 await doSubmit()；doSubmit 先置 submitting=true，再调用 collectAllData() 依次通过 $refs 反射调用 step1~step5 的 collectData()，用 Object.assign 合并为扁平数据。 → 结果：得到 5 步表单数据；其中 Step3 的 adminList 与 Step4 的 branchList 以 JSON.stringify 字符串返回，Step5 的 paymentNeedAgent 保留数值、其余字段空值归一为 ''。 （`src/views/setupChecklist/index.vue#L152-L161`, `src/views/setupChecklist/index.vue#L176-L182`, `src/views/setupChecklist/steps/Step3Admin.vue#L133-L137`, `src/views/setupChecklist/steps/Step4Jobs.vue#L249-L253`, `src/views/setupChecklist/steps/Step5Payment.vue#L278-L284`）
  2. 条件：无条件 → 拼装 payload = { shId: this.shId, hasOfficialAccount: this.hasOfficialAccount, ...data }，await submitSetupChecklist(payload) 一次性提交 5 步数据。（`callId`: set__setupChecklist__c002__submitSetupChecklist） → 结果：errno === 0 时按 this.submitted 提示「重新提交成功」或「提交成功」，随后 submitted=true、status=1（STATUS_SUBMITTED）、submitTime 取 res.data.submitTime（缺失时保留原值）。 （`src/views/setupChecklist/index.vue#L183-L193`, `src/views/setupChecklist/index.vue#L49`）
  3. 条件：仅在 errno !== 0 或请求抛出异常时 → errno !== 0 时 $message.error(res.errmsg || '提交失败')，不改动 submitted / status / submitTime；请求抛异常时在 catch 中 $message.error('提交失败')；finally 始终置 submitting=false。 → 结果：提交失败仅做错误提示，状态卡维持「未提交」，可修正后重新提交。 （`src/views/setupChecklist/index.vue#L194-L201`）

### 切换「是否已有公众号」并联动注册账号表单项（`flow_toggle_official_account`）
- **触发入口**：`是否已有公众号（有公众号 / 无公众号）` / `:value="hasOfficialAccount" @input="onHasOfficialAccountChange"`（`src/views/setupChecklist/steps/Step1Material.vue#L5-L9`）
- **前置条件**：Step1Material 通过 props.hasOfficialAccount 接收父组件值，默认 1（有公众号）
  1. 条件：无条件 → 选择后触发 onHasOfficialAccountChange(val)，子组件 $emit('update:hasOfficialAccount', val)，父组件用 @update:hasOfficialAccount="hasOfficialAccount = $event" 回写。 → 结果：Step1 注册账号信息区块在 v-if="hasOfficialAccount === 1"（小程序邮箱/密码）与 v-else（公众号邮箱/密码 + 小程序邮箱/密码）之间切换，该值随提交 payload 的 hasOfficialAccount 字段一并提交。 （`src/views/setupChecklist/steps/Step1Material.vue#L12-L34`, `src/views/setupChecklist/steps/Step1Material.vue#L190-L192`, `src/views/setupChecklist/index.vue#L23-L25`）

### 上传搭建材料/备案材料/支付材料（COS 直传）（`flow_upload_material_files`）
- **触发入口**：`选择文件（营业执照、登记证书、申请表、身份证、授权函等）` / `el-upload :on-change="file => handleUpload('<field>', file)"`（`src/views/setupChecklist/steps/Step1Material.vue#L87`, `src/views/setupChecklist/steps/Step2Filing.vue#L8`, `src/views/setupChecklist/steps/Step5Payment.vue#L8`）
- **前置条件**：各 el-upload 均设置 :auto-upload="false"、:show-file-list="false"，由 on-change 手动接管上传
  1. 条件：仅在 fileObj.raw 存在时（否则直接 return） → 三个步骤子组件各自调用 cosUploadFile 直传：「setup」（Step1）、「setupChecklist + filing」（Step2）、「setup + payment」（Step5），成功后用 $set(this.form, field, url) 回写字段。 → 结果：表单字段写入 COS 地址，预览区按 isImageUrl(url) 渲染缩略图或文件链接（Step2 身份证 4 项例外，用 el-image 预览）；子组件自身未直接发 /admin 业务请求（COS 上传工具内部的请求见 uncertainties）。 （`src/views/setupChecklist/steps/Step1Material.vue#L200-L206`, `src/views/setupChecklist/steps/Step2Filing.vue#L185-L193`, `src/views/setupChecklist/steps/Step5Payment.vue#L217-L223`）
  2. 条件：仅在 Step5「线下照片」上传时；offlinePhotoList.length >= 2 会被拦截 → handleOfflinePhotoUpload 先判 if (this.offlinePhotoList.length >= 2) → $message.warning('最多上传2张照片') 并 return；否则 cosUploadFile 后把新 URL 以逗号追加到 form.paymentOfflinePhoto。 → 结果：最多 2 张照片（第 1 张标注「门头」、第 2 张标注「办公室」），满 2 张后上传控件 :disabled 且按钮文案变为「已上传2张」。 （`src/views/setupChecklist/steps/Step5Payment.vue#L33-L49`, `src/views/setupChecklist/steps/Step5Payment.vue#L240-L251`）
  3. 条件：仅在 offlinePhotoList.length 非空时（删除按钮 v-if="offlinePhotoList.length"） → removeOfflinePhoto(idx) 复制 offlinePhotoList 后 splice(idx, 1)，再用 $set(this.form, 'paymentOfflinePhoto', list.join(',')) 回写。 → 结果：该照片从预览区移除，右下方提示「需要两张照片，门头和办公室各一张（N/2）」的计数同步递减，剩余不足 2 张时上传控件重新可用。 （`src/views/setupChecklist/steps/Step5Payment.vue#L41-L48`, `src/views/setupChecklist/steps/Step5Payment.vue#L252-L256`）

### 下载备案/授权函示例文件（`flow_download_sample_file`）
- **触发入口**：`示例文件` / `@click="downloadSampleFile('filingMinaAuthLetter' | 'filingGuangdongServiceCommitment' | 'filingWebsiteAuthLetterShanghai' | 'filingWebsiteAuthLetterNonShanghai')"，Step5 为 @click="downloadSampleFile"`（`src/views/setupChecklist/steps/Step2Filing.vue#L77`, `src/views/setupChecklist/steps/Step2Filing.vue#L93`, `src/views/setupChecklist/steps/Step2Filing.vue#L109`, `src/views/setupChecklist/steps/Step2Filing.vue#L125`, `src/views/setupChecklist/steps/Step5Payment.vue#L141`）
- **前置条件**：Step2Filing 与 Step5Payment 均混入 src/common/mixin.js，下载统一走 mixin 的 downloadFileMixin；Step5 的「示例文件」仅在 form.paymentNeedAgent === 1 时渲染
  1. 条件：仅在 field 在 SAMPLE_FILE_MAP 中有映射时（无映射直接 return） → Step2Filing 的 downloadSampleFile(field) 取 SAMPLE_FILE_MAP 中 static.xiehuiyi.com 的 .doc/.docx 静态地址；Step5Payment 的 downloadSampleFile() 无参数、固定用 SAMPLE_AUTH_LETTER_URL（微信支付授权函 .docx）。两者都调用 this.downloadFileMixin({ fileUrl, fileName }) 下载，fileName 由 extractFileNameFromUrl 解码得到，取不到时用「示例文件」。 → 结果：downloadFileMixin 在 consoleH5 iframe 场景复制链接并弹「请打开浏览器下载」确认框；普通控制台对非图片地址 window.open(fileUrl, '_blank') 直接打开下载；否则用 XHR 取 blob 后创建 <a download> 触发本地下载。本页 5 个示例文件都是 .doc/.docx（hasImgUrlMixin 为 false）：普通控制台下实际走 window.open 分支，consoleH5 iframe 下走上面的复制链接分支，XHR blob 分支在本页不会触发。 （`src/views/setupChecklist/steps/Step2Filing.vue#L149-L154`, `src/views/setupChecklist/steps/Step2Filing.vue#L194-L203`, `src/views/setupChecklist/steps/Step5Payment.vue#L224-L229`, `src/common/mixin.js#L365-L399`, `src/views/setupChecklist/steps/Step5Payment.vue#L176`）

### 维护管理员列表行（`flow_admin_rows`）
- **触发入口**：`「添加管理员」 / 行内「删除」` / `@click="addRow"、@click="removeRow(scope.$index)"`（`src/views/setupChecklist/steps/Step3Admin.vue#L4`, `src/views/setupChecklist/steps/Step3Admin.vue#L55-L62`）
- **前置条件**：表格初始 4 行由 DEFAULT_ROWS 生成：秘书长（级别 2）、副秘书长、秘书、秘书（级别 1）；「删除」按钮 :disabled="form.adminList.length <= 1"
  1. 条件：无条件 → addRow() 向 this.form.adminList push { job: '', name: '', mobile: '', level: '1' }。 → 结果：表格新增一空行，可填写职务/姓名/电话/级别，默认级别为「普通管理员」。 （`src/views/setupChecklist/steps/Step3Admin.vue#L80-L85`, `src/views/setupChecklist/steps/Step3Admin.vue#L118-L120`）
  2. 条件：仅在 form.adminList.length > 1 时（按钮 disabled 由长度 <= 1 决定，方法内亦再次拦截） → removeRow(index) 执行 if (this.form.adminList.length <= 1) return; this.form.adminList.splice(index, 1)。 → 结果：移除该行，至少保留 1 条管理员记录。 （`src/views/setupChecklist/steps/Step3Admin.vue#L121-L124`）

### 维护分支机构与会员等级（`flow_branch_and_jobs`）
- **触发入口**：`「添加分支机构」 / 「删除」 / 分支机构类型下拉 / 「添加等级」 / 等级行「删除」` / `@click="addBranch"、@click="removeBranch(branchIdx)"、@change="handleBranchTypeChange(branchIdx)"、@click="addJob(branchIdx)"、@click="removeJob(branchIdx, scope.$index)"`（`src/views/setupChecklist/steps/Step4Jobs.vue#L4`, `src/views/setupChecklist/steps/Step4Jobs.vue#L14`, `src/views/setupChecklist/steps/Step4Jobs.vue#L30-L44`, `src/views/setupChecklist/steps/Step4Jobs.vue#L49`, `src/views/setupChecklist/steps/Step4Jobs.vue#L97-L104`）
- **前置条件**：数组第 0 个机构固定为「总会」：名称输入框只读且类型下拉 :disabled="branchIdx === 0"，删除按钮 v-if="branchIdx > 0"；每个机构的等级行「添加等级」按钮常显，「删除」按钮 :disabled="branch.jobs.length <= 1"
  1. 条件：无条件 → addBranch() 向 form.branches push { name: '', type: '2', jobs: createJobsByType('2') }。 → 结果：新增一张分支机构卡片，标题取「分支机构 N」或已填名称，名称可编辑，等级列表按类型默认值生成。 （`src/views/setupChecklist/steps/Step4Jobs.vue#L4-L15`, `src/views/setupChecklist/steps/Step4Jobs.vue#L205-L211`）
  2. 条件：仅在 branchIdx > 0（非总会）且按钮可见时 → removeBranch(branchIdx) 执行 if (branchIdx <= 0) return; this.form.branches.splice(branchIdx, 1)。 → 结果：移除该分支机构及其等级列表；总会在模板与方法双重限制下不可删除。 （`src/views/setupChecklist/steps/Step4Jobs.vue#L212-L217`）
  3. 条件：仅在分支机构类型下拉 change 时 → handleBranchTypeChange(branchIdx)：branchIdx === 0 时把 type 强制置 '0' 并 return（「总会」卡片该下拉 :disabled="branchIdx === 0"，此分支实际不可由 UI 触发）；否则在 !branch.type 时直接 return，否则 branch.jobs = createJobsByType(branch.type)。 → 结果：切换机构类型会按新类型重建该机构的会员等级列表，已填写的等级内容被重置。 （`src/views/setupChecklist/steps/Step4Jobs.vue#L26-L46`, `src/views/setupChecklist/steps/Step4Jobs.vue#L218-L228`）
  4. 条件：无条件（添加）；删除需 jobs.length > 1 → addJob(branchIdx) 向该机构 jobs push createEmptyJob()；removeJob(branchIdx, jobIdx) 在 jobs.length <= 1 时 return，否则 splice(jobIdx, 1)。 → 结果：机构下可增减会员等级行，每个机构至少保留 1 个等级。 （`src/views/setupChecklist/steps/Step4Jobs.vue#L46-L60`, `src/views/setupChecklist/steps/Step4Jobs.vue#L229-L238`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__setupChecklist__c001__getSetupChecklistDetail` | checkStatus | `GET /admin/setupChecklist/detail` | `54c4197eaa198b00e8aa9f273f99737663b77f77c0793abc08d9dab83d0f0df7` | - | `src/views/setupChecklist/index.vue#L119` |
| `set__setupChecklist__c002__submitSetupChecklist` | doSubmit | `POST /admin/setupChecklist/submit` | `21c73f7b45fcb7d73c4de87d6c2c5411af3273b0083ee881eab617bc9494c3f5` | - | `src/views/setupChecklist/index.vue#L188` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__setupChecklist__c002__submitSetupChecklist` | `data.submitTime` | `submitTime` | 是 | - | `src/views/setupChecklist/index.vue#L193` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `/admin/setupChecklist/submit`：末步「提交／重新提交」把 5 个步骤子组件的 collectData 结果连同 shId、hasOfficialAccount 一次 POST 提交，成功后本地置 submitted=true、status=1 并回写 submitTime。（`src/views/setupChecklist/index.vue#L183-L196`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：Step1（cosUploadFile 一级目录 'setup'）、Step2（一级 'setupChecklist'、二级 'filing'）、Step5（一级 'setup'、二级 'payment'）的材料文件与线下照片经 src/api/cos.js#cosUploadFile 直传 COS：先向资源服务换取临时凭证（src/plugins/cos.js#L12-L18），再 putObject 上传，成功后把返回 URL 用 $set 写回本地表单，并异步调用 /admin/CosInfo/insertCosInfo 登记文件（未接 then/catch；src/api/cos.js#L161、src/api/album.js#L65-L67）；表单数据本身直到末步提交才落库。（`src/views/setupChecklist/steps/Step1Material.vue#L203`, `src/views/setupChecklist/steps/Step2Filing.vue#L190`, `src/views/setupChecklist/steps/Step5Payment.vue#L220-L221`, `src/views/setupChecklist/steps/Step5Payment.vue#L247-L249`, `src/api/cos.js#L105-L109`, `src/api/cos.js#L161`, `src/api/album.js#L65-L67`, `src/plugins/cos.js#L12-L18`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin（static.xiehuiyi.com 模板文件）`：Step2 的 4 个备案模板与 Step5 的微信支付授权函模板通过 downloadFileMixin 下载：consoleH5 iframe 内复制链接并提示「请打开浏览器下载」，普通控制台对非图片地址 window.open 打开，图片类地址走 XHR blob + a.download。（`src/views/setupChecklist/steps/Step2Filing.vue#L194-L203`, `src/views/setupChecklist/steps/Step5Payment.vue#L224-L229`, `src/common/mixin.js#L365-L399`）

- **边界/异常**：$route.query.shId 与 $getShId() 都解析不出协会 ID → created 中 $message.error('缺少协会参数') 后直接 return，不调用 /admin/setupChecklist/detail，页面停留在空表单。（`src/views/setupChecklist/index.vue#L106-L112`）
- **边界/异常**：detail 返回 errno !== 0 或无 data，或请求在 HTTP/网络层抛出异常 → 业务失败（errno 非 0 或无 data）时页面层不提示，只由 finally 关闭 loading；HTTP/网络异常由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，checkStatus 的 catch 仅 console.error(e)（不追加页面提示），finally 同样关闭 loading。两种情况下状态卡维持「未提交」、各步骤表单保持默认值。（`src/views/setupChecklist/index.vue#L116-L129`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：detail / submit 返回业务 errno 401/556 或 496（HTTP 200、res.errno 为特殊业务码） → 全局 axios 响应拦截器在成功分支先按特殊 errno 处理：401/556 触发 handleSessionExpiration（提示「登录过期，请重新登录！」、清会话、1 秒后跳 /login）；496 弹出「网站已升级，请点击确认刷新页面！」并在确认后 location.reload()。detail 本身不弹页面提示；submit 随后仍会走 else 分支 $message.error(res.errmsg || '提交失败')。（`src/plugins/axios.js#L160-L175`, `src/plugins/axios.js#L78-L128`）
- **边界/异常**：提交时步骤内仍有必填项未填 → doSubmit 不调用任何子组件 validate（各子组件 validate 均为 callback(true)），提交请求照常发出，缺项提示完全依赖服务端返回的 errmsg。（`src/views/setupChecklist/index.vue#L176-L202`, `src/views/setupChecklist/steps/Step1Material.vue#L236-L238`, `src/views/setupChecklist/steps/Step4Jobs.vue#L246-L248`）
- **边界/异常**：提交成功但响应体缺少 data.submitTime → submitTime 保留原值（此时为 ''），状态卡「最近提交时间」行因 v-if="submitTime" 不渲染；submitted / status 仍置为已提交。（`src/views/setupChecklist/index.vue#L8`, `src/views/setupChecklist/index.vue#L193`）
- **边界/异常**：不处于第 5 步（currentStep !== 4）时想提交 → 提交按钮 v-if="currentStep === 4" 不渲染，无法触发 doSubmit；用户必须先点「下一步」或步骤条第 5 个节点。（`src/views/setupChecklist/index.vue#L34-L35`）
- **边界/异常**：线下照片已满 2 张后继续选择文件 → 上传控件与按钮均 :disabled，届时即使触发 on-change，handleOfflinePhotoUpload 也会以 $message.warning('最多上传2张照片') 拦截，不发起 COS 上传。（`src/views/setupChecklist/steps/Step5Payment.vue#L33-L49`, `src/views/setupChecklist/steps/Step5Payment.vue#L243-L246`）
- **边界/异常**：Page 的步骤条状态与必填完成度不一致 → getStepStatus 依据子组件 isComplete() 显示 success/wait，但这只是视觉提示：未填完的步骤同样可以点击步骤条直达或直接提交，不存在前置阻断。（`src/views/setupChecklist/index.vue#L162-L169`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：5 个步骤均为本地折叠子组件（Step1Material ~ Step5Payment），父页面依赖 $refs 反射约定方法 restoreData / collectData（方法缺失时静默跳过）交互，子组件自身不直接调用 /admin 业务接口；但共享上传工具 src/api/cos.js#cosUploadFile 内部会先 POST 资源服务 /cos/authV2 取临时凭证（src/plugins/cos.js#L12-L18），上传成功后还会异步 POST /admin/CosInfo/insertCosInfo 登记文件（src/api/cos.js#L161；接口定义见 src/api/album.js#L65-L67），这两条不在页面契约 apiCalls 内，因此本页 apiCalls 仍只有 detail 与 submit 两条。（`src/views/setupChecklist/index.vue#L138-L161`, `src/views/setupChecklist/index.vue#L22-L30`, `src/api/cos.js#L105-L109`, `src/api/cos.js#L161`, `src/api/album.js#L65-L67`, `src/plugins/cos.js#L12-L18`）

# `/cert/certTemEdit` — 证书管理 > 编辑证书

- **`pageId`**：`cert__certTemEdit` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certTemEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3223-L3230`

## 一、页面概览

「编辑证书」页（/cert/certTemEdit）位于「证书管理 -> 编辑证书」，是证书模板的新增/编辑双态表单页：由证书列表页顶部「添加证书模板」按钮（addCert）不带 query 进入新增态，或由行内「编辑」按钮（certEdit）带 query.id 进入编辑态（命中默认单位/个人证书时额外带 memberCert）。首屏在 created 中按 query.id 条件请求 /admin/cert/templateDetail 回填表单与多页底板，并无条件请求 /admin/classification/getList（type=13）填充「证书分类」下拉。核心能力是证书底板图片经 COS 直传、多页底板复制/删除/添加与翻页、在底图上画框划分区域并富文本编辑、插入变量与模板选择，最终由「保存」调用 createCert 或 updateCert 后关闭页签返回上一页。费用设置、多模板等级映射、变量插入条与 135 富文本编辑器分别由共享组件 cert-fee、multi-template-cert、insert-var-bar、Editor 承担。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「证书管理 -> 编辑证书」进入 /cert/certTemEdit；实际业务入口在「证书管理 -> 证书列表」（src/views/cert/certList.vue）：「添加证书模板」按钮 addCert() 以无 query 的 /cert/certTemEdit 进入新增态；表格行内「编辑」按钮 certEdit(row) 先 await getTemplateCertSet 比对默认证书，再以 query {id: row.id}（该行是默认单位/个人证书时追加 memberCert: memberCert*1）进入编辑态；证书申领组件 addOrEditCert 的「配置证书底板」navigateToCertTemEdit() 也以 query {id: certForm.certId} 直达本页（src/components/certComponents/addOrEditCert.vue#L1125-L1133）。
- **URL 参数**：id=证书ID：created 中读 this.$route.query 写入 certForm.id，非空即进入编辑态并触发 getDetail()；memberCert=是否会员默认证书：!!memberCert 写入 isMemberCert，仅影响「插入图片」中「会员名片二维码」选项是否可选；无 query 参数时按新增态渲染：证书类型下拉可选、费用行与多模板复选框不渲染，保存调用 createCert

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certTemEdit`） · 静态隐藏：`False`
- 静态路由表项（path: 'certTemEdit'，name: 'certTemEdit'，meta.title: '编辑证书'）未声明 hidden，也未配置 meta.adminPerm（src/router/index.js#L3223-L3230，父级 /cert 定义于 #L3171-L3179）
- 左侧菜单显隐在登录后由 permission.js 的 getAddRoute 依据后端返回的 res.path 动态重算：本路由无 adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/cert', 'certTemEdit')，后端返回该路径时左侧菜单显示，未返回时隐藏（src/permission.js#L31-L53，核心赋值在 #L42-L44）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 beforeEach 的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）中，缺少 shId / adminId / Authorization 任一登录要素时会被 next({path: '/login'}) 重定向（src/permission.js#L135、#L158-L168）
- 登录后动态路由经 store.dispatch('GenerateRoutes') 后由 router.addRoutes(addRouter) 全量注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（本路由无 adminPerm），不按后端菜单路径拦截 URL 直达（src/permission.js#L116-L117、#L170-L178）

### 2.3 页内控件门控（`uiElementGuards`）
- 证书类型下拉在编辑态被锁定：:disabled="!!certForm.id"，选项固定为「单位证书(1)」「人员证书(2)」（src/views/cert/certTemEdit.vue#L11-L21）
- 「证书申领&费用：」整行仅 v-if="certForm.id" 渲染；其中 cert-fee 组件再由 v-show="certForm.applyEnable" 控制，勾选「可申领实体证书」后才显示（src/views/cert/certTemEdit.vue#L28-L38）
- 「允许会员上传编辑证书」「用户变更删除证书需审核」两个复选框仅 v-if="version <= '3.1.6'" 渲染，后者还需 v-if="certForm.uploadEnable"（src/views/cert/certTemEdit.vue#L40-L47）
- 「多模板证书」复选框仅 v-if="certForm.id" 渲染，并由 :disabled="certForm.multiTemplate" 在已开启后锁定不可再取消；multi-template-cert 以 :setShow="certForm.multiTemplate" 接收状态（src/views/cert/certTemEdit.vue#L55-L72）
- 证书底板设置区默认收起：外层 div 由 v-show="isShowMore" 控制，点击「证书底板设置」文本切换 isShowMore 并联动箭头图标 el-icon-arrow-up / el-icon-arrow-down（src/views/cert/certTemEdit.vue#L116-L123）
- 底板翻页按钮边界：上一页 :disabled="pages.length <= 1 || pagesIndex < 1"，下一页 :disabled="pages.length <= 1 || pages.length === pagesIndex+1"；页码显示 {{ pagesIndex+1 }} / {{ pages.length }}（src/views/cert/certTemEdit.vue#L254-L258）
- 「删除当前证书页面」的 :disabled="pages.length < 1" 实际恒不成立（pages 初值即 1 页且只会增加，最少 1 页），按钮始终可点，仅剩 1 页时点它等价于清空当前页；「证书预览」「底板尺寸切换」仅 v-if="certForm.templateUrl" 时渲染（src/views/cert/certTemEdit.vue#L146-L152、#L272-L277）
- 未上传底板时显示红字「请上传图片！」（v-show="!certForm.templateUrl"），无底图占位为 600px 灰色块；尺寸占比提示「此证书是真实证书的 {{ percentage }} 大小」由 v-show="certForm.templateUrl && isShowMore" 控制（src/views/cert/certTemEdit.vue#L137-L139、#L250-L252、#L328-L341）
- 「划分区域」手动输入框仅 v-show="certForm.templateUrl && b_i !==''" 时出现；选中选框才显示删除圆点与四个角拖动点（v-if="b_i == index+''"），辅助线容器由 v-if="isShowGuideLines" 控制（src/views/cert/certTemEdit.vue#L156-L176、#L213-L242）
- 「插入图片」选项动态追加：「会员名片二维码」仅 isMemberCert 为真时加入，「个人证件照」仅 certForm.type === 2 && !certForm.id 时加入（src/views/cert/certTemEdit.vue#L1575-L1584）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 开头解构路由参数：let {id, memberCert} = this.$route.query，写入 this.certForm.id = id 与 this.isMemberCert = !!memberCert；此步不发请求，只决定后续是否加载详情以及图片变量可选范围。；结果：确定本页处于新增态（id 为空）或编辑态（id 有值），并记录是否为会员默认证书。 （证据：`src/views/cert/certTemEdit.vue#L483-L487`）
2. **[created]** 条件：仅在 this.certForm.id 为真（即 URL 带 query.id）时 → 调用 getDetail()：以 {shId: this.$getShId(), id: this.certForm.id} 组装参数，并在 if (this.type !== -1) 成立时补 params.type = this.type；await certTempDetail(params) 后按 res.errno 提示，errno === 0 时把 res.data 交给 certEdit() 回填 certForm 全部字段、pages 多页底板（剔除 createTime/updateTime/deleted），取第一页调用 initPageSettingToPage(0)，最后 await FormUtils.getFirstFieldList({formId}) 生成文字/图片插入变量清单（insertTempWord、insertTempImgWord）。（覆盖 `callId`: cert__certTemEdit__c002__certTempDetail）；结果：编辑态下证书类型、名称、分类、有效期、各复选框与多页底板按详情回填，插入变量清单按 formId 对应表单字段生成；errno !== 0 时只提示、表单保持默认值。 （证据：`src/views/cert/certTemEdit.vue#L488`, `src/views/cert/certTemEdit.vue#L751-L762`, `src/views/cert/certTemEdit.vue#L1416-L1468`, `src/utils/formUtils.js#L85-L93`）
3. **[created]** 条件：无条件 → 调用 setUeditorConfig()：以 this.$config.ueditor135Config 为基础合成 ueditor135Config（initialFrameHeight: 484、open_editor: false，工具栏裁剪为 bold/italic/forecolor/…/simpleupload/source 等），供模板中 ref="editor" 的 Editor 组件初始化。；结果：135 富文本编辑器以定制工具栏与固定初始高度挂载，作为证书文字编辑区。 （证据：`src/views/cert/certTemEdit.vue#L490`, `src/views/cert/certTemEdit.vue#L1351-L1376`, `src/views/cert/certTemEdit.vue#L310-L317`）
4. **[created]** 条件：无条件（方法内前置守卫 if (this.certTagList?.length) return; 在首屏 certTagList 为空数组时不生效） → 调用 getCertTagList()：以 {shId, type: 13, page: 1, size: 10000} 调 classificationList，errno === 0 时把 res.data.list 写入 certTagList，用于「证书分类」下拉选项。与上一步 getDetail 一样都未加 await，created 内按源码顺序同步发起、异步并发完成。（覆盖 `callId`: cert__certTemEdit__c001__classificationList）；结果：「证书分类：」下拉一次性拉取全部 type=13 证书分类（size=10000），可与详情回填同时完成。 （证据：`src/views/cert/certTemEdit.vue#L491`, `src/views/cert/certTemEdit.vue#L495-L507`, `src/views/cert/certTemEdit.vue#L90-L94`）
5. **[created]** 条件：无条件 → this.version = getLocal('version')：从 localStorage 读取本地版本号，模板用 version <= '3.1.6' 的字符串比较决定「允许会员上传编辑证书」「用户变更删除证书需审核」两个旧版复选框是否渲染。；结果：读到的版本号进入 this.version，控制 3.1.6 及以下版本专属的会员上传/审核勾选项显隐。 （证据：`src/views/cert/certTemEdit.vue#L492`, `src/views/cert/certTemEdit.vue#L40-L47`）

## 四、用户核心交互流

### 上传或重新上传证书底板图片（`flow_upload_plate`）
- **触发入口**：`上传图片 / 重新上传` / `:http-request="httpRequestCos"（配合 :before-upload="beforeUploadMixin"、:on-success="(res, file) => uploadSuccess(res, file)"、:show-file-list="false"、action=""）`（`src/views/cert/certTemEdit.vue#L128-L136`）
- **前置条件**：「证书底板设置」已展开（上传区在 v-show="isShowMore" 的容器内）；选择文件类型限定 .jpg/.jpeg/.png（accept），且需通过 beforeUploadMixin 的类型与 20MB 大小校验
  1. 条件：仅在选中文件后触发 before-upload 时 → beforeUploadMixin(file) 校验：file.type 不在 acceptImgMixin 列表内时提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」并 return false；file.size / 1024 / 1024 > 20 时提示「单张照片不能超过 20M！」并 return false。 → 结果：校验不通过则上传被拦截，底板图片不变。 （`src/views/cert/certTemEdit.vue#L128-L130`, `src/common/mixin.js#L433-L444`）
  2. 条件：仅在文件校验通过后 → 走自定义上传 httpRequestCos({file, onSuccess})：调用 cosUploadFile(file, "cert", "basebg") 直传 COS，成功后手动回调 onSuccess(res, file)，进而触发 uploadSuccess(res)。 → 结果：底板图片上传到 COS 并拿到可访问地址，不经过后台接口中转。 （`src/views/cert/certTemEdit.vue#L1410-L1414`, `src/views/cert/certTemEdit.vue#L385`）
  3. 条件：无条件 → uploadSuccess：$set(this.certForm, 'templateUrl', res) 回填底板地址，并 await getImgWidthHeight(res) 用 new Image() 实测图片宽高，把真实像素宽度写入 certRealityPx（10 秒未加载完成则 reject('图片加载失败！')）。 → 结果：底图渲染到画布区、红字「请上传图片！」消失，并可用真实像素计算缩放占比。 （`src/views/cert/certTemEdit.vue#L1378-L1383`, `src/views/cert/certTemEdit.vue#L1385-L1409`, `src/views/cert/certTemEdit.vue#L137-L139`）

### 多页底板：复制一页 / 删除当前页 / 添加一页 / 上下翻页（`flow_page_manage`）
- **触发入口**：`复制一页证书 / 删除当前证书页面 / 添加一页证书 图标按钮，以及「上一页」「下一页」` / `@click="copyPages" / @click="delPages" / @click="addPages" / @click="trunPages(-1)" / @click="trunPages(1)"`（`src/views/cert/certTemEdit.vue#L141-L152`, `src/views/cert/certTemEdit.vue#L254-L258`）
- **前置条件**：「证书底板设置」已展开（三个图标按钮均在 v-show="isShowMore" 容器内）；「删除当前证书页面」的 :disabled="pages.length < 1" 因 pages 恒 ≥ 1 页而永不生效，按钮始终可点；单页保护在 delPages 内部（pages.length === 1 时只清空当前页）；上一页 :disabled="pages.length <= 1 || pagesIndex < 1"，下一页 :disabled="pages.length <= 1 || pages.length === pagesIndex+1"，均带 v-prevent-re-click
  1. 条件：在各自的前置检查通过后（copyPages / addPages 先判 pages.length === 10，trunPages 先判 checkNum 越界；delPages 例外、先清空当前编辑态） → 通过前置检查后 copyPages / addPages / trunPages 都会先执行 saveCurrentPageSetting()：把当前 templateUrl、pageName、baseWidth 与 handleSaveCertPageContentList() 序列化出的 certPageContentList 写回 this.pages[this.pagesIndex]。 → 结果：正在编辑的页面状态先落回 pages 数组，避免切换后丢失。 （`src/views/cert/certTemEdit.vue#L610-L613`, `src/views/cert/certTemEdit.vue#L694-L705`）
  2. 条件：仅在 pages.length !== 10 时（等于 10 属越限） → copyPages：以当前页 templateUrl / pageName / baseWidth 与 handleCopyContList 处理过的 certPageContentList（剔除 pageId、id、certId、shId）生成副本，splice 插入到当前页之后，pagesIndex += 1 并 initPageSettingToPage 渲染副本，提示「复制成功！」；pages.length === 10 时改提示「您当前配置的证书页面已超过系统最大限制！」并直接 return。 → 结果：复制出一页与当前页内容一致的底板配置，并立即切到该页编辑。 （`src/views/cert/certTemEdit.vue#L610-L641`）
  3. 条件：无条件 → delPages：先 initPageSettingToNull() 清空当前编辑态；若 pages.length === 1 则仅清空不删除数组项直接 return；否则 splice 掉当前页，pagesIndex = Math.max(this.pagesIndex - 1, 0)，initPageSettingToPage 渲染新页并提示「删除成功！」。 → 结果：删除当前底板页并落到前一页（第一页时回落到索引 0）；仅剩一页时表现为「清空当前页」。 （`src/views/cert/certTemEdit.vue#L662-L677`, `src/views/cert/certTemEdit.vue#L707-L731`）
  4. 条件：仅在 pages.length !== 10 时 → addPages：splice 插入一个空页 {templateUrl: '', certPageContentList: [], pageName: '', baseWidth: 450}，initPageSettingToNull 清空编辑区，pagesIndex += 1 并提示「添加成功！」；达到 10 页时同样只提示越限并 return。 → 结果：新增一张空白底板页并切换过去，等待上传图片与划分区域。 （`src/views/cert/certTemEdit.vue#L643-L661`）
  5. 条件：仅在 checkNum >= 0 && checkNum <= pages.length - 1 时 → trunPages(num)：先算 checkNum = (this.pagesIndex || 0) + num，越界（checkNum < 0 || checkNum > this.pages.length - 1）直接 return；否则 saveCurrentPageSetting() 后把 pagesIndex 置为 checkNum，initPageSettingToPage 渲染目标页并提示「已切换下一页！」/「已切换上一页！」。 → 结果：在已配置的多页之间顺序切换，页码显示同步更新为 {{ pagesIndex+1 }} / {{ pages.length }}。 （`src/views/cert/certTemEdit.vue#L678-L692`, `src/views/cert/certTemEdit.vue#L733-L749`）

### 编辑当前底板页的页名（如封面、副本）（`flow_page_name`）
- **触发入口**：`本页标题（占位文案：(选填)比如封面、副本等）` / `@click="editPageName = true;"（展示态 div），输入框 @blur="editPageName = false;"`（`src/views/cert/certTemEdit.vue#L185-L189`）
- **前置条件**：「证书底板设置」已展开；有底图时才在画布上方渲染该标题行（位于 v-if="certForm.templateUrl" 的证书渲染区内）
  1. 条件：无条件 → 点击展示态 div 把 editPageName 置为 true，切换为 el-input（v-model="pageName"，placeholder「(选填)比如封面、副本等」，@blur 时置回 false），录入后失焦完成编辑。 → 结果：页名写入 this.pageName，后续 saveCurrentPageSetting 会把它写回 pages[pagesIndex].pageName 并随「保存」提交。 （`src/views/cert/certTemEdit.vue#L185-L189`, `src/views/cert/certTemEdit.vue#L694-L705`）

### 在底图上画框划分区域并拖拽/缩放/手动微调（`flow_area_edit`）
- **触发入口**：`底板图片上的拖拽画框、选框拖动、四角缩放点、删除圆点，以及「划分区域」的左(X)/上(Y)/宽度/高度输入框` / `@mousedown.stop="moveMouse"（底图）/ @mousedown.stop="e => { move(e,index) }"（选框）/ @mousedown.stop="e => mouseResize(e, 'lt'|'rt'|'lb'|'rb')" / @click="delThumbImg(index)"`（`src/views/cert/certTemEdit.vue#L193-L221`, `src/views/cert/certTemEdit.vue#L156-L176`）
- **前置条件**：certForm.templateUrl 有值（无底图时渲染灰色占位块，不响应画框）；「证书底板设置」已展开（isShowMore 为真）；手动输入框需先选中某个选框（v-show="certForm.templateUrl && b_i !==''"）
  1. 条件：无条件 → 在底图上按下拖动触发 moveMouse(e)：记录按下点 disX/disY 与 getBoundingClientRect，mousemove 用 requestAnimationFrame 节流更新预览框尺寸；mouseup 时仅在 this.width > 5 && this.height > 5 时向 boxArray push 一个 {width, height, left, top, uuid: getUuid(), editorContent}，并把 b_i 置为新框下标，随后清空预览框尺寸。 → 结果：底图上生成一个可编辑区域选框，并自动成为当前选中框。 （`src/views/cert/certTemEdit.vue#L1236-L1346`, `src/views/cert/certTemEdit.vue#L1305-L1335`）
  2. 条件：无条件 → 拖动已有选框触发 move(e,index)：先 handleClick(index) 把 b_i 设为该框并把其 editorContent setContent 回编辑器，再按鼠标位移移动选框；过程中若 left < 0 || top < 0 || left > limitMaxLeft || top > limitMaxTop 则直接 return（不允许移出底板），并调用 getSnappedPosition / calculateGuideLines 做吸附与辅助线提示。 → 结果：选框被拖动到新位置（受底板边界约束与对齐吸附），编辑器内容同步切换到该框的内容。 （`src/views/cert/certTemEdit.vue#L1151-L1234`, `src/views/cert/certTemEdit.vue#L592-L598`, `src/views/cert/certTemEdit.vue#L972-L1030`）
  3. 条件：无条件 → 拖动选中框四角触发 mouseResize(e, position)：按 lt/rt/lb/rb 分别计算新的宽高与 left/top，若新宽或新高 <= 10 则不产生更新；期间把 isShowGuideLines 置真显示辅助线，并用 requestAnimationFrame 批量 Object.assign 回选框。 → 结果：选框尺寸/位置随手势缩放，最小宽高被限制在 10px 以上。 （`src/views/cert/certTemEdit.vue#L1032-L1149`, `src/views/cert/certTemEdit.vue#L1054-L1099`, `src/views/cert/certTemEdit.vue#L225-L242`）
  4. 条件：仅在已选中选框（boxArray 非空且 b_i !== ''）时 → 「划分区域」四个 el-input-number 通过 currentLeft / currentTop / currentWidth / currentHeight 的 computed setter 实时写回选框：left/top 被约束在 [0, 底图尺寸 - 选框尺寸]，width/height 被约束为不小于 10 且不超出底图右/下边界。 → 结果：数值输入与拖拽结果双向联动，越界值被夹紧而不是报错。 （`src/views/cert/certTemEdit.vue#L156-L176`, `src/views/cert/certTemEdit.vue#L1609-L1669`）
  5. 条件：无条件 → 点击选中框右上角删除圆点触发 delThumbImg(index)：boxArray.splice(index, 1)、把 b_i 置空，并把编辑器内容 setContent('') 清空。 → 结果：该区域选框被移除，编辑器清空，等待重新画框。 （`src/views/cert/certTemEdit.vue#L212-L214`, `src/views/cert/certTemEdit.vue#L599-L608`）

### 插入文字/日期/图片变量与一键生成横版左右布局（`flow_insert_variable`）
- **触发入口**：`插入变量（文字字段）、日期字段下拉（年月日/年月/年）、插入图片，以及「一键生成横版左右布局」` / `@insert="insertCertVar" / @command="handleDateVariableInsert(item.fieldName, $event)" / @click="insertUeEditorContent('two-column-layout')"`（`src/views/cert/certTemEdit.vue#L279-L309`, `src/views/cert/certTemEdit.vue#L268-L270`）
- **前置条件**：「证书底板设置」已展开（插入条与编辑器都在 v-show="isShowMore" 容器内）；文字变量来源：编辑态取详情 formId 对应表单字段（insertTempWord），新增态回退为 type 1/2 的默认字段表 insertType1TempWord / insertType2TempWord；日期变量需命中 isDateVariable：fieldProperty 为 awardTime / expireTime，或 fieldProperty === 'default' 且 fieldName 为「发证日期」「到期日期」
  1. 条件：无条件 → 点击 insert-var-bar 中的文字变量项（options 为 certTextInsertOptions，已过滤掉日期字段）→ 组件 $emit('insert', buildToken(value)) → insertCertVar(token)：按 insertTempImgWord 判断 token 是否为图片字段决定 isImgDemo，随后调 insertUeEditorContent(token, isImgVariable)。 → 结果：文字占位符以 #{字段名} 形式插入到 135 编辑器光标处。 （`src/views/cert/certTemEdit.vue#L283-L300`, `src/views/cert/certTemEdit.vue#L832-L836`, `src/views/cert/certTemEdit.vue#L1565-L1569`）
  2. 条件：仅在存在日期变量（certDateVariableList 非空）时 → 日期字段的 el-dropdown 以 command="ymd" / "ym" / "y" 触发 handleDateVariableInsert(fieldName, command)：分别插入 `#{字段名}`、`#{字段名-年月}`、`#{字段名-年}` 三种占位符，仍走 insertUeEditorContent → this.$refs.editor.insetContent。 → 结果：按选择的日期粒度插入不同格式的日期变量占位符。 （`src/views/cert/certTemEdit.vue#L284-L299`, `src/views/cert/certTemEdit.vue#L837-L848`, `src/views/cert/certTemEdit.vue#L1571-L1573`）
  3. 条件：无条件 → 点击「插入图片」插入条（options 为 certImgInsertOptions：证书二维码图片 + 条件追加的会员名片二维码、个人证件照 + 表单图片字段）→ insertCertVar(token) 判定 isImgVariable 为真 → insertUeEditorContent 以 isImgDemo=true 把字段名 URLSafeBase64 编码后拼成数据万象水印示例图 URL 插入；保存时 handleSaveContentByCosUrlSuffix 再按正则把该数据万象水印 URL 替换为 https://static.xiehuiyi.com/xiehuiyi/demoImg.jpg?#{字段名}（图片地址中内嵌 #{字段名} 占位符，并非只剩裸占位符）。 → 结果：图片字段在编辑期显示为示例图；保存时还原为内嵌 #{字段名} 占位符的 demoImg 图片地址（不是裸占位符），会员证书还能插入「会员名片二维码」。 （`src/views/cert/certTemEdit.vue#L304-L309`, `src/views/cert/certTemEdit.vue#L821-L824`, `src/views/cert/certTemEdit.vue#L1574-L1584`, `src/views/cert/certTemEdit.vue#L514-L528`）
  4. 条件：无条件 → 点击「一键生成横版左右布局」：insertUeEditorContent('two-column-layout') 直接向 this.$refs.editor 插入预置的双栏 135 布局 HTML（两列各 50%、各含「左边部分」「右边部分」示例段落）。 → 结果：编辑区一次性生成横版左右两栏骨架，供继续填入变量与文字。 （`src/views/cert/certTemEdit.vue#L268-L270`, `src/views/cert/certTemEdit.vue#L817-L819`）
  5. 条件：仅在 135 编辑器 contentChange 事件触发且已选中数字下标的选框时 → contentChange(val)：若 this.b_i === '' 或 this.b_i !== this.b_i*1（非数字下标）直接 return，否则把编辑器最新内容写回 boxArray[index].editorContent；编辑器就绪时 editorReady(editor) 把实例存为 this.ueditorCert 供其它方法调用 setContent/getContent。 → 结果：选中框的内容随编辑实时同步，保存时序列化进 certPageContentList。 （`src/views/cert/certTemEdit.vue#L314-L316`, `src/views/cert/certTemEdit.vue#L763-L769`, `src/views/cert/certTemEdit.vue#L1347-L1349`）

### 从预置证书模板中选择一套底板（`flow_select_template`）
- **触发入口**：`选择证书模板（弹窗内为模板卡片 {{ template.pageName || '未命名模板' }}）` / `@click="openTemplateDialog" → @click="selectTemplate(template)"`（`src/views/cert/certTemEdit.vue#L264-L266`, `src/views/cert/certTemEdit.vue#L364-L373`）
- **前置条件**：「证书底板设置」已展开；候选模板按证书类型过滤：无 certType 字段的通用模板全部显示，有 certType 的仅 template.certType === certForm.type 时显示
  1. 条件：无条件 → 调用 openTemplateDialog() 置 templateDialogVisible = true，弹出标题为「选择证书模板」的 el-dialog，网格渲染 filteredTemplates 中每个模板的图片与 pageName。 → 结果：弹出与当前证书类型匹配的模板选择弹窗（单位证书=1 / 人员证书=2）。 （`src/views/cert/certTemEdit.vue#L1507-L1510`, `src/views/cert/certTemEdit.vue#L359-L375`, `src/views/cert/certTemEdit.vue#L1595-L1604`）
  2. 条件：无条件 → 点击模板卡片触发 selectTemplate(template)：用该模板图片与文案「是否确认使用该模板？」拼 HTML，调 this.$confirm(html, '提示', {dangerouslyUseHTMLString: true, confirmButtonText: '确定', cancelButtonText: '取消', customClass: 'custom-cert-dialog'})，确认后 handleTemp(template) 并置 templateDialogVisible = false；取消则不做任何替换。 → 结果：确认后才应用模板，取消保持当前底板配置不变。 （`src/views/cert/certTemEdit.vue#L1512-L1529`）
  3. 条件：仅在确认使用该模板后 → handleTemp：深拷贝 template.pages 并删除每页 createTime/updateTime/deleted，整体替换 this.pages，pagesIndex 归零，pages.length > 0 时 initPageSettingToPage(0) 渲染第一页到底板编辑区（含底图与区域选框）。 → 结果：模板携带的多页底板直接替换当前配置并展示第一页（不与原有页合并）。 （`src/views/cert/certTemEdit.vue#L1531-L1544`, `src/views/cert/certTemEdit.vue#L733-L749`）

### 证书预览与底板尺寸（450/800）切换（`flow_preview_and_scale`）
- **触发入口**：`证书预览 / 底板尺寸切换` / `@click="certPreview()" / @click="changePlateInch()"`（`src/views/cert/certTemEdit.vue#L272-L277`）
- **前置条件**：两个入口均为 v-if="certForm.templateUrl"，未上传底板时不可见；「证书底板设置」已展开（入口位于 v-show="isShowMore" 容器内）
  1. 条件：无条件 → certPreview()：置 certPreviewVis = true 打开「证书预览」弹窗，弹窗宽度按 :width="baseWidth === 450 ? '500px' : '850px'" 取 500px 或 850px，内部用底图 img 加上 v-for 的 boxArray 按 top/left/width/height 绝对定位叠加 v-html 内容，还原合成效果。 → 结果：弹窗展示底图与所有区域内容叠加后的证书预览。 （`src/views/cert/certTemEdit.vue#L1503-L1506`, `src/views/cert/certTemEdit.vue#L344-L356`）
  2. 条件：无条件 → changePlateInch()：this.baseWidth = this.baseWidth !== 450 ? 450 : 800，在 450 / 800 两个基准宽之间切换；底板渲染宽度、预览弹窗宽度与 percentage 占比随之重算。 → 结果：底板在 450（竖版）与 800（横版）基准宽之间互换，页面底部「此证书是真实证书的 X% 大小」同步变化（certRealityPx 为 0 时显示「未知」）。 （`src/views/cert/certTemEdit.vue#L508-L511`, `src/views/cert/certTemEdit.vue#L1605-L1608`）

### 切换证书开关项（会员上传/审核、一人一证、多模板证书）与展开底板设置（`flow_toggle_settings`）
- **触发入口**：`允许会员上传编辑证书 / 用户变更删除证书需审核 / 同一主体只拥有一个有效证书 / 多模板证书 / 证书底板设置` / `@change="setUploadEnable"、@change="setNeedAudit"、@change="setIsOnlyOneEnable"、@change="setMultiTemplate"、@click="isShowMore = !isShowMore"`（`src/views/cert/certTemEdit.vue#L40-L58`, `src/views/cert/certTemEdit.vue#L116-L121`）
- **前置条件**：「允许会员上传编辑证书」「用户变更删除证书需审核」仅在 version <= '3.1.6' 时渲染，后者还需 certForm.uploadEnable 为真；「多模板证书」仅在 certForm.id 存在时渲染，且 :disabled="certForm.multiTemplate" 使开启后无法再取消
  1. 条件：无条件 → 切换「允许会员上传编辑证书」触发 setUploadEnable(val)：写入 certForm.uploadEnable = val，并把 certForm.needAudit 强制重置为 false，从而让「用户变更删除证书需审核」复选框随 uploadEnable 出现或消失。 → 结果：关闭会员上传会连带关闭「需审核」，避免出现「不上传但需审核」的矛盾配置。 （`src/views/cert/certTemEdit.vue#L41-L46`, `src/views/cert/certTemEdit.vue#L770-L773`）
  2. 条件：无条件 → 切换「用户变更删除证书需审核」触发 setNeedAudit(val)，仅写入 certForm.needAudit = val。 → 结果：审核开关状态进入表单，随「保存」提交。 （`src/views/cert/certTemEdit.vue#L44-L46`, `src/views/cert/certTemEdit.vue#L774-L776`）
  3. 条件：无条件 → 切换「同一主体只拥有一个有效证书」触发 setIsOnlyOneEnable(val)：先弹 $confirm「警告」，正文用 $createElement 逐条列出「默认不勾选，修改后状态: 生效/不生效」「人员证书以身份证号作为标准」「企业证书以单位名称作为标准」「此选项会产生重大影响」「点击保存才会生效」，确认按钮文案「已知晓」且 showCancelButton: false；确认后 certForm.isOnlyOne = val，catch 分支（弹窗关闭/取消）回滚为 !val。 → 结果：风险提示确认后才改变一人一证配置，且仍需点「保存」才真正生效。 （`src/views/cert/certTemEdit.vue#L51-L53`, `src/views/cert/certTemEdit.vue#L788-L809`）
  4. 条件：无条件 → 勾选「多模板证书」触发 setMultiTemplate()：$confirm「您确定要开启多模板证书吗？开启后无法关闭！」，确认后 certForm.multiTemplate = true（此时 multi-template-cert 的 :setShow 变为真，其「设置」按钮出现），取消分支把 certForm.multiTemplate 回置 false。 → 结果：开启后复选框被 :disabled 锁定、不可再取消，并暴露出多模板等级映射的「设置」入口。 （`src/views/cert/certTemEdit.vue#L55-L72`, `src/views/cert/certTemEdit.vue#L778-L786`）
  5. 条件：无条件 → 点击「证书底板设置」执行 isShowMore = !isShowMore，展开/收起整个底板配置区（上传、多页按钮、画布、插入条、编辑器、预览与尺寸切换都在该区内），箭头图标在 el-icon-arrow-up / el-icon-arrow-down 间切换。 → 结果：底板设置区在折叠与展开之间切换，未展开时上述所有二级操作不可见。 （`src/views/cert/certTemEdit.vue#L116-L123`）

### 保存证书模板（新增或更新）（`flow_save_cert`）
- **触发入口**：`保存` / `@click="confirmAddCert"`（`src/views/cert/certTemEdit.vue#L327`）
- **前置条件**：证书类型与证书名称必填：!certForm.type 提示「请选择证书类型！」，!certForm.certName 提示「请输入证书名称！」；底板图片非必填：未上传时只有红字「请上传图片！」提示，不阻断保存
  1. 条件：无条件 → confirmAddCert 先做两项前置校验：if (!this.certForm.type) return this.$message.warning("请选择证书类型！")；if (!this.certForm.certName) return this.$message.warning("请输入证书名称！")。 → 结果：类型或名称为空时直接终止，不发保存请求。 （`src/views/cert/certTemEdit.vue#L1470-L1474`）
  2. 条件：无条件 → 执行 saveCurrentPageSetting() 把当前正编辑页写回 pages[this.pagesIndex]（templateUrl、pageName、baseWidth 与 handleSaveCertPageContentList 生成的 certPageContentList：每项含可选 id/certId/pageId/shId、editorArea: JSON.stringify({width,height,left,top})、editorContent 反解后的占位符）。 → 结果：最近一次画框/拖动/插入变量的结果被固化进 pages，避免未切换页时丢失。 （`src/views/cert/certTemEdit.vue#L1476-L1477`, `src/views/cert/certTemEdit.vue#L569-L590`, `src/views/cert/certTemEdit.vue#L694-L705`）
  3. 条件：无条件 → 组装 params = JSON.parse(JSON.stringify({...this.certForm, shId: this.$getShId(), pages: this.pages})) 并 delete params.templateUrl；按 params.id 选择提交函数——有 id 走 updateCert(params)，无 id 走 createCert(JSON.stringify(params))（新增场景以字符串形式提交）。（`callId`: cert__certTemEdit__c003__createCert, cert__certTemEdit__c004__updateCert） → 结果：表单字段与多页底板（含每页区域坐标与占位内容）作为整体提交；底板临时地址 templateUrl 不入库。 （`src/views/cert/certTemEdit.vue#L1479-L1490`, `src/views/cert/certTemEdit.vue#L390`）
  4. 条件：仅在接口返回 res.errno === 0 时 → 按 res.errno 用 $message.success / warning 提示 res.errmsg；成功时先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 返回上一页（证书列表）。 → 结果：保存成功后关闭「编辑证书」页签并 $router.go(-1) 返回上一页——常见为证书列表，若从证书申领的「配置证书底板」进入则回到证书申领页；业务失败（errno !== 0）仅提示错误并停留在当前页，已编辑内容保留。 （`src/views/cert/certTemEdit.vue#L1492-L1501`）

### 返回上一页（放弃编辑）（`flow_return`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/cert/certTemEdit.vue#L326`）
- **前置条件**：无前置校验：不判断表单是否有未保存修改，也不弹二次确认
  1. 条件：无条件 → 调用 mixin 提供的 returnBack()：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 返回上一页。 → 结果：页面直接关闭并回退，未保存的底板与画框编辑全部丢弃。 （`src/views/cert/certTemEdit.vue#L325-L327`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__certTemEdit__c001__classificationList` | getCertTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | if (this.certTagList?.length) return; | `src/views/cert/certTemEdit.vue#L503` |
| `cert__certTemEdit__c002__certTempDetail` | 初始化/加载 | `GET /admin/cert/templateDetail` | `908cc66cd372b93ec0c049d741f545149423a9d47da3dd58bd76664c63a5b59d` | - | `src/views/cert/certTemEdit.vue#L758` |
| `cert__certTemEdit__c003__createCert` | 保存 | `POST /admin/cert/createCert` | `91b8f63ac94af4bd10609ca8750d98c22135aefabe687f5e88032284d9a92717` | else of if (params.id) | `src/views/cert/certTemEdit.vue#L1492` |
| `cert__certTemEdit__c004__updateCert` | 保存 | `POST /admin/cert/updateCert` | `6486a14d0a3d3e58491ef58a791c088a506c80a64c0c2a8c0f3ef28cfcee7261` | if (params.id) | `src/views/cert/certTemEdit.vue#L1492` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__certTemEdit__c001__classificationList` | `data.list` | `list` | 是 | - | `src/views/cert/certTemEdit.vue#L505` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__certTemp__certFee`（`src/components/certTemp/certFee.vue`，确定性：`conditional`）
  - `comp__components__certTemp__multiTemplateCert`（`src/components/certTemp/multiTemplateCert.vue`，确定性：`conditional`）
  - `comp__components__insertVarBar__insertVarBar`（`src/components/insertVarBar/insertVarBar.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/cert/certTemEdit.vue#L1499`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFile（COS 目录 cert/basebg）`：证书底板图片通过 el-upload 的 :http-request="httpRequestCos" 直传 COS：cosUploadFile(file, "cert", "basebg")，成功回调把地址写入 certForm.templateUrl 并实测图片像素。（`src/views/cert/certTemEdit.vue#L128-L136`, `src/views/cert/certTemEdit.vue#L1410-L1414`, `src/views/cert/certTemEdit.vue#L385`）
- **[route_navigation]** `router.go(-1)`：两处返回上一页：保存成功（confirmAddCert 内 res.errno === 0）与点击「返 回」（mixin returnBack），两者都先 $closeTagView() 关闭当前页签再 router.go(-1)。（`src/views/cert/certTemEdit.vue#L1497-L1500`, `src/views/cert/certTemEdit.vue#L326`, `src/common/mixin.js#L422-L426`）
- **[api_mutation]** `src/api/cert.js#createCert / src/api/cert.js#updateCert`：「保存」按 params.id 选择 createCert（新增，params 以 JSON.stringify 提交）或 updateCert（编辑，直接提交），整体写入表单字段与 pages 多页底板配置。（`src/views/cert/certTemEdit.vue#L1480-L1501`, `src/views/cert/certTemEdit.vue#L390`）
- **[other]** `localStorage:version`：created 中通过 getLocal('version') 读取本地版本号写入 this.version，与字符串 '3.1.6' 比较后决定「允许会员上传编辑证书」「用户变更删除证书需审核」两个复选框是否渲染。（`src/views/cert/certTemEdit.vue#L492`, `src/views/cert/certTemEdit.vue#L40-L47`）
- **[shared_component_open]** `comp__components__certTemp__certFee`：编辑态勾选「可申领实体证书」（certForm.applyEnable）后挂载 cert-fee，透传 :cert-id="certForm.id"、:cert-fee="certForm.certFee"，并通过 @updateFee="fee => certForm.certFee = fee" 回收费用；组件内部承担按等级取费与费用保存弹窗。（`src/views/cert/certTemEdit.vue#L28-L38`, `src/components/certTemp/certFee.vue#L1-L26`）
- **[shared_component_open]** `comp__components__certTemp__multiTemplateCert`：编辑态常驻挂载 multi-template-cert（:cert-id="certForm.id"、:setShow="certForm.multiTemplate"），仅在开启多模板后显示「设置」入口，内部完成等级与模板页的映射保存。（`src/views/cert/certTemEdit.vue#L55-L72`, `src/components/certTemp/multiTemplateCert.vue#L1-L35`）
- **[shared_component_open]** `comp__components__insertVarBar__insertVarBar`：两处插入条：文字变量条（options=certTextInsertOptions，默认插槽内放置日期字段 el-dropdown）与图片变量条（options=certImgInsertOptions），均以 @insert="insertCertVar" 回传占位符。（`src/views/cert/certTemEdit.vue#L279-L309`）
- **[shared_component_open]** `comp__components__135Editor`：135 富文本编辑器以 ref="editor"、:config="ueditor135Config" 挂载，监听 @ready 保存实例、@contentChange 同步选中框内容；页面通过 this.$refs.editor.insetContent(...) 写入变量、示例图与横版布局 HTML。（`src/views/cert/certTemEdit.vue#L310-L317`, `src/views/cert/certTemEdit.vue#L810-L827`, `src/views/cert/certTemEdit.vue#L1347-L1349`）
- **[other]** `证书预览弹窗（certPreviewVis）`：「证书预览」并非导出文件或打印，而是在 el-dialog 中按 baseWidth 等比合成底图与所有区域内容用于视觉核对（组件内无 PDF/图片下载能力）。（`src/views/cert/certTemEdit.vue#L344-L356`, `src/views/cert/certTemEdit.vue#L1503-L1506`）

- **边界/异常**：从证书列表「新增」进入（URL 无 query.id） → created 因 this.certForm.id 为空跳过 getDetail；“证书申领&费用”整行与“多模板证书”复选框不渲染，证书类型下拉可选，保存时走 createCert 且 params 先 JSON.stringify 再提交。（`src/views/cert/certTemEdit.vue#L484-L488`, `src/views/cert/certTemEdit.vue#L28`, `src/views/cert/certTemEdit.vue#L55-L58`, `src/views/cert/certTemEdit.vue#L1489-L1490`）
- **边界/异常**：getDetail 的 /admin/cert/templateDetail 返回 res.errno !== 0 → 只 $message.warning(res.errmsg)，不调用 certEdit，表单保留 data 默认值（type=1、certName 为空、pages 为空首页）。（`src/views/cert/certTemEdit.vue#L758-L761`, `src/views/cert/certTemEdit.vue#L433-L452`）
- **边界/异常**：getDetail 组装请求参数时执行 if (this.type !== -1) params.type = this.type → 该组件既无 props 也未声明名为 type 的 data/computed，this.type 恒为 undefined；判断恒成立但写入的是 undefined，axios 序列化时丢弃，实际请求仅携带 shId 与 id。（`src/views/cert/certTemEdit.vue#L751-L758`）
- **边界/异常**：「保存」时未上传底板图片 → 仅有红字「请上传图片！」的视觉提示，confirmAddCert 只校验证书类型与证书名称，仍会提交（pages 中 templateUrl 为空串）。（`src/views/cert/certTemEdit.vue#L137-L139`, `src/views/cert/certTemEdit.vue#L1470-L1474`）
- **边界/异常**：底板页已达 10 页时继续点「添加一页证书」或「复制一页证书」 → 立即提示「您当前配置的证书页面已超过系统最大限制！」并 return，pages 不增长。（`src/views/cert/certTemEdit.vue#L610-L611`, `src/views/cert/certTemEdit.vue#L644-L645`）
- **边界/异常**：仅有 1 页底板时点「删除当前证书页面」 → 先 initPageSettingToNull() 清空当前编辑内容，随后 if (this.pages.length === 1) return，页数不减少，表现为“清空当前页”而非删除。（`src/views/cert/certTemEdit.vue#L663-L667`）
- **边界/异常**：上一页/下一页超出索引范围（checkNum < 0 || checkNum > this.pages.length - 1） → 浏览器端已由 :disabled 限制按钮，方法内仍在越界时直接 return，不提示、不改变 pagesIndex。（`src/views/cert/certTemEdit.vue#L254-L258`, `src/views/cert/certTemEdit.vue#L679-L683`）
- **边界/异常**：在模板弹窗中确认使用某模板 → handleTemp 会用模板的 pages 整体替换 this.pages 并把 pagesIndex 归零，已配置的多页底板与已画区域被覆盖且无合并确认步骤。（`src/views/cert/certTemEdit.vue#L1518-L1525`, `src/views/cert/certTemEdit.vue#L1531-L1544`）
- **边界/异常**：上传底板图片失败或图片加载超时 → beforeUploadMixin 对格式（acceptImgMixin）与 >20MB 直接 return false 拦截；getImgWidthHeight 在 new Image() 10 秒未加载完成时 reject('图片加载失败！')，而 uploadSuccess 未 catch，certRealityPx 保持旧值，占比显示为「未知」。（`src/common/mixin.js#L433-L444`, `src/views/cert/certTemEdit.vue#L1378-L1409`, `src/views/cert/certTemEdit.vue#L1605-L1608`）
- **边界/异常**：勾选「多模板证书」后又点选取消，或已开启后再点复选框 → setMultiTemplate 的 $confirm 取消分支把 certForm.multiTemplate 回置 false；一旦保存后为 true，复选框被 :disabled="certForm.multiTemplate" 锁定，页面不再提供取消入口。（`src/views/cert/certTemEdit.vue#L55-L58`, `src/views/cert/certTemEdit.vue#L778-L786`）
- **边界/异常**：取消勾选「允许会员上传编辑证书」 → setUploadEnable 同时把 certForm.needAudit 重置为 false，避免保留「不上传但要审核」的矛盾状态。（`src/views/cert/certTemEdit.vue#L770-L773`）
- **边界/异常**：本地 localStorage 未存 version（getLocal('version') 返回 null） → this.version = null；模板 version <= '3.1.6' 时 null 被转成数字 0、'3.1.6' 转成 NaN，比较结果为 false，两个旧版专属复选框（允许会员上传编辑证书、用户变更删除证书需审核）不渲染。且该比较在 version 为字符串时按字典序进行，并不是版本号大小比较。（`src/views/cert/certTemEdit.vue#L492`, `src/views/cert/certTemEdit.vue#L40-L47`）
- **边界/异常**：编辑态详情返回的 formId 为空 → FormUtils.getFirstFieldList 只 console.error('getFirstFieldList---获取表单没有formId') 并返回 []，insertTempWord/insertTempImgWord 为空；又因 certForm.id 存在不会回退到默认字段表，插入变量条为空。（`src/views/cert/certTemEdit.vue#L1416-L1467`, `src/views/cert/certTemEdit.vue#L1547-L1563`, `src/utils/formUtils.js#L85-L93`）
- **边界/异常**：接口发生网络级失败（axios 响应拦截器先提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject） → getDetail 的 await certTempDetail 抛错，errno 提示与 certEdit 回填都不执行，且 created 中未给 this.getDetail() 加 await/catch；getCertTagList 的 .then 不执行、证书分类下拉保持空数组；confirmAddCert 的 api(params).then 不执行、页面停留编辑态不关闭页签。三处调用链均未捕获 rejection。（`src/views/cert/certTemEdit.vue#L483-L493`, `src/views/cert/certTemEdit.vue#L495-L507`, `src/views/cert/certTemEdit.vue#L1492-L1501`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：费用与多模板两块业务实际发生在共享组件内部：cert-fee 的「设置费用」会请求 /admin/cert/getCertLevelsByCertId 与 /admin/cert/updateCertFee，multi-template-cert 会请求 /admin/cert/certMultiTypes、/admin/cert/getCertLevelsByCertId、/admin/cert/templateDetail、/admin/cert/updatePermitLevels，135 编辑器的富文本行为也不在本页切片内，均以对应共享组件契约为准。（`src/views/cert/certTemEdit.vue#L28-L38`, `src/views/cert/certTemEdit.vue#L55-L72`, `src/views/cert/certTemEdit.vue#L310-L317`）
- **[runtime_dependent]**（`refId=None`）：底板版面效果依赖运行时实测像素与基准宽：certRealityPx 由 getImgWidthHeight 在浏览器端实测，baseWidth 在 450/800 间切换，吸附阈值固定 5px，因此同一份 editorArea 坐标在不同底图像素与基准宽下渲染比例不同，占比文案由 (baseWidth / certRealityPx) 四舍五入得出。（`src/views/cert/certTemEdit.vue#L1385-L1409`, `src/views/cert/certTemEdit.vue#L1605-L1608`, `src/views/cert/certTemEdit.vue#L426`）

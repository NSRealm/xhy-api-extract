# `/exhibition/exhibitionProduct` — 展会管理 > 展会产品

- **`pageId`**：`exhibition__exhibitionProduct` · **菜单域**：`exhibition` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/exhibition/exhibitionProduct.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2476-L2483`

## 一、页面概览

「展会产品」页（/exhibition/exhibitionProduct）位于「展会管理 -> 展会产品」，按展会维度维护已加入展会的参展产品清单：顶部显示当前展会标题与产品数量，支持按单位名称/产品名称搜索（输入后 800ms 防抖触发）与分页，行内「移出展会」二次确认后移出、「编辑」跳转产品编辑页 /new/productEdit（new__productEdit）。「加入展会」打开「将产品加入展会」弹窗，弹窗内嵌共享组件 search-company（comp__components__util__searchCompany）选择参展单位，联动加载该单位全部产品与已加入产品，支持全选/逐个勾选后提交。页面直接依赖 /admin/exhibition/detail、/admin/exhibition/exhibitionProducts、/admin/exhibition/removeProduct、/admin/exhibition/getSelectedProducts、/admin/exhibition/getCompanyProducts、/admin/exhibition/addProducts 六个 xhy-api 接口；左侧菜单显隐由后端 res.path 动态重算，路由要求登录态且无 meta.adminPerm 硬权限限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「展会管理 -> 展会产品」进入 /exhibition/exhibitionProduct；业务上的另一入口是「展会列表」页「产品」计数按钮 goProduct（push 时 query 传 {id}）；登录后也可直接输入 URL 访问，未带 id 时页面空态（见边界）。
- **URL 参数**：id=展会ID：created 中从 this.$route.query 解构出 id 并赋值给 this.exhibitionId，作为展会详情、产品列表、移出/加入产品请求的展会维度参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/exhibition/exhibitionProduct`） · 静态隐藏：`False`
- 静态路由表该项未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden: false、hardcodedHiddenOverrides 为空）
- 左侧导航显隐由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /exhibition/exhibitionProduct 时左侧菜单显示，未下发时隐藏
- 上述 hidden 只作用于左侧菜单渲染，不改变 loadChamberRoutes 的动态路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 名单内且 requiresLogin 为 true：permission.js 第 158 行只对 whiteList 路径直接 next()，本路由不命中，第 160 行在 shId / adminId / Authorization 任一缺失时 next({path: '/login'})，未登录访问会被重定向到登录页
- 登录后 loadChamberRoutes 将 asyncRouterMap 全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达；本路由无 meta.adminPerm，故第 173–176 行的非超管重定向 /dashboard/home 不会作用到本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「将产品加入展会」弹窗由 el-dialog :visible.sync="joinVis" 控制：点击顶部「加入展会」置 joinVis = true 打开，点击「取 消」或提交成功后关闭；弹窗 :close-on-click-modal="false" 禁止点遮罩关闭
- 弹窗「单位产品」区块在 companyProductList 为空时渲染提示文案（v-if="!companyProductList.length"：companyIdVal 有值显示「该单位暂无产品」，否则显示「请先选择参展单位」），非空时才走 v-else 分支渲染「全选」复选框
- 「产品配图」列仅在行数据 productImage 有值时才渲染 el-image（v-if="productImage"），无图时单元格留空
- 表格操作列「移出展会」「编辑」与顶部「加入展会」「返回」均无 v-if / :disabled 形式的管理员级别或业务状态守卫；「移出展会」的二次确认由方法内 await this.$confirm 承担
- 搜索框（单位名称、产品名称两个 el-input）均为 v-model.trim 绑定且 @input="_search" 实时触发（clearable、maxlength="50"）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 后端接口契约（GET /admin/exhibition/detail、GET /admin/exhibition/exhibitionProducts、POST /admin/exhibition/removeProduct、GET /admin/exhibition/getSelectedProducts、GET /admin/exhibition/getCompanyProducts、POST /admin/exhibition/addProducts），全部处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装对未显式传入 shId 的请求自动补齐 shId（存在分会时补 branchId），并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.exhibitionId 非空时（getDetail 首行 if (!this.exhibitionId) return） → created 钩子先从 this.$route.query 解构出 id 赋给 this.exhibitionId，随即无 await 直接调用 this.getDetail()：以 {id: this.exhibitionId} 请求展会详情，取 data.title 渲染顶部「当前展会：」。（覆盖 `callId`: exhibition__exhibitionProduct__c001__exhibitionDetail）；结果：顶部显示展会名称（res.data.title）；errno !== 0 时仅 $message.warning(res.errmsg)，this.title 保持空字符串；本步与第 2 步按源码顺序同步发起、无 await 阻塞、异步并发完成。 （证据：`src/views/exhibition/exhibitionProduct.vue#L137-L142`, `src/views/exhibition/exhibitionProduct.vue#L145-L151`）
2. **[created]** 条件：仅在 this.exhibitionId 非空时（getProductList 首行 if (!this.exhibitionId) return） → created 中紧接 this.getDetail() 之后同步调用 this.getProductList()（同样未加 await，两个首屏请求按源码顺序发起、异步并发完成）：组装 shId = this.$getShId()、page（初始 1）、size（初始 10）、exhibitionId，并在 this.companyName / this.productName 非空时分别追加同名搜索参数，请求本展会已加入的产品列表。（覆盖 `callId`: exhibition__exhibitionProduct__c002__exhibitionProducts）；结果：errno === 0 时以 res.data.list 渲染表格、res.data.count 写入 this.total（渲染「产品数量：」与分页总数）；errno !== 0 时仅 warning 提示，列表与总数保持原值。 （证据：`src/views/exhibition/exhibitionProduct.vue#L137-L142`, `src/views/exhibition/exhibitionProduct.vue#L153-L169`）

## 四、用户核心交互流

### 按单位名称 / 产品名称实时搜索展会产品（`flow_search_products`）
- **触发入口**：`输入单位名称搜索 / 输入产品名称搜索（两个 el-input）` / `@input="_search"`（`src/views/exhibition/exhibitionProduct.vue#L13-L19`）
- **前置条件**：this.exhibitionId 非空（否则 getProductList 直接 return）；输入值经 v-model.trim 去首尾空格、maxlength="50" 截断
  1. 条件：无条件（每次 input 触发，debounce 800ms 内多次输入合并为一次） → 触发 _search（由 @/common 的 debounce 以 800ms 包装的组件方法）：先 this.page = 1，再调用 this.getProductList()，由 getProductList 按当前 companyName / productName 重新组装查询参数发起请求。（`callId`: exhibition__exhibitionProduct__c002__exhibitionProducts） → 结果：列表回到第 1 页并只展示命中的产品，分页总数同步刷新；点击输入框清除按钮（clearable）同样触发本流程并以空条件重查。 （`src/views/exhibition/exhibitionProduct.vue#L171-L174`, `src/views/exhibition/exhibitionProduct.vue#L153-L169`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@current-change="getProductList" / @size-change="_search"`（`src/views/exhibition/exhibitionProduct.vue#L53-L55`）
- **前置条件**：this.exhibitionId 非空；:page-sizes="pageSizeArrayMixin"（commonMixins 提供的 [10, 20, 50, 100]），:current-page.sync="page"、:page-size.sync="size"
  1. 条件：仅在点击页码/上一页/下一页（页码变化）时 → 分页器 current-change 直接调用 this.getProductList()，以新的 this.page 与当前 this.size 重新请求列表。（`callId`: exhibition__exhibitionProduct__c002__exhibitionProducts） → 结果：表格渲染目标页码的产品数据，搜索条件保持。 （`src/views/exhibition/exhibitionProduct.vue#L53-L55`, `src/views/exhibition/exhibitionProduct.vue#L153-L169`）
  2. 条件：仅在切换每页条数时 → 分页器 size-change 调用 _search（debounce 800ms）：先 this.page = 1 回调 getProductList()，避免条数变化后页码越界。（`callId`: exhibition__exhibitionProduct__c002__exhibitionProducts） → 结果：列表从第 1 页按新条数重新加载。 （`src/views/exhibition/exhibitionProduct.vue#L171-L174`）

### 打开「将产品加入展会」弹窗并重置勾选状态（`flow_open_join_dialog`）
- **触发入口**：`加入展会（顶部工具栏）` / `@click="addProductToExhibition"`（`src/views/exhibition/exhibitionProduct.vue#L22-L24`）
- **前置条件**：无按钮级 v-if / :disabled 守卫
  1. 条件：无条件 → addProductToExhibition() 依次重置 this.companyIdVal = ''、this.companyProductList = []、this.checkedProduct = []、this.checkAll = false、this.isIndeterminate = true，随后 this.joinVis = true 打开弹窗。 → 结果：「将产品加入展会」弹窗打开，标题「当前展会：」显示 this.title，参展单位下拉与产品区均为初始空态（产品区因 companyProductList 为空显示「请先选择参展单位」）。 （`src/views/exhibition/exhibitionProduct.vue#L200-L207`, `src/views/exhibition/exhibitionProduct.vue#L58-L76`）

### 在弹窗内选择参展单位并加载该单位产品与已加入状态（`flow_select_company`）
- **触发入口**：`参展单位（search-company 组件）` / `@change="changeCompany"`（`src/views/exhibition/exhibitionProduct.vue#L64-L68`）
- **前置条件**：弹窗已打开（joinVis === true）；search-company 以 v-model 绑定 this.companyIdVal，company-type="exhibitionSign"，:matter="{id: this.exhibitionId, key: 'exhibitionId'}"
  1. 条件：无条件（changeCompany 内先判断：!companyId 时仅把 companyProductList 置空，随后仍发起请求） → await getSelectedProducts({exhibitionId: this.exhibitionId, companyId, shId: this.$getShId()}) 查询该单位在本展会中已加入的产品 id 列表。（`callId`: exhibition__exhibitionProduct__c004__getSelectedProducts） → 结果：得到已加入产品 id 数组（暂存 checkRes.data）；errno !== 0 时进入 if (checkRes.errno !== 0) return this.$message.warning(res.errmsg) 分支（该分支引用的 res 尚未定义，见边界说明），后续第 2 步不会执行。 （`src/views/exhibition/exhibitionProduct.vue#L210-L215`）
  2. 条件：仅在第 1 步接口 errno === 0 时 → await getCompanyProducts({companyId, shId: this.$getShId()}) 查询该单位全部产品，并写回 this.companyProductList = res.data || []、this.checkedProduct = checkRes?.data || []。（`callId`: exhibition__exhibitionProduct__c005__getCompanyProducts） → 结果：弹窗内产品缩略图网格按该单位全部产品渲染，已加入本展会的产品默认处于勾选态，可继续勾选/取消。 （`src/views/exhibition/exhibitionProduct.vue#L216-L220`）

### 全选与逐个勾选产品（半选态联动）（`flow_toggle_products`）
- **触发入口**：`全选（el-checkbox）/ 产品勾选项（el-checkbox-group）` / `@change="handleCheckAllChange" / @change="handlecheckedProductChange"`（`src/views/exhibition/exhibitionProduct.vue#L74`, `src/views/exhibition/exhibitionProduct.vue#L79-L88`）
- **前置条件**：companyProductList 非空（否则 v-if="!companyProductList.length" 为真、走提示文案分支，v-else 中的「全选」复选框不渲染）
  1. 条件：仅在点击「全选」时 → handleCheckAllChange(val)：this.checkedProduct = val ? this.companyProductList.map(v => v.id) : []，并置 this.isIndeterminate = false。 → 结果：全选时所有产品 id 进入 checkedProduct（下次提交全部加入），取消全选时清空勾选。 （`src/views/exhibition/exhibitionProduct.vue#L229-L232`）
  2. 条件：仅在勾选/取消单个产品时 → handlecheckedProductChange(val)：checkedCount = val.length、listCount = this.companyProductList.length，据此回写 this.checkAll = checkedCount === listCount 与 this.isIndeterminate = checkedCount > 0 && checkedCount < listCount。 → 结果：「全选」复选框在「选中数与产品总数相等」时显示为全选、「选中数大于 0 且小于总数」时显示半选态，否则为未选中。 （`src/views/exhibition/exhibitionProduct.vue#L222-L227`）

### 提交将选中产品加入展会（`flow_join_submit`）
- **触发入口**：`加入展会（弹窗底部按钮）` / `@click="joinSubmit"`（`src/views/exhibition/exhibitionProduct.vue#L92-L93`）
- **前置条件**：弹窗已打开且已选择参展单位、勾选至少一个产品（joinSubmit 首行只校验 checkedProduct 非空，不校验 companyIdVal；为空时直接 warning 并 return，不发请求）
  1. 条件：仅在 this.checkedProduct.length 非空时（if (!this.checkedProduct.length) return this.$message.warning('请先选择要加入的产品！')） → await addProducts({exhibitionId: this.exhibitionId, companyId: this.companyIdVal, productIds: this.checkedProduct.join(','), shId: this.$getShId()}) 提交加入展会的产品 id 串。（`callId`: exhibition__exhibitionProduct__c006__addProducts） → 结果：按 res.errno 用 $message['success'] 或 $message['warning'] 展示 res.errmsg。 （`src/views/exhibition/exhibitionProduct.vue#L234-L237`）
  2. 条件：仅在 res.errno === 0 时 → 关闭弹窗 this.joinVis = false，重置 companyIdVal / companyProductList / checkedProduct / checkAll = false / isIndeterminate = true，随后调用 this.getProductList() 刷新展会产品列表。（`callId`: exhibition__exhibitionProduct__c002__exhibitionProducts） → 结果：新加入的产品出现在主表格与「产品数量」统计中；失败时弹窗与勾选状态保留，便于重试。 （`src/views/exhibition/exhibitionProduct.vue#L238-L248`）

### 取消「将产品加入展会」弹窗（`flow_cancel_join`）
- **触发入口**：`取 消` / `@click="joinVis = false"`（`src/views/exhibition/exhibitionProduct.vue#L94`）
- **前置条件**：弹窗已打开
  1. 条件：无条件 → 直接置 this.joinVis = false 关闭弹窗，不调用任何接口，也不清空 companyIdVal / companyProductList / checkedProduct（下次打开由 addProductToExhibition 统一重置）。 → 结果：回到展会产品列表原状，未提交任何加入操作。 （`src/views/exhibition/exhibitionProduct.vue#L92-L96`）

### 将产品移出展会（`flow_remove_product`）
- **触发入口**：`移出展会` / `@click="removeExhibition(row)"`（`src/views/exhibition/exhibitionProduct.vue#L45-L47`）
- **前置条件**：按钮无 v-if / :disabled 守卫，任意已登录管理员在任意产品行可见；必须先在 $confirm 弹窗中确认（type: 'warning'，文案「您确定要将该产品移出展会吗？」）
  1. 条件：无条件（点击即弹出） → await this.$confirm('您确定要将该产品移出展会吗？', '提示', {type: 'warning'}) 弹出二次确认；用户取消时 Promise 被 reject，方法无 try/catch，后续代码不执行。 → 结果：确认后继续第 2 步；取消则静默终止，不发请求、无提示。 （`src/views/exhibition/exhibitionProduct.vue#L184-L185`）
  2. 条件：仅在二次确认通过后 → await removeProduct({productId: row.id, exhibitionId: this.exhibitionId, shId: this.$getShId()}) 移出该产品。（`callId`: exhibition__exhibitionProduct__c003__removeProduct） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示移出结果。 （`src/views/exhibition/exhibitionProduct.vue#L186-L192`）
  3. 条件：仅在 res.errno === 0 时 → 先用 delUpdatePage({oldPage: this.page, data: this.list}) 计算删除后的页码（当前页仅剩 1 条且页码大于 1 时回退一页），再调用 this.getProductList() 重新拉取列表。（`callId`: exhibition__exhibitionProduct__c002__exhibitionProducts） → 结果：表格与「产品数量」同步减少；分页边界处（末页最后一条）自动回退到上一页继续展示。 （`src/views/exhibition/exhibitionProduct.vue#L192-L196`, `src/common/mixins/commonMixins.js#L67-L73`）

### 编辑产品（跳转产品编辑页）（`flow_edit_product`）
- **触发入口**：`编辑（表格行操作列）/ 产品名称（弹窗内可点击标题）` / `@click="goUpdate(row)" / @click.stop="goUpdate(item)"`（`src/views/exhibition/exhibitionProduct.vue#L48`, `src/views/exhibition/exhibitionProduct.vue#L84-L86`）
- **前置条件**：无按钮级守卫；弹窗内产品名的 click 带 .stop，不会连带切换该产品的勾选状态
  1. 条件：无条件 → goUpdate(row) 执行 this.$router.push({path: '/new/productEdit', query: row?.id ? {id: row.id} : {}})：有 id 时携带 query.id，否则传空对象。 → 结果：离开本页进入产品编辑页（new__productEdit）；本页为 keepAlive: false，返回时首屏请求会重新执行。 （`src/views/exhibition/exhibitionProduct.vue#L176-L181`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回（页面顶部）` / `@click="returnBack"`（`src/views/exhibition/exhibitionProduct.vue#L6-L8`）
- **前置条件**：无守卫（returnBack 来自局部 mixin src/common/mixin.js）
  1. 条件：无条件 → 执行 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 返回上一页。 → 结果：页面退出并回退到来源页（通常为展会列表）；若本页是新标签页首屏，go(-1) 将依赖浏览器历史。 （`src/common/mixin.js#L422-L426`, `src/views/exhibition/exhibitionProduct.vue#L6-L8`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `exhibition__exhibitionProduct__c001__exhibitionDetail` | 初始化/加载 | `GET /admin/exhibition/detail` | `3c1fa7665536a149a9a8d719a0cacb2530cc11cfbe6399126067f32f33d4d637` | if (!this.exhibitionId) return; | `src/views/exhibition/exhibitionProduct.vue#L147` |
| `exhibition__exhibitionProduct__c002__exhibitionProducts` | getProductList | `GET /admin/exhibition/exhibitionProducts` | `2d52152706d42fd8a3c4809711cb266ea6e3b05d42bf98e647fdeb39ddf9d581` | if (!this.exhibitionId) return; | `src/views/exhibition/exhibitionProduct.vue#L163` |
| `exhibition__exhibitionProduct__c003__removeProduct` | 移出展会 | `POST /admin/exhibition/removeProduct` | `e3a0731b546a4a6f20a75cecd0fcff0c8c8e74bfd565d4c23f3afde3563e6861` | - | `src/views/exhibition/exhibitionProduct.vue#L186-L190` |
| `exhibition__exhibitionProduct__c004__getSelectedProducts` | search-company | `GET /admin/exhibition/getSelectedProducts` | `7c63ed6b45ae96b65cb0b7283f5e1653f58e9535cb3c696157edb5e60b035789` | - | `src/views/exhibition/exhibitionProduct.vue#L213` |
| `exhibition__exhibitionProduct__c005__getCompanyProducts` | search-company | `GET /admin/exhibition/getCompanyProducts` | `160288ade347d5f49a69f3c4bc0fbc8697249ac6314cbaec42288a6397fdb980` | if (checkRes.errno !== 0) return this.$message.warning(res.errmsg); | `src/views/exhibition/exhibitionProduct.vue#L216` |
| `exhibition__exhibitionProduct__c006__addProducts` | 加入展会 | `POST /admin/exhibition/addProducts` | `8d07af72809567b21ec30f8e2b0471fa704f561c78bc6ff8a44ff2e5c791328f` | if (!this.checkedProduct.length) return this.$message.warning('请先选择要加入的产品！'); | `src/views/exhibition/exhibitionProduct.vue#L236` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `exhibition__exhibitionProduct__c001__exhibitionDetail` | `data.title` | `title` | 是 | - | `src/views/exhibition/exhibitionProduct.vue#L150` |
| `exhibition__exhibitionProduct__c002__exhibitionProducts` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionProduct.vue#L166` |
| `exhibition__exhibitionProduct__c002__exhibitionProducts` | `data.count` | `count` | 是 | - | `src/views/exhibition/exhibitionProduct.vue#L167` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__searchCompany`（`src/components/util/searchCompany.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__productEdit`（参数：无，`src/views/exhibition/exhibitionProduct.vue#L177-L180`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__searchCompany（search-company）`：「将产品加入展会」弹窗内嵌入共享单位选择组件 search-company：company-type="exhibitionSign"、:matter="{id: this.exhibitionId, key: 'exhibitionId'}"、v-model 绑定 this.companyIdVal；选中单位后抛出 change 事件触发本页 changeCompany，进而加载该单位的全部产品与已加入产品。（`src/views/exhibition/exhibitionProduct.vue#L64-L68`, `src/views/exhibition/exhibitionProduct.vue#L210-L220`）
- **[route_navigation]** `new__productEdit（/new/productEdit）`：goUpdate(row) 通过 this.$router.push 跳转产品编辑页，query 仅在 row?.id 为真时携带 {id: row.id}；表格「编辑」按钮与弹窗内产品名 click 均复用该方法。（`src/views/exhibition/exhibitionProduct.vue#L176-L181`, `src/views/exhibition/exhibitionProduct.vue#L84-L86`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：顶部「返回」按钮调用 mixin 的 returnBack()：this.$closeTagView() 关闭当前标签视图后 this.$router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`, `src/views/exhibition/exhibitionProduct.vue#L7`）

- **边界/异常**：URL 未携带 id（created 中 this.exhibitionId 为 undefined） → getDetail 与 getProductList 首行 if (!this.exhibitionId) return 直接短路，首屏不发任何请求：顶部标题为空、「产品数量：」显示 {{total || 0}} 即 0、表格空数据。（`src/views/exhibition/exhibitionProduct.vue#L137-L142`, `src/views/exhibition/exhibitionProduct.vue#L146`, `src/views/exhibition/exhibitionProduct.vue#L154`）
- **边界/异常**：this.exhibitionId 未在 data() 中声明，created 直接赋值到组件实例上（非响应式属性） → 该值的变更不会触发视图更新，仅在各请求方法中作为展会维度参数读取；页面也无展会切换入口，全程沿用 URL query.id。（`src/views/exhibition/exhibitionProduct.vue#L115-L142`）
- **边界/异常**：「移出展会」的 $confirm 被用户取消 → await this.$confirm 抛出 rejection 而 removeExhibition 未包 try/catch，removeProduct 不会被调用、页面无任何提示，列表保持原状；该 rejection 未被捕获，控制台出现未处理的 Promise 拒绝。（`src/views/exhibition/exhibitionProduct.vue#L184-L190`）
- **边界/异常**：changeCompany 中 getSelectedProducts 返回 errno !== 0 → 错误分支写作 this.$message.warning(res.errmsg)，而此处 res 尚未定义（它是下一个请求的返回值），会抛 ReferenceError 而非展示后端错误文案（源码缺陷）；getCompanyProducts 也不会执行，弹窗产品区保持空态。（`src/views/exhibition/exhibitionProduct.vue#L213-L217`）
- **边界/异常**：弹窗内已选择单位但该单位没有产品 → companyProductList 为空，v-if="!companyProductList.length" 渲染「该单位暂无产品」，且 v-else 分支的「全选」复选框不渲染。（`src/views/exhibition/exhibitionProduct.vue#L71-L76`）
- **边界/异常**：未勾选任何产品就点击弹窗底部「加入展会」 → joinSubmit 首行 if (!this.checkedProduct.length) return this.$message.warning('请先选择要加入的产品！')，直接 return，不发出 /admin/exhibition/addProducts 请求。（`src/views/exhibition/exhibitionProduct.vue#L234-L236`）
- **边界/异常**：removeProduct 或 addProducts 返回 errno !== 0 → 仅以 $message['warning'](res.errmsg) 提示：「移出展会」失败不重算页码、不刷新列表；「加入展会」失败不关闭弹窗、不重置勾选、不刷新列表，界面停留在当前状态供重试。（`src/views/exhibition/exhibitionProduct.vue#L192-L196`, `src/views/exhibition/exhibitionProduct.vue#L237-L247`）
- **边界/异常**：产品行 productImage 为空 → 「产品配图」列不渲染 el-image（v-if="productImage"），单元格留空，且不会出现预览列表。（`src/views/exhibition/exhibitionProduct.vue#L34-L40`）
- **边界/异常**：选择参展单位后 changeCompany 直接重写 checkedProduct / companyProductList → el-checkbox-group 的 change 事件不会因程序化赋值触发，checkAll / isIndeterminate 仍停留在 addProductToExhibition 打开弹窗时的初始值（false / true）：即便未勾选任何产品或已勾选全部产品，「全选」复选框都会先显示为半选态，需用户手动勾选/全选后才校正。（`src/views/exhibition/exhibitionProduct.vue#L200-L220`, `src/views/exhibition/exhibitionProduct.vue#L222-L232`, `src/views/exhibition/exhibitionProduct.vue#L74`）
- **边界/异常**：任一页面请求在请求层失败（网络异常或 HTTP 错误，非业务 errno） → 全局 Axios 响应拦截器统一处理：网络 / HTTP 错误先弹出「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走登录过期流程）并 reject；getProductList 只注册 then，getDetail / changeCompany / removeExhibition / joinSubmit 均无 try/catch，业务提示、弹窗关闭与重置、列表刷新都不执行，页面层不接管该 rejection。（`src/plugins/axios.js#L177-L196`, `src/views/exhibition/exhibitionProduct.vue#L145-L169`, `src/views/exhibition/exhibitionProduct.vue#L184-L197`, `src/views/exhibition/exhibitionProduct.vue#L210-L247`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：参展单位检索完全委托共享组件 search-company（comp__components__util__searchCompany）：组件的 remoteMethod 按 company-type 选择检索接口——exhibitionSign 时调 getExhibitionCompanys（http.get('/exhibition/getExhibitionCompanys')）、all 时调 getSearchCompanyList（http.get('/exhibition/getCompanys')），请求参数含 shId、companyName 与 matter 注入的 exhibitionId；该内部调用归属共享组件、未计入本页 6 条 apiCalls，本页只消费其 change 事件回传的 companyId，并自行调用 getSelectedProducts / getCompanyProducts。（`src/views/exhibition/exhibitionProduct.vue#L64-L68`, `src/components/util/searchCompany.vue#L65-L89`, `src/api/exhibition.js#L68-L70`, `src/api/company.js#L8-L10`）
- **[runtime_dependent]**（`refId=None`）：本页展会上下文只来自 URL query.id，页面内没有任何展会选择器或列表回退：直接打开 /exhibition/exhibitionProduct 而不带 id 时首屏静默空态，且「加入展会」弹窗即便能选单位，addProducts 也只会以空的 exhibitionId 提交，属运行时依赖上游页面传参的行为。（`src/views/exhibition/exhibitionProduct.vue#L137-L142`）

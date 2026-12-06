# `POST /admin/memberFollow/type/create` — 创建跟进类型

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9cfe2baa505dfeb5` |
| 声明路径模板 | `/admin/memberFollow/type/create` |
| 解析后路径 | `/admin/memberFollow/type/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberFollowController#typeCreate(com.shy.db.entity.XhyMemberFollowType)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L108-L113` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `followType` | `com.shy.db.entity.XhyMemberFollowType` | 是 | - |  |

#### 请求对象展开：`followType` (`com.shy.db.entity.XhyMemberFollowType`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `typeName` | `java.lang.String` | 是 | NotNull | 类型名称 |
| `typeCode` | `java.lang.String` | 否 | - | 类型code |
| `formId` | `java.lang.Long` | 否 | - | 表单ID |
| `isOpen` | `java.lang.Boolean` | 否 | - | 是否启动 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `formFields` | `java.util.List<com.shy.db.entity.XhyFormField>` | 否 | - | 关联的表单字段 |
| `formFields[].id` | `java.lang.Long` | 否 | - |  |
| `formFields[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formFields[].formId` | `java.lang.Long` | 是 | NotNull | 所属表单的id |
| `formFields[].pageId` | `java.lang.Long` | 是 | NotNull | 表单分页的id |
| `formFields[].refForm` | `java.lang.Long` | 否 | - | 子表单字段使用，引用的表单id，默认为0 |
| `formFields[].refId` | `java.lang.Long` | 否 | - |  |
| `formFields[].fieldName` | `java.lang.String` | 是 | NotBlank | 字段名 |
| `formFields[].fieldProperty` | `java.lang.String` | 否 | - | 字段属性名 |
| `formFields[].paramType` | `java.lang.String` | 是 | NotBlank | 字段类型，选择填空等，详见枚举 |
| `formFields[].bzType` | `java.lang.String` | 否 | - | 业务类型 |
| `formFields[].originFieldName` | `java.lang.String` | 否 | - | 原始字段名 |
| `formFields[].scoreLimit` | `java.lang.Double` | 否 | - | 得分上限 |
| `formFields[].scoreCalcType` | `java.lang.Integer` | 否 | - | 计分方式：1加分 2减分（整题统一） |
| `formFields[].tipMsg` | `java.lang.String` | 否 | - | 提示信息 |
| `formFields[].fullTips` | `java.lang.String` | 否 | - | 详细说明 |
| `formFields[].sampleFileUrl` | `java.lang.String` | 否 | - | 示例文件链接 |
| `formFields[].defaultValue` | `java.lang.String` | 否 | - | 默认值 |
| `formFields[].onShow` | `java.lang.Integer` | 否 | - | 是否对外展示 0 不展示 1 展示 |
| `formFields[].fixed` | `java.lang.Boolean` | 否 | - | 是否固定字段，固定字段无法删除隐藏 |
| `formFields[].editable` | `java.lang.Boolean` | 否 | - | 是否可编辑 |
| `formFields[].canExport` | `java.lang.Boolean` | 否 | - | 是否可导出 |
| `formFields[].counterEnable` | `java.lang.Boolean` | 否 | - | 是否开启选项计数 |
| `formFields[].modifyAudit` | `java.lang.Boolean` | 否 | - | 是否需要审核 |
| `formFields[].required` | `java.lang.Boolean` | 否 | - | 是否必填 |
| `formFields[].checkUnique` | `java.lang.Boolean` | 否 | - | 是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验 |
| `formFields[].expertShow` | `java.lang.Boolean` | 否 | - | 评审是否可见 |
| `formFields[].regEx` | `java.lang.String` | 否 | - | 字段输入正则表达式 |
| `formFields[].width` | `java.lang.Integer` | 否 | - | 字段宽度 1标准宽度 2双倍宽度 |
| `formFields[].sortOrder` | `java.lang.Integer` | 否 | - | 字段排序号 |
| `formFields[].createTime` | `java.util.Date` | 否 | - |  |
| `formFields[].updateTime` | `java.util.Date` | 否 | - |  |
| `formFields[].deleted` | `java.lang.Boolean` | 否 | - |  |
| `formFields[].oldId` | `java.lang.Long` | 否 | - |  |
| `formFields[].option` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - | 字段选项 |
| `formFields[].option[].id` | `java.lang.Integer` | 否 | - | 选项id |
| `formFields[].option[].t` | `java.lang.String` | 否 | - | 选项文字 label |
| `formFields[].option[].j` | `java.lang.String` | 否 | - | 跳题的字段id jump |
| `formFields[].option[].i` | `java.lang.Integer` | 否 | - | 选项是否带输入框 input |
| `formFields[].option[].p` | `java.lang.String` | 否 | - | 选项是输入框提示语 placeholder |
| `formFields[].option[].v` | `java.lang.Double` | 否 | - | 选项对应分值 value |
| `formFields[].option[].c` | `java.lang.Integer` | 否 | - | 选项计数器 counter |
| `formFields[].option[].f` | `java.math.BigDecimal` | 否 | - | 选项对应金额 fee |
| `formFields[].option[].d` | `java.lang.Boolean` | 否 | - | 选项是否禁用 disabled |
| `formFields[].option[].page` | `java.lang.Integer` | 否 | - | 证书使用，选项对应的模版页 |
| `formFields[].option[].children` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - |  |
| `formFields[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 字段限制 |
| `formFields[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `formFields[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `formFields[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `formFields[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /admin/memberFollow/type/create 创建会员跟进类型及其关联表单。管理端 Bearer 令牌与请求签名校验，请求体 shId 由登录租户覆盖（tenant.body-sh-id-rewrite）；方法带 @Transactional 事务。核心流程：initForm 新建 xhy_form→按 xhy_static_form_field 模板批量写入 xhy_form_field→回填 formId 与雪花 id 后插入 xhy_member_follow_type。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 typeCreate(@RequestBody @Validated(Valid.Create.class) XhyMemberFollowType) 校验请求体后调用 memberFollowService.typeCreate(followType)，成功返回 ResponseUtil.ok() | AdminMemberFollowController#typeCreate, memberFollowService.typeCreate | 进入创建流程；成功返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L108-L113` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error(followType.getShId() == null, 协会ID不能为空) 校验租户 id；随后调用 formService.initForm(shId, SubjectEnum.FOLLOW_FORM, 1) 初始化表单 | XhyMemberFollowType.shId, formService.initForm | shId 为空抛 447；否则进入表单初始化 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L613-L616` |
| 3 | 无条件（前置校验通过后执行） | initForm 内 createForm 构建 XhyForm 并调用 formMapper.insertSelective(form) 写入 xhy_form，返回新 formId | xhy_form, formMapper.insertSelective | 新建一条表单记录并得到 formId | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L246-L254` |
| 4 | 无条件（前置校验通过后执行） | getStaticField 调用 staticFormFieldMapper.selectByExample 按 SubjectEnum.FOLLOW_FORM 查询 xhy_static_form_field，转成 XhyFormField 列表 | xhy_static_form_field, staticFormFieldMapper.selectByExample | 得到待落库的表单字段模板列表 fieldList | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L305-L310`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L262-L265` |
| 5 | 仅在 L207 if (!fieldList.isEmpty()) 成立时触发 | batchInsertField 调用 fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量写入表单字段 | xhy_form_field, fieldMapper.batchInsertSelectiveWithoutGeneratedKeys | 模板字段批量落库到 xhy_form_field | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210` |
| 6 | 无条件（前置校验通过后执行） | 回填 followType.setFormId(formId)，用 SequenceUtils.getLongSequence() 生成雪花 id 后调用 memberFollowTypeMapper.insertSelective(followType) 写入 xhy_member_follow_type | xhy_member_follow_type, memberFollowTypeMapper.insertSelective | 跟进类型落库，事务提交后接口返回成功（任一步异常整体回滚） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L618-L620` |

### 5.2 副作用汇总

- **db_write** `xhy_form`：formMapper.insertSelective(form) 新建跟进类型关联表单（createForm 内）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`）
- **db_write** `xhy_form_field`：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 按静态模板批量写入表单字段（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210`）
- **db_write** `xhy_member_follow_type`：memberFollowTypeMapper.insertSelective(followType) 写入新建的跟进类型（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L620`）
- **transaction** `MemberFollowServiceImpl.typeCreate`：@Transactional(rollbackFor = Exception.class) 事务包裹表单与跟进类型的全部写库操作（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L611`）

### 5.3 边界条件与异常分支

- 请求体 followType.getShId() 为空 → HTTP 200、业务码 447，提示协会ID不能为空（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L614`）
- 请求体不满足 @Validated(Valid.Create.class) 校验约束 → HTTP 200、业务码 447（参数校验异常由 GlobeExceptionHandler 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- SequenceUtils 生成 id 时检测到系统时钟回拨（nowTime < lastStamp） → HTTP 200、业务码 447（RuntimeException 经 GlobeExceptionHandler 映射），事务回滚（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- XhyMemberFollowType 是否实现 TenantShIdBody、请求体 shId 是否确被登录租户覆盖未能静态确认。
- xhy_static_form_field 中 FOLLOW_FORM 模板字段的内容与数量未在 digest 中给出。
- Valid.Create 分组的具体校验约束未在 digest 中列出。
- 创建是否触发其他事件/缓存副作用无法判定，digest 未发现相关静态事实。
- 请求签名或防重放校验失败时的具体响应未在 digest 的 responses 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_member_follow_type` | 无条件 | `memberFollowTypeMapper.insertSelective(followType)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L620` |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| `read` (SELECT) | `xhy_static_form_field` | 无条件 | `staticFormFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(followType.getShId() == null,"协会ID不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L614` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L611`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberFollowController#typeCreate(com.shy.db.entity.XhyMemberFollowType)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L108-L113`
- `[L1 service]` `com.shy.db.service.impl.MemberFollowServiceImpl#typeCreate(com.shy.db.entity.XhyMemberFollowType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L611-L621`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#initForm(java.lang.Integer,com.shy.common.enums.SubjectEnum,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L246-L254`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#transStatic2Field(java.lang.Integer,com.shy.common.enums.SubjectEnum,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L262-L265`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertField(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getStaticField(com.shy.common.enums.SubjectEnum)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L305-L310`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#transStatic2Field(java.lang.Integer,java.util.List,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L267-L303`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptions(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L312-L322`

# `POST /minaAdmin/user_apply_config/addApplyType` — 增加入会申请类型

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b2ba5d0e1ada12b6` |
| 声明路径模板 | `/minaAdmin/user_apply_config/addApplyType` |
| 解析后路径 | `/minaAdmin/user_apply_config/addApplyType` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#addApplyType(com.shy.db.entity.XhyMemberApplyType)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L123` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：28） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `body` | `applyType` | `com.shy.db.entity.XhyMemberApplyType` | 是 | - |  |

#### 请求对象展开：`applyType` (`com.shy.db.entity.XhyMemberApplyType`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 是 | NotNull | 会员类型 1 个人 2 单位 |
| `formId` | `java.lang.Long` | 否 | - | 表单id |
| `typeName` | `java.lang.String` | 是 | NotBlank | 类型名称 |
| `practitionerType` | `java.lang.Long` | 是 | NotNull | 从业类型id |
| `enable` | `java.lang.Boolean` | 是 | NotNull | 是否启用 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `docTemplate` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：增加入会申请类型（XhyMemberApplyType），POST /minaAdmin/user_apply_config/addApplyType。属管理端接口：需 Bearer 令牌会话、/minaAdmin 主体类型校验、请求签名与全局频控，body 用 @RequestBody @Validated(Valid.Create.class) 校验。流程为先按 shId+practitionerType 判重，再复制默认会员申请表单（写 xhy_form/xhy_form_page/xhy_form_field），最后按商会维护 sortOrder 写入 xhy_member_apply_type。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器后执行） | 接收 @RequestBody @Validated(Valid.Create.class) XhyMemberApplyType 并调用 userApplyConfigService.addApplyType(applyType) | XhyMemberApplyType, UserApplyConfigService.addApplyType | 参数校验通过后进入服务层新增流程 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L122` |
| 2 | 无条件（服务层先做重复校验） | checkPractitionerType 将 null practitionerType 视为 0L，执行 memberApplyTypeMapper.selectByExampleLimitOne(example) 查询 xhy_member_apply_type（shId+practitionerType+deleted=0） | xhy_member_apply_type, memberApplyTypeMapper.selectByExampleLimitOne(example) | exist 非空时抛 ValidateException（447：请勿重复添加申请类型！） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L277-L288` |
| 3 | 无条件（重复校验通过后执行） | getMemberApplyFormId 执行 memberApplyTypeMapper.selectByExampleLimitOne(example) 读取 xhy_member_apply_type（shId+memberType+practitionerType=0+deleted=0）取默认表单 formId | xhy_member_apply_type, getMemberApplyFormId | applyType 为 null 或 formId=0 时抛 447（未找到对应会员类型的申请表单！） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309` |
| 4 | 无条件（取得默认表单 formId 后执行） | practitionerTypeService.getTypeInfo(practitionerType) 经 configMapper.getTypeInfo(practitionerType) 读取 xhy_actor_type、xhy_practitioner_type_config、zp_cert 获取从业类型名称与表单 id | xhy_actor_type, xhy_practitioner_type_config, zp_cert | 得到 ActorTypeVo（type.getTypeName() 与 type.getFormId()） | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`, `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-L102` |
| 5 | 无条件（进入表单复制流程后执行） | doCopyForm 先执行 formMapper.selectByPrimaryKey(formId) 读取 xhy_form；formId 为空或 form 不存在均抛 447（未找到表单信息！） | xhy_form, formMapper.selectByPrimaryKey(formId) | 取得源表单（shId、pageShowStyle、title、docTemplate 等） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L365-L368`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327` |
| 6 | 无条件（源表单校验通过后执行） | createForm 构造新 XhyForm（id 由 SequenceUtils.getLongSequence() 生成、useTo=1）并执行 formMapper.insertSelective(form) 写入 xhy_form | xhy_form, formMapper.insertSelective(form), SequenceUtils.getLongSequence() | 得到复制出的新表单 id formIdNew | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187` |
| 7 | 无条件（新表单创建后执行） | getPageList 执行 pageMapper.selectByExample(example) 读取源表单 xhy_form_page（shId+formId+deleted=0，sort_order 排序） | xhy_form_page, pageMapper.selectByExample(example) | 得到源表单页面列表，页面 id/formId/时间被重置为副本值 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996` |
| 8 | 仅在 L214 if (!pageList.isEmpty()) 成立时触发 | batchInsertPage 调用 pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 批量写入复制后的 xhy_form_page | xhy_form_page, pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | 新表单的页面记录批量落库（页面为空时不执行） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217` |
| 9 | 无条件（页面复制后执行） | getFields 转发 FormQueryService.getFields，执行 fieldMapper.selectByExample(example) 读取源表单 xhy_form_field | xhy_form_field, fieldMapper.selectByExample(example) | 得到源字段列表（含子表单字段递归复制与跳题 id 重置） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L384-L400` |
| 10 | 仅在 L207 if (!fieldList.isEmpty()) 成立时触发 | resetFields 重置字段 id/formId/pageId 后，batchInsertField 调用 fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量写入 xhy_form_field | xhy_form_field, fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | 复制出的字段批量落库（字段为空时不执行） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210` |
| 11 | 无条件（表单复制完成后执行） | getNextSortOrder 执行 memberApplyTypeMapper.selectByExampleLimitOne(example) 查询 xhy_member_apply_type（shId+deleted=0，sort_order desc,id desc）取当前最大排序号加一 | xhy_member_apply_type, getNextSortOrder | 无记录时返回 1，否则返回最大 sortOrder+1 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L245-L257` |
| 12 | 无条件（formId 与 sortOrder 就绪后执行） | 设置 applyType 的 formId/createTime/updateTime/sortOrder 后执行 memberApplyTypeMapper.insertSelective(applyType) 写入 xhy_member_apply_type，控制器返回 ResponseUtil.ok() | xhy_member_apply_type, memberApplyTypeMapper.insertSelective(applyType) | 新增申请类型落库，HTTP 200、业务码 0 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L213-L222`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L120-L122` |

### 5.2 副作用汇总

- **db_write** `xhy_member_apply_type`：memberApplyTypeMapper.insertSelective(applyType) 新增入会申请类型记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L221`）
- **db_write** `xhy_form`：formMapper.insertSelective(form) 复制生成新的申请表单（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166`）
- **db_write** `xhy_form_page`：pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 批量复制表单页面，仅在 L214 if (!pageList.isEmpty()) 成立时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215`）
- **db_write** `xhy_form_field`：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量复制表单字段，仅在 L207 if (!fieldList.isEmpty()) 成立时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208`）
- **cache** `redis:Constants.FIELD_OPTION_COUNT:*`：读取字段选项计数缓存（redisUtil.get），仅在 L47 if (e.getCounterEnable() && e.getOption() != null) 成立时触发，异常静默吞掉（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L55`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）

### 5.3 边界条件与异常分支

- 同 shId 且同 practitionerType（null 视为 0）已有未删除的申请类型 → 抛 ValidateException，返回 HTTP 200、业务码 447（请勿重复添加申请类型！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L285-L286`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 默认会员申请类型不存在或 formId 为 0 → 返回 HTTP 200、业务码 447（未找到对应会员类型的申请表单！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306-L307`）
- 复制源表单 formId 为空或小于等于 0 → 返回 HTTP 200、业务码 447（未找到表单信息！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366`）
- 源表单按主键查询结果为 null → 返回 HTTP 200、业务码 447（未找到表单信息！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L367-L368`）
- ID 生成时系统时钟回拨（nowTime < lastStamp） → 抛 RuntimeException（Clock moved backwards. Refusing to generate id），digest 未给出其业务码映射（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- copyForm 递归复制子表单及 resetFields 内跳题 id 重映射等细节部分切片被截断。
- getTypeInfo 单参调用时 shId 为 null，租户归属校验 loadActorType 不生效，跨租户类型配置是否被读取不确定。
- 表单/页面/字段复制无事务注解证据，中途失败可能存在部分落库。
- Redis 选项计数缓存读取异常被静默吞掉，不影响主流程。
- SequenceUtils 时钟回拨异常的 HTTP 状态与业务码映射未在 digest 中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.insertSelective(applyType)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L221` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L284` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L252` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `write` (DML) | `xhy_form_page` | L214 if (!pageList.isEmpty()) | `pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L285 if (exist != null) | `new ValidateException("请勿重复添加申请类型！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L286` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formId == null \|\| formId <= 0,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(form == null,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/28 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#addApplyType(com.shy.db.entity.XhyMemberApplyType)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L123`
- `[L1 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#addApplyType(com.shy.db.entity.XhyMemberApplyType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L213-L222`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#checkPractitionerType(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L277-L288`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#createPractitionerApplyForm(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L290-L298`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getNextSortOrder(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L245-L257`
- `[L3 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309`
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#copyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L360-L363`
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#doCopyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L365-L403`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getForm(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertPage(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#resetFields(java.lang.Long,java.util.Map,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L405-L437`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#resetFields(java.lang.Long,java.util.Map,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L405-L437`（条件：`L393 if (flag != null && flag.equals(e.getFlag()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertField(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#buildForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#copyForm(java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L439-L442`（条件：`L432 if (FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType()) && e.getRefForm() != null)`）

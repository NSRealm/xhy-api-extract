# `POST /mina/wx/activity_user/signOut` — 活动签退

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e2bddc0adf8dedd5` |
| 声明路径模板 | `/${minaCp.name}/wx/activity_user/signOut` |
| 解析后路径 | `/mina/wx/activity_user/signOut` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityUserController#checkOut(java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityUserController.java#L224-L237` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：41） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 签退 @param shId        商会id @param activityId  活动id

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `activityId` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：活动签退接口（POST /mina/wx/activity_user/signOut）：会员端 Bearer 令牌或开发环境内网租户身份准入，按 shId、activityId 与 @RequestUser 注入的 userId 校验活动有效性、报名与签到状态及活动开始时间，通过后将报名用户置为已签退并新增签退记录。核心副作用为更新 xhy_sign_up_user、新增 xhy_check_record，整体由 @Transactional(rollbackFor=Exception.class) 包裹；校验失败统一抛 ValidateException，返回业务码 447。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（参数绑定与鉴权通过后执行） | WxActivityUserController#checkOut 接收 @RequestParam shId、activityId 与 @RequestUser userId，转调 activityUserService.signOut(shId, activityId, userId)，成功后 ResponseUtil.ok() | WxActivityUserController#checkOut, activityUserService.signOut | 成功时返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityUserController.java#L232-L236` |
| 2 | 无条件（前置校验通过后执行） | activityService.findById(activityId) 调 activityMapper.selectByPrimaryKey(activityId) 读取 xhy_activity，再 enrichActivity 装配报名配置；活动为空抛 ValidateException | xhy_activity, activityMapper.selectByPrimaryKey(activityId) | 活动存在则返回对象；为空时抛 ValidateException("未找到活动信息！") | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1848`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1849-L1851` |
| 3 | 无条件（前置校验通过后执行） | getSignUpInfoBySubjectIdAndType 调 signUpInfoMapper.selectByExampleLimitOne(example) 读取 xhy_sign_up_info（subjectId+type）；未命中抛异常 | xhy_sign_up_info, signUpInfoMapper.selectByExampleLimitOne(example) | 取到报名配置则继续；为空时抛 ValidateException("参数错误-223") | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L82-L83` |
| 4 | 仅在 L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) 时触发 | 调用 ActivitySignUpReadSpiImpl.getSignUpInfo 以 activityMapper.selectByPrimaryKey 再次读取 xhy_activity 补 activityType/auditStatus，随后 mergeToActivity 合并报名字段 | xhy_activity, ActivitySignUpReadSpiImpl.getSignUpInfo | 活动类型与审核状态写入 XhySignUpInfo 并合并回活动对象 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L28-L32` |
| 5 | 无条件（前置校验通过后执行） | getSignUpInfoBySubjectIdAndShId 调 signUpInfoMapper.selectByExampleLimitOne(example) 按 subjectId+shId+deleted=0 读取 xhy_sign_up_info，缺失时 AssertUtils.error 抛异常 | xhy_sign_up_info, getSignUpInfoBySubjectIdAndShId | 返回报名配置；为空时抛 ValidateException("未找到报名配置！") | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453` |
| 6 | 无条件（前置校验通过后执行） | getEffectiveUser 调 signUpUserMapper.selectByExampleLimitOne(example) 读取 xhy_sign_up_user（shId+userId+suId+deleted=0+requestId>0，按 registration_time desc 取一条） | xhy_sign_up_user, signUpUserMapper.selectByExampleLimitOne(example) | 返回有效报名记录或 null，供后续报名/签到状态校验 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L120` |
| 7 | 无条件（前置校验通过后执行） | 校验 activityUser 与 checkStatus：未报名/审核未通过、未签到、已签退三种情况分别抛 ValidateException | XhySignUpUser#registrationStatus, XhySignUpUser#checkStatus | 三种异常均返回 HTTP 200、业务码 447（文案分别为未报名、未签到、请勿重复签退） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1393-L1403` |
| 8 | 无条件（前置校验通过后执行） | 比较当前时间与 activity.getActivityStartTime()，活动未开始或开始时间为空时抛 ValidateException | XhyActivity#activityStartTime | 活动已开始则继续；否则抛 ValidateException("活动未开始，无法签退")，业务码 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1406-L1410` |
| 9 | 无条件（全部校验通过后执行） | 设置 checkStatus=2、checkOutTime=now 后调 signUpUserService.updateById(activityUser)，最终 signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 更新 xhy_sign_up_user | xhy_sign_up_user, signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | 报名用户签到状态更新为已签退，Written 行数由写支持类返回（自动补 updateTime） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1414-L1416`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |
| 10 | 无条件（状态更新成功后执行） | signUpUserService.addCheckRecord(activityUser, 2) 经 SignUpCheckServiceImpl 用 SequenceUtils.getLongSequence 生成主键后 checkRecordMapper.insertSelective(checkRecord) 新增 xhy_check_record | xhy_check_record, checkRecordMapper.insertSelective(checkRecord) | 新增一条 type=2 的签退记录，记录 shId 与 signUserId | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1418`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L129` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 按主键选择性更新报名用户 checkStatus=2 与 checkOutTime（SignUpUserWriteSupport 先补 updateTime）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38`）
- **db_write** `xhy_check_record`：checkRecordMapper.insertSelective(checkRecord) 新增签到/签退记录，type=2、id 由 SequenceUtils.getLongSequence 生成（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L129`）
- **transaction** `com.shy.db.service.impl.ActivityUserServiceImpl#signOut`：@Transactional(rollbackFor=Exception.class) 事务包裹活动查询、报名校验、xhy_sign_up_user 更新与 xhy_check_record 插入（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1383`）

### 5.3 边界条件与异常分支

- 缺少必填 query/form 参数 shId 或 activityId → 返回 HTTP 200、业务码 443（GlobeExceptionHandler 兜底 MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/activityId 参数类型转换失败或绑定校验异常 → 返回 HTTP 200、业务码 445（GlobeExceptionHandler 兜底 MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- activityId 查不到活动（findById 返回空） → 返回 HTTP 200、业务码 447，提示“未找到活动信息！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851`）
- 活动不存在或活动 deleted==1 → 返回 HTTP 200、业务码 447，提示“活动异常！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1388`）
- 报名用户为空或 registrationStatus<1（未报名/审核未通过） → 返回 HTTP 200、业务码 447，提示“您未报名或审核未通过，无法签退！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1394`）
- checkStatus 为空或为未签到状态 → 返回 HTTP 200、业务码 447，提示“您未签到，无法签退！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1399`）
- checkStatus 已是已签退状态（重复签退） → 返回 HTTP 200、业务码 447，提示“您已签退，请勿重复签退！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1403`）
- 活动开始时间为空或当前时间早于 activityStartTime → 返回 HTTP 200、业务码 447，提示“活动未开始，无法签退”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1410`）

### 5.4 静态不可判定 / 待核实项

- enrichActivity 在 certId 非空时还会读取 zp_cert、zp_cert_page、zp_cert_page_content（L102/L259/L336 分支），属辅助数据装配，未在步骤中逐步展开。
- 源码切片仅保留 24/41 个核心方法，findById 内 legacyMinaAssembler 的完整下层调用链未完全展示。
- checkStatus 枚举取值与 checkType=2 的签退语义由 ActivityCheckStatusEnum 定义，切片未展示枚举全集。
- 登录身份由 @RequestUser 解析器从会话注入，上下文缺失时按全局 426 映射处理，具体触发条件未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1848` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452` |
| `write` (DML) | `xhy_check_record` | 无条件 | `checkRecordMapper.insertSelective(checkRecord)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L129` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L120` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.updateByPrimaryKeySelective(signUpUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_point_relation` | L90 if (type == SignUpTypeEnum.TRAINING.getType()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `zp_cert` | L102 if (signUpInfo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1387 if (activity == null \|\| activity.getDeleted() == 1) | `new ValidateException("活动异常！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1388` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1393 if (activityUser == null \|\| activityUser.getRegistrationStatus() < 1) | `new ValidateException("您未报名或审核未通过，无法签退！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1394` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1398 if (checkStatus == null \|\| Objects.equals(checkStatus,ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_C...) | `new ValidateException("您未签到，无法签退！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1399` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1402 if (Objects.equals(checkStatus,ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_CHECK_OUT.getKey())) | `new ValidateException("您已签退，请勿重复签退！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1403` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1409 if (startTime == null \|\| now.before(startTime)) | `new ValidateException("活动未开始，无法签退")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1410` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1849 if (activity == null) | `new ValidateException("未找到活动信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1383`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityUserController#checkOut(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityUserController.java#L224-L237`
- `[L1 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#signOut(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1375-L1419`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1846-L1855`
- `[L2 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getActivityUserByUserId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1287-L1296`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#addCheckRecord(com.shy.db.entity.XhySignUpUser,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L107-L110`
- `[L3 component]` `com.shy.db.support.LegacyMinaActivitySignUpAssembler#enrichActivity(com.shy.db.entity.XhyActivity,com.shy.db.service.SignUpInfoService)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L28-L32`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getEffectiveUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L134-L137`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L174-L178`
- `[L3 service]` `com.shy.db.service.impl.SignUpCheckServiceImpl#addCheckRecord(com.shy.db.entity.XhySignUpUser,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L120-L130`
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111`
- `[L4 component]` `com.shy.db.support.LegacyMinaActivitySignUpAssembler#mergeToActivity(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L61-L84`
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getEffectiveUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L113-L121`
- `[L4 component]` `com.shy.db.service.impl.SignUpUserWriteSupport#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getActivityType()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getAuditStatus()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L90 if (type == SignUpTypeEnum.TRAINING.getType())`）
- `[L5 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L6 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#toBo(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）

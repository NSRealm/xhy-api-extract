# `GET /mms/signUp/getSignUpInfoByRequestId` — 根据报名请求ID获取报名详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2abe526aff1adcde` |
| 声明路径模板 | `/mms/signUp/getSignUpInfoByRequestId` |
| 解析后路径 | `/mms/signUp/getSignUpInfoByRequestId` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSignUpController#getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：44） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `query` | `requestId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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
    },
    "data": {
      "type": "object",
      "properties": {
        "signUpUserList": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "主键id，确定某一活动"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "商会id"
              },
              "suId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "tagId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "requestId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "userId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "人员id"
              },
              "memberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "会员id"
              },
              "companyId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "报名单位"
              },
              "companyMemberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。"
              },
              "companyDelegateSignUp": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。"
              },
              "scanCode": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "reminder": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "certLevel": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "scanCodeUrl": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "registrationTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "报名时间"
              },
              "registrationStatus": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付）"
              },
              "drawNo": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "抽签号/考号"
              },
              "passed": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "考试是否通过 -1未通过 0待批改  1 已通过"
              },
              "checkTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "签到时间"
              },
              "checkAdmin": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "签到管理员"
              },
              "checkOutTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "签退时间"
              },
              "nameCardPrintTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "胸卡打印时间（null 表示未打印）"
              },
              "expireTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "到期时间"
              },
              "checkStatus": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "签到状态1-已签到0-未签到 2已签退"
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48` |
| `read` (SELECT) | `xhy_sign_up_info` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_sign_user_fee` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67` |
| `read` (SELECT) | `xhy_sign_up_fee` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55` |
| `read` (SELECT) | `zp_activity_agenda_user` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `activityAgendaUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366` |
| `read` (SELECT) | `xhy_form_field` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_global_form_config` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `zp_activity_tag` | L1295 if (withTagInfo) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_sign_user_tag` | L1295 if (withTagInfo) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(request == null \|\| Boolean.TRUE.equals(request.getDeleted()) \|\| !Objects.equals(request.getShId(),shId),"未找到当前协会的报名记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!participant,"未找到当前用户的报名记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L521` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(principal == null \|\| principal.getShId() == null,"未找到当前登录协会！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445` |
| `com.shy.common.exception.NeedLoginException` | `-` | L450 if (principal == null \|\| principal.getUserId() == null \|\| principal.getUserId() <= 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSignUpController#getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220`
- `[L1 controller]` `com.shy.mms.controller.MmsSignUpController#requireRequestParticipant(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L506-L523`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L694-L697`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L447`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L449-L454`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L573-L576`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2522-L2536`
- `[L3 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1277-L1280`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMultiFees(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3849-L3868`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setAgendaIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3836-L3847`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setFormAnswer(com.shy.db.entity.XhySignUpInfo,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3804-L3834`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L47-L56`
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 component]` `com.shy.db.spi.activity.ActivityAgendaReadSpiImpl#getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityAgendaReadSpiImpl.java#L22-L25`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 component]` `com.shy.db.spi.activity.ActivityTagReadSpiImpl#setTagInfo(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26`（条件：`L1295 if (withTagInfo)`）
- `[L5 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）

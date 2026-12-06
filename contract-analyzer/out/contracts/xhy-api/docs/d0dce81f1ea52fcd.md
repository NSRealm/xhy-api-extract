# `POST /mina/wx/signUp/createActivityExpertInvoiceAgency` — 幂等创建活动专家劳务代开记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d0dce81f1ea52fcd` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/createActivityExpertInvoiceAgency` |
| 解析后路径 | `/mina/wx/signUp/createActivityExpertInvoiceAgency` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityExpertInvoiceController#createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `xh_id` | `java.lang.Integer` | 是 | - |  |
| `body` | `createDto` | `com.shy.db.dto.ActivityExpertInvoiceCreateDto` | 是 | - |  |

#### 请求对象展开：`createDto` (`com.shy.db.dto.ActivityExpertInvoiceCreateDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "activityName": {
          "type": [
            "string",
            "null"
          ]
        },
        "projectItem": {
          "type": [
            "string",
            "null"
          ]
        },
        "amount": {
          "type": [
            "number",
            "null"
          ]
        },
        "invoiceAgencyId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "created": {
          "type": [
            "boolean",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.vo.ActivityExpertInvoiceContextVo"
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.insertSelective(agency)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L104` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByIdForUpdate(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L114` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByPrimaryKey(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L115` |
| `read` (SELECT) | `xhy_invoice_agency` | L141 if (signUpExpert.getInvoiceAgencyId() != null) | `invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L142` |
| `read` (SELECT) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L148` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L31-36` |
| `write` (UPDATE) | `xhy_sign_up_expert` | L64 if (existing != null) | `signUpExpertMapper.updateInvoiceAgencyId(update)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L94-101` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L72 if (feeName == null) | `new BizException("劳务费用事项不能为空，请联系秘书处完善")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L73` |
| `com.shy.common.exception.BizException` | `-` | L76 if (amount == null \|\| amount.compareTo(BigDecimal.ZERO) <= 0) | `new BizException("发放劳务费必须大于0，请联系秘书处完善")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L81 if (businessContract == null) | `new BizException("请先完成劳务合同签署")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L82` |
| `com.shy.common.exception.BizException` | `-` | L110 if (shId == null \|\| userId == null \|\| signUpExpertId == null) | `new BizException("参数错误")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L111` |
| `com.shy.common.exception.BizException` | `-` | L116 if (signUpExpert == null \|\| Boolean.TRUE.equals(signUpExpert.getDeleted())) | `new BizException("未找到活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L117` |
| `com.shy.common.exception.BizException` | `-` | L119 if (!Objects.equals(signUpExpert.getShId(),shId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L120` |
| `com.shy.common.exception.BizException` | `-` | L123 if (expertInfo == null \|\| !Objects.equals(expertInfo.getUserId(),userId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L124` |
| `com.shy.common.exception.BizException` | `-` | L127 if (signUpInfo == null \|\| !Objects.equals(signUpInfo.getShId(),shId)) | `new BizException("未找到活动报名配置")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L128` |
| `com.shy.common.exception.BizException` | `-` | L130 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | `new BizException("请先提交专家表单")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L131` |
| `com.shy.common.exception.BizException` | `-` | L134 if (user == null \|\| !Objects.equals(user.getShId(),shId)) | `new BizException("未找到专家用户信息")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L135` |
| `com.shy.common.exception.BizException` | `-` | L143 if (linked == null) | `new BizException("劳务代开记录关联异常，请联系秘书处")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L144` |
| `com.shy.common.exception.BizException` | `-` | L152 if (Boolean.TRUE.equals(agency.getDeleted())) | `new BizException("劳务代开记录已删除，请联系秘书处处理")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L153` |
| `com.shy.common.exception.BizException` | `-` | L155 if (!Objects.equals(agency.getShId(),access.signUpExpert.getShId()) \|\| !Objects.equals(agency.getUserId(...) | `new BizException("劳务代开记录关联异常，请联系秘书处")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L159` |
| `com.shy.common.exception.BizException` | `-` | L171 if (signUpExpertMapper.updateInvoiceAgencyId(update) != 1) | `new BizException("劳务代开记录关联状态已变更，请重新进入")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L172` |
| `com.shy.common.exception.BizException` | `-` | L178 if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) | `new BizException("当前活动无需申请劳务发票代开")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L179` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"未找到用户信息！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L863` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId != null && !shId.equals(user.getShId()),"未找到用户信息！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L864` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L60`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityExpertInvoiceController#createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39`
- `[L1 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#create(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L59-L107`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L109-L138`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#findExistingAgency(com.shy.db.entity.XhySignUpExpert)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L140-L149`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#assertExistingAgencyUsable(com.shy.db.entity.XhyInvoiceAgency,com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L151-L161`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#bindAgency(com.shy.db.entity.XhySignUpExpert,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#buildContext(com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess,com.shy.db.entity.XhyInvoiceAgency)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L183-L192`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#assertInvoiceRequired(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L177-L181`
- `[L2 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getAgencyInfoByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L855-L858`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getAgencyInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L860-L878`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#toXhyUser(com.shy.common.bo.UserBo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L906-L916`
- `[L4 service]` `com.shy.db.member.spi.UserPoolSpiImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L20-L23`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`
- `[L4 other]` `com.shy.common.util.ReflectUtils#setProps(java.util.Map,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72`
- `[L5 service]` `com.shy.db.member.spi.UserPoolSpiImpl#toBo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L47-L54`

# `GET /mina/wx/signUp/activityExpertContractContext` — 获取活动专家劳务合同

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e3fe9ccf04bcd4a4` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/activityExpertContractContext` |
| 解析后路径 | `/mina/wx/signUp/activityExpertContractContext` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityExpertContractController#activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `query` | `xh_id` | `java.lang.Integer` | 是 | - |  |
| `query` | `id` | `java.lang.Long` | 是 | - |  |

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
        "feeName": {
          "type": [
            "string",
            "null"
          ]
        },
        "expertTask": {
          "type": [
            "string",
            "null"
          ]
        },
        "username": {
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
        "backgroundUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "content": {
          "type": [
            "string",
            "null"
          ]
        },
        "signed": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "expertInvoiceEnabled": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "signatureUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedContractUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedContractHash": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        }
      },
      "x-javaType": "com.shy.db.vo.ActivityExpertContractContextVo"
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
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByIdForUpdate(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L146` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByPrimaryKey(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L147` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_labor_contract_template` | L178 else !(signed) | `laborContractTemplateMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L49` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L142 if (shId == null \|\| userId == null \|\| signUpExpertId == null) | `new BizException("参数错误")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L143` |
| `com.shy.common.exception.BizException` | `-` | L148 if (signUpExpert == null \|\| Boolean.TRUE.equals(signUpExpert.getDeleted())) | `new BizException("未找到活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L149` |
| `com.shy.common.exception.BizException` | `-` | L151 if (!Objects.equals(signUpExpert.getShId(),shId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L152` |
| `com.shy.common.exception.BizException` | `-` | L156 if (expertInfo == null \|\| !Objects.equals(expertInfo.getUserId(),userId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L157` |
| `com.shy.common.exception.BizException` | `-` | L160 if (signUpInfo == null \|\| !Objects.equals(signUpInfo.getShId(),shId)) | `new BizException("未找到活动报名配置")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L161` |
| `com.shy.common.exception.BizException` | `-` | L163 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | `new BizException("请先提交专家表单")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L164` |
| `com.shy.common.exception.BizException` | `-` | L167 if (user == null \|\| !Objects.equals(user.getShId(),shId)) | `new BizException("未找到专家用户信息")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L168` |
| `com.shy.common.exception.BizException` | `-` | L207 if (!Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled())) | `new BizException("当前活动无需签署劳务合同")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L208` |
| `com.shy.common.exception.BizException` | `-` | L214 if (template == null \|\| !Boolean.TRUE.equals(template.getEnabled()) \|\| StringUtils.isBlank(template.getC...) | `new BizException("协会尚未配置可用的劳务合同模板")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L215` |
| `com.shy.common.exception.BizException` | `-` | L44 if (shId == null) | `new BizException("协会ID不能为空")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L45` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityExpertContractController#activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31`
- `[L1 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#getContext(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L84-L88`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L141-L171`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#buildContext(com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L173-L204`
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#assertContractRequired(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L206-L210`（条件：`L178 else !(signed)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#getEnabledTemplate(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L212-L218`（条件：`L178 else !(signed)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#resolveTemplateContent(java.lang.String,com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L220-L238`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.service.impl.LaborContractTemplateServiceImpl#getByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L42-L50`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#formatAmount(java.math.BigDecimal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L252-L254`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#collectTextNodes(org.jsoup.nodes.Element)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L240-L250`（条件：`L178 else !(signed)`）

# `GET /admin/practitionerType/getTypeInfo` — 按 id 读类型+从业配置（含是否已开登记）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9a561cfd9aef5ab2` |
| 声明路径模板 | `/admin/practitionerType/getTypeInfo` |
| 解析后路径 | `/admin/practitionerType/getTypeInfo` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPractitionerTypeController#getTypeInfo(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java#L58-L63` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `query` | `typeId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "基础类型 id（沿用原 xhy_practitioner_type.id）"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "typeName": {
          "type": [
            "string",
            "null"
          ],
          "description": "类型名称"
        },
        "subjectType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "主体类型：1 人员 2 单位"
        },
        "formId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "该类型自身的属人 / 属单位表单 id"
        },
        "registrationFormId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "登记 / 年审表单 id（无配置行时为 null）"
        },
        "evaluationFormId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "评价表单 id（无配置行时为 null）"
        },
        "basePoint": {
          "type": [
            "integer",
            "null"
          ],
          "description": "评价基础分（无配置行时为 null）"
        },
        "certId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "发证模板 id（无配置行时为 null）"
        },
        "certName": {
          "type": [
            "string",
            "null"
          ],
          "description": "发证模板名称：组装时 left join zp_cert 取得（无配置行时为 null）"
        },
        "manageBranchId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "管理机构 branchId：空 = 总会直管"
        },
        "evaluationEnable": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否启用评价（无配置行时为 null，调用方应按\"未启用\"处理）"
        },
        "registrationActive": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "**当前是否要登记** —— 旧 {@code registration_enable} 的替代判据。<p>取值 = 「配置行存在**且未软删**」。注意与 {@link #registrationFormId} 的区别：关掉登记的类型仍然有配置行、仍然带着 {@code registrationFormId}（软删行的列值都留着，用于展示与恢复），所以判断\"要不要登记\"**只能看这个字段**，不能看表单 id 是否存在。<p>只读字段：由组装查询算出来，写路径不设置它（写入时用的是 {@code ActorTypeDto.registrationEnable}）。"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "类型自身的创建时间（改从业配置不会动它）"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "类型自身的更新时间"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "软删标记"
        }
      },
      "x-javaType": "com.shy.db.vo.ActorTypeVo"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端按 id 读取从业类型及其从业配置（含是否已开启登记）。Bearer 令牌 + /admin 主体校验，typeId 必填、shId 由 @RequestShId 注入（内网可免登直连）；typeId 为空时直接返回 null，shId 非空时先按租户校验 xhy_actor_type 归属（不存在抛 447），再调用 configMapper.getTypeInfo 动态 SQL 读取 xhy_actor_type、xhy_practitioner_type_config 并 join zp_cert 返回 ActorTypeVo。纯只读，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 鉴权（Bearer + 管理端主体）与签名校验后进入控制器，接收必填 @RequestParam typeId 与 @RequestShId shId，调用 getTypeInfo。 | AdminPractitionerTypeController, PractitionerTypeServiceImpl | 进入服务层 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java#L58-L63`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L93` |
| 2 | 仅在 typeId（入参 practitionerType）为 null 时触发 | getTypeInfo 直接返回 null，不查询类型与配置、不抛异常。 |  | HTTP 200、业务码 0，data 为 null | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L91-L93` |
| 3 | 仅在 L94 if (shId != null) 成立时触发 | loadActorType 先校验 typeId/shId 非空，再调用 actorTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId) 读取 xhy_actor_type；记录不存在或已软删则抛 447「类型不存在！」。 | xhy_actor_type | 租户归属校验通过，或抛出 447 业务异常 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L314-L321` |
| 4 | 无条件（前置校验通过后执行） | 调用 configMapper.getTypeInfo(practitionerType) 的动态 SQL 联表读取 xhy_actor_type、xhy_practitioner_type_config、zp_cert，得到类型与从业配置 VO。 | xhy_actor_type, xhy_practitioner_type_config, zp_cert | 得到 ActorTypeVo（类型 + 配置 + 证书名） | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98`, `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| 5 | 无条件（前置校验通过后执行） | 控制器经 ResponseUtil.ok(typeInfo) 返回查询结果。 | ResponseUtil | HTTP 200、业务码 0，data 为类型与从业配置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java#L61-L62` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 typeId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 转换）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- typeId 传入非数字，参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（无有效登录主体且非内网免登） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- typeId 为空（服务内防御，正常会被 443 拦截） → 返回 HTTP 200、业务码 0，data 为 null（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L91-L93`）
- typeId 不存在、已软删或不属于当前租户（shId 非空） → 返回 HTTP 200、业务码 447，message「类型不存在！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L318-L319`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L88-L89`）
- shId 为 null（绕过 @RequestShId 的后备路径） → 跳过租户归属校验，直接调用 configMapper.getTypeInfo 按 typeId 返回配置（可能读到非本租户类型）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L94-L98`）

### 5.4 静态不可判定 / 待核实项

- getTypeInfo 的 XML 动态条件细节未展开（仅给出 L78-102 范围），zp_cert 的 join 方式与证书缺失时的返回未确认。
- 447 的 message 由 ValidateException 携带，其中「类型 id 不能为空！」仅在 shId 非空分支内触发。
- ActorTypeVo 的完整字段集未在切片中展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_actor_type` | L94 if (shId != null) | `actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(typeId == null,"类型 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(shId == null,"协会 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(dbType == null,"类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPractitionerTypeController#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java#L58-L63`
- `[L1 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`
- `[L2 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#loadActorType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321`（条件：`L94 if (shId != null)`）
- `[L3 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90`（条件：`L94 if (shId != null)`）

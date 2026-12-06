# `GET /minaAdmin/process/getLogById` — 获取单条日志详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ab3dc29e8e93eac5` |
| 声明路径模板 | `/minaAdmin/process/getLogById` |
| 解析后路径 | `/minaAdmin/process/getLogById` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminProcessController#getLogById(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L374-L378` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `query` | `processLogId` | `java.lang.Long` | 是 | - |  |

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
          "x-jacksonRule": "CustomLongSerializer"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "processId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "流程实例ID"
        },
        "nodeId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "流程节点ID"
        },
        "nodeName": {
          "type": [
            "string",
            "null"
          ],
          "description": "流程节点名称"
        },
        "formId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "流程表单ID"
        },
        "formFile": {
          "type": [
            "string",
            "null"
          ],
          "description": "本次审核上传的文件随日志保留，不依赖当前节点配置。"
        },
        "nodeStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "流程节点状态"
        },
        "isChecker": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "流程节点状态"
        },
        "operateUser": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "操作人"
        },
        "opreateCompany": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "操作单位"
        },
        "operateStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "操作状态 1 通过  -1  驳回 -2 拒绝(等价于 -1 + 结束节点)"
        },
        "rolledBack": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "审批撤回"
        },
        "signUrl": {
          "type": [
            "string",
            "null"
          ],
          "description": "手写签名"
        },
        "remark": {
          "type": [
            "string",
            "null"
          ],
          "description": "审核人备注"
        },
        "score": {
          "type": [
            "number",
            "null"
          ]
        },
        "finalScore": {
          "type": [
            "number",
            "null"
          ]
        },
        "auditResultType": {
          "type": [
            "string",
            "null"
          ]
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "operateUserName": {
          "type": [
            "string",
            "null"
          ]
        },
        "operateUserMobile": {
          "type": [
            "string",
            "null"
          ],
          "description": "操作人手机号（姓名缺失时前端用于展示）"
        },
        "nodeType": {
          "type": [
            "string",
            "null"
          ]
        },
        "operateCompanyName": {
          "type": [
            "string",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.XhyProcessLog"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端按日志 id 获取单条流程日志详情的查询接口（GET /minaAdmin/process/getLogById），要求管理端 Bearer 令牌与 /minaAdmin 主体校验，租户由 @RequestShId 注入。服务层先按 processLogId 查 xhy_process_log，不存在抛业务异常；再以日志所属 processId 结合租户查询 xhy_process（shId 为空按主键、否则按租户维度），流程不存在或跨租户抛业务异常，最终返回日志实体。接口只读，无写库、无跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器注入 @RequestShId shId，绑定必填 @RequestParam processLogId，调用 processService.getLogById(processLogId, shId) | processLogId, shId | 参数缺失或类型错误由全局异常处理拦截；否则进入日志查询 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L374-L377` |
| 2 | 无条件（前置校验通过后执行） | processLogService.getLogById 调 processLogMapper.selectByPrimaryKey(processLogId) 读取 xhy_process_log | xhy_process_log | 得到日志实体 XhyProcessLog（可能为 null） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L141-L143` |
| 3 | 无条件（前置校验通过后执行） | 校验 processLog 非空，为空时抛 ValidateException「流程日志不存在！」 | XhyProcessLog | 日志不存在时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L175-L178` |
| 4 | 无条件（前置校验通过后执行） | requireProcess(processLog.getProcessId(), shId) 校验租户归属：processId 为空抛 ValidateException；shId 为空时 processMapper.selectByPrimaryKey(processId)、否则 processMapper.selectByPrimaryKeyWithTenant(processId, shId) 读取 xhy_process | xhy_process | 得到日志所属流程实体；processId 缺失返回 HTTP 200、业务码 447（流程不存在！） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L179`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L396-L402` |
| 5 | 无条件（前置校验通过后执行） | 校验 process 非空，否则抛 ValidateException「流程不存在！」；通过后把 processLog 返回给控制器 | XhyProcess | 流程不存在或跨租户时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L403-L404` |
| 6 | 无条件（前置校验通过后执行） | 控制器将日志实体经 ResponseUtil.ok(processLog) 包装返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为日志详情 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L377`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L180` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 processLogId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- processLogId 类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 租户上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- processLogId 对应的日志不存在 → 返回 HTTP 200、业务码 447（流程日志不存在！）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L176-L177`）
- 日志记录的 processId 为空 → 返回 HTTP 200、业务码 447（流程不存在！）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L397-L398`）
- 日志所属流程不存在，或不属于当前登录租户 → 返回 HTTP 200、业务码 447（流程不存在！）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L403-L404`）

### 5.4 静态不可判定 / 待核实项

- selectByPrimaryKeyWithTenant 的租户过滤 SQL 与 shId 为空分支的取舍由 digest 推断，底层 Mapper SQL 未展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.selectByPrimaryKey(processLogId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L143` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L401` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKeyWithTenant(processId,shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L402` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L176 if (processLog == null) | `new ValidateException("流程日志不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L177` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L397 if (processId == null) | `new ValidateException("流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L398` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L403 if (process == null) | `new ValidateException("流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L404` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminProcessController#getLogById(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L374-L378`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#getLogById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L172-L181`
- `[L2 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#getLogById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L141-L144`
- `[L2 service]` `com.shy.db.service.impl.ProcessServiceImpl#requireProcess(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L393-L407`

# `GET /admin/process/searchProcessLogs` — 查询审批记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dfadcdfc0c7949cb` |
| 声明路径模板 | `/admin/process/searchProcessLogs` |
| 解析后路径 | `/admin/process/searchProcessLogs` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminProcessController#searchProcessLogs(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L221-L228` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：4） |

> Javadoc: 查询审批记录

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
| `query` | `processId` | `java.lang.Long` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端审批记录查询接口，按流程 ID 返回该流程的审批日志列表，供管理端展示审批轨迹。需管理端鉴权/内网免登与请求签名防重放，shId 由 @RequestShId 注入，processId 为必填 query 参数。数据流为经 ProcessLogSupport 调用 processLogMapper.findByProcessId(shId,processId,userId=null,null) 执行动态 SQL 查询，涉及 xhy_process_log、xhy_user、xhy_process_node、xhy_company，纯只读。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权（Bearer 令牌/内网免登、签名防重放）通过后进入 searchProcessLogs，@RequestShId 解析 shId、@RequestParam 绑定必填 processId，调用 processService.findByProcessId(shId,processId,null) | AdminProcessController.searchProcessLogs, processService.findByProcessId | 获得查询条件，进入审批日志查询链路 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L224-L227`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L146-L148` |
| 2 | 无条件（前置校验通过后执行） | 经 ProcessLogServiceImpl 逐层透传到 processLogSupport.findByProcessId，执行 processLogMapper.findByProcessId(shId,processId,userId,null) | ProcessLogSupport.findByProcessId | 进入 Mapper 动态 SQL 查询 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L110-L112`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L74-L75` |
| 3 | 无条件（前置校验通过后执行） | MyBatis 动态 SQL 按 shId、processId 及 if 条件联查审批日志及用户、节点、单位信息 | xhy_process_log 联查 xhy_user/xhy_process_node/xhy_company | 得到该流程的审批日志结果集 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| 4 | 无条件（前置校验通过后执行） | 返回日志列表，控制器用 ResponseUtil.ok(...) 包装为统一响应 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的审批记录列表 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L227`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 processId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- processId 参数类型转换失败（如传入非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 流程不存在或该流程无审批日志（查询结果为空） → 返回 HTTP 200、业务码 0，data 为空列表，不抛业务异常（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L74-L75`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84`）

### 5.4 静态不可判定 / 待核实项

- findByProcessId 的 XML 动态 SQL（if 条件、是否过滤已回滚日志、join 方式）未在摘要中完整展开。
- userId 固定传 null 时 SQL 中的用户过滤分支行为不确定。
- XhyProcessLog 的最终序列化字段未在摘要源码中完整展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminProcessController#searchProcessLogs(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L221-L228`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L146-L149`
- `[L2 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L110-L113`
- `[L3 component]` `com.shy.db.service.support.ProcessLogSupport#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L71-L76`

# `GET /mms/process/searchProcessLogs` — searchProcessLogs

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `af3ccd623d9fcb01` |
| 声明路径模板 | `/mms/process/searchProcessLogs` |
| 解析后路径 | `/mms/process/searchProcessLogs` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsProcessController#searchProcessLogs(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsProcessController.java#L137-L145` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：4） |

> Javadoc: 查询审批记录

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `processId` | `java.lang.Long` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：「查询审批记录」只读接口，需 Bearer 令牌（开发环境内网直连免登）并受签名校验与 shId 租户隔离。控制器以 shId、processId、可选 userId 调用 processService.findByProcessId，经 ProcessLogServiceImpl 与 ProcessLogSupport 由 processLogMapper.findByProcessId 连表读取 xhy_process_log 及 xhy_user/xhy_process_node/xhy_company 的审批人信息，返回前将每条日志的 formFile 置空。无写库、无跨服务调用，异常仅来自参数绑定。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | MmsProcessController.searchProcessLogs 接收 @RequestParam shId、processId 与可选 userId，调用 processService.findByProcessId(shId,processId,userId) | MmsProcessController#searchProcessLogs | 进入审批记录查询流程 | `xhy-api/src/main/java/com/shy/mms/controller/MmsProcessController.java#L137-L145` |
| 2 | 无条件（前置校验通过后执行） | ProcessServiceImpl.findByProcessId 经 processLogService 转发到 ProcessLogServiceImpl.findByProcessId 与 processLogSupport.findByProcessId | ProcessServiceImpl, ProcessLogServiceImpl | 转发到日志查询支撑组件，参数原样下传 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L146-L149`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L110-L113` |
| 3 | 无条件（前置校验通过后执行） | processLogMapper.findByProcessId(shId,processId,userId,null) 按 XML 动态 if 连表查询审批日志，涉及 xhy_process_log、xhy_user、xhy_process_node、xhy_company | xhy_process_log, xhy_user, xhy_process_node/xhy_company | 返回该流程的审批日志列表（是否含已回滚日志由 SQL 决定） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L71-L76`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-L84` |
| 4 | 无条件（前置校验通过后执行） | 遍历日志执行 log.setFormFile(null) 清空表单附件字段，再由 ResponseUtil.ok(logs) 包装返回 | XhyProcessLog.formFile, ResponseUtil.ok | HTTP 200、业务码 0，返回脱敏后的审批日志数组 | `xhy-api/src/main/java/com/shy/mms/controller/MmsProcessController.java#L142-L144` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或 processId → HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/processId/userId 参数类型非法 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- userId 传空（可选参数） → HTTP 200、业务码 0，SQL 按动态 if 决定是否追加操作人过滤，返回更大范围日志（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L74-L76`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-L84`）

### 5.4 静态不可判定 / 待核实项

- XhyProcessLogMapper.xml 中动态 if 的具体条件与 join 字段未展开，无法静态确定过滤细节。
- 是否返回已回滚日志由 SQL 决定，摘要未给出该判断条件。
- xhy_user/xhy_process_node/xhy_company 均来自同一条连表 SQL，关联字段未在切片中展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsProcessController#searchProcessLogs(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsProcessController.java#L137-L145`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L146-L149`
- `[L2 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L110-L113`
- `[L3 component]` `com.shy.db.service.support.ProcessLogSupport#findByProcessId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L71-L76`

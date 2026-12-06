# `GET /minaAdmin/process/getMemberApplyNodes` — 入会申请流程节点

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `69ba8de09ee1d2ac` |
| 声明路径模板 | `/minaAdmin/process/getMemberApplyNodes` |
| 解析后路径 | `/minaAdmin/process/getMemberApplyNodes` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminProcessController#getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L125-L130` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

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
| `query` | `memberType` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `applyType` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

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
          "name": {
            "type": [
              "string",
              "null"
            ]
          },
          "type": {
            "type": [
              "string",
              "null"
            ],
            "description": "参考ProcessNodeTypeEnum"
          },
          "templateId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "auditType": {
            "type": [
              "string",
              "null"
            ]
          },
          "sendMessage": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "approvers": {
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
                  "description": "操作人ID"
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
                "subjectId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "name": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "审批人姓名"
                },
                "mobile": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "type": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "审批人类型"
                },
                "isLeader": {
                  "type": [
                    "boolean",
                    "null"
                  ]
                },
                "isChecker": {
                  "type": [
                    "boolean",
                    "null"
                  ]
                },
                "reSubmit": {
                  "type": [
                    "boolean",
                    "null"
                  ]
                },
                "canRevoke": {
                  "type": [
                    "boolean",
                    "null"
                  ]
                },
                "processStatus": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "流程状态"
                },
                "nodeType": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "当前节点类型"
                },
                "nodeName": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "当前节点名称"
                },
                "auditResultType": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "nodeId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "formId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer",
                  "description": "当前节点审批表单ID"
                },
                "startTime": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "format": "date-time",
                  "x-pattern": "yyyy-MM-dd HH:mm:ss",
                  "description": "当前节点填报开始时间（材料补充节点的时间窗，未配置为 null）"
                },
                "endTime": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "format": "date-time",
                  "x-pattern": "yyyy-MM-dd HH:mm:ss",
                  "description": "当前节点填报结束时间（材料补充节点的时间窗，未配置为 null）"
                },
                "nodeFormIds": {
                  "type": "object",
                  "additionalProperties": true
                },
                "canAudit": {
                  "type": [
                    "boolean",
                    "null"
                  ]
                },
                "passNode": {
                  "type": [
                    "object",
                    "null"
                  ],
                  "x-ref": "com.shy.common.process.ProcessNodeBo",
                  "description": "通过节点ID"
                },
                "rejectNode": {
                  "type": [
                    "object",
                    "null"
         
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_process_config` | 无条件 | `processConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminProcessController#getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L125-L130`
- `[L1 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getMemberApplyNodes(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L713-L717`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getProcessConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1432-L1440`
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1375`
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1377-L1384`（条件：`L1436 if (CommonUtil.collectionIsNotNull(processNodes))`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411`（条件：`L1436 if (CommonUtil.collectionIsNotNull(processNodes))`）

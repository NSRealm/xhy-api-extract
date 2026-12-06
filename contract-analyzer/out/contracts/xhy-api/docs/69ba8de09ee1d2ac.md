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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端查询入会申请流程节点列表接口（GET /minaAdmin/process/getMemberApplyNodes），要求管理端 Bearer 令牌与 /minaAdmin 主体校验，租户由 @RequestShId 注入；memberType 默认 1、applyType 必填。服务层先按租户读取全局流程配置 xhy_global_process_config，经 applyTemplate(applyType, memberType) 选定模板后查询该模板下的展示节点 xhy_process_node（onShow=true、sort_order 排序），并转换为 ProcessNodeBo 列表返回。接口只读，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器注入 @RequestShId shId，绑定 memberType（默认 1）与必填 @RequestParam applyType，调用 processTemplateService.getMemberApplyNodes(shId, memberType, applyType) | shId, memberType, applyType | 缺少 applyType 或类型错误由全局异常处理拦截；否则进入节点查询 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L125-L129` |
| 2 | 无条件（前置校验通过后执行） | getProcessConfig(shId) 调 processConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_process_config 全局流程配置 | xhy_global_process_config | 得到租户的 XhyGlobalProcessConfig（配置不存在时可为 null） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L715`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1041` |
| 3 | 无条件（前置校验通过后执行） | 调用 processConfig.applyTemplate(applyType, memberType) 选定入会申请流程模板 id，再调 getNodesByTemplateId(shId, templateId, null) | applyTemplate, templateId | 得到按申请类型/会员类型选定的模板 id（选择规则在 digest 切片中未展开） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L713-L716` |
| 4 | 无条件（前置校验通过后执行） | findNodesByTemplateId(shId, templateId, true, null) 构建 ZPExample（shId、deleted=false、templateId、onShow=true，sort_order 排序）并调 processNodeMapper.selectByExample(example) 读取 xhy_process_node | xhy_process_node | 得到该模板下的展示节点实体列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1434`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1374` |
| 5 | 仅当查询到的节点集合非空时触发 | transNode 将 xhy_process_node 列表逐条转换为 ProcessNodeBo：复制属性并回填 id、passId、rejectId、审批人 approvers（operateUserId/operateUserType/operateUserName）及 operatorId 列表 | ProcessNodeBo | 得到可直接返回的流程节点业务对象列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1436-L1438`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1410` |
| 6 | 无条件（前置校验通过后执行） | 控制器将节点列表经 ResponseUtil.ok(list) 包装返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为 ProcessNodeBo 列表（无节点时为空数组） | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L128-L129` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 applyType → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- memberType/applyType 类型转换失败或绑定校验失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 租户上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- XhyGlobalProcessConfig.applyTemplate 的模板选择规则未在 digest 切片中展开
- 全局流程配置不存在时直接调用 applyTemplate 可能抛空指针，具体错误码映射未在 digest 中给出

### 5.5 静态确定性行为证据表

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

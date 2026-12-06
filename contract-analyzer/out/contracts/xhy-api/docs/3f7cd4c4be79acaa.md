# `GET /server/process/getNodeByNodeId` — 根据id获取流程节点信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3f7cd4c4be79acaa` |
| 声明路径模板 | `/server/process/getNodeByNodeId` |
| 解析后路径 | `/server/process/getNodeByNodeId` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#getNodeByNodeId(java.lang.Long)` |
| 声明返回类型 | `com.shy.common.process.ProcessNodeBo` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L299-L306` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |
| 内部 Feign 调用方 | `ProcessClient.getNodeByNodeId(java.lang.Long)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `nodeId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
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
            ],
            "x-ref": "com.shy.common.process.ProcessNodeBo",
            "description": "驳回节点ID"
          },
          "rejectRemark": {
            "type": [
              "string",
              "null"
            ],
            "description": "驳回原因"
          },
          "userIds": {
            "type": "array",
            "items": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "description": "如果type是group，存放group下面的用户ID"
          },
          "groupUsers": {
            "type": "array",
            "items": {
              "type": [
                "object",
                "null"
              ],
              "x-ref": "com.shy.common.process.ProcessUserBo"
            },
            "description": "如果type是group，存放group下面的用户信息"
          },
          "logOperateUserIds": {
            "type": "array",
            "items": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "description": "已经处理了的userIds"
          },
          "feeAmount": {
            "type": [
              "number",
              "null"
            ],
            "descri
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /server/process/getNodeByNodeId 按节点 ID 查询单个流程节点详情，返回 ProcessNodeBo（由 XhyProcessNode 属性拷贝而来）。路径位于安全链白名单内完全跳过认证；数据流为 processNodeMapper.selectByPrimaryKey 只读 xhy_process_node 后属性拷贝，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 请求命中安全链白名单跳过认证，接收 query 参数 nodeId 并调用 processTemplateService.getNodeById(nodeId) | /server/process/getNodeByNodeId, processTemplateService.getNodeById | 参数绑定成功后进入节点查询 | `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`, `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L299-L306` |
| 2 | 无条件（前置校验通过后执行） | 执行 processNodeMapper.selectByPrimaryKey(nodeId) 按主键读取 xhy_process_node | xhy_process_node, processNodeMapper.selectByPrimaryKey | 返回节点实体，主键不存在时为 null | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835` |
| 3 | 无条件（前置校验通过后执行） | 执行 BeanUtil.copyProperties(node, nodeBo) 将节点实体属性拷贝到 ProcessNodeBo 并返回 | ProcessNodeBo, BeanUtil.copyProperties | HTTP 200 返回节点详情 JSON | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L303-L305` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 nodeId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一封装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- nodeId 无法完成类型转换（如传入非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一封装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- nodeId 不存在时 selectByPrimaryKey 返回 null，BeanUtil.copyProperties 对 null 源对象的处理结果未在切片中体现。
- 返回的 ProcessNodeBo 字段集合由 XhyProcessNode 拷贝而来，具体字段裁剪未在摘要中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#getNodeByNodeId(java.lang.Long)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L299-L306`
- `[L1 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getNodeById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835`

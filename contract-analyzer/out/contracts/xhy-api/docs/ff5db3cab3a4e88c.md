# `POST /server/process/declareProcessLogs` — declareProcessLogs

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ff5db3cab3a4e88c` |
| 声明路径模板 | `/server/process/declareProcessLogs` |
| 解析后路径 | `/server/process/declareProcessLogs` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#declareProcessLogs(com.shy.common.process.dto.ProcessIdsQueryDto,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `com.shy.common.dto.PageResult<com.shy.common.vo.ProcessLogVo>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L294-L297` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：3） |
| 内部 Feign 调用方 | `ProcessClient.declareProcessLogs(com.shy.common.process.dto.ProcessIdsQueryDto,java.lang.Integer,java.lang.Integer)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `queryDto` | `com.shy.common.process.dto.ProcessIdsQueryDto` | 是 | - |  |
| `queryOrForm` | `page` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `size` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`queryDto` (`com.shy.common.process.dto.ProcessIdsQueryDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `processIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `groupIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `processType` | `java.lang.Integer` | 否 | - |  |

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
    "list": {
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
            "description": "本次审核上传的表单文件。"
          },
          "nodeStatus": {
            "type": [
              "integer",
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
            "description": "操作状态"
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
            "description": "操作人手机号，姓名缺失时可用于展示"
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
          },
          "subjectName": {
            "type": [
              "string",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.common.vo.ProcessLogVo"
      }
    },
    "total": {
      "type": [
        "integer",
        "null"
      ]
    }
  },
  "x-javaType": "com.shy.common.dto.PageResult<com.shy.common.vo.ProcessLogVo>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：按流程 ID 分页查询流程日志。接口命中安全链白名单（public_ignore_path），完全跳过认证与主体校验；queryDto 为请求体，page、size 为必填 @RequestParam。数据流为 PageHelper.startPage 后调用 processLogMapper.findByProcessIds 一条 SQL 关联读取 xhy_process_log、xhy_user、xhy_process_node、xhy_company，再转为 ProcessLogVo 的 PageResult 返回；无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（安全链白名单放行，跳过认证与主体校验，仅做参数绑定） | 绑定请求体 ProcessIdsQueryDto queryDto 与必填 @RequestParam Integer page/size | ProcessIdsQueryDto, page, size | 缺少 page/size 映射业务码 443，类型转换失败映射业务码 445；queryDto 提供 shId 与 processIds | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L295`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（参数绑定通过后执行） | 设置分页：PageHelper.startPage(page, size) | xhy_process_log | 开启 MyBatis 分页拦截，后续查询按 page/size 分页 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L170` |
| 3 | 无条件（分页设置后执行） | 调用 processLogMapper.findByProcessIds(shId,processIds,null,null) 一条 SQL 关联读取 xhy_process_log、xhy_user、xhy_process_node、xhy_company | xhy_process_log, xhy_user, xhy_process_node | 按 processIds 过滤并分页得到流程日志行（同时关联用户、节点与公司信息） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109` |
| 4 | 无条件（查询完成后执行） | 将 XhyProcessLog 逐条 copyProperties 为 ProcessLogVo，用 PageInfo 统计 total 并组装 PageResult | ProcessLogVo, PageResult | 返回 HTTP 200 JSON：PageResult{total, list} | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L172-L179` |

### 5.3 边界条件与异常分支

- 请求缺少必填 @RequestParam page 或 size → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- page/size 类型转换失败或绑定校验失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 请求体缺少 shId/processIds 导致查询条件为空 → 返回 HTTP 200、空列表或按 shId=null 查询（无业务异常分支，以 SQL 结果为准）（`xhy-api/src/main/java/com/shy/server/ProcessServer.java#L296`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171`）

### 5.4 静态不可判定 / 待核实项

- XhyProcessLogMapper.xml 仅给出行号，xhy_user/xhy_process_node/xhy_company 的关联条件与字段映射未展开。
- dynamicTags foreach/if 对空 processIds 生成的 SQL 条件不确定。
- 空白串 page/size 经 CustomerBeanPostProcessor 转 null 后的最终处理结果未在响应清单中给出。
- PageHelper 分页在多数据源/分片场景下的一致性未在 digest 说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessIds(shId,processIds,null,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessIds(shId,processIds,null,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessIds(shId,processIds,null,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessIds(shId,processIds,null,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#declareProcessLogs(com.shy.common.process.dto.ProcessIdsQueryDto,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L294-L297`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#getLogsByProcessIds(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L198-L201`
- `[L2 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#getLogsByProcessIds(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L168-L181`

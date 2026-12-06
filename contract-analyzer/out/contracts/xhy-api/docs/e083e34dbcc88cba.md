# `GET /pcWeb/home/fieldList` — 表单题目

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e083e34dbcc88cba` |
| 声明路径模板 | `/pcWeb/home/fieldList` |
| 解析后路径 | `/pcWeb/home/fieldList` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcHomeController#fieldList(java.lang.Integer,java.lang.Long,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L211-L216` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `query` | `formId` | `java.lang.Long` | 是 | - |  |
| `query` | `onlyShow` | `java.lang.Boolean` | 否 | `true` |  |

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
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "所属表单的id"
          },
          "pageId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "表单分页的id"
          },
          "refForm": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "子表单字段使用，引用的表单id，默认为0"
          },
          "refId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "fieldName": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段名"
          },
          "fieldProperty": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段属性名"
          },
          "paramType": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段类型，选择填空等，详见枚举"
          },
          "bzType": {
            "type": [
              "string",
              "null"
            ],
            "description": "业务类型"
          },
          "originFieldName": {
            "type": [
              "string",
              "null"
            ],
            "description": "原始字段名"
          },
          "scoreLimit": {
            "type": [
              "number",
              "null"
            ],
            "description": "得分上限"
          },
          "scoreCalcType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "计分方式：1加分 2减分（整题统一）"
          },
          "tipMsg": {
            "type": [
              "string",
              "null"
            ],
            "description": "提示信息"
          },
          "fullTips": {
            "type": [
              "string",
              "null"
            ],
            "description": "详细说明"
          },
          "sampleFileUrl": {
            "type": [
              "string",
              "null"
            ],
            "description": "示例文件链接"
          },
          "defaultValue": {
            "type": [
              "string",
              "null"
            ],
            "description": "默认值"
          },
          "onShow": {
            "type": [
              "integer",
              "null"
            ],
            "description": "是否对外展示 0 不展示 1 展示"
          },
          "fixed": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否固定字段，固定字段无法删除隐藏"
          },
          "editable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否可编辑"
          },
          "canExport": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否可导出"
          },
          "counterEnable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否开启选项计数"
          },
          "modifyAudit": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否需要审核"
          },
          "required": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否必填"
          },
          "checkUnique": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验"
          },
          "expertShow": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "评审是否可见"
          },
          "regEx": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段输入正则表达式"
          },
          "width": {
            "type": [
              "integer",
              "null"
            ],
            "description": "字段宽度 1标准宽度 2双倍宽度"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ],
            "description": "字段排序号"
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
          "oldId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "option": {
            "type": "array",
            "ite
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网 GET /pcWeb/home/fieldList（PcHomeController#fieldList）按协会 shId 与表单 formId 返回表单题目字段列表，onlyShow 控制是否仅返回已展示字段。该路由位于安全链白名单，跳过认证与主体校验，受全局 IP+URI 频控、请求签名与空白非字符串参数转 null 约束。数据流只读：查询 xhy_form_field 后对启用计数的选项逐项从 Redis 读取计数回填，Redis 异常被静默吞掉。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定 @RequestParam：Integer shId、Long formId（必填）与 Boolean onlyShow（默认 true），调用 formService.getFields(shId, formId, onlyShow) | PcHomeController#fieldList, FormServiceImpl#getFields | 进入题目查询流程 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L211-L214` |
| 2 | 无条件（前置校验通过后执行） | FormServiceImpl#getFields 转发到 FormQueryService 三参 getFields，再转发到四参重载（hiddenSign 固定传 null） | FormServiceImpl#getFields, FormQueryServiceImpl#getFields | 进入具体查询实现 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L229`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L78` |
| 3 | 无条件（前置校验通过后执行） | 构造 ZPExample 条件 formId、shId、deleted=0；onlyShow 为 true 时追加 onShow=1；排序 page_id,sort_order；执行 fieldMapper.selectByExample(example) 查询 xhy_form_field | xhy_form_field, fieldMapper.selectByExample | 得到表单题目列表（含选项 JSON） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L84-L94` |
| 4 | 仅在 L47 if (e.getCounterEnable() && e.getOption() != null) 成立时触发 | formFieldReadSupport.fillOptionCounter 对每个选项执行 redisUtil.get(Constants.FIELD_OPTION_COUNT + 字段ID + 冒号 + 选项ID)，把计数回填到选项 c 字段 | redis, Constants.FIELD_OPTION_COUNT | 选项计数被回填；Redis 读取异常被 catch 静默忽略 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L56`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L145` |
| 5 | 无条件（前置校验通过后执行） | 通过 ResponseUtil.ok(fieldList) 返回题目列表 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 与题目列表 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L214-L215`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT + fieldId + 冒号 + optionId`：逐选项从 Redis 读取选项计数并回填 XhyFormField.option.c；读取异常被静默吞掉，不向外抛错（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId 或 formId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443，提示缺少必填参数（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换或绑定失败（如 shId/formId 非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- onlyShow=false → 不追加 onShow=1 条件，返回包含未展示字段在内的题目列表（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L87-L89`）
- Redis 读取选项计数抛出异常 → 异常被 catch 静默忽略，接口仍返回 HTTP 200、业务码 0，选项计数保持 null（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L54-L55`）
- 四参重载的 hiddenSign 传入值为 null → 不追加 paramType != HAND_SIGN 条件，手签字段不会被过滤（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L90-L92`）

### 5.4 静态不可判定 / 待核实项

- Constants.FIELD_OPTION_COUNT 键的写入方、过期策略与计数含义未在 digest 展开，仅知读取侧逻辑。
- onlyShow 显式传空白串时按横切规则可能转为 null，if (onlyShow) 拆箱或抛 NPE，digest 未体现此异常映射。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcHomeController#fieldList(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L211-L216`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L5 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）

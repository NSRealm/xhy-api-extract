# `GET /mms/questionnaire/list` — 问卷列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d2c6fabd0eefc29b` |
| 声明路径模板 | `/mms/questionnaire/list` |
| 解析后路径 | `/mms/questionnaire/list` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsQuestionnaireController#getList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L45-L58` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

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
| `query` | `title` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `limit` | `java.lang.Integer` | 是 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | `0` |  |
| `query` | `isForImport` | `java.lang.Boolean` | 否 | `false` |  |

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
      "type": "object",
      "additionalProperties": true,
      "x-observedMapKeys": [
        "list",
        "total"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：MMS 端问卷列表查询接口（GET /mms/questionnaire/list），Bearer 令牌认证、开发环境内网直连免登，受请求签名与慢 SQL 监控等横切约束。按 shId+type 分页查询 zp_questionnaire，publishStatus/title/publishTime 为可选过滤条件，并按发布时间/创建时间排序。isForImport=true 时再查 xhy_form_field，过滤掉含不支持导入必填字段的问卷；纯读接口，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 PageHelper.startPage(page, rows) 设置分页，并按 shId、type、deleted=0 及可选 publishStatus/title/publishTime 构造 ZPExample 查询条件。 | zp_questionnaire | 得到分页条件与排序子句（publish_status desc, create_time desc；type 为 0/2/4/7 时前置 publish_time desc）。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L121-L156` |
| 2 | 无条件（前置校验通过后执行） | 调用 questionnaireMapper.selectByExample(example) 查询 zp_questionnaire，返回当前页问卷列表。 | zp_questionnaire | 得到 TkQuestionnaire 列表，分页总数由 PageInfo 统计。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L150` |
| 3 | 仅在 L168 if (CollUtil.isNotEmpty(formIds)) 成立时触发 | isForImport=true 时调用 formService.getFieldsByFormIds，内部执行 fieldMapper.selectByExample(example) 查询 xhy_form_field 并过滤问卷。 | xhy_form_field | 含不支持上传的必填超链接字段的问卷被移除，仅保留可导入问卷。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L158-L185` |
| 4 | 无条件（前置校验通过后执行） | 将 list 与 PageInfo.of(list).getTotal() 装入 map，经 ResponseUtil.ok(map) 返回。 | zp_questionnaire | 返回 HTTP 200、业务码 0，data 含 list 与 total。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L45-L58`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId/page/limit → 返回 HTTP 200、业务码 443，提示缺少必填请求参数。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- page/limit/type/isForImport 参数类型转换失败 → 返回 HTTP 200、业务码 445，提示参数类型转换或校验失败。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）

### 5.4 静态不可判定 / 待核实项

- PageHelper 分页与总数统计由插件拦截实现，digest 未展开，实际 SQL 分页行为不确定。
- title 模糊匹配大小写与排序依赖数据库 collation，未静态确定。
- filterImportQuestionnaire 的 needHyperlink 判定依赖 FormFieldTypeEnum 实现，未在 digest 展示。
- 微信端过期过滤仅在 isForWx=true 且 type 为 0/4/7 时生效，本接口固定传 true、type 默认 0。
- type 传值超出 0~7 时的返回行为未在 digest 中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_form_field` | L168 if (CollUtil.isNotEmpty(formIds)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsQuestionnaireController#getList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L45-L58`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#selectQuestionnaireList(int,java.lang.Integer,java.lang.String,java.util.Date,java.lang.Integer,int,int,boolean,boolean)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L121-L156`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#filterImportQuestionnaire(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L158-L185`（条件：`L152 if (CollUtil.isNotEmpty(tkQuestionnaires) && isForImport)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`（条件：`L168 if (CollUtil.isNotEmpty(formIds))`）

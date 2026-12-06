# `POST /server/form/createForm` — createForm

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bd38a2875ea9ddca` |
| 声明路径模板 | `/server/form/createForm` |
| 解析后路径 | `/server/form/createForm` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.FormServer#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Long` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L222-L225` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |
| 内部 Feign 调用方 | `FormClient.createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` |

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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `pageShowStyle` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `title` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "string",
    "null"
  ],
  "x-javaType": "java.lang.Long",
  "x-jacksonRule": "CustomLongSerializer"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单接口（SecurityConfig 忽略路径，完全跳过鉴权与主体校验），按 shId/pageShowStyle/title 快速创建表单。服务内 buildForm 组装 XhyForm（雪花 ID、useTo=1、创建/更新时间），随后 formMapper.insertSelective(form) 单表写入 xhy_form 并返回新表单主键；无事务、无 Feign、无事件副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | buildForm(shId, pageShowStyle, title) 组装 XhyForm：setShId、setPageShowStyle、setTitle、setUseTo(1)、setId(SequenceUtils.getLongSequence()) 及 createTime/updateTime。 | xhy_form | 得到待插入的 form 实体，主键由雪花算法生成。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（前置校验通过后执行） | formMapper.insertSelective(form) 将新表单插入 xhy_form，仅写入非空字段。 | xhy_form | xhy_form 新增一行表单记录。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| 3 | 无条件（前置校验通过后执行） | 返回新表单主键 form.getId() 给控制器，控制器直接返回该 Long。 | xhy_form | HTTP 200，响应体为新建表单 ID。 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L222-L225`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168` |

### 5.2 副作用汇总

- **db_write** `xhy_form`：formMapper.insertSelective(form) 向 xhy_form 单表插入新建表单记录。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId/pageShowStyle/title 之一 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 包装）。（`xhy-api/src/main/java/com/shy/server/FormServer.java#L222-L225`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 请求参数类型转换失败，如 shId/pageShowStyle 传非整数 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一包装）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 生成新主键时检测到系统时钟回拨（nowTime < lastStamp） → SequenceUtils 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")，由全局异常处理器返回错误响应，未发生写入。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L104`）

### 5.4 静态不可判定 / 待核实项

- shId 对应机构是否存在、是否属于当前租户未在本接口校验，切片中无相关查询。
- title 的长度、必填与唯一性约束由前端或数据库保证，切片未体现。
- form.useTo 固定写 1 的业务含义（表单用途枚举）未在切片中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.FormServer#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/server/FormServer.java#L222-L225`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#buildForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）

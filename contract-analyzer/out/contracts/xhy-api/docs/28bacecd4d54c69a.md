# `POST /server/form/getMergedSubFormFieldAnswers` — getMergedSubFormFieldAnswers

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `28bacecd4d54c69a` |
| 声明路径模板 | `/server/form/getMergedSubFormFieldAnswers` |
| 解析后路径 | `/server/form/getMergedSubFormFieldAnswers` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.FormServer#getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` |
| 声明返回类型 | `java.util.Map<java.lang.Long,java.util.Map<java.lang.Long,java.util.List<com.shy.common.bo.FormAnswerItem>>>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L217-L220` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |
| 内部 Feign 调用方 | `FormClient.getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` |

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
| `queryOrForm` | `refFormId` | `java.lang.Long` | 是 | - |  |
| `body` | `recordIds` | `java.util.List<java.lang.Long>` | 是 | - |  |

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
  "additionalProperties": true
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：非鉴权白名单接口 POST /server/form/getMergedSubFormFieldAnswers，按 shId、refFormId 与 recordIds 合并子表单多份（idx）字段答案。控制器直接委派 FormServiceImpl：先查全局表单配置定位池表单，再分批查询答案与字段定义并回填 Redis 选项计数，最后按 recordId、字段 id 归并为答案项映射。只读，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestParam shId、refFormId 与 @RequestBody List<Long> recordIds，调用 formService.getMergedSubFormFieldAnswers(shId, refFormId, recordIds) 委派服务层。 | /server/form/getMergedSubFormFieldAnswers | 进入服务层处理，控制器自身无业务校验。 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L217-L220` |
| 2 | 仅在 recordIds 为空（CollUtil.isEmpty(recordId)）成立时触发 | getAnsByRecordIds 对空 recordIds 直接 new ArrayList<>(0) 短路返回。 | getAnsByRecordIds | 不再查询配置/答案/字段，最终返回空 Map。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6207` |
| 3 | 无条件（前置校验通过后执行） | 调用 getGlobalFormConfig(shId) 经 FormQueryService 执行 formConfigMapper.selectByPrimaryKey(shId)，读取 xhy_global_form_config 并计算 subjectPoolForm(formId) 作为答案查询的 formId。 | xhy_global_form_config, formConfigMapper.selectByPrimaryKey | 得到 XhyGlobalFormConfig 与池表单 id。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6208-L6210` |
| 4 | 无条件（前置校验通过后执行） | 通过 BatchExecutor.batch 分批执行 answerMapper.selectByExample(example) 查询答案（shId、formId=池表单、recordId in 批、deleted=0，idx asc），随后按 safeIdx 重排。 | answerMapper.selectByExample | 得到按 idx 排序的答案列表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6212-L6221` |
| 5 | 无条件（前置校验通过后执行） | 调用 formFieldReadSupport.getFormAllFields(shId, formId) 执行 fieldMapper.selectByExample(example) 读取 xhy_form_field（shId in (shId,0) 且 formId），作为答案转字段定义的依据。 | xhy_form_field, fieldMapper.selectByExample | 得到表单全部字段（含 shId=0 的系统字段）。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39` |
| 6 | 仅在 L47 if (e.getCounterEnable() && e.getOption() != null) 成立时触发 | fillOptionCounter 对启用计数的字段选项执行 redisUtil.get(Constants.FIELD_OPTION_COUNT + 字段id + ":" + 选项id) 回填选项计数，异常被静默吞掉。 | redisUtil.get, Constants.FIELD_OPTION_COUNT | 选项计数回填成功或静默跳过，不影响主流程。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L55`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L145` |
| 7 | 无条件（前置校验通过后执行） | 执行 answers.forEach(e -> e.trans2Answers(fields)) 转字段项，再按 recordId 分组，mergeSubFormFieldAnswers 合并子表单多份答案，toFieldAnswerMap 转 Map。 | trans2Answers, FormAnswerUtils.mergeSubFormFieldAnswers, FormAnswerUtils.toFieldAnswerMap | 返回 Map<Long, Map<Long, List<FormAnswerItem>>>（recordId -> 字段 id -> 答案项列表）。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6223-L6225`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4056-L4065` |

### 5.2 副作用汇总

- **redis** `redisUtil.get(Constants.FIELD_OPTION_COUNT + fieldId + ":" + optionId)`：读取字段选项计数缓存并回填 FormOption.c，仅在 counterEnable 且 option 非空时执行，异常静默吞掉。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L47-L50`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L145`）

### 5.3 边界条件与异常分支

- 缺少必填 query/form 参数 shId 或 refFormId → 返回 HTTP 200，业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（如 shId 非整数、recordIds 非 JSON 数组） → 返回 HTTP 200，业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- recordIds 为空集合 → 返回 HTTP 200，直接返回空 Map，不查询配置、答案与字段。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6205-L6207`）

### 5.4 静态不可判定 / 待核实项

- subjectPoolForm(formId) 的实现未包含在切片中，引用字段池时 formId 的转换细节无法静态确认。
- BatchExecutor 的批大小、去重与告警行为未在切片中展开。
- 答案查询 answerMapper 对应的物理表名未在 staticFacts.tablesRead 中给出。
- Redis 计数 key 前缀常量 Constants.FIELD_OPTION_COUNT 的取值未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.FormServer#getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-api/src/main/java/com/shy/server/FormServer.java#L217-L220`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4054-L4066`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`
- `[L2 other]` `com.shy.common.util.FormAnswerUtils#toFieldAnswerMap(java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L67-L73`
- `[L2 other]` `com.shy.common.util.FormAnswerUtils#mergeSubFormFieldAnswers(java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L49-L65`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L5 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）

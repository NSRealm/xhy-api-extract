# `GET /mina/wx/user_apply_config/applyFields` — applyFields

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5cb8b7a5c2a2eaf4` |
| 声明路径模板 | `/${minaCp.name}/wx/user_apply_config/applyFields` |
| 解析后路径 | `/mina/wx/user_apply_config/applyFields` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxUserApplyConfigController#applyFields(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserApplyConfigController.java#L52-L58` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：17） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `formId` | `java.lang.Long` | 是 | - |  |
| `query` | `applyId` | `java.lang.Long` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `myUserId` | `auth.user` | 是 | `java.lang.Long` |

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
      "type": "object",
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端只读接口 GET /mina/wx/user_apply_config/applyFields，返回指定申请表单（formId）的字段结构及（可选）某次申请 answers 的多份渲染结构，归属 WxUserApplyConfigController，并已标注 @ApiDeprecated(version = 3.2.3)。请求经 /mina/** 匿名准入、Bearer 令牌或开发环境内网免登、请求签名防重放与全局 IP+URI 频控；shId、formId 必填，applyId 为空时取当前用户最近一条未完成申请。数据流为读 xhy_member_apply 定位申请，再读 xhy_form_field、xhy_global_form_config、xhy_form_answer 组装 pageId 维度字段与答案，过程中读取 Redis 选项计数缓存，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过 /mina/** 匿名准入、签名与频控过滤器后进入控制器 | 接收 GET /mina/wx/user_apply_config/applyFields，绑定必填 query 参数 shId（Integer）、formId（Long）与可选 applyId（Long），并由 @RequestUser 注入 myUserId | /mina/wx/user_apply_config/applyFields, shId, formId | 参数绑定成功；缺失必填参数返回 443，类型错误返回 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserApplyConfigController.java#L52-L58`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66` |
| 2 | 仅在 L421 if (applyId == null) 时触发 | 调用 userApplyQueryService.getLastRecord(shId, myUserId)，用 memberApplyMapper.selectByExampleLimitOne 按 shId+opUser+deleted=0+applyStatus!=COMPLETE、create_time desc 读 xhy_member_apply | xhy_member_apply, memberApplyMapper.selectByExampleLimitOne | 取最近一条未完成申请的 id 作为 applyId；无记录时 applyId 保持 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L419-L426`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L61-L68` |
| 3 | applyId 确定后 | 调用 formService.getFieldsWithAnswer(shId, formId, applyId, true)，先经 getFields→formQueryService.getFields 用 fieldMapper.selectByExample 读 xhy_form_field（formId+shId+deleted=0+onShow=1，page_id、sort_order 排序） | xhy_form_field, fieldMapper.selectByExample | 得到需展示的表单字段列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2755`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98` |
| 4 | 字段列表加载完成后回填选项计数 | 对 counterEnable 且 option 非空的字段逐选项调用 redisUtil.get(Constants.FIELD_OPTION_COUNT + 字段id + : + 选项id) 读取 Redis 计数，异常被静默吞掉 | Redis, Constants.FIELD_OPTION_COUNT | 选项对象回填计数 c；Redis 异常不影响字段返回 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L56`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L145` |
| 5 | applyId（recordId）非空时；为空则 getAnsByRecordId 直接返回空 Map | 调用 getGlobalFormConfig(shId)，内部用 formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config，再用 subjectPoolForm(formId) 解析实际答案所属的字段池表单 id | xhy_global_form_config, formConfigMapper.selectByPrimaryKey | 得到字段池表单 id（poolForm），用于后续答案查询 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1220`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 6 | poolForm 确定后 | 用 answerMapper.selectByExample 按 shId+formId=poolForm+recordId+deleted=0、idx asc, id asc 读 xhy_form_answer | xhy_form_answer, answerMapper.selectByExample | 得到该申请的多份答案记录（可能为空） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1222-L1227` |
| 7 | 答案记录加载完成后 | 用 formFieldReadSupport.getFormAllFields(shId, formId) 通过 fieldMapper.selectByExample 读 xhy_form_field 全量字段（含 shId=0 系统字段），把答案还原成字段级答案并再次回填选项计数 | xhy_form_field, FormFieldReadSupport#getFormAllFields | 答案被转换为字段可识别的结构（trans2Answers），并按 pageId 分组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1228-L1230` |
| 8 | 字段与答案均加载完成后 | 用 getPageFieldStream、ansToFieldList、getPageAnswers、setFieldAnswer 组装 pageId→idx→字段列表结构，并通过 ResponseUtil.ok(Map) 返回 | FormFieldBo, ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON 响应（Map<Long, List<List<FormFieldBo>>>） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2756-L2766`, `xhy-api/src/main/java/com/shy/wx/controller/WxUserApplyConfigController.java#L56-L57` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT + 字段id + : + 选项id`：只读读取选项计数缓存（redisUtil.get → RedisTemplate.opsForValue().get，finally 中 RedisConnectionUtils.unbindConnection），不写缓存；异常被静默吞掉（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`）

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId 或 formId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（如 applyId 非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文注入失败（未登录且不可匿名） → 返回 HTTP 200、业务码 426（NoAuthorityException 经 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- applyId 为空且当前用户没有未完成申请（xhy_member_apply 无记录） → applyId 保持 null，getAnsByRecordId 直接返回空 Map，仅返回字段结构而无答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1215-L1217`）
- Redis 不可用或读取选项计数异常 → 异常被静默吞掉，选项计数为 null，字段与答案仍正常返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L54-L55`）

### 5.4 静态不可判定 / 待核实项

- 接口标注 @ApiDeprecated(version = 3.2.3)，后续可能下线，当前行为保留。
- xhy_global_form_config.subjectPoolForm(formId) 的字段池映射规则未在 digest 展开。
- Redis 选项计数键的写入方与 TTL 不在本接口范围内，未确认。
- XhyFormField.trans2Bo 与 XhyFormAnswer.trans2Answers 的字段转换细节未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply` | L421 if (applyId == null) | `memberApplyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L67` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxUserApplyConfigController#applyFields(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxUserApplyConfigController.java#L52-L58`
- `[L1 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getApplyFields(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L419-L426`
- `[L2 service]` `com.shy.db.service.impl.UserApplyQueryServiceImpl#getLastRecord(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L61-L68`（条件：`L421 if (applyId == null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2767`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFieldStream(java.util.Map,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2788-L2802`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#ansToFieldList(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2782-L2786`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageAnswers(java.util.Map,java.util.Map.Entry)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2769-L2773`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#setFieldAnswer(java.util.Map,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2775-L2780`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）

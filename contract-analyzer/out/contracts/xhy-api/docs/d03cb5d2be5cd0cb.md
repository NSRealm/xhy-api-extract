# `POST /admin/memberOffer/getCurrentOfferNo` — 获取自动生成的任职编号

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d03cb5d2be5cd0cb` |
| 声明路径模板 | `/admin/memberOffer/getCurrentOfferNo` |
| 解析后路径 | `/admin/memberOffer/getCurrentOfferNo` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberOfferController#getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L110-L117` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：42） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `branchId` | `java.lang.Integer` | 否 | - |  |
| `queryOrForm` | `jobId` | `java.lang.Integer` | 否 | - |  |
| `queryOrForm` | `offerId` | `java.lang.Long` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
      "type": [
        "string",
        "null"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取自动生成的任职编号：@RequestShId 注入登录租户 shId，依赖管理端 Bearer 认证与请求签名等横切规则。核心链路为读取 xhy_no_rule 规则并组装任职表单上下文，在 REQUIRES_NEW 独立短事务中原子推进 xhy_no_rule / xhy_no_job_level_config 计数游标后拼号，再用 xhy_member_offer 判重跳号，重试耗尽抛业务码 447。无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 读取任职编号规则：xhyNoService.getNoRuleList 调 certNoMapper.selectByExample(example) 查询 xhy_no_rule（shId、deleted=0、noRuleType=OFFER_NO，按 sort_order 排序） | xhy_no_rule | 返回该协会的任职编号规则列表（可能为空） | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470` |
| 2 | 仅在 L353 if (CommonUtil.collectionIsNull(rules)) 成立时触发 | 编号规则列表为空时 getCurrentOfferNo 直接 return null，不进入分配与拼号流程 | xhy_no_rule | 返回 HTTP 200、业务码 0，data 为 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L345-L358` |
| 3 | 无条件（前置校验通过后执行） | buildNoBo 加载编号上下文：loadOfferFormFields 组装任职表单字段骨架，loadOfferAnswerMap 在 offerId 非空时读 xhy_global_form_config 与 xhy_form_answer | FormFieldBo, xhy_global_form_config, xhy_form_answer | 得到任职表单字段骨架与答案映射（offerId 为空时答案映射为空） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L507-L511`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L599-L609` |
| 4 | 仅在 L2870 if (memberType == null \|\| memberType == 0) 成立时触发 | getMemberPageFields 在 memberType 为空/0 分支下经 pageMapper.selectByExample 读 xhy_form_page、经 fieldMapper.selectByExample 读 xhy_form_field，组装页面字段骨架 | xhy_form_page, xhy_form_field | 得到任职表单页面字段骨架，供编号规则变量取值 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| 5 | 无条件（前置校验通过后执行） | 组装 XhyNoGenerateBo：branchIdOf(offer) 把空分支机构按总会 0 处理，allFragments=rules、updateIncr=false、throwException=true，并 setAtomicAllocate(true)、inc=1、清空 allocatedValues | XhyNoGenerateBo | 得到原子分配模式的编号生成上下文 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L513-L526`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L450-L457` |
| 6 | 无条件（前置校验通过后执行） | 循环调用 xhyNoService.genNo：对递增片段先原子分配，再由 NoRuleFactory 策略 genPartNo 拼号；每轮 inc=1 并清空上次分配值（updateIncr=false，L446 批量更新分支不触发） | XhyNoGenerateBo, NoRuleFactory | 得到候选编号；无可用递增片段时抛 ValidateException 业务码 447 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360` |
| 7 | 仅在 L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) 成立时触发 | 通用递增片段原子分配：noRuleMapper.incrCurrentValue(ruleId,inc) 更新 xhy_no_rule 当前值，并用 noRuleMapper.selectByPrimaryKey(ruleId) 读回 | xhy_no_rule | 计数游标在独立短事务内 +1 并返回新的当前值用于拼号 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58` |
| 8 | 仅在 L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) 成立时触发 | 按职务递增：noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) 更新 xhy_no_job_level_config，再 selectByExampleLimitOne 读回该职务计数 | xhy_no_job_level_config | 按「协会+编号+职务」维度的当前值 +1 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147` |
| 9 | 仅在 L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) 成立时触发 | 按标签递增：noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) 更新 xhy_no_job_level_config，再 selectByExampleLimitOne 读回该标签计数 | xhy_no_job_level_config | 按「协会+编号+标签」维度的当前值 +1 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154` |
| 10 | 仅在 L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) 成立时触发，且仅在 L84 if (config == null) 成立时触发新增计数行 | 按分支机构递增：lockByBranchId 锁行查 xhy_no_job_level_config，config 为空时 insertSelective 新增计数行，随后 incrBranchCurrentValue(shId,noId,branch,inc) 推进并 selectByBranchId 读回 | xhy_no_job_level_config | 分会/总会各自独立的计数序列 +1 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100` |
| 11 | 无条件（前置校验通过后执行） | 候选号判重：existsOfferNo 调 memberOfferMapper.selectCountByExample(example) 统计 xhy_member_offer 中同协会同编号未删除记录（排除 excludeOfferId），占用则进入下一轮尝试 | xhy_member_offer | 未占用即选定该编号并退出循环；已占用则继续跳号 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504` |
| 12 | 仅在 L484 if (availableNo == null) 成立时触发 | 重试 retryMax 次仍无可用编号时抛出 ValidateException「连续{}个任职编号均已被占用…」 | xhy_member_offer | 返回 HTTP 200、业务码 447；否则返回选定的编号，业务码 0 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L450-L489` |

### 5.2 副作用汇总

- **db_write** `xhy_no_rule`：noRuleMapper.incrCurrentValue(ruleId,inc) 原子推进通用递增游标（L401 分支）；另 updateNoRuleCurValue 中 certNoMapper.batchUpdateSelective(noBo.getAllFragments()) 批量更新当前值（L446 分支，本接口 updateIncr=false 不触发）（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35`）
- **db_write** `xhy_no_job_level_config`：noJobLevelConfigMapper.incrJobLevelCurrentValue / incrTagCurrentValue / incrBranchCurrentValue 推进各类计数字段，分支机构计数行不存在时 insertSelective 新增（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`）
- **transaction** `XhyNoRuleAllocator`：allocate / allocateJobLevelNo / allocateTagNo / allocateBranchNo 均以 @Transactional(REQUIRES_NEW) 独立短事务执行，取号推进与调用方事务隔离（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`）
- **redis** `Constants.FIELD_OPTION_COUNT + 字段id:答案id`：任职表单字段 counterEnable 且 option 非空时，FormFieldReadSupport 通过 redisUtil.get(...) 读取字段选项计数用于拼号（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 该协会未配置任职编号规则（规则列表为空） → 直接返回 HTTP 200、业务码 0，data 为 null，不执行任何分配（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L345-L358`）
- 规则中不存在可递增片段（XhyNoEnum.incrTypes 过滤后为空） → 抛 ValidateException「请先设置可递增的编号规则！」，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`）
- 连续 retryMax 个候选编号均已被 xhy_member_offer 占用 → 抛 ValidateException，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486`）
- 编号生成过程中 AssertUtils 校验失败（noBo.throwException=true 且错误信息非空） → 抛 BizException，返回 HTTP 200、业务码 447（GlobeExceptionHandler 统一处理）（`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47`）
- branchId/jobId/offerId 传入非整数或非法类型 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（无登录态/身份解析失败） → 返回 HTTP 200、业务码 426（NoAuthorityException 由 GlobeExceptionHandler 处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 编号已被已离任但未删除的任职占用 → 判重语句不含 offerStatus，该编号仍视为占用并触发跳号，最终可能耗尽重试返回 447（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504`）

### 5.4 静态不可判定 / 待核实项

- getMemberPageFields / getFields 实现被切片截断，xhy_form_page、xhy_form_field 的过滤条件未展开。
- NoRuleFactory 按 noRuleType 分发的各拼号策略（如 ConstantTagRule）实现未展开，片段拼接格式无法静态确认。
- updateNoRuleCurValue 的 certNoMapper.batchUpdateSelective 受 L446 分支控制，本接口 updateIncr=false 故不执行。
- collisionRetryMax 取配置 offerNoProperties（≤0 时回退默认值），默认值与生产配置未在闭包给出。
- Redis 选项计数仅在 counterEnable 且 option 非空时读取，key 组装依赖字段配置未展开。
- existsOfferNo 判重不含 offerStatus，离任记录是否占用编号的最终业务口径未在闭包内明确。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_no_rule` | 无条件 | `certNoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504` |
| `write` (DML) | `xhy_no_rule` | L446 if (!noBo.getAllFragments().isEmpty()) | `certNoMapper.batchUpdateSelective(noBo.getAllFragments())` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447` |
| `read` (SELECT) | `xhy_form_page` | L2870 if (memberType == null \|\| memberType == 0) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `write` (UPDATE) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.incrCurrentValue(ruleId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35` |
| `read` (SELECT) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.selectByPrimaryKey(ruleId)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | `noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | `noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.lockByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62` |
| `write` (DML) | `xhy_no_job_level_config` | L84 if (config == null) | `noJobLevelConfigMapper.insertSelective(config)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46` |
| `read` (SELECT) | `xhy_no_job_level_config` | 无条件 | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_no_job_level_config` | L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147` |
| `read` (SELECT) | `xhy_no_job_level_config` | L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154` |
| `read` (SELECT) | `xhy_form_field` | L2870 if (memberType == null \|\| memberType == 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L484 if (availableNo == null) | `new ValidateException("连续{}个任职编号均已被占用，请检查编号规则或手动占用情况后重试！",retryMax)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L339 if (CommonUtil.collectionIsNull(change)) | `new ValidateException("请先设置可递增的编号规则！")` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340` |
| `com.shy.common.exception.BizException` | `-` | L46 if (throwException != null && throwException) | `new BizException(errorMsg)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/42 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberOfferController#getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L110-L117`
- `[L1 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L345-L358`
- `[L2 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#getOfferNoRules(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L428-L433`
- `[L2 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#buildNoBo(java.lang.Integer,java.util.List,com.shy.db.entity.XhyMemberOffer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L507-L511`
- `[L2 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#genSkipOccupied(com.shy.db.bo.XhyNoGenerateBo,java.lang.Long,java.util.Set)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L450-L489`
- `[L3 service]` `com.shy.db.service.impl.XhyNoServiceImpl#getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471`
- `[L3 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#buildNoBo(java.lang.Integer,java.util.List,com.shy.db.entity.XhyMemberOffer,java.util.List,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L513-L526`
- `[L3 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#loadOfferFormFields(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L589-L597`
- `[L3 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#loadOfferAnswerMap(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L599-L609`
- `[L3 component]` `com.shy.common.prop.OfferNoProperties#getEffectiveCollisionRetryMax()` → `xhy-common/src/main/java/com/shy/common/prop/OfferNoProperties.java#L26-L31`
- `[L3 service]` `com.shy.db.service.impl.XhyNoServiceImpl#genNo(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360`
- `[L3 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#existsOfferNo(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L491-L505`
- `[L4 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#assembleFormAnswers(java.util.List,java.util.List,java.util.Map,com.shy.db.entity.XhyMemberOffer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L535-L562`
- `[L4 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#branchIdOf(com.shy.db.entity.XhyMemberOffer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L528-L533`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getMemberPageFields(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2861-L2900`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`
- `[L4 service]` `com.shy.db.service.impl.XhyNoServiceImpl#allocateIncrFragments(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L382-L431`（条件：`L346 if (noBo.isAtomicAllocate())`）
- `[L4 component]` `com.shy.db.noRuleStrategy.impl.ConstantTagRule#genPartNo(com.shy.db.bo.XhyNoGenerateBo,com.shy.db.entity.XhyNoRule)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/impl/ConstantTagRule.java#L29-L40`
- `[L4 component]` `com.shy.db.noRuleStrategy.NoRuleFactory#getByType(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/NoRuleFactory.java#L36-L41`
- `[L4 service]` `com.shy.db.service.impl.XhyNoServiceImpl#updateNoRuleCurValue(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L433-L449`（条件：`L355 if (noBo.isUpdateIncr())`）
- `[L5 service]` `com.shy.db.service.impl.OfferNoGenerateServiceImpl#overwriteBranchAndJob(java.util.List,com.shy.db.entity.XhyMemberOffer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L564-L570`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`（条件：`L2870 if (memberType == null || memberType == 0)`）

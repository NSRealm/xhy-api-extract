# `POST /admin/skillExam/examiner/import` — 导入考评员（Excel，按手机号匹配系统用户）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b2adfaec44e79e6e` |
| 声明路径模板 | `/admin/skillExam/examiner/import` |
| 解析后路径 | `/admin/skillExam/examiner/import` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSkillExamController#examinerImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L145-L151` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：38） |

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
| `queryOrForm` | `examId` | `java.lang.Long` | 是 | - |  |
| `multipart` | `file` | `org.springframework.web.multipart.MultipartFile` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端导入技能考评员：上传 Excel（姓名、手机号两列），按手机号匹配本协会系统用户后写入批次考评员名单。接口要求 admin 主体（Bearer 令牌 + 管理端主体校验 + 请求签名校验 + @RequestShId 注入租户），先校验批次与报名配置（xhy_skill_exam、xhy_sign_up_info），再解析 Excel、文件内去重、匹配用户、剔除已在名单者，最后在短事务内批量向 xhy_skill_examiner 插入考评员并返回成功/失败统计。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AssertUtils.error(examId == null) 与 AssertUtils.error(file == null \|\| file.isEmpty()) 校验必填参数，缺失时分别抛「请先保存批次信息！」/「请上传文件！」 | examId, file | 校验通过则继续；失败抛 ValidateException，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628-L629` |
| 2 | 无条件（前置校验通过后执行） | 调用 getExamDetail(examId, shId)：skillExamMapper.selectByExampleLimitOne(example) 查 xhy_skill_exam（id+shId+deleted=false），再经 signUpInfoService 查 xhy_sign_up_info 报名配置（type=技能认证） | xhy_skill_exam, xhy_sign_up_info | 批次缺失抛「未找到考试批次！」；报名配置缺失抛 ValidateException（参数错误-223）或「未找到报名配置！」，均为 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L171-L181`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81-L83` |
| 3 | 无条件（前置校验通过后执行） | 调用 readExaminerImportRows(file)，用 EasyExcel 读取（表头第 1 行、autoTrim）解析首个 sheet，监听器按行数上限实时判断并提前中断 | MultipartFile file, SkillExamExaminerImportListener | 行数超限抛 447「单次导入数据建议不超过 N 条」；非超限的解析异常原样抛出 ExcelAnalysisException | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L706-L724` |
| 4 | 无条件（前置校验通过后执行） | AssertUtils.error(CollUtil.isEmpty(rows)) 校验解析结果；第一轮遍历 rows，空白姓名/手机号计入 emptyNames、文件内手机号重复计入 duplicateNames、其余放入 nameByMobile | rows, nameByMobile | 无有效数据抛 447「未解析到有效数据！」；否则得到去重后的待匹配手机号集合与四类失败名单 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633-L654` |
| 5 | 无条件（前置校验通过后执行） | 第二轮调用 userService.getByMobiles(shId, mobiles)（下游 userQueryService.getByMobiles 按手机号批量查用户），比对 user.getShId() 与 shId | mobiles, importUserIdByMobile | 匹配用户写入 importUserIdByMobile；未匹配者计入 notFoundNames 仅统计失败，不阻断导入 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L656-L668`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L121-L125` |
| 6 | 仅在 L671 if (!importUserIdByMobile.isEmpty()) 成立时触发 | 调用 selectExaminerUserIds(shId, examId, userIds)，skillExaminerMapper.selectByExample(existExample) 查 xhy_skill_examiner 本批次已有考评员并逐一剔除 | xhy_skill_examiner, existUserIds | 已是该批次考评员的用户计入 existsNames 并从待插入列表移除 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L671-L682`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L590-L601` |
| 7 | 无条件（前置校验通过后执行） | transactionTemplate.execute 调用 insertExaminers：事务内先再次 selectExaminerUserIds 查 xhy_skill_examiner，再对每个新用户执行 skillExaminerMapper.insertSelective(examiner) 写入（生成 id、sort_order 递增） | xhy_skill_examiner, insertExaminers | 返回实际 insertedCount（null 按 0 计）；落库异常回滚该短事务 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L684-L687`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L556-L588` |
| 8 | 无条件（前置校验通过后执行） | 组装返回 Map：successCount、failCount（姓名/手机号为空 + 文件内重复 + 不在系统 + 已是考评员四类之和）、failReasons（按原因顿号拼接姓名） | successCount, failCount, failReasons | 经 ResponseUtil.ok 返回 HTTP 200、业务码 0 的 JSON | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L689-L698`, `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L145-L151` |

### 5.2 副作用汇总

- **db_write** `xhy_skill_examiner`：skillExaminerMapper.insertSelective(examiner) 逐条写入考评员行（id、shId、examId、userId、sortOrder、deleted=false、createTime/updateTime），仅写入事务内且已排除本批次已存在用户（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L582`）
- **transaction** `SkillExamServiceImpl.importExaminers 落库段短事务`：transactionTemplate.execute 包裹 insertExaminers，事务内只做 xhy_skill_examiner 的读写，不持有外部 IO；事务外完成 Excel 解析与用户/已存在名单查询（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L684-L687`）

### 5.3 边界条件与异常分支

- 请求未携带 examId 或 examId 为空 → 返回 HTTP 200、业务码 447，提示「请先保存批次信息！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628`）
- 未上传 file 或文件内容为空 → 返回 HTTP 200、业务码 447，提示「请上传文件！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L629`）
- 未传 examId 请求参数（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- examId 参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 考试批次不存在或不属于当前租户 → 返回 HTTP 200、业务码 447，提示「未找到考试批次！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L176`）
- 该批次未配置技能认证报名信息 → 返回 HTTP 200、业务码 447（ValidateException「参数错误-223」或「未找到报名配置！」）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81-L83`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L178`）
- Excel 无有效数据行，或解析行数超过单次导入上限 → 返回 HTTP 200、业务码 447（「未解析到有效数据！」或「单次导入数据建议不超过 N 条」）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L721-L722`）
- Excel 解析异常且非行数超限，或写入前 SequenceUtils.getLongSequence 检测到时钟回拨 → 异常向上抛出，返回 HTTP 200（无 447 业务码，由全局异常处理兜底）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L714-L718`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- EXAMINER_IMPORT_MAX_ROWS 的具体上限值未在 digest 中给出，仅知超限即中断解析。
- userService.getByMobiles 下游分批查询实现被截断，手机号是否做归一化/去空格无法完全确认。
- EasyExcel 仅按首个 sheet 且表头第 1 行解析，其余 sheet 与列映射行为无法静态确认。
- transactionTemplate 的传播行为与回滚异常类型依赖外部配置，digest 未给出。
- failCount 为四类失败人数直接相加，跨类别同名是否去重未在代码中体现。
- SequenceUtils 生成 id 依赖 appId/机器位等外部配置，具体取值未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_skill_exam` | 无条件 | `skillExamMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L175` |
| `read` (SELECT) | `xhy_skill_examiner` | L671 if (!importUserIdByMobile.isEmpty()) | `skillExaminerMapper.selectByExample(existExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L597` |
| `write` (DML) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.insertSelective(examiner)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L582` |
| `read` (SELECT) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2706` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_point_relation` | L90 if (type == SignUpTypeEnum.TRAINING.getType()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `zp_cert` | L102 if (signUpInfo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(examId == null,"请先保存批次信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(file == null \|\| file.isEmpty(),"请上传文件！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L629` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(rows),"未解析到有效数据！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exam == null,"未找到考试批次！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L176` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L178` |
| `com.alibaba.excel.exception.ExcelAnalysisException` | `-` | L716 if (!listener.isOverLimit()) | `e` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(listener.isOverLimit(),"单次导入数据建议不超过 " + EXAMINER_IMPORT_MAX_ROWS + " 条")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L721` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/38 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSkillExamController#examinerImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L145-L151`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#importExaminers(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L623-L700`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getExamDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L171-L181`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#readExaminerImportRows(org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L702-L724`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getByMobiles(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L133-L136`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#selectExaminerUserIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L590-L601`（条件：`L671 if (!importUserIdByMobile.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#insertExaminers(java.lang.Integer,java.lang.Long,java.util.List,int)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L556-L588`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#nextExaminerSortOrder(java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2699-L2711`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#addExaminerFailReason(java.util.List,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L726-L734`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByMobiles(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L121-L125`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getActivityType()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getAuditStatus()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L90 if (type == SignUpTypeEnum.TRAINING.getType())`）
- `[L4 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getListByMobiles(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L127-L137`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#toBo(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L6 other]` `com.shy.db.spi.activity.ActivitySignUpBo#attendSubjectType(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L6 other]` `com.shy.db.spi.activity.ActivitySignUpBo#activityEndTime(java.util.Date)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）

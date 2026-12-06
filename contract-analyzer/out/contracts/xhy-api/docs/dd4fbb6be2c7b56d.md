# `GET /mms/skillExam/paper/pages` — 考卷试题（大题页+字段）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dd4fbb6be2c7b56d` |
| 声明路径模板 | `/mms/skillExam/paper/pages` |
| 解析后路径 | `/mms/skillExam/paper/pages` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSkillExamController#paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L73-L83` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：32） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `paperId` | `java.lang.Long` | 是 | - |  |
| `query` | `signUserId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `403` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 403
    },
    "errmsg": {
      "const": "无考评权限"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_skill_exam_paper` | 无条件 | `skillExamPaperMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L390` |
| `read` (SELECT) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L756` |
| `read` (SELECT) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L745` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_skill_exam_score` | L1399 if (CollUtil.isNotEmpty(pages)) | `skillExamScoreMapper.selectByExample(scoreExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1498` |
| `read` (SELECT) | `xhy_skill_exam_user` | 无条件 | `skillExamUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2529` |
| `write` (DML) | `xhy_skill_exam_user` | 无条件 | `skillExamUserMapper.insertSelective(examUser)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_form_answer` | L1399 if (CollUtil.isNotEmpty(pages)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_form_field` | L1399 if (CollUtil.isNotEmpty(pages)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L1399 if (CollUtil.isNotEmpty(pages)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_global_form_config` | L1399 if (CollUtil.isNotEmpty(pages)) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paper.getFormId() == null,"考卷未配置打分表单！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paper == null,"未找到考卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1352` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpUser == null \|\| !Objects.equals(signUpUser.getShId(),shId),"考生报名记录不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1355` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1350`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSkillExamController#paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L73-L83`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isPaperExaminer(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L759-L766`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getPaperPagesForScore(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1390-L1422`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getPaperDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L386-L393`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isExamExaminer(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L748-L757`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isExaminer(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L736-L746`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getOrCreateExamUser(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1349-L1358`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#loadPageFieldsWithLock(java.lang.Integer,com.shy.db.entity.XhySkillExamPaper,com.shy.db.entity.XhySkillExamUser,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1483-L1509`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.SkillExamServiceImpl#createExamUserIfAbsent(java.lang.Integer,java.lang.Long,com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2522-L2547`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2767`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 service]` `com.shy.db.service.impl.SkillExamServiceImpl#resolveAdmissionNo(java.lang.Integer,com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2446-L2452`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFieldStream(java.util.Map,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2788-L2802`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#ansToFieldList(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2782-L2786`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageAnswers(java.util.Map,java.util.Map.Entry)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2769-L2773`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L5 service]` `com.shy.db.service.impl.SkillExamServiceImpl#resolveAdmissionNo(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2454-L2472`

# `POST /mms/questionnaire/importAnswer` — 导入答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8be0b613ffbceb98` |
| 声明路径模板 | `/mms/questionnaire/importAnswer` |
| 解析后路径 | `/mms/questionnaire/importAnswer` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsQuestionnaireController#importAnswer(org.springframework.web.multipart.MultipartFile,java.lang.Long,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L90-L96` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：89） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `multipart` | `file` | `org.springframework.web.multipart.MultipartFile` | 是 | - |  |
| `queryOrForm` | `userId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `memberId` | `java.lang.Long` | 否 | `0` |  |
| `queryOrForm` | `questionnaireId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（12 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：MMS 端问卷答案文件导入接口（POST /mms/questionnaire/importAnswer），Bearer 令牌认证并受请求签名、请求体缓存与慢 SQL 横切约束。先 Redis 防重锁、校验问卷权限与有效期，用 EasyExcel 解析上传文件；覆盖场景软删旧提交记录与旧答案，再批量写提交记录并同步参与记录与积分。写库涉及 zp_questionnaire_commit_record、xhy_form_answer、xhy_user_attend、xhy_point，事务内执行，无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 redisUtil.tryLock(lockKey, 10*60*1000) 以 FILE_IMPORT_LOCK+userId 为键加分布式锁，失败即抛 ValidateException。 | redis | 占锁成功后进入导入主流程；重复提交返回业务码 447『系统处理中，请勿重复提交！』。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L919`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643` |
| 2 | 无条件（前置校验通过后执行） | 调用 questionnaireMapper.selectByPrimaryKey(questionnaireId) 读取 zp_questionnaire，并校验 partakeRole、数据上报指定人员、问卷有效期与发布状态。 | zp_questionnaire | 校验通过后继续；问卷不存在、无提交权限或表单已过期返回业务码 447。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L923`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042` |
| 3 | 无条件（前置校验通过后执行） | 调用 formService.importAnswerByFile 使用 EasyExcel 解析 file.getInputStream()，得到 XhyFormAnswer 列表，为空则抛 BizException。 | xhy_form_answer | 得到待入库的表单答案列表；无数据抛『未检测到数据』。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2550-L2557` |
| 4 | 仅在 L945 if (userId != null && userId > 0) 成立时触发 | 调用 getRecordByUserId 内部执行 commitRecordMapper.selectByExampleLimitOne(example) 查询旧提交记录，不允许修改时抛 447。 | zp_questionnaire_commit_record | 得到旧记录 exist；命中且 isAllowModify=false 时返回 447『该问卷不允许修改已提交记录』。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1673`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399` |
| 5 | 仅在 L1638 if (!records.isEmpty()) 成立时触发 | 调用 deleteRecordsAndAnswers 将旧记录置 deleted=true 后执行 commitRecordMapper.batchUpdateSelective(records) 软删 zp_questionnaire_commit_record。 | zp_questionnaire_commit_record | 旧提交记录被逻辑删除，为本次导入让位。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1644`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1626-L1652` |
| 6 | 仅在 L1638 if (!records.isEmpty()) 成立时触发 | 调用 formService.deleteAnswerByRecordIds，内部执行 answerMapper.batchUpdateSelective(answerList) 软删 xhy_form_answer 旧答案。 | xhy_form_answer | 旧答案按 recordIds 逻辑删除；异常仅记日志不阻断主流程。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1476` |
| 7 | 无条件（前置校验通过后执行） | 对每条导入答案调用 checkUniqueField，经 fieldMapper.selectByExample 与 getByConditions 查询唯一字段是否重复，重复则抛 447。 | xhy_form_field, xhy_form_answer | 唯一字段无冲突才继续；重复返回 447『您已提交，请勿重复提交』。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445` |
| 8 | 无条件（前置校验通过后执行） | 按 recordId 分组构造记录后执行 commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList) 写入 zp_questionnaire_commit_record。 | zp_questionnaire_commit_record | 为每个导入记录新增提交记录，作为参与与积分发放依据。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L971`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L915-L978` |
| 9 | 仅在 L163 if (existing != null) 成立时触发 | 调用 userAttendMapper.updateByPrimaryKeySelective(existing) 更新 xhy_user_attend 已存在的参与记录。 | xhy_user_attend | 已有参与记录被更新，避免重复插入。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L144-L149` |
| 10 | 仅在 L988 if (typeEnum != null) 成立时触发 | 调用 userAttendMapper.insertSelective(attend) 新增 xhy_user_attend 参与记录。 | xhy_user_attend | 无既有参与记录时新增一条，支撑『我的参与』展示。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183` |
| 11 | 仅在 L104 if (score != 0) 成立时触发 | 调用 pointMapper.insertSelective(record) 写入 xhy_point 积分记录，失败抛 ValidateException『添加积分失败』。 | xhy_point | 问卷/信息收集积分入账；积分为 0 或非积分问卷时跳过。 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110` |

### 5.2 副作用汇总

- **db_write** `zp_questionnaire_commit_record`：commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys 批量新增提交记录；commitRecordMapper.batchUpdateSelective 软删旧提交记录（branch L1638）（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L971`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1644`）
- **db_write** `xhy_form_answer`：删除旧答案时 answerMapper.batchUpdateSelective(answerList) 逻辑删除 xhy_form_answer（branch L1638）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1476`）
- **db_write** `xhy_user_attend`：userAttendMapper.updateByPrimaryKeySelective(existing) 更新（branch L163）/ userAttendMapper.insertSelective(attend) 新增（branch L988）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183`）
- **db_write** `xhy_point`：pointMapper.insertSelective(record) 写入积分记录（branch L104 if (score != 0)）（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106`）
- **transaction** `QuestionnaireServiceImpl.importAnswer`：@Transactional(rollbackFor=Exception.class) 覆盖问卷查询、覆盖删除、提交记录写入与参与/积分同步（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L916`）
- **redis** `FILE_IMPORT_LOCK+userId`：redisUtil.tryLock(lockKey, 10*60*1000) 加锁，finally 中 redisUtil.del(lockKey) 释放（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L919`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L976`）
- **other** `UserPointAutoGrantServiceImpl.addUserPoint`：@Async + @DataSource(WRITE) 异步发放问卷积分（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75`）

### 5.3 边界条件与异常分支

- 缺少必填参数 file/userId/questionnaireId，或多部分请求解析失败 → 返回 HTTP 200、业务码 443（缺少必填请求参数）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 参数类型转换失败（如 questionnaireId、memberId 非数值） → 返回 HTTP 200、业务码 445，提示参数类型转换或校验失败。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 同一 userId 的导入锁未释放，redisUtil.tryLock 返回 false（branch L919） → 返回 HTTP 200、业务码 447，提示『系统处理中，请勿重复提交！』。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L920`）
- questionnaireMapper.selectByPrimaryKey 查不到问卷（branch L924） → 返回 HTTP 200、业务码 447，提示『未找到记录!』。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L926`）
- partakeRole==1 且 memberId 为 0（branch L928）；或数据上报问卷未指定当前用户（branch L1037） → 返回 HTTP 200、业务码 447，提示『无提交权限』或『您没有权限提交，请联系秘书处！』。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L929`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1039`）
- 问卷已过期或未发布（branch L935） → 返回 HTTP 200、业务码 447，提示『表单已过期，无法提交』。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L937`）
- 覆盖场景下已存在提交记录且问卷不允许修改（branch L947），或唯一字段命中已有答案（branch L957） → 返回 HTTP 200、业务码 447，提示『该问卷不允许修改已提交记录』或『您已提交，请勿重复提交』。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L948`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L957`）
- 积分写入失败（branch L109）或积分规则缺失（branch L161） → 返回 HTTP 200、业务码 447，提示『添加积分失败』或『规则不存在』。（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164`）

### 5.4 静态不可判定 / 待核实项

- EasyExcel FormAnswerImportListener 的列映射与逐行校验未在 digest 中展示。
- deleteRecordsAndAnswers 捕获异常仅记日志，覆盖删除失败的最终影响未静态确定。
- @Async 异步发放积分与导入事务的边界未展开确认，异步失败可能不影响主流程。
- BizException『未检测到数据』对应的业务码 digest 未给出，仅知状态 200。
- 积分规则判重与 ignoreException 开关的实现细节未在 digest 展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByPrimaryKey(questionnaireId)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L923` |
| `write` (DML) | `zp_questionnaire_commit_record` | 无条件 | `commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L971` |
| `read` (SELECT) | `zp_questionnaire_commit_record` | L945 if (userId != null && userId > 0) | `commitRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1673` |
| `write` (DML) | `zp_questionnaire_commit_record` | L1638 if (!records.isEmpty()) | `commitRecordMapper.batchUpdateSelective(records)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1644` |
| `read` (SELECT) | `xhy_questionnaire_user` | L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) | `questionnaireUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2276` |
| `read` (SELECT) | `zp_questionnaire_commit_record` | L943 if (isCoverEnabled(questionnaire)) | `commitRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1666` |
| `write` (DML) | `xhy_form_answer` | L1638 if (!records.isEmpty()) | `answerMapper.batchUpdateSelective(answerList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1476` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L1638 if (!records.isEmpty()) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `write` (DML) | `xhy_user_attend` | L163 if (existing != null) | `userAttendMapper.updateByPrimaryKeySelective(existing)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168` |
| `write` (DML) | `xhy_user_attend` | L988 if (typeEnum != null) | `userAttendMapper.insertSelective(attend)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_global_form_config` | L1638 if (!records.isEmpty()) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_point_rule_new` | L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | `pointRuleMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237` |
| `read` (SELECT) | `xhy_user_attend` | L161 if (mergeIfExisting) | `userAttendMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L137` |
| `read` (SELECT) | `xhy_member` | L988 if (typeEnum != null) | `xhyMemberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65` |
| `read` (SELECT) | `xhy_point_relation` | L35 if (!pointEnum.isDefault()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_global_score_config` | L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | `scoreConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347` |
| `read` (SELECT) | `xhy_user` | L49 if (member == null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member` | L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `write` (DML) | `xhy_point` | L104 if (score != 0) | `pointMapper.insertSelective(record)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_form_field` | L1275 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `zp_login` | L988 if (typeEnum != null) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `xhy_member_user` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `zp_expert_info` | L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90` |
| `read` (SELECT) | `xhy_point_rule_new` | L161 if (record.getRuleId() != null) | `pointRuleMapper.selectByPrimaryKey(record.getRuleId())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162` |
| `read` (SELECT) | `xhy_member` | L97 if (memberId == 0) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_member_offer` | L988 if (typeEnum != null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_company` | L296 if (companyIds.isEmpty()) | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281` |
| `read` (SELECT) | `zp_chamber_branch` | L988 if (typeEnum != null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L988 if (typeEnum != null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L919 if (!redisUtil.tryLock(lockKey,10 * 60 * 1000)) | `new ValidateException("系统处理中，请勿重复提交！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L920` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L924 if (questionnaire == null) | `new ValidateException("未找到记录!")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L926` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L928 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) | `AssertUtils.error(memberId == 0,"无提交权限")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L929` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L935 if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) \|\| !isAdminOpt ...) | `new ValidateException("表单已过期，无法提交")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L937` |
| `com.shy.common.exception.BizException` | `-` | L940 if (formAnswers.isEmpty()) | `new BizException("未检测到数据")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L941` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L947 if (exist != null) | `AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L948` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L957` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1037 if (CollUtil.isNotEmpty(questionnaireUsers)) | `AssertUtils.error(CollUtil.isEmpty(list),"您没有权限提交，请联系秘书处！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1039` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L109 if (!ignoreException) | `new ValidateException("添加积分失败")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(rule == null \|\| !Objects.equals(rule.getShId(),record.getShId()),"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(ruleTypeEnum == null,"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L289 if (member == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L916`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74`), `@DataSource` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97`)
- **事件 / Redis / MQ 交互**：`tryLock` (`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L919`); `del` (`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L976`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/89 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsQuestionnaireController#importAnswer(org.springframework.web.multipart.MultipartFile,java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L90-L96`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#importAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,org.springframework.web.multipart.MultipartFile,boolean)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L915-L978`
- `[L2 other]` `com.shy.common.util.RedisUtil#tryLock(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#checkCommitUser(java.lang.Long,com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#importAnswerByFile(java.lang.Integer,java.lang.Long,java.io.InputStream,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2550-L2557`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#isCoverEnabled(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L383-L391`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1669-L1674`（条件：`L945 if (userId != null && userId > 0)`）
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#isAllowModify(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399`（条件：`L947 if (exist != null)`）
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#deleteRecordsAndAnswers(java.lang.Long,com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1626-L1652`（条件：`L943 if (isCoverEnabled(questionnaire))`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#addAttendAndPoint(java.lang.Long,java.lang.Long,com.shy.db.entity.TkQuestionnaire,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L980-L997`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getQuestionnaireUsers(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2267-L2277`（条件：`L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType())`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getRecords(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1654-L1667`（条件：`L943 if (isCoverEnabled(questionnaire))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#deleteAnswerByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1462-L1478`（条件：`L1638 if (!records.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getCheckUniqueFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352`（条件：`L4436 if (CollUtil.isNotEmpty(conditions))`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#addAttendAfterCommit(java.lang.Long,com.shy.db.entity.TkQuestionnaire,boolean)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L999-L1023`（条件：`L988 if (typeEnum != null)`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#addPointQuestionnaire(java.lang.Integer,com.shy.db.entity.TkQuestionnaire,java.lang.Long,java.lang.Long,java.lang.Integer,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1232-L1240`（条件：`L992 if (questionnaire.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L1638 if (!records.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#recoverOptionCounter(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1280`（条件：`L1638 if (!records.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#setStaticFieldId(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370`（条件：`L4436 if (CollUtil.isNotEmpty(conditions))`）
- `[L4 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#upsertParticipationAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L144-L149`（条件：`L988 if (typeEnum != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserPointAutoGrantServiceImpl#addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L67-L71`（条件：`L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0)`）

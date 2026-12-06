# `GET /mina/wx/questionExercise/recordInfo` — 刷题记录详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dcc72a0ef8b6ae90` |
| 声明路径模板 | `/${minaCp.name}/wx/questionExercise/recordInfo` |
| 解析后路径 | `/mina/wx/questionExercise/recordInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxQuestionExerciseController#recordInfo(java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionExerciseController.java#L44-L49` |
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
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `exerciseId` | `java.lang.Long` | 是 | - |  |
| `query` | `paperId` | `java.lang.Long` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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
    "data": {}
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：刷题记录详情接口，会员端 /mina/** 匿名准入兼容 Bearer 令牌与开发环境内网免登；服务方法标注 @DataSource(WRITE) 走写库数据源。流程为读取练习并校验、按试卷或题库来源解析题目 ID、查询本人未结束记录（缺失时新建 xhy_exercise_record）、查询已答对/答错/未答题目 ID 后组装返回。仅 xhy_exercise_record 一处插入写库，无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入后执行） | 接收 GET 请求，调用 exerciseMapper.selectByPrimaryKey(exerciseId) 读取练习配置 | xhy_exercise | 练习不存在时抛 447“未找到练习！”，存在则继续 | `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionExerciseController.java#L44-L49`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 仅在 L368 if (isPaperSource(exercise)) 成立时触发 | 试卷来源 resolveExercisePaperId：未传 paperId 且配置多张卷时报错，再经 examPaperService.getById → examPaperMapper.selectByPrimaryKey(paperId) 校验试卷存在且属本协会 | zp_exam_paper | 校验通过返回 selected paperId，否则抛对应 447 业务异常 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L336-L348`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L88-L98` |
| 3 | 仅在 L368 if (isPaperSource(exercise)) 成立时触发 | 按卷取题：examPaperMapper.selectByExample(example) 过滤有效试卷（getByIds），examPaperQuestionMapper.selectByExample(example) 按 sortOrder/id 排序后按卷顺序取题目 ID | zp_exam_paper, zp_exam_paper_question | 返回选中试卷的题目 ID 列表，为空时 resolveQuestionIds 返回 null | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L424-L452`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L100-L114` |
| 4 | 仅在 L368 if (isPaperSource(exercise)) 不成立（题库来源）时触发 | 题库来源：questionsMapper.selectByExample(example) 按 questionnaireIds+deleted=false 查询题目并按 id 排序，返回题目 ID | zp_questionnaire_questions | questionnaireIds 为空返回 null，否则返回题目 ID 列表 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L373-L379`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2114-L2122` |
| 5 | 无条件（前置校验通过后执行） | 查询未结束记录：recordMapper.selectByExampleLimitOne(example)（userId+exerciseId+deleted=0+finishTime is null，create_time desc） | xhy_exercise_record | 返回最新一条未结束记录，可能为 null | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L125-L132` |
| 6 | 仅在 L142 if (record == null) 成立时触发 | startExercise 再次 exerciseMapper.selectByPrimaryKey(exerciseId) 读取练习，校验 openOn 及试卷/题库是否已配置 | xhy_exercise | 未开放或未配置试卷/题库时抛 447（暂不支持练习/请先配置练习试卷/未配置刷题题库） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L186-L199` |
| 7 | 仅在 L142 if (record == null) 成立时触发 | SequenceUtils.getLongSequence() 生成主键并 recordMapper.insertSelective(record) 写入 xhy_exercise_record（exerciseId/userId/shId/createTime） | xhy_exercise_record | 新增一条未结束的刷题记录并返回 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L201-L208` |
| 8 | 无条件（前置校验通过后执行） | getMyExerciseQuestionIds 三次调用 questionExerciseMapper.selectByExample(example) 分别取 correct=true/false/null 的题目 ID | xhy_question_exercise | 得到已答对/答错/未答题目 ID 列表（空集合返回 null） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L147-L149`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L275-L289` |
| 9 | 无条件（前置校验通过后执行） | 组装 allQuestionIds、trueQuestionIds、falseQuestionIds、unKnowQuestIds、record 后 ResponseUtil.ok 返回 | 响应 Map | HTTP 200、业务码 0，返回题目 ID 集合与记录对象 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L151-L158`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_exercise_record`：recordMapper.insertSelective(record) 新增一条未结束刷题记录（主键 SequenceUtils.getLongSequence()），仅在 L142 if (record == null) 分支执行（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L207`）
- **transaction** `@DataSource(DataSourceType.WRITE)`：recordInfo 方法标注 @DataSource(DataSourceType.WRITE)，整个读写过程路由到写库数据源（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L135`）

### 5.3 边界条件与异常分支

- exerciseId 查不到练习（exercise == null） → 返回 HTTP 200、业务码 447，message“未找到练习！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L137-L138`）
- L142 if (record == null) 进入 startExercise 后再次查到未结束记录 → 返回 HTTP 200、业务码 447，message“有未结束的记录，请先结束后开启新的练习！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L188-L189`）
- L191 if (!exercise.getOpenOn()) 成立 → 返回 HTTP 200、业务码 447，message“暂不支持练习！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L191-L192`）
- 试卷来源且 L195 if (StringUtils.isBlank(exercise.getPaperIds())) 成立 → 返回 HTTP 200、业务码 447，message“请先配置练习试卷！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L194-L196`）
- 题库来源且 L198 if (StringUtils.isBlank(exercise.getQuestionnaireIds())) 成立 → 返回 HTTP 200、业务码 447，message“未配置刷题题库！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L198-L199`）
- L341 if (selected == null || selected <= 0) 成立且去重后配置试卷数 != 1 → 返回 HTTP 200、业务码 447，message“请选择练习试卷！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L341-L343`）
- 传入 paperId 不在练习配置的 paperIds 中 → 返回 HTTP 200、业务码 447，message“所选试卷不属于本次练习！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L345`）
- 所选 paperId 对应试卷不存在、已删除或不属于该 shId → 返回 HTTP 200、业务码 447，message“试卷不存在或已删除，请联系秘书处！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L346`）

### 5.4 静态不可判定 / 待核实项

- @DataSource(WRITE) 的具体数据源路由实现与库实例未在 digest 中展开。
- SequenceUtils 依赖系统时钟生成主键，L102 时钟回拨时抛 RuntimeException。
- getByIds 的 IN 查询分片大小取 CallerStackUtil.DEFAULT_BATCH_SIZE，未展开具体数值。
- 已答题目 ID 依赖历史 xhy_question_exercise 数据，未校验 shId 与登录用户归属一致性。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_exercise` | 无条件 | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L137` |
| `read` (SELECT) | `xhy_exercise_record` | 无条件 | `recordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_exercise` | L142 if (record == null) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L190` |
| `write` (DML) | `xhy_exercise_record` | L142 if (record == null) | `recordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L207` |
| `read` (SELECT) | `xhy_question_exercise` | 无条件 | `questionExerciseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L287` |
| `read` (SELECT) | `zp_exam_paper_question` | L368 if (isPaperSource(exercise)) | `examPaperQuestionMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L439` |
| `read` (SELECT) | `zp_questionnaire_questions` | 无条件 | `questionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2120` |
| `read` (SELECT) | `zp_exam_paper` | L368 if (isPaperSource(exercise)) | `examPaperMapper.selectByPrimaryKey(paperId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L93` |
| `read` (SELECT) | `zp_exam_paper` | L368 if (isPaperSource(exercise)) | `examPaperMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exercise == null,"未找到练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L138` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L142 if (record == null) | `AssertUtils.error(unfinished != null,"有未结束的记录，请先结束后开启新的练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L191 if (!exercise.getOpenOn()) | `new ValidateException("暂不支持练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L192` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L195 if (StringUtils.isBlank(exercise.getPaperIds())) | `new ValidateException("请先配置练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L196` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L198 if (StringUtils.isBlank(exercise.getQuestionnaireIds())) | `new ValidateException("未配置刷题题库！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(CollUtil.isEmpty(configured),"请先配置练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L338` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L341 if (selected == null \|\| selected <= 0) | `AssertUtils.error(distinctIds.size() != 1,"请选择练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(!distinctIds.contains(selected),"所选试卷不属于本次练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L345` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(examPaperService.getById(selected,exercise.getShId()) == null,"试卷不存在或已删除，请联系秘书处！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L346` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L135`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxQuestionExerciseController#recordInfo(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionExerciseController.java#L44-L49`
- `[L1 service]` `com.shy.db.service.impl.ExerciseServiceImpl#recordInfo(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L134-L159`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#resolveQuestionIds(com.shy.db.entity.XhyExercise,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L364-L379`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#unfinishRecord(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L125-L132`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#startExercise(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L186-L209`（条件：`L142 if (record == null)`）
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getMyExerciseQuestionIds(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L275-L289`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getMyExerciseQuestionIds(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L275-L289`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#isPaperSource(com.shy.db.entity.XhyExercise)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L332-L334`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#resolveExercisePaperId(com.shy.db.entity.XhyExercise,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L336-L348`（条件：`L368 if (isPaperSource(exercise))`）
- `[L3 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#listQuestionIdsInPaperOrder(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L424-L452`（条件：`L368 if (isPaperSource(exercise))`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#findQuestionIdByQuestionnaireIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2114-L2122`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L142 if (record == null)`）
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#parsePaperIds(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326`（条件：`L368 if (isPaperSource(exercise))`）
- `[L4 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#getById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L88-L98`（条件：`L368 if (isPaperSource(exercise))`）
- `[L4 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#getByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L100-L114`（条件：`L368 if (isPaperSource(exercise))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L142 if (record == null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）

# `POST /server/election/project/commit` — commit

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4cda6eb6efaab9f8` |
| 声明路径模板 | `/server/election/project/commit` |
| 解析后路径 | `/server/election/project/commit` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProjectElectionServer#commit(com.shy.common.dto.ProjectElectionCommitRequest)` |
| 声明返回类型 | `java.lang.Boolean` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L39-L43` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |
| 内部 Feign 调用方 | `ProjectElectionClient.commit(com.shy.common.dto.ProjectElectionCommitRequest)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `request` | `com.shy.common.dto.ProjectElectionCommitRequest` | 是 | - |  |

#### 请求对象展开：`request` (`com.shy.common.dto.ProjectElectionCommitRequest`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `executorId` | `java.lang.Long` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `answers` | `java.util.List<com.shy.common.dto.ProjectElectionAnswerDto>` | 否 | - |  |
| `answers[].subjectId` | `java.lang.Long` | 否 | - |  |
| `answers[].optionId` | `java.lang.Long` | 否 | - |  |
| `answers[].subjectName` | `java.lang.String` | 否 | - | 待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name） |
| `answers[].optionName` | `java.lang.String` | 否 | - | 选票分类名称（选票明细展示用，取 xhy_election_options.name） |
| `handSignUrl` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（16 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "boolean",
    "null"
  ]
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：接口 POST /server/election/project/commit 接收 ProjectElectionCommitRequest 请求体，位于安全链白名单（SecurityConfig L197-L200 跳过认证），在 commitProjectElection 的 @Transactional(rollbackFor=Exception.class) 内完成投票提交。依次校验请求参数、执行人身份、任务类型、项目选举、时间窗与手签、投票权限与重复提交、选票一致性，再写入 xhy_election_commit_record、批量写入 xhy_election_answer，并调用 completeUserExecutor 更新 xhy_task_executor 完成状态；校验失败统一 HTTP 200、业务码 447。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（接口入口，安全链白名单放行） | 接收 @RequestBody ProjectElectionCommitRequest 并调用 electionService.commitProjectElection(request)，成功后控制器返回 Boolean.TRUE；方法标注 @Transactional(rollbackFor=Exception.class) | ProjectElectionServer#commit, ElectionServiceImpl#commitProjectElection | 进入事务方法；请求体解析失败或参数错误时由 GlobeExceptionHandler 统一返回 JSON 错误 | `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L39-L43`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L764` |
| 2 | 无条件（进入 service 方法后执行） | AssertUtils.error 校验 request、shId、executorId、userId 均非空，任一为空即抛业务异常 | ProjectElectionCommitRequest | 失败返回 HTTP 200、业务码 447，文案“参数错误” | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L766` |
| 3 | 无条件（参数非空校验通过后执行） | taskService.getExecutorById 调用 executionMapper.selectByPrimaryKey(executorId) 读取 xhy_task_executor，并校验 executor 非空、shId 一致、subjectId=userId、subjectType=3 | xhy_task_executor | 失败抛 ValidateException（HTTP 200、业务码 447，文案“任务不存在或无提交权限”） | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L742`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L769` |
| 4 | 无条件（执行人校验通过后执行） | taskService.taskDetail 调用 taskMapper.selectByPrimaryKey(id) 读取 xhy_task，并用 isProjectElectionTask 校验 shId、linkType=ELECTION_NOTICE、sourceBizType、未逻辑删除 | xhy_task | 非项目差额选举任务抛 447，文案“任务不是项目差额选举” | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L731`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L773` |
| 5 | 无条件（任务校验通过后执行） | getProjectElection 调用 electionMapper.selectByPrimaryKey(electionId) 读取 xhy_election，校验非空、shId 归属、未逻辑删除、sourceBizType 为项目差额选举 | xhy_election | 失败抛 447，文案“项目选举不存在” | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003` |
| 6 | 无条件（选举读取成功后执行） | 依次校验开始时间未到、结束时间已过、handSigned=true 但 handSignUrl 为空三种情形 | XhyElection | 分别抛 HTTP 200、业务码 447，文案“选举还未开始”“选举已结束”“请提交签名图片” | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L776`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L778` |
| 7 | 无条件（时间与签名校验通过后执行） | findByUserId 通过 electionUserMapper.selectByExampleLimitOne 读取 xhy_election_user 判断投票权限；findRecordByUserId 通过 electionCommitRecordMapper.selectByExampleLimitOne 读取 xhy_election_commit_record 判断是否已提交 | xhy_election_user, xhy_election_commit_record | 无选举用户记录抛 447“没有提交权限”，已有提交记录抛 447“您已经提交，请勿重复提交” | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L780`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L782` |
| 8 | 无条件（权限与重复提交校验通过后执行） | 校验 answers 非空、subjectId/optionId 非空且 subjectId 唯一；findOptions 与 findSubjects 分别读 xhy_election_options、xhy_election_subject 校验归属，并按 option.electionNum 校验各选票分类勾选数量 | xhy_election_options, xhy_election_subject, ProjectElectionAnswerDto | 任一不满足抛 447（如“请选择候选项目”“选票分类不属于当前选举”“%s必须选择%s个”） | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L787`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216` |
| 9 | 无条件（全部前置校验通过后执行） | 以 SequenceUtils.getLongSequence 生成 id，装配 shId/electionId/userId/handSignUrl/deleted 后调用 electionCommitRecordMapper.insertSelective(record) 写入 xhy_election_commit_record | xhy_election_commit_record | 投票提交记录落库，作为后续重复提交判断依据 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L816` |
| 10 | 无条件（提交记录落库后执行） | 将选票映射为 XhyElectionAnswer（recordId 指向上一步记录）后调用 electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers) 写入 xhy_election_answer | xhy_election_answer | 选票明细批量落库 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L830` |
| 11 | 无条件（选票落库后执行） | taskService.completeUserExecutor 执行 executionMapper.completeUserExecutor(shId,taskId,executorId,userId) 更新 xhy_task_executor（SQL 关联 xhy_task），updated != 1 抛错；完成后控制器返回 Boolean.TRUE | xhy_task_executor, xhy_task | 执行人完成状态更新，成功返回 HTTP 200、body=true；更新行数非 1 抛 447“任务状态已变化，请刷新后重试” | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893`, `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361` |

### 5.2 副作用汇总

- **db_write** `xhy_election_commit_record`：electionCommitRecordMapper.insertSelective(record)：插入本次投票提交记录（id、shId、electionId、userId、handSignUrl、deleted）（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L816`）
- **db_write** `xhy_election_answer`：electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers)：批量插入选票明细，关联 recordId/electionId/subjectId/optionId（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L830`）
- **db_write** `xhy_task_executor`：executionMapper.completeUserExecutor(shId,taskId,executorId,userId)：更新 xhy_task_executor 完成状态，SQL 同时关联 xhy_task 校验（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893`, `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361`）
- **transaction** `ElectionServiceImpl.commitProjectElection`：@Transactional(rollbackFor=Exception.class)：提交记录、选票明细与执行人完成状态在同一事务内，异常整体回滚（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L764`）

### 5.3 边界条件与异常分支

- request 为 null 或 shId/executorId/userId 任一为空 → HTTP 200、业务码 447，文案“参数错误”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L766`）
- 执行人不存在、不属于该协会/该用户或 subjectType 不为 3 → HTTP 200、业务码 447，文案“任务不存在或无提交权限”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L769`）
- 关联任务不是 ELECTION_NOTICE 的项目差额选举任务或已删除 → HTTP 200、业务码 447，文案“任务不是项目差额选举”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L773`）
- 选举未开始、已结束或需要手签但未提交签名图片 → HTTP 200、业务码 447，文案分别为“选举还未开始”“选举已结束”“请提交签名图片”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L776`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L778`）
- 用户不在 xhy_election_user 投票名单内，或 xhy_election_commit_record 已存在该用户记录 → HTTP 200、业务码 447，文案“没有提交权限”/“您已经提交，请勿重复提交”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L780`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L782`）
- answers 为空、subjectId/optionId 缺失、同一候选人重复选择、选项或候选人不在当前选举，或某选票分类勾选数量与 electionNum 不符 → HTTP 200、业务码 447，文案如“请选择候选项目”“候选项目和选票分类不能为空”“选票分类不属于当前选举”“%s必须选择%s个”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L787`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L804`）
- completeUserExecutor 更新影响行数不为 1（执行人已完成或状态已变化） → HTTP 200、业务码 447，文案“任务状态已变化，请刷新后重试”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L894`）
- 雪花 ID 生成时系统时钟回拨（nowTime < lastStamp） → 抛 RuntimeException“Clock moved backwards.  Refusing to generate id”，提交失败（HTTP 200 错误响应）（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- completeUserExecutor 的 XML 未展开，更新条件（执行状态/任务状态）与命中范围无法静态确认。
- 请求体缺失或 JSON 解析失败时是否映射为 445 未在 digest 的 responses 中给出。
- 重复提交校验为先读后写，未见唯一索引证据，高并发下可能穿透。
- answers 的必填性仅由 service 内断言保证，DTO 未体现 Bean 校验注解。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_election_commit_record` | 无条件 | `electionCommitRecordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L816` |
| `write` (DML) | `xhy_election_answer` | 无条件 | `electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L830` |
| `read` (SELECT) | `xhy_task_executor` | 无条件 | `executionMapper.selectByPrimaryKey(executorId)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L742` |
| `read` (SELECT) | `xhy_task` | 无条件 | `taskMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L731` |
| `read` (SELECT) | `xhy_election` | 无条件 | `electionMapper.selectByPrimaryKey(electionId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002` |
| `read` (SELECT) | `xhy_election_user` | 无条件 | `electionUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_election_commit_record` | 无条件 | `electionCommitRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175` |
| `read` (SELECT) | `xhy_election_options` | 无条件 | `electionOptionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216` |
| `read` (SELECT) | `xhy_election_subject` | 无条件 | `electionSubjectMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228` |
| `write` (UPDATE) | `xhy_task_executor` | 无条件 | `executionMapper.completeUserExecutor(shId,taskId,executorId,userId)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361` |
| `read` (UPDATE_JOIN_READ) | `xhy_task` | 无条件 | `executionMapper.completeUserExecutor(shId,taskId,executorId,userId)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(request == null \|\| request.getShId() == null \|\| request.getExecutorId() == null \|\| request.getUserId() == null,"参数错误")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L766` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(executor == null \|\| !Objects.equals(executor.getShId(),request.getShId()) \|\| !Objects.equals(executor.getSubjectId(),request.getUserId()) \|\| !...` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L769` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isProjectElectionTask(task,request.getShId()),"任务不是项目差额选举")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L773` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election.getStartTime() != null && election.getStartTime().after(now),"选举还未开始")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L776` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election.getEndTime() != null && election.getEndTime().before(now),"选举已结束")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L777` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Boolean.TRUE.equals(election.getHandSigned()) && CommonUtil.isBlank(request.getHandSignUrl()),"请提交签名图片")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L778` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(findByUserId(request.getShId(),election.getId(),request.getUserId()) == null,"没有提交权限")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L780` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(findRecordByUserId(request.getShId(),election.getId(),request.getUserId()) != null,"您已经提交，请勿重复提交")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L782` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(requestedAnswers.isEmpty() \|\| requestedAnswers.stream().anyMatch(Objects::isNull),"请选择候选项目")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L787` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(requestedAnswers.stream().anyMatch(item -> item.getSubjectId() == null \|\| item.getOptionId() == null),"候选项目和选票分类不能为空")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L789` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(subjectCount != requestedAnswers.size(),"同一候选项目只能选择一个选票分类")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L792` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validOptionIds.contains(item.getOptionId())),"选票分类不属于当前选举")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L795` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validSubjectIds.contains(item.getSubjectId())),"候选项目不属于当前选举")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L799` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(option.getElectionNum().longValue(),answerCountByOptionId.getOrDefault(option.getId(),0L)),String.format("%s必须选择%s个",option.ge...` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L804` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election == null \|\| !Objects.equals(election.getShId(),shId) \|\| Boolean.TRUE.equals(election.getDeleted()) \|\| !Objects.equals(election.getSour...` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(updated != 1,"任务状态已变化，请刷新后重试")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L894` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L764`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProjectElectionServer#commit(com.shy.common.dto.ProjectElectionCommitRequest)` → `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L39-L43`
- `[L1 service]` `com.shy.db.service.impl.ElectionServiceImpl#commitProjectElection(com.shy.common.dto.ProjectElectionCommitRequest)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L763-L832`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#getExecutorById(java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L740-L743`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#taskDetail(java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L729-L732`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#isProjectElectionTask(com.shy.db.entity.XhyTask,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1043-L1048`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#getProjectElection(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findByUserId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L157-L162`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findOptions(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findSubjects(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#completeUserExecutor(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L891-L895`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）

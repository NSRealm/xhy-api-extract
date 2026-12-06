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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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

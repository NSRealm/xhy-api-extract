# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4cda6eb6efaab9f8`
- routeId: `4cda6eb6efaab9f8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/election/project/commit`
- resolvedPath: `/server/election/project/commit`
- controller: `ProjectElectionServer`
- handlerSignature: `com.shy.server.ProjectElectionServer#commit(com.shy.common.dto.ProjectElectionCommitRequest)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| request | body | com.shy.common.dto.ProjectElectionCommitRequest | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（16 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L766`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L769`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L773`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_election, xhy_election_commit_record, xhy_election_options, xhy_election_subject, xhy_election_user, xhy_task, xhy_task_executor
- tablesWritten: xhy_election_answer, xhy_election_commit_record, xhy_task_executor

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_election_commit_record | operation=electionCommitRecordMapper.insertSelective(record) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L816 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_election_answer | operation=electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L830 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_task_executor | operation=executionMapper.selectByPrimaryKey(executorId) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L742 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_task | operation=taskMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L731 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_election | operation=electionMapper.selectByPrimaryKey(electionId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_election_commit_record | operation=electionCommitRecordMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_election_options | operation=electionOptionsMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_election_subject | operation=electionSubjectMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228 | via=SelectByExampleMapper.selectByExample
- #10 | kind=write | sqlOp=UPDATE | table=xhy_task_executor | operation=executionMapper.completeUserExecutor(shId,taskId,executorId,userId) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361
- #11 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_task | operation=executionMapper.completeUserExecutor(shId,taskId,executorId,userId) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L341-361

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(request == null || request.getShId() == null || request.getExecutorId() == null || request.getUserId() == null,"参数错误") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L766
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(executor == null || !Objects.equals(executor.getShId(),request.getShId()) || !Objects.equals(executor.getSubjectId(),request.getUserId()) || !... | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L769
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isProjectElectionTask(task,request.getShId()),"任务不是项目差额选举") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L773
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election.getStartTime() != null && election.getStartTime().after(now),"选举还未开始") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L776
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election.getEndTime() != null && election.getEndTime().before(now),"选举已结束") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L777
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Boolean.TRUE.equals(election.getHandSigned()) && CommonUtil.isBlank(request.getHandSignUrl()),"请提交签名图片") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L778
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(findByUserId(request.getShId(),election.getId(),request.getUserId()) == null,"没有提交权限") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L780
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(findRecordByUserId(request.getShId(),election.getId(),request.getUserId()) != null,"您已经提交，请勿重复提交") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L782
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(requestedAnswers.isEmpty() || requestedAnswers.stream().anyMatch(Objects::isNull),"请选择候选项目") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L787
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(requestedAnswers.stream().anyMatch(item -> item.getSubjectId() == null || item.getOptionId() == null),"候选项目和选票分类不能为空") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L789
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(subjectCount != requestedAnswers.size(),"同一候选项目只能选择一个选票分类") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L792
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validOptionIds.contains(item.getOptionId())),"选票分类不属于当前选举") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L795
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validSubjectIds.contains(item.getSubjectId())),"候选项目不属于当前选举") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L799
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(option.getElectionNum().longValue(),answerCountByOptionId.getOrDefault(option.getId(),0L)),String.format("%s必须选择%s个",option.ge... | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L804
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election == null || !Objects.equals(election.getShId(),shId) || Boolean.TRUE.equals(election.getDeleted()) || !Objects.equals(election.getSour... | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003
- #16 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(updated != 1,"任务状态已变化，请刷新后重试") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L894

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ElectionServiceImpl | method=commitProjectElection(com.shy.common.dto.ProjectElectionCommitRequest) | evidence=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L764

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_election_commit_record ← operation=electionCommitRecordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L816
- 表 xhy_election_answer ← operation=electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L830
- 表 xhy_task_executor ← operation=executionMapper.completeUserExecutor(shId,taskId,executorId,userId) callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L893

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProjectElectionServer sig=commit(com.shy.common.dto.ProjectElectionCommitRequest) file=xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L39-L43 incomingBranch=None
```java
  39:     @PostMapping("/commit")
  40:     public Boolean commit(@RequestBody ProjectElectionCommitRequest request) {
  41:         electionService.commitProjectElection(request);
  42:         return Boolean.TRUE;
  43:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ElectionServiceImpl sig=commitProjectElection(com.shy.common.dto.ProjectElectionCommitRequest) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L763-L832 incomingBranch=None
```java
 763:     @Override
 764:     @Transactional(rollbackFor = Exception.class)
 765:     public void commitProjectElection(ProjectElectionCommitRequest request) {
 766:         AssertUtils.error(request == null || request.getShId() == null || request.getExecutorId() == null
 767:                 || request.getUserId() == null, "参数错误");
 768:         XhyTaskExecutor executor = taskService.getExecutorById(request.getExecutorId());
 769:         AssertUtils.error(executor == null || !Objects.equals(executor.getShId(), request.getShId())
 770:                 || !Objects.equals(executor.getSubjectId(), request.getUserId())
 771:                 || !Objects.equals(executor.getSubjectType(), 3), "任务不存在或无提交权限");
 772:         XhyTask task = taskService.taskDetail(executor.getTaskId());
 773:         AssertUtils.error(!isProjectElectionTask(task, request.getShId()), "任务不是项目差额选举");
 774:         XhyElection election = getProjectElection(request.getShId(), task.getLinkId());
 775:         Date now = new Date();
 776:         AssertUtils.error(election.getStartTime() != null && election.getStartTime().after(now), "选举还未开始");
 777:         AssertUtils.error(election.getEndTime() != null && election.getEndTime().before(now), "选举已结束");
 778:         AssertUtils.error(Boolean.TRUE.equals(election.getHandSigned()) && CommonUtil.isBlank(request.getHandSignUrl()),
 779:                 "请提交签名图片");
 780:         AssertUtils.error(findByUserId(request.getShId(), election.getId(), request.getUserId()) == null,
 781:                 "没有提交权限");
 782:         AssertUtils.error(findRecordByUserId(request.getShId(), election.getId(), request.getUserId()) != null,
 783:                 "您已经提交，请勿重复提交");
 784: 
 785:         List<ProjectElectionAnswerDto> requestedAnswers = request.getAnswers() == null
 786:                 ? Collections.emptyList() : request.getAnswers();
 787:         AssertUtils.error(requestedAnswers.isEmpty() || requestedAnswers.stream().anyMatch(Objects::isNull),
 788:                 "请选择候选项目");
 789:         AssertUtils.error(requestedAnswers.stream().anyMatch(item -> item.getSubjectId() == null
 790:                 || item.getOptionId() == null), "候选项目和选票分类不能为空");
 791:         long subjectCount = requestedAnswers.stream().map(ProjectElectionAnswerDto::getSubjectId).distinct().count();
 792:         AssertUtils.error(subjectCount != requestedAnswers.size(), "同一候选项目只能选择一个选票分类");
 793:         List<XhyElectionOptions> options = findOptions(request.getShId(), election.getId());
 794:         Set<Long> validOptionIds = options.stream().map(XhyElectionOptions::getId).collect(Collectors.toSet());
 795:         AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validOptionIds.contains(item.getOptionId())),
 796:                 "选票分类不属于当前选举");
 797:         Set<Long> validSubjectIds = findSubjects(request.getShId(), election.getId()).stream()
 798:                 .map(XhyElectionSubject::getId).collect(Collectors.toSet());
 799:         AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validSubjectIds.contains(item.getSubjectId())),
 800:                 "候选项目不属于当前选举");
 801:         Map<Long, Long> answerCountByOptionId = requestedAnswers.stream().collect(Collectors.groupingBy(
 802:                 ProjectElectionAnswerDto::getOptionId, Collectors.counting()));
 803:         for (XhyElectionOptions option : options) {
 804:             AssertUtils.error(!Objects.equals(option.getElectionNum().longValue(),
 805:                             answerCountByOptionId.getOrDefault(option.getId(), 0L)),
 806:                     String.format("%s必须选择%s个", option.getName(), option.getElectionNum()));
 807:         }
 808: 
 809:         XhyElectionCommitRecord record = new XhyElectionCommitRecord();
 810:         record.setId(SequenceUtils.getLongSequence());
 811:         record.setShId(request.getShId());
 812:         record.setElectionId(election.getId());
 813:         record.setUserId(request.getUserId());
 814:         record.setHandSignUrl(request.getHandSignUrl());
 815:         record.setDeleted(false);
 816:         electionCommitRecordMapper.insertSelective(record);
 817: 
 818:         List<XhyElectionAnswer> answers = requestedAnswers.stream().map(item -> {
 819:             XhyElectionAnswer answer = new XhyElectionAnswer();
 820:             answer.setId(SequenceUtils.getLongSequence());
 821:             answer.setShId(request.getShId());
 822:             answer.setElectionId(election.getId());
 823:             answer.setRecordId(record.getId());
 824:             answer.setUserId(request.getUserId());
 825:             answer.setSubjectId(item.getSubjectId());
 826:             answer.setOptionId(item.getOptionId());
 827:             answer.setDeleted(false);
 828:             return answer;
 829:         }).collect(Collectors.toList());
 830:         electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers);
 831:         taskService.completeUserExecutor(request.getShId(), task.getId(), request.getExecutorId(), request.getUserId());
 832:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=getExecutorById(java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L740-L743 incomingBranch=None
```java
 740:     @Override
 741:     public XhyTaskExecutor getExecutorById(Long executorId) {
 742:         return executorId == null ? null : executionMapper.selectByPrimaryKey(executorId);
 743:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=taskDetail(java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L729-L732 incomingBranch=None
```java
 729:     @Override
 730:     public XhyTask taskDetail(Long id) {
 731:         return taskMapper.selectByPrimaryKey(id);
 732:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=isProjectElectionTask(com.shy.db.entity.XhyTask,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1043-L1048 incomingBranch=None
```java
1043:     private boolean isProjectElectionTask(XhyTask task, Integer shId) {
1044:         return task != null && Objects.equals(task.getShId(), shId)
1045:                 && Objects.equals(task.getLinkType(), SystemMessageTypeEnum.ELECTION_NOTICE.getType())
1046:                 && Objects.equals(task.getSourceBizType(), TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION)
1047:                 && !Boolean.TRUE.equals(task.getDeleted());
1048:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=getProjectElection(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008 incomingBranch=None
```java
1001:     private XhyElection getProjectElection(Integer shId, Long electionId) {
1002:         XhyElection election = electionMapper.selectByPrimaryKey(electionId);
1003:         AssertUtils.error(election == null || !Objects.equals(election.getShId(), shId)
1004:                 || Boolean.TRUE.equals(election.getDeleted())
1005:                 || !Objects.equals(election.getSourceBizType(), TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION),
1006:                 "项目选举不存在");
1007:         return election;
1008:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findByUserId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L157-L162 incomingBranch=None
```java
 157:     public XhyElectionUser findByUserId(Integer shId, Long electionId, Long userId){
 158:         ZPExample example = new ZPExample(XhyElectionUser.class);
 159:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 160:                 .andEqualTo("userId", userId).andEqualTo("deleted", false);
 161:         return electionUserMapper.selectByExampleLimitOne(example);
 162:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176 incomingBranch=None
```java
 171:     public XhyElectionCommitRecord findRecordByUserId(Integer shId, Long electionId, Long userId){
 172:         ZPExample example = new ZPExample(XhyElectionCommitRecord.class);
 173:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 174:                 .andEqualTo("userId", userId).andEqualTo("deleted", false);
 175:         return electionCommitRecordMapper.selectByExampleLimitOne(example);
 176:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findOptions(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217 incomingBranch=None
```java
 212:     public List<XhyElectionOptions> findOptions(Integer shId, Long electionId){
 213:         ZPExample example = new ZPExample(XhyElectionOptions.class);
 214:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 215:         example.setOrderByClause(" sort_order asc ");
 216:         return electionOptionsMapper.selectByExample(example);
 217:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findSubjects(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229 incomingBranch=None
```java
 225:     public List<XhyElectionSubject> findSubjects(Integer shId, Long electionId){
 226:         ZPExample example = new ZPExample(XhyElectionSubject.class);
 227:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 228:         return electionSubjectMapper.selectByExample(example);
 229:     }
```

### [11] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=completeUserExecutor(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L891-L895 incomingBranch=None
```java
 891:     @Override
 892:     public void completeUserExecutor(Integer shId, Long taskId, Long executorId, Long userId) {
 893:         int updated = executionMapper.completeUserExecutor(shId, taskId, executorId, userId);
 894:         AssertUtils.error(updated != 1, "任务状态已变化，请刷新后重试");
 895:     }
```

### [13] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [14] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

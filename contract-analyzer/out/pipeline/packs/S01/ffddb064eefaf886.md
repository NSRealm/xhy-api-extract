# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ffddb064eefaf886`
- routeId: `ffddb064eefaf886`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/server/election/project/voterDetail`
- resolvedPath: `/server/election/project/voterDetail`
- controller: `ProjectElectionServer`
- handlerSignature: `com.shy.server.ProjectElectionServer#voterDetail(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| electionId | query | java.lang.Long | True |  |  |
| userId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L907`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_election, xhy_election_answer, xhy_election_commit_record, xhy_election_options, xhy_election_subject, xhy_election_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_election | operation=electionMapper.selectByPrimaryKey(electionId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_election_commit_record | operation=electionCommitRecordMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_election_subject | operation=electionSubjectMapper.selectByExample(example) | branch=L911 else !(record == null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_election_options | operation=electionOptionsMapper.selectByExample(example) | branch=L911 else !(record == null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_election_answer | operation=electionAnswerMapper.selectByExample(example) | branch=L911 else !(record == null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L642 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(findByUserId(shId,electionId,userId) == null,"投票人不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L907
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election == null || !Objects.equals(election.getShId(),shId) || Boolean.TRUE.equals(election.getDeleted()) || !Objects.equals(election.getSour... | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProjectElectionServer sig=voterDetail(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L57-L61 incomingBranch=None
```java
  57:     @GetMapping("/voterDetail")
  58:     public ProjectElectionVoterDetailDto voterDetail(@RequestParam Integer shId, @RequestParam Long electionId,
  59:                                                       @RequestParam Long userId) {
  60:         return electionService.getProjectElectionVoterDetail(shId, electionId, userId);
  61:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ElectionServiceImpl sig=getProjectElectionVoterDetail(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L904-L933 incomingBranch=None
```java
 904:     @Override
 905:     public ProjectElectionVoterDetailDto getProjectElectionVoterDetail(Integer shId, Long electionId, Long userId) {
 906:         getProjectElection(shId, electionId);
 907:         AssertUtils.error(findByUserId(shId, electionId, userId) == null, "投票人不存在");
 908:         XhyElectionCommitRecord record = findRecordByUserId(shId, electionId, userId);
 909:         ProjectElectionVoterDetailDto dto = new ProjectElectionVoterDetailDto();
 910:         dto.setUserId(userId);
 911:         if (record == null) {
 912:             dto.setAnswers(Collections.emptyList());
 913:         } else {
 914:             // 选票明细要展示名称：待评对象/选票分类由 election 域一次查出，前端不用再拉候选列表
 915:             Map<Long, String> subjectNameMap = findSubjects(shId, electionId).stream()
 916:                     .filter(item -> item.getId() != null && item.getSubjectName() != null)
 917:                     .collect(Collectors.toMap(XhyElectionSubject::getId, XhyElectionSubject::getSubjectName, (a, b) -> a));
 918:             Map<Long, String> optionNameMap = findOptions(shId, electionId).stream()
 919:                     .filter(item -> item.getId() != null && item.getName() != null)
 920:                     .collect(Collectors.toMap(XhyElectionOptions::getId, XhyElectionOptions::getName, (a, b) -> a));
 921:             dto.setAnswers(findByRecordId(shId, electionId, record.getId()).stream()
 922:                     .map(answer -> {
 923:                         ProjectElectionAnswerDto answerDto = toProjectElectionAnswerDto(answer);
 924:                         answerDto.setSubjectName(subjectNameMap.get(answer.getSubjectId()));
 925:                         answerDto.setOptionName(optionNameMap.get(answer.getOptionId()));
 926:                         return answerDto;
 927:                     })
 928:                     .collect(Collectors.toList()));
 929:         }
 930:         dto.setSubmitTime(record == null ? null : record.getCreateTime());
 931:         dto.setHandSignUrl(record == null ? null : record.getHandSignUrl());
 932:         return dto;
 933:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=getProjectElection(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008 incomingBranch=None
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

### [4] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findByUserId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L157-L162 incomingBranch=None
```java
 157:     public XhyElectionUser findByUserId(Integer shId, Long electionId, Long userId){
 158:         ZPExample example = new ZPExample(XhyElectionUser.class);
 159:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 160:                 .andEqualTo("userId", userId).andEqualTo("deleted", false);
 161:         return electionUserMapper.selectByExampleLimitOne(example);
 162:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176 incomingBranch=None
```java
 171:     public XhyElectionCommitRecord findRecordByUserId(Integer shId, Long electionId, Long userId){
 172:         ZPExample example = new ZPExample(XhyElectionCommitRecord.class);
 173:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 174:                 .andEqualTo("userId", userId).andEqualTo("deleted", false);
 175:         return electionCommitRecordMapper.selectByExampleLimitOne(example);
 176:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findSubjects(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229 incomingBranch=L911 else !(record == null)
```java
 225:     public List<XhyElectionSubject> findSubjects(Integer shId, Long electionId){
 226:         ZPExample example = new ZPExample(XhyElectionSubject.class);
 227:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 228:         return electionSubjectMapper.selectByExample(example);
 229:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findOptions(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217 incomingBranch=L911 else !(record == null)
```java
 212:     public List<XhyElectionOptions> findOptions(Integer shId, Long electionId){
 213:         ZPExample example = new ZPExample(XhyElectionOptions.class);
 214:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 215:         example.setOrderByClause(" sort_order asc ");
 216:         return electionOptionsMapper.selectByExample(example);
 217:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L638-L643 incomingBranch=L911 else !(record == null)
```java
 638:     public List<XhyElectionAnswer> findByRecordId(Integer shId, Long electionId, Long recordId){
 639:         ZPExample example = new ZPExample(XhyElectionAnswer.class);
 640:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 641:                 .andEqualTo("recordId", recordId).andEqualTo("deleted", false);
 642:         return electionAnswerMapper.selectByExample(example);
 643:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=toProjectElectionAnswerDto(com.shy.db.entity.XhyElectionAnswer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1036-L1041 incomingBranch=L911 else !(record == null)
```java
1036:     private ProjectElectionAnswerDto toProjectElectionAnswerDto(XhyElectionAnswer answer) {
1037:         ProjectElectionAnswerDto dto = new ProjectElectionAnswerDto();
1038:         dto.setSubjectId(answer.getSubjectId());
1039:         dto.setOptionId(answer.getOptionId());
1040:         return dto;
1041:     }
```

# `POST /server/voteRoster/adjust` — adjust

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `7fe4fddf22648abb` |
| 声明路径模板 | `/server/voteRoster/adjust` |
| 解析后路径 | `/server/voteRoster/adjust` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.VoteRosterServer#adjust(com.shy.common.dto.VoteRosterAdjustReq)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/VoteRosterServer.java#L32-L36` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：110） |
| 内部 Feign 调用方 | `VoteRosterClient.adjust(com.shy.common.dto.VoteRosterAdjustReq)` |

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
| `body` | `req` | `com.shy.common.dto.VoteRosterAdjustReq` | 是 | - |  |

#### 请求对象展开：`req` (`com.shy.common.dto.VoteRosterAdjustReq`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `declareId` | `java.lang.Long` | 否 | - |  |
| `nodeId` | `java.lang.Long` | 否 | - |  |
| `voteType` | `java.lang.String` | 否 | - | EQUAL-等额 DIFFERENCE-差额 |
| `scene` | `java.lang.String` | 否 | - | EXPERT_SIGN-会审 FINAL_COMMENT-终评；会审补充人员需为协会专家 |
| `voteId` | `java.lang.Long` | 否 | - | 等额传 voteGroupId，差额传 electionId |
| `addUserIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `removeUserIds` | `java.util.List<java.lang.Long>` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（39 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_vote_group` | L282 if (voteLimit != null && voteLimit > 0) | `groupMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L288` |
| `read` (SELECT) | `xhy_election_commit_record` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionCommitRecordMapper.selectByExample(recordExample)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L841` |
| `read` (SELECT) | `xhy_election_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionUserMapper.findUsers(shId,electionId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L232` / XML `xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/XhyElectionUserMapper.xml#L23-30` |
| `read` (SELECT) | `xhy_election_commit_record` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionCommitRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175` |
| `read` (SELECT) | `zp_expert_info` | L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90` |
| `read` (SELECT) | `xhy_election_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionUserMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L269` |
| `write` (DML) | `xhy_election_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionUserMapper.logicDeleteById(id)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L270` |
| `write` (DML) | `xhy_task_executor` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L159` |
| `write` (DML) | `xhy_election_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionUserMapper.insertSelective(electionUser)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L201` |
| `read` (SELECT) | `xhy_task` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `taskMapper.selectByPrimaryKey(taskId)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L127` |
| `write` (DML) | `xhy_task_executor` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.insertSelective(executor)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L143` |
| `read` (SELECT) | `xhy_task` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `taskMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L731` |
| `read` (SELECT) | `zp_vote` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `voteMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1614` |
| `read` (SELECT) | `zp_vote_user` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `voteUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L2139` |
| `read` (SELECT) | `xhy_task_executor` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_task` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_member` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_user` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_company` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_member_offer` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `zp_job` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_org_session_member` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.getExecutorList(shId,taskId,null,null)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264` |
| `read` (SELECT) | `xhy_election` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionMapper.selectByPrimaryKey(electionId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002` |
| `read` (SELECT) | `xhy_election_subject` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionSubjectMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228` |
| `read` (SELECT) | `xhy_election_options` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionOptionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216` |
| `read` (SELECT) | `xhy_election_answer` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionAnswerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L222` |
| `read` (SELECT) | `xhy_task` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `taskMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L888` |
| `read` (SELECT) | `xhy_election_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_task` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `taskMapper.selectByPrimaryKey(taskId)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L522` |
| `read` (SELECT) | `xhy_task_executor` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `executionMapper.selectByExample(example)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L538` |
| `read` (SELECT) | `xhy_vote_group` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `groupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1647` |
| `read` (SELECT) | `zp_vote_user` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `voteUserMapper.statVotes(shId,voteIds)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1638` / XML `xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteUserMapper.xml#L33-49` |
| `read` (SELECT) | `xhy_user` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_election` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `electionMapper.selectByPrimaryKeyWithTenant(electionId,shId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183` |
| `write` (DML) | `xhy_user_message` | L434 if (!messageList.isEmpty()) | `userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435` |
| `read` (SELECT) | `xhy_process_group_user` | L1965 if (group.getOrgId() != null && group.getOrgId() > 0) | `groupUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321` |
| `read` (SELECT) | `zp_organization` | L1981 if (group != null && group.getOrgId() != null && group.getOrgId() > 0) | `organizationMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L98` |
| `read` (SELECT) | `xhy_member_offer` | L1991 if (organization.getJobType() == 2) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L949` |
| `read` (SELECT) | `zp_vote` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `voteMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1654` |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(req == null \|\| req.getShId() == null \|\| req.getVoteId() == null,"参数不完整")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L226` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(addUserIds.isEmpty() && removeUserIds.isEmpty(),"请选择要调整的投票人")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L229` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!overlap.isEmpty(),"同一人不能同时移出和补充")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(result == null,"选举不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L297` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(result.getEndTime() != null && result.getEndTime().before(new Date()),"投票已截止")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L298` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(task == null \|\| Boolean.TRUE.equals(task.getDeleted()),"选举任务不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L300` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(!userMap.containsKey(userId),"该投票人不在本次名单")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L304` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(electionService.findRecordByUserId(shId,voteId,userId) != null,"该投票人已投票，不能移出")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(userMap.containsKey(userId),"该用户已在本次投票名单")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L309` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(electionService.findRecordByUserId(shId,voteId,userId) != null,"该用户已投过票，不能重复加入")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L310` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | `AssertUtils.error(expertCoreService.getByUserIdAndShId(userId,shId) == null,"会审补充人员必须是协会专家")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L314` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(newCount <= 0,"至少保留 1 名投票人")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L319` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(group == null \|\| Boolean.TRUE.equals(group.getDeleted()),"表决分组不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L245` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(group.getTaskId() == null,"投票任务不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L246` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(task == null \|\| Boolean.TRUE.equals(task.getDeleted()),"投票任务不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L248` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(!activeExecutorMap.containsKey(userId),"该投票人不在本次名单")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L261` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(votedIds.contains(userId),"该投票人已投票，不能移出")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L262` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(activeExecutorMap.containsKey(userId),"该用户已在本次投票名单")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L265` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(votedIds.contains(userId),"该用户已投过票，不能重复加入")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L266` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L268 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | `AssertUtils.error(expertCoreService.getByUserIdAndShId(userId,shId) == null,"会审补充人员必须是协会专家")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L269` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(newCount <= 0,"至少保留 1 名投票人")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L274` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L282 if (voteLimit != null && voteLimit > 0) | `AssertUtils.error(newLimit < 1,"至少保留 1 名投票人")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L284` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(user == null \|\| Boolean.TRUE.equals(user.getDeleted()),"该用户不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L348` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(user.getShId() != null && !Objects.equals(user.getShId(),shId),"该用户不属于当前协会")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L349` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(electionUserMapper.selectByPrimaryKeyWithTenant(id,shId) == null,"选举用户不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L269` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(taskId == null \|\| userId == null \|\| executeStatus == null,"任务、用户或状态不能为空")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L149` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(user != null,"用户已存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(taskId == null \|\| userId == null,"任务或用户不能为空")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L126` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(task == null \|\| Boolean.TRUE.equals(task.getDeleted()),"任务不存在")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L128` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | `AssertUtils.error(!Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER),"仅用户任务支持追加投票人")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L129` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L224`), `@Transactional` (`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L147`), `@Transactional` (`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L124`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L179`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/110 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.VoteRosterServer#adjust(com.shy.common.dto.VoteRosterAdjustReq)` → `xhy-api/src/main/java/com/shy/server/VoteRosterServer.java#L32-L36`
- `[L1 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#updateVoteRoster(com.shy.common.dto.VoteRosterAdjustReq)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L223-L240`
- `[L2 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#distinct(java.util.List)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L357-L362`
- `[L2 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#updateDifferenceRoster(java.lang.Integer,java.lang.Long,java.util.List,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L294-L337`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L2 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#updateEqualRoster(java.lang.Integer,java.lang.Long,java.util.List,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L242-L292`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#getProjectElectionResult(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L834-L887`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#findElectionTask(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L352-L355`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findUsers(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L231-L233`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#validateAssociationUser(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L346-L350`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getByUserIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L79-L91`（条件：`L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene))`）
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#deleteElectionUser(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L267-L271`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.TaskServiceImpl#updateUserTaskExecutorStatus(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L146-L160`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#saveElectionUser(com.shy.db.entity.XhyElectionUser)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L195-L203`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.TaskServiceImpl#addUserTaskExecutor(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L123-L144`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 component]` `com.shy.db.service.support.VoteNoticeSupport#notifyAfterCommit(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/support/VoteNoticeSupport.java#L39-L77`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteServiceImpl#getFinalCommentGroupForRead(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1617-L1629`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.TaskServiceImpl#taskDetail(java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L729-L732`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteServiceImpl#getVoteListByGroupId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1605-L1615`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteRosterServiceImpl#assertEqualAdjustable(java.util.Date,java.util.List)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L339-L344`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.VoteServiceImpl#getFinalCommentVoteUsers(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L2129-L2157`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L3 service]` `com.shy.db.service.impl.TaskServiceImpl#getTaskExecutorList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L115-L121`（条件：`L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L4 service]` `com.shy.db.service.impl.ElectionServiceImpl#getProjectElection(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）
- `[L4 service]` `com.shy.db.service.impl.ElectionServiceImpl#findSubjects(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229`（条件：`L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))`）

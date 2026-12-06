# `POST /mina/wx/memberOffer/commit` — 提交任职申请

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `17fe5baeb2af58ca` |
| 声明路径模板 | `/${minaCp.name}/wx/memberOffer/commit` |
| 解析后路径 | `/mina/wx/memberOffer/commit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMemberOfferController#commit(com.shy.db.dto.MemberOfferApplyDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberOfferController.java#L80-L86` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：250） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `dto` | `com.shy.db.dto.MemberOfferApplyDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.MemberOfferApplyDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `memberApply` | `com.shy.db.entity.XhyMemberApply` | 否 | - |  |
| `memberApply.processId` | `java.lang.Long` | 否 | - | 流程实例ID |
| `memberApply.processUserBo` | `com.shy.common.process.ProcessUserBo` | 否 | - |  |
| `memberApply.processUserBo.id` | `java.lang.Long` | 否 | - | 操作人ID |
| `memberApply.processUserBo.processId` | `java.lang.Long` | 否 | - | 流程实例ID |
| `memberApply.processUserBo.subjectId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.name` | `java.lang.String` | 否 | - | 审批人姓名 |
| `memberApply.processUserBo.mobile` | `java.lang.String` | 否 | - |  |
| `memberApply.processUserBo.type` | `java.lang.String` | 否 | - | 审批人类型 |
| `memberApply.processUserBo.isLeader` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.isChecker` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.reSubmit` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.canRevoke` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.processStatus` | `java.lang.Integer` | 否 | - | 流程状态 |
| `memberApply.processUserBo.nodeType` | `java.lang.String` | 否 | - | 当前节点类型 |
| `memberApply.processUserBo.nodeName` | `java.lang.String` | 否 | - | 当前节点名称 |
| `memberApply.processUserBo.auditResultType` | `java.lang.String` | 否 | - |  |
| `memberApply.processUserBo.nodeId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.formId` | `java.lang.Long` | 否 | - | 当前节点审批表单ID |
| `memberApply.processUserBo.startTime` | `java.util.Date` | 否 | - | 当前节点填报开始时间（材料补充节点的时间窗，未配置为 null） |
| `memberApply.processUserBo.endTime` | `java.util.Date` | 否 | - | 当前节点填报结束时间（材料补充节点的时间窗，未配置为 null） |
| `memberApply.processUserBo.nodeFormIds` | `java.util.Map<java.lang.String,java.lang.Long>` | 否 | - |  |
| `memberApply.processUserBo.canAudit` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.passNode` | `com.shy.common.process.ProcessNodeBo` | 否 | - | 通过节点ID |
| `memberApply.processUserBo.passNode.id` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.passNode.shId` | `java.lang.Integer` | 否 | - |  |
| `memberApply.processUserBo.passNode.name` | `java.lang.String` | 否 | - |  |
| `memberApply.processUserBo.passNode.type` | `java.lang.String` | 否 | - | 参考ProcessNodeTypeEnum |
| `memberApply.processUserBo.passNode.templateId` | `java.lang.Integer` | 否 | - |  |
| `memberApply.processUserBo.passNode.auditType` | `java.lang.String` | 否 | - | 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点 |
| `memberApply.processUserBo.passNode.sendMessage` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.passNode.approvers` | `java.util.List<com.shy.common.process.ProcessUserBo>` | 否 | - |  |
| `memberApply.processUserBo.passNode.passId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.passNode.rejectId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.passNode.formId` | `java.lang.Long` | 否 | - | 流程节点关联的表单ID |
| `memberApply.processUserBo.passNode.backupFormId` | `java.lang.Long` | 否 | - | 服务端维护的暂存表单编号，不参与运行期表单选择。 |
| `memberApply.processUserBo.passNode.startTime` | `java.util.Date` | 否 | - | 节点审核开始时间 |
| `memberApply.processUserBo.passNode.endTime` | `java.util.Date` | 否 | - | 节点审核结束时间 |
| `memberApply.processUserBo.passNode.operatorId` | `java.util.List<java.lang.String>` | 否 | - | 前端操作人选择参数 |
| `memberApply.processUserBo.passNode.sortOrder` | `java.lang.Integer` | 否 | - |  |
| `memberApply.processUserBo.passNode.isAdd` | `java.lang.Boolean` | 否 | - | 用于判断是新增还是编辑 |
| `memberApply.processUserBo.passNode.onShow` | `java.lang.Boolean` | 否 | - | 判断流程图上是否显示 |
| `memberApply.processUserBo.passNode.auditTime` | `java.util.Date` | 否 | - | 仅供流程进度查看使用 节点审核时间 |
| `memberApply.processUserBo.passNode.auditStatus` | `java.lang.Integer` | 否 | - | 仅供流程进度查看使用 审核状态 -1 拒绝 0 待审核 1 已通过 2 审核中 |
| `memberApply.processUserBo.passNode.subjectId` | `java.lang.Long` | 否 | - | 流程关联的业务id |
| `memberApply.processUserBo.passNode.onceNode` | `java.lang.Boolean` | 否 | - | 是否为一次性节点 |
| `memberApply.processUserBo.passNode.feeAmount` | `java.math.BigDecimal` | 否 | - | 缴费金额 |
| `memberApply.processUserBo.rejectNode` | `com.shy.common.process.ProcessNodeBo` | 否 | - | 驳回节点ID |
| `memberApply.processUserBo.rejectNode.id` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.shId` | `java.lang.Integer` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.name` | `java.lang.String` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.type` | `java.lang.String` | 否 | - | 参考ProcessNodeTypeEnum |
| `memberApply.processUserBo.rejectNode.templateId` | `java.lang.Integer` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.auditType` | `java.lang.String` | 否 | - | 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点 |
| `memberApply.processUserBo.rejectNode.sendMessage` | `java.lang.Boolean` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.approvers` | `java.util.List<com.shy.common.process.ProcessUserBo>` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.passId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.rejectId` | `java.lang.Long` | 否 | - |  |
| `memberApply.processUserBo.rejectNode.formId` | `java.lang.Long` | 否 | - | 流程节点关联的表单ID |
| `memberApply.processUserBo.rejectNode.backupFormId` | `java.lang.Long` | 否 | - | 服务端维护的暂存表单编号，不参与运行期表单选择。 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（55 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_member_apply` | L135 if (isNewCommit) | `memberApplyMapper.insertSelective(memberApply)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L144` |
| `write` (DML) | `xhy_member_apply` | L135 else !(isNewCommit) | `memberApplyMapper.updateByPrimaryKeySelective(memberApply)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L147` |
| `write` (DML) | `xhy_member_apply` | L172 if (processUserBo != null) | `memberApplyMapper.updateByPrimaryKeySelective(memberApply)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L175` |
| `read` (SELECT) | `xhy_member_apply` | L208 if ((linkId == null \|\| linkId <= 0) && memberApply.getId() != null) | `memberApplyMapper.selectByPrimaryKey(memberApply.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L209` |
| `read` (SELECT) | `xhy_global_process_config` | 无条件 | `processConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |
| `read` (SELECT) | `xhy_member_apply` | L154 if (isNewCommit) | `memberApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L31` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L276` |
| `read` (SELECT) | `xhy_member_apply` | L45 if (memberApply.getId() == null) | `memberApplyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L54` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_process` | L154 if (isNewCommit) | `processMapper.insertSelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `zp_job` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1062` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_process_node` | L154 if (isNewCommit) | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `write` (DML) | `xhy_process_log` | L154 if (isNewCommit) | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `read` (SELECT) | `xhy_process` | L154 else !(isNewCommit) | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | L154 else !(isNewCommit) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L576` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |
| `read` (SELECT) | `zp_job` | L1064 else !(job == null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_log` | L154 if (isNewCommit) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | L154 if (isNewCommit) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | L154 if (isNewCommit) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!allowed,"所选任职机构不可申请！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L227` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(occupied >= maxCommitteeOffer,"您的任职申请已达到上限，请联系秘书处")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L58` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `AssertUtils.error(job == null,"当前职务无法申请！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L219` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `AssertUtils.error(member == null,"申请任职需先成为会员，请先申请入会")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L74` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `AssertUtils.error(payedTo == null,String.format("您的会籍尚未缴费，需缴费至 %s 后才能申请任职",limitText))` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L76` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L126 if (applyMemberId != null \|\| !allowNonMemberOffer(memberApply.getShId())) | `AssertUtils.error(DateUtil.beginOfDay(payedTo).before(limitDay),String.format("您的会籍已缴费至 %s，需缴费至 %s 后才能申请任职",DateUtil.formatDate(DateUtil.beginOfDay(payedTo)),li...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L78` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L135 if (isNewCommit) | `AssertUtils.error(!allowNonMemberOffer(shId),"未找到会员信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L190` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3068 if (pageMultiNum > multiLimit) | `new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName()))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(offer != null,"该人员已有任职")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L277` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L55 if (exist != null) | `new ValidateException("当前主体正在申请中！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L56` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 if (isNewCommit) | `AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | `new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 if (isNewCommit) | `AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(curNode == null,"未找到当前节点！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(auditDto.getUserId() == null \|\| auditDto.getUserId() <= 0,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(isNewCommit) | `AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L76 if (type == null) | `new ValidateException("未知的节点类型: " + nodeTypeCode)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L80 if (handler == null) | `new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L115`), `@DataSource` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L45`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L46`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/250 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMemberOfferController#commit(com.shy.db.dto.MemberOfferApplyDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberOfferController.java#L80-L86`
- `[L1 service]` `com.shy.db.service.impl.MemberOfferServiceImpl#commitApply(com.shy.db.dto.MemberOfferApplyDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L134-L137`
- `[L2 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#commitApply(com.shy.db.dto.MemberOfferApplyDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L114-L180`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#resolveOfferMemberType(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L230-L239`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#validOfferApplyBranch(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L222-L228`
- `[L3 service]` `com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl#countOfferLimit(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L44-L60`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#resolveApplyMemberId(com.shy.db.dto.MemberOfferApplyDto,com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L199-L213`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#allowNonMemberOffer(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L194-L197`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#validJob(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L215-L220`（条件：`L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl#checkOfferApplyPayedTo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L62-L81`（条件：`L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId()))`）
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#upsertApplySubject(java.util.List,com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L241-L268`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#resolveNewApplyLinkId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L182-L192`（条件：`L135 if (isNewCommit)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L135 if (isNewCommit)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswer(com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100`
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getProcessConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#start(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417`（条件：`L154 if (isNewCommit)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L21-L32`（条件：`L154 if (isNewCommit)`）
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128`（条件：`L154 else !(isNewCommit)`）
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500`
- `[L3 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#changeApplyStatus(com.shy.db.entity.XhyMemberApply,com.shy.common.process.ProcessUserBo)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L280-L286`（条件：`L172 if (processUserBo != null)`）
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#isOfferApplyBranchAllowed(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L690-L693`
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L4 service]` `com.shy.db.service.impl.MemberOfferQueryServiceImpl#getByMemberId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L87-L97`

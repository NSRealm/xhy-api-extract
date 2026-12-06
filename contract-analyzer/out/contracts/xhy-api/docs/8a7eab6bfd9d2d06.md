# `POST /minaAdmin/apply_user/audit` — 入会/入驻审核通过

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8a7eab6bfd9d2d06` |
| 声明路径模板 | `/minaAdmin/apply_user/audit` |
| 解析后路径 | `/minaAdmin/apply_user/audit` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#audit(java.lang.Integer,com.shy.db.dto.MemberApplyAuditDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L57-L64` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：244） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `applyDto` | `com.shy.db.dto.MemberApplyAuditDto` | 是 | - |  |

#### 请求对象展开：`applyDto` (`com.shy.db.dto.MemberApplyAuditDto`)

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

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（56 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端入会/入驻审核接口（POST /minaAdmin/apply_user/audit）。需 Bearer+Redis 管理端会话，叠加签名、@Idempotent 防重与 @AdminOperateLog 审计日志，并注入租户/操作人上下文。主链路 @Transactional：按租户读 xhy_member_apply 并做分会机构收口，校验岗位后按 auditStatus 分流：有流程走流程引擎（写 xhy_process_log、xhy_process、xhy_form_answer，发事件与 Feign 回调），无流程则通过或拒绝（拒绝可写 zp_pay_notify 退款），最终更新 xhy_member_apply 返回业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权、请求签名、@Idempotent 并发防重、@AdminOperateLog 审计日志与 @RequestShId/@RequestUser 上下文注入后，调用 userApplyService.audit(applyDto, userId, shId)。 | MinaAdminMemberApplyController.audit | 进入 @Transactional 审核主链路。 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L57-L64` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error(apply.getId() == null, "applyId不能为空！") 校验申请 ID 非空。 | applyId | 校验失败返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L192-L193` |
| 3 | 无条件（前置校验通过后执行） | memberApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(), shId) 按租户读 xhy_member_apply，为空抛“申请不存在！”；再经 branchScopeGuard.assertApplyBranch 做分会机构收口。 | xhy_member_apply | 不存在返回 447；分会越权抛 NoAuthorityException（426）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L196-L199`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L83-L84` |
| 4 | 仅在 L200 if (auditStatus == 3) 成立时触发 | auditStatus==3 时 ignore(apply.getId())：读回申请后置 WAIT_CHECK、auditStatus=3、auditTime，调用 memberApplyMapper.updateByPrimaryKeySelective(updateItem) 更新 xhy_member_apply 并直接返回。 | xhy_member_apply | 申请置为忽略态，接口返回业务码 0。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L200-L203`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L153-L165` |
| 5 | 仅在 L205 if (memberApply.getApplyJob() == null) 成立时触发 | 申请未绑定任职岗位时抛 ValidateException：linkId!=0 提示“请选择任职职务”，否则“请选择会员等级！”。 | xhy_member_apply | 返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L205-L206` |
| 6 | 仅在 L209 if (memberApply.getProcessId() != null) 成立时触发 | processService.findProcessById 读取 xhy_process；doAuditProcess 读取 xhy_member_apply 并携带 expectedNodeId 调用 applicationService.audit 进入流程引擎审批。 | xhy_process, xhy_member_apply | 流程校验失败抛 447；成功则继续节点流转。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L209-L213`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L673-L685` |
| 7 | 仅在 L209 if (memberApply.getProcessId() != null) 成立时触发 | 流程引擎写审批轨迹与表单：processLogMapper.insertSelective(processLog) 写 xhy_process_log，processMapper.updateByPrimaryKeySelective/updateByExampleSelective 更新 xhy_process，answerMapper 批量写 xhy_form_answer。 | xhy_process_log, xhy_process, xhy_form_answer | 节点状态、审批日志与审核表单答案在事务内落库并发布事件。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| 8 | 仅在 L53 if (CollUtil.isNotEmpty(nodes)) 成立时触发 | 流程回调调用 DeclareClient.getRecordById 查询 /admin/declaration/server/getRecordById（targetApp=xhy-declare）获取申报记录。 | DeclareClient.getRecordById, xhy-declare | 申报记录用于流程回调处理，远端结果影响回调分支。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L53-L54` |
| 9 | 仅在 L216 switch (auditStatus) 命中 case 1 时触发（其中读 zp_job 仅在 L218 if (memberApply.getApplyType() == 11) 成立时触发） | auditStatus==1 时：applyType==11 走 userGetPass、否则 settleUserGetPass；jobService.findById 读 zp_job 校验职务，置审核通过并 approveMemberApply，再由 updateApply 调用 memberApplyMapper.updateByPrimaryKeySelective 写 xhy_member_apply。 | xhy_member_apply, zp_job | 申请审核通过并按入会/入驻分别处理，写回申请状态。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L167-L187`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L723-L725` |
| 10 | 仅在 L180 else !(apply.getApplyType() == 11) 成立时触发（静态闭包内 addMemberOffer→addFromApply 路径） | addFromApply 经 candidateMapper.insertSelective/updateByPrimaryKeySelective 写 xhy_member_offer_candidate，并经 MemberOfferServiceImpl 与编号分配器写 xhy_member_offer、xhy_no_rule、xhy_no_job_level_config。 | xhy_member_offer_candidate, xhy_member_offer | 任职候选/任职记录与编号规则计数更新（受分支控制）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L349`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L720` |
| 11 | 仅在 L216 switch (auditStatus) 命中 case 2 时触发 | refuse(shId, reason, applyId)：按租户读 xhy_member_apply；有缴费时读 zp_pay_notify，已支付则置退款状态并 saveOrUpdate 写 zp_pay_notify；置 auditStatus=2 后 updateApply 写 xhy_member_apply 并发拒绝通知事件。 | xhy_member_apply, zp_pay_notify | 申请置为拒绝态，必要时登记退款并异步通知申请人。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L113-L146`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L181-L188` |

### 5.2 副作用汇总

- **db_write** `xhy_member_apply`：memberApplyMapper.updateByPrimaryKeySelective(updateItem) 更新 xhy_member_apply 的 applyStatus/auditStatus/auditTime（updateApply，L723-L725）。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L723-L725`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog) 写 xhy_process_log 审批日志（L40）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **db_write** `xhy_process`：processMapper.updateByPrimaryKeySelective(process)（L75）与 processMapper.updateByExampleSelective(update,example)（L93）更新 xhy_process 节点与状态。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys（L3456）、batchUpdateSelective（L3572）、updateByExampleSelective（L3564）及 insertSelective/updateByPrimaryKeySelective（L3742/L3749）写 xhy_form_answer。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`）
- **db_write** `xhy_member_offer_candidate`：candidateMapper.updateByPrimaryKeySelective(update)（L328）与 candidateMapper.insertSelective(candidate)（L349）写 xhy_member_offer_candidate。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L328`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L349`）
- **db_write** `xhy_member_offer`：memberOfferMapper.updateSortByAdd(shId,branchId,offer.getSortOrder(),1)（L711）与 memberOfferMapper.insertSelective(offer)（L720）写 xhy_member_offer。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L711`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L720`）
- **db_write** `xhy_no_rule`：certNoMapper.batchUpdateSelective(noBo.getAllFragments())（L447）与 noRuleMapper.incrCurrentValue(ruleId,inc)（L57）更新 xhy_no_rule 编号规则。（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`）
- **db_write** `xhy_no_job_level_config`：noJobLevelConfigMapper.incrJobLevelCurrentValue（L118）、incrTagCurrentValue（L135）、insertSelective（L97）、incrBranchCurrentValue（L100）写 xhy_no_job_level_config 编号计数。（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`）
- **db_write** `zp_pay_notify`：payNotifyMapper.insertSelective(payNotify)（L184）与 payNotifyMapper.updateByPrimaryKeySelective(payNotify)（L186）写 zp_pay_notify，拒绝时登记退款状态。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186`）
- **outbound_feign** `DeclareClient.getRecordById (/admin/declaration/server/getRecordById)`：流程回调查询申报记录，targetApp=xhy-declare，仅在流程节点包含申报节点（L53 if (CollUtil.isNotEmpty(nodes))）时触发。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **transaction** `UserApplyAuditServiceImpl.audit / ProcessApplicationService.audit`：@Transactional(rollbackFor=Exception.class) 覆盖审核主链路、流程审批与申请状态更新。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L190`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`）
- **event** `MemberApplyAuditNotifyEvent / MemberApplyApprovedEvent`：eventPublisher.publishEvent 在事务提交后异步发送审核通过/拒绝通知及入会通过事件（L225、L143、L411）。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L225`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L411`）
- **redis** `RedisUtil 表单选项计数键`：表单选项计数读取与 incr 更新（FormFieldReadSupport L49、FormServiceImpl L1305）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 请求体 memberApply.id 为空 → 返回 HTTP 200、业务码 447，提示“applyId不能为空！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L192-L193`）
- 按 applyId+shId 查不到申请记录（含跨租户） → 返回 HTTP 200、业务码 447，提示“申请不存在！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L196-L197`）
- 分会管理员审核非本机构申请（assertBranch 不匹配） → 抛 NoAuthorityException，返回 HTTP 200、业务码 426。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L83-L84`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 申请的 applyJob 为空 → 返回 HTTP 200、业务码 447，按 linkId 提示“请选择任职职务”或“请选择会员等级！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L205-L206`）
- 流程不存在、当前节点不存在或节点已是结束节点 → 返回 HTTP 200、业务码 447，提示“流程不存在！”/“未找到当前节点！”/“流程已结束，不能再审批！”。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531-L533`）
- 提交的 curNodeId 与流程当前节点不匹配（重复/停留页面审核） → 返回 HTTP 200、业务码 447，提示“与流程所处节点不匹配，请检查是否重复提交！”。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543`）
- 操作人无当前节点审批权限，或审批未开始/已结束 → 返回 HTTP 200、业务码 447，提示“没有操作权限”/“审批还未开始！”/“审批已结束！”。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L451-L457`）
- 拒绝审核时存在对公转账未处理或订单已退款 → 返回 HTTP 200、业务码 447，提示“请先去处理对公转账审核！”或“用户订单已退款，无法通过审核！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L425-L429`）

### 5.4 静态不可判定 / 待核实项

- 流程引擎、事件监听与申报回调等深层方法被截断（242 个方法仅保留 24 个切片），完整回调链无法静态确认。
- addMemberOffer→addFromApply（任职候选/任职/编号规则写库）位于静态闭包，但 userGetPass 仅在 applyType==11 时调用，实际可达性存疑。
- approveMemberApply 源码被截断，入会通过后会员/任职相关写库细节未展示。
- DeclareClient 回调仅在流程节点包含申报节点时触发，取决于流程配置。
- 表单答案与编号分配的批量 SQL 由 Mapper XML 动态生成，部分实现未展示。
- Redis 表单选项计数与事务提交后通知的实际消费依赖运行期配置。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(),shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L196` |
| `read` (SELECT) | `xhy_member_apply` | L209 if (memberApply.getProcessId() != null) | `memberApplyMapper.selectByPrimaryKey(process.getSubjectId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L674` |
| `read` (SELECT) | `xhy_member_apply` | L216 switch (auditStatus) | `memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L118` |
| `read` (SELECT) | `xhy_member_apply` | L200 if (auditStatus == 3) | `memberApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L156` |
| `read` (SELECT) | `xhy_member_apply` | L200 if (auditStatus == 3) | `memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L157` |
| `write` (DML) | `xhy_member_apply` | L693 if (applyStatus != userApply.getApplyStatus()) | `memberApplyMapper.updateByPrimaryKeySelective(updateItem)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L725` |
| `read` (SELECT) | `zp_job` | L218 if (memberApply.getApplyType() == 11) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| `read` (SELECT) | `zp_pay_notify` | L123 if (memberApply.getPayId() != null && memberApply.getPayId() > 0) | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `write` (DML) | `zp_pay_notify` | L183 if (payNotify.getId() == null) | `payNotifyMapper.insertSelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184` |
| `write` (DML) | `zp_pay_notify` | L183 else !(payNotify.getId() == null) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186` |
| `read` (SELECT) | `xhy_process` | L209 if (memberApply.getProcessId() != null) | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_member_offer_candidate` | L180 else !(apply.getApplyType() == 11) | `candidateMapper.selectByExampleLimitOne(applyExample)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L141` |
| `read` (SELECT) | `xhy_process_node` | L209 if (memberApply.getProcessId() != null) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `write` (DML) | `xhy_process_log` | L209 if (memberApply.getProcessId() != null) | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `write` (DML) | `xhy_member_offer_candidate` | L145 if (skipElection && isPending(existApply)) | `candidateMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L328` |
| `read` (SELECT) | `xhy_member_offer_candidate` | L180 else !(apply.getApplyType() == 11) | `candidateMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L393` |
| `write` (UPDATE) | `xhy_member_offer` | L151 if (skipElection) | `memberOfferMapper.updateSortByAdd(shId,branchId,offer.getSortOrder(),1)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L711` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L20-27` |
| `write` (DML) | `xhy_member_offer` | L151 if (skipElection) | `memberOfferMapper.insertSelective(offer)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L720` |
| `write` (DML) | `xhy_member_offer_candidate` | L180 else !(apply.getApplyType() == 11) | `candidateMapper.insertSelective(candidate)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L349` |
| `read` (SELECT) | `xhy_admin` | L209 if (memberApply.getProcessId() != null) | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_form` | L209 if (memberApply.getProcessId() != null) | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_form_page` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_process_node` | L209 if (memberApply.getProcessId() != null) | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |
| `read` (SELECT) | `xhy_member_offer` | L151 if (skipElection) | `memberOfferMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L936` |
| `read` (SELECT) | `xhy_member_offer_candidate` | L180 else !(apply.getApplyType() == 11) | `candidateMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L355` |
| `read` (SELECT) | `xhy_form_field` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_log` | L209 if (memberApply.getProcessId() != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | L209 if (memberApply.getProcessId() != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | L209 if (memberApply.getProcessId() != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | L209 if (memberApply.getProcessId() != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | L82 if (nextNode == null) | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `read` (SELECT) | `xhy_user` | L151 if (skipElection) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(apply.getId() == null,"applyId不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L193` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(memberApply == null,"申请不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L197` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L205 if (memberApply.getApplyJob() == null) | `new ValidateException(!Objects.equals(memberApply.getLinkId(),0L) ? "请选择任职职务" : "请选择会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L206` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L172 if (job == null) | `new ValidateException("参数错误，未找到职务信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L173` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L385 if (job == null) | `new ValidateException("参数错误，未找到职务信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L386` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L119 if (memberApply == null) | `new ValidateException("未找到申请信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L120` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L83 if (!Objects.equals(adminBranch,targetBranchId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L158 if (memberApply == null) | `new ValidateException("未找到申请信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L159` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(curNode == null,"未找到当前节点！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(auditDto.getUserId() == null \|\| auditDto.getUserId() <= 0,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L425 if (payNotify.getPayStatus() != 1 && payNotify.getPayType() == 3) | `new ValidateException("请先去处理对公转账审核！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L426` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L428 if (payNotify.getRefundStatus() == 3) | `new ValidateException("用户订单已退款，无法通过审核！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L429` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L180 else !(apply.getApplyType() == 11) | `AssertUtils.error(branchId == null \|\| jobId == null \|\| userId == null,"任职申请缺少机构或职务")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L136` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L32 if (!isAuditing(process)) | `new ValidateException(message)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | `new ValidateException("审批还未开始！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | `new ValidateException("审批已结束！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L209 if (memberApply.getProcessId() != null) | `AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | `AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | `AssertUtils.error(form == null \|\| Boolean.TRUE.equals(form.getDeleted()) \|\| !Objects.equals(form.getShId(),process.getShId()) \|\| !Objects.equals(form.getUseTo()...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L190`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L168`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L128`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L674`), `@DataSource` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L45`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L46`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L225`); `publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L143`); `publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L411`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/244 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#audit(java.lang.Integer,com.shy.db.dto.MemberApplyAuditDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L57-L64`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#audit(com.shy.db.dto.MemberApplyAuditDto,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L149-L152`
- `[L2 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#audit(com.shy.db.dto.MemberApplyAuditDto,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L189-L232`
- `[L3 component]` `com.shy.db.util.MemberBranchScopeGuard#assertApplyBranch(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L97-L110`
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#ignore(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L148-L151`（条件：`L200 if (auditStatus == 3)`）
- `[L3 service]` `com.shy.db.service.impl.ProcessServiceImpl#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L71-L74`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#doAuditProcess(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcess,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L673-L700`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#userGetPass(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L167-L187`（条件：`L218 if (memberApply.getApplyType() == 11)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#settleUserGetPass(com.shy.db.entity.XhyMemberApply,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L381-L396`（条件：`L218 else !(memberApply.getApplyType() == 11)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#refuse(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L113-L146`（条件：`L216 switch (auditStatus)`）
- `[L4 component]` `com.shy.db.util.MemberBranchScopeGuard#assertBranch(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86`
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#ignore(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L153-L165`（条件：`L200 if (auditStatus == 3)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessInstanceServiceImpl#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L56-L59`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#updateApply(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L720-L726`（条件：`L693 if (applyStatus != userApply.getApplyStatus())`）
- `[L4 service]` `com.shy.db.service.impl.JobServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276`（条件：`L218 if (memberApply.getApplyType() == 11)`）
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#approveMemberApply(com.shy.db.entity.XhyMemberApply,java.lang.Integer,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L398-L412`（条件：`L180 if (apply.getApplyType() == 11)`）
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#addMemberOffer(com.shy.db.entity.XhyMemberApply,java.lang.Integer,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L362-L364`（条件：`L180 else !(apply.getApplyType() == 11)`）
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`（条件：`L123 if (memberApply.getPayId() != null && memberApply.getPayId() > 0)`）
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#saveOrUpdate(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L181-L188`（条件：`L125 if (payNotify.getPayStatus() == 1)`）
- `[L5 component]` `com.shy.db.util.MemberBranchScopeGuard#currentAdminBranch()` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48`
- `[L5 component]` `com.shy.db.service.support.ProcessInstanceSupport#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#prepareAudit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L521-L552`（条件：`L209 if (memberApply.getProcessId() != null)`）
- `[L5 other]` `com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation#getProcess()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L652-L654`（条件：`L209 if (memberApply.getProcessId() != null)`）

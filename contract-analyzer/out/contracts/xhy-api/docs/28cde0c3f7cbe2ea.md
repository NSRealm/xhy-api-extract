# `POST /mms/expertApply/saveDraft` — 专家申请入库 保存草稿

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `28cde0c3f7cbe2ea` |
| 声明路径模板 | `/mms/expertApply/saveDraft` |
| 解析后路径 | `/mms/expertApply/saveDraft` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsExpertApplyController#saveDraft(com.shy.db.entity.ZpExpertApply,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsExpertApplyController.java#L124-L134` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：220） |

> Javadoc: 专家申请入库 保存草稿草稿场景下不强制必填（手机号等），方便用户中途暂存；返回主键便于前端后续覆盖保存

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `body` | `answers` | `com.shy.db.entity.ZpExpertApply` | 是 | - |  |

#### 请求对象展开：`answers` (`com.shy.db.entity.ZpExpertApply`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `processId` | `java.lang.Long` | 否 | - |  |
| `processUserBo` | `com.shy.common.process.ProcessUserBo` | 否 | - |  |
| `processUserBo.id` | `java.lang.Long` | 否 | - | 操作人ID |
| `processUserBo.processId` | `java.lang.Long` | 否 | - | 流程实例ID |
| `processUserBo.subjectId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.name` | `java.lang.String` | 否 | - | 审批人姓名 |
| `processUserBo.mobile` | `java.lang.String` | 否 | - |  |
| `processUserBo.type` | `java.lang.String` | 否 | - | 审批人类型 |
| `processUserBo.isLeader` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.isChecker` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.reSubmit` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.canRevoke` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.processStatus` | `java.lang.Integer` | 否 | - | 流程状态 |
| `processUserBo.nodeType` | `java.lang.String` | 否 | - | 当前节点类型 |
| `processUserBo.nodeName` | `java.lang.String` | 否 | - | 当前节点名称 |
| `processUserBo.auditResultType` | `java.lang.String` | 否 | - |  |
| `processUserBo.nodeId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.formId` | `java.lang.Long` | 否 | - | 当前节点审批表单ID |
| `processUserBo.startTime` | `java.util.Date` | 否 | - | 当前节点填报开始时间（材料补充节点的时间窗，未配置为 null） |
| `processUserBo.endTime` | `java.util.Date` | 否 | - | 当前节点填报结束时间（材料补充节点的时间窗，未配置为 null） |
| `processUserBo.nodeFormIds` | `java.util.Map<java.lang.String,java.lang.Long>` | 否 | - |  |
| `processUserBo.canAudit` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.passNode` | `com.shy.common.process.ProcessNodeBo` | 否 | - | 通过节点ID |
| `processUserBo.passNode.id` | `java.lang.Long` | 否 | - |  |
| `processUserBo.passNode.shId` | `java.lang.Integer` | 否 | - |  |
| `processUserBo.passNode.name` | `java.lang.String` | 否 | - |  |
| `processUserBo.passNode.type` | `java.lang.String` | 否 | - | 参考ProcessNodeTypeEnum |
| `processUserBo.passNode.templateId` | `java.lang.Integer` | 否 | - |  |
| `processUserBo.passNode.auditType` | `java.lang.String` | 否 | - | 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点 |
| `processUserBo.passNode.sendMessage` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.passNode.approvers` | `java.util.List<com.shy.common.process.ProcessUserBo>` | 否 | - |  |
| `processUserBo.passNode.passId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.passNode.rejectId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.passNode.formId` | `java.lang.Long` | 否 | - | 流程节点关联的表单ID |
| `processUserBo.passNode.backupFormId` | `java.lang.Long` | 否 | - | 服务端维护的暂存表单编号，不参与运行期表单选择。 |
| `processUserBo.passNode.startTime` | `java.util.Date` | 否 | - | 节点审核开始时间 |
| `processUserBo.passNode.endTime` | `java.util.Date` | 否 | - | 节点审核结束时间 |
| `processUserBo.passNode.operatorId` | `java.util.List<java.lang.String>` | 否 | - | 前端操作人选择参数 |
| `processUserBo.passNode.sortOrder` | `java.lang.Integer` | 否 | - |  |
| `processUserBo.passNode.isAdd` | `java.lang.Boolean` | 否 | - | 用于判断是新增还是编辑 |
| `processUserBo.passNode.onShow` | `java.lang.Boolean` | 否 | - | 判断流程图上是否显示 |
| `processUserBo.passNode.auditTime` | `java.util.Date` | 否 | - | 仅供流程进度查看使用 节点审核时间 |
| `processUserBo.passNode.auditStatus` | `java.lang.Integer` | 否 | - | 仅供流程进度查看使用 审核状态 -1 拒绝 0 待审核 1 已通过 2 审核中 |
| `processUserBo.passNode.subjectId` | `java.lang.Long` | 否 | - | 流程关联的业务id |
| `processUserBo.passNode.onceNode` | `java.lang.Boolean` | 否 | - | 是否为一次性节点 |
| `processUserBo.passNode.feeAmount` | `java.math.BigDecimal` | 否 | - | 缴费金额 |
| `processUserBo.rejectNode` | `com.shy.common.process.ProcessNodeBo` | 否 | - | 驳回节点ID |
| `processUserBo.rejectNode.id` | `java.lang.Long` | 否 | - |  |
| `processUserBo.rejectNode.shId` | `java.lang.Integer` | 否 | - |  |
| `processUserBo.rejectNode.name` | `java.lang.String` | 否 | - |  |
| `processUserBo.rejectNode.type` | `java.lang.String` | 否 | - | 参考ProcessNodeTypeEnum |
| `processUserBo.rejectNode.templateId` | `java.lang.Integer` | 否 | - |  |
| `processUserBo.rejectNode.auditType` | `java.lang.String` | 否 | - | 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点 |
| `processUserBo.rejectNode.sendMessage` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.rejectNode.approvers` | `java.util.List<com.shy.common.process.ProcessUserBo>` | 否 | - |  |
| `processUserBo.rejectNode.passId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.rejectNode.rejectId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.rejectNode.formId` | `java.lang.Long` | 否 | - | 流程节点关联的表单ID |
| `processUserBo.rejectNode.backupFormId` | `java.lang.Long` | 否 | - | 服务端维护的暂存表单编号，不参与运行期表单选择。 |
| `processUserBo.rejectNode.startTime` | `java.util.Date` | 否 | - | 节点审核开始时间 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `myUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（51 处） |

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
      "type": [
        "integer",
        "null"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：保存专家申请草稿（POST /mms/expertApply/saveDraft），@Idempotent 幂等，@RequestBody ZpExpertApply 入参并由 @RequestUser 注入当前用户。接口在 @Transactional 中校验登录用户与协会一致、申请开关与会员限制、个人信息页字段和手机号/专家查重，随后在 zp_expert_apply 新增或更新草稿；非草稿时才新起或重提流程（写 xhy_process、xhy_process_log）并批量写 xhy_form_answer 答案，最终返回申请主键，校验失败返回业务码 447。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 按 @PostMapping 接收 @RequestBody ZpExpertApply answers，@RequestUser 注入 myUserId，经 @Idempotent 幂等切面后调用 commitApply(answers, myUserId, true) | MmsExpertApplyController#saveDraft, IdempotentAspect | 进入 @Transactional 的提交逻辑，最终返回 answers.getId() | `xhy-api/src/main/java/com/shy/mms/controller/MmsExpertApplyController.java#L124-L134` |
| 2 | 无条件（前置校验通过后执行） | 校验 formPages 非空（否则「请升级小程序！」），读 xhy_user 校验登录用户与协会一致，按 id 读 zp_expert_apply 校验归属与可修改状态 | xhy_user, zp_expert_apply | 不通过抛 447：请升级小程序/登录用户与申请协会不一致/记录不存在/记录暂不支持修改 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L311-L323` |
| 3 | 无条件（前置校验通过后执行） | 读 zp_expert_apply_describe 校验专家申请开关与仅会员单位限制，resolveActorTypeId 归一专家类型，读取表单配置校验个人信息页字段 | zp_expert_apply_describe, xhy_global_form_config | 申请关闭抛 447「专家申请已关闭」；仅限会员单位不满足抛 447；字段或手机号不一致抛 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L329-L334`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114` |
| 4 | 无条件（前置校验通过后执行） | 按手机号读 xhy_user 与 zp_expert_info 判断是否已是专家；非草稿（isDraft=false）时读 zp_expert_apply 做手机号重复申请查重 | xhy_user, zp_expert_info, zp_expert_apply | 已是专家抛 447「当前手机号已经是专家」；非草稿重复申请抛 447「当前手机号已提交过申请」 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L371-L380` |
| 5 | 无条件（前置校验通过后执行） | 读 xhy_process 获取既有流程状态（processApplicationService.getProcessStatus(exist.getProcessId())），草稿且流程仍在审核中时拒绝保存 | xhy_process | 抛 447「申请正在审核中，不能保存为草稿；如需修改请先撤回申请」 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L390-L395`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L150-L160` |
| 6 | 仅在 L397 if (exist == null) 成立时触发 | 设置 applyUser=myUserId、applyStatus=-1（草稿）与时间戳，调用 expertApplyMapper.insertSelective(apply) 新增 zp_expert_apply 记录，主键回填 answers.id | zp_expert_apply | 草稿新增成功并返回主键；写库失败抛异常并回滚事务 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400` |
| 7 | 仅在 L397 else !(exist == null) 成立时触发 | 调用 expertApplyMapper.updateByPrimaryKeySelective(apply) 更新已有 zp_expert_apply 草稿内容与更新时间 | zp_expert_apply | 草稿内容被覆盖更新，保留原记录 id | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403` |
| 8 | 仅在 L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) 成立时触发 | startExpertApplyProcess 新起申请流程：读 xhy_process_node 开始节点，processMapper.insertSelective(process) 写 xhy_process 并写 xhy_process_log 开始日志，processTemplateId 缺失时回写 zp_expert_apply.processId | xhy_process, xhy_process_log, zp_expert_apply | 新建流程实例与开始日志并关联申请；saveDraft 恒传 isDraft=true，常规入口不进入该分支 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L422-L442` |
| 9 | 仅在 L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) 成立时触发；其中 reopenForResubmit 仅在 L408 if (!processAuditing) 成立时触发 | 非审核中先 reopenForResubmit（processMapper.updateByPrimaryKeySelective 写 xhy_process），随后 audit 重新提交：写 xhy_process_log 审核日志并条件更新 xhy_process 节点 | xhy_process, xhy_process_log | 既有流程重开并重新提交，保留历次审批日志 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| 10 | 仅在 L3094 if (exist.containsKey(pageBo.getId())) 成立时触发 | saveApplyRecord 调用 formService.saveAnswer 批量写 xhy_form_answer：batchInsertSelectiveWithoutGeneratedKeys 新增、batchUpdateSelective 或 updateByExampleSelective 更新答案 | xhy_form_answer | 申请表单答案按页新增/更新落库；表单必填等校验失败抛 447 并回滚 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| 11 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok(answers.getId())，即本次新增或更新的专家申请记录主键 | ResponseUtil.ok | HTTP 200、业务码 0，data 为申请主键，前端可据此覆盖保存 | `xhy-api/src/main/java/com/shy/mms/controller/MmsExpertApplyController.java#L124-L134`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_expert_apply`：expertApplyMapper.insertSelective(apply) 新增草稿或 expertApplyMapper.updateByPrimaryKeySelective(apply/updateItem) 覆盖草稿并回写 processId（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403`）
- **db_write** `xhy_process`：processMapper.insertSelective(process) 新建流程、processMapper.updateByPrimaryKeySelective(process)/updateByExampleSelective(update,example) 推进流程状态（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog) 写开始节点与审批审核日志（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 批量保存申请表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`）
- **outbound_feign** `DeclareClient.getRecordById (/admin/declaration/server/getRecordById)`：声明流程回调 ProjectDeclareProcessCallback 在 nodes 非空时跨服务查询申报记录（目标应用 xhy-declare）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **transaction** `ExpertApplyServiceImpl#commitApply`：@Transactional(rollbackFor=Exception.class) 包裹申请记录、流程与表单答案写入，异常时整体回滚（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L312`）
- **event** `ApplicationEventPublisher#publishEvent`：流程节点进入/离开及终止时发布审批事件，触发业务回调与通知（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`）
- **redis** `RedisUtil 表单选项计数键（Constants.FIELD_OPTION_COUNT）`：redisUtil.get/incr 读取并增减表单选项计数，保存答案时可能触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 请求体 formPages 为空（老版本小程序未升级） → 返回 HTTP 200、业务码 447，提示「请升级小程序！」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 登录用户不存在/已删除，或登录用户协会与申请 shId 不一致 → 返回 HTTP 200、业务码 447，提示「登录用户与申请协会不一致！」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L311-L318`, `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11`）
- apply.id 非空但记录不存在/已删除或属于他人的申请 → 返回 HTTP 200、业务码 447，提示「专家申请记录不存在！」或「无权操作他人的专家申请！」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L212`）
- 已有申请的 applyStatus=1（已通过）仍提交修改 → 返回 HTTP 200、业务码 447，提示「记录暂不支持修改！」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323`）
- 专家申请配置为已关闭（applyClose=true） → 返回 HTTP 200、业务码 447，提示「专家申请已关闭！请联系秘书处处理」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L331`）
- 草稿保存时关联流程仍处于审核中（apply_status=-1 且 process_status=0） → 返回 HTTP 200、业务码 447，提示「申请正在审核中，不能保存为草稿；如需修改请先撤回申请」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L394`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 非草稿提交时手机号已存在 applyStatus 为 0/3 的申请记录 → 返回 HTTP 200、业务码 447，提示「当前手机号已提交过申请，请勿重复操作！」（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L380`）
- 登录上下文缺失，@RequestUser 参数解析抛出 NoAuthorityException → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- saveDraft 恒以 isDraft=true 调用 commitApply，静态闭包中的流程启动/重提与声明回调 Feign 在该入口常规路径不可达。
- commitApply 之外 216 个方法切片被截断，xhy_form_answer 批量写入的具体组合无法完全静态确认。
- startExpertApplyProcess/reopenForResubmit/audit 切片被截断，流程节点推进与日志条数依赖流程模板配置。
- Redis 选项计数读写依赖字段计数开关与表单配置，是否命中无法静态确定。
- 事件监听方（业务回调、通知）实现未展示，event 副作用范围按 publishEvent 推断。
- @Idempotent 幂等键与重复提交返回码由切面配置决定，切片未给出具体值。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_apply` | 无条件 | `expertApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(),apply.getShId())` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L320` |
| `write` (DML) | `zp_expert_apply` | L397 if (exist == null) | `expertApplyMapper.insertSelective(apply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400` |
| `write` (DML) | `zp_expert_apply` | L397 else !(exist == null) | `expertApplyMapper.updateByPrimaryKeySelective(apply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403` |
| `read` (SELECT) | `zp_expert_apply_describe` | 无条件 | `expertApplyDescribeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L113` |
| `read` (SELECT) | `zp_expert_apply` | L378 if (!isDraft) | `expertApplyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L480` |
| `read` (SELECT) | `xhy_global_process_config` | 无条件 | `processConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |
| `write` (DML) | `zp_expert_apply` | L427 if (processTemplateId == null \|\| processTemplateId <= 0) | `expertApplyMapper.updateByPrimaryKeySelective(apply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L430` |
| `write` (DML) | `zp_expert_apply` | L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | `expertApplyMapper.updateByPrimaryKeySelective(updateItem)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L440` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `read` (SELECT) | `zp_expert_info` | L373 if (user != null) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `write` (DML) | `xhy_process` | L408 if (!processAuditing) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59` |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_apply_field` | 无条件 | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_process_node` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `write` (DML) | `xhy_process_log` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `write` (DML) | `xhy_process` | L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processMapper.insertSelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `actorTypeMapper.selectByPrimaryKey(typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_user` | L656 if (StringUtils.isNotBlank(user.getIdCard())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_process_node` | L408 if (!processAuditing) | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |
| `read` (SELECT) | `xhy_admin` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_process_node` | L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_log` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(apply.getFormPages()),"请升级小程序！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L321 if (apply.getId() != null) | `AssertUtils.error(Objects.equals(exist.getApplyStatus(),1),"记录暂不支持修改！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L330 if (applyDescribe == null \|\| Boolean.TRUE.equals(applyDescribe.getApplyClose())) | `new ValidateException("专家申请已关闭！请联系秘书处处理")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L331` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(userPageDefinition,"未找到个人信息页，请联系秘书处处理！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L343` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L347 if (!userPages.isEmpty()) | `AssertUtils.notNull(fields,"请提交完整的个人信息字段！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L351` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L378 if (!isDraft) | `AssertUtils.error(existByMobile != null,"当前手机号已提交过申请，请勿重复操作！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L380` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(isDraft && processAuditing,"申请正在审核中，不能保存为草稿；如需修改请先撤回申请")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L394` |
| `com.shy.common.exception.BizException` | `-` | L10 if (!expression) | `new BizException(message)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L321 if (apply.getId() != null) | `AssertUtils.error(apply == null \|\| Boolean.TRUE.equals(apply.getDeleted()),"专家申请记录不存在！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L212` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (!processAuditing) | `AssertUtils.error(processId == null,"流程ID不能为空")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L167` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (!processAuditing) | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L169` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (!processAuditing) | `AssertUtils.error(Objects.equals(process.getProcessStatus(),ProcessStatusEnum.APPROVE.getType()),"流程已通过，不能重新提交")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L170` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (!processAuditing) | `AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L174` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L347 if (!userPages.isEmpty()) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(curNode == null,"未找到当前节点！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(auditDto.getUserId() == null \|\| auditDto.getUserId() <= 0,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | `AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3068 if (pageMultiNum > multiLimit) | `new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName()))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L312`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/220 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsExpertApplyController#saveDraft(com.shy.db.entity.ZpExpertApply,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsExpertApplyController.java#L124-L134`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#commitApply(com.shy.db.entity.ZpExpertApply,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L311-L420`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 other]` `com.shy.common.util.AssertUtils#check(boolean,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#checkApplyAccess(com.shy.db.entity.ZpExpertApply,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L211-L217`（条件：`L321 if (apply.getId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getApplyDescribeByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#isCompanyMember(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L125-L135`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#resolveActorTypeId(java.lang.Integer,java.lang.Long,com.shy.db.entity.ZpExpertApply)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L235-L256`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getApplyPageFields(java.lang.Integer,boolean,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L702-L708`
- `[L2 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#fillPropertyValues()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L230-L312`（条件：`L347 if (!userPages.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#checkByUniqueFlag(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L599-L605`（条件：`L347 if (!userPages.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L491-L494`
- `[L2 service]` `com.shy.db.service.impl.ExpertServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214`（条件：`L373 if (user != null)`）
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getExistByMobile(java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L470-L481`（条件：`L378 if (!isDraft)`）
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getProcessConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`
- `[L2 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getProcessStatus(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L150-L160`
- `[L2 service]` `com.shy.db.process.pipeline.ProcessApplicationService#reopenForResubmit(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L162-L183`（条件：`L408 if (!processAuditing)`）
- `[L2 service]` `com.shy.db.process.pipeline.ProcessApplicationService#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128`（条件：`L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null)`）
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#startExpertApplyProcess(com.shy.db.entity.ZpExpertApply,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L422-L442`（条件：`L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null)`）
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#saveApplyRecord(com.shy.db.entity.ZpExpertApply)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L710-L713`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#getEnabledList(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L73-L76`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`

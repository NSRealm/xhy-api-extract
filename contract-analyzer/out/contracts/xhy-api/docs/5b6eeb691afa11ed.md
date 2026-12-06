# `POST /mina/wx/expertApply/commit` — 专家申请入库 提交申请

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5b6eeb691afa11ed` |
| 声明路径模板 | `/${minaCp.name}/wx/expertApply/commit` |
| 解析后路径 | `/mina/wx/expertApply/commit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExpertApplyController#commit(com.shy.db.entity.ZpExpertApply,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L131-L140` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：220） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 重构后的专家申请入库 提交申请

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：专家申请提交接口：POST /mina/wx/expertApply/commit，接收 @Validated 的 ZpExpertApply 与 @RequestUser 注入的 myUserId，受 @Idempotent 幂等锁、会员端匿名准入/Bearer/签名校验等横切规则约束。commitApply 内校验协会一致、申请关闭、手机号查重与专家唯一性后，按记录是否存在分支 insert/update zp_expert_apply，非草稿时重提或新起 xhy_process 流程并写 xhy_process_log，最后落 xhy_form_answer（@Transactional）；流程回调经 DeclareClient.getRecordById 调用 xhy-declare。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @Validated 请求体 ZpExpertApply 与 @RequestUser 注入的 myUserId，调用 expertApplyService.commitApply(answers, myUserId, false) | ZpExpertApply answers, myUserId | 进入提交事务逻辑；成功返回 ResponseUtil.ok() 统一 JSON | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L131-L140` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils 校验 formPages 非空，并校验登录用户 operator 存在、未删除且 shId 与申请一致 | ZpExpertApply.formPages, XhyUser operator | 不满足时抛 ValidateException/BizException，映射业务码 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L316-L318` |
| 3 | 仅在 L321 if (apply.getId() != null) 成立时触发 | expertApplyMapper.selectByPrimaryKeyWithTenant 读取已有 zp_expert_apply，checkApplyAccess 校验记录归属并校验 applyStatus 是否已审核 | zp_expert_apply, exist | 记录不存在、跨协会、他人记录或已审核均抛 ValidateException，业务码 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L319-L323`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L211-L217` |
| 4 | 无条件（前置校验通过后执行） | getApplyDescribeByShId 经 expertApplyDescribeMapper.selectOneByExample 读 zp_expert_apply_describe，校验申请关闭与仅限会员单位 | zp_expert_apply_describe | 配置缺失、申请已关闭或非会员单位时抛 ValidateException，业务码 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L113`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L329-L334` |
| 5 | 仅在 L397 if (exist == null) 成立时触发 | expertApplyMapper.insertSelective(apply) 插入新 zp_expert_apply（applyStatus 草稿为 -1、正式提交为 0） | zp_expert_apply | 新申请记录落库 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L398-L400` |
| 6 | 仅在 L397 else !(exist == null) 成立时触发 | expertApplyMapper.updateByPrimaryKeySelective(apply) 更新已有 zp_expert_apply 记录 | zp_expert_apply | 原申请记录被覆盖更新 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L401-L403` |
| 7 | 仅在 L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) 成立时触发 | 流程重提：!processAuditing 时先 reopenForResubmit，再 audit 重新提交；内部 processMapper.updateByPrimaryKeySelective(process) 更新 xhy_process 并写 xhy_process_log | xhy_process, xhy_process_log | 申请回到原流程重新审核，保留历次审批日志 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| 8 | 仅在 L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) 成立时触发 | startExpertApplyProcess 发起流程：按 processTemplateId 回写 zp_expert_apply（expertApplyMapper.updateByPrimaryKeySelective），processMapper.insertSelective(process) 新建 xhy_process 与 xhy_process_log | xhy_process, xhy_process_log, zp_expert_apply | 按 xhy_global_process_config 中 expertApply 模板创建流程实例并绑定申请 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L430`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| 9 | 仅在 L53 if (CollUtil.isNotEmpty(nodes)) 成立时触发 | 流程回调 ProjectDeclareProcessCallback 经 DeclareClient.getRecordById 调用 /admin/declaration/server/getRecordById 查询申报记录 | DeclareClient.getRecordById, xhy-declare | 从 xhy-declare 取回申报记录参与流程节点处理 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |
| 10 | 仅在 L3094 if (exist.containsKey(pageBo.getId())) 成立时触发 | saveApplyRecord 保存申请答案：answerMapper.batchInsertSelectiveWithoutGeneratedKeys 与 answerMapper.batchUpdateSelective 批量写 xhy_form_answer | xhy_form_answer | 表单答案批量落库，提交完成返回成功 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |

### 5.2 副作用汇总

- **db_write** `zp_expert_apply`：新增或更新专家申请记录：expertApplyMapper.insertSelective(apply)（L397 if exist==null）、expertApplyMapper.updateByPrimaryKeySelective(apply)（L397 else）及 startExpertApplyProcess 回写（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403`）
- **db_write** `xhy_process`：新建或更新审批流程实例：processMapper.insertSelective(process)（L407 else）、processMapper.updateByPrimaryKeySelective(process)（L408 if !processAuditing）、processMapper.updateByExampleSelective(update,example)（L64 if result.isWait）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59`）
- **db_write** `xhy_process_log`：流程审批日志：processLogMapper.insertSelective(processLog)（L407 if 存在历史流程时写重提日志）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **db_write** `xhy_form_answer`：保存申请表单答案：answerMapper.batchInsertSelectiveWithoutGeneratedKeys、answerMapper.batchUpdateSelective、answerMapper.updateByExampleSelective（L3094 if exist.containsKey(pageBo.getId()))（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **outbound_feign** `DeclareClient.getRecordById (/admin/declaration/server/getRecordById)`：流程回调 ProjectDeclareProcessCallback 经 Feign 调用 xhy-declare 查询申报记录（L53 if CollUtil.isNotEmpty(nodes)）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **transaction** `ExpertApplyServiceImpl#commitApply`：@Transactional(rollbackFor = Exception.class) 事务边界覆盖申请写入、流程重提/发起与答案保存（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L312`）
- **event** `ApplicationEventPublisher.publishEvent`：流程节点进入/离开与终结时发布流程事件（toNodeEnteredEvent/toNodeLeftEvent/toApprovedEvent 等）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`）

### 5.3 边界条件与异常分支

- formPages 为空 → HTTP 200、业务码 447，提示请升级小程序（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314`）
- apply.id 非空但记录不存在或已删除 → HTTP 200、业务码 447，专家申请记录不存在（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L212`）
- apply.id 非空且 applyStatus 已为 1（已审核） → HTTP 200、业务码 447，记录暂不支持修改（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323`）
- 申请前言配置缺失或 applyClose 为 true → HTTP 200、业务码 447，专家申请已关闭或配置缺失（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L330-L331`）
- isDraft=false 且同手机号已有提交中或已通过的申请 → HTTP 200、业务码 447，当前手机号已提交过申请请勿重复操作（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L379-L380`）
- isDraft=true 且原流程处于审核中 → HTTP 200、业务码 447，申请正在审核中不能保存为草稿（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L393-L395`）
- 缺少必填请求参数或请求体绑定失败 → HTTP 200、业务码 443（缺参）或 445（类型/绑定错误）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestUser 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- startExpertApplyProcess、saveApplyRecord 及 reopenForResubmit 源码切片被预算截断，内部细节依据静态事实推断。
- 部分 dbOp 的 branch 由静态分析启发式传播（如 L407/L408/L3094），并非严格行锚定。
- 流程回调 nodes 的判定条件与 DeclareClient 目标服务 xhy-declare 的实现细节未在闭包内展开。
- xhy_process 多处 update 的并发控制与期望节点语义依赖 ProcessInstanceSupport 内部实现。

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

- `[L0 controller]` `com.shy.wx.controller.WxExpertApplyController#commit(com.shy.db.entity.ZpExpertApply,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L131-L140`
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

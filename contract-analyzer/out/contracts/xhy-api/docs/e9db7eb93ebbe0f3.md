# `POST /mina/process/form/audit` — 流程审批

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e9db7eb93ebbe0f3` |
| 声明路径模板 | `/${minaCp.name}/process/form/audit` |
| 解析后路径 | `/mina/process/form/audit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxOaApplyController#audit(com.shy.common.process.dto.ProcessAuditDto,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxOaApplyController.java#L115-L125` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：158） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `body` | `processAuditDto` | `com.shy.common.process.dto.ProcessAuditDto` | 是 | - |  |

#### 请求对象展开：`processAuditDto` (`com.shy.common.process.dto.ProcessAuditDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `auditStatus` | `java.lang.Integer` | 是 | NotNull |  |
| `processId` | `java.lang.Long` | 否 | - |  |
| `formId` | `java.lang.Long` | 否 | - |  |
| `formFile` | `java.lang.String` | 否 | - | 上传本身不归档，审核成功时与本次日志一同保存。 |
| `subjectId` | `java.lang.Long` | 否 | - |  |
| `nodeType` | `java.lang.String` | 否 | - |  |
| `signUrl` | `java.lang.String` | 否 | - |  |
| `auditRemark` | `java.lang.String` | 否 | - |  |
| `auditResultType` | `java.lang.String` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `auditCompany` | `java.lang.Long` | 否 | - |  |
| `isChecker` | `java.lang.Boolean` | 否 | - | 是否是专家评审校对 |
| `resultTypeId` | `java.lang.Long` | 否 | - | 项目申报-结果类型id |
| `pageAnswers` | `java.util.List<com.shy.common.bo.FormPageBo>` | 否 | - | 表单内容 |
| `pageAnswers[].id` | `java.lang.Long` | 否 | - | 入参时为pageId出参时为answerId |
| `pageAnswers[].shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `pageAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 关联主体的id |
| `pageAnswers[].flag` | `java.lang.Integer` | 否 | - | 项目申报用 tab类型，对应SubjectEnum枚举 |
| `pageAnswers[].pageName` | `java.lang.String` | 是 | NotBlank | 该页的tab名称 |
| `pageAnswers[].multiAble` | `java.lang.Boolean` | 否 | - | 此表单 tab页 是否能提交多份 |
| `pageAnswers[].sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `pageAnswers[].createTime` | `java.util.Date` | 否 | - | 创建时间 |
| `pageAnswers[].updateTime` | `java.util.Date` | 否 | - | 更新时间 |
| `pageAnswers[].deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除 |
| `pageAnswers[].recordId` | `java.lang.Long` | 否 | - |  |
| `pageAnswers[].docTemplate` | `java.lang.String` | 否 | - |  |
| `pageAnswers[].required` | `java.lang.Boolean` | 否 | - | 此页是否必须提交 |
| `pageAnswers[].scoreLimit` | `java.lang.Double` | 否 | - |  |
| `pageAnswers[].scoreMin` | `java.lang.Double` | 否 | - | 页得分下限（打分表单） |
| `pageAnswers[].nodeId` | `java.lang.Long` | 否 | - |  |
| `pageAnswers[].showType` | `java.lang.Integer` | 否 | - | 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致） |
| `pageAnswers[].pageFieldAnswers` | `java.util.List<com.shy.common.bo.PageFieldBo>` | 否 | - | tab页答案数据没有答案时返回字段数据 |
| `pageAnswers[].pageFieldAnswers[].id` | `java.lang.Long` | 否 | - | answerId |
| `pageAnswers[].pageFieldAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].userId` | `java.lang.Long` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `pageAnswers[].pageFieldAnswers[].recordId` | `java.lang.Long` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].idx` | `java.lang.Integer` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].flag` | `java.lang.Integer` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].pageName` | `java.lang.String` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].fields` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotEmpty |  |
| `pageAnswers[].pageFieldAnswers[].fields[].id` | `java.lang.Long` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].fields[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].fields[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `pageAnswers[].pageFieldAnswers[].fields[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `pageAnswers[].pageFieldAnswers[].fields[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `pageAnswers[].pageFieldAnswers[].fields[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `pageAnswers[].pageFieldAnswers[].fields[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `pageAnswers[].pageFieldAnswers[].fields[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `pageAnswers[].pageFieldAnswers[].fields[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].fields[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].fields[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `pageAnswers[].pageFieldAnswers[].fields[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `pageAnswers[].pageFieldAnswers[].fields[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `pageAnswers[].pageFieldAnswers[].fields[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `pageAnswers[].pageFieldAnswers[].fields[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `pageAnswers[].pageFieldAnswers[].fields[].sampleFileUrl` | `java.lang.String` | 否 | - | 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（31 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端流程审批接口：POST /mina/process/form/audit 接收 ProcessAuditDto，@Idempotent 防重、/mina 匿名准入、@LoginInfo 主体，服务端用登录身份覆盖 shId/userId。事务内 prepareAudit 校验流程/租户/审核中状态/节点/时效/操作权限/节点表单，再写 xhy_form_answer 与 xhy_process_log，pipelineEngine 推进节点并按条件写 xhy_process、发事件；项目申报回调还会 Feign 读 DeclareClient.getRecordById。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | @PostMapping /audit 且 @Idempotent 防重：@RequestBody @Validated 接收 ProcessAuditDto，用登录主体覆盖 setShId/setUserId 后调 processService.audit，最后 ResponseUtil.ok() | POST /mina/process/form/audit, ProcessAuditDto, XhyPrincipal | 成功返回 HTTP 200、业务码 0；并发重复提交被幂等锁拦截 | `xhy-api/src/main/java/com/shy/wx/controller/WxOaApplyController.java#L115-L125`, `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64` |
| 2 | 无条件（前置校验通过后执行） | ProcessServiceImpl.audit 委托 processAuditService.audit；ProcessAuditServiceImpl.audit 在 @Transactional(rollbackFor=Exception.class) 内记录入参日志后转 ProcessApplicationService.audit | ProcessAuditServiceImpl.audit, ProcessApplicationService.audit | 表单答案、审批日志与流程推进纳入同一事务，异常整体回滚 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L350-L353`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46-L51` |
| 3 | 无条件（前置校验通过后执行） | prepareAudit 用 processMapper.selectByPrimaryKey 读 xhy_process、processNodeMapper.selectByPrimaryKey 读节点，断言流程存在、租户一致、requireAuditing 通过、非 END、userId>0、curNodeId 与 nodeType 匹配 | xhy_process, xhy_process_node | 任一断言失败返回 HTTP 200、业务码 447（如「流程不存在！」「流程已结束，不能再审批！」「节点类型错误」） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L521-L552`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53` |
| 4 | 无条件（前置校验通过后执行） | checkAudit 按 curNode.startTime/endTime 校验审批时效；专家评审与 FINAL_COMMENT 节点跳过；adminService.getByUserId 判 isAdmin>=3 免检；其余调 operateUserResolverRegistry.canAudit | xhy_process_node, xhy_admin | 越权或非审批时段返回 HTTP 200、业务码 447（「审批还未开始！」「审批已结束！」「没有操作权限」） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L449-L492` |
| 5 | 无条件（前置校验通过后执行） | validateNodeFormSubmission 校验普通节点表单：节点 formId 与入参一致、审核表模板必填、formFile 为可信存储 URL，formService.getForm 读 xhy_form | xhy_form, ProcessAuditDto | 配置变更、缺审核表或非法文件返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L554-L580`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| 6 | 仅在 L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) 成立时触发（L3094 if (exist.containsKey(pageBo.getId())) 决定插入还是更新） | formService.saveAnswer(FormBo)：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 写 xhy_form_answer，并回填 score/remark/signUrl | xhy_form_answer, FormBo | 节点页面答案落库；任何异常触发整笔事务回滚 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L304-L319`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 7 | 表单答案保存完成（或无需保存）后顺序执行 | genProcessLog 组装日志实体后 processLogSupport.addAuditLog 调 processLogMapper.insertSelective(processLog) 写 xhy_process_log | xhy_process_log, processLogMapper.insertSelective | 新增一条审批日志并作为 ProcessAuditResultVo.processLog 返回 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L36-L41`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L321-L344` |
| 8 | 仅在 L53 if (CollUtil.isNotEmpty(nodes)) 成立时触发 | runAuditPipeline 先按 processType 取回调 prepareAuditDto 回填业务信息，项目申报回调在此调 DeclareClient.getRecordById 读 /admin/declaration/server/getRecordById | DeclareClient.getRecordById, /admin/declaration/server/getRecordById | 从 xhy-declare 读回申报记录用于业务回填（只读远调） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |
| 9 | 仅在 L73 if (expectedNodeId == null) 或 L64 if (result.isWait()) 成立时触发 | pipelineEngine.execute 按节点类型分发 NodeHandler，经 ProcessInstanceSupport.transitProcess 落库 xhy_process：expectedNodeId 为空走 processMapper.updateByPrimaryKeySelective，否则带 id/shId/nodeId/AUDITING 条件走 updateByExampleSelective | xhy_process, ProcessPipelineEngine.execute, ProcessNodeTransition | 流程节点与状态推进一步；影响行数为 0 时抛「流程已被他人处理，请刷新后重试！」 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L62-L94`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L130-L148` |
| 10 | 仅在流程终止、节点进入或节点离开等事件判定命中时触发 | eventPublisher.publishEvent 发布审批结果与节点事件（ctx.toApprovedEvent / toRejectedEvent / toNodeEnteredEvent / toNodeLeftEvent） | ApplicationEventPublisher.publishEvent, ProcessApprovedEvent | 触发下游回调/通知等监听器处理 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171` |
| 11 | 无条件（前置校验通过后执行） | 返回 ProcessAuditResultVo（含 processLog 与 nextNode），控制器以 ResponseUtil.ok() 包装 | ProcessAuditResultVo, ResponseUtil.ok | HTTP 200、业务码 0 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L124-L127`, `xhy-api/src/main/java/com/shy/wx/controller/WxOaApplyController.java#L123-L124` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 新增、batchUpdateSelective(updateList)/updateByExampleSelective(answer,example) 更新节点页面答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **db_write** `xhy_process`：ProcessInstanceSupport.transitProcess 内 processMapper.updateByPrimaryKeySelective(process)（expectedNodeId 为空）与 processMapper.updateByExampleSelective(update,example)（带 nodeId/AUDITING 乐观条件）推进流程（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog) 新增审批日志（含节点、操作人、审核结果与审核表文件）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **outbound_feign** `DeclareClient.getRecordById (/admin/declaration/server/getRecordById)`：项目申报流程回调读取 xhy-declare 申报记录（仅读）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **transaction** `ProcessAuditServiceImpl.audit / ProcessApplicationService.audit`：@Transactional(rollbackFor=Exception.class) 包住表单答案、审批日志与流程节点推进（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46`）
- **event** `ApplicationEventPublisher.publishEvent`：发布审批通过/驳回、节点进入/离开及流程终止事件（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`）
- **redis** `FIELD_OPTION_COUNT 选项计数`：diff<0 时 redisUtil.get 校验「数量已满」，diff!=0 时 redisUtil.incr(key,diff) 增减选项计数（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 流程不存在或流程 shId 与入参一致但查询为空（跨租户 processId） → 返回 HTTP 200、业务码 447，提示「流程不存在！」（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523-L524`）
- 流程已通过/已驳回/已终止，或当前节点为 END → 返回 HTTP 200、业务码 447（「流程已结束，不能再审批！」）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533`）
- 当前节点不存在、操作人 userId 缺失/<=0、curNodeId 与流程节点不符或 nodeType 不匹配 → 返回 HTTP 200、业务码 447（「未找到当前节点！」「请输入操作人信息」「与流程所处节点不匹配，请检查是否重复提交！」「节点类型错误」）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531-L547`）
- 当前节点 startTime 晚于当前时间或 endTime 早于当前时间 → 返回 HTTP 200、业务码 447（「审批还未开始！」或「审批已结束！」）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457`）
- 非超管且 operateUserResolverRegistry.canAudit 判定当前用户不在节点操作人候选内 → 返回 HTTP 200、业务码 447（「没有操作权限」）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491`）
- 节点表单配置变更、配置审核表模板但未上传、上传文件不可信或当前节点不支持上传 → 返回 HTTP 200、业务码 447（「节点表单配置已变更，请刷新后重试」「请上传审核表」「请上传有效的审核表单文件」等）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557-L578`）
- 流程在本次落库前已被他人推进（乐观条件更新影响 0 行） → 返回 HTTP 200、业务码 447（「流程已被他人处理，请刷新后重试！」）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54`）
- @LoginInfo 登录主体注入失败（无登录上下文/无权限） → 返回 HTTP 200、业务码 426（NoAuthorityException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- ProcessCallbackRegistry 与 ProcessPipelineEngine.execute 源码切片被截断，节点分发与自动跳过（NodeResult.skip）细节未展开。
- xhy_form_answer 走插入还是更新取决于 L3094 exist.containsKey(pageBo.getId())，其数据来源与字段级合并规则未展开。
- DeclareClient.getRecordById 的超时、重试与失败降级策略未在闭包内。
- 事件 toApprovedEvent/toRejectedEvent 的下游监听器（消息通知、业务回调）副作用未在闭包内。
- validateNodeFormSubmission 仅约束普通节点表单，专家评分与其它业务表单规则未在闭包内展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `write` (DML) | `xhy_process_log` | 无条件 | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_form_page` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |
| `read` (SELECT) | `xhy_form_field` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | L82 if (nextNode == null) | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_form_field` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_global_form_config` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `read` (SELECT) | `xhy_oa_apply` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `oaApplyMapper.selectByPrimaryKey(process.getSubjectId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85` |
| `read` (SELECT) | `xhy_process_log` | L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117` |
| `read` (SELECT) | `xhy_member_offer` | L160 if (isOffer) | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_admin_user_role` | 无条件 | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |
| `read` (SELECT) | `xhy_form_field` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(curNode == null,"未找到当前节点！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(auditDto.getUserId() == null \|\| auditDto.getUserId() <= 0,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L32 if (!isAuditing(process)) | `new ValidateException(message)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | `new ValidateException("审批还未开始！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | `new ValidateException("审批已结束！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | `AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | `AssertUtils.error(form == null \|\| Boolean.TRUE.equals(form.getDeleted()) \|\| !Objects.equals(form.getShId(),process.getShId()) \|\| !Objects.equals(form.getUseTo()...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | `AssertUtils.error(dto.getFormFile().length() > 1024 \|\| !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `AssertUtils.error(formBo.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | `AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3068 if (pageMultiNum > multiLimit) | `new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName()))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | `new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L76 if (type == null) | `new ValidateException("未知的节点类型: " + nodeTypeCode)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L80 if (handler == null) | `new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (depth++ > MAX_TRANSIT_DEPTH) | `new ValidateException("一次性节点跳过链过深，可能存在环形引用！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/158 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxOaApplyController#audit(com.shy.common.process.dto.ProcessAuditDto,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/wx/controller/WxOaApplyController.java#L115-L125`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L350-L353`
- `[L2 service]` `com.shy.db.service.impl.ProcessAuditServiceImpl#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46-L51`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#prepareAudit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L521-L552`
- `[L4 other]` `com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation#getProcess()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L652-L654`
- `[L4 other]` `com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation#getCurrentNode()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L656-L658`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#auditWithProcessLog(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L304-L319`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#runAuditPipeline(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L130-L148`
- `[L5 component]` `com.shy.db.service.support.ProcessInstanceSupport#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessStatusGuard#requireAuditing(com.shy.db.entity.XhyProcess,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L30-L35`
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getNodeById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#checkAudit(com.shy.db.entity.XhyProcess,java.lang.Long,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L449-L492`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#validateNodeFormSubmission(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L554-L580`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#genProcessLog(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L321-L344`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswer(com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100`（条件：`L306 if (CollUtil.isNotEmpty(dto.getPageAnswers()))`）
- `[L5 component]` `com.shy.db.service.support.ProcessLogSupport#addAuditLog(com.shy.db.entity.XhyProcessLog)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L36-L41`
- `[L5 component]` `com.shy.db.process.callback.ProjectDeclareProcessCallback#prepareAuditDto(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L40-L59`
- `[L5 component]` `com.shy.db.process.pipeline.ProcessCallbackRegistry#get(int)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessCallbackRegistry.java#L55-L57`
- `[L5 component]` `com.shy.db.process.pipeline.ProcessPipelineEngine#execute(com.shy.db.process.pipeline.ProcessContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44-L95`
- `[L6 other]` `com.shy.db.process.pipeline.ProcessStatusGuard#isAuditing(com.shy.db.entity.XhyProcess)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L24-L28`
- `[L6 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L6 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#canAudit(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L65-L76`
- `[L6 service]` `com.shy.db.process.pipeline.ProcessApplicationService#isOrdinaryNodeForm(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L582-L588`

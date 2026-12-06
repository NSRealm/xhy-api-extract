# `POST /server/process/stop` — stop

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e828dce94afc25bf` |
| 声明路径模板 | `/server/process/stop` |
| 解析后路径 | `/server/process/stop` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#stop(com.shy.common.process.dto.ProcessAuditDto)` |
| 声明返回类型 | `java.lang.Integer` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L196-L200` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |
| 内部 Feign 调用方 | `ProcessClient.stop(com.shy.common.process.dto.ProcessAuditDto)` |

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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（6 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "integer",
    "null"
  ]
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `write` (DML) | `xhy_process_log` | 无条件 | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | 无条件 | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getProcessId() == null,"流程ID不能为空")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L195` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L198` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getShId() != null && !Objects.equals(dto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(operator == null,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L205` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L32 if (!isAuditing(process)) | `new ValidateException(message)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L193`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L68`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#stop(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L196-L200`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L355-L358`
- `[L2 service]` `com.shy.db.service.impl.ProcessAuditServiceImpl#adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L55-L61`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L185-L219`
- `[L4 component]` `com.shy.db.service.support.ProcessInstanceSupport#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`
- `[L4 other]` `com.shy.db.process.pipeline.ProcessStatusGuard#requireAuditing(com.shy.db.entity.XhyProcess,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L30-L35`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#dealSpecialStop(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L221-L241`
- `[L4 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateIdAndNodeType(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1413-L1419`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#genProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcessNode,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L346-L363`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessTerminationService#finishManually(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L52-L71`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessStatusGuard#isAuditing(com.shy.db.entity.XhyProcess)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L24-L28`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L243-L257`
- `[L5 component]` `com.shy.db.service.support.ProcessLogSupport#addAuditLog(com.shy.db.entity.XhyProcessLog)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L36-L41`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessTerminationService#applyState(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,int,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L73-L86`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessContext#toApprovedEvent(java.lang.Object,java.lang.String,java.lang.Boolean)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessContext.java#L174-L185`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessContext#toRejectedEvent(java.lang.Object,java.lang.String,java.lang.Boolean)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessContext.java#L187-L198`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L6 component]` `com.shy.db.service.support.ProcessInstanceSupport#transitProcess(com.shy.db.entity.XhyProcess,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L62-L94`

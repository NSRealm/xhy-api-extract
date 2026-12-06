# `POST /admin/oa/apply/submit` — 表单提交

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `db37cdee6b3e7d55` |
| 声明路径模板 | `/admin/oa/apply/submit` |
| 解析后路径 | `/admin/oa/apply/submit` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminOaApplyController#submit(com.shy.db.vo.ProcessFormSubmitVo,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOaApplyController.java#L55-L64` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：122） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `processFormSubmitVo` | `com.shy.db.vo.ProcessFormSubmitVo` | 是 | - |  |

#### 请求对象展开：`processFormSubmitVo` (`com.shy.db.vo.ProcessFormSubmitVo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `applyId` | `java.lang.Long` | 否 | - |  |
| `auditNodeId` | `java.lang.Long` | 否 | - |  |
| `userId` | `java.lang.Long` | 是 | NotNull | 申请用户ID |
| `processFormId` | `java.lang.Long` | 是 | NotNull | 表单ID |
| `applyBranchId` | `java.lang.Integer` | 否 | - | 发起分会id：由 Controller 从登录身份的当前机构填入，前端不可指定。 |
| `formAnswers` | `com.shy.db.entity.XhyFormAnswer` | 否 | - |  |
| `formAnswers.id` | `java.lang.Long` | 否 | - | 动态表单答案记录id |
| `formAnswers.shId` | `java.lang.Integer` | 否 | - | 协会id |
| `formAnswers.formId` | `java.lang.Long` | 否 | - | 动态表单id |
| `formAnswers.pageId` | `java.lang.Long` | 否 | - | 动态表单pageId |
| `formAnswers.idx` | `java.lang.Integer` | 否 | - | 当页允许多次提交时，页内多个答案数组下标，从1开始 |
| `formAnswers.userId` | `java.lang.Long` | 否 | - |  |
| `formAnswers.recordId` | `java.lang.Long` | 否 | - | 动态表单关联业务记录Id |
| `formAnswers.score` | `java.lang.Double` | 否 | - |  |
| `formAnswers.createTime` | `java.util.Date` | 否 | - |  |
| `formAnswers.updateTime` | `java.util.Date` | 否 | - |  |
| `formAnswers.deleted` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers.answer` | `java.util.Map<java.lang.String,java.util.List<com.shy.common.bo.FormAnswerItem>>` | 否 | - |  |
| `formAnswers.answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - | 表单内容 用于接收前端传参 |
| `formAnswers.answers[].id` | `java.lang.Long` | 否 | - |  |
| `formAnswers.answers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formAnswers.answers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `formAnswers.answers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `formAnswers.answers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `formAnswers.answers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `formAnswers.answers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `formAnswers.answers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `formAnswers.answers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers.answers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers.answers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `formAnswers.answers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `formAnswers.answers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers.answers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `formAnswers.answers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `formAnswers.answers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `formAnswers.answers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `formAnswers.answers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `formAnswers.answers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `formAnswers.answers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `formAnswers.answers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `formAnswers.answers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `formAnswers.answers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `formAnswers.answers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `formAnswers.answers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `formAnswers.answers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `formAnswers.answers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `formAnswers.answers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `formAnswers.answers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `formAnswers.answers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `formAnswers.answers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `formAnswers.answers[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `formAnswers.answers[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `formAnswers.answers[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `formAnswers.answers[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `formAnswers.answers[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `formAnswers.answers[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `formAnswers.answers[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `formAnswers.answers[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `formAnswers.answers[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（18 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 OA 表单提交接口（POST /admin/oa/apply/submit），要求管理端登录主体、签名校验与 @Idempotent 幂等锁，租户与发起分会取自登录身份。控制器按登录分会覆盖 applyBranchId 后调用 OaApplyServiceImpl.submit：先按 shId 读取并校验 xhy_oa_template，再保存动态表单答案（写 xhy_form_answer）、插入申请记录 xhy_oa_apply，随后启动流程写 xhy_process 与 xhy_process_log，最后回填 processId；整体处于事务中。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @Validated ProcessFormSubmitVo 与 @LoginInfo XhyPrincipal，@Idempotent 触发并发防重锁；按 resolveApplyBranchId 用登录身份 adminBranch 覆盖 applyBranchId（忽略前端传值）后调用 oaApplyService.submit。 | AdminOaApplyController#submit, ProcessFormSubmitVo | 返回 ResponseUtil.ok()，业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOaApplyController.java#L55-L64` |
| 2 | 无条件（前置校验通过后执行） | 按 shId 是否为空分别调用 templateMapper.selectByPrimaryKey 或 selectByPrimaryKeyWithTenant 读取 xhy_oa_template 流程模板，再用 AssertUtils.notNull(processForm, 表单) 校验模板存在。 | xhy_oa_template, templateMapper.selectByPrimaryKeyWithTenant | 模板为空时抛 ValidateException（HTTP 200、业务码 447，提示“表单”） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L208-L212` |
| 3 | 无条件（前置校验通过后执行） | SequenceUtils.getLongSequence 生成 applyId 并组装 xhyOaApply；formService.getFieldPropertyAnswer 读 xhy_form_field 取固定字段答案，ReflectUtils.setProps 反射赋值，失败抛 ValidateException（参数保存错误）。 | xhy_form_field, ReflectUtils.setProps | 组装出带 applyId/applyTemplateId/shId/applyUser 的申请实体 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L215-L228`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| 4 | 无条件（前置校验通过后执行） | formService.saveAnswers 校验 recordId/shId/formId/answers 非空（失败抛 447）；checkUniqueField 做字段唯一性校验，重复提交时断言失败抛 447。 | FormServiceImpl.saveAnswers, xhy_form_field | 通过校验继续保存；校验失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3240` |
| 5 | 无条件（前置校验通过后执行） | getAnsByRecordId 调 answerMapper.selectByExample 读取 xhy_form_answer 已有答案，fillAnswerFields 读 xhy_form_field 字段定义并处理子表单答案，为按页写回做准备。 | xhy_form_answer, xhy_form_field | 得到按页分组的现存答案与字段元数据 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3243-L3245` |
| 6 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | 按页写回动态答案：exist 命中页 doUpdatePageAns 调 answerMapper.updateByExampleSelective/batchUpdateSelective 更新，未命中页 doAddPageAns 调 answerMapper.batchInsertSelectiveWithoutGeneratedKeys 插入 xhy_form_answer。 | xhy_form_answer, answerMapper.updateByExampleSelective, answerMapper.batchInsertSelectiveWithoutGeneratedKeys | 动态表单答案持久化到 xhy_form_answer | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 7 | 无条件（前置校验通过后执行） | applyMapper.insertSelective(processFormApply) 写入 xhy_oa_apply 申请记录，branch_id 取登录分会（空则置 0），保证流程首节点能读到发起分会。 | xhy_oa_apply, applyMapper.insertSelective(processFormApply) | 生成 OA 申请记录 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L240-L242` |
| 8 | 无条件（前置校验通过后执行） | applicationService.start 在事务内启动流程：ProcessInstanceSupport.addProcess 调 processMapper.insertSelective 写 xhy_process，ProcessLogSupport 调 processLogMapper.insertSelective 写启动日志到 xhy_process_log。 | xhy_process, xhy_process_log | 返回新建流程实例 XhyProcess | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386-L398`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| 9 | 仅在 L64 if (result.isWait()) 成立时触发 | ProcessPipelineEngine.execute 推进流程节点，transitProcess 中结果等待时调 processMapper.updateByExampleSelective(update, example) 更新 xhy_process。 | xhy_process, processMapper.updateByExampleSelective | 流程实例状态/当前节点按等待节点更新 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| 10 | 仅在 L73 if (expectedNodeId == null) 成立时触发 | transitProcess 中 expectedNodeId 为空时调 processMapper.updateByPrimaryKeySelective(process) 按主键更新 xhy_process 的当前节点与状态。 | xhy_process, processMapper.updateByPrimaryKeySelective | 流程实例当前节点落库 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| 11 | 无条件（前置校验通过后执行） | 流程启动返回后回填 processId，applyMapper.updateByPrimaryKeySelective(processFormApply) 更新 xhy_oa_apply 的流程关联。 | xhy_oa_apply, applyMapper.updateByPrimaryKeySelective(processFormApply) | 申请记录与流程实例关联完成 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L254` |

### 5.2 副作用汇总

- **db_write** `xhy_oa_apply`：applyMapper.insertSelective(processFormApply) 插入申请记录；流程启动后 applyMapper.updateByPrimaryKeySelective(processFormApply) 回填 processId（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L242`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L254`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / updateByExampleSelective / batchUpdateSelective 按页写入或更新动态表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`）
- **db_write** `xhy_process`：processMapper.insertSelective(process) 启动时插入流程实例；transitProcess 中 processMapper.updateByPrimaryKeySelective / updateByExampleSelective 更新流程状态（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog) 写流程启动与流转日志（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **transaction** `OaApplyServiceImpl#submit`：@Transactional(rollbackFor=Exception.class) 包裹提交；FormServiceImpl.saveAnswers、ProcessApplicationService.start、ProcessPipelineEngine.execute 均在同一事务链路内回滚（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L205`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`）
- **event** `UserPersonInfoSyncEvent`：SpringUtil.publishEvent(new UserPersonInfoSyncEvent(...)) 在 updateUserInfo 分支触发用户资料同步事件（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）
- **redis** `FIELD_OPTION_COUNT 选项计数缓存`：表单字段读取时 redisUtil.get 读选项已选计数，FormServiceImpl 中 redisUtil.incr 更新选项计数（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 提交主体/租户上下文缺失或 @LoginInfo 解析失败 → 返回 HTTP 200、业务码 426（上下文注入缺失，GlobalExceptionHandler 处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 按 id 查不到流程模板（processForm 为空） → 返回 HTTP 200、业务码 447，提示表单不存在（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L212`）
- 反射填充申请固定字段异常 → 返回 HTTP 200、业务码 447，提示“参数保存错误”（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L228`）
- 表单答案 recordId/shId/formId/answers 为空 → 返回 HTTP 200、业务码 447（对应断言提示）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3235`）
- 字段唯一性校验不通过（L3238 分支命中且 pass=false） → 返回 HTTP 200、业务码 447，提示“您已提交，请勿重复提交”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3238-L3240`）
- 流程未找到开始节点、下一节点或节点类型未注册 → 返回 HTTP 200、业务码 447，提示检查流程配置（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70`）
- 流程已被他人处理（transitProcess 返回 false）或节点环路过深 → 返回 HTTP 200、业务码 447，提示刷新后重试或检查环形引用（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97`）
- 选项计数器已满（count+diff<0 分支） → 返回 HTTP 200、业务码 447，提示“数量已满”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`）

### 5.4 静态不可判定 / 待核实项

- xhy_form_answer#getByConditions 动态 SQL（XML#L42-48）与字段唯一性校验的完整 SQL 未展开。
- saveAnswers 中 doUpdatePageAns/doAddPageAns/updateUserInfoByAnswers 切片被截断，内部细节按调用点推断。
- @Idempotent 幂等键的组成与过期时间由 IdempotentKeyUtil 动态生成，digest 未明确。
- 流程引擎各 NodeHandler 分发逻辑被截断，节点级副作用未逐条核实。
- UserPersonInfoSyncEvent 的下游监听器与同步行为未在 digest 展示。
- Redis 选项计数缓存的键格式、TTL 与一致性策略未完整展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_oa_template` | 无条件 | `templateMapper.selectByPrimaryKey(processFormSubmitVo.getProcessFormId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L209` |
| `read` (SELECT) | `xhy_oa_template` | 无条件 | `templateMapper.selectByPrimaryKeyWithTenant(processFormSubmitVo.getProcessFormId(),processFormSubmitVo.getShId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L210` |
| `write` (DML) | `xhy_oa_apply` | 无条件 | `applyMapper.insertSelective(processFormApply)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L242` |
| `write` (DML) | `xhy_oa_apply` | 无条件 | `applyMapper.updateByPrimaryKeySelective(processFormApply)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L254` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_process` | 无条件 | `processMapper.insertSelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `write` (DML) | `xhy_process_log` | 无条件 | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_oa_apply` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `oaApplyMapper.selectByPrimaryKey(process.getSubjectId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `read` (SELECT) | `xhy_process_log` | L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117` |
| `read` (SELECT) | `xhy_member_offer` | L160 if (isOffer) | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_admin_user_role` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(processForm,"表单")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L212` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("参数保存错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L228` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | `new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L76 if (type == null) | `new ValidateException("未知的节点类型: " + nodeTypeCode)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L80 if (handler == null) | `new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (depth++ > MAX_TRANSIT_DEPTH) | `new ValidateException("一次性节点跳过链过深，可能存在环形引用！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L77 if (operatorUserIds.isEmpty()) | `new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType()))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L205`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/122 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminOaApplyController#submit(com.shy.db.vo.ProcessFormSubmitVo,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminOaApplyController.java#L55-L64`
- `[L1 controller]` `com.shy.admin.controller.AdminOaApplyController#resolveApplyBranchId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminOaApplyController.java#L76-L81`
- `[L1 service]` `com.shy.db.service.impl.OaApplyServiceImpl#submit(com.shy.db.vo.ProcessFormSubmitVo)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L204-L256`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldPropertyAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442`
- `[L2 other]` `com.shy.common.util.ReflectUtils#setProps(java.util.Map,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`
- `[L2 service]` `com.shy.db.process.pipeline.ProcessApplicationService#start(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldPropertyAnswer(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1444-L1447`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#fillAnswerFields(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealSubFormAnswer(java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3287-L3299`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doUpdatePageAns(java.util.List,java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3498-L3552`（条件：`L3254 if (exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doAddPageAns(java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3301-L3310`（条件：`L3254 else !(exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateUserInfoByAnswers(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5186-L5222`（条件：`L3260 if (updateUserInfo)`）
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#prepareStart(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L614-L632`
- `[L3 other]` `com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation#getProcess()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L670-L672`
- `[L3 other]` `com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation#getStartNode()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L674-L676`
- `[L3 component]` `com.shy.db.service.support.ProcessInstanceSupport#addProcess(com.shy.db.entity.XhyProcess)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L36-L46`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#genProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcessNode,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L346-L363`

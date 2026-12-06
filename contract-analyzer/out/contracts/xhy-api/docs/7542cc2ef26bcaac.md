# `POST /mina/wx/questionnaire/questionnaireCommit` — 提交问卷

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `7542cc2ef26bcaac` |
| 声明路径模板 | `/${minaCp.name}/wx/questionnaire/questionnaireCommit` |
| 解析后路径 | `/mina/wx/questionnaire/questionnaireCommit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxQuestionnaireController#questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java#L114-L124` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：105） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `body` | `record` | `com.shy.db.entity.ZpQuestionnaireCommitRecord` | 是 | - |  |
| `queryOrForm` | `wx_user_openid` | `java.lang.String` | 是 | - |  |

#### 请求对象展开：`record` (`com.shy.db.entity.ZpQuestionnaireCommitRecord`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `questionnaireId` | `java.lang.Integer` | 是 | NotNull |  |
| `timeUsed` | `java.lang.Integer` | 否 | - | 答题用时，单位秒，由前端按本次打开计时后提交；每次提交（含再次提交、覆盖提交）重新写入 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `formId` | `java.lang.Long` | 否 | - |  |
| `answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotNull |  |
| `answers[].id` | `java.lang.Long` | 否 | - |  |
| `answers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `answers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `answers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `answers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `answers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `answers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `answers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `answers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `answers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `answers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `answers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `answers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `answers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `answers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `answers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `answers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `answers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `answers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `answers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `answers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `answers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `answers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `answers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `answers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `answers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `answers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `answers[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `answers[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `answers[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `answers[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `answers[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `answers[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `answers[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `answers[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `answers[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `answers[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `answers[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `answers[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `answers[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `answers[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |
| `answers[].formParamLimit.statFormula` | `java.lang.String` | 否 | - | 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod |
| `answers[].formParamLimit.autoCalcFormula` | `java.lang.String` | 否 | - | 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `401` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（21 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 401
    },
    "errmsg": {
      "const": "登录过期！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序端「提交问卷」写接口（POST），/mina 匿名准入叠加 Bearer/内网免登、请求签名防重放与 @Idempotent(uniqSufIdx={1}) 幂等锁。用 wx_user_openid 查 zp_login 换身份，再校验问卷有效期、参与角色、指定人员、编辑归属、唯一字段与覆盖提交，事务内写 zp_questionnaire_commit_record 并 saveAnswers 落 xhy_form_answer。事务后 addAttendAndPoint 写 xhy_user_attend、xhy_point，另有异步积分、用户信息同步事件与 Redis 选项计数，无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestBody @Validated record 与 wx_user_openid 并加 @Idempotent(uniqSufIdx={1}) 幂等锁；loginService.getByOpenId 调 loginMapper.selectByExampleLimitOne(example) 读 zp_login，为空返回 401 | zp_login, wx_user_openid | 缺 openid 返回 443；无登录记录返回 HTTP 200、业务码 401 并终止 | `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java#L114-L122`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97` |
| 2 | 无条件（前置校验通过后执行） | questionnaireMapper.selectByPrimaryKey(record.getQuestionnaireId()) 读 zp_questionnaire；不存在抛 447「问卷不存在!」，已过期或 publish_status=0 抛 447「该问卷已过期」 | zp_questionnaire | 校验不通过抛 ValidateException，业务码 447 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2282-L2290` |
| 3 | 仅在 L2291 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) 成立时触发 | memberId 为 0 时 memberUserService.getMemberInfoByUserId(userId) 读 xhy_member_user 联查 xhy_member 取成员，仍为 0 抛 447「无提交权限」 | xhy_member_user, xhy_member | 抛 447 终止提交 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2291-L2296`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-L28` |
| 4 | 仅在 L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) 成立时触发 | 校验 userId != 0，再 userService.getById 经 userMapper.selectByPrimaryKey 读 xhy_user，用户为空或 username 为空抛 447「请先完善基本信息！」 | xhy_user | 未登录抛 447「请先登录！」，信息不完整抛 447 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2298-L2302`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 5 | 仅在 L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) 成立时触发 | checkCommitUser 读 xhy_questionnaire_user 指定人员清单（getQuestionnaireUsers），清单非空且不含当前 userId 时抛 447「您没有权限提交，请联系秘书处！」 | xhy_questionnaire_user | 数据上报问卷限定人员提交，其他人被拒绝 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042` |
| 6 | 仅在 L2307 if (record.getId() != null) 成立时触发 | 编辑提交时 commitRecordMapper.selectByPrimaryKeyWithTenant(record.getId(), shId) 读 zp_questionnaire_commit_record 校验归属，记录不存在或问卷不匹配抛 447；不允许修改再抛 447 | zp_questionnaire_commit_record | 抛 447「未找到提交记录！」或「该问卷不允许修改已提交记录」 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2307-L2313` |
| 7 | 仅在 L2316 if (userId != null && userId > 0) 成立时触发 | formService.checkUniqueField 经 getByConditions 用 answerMapper.getByConditions(动态 XML) 查 xhy_form_answer 做唯一字段校验，不可重复时抛 447「您已提交，请勿重复提交」 | xhy_form_answer | 唯一字段命中即拒绝重复提交 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2315-L2319`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4436-L4442` |
| 8 | 仅在 L2322 if (isCoverEnabled(questionnaire) && userId != null && userId > 0) 成立时触发 | getRecordByUserId 调 commitRecordMapper.selectByExampleLimitOne(example) 查已有提交记录；存在时校验 isAllowModify，允许则复用其 id 改为覆盖提交 | zp_questionnaire_commit_record | coverResubmit 标记为 true，后续走 update 分支；不允许修改抛 447 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2321-L2331`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1669-L1674` |
| 9 | 仅在 L2341 if (record.getId() == null) 成立时触发 | transactionTemplate 内用 SequenceUtils.getLongSequence() 生成 id 并回填时间/openId/timeUsed 后 commitRecordMapper.insertSelective(record) 写 zp_questionnaire_commit_record | zp_questionnaire_commit_record | 新增一条提交记录，获取新主键 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2341-L2347` |
| 10 | 仅在 L2341 else !(record.getId() == null) 成立时触发 | transactionTemplate 内回填 updateTime/timeUsed 后 commitRecordMapper.updateByPrimaryKeySelective(record) 更新 zp_questionnaire_commit_record | zp_questionnaire_commit_record | 覆盖更新既有提交记录 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2348-L2352` |
| 11 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | 事务内 formService.saveAnswers(answer, false) 落答卷：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 批量写 xhy_form_answer | xhy_form_answer | 答案按字段是否已存在分别插入或更新 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 12 | 仅在 L163 if (existing != null) 或 L988 if (typeEnum != null) 或 L104 if (score != 0) 成立时触发 | 事务提交后 addAttendAndPoint：userAttendMapper.updateByPrimaryKeySelective(existing)/insertSelective(attend) 写 xhy_user_attend，再 pointMapper.insertSelective(record) 按积分规则写 xhy_point | xhy_user_attend, xhy_point | 生成或合并报名记录并发放问卷积分 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |

### 5.2 副作用汇总

- **db_write** `zp_questionnaire_commit_record`：commitRecordMapper.insertSelective(record) 新增或 commitRecordMapper.updateByPrimaryKeySelective(record) 覆盖更新问卷提交记录（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2347`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2352`）
- **db_write** `xhy_form_answer`：formService.saveAnswers 内 answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 批量写入表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **db_write** `xhy_user_attend`：userAttendMapper.updateByPrimaryKeySelective(existing) 合并或 userAttendMapper.insertSelective(attend) 新增报名记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183`）
- **db_write** `xhy_point`：pointMapper.insertSelective(record) 发放问卷提交积分（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106`）
- **transaction** `FormServiceImpl.saveAnswers / transactionTemplate`：saveAnswers 使用 @Transactional(rollbackFor=Exception.class)；提交记录与表单答案写入由 transactionTemplate.execute 包裹（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2340`）
- **event** `UserPersonInfoSyncEvent`：SpringUtil.publishEvent(new UserPersonInfoSyncEvent(...)) 发布用户个人信息同步事件（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）
- **redis** `FIELD_OPTION_COUNT 选项计数`：redisUtil.get 读取、redisUtil.incr 自增表单选项提交计数，用于选项名额控制（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- wx_user_openid 未匹配到 zp_login（按 openid 与 shId 查询） → 返回 HTTP 200、业务码 401（ResponseUtil.unauthorized），不执行问卷提交（`xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java#L118-L121`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`）
- record.questionnaireId 对应问卷不存在 → 返回 HTTP 200、业务码 447，提示「问卷不存在!」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2283-L2285`）
- 问卷已过 end_time 或 publish_status=0 → 返回 HTTP 200、业务码 447，提示「该问卷已过期」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2287-L2289`）
- partakeRole=1 且无法解析到成员（memberId 仍为 0） → 返回 HTTP 200、业务码 447，提示「无提交权限」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2291-L2296`）
- partakeRole=3 且 userId=0（未登录）或用户信息 username 为空 → 返回 HTTP 200、业务码 447，提示「请先登录！」或「请先完善基本信息！」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2298-L2301`）
- record.id 非空但记录不存在/不属于该问卷，或问卷不允许修改 → 返回 HTTP 200、业务码 447，提示「未找到提交记录！」或「该问卷不允许修改已提交记录」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2307-L2312`）
- 唯一性字段与已有答卷重复（checkUniqueField 返回 false） → 返回 HTTP 200、业务码 447，提示「您已提交，请勿重复提交」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2316-L2318`）
- 只允许提交一次（cover）且已存在记录但问卷不允许修改 → 返回 HTTP 200、业务码 447，提示「该问卷不允许修改已提交记录」（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2325-L2327`）

### 5.4 静态不可判定 / 待核实项

- digest 提示源码切片仅保留 24/101 个核心方法，saveAnswers 与 addAttendAndPoint 内部实现被截断，答案拆分与积分发放的完整条件链无法静态确认。
- @TaskExecute(taskType=SystemMessageTypeEnum.QUESTIONNAIRE) 与 @Async 积分发放的执行时机、消息内容未包含在切片中。
- ZpQuestionnaireCommitRecord 的 @Validated 具体约束未在 digest 中给出，参数校验细节无法确认。
- addAttendAndPoint 在 transactionTemplate 之后调用，其自身事务与异常回滚边界无法静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96` |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByPrimaryKey(record.getQuestionnaireId())` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2282` |
| `read` (SELECT) | `zp_questionnaire_commit_record` | L2307 if (record.getId() != null) | `commitRecordMapper.selectByPrimaryKeyWithTenant(record.getId(),questionnaire.getShId())` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2309` |
| `write` (DML) | `zp_questionnaire_commit_record` | L2341 if (record.getId() == null) | `commitRecordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2347` |
| `write` (DML) | `zp_questionnaire_commit_record` | L2341 else !(record.getId() == null) | `commitRecordMapper.updateByPrimaryKeySelective(record)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2352` |
| `read` (SELECT) | `zp_questionnaire_commit_record` | L2322 if (isCoverEnabled(questionnaire) && userId != null && userId > 0) | `commitRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1673` |
| `read` (SELECT) | `xhy_member_user` | L2292 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L2292 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_user` | L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_questionnaire_user` | L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) | `questionnaireUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2276` |
| `read` (SELECT) | `xhy_form_field` | L2316 if (userId != null && userId > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_member` | L2292 if (memberId == 0) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `write` (DML) | `xhy_user_attend` | L163 if (existing != null) | `userAttendMapper.updateByPrimaryKeySelective(existing)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168` |
| `write` (DML) | `xhy_user_attend` | L988 if (typeEnum != null) | `userAttendMapper.insertSelective(attend)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_point_rule_new` | L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | `pointRuleMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237` |
| `read` (SELECT) | `xhy_user_attend` | L161 if (mergeIfExisting) | `userAttendMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L137` |
| `read` (SELECT) | `xhy_member` | L988 if (typeEnum != null) | `xhyMemberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65` |
| `read` (SELECT) | `xhy_point_relation` | L35 if (!pointEnum.isDefault()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_global_score_config` | L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | `scoreConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347` |
| `read` (SELECT) | `xhy_member` | L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `write` (DML) | `xhy_point` | L104 if (score != 0) | `pointMapper.insertSelective(record)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |
| `read` (SELECT) | `zp_login` | L988 if (typeEnum != null) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_expert_info` | L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90` |
| `read` (SELECT) | `xhy_point_rule_new` | L161 if (record.getRuleId() != null) | `pointRuleMapper.selectByPrimaryKey(record.getRuleId())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162` |
| `read` (SELECT) | `xhy_member_offer` | L988 if (typeEnum != null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_company` | L296 if (companyIds.isEmpty()) | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281` |
| `read` (SELECT) | `zp_chamber_branch` | L988 if (typeEnum != null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L988 if (typeEnum != null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2283 if (questionnaire == null) | `new ValidateException("问卷不存在!")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2285` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2287 if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) \|\| questionnair...) | `new ValidateException("该问卷已过期")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2289` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2291 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) | `AssertUtils.error(memberId == 0,"无提交权限")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | `AssertUtils.error(userId == 0,"请先登录！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2299` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | `AssertUtils.error(user == null \|\| StringUtils.isBlank(user.getUsername()),"请先完善基本信息！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2301` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2307 if (record.getId() != null) | `AssertUtils.error(existRecord == null \|\| !Objects.equals(existRecord.getQuestionnaireId(),questionnaire.getId()),"未找到提交记录！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2310` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2307 if (record.getId() != null) | `AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2312` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2316 if (userId != null && userId > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2318` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2325 if (exist != null) | `AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2327` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1037 if (CollUtil.isNotEmpty(questionnaireUsers)) | `AssertUtils.error(CollUtil.isEmpty(list),"您没有权限提交，请联系秘书处！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1039` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L109 if (!ignoreException) | `new ValidateException("添加积分失败")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(rule == null \|\| !Objects.equals(rule.getShId(),record.getShId()),"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(ruleTypeEnum == null,"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L289 if (member == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74`), `@DataSource` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/105 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxQuestionnaireController#questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java#L114-L124`
- `[L1 service]` `com.shy.db.service.impl.LoginServiceImpl#getByOpenId(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.Long,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2279-L2366`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011`（条件：`L2292 if (memberId == 0)`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3)`）
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#checkCommitUser(java.lang.Long,com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#isAllowModify(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399`（条件：`L2307 if (record.getId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`（条件：`L2316 if (userId != null && userId > 0)`）
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#isCoverEnabled(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L383-L391`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1669-L1674`（条件：`L2322 if (isCoverEnabled(questionnaire) && userId != null && userId > 0)`）
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#shouldTrackFillTime(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L808-L810`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#sanitizeTimeUsed(java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L798-L806`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L2341 if (record.getId() == null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#addAttendAndPoint(java.lang.Long,java.lang.Long,com.shy.db.entity.TkQuestionnaire,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L980-L997`
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`（条件：`L2292 if (memberId == 0)`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3)`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getQuestionnaireUsers(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2267-L2277`（条件：`L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType())`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getCheckUniqueFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243`（条件：`L2316 if (userId != null && userId > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352`（条件：`L4436 if (CollUtil.isNotEmpty(conditions))`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L2341 if (record.getId() == null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`

# `POST /mms/form/savePageAnswers` — 保存单份答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6aa7dc3bcc1bb023` |
| 声明路径模板 | `/mms/form/savePageAnswers` |
| 解析后路径 | `/mms/form/savePageAnswers` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsFormController#savePageAnswers(com.shy.common.bo.PageFieldBo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L152-L159` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：49） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `body` | `answers` | `com.shy.common.bo.PageFieldBo` | 是 | - |  |

#### 请求对象展开：`answers` (`com.shy.common.bo.PageFieldBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - | answerId |
| `pageId` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `recordId` | `java.lang.Long` | 是 | NotNull |  |
| `idx` | `java.lang.Integer` | 是 | NotNull |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `flag` | `java.lang.Integer` | 否 | - |  |
| `pageName` | `java.lang.String` | 否 | - |  |
| `fields` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotEmpty |  |
| `fields[].id` | `java.lang.Long` | 否 | - |  |
| `fields[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `fields[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `fields[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `fields[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `fields[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `fields[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `fields[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `fields[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `fields[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `fields[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `fields[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `fields[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `fields[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `fields[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `fields[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `fields[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `fields[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `fields[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `fields[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `fields[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `fields[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `fields[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `fields[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `fields[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `fields[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `fields[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `fields[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `fields[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `fields[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `fields[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `fields[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `fields[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `fields[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `fields[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `fields[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `fields[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `fields[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `fields[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `fields[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `fields[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `fields[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `fields[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `fields[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `fields[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `fields[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `fields[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `fields[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |
| `fields[].formParamLimit.statFormula` | `java.lang.String` | 否 | - | 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：保存单份表单答案（POST /mms/form/savePageAnswers），受 Bearer 令牌认证、请求签名校验与控制器 @Idempotent 并发幂等锁保护。先由 QuestionnaireServiceImpl.checkRecordModifiable 查询 zp_questionnaire 校验问卷是否允许修改已提交记录，再由 FormServiceImpl.savePageAnswers 在 @Transactional 事务内读取 xhy_form_field、重算统计字段并组装答案 Map，按答案 ID 是否为空分支新增或更新 xhy_form_answer，最后返回答案主键。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 questionnaireService.checkRecordModifiable，按 shId+formId 执行 questionnaireMapper.selectByExampleLimitOne(example) 查询 zp_questionnaire 判断问卷是否允许修改已提交记录 | zp_questionnaire | formId/recordId 为空或问卷不存在时直接放行；问卷不允许修改时抛业务异常 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L156`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2264` |
| 2 | 无条件（前置校验通过后执行） | 调用 getFields 读取字段定义，经 FormQueryServiceImpl 执行 fieldMapper.selectByExample(example) 查询 xhy_form_field，并用 mergeFieldDefsIntoAnswers 补齐 paramType 与 formParamLimit | xhy_form_field | 得到完整字段定义供答案合并与统计使用 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2966`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| 3 | 无条件（前置校验通过后执行） | recalcStatisticsFields 经 fillSubFormAggregates 查子表单字段 xhy_form_field（fieldMapper.selectByExample(example)）并按 recordId 查 xhy_form_answer（answerMapper.selectByExample(example)）计算 sum/avg，applyStatistics 回填 | xhy_form_field, xhy_form_answer | 统计类字段被重算并写回答案项 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |
| 4 | 无条件（前置校验通过后执行） | 调用 formAnswer.assembleAnswerMap() 把答案项按字段 ID 组装为 Map 并 setAnswer，同时 setUpdateTime(new Date()) | XhyFormAnswer.answer | 待落库的答案 JSON 与更新时间就绪 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2969-L2971`, `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L55` |
| 5 | 仅在 L2972 if (formAnswer.getId() == null) 时触发 | setCreateTime 并调用 SequenceUtils.getLongSequence() 生成主键后执行 answerMapper.insertSelective(formAnswer) 向 xhy_form_answer 插入新答案行 | xhy_form_answer | 新增一行表单答案记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2975` |
| 6 | 仅在 L2972 else !(formAnswer.getId() == null) 时触发 | 执行 answerMapper.selectByPrimaryKeyWithTenant(formAnswer.getId(),pageAnswers.getShId()) 按答案 ID + 租户读取 xhy_form_answer 现有行 | xhy_form_answer | 取得待更新的已有答案行 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2978` |
| 7 | 仅在 L2972 else !(formAnswer.getId() == null) 时触发 | AssertUtils.error 校验 exist 非空且 formId/pageId/recordId 与请求一致，否则抛“未找到表单答案！” | xhy_form_answer | 归属校验通过后允许按 id+shId 更新 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2979-L2982` |
| 8 | 仅在 L2972 else !(formAnswer.getId() == null) 时触发 | 构造 ZPExample（id+shId）并执行 answerMapper.updateByExampleSelective(formAnswer,answerExample) 选择性更新 xhy_form_answer | xhy_form_answer | 已有答案行被更新 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2985` |
| 9 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok(ansId)，ansId 为 formService.savePageAnswers 新增或更新后的答案主键 | ansId | HTTP 200、业务码 0，响应体为答案 ID | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L157-L158`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：新增走 answerMapper.insertSelective，编辑走 answerMapper.updateByExampleSelective，写入表 xhy_form_answer（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2975`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2985`）
- **transaction** `FormServiceImpl.savePageAnswers`：@Transactional(rollbackFor=Exception.class) 事务边界，异常时回滚写库（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2961`）
- **redis** `Constants.FIELD_OPTION_COUNT 计数键`：字段读支持在 counterEnable 分支下通过 redisUtil.get 读取选项计数缓存（只读）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 问卷配置不允许修改已提交记录（isAllowModify 返回 false） → 返回 HTTP 200、业务码 447，提示“该问卷不允许修改已提交记录”（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1891`）
- 编辑答案时 exist 为空或 formId/pageId/recordId 与请求不一致 → 返回 HTTP 200、业务码 447，提示“未找到表单答案！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2979-L2982`）
- 雪花 ID 生成时检测到时钟回拨（nowTime < lastStamp） → 返回 HTTP 200、业务码 447（RuntimeException 经 GlobeExceptionHandler 统一异常映射）（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 统计计算公式解析异常（括号未闭合、多余字符或无法解析因子等） → 返回 HTTP 200、业务码 447（BizException 经统一异常映射）（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179`, `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310`）

### 5.4 静态不可判定 / 待核实项

- FormQueryServiceImpl.getFields 与 fillSubFormAggregates/applyStatistics 切片被截断，统计明细无法完全静态确认
- 答案 Map 中实体属性经 BizFormDtoToFieldAnswer 反射拼装，具体取值依赖运行时对象
- @Idempotent 幂等键构造与 Redis 锁细节位于切面内，未在切片中展开
- recalcStatisticsFields 在 recordId 为空时如何取子表单行未静态确认
- 全局异常映射的具体业务码在 GlobeExceptionHandler 中按异常类型分配，切片未完整展示

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form_answer` | L2972 if (formAnswer.getId() == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2975` |
| `read` (SELECT) | `xhy_form_answer` | L2972 else !(formAnswer.getId() == null) | `answerMapper.selectByPrimaryKeyWithTenant(formAnswer.getId(),pageAnswers.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2978` |
| `write` (DML) | `xhy_form_answer` | L2972 else !(formAnswer.getId() == null) | `answerMapper.updateByExampleSelective(formAnswer,answerExample)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2985` |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2264` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1891` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2972 else !(formAnswer.getId() == null) | `AssertUtils.error(exist == null \|\| !Objects.equals(exist.getFormId(),pageAnswers.getFormId()) \|\| !Objects.equals(exist.getPageId(),pageAnswers.getPageId()) \|\| !...` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2979` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.BizException` | `-` | L309 if (pos >= s.length() \|\| s.charAt(pos) != ')') | `new BizException("统计计算公式：括号未闭合")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("统计计算公式：无法解析的因子")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L325 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L332 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) \|\| s.charAt(pos) == '.')) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2961`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsFormController#savePageAnswers(com.shy.common.bo.PageFieldBo)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L152-L159`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#checkRecordModifiable(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1882-L1892`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#savePageAnswers(com.shy.common.bo.PageFieldBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2960-L2989`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getByFormId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2260-L2265`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#isAllowModify(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#mergeFieldDefsIntoAnswers(java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821`
- `[L2 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#assembleAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L2972 if (formAnswer.getId() == null)`）
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#fillSubFormAggregates(java.util.List,java.util.List,java.lang.Integer,java.lang.Long,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4823-L4861`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#applyStatistics(java.util.List,java.util.List,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989`
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#getFormAnswers()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38`
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#needAssemblePropertyAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L40-L46`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L2972 if (formAnswer.getId() == null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#collectAggFieldIds(java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4863-L4874`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#listFieldsByIds(java.lang.Integer,java.util.Collection)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5105-L5112`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#groupFieldsByFormId(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5123-L5129`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#listFieldsByFormIds(java.lang.Integer,java.util.Collection)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5114-L5121`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#readRequestSubRows(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4876-L4894`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#loadSubFormRows(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4896-L4924`

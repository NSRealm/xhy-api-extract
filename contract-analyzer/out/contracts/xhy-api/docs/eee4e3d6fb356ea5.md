# `POST /mina/wx/form_new/previewStatFields` — 预览统计字段计算结果（不落库）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `eee4e3d6fb356ea5` |
| 声明路径模板 | `/${minaCp.name}/wx/form_new/previewStatFields` |
| 解析后路径 | `/mina/wx/form_new/previewStatFields` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxFormV2Controller#previewStatFields(com.shy.common.bo.PageFieldBo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L121-L125` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：40） |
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
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `preview` | `com.shy.common.bo.PageFieldBo` | 是 | - |  |

#### 请求对象展开：`preview` (`com.shy.common.bo.PageFieldBo`)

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "fieldId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "answer": {
            "type": [
              "string",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.common.vo.CalculatedFieldVo"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端 POST 统计字段预览接口（不落库）：/mina 匿名准入，Bearer 令牌或开发环境内网直连注入租户身份，请求体经缓存过滤器并做 @Validated 校验。按 shId/formId 读取 xhy_form_field 字段定义，把定义合并进请求 answers 后解析统计公式；子表单行缺失时按 recordId 读取 xhy_form_answer 已保存答案，计算 sum/avg 与自动计算字段，最终只返回 paramType 为统计类型的 CalculatedFieldVo 列表。无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestBody @Validated PageFieldBo，调用 formService.previewStatFields(preview) | WxFormV2Controller.previewStatFields, FormServiceImpl.previewStatFields | 进入统计字段预览计算流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L121-L125` |
| 2 | 无条件（前置校验通过后执行） | 读取表单字段定义 getFields(preview.shId, preview.formId, false)，内部 fieldMapper.selectByExample(example) 查询 xhy_form_field 并填充选项计数 | xhy_form_field, fieldMapper.selectByExample | 得到表单全部字段定义，用于补全请求答案的 paramType 与公式配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98` |
| 3 | 当 preview.getFields() 为空（CollUtil.isEmpty(answers)）时 | 直接返回 Collections.emptyList()，跳过后续合并与计算 | FormServiceImpl.previewStatFields | HTTP 200、业务码 0，返回空数组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039` |
| 4 | 无条件（前置校验通过后执行） | 将字段定义中的 paramType、formParamLimit 合并进请求答案 mergeFieldDefsIntoAnswers | FormFieldBo, XhyFormField | 请求答案项具备与字段定义一致的参数类型与公式配置，供后续识别统计字段 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806` |
| 5 | 无条件（前置校验通过后执行） | 收集公式引用的聚合字段 id，按 id 补读 xhy_form_field（listFieldsByIds → fieldMapper.selectByExample(example)）并按 formId 补读字段定义 | xhy_form_field, fieldMapper.selectByExample | 得到聚合字段所属子表单 id 及子表单字段定义分组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5105-L5112`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5114-L5121` |
| 6 | 无条件（前置校验通过后执行） | 预览请求未携带某子表单行时，按 recordId 读取已保存子表单答案 answerMapper.selectByExample(example)（getAnswerByFormIds 查询 xhy_form_answer） | xhy_form_answer, answerMapper.selectByExample | 得到子表单行数据，用于 sum/avg 聚合；请求已带行时直接用请求值 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4896-L4924` |
| 7 | 无条件（前置校验通过后执行） | 按公式依赖图 orderStatFields 排序后 writeStatAnswer 逐字段计算 sum/avg 与自动计算值，写回 answers（仅内存，不落库） | StatFormulaUtil, FormFieldBo.answerItems | 统计字段答案被计算值覆盖，未参与排序的统计字段 answerItems 置为 0 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989` |
| 8 | 无条件（前置校验通过后执行） | 过滤 paramType=STATISTICS 的答案并映射为 CalculatedFieldVo(id, trimToEmpty(answer))，由 ResponseUtil.ok 返回 | CalculatedFieldVo, ResponseUtil.ok | HTTP 200、业务码 0，返回统计字段计算结果列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039`, `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L121-L125` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT 选项计数缓存`：仅在 L47 if (e.getCounterEnable() && e.getOption() != null) 成立时读取 redisUtil.get(Constants.FIELD_OPTION_COUNT + fieldId + ':' + optionId)（RedisUtil.get），本接口只读不写（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 统计计算公式存在多余字符（parser.pos != s.length()） → 抛 BizException「统计计算公式解析异常：存在多余字符」，返回 HTTP 200 并走全局异常处理（业务码未静态标注）（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179`）
- 统计计算公式括号未闭合 → 抛 BizException「统计计算公式：括号未闭合」，返回 HTTP 200 并走全局异常处理（业务码未静态标注）（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310`）
- 公式中存在无法解析的因子 → 抛 BizException「统计计算公式：无法解析的因子」，返回 HTTP 200 并走全局异常处理（业务码未静态标注）（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318`）
- 公式中数字格式错误（如多余的符号/小数点位置非法） → 抛 BizException「统计计算公式：数字格式错误」，返回 HTTP 200 并走全局异常处理（业务码未静态标注）（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326`, `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347`）
- 预览请求的 fields 为空 → HTTP 200、业务码 0，返回空列表，不读取子表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039`）
- 统计字段公式为空或字段定义缺失导致无法解析 → 该统计字段被跳过，不写回 answer；未进入排序的统计字段最终 answerItems 置为「0」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989`）
- shId 为空或未收集到聚合字段 id → 跳过子表单聚合读取，仅计算本层自动计算字段，仍返回统计结果（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4823-L4861`）

### 5.4 静态不可判定 / 待核实项

- fillSubFormAggregates、loadSubFormRows、accumulateSubRows 源码切片被截断，sum/avg 的具体聚合口径无法完全静态确认。
- resolveStatFormula 的公式来源（字段 formParamLimit 与请求答案）优先顺序被截断，无法完全确定。
- StatFormulaUtil 抛出的 BizException 未标注业务码，实际响应码依赖全局异常处理器映射。
- orderStatFields 对统计字段循环依赖的处理策略未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.BizException` | `-` | L309 if (pos >= s.length() \|\| s.charAt(pos) != ')') | `new BizException("统计计算公式：括号未闭合")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("统计计算公式：无法解析的因子")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L325 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L332 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) \|\| s.charAt(pos) == '.')) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/40 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxFormV2Controller#previewStatFields(com.shy.common.bo.PageFieldBo)` → `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L121-L125`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#previewStatFields(com.shy.common.bo.PageFieldBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#mergeFieldDefsIntoAnswers(java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#fillSubFormAggregates(java.util.List,java.util.List,java.lang.Integer,java.lang.Long,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4823-L4861`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#applyStatistics(java.util.List,java.util.List,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#collectAggFieldIds(java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4863-L4874`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#listFieldsByIds(java.lang.Integer,java.util.Collection)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5105-L5112`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#groupFieldsByFormId(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5123-L5129`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#listFieldsByFormIds(java.lang.Integer,java.util.Collection)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5114-L5121`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#readRequestSubRows(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4876-L4894`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#loadSubFormRows(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4896-L4924`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#accumulateSubRows(java.util.List,java.util.List,java.util.List,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4926-L4949`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#resolveStatFormula(com.shy.common.bo.FormFieldBo,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5004-L5011`
- `[L4 other]` `com.shy.common.util.StatFormulaUtil#extractBareFieldIds(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L47-L56`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildInputNumValueMap(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5131-L5151`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#orderStatFields(java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5013-L5054`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#writeStatAnswer(com.shy.common.bo.FormFieldBo,java.lang.Long,java.lang.String,java.util.Map,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4991-L5002`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L5 other]` `com.shy.common.util.StatFormulaUtil#extractAggFieldIds(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L58-L71`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnswerByFormIds(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705`

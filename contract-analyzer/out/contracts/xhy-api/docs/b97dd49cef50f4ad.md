# `POST /mina/wx/form/saveAnswers` — 保存答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b97dd49cef50f4ad` |
| 声明路径模板 | `/${minaCp.name}/wx/form/saveAnswers` |
| 解析后路径 | `/mina/wx/form/saveAnswers` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxFormController#saveAnswers(com.shy.db.entity.XhyFormAnswer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormController.java#L93-L98` |
| 行为复杂度 | `TRIVIAL`（调用闭包方法数：1） |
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
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `answers` | `com.shy.db.entity.XhyFormAnswer` | 是 | - |  |

#### 请求对象展开：`answers` (`com.shy.db.entity.XhyFormAnswer`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - | 动态表单答案记录id |
| `shId` | `java.lang.Integer` | 否 | - | 协会id |
| `formId` | `java.lang.Long` | 否 | - | 动态表单id |
| `pageId` | `java.lang.Long` | 否 | - | 动态表单pageId |
| `idx` | `java.lang.Integer` | 否 | - | 当页允许多次提交时，页内多个答案数组下标，从1开始 |
| `userId` | `java.lang.Long` | 否 | - |  |
| `recordId` | `java.lang.Long` | 否 | - | 动态表单关联业务记录Id |
| `score` | `java.lang.Double` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `answer` | `java.util.Map<java.lang.String,java.util.List<com.shy.common.bo.FormAnswerItem>>` | 否 | - |  |
| `answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - | 表单内容 用于接收前端传参 |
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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "type": "integer"
    },
    "errmsg": {
      "type": "string"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端保存表单答案接口 WxFormController#saveAnswers，POST /mina/wx/form/saveAnswers，接收 JSON 请求体 XhyFormAnswer，处于 /mina/** 匿名准入、Bearer 令牌（Redis 会话）、请求体缓存与请求签名校验等横切规则之下。方法体仅执行 return ResponseUtil.levelUp()，接口标注 @ApiDeprecated(version = "3.0.8")，无数据库写入、无 Feign 调用、无事务与缓存副作用，统一以 HTTP 200 JSON 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器方法前执行） | RequestBodyFilter 缓存请求体，CachedJsonRequestWrapper 读取 JSON 并反序列化为 XhyFormAnswer 入参 answers。 | answers, XhyFormAnswer | 构造出 answers 入参对象并进入控制器方法。 | `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`, `xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173` |
| 2 | 无条件（请求体解析完成后执行） | 执行 saveAnswers，直接 return ResponseUtil.levelUp()，未调用任何 Mapper 保存答案，也未发起 Feign 调用。 | WxFormController#saveAnswers, ResponseUtil.levelUp() | 返回统一的 levelUp 响应对象，数据库无任何写入。 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormController.java#L93-L98` |
| 3 | 无条件（控制器方法返回后执行） | 将返回对象序列化为 JSON，以 HTTP 200、application/json 返回调用方，无其它副作用。 | HTTP 200 JSON 响应 | 调用方收到 HTTP 200 的 JSON 响应体。 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormController.java#L97` |

### 5.4 静态不可判定 / 待核实项

- 请求体缺失或 JSON 解析失败时的错误映射未在 responses 中给出，实际 HTTP 状态与业务码未知。
- 方法名为 saveAnswers 但 digest 的 dbOps/tablesWritten 均为空，无法确认是否存在被截断的下层持久化逻辑。
- ResponseUtil.levelUp() 的具体响应体字段与业务码未包含在 digest 中，无法确认其内容。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxFormController#saveAnswers(com.shy.db.entity.XhyFormAnswer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxFormController.java#L93-L98`

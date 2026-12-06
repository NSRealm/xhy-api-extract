# `POST /mina/practitioner/updateCompanyInfo` — 添加或修改从业机构信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c7f0dbe2dfadd8b7` |
| 声明路径模板 | `/${minaCp.name}/practitioner/updateCompanyInfo` |
| 解析后路径 | `/mina/practitioner/updateCompanyInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxPractitionerController#updateCompanyInfo(java.util.List,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L418-L422` |
| 行为复杂度 | `TRIVIAL`（调用闭包方法数：1） |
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
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `body` | `practitionerInfos` | `java.util.List<com.shy.common.dto.PractitionerInfo>` | 是 | - |  |
| `queryOrForm` | `companyId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`practitionerInfos` (`java.util.List`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `[].mcId` | `java.lang.Long` | 否 | - |  |
| `[].certId` | `java.lang.Integer` | 否 | - |  |
| `[].userId` | `java.lang.Long` | 否 | - |  |
| `[].companyId` | `java.lang.Long` | 否 | - |  |
| `[].id` | `java.lang.Long` | 否 | - |  |
| `[].type` | `java.lang.Long` | 否 | - |  |
| `[].typeName` | `java.lang.String` | 否 | - |  |
| `[].formId` | `java.lang.Long` | 否 | - |  |
| `[].auditStatus` | `java.lang.Integer` | 否 | - |  |
| `[].createTime` | `java.util.Date` | 否 | - | 从业机构记录创建时间（证书回填类型名时按此倒序，最新在前） |
| `[].registration` | `com.shy.common.dto.bizForm.PractitionerRegistrationFormDto` | 否 | - |  |
| `[].registration.practitionerType` | `java.lang.Long` | 否 | - |  |
| `[].registration.practitionerId` | `java.lang.Long` | 否 | - |  |
| `[].registration.id` | `java.lang.Long` | 否 | - |  |
| `[].registration.auditStatus` | `java.lang.Integer` | 否 | - |  |
| `[].registration.companyId` | `java.lang.Long` | 是 | NotNull | 执业机构 |
| `[].registration.companyName` | `java.lang.String` | 否 | - |  |
| `[].registration.registrationNo` | `java.lang.String` | 否 | - | 登记编号 |
| `[].registration.registrationType` | `java.lang.Integer` | 否 | - | 登记类型 |
| `[].registration.registrationTypeName` | `java.lang.String` | 否 | - |  |
| `[].registration.status` | `java.lang.Boolean` | 否 | - | 登记状态  1 正常 0 注销 |
| `[].registration.registrationTime` | `java.util.Date` | 否 | - | 登记时间/年审时间 |
| `[].registration.departTime` | `java.util.Date` | 否 | - | 注销时间/年审有效期 |
| `[].registration.formAnswers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotNull |  |
| `[].registration.formAnswers[].id` | `java.lang.Long` | 否 | - |  |
| `[].registration.formAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `[].registration.formAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `[].registration.formAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `[].registration.formAnswers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `[].registration.formAnswers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `[].registration.formAnswers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `[].registration.formAnswers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `[].registration.formAnswers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `[].registration.formAnswers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `[].registration.formAnswers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `[].registration.formAnswers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `[].registration.formAnswers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `[].registration.formAnswers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `[].registration.formAnswers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `[].registration.formAnswers[].sampleFileUrl` | `java.lang.String` | 否 | - | 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。 |
| `[].registration.formAnswers[].sampleFileUrls` | `java.util.List<java.lang.String>` | 否 | - | 示例文件列表，不入库。仅多文件上传字段使用。 |
| `[].registration.formAnswers[].fieldProperty` | `java.lang.String` | 否 | - | 表单对应字段名 |
| `[].registration.formAnswers[].tipMsg` | `java.lang.String` | 否 | - | 提示信息 |
| `[].registration.formAnswers[].fullTips` | `java.lang.String` | 否 | - | 详细说明 |
| `[].registration.formAnswers[].width` | `java.lang.Integer` | 否 | - | 字段宽度 1标准宽度 2双倍宽度 |
| `[].registration.formAnswers[].scoreLimit` | `java.lang.Double` | 否 | - | 字段得分上限 |
| `[].registration.formAnswers[].scoreCalcType` | `java.lang.Integer` | 否 | - | 计分方式：1加分 2减分 |
| `[].registration.formAnswers[].option` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - | 题目选项  格式：[{"t":"你好"},{"t":"我好"},{"t":"大家好","i":1},{"t":"大家好","j":"123"}]t表示text,i表示input用于判断是否带输入框,j表示跳转到指定题目 |
| `[].registration.formAnswers[].paramType` | `java.lang.String` | 是 | NotBlank | 参数类型 |
| `[].registration.formAnswers[].bzType` | `java.lang.String` | 否 | - |  |
| `[].registration.formAnswers[].originFieldName` | `java.lang.String` | 否 | - | 原始字段名 |
| `[].registration.formAnswers[].regEx` | `java.lang.String` | 否 | - | 字段输入正则表达式 |
| `[].registration.formAnswers[].required` | `java.lang.Boolean` | 否 | - | 是否必填 |
| `[].registration.formAnswers[].fixed` | `java.lang.Boolean` | 否 | - | 固定字段，无法修改 |
| `[].registration.formAnswers[].defaultValue` | `java.lang.String` | 否 | - | 默认值 |
| `[].registration.formAnswers[].counterEnable` | `java.lang.Boolean` | 否 | - | 是否开启计数 |
| `[].registration.formAnswers[].editable` | `java.lang.Boolean` | 否 | - | 是否可编辑 |
| `[].registration.formAnswers[].onShow` | `java.lang.Integer` | 否 | - | 是否展示 |
| `[].registration.formAnswers[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `[].registration.formAnswers[].flag` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端添加或修改从业机构信息接口（当前实现为占位返回）：POST /mina/practitioner/updateCompanyInfo，请求体为 List<PractitionerInfo>，并必填 @RequestParam companyId 与 shId。请求经 /mina/** 匿名准入、Bearer 会话/开发环境内网免登、请求签名与全局 IP+URI 频控等横切规则后进入控制器。控制器方法体不调用任何 Service、不读写数据库、不发起 Feign 调用，直接返回 ResponseUtil.levelUp()，因此本接口无业务副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 接口进入后执行 | 完成 /mina/** 准入与签名、频控横切后绑定请求体 practitionerInfos 与必填参数 companyId、shId（缺失→443、类型错误→445） | practitionerInfos, companyId, shId | 参数绑定成功，请求进入方法体 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L420`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 参数绑定成功后执行 | 控制器方法体不做业务处理：不调用 Service、不读写数据库、不发起 Feign 调用 | WxPractitionerController.updateCompanyInfo | 无业务流转移与数据变更 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L418-L422` |
| 3 | 方法体执行完毕 | 返回 ResponseUtil.levelUp() 统一响应 | ResponseUtil.levelUp | HTTP 200，统一 levelUp 响应（摘要未给出业务码） | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L421` |

### 5.3 边界条件与异常分支

- 请求缺少必填参数 companyId 或 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- companyId 或 shId 无法转换为对应数值类型 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 经 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- ResponseUtil.levelUp() 的具体返回体与业务码未在摘要中给出，无法判定其提示内容。
- 方法体仅返回 levelUp，是否为待实现或已下线的占位接口无法从静态摘要判定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxPractitionerController#updateCompanyInfo(java.util.List,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L418-L422`

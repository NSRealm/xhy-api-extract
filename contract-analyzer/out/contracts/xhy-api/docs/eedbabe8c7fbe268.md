# `POST /mms/form/signCompose` — 合成模板签署的承诺书 PDF

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `eedbabe8c7fbe268` |
| 声明路径模板 | `/mms/form/signCompose` |
| 解析后路径 | `/mms/form/signCompose` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsFormController#signCompose(java.lang.Integer,com.shy.common.dto.FormSignComposeDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L67-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：30） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `body` | `dto` | `com.shy.common.dto.FormSignComposeDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.common.dto.FormSignComposeDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `formId` | `java.lang.Long` | 是 | NotNull | 表单 id |
| `fieldId` | `java.lang.Long` | 是 | NotNull | 模板签署字段 id |
| `recordId` | `java.lang.Long` | 否 | - | 业务记录 id（可为空） |
| `answerId` | `java.lang.Long` | 否 | - | 表单答案 id（可为空；合成不依赖答案 id，保留给调用方定位） |
| `signatureUrl` | `java.lang.String` | 是 | NotBlank | 手写签名图地址（COS） |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（17 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：合成模板签署的承诺书 PDF（POST /mms/form/signCompose），需 Bearer 令牌认证与请求签名校验，入参为 @RequestParam shId、@RequestBody FormSignComposeDto 与 @RequestUser userId。流程为校验字段存在且为模板签署、校验签名图归属当前用户、下载并白名单清洗承诺书模板、把签名图与模板图片转 data URI 后渲染 PDF，最终上传对象存储返回 PDF 地址；无写库、无事务、无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AssertUtils.error(dto == null \|\| dto.getFormId() == null \|\| dto.getFieldId() == null,"参数错误") 校验请求体必填字段 | FormSignComposeDto | 参数完整时继续加载字段 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69` |
| 2 | 无条件（前置校验通过后执行） | loadSignField 调用 formService.getFieldById，执行 fieldMapper.selectByExampleLimitOne(example) 按 id+shId 查询 xhy_form_field，并校验字段存在且属于模板签署类型 | xhy_form_field | 取得模板签署字段配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L149-L151`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| 3 | 无条件（前置校验通过后执行） | isOwnedSignatureUrl 校验签名地址为 https 可信存储域且路径含 /shy/{shId}/sign/{userId}/ 或 /shy/{shId}/activity/{userId}/，否则抛“签名文件无效” | 签名图 URL | 签名文件归属当前用户才继续合成 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L159-L166` |
| 4 | 无条件（前置校验通过后执行） | readSanitizedTemplate 读取 field.formParamLimit.signTemplateUrl，校验可信存储地址后调用 cosClientUtils.getFileBytesFromUrl 下载模板并用 Jsoup 白名单 sanitize | 承诺书模板 HTML | 得到清洗后的模板 HTML 片段 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L136-L144` |
| 5 | 无条件（前置校验通过后执行） | Jsoup 解析模板片段并选中签名区，AssertUtils.error(signers.size() != 1,"承诺书模板签名区配置错误") 要求签名区唯一 | 签名区节点 | 签名区唯一时进入图片内联 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L76-L80` |
| 6 | 无条件（前置校验通过后执行） | signers.first().attr("src", toDataUri(signatureUrl, totalImageBytes)) 设置签名图，embedTemplateImages 把模板内图片逐一 toDataUri（单图 10MB、合计 30MB 上限） | 签名图 data URI, 模板图片 data URI | 模板中所有图片内联为 data URI，PDF 渲染不依赖网络取图 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L83-L85`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L186-L191` |
| 7 | 无条件（前置校验通过后执行） | buildPdfHtml 包裹含中文字体的完整 HTML，再调用 HtmlPdfUtils.measureSimpleDocumentHeight 测高、renderSimple 渲染承诺书 PDF 字节 | PDF 字节 | 得到渲染完成的 PDF 字节数组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L88-L92`, `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L60-L69` |
| 8 | 无条件（前置校验通过后执行） | cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF) 生成 shy/{shId} 目录下 PDF 文件名并上传对象存储 | COS PDF 对象 | PDF 落对象存储并得到访问地址 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L94`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120` |
| 9 | 无条件（前置校验通过后执行） | AssertUtils.error(StringUtils.isBlank(pdfUrl),"承诺书生成失败，请重试") 校验上传结果后返回 ResponseUtil.ok(pdfUrl) | pdfUrl | HTTP 200、业务码 0，响应体为承诺书 PDF 地址 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L95-L96`, `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L71` |

### 5.2 副作用汇总

- **file** `COS 对象存储承诺书 PDF`：cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF) 将合成 PDF 上传对象存储（无 DB 写入）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L94`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数（如 query 参数 shId 缺失） → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 查询参数类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（参数值不对）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 当前登录用户上下文注入缺失（@RequestUser 解析不到 userId） → 返回 HTTP 200、业务码 426（NoAuthorityException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- dto 为空或 formId/fieldId 为空 → 返回 HTTP 200、业务码 447，提示“参数错误”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69`）
- 字段不存在或字段 paramType 不是模板签署 → 返回 HTTP 200、业务码 447，提示“字段不存在”或“字段不是模板签署”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150-L151`）
- 字段不属于请求中的 formId → 返回 HTTP 200、业务码 447，提示“字段不属于该表单”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L71`）
- 签名地址不可信或不在当前用户目录下 → 返回 HTTP 200、业务码 447，提示“签名文件无效”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74`）
- 模板未配置/模板不可信/模板图片超限/签名区数量不为 1/PDF 渲染或上传失败 → 返回 HTTP 200、业务码 447，提示“请先配置承诺书模板”“承诺书模板加载失败，请联系管理员”“承诺书模板签名区配置错误”或“承诺书生成失败，请重试”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138-L143`, `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L82`）
- @Valid/@Validated 请求体或表单参数绑定校验失败（BindException/MethodArgumentNotValidException） → 返回 HTTP 200、业务码 443（GlobeExceptionHandler#L62-L66 调用 ResponseUtil.badArgument()）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）

### 5.4 静态不可判定 / 待核实项

- MAX_TEMPLATE_BYTES、MAX_IMAGE_BYTES、MAX_TOTAL_IMAGE_BYTES 常量值未在切片中给出
- sanitize 的 UNSAFE_STYLE_PATTERN 与 Safelist 具体过滤规则未完全展开
- HtmlPdfUtils.createSimpleBuilder 的字体注册与页面尺寸实现未在切片中展开
- pdfUrl 的完整对象路径前缀由 CosFilePathEnum.PDF 决定，枚举值未展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto == null \|\| dto.getFormId() == null \|\| dto.getFieldId() == null,"参数错误")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(field.getFormId(),dto.getFormId()),"字段不属于该表单")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L71` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isOwnedSignatureUrl(signatureUrl,shId,userId),"签名文件无效")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signers.size() != 1,"承诺书模板签名区配置错误")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L80` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(pdfBytes == null \|\| pdfBytes.length == 0,"承诺书生成失败，请重试")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L93` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(pdfUrl),"承诺书生成失败，请重试")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L95` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| fieldId == null,"参数错误")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(field == null,"字段不存在")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()),"字段不是模板签署")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(templateUrl),"请先配置承诺书模板")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl),"承诺书模板加载失败，请联系管理员")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L139` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(bytes == null \|\| bytes.length == 0 \|\| bytes.length > MAX_TEMPLATE_BYTES,"承诺书模板加载失败，请联系管理员")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L142` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(bytes == null \|\| bytes.length == 0,"承诺书图片读取失败")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L188` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(bytes.length > MAX_IMAGE_BYTES,"承诺书单张图片不能超过10MB")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(totalImageBytes[0] > MAX_TOTAL_IMAGE_BYTES,"承诺书图片合计不能超过30MB")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L191` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(src),"承诺书模板图片地址无效")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L181` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("承诺书生成失败，请重试")` | `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L82` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("承诺书生成失败，请重试")` | `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L68` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsFormController#signCompose(java.lang.Integer,com.shy.common.dto.FormSignComposeDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L67-L72`
- `[L1 service]` `com.shy.db.service.impl.FormSignServiceImpl#composeSign(com.shy.common.dto.FormSignComposeDto,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L67-L97`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#loadSignField(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L147-L153`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#isOwnedSignatureUrl(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L155-L170`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#readSanitizedTemplate(com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L133-L145`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#toDataUri(java.lang.String,long[])` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L186-L200`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#embedTemplateImages(org.jsoup.nodes.Document,long[])` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L172-L184`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#buildPdfHtml(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L99-L115`
- `[L2 other]` `com.shy.common.util.HtmlPdfUtils#measureSimpleDocumentHeight(org.jsoup.nodes.Document,float,float)` → `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L72-L84`
- `[L2 other]` `com.shy.common.util.HtmlPdfUtils#renderSimple(org.jsoup.nodes.Document,float,float)` → `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L56-L70`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L3 other]` `com.shy.common.util.XhyStorageUrlUtils#isTrustedStorageUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50`
- `[L3 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`
- `[L3 service]` `com.shy.db.service.impl.FormSignServiceImpl#sanitize(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L212-L246`
- `[L3 other]` `com.shy.common.util.Base64FileUtils#getExtByFileHeader(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L176-L226`
- `[L3 other]` `com.shy.common.util.WebpUtil#webp2Jpg(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WebpUtil.java#L22-L43`（条件：`L195 if (".webp".equals(ext))`）
- `[L3 service]` `com.shy.db.service.impl.FormSignServiceImpl#imageMimeType(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L202-L210`
- `[L3 other]` `com.shy.common.util.HtmlPdfUtils#createSimpleBuilder(org.jsoup.nodes.Document,float,float)` → `xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L86-L97`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608`
- `[L4 other]` `com.shy.common.util.Base64FileUtils#resolveOoxmlType(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L228-L240`（条件：`L212 if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")|| hex.startsW...)`）
- `[L4 other]` `com.shy.common.util.Base64FileUtils#resolveOleType(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L242-L254`（条件：`L222 if (hex.startsWith("d0cf11e0a1b11ae1"))`）

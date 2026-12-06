# `GET /mms/form/signTemplate` — 读取模板签署的承诺书模板

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fddefeb53dd05c94` |
| 声明路径模板 | `/mms/form/signTemplate` |
| 解析后路径 | `/mms/form/signTemplate` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsFormController#signTemplate(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L61-L65` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `fieldId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：读取模板签署的承诺书模板（GET /mms/form/signTemplate），需 Bearer 令牌认证与请求签名校验，查询参数为 shId 与 fieldId。流程为按 id+shId 查询 xhy_form_field 校验字段存在且为模板签署，读取字段配置的 signTemplateUrl 并校验可信存储域后从对象存储下载模板字节，Jsoup 白名单 sanitize 后把签名区替换为“【签名区】”占位返回预览；本接口只有读库与对象存储读取，无写库、无事务、无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器以 @RequestParam 绑定 shId 与 fieldId，loadSignField 内 AssertUtils.error(shId == null \|\| fieldId == null,"参数错误") 校验必填参数 | shId, fieldId | 参数非空时进入字段加载 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L63`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148` |
| 2 | 无条件（前置校验通过后执行） | 调用 formService.getFieldById 执行 fieldMapper.selectByExampleLimitOne(example) 按 id+shId 查询 xhy_form_field | xhy_form_field | 取得字段实体，未命中时返回 null | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L149`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| 3 | 无条件（前置校验通过后执行） | 校验字段存在（field == null 抛“字段不存在”）且 paramType 为 TEMPLATE_SIGN（否则抛“字段不是模板签署”） | xhy_form_field | 字段为模板签署类型时继续读取模板 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150-L151` |
| 4 | 无条件（前置校验通过后执行） | 读取 field.formParamLimit.signTemplateUrl：为空抛“请先配置承诺书模板”，非 https 可信存储地址抛“承诺书模板加载失败，请联系管理员” | signTemplateUrl | 模板地址合法时进入下载 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L137-L139` |
| 5 | 无条件（前置校验通过后执行） | 调用 cosClientUtils.getFileBytesFromUrl(templateUrl) 下载模板字节（COS 优先、HTTP 兜底限长），为空或超过 MAX_TEMPLATE_BYTES 抛加载失败 | 承诺书模板字节 | 得到模板 HTML 原始字节 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L141-L143`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559` |
| 6 | 无条件（前置校验通过后执行） | 调用 sanitize 用 Jsoup Safelist 白名单清洗模板 HTML，并移除命中不安全样式表达式的 style 属性 | 模板 HTML | 得到去除脚本与危险协议的模板 HTML | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L144`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L212-L246` |
| 7 | 无条件（前置校验通过后执行） | replaceSignerForPreview 把签名区 img 替换为显示 PREVIEW_SIGN_TOKEN 占位的 span，返回预览 HTML | 预览 HTML | 签名区变为文案占位，前端可展示模板位置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L121-L131` |
| 8 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok(formSignService.getSignTemplate(shId, fieldId))，响应体为预览模板 HTML | 模板 HTML | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L61-L65`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 fieldId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 查询参数类型转换失败（如 fieldId 非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 或 fieldId 为 null（空白串经解析器转 null） → 返回 HTTP 200、业务码 447，提示“参数错误”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148`）
- 按 id+shId 未查到表单字段 → 返回 HTTP 200、业务码 447，提示“字段不存在”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150`）
- 字段 paramType 不是模板签署 → 返回 HTTP 200、业务码 447，提示“字段不是模板签署”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151`）
- 字段未配置承诺书模板地址（signTemplateUrl 空白） → 返回 HTTP 200、业务码 447，提示“请先配置承诺书模板”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138`）
- 模板地址不是 https 可信存储地址 → 返回 HTTP 200、业务码 447，提示“承诺书模板加载失败，请联系管理员”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L139`）
- 模板字节为空、超过 MAX_TEMPLATE_BYTES 或读取异常（含 blank 地址抛 ValidateException） → 返回 HTTP 200、业务码 447，提示“承诺书模板加载失败，请联系管理员”或“获取图片字节数组失败！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L142`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572`）

### 5.4 静态不可判定 / 待核实项

- sanitize 的 UNSAFE_STYLE_PATTERN 正则与 Safelist 细节未完全展开
- TRUSTED_HOSTS 具体域名与 MAX_TEMPLATE_BYTES 常量值未在切片中给出
- COSClientUtils.getCosFileBytes 与 HTTP 兜底下载实现部分被截断，下载失败细节未完全静态确认
- PREVIEW_SIGN_TOKEN 占位文案的具体值未在切片中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| fieldId == null,"参数错误")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(field == null,"字段不存在")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()),"字段不是模板签署")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(templateUrl),"请先配置承诺书模板")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl),"承诺书模板加载失败，请联系管理员")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L139` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(bytes == null \|\| bytes.length == 0 \|\| bytes.length > MAX_TEMPLATE_BYTES,"承诺书模板加载失败，请联系管理员")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L142` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsFormController#signTemplate(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L61-L65`
- `[L1 service]` `com.shy.db.service.impl.FormSignServiceImpl#getSignTemplate(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L61-L65`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#loadSignField(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L147-L153`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#replaceSignerForPreview(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L117-L131`
- `[L2 service]` `com.shy.db.service.impl.FormSignServiceImpl#readSanitizedTemplate(com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L133-L145`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L3 other]` `com.shy.common.util.XhyStorageUrlUtils#isTrustedStorageUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50`
- `[L3 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`
- `[L3 service]` `com.shy.db.service.impl.FormSignServiceImpl#sanitize(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L212-L246`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608`
- `[L5 component]` `com.shy.common.util.COSClientUtils#getCosFileBytes(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L682-L711`
- `[L5 component]` `com.shy.common.util.COSClientUtils#readLimited(java.io.InputStream,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L610-L629`
- `[L6 component]` `com.shy.common.util.COSClientUtils#getKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346`
- `[L6 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L7 component]` `com.shy.common.util.COSClientUtils#decodeUtf8Key(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355`

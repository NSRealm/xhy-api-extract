# `POST /admin/memberOffer/saveApplyDocTemplate` — 保存申请扫描件模版

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4c1cadbb973a2e4d` |
| 声明路径模板 | `/admin/memberOffer/saveApplyDocTemplate` |
| 解析后路径 | `/admin/memberOffer/saveApplyDocTemplate` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberOfferController#saveApplyDocTemplate(java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L267-L272` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `queryOrForm` | `docTemplate` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端「保存申请扫描件模版」接口（POST /admin/memberOffer/saveApplyDocTemplate）：经 Bearer 令牌与管理端主体类型鉴权，@RequestShId 注入租户。链路读取 xhy_global_form_config 取 offerForm 表单 id，docTemplate 非空时从 COS/HTTP 限长下载文件并按 magic bytes 校验必须为 docx，最后 formMapper.updateByPrimaryKeySelective 更新 xhy_form.doc_template。无跨服务 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | memberOfferApplySpi.saveApplyDocTemplate 转发：getGlobalFormConfig(shId) 调 formConfigMapper.selectByPrimaryKey(shId) 读取全局表单配置并取 offerForm 表单 id | xhy_global_form_config, XhyGlobalFormConfig | 得到待更新表单 id（配置缺失时未判空，见 uncertainties） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L96-L100`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 2 | 仅在 L2187 if (StringUtils.isNotBlank(docTemplate)) 时触发 | cosClientUtils.getFileBytesFromUrl(docTemplate) 从 COS（HTTP 兜底）限长下载模板字节，字节为空抛 ValidateException | COSClientUtils.getFileBytesFromUrl, docTemplate | 下载失败或空文件返回 HTTP 200、业务码 447（模板文件下载失败或文件为空） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2187-L2189`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L569-L577` |
| 3 | 仅在 L2187 if (StringUtils.isNotBlank(docTemplate)) 时触发 | Base64FileUtils.getExtByFileHeader(fileBytes) 按文件头 magic bytes 判定真实扩展名，结果不等于 .docx 时抛 ValidateException | Base64FileUtils.getExtByFileHeader | 格式不合规返回 HTTP 200、业务码 447（模板格式错误，仅支持 docx） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2190-L2191`, `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L183-L226` |
| 4 | 无条件（前置校验通过后执行） | formMapper.updateByPrimaryKeySelective(form) 把 docTemplate 写入 xhy_form.doc_template（docTemplate 为空白时写空值即清空模板） | xhy_form, XhyForm.docTemplate | 指定表单模板列更新，接口返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2193-L2196` |

### 5.2 副作用汇总

- **db_write** `xhy_form`：formMapper.updateByPrimaryKeySelective(form) 更新 xhy_form 指定表单的 doc_template 列（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2196`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 docTemplate → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- @RequestShId 租户上下文注入失败 → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- docTemplate 非空但文件下载失败或下载内容为空 → 返回 HTTP 200、业务码 447（模板文件下载失败或文件为空！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2189`）
- 下载文件的 magic bytes 判定的真实扩展名不是 .docx（如 doc/pdf/zip/图片） → 返回 HTTP 200、业务码 447（模板格式错误，仅支持 docx 格式文件！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2191`）
- COS 读取异常且 HTTP 兜底非 2xx 或响应体超限 → 返回空字节数组，随后触发 HTTP 200、业务码 447（下载失败或文件为空）（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L585-L607`）
- docTemplate 传空白串 → 跳过下载与格式校验，直接把 xhy_form.doc_template 置空，返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2187-L2196`）
- 文件地址为空白（COSClientUtils 防御分支） → 返回 HTTP 200、业务码 447（获取图片字节数组失败！）（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L571-L572`）

### 5.4 静态不可判定 / 待核实项

- formConfig 为 null 时 formConfig.getOfferForm() 未做空判，可能抛 NPE，错误映射未在 digest 中给出。
- resolveOoxmlType 仅扫描文件前 CONTENT_CHECK_LEN 字节，特殊结构或超大 docx 可能被误判。
- COS bucket/key 解析与下载超时参数依赖外部配置，实际可达性无法静态判定。
- updateByPrimaryKeySelective 仅更新 doc_template 列，其余列是否保留取决于实体默认值。
- getExtByFileHeader 依赖 zip 容器内 word/ 特征，不同工具产出的 docx 可能判定差异。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.updateByPrimaryKeySelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2196` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2187 if (StringUtils.isNotBlank(docTemplate)) | `AssertUtils.error(fileBytes == null \|\| fileBytes.length == 0,"模板文件下载失败或文件为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2187 if (StringUtils.isNotBlank(docTemplate)) | `AssertUtils.error(!".docx".equalsIgnoreCase(actualExt),"模板格式错误，仅支持 docx 格式文件！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2191` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberOfferController#saveApplyDocTemplate(java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L267-L272`
- `[L1 service]` `com.shy.db.service.impl.MemberOfferServiceImpl#saveApplyDocTemplate(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L119-L122`
- `[L2 service]` `com.shy.db.member.spi.MemberOfferApplySpiImpl#saveApplyDocTemplate(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L96-L100`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#uploadDocTemplate(java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2184-L2197`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L4 other]` `com.shy.common.util.Base64FileUtils#getExtByFileHeader(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L176-L226`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L5 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L5 other]` `com.shy.common.util.Base64FileUtils#resolveOoxmlType(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L228-L240`（条件：`L212 if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")|| hex.startsW...)`）
- `[L5 other]` `com.shy.common.util.Base64FileUtils#resolveOleType(byte[])` → `xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L242-L254`（条件：`L222 if (hex.startsWith("d0cf11e0a1b11ae1"))`）
- `[L6 component]` `com.shy.common.util.COSClientUtils#getCosFileBytes(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L682-L711`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L6 component]` `com.shy.common.util.COSClientUtils#readLimited(java.io.InputStream,long)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L610-L629`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L7 component]` `com.shy.common.util.COSClientUtils#getKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L7 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）
- `[L8 component]` `com.shy.common.util.COSClientUtils#decodeUtf8Key(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355`（条件：`L2187 if (StringUtils.isNotBlank(docTemplate))`）

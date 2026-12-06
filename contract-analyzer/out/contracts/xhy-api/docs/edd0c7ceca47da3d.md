# `GET /mina/wx/cert/certPdf` — 获取证书pdf版

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `edd0c7ceca47da3d` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/certPdf` |
| 解析后路径 | `/mina/wx/cert/certPdf` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#certPdf(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L361-L367` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `memberCertId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端获取证书 PDF（GET /mina/wx/cert/certPdf），控制器 @Idempotent(uniqSufIdx={1}) 并发防重，服务侧 @DataSource(WRITE) 强制写库数据源；必填 shId、memberCertId。先读 zp_member_cert 校验租户，再用 COS HEAD 判断已生成 PDF 则直接返回；否则取 Redis 锁 cert_pdf_gen:<memberCertId>、下载证书图片合成 PDF、上传 COS 并回写 zp_member_cert.certPdf。存在写库、COS 文件与 Redis 副作用，无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定必填查询参数 shId、memberCertId，请求先经 /mina/** 匿名准入、Bearer 令牌与签名校验，并执行 @Idempotent(uniqSufIdx={1}) 幂等切面 | shId, memberCertId | 缺少必填参数返回业务码 443，类型错误返回业务码 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L361-L365`, `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64` |
| 2 | 无条件（前置校验通过后执行） | 读取证书：memberCertService.getMemberCertByMcId(memberCertId) → memberCertMapper.selectByPrimaryKey(mcId) | zp_member_cert | 得到 ZpMemberCert（或 null） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L149-L152` |
| 3 | 无条件（前置校验通过后执行） | 校验 memberCert 与请求 shId：memberCert 为空或 !memberCert.getShId().equals(shId) 时抛出 ValidateException | zp_member_cert.shId | 校验失败返回 HTTP 200、业务码 447，“参数错误！” | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L420-L423` |
| 4 | 无条件（前置校验通过后执行） | 校验 memberCert.getCertImg() 非空白，否则抛出 ValidateException(“尚未生成电子版证书图片！”) | zp_member_cert.certImg | 校验失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L424-L426` |
| 5 | 无条件（前置校验通过后执行） | 调用 cosClientUtils.getCosObjectContentLength(memberCert.getCertPdf()) 发起 COS HEAD 校验已存在 PDF，cosFileSize > 0 时直接返回 memberCert.getCertPdf() | COS 证书 PDF 对象 | 已有 PDF 时短路返回已存地址，不再生成 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L427-L430`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1268-L1282` |
| 6 | 仅在 L428 if (cosFileSize > 0) 不成立时触发 | 构造 key="cert_pdf_gen:"+memberCertId，调用 redisUtil.getLock(key) 获取 Redisson 分布式锁并 lock.lock() | cert_pdf_gen:{memberCertId} | 获得生成锁，防止同一证书并发重复生成 PDF | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L431-L434`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L650-L652` |
| 7 | 仅在 L428 if (cosFileSize > 0) 不成立时触发 | 按逗号拆分 certImg，逐张 getFileBytesFromUrl 下载图片字节，调用 PdfUtils.imageBytesToPdf(bytes) 合成 PDF；pdf.length == 0 时抛出 ValidateException | PdfUtils.imageBytesToPdf | 得到 PDF 字节；生成为空时返回 HTTP 200、业务码 447，“证书生成失败！” | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L435-L441`, `xhy-common/src/main/java/com/shy/common/util/PdfUtils.java#L43-L110` |
| 8 | 仅在 L428 if (cosFileSize > 0) 不成立时触发 | 调用 cosClientUtils.uploadFile(pdf, shId, CosFilePathEnum.CERT, FileSuffixEnum.PDF) 上传 PDF，回填 certPdf/updateTime 后执行 memberCertMapper.updateByPrimaryKeySelective(memberCert) 更新 zp_member_cert，finally 中 lock.unlock() | zp_member_cert | 写库成功后返回新 PDF 地址；HTTP 200、业务码 0 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L442-L450`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1121` |

### 5.2 副作用汇总

- **db_write** `zp_member_cert`：memberCertMapper.updateByPrimaryKeySelective(memberCert) 回写 certPdf 与 updateTime（仅在本地产出 PDF 后执行）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L443-L445`）
- **redis** `cert_pdf_gen:{memberCertId}`：redisUtil.getLock 获取 Redisson 分布式锁，生成期间加锁、finally 中 lock.unlock() 释放（`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L650-L652`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L431-L434`）
- **file** `COS 证书 PDF（shy/{shId}/.../{uuid}.pdf）`：cosClientUtils.uploadFile 将合成 PDF 上传 COS；证书图片经 getFileBytesFromUrl 从 COS 下载（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1121`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L435-L442`）
- **transaction** `@DataSource(DataSourceType.WRITE)`：CertServiceImpl.getCertPdf 标注 @DataSource 强制使用写库数据源（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L674-L678`）

### 5.3 边界条件与异常分支

- memberCert 为空或不属于请求 shId → 返回 HTTP 200、业务码 447，“参数错误！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L421-L422`）
- memberCert.getCertImg() 为空白（未生成电子版证书图片） → 返回 HTTP 200、业务码 447，“尚未生成电子版证书图片！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L424-L425`）
- 仅在 L439 if (pdf.length == 0) 成立时触发：图片合成 PDF 结果为空 → 返回 HTTP 200、业务码 447，“证书生成失败！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L439-L440`）
- COS 上传发生 CosClientException → uploadFile 捕获异常并返回空串，接口仍以 HTTP 200 返回空 certPdf，且已回写 zp_member_cert（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L286-L295`）
- 缺少必填参数 shId/memberCertId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 参数类型转换失败（如 memberCertId 非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）

### 5.4 静态不可判定 / 待核实项

- getFileBytesFromUrl 下层实现未在切片中展示，下载失败时被 filter 掉 null，可能得到空图片列表。
- @Idempotent 切面对重复请求的具体拒绝/等待策略未在 digest 展开，幂等键由 IdempotentKeyUtil 生成。
- COS 上传异常时 uploadFile 返回空串但仍会回写 zp_member_cert，导致 certPdf 被置空。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.updateByPrimaryKeySelective(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L445` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByPrimaryKey(mcId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L151` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L421 if (memberCert == null \|\| !memberCert.getShId().equals(shId)) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L422` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L424 if (StringUtils.isBlank(memberCert.getCertImg())) | `new ValidateException("尚未生成电子版证书图片！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L425` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L439 if (pdf.length == 0) | `new ValidateException("证书生成失败！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L440` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L675`)
- **事件 / Redis / MQ 交互**：`getLock` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L432`); `getLock` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#certPdf(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L361-L367`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getCertPdf(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L674-L678`
- `[L2 service]` `com.shy.db.service.impl.MemberCertImportExportServiceImpl#getCertPdf(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L418-L451`
- `[L3 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getMemberCertByMcId(java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L149-L152`
- `[L3 component]` `com.shy.common.util.COSClientUtils#getCosObjectContentLength(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1265-L1282`
- `[L3 other]` `com.shy.common.util.RedisUtil#getLock(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652`
- `[L3 other]` `com.shy.common.util.PdfUtils#imageBytesToPdf(java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/PdfUtils.java#L43-L110`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L4 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L5 component]` `com.shy.common.util.COSClientUtils#decodeUtf8Key(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355`
- `[L5 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`

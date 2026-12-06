# `GET /admin/invoiceAgency/exportFeeList` — 导出劳务代开发放（Excel，与当前搜索条件一致、含全部页）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `acd8c3e9fd0e9ec3` |
| 声明路径模板 | `/admin/invoiceAgency/exportFeeList` |
| 解析后路径 | `/admin/invoiceAgency/exportFeeList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminInvoiceAgencyController#exportFeeList(java.lang.Integer,java.lang.String,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L174-L180` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `onlyLoggedIn` | `java.lang.Boolean` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/invoiceAgency/exportFeeList 导出劳务代开发放 Excel。需管理端 Bearer 令牌与请求签名鉴权，shId 由 @RequestShId 注入。服务调用 invoiceAgencyMapper.getFeeListByShId(shId,keyword,null) 读取 xhy_invoice_agency 与 xhy_user，结果为空抛业务码 447；随后用 EasyExcel 生成“劳务代开发放”工作簿并上传到 COS，返回文件访问地址。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入即执行） | 鉴权与参数绑定：管理端令牌/签名校验通过后，@RequestShId 注入 shId，可选 keyword、onlyLoggedIn 作为查询参数绑定 | GET /admin/invoiceAgency/exportFeeList | 进入 service.exportFeeListToExcel | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L174-L180`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 调用 invoiceAgencyMapper.getFeeListByShId(shId,keyword,null) 查询 xhy_invoice_agency 与 xhy_user，XML 使用 foreach/if 动态条件 | xhy_invoice_agency, xhy_user | 返回符合当前搜索条件的代开费用列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L122`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-L72` |
| 3 | 仅在查询结果列表为空时抛出异常 | 执行 AssertUtils.error(CollUtil.isEmpty(list), "暂无数据！") 校验列表非空 | xhy_invoice_agency | 非空继续导出；为空抛 ValidateException，映射业务码 447 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L123`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84` |
| 4 | 无条件（列表非空时执行） | 将 list 映射为 LaborAgencyFeeExcelBo，并调用 ExcelUtils.writeExcel(exportRows, "劳务代开发放", null, LaborAgencyFeeExcelBo.class) 生成 xlsx 字节 | LaborAgencyFeeExcelBo | 得到 Excel 字节数组（写出异常时返回空数组） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L125-L126`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148` |
| 5 | 无条件（Excel 生成后执行） | 调用 cosClientUtils.uploadFile(bytes, shId, "劳务代开发放", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX)，按 shy/{shId}/... 文件名上传 COS 并取 CDN 地址 | 腾讯云 COS | 文件上传对象存储，返回可访问 URL（上传异常时返回空串） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L127`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1153-L1155` |
| 6 | 无条件（上传完成返回后） | Controller 调用 ResponseUtil.ok(url) 返回导出文件地址 | ResponseUtil | 返回 HTTP 200、业务码 0，data 为文件 URL | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L178-L179`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **file** `腾讯云 COS`：cosClientUtils.uploadFile(bytes, shId, "劳务代开发放", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX) 生成 shy/{shId}...xlsx 并上传对象存储，失败仅记录日志并返回空串（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L127`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`）

### 5.3 边界条件与异常分支

- onlyLoggedIn 等参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 上下文注入失败（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 查询结果列表为空 → 返回 HTTP 200、业务码 447，提示“暂无数据！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L123`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 仅在 L113 if (needHead && headers == null && clazz == null) 成立时触发 → 返回 HTTP 200、业务码 447，提示“excel表头数据不能为空！”（本接口传入 clazz 故该分支通常不触发）（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- COS 上传抛出 CosClientException → 返回 HTTP 200、业务码 0，data 为空字符串 URL（异常被捕获仅记录日志）（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L291-L295`）

### 5.4 静态不可判定 / 待核实项

- onlyLoggedIn 入参在 exportFeeListToExcel 中未被使用（loggedInUserIds 直接传 null），其预期过滤行为无法静态确认。
- Excel 行数上限与单元格超长截断阈值未在切片中给出，依赖 ExcelUtils 通用逻辑。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.getFeeListByShId(shId,keyword,null)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L122` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72` |
| `read` (SELECT) | `xhy_user` | 无条件 | `invoiceAgencyMapper.getFeeListByShId(shId,keyword,null)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L122` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(list),"暂无数据！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L123` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminInvoiceAgencyController#exportFeeList(java.lang.Integer,java.lang.String,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L174-L180`
- `[L1 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#exportFeeListToExcel(java.lang.Integer,java.lang.String,java.lang.Boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L120-L128`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelRows(java.util.List)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#cellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#customerStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#getLongTextCellWriteHandler()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L402-L431`
- `[L6 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelCellValue(java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L65-L70`（条件：`L78 if (row instanceof List)`）
- `[L6 other]` `com.shy.common.export.excel.ExcelUtils#getWriteCellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L214-L228`
- `[L6 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelCellText(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L50-L63`（条件：`L419 if (cellValue != null && cellValue.length() > EXCEL_MAX_CELL_LENGTH)`）

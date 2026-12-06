# `POST /admin/invoiceAgency/saveSetting` — 保存开票设置

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6ce19bf6ebcca00b` |
| 声明路径模板 | `/admin/invoiceAgency/saveSetting` |
| 解析后路径 | `/admin/invoiceAgency/saveSetting` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminInvoiceAgencyController#saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L155-L160` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `agencySetting` | `com.shy.db.entity.XhyInvoiceAgencySetting` | 是 | - |  |

#### 请求对象展开：`agencySetting` (`com.shy.db.entity.XhyInvoiceAgencySetting`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `buyerName` | `java.lang.String` | 是 | NotBlank | 购方名称 |
| `buyerTaxNo` | `java.lang.String` | 是 | NotBlank | 购方税号 |
| `taxTypeNo` | `java.lang.String` | 是 | NotBlank | 税收分类编码 |
| `taxBureau` | `java.lang.String` | 是 | NotBlank | 电子税务局地区 |
| `ItemAlias` | `java.lang.String` | 否 | - | 开票项目别名 |
| `taxRate` | `java.lang.Integer` | 是 | NotNull | 税率 |
| `taxRegion` | `java.lang.String` | 是 | NotNull | 税收发生地，对应省市区 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端保存开票设置的接口（POST /admin/invoiceAgency/saveSetting），要求 admin 鉴权（Bearer 令牌 + 管理端主体类型，开发环境内网直连免登）。先校验 taxRegion 按逗号切分后至少 3 段，再按 shId 查询 xhy_invoice_agency_setting：不存在则 insertSelective 新增，存在则回填 id 后 updateByPrimaryKeySelective 更新，最终返回 HTTP 200、业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestBody XhyInvoiceAgencySetting，经 admin 鉴权后调用 invoiceAgencyService.saveSetting(agencySetting)；body 中的 shId 可能先被 TenantBodyShIdAdvice 以登录租户覆盖 | AdminInvoiceAgencyController#saveSetting, XhyInvoiceAgencySetting | 进入保存逻辑 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L155-L160`, `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28` |
| 2 | 无条件（前置校验通过后执行） | String[] arr = agencySetting.getTaxRegion().split(",") 后 AssertUtils.error(arr.length < 3,"暂不支持该区域！") 校验区域格式 | agencySetting.taxRegion | 切分不足 3 段抛 ValidateException，HTTP 200、业务码 447；否则继续 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L482-L483` |
| 3 | 无条件（前置校验通过后执行） | 调用 getSettingByShId 以 settingMapper.selectByExampleLimitOne(example) 按 shId 与 deleted=false 读取 xhy_invoice_agency_setting | xhy_invoice_agency_setting, settingMapper.selectByExampleLimitOne | 得到已有设置实体或 null | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L484`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L473-L478` |
| 4 | 仅在 L485 if (invoiceAgencySetting == null) 时触发 | 设置 createTime/updateTime 后调用 settingMapper.insertSelective(agencySetting) 新增 xhy_invoice_agency_setting 记录 | xhy_invoice_agency_setting, settingMapper.insertSelective | 新增一条开票设置记录 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L486-L488` |
| 5 | 仅在 L485 else !(invoiceAgencySetting == null) 时触发 | 回填已有 invoiceAgencySetting.getId()、设置 updateTime 后调用 settingMapper.updateByPrimaryKeySelective(agencySetting) 更新 xhy_invoice_agency_setting | xhy_invoice_agency_setting, settingMapper.updateByPrimaryKeySelective | 按主键选择性更新设置记录 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L490-L492` |
| 6 | 无条件（前置校验通过后执行） | controller 调用 ResponseUtil.ok() 包装成功响应 | ResponseUtil.ok | HTTP 200、业务码 0，body 无业务数据 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L158-L159`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_invoice_agency_setting`：settingMapper.insertSelective(agencySetting) 新增（L485 null 分支）或 settingMapper.updateByPrimaryKeySelective(agencySetting) 更新（else 分支）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L488`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L492`）

### 5.3 边界条件与异常分支

- taxRegion 按逗号切分后不足 3 段（如非“省,市,区”格式） → 返回 HTTP 200、业务码 447，提示“暂不支持该区域！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L482-L483`）

### 5.4 静态不可判定 / 待核实项

- TenantBodyShIdAdvice 是否覆盖 XhyInvoiceAgencySetting（是否实现 TenantShIdBody）未在 digest 中确认。
- taxRegion 为 null 时调用 split 会抛 NullPointerException，digest 未给出该异常的业务码映射。
- 并发首次保存时是否依赖 xhy_invoice_agency_setting 的唯一键兜底防重，切片中未体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_invoice_agency_setting` | L485 if (invoiceAgencySetting == null) | `settingMapper.insertSelective(agencySetting)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L488` |
| `write` (DML) | `xhy_invoice_agency_setting` | L485 else !(invoiceAgencySetting == null) | `settingMapper.updateByPrimaryKeySelective(agencySetting)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L492` |
| `read` (SELECT) | `xhy_invoice_agency_setting` | 无条件 | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L477` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(arr.length < 3,"暂不支持该区域！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L483` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminInvoiceAgencyController#saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L155-L160`
- `[L1 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L480-L494`
- `[L2 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getSettingByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L473-L478`

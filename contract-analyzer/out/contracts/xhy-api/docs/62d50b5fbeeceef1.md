# `GET /admin/prize_user/exportResult` — 中奖人员导出

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `62d50b5fbeeceef1` |
| 声明路径模板 | `/admin/prize_user/exportResult` |
| 解析后路径 | `/admin/prize_user/exportResult` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityPrizeUserController#exportResult(java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L156-L161` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：18） |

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
| `query` | `activityId` | `java.lang.Integer` | 是 | - |  |
| `query` | `prizeLevel` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端中奖人员导出接口，GET /admin/prize_user/exportResult，需管理端登录（Bearer 令牌、主体类型校验与请求签名）并通过 @RequestShId 注入租户 shId。流程为按 activityId、prizeLevel、shId 联查 zp_activity_prize_user 等五张表中奖名单，无数据抛 447，否则用 EasyExcel 生成「中奖记录」XLSX 并上传 COS，返回文件地址。无写库与跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（鉴权、签名校验与参数解析通过后执行） | 控制器接收必填 activityId、可选 prizeLevel 与 @RequestShId 注入的 shId，调用 activityPrizeUserService.exportResult(activityId,prizeLevel,shId) | AdminActivityPrizeUserController.exportResult | 进入导出流程；缺少 activityId 返回 443，类型转换失败返回 445 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L156-L160`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89-L92` |
| 2 | 无条件（前置校验通过后执行） | 调用 activityPrizeUserMapper.findPrizeUseList 联查 zp_activity_prize_user、zp_activity_prize、xhy_user、xhy_sign_up_user、xhy_member 得到 PrizeItemVo 列表 | zp_activity_prize_user, zp_activity_prize, xhy_sign_up_user | 返回中奖名单列表，空列表进入 447 分支 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167`, `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-L91` |
| 3 | 无条件（前置校验通过后执行） | 校验 prizeUseList，若 isEmpty() 为真则 throw new ValidateException("暂无数据可导出！") | prizeUseList | 返回 HTTP 200、业务码 447，提示「暂无数据可导出！」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L113-L114` |
| 4 | 无条件（前置校验通过后执行） | 调用 ExcelUtils.writeExcel(prizeUseList,"中奖记录",null,PrizeItemVo.class) 生成 XLSX 字节，内部先 truncateExcelRows 截断超长单元格再写 sheet | ExcelUtils.writeExcel, Excel 字节数组 | 得到 Excel 字节；needHead 且 headers 与 clazz 均为空时抛 447，写出异常被 catch 后返回空字节数组 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L116`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L116` |
| 5 | 无条件（前置校验通过后执行） | 调用 cosClientUtils.uploadFile 生成 shy/{shId}{path}{uuid}.xlsx 对象名并 cc.putObject 上传 COS | COS 对象存储, shy/{shId}/excel/*.xlsx | 上传成功返回 CDN 文件地址；捕获 CosClientException 时仅记日志并返回空串 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L117`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L288-L295` |
| 6 | 无条件（前置校验通过后执行） | 控制器用 ResponseUtil.ok(excel) 包装导出文件地址返回 | HTTP 响应体 | 返回 HTTP 200、业务码 0，data 为 xlsx 访问地址（上传失败时为空串） | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L160`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **file** `COS 对象存储 cosClientUtils.uploadFile / shy/{shId}/excel/*.xlsx`：生成 XLSX 字节后以 shy/{shId}{filePath}{uuid}.xlsx 为对象名调用 cc.putObject 上传，返回 genKey 拼出的 CDN 地址；上传异常时回退返回空串，不落库（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L283-L295`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120`）

### 5.3 边界条件与异常分支

- prizeUseList.isEmpty() 为真（该活动/奖项层级无中奖记录） → 返回 HTTP 200、业务码 447，消息「暂无数据可导出！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L113-L114`）
- ExcelUtils.writeExcel 调用时 needHead 为 true 且 headers、clazz 均为空 → 返回 HTTP 200、业务码 447，消息「excel表头数据不能为空！」（本接口传入 PrizeItemVo.class，通常不触发）（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- 缺少必填请求参数 activityId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- activityId 等参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestShId 上下文注入失败（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- Excel 写出过程抛异常（被 ExcelUtils 内部 catch） → 返回空字节数组并继续上传，最终 data 指向 0 字节文件，仍返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L144-L147`）
- COS putObject 抛 CosClientException → 仅记录 error 日志并返回空串地址，接口仍返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L291-L295`）

### 5.4 静态不可判定 / 待核实项

- findPrizeUseList 的 XML 仅可见 if 动态标签，具体过滤字段与表关联方式未完整展示
- PrizeItemVo 的导出列定义与字段注解未在可见切片中给出
- CosFilePathEnum.EXCEL 对应的具体目录值未在切片中展示
- 非开发环境下 @RequestShId 的会话租户取值链路未在切片中展示

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_activity_prize_user` | 无条件 | `activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91` |
| `read` (SELECT) | `zp_activity_prize` | 无条件 | `activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91` |
| `read` (SELECT) | `xhy_user` | 无条件 | `activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91` |
| `read` (SELECT) | `xhy_member` | 无条件 | `activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (prizeUseList.isEmpty()) | `new ValidateException("暂无数据可导出！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L114` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityPrizeUserController#exportResult(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L156-L161`
- `[L1 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#exportResult(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L110-L118`
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#findPrizeUseList(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L165-L168`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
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

# `GET /admin/import_exl/getMemberImportExcel` — 获取导入会员的excel模板

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1c5abedd4d2c20f6` |
| 声明路径模板 | `/admin/import_exl/getMemberImportExcel` |
| 解析后路径 | `/admin/import_exl/getMemberImportExcel` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminImportController#getMemberImportExcel(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L38-L46` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：26） |

> Javadoc: @param shId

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
| `query` | `memberType` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取会员导入 Excel 模板：按 @RequestShId 注入的 shId 读取租户全局表单配置，再按 memberType 取会员表单页与字段定义（memberType 为空或 0 时合并池字段与单位/个人会员表单），据此组装表头、必填清单与备注，生成必填项标红的 xlsx 字节流上传 COS 后返回下载地址。接口只读 xhy_global_form_config、xhy_form_page、xhy_form_field，无写库/事务/Feign；字段开启选项计数时会读 Redis 计数缓存，受管理端令牌+主体校验、签名校验与租户注入约束。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求到达控制器后执行） | 控制器接收必填 @RequestParam memberType 与 @RequestShId shId，调用 memberDataImportService.getMemberImportExcel(shId, memberType)，结果包装 ResponseUtil.ok 返回 | AdminImportController#getMemberImportExcel, Integer memberType | 进入服务层；成功时返回 HTTP 200、业务码 0 的 Excel 下载地址 | `xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L38-L46`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | getMemberPageFields 先调 getGlobalFormConfig(shId) 执行 formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config 租户全局表单配置 | xhy_global_form_config | 得到会员池/单位会员/个人会员/任职表单的表单 id 配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584` |
| 3 | 仅在 L2870 if (memberType == null \|\| memberType == 0) 成立时触发 | getPageList(shId, formId) 执行 pageMapper.selectByExample(example) 按 shId+formId+deleted=0、sort_order 排序查 xhy_form_page 表单页 | xhy_form_page | 得到表单页列表，并按 flag=MEMBER_FIELD_FORM 过滤参与后续组装 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996` |
| 4 | 仅在 L2870 if (memberType == null \|\| memberType == 0) 成立时触发 | getFields 经 FormQueryServiceImpl 执行 fieldMapper.selectByExample(example) 查 xhy_form_field 字段定义；字段 counterEnable 且 option 非空时再执行 redisUtil.get 读选项计数缓存 | xhy_form_field, Redis 选项计数缓存 | 得到字段定义与选项计数（缓存缺失时按未计数展示） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49` |
| 5 | 无条件（前置校验通过后执行） | 按 memberType 组装表头：memberType==2 移除单位名称字段、memberType==4 将分支机构设为必填、memberType==1 追加拟任职机构与拟任职职务列，并生成 heads 与 required 清单 | heads 表头, required 必填清单 | 得到每列带备注 note 的 Excel 表头与必填字段名集合 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L829-L863` |
| 6 | 无条件（前置校验通过后执行） | 调用 ExcelUtils.writeExcel(new ArrayList<>(0), 导入模板, heads, null, CellWriteHandler) 生成 xlsx 字节流，表头命中 required 时置红色 14 号字体与实心填充样式 | ExcelUtils.writeExcel | 得到模板字节数组；needHead 且 headers/clazz 均为空时抛 ValidateException | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L865-L892`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98` |
| 7 | 无条件（前置校验通过后执行） | 调用 cosClientUtils.uploadFile(bytes, shId, 导入模板, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX) 以 shy/<shId><路径>/导入模板-<时间戳>.xlsx 上传 COS 并返回访问地址 | COS 对象存储 | 返回 HTTP 200、业务码 0 的 COS 下载地址（data 为 excel 地址字符串） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L893`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT + 字段id + : + 选项id`：字段 counterEnable 且 option 非空时执行 redisUtil.get(...) 读取选项计数缓存（RedisTemplate.opsForValue 读取后解绑连接）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）
- **file** `COS 对象存储 / 导入模板 xlsx`：ExcelUtils.writeExcel 生成字节流后 cosClientUtils.uploadFile 以 shy/<shId>...xlsx 上传 COS 并返回访问地址（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L893`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1153-L1155`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 memberType → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- memberType 参数类型转换失败（非 Integer） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 无法注入登录租户 shId（@RequestShId 上下文缺失） → 返回 HTTP 200、业务码 426（NoAuthorityException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- Excel 表头数据为空（ExcelUtils 内部 needHead 且 headers、clazz 均为 null） → 返回 HTTP 200、业务码 447（ValidateException：excel表头数据不能为空！）（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）

### 5.4 静态不可判定 / 待核实项

- memberType 非 0 时走 getPageWithFields 同样读 xhy_form_page/xhy_form_field，但闭包把这两条读库标注在 L2870 分支下，两分支实际均会访问。
- 全局表单配置为 null 时 getMemberPageFields 直接取值可能 NPE，digest 未展示空配置保护。
- COS 上传失败时 COSClientUtils.uploadFile 捕获异常后返回空串，模板获取失败的具体响应未展开。
- Redis 选项计数缓存的键空间与过期策略未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_page` | L2870 if (memberType == null \|\| memberType == 0) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L2870 if (memberType == null \|\| memberType == 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/26 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminImportController#getMemberImportExcel(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L38-L46`
- `[L1 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#getMemberImportExcel(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L827-L894`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getMemberPageFields(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2861-L2900`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageWithFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2902-L2919`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L4 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelRows(java.util.List)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#cellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#customerStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#getLongTextCellWriteHandler()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L402-L431`
- `[L6 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`（条件：`L2870 if (memberType == null || memberType == 0)`）
- `[L6 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelCellValue(java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L65-L70`（条件：`L78 if (row instanceof List)`）
- `[L6 other]` `com.shy.common.export.excel.ExcelUtils#getWriteCellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L214-L228`

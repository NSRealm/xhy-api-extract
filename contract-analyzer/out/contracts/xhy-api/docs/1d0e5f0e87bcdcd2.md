# `GET /admin/expertApply/export` — 专家入会申请列表导出

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1d0e5f0e87bcdcd2` |
| 声明路径模板 | `/admin/expertApply/export` |
| 解析后路径 | `/admin/expertApply/export` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertApplyController#export(com.shy.common.dto.ExpertApplyDto,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L40-L45` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：109） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `modelAttribute` | `expertApplyDto` | `com.shy.common.dto.ExpertApplyDto` | 否 | - |  |

#### 请求对象展开：`expertApplyDto` (`com.shy.common.dto.ExpertApplyDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `keyword` | `java.lang.String` | 否 | - |  |
| `page` | `java.lang.Integer` | 否 | - |  |
| `limit` | `java.lang.Integer` | 否 | - |  |
| `applyStatus` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端专家入会申请列表导出接口（GET /admin/expertApply/export），需管理端 Bearer 令牌、请求签名校验与参数解析，@RequestShId 注入租户 shId。服务以 ExpertApplyDto 查询 zp_expert_apply（排除 applyStatus=-1，可按状态与关键字过滤），结果为空抛 447；随后回填专家分类与流程节点/执行人，读取全局表单配置后经 formService.formExportDataByPage 组装自定义字段答案，FormExportUtils 生成 Excel 并上传 COS 返回地址。接口只读库、无 Feign，主要副作用为 COS 文件上传，异常或数据不足时降级默认导出。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 GET，ExpertApplyDto 以 modelAttribute 绑定查询条件，@RequestShId 注入 shId 并 setShId，调用 expertApplyService.exportExpertApplyList。 | zp_expert_apply | 完成查询条件绑定与租户注入，进入导出流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L40-L45` |
| 2 | 无条件（前置校验通过后执行） | exportExpertApplyList 置 needPage=false 后由 getExpertApplies 按 shId、deleted=false、可选 applyStatus/keyword 及 update_time desc 执行 expertApplyMapper.selectByExample 查询 zp_expert_apply。 | zp_expert_apply | 得到当前租户符合条件的专家申请列表 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L508-L511`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L289-L308` |
| 3 | 仅在 CollUtil.isEmpty(expertApplies) 成立时触发 | AssertUtils.error 抛出 ValidateException（暂无数据!），导出流程中止。 |  | 返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L512` |
| 4 | 无条件（前置校验通过后执行） | setTagName 读取 xhy_global_form_config；配置了专家表单时经 getPagesWithAnswer 读取表单页/字段/答案，取分类字段答案用 classificationService.getTagNameByIds 查 xhy_classification 并回填 tagName。 | xhy_global_form_config, xhy_form_answer, xhy_classification | 回填专家分类名称；未配置专家表单时跳过 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L725-L778`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 5 | 仅在 L505 if (CommonUtil.collectionIsNotNull(processIds)) 成立时触发 | processApplicationService.setProcessUser 收集 processIds 后调用 getCurOperateUserInfoBatch，经 processLogMapper.findNodeLogs 等查询 xhy_process_log、xhy_process、xhy_process_node 并回填流程节点与执行人。 | xhy_process_log, xhy_process, xhy_process_node | 为每条申请回填当前流程节点与执行人信息 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L502-L514`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496` |
| 6 | 无条件（前置校验通过后执行） | 组装 customerHeaders 与 customerData（序号、姓名、手机号、单位名称、专家分类、修改时间、流程节点、执行人，空值以 - 填充）；recordIds 为空时 AssertUtils.error（暂无可导出的申请记录!）。 |  | 生成自定义列导出数据；recordIds 为空时返回 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L516-L537`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L519` |
| 7 | 无条件（前置校验通过后执行） | 调用 formService.getGlobalFormConfig(shId)，经 formQueryService 查询 xhy_global_form_config，取得 expertForm 表单 id 写入 FormExportDto。 | xhy_global_form_config | 得到自定义导出使用的专家表单 id 或 null | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L548-L554`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584` |
| 8 | 仅在 L550 if (globalFormConfig == null \|\| globalFormConfig.getExpertForm() == null) 不成立（配置存在）时触发 | formService.formExportDataByPage 读取表单答案（xhy_form_page/xhy_form_field/xhy_form_answer 等），FormExportUtils.writeFormExcel 生成 Excel 字节；无有效数据或异常时降级默认导出。 | xhy_form_answer, xhy_form_field | 生成自定义字段 Excel 字节；数据为空、行数不一致或异常时走 exportDefaultExpertApplyList 降级 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5624-L5675`, `xhy-common/src/main/java/com/shy/common/export/excel/exp/FormExportUtils.java#L20-L55` |
| 9 | 无条件（前置校验通过后执行） | cosClientUtils.uploadFile(bytes, shId, 「专家申请列表」, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX) 上传文件并返回地址，控制器 ResponseUtil.ok(address) 返回。 | COS | HTTP 200、业务码 0，返回导出文件 COS 地址 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L566-L571`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156` |

### 5.2 副作用汇总

- **file** `COS（CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX）`：cosClientUtils.uploadFile 将导出的 Excel 上传到 COS 并返回地址（callSite ExpertApplyServiceImpl.java#L571）；降级默认导出分支同样经 ExcelUtils/COSClientUtils 上传。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L566-L571`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`）
- **redis** `FIELD_OPTION_COUNT 选项计数缓存`：setTagName 读取表单字段答案时，字段开启计数且带选项则 RedisUtil.get 读取选项计数缓存（L47 分支）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 按条件查询专家申请结果为空 → 返回 HTTP 200、业务码 447（ValidateException：暂无数据!）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L511-L512`）
- 列表记录 id 全部为空导致 recordIds 为空 → 返回 HTTP 200、业务码 447（ValidateException：暂无可导出的申请记录!）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L517-L519`）
- 默认导出时表头数据缺失（needHead && headers == null && clazz == null） → 返回 HTTP 200、业务码 447（ValidateException：excel表头数据不能为空！）（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- 自定义字段导出抛异常（如无答案数据 447）、返回空数据、行数与 recordIds 不一致或生成空文件 → 捕获异常并降级 exportDefaultExpertApplyList，仍返回 HTTP 200、业务码 0（默认导出地址）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5631-L5632`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L557-L575`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- exportDefaultExpertApplyList 源码切片被截断，默认导出列与 COS 上传细节未完整展示。
- formExportDataByPage、FormExportUtils.writeFormExcel 源码被截断，导出列与分页读取细节未知。
- formService.getPagesWithAnswer、classificationService.getTagNameByIds 代码被截断，关联查询范围未展示。
- eventsAndInfra 仅显示字段选项计数 Redis 读取，缓存命中/未命中行为未展示。
- GET /export 同样经过 SignValidInterceptor 签名校验，签名失败的具体错误码未在 responses 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_apply` | 无条件 | `expertApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L308` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_process_log` | L505 if (CommonUtil.collectionIsNotNull(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L505 if (CommonUtil.collectionIsNotNull(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | L505 if (CommonUtil.collectionIsNotNull(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2953` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_apply_field` | L1654 if (isApply) | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `read` (SELECT) | `xhy_process` | L505 if (CommonUtil.collectionIsNotNull(processIds)) | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | L505 if (CommonUtil.collectionIsNotNull(processIds)) | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(expertApplies),"暂无数据!")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L512` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(recordIds),"暂无可导出的申请记录!")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L519` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L5631 if (CollUtil.isNotEmpty(recordIds) && CollUtil.isEmpty(answersList)) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/109 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertApplyController#export(com.shy.common.dto.ExpertApplyDto,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L40-L45`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#exportExpertApplyList(com.shy.common.dto.ExpertApplyDto)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L508-L576`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getExpertApplies(com.shy.common.dto.ExpertApplyDto)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L289-L309`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#setTagName(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L725-L778`
- `[L2 service]` `com.shy.db.process.pipeline.ProcessApplicationService#setProcessUser(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L502-L514`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#buildExpertApplyProcessNodeText(com.shy.db.entity.ZpExpertApply)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L979-L1003`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#buildExpertApplyProcessExecutorName(com.shy.db.entity.ZpExpertApply)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L1005-L1010`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#exportDefaultExpertApplyList(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L578-L598`（条件：`L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#formExportDataByPage(com.shy.common.dto.export.FormExportDto)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5624-L5675`
- `[L2 component]` `com.shy.common.export.excel.exp.FormExportUtils#writeFormExcel(com.shy.common.entity.FormExportResult)` → `xhy-common/src/main/java/com/shy/common/export/excel/exp/FormExportUtils.java#L20-L55`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.util.List,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1635-L1650`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getTagNameByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L316-L326`
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#buildTagName(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L788-L805`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfoBatch(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496`（条件：`L505 if (CommonUtil.collectionIsNotNull(processIds))`）
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`（条件：`L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)`）
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`（条件：`L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6105-L6108`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getUserMap(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6114-L6120`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#genPageFiledList(java.lang.Integer,java.lang.Long,java.util.List,com.shy.common.dto.export.FormExportDto)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6155-L6201`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getSubFormAnswers(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6132-L6136`

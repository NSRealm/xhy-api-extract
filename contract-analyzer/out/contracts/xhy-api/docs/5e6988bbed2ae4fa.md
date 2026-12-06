# `GET /admin/apply_user/export` — export

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5e6988bbed2ae4fa` |
| 声明路径模板 | `/admin/apply_user/export` |
| 解析后路径 | `/admin/apply_user/export` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberApplyController#export(com.shy.common.dto.ApplyUserDto,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L47-L51` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：124） |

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
| `modelAttribute` | `applyUserDto` | `com.shy.common.dto.ApplyUserDto` | 否 | - |  |

#### 请求对象展开：`applyUserDto` (`com.shy.common.dto.ApplyUserDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `page` | `java.lang.Integer` | 否 | - |  |
| `limit` | `java.lang.Integer` | 否 | - |  |
| `branchId` | `java.lang.Integer` | 否 | - |  |
| `nodeId` | `java.lang.Long` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 否 | - |  |
| `practitionerType` | `java.lang.Long` | 否 | - |  |
| `startTime` | `java.util.Date` | 否 | - |  |
| `endTime` | `java.util.Date` | 否 | - |  |
| `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `applyType` | `java.lang.Integer` | 否 | - | 申请类型，11-申请入会 12-企业入驻 13 任职申请 |
| `keyword` | `java.lang.String` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端入会申请导出接口（GET /admin/apply_user/export），经 Bearer 令牌、管理端主体类型与请求签名校验，并由 @RequestShId 注入租户 shId。服务层按会员类型查申请表单配置，构造条件查询入会申请并用 @ExcelProperty 字段组装导出数据，再经 FormServiceImpl.exportExcel 生成 Excel 上传 COS 返回下载 URL。全程只读数据库，无写库与 Feign 调用，主要副作用为 COS 文件上传与 Redis 选项计数缓存读取。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 接收 GET /export 请求，把 @RequestShId 注入的租户 shId 写入 ApplyUserDto，经 Bearer 令牌/管理端主体校验与请求签名拦截后调用 userApplyExportService.export。 | admin/apply_user/export, ApplyUserDto | 进入导出服务 export(applyUserDto) | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L47-L51`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 校验 applyUserDto.memberType 非空，为空抛 ValidateException“请选择申请类型！”；调用 getMemberApplyFormId 以 memberApplyTypeMapper.selectByExampleLimitOne 查 xhy_member_apply_type 取 formId，查不到抛 447。 | xhy_member_apply_type, UserApplyExportServiceImpl.export | 得到 formId；memberType 为空或表单缺失时返回业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L53-L56`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306-L307` |
| 3 | 仅在 L247 if (applyUserDto.getNodeId() != null) 成立时触发 | 调用 processService.getProcessIdByNodeId，经 processMapper.selectByExample 按 shId/nodeId 查 xhy_process 取流程 ID；结果为空抛 ValidateException“暂无记录”。 | xhy_process, getProcessIdByNodeId | 得到 processIds 作为 processId in 条件；为空返回业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L109-L115`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L249-L250` |
| 4 | 仅在 L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword())) 成立时触发 | 调用 getSearchSubjectIds 按 memberType 经 userService.getIdsByUsername 查 xhy_user（queryUsers 分支）及单位主体；subjectIds 为空抛“暂无记录”，非空作为 subjectId in 条件。 | xhy_user, getSearchSubjectIds | 得到主体 ID 列表作为查询条件；无匹配主体返回业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L255-L262`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| 5 | 无条件（前置校验通过后执行） | 执行 memberApplyMapper.selectByExample 按 shId/deleted/applyType 等条件查 xhy_member_apply（create_time desc，needPage=false 不分页），再 setOtherInfo 补充分会/流程/职位/支付信息；为空 AssertUtils.error“暂无数据!”。 | xhy_member_apply, setOtherInfo | 得到待导出申请列表；为空返回业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L264-L271`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61` |
| 6 | 仅在 L357 if (needChamberName) 成立时触发 | buildApplyExportBos 调 branchService.getBranchMap(shId,true)，先经 chamberBranchMapper.selectByExample 查 zp_chamber_branch，再执行 chamberMapper.selectByPrimaryKey(shId) 查 zp_chamber 取商会简称。 | zp_chamber, zp_chamber_branch | 得到分会 ID 到名称的映射（0 映射为商会简称）用于导出 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |
| 7 | 无条件（前置校验通过后执行） | 遍历列表调用 buildApplyExportBos 组装 UserApplyExportBo（支付/审核/流程状态），提取 @ExcelProperty 生成 customerHeaders 与 customerData，收集 recordIds 构造 FormExportDto（needAttachments=false）并调用 formService.exportExcel。 | UserApplyExportBo, FormExportDto | 生成导出请求参数并进入表单导出服务 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L63-L97` |
| 8 | 无条件（前置校验通过后执行） | formService.exportExcel 调 formExportDataByPage 分页读表单答案（xhy_form_page/xhy_form_field/xhy_form_answer/xhy_global_form_config 等），再由 uploadToCos 经 FormExportUtils.writeFormExcel 生成 xlsx 并 cosClientUtils.uploadFile 上传 COS。 | xhy_form_answer, COS 对象存储 | 返回文件 URL，经 ResponseUtil.ok 返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5619-L5621`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5580-L5587` |

### 5.2 副作用汇总

- **file** `COS 对象存储（cosClientUtils.uploadFile）`：FormExportUtils.writeFormExcel 生成 xlsx 后经 cosClientUtils.uploadFile 上传 COS 并返回文件 URL，不写数据库（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5582-L5583`）
- **cache** `Redis 键 Constants.FIELD_OPTION_COUNT + 字段/选项 ID`：组装表单答案时经 redisUtil.get 读取选项计数缓存（仅在 counterEnable 且 option 非空时触发）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- applyUserDto.memberType 为 null → HTTP 200、业务码 447，抛出 ValidateException“请选择申请类型！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L54`）
- 会员类型未配置申请表单（applyType 为 null 或 formId=0） → HTTP 200、业务码 447，AssertUtils.error“未找到对应会员类型的申请表单！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`）
- 按条件查询的申请列表为空 → HTTP 200、业务码 447，AssertUtils.error“暂无数据!”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61`）
- 传入 nodeId 但没有对应流程记录 → HTTP 200、业务码 447，抛出 ValidateException“暂无记录”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250`）
- 传入 keyword 但未匹配到任何主体 → HTTP 200、业务码 447，抛出 ValidateException“暂无记录”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L260`）
- recordIds 非空但表单答案列表为空 → HTTP 200、业务码 447，抛出 ValidateException“暂无数据！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632`）
- 导出表头为空（needHead 且 headers/clazz 均为空） → HTTP 200、业务码 447，抛出 ValidateException“excel表头数据不能为空！”（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`）
- @RequestShId 等上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- setOtherInfo 源码切片被截断，其内部读取 xhy_process_log/xhy_process_node/zp_job/zp_pay_notify 等表的先后与条件无法完全静态确认。
- formExportDataByPage 源码未展示，分页读取 xhy_form_page/xhy_form_field/xhy_form_answer/xhy_global_form_config 的具体查询条件由 dbOps 静态推断。
- COS 上传的 bucket、路径规则与失败重试依赖 cosClientUtils 实现，未在切片中展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L269` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `xhy_process` | L247 if (applyUserDto.getNodeId() != null) | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L113` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1004` |
| `read` (SELECT) | `xhy_user` | L383 if (queryUsers) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2953` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (applyUserDto.getMemberType() == null) | `new cn.hutool.core.exceptions.ValidateException("请选择申请类型！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(list),"暂无数据!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L249 if (CollUtil.isEmpty(processIds)) | `new ValidateException("暂无记录")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L259 if (subjectIds.isEmpty()) | `new ValidateException("暂无记录")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L260` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L5631 if (CollUtil.isNotEmpty(recordIds) && CollUtil.isEmpty(answersList)) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/124 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberApplyController#export(com.shy.common.dto.ApplyUserDto,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L47-L51`
- `[L1 service]` `com.shy.db.service.impl.UserApplyExportServiceImpl#export(com.shy.common.dto.ApplyUserDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L51-L98`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getMemberApplies(com.shy.common.dto.ApplyUserDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L221-L273`
- `[L2 service]` `com.shy.db.service.impl.UserApplyExportServiceImpl#buildApplyExportBos(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L133-L162`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#exportExcel(com.shy.common.dto.export.FormExportDto)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5613-L5622`
- `[L3 service]` `com.shy.db.service.impl.ProcessServiceImpl#getProcessIdByNodeId(int,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L96-L99`（条件：`L247 if (applyUserDto.getNodeId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getSearchSubjectIds(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L368-L400`（条件：`L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword()))`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#setOtherInfo(int,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L288-L366`
- `[L3 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#formExportDataByPage(com.shy.common.dto.export.FormExportDto)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5624-L5675`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#uploadToCos(com.shy.common.dto.export.FormExportDto,com.shy.common.entity.FormExportResult)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5580-L5587`
- `[L4 service]` `com.shy.db.service.impl.ProcessInstanceServiceImpl#getProcessIdByNodeId(int,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L109-L115`（条件：`L247 if (applyUserDto.getNodeId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getIdsByUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L177-L180`（条件：`L383 if (queryUsers)`）
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L78-L81`（条件：`L388 if (queryCompanies)`）
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getCompanyIdsByAdminIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L123-L126`（条件：`L388 if (queryCompanies)`）
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfoBatch(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496`
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907`
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101`（条件：`L302 if (applyType == 13)`）
- `[L4 service]` `com.shy.db.service.impl.JobServiceImpl#getTitleMapByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L997-L1005`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147`
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L187-L190`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6105-L6108`

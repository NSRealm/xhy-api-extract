# `GET /admin/signUp/exportRequestList` — 导出报名审核列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bc68c4ee5aab53e6` |
| 声明路径模板 | `/admin/signUp/exportRequestList` |
| 解析后路径 | `/admin/signUp/exportRequestList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#exportRequestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L240-L255` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |

> Javadoc: 导出待审核的活动记录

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
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `suId` | `java.lang.Long` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `keyType` | `java.lang.Integer` | 否 | - |  |
| `query` | `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `feeId` | `java.lang.Long` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端导出待审核报名记录接口（GET /admin/signUp/exportRequestList），需管理员 Bearer 令牌与 admin 主体类型，租户由 @RequestShId 注入，并用 @AdminOperateLog(EXPORT_ACTIVITY_AUDIT) 记录操作审计。先按 keyword+keyType 解析用户或报名申请范围，再联表查询审核列表并补齐票种费用、报名人与审核人信息，生成 Excel 上传 COS 后返回文件 URL；全程只读库，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | Controller 接收 suId、keyword、keyType、shId、auditStatus、type、feeId，@AdminOperateLog(EXPORT_ACTIVITY_AUDIT) 记录导出审计后调用 signUpRequestService.exportActivityFeeAuditing(...) | AdminOperateLog 审计, exportActivityFeeAuditing | 进入导出服务，最终返回 COS 文件 URL | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L251-L254`, `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69` |
| 2 | 仅在 L288 if (keyType == 2) 成立时触发 | 调用 payNotifyService.getUserIdsByCondition(keyword, shId, null) 按关键词反查用户 id 集合 | userPoolSpi, 会员范围查询 | userIds 为空时抛 ValidateException(“暂无数据！”)，业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L287-L292`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L441` |
| 3 | 仅在 L438 if (StringUtils.isNotBlank(keyword)) 成立时触发 | userPoolSpi.getIdsByUsernameOrCompanyName 经 UserServiceImpl 转发到 userQueryService，最终 userMapper.selectByExample(example) 查 xhy_user | xhy_user | 按姓名或单位名关键字命中用户 id 列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L438-L442`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L184` |
| 4 | 仅在 L445 if (adminId != null) 成立时触发 | memberUserSpi.getUserIdsByAdminId → memberUserMapper.getUserIdsByAdminId 查 xhy_member_user，并经 memberQueryService.getByAdminId 走 memberMapper.selectByExample 查 xhy_member，合并去重 | xhy_member_user, xhy_member | 返回管理员关联的会员用户 id；与关键词结果取交集 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L445-L451`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1157-L1162`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L147` |
| 5 | 仅在 L293 if (keyType == 1) 成立时触发 | 调用 signUpUserQuerySupport.getRequestIdByCondition(keyword, shId, suId)，由 signUpUserMapper.getRequestIdByCondition 查 xhy_sign_up_user 反查报名申请 id | xhy_sign_up_user | requestIds 为空时抛 ValidateException(“暂无数据！”)，业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L293-L297`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L86-L88` |
| 6 | 无条件（前置校验通过后执行） | requestMapper.getActivityAuditing(shId, suId, userIds, auditStatus, type, requestIds, feeId) 执行 XML 动态联表查询，读取 xhy_sign_up_request、xhy_sign_up_info、xhy_sign_up_user、xhy_user、xhy_member、xhy_sign_request_fee、zp_pay_notify | xhy_sign_up_request, xhy_sign_request_fee, zp_pay_notify | 得到 ActivityFeeAuditingExportBo 审核记录列表 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-L152` |
| 7 | 仅在 L311 if (!requestIds.isEmpty()) 成立时触发 | setFeeName 内 requestFeeMapper.getFeeListByRequestIds(requestIds) 查 xhy_sign_request_fee、xhy_sign_up_fee，按 requestId 分组后回填 feeName 与 totalFee | xhy_sign_request_fee, xhy_sign_up_fee | 导出行的票种名称与总费用被补齐 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L310-L324`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L327-L330` |
| 8 | 无条件（前置校验通过后执行） | setSignUpUsername 经 signUpUserQuerySupport.getByRequestIds(requestIds) 批量查 xhy_sign_up_user 回填报名人；fillAuditUserNames 经 MemberUserService.getByIds 查 xhy_user 回填审核人 | xhy_sign_up_user, xhy_user | 导出行的报名人姓名与审核人展示名被补齐，审核人缺失时填短横线 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L216-L228` |
| 9 | 无条件（前置校验通过后执行） | ExcelUtils.writeExcel(activityAuditing, 活动审核列表, null, ActivityFeeAuditingExportBo.class) 生成 xlsx 字节，再 cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX) 上传 COS | Excel 字节流, COS 文件 | 生成 shy/{shId}/...xlsx 文件并返回访问 URL（COS 异常时返回空串） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L304-L306`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120` |
| 10 | 无条件（前置校验通过后执行） | Controller 用 ResponseUtil.ok(url) 包装导出文件地址返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为导出文件 URL | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L253-L254`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **file** `COS shy/{shId} 目录下导出 Excel`：ExcelUtils.writeExcel 生成 xlsx 字节流，cosClientUtils.uploadFile 上传 COS 并返回访问 URL（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L304-L306`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120`）

### 5.3 边界条件与异常分支

- keyType=2 且关键词未命中任何用户（仅在 L290 if (CollUtil.isEmpty(userIds)) 成立时） → 返回 HTTP 200、业务码 447，提示“暂无数据！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L290-L291`）
- keyType=1 且关键词未命中报名申请（仅在 L295 if (CollUtil.isEmpty(requestIds)) 成立时） → 返回 HTTP 200、业务码 447，提示“暂无数据！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L295-L296`）
- Excel 导出时表头数据为空（仅在 L113 if (needHead && headers == null && clazz == null) 成立时） → 返回 HTTP 200、业务码 447，提示“excel表头数据不能为空！”（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- suId、keyType、auditStatus、type、feeId 等参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 上下文注入缺失（@RequestShId 解析不到租户身份） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- COS 上传抛 CosClientException → 记录错误日志并返回空 URL（backUrl 为空串），接口仍按 200/业务码 0 返回空地址（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L286-L295`）

### 5.4 静态不可判定 / 待核实项

- 本接口调用 getUserIdsByCondition 时 adminId 传 null，方法内 L445 if (adminId != null) 的管理员范围分支实际不会触发。
- getActivityAuditing 的 XML 动态 SQL（foreach/if/trim）具体生效条件未完全展开，空筛选时的回退行为无法静态确认。
- ActivityFeeAuditingExportBo 的导出列定义与 ExcelUtils 写出细节未纳入切片。
- COS 上传失败仅记录日志并返回空串，前端如何处理空 URL 未静态确认。
- memberUserMapper.getUserIdsByAdminId 与 MemberQueryServiceImpl 的分批、去重细节未在切片中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_request_fee` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_user` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_member` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_user` | L293 if (keyType == 1) | `signUpUserMapper.getRequestIdByCondition(keyword,shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L87` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1111-1120` |
| `read` (SELECT) | `xhy_sign_request_fee` | L311 if (!requestIds.isEmpty()) | `requestFeeMapper.getFeeListByRequestIds(requestIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58` |
| `read` (SELECT) | `xhy_sign_up_fee` | L311 if (!requestIds.isEmpty()) | `requestFeeMapper.getFeeListByRequestIds(requestIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58` |
| `read` (SELECT) | `xhy_user` | L438 if (StringUtils.isNotBlank(keyword)) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L184` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L290 if (CollUtil.isEmpty(userIds)) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L291` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L295 if (CollUtil.isEmpty(requestIds)) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#exportRequestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L240-L255`
- `[L1 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#exportActivityFeeAuditing(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L283-L307`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getUserIdsByCondition(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L454`（条件：`L288 if (keyType == 2)`）
- `[L2 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getRequestIdByCondition(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L82-L88`（条件：`L293 if (keyType == 1)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#setFeeName(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L309-L325`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#setSignUpUsername(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#fillAuditUserNames(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L213-L246`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L3 service]` `com.shy.db.member.spi.UserPoolSpiImpl#getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L30-L34`（条件：`L438 if (StringUtils.isNotBlank(keyword))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestFeeByRequestIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L327-L330`（条件：`L311 if (!requestIds.isEmpty())`）
- `[L3 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getByRequestIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L58-L79`（条件：`L202 if (CollUtil.isNotEmpty(list))`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L172-L175`（条件：`L438 if (StringUtils.isNotBlank(keyword))`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
- `[L4 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L178-L185`（条件：`L438 if (StringUtils.isNotBlank(keyword))`）
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelRows(java.util.List)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#cellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212`

# `GET /minaAdmin/signUp/exportRequestList` — 导出报名审核列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a153cec4f0fc5bb5` |
| 声明路径模板 | `/minaAdmin/signUp/exportRequestList` |
| 解析后路径 | `/minaAdmin/signUp/exportRequestList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminSignUpController#exportRequestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminSignUpController.java#L129-L143` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |

> Javadoc: 导出待审核的活动记录

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `query` | `suId` | `java.lang.Long` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyType` | `java.lang.Integer` | 否 | - |  |
| `query` | `feeId` | `java.lang.Long` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /minaAdmin/signUp/exportRequestList 供管理端导出报名审核列表：管理端 Bearer 会话与 /minaAdmin 主体校验、请求签名、全局 IP+URI 频控生效，shId 为必填查询参数。服务先按 keyword 与 keyType 反查报名人或报名申请 id（无匹配抛 447「暂无数据！」），再执行 requestMapper.getActivityAuditing 多表联查审核行，补齐票种名称与费用、报名人姓名、审核人展示名，最后用 ExcelUtils.writeExcel 生成《活动审核列表》并由 cosClientUtils.uploadFile 上传 COS。接口无写库与跨服务 Feign，副作用仅为生成并上传 xlsx 文件。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权与横切校验：/minaAdmin 主体类型、Bearer 会话、请求签名、IP+URI 频控，并校验必填查询参数 shId | /minaAdmin/signUp/exportRequestList | 校验通过进入控制器；缺失 shId 或参数类型错误由 GlobeExceptionHandler 转 443/445 | `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminSignUpController.java#L140-L142` |
| 2 | 仅在 L288 if (keyType == 2) 成立时触发 | 调用 payNotifyService.getUserIdsByCondition(keyword,shId,null)，经 UserPoolSpi 反查用户 id；结果为空抛 ValidateException(暂无数据！) | xhy_user | 得到 userIds 过滤集；为空返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L287-L292`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L443` |
| 3 | 仅在 L293 if (keyType == 1) 成立时触发 | 调用 signUpUserQuerySupport.getRequestIdByCondition(keyword,shId,suId)，即 signUpUserMapper.getRequestIdByCondition(keyword,shId,suId)；为空抛 ValidateException(暂无数据！) | xhy_sign_up_user | 得到 requestIds 过滤集；为空返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L293-L297`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L86-L87` |
| 4 | 无条件（前置校验通过后执行） | 执行 requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)，动态 SQL 联查 xhy_sign_up_request、xhy_sign_up_info、xhy_user、xhy_member、xhy_sign_request_fee、zp_pay_notify | xhy_sign_up_request, xhy_sign_up_info, xhy_sign_request_fee | 得到 List<ActivityFeeAuditingExportBo> 审核导出行（可能为空列表） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L300`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| 5 | 仅在 L311 if (!requestIds.isEmpty()) 成立时触发 | setFeeName 调用 requestFeeMapper.getFeeListByRequestIds(requestIds) 查 xhy_sign_request_fee、xhy_sign_up_fee，按 requestId 分组回填票种名称与合计费用 | xhy_sign_request_fee, xhy_sign_up_fee | 导出行 feeName/totalFee 被补齐；未匹配票种时费用置 0 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L309-L330`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58` |
| 6 | 无条件（前置校验通过后执行） | setSignUpUsername 调用 signUpUserQuerySupport.getByRequestIds(requestIds)，内部 signUpUserMapper.selectByExample 查未删除报名人（xhy_sign_up_user）并逗号拼接姓名 | xhy_sign_up_user | 导出行 signUpUsername 回填；无报名人时保持空 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L58-L79` |
| 7 | 无条件（前置校验通过后执行） | fillAuditUserNames 收集 auditUserId，经 MemberUserService.getByIds(auditIds) 查 xhy_user 生成「用户名(手机号)」审核人展示名 | xhy_user | 导出行 auditUserName 回填；查不到用户时填 - | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L213-L246`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147` |
| 8 | 无条件（前置校验通过后执行） | 调用 ExcelUtils.writeExcel(activityAuditing,活动审核列表,null,ActivityFeeAuditingExportBo.class) 生成 xlsx 字节数组 | 活动审核列表.xlsx | 得到 byte[] Excel 内容；表头与实体类同时缺失时抛 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L304`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148` |
| 9 | 无条件（前置校验通过后执行） | 调用 cosClientUtils.uploadFile(bytes,shId,CosFilePathEnum.EXCEL,FileSuffixEnum.XLSX) 将 xlsx 上传 COS 并生成访问地址 | COS Excel 导出文件 | 返回文件 url；COS putObject 异常时记录日志并返回空串 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L306`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121` |
| 10 | 无条件（前置校验通过后执行） | 控制器用 ResponseUtil.ok(url) 包装导出文件地址返回 | HTTP 响应体 | HTTP 200、业务码 0、data 为导出文件 url | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminSignUpController.java#L141-L142`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **file** `COS xlsx 导出文件（活动审核列表）`：ExcelUtils.writeExcel 生成 xlsx 字节后由 cosClientUtils.uploadFile 上传，对象名形如 shy/{shId}/<EXCEL>/<uuid>.xlsx（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L304-L306`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`）

### 5.3 边界条件与异常分支

- keyType==2 且按关键字查不到任何用户（userIds 为空集合） → HTTP 200、业务码 447、提示「暂无数据！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L290-L291`）
- keyType==1 且按关键字查不到报名申请（requestIds 为空集合） → HTTP 200、业务码 447、提示「暂无数据！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L295-L296`）
- ExcelUtils.writeExcel 的 headers 与实体类 clazz 同时为 null → HTTP 200、业务码 447、提示「excel表头数据不能为空！」（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- 缺少必填查询参数 shId → HTTP 200、业务码 443（MissingServletRequestParameterException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- suId/feeId/keyType/auditStatus 等参数类型转换或绑定失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- COS putObject 抛 CosClientException → 后端记录日志并返回空 url，接口仍为 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L291-L295`）

### 5.4 静态不可判定 / 待核实项

- getActivityAuditing 为 foreach/if/trim 动态 SQL，具体联表与过滤条件未在 digest 中展开。
- keyType 非 1/2 时 keyword 不参与过滤，其分页与结果上限规则未静态展开。
- getUserIdsByCondition 依赖 UserPoolSpi 各域实现，用户搜索匹配规则未展开。
- Excel 列头由 ActivityFeeAuditingExportBo 注解决定，字段清单未展开。
- COS 地址生成规则（genKey/域名/有效期）源码被截断，最终 url 形态无法确认。
- zp_pay_notify 出现在 tablesRead，但 digest 未给出对应 dbOp 来源。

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

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminSignUpController#exportRequestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminSignUpController.java#L129-L143`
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

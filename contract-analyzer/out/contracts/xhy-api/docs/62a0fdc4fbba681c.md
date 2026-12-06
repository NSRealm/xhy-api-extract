# `POST /mms/pay/getApplyInfo` — getApplyInfo

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `62a0fdc4fbba681c` |
| 声明路径模板 | `/mms/pay/getApplyInfo` |
| 解析后路径 | `/mms/pay/getApplyInfo` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsPayController#getApplyInfo(java.util.List,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L135-L139` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：22） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `applyIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
        "number",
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/pay/getApplyInfo：按协会 shId 与一批报名申请 id 汇总待缴会费金额。接口要求 Bearer 令牌，applyIds 与 shId 均为必填 @RequestParam，未注入 @LoginInfo 主体；service 先断言集合非空，再读 xhy_member_apply、zp_job、xhy_global_config，并逐条计算会费（按分支可能读 xhy_user、xhy_company_employee_permission、xhy_member、xhy_member_user）后求和返回。静态闭包内无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定 @RequestParam List<Long> applyIds 与 Integer shId。 | applyIds, shId | 参数就绪；缺失返回 HTTP 200 业务码 443，类型转换失败返回业务码 445。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L135-L136`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66` |
| 2 | 无条件（前置校验通过后执行） | userApplyService.getApplyInfoByIds(shId, applyIds) 内 AssertUtils.error(applyIds.isEmpty(),「请选择待支付的记录！」) 校验集合非空。 | UserApplyService.getApplyInfoByIds | 非空继续；为空返回 HTTP 200 业务码 447「请选择待支付的记录！」。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L791-L792` |
| 3 | 无条件（前置校验通过后执行） | 按 shId、id in applyIds 构造 ZPExample，memberApplyMapper.selectByExample(example) 查 xhy_member_apply，并提取 applyJob 去重。 | xhy_member_apply | 得到报名申请列表与去重后的职位 id 集合。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L793-L796` |
| 4 | 无条件（前置校验通过后执行） | jobService.getByIds(jobIds) → jobMapper.selectByExample 查 zp_job（deleted=0）并组装 id 到 TKJob 的映射，空集合直接返回空 Map。 | zp_job | 得到职位 Map；applyJob 无对应职位时取值缺失。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L797`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L848` |
| 5 | 无条件（前置校验通过后执行） | chamberConfigService.getGlobalConfig(shId) → globalConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_config，作为会费计价配置。 | xhy_global_config | 得到协会全局配置（可能为 null）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L798`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59` |
| 6 | 仅在 L143 if (memberApply.getMemberType() == 1) 成立时触发 | 个人会员分支：userQueryService.getById → userMapper.selectByPrimaryKey 读 xhy_user，再按员工折扣计算基础会费 baseFee。 | xhy_user | 得到 baseFee；job 为 null 时返回 null，用户不存在时退回职位会费。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L138-L149`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 7 | 仅在 L1055 if (hasEmployeeFeeDiscount(authPermission)) 成立时触发；其中单位会员子分支仅在 L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) 成立时触发 | getPermissionConfig 查 xhy_company_employee_permission（shId/deleted=0/type），命中后按条件读 xhy_member_user（XML）、xhy_member 判定有效会员与员工折扣系数。 | xhy_company_employee_permission, xhy_member_user, xhy_member | 返回员工折扣系数；未命中或会员失效时返回 1（不打折）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1087-L1094`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L157-L162` |
| 8 | 无条件（前置校验通过后执行） | calculateMembershipPayFee 按 job.feeType、动态缴费开关与会员价配置（含 V2 零元入会价）计算单条会费，stream reduce 累加后 ResponseUtil.ok(fee)。 | BigDecimal, MmsPayController.getApplyInfo | 返回累计应缴金额（无匹配申请时为 0）；payYear 小于等于 0 时抛 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L241-L278`, `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L137-L138` |

### 5.3 边界条件与异常分支

- 缺少必填参数 applyIds 或 shId → 返回 HTTP 200、业务码 443。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- applyIds 或 shId 参数类型转换失败 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- applyIds 为空集合 → 返回 HTTP 200、业务码 447，提示「请选择待支付的记录！」。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L792`）
- 缴费年数 years 小于等于 0 → 返回 HTTP 200、业务码 447，提示「缴费年数必须大于0！」。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L245-L246`）
- applyIds 均不属于该协会，查不到任何会员申请 → job 集合与累加流为空，返回金额 0（BigDecimal.ZERO）。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L795-L801`）

### 5.4 静态不可判定 / 待核实项

- applyJob 无对应职位时 getMembershipFeeByMemberApply 返回 null，累计计价处未判空，是否触发空指针需运行确认。
- shId 直接取自请求参数且本接口无 @LoginInfo，闭包内无主体与协会归属校验，越权风险由签名/网关层承担。
- 会费优惠价配置（MemberFeePriceConfig）的解析与 V1/V2 取值规则未在切片展开，配置异常时按基础价计算的细节未完全确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L795` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_user` | L143 if (memberApply.getMemberType() == 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_company_employee_permission` | L143 if (memberApply.getMemberType() == 1) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093` |
| `read` (SELECT) | `xhy_member` | L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_member_user` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyIds.isEmpty(),"请选择待支付的记录！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L792` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L245 if (years <= 0) | `new ValidateException("缴费年数必须大于0！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L246` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsPayController#getApplyInfo(java.util.List,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L135-L139`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getApplyInfoByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L790-L802`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getMembershipPayFeeByApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob,java.lang.Integer,com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L156-L160`
- `[L3 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipPayFeeByApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob,java.lang.Integer,com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L176-L181`
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L138-L149`
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#calculateMembershipPayFee(com.shy.db.entity.TKJob,java.math.BigDecimal,java.lang.Integer,boolean,boolean,com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L241-L278`
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L5 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipFeeByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.math.BigDecimal,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1027-L1029`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L5 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getV2MemberFeePriceConfig(com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L636-L644`
- `[L5 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#memberFeePriceEnabled(com.shy.db.entity.TKJob,com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L288-L292`
- `[L5 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#isValidConfiguredMemberFeePrice(java.math.BigDecimal,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L728-L734`
- `[L6 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getEmployeeFeeDiscountByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1053-L1077`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L6 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#isValidMemberFeePrice(java.math.BigDecimal)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L722-L726`
- `[L7 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getPermissionConfig(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1087-L1094`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L7 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#hasEmployeeFeeDiscount(com.shy.db.entity.XhyCompanyEmployeePermission)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1096-L1102`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L157-L162`（条件：`L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0)`）
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#memberNotExpired(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L92-L102`（条件：`L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0)`）
- `[L7 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMemberInfoByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1079-L1085`（条件：`L1055 if (hasEmployeeFeeDiscount(authPermission))`）
- `[L8 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`（条件：`L94 if (CollUtil.isNotEmpty(memberInfos))`）
- `[L8 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`（条件：`L1055 if (hasEmployeeFeeDiscount(authPermission))`）

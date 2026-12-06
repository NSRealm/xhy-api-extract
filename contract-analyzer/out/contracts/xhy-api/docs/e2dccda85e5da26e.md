# `GET /admin/memberOffer/applyList` — 申请列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e2dccda85e5da26e` |
| 声明路径模板 | `/admin/memberOffer/applyList` |
| 解析后路径 | `/admin/memberOffer/applyList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberOfferController#applyList(java.lang.Integer,com.shy.common.dto.ApplyUserDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L221-L228` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：45） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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
      "type": "object",
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端会员入会申请（applyType=13）列表查询接口，只读。需 Bearer 令牌 + /admin 主体校验，shId、userId 由 @RequestShId/@RequestUser 注入，分会管理员经 MemberBranchScopeGuard 只能查本机构。流程为查管理员信息、统计待审核数、按条件分页查 xhy_member_apply 并补充流程/职务/支付信息，返回 list、count、notAuditCount。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（接口入口先执行） | 控制器注入 shId 与 userId，将 applyUserDto 的 shId 置为登录租户、applyType 固定为 13，调用 userApplyService.getList(applyUserDto,userId) | AdminMemberOfferController#applyList | 进入申请列表查询；@RequestShId/@RequestUser 注入失败返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L223-L226` |
| 2 | 无条件（前置校验通过后执行） | adminService.getByUserId(userId) 执行 adminMapper.selectByExampleLimitOne(example) 按 userId+deleted=false 查 xhy_admin，再 userMapper.selectByPrimaryKey(userId) 补用户名手机号 | xhy_admin, xhy_user | admin 为空时抛 447「未找到管理员信息！」；否则得到登录管理员 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L66-L74`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 3 | 无条件（前置校验通过后执行） | branchScopeGuard.scopeBranch(branchId) 按登录主体 adminBranch 收口机构：总会原样放行，分会管理员未传取本机构、传其他机构抛 NoAuthorityException | applyUserDto.branchId | 得到受限的 branchId，并回写 applyUserDto；越权返回 HTTP 200、业务码 426 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L60-L71` |
| 4 | 无条件（前置校验通过后执行） | getNotAuditCount(shId,13,branchId) 执行 memberApplyMapper.selectCountByExample(example) 统计 xhy_member_apply 中 auditStatus=0 记录；branchId 为 null/0 时追加 applyStatus in 待确认支付/待审核/待投票/通过待支付 | xhy_member_apply | 得到 notAuditCount 放入返回 map | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L183-L196` |
| 5 | 无条件（前置校验通过后执行） | getMemberApplies 组装 xhy_member_apply 条件（shId、applyType=13、deleted=0，branchId 同时匹配 branchId/offerBranch，memberType、auditTime 区间、auditStatus），needPage 时 PageHelper.startPage 后按 create_time desc 执行 memberApplyMapper.selectByExample(example) | xhy_member_apply | 得到申请列表 list，并按 needPage 决定是否分页与回填 count | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L222-L238`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L264-L269` |
| 6 | 仅在 L247 if (applyUserDto.getNodeId() != null) 成立时触发 | processService.getProcessIdByNodeId 执行 processMapper.selectByExample(example) 按 shId+nodeId+deleted=false 查 xhy_process 得流程 id 集合，并追加 processId in 条件 | xhy_process | 流程 id 为空时抛 ValidateException，返回 HTTP 200、业务码 447（暂无记录） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L111-L114`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L248-L250` |
| 7 | 仅在 L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword())) 成立时触发 | getSearchSubjectIds(shId,memberType,keyword) 按姓名/单位名解析主体 id，并追加 subjectId in 条件 | xhy_member_apply | subjectIds 为空时抛 ValidateException，返回 HTTP 200、业务码 447（暂无记录） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L256-L262` |
| 8 | 仅在 L383 if (queryUsers) 成立时触发 | userService.getIdsByUsername → userQueryService 执行 userMapper.selectByExample(example) 按 shId+username 模糊匹配个人用户 id | xhy_user | 匹配到的用户 id 加入 subjectIds；无匹配则由步骤 7 的判空抛 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L378-L385`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| 9 | 无条件（前置校验通过后执行） | 查询结果交给 setOtherInfo(shId,list,13) 批量补充分支名、职务、流程当前处理人与支付通知（xhy_process、xhy_process_log、xhy_process_node、zp_job、zp_pay_notify） | xhy_process, xhy_process_log, xhy_process_node | 列表项补齐展示字段；具体批量查询由被截断的 setOtherInfo 实现决定 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L271`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` |
| 10 | 无条件（前置校验通过后执行） | 组装 map：list、needPage 时 count=PageInfo.of(list).getTotal()、notAuditCount，由控制器 ResponseUtil.ok(map) 返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L211-L218` |

### 5.3 边界条件与异常分支

- 当前登录用户没有对应管理员记录（xhy_admin 查不到） → 返回 HTTP 200、业务码 447（未找到管理员信息！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L202`）
- 分会管理员传入非本机构的 branchId → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L68-L69`）
- 按 nodeId 过滤但 xhy_process 无匹配流程 → 返回 HTTP 200、业务码 447（暂无记录）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L249-L250`）
- 按 keyword 过滤但解析不到任何主体 id → 返回 HTTP 200、业务码 447（暂无记录）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L259-L260`）
- 登录态缺失（TokenUtils.getPrincipal 取不到请求或 Redis 会话认证为空） → 抛 BizException「系统异常，未获取到请求」或 AuthorityExpiredException，HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L37-L45`）
- @RequestShId / @RequestUser 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（无访问权限！）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- setOtherInfo 源码被截断，补充分支/职务/流程节点/支付信息的具体查询与字段映射未完全展开。
- ApplyUserDto 的 needPage、page、limit 默认值来自请求参数，具体默认值未在切片中给出。
- xhy_process_log 查询通过 foreach 动态拼接 processIds，实际 SQL 与筛选口径见 mapper XML。
- getSearchSubjectIds 中单位与单位管理员查询依赖 CompanyQueryService，其下层表未在 dbOps 中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L196` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L269` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_process` | L247 if (applyUserDto.getNodeId() != null) | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L113` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1004` |
| `read` (SELECT) | `xhy_user` | L383 if (queryUsers) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(admin == null,"未找到管理员信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L202` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L68 if (!Objects.equals(adminBranch,branchId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L69` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L249 if (CollUtil.isEmpty(processIds)) | `new ValidateException("暂无记录")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L259 if (subjectIds.isEmpty()) | `new ValidateException("暂无记录")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L260` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/45 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberOfferController#applyList(java.lang.Integer,com.shy.common.dto.ApplyUserDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L221-L228`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getList(com.shy.common.dto.ApplyUserDto,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L199-L219`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L2 component]` `com.shy.db.util.MemberBranchScopeGuard#scopeBranch(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L57-L72`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getNotAuditCount(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L182-L197`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getMemberApplies(com.shy.common.dto.ApplyUserDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L221-L273`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 component]` `com.shy.db.util.MemberBranchScopeGuard#currentAdminBranch()` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48`
- `[L3 service]` `com.shy.db.service.impl.ProcessServiceImpl#getProcessIdByNodeId(int,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L96-L99`（条件：`L247 if (applyUserDto.getNodeId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getSearchSubjectIds(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L368-L400`（条件：`L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword()))`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#setOtherInfo(int,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L288-L366`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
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

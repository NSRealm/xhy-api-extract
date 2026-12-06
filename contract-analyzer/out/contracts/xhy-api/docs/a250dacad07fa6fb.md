# `GET /admin/process/getMyDeal` — 我处理过的

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a250dacad07fa6fb` |
| 声明路径模板 | `/admin/process/getMyDeal` |
| 解析后路径 | `/admin/process/getMyDeal` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminProcessController#getMyDeal(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L83-L97` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：53） |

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
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `limit` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `processType` | `java.lang.Integer` | 否 | - |  |
| `query` | `applyUserCompany` | `java.lang.String` | 否 | - |  |
| `query` | `applySubject` | `java.lang.String` | 否 | - |  |
| `query` | `remark` | `java.lang.String` | 否 | - |  |
| `query` | `applyUserName` | `java.lang.String` | 否 | - |  |
| `query` | `applyUserMobile` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端「我处理过的」流程列表：/admin/process/getMyDeal 需 Bearer 令牌、管理端主体、请求签名及 shId/userId 上下文注入，userId=0 时直接返回空 Map。服务查管理员与流程组后按 processType 搜索申请事项（申报类型走 DeclareClient.searchApplySubject），再分页查询 processMapper.getMyDeal 并补全处理人、日志、申请人及标题（申报类型走 DeclareClient.getApplySubject）。只读接口，无写库与事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 page/limit 及筛选条件，注入 @RequestShId shId、@RequestUser userId 后调用 processService.getMyDeal；userId=0 时直接返回空 Map。 | AdminProcessController.getMyDeal, ProcessTodoServiceImpl.getMyDeal | 进入处理过的流程列表查询；userId=0 时返回空对象 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L83-L97`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L184-L189` |
| 2 | 无条件（前置校验通过后执行） | adminService.getByUserId(userId) 内部执行 adminMapper.selectByExampleLimitOne(example) 读取 xhy_admin，按 userId 与 deleted=false 判断是否管理员。 | xhy_admin, adminMapper.selectByExampleLimitOne(example) | 得到 XhyAdmin 或 null，据此设置 isAdmin | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L190-L191` |
| 3 | 仅在 L1332 if (admin != null && admin.getIsAdmin() >= 3) 成立时触发查询 xhy_process_group；仅在 L1332 else !(admin != null && admin.getIsAdmin() >= 3) 成立时触发查询 xhy_process_group_user | resolveUserGroupIds 经 processTemplateService.getOperateUsers：超管读 xhy_process_group，否则 groupUserMapper.findGroupByUserId(shId,userId) 读 xhy_process_group_user，并合并部门 id。 | xhy_process_group, xhy_process_group_user, groupUserMapper.findGroupByUserId(shId,userId) | 生成 operateUsers 流程组/部门 ID 列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1323-L1355`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L307-L312` |
| 4 | 仅在 L219 if (CommonUtil.isNotBlank(applySubject)) 且 processType 非空时触发；远程调用仅在 L222 if (provider != null) 时触发 | searchApplySubject 内 metadataRegistry.get(processType) 命中 provider 后调用 DeclareClient.searchApplySubject(shId,applySubject)，结果为空则 AssertUtils.error 抛 447。 | DeclareClient.searchApplySubject (/admin/declaration/server/searchApplySubject), xhy-declare | 得到 processIds；provider 不存在或结果为空时抛 447（未找到匹配的申请事项） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L217-L229` |
| 5 | 仅在 L197 else !(processType != null) 时触发 | applySubject 非空且 processType 为空时，processMapper.findMemberDealCandidates(shId,userId,isAdmin) 读 xhy_process_log/xhy_process/xhy_process_node 取已办候选，再 filterMemberCandidates 按显示标题过滤。 | processMapper.findMemberDealCandidates(shId,userId,isAdmin), xhy_process_log, xhy_process | 得到 processIds；候选或命中为空返回空列表 count=0，候选/命中超限或取标题失败抛 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L396-L435` |
| 6 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,limit) 后调用 processMapper.getMyDeal(...) 分页查询 xhy_process_log/xhy_process/xhy_process_node/xhy_user，并用 PageInfo 计算总数。 | processMapper.getMyDeal(shId,userId,...), xhy_process, xhy_user | 得到 List<ProcessToDoVo> 与 count，写入返回 Map | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L208-L214` |
| 7 | 仅在 L331 if (CollUtil.isNotEmpty(processList)) 时触发最新日志查询（getCurOperateUserInfo 不受该条件限制） | processOperateUserService.getCurOperateUserInfo 经 processLogMapper.findNodeLogs(shId,processIds) 读 xhy_process_log/xhy_process/xhy_process_node；processLogService.listLatestLogsByProcessIds 读 xhy_process_log。 | getCurOperateUserInfo, listLatestLogsByProcessIds | 得到当前处理人 map 与 processId→最新日志 map | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523` |
| 8 | 仅在 L55 if (!users.isEmpty()) 时触发申请人信息查询 | memberUserSpi.getByIds 经 memberUserMapper.getMemberInfoByUserIds(userIds) 读 xhy_member_user/xhy_member，并带出 xhy_member_offer/zp_chamber_branch/zp_job 任职信息。 | memberUserSpi.getByIds, memberUserMapper.getMemberInfoByUserIds(userIds) | 得到 userId→UserBo 映射；用户为空时返回空 Map | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L336-L338` |
| 9 | OA 类型仅在 L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) 时触发；其它类型仅在 L360 if (provider != null) 时触发远程获取 | 按 processType 分组补标题：OA 走 oaApplyService.getTodoListMeta 读 xhy_oa_apply/xhy_oa_template；其它类型经 provider.getApplySubject 调 DeclareClient.getApplySubject（申报类型）。 | DeclareClient.getApplySubject (/admin/declaration/server/getApplySubject), xhy_oa_apply, xhy_oa_template | 得到申请事项标题与 OA 模板标题映射，供列表回填 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L344-L366` |
| 10 | 无条件（前置校验通过后执行） | 遍历 processList 回填 applyUserName/applyUserCompany/applyUserMobile/applyUserJobName、applySubject、驳回备注 rejectRemark 与 processUserBo，返回 list/count。 | ProcessToDoVo, 返回 Map | HTTP 200、业务码 0，返回含 list 与 count 的 Map | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L368-L385`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L212-L213` |

### 5.2 副作用汇总

- **outbound_feign** `DeclareClient.searchApplySubject (/admin/declaration/server/searchApplySubject)`：按申报类型向 xhy-declare 远程搜索申请事项；仅在 L222 if (provider != null) 时触发（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57`）
- **outbound_feign** `DeclareClient.getApplySubject (/admin/declaration/server/getApplySubject)`：按申报类型向 xhy-declare 远程获取申请事项标题；仅在 L360 if (provider != null) 时触发（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38`）

### 5.3 边界条件与异常分支

- 请求参数类型转换或校验失败（如 page/limit 非整数） → HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId/@RequestUser 上下文注入缺失 → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 按 processType 搜索申请事项结果为空或 provider 不存在 → HTTP 200、业务码 447（未找到匹配的申请事项！）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225`）
- 会员端跨类型搜索候选数超过 MAX_VISIBLE_CANDIDATES → HTTP 200、业务码 447（MSG_VISIBLE_TOO_LARGE）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L402-L404`）
- 会员端跨类型搜索加载显示标题抛异常 → HTTP 200、业务码 447（MSG_SEARCH_UNAVAILABLE）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L414-L419`）
- 会员端跨类型搜索命中数超过 MAX_TITLE_HITS → HTTP 200、业务码 447（MSG_HITS_TOO_MANY）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L429-L430`）
- 会员端跨类型搜索 processIds 为空 → HTTP 200、业务码 0，返回空 list、count=0（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L203-L205`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L475-L480`）
- userId=0（无登录用户上下文） → HTTP 200、业务码 0，返回空 Map（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L187-L189`）

### 5.4 静态不可判定 / 待核实项

- findMemberDealCandidates/getMyDeal 的 XML 动态 SQL 由 foreach/if 拼接，实际过滤条件无法从摘要完全确认。
- filterMemberCandidates/loadDisplaySubjectMap/normalizeKeyword 源码切片被截断，标题归一化与匹配规则未完全公开。
- getCurOperateUserInfo、getTodoListMeta 等下层方法实现被截断，仅按静态事实列出其读取表。
- 超管 isAdmin>=3 时 operateUsers 含流程组 id 与部门 id，部门节点匹配语义需运行时验证。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_log` | L197 else !(processType != null) | `processMapper.findMemberDealCandidates(shId,userId,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289` |
| `read` (SELECT) | `xhy_process` | L197 else !(processType != null) | `processMapper.findMemberDealCandidates(shId,userId,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289` |
| `read` (SELECT) | `xhy_process_node` | L197 else !(processType != null) | `processMapper.findMemberDealCandidates(shId,userId,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_process_group_user` | L1332 else !(admin != null && admin.getIsAdmin() >= 3) | `groupUserMapper.findGroupByUserId(shId,userId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1342` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L16-18` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_log` | L331 if (CollUtil.isNotEmpty(processList)) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_process_group` | L1332 if (admin != null && admin.getIsAdmin() >= 3) | `groupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1354` |
| `read` (SELECT) | `xhy_point_apply` | L222 if (provider != null) | `pointApplyMapper.searchProcessIdsByApplySubject(shId,applySubject)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L787` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointApplyMapper.xml#L20-27` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |
| `read` (SELECT) | `xhy_oa_apply` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `applyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436` |
| `read` (SELECT) | `xhy_oa_template` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `templateMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518` |
| `read` (SELECT) | `xhy_point_apply` | L360 if (provider != null) | `pointApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777` |
| `read` (SELECT) | `xhy_secretariat_dept` | L1332 if (admin != null && admin.getIsAdmin() >= 3) | `secretariatDeptMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L244` |
| `read` (SELECT) | `xhy_secretariat_dept_member` | L1332 else !(admin != null && admin.getIsAdmin() >= 3) | `secretariatDeptMemberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L297` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/searchApplySubject` | `MATCHED` | L222 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57` |
| `xhy-declare` | `GET /admin/declaration/server/getApplySubject` | `MATCHED` | L360 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L219 if (CommonUtil.isNotBlank(applySubject)) | `AssertUtils.error(processType == null,"请选择申请类型！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L219 if (CommonUtil.isNotBlank(applySubject)) | `AssertUtils.error(processIds == null \|\| processIds.isEmpty(),"未找到匹配的申请事项！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | `new ValidateException(MSG_VISIBLE_TOO_LARGE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L197 else !(processType != null) | `new ValidateException(MSG_SEARCH_UNAVAILABLE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L429 if (hits.size() > MAX_TITLE_HITS) | `new ValidateException(MSG_HITS_TOO_MANY)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminProcessController#getMyDeal(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L83-L97`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#getMyDeal(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L289-L294`
- `[L2 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#getMyDeal(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L184-L215`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#resolveUserGroupIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L307-L312`
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#searchApplySubject(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L217-L229`（条件：`L197 if (processType != null)`）
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435`（条件：`L197 else !(processType != null)`）
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#emptyListResult()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L475-L480`（条件：`L203 if (processIds.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#setInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385`
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L4 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getOperateUsers(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1323-L1349`
- `[L4 component]` `com.shy.db.process.pipeline.meta.ProcessMetadataRegistry#get(int)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52`（条件：`L219 if (CommonUtil.isNotBlank(applySubject))`）
- `[L4 component]` `com.shy.db.process.metadata.PointApplyMetadataProvider#searchApplySubject(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L56-L59`（条件：`L222 if (provider != null)`）
- `[L4 component]` `com.shy.db.process.metadata.ProjectDeclareMetadataProvider#searchApplySubject(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L55-L58`（条件：`L222 if (provider != null)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#normalizeKeyword(java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473`（条件：`L197 else !(processType != null)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461`（条件：`L197 else !(processType != null)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#getCurOperateUserInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193`
- `[L4 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#listLatestLogsByProcessIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523`（条件：`L331 if (CollUtil.isNotEmpty(processList))`）
- `[L4 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64`
- `[L4 service]` `com.shy.db.service.impl.OaApplyServiceImpl#getTodoListMeta(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L382-L419`（条件：`L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))`）
- `[L4 component]` `com.shy.db.process.metadata.PointApplyMetadataProvider#getApplySubject(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L34-L37`（条件：`L360 if (provider != null)`）
- `[L4 component]` `com.shy.db.process.metadata.ProjectDeclareMetadataProvider#getApplySubject(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L36-L39`（条件：`L360 if (provider != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`

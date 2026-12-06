# `GET /open/agent/member/status` — 用户会籍状态 + 在任任职（scope=self 只查本人；scope=company 才做单位会籍判定）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `33cfefc93beecc91` |
| 声明路径模板 | `/open/agent/member/status` |
| 解析后路径 | `/open/agent/member/status` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.ai.mina.MinaMemberController#status(java.lang.Long,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L26-L30` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：39） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `scope` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：只读查询接口（GET /open/agent/member/status），属于 /open/** 白名单路径。基于 @RequestUser 注入的 userId 与可选 query 参数 scope 查询本人会籍列表（personal）、在任任职列表（offers）以及当前登录身份会籍 ID（currentMemberId）；仅当 scope 忽略大小写等于 "company" 时才进行单位会籍判定并填充 companySource/company，全程不写库且无外部 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 GET /open/agent/member/status 请求 | 安全链白名单放行（/open/** 跳过认证与主体校验），经全局 IP+URI 频控与官网关闭开关过滤器后，注入 @RequestUser userId 并接收 query 参数 scope，调用 memberAgentQueryService.getMemberStatus(userId, scope) | com.shy.open.ai.mina.MinaMemberController#status, com.shy.db.service.impl.MemberAgentQueryServiceImpl#getMemberStatus | 进入用户会籍状态与在任任职查询流程 | `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L26-L30` |
| 2 | 进入 getMemberStatus(userId, scope) | 初始化 MemberAgentStatusVo，调用 userService.getById(userId)（底层经 userMapper.selectByPrimaryKey(userId) 读取 xhy_user）；若 user == null，设置 companySource = SOURCE_NONE 并直接返回 vo | xhy_user | user 为 null 时提前返回 HTTP 200 JSON；否则继续加载会籍与任职 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L158-L163`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 3 | user != null | 调用 loadMemberships(userId) 经 memberUserService.getMemberInfoByUserId(userId, null) 读取 xhy_member_user 与 xhy_member，过滤保留 MEMBER_TYPES 白名单且未逻辑删除的记录并按 id 去重；再通过 buildMemberVos 批量补全单位会员的单位名称与过期标记 expired，写入 vo.personal | xhy_member_user, xhy_member | 填充本人会籍视图列表 vo.personal（包含有效与已过期记录） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L164-L166`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L574-L594`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L603-L625`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-L28` |
| 4 | user != null | 调用 memberOfferQueryService.getByUserId(user.getShId(), userId) 查询 xhy_member_offer 并填充职务名；随后在 buildOfferVos 中当任职列表非空时调用 memberBranchQueryService.getBranchMap(shId, true)（读取 zp_chamber_branch 并按需读取 zp_chamber）映射机构名，写入 vo.offers | xhy_member_offer, zp_chamber_branch, zp_chamber | 填充在任任职视图列表 vo.offers | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L167-L169`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L340-L359`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L28-L33`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| 5 | user != null 且 isCompanyScope(scope) 为 true（否则跳过单位判定） | 调用 isCompanyScope(scope) 判断 scope 去空白后是否忽略大小写等于 "company"：若命中则先调用 findValidCompanyMembership(personalVos) 查找本人名下首条未过期单位会籍；命中则设 companySource=SOURCE_MEMBER_RECORD、isMember=true 及 vo.company；未命中则调用 resolveCompany(user) 依次按 user.companyId 与 user.companyName 查询 xhy_company，确定 companySource 后再调用 buildCompanyMemberVo 查询 xhy_member 判断是否存在未过期会籍，仅当 isMember 为 true 时设置 vo.company（否则置为 null） | xhy_company, xhy_member | 仅在 scope=company 时写入 companySource 及有效的单位会籍视图 vo.company | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L172-L188`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L198-L200`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L658-L669`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L675-L691`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L694-L719`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L137`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| 6 | user != null | 调用 loginQueryService.getByUserId(user.getShId(), userId) 查询 zp_login（userId、deleted=0，shId 非空时附带 shId 条件），取 memberId（若为 null 或 <= 0 则置为 null）写入 vo.currentMemberId 并返回 vo | zp_login | 设置当前登录会籍 ID 并返回 HTTP 200 JSON 响应 MemberAgentStatusVo | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L190-L194`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L38-L46` |

### 5.3 边界条件与异常分支

- user 为 null（包括 userId 为 null 或用户不存在） → 设置 companySource = SOURCE_NONE 并直接返回空的 MemberAgentStatusVo（HTTP 200 JSON），跳过会籍、任职、单位及登录身份查询（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L159-L163`）
- 上下文参数 @RequestUser 注入缺失并触发 NoAuthorityException（静态契约异常处理分支） → 由 GlobeExceptionHandler 捕获并返回 HTTP 200、业务码 426 的 JSON 响应（`xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L28`）
- scope 为 null、空串或非 "company"（忽略大小写去空白）的任意值 → 不报错，统一按本人维度（self）处理，跳过单位会籍判定且不返回 company 与 companySource（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L172-L188`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L198-L200`）
- 会籍数据合并包含任职(4)、预留团体会员(3)或逻辑删除（deleted=true）记录 → 在 loadMemberships 中按 MEMBER_TYPES 白名单及 !Boolean.TRUE.equals(deleted) 过滤，并按 member.id 去重后保留有效/已过期的个人与单位会籍（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L578-L591`）
- scope=company 时通过用户资料定位不到单位（companyInfo.company == null）或该单位不存在未过期会籍（isMember != true） → vo.company 置为 null（不下发单位会籍视图），仅保留对应的 companySource（SOURCE_COMPANY_ID / SOURCE_COMPANY_NAME / SOURCE_NONE）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L181-L187`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L694-L706`）
- zp_login 记录不存在，或 login.getMemberId() 为 null 或 <= 0 → vo.currentMemberId 统一归一为 null（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L190-L193`）

### 5.4 静态不可判定 / 待核实项

- MemberAgentQueryServiceImpl#loadCompaniesOfMembers、MemberOfferQueryServiceImpl 中 memberOfferJobNameSupport.fillJobName、MemberQueryServiceImpl#getByUserId/getByCompanyId/getNotExpiredMemberId/isNotExpired 等下层方法的完整源码未在 sourceSlices 中展开。
- MemberOfferQuerySupport#getByUserId（MemberOfferQuerySupport.java#L37）、CompanyQueryServiceImpl#getExistByCompanyName（CompanyQueryServiceImpl.java#L137）、ChamberBranchServiceImpl#getBranchMap（ChamberBranchServiceImpl.java#L332、#L358）及 XhyMemberUserMapper.xml#L18-L28 的具体查询条件与过滤细节未在源码切片中展开，仅在 staticFacts 中确认了涉及的表与部分分支。
- @RequestUser 参数解析器在上下文缺失时是注入 null 还是抛出 NoAuthorityException（由 GlobeExceptionHandler 转为业务码 426），以及全局 IP+URI 频控阈值、官网关闭开关配置和 MyBatis 慢 SQL 监控细节未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L45` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_company` | L176 else !(recordCompany != null) | `companyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L137` |
| `read` (SELECT) | `xhy_member` | L176 else !(recordCompany != null) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `xhy_company` | L678 if (user.getCompanyId() != null && user.getCompanyId() > 0) | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_company_content` | L678 if (user.getCompanyId() != null && user.getCompanyId() > 0) | `companyContentMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80` |
| `read` (SELECT) | `zp_honesty_wx_evaluate` | L678 if (user.getCompanyId() != null && user.getCompanyId() > 0) | `companyMapper.getAverage(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63` |
| `read` (SELECT) | `zp_company_content` | 无条件 | `companyContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L250` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L115` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `zp_member_industry` | L678 if (user.getCompanyId() != null && user.getCompanyId() > 0) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.ai.mina.MinaMemberController#status(java.lang.Long,java.lang.String)` → `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L26-L30`
- `[L1 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#getMemberStatus(java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L148-L195`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#buildMemberVos(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L596-L625`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#loadMemberships(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L568-L594`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#buildOfferVos(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L334-L359`
- `[L2 service]` `com.shy.db.service.impl.MemberOfferQueryServiceImpl#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L28-L33`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#isCompanyScope(java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L197-L200`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#findValidCompanyMembership(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L649-L669`（条件：`L172 if (isCompanyScope(scope))`）
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#resolveCompany(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L671-L691`（条件：`L176 else !(recordCompany != null)`）
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#buildCompanyMemberVo(com.shy.db.service.impl.MemberAgentQueryServiceImpl.CompanyInfo)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L693-L719`（条件：`L176 else !(recordCompany != null)`）
- `[L2 service]` `com.shy.db.service.impl.LoginQueryServiceImpl#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L38-L46`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#loadCompaniesOfMembers(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L627-L647`
- `[L3 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#formatDate(java.util.Date)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L735-L738`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011`
- `[L3 service]` `com.shy.db.service.impl.MemberBranchQueryServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19`
- `[L3 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L3 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L57-L60`（条件：`L678 if (user.getCompanyId() != null && user.getCompanyId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getExistByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L129-L138`（条件：`L176 else !(recordCompany != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65`（条件：`L176 else !(recordCompany != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L176 else !(recordCompany != null)`）

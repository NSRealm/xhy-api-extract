# `GET /open/agent/member/cert` — 会员证书（取最新一张，其余只回数量）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `c33d8cf7a90da4cd` |
| 声明路径模板 | `/open/agent/member/cert` |
| 解析后路径 | `/open/agent/member/cert` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.ai.mina.MinaMemberController#cert(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L32-L36` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：21） |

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

调用方无显式业务参数。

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：查询当前登录身份会籍对应的会员证书（只读）：先验证证书存在性与有效性，再依据商会全局配置与会费欠费检查决定返回证书详情或欠费拦截标记 blockedByOweFee。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | HTTP GET 请求到达控制器 | 接收 GET /open/agent/member/cert 请求，通过 @RequestUser 注入当前登录用户 userId，调用 memberAgentQueryService.getMemberCert(userId)（接口位于 /open/** 安全链白名单并受全局 /** IP+URI 频控约束） | MinaMemberController#cert, MemberAgentQueryServiceImpl#getMemberCert | 进入 MemberAgentQueryServiceImpl#getMemberCert 执行查询 | `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L32-L36` |
| 2 | 方法开始执行（userId 非 null 时查询主键） | 初始化空 MemberCertAgentVo，经 userService.getById -> userQueryService.getById 查询 xhy_user 表获取用户信息 | `xhy_user`, MemberCertAgentVo | 若 user == null 返回空 vo；否则取 shId 继续 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L404-L408`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 3 | user != null；且当 login != null && login.getMemberId() > 0 时查询 xhy_member | 调用 loginQueryService.getByUserId(shId, userId) 按 userId、deleted=0（若 shId != null 则附加 shId）查询 zp_login 表获取当前登录身份；若存在有效 memberId 则调用 memberQueryService.getById 查询 xhy_member 表获取会籍信息 | `zp_login`, `xhy_member` | 若无有效 login.memberId 或 member.mcId <= 0 则直接返回空 vo | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L409-L418`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L38-L46`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L45`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L114-L117`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116` |
| 4 | member != null && member.getMcId() != null && member.getMcId() > 0 | 调用 memberCertService.getMemberCertsByIds(shId, [member.mcId], null) 按 id、shId、deleted=0、awardStatus=1、invalid=0、online=1、auditStatus=1 过滤查询 zp_member_cert 表 | `zp_member_cert` | 若 certs 为空则返回空 vo；否则确认用户当前身份存在有效证书 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L421-L425`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L154-L171`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L170` |
| 5 | certs 非空；当 !isCertDisplayWhenOweFee(shId) 时执行欠费校验 | 调用 isCertDisplayWhenOweFee(shId) -> chamberConfigReadSpi.getGlobalConfig(shId) 查询 xhy_global_config 表校验 certConfig.oweFeeDisplay；若未配置欠费显示，则调用 memberService.checkOweFee -> memberFeeService.checkOweFee 按 companyId 是否大于 0 分支查询 xhy_member 欠费记录 | `xhy_global_config`, xhy_member | 若欠费且未开启欠费显示，设置 vo.blockedByOweFee = true 并立即返回；否则继续组装证书信息 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L428-L431`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L563-L566`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L439-L442`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L765`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L770` |
| 6 | 存在有效证书且未触发欠费拦截 | 取 certs.get(0)，设置 hasCert=true、certId、certNo、yyyy-MM-dd 格式化的 awardTime/expireTime 与 certImg，并经 resolveCertName(cert) -> certService.getCertById(cert.getCertId()) 查询 zp_cert 表获取证书模板名称后返回 vo | `zp_cert`, MemberCertAgentVo | 返回包含当前登录身份会员证书详情的 MemberCertAgentVo（HTTP 200 JSON） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L432-L442`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L725-L738`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |

### 5.3 边界条件与异常分支

- 请求上下文未注入有效用户或 @RequestUser 缺失导致抛出 NoAuthorityException（按静态响应契约由 GlobeExceptionHandler 处理） → 返回 HTTP 200 且业务码为 426 的 JSON 响应（`xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L34`）
- userId 为 null、user == null、login == null、login.getMemberId() 为空或 <= 0、member == null 或 member.getMcId() 为空或 <= 0 → 提前返回初始空 MemberCertAgentVo（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L43-L45`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L406-L418`）
- 有效证书集合 certs 为空（不满足 awardStatus=1/invalid=0/online=1/auditStatus=1/deleted=0） → 直接返回空 MemberCertAgentVo（blockedByOweFee 仍为 false）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L421-L425`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L160-L166`）
- 存在有效证书，但商会未开启欠费展示（isCertDisplayWhenOweFee 为 false）且 checkOweFee 为 true → 设置 vo.setBlockedByOweFee(true) 并提前返回，不输出证书详情（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L428-L431`）
- resolveCertName 调用 certService.getCertById 查询证书模板发生异常 → 捕获 Exception 并记录 warn 日志，certName 返回 null，其余证书字段正常返回（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L725-L732`）

### 5.4 静态不可判定 / 待核实项

- MemberFeeServiceImpl#checkOweFee 源码未在切片中展开，仅根据 staticFacts.dbOps 确认其按 companyId 是否大于 0 分别调用含 foreach 动态 SQL 的 getOweFeeMembersByCompanyIds（L765）或 getOweFeeMembersByUserIds（L770）查询 xhy_member。
- CertTemplateServiceImpl#getCertById（L249）源码未展开；ChamberConfigReadSpiImpl 中 GlobalConfigBo.certConfig 的拷贝/映射细节依赖外部实体定义，切片未展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L45` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L170` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_member` | L776 if (companyId != null && companyId > 0) | `memberMapper.getOweFeeMembersByCompanyIds(shId,companyIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L765` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1110-1127` |
| `read` (SELECT) | `xhy_member` | L776 else !(companyId != null && companyId > 0) | `memberMapper.getOweFeeMembersByUserIds(shId,userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L770` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1129-1146` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.ai.mina.MinaMemberController#cert(java.lang.Long)` → `xhy-open-api/src/main/java/com/shy/open/ai/mina/MinaMemberController.java#L32-L36`
- `[L1 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#getMemberCert(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L388-L443`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 service]` `com.shy.db.service.impl.LoginQueryServiceImpl#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L38-L46`
- `[L2 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L114-L117`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getMemberCertsByIds(java.lang.Integer,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L154-L171`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#isCertDisplayWhenOweFee(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L559-L566`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#checkOweFee(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L439-L442`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#resolveCertName(com.shy.db.entity.ZpMemberCert)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L721-L733`
- `[L2 service]` `com.shy.db.service.impl.MemberAgentQueryServiceImpl#formatDate(java.util.Date)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberAgentQueryServiceImpl.java#L735-L738`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`
- `[L3 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#checkOweFee(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L773-L782`
- `[L3 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getOweFeeMembersByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L763-L766`（条件：`L776 if (companyId != null && companyId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getOweFeeMembersByUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L768-L771`（条件：`L776 else !(companyId != null && companyId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L247-L250`
- `[L6 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#fillCertContent(com.shy.db.entity.ZpCert,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L258-L269`
- `[L7 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#findByCertId(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L330-L348`（条件：`L259 if (cert != null && Boolean.TRUE.equals(needContent))`）
- `[L8 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#findContentByCertId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L350-L355`（条件：`L336 if (withContent && pages != null && !pages.isEmpty())`）

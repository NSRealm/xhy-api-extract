# `GET /mina/wx/getToolbarPurview` — 获取专家申请工具栏权限

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d0cadcc96b1eeb94` |
| 声明路径模板 | `/${minaCp.name}/wx/getToolbarPurview` |
| 解析后路径 | `/mina/wx/getToolbarPurview` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxHomeController#getToolbarPurview(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java#L141-L147` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：18） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取专家申请工具栏权限：会员端 /mina 接口，匿名可入，按 Bearer/legacy 令牌注入可选 userId，并受开发环境内网免登、请求签名与慢 SQL 监控等横切规则影响。先按 shId 读取 zp_expert_apply_describe，再结合 onlyCompanyMember 与 applyUserType 计算 hasAuthority/toolbarPurview，必要时补查 xhy_user 及会员/任职相关表。全程只读，无写库、事务与跨服务调用，结果经 ResponseUtil.ok 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器解析必填 query 参数 shId，并由 @RequestUser(false) 注入可选 userId，调用 expertApplyService.getToolbarPurview(shId, userId) | WxHomeController#getToolbarPurview, shId, userId | 进入服务层计算权限，参数/鉴权异常由 GlobeExceptionHandler 统一映射 | `xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java#L141-L147` |
| 2 | 无条件（前置校验通过后执行） | 初始化结果 Map（hasAuthority=true、toolbarPurview=0），调用 getApplyDescribeByShId -> expertApplyDescribeMapper.selectOneByExample 读取 zp_expert_apply_describe（shId 相等、deleted=0） | zp_expert_apply_describe, expertApplyDescribeMapper.selectOneByExample | 无未删除配置则直接返回初始结果 {hasAuthority:true, toolbarPurview:0} | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L916-L927` |
| 3 | 仅在 L928 if (Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) 成立时触发 | onlyCompanyMember 为 true 时，userId 为空/<=0 则置 hasAuthority=false、toolbarPurview=1；否则调用 isCompanyMember -> memberUserSpi.getByIdWithMemberInfo 校验会籍，不满足则置 hasAuthority=false、toolbarPurview=4 并返回提示 | isCompanyMember, memberUserSpi.getByIdWithMemberInfo, toolbarPurview | 未登录返回 purview=1；非会员单位返回 purview=4 与 message="仅限会员单位推荐专家，请联系秘书处。" | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L928-L940`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L125-L135` |
| 4 | 无条件（前置校验通过后执行） | 取 applyUserType 作为 toolbarPurview 写回结果；applyUserType 为 null 直接返回；toolbarPurview>=1 且 userId 为空/<=0 则置 hasAuthority=false、toolbarPurview=1 并返回 | applyUserType, toolbarPurview, hasAuthority | 得到待判定的权限值或提前返回未授权结果 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L941-L952` |
| 5 | 仅在 L955 switch (toolbarPurview) 的 case 2 成立时触发 | case 2 调用 userService.getById -> userMapper.selectByPrimaryKey(userId) 读取 xhy_user，用户不存在或 username 为空时置 hasAuthority=false | xhy_user, userMapper.selectByPrimaryKey | case 2 下仅用户名有效才保留 hasAuthority=true | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L955-L962` |
| 6 | 仅在 L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) 成立时触发 | case 3 调用 memberUserSpi.getByIdWithMemberInfo 装配会员信息，链路读取 xhy_user、xhy_member_user、xhy_member、xhy_member_offer，并为任职补充分支名与职务（zp_chamber_branch、zp_job） | xhy_member_user, xhy_member_offer, memberUserSpi.getByIdWithMemberInfo | 用户不存在或 memberInfos 为空时置 hasAuthority=false；default 分支不做额外处理 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| 7 | 无条件（前置校验通过后执行） | 返回结果 Map，由 ResponseUtil.ok 包装为 HTTP 200、业务码 0 的 JSON | ResponseUtil.ok, Map<String,Object> | 响应体含 hasAuthority、toolbarPurview，部分分支含 message | `xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java#L145-L147`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 非整数导致参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文注入失败（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- shId 在 zp_expert_apply_describe 无未删除配置（expertApplyDescribe == null） → 返回 HTTP 200、业务码 0，hasAuthority=true、toolbarPurview=0（默认放行）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L924-L927`）
- onlyCompanyMember=true 且 userId 为空或 <=0 → 返回 HTTP 200、业务码 0，hasAuthority=false、toolbarPurview=1（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L928-L933`）
- onlyCompanyMember=true 但 userId 不是本协会会员单位代表/联络人 → 返回 HTTP 200、业务码 0，hasAuthority=false、toolbarPurview=4，message 提示联系秘书处（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L934-L939`）
- toolbarPurview=2 但 xhy_user 不存在或 username 为空 → 返回 HTTP 200、业务码 0，hasAuthority=false（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L957-L962`）
- toolbarPurview=3 且非 onlyCompanyMember，但装配后 memberInfos 为空 → 返回 HTTP 200、业务码 0，hasAuthority=false（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L964-L970`）

### 5.4 静态不可判定 / 待核实项

- toolbarPurview 各取值（1/2/3/4）的业务枚举含义未在包内说明，仅能从 onlyCompanyMember 与 applyUserType 的分支推断。
- 会员信息装配（getByIdWithMemberInfo/setMemberInfos）涉及多表组合查询，部分下层代码被截断，关联字段与失效判断未逐一核对。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_apply_describe` | 无条件 | `expertApplyDescribeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L113` |
| `read` (SELECT) | `xhy_user` | L955 switch (toolbarPurview) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxHomeController#getToolbarPurview(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java#L141-L147`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getToolbarPurview(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L916-L977`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#getApplyDescribeByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#isCompanyMember(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L125-L135`（条件：`L928 if (Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L955 switch (toolbarPurview)`）
- `[L2 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L955 switch (toolbarPurview)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L6 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`（条件：`L82 if (CollUtil.isNotEmpty(memberInfos))`）
- `[L7 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))`）

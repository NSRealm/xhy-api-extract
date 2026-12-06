# `POST /mms/supplyDemand/release` — 发布供求

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ce07edc30a69c5ef` |
| 声明路径模板 | `/mms/supplyDemand/release` |
| 解析后路径 | `/mms/supplyDemand/release` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSupplyDemandController#release(com.shy.mms.dto.MmsSupplyDemandDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L95-L108` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：49） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 106 | `other` | `aop.sec-check` | 对标记 @NeedSecCheck 的接口，收集方法参数及 DTO 中标注 @SecCheck 的 String 文本与图片 URL，分别调用微信内容安全接口进行同步文本审查（违规即拦截）与异步图片审查（写入 Redis 跟踪键）。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `dto` | `com.shy.mms.dto.MmsSupplyDemandDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.mms.dto.MmsSupplyDemandDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `type` | `java.lang.Integer` | 是 | NotNull, Min, Max |  |
| `title` | `java.lang.String` | 是 | NotBlank, Size |  |
| `phone` | `java.lang.String` | 是 | NotBlank, Size |  |
| `displayedPublisher` | `java.lang.String` | 否 | Size |  |
| `thumbImg` | `java.lang.String` | 否 | Size |  |
| `content` | `java.lang.String` | 是 | NotBlank |  |
| `tags` | `java.lang.String` | 否 | Size |  |
| `companyName` | `java.lang.String` | 否 | Size |  |
| `supplyTagIds` | `java.lang.String` | 否 | - |  |
| `supplyTagNames` | `java.lang.String` | 否 | - |  |
| `expireTime` | `java.util.Date` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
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
      "const": 456
    },
    "errmsg": {
      "type": "string"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/supplyDemand/release 发布供求（供应/需求）。请求需 Bearer 令牌（Redis 会话），并叠加 @Idempotent 幂等锁、请求签名校验和 @NeedSecCheck 内容安全校验，@RequestUser 注入当前用户；控制器先校验 type、写权限与今日发布上限（超限返回 456），服务层再校验 shId 归属与分类合法性（失败 426/447），最后在事务内插入 zp_supply_demand 并批量写入 zp_supply_demand_tag。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | assertWritePermission 先 validateType 校验 type 为 0/1，再 canWrite 查询角色资源判定写权限，不通过抛 NoAuthorityException | zp_role_resource | 校验失败返回 447（类型）或 426（无权限）；通过后继续 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L144-L149`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L47-L54` |
| 2 | 无条件（前置校验通过后执行） | getLimitMessage 读取 xhy_global_config 的 supplyLimit/demandLimit，非空且不为 -1 时用 getCountByUserIdToday 统计当日发布数，达到上限返回 ResponseUtil.fail(456) | xhy_global_config, zp_supply_demand | 超限直接返回业务码 456（今日可发布次数已达上限！），否则继续 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L134-L142`, `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L180-L186` |
| 3 | 无条件（前置校验通过后执行） | releaseMySupplyDemand 内 requireUserInChamber 读取用户及会员信息，校验用户存在且 shId 与请求一致，不符抛 NoAuthorityException | xhy_user, xhy_member_user | 不属于该协会返回业务码 426；通过后继续 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L524-L530`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84` |
| 4 | 无条件（前置校验通过后执行） | validateMmsSupplyDemand 校验 type 并解析 supplyTagIds，非空时经 classificationService.getByIds 查询 xhy_classification 校验分类类型，非法抛 ValidateException | xhy_classification | type 或分类不合法返回业务码 447；通过后继续 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L487-L515`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L440-L449` |
| 5 | 无条件（前置校验通过后执行） | assertMmsWritePermission 调用 checkWriteAccess 查询 zp_role_resource，canWrite 非 true 时抛 NoAuthorityException | zp_role_resource | 无写权限返回业务码 426；通过后进入写库 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L480-L485`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L47-L54` |
| 6 | 无条件（前置校验通过后执行） | releaseSupplyOrDemand 内 supplyDemandMapper.insertSelective(supplyDemand) 写入 zp_supply_demand（雪花 ID、online=true、发布时间与创建/更新时间） | zp_supply_demand | 新增一条供求记录，生成的 id 供标签关联使用 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L387-L401` |
| 7 | 仅在 L81 if (!tagList.isEmpty()) 成立时触发 | sdTagService.addSdTags 解析 supplyTagIds 后 demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) 批量写入 zp_supply_demand_tag | zp_supply_demand_tag | 标签关联批量落库；无标签时不写入 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84` |

### 5.2 副作用汇总

- **db_write** `zp_supply_demand`：supplyDemandMapper.insertSelective(supplyDemand) 插入发布记录（id 由 SequenceUtils.getLongSequence 生成，online=true）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L398`）
- **db_write** `zp_supply_demand_tag`：demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) 批量写入标签关联；仅在 L81 if (!tagList.isEmpty()) 时执行（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82`）
- **transaction** `SupplyDemandServiceImpl.releaseMySupplyDemand / releaseSupplyOrDemand`：@Transactional(rollbackFor=Exception.class) 两层事务，插入主体与标签任一失败整体回滚（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L452`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L388`）

### 5.3 边界条件与异常分支

- type 为 null 或不在 0/1 之间 → 返回 HTTP 200、业务码 447（供需类型不正确！）（`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L165`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L490`）
- canWrite 判定为 false（角色资源记录缺失或 canWrite 非 true） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L147`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L52`）
- 用户不存在、已删除或所属 shId 与请求不一致（requireUserInChamber 校验失败） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527`）
- 全局配置发布上限非 null/-1 且今日发布数已达到上限 → 返回 HTTP 200、业务码 456（今日可发布次数已达上限！）（`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L95-L108`）
- supplyTagIds 含非数字内容，或分类不存在、数量不符、类型不是供求分类 → 返回 HTTP 200、业务码 447（供需分类不正确！）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L500`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L513`）
- @RequestUser 上下文注入缺失（如令牌无效或会话缺失） → 返回 HTTP 200、业务码 426（GlobeExceptionHandler 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 雪花 ID 生成时检测到时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException（HTTP 200，由全局异常处理返回错误）（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- UserPermissionServiceImpl.getRoleCodeByResourceId 源码被预算截断，会员/任职/单位角色优先级细节未完全静态确认
- 会员单位权限、专家身份等下层查询由被截断方法驱动，其触发条件与返回结构未完整确认
- xhy_global_config 中 supplyLimit/demandLimit 的实际配置值无法静态确定
- @NeedSecCheck 内容安全校验的具体规则与失败返回未在 digest 中给出
- getCountByUserIdToday 的“今日”边界依赖 DateUtil 与服务器时区

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectCountByExample(example)` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L185` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.insertSelective(supplyDemand)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L398` |
| `read` (SELECT) | `zp_role_resource` | 无条件 | `roleResourceMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L448` |
| `write` (DML) | `zp_supply_demand_tag` | L81 if (!tagList.isEmpty()) | `demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_job` | L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `zp_expert_info` | L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_job` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_role` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `xhy_company_employee_permission` | L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.NoAuthorityException` | `426` | L146 if (!canWrite(shId,userId,type)) | `new NoAuthorityException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L147` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L164 if (type == null \|\| (type != 0 && type != 1)) | `new ValidateException("供需类型不正确！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L165` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L526 if (user == null \|\| !Objects.equals(shId,user.getShId())) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L489 if (type == null \|\| (type != 0 && type != 1)) | `new ValidateException("供需类型不正确！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L490` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("供需分类不正确！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L500` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L512 if (!valid) | `new ValidateException("供需分类不正确！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L513` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L51 if (resource == null \|\| !Boolean.TRUE.equals(resource.getCanWrite())) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L52` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L452`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L388`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSupplyDemandController#release(com.shy.mms.dto.MmsSupplyDemandDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L95-L108`
- `[L1 controller]` `com.shy.mms.controller.MmsSupplyDemandController#assertWritePermission(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L144-L149`
- `[L1 controller]` `com.shy.mms.controller.MmsSupplyDemandController#getLimitMessage(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L134-L142`
- `[L1 controller]` `com.shy.mms.controller.MmsSupplyDemandController#toServiceDto(com.shy.mms.dto.MmsSupplyDemandDto)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L128-L132`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#releaseMySupplyDemand(com.shy.db.dto.AddSupplyDemandDTO,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L451-L460`
- `[L2 controller]` `com.shy.mms.controller.MmsSupplyDemandController#validateType(java.lang.Integer,boolean)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L160-L167`
- `[L2 controller]` `com.shy.mms.controller.MmsSupplyDemandController#canWrite(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L151-L158`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L2 service]` `com.shy.wx.service.WxSupplyDemandService#getCountByUserIdToday(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L180-L186`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#requireUserInChamber(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L524-L530`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#validateMmsSupplyDemand(com.shy.db.dto.AddSupplyDemandDTO)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L487-L515`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#assertMmsWritePermission(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L480-L485`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#releaseSupplyOrDemand(com.shy.db.dto.AddSupplyDemandDTO)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L387-L401`
- `[L3 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59`
- `[L3 service]` `com.shy.db.service.impl.RoleResourceServiceImpl#getByRoleCodeAndResourceId(java.lang.Integer,java.lang.Integer,int)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L101-L107`
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L440-L449`
- `[L3 mapper]` `com.shy.common.util.SupplyTypeMapper#toClassificationType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40`
- `[L3 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#checkWriteAccess(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L47-L54`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#addSdTags(java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84`
- `[L4 service]` `com.shy.db.service.impl.UserPermissionServiceImpl#getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`

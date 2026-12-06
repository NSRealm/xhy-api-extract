# `POST /minaAdmin/supplyDemand/audit` — 审核

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d39850fdf4f9ebef` |
| 声明路径模板 | `/minaAdmin/supplyDemand/audit` |
| 解析后路径 | `/minaAdmin/supplyDemand/audit` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaSupplyDemandController#audit(java.lang.Long,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L89-L94` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：82） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `queryOrForm` | `id` | `java.lang.Long` | 否 | - |  |
| `queryOrForm` | `audit` | `java.lang.Boolean` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端审核供求/合作信息：管理端鉴权后按 id 读取 zp_supply_demand（不存在抛 447），回填 audit/online/publishTime 并 updateByPrimaryKeySelective 落库；随后异步推送站内消息（写 xhy_user_message）、发放 SUPPLY_DEMAND 积分（写 xhy_point），audit=true 时再写发布者参与记录 xhy_user_attend。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器前执行） | 管理端 Bearer 令牌与 /minaAdmin 主体类型校验通过后，绑定 query/form 参数 id、audit 并调用 supplyDemandService.audit(id, audit)，同时经过签名校验与频控过滤器。 | id, audit | 参数类型转换失败返回业务码 445；正常则进入审核逻辑。 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L89-L94`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92` |
| 2 | 无条件（前置校验通过后执行） | audit(id, audit) 委托 audit(id, audit, null)，因 shId 为空执行 supplyDemandMapper.selectByPrimaryKey(id) 读取 zp_supply_demand。 | zp_supply_demand | 记录为 null 时抛出 ValidateException（业务码 447：未找到供求详情！）。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L299`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L302` |
| 3 | 无条件（记录存在时执行） | 设置 supplyDemand.setAudit(audit ? 1 : -1)；audit 为 true 时同时置 online=true、publishTime=new Date()。 | audit, online, publishTime | 得到待更新的供求实体。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L304-L308` |
| 4 | 无条件（状态回填后执行） | 执行 supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand)，将审核结果写回 zp_supply_demand。 | zp_supply_demand | 审核状态、上线状态与发布时间落库（未检查受影响行数）。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L309` |
| 5 | 无条件（写库完成后执行） | 按 type 选择 SystemMessageTypeEnum（合作/供求审核成功或失败）构造 VarReplaceBo，调用 subscribeTemplateService.push(shId,userId,id,messageType,replaceBo,null) 异步推送通知（@Async）。 | SystemMessageTypeEnum, subscribeTemplateService.push | 异步任务被提交，本接口不等待其执行结果。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L311-L321`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85` |
| 6 | 仅在 L151 if (messageType != null) 成立时触发 | 异步通知任务内执行 userMessageMapper.insertSelective(message) 写入 xhy_user_message 站内消息。 | xhy_user_message | 站内消息记录落库；messageType 为空则跳过。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| 7 | 无条件（写库完成后执行） | 调用 userPointAutoGrantService.addUserPoint(shId,memberId,userId,id,SUPPLY_DEMAND) 异步发放积分（@Async、写数据源）。 | userPointAutoGrantService.addUserPoint | 异步任务被提交；userId 为空或积分配置/规则缺失时任务直接返回。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L322-L323`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74-L75` |
| 8 | 仅在 L104 if (score != 0) 成立时触发 | 异步积分任务内执行 pointMapper.insertSelective(record) 写入 xhy_point 积分记录。 | xhy_point | 积分记录落库；score 为 0 时不写。 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |
| 9 | 仅在 audit 为 true 且 L327 if (attendWriteSpi != null) 成立时触发 | 通过 ObjectProvider 取得 UserAttendWriteSpi 后调用 addPublishedAttend，为发布者补记发布型参与记录。 | UserAttendWriteSpi.addPublishedAttend | 进入参与记录写入流程；未注册该 SPI 时跳过。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L325-L331` |
| 10 | 仅在 L327 if (attendWriteSpi != null) 成立时触发 | doAddPublishedAttend 生成 XhyUserAttend（type=2，含 attendTime/companyId），执行 userAttendMapper.insertSelective(attend) 写入 xhy_user_attend。 | xhy_user_attend | 发布者参与记录落库；异常被 try/catch 吞掉仅记日志。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L283` |

### 5.2 副作用汇总

- **db_write** `zp_supply_demand`：supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) 更新审核状态、online、publishTime（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L309`）
- **db_write** `xhy_user_message`：异步通知内 userMessageMapper.insertSelective(message) 写入站内消息（branch L151 if (messageType != null)）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **db_write** `xhy_point`：异步积分内 pointMapper.insertSelective(record) 写入积分记录（branch L104 if (score != 0)）（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106`）
- **db_write** `xhy_user_attend`：audit=true 且 SPI 可用时 userAttendMapper.insertSelective(attend) 写发布型参与记录（branch L327 if (attendWriteSpi != null)）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L283`）
- **transaction** `SupplyDemandServiceImpl.audit`：@Transactional(rollbackFor=Exception.class) 包裹审核主流程的查库与更新；异步消息/积分/参与记录在事务外执行（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L296`）

### 5.3 边界条件与异常分支

- id 对应供求记录不存在（shId 为空分支） → 返回 HTTP 200、业务码 447（ValidateException：未找到供求详情！）。（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L302`）
- id 或 audit 参数类型转换失败 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 异步积分任务中规则 id 非空但规则不存在或不属于该协会 → 异步线程抛出 ValidateException（业务码 447：规则不存在），不影响已返回的接口响应。（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166`）
- 异步积分写入失败（addPoint 非忽略异常模式） → 抛出 ValidateException（业务码 447：添加积分失败）。（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110`）
- 积分链路中公司信息缺失（companyIds 为空） → 抛出 ValidateException（业务码 447：参数错误！）。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290`）
- 雪花 ID 生成时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException（Clock moved backwards. Refusing to generate id），无业务码。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- subscribeTemplateService.push 与 addUserPoint 均标注 @Async，异步侧失败不回滚主审核事务，也不改变接口返回码。
- 通知/积分链路多数下层方法被截断，消息模板、短信发送等分支无法静态确认。
- UserAttendWriteSpi 由 ObjectProvider 动态获取，运行时是否注册取决于部署模块。
- updateByPrimaryKeySelective 的受影响行数未被检查，并发下审核结果可能被覆盖。
- audit 参数非必填，若客户端不传导致 null，第 304 行三元表达式拆箱会抛 NullPointerException。
- 管理端入口 shId 恒为 null，审核时不按租户校验记录归属，仅按 id 操作。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L299` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L309` |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167` |
| `write` (DML) | `xhy_user_attend` | L327 if (attendWriteSpi != null) | `userAttendMapper.insertSelective(attend)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L283` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_point_rule_new` | 无条件 | `pointRuleMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | 无条件 | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `xhy_point_relation` | L35 if (!pointEnum.isDefault()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_global_score_config` | 无条件 | `scoreConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347` |
| `read` (SELECT) | `xhy_member` | L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `write` (DML) | `xhy_point` | L104 if (score != 0) | `pointMapper.insertSelective(record)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_member` | L327 if (attendWriteSpi != null) | `xhyMemberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |
| `read` (SELECT) | `xhy_member_user` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `zp_expert_info` | L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90` |
| `read` (SELECT) | `xhy_point_rule_new` | L161 if (record.getRuleId() != null) | `pointRuleMapper.selectByPrimaryKey(record.getRuleId())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162` |
| `read` (SELECT) | `xhy_member` | L97 if (memberId == 0) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_member_offer` | L327 if (attendWriteSpi != null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_company` | L296 if (companyIds.isEmpty()) | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281` |
| `read` (SELECT) | `zp_chamber_branch` | L327 if (attendWriteSpi != null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L327 if (attendWriteSpi != null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L301 if (supplyDemand == null) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L302` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L168 if (supplyDemand == null \|\| Boolean.TRUE.equals(supplyDemand.getDeleted())) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L109 if (!ignoreException) | `new ValidateException("添加积分失败")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(rule == null \|\| !Objects.equals(rule.getShId(),record.getShId()),"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(ruleTypeEnum == null,"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L289 if (member == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L290`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L296`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74`), `@DataSource` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/82 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaSupplyDemandController#audit(java.lang.Long,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L89-L94`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#audit(java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L289-L293`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#audit(java.lang.Long,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L295-L333`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#requireSupplyDemand(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`
- `[L3 service]` `com.shy.db.service.impl.UserPointAutoGrantServiceImpl#addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L67-L71`
- `[L3 other]` `com.shy.common.itfc.DisposeJobName#getMemberId()` → `xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L29-L31`
- `[L3 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#addPublishedAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L110-L117`（条件：`L327 if (attendWriteSpi != null)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`
- `[L4 service]` `com.shy.db.service.impl.UserPointAutoGrantServiceImpl#addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L73-L133`
- `[L4 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#doAddPublishedAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L267-L284`（条件：`L327 if (attendWriteSpi != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`
- `[L5 service]` `com.shy.db.service.impl.UserPointAutoGrantServiceImpl#getPointRuleId(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L33-L65`
- `[L5 service]` `com.shy.db.service.impl.UserPointServiceImpl#getRuleDetail(java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L235-L238`
- `[L5 service]` `com.shy.db.member.spi.PointScoreMemberSpiImpl#resolveMemberIdForAutoPoint(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/PointScoreMemberSpiImpl.java#L42-L56`（条件：`L97 if (memberId == 0)`）
- `[L5 service]` `com.shy.db.member.spi.PointScoreMemberSpiImpl#isValidExpert(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/PointScoreMemberSpiImpl.java#L58-L61`（条件：`L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType())`）
- `[L5 service]` `com.shy.db.service.impl.UserPointServiceImpl#addPoint(com.shy.db.entity.XhyPoint,boolean)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L90-L94`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L327 if (attendWriteSpi != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#resolveCompanyId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L286-L312`（条件：`L327 if (attendWriteSpi != null)`）
- `[L6 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L6 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L6 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`
- `[L6 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`

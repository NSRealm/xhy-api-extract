# `GET /mina/wx/supplyDemand/{id}/mobile` — 供求联系方式 --数据脱敏

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e9dfe7b5e1b59bcc` |
| 声明路径模板 | `/${minaCp.name}/wx/supplyDemand/{id}/mobile` |
| 解析后路径 | `/mina/wx/supplyDemand/{id}/mobile` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSupplyDemandController#mobileDetail(java.lang.Long,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L65-L73` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：30） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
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
| `path` | `id` | `java.lang.Long` | 是 | - |  |
| `query` | `openId` | `java.lang.String` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端供求联系方式接口，GET /mina/wx/supplyDemand/{id}/mobile，按路径 id 和必填 query 参数 openId 返回供求联系电话。会员端 /mina/** 走匿名准入，Bearer 令牌或开发环境内网免登注入租户身份，响应经 @DesensitizationData 脱敏。流程为读取 zp_supply_demand、按 openId 查 zp_login，再按会员/任职/单位/专家身份推导 roleCode，最后读 zp_role_resource 的 canContact 决定返回电话或抛“暂无权限”，全程只读无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | Controller 接收 GET {id}/mobile，@RequestParam String openId 为必填参数，调用 wxSupplyDemandService.mobileDetail(id, openId)。 | WxSupplyDemandController.mobileDetail | 进入服务层联系方式判定；参数绑定失败由全局处理器转 443/445。 | `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L65-L73`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 无条件（前置校验通过后执行） | supplyDemandMapper.selectByPrimaryKey(id) 读取 zp_supply_demand 供求记录。 | zp_supply_demand | 得到供求记录或 null。 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L234` |
| 3 | 无条件（前置校验通过后执行） | 校验供求为 null 时抛出 ValidateException("未找到详情!")（业务码 447），否则继续权限判定。 | zp_supply_demand | 存在则继续；不存在返回 HTTP 200、业务码 447。 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L236` |
| 4 | 无条件（前置校验通过后执行） | loginMapper.selectByExampleLimitOne(example) 按 shId + openId 查询 zp_login 登录记录。 | zp_login | 得到登录用户记录或 null。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96` |
| 5 | 无条件（前置校验通过后执行） | 用户权限判定：userMapper.selectByPrimaryKey(userId)、memberUserMapper.getMemberInfoByUserId(userId)、memberMapper.selectByExample(example) 读取用户与会员基础数据。 | xhy_user, xhy_member_user, xhy_member | 装配用户会员信息，供职务、单位、专家三级权限判定。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` |
| 6 | 仅在 L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) 成立时触发 | 取会员职务最高职级：jobMapper.selectByExample(example) 查询 zp_job，按 roleCode 升序返回最高职级。 | zp_job | 有会员职务时直接得到 roleCode 并结束角色判定。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| 7 | 仅在 L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L) 成立时触发 | 单位员工权限判定：companyEmployeePermissionMapper.selectByExampleLimitOne(example) 查询 xhy_company_employee_permission。 | xhy_company_employee_permission | 返回单位继承的资源角色 roleCode，默认访客。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49` |
| 8 | 仅在 L106 if (hasAuthority) 成立时触发 | 校验会员单位：memberMapper.selectByExampleLimitOne(example) 查 xhy_member，memberMapper.getRoleByMemberId(shId,memberId) 读 zp_role 角色。 | xhy_member, zp_role | 会员有效则返回其 roleCode，否则按访客处理。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` |
| 9 | 仅在 L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) 成立时触发 | 访客且为文件库资源时查专家身份：expertInfoMapper.selectByExampleLimitOne(example) 读取 zp_expert_info。 | zp_expert_info | 专家记录存在则 roleCode 提升为会员，否则保持访客。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| 10 | 无条件（前置校验通过后执行） | roleResourceMapper.selectByExampleLimitOne(example) 读 zp_role_resource，canContact 为 true 返回 supplyDemand.getPhone()，否则抛“暂无权限!”。 | zp_role_resource, zp_supply_demand | 成功返回 HTTP 200、业务码 0 的脱敏手机号；无权限返回 200、业务码 447。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L106`, `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L250` |

### 5.3 边界条件与异常分支

- 按 id 未查到供求记录 → 返回 HTTP 200、业务码 447，提示“未找到详情!”。（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L236`）
- 角色资源权限 zp_role_resource.canContact 为 false → 返回 HTTP 200、业务码 447，提示“暂无权限!”。（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L250`）
- 缺少必填 query 参数 openId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 路径参数 id 或 openId 绑定类型不匹配（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 抛出 ValidateException 等业务异常 → 由 GlobeExceptionHandler 统一转为 HTTP 200、业务码 447 的 JSON 响应。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- loginService.getByOpenId 返回 null 时 login.getUserId() 可能空指针，切片中未见空值保护。
- roleResourceService 返回 null 时 resource.getCanContact() 可能空指针，切片中未见保护。
- 会员职务、单位、专家多级权限判定的下层实现部分被截断。
- type 非 1 时统一按需求（DEMAND）资源判定，type 为空时的取值未在切片中体现。
- memberOffer、chamberBranch、job 等深层读取切片按预算截断，具体关联数据细节无法完全静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKey(id)` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L234` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96` |
| `read` (SELECT) | `zp_role_resource` | 无条件 | `roleResourceMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L106` |
| `read` (SELECT) | `zp_job` | L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `zp_expert_info` | L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_job` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_role` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_company_employee_permission` | L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L235 if (supplyDemand == null) | `new ValidateException("未找到详情！")` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L236` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("暂无权限！")` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L250` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSupplyDemandController#mobileDetail(java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L65-L73`
- `[L1 service]` `com.shy.wx.service.WxSupplyDemandService#mobileDetail(java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L233-L251`
- `[L2 service]` `com.shy.db.service.impl.LoginServiceImpl#getByOpenId(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97`
- `[L2 service]` `com.shy.db.service.impl.UserPermissionServiceImpl#getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82`
- `[L2 service]` `com.shy.db.service.impl.RoleResourceServiceImpl#getByRoleCodeAndResourceId(java.lang.Integer,java.lang.Integer,int)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L101-L107`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136`
- `[L3 service]` `com.shy.db.service.impl.JobServiceImpl#getMaxJob(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1007-L1024`（条件：`L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))`）
- `[L3 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#getRoleCodeByResourceId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L86-L94`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214`（条件：`L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L4 service]` `com.shy.db.service.impl.JobServiceImpl#findByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L866-L875`（条件：`L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）
- `[L4 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L96-L119`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L72-L77`（条件：`L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L5 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#hasEmployeeResourceAuth(java.lang.Integer,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L147-L151`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L150-L155`（条件：`L106 if (hasAuthority)`）
- `[L5 service]` `com.shy.db.service.impl.MemberRoleServiceImpl#getRoleByMemberId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L33-L42`（条件：`L106 if (hasAuthority)`）
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L6 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L6 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#getPermissionConfig(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L42-L50`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）

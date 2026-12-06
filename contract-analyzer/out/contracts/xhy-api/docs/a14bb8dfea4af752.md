# `POST /admin/chamberConfig/updateOfferApplyBranchConfig` — 更新申请所属/机构可选范围配置

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a14bb8dfea4af752` |
| 声明路径模板 | `/admin/chamberConfig/updateOfferApplyBranchConfig` |
| 解析后路径 | `/admin/chamberConfig/updateOfferApplyBranchConfig` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberConfigController#updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L124-L129` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `dto` | `com.shy.db.dto.UpdateOfferApplyBranchConfigDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.UpdateOfferApplyBranchConfigDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - | 登录租户，由请求体切面按令牌覆盖 |
| `mode` | `java.lang.String` | 否 | - |  |
| `chamberPersonalChecked` | `java.lang.Boolean` | 否 | - |  |
| `chamberCompanyChecked` | `java.lang.Boolean` | 否 | - |  |
| `personalBranchIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `companyBranchIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端更新申请所属/机构可选范围配置：POST /admin/chamberConfig/updateOfferApplyBranchConfig，属管理员接口（/admin 主体类型校验 + Bearer 令牌，开发环境内网直连可按 shId 注入租户）。服务在 @Transactional 中按会员/任职申请模式写 xhy_global_config 的申请成员类型，再查询 zp_chamber_branch 在线机构并按个人/企业勾选批量更新其成员类型，最后返回 HTTP 200、业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（方法入口先做参数归一化） | 解析 UpdateOfferApplyBranchConfigDto：取 shId，isMemberApplyMode(dto.getMode()) 判定会员申请模式，toIdSet 归一化 personalBranchIds/companyBranchIds，OfferApplyMemberTypeUtil.mergeType 计算 chamber 级成员类型。 | UpdateOfferApplyBranchConfigDto | 得到 memberMode、personalIds、companyIds 与 chamberType，供后续写库使用。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L745-L751`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（参数归一化通过后执行） | 写 xhy_global_config：按 memberMode 选择性设置 memberApplyChamberMemberType 或 offerApplyChamberMemberType，调用 globalConfigMapper.updateByPrimaryKeySelective(globalConfig)。 | xhy_global_config | 租户级申请成员类型配置落库，同时刷新 updateTime。 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L225-L229`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L752-L759` |
| 3 | 无条件（全局配置写库后执行） | 查询 zp_chamber_branch：getChamberBranchesOnline(shId,null,null)，按 shId、deleted=0、branchType!=3 与在线条件构造 example，调用 chamberBranchMapper.selectByExample(example)。 | zp_chamber_branch | 得到租户在线机构列表，按 branch_type,sort_order 排序；列表为空则跳过后续机构更新。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L169`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L761-L764` |
| 4 | 仅在 L762 branches.isEmpty() 为 false（在线机构列表非空）时触发 | 逐条构造 TkChamberBranch 更新对象：按 personalIds/companyIds 判断勾选，mergeType 计算成员类型写入 memberApplyMemberType 或 offerApplyMemberType，并设置 updateTime 与 id。 | zp_chamber_branch, TkChamberBranch | 得到待批量更新的机构列表 updates；列表为空时不产生任何机构写入。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L765-L779` |
| 5 | 仅在 L762 branches.isEmpty() 为 false（在线机构列表非空）时触发 | 写 zp_chamber_branch：调用 chamberBranchMapper.batchUpdateSelective(branches)，批量更新在线机构的成员类型与 updateTime。 | zp_chamber_branch | 机构级申请成员类型批量落库，方法随 @Transactional 提交。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L614-L617`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L780-L780` |

### 5.2 副作用汇总

- **db_write** `xhy_global_config`：globalConfigMapper.updateByPrimaryKeySelective(globalConfig) 选择性更新租户全局配置的申请成员类型及 updateTime。（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L225-L229`）
- **db_write** `zp_chamber_branch`：chamberBranchMapper.batchUpdateSelective(branches) 批量更新在线机构的申请成员类型与 updateTime。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L614-L617`）
- **transaction** `ChamberBranchServiceImpl.updateOfferApplyBranchConfig`：@Transactional(rollbackFor=Exception.class)：xhy_global_config 与 zp_chamber_branch 两次写入处于同一事务，异常整体回滚。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L742-L743`）

### 5.3 边界条件与异常分支

- getChamberBranchesOnline 返回空列表（租户无在线机构） → L762-L764 直接 return，不执行机构批量更新；接口仍返回 HTTP 200、业务码 0。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L761-L764`）
- personalBranchIds/companyBranchIds 为 null、空集合或含 null 元素 → toIdSet 归一化为空集合，对应机构 mergeType 计算为未勾选类型（NONE），不报错。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L820-L825`）

### 5.4 静态不可判定 / 待核实项

- UpdateOfferApplyBranchConfigDto 的字段校验注解与 APPLY_BRANCH_MODE_MEMBER 常量取值未在摘要中展开。
- queryChamberBranches 使用的在线条件常量 UPLINE_ONLINE_CONDITION 的 SQL 片段未展开。
- chamberBranchMapper.batchUpdateSelective 的 XML SQL 与分批策略未在摘要中给出。
- @Validated 请求体校验失败的 HTTP/业务码映射未列入 responses，需运行时确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_global_config` | 无条件 | `globalConfigMapper.updateByPrimaryKeySelective(globalConfig)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L228` |
| `write` (DML) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.batchUpdateSelective(branches)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L616` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L743`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberConfigController#updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L124-L129`
- `[L1 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L742-L781`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#isMemberApplyMode(java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L804-L806`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#toIdSet(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L820-L825`
- `[L2 other]` `com.shy.common.util.OfferApplyMemberTypeUtil#mergeType(boolean,boolean)` → `xhy-common/src/main/java/com/shy/common/util/OfferApplyMemberTypeUtil.java#L40-L51`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#updateGlobalConfigSelective(com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L225-L229`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranchesOnline(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L192-L195`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#batchUpdate(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L614-L617`
- `[L3 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranchesOnline(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L147-L149`
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#queryChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170`

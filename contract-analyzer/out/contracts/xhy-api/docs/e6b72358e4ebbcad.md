# `POST /admin/user/batchGenerateMemberRegion` — 批量生成会员区域

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e6b72358e4ebbcad` |
| 声明路径模板 | `/admin/user/batchGenerateMemberRegion` |
| 解析后路径 | `/admin/user/batchGenerateMemberRegion` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#batchGenerateMemberRegion(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L356-L361` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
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
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端「批量生成会员区域」接口（POST /admin/user/batchGenerateMemberRegion），要求 admin_required 管理端主体鉴权、Bearer 会话与请求签名校验，并由 @RequestShId 注入当前租户。控制器先同步读取本公司单位会员，随后把按单位工作地调用高德地理编码、回填会员区域编码并同步 xhy_member 与 xhy_form_answer 的重活交给 @Async("heavyTaskExecutor") 异步执行，接口立即返回成功。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 管理端主体类型校验、Bearer 会话与请求签名校验通过后执行 | 接收 @RequestShId 注入的 shId，AdminMemberController#batchGenerateMemberRegion 调 memberService.batchGenerateMemberRegion(shId) | /admin/user/batchGenerateMemberRegion, shId | 进入会员同步服务 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L356-L359`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 前置鉴权与参数注入通过后执行 | MemberServiceImpl 透传 memberSyncService.batchGenerateMemberRegion(shId) | memberSyncService.batchGenerateMemberRegion | 进入 MemberSyncServiceImpl 组织流程 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1160-L1163` |
| 3 | 进入同步服务后首先执行 | memberQueryService.listCompanyMembers(shId) 查询 xhy_member 中 shId 匹配、companyId>0 且 deleted=0 的单位会员；结果为空直接返回 | xhy_member, memberMapper.selectByExample | 无单位会员时异步任务不启动，接口仍返回成功 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L145-L152`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L453-L458` |
| 4 | 会员列表非空时触发（方法标注 @Async("heavyTaskExecutor") 异步执行） | 按 companyId 经 companyService.getByIds 取单位，工作地为空则跳过；TencentGeoUtil.getGeoCodeByAddress→GaoDeLocationUtil.getGeoInfoByKeyword 调高德地理编码取 adcode | companyService.getByIds, TencentGeoUtil.getGeoCodeByAddress | 得到区域编码列表，无命中则直接返回 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L109-L130`, `xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L33` |
| 5 | 仅在 memberList 非空时触发 | memberWriteService.batchUpdateSelective → memberMapper.batchUpdateSelective(list) 批量更新 xhy_member 的 memberRegionCode，并统一补 updateTime | xhy_member, memberMapper.batchUpdateSelective | 会员区域编码落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L131`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L45-L52` |
| 6 | 会员区域编码写入后执行 | formService.getGlobalFormConfig(shId) 读 xhy_global_form_config，取会员池表单 memberPool 的 formId | xhy_global_form_config | 获得会员池表单配置与表单 ID | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L133`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L36-L38` |
| 7 | 获取表单配置后执行 | formService.getAnsByRecordIds 按 recordId 分批查 xhy_form_answer，并经 getFormAllFields 读 xhy_form_field 及 Redis 选项计数缓存还原答案 | xhy_form_answer, xhy_form_field | 得到待回填的表单答案列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6213-L6224`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L33-L38` |
| 8 | 仅对 formAnswers 中能匹配到会员区域编码的记录执行 | 为每条答案写入 MEMBER_REGION_CODE 字段：RegionCache.getFullRegionName(regionCode) 生成完整区域名并保留 regionCode | MEMBER_REGION_CODE | 答案对象在内存中更新区域字段，等待批量写入 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L135-L141`, `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L41-L58` |
| 9 | formAnswers 非空时执行 | formService.batchUpdateAnswer → answerMapper.batchUpdateSelective(updateList) 批量更新 xhy_form_answer | xhy_form_answer, answerMapper.batchUpdateSelective | 表单答案区域字段批量落库；答案列表为空时直接跳过 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L142`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3572` |
| 10 | 同步读取与异步任务提交完成后执行 | 控制器直接返回 ResponseUtil.ok()，不等待 @Async 区域生成结果 | ResponseUtil.ok | 返回 HTTP 200、业务码 0；区域生成实际结果需另行查询 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L359-L360` |

### 5.2 副作用汇总

- **db_write** `xhy_member`：memberMapper.batchUpdateSelective(list) 批量更新会员 memberRegionCode/updateTime（MemberRowWriteSupport 统一补 updateTime）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L131`）
- **db_write** `xhy_form_answer`：answerMapper.batchUpdateSelective(updateList) 批量更新会员池表单答案中的会员区域字段（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **redis** `Constants.FIELD_OPTION_COUNT`：FormFieldReadSupport.fillOptionCounter 读取字段选项计数缓存 redisUtil.get(Constants.FIELD_OPTION_COUNT+字段ID:选项ID)（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）
- **other** `heavyTaskExecutor`：@Async("heavyTaskExecutor") 异步线程池执行批量区域生成，与请求线程解耦（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L110`）
- **other** `GaoDeLocationUtil.getGeoInfoByKeyword`：外部 HTTP 调高德地图关键字地理编码接口取经纬度与 adcode，status=0 时回退 getGeoInfoByAddr（`xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L37-L47`, `xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L33`）

### 5.3 边界条件与异常分支

- @RequestShId 无法从登录上下文解析出 shId（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 本租户无 companyId>0 且未删除的单位会员 → 不同步任何会员，接口返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L147-L150`）
- 会员所属单位不存在或单位 workPlace 为空 → 跳过该会员，不写入区域编码（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L116-L119`）
- 地理编码调用抛异常 → TencentGeoUtil 捕获异常记录日志并返回空数组，该会员被跳过（`xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L30-L32`）
- 高德接口返回 status=0（如当日额度用尽） → 改为回退地址解析 getGeoInfoByAddr 继续获取区域编码（`xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L45-L47`）
- 没有任何会员解析出区域编码（memberList 为空） → 不写 xhy_member、不更新表单答案，直接结束异步任务（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L128-L130`）
- 待更新表单答案列表为空 → batchUpdateAnswer 直接返回，不写 xhy_form_answer（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3571`）

### 5.4 静态不可判定 / 待核实项

- companyService.getByIds 之下读取 xhy_company 的 SQL 未出现在 digest 的 dbOps 中（切片截断），仅确证按 companyId 取单位。
- 高德地理编码为外部 HTTP 依赖，其可用性、配额与 HttpTimeout.SHORT_API_MS 超时行为不在静态事实内。
- 全局表单配置缺失时 formConfig.getMemberPool() 可能 NPE，digest 未展示空值保护。
- @Async 任务异常不会反映到接口返回，区域生成失败时接口仍返回成功。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L458` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_member` | 无条件 | `memberMapper.batchUpdateSelective(list)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L110`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#batchGenerateMemberRegion(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L356-L361`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#batchGenerateMemberRegion(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1160-L1163`
- `[L2 service]` `com.shy.db.service.impl.MemberSyncServiceImpl#batchGenerateMemberRegion(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L145-L152`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#listCompanyMembers(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L453-L459`
- `[L3 service]` `com.shy.db.service.impl.MemberSyncServiceImpl#batchGenerateMemberRegion(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L109-L143`
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101`
- `[L4 other]` `com.shy.common.util.TencentGeoUtil#getGeoCodeByAddress(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L64`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#batchUpdateSelective(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L693-L696`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`
- `[L4 other]` `com.shy.common.util.RegionCache#getFullRegionName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L41-L59`（条件：`L137 if (regionCode != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#batchUpdateAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573`
- `[L5 service]` `com.shy.db.service.CompanyQueryService#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28`
- `[L5 component]` `com.shy.common.util.GaoDeLocationUtil#getGeoInfoByKeyword(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L31-L68`
- `[L5 component]` `com.shy.db.service.impl.MemberRowWriteSupport#batchUpdateSelective(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L41-L53`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L6 component]` `com.shy.common.util.GaoDeLocationUtil#getGeoInfoByAddr(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L70-L105`（条件：`L45 if ("0".equals(jsonObject.getString("status")))`）
- `[L6 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L7 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）

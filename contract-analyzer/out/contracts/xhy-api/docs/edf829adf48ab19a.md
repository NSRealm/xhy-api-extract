# `GET /admin/user/manage/getCompanyList` — 获取单位列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `edf829adf48ab19a` |
| 声明路径模板 | `/admin/user/manage/getCompanyList` |
| 解析后路径 | `/admin/user/manage/getCompanyList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminUserManageController#getCompanyList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java#L81-L87` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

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
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `fieldValue` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 GET /admin/user/manage/getCompanyList 分页查询单位列表，管理端主体 Bearer 认证、签名防重放与 @RequestShId 租户注入生效。controller 调 MemberUserService.getCompanyList(shId, keyword, null, page, size, fieldValue)：PageHelper 分页后 userMapper.getCompanyListForUserManage 读 xhy_company/xhy_member/xhy_user，空结果直接返回空 Map；否则装配单位身份与未认证员工数，返回 {list,total}；无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权后由 @RequestShId 注入 shId，绑定 keyword、page（默认 1）、size（默认 10）、fieldValue 查询参数 | page, size, @RequestShId shId | 参数类型转换失败返回 445、租户上下文缺失返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java#L81-L87` |
| 2 | 无条件（前置校验通过后执行） | getCompanyList 先 PageHelper.startPage(page, size) 开启分页，keyword 非空白时包装为 %keyword% 模糊匹配，companyId 固定传 null | PageHelper 分页, keyword 模糊条件 | 后续查询按分页与模糊关键词执行 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1762-L1766` |
| 3 | 无条件（前置校验通过后执行） | userMapper.getCompanyListForUserManage(shId, keyword, companyId=null, fieldValue) 按动态 SQL 读取 xhy_company 并关联 xhy_member/xhy_user，返回 UserManageVo 列表 | xhy_company, xhy_member, xhy_user | 得到当前页单位列表（可能为空） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-L278` |
| 4 | 仅在 companyList == null \|\| companyList.isEmpty() 成立时触发 | 直接 return new HashMap<>()，跳过身份装配与未认证员工数统计 | 空 Map 返回体 | 返回 HTTP 200、业务码 0，data 为空 Map（无 list/total 字段） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1767-L1769` |
| 5 | 仅在 companyList 非空时触发 | buildCompanyIdentity 调 memberQueryService.getByCompanyIds（memberMapper.selectByExample 读 xhy_member）与 chamberBranchService.getByIds（chamberBranchMapper.selectByExample 读 zp_chamber_branch），得到会员与分会名称映射 | xhy_member, zp_chamber_branch | 为每行准备会员身份与分会名称数据 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L471-L477`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L330-L332` |
| 6 | 仅在 companyList 非空时触发 | buildCompanyIdentity 继续调 practitionerQueryService.getCompanyPractitionerType（practitionerMapper 读 xhy_practitioner/xhy_actor_type_ref/xhy_actor_type）与 userQueryService.getReceptionInfoByCompanyIds（userMapper.selectByExample 读 xhy_user 接待人），组装 identityList 与接待人字段 | xhy_practitioner, xhy_actor_type, xhy_user | 为每行填充会员/从业机构身份列表及 receptionUserId/receptionUserName | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L479-L517`, `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-L251` |
| 7 | 仅在 companyIds 非空时触发 | populateUncertifiedCount 以 userMapper.countUncertifiedUsersByCompanyIds(shId, companyIds) 统计 xhy_user 未认证员工数，并按 companyId 回填 uncertifiedCount（无记录默认 0） | xhy_user, uncertifiedCount | 每行填充未认证员工数量 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1783-L1792`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L334-L345` |
| 8 | 无条件（前置校验通过后执行） | 组装 Map{list, total}（total=(int) PageInfo.of(companyList).getTotal()），controller 以 ResponseUtil.ok(map) 返回 | list, total, ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 含 list 与 total | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1774-L1777`, `xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java#L85-L86` |

### 5.3 边界条件与异常分支

- page/size 传非整数值（参数类型转换失败） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestShId 无法取到当前租户（登录上下文缺失，抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（NoAuthorityException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 分页查询结果为空（companyList 为 null 或空） → 返回 HTTP 200、业务码 0，data 为空 Map（attention：与正常返回的 {list,total} 结构不同）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1767-L1769`）
- companyIds 为空（全部行 companyId 为空或非正数） → 跳过未认证员工统计，uncertifiedCount 保持默认值，不报错（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1789-L1790`）
- 会员列表接口查不到会员或分会 / 从业机构数据（map 查询为空） → 身份列表回退为空 ArrayList，不报错，仅影响展示字段（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L508-L509`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L68-L71`）

### 5.4 静态不可判定 / 待核实项

- XhyUserMapper.getCompanyListForUserManage 的 if 动态条件与查询列未在 digest 展开，keyword/fieldValue 过滤口径未知。
- getCompanyListForUserManage 的 companyId 参数在本接口恒为 null，其原有语义未在 digest 说明。
- xhy_practitioner/xhy_actor_type_ref/xhy_actor_type 的 foreach 关联 SQL 细节与去重规则未展开。
- JobNameFormatUtil 对职务/从业机构名称的展示修正规则仅部分展开，最终展示文案未完全确定。
- memberMapper.selectByExample 的 isSettle/deleted 等过滤在切片中未逐条展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_company` | 无条件 | `userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278` |
| `read` (SELECT) | `xhy_member` | 无条件 | `userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.countUncertifiedUsersByCompanyIds(shId,companyIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1792` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L334-345` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.getCompanyPractitionerType(shId,companyIds)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `practitionerMapper.getCompanyPractitionerType(shId,companyIds)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `practitionerMapper.getCompanyPractitionerType(shId,companyIds)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L309` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminUserManageController#getCompanyList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java#L81-L87`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getCompanyList(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1762-L1778`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#buildCompanyIdentity(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L471-L518`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#populateUncertifiedCount(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1780-L1811`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78`
- `[L3 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getCompanyPractitionerType(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L68-L75`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getReceptionInfoByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L299-L311`
- `[L3 other]` `com.shy.db.bo.JobNameFormatUtil#reviseJobName(java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L21-L50`（条件：`L484 if (e.getMemberId() != null && e.getMemberId() > 0)`）
- `[L3 other]` `com.shy.db.bo.JobNameFormatUtil#revisePractitionerTypeName(java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L52-L61`（条件：`L484 if (e.getMemberId() != null && e.getMemberId() > 0)`）

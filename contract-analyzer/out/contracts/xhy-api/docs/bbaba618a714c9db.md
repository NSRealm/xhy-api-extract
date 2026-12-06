# `GET /admin/user/findMemberUsers` — 根据userName或者companyName或者手机号查询人员

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bbaba618a714c9db` |
| 声明路径模板 | `/admin/user/findMemberUsers` |
| 解析后路径 | `/admin/user/findMemberUsers` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#findMemberUsers(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L253-L274` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |

> Javadoc: 新增type 为 0 的情况 为解决证书所属输入框选择问题 @param shId        商会id @param type        1 2 3 0 @param searchText  关键字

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
| `query` | `type` | `java.lang.Integer` | 是 | - |  |
| `query` | `searchText` | `java.lang.String` | 是 | - |  |
| `query` | `withJobName` | `java.lang.Boolean` | 否 | `true` |  |
| `query` | `limit` | `java.lang.Integer` | 否 | `20` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "companyId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "单位id"
          },
          "username": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户姓名"
          },
          "nickname": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户昵称"
          },
          "birthday": {
            "type": [
              "string",
              "null"
            ],
            "format": "date",
            "x-pattern": "yyyy-MM-dd",
            "description": "生日"
          },
          "isLunarCalendar": {
            "type": [
              "integer",
              "null"
            ],
            "description": "1-为阴历生日，0-阳历生日，默认是阳历"
          },
          "userRegion": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户所在区域"
          },
          "englishName": {
            "type": [
              "string",
              "null"
            ],
            "description": "英文名"
          },
          "education": {
            "type": [
              "string",
              "null"
            ],
            "description": "学历"
          },
          "firstLetter": {
            "type": [
              "string",
              "null"
            ]
          },
          "mobile": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户手机号码"
          },
          "mobileAreaCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "手机号码区号"
          },
          "mobilePrivate": {
            "type": [
              "integer",
              "null"
            ],
            "description": "手机号是否可见"
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ],
            "description": "单位名称"
          },
          "companyJob": {
            "type": [
              "string",
              "null"
            ],
            "description": "单位职务"
          },
          "gender": {
            "type": [
              "string",
              "null"
            ],
            "description": "性別 0未知 1男 2女"
          },
          "telephone": {
            "type": [
              "string",
              "null"
            ]
          },
          "fax": {
            "type": [
              "string",
              "null"
            ]
          },
          "email": {
            "type": [
              "string",
              "null"
            ]
          },
          "wxNo": {
            "type": [
              "string",
              "null"
            ]
          },
          "qq": {
            "type": [
              "string",
              "null"
            ]
          },
          "nativeCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "籍贯行政编码"
          },
          "politicGroup": {
            "type": [
              "string",
              "null"
            ],
            "description": "政治面貌"
          },
          "ownAvatar": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户个人头像"
          },
          "idPhoto": {
            "type": [
              "string",
              "null"
            ],
            "description": "个人证件照"
          },
          "professional": {
            "type": [
              "string",
              "null"
            ],
            "description": "专业方向"
          },
          "address": {
            "type": [
              "string",
              "null"
            ],
            "description": "具体通讯地址"
          },
          "idCard": {
            "type": [
              "string",
              "null"
            ],
            "description": "身份证号"
          },
          "socialDuty": {
            "type": [
              "string",
              "null"
            ],
            "description": "社会职务"
          },
          "positionalTitles": {
            "type": [
              "string",
              "null"
            ],
            "description": "职称"
          },
          "specialWork": {
            "type": [
              "string",
              "null"
            ],
            "description": "从事专业"
          },
          "authStatus": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "单位员工认证状态 0 待认证 1 已认证"
          },
          "reception": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否为服务窗口接待员"
          },
          "createTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "updateTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "deleted": {
            "type": [
              "boolean",
              "null"
       
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 GET /admin/user/findMemberUsers，按关键字查询人员或单位会员；属 admin_required（Bearer 令牌、管理端主体校验、请求签名），@RequestShId 注入租户 shId。type!=2 时按 type 对 xhy_user 做 username/mobile/companyName 模糊查询，再批量装配 xhy_member_user、xhy_member、xhy_member_offer、zp_chamber_branch、zp_job 的会员与任职信息；type==2 时改走 companyMapper.getCompanyMembers 联查 xhy_company 等返回单位列表。仅读库，无写库、无 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminMemberController.findMemberUsers 绑定必填 type、searchText 与 limit（默认 20），由 @RequestShId 注入租户 shId 后进入 type 分支判断 | AdminMemberController.findMemberUsers, tenant.shId | 完成参数绑定与租户上下文注入；type/searchText 缺失或类型错误交由全局异常处理器返回 443/445 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L262-L267` |
| 2 | 仅在 L267 if (type != 2) 时触发 | 调用 MemberUserService.searchUserWithJobName → UserQueryServiceImpl.searchUser：按 type 拼 username/mobile/companyName 的 LIKE 条件，PageHelper.startPage(1,limit) 后 userMapper.selectByExample(example) 查询 xhy_user | xhy_user | 返回当前租户的 XhyUser 列表（最多 limit 条） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L196-L210`, `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L267-L269` |
| 3 | 仅在 L207 if (!users.isEmpty()) 时触发 | memberUserMapper.getMemberInfoByUserIds(userIds) 联查 xhy_member_user 与 xhy_member，再以 memberMapper.selectByExample(example) 查询 xhy_member 组成 userMemberMap | xhy_member_user, xhy_member | 得到 userId 到 List<XhyMember> 的映射 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L140`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| 4 | 仅在 L207 if (!users.isEmpty()) 时触发 | memberOfferMapper.selectByExample(example) 查询 xhy_member_offer（userId in、offerStatus=1、deleted=0）取得用户有效任职 | xhy_member_offer | 得到 userId 到 List<XhyMemberOffer> 的映射 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L43-L51` |
| 5 | 仅在 L207 if (!users.isEmpty()) 时触发 | MemberOfferJobNameSupport.fillJobName 由 chamberBranchMapper.selectByExample 查 zp_chamber_branch 分支名、jobMapper.selectByExample 查 zp_job 职务名并拼接 jobName | zp_chamber_branch, zp_job | 每条任职记录回填 jobName | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L35-L45`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L841-L848` |
| 6 | 仅在 L207 if (!users.isEmpty()) 时触发 | 装配每个 XhyUser 的 memberInfos/offers/userType/memberId/jobName/memberNo；无会员时 memberId=0、jobName 与 userType 取 GUEST_OTHER | XhyUser, xhy_member | 返回带回填会员与任职信息的用户对象 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L103-L122` |
| 7 | 仅在 L267 else !(type != 2) 时触发 | 调用 MemberCompanyService.getCompanyMembers(shId,searchText,null) 转发 4 参重载（includeNonMember=false），PageHelper.startPage(1,10) 后 companyMapper.getCompanyMembers 联查 xhy_company、xhy_member、zp_organization_job | xhy_company, xhy_member, zp_organization_job | 返回单位会员 XhyCompany 列表（固定第 1 页 10 条） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L271-L274`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L209-225` |
| 8 | 无条件（各分支查询完成后执行） | ResponseUtil.ok(users) 或 ResponseUtil.ok(companyList) 包装为统一响应体返回 | ResponseUtil | 返回 HTTP 200、业务码 0，data 为用户列表或单位列表 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L268-L273`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 type 或 searchText → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- type 或 limit 传入非整型导致参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 无法取得当前租户上下文 → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- type 为 1/3/0/4 之外的取值（如 5、6） → 不追加任何 LIKE 条件，仅按 shId 与 deleted=0 返回前 limit 个用户（HTTP 200、业务码 0）（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L198-L208`）
- 用户查询结果为空 → 跳过会员与任职装配，HTTP 200、业务码 0 返回空列表（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L205-L210`）
- type==2 的单位会员查询分支 → 不使用 limit 与 withJobName，固定取第 1 页 10 条（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L271-L274`）

### 5.4 静态不可判定 / 待核实项

- withJobName 参数在控制器签名中声明但方法体未使用，对返回结果无影响
- type 传空白串时经非 String 空串转 null 解析器后与 int 比较，null 拆箱结果未静态确认
- xhy_company 与 xhy_member 联查 SQL 为动态 XML（if 标签），实际拼接条件依赖 includeNonMember/orgId 运行值
- PageHelper 分页上限与 total 计算依赖运行时配置

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user` | L267 if (type != 2) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L210` |
| `read` (SELECT) | `xhy_company` | L267 else !(type != 2) | `companyMapper.getCompanyMembers(shId,company,orgId,includeNonMember)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L274` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L209-225` |
| `read` (SELECT) | `xhy_member` | L267 else !(type != 2) | `companyMapper.getCompanyMembers(shId,company,orgId,includeNonMember)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L274` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L209-225` |
| `read` (SELECT) | `zp_organization_job` | L267 else !(type != 2) | `companyMapper.getCompanyMembers(shId,company,orgId,includeNonMember)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L274` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L209-225` |
| `read` (SELECT) | `xhy_member_user` | L207 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L207 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L207 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L207 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L207 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L207 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#findMemberUsers(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L253-L274`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#searchUserWithJobName(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L204-L211`（条件：`L267 if (type != 2)`）
- `[L1 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getCompanyMembers(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L59-L62`（条件：`L267 else !(type != 2)`）
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#searchUser(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L194-L211`（条件：`L267 if (type != 2)`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#setMemberInfos(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L633-L637`（条件：`L207 if (!users.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getCompanyMembers(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L64-L67`（条件：`L267 else !(type != 2)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L93-L123`（条件：`L207 if (!users.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getCompanyMembers(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L271-L275`（条件：`L267 else !(type != 2)`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L141`（条件：`L207 if (!users.isEmpty())`）
- `[L4 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L40-L52`（条件：`L207 if (!users.isEmpty())`）
- `[L4 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L207 if (!users.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139`（条件：`L207 if (!users.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L207 if (!users.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`（条件：`L207 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L207 if (!users.isEmpty())`）

# `GET /admin/partyMember/list` — 党组成员列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `005d8cf2eccb8e9e` |
| 声明路径模板 | `/admin/partyMember/list` |
| 解析后路径 | `/admin/partyMember/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPartyMemberController#list(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPartyMemberController.java#L31-L36` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
    },
    "data": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "integer",
              "null"
            ]
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "userId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "thumbImg": {
            "type": [
              "string",
              "null"
            ]
          },
          "partyJob": {
            "type": [
              "string",
              "null"
            ],
            "description": "党内职务"
          },
          "briefIntroduction": {
            "type": [
              "string",
              "null"
            ],
            "description": "简介"
          },
          "deleted": {
            "type": [
              "boolean",
              "null"
            ]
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
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "username": {
            "type": [
              "string",
              "null"
            ]
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.db.entity.ZpPartyMember"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：党组成员列表查询接口，管理端鉴权（Bearer 令牌 + /admin 主体类型；开发环境内网直连免登并按 shId 注入租户）。按当前租户 shId、deleted=0 查询 zp_party_member 并按 sort_order 排序，再批量查 xhy_member_user、xhy_member、xhy_member_offer、zp_chamber_branch、zp_job 回填 username/companyName/jobName；只读，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 构造 shId、deleted=0 条件与 sort_order 排序、指定返回列，调用 partyMemberMapper.selectByExample(example) 查询成员列表 | zp_party_member | 返回 ZpPartyMember 列表（可能为空） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L43-L47` |
| 2 | 仅在 L48 if (members.isEmpty()) 成立时触发 | 列表为空时直接返回 Collections.emptyList()，不再补全用户信息 | HTTP 响应 | HTTP 200、业务码 0，data 为空数组 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L48-L50` |
| 3 | 仅在成员列表非空时触发 | 提取 userIds 后调用 memberUserService.getByIdsWithMemberInfo(userIds)，底层 userMapper.selectByExample 按 id 分批 IN 查询用户 | xhy_user | 返回 userId 到 XhyUser 的映射 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L51-L52`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L63-L68` |
| 4 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 装配会员信息：memberUserMapper.getMemberInfoByUserIds 查 xhy_member_user 与 xhy_member，memberQueryService.getByUserIds 再查 xhy_member | xhy_member_user, xhy_member | 得到每个用户关联的会员列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L140`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-L239` |
| 5 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 查询有效任职：memberOfferMapper.selectByExample 按 userId IN、offerStatus=1、deleted=0 查 xhy_member_offer | xhy_member_offer | 得到用户的任职列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L48-L51` |
| 6 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 补全任职 jobName：chamberBranchService.getByIds 查 zp_chamber_branch、memberJobQueryService.getByIds 查 zp_job，拼接分支名与职务 | zp_chamber_branch, zp_job | memberOffer.jobName 被填充为分支名+职务 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L39-L45`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L330-L333` |
| 7 | 无条件（前置校验通过后执行） | 按 userId 回填 companyName、username（缺失时用空 UserBo），控制器返回 ResponseUtil.ok(list) | HTTP 响应 | HTTP 200、业务码 0，data 为成员列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L53-L58`, `xhy-api/src/main/java/com/shy/admin/controller/AdminPartyMemberController.java#L34-L35` |

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（未登录或租户缺失） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 当前协会无党组成员（L48 分支） → 返回 HTTP 200、业务码 0，data 为空数组（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L48-L50`）
- 成员关联用户在 xhy_user 中查不到 → 使用空 UserBo 兜底，companyName/username 为空，其余列表字段照常返回（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L53-L57`）

### 5.4 静态不可判定 / 待核实项

- shId 为 null 时条件为 shId 等于 null，切片未说明是否会返回全量成员。
- BatchExecutor 的分批大小与超长 IN 处理由组件内部决定，未展开。
- tablesRead 中 xhy_member 同时来自 memberUserMapper 关联查询与 memberMapper.selectByExample，具体 SQL 以 XML 为准。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_party_member` | 无条件 | `partyMemberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L47` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPartyMemberController#list(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPartyMemberController.java#L31-L36`
- `[L1 service]` `com.shy.db.service.impl.PartyMemberServiceImpl#getList(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L41-L59`
- `[L2 service]` `com.shy.db.service.impl.PartyMemberServiceImpl#toUserBoMap(java.util.Map)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L166-L173`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142`
- `[L3 service]` `com.shy.db.service.impl.PartyMemberServiceImpl#toUserBo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/PartyMemberServiceImpl.java#L157-L164`
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L93-L123`（条件：`L55 if (!users.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L141`（条件：`L55 if (!users.isEmpty())`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L40-L52`（条件：`L55 if (!users.isEmpty())`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`（条件：`L55 if (!users.isEmpty())`）
- `[L7 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L55 if (!users.isEmpty())`）

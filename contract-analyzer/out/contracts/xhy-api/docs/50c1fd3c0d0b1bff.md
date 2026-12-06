# `GET /admin/memberShip/exportRecordList` — 导出会员缴费信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `50c1fd3c0d0b1bff` |
| 声明路径模板 | `/admin/memberShip/exportRecordList` |
| 解析后路径 | `/admin/memberShip/exportRecordList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberShipController#exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.Integer,java.util.Date,java.lang.String,java.util.List)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L65-L79` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：53） |

> Javadoc: 导出会员缴费信息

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
| `query` | `branchId` | `java.lang.Integer` | 否 | - |  |
| `query` | `dateType` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `memberType` | `java.lang.Integer` | 否 | - |  |
| `query` | `startYear` | `java.lang.Integer` | 否 | - |  |
| `query` | `endYear` | `java.lang.Integer` | 否 | - |  |
| `query` | `startTime` | `java.util.Date` | 否 | - |  |
| `query` | `jobId` | `java.lang.Integer` | 否 | - |  |
| `query` | `endTime` | `java.util.Date` | 否 | - |  |
| `query` | `sort` | `java.lang.String` | 是 | - |  |
| `query` | `tagIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_tag_subject` | L343 if (CollUtil.isNotEmpty(tagIds)) | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L308` |
| `read` (SELECT) | `zp_chamber_branch` | L353 if (branchId != null) | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L398` |
| `read` (SELECT) | `xhy_membership_payment` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `xhy_member` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `xhy_user` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `zp_job` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `xhy_company` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `zp_chamber_branch` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `zp_pay_notify` | L361 if (dateType == 1) | `membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164` |
| `read` (SELECT) | `xhy_membership_payment` | L245 if (needSumFee) | `membershipPaymentMapper.getMemberShipPaymentSumByShId(shId,startTime,endTime,branchId,memberType,jobId,regionCode,isCommittee,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L246` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L286-322` |
| `read` (SELECT) | `xhy_member` | L245 if (needSumFee) | `membershipPaymentMapper.getMemberShipPaymentSumByShId(shId,startTime,endTime,branchId,memberType,jobId,regionCode,isCommittee,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L246` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L286-322` |
| `read` (SELECT) | `xhy_membership_payment` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `xhy_member` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `xhy_user` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `zp_job` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `xhy_company` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `zp_chamber_branch` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `zp_pay_notify` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243` |
| `read` (SELECT) | `xhy_membership_payment` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemFeeSumByPayYear(shId,startYearParam,endYearParam,branchId,memberType,jobId,regionCode,isCommittee,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L226` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L245-280` |
| `read` (SELECT) | `xhy_member` | L361 else !(dateType == 1) | `membershipPaymentMapper.getMemFeeSumByPayYear(shId,startYearParam,endYearParam,branchId,memberType,jobId,regionCode,isCommittee,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L226` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L245-280` |
| `read` (SELECT) | `zp_role` | 无条件 | `roleMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L197` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `zp_invoice_record` | 无条件 | `invoiceRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L100` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (list == null \|\| list.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L369` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L399 if (exportList.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L400` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L214 if (startYear == null \|\| endYear == null \|\| startYear > endYear \|\| startYear < 1900 \|\| endYear > 2100) | `new ValidateException("年份不正确")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L215` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberShipController#exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.Integer,java.util.Date,java.lang.String,java.util.List)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L65-L79`
- `[L1 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L332-L406`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L237-L240`
- `[L2 service]` `com.shy.db.service.impl.TagServiceImpl#getSubjectIdsByTagIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309`（条件：`L343 if (CollUtil.isNotEmpty(tagIds))`）
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getBranchIdNeed2Null(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L305-L323`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getIsCommittee(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-L400`（条件：`L353 if (branchId != null)`）
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#checkMemberFeeYearRange(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L210-L217`（条件：`L357 if (dateType != 1)`）
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#getMemberShipPayList(java.lang.Integer,java.lang.String,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String,boolean,java.lang.Integer,java.lang.Integer,java.lang.String,java.util.List,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L232-L250`（条件：`L361 if (dateType == 1)`）
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#getMemberShipPayListByPayYear(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.util.List,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L219-L230`（条件：`L361 else !(dateType == 1)`）
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#setMemberModel(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L252-L288`
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#setCommitteeInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L290-L330`
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#setInvoiceInfo(java.lang.Integer,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L408-L434`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251`
- `[L3 service]` `com.shy.db.service.impl.RoleServiceImpl#getByRoleCodes(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L187-L198`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getOfferByLinkIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1124-L1127`
- `[L3 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907`
- `[L3 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#getOrdersByPayIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L436-L441`
- `[L3 service]` `com.shy.db.service.impl.InvoiceReadSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceReadSpiImpl.java#L22-L32`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`

# `GET /admin/signUp/requestList` — 报名审核列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8ace48ac53dbaafa` |
| 声明路径模板 | `/admin/signUp/requestList` |
| 解析后路径 | `/admin/signUp/requestList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#requestList(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L201-L218` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：44） |

> Javadoc: 报名审核列表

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
| `query` | `suId` | `java.lang.Long` | 否 | - |  |
| `query` | `keyType` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `feeId` | `java.lang.Long` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端报名审核列表接口（GET），需管理员 Bearer 令牌并经 @RequestShId 注入当前协会；支持按报名事项 suId、类型 type、审核状态 auditStatus、票种 feeId 及 keyword（被报名对象/提交人）筛选，分页执行动态 SQL 主查询后批量回填报名人姓名、审核人、会员职务、分销码与票种费用，返回 list+total。全程只读，无写库、Feign、事务副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器即执行） | GET requestList 接收 suId、keyType 默认1、keyword、@RequestShId shId、auditStatus、type、feeId、page 默认1、size 默认10，调用 signUpRequestService.requestList(...) | AdminSignUpController#requestList | 进入查询服务；参数绑定错误由全局异常处理器返回业务码 445 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L213-L217` |
| 2 | 仅在 L171 if (CommonUtil.isNotBlank(keyword)) 且 L172 if(keyType == 2) 与 L438 if (StringUtils.isNotBlank(keyword)) 成立时触发 | payNotifyService.getUserIdsByCondition(keyword,shId,null) 经 userPoolSpi 按用户名/单位名查 xhy_user 得 userIds；结果为空直接返回空 map | xhy_user | 得到提交人 userIds 过滤条件；无命中时返回空 HashMap（无 list/total） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L171-L176`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L444` |
| 3 | 仅在 L177 if (keyType == 1) 成立时触发 | signUpUserQuerySupport.getRequestIdByCondition(keyword,shId,suId) 经 signUpUserMapper.getRequestIdByCondition 按关键字反查 xhy_sign_up_user 得 requestIds；为空直接返回空 map | xhy_sign_up_user | 得到 requestIds 过滤条件；无命中时返回空 HashMap | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L177-L182`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L82-L88` |
| 4 | 无条件（关键字预处理后执行） | PageHelper.startPage(page,size) 后执行 requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) 动态 SQL 主查询 | xhy_sign_up_request, xhy_sign_up_info, xhy_sign_request_fee | 得到当前页 ActivityFeeAuditingExportBo 列表（关联申请表、报名信息、用户、会员、支付通知等字段） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L184-L185`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| 5 | 仅在 L202 if(CollUtil.isNotEmpty(list)) 成立时触发 | setSignUpUsername 调 signUpUserQuerySupport.getByRequestIds 分批查询 xhy_sign_up_user，把每申请的报名人姓名以逗号拼接回填 signUpUsername | xhy_sign_up_user | 列表行回填报名人姓名；无报名人时保持空 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L58-L79` |
| 6 | 仅在存在有效审核人 ID（auditIds 非空）时触发 | fillAuditUserNames 汇总 auditUserId 调 MemberUserService.getByIds 批量查用户，回填 auditUserName（姓名(手机号) 或 -） | MemberUserService.getByIds, auditUserName | 列表行回填审核人展示名；查不到用户显示 - | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L216-L246` |
| 7 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | MemberUserService.disposeJobName(shId,list) 批量回填会员与职务信息，底层分批读取 xhy_member、xhy_member_user 等会员表 | xhy_member, xhy_member_user | 列表行回填会员与职务信息；无会员数据时跳过 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1444-L1447`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` |
| 8 | 无条件（列表主查询完成后执行） | setSignUpCodePro 调 getCodeByIds 读取 xhy_sign_up_code，并按 shareUser 批量查用户，回填 signByDisCode 与 channelSource（分销公司名或分享人姓名(手机)） | xhy_sign_up_code | 标记分销码报名来源；无码或无分享人时字段保持空 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L251-L281`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L972-L980` |
| 9 | 仅在 L311 if (!requestIds.isEmpty()) 成立时触发 | setFeeName 经 getRequestFeeByRequestIds 调 requestFeeMapper.getFeeListByRequestIds 读取 xhy_sign_request_fee/xhy_sign_up_fee，回填 feeName 与 totalFee | xhy_sign_request_fee, xhy_sign_up_fee | 回填票种名称与合计金额；无申请 ID 时跳过 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L309-L325`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L327-L330` |
| 10 | 无条件（列表装配完成后执行） | 用 PageInfo.of(list).getTotal() 组装 map{list,total}，控制器 ResponseUtil.ok(map) | list, total | HTTP 200、业务码 0，返回当前页列表与总数 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L195-L198`, `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L216-L217` |

### 5.3 边界条件与异常分支

- type/page/size 等查询参数类型转换或绑定失败 → HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- keyword 非空且 keyType==2 但未搜索到任何用户 → HTTP 200、业务码 0，直接返回空 HashMap（不含 list/total）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L172-L176`）
- keyword 非空且 keyType==1 但未反查到任何报名申请 → HTTP 200、业务码 0，直接返回空 HashMap（不含 list/total）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L177-L182`）
- keyword 非空但 keyType 既非 1 也非 2 → HTTP 200、业务码 0，不追加用户/申请过滤条件，继续按其他参数查询（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L171-L183`）
- 审核人用户不存在或已注销 → HTTP 200、业务码 0，auditUserName 回填 -（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L234-L244`）
- 筛选无匹配数据 → HTTP 200、业务码 0，list 为空数组、total=0（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L195-L198`）

### 5.4 静态不可判定 / 待核实项

- getActivityAuditing 的 XML 动态 SQL（foreach/if/trim）与 PageHelper 分页/count 细节未展开。
- disposeJobName、getMemberInfoByUserIds、getExpertMapByUserIds 源码被截断，会员/职务/专家表归属仅按 dbOps 推断。
- MemberUserService.getByIds 的 xhy_user 查询未列入 staticFacts.tablesRead，表归属按源码切片推断。
- keyword 搜索匹配的具体字段（姓名/单位名/手机）由 userPoolSpi 实现决定，相关源码被截断。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_request_fee` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_user` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_member` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152` |
| `read` (SELECT) | `xhy_sign_up_user` | L177 if (keyType == 1) | `signUpUserMapper.getRequestIdByCondition(keyword,shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L87` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1111-1120` |
| `read` (SELECT) | `xhy_sign_up_code` | 无条件 | `codeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L979` |
| `read` (SELECT) | `xhy_sign_request_fee` | L311 if (!requestIds.isEmpty()) | `requestFeeMapper.getFeeListByRequestIds(requestIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58` |
| `read` (SELECT) | `xhy_sign_up_fee` | L311 if (!requestIds.isEmpty()) | `requestFeeMapper.getFeeListByRequestIds(requestIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32` |
| `read` (SELECT) | `xhy_user` | L438 if (StringUtils.isNotBlank(keyword)) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L184` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#requestList(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L201-L218`
- `[L1 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#requestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L166-L199`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getUserIdsByCondition(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L454`（条件：`L172 if (keyType == 2)`）
- `[L2 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getRequestIdByCondition(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L82-L88`（条件：`L177 if (keyType == 1)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#setSignUpUsername(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#fillAuditUserNames(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L213-L246`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#disposeJobName(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1444-L1447`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#setSignUpCodePro(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L248-L281`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#setFeeName(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L309-L325`
- `[L3 service]` `com.shy.db.member.spi.UserPoolSpiImpl#getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L30-L34`（条件：`L438 if (StringUtils.isNotBlank(keyword))`）
- `[L3 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getByRequestIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L58-L79`（条件：`L202 if (CollUtil.isNotEmpty(list))`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#disposeJobName(java.lang.Integer,java.util.List,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1449-L1512`
- `[L3 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getCodeByIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L972-L980`
- `[L3 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestFeeByRequestIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L327-L330`（条件：`L311 if (!requestIds.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L172-L175`（条件：`L438 if (StringUtils.isNotBlank(keyword))`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142`
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78`
- `[L4 service]` `com.shy.db.service.CompanyQueryService#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28`
- `[L4 service]` `com.shy.db.service.impl.ExpertQueryServiceImpl#getExpertMapByUserIds(java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L25-L34`
- `[L4 other]` `com.shy.common.itfc.DisposeJobName#getUserId()` → `xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L8-L8`
- `[L4 other]` `com.shy.common.itfc.DisposeJobName#setMobile(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L20-L20`
- `[L4 other]` `com.shy.common.itfc.DisposeJobName#setIdCard(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L22-L23`

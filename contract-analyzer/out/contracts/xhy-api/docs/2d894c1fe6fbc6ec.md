# `GET /admin/process/getMyCc` — 抄送给我的

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2d894c1fe6fbc6ec` |
| 声明路径模板 | `/admin/process/getMyCc` |
| 解析后路径 | `/admin/process/getMyCc` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminProcessController#getMyCc(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L99-L106` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：39） |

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
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `limit` | `java.lang.Integer` | 否 | `10` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/process/getMyCc 分页查询“抄送给我的”流程列表，管理端登录主体鉴权；page 默认 1、limit 默认 10，shId/userId 取自登录上下文。服务层 PageHelper 分页后调用 processMapper.getMyCc 查 xhy_process，再补全当前操作人、最新审核日志、申请人资料与各流程类型显示标题（OA 查 xhy_oa_apply/xhy_oa_template，项目申报经 metadata provider 远程调用 xhy-declare 的 DeclareClient.getApplySubject），返回 list 与 count。仅读库，无写库副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入后执行） | 绑定 @RequestParam(defaultValue="1") page 与 (defaultValue="10") limit，注入 @RequestShId shId、@RequestUser userId 后转调 processService.getMyCc | page, limit, shId | 参数类型错误返回 445，上下文注入失败返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L99-L105`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(page, limit) 后调用 processMapper.getMyCc(shId,userId,processIds) 查 xhy_process；该入口 applySubject 为 null 故 processIds 不预过滤，SQL 含 foreach/if 动态标签 | xhy_process | 得到当前页 ProcessToDoVo 抄送列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L274-L275`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L229-L245` |
| 3 | 仅在抄送列表非空（processIds 非空）时触发 | processOperateUserService.getCurOperateUserInfo 解析当前待办人，内部 processLogMapper.findNodeLogs(shId,processIds) 读取 xhy_process_log 及关联 xhy_process_node | xhy_process_log, xhy_process_node | 得到每条流程的当前操作人信息 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L327-L329`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L120` |
| 4 | 仅在 L331 if (CollUtil.isNotEmpty(processList)) 成立时触发 | processLogService.listLatestLogsByProcessIds → processLogMapper.selectByExample(example) 查询 xhy_process_log（shId、deleted=false、processId in、createTime desc），按 processId 取首条 | xhy_process_log | 得到每条流程最新日志，用于回填驳回备注 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L331-L334`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523` |
| 5 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | memberUserSpi.getByIds → getByIdsWithMemberInfo（memberUserMapper.getMemberInfoByUserIds 查 xhy_member_user/xhy_member），并联动查询 xhy_member_offer、xhy_member、zp_chamber_branch、zp_job 补全申请人资料 | xhy_member_user, xhy_member | 得到申请人用户名、单位、手机与岗位名称 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L55`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` |
| 6 | 仅在 L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) 成立时触发 | OA_APPLY 类型调用 oaApplyService.getTodoListMeta 取申请标题与模板标题，内部查询 xhy_oa_apply 与 xhy_oa_template | xhy_oa_apply, xhy_oa_template | 得到 OA 申请标题与流程模板名 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L353-L357`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436` |
| 7 | 仅在 L360 if (provider != null) 成立时触发 | 其它类型按 processType 从 ProcessMetadataRegistry 取 provider 调 getApplySubject：项目申报经 DeclareClient.getApplySubject 远程调用，积分申请经 pointApplyMapper.selectByExample 查 xhy_point_apply | DeclareClient.getApplySubject, xhy_point_apply | 得到各类型显示标题映射；远程或查询失败时该类型标题缺失 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L359-L365`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L36-L39` |
| 8 | 无条件（前置校验通过后执行） | 回填申请人信息、申请标题、驳回备注（最新日志 operateStatus 为 -1/-2 时取 remark）与 processUserBo，组装 {list, count} 返回 | ProcessToDoVo | HTTP 200，业务码 0，data 为 {list,count} | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L368-L385`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L278-L281` |

### 5.2 副作用汇总

- **outbound_feign** `DeclareClient.getApplySubject (/admin/declaration/server/getApplySubject)`：项目申报等跨服务类型取列表显示标题时远程调用 xhy-declare；受 L360 if (provider != null) 控制，分批大小由 BatchExecutor/CROSS_SERVICE_BATCH_SIZE 决定（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38`）

### 5.3 边界条件与异常分支

- page / limit 参数类型转换或绑定失败 → HTTP 200，业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId / @RequestUser 上下文注入缺失或未登录 → HTTP 200，业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 该用户无抄送流程（processMapper.getMyCc 返回空列表） → 正常返回 {list: [], count: 0}，不抛异常（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L278-L281`）

### 5.4 静态不可判定 / 待核实项

- 本入口 applySubject 固定为 null，filterMemberCandidates 的 3 个 447 校验（候选过多/取标题失败/命中过多）实际不可达。
- ProcessOperateUserServiceImpl.getCurOperateUserInfo 源码被截断，待办人解析策略与操作人解析器注册表未完全展开。
- 各 metadata provider 的 getApplySubject 下层数据来源被截断，标题组成字段未完全确认。
- memberUserSpi 跨模块查询的下层 SQL 细节未展开，仅按静态事实列出涉及表。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process` | L266 if (CommonUtil.isNotBlank(applySubject)) | `processMapper.findMemberCcCandidates(shId,userId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L269` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L305-315` |
| `read` (SELECT) | `xhy_process_cc` | L266 if (CommonUtil.isNotBlank(applySubject)) | `processMapper.findMemberCcCandidates(shId,userId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L269` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L305-315` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.getMyCc(shId,userId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L275` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L229-245` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_log` | L331 if (CollUtil.isNotEmpty(processList)) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |
| `read` (SELECT) | `xhy_oa_apply` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `applyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436` |
| `read` (SELECT) | `xhy_oa_template` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `templateMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518` |
| `read` (SELECT) | `xhy_point_apply` | L360 if (provider != null) | `pointApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getApplySubject` | `MATCHED` | L360 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | `new ValidateException(MSG_VISIBLE_TOO_LARGE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L266 if (CommonUtil.isNotBlank(applySubject)) | `new ValidateException(MSG_SEARCH_UNAVAILABLE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L429 if (hits.size() > MAX_TITLE_HITS) | `new ValidateException(MSG_HITS_TOO_MANY)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminProcessController#getMyCc(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L99-L106`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L330-L333`
- `[L2 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L258-L261`
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L263-L282`
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435`（条件：`L266 if (CommonUtil.isNotBlank(applySubject))`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#emptyListResult()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L475-L480`（条件：`L270 if (processIds.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#setInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385`
- `[L5 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#normalizeKeyword(java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473`（条件：`L266 if (CommonUtil.isNotBlank(applySubject))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461`（条件：`L266 if (CommonUtil.isNotBlank(applySubject))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#getCurOperateUserInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193`
- `[L5 service]` `com.shy.db.service.impl.ProcessLogServiceImpl#listLatestLogsByProcessIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523`（条件：`L331 if (CollUtil.isNotEmpty(processList))`）
- `[L5 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64`
- `[L5 service]` `com.shy.db.service.impl.OaApplyServiceImpl#getTodoListMeta(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L382-L419`（条件：`L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))`）
- `[L5 component]` `com.shy.db.process.pipeline.meta.ProcessMetadataRegistry#get(int)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52`
- `[L5 component]` `com.shy.db.process.metadata.PointApplyMetadataProvider#getApplySubject(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L34-L37`（条件：`L360 if (provider != null)`）
- `[L5 component]` `com.shy.db.process.metadata.ProjectDeclareMetadataProvider#getApplySubject(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L36-L39`（条件：`L360 if (provider != null)`）
- `[L6 component]` `com.shy.db.service.support.ProcessInstanceSupport#findByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L96-L104`
- `[L6 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateIdsAndNodeType(java.lang.Integer,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1421-L1430`
- `[L6 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223`
- `[L6 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#resolveBatch(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L78-L111`
- `[L6 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411`（条件：`L153 if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId()...)`）
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59`
- `[L6 service]` `com.shy.db.service.impl.OaApplyServiceImpl#getByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L429-L437`（条件：`L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))`）
- `[L6 service]` `com.shy.db.service.impl.OaApplyServiceImpl#getTemplateByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L509-L519`（条件：`L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))`）

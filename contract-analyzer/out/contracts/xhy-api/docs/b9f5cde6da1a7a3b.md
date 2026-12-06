# `GET /minaAdmin/cert/auditList` — 证书审核列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b9f5cde6da1a7a3b` |
| 声明路径模板 | `/minaAdmin/cert/auditList` |
| 解析后路径 | `/minaAdmin/cert/auditList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaCertController#auditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCertController.java#L35-L41` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `query` | `certType` | `java.lang.Integer` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `searchText` | `java.lang.String` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：minaAdmin 管理端证书审核列表查询，需 admin 主体 Bearer 鉴权、请求签名与 @RequestShId 租户注入，page/size 默认 1/10。服务层用 PageHelper 分页后调用 memberCertMapper.getAuditList 做多表关联查询（xhy_member_cert_change、zp_member_cert、zp_cert、xhy_user、xhy_company、xhy_process），再按 processIds 批量查询流程实例、节点与日志组装当前操作人信息；全程只读，无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 auditList 注入 shId，接收 certType/page/size/auditStatus/searchText，调用 certService.getAuditList(shId, certType, page, size, auditStatus, searchText)。 | MinaCertController#auditList, CertService.getAuditList | 进入 MemberCertQueryServiceImpl.getAuditList 处理。 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCertController.java#L35-L41`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L571-L574` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(page, size) 设置分页参数（默认 page=1、size=10）。 | PageHelper.startPage | 后续查询按分页参数返回当前页数据。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L383` |
| 3 | 无条件（前置校验通过后执行） | memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) 读取审核列表，SQL 关联 xhy_member_cert_change、zp_member_cert、zp_cert、xhy_user、xhy_company、xhy_process。 | ZpMemberCertMapper.getAuditList, xhy_member_cert_change, zp_member_cert | 得到 AuditVo 审核列表。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384`, `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| 4 | 无条件（前置校验通过后执行） | 从审核列表提取非空 processId 集合 processIds，为批量查询流程操作人做准备。 | AuditVo.getProcessId | 得到 processIds 列表（可能为空）。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L386` |
| 5 | 仅在 L388 if (CollUtil.isNotEmpty(processIds)) 成立时触发 | processApplicationService.getCurOperateUserInfoBatch 按 processIds 批量查询流程；ProcessInstanceSupport.findByIds 以 shId、deleted=false、id in 读 xhy_process。 | ProcessApplicationService.getCurOperateUserInfoBatch, ProcessInstanceSupport.findByIds, xhy_process | 得到当前协会下未删除的流程实例列表。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L99-L103` |
| 6 | 仅在 L388 if (CollUtil.isNotEmpty(processIds)) 成立时触发 | processTemplateService.findNodesByTemplateIdsAndNodeType 读 xhy_process_node 当前节点；processLogMapper.findNodeLogs 读 xhy_process_log 及关联 xhy_process、xhy_process_node 日志。 | xhy_process_node, xhy_process_log, ProcessLogMapper.findNodeLogs | 得到节点映射与按流程分组的日志列表。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1421-L1429`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` |
| 7 | 无条件（前置校验通过后执行） | 遍历列表：auditUser 为空或 0 时清空 auditTime；processId 非空时回填 processUserBo（候选/已处理人、节点时间窗、canAudit 等）。 | AuditVo, ProcessUserBo | 列表项补齐流程操作人与审批状态展示字段。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L392-L400` |
| 8 | 无条件（前置校验通过后执行） | 组装返回 map：total 取 PageInfo.of(auditList).getTotal()，list 为 auditList，经 ResponseUtil.ok 返回。 | ResponseUtil.ok, PageInfo | HTTP 200、业务码 0、data.total 与 data.list。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L402-L406` |

### 5.3 边界条件与异常分支

- 分页或筛选参数类型不合法（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 租户上下文注入缺失（@RequestShId 解析失败） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- getAuditList 的动态 SQL 条件按 certType/auditStatus/searchText 组装（xml L80-114 含 if 标签），具体拼接逻辑未展开。
- 流程操作人解析策略（用户组/部门/机构管理员等）在 OperateUserResolverRegistry 实现内部，切片未展开各类型细节。
- 分页 total 依赖 PageHelper 实际执行结果，列表为空时流程信息查询被整段跳过（processIds 为空）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_cert_change` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `xhy_process` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `zp_cert` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberCertMapper.getAuditList(shId,certType,auditStatus,searchText)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114` |
| `read` (SELECT) | `xhy_process_log` | L388 if (CollUtil.isNotEmpty(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L388 if (CollUtil.isNotEmpty(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | L388 if (CollUtil.isNotEmpty(processIds)) | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L388 if (CollUtil.isNotEmpty(processIds)) | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | L388 if (CollUtil.isNotEmpty(processIds)) | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaCertController#auditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCertController.java#L35-L41`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getAuditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L571-L574`
- `[L2 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#getAuditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L381-L407`
- `[L3 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfoBatch(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L4 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#getCurOperateUserInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L5 component]` `com.shy.db.service.support.ProcessInstanceSupport#findByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L96-L104`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateIdsAndNodeType(java.lang.Integer,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1421-L1430`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L5 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#resolveBatch(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L78-L111`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411`（条件：`L153 if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId()...)`）
- `[L6 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#warnUnknownType(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L146-L149`（条件：`L98 if (resolver == null)`）
- `[L6 other]` `com.shy.db.process.operator.OperateUserResolved#empty()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolved.java#L27-L30`（条件：`L98 if (resolver == null)`）
- `[L6 component]` `com.shy.db.process.operator.resolver.ApplyUserResolver#resolveBatch(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L53-L77`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L7 other]` `com.shy.db.process.operator.OperateUserContext#resolveApplyUserId()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserContext.java#L46-L54`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L7 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）
- `[L8 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`（条件：`L388 if (CollUtil.isNotEmpty(processIds))`）

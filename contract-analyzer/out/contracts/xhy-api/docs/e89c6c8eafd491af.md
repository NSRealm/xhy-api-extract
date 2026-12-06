# `POST /mina/wx/changeApply/changeCompanyName` — 单位名称变更申请

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e89c6c8eafd491af` |
| 声明路径模板 | `/${minaCp.name}/wx/changeApply/changeCompanyName` |
| 解析后路径 | `/mina/wx/changeApply/changeCompanyName` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxChangeApplyController#changeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxChangeApplyController.java#L44-L55` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：91） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `memberId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `newCompanyName` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `attachUrl` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `applyUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（15 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端发起单位名称变更申请：POST /mina/wx/changeApply/changeCompanyName，参数 shId、memberId、newCompanyName、attachUrl，@RequestUser 注入申请人，@Idempotent 防重并受 /mina/** 匿名准入与租户/签名鉴权约束。校验单位负责人/联系人身份、重复申请与单位存在性后插入 xhy_change_apply，按会员变更流程模板创建 xhy_process、写 xhy_process_log 并推进节点，最后回写 processId，成功返回业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后先执行参数校验） | checkCompanyMemberApply 首段校验：memberId == 0 直接抛异常；memberService.getMemberById(memberId) 加载会员，member 为 null 抛异常 | memberId | memberId 为 0 抛业务码 447「请先加入会员」；会员缺失抛 447「未找到会员信息」 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L240-L249`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917` |
| 2 | 仅在 L250 if (!Objects.equals(member.getUserId(),applyUserId)) 成立时触发 | memberUserService.getMemberUserByUserIdAndMemberId(memberId,applyUserId) → memberUserMapper.selectByExampleLimitOne(example) 读取 xhy_member_user，校验申请人为该单位负责人/联系人 | xhy_member_user | contactUser 为 null 抛业务码 447「只有该单位的负责人或者联系人才能申请！」；else !(...) 分支不读该表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L250-L255`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L608` |
| 3 | 无条件（身份校验通过后执行） | findByMemberId 调用 changeApplyMapper.selectByExampleLimitOne(example) 读取 xhy_change_apply（shId、memberId、changeType=DELEGATE_PERSON、auditStatus=0、deleted=0）查重 | xhy_change_apply | 已存在审核中的变更申请时抛业务码 447「已存在变更申请,请不要重复提交」 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L297-L303`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L260` |
| 4 | 无条件（前置校验通过后执行） | MemberCompanyService.getCompanyByMemberId(memberId) 先取会员 companyId，再 companyMapper.selectByPrimaryKey(companyId) 读取 xhy_company（withContent=false，不加载单位详情内容与评分） | xhy_company | company 为 null 时抛业务码 447「单位会员不存在！」 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428` |
| 5 | 无条件（前置校验通过后执行） | 组装 afterInfo（CHANGE_COMPANY_NAME=newCompanyName）后 addChangeApply → changeApplyMapper.insertSelective(changeApply) 插入 xhy_change_apply（changeType=COMPANY_NAME） | xhy_change_apply | 返回带自增 id 的变更申请记录，供流程关联 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L821-L837` |
| 6 | 无条件（前置校验通过后执行） | pushProcess 调用 processTemplateService.getProcessConfig(shId) → processConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_process_config，取 memberChangeApply 模板 id 并由 AssertUtils.error 校验 | xhy_global_process_config | templateId 为空或 0 时抛业务码 447「秘书处未设置会员变更申请流程，无法进行提交！」 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L271-L295`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |
| 7 | 无条件（前置校验通过后执行） | applicationService.start 的 prepareStart 调用 findNodesByTemplateIdAndNodeType → processNodeMapper.selectByExampleLimitOne(example) 读取 xhy_process_node 的 START 开始节点 | xhy_process_node | 开始节点缺失时抛业务码 447「没有找到开始节点，请联系秘书处检查流程配置！」 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L614-L632`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| 8 | 无条件（前置校验通过后执行） | addProcess → processMapper.insertSelective(process) 插入 xhy_process（审核中），genProcessLog → processLogMapper.insertSelective(processLog) 写 xhy_process_log 启动日志；随后 pipelineEngine.execute 推进流程 | xhy_process, xhy_process_log | 流程实例与启动日志落库，进入节点流转（后续步骤按分支触发） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| 9 | 仅在 L73 if (expectedNodeId == null) 成立时触发 | transitProcess 中 processMapper.updateByPrimaryKeySelective(process) 按主键更新 xhy_process 的 nodeId、processStatus、operateUser 等字段 | xhy_process | 按主键落库成功并继续流程执行 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| 10 | 仅在 L64 if (result.isWait()) 成立时触发 | transitProcess 中 processMapper.updateByExampleSelective(update,example) 按 id、shId、nodeId=expectedNodeId、审核中、deleted 条件更新 xhy_process | xhy_process | 更新 0 行视为并发冲突，抛业务码 447「流程已被他人处理，请刷新后重试！」 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| 11 | 无条件（前置校验通过后执行） | applicationService.start 返回后 changeApplyMapper.updateByPrimaryKeySelective(updateApply) 将 processId 回写 xhy_change_apply，控制器返回 ResponseUtil.ok() | xhy_change_apply | 返回 HTTP 200、业务码 0，单位名称变更申请进入审批流程 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L294`, `xhy-api/src/main/java/com/shy/wx/controller/WxChangeApplyController.java#L44-L55` |

### 5.2 副作用汇总

- **db_write** `xhy_change_apply`：changeApplyMapper.insertSelective(changeApply) 新增单位名称变更申请；changeApplyMapper.updateByPrimaryKeySelective(updateApply) 回写流程 id（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L835`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L294`）
- **db_write** `xhy_process`：processMapper.insertSelective(process) 创建流程实例；transitProcess 中 processMapper.updateByPrimaryKeySelective(process)（仅在 L73 if (expectedNodeId == null) 成立时）与 processMapper.updateByExampleSelective(update,example)（仅在 L64 if (result.isWait()) 成立时）推进节点（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog) 写流程启动与节点审批日志（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **transaction** `ChangeApplyServiceImpl.applyChangeCompanyName / ProcessApplicationService.start / ProcessPipelineEngine.execute`：@Transactional(rollbackFor=Exception.class) 覆盖申请写入、流程创建、日志与节点推进，任一失败整笔回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L421`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`）
- **event** `ProcessNodeEnteredEvent / ProcessNodeLeftEvent / ProcessApprovedEvent / ProcessRejectedEvent`：eventPublisher.publishEvent 发布节点进入/离开与审批结果事件，受节点类型与阶段分支条件控制（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId/memberId/newCompanyName → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- 请求参数类型不匹配（如 memberId 非整数） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- memberId 为 0（未加入会员） → 返回 HTTP 200、业务码 447，提示「请先加入会员」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L242`）
- 按 memberId 未找到会员记录 → 返回 HTTP 200、业务码 447，提示「未找到会员信息」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L248`）
- 申请人既不是该单位负责人也不是联系人（L250 分支 contactUser 为空） → 返回 HTTP 200、业务码 447，提示「只有该单位的负责人或者联系人才能申请！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L253`）
- 该会员已存在审核中的单位名称变更申请 → 返回 HTTP 200、业务码 447，提示「已存在变更申请,请不要重复提交」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L260`）
- 按会员 companyId 查不到单位记录 → 返回 HTTP 200、业务码 447，提示「单位会员不存在！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428`）
- 秘书处未配置会员变更流程模板或流程开始节点缺失 → 返回 HTTP 200、业务码 447，提示流程模板未设置或开始节点未找到（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L284`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621`）

### 5.4 静态不可判定 / 待核实项

- ProcessPipelineEngine.execute 与 genProcessLog 切片被截断，流程推进与启动日志细节未完全静态确认。
- 单位名称变更审批通过后的落地更新逻辑在闭包外，未静态确认。
- getCompanyByMemberId 依赖 memberQueryService.getByIds（切片截断），内部查询口径未确认。
- 流程引擎节点处理按 branch 条件读取 xhy_oa_apply、xhy_admin 等表，未逐条建步。
- 查重固定使用 DELEGATE_PERSON 类型与单位名称变更是否匹配无法静态判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_change_apply` | 无条件 | `changeApplyMapper.insertSelective(changeApply)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L835` |
| `read` (SELECT) | `xhy_member_user` | L250 if (!Objects.equals(member.getUserId(),applyUserId)) | `memberUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L608` |
| `read` (SELECT) | `xhy_change_apply` | 无条件 | `changeApplyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L302` |
| `write` (DML) | `xhy_change_apply` | 无条件 | `changeApplyMapper.updateByPrimaryKeySelective(updateApply)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L294` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_company_content` | 无条件 | `companyContentMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80` |
| `read` (SELECT) | `zp_honesty_wx_evaluate` | 无条件 | `companyMapper.getAverage(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63` |
| `read` (SELECT) | `xhy_global_process_config` | 无条件 | `processConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |
| `write` (DML) | `xhy_process` | 无条件 | `processMapper.insertSelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| `read` (SELECT) | `zp_member_industry` | 无条件 | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `write` (DML) | `xhy_process_log` | 无条件 | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `write` (DML) | `xhy_process` | L73 if (expectedNodeId == null) | `processMapper.updateByPrimaryKeySelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75` |
| `write` (DML) | `xhy_process` | L64 if (result.isWait()) | `processMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_company` | 无条件 | `processLogMapper.findByProcessId(shId,processId,userId,null)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84` |
| `read` (SELECT) | `xhy_oa_apply` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `oaApplyMapper.selectByPrimaryKey(process.getSubjectId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `read` (SELECT) | `xhy_process_log` | L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117` |
| `read` (SELECT) | `xhy_member_offer` | L160 if (isOffer) | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_admin_user_role` | L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L427 if (company == null) | `new ValidateException("单位会员不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L241 if (memberId == 0) | `new ValidateException("请先加入会员")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L242` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L247 if (member == null) | `new ValidateException("未找到会员信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L248` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L252 if (contactUser == null) | `new ValidateException("只有该单位的负责人或者联系人才能申请！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L253` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L259 if (changeApply != null) | `new ValidateException("已存在变更申请,请不要重复提交")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L260` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(templateId == null \|\| templateId == 0,errMsg)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L284` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | `new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L76 if (type == null) | `new ValidateException("未知的节点类型: " + nodeTypeCode)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L80 if (handler == null) | `new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (depth++ > MAX_TRANSIT_DEPTH) | `new ValidateException("一次性节点跳过链过深，可能存在环形引用！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L77 if (operatorUserIds.isEmpty()) | `new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType()))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | `new ValidateException("流程已被他人处理，请刷新后重试！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L421`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/91 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxChangeApplyController#changeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxChangeApplyController.java#L44-L55`
- `[L1 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#applyChangeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L420-L439`
- `[L2 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#checkCompanyMemberApply(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L237-L262`
- `[L2 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getCompanyByMemberId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L158-L161`
- `[L2 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#addChangeApply(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L821-L837`
- `[L2 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#pushProcess(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L264-L269`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberUserByUserIdAndMemberId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L601-L609`（条件：`L250 if (!Objects.equals(member.getUserId(),applyUserId))`）
- `[L3 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#findByMemberId(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L297-L303`
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getCompanyByMemberId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L473-L480`
- `[L3 service]` `com.shy.db.service.impl.ChangeApplyServiceImpl#pushProcess(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L271-L295`
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L71-L88`
- `[L4 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getProcessConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#start(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417`
- `[L5 component]` `com.shy.db.service.support.CompanyPoolFormSupport#enrichCompanyDetail(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L57-L67`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#prepareStart(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L614-L632`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation#getProcess()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L670-L672`
- `[L5 other]` `com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation#getStartNode()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L674-L676`
- `[L5 component]` `com.shy.db.service.support.ProcessInstanceSupport#addProcess(com.shy.db.entity.XhyProcess)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L36-L46`
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#genProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcessNode,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L346-L363`
- `[L5 component]` `com.shy.db.process.pipeline.ProcessPipelineEngine#execute(com.shy.db.process.pipeline.ProcessContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44-L95`
- `[L6 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getMapByShIdAndCompany(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L125-L130`
- `[L6 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateIdAndNodeType(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1413-L1419`

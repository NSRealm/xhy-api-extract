# `GET /minaAdmin/process/getMyTodoNew` — 我的待办列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6c8aeabcea4988e4` |
| 声明路径模板 | `/minaAdmin/process/getMyTodoNew` |
| 解析后路径 | `/minaAdmin/process/getMyTodoNew` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminProcessController#getMyTodo(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L56-L80` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：62） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `limit` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `processType` | `java.lang.Integer` | 否 | - |  |
| `query` | `applyUserCompany` | `java.lang.String` | 否 | - |  |
| `query` | `applySubject` | `java.lang.String` | 否 | - |  |
| `query` | `remark` | `java.lang.String` | 否 | - |  |
| `query` | `applyUserName` | `java.lang.String` | 否 | - |  |
| `query` | `applyUserMobile` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端「我的待办列表」分页接口，路径 GET /minaAdmin/process/getMyTodoNew，需管理端 Bearer 令牌并通过请求签名校验与全局 IP+URI 频控。控制器以 isConsole=true 与 @LoginInfo 中的 adminBranch 调用，服务层先取管理员身份、可见用户组/部门及在任(机构,职务)对，再按申请事项、单位、审批意见、申请人等条件分页查询待办并回填事项标题与当前处理人，返回 list/count。只读无写库，特定流程类型下产生 xhy-declare Feign 查询。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 解析 page（默认 1）、limit（默认 10）及可选过滤条件，注入 @RequestShId shId 与 @LoginInfo principal，以 isConsole=true、adminBranch=principal.getAdminBranch() 调用 processService.getMyTodo。 | MinaAdminProcessController#getMyTodo | 逐层委托 ProcessServiceImpl → ProcessTodoServiceImpl.getMyTodo。 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L68-L79` |
| 2 | 无条件（前置校验通过后执行） | adminMapper.selectByExampleLimitOne(example) 取管理员记录并确定 adminBranch；同时解析当前用户可见 operate 用户组/部门与在任(机构,职务)对（xhyMemberOfferMapper.selectByExample）。 | xhy_admin, xhy_member_offer | 得到 admin/adminBranch、operateUsers 与 offerBranchJobPairs（无任职时为 null）。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L66-L74`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| 3 | 仅在 L139 if (processType != null \|\| isConsole) 成立时触发 | applySubject 非空时按申请类型搜索：processType 为空抛 ValidateException（请选择申请类型！），否则调用 searchApplySubject 得到 processIds。 | ProcessTodoServiceImpl#searchApplySubject | 得到 processIds；搜索无命中抛 447（未找到匹配的申请事项！）。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L138-L141`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L219-L225` |
| 4 | 仅在 L222 if (provider != null) 成立时触发 | provider 命中后调用 DeclareClient.searchApplySubject 走 /admin/declaration/server/searchApplySubject 获取匹配申请 id。 | DeclareClient.searchApplySubject (/admin/declaration/server/searchApplySubject) | processIds 返回给上层用于待办主查询过滤。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L221-L223` |
| 5 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,limit) 后调用 processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,...) 分页查询待办，多表关联 xhy_process/xhy_process_node/xhy_user/xhy_process_log。 | xhy_process, xhy_process_node, xhy_user | 得到 ProcessToDoVo 分页列表 processList。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L151-L155` |
| 6 | 仅在 L331 if (CollUtil.isNotEmpty(processList)) 成立时触发 | processLogMapper.selectByExample(example)（listLatestLogsByProcessIds）取最新流程日志，operateStatus 为 -1/-2 时回填 rejectRemark。 | xhy_process_log | 最新日志按 processId 建立映射供组装使用。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L522`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L378-L381` |
| 7 | 仅在 L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) 成立时触发 | OA 类型调用 oaApplyService.getTodoListMeta，经 applyMapper.selectByExample / templateMapper.selectByExample 取申请事项与模板标题。 | xhy_oa_apply, xhy_oa_template | subjectTitleMap 与 oaTemplateTitleMap 回填 applySubject、processTemplateName。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518` |
| 8 | 仅在 L360 if (provider != null) 成立时触发 | 非 OA 类型的 provider.getApplySubject 回填事项标题；项目申报类型触发 DeclareClient.getApplySubject 调用 /admin/declaration/server/getApplySubject。 | DeclareClient.getApplySubject (/admin/declaration/server/getApplySubject) | subjectMap 非空时合并进 subjectTitleMap。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L359-L365` |
| 9 | 无条件（前置校验通过后执行） | map.put("list",processList)、map.put("count",(int) PageInfo.of(processList).getTotal()) 后返回，控制器以 ResponseUtil.ok 包装。 | 返回 map{list,count} | HTTP 200、业务码 0，data 为 {list,count}。 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L103-L106`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L78-L79` |

### 5.2 副作用汇总

- **outbound_feign** `DeclareClient.searchApplySubject (/admin/declaration/server/searchApplySubject)`：按申请类型搜索申请事项时由 ProjectDeclareMetadataProvider#searchApplySubject 调用，目标服务 xhy-declare，仅 provider 命中时执行。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57`）
- **outbound_feign** `DeclareClient.getApplySubject (/admin/declaration/server/getApplySubject)`：组装非 OA 流程事项标题时由 ProjectDeclareMetadataProvider#getApplySubject 调用，目标服务 xhy-declare。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38`）

### 5.3 边界条件与异常分支

- page/limit/processType 等非 String 参数传入非法类型或空白串时 → 返回 HTTP 200、业务码 445（参数类型转换或绑定失败）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId / @LoginInfo 上下文注入缺失（如未登录、令牌无效抛 NoAuthorityException）时 → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 仅在 L98 if (userId == 0) 成立时触发 → 返回 HTTP 200、业务码 0，data 为空 HashMap，不执行查询。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L98-L100`）
- 仅在 L219 if (CommonUtil.isNotBlank(applySubject)) 成立且 processType 为空时触发 → 抛 ValidateException，返回 HTTP 200、业务码 447（请选择申请类型！）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L219-L220`）
- 仅在 L219 if (CommonUtil.isNotBlank(applySubject)) 成立且搜索后 processIds 为空时触发 → 抛 ValidateException，返回 HTTP 200、业务码 447（未找到匹配的申请事项！）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225`）
- 仅在 L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) 成立时触发 → 抛 ValidateException，返回 HTTP 200、业务码 447（可见候选过多）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404`）
- 仅在 L414 loadDisplaySubjectMap 抛异常时触发（catch 后统一失败） → 抛 ValidateException，返回 HTTP 200、业务码 447（搜索暂不可用）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419`）
- 仅在 L429 if (hits.size() > MAX_TITLE_HITS) 成立时触发 → 抛 ValidateException，返回 HTTP 200、业务码 447（命中过多）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430`）

### 5.4 静态不可判定 / 待核实项

- 控制器固定 isConsole=true，会员端候选过滤分支（L142-L148 filterMemberCandidates/findMemberTodoCandidates）在本入口实际不可达。
- getOperateUsers、assembleCompanyOpUsers、setInfo 等下层方法源码切片被截断，仅依据静态 dbOps 事实描述关联表。
- @LoginInfo 主体在未登录场景的解析细节依赖 xhy-common 解析器，切片未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process` | L139 else !(processType != null \|\| isConsole) | `processMapper.findMemberTodoCandidates(shId,operateUsers,adminBranch,userId,offerBranchJobPairs)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L145` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L255-269` |
| `read` (SELECT) | `xhy_process_node` | L139 else !(processType != null \|\| isConsole) | `processMapper.findMemberTodoCandidates(shId,operateUsers,adminBranch,userId,offerBranchJobPairs)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L145` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L255-269` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo...` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_process_group_user` | L1332 else !(admin != null && admin.getIsAdmin() >= 3) | `groupUserMapper.findGroupByUserId(shId,userId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1342` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L16-18` |
| `read` (SELECT) | `xhy_process_group` | L1332 if (admin != null && admin.getIsAdmin() >= 3) | `groupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1354` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_log` | L331 if (CollUtil.isNotEmpty(processList)) | `processLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_secretariat_dept` | L1332 if (admin != null && admin.getIsAdmin() >= 3) | `secretariatDeptMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L244` |
| `read` (SELECT) | `xhy_secretariat_dept_member` | L1332 else !(admin != null && admin.getIsAdmin() >= 3) | `secretariatDeptMemberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L297` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_point_apply` | L222 if (provider != null) | `pointApplyMapper.searchProcessIdsByApplySubject(shId,applySubject)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L787` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointApplyMapper.xml#L20-27` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |
| `read` (SELECT) | `xhy_oa_apply` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `applyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436` |
| `read` (SELECT) | `xhy_oa_template` | L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | `templateMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518` |
| `read` (SELECT) | `xhy_point_apply` | L360 if (provider != null) | `pointApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777` |
| `read` (SELECT) | `xhy_member_user` | L129 if (!isConsole) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L129 if (!isConsole) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L129 if (!isConsole) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/searchApplySubject` | `MATCHED` | L222 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57` |
| `xhy-declare` | `GET /admin/declaration/server/getApplySubject` | `MATCHED` | L360 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L219 if (CommonUtil.isNotBlank(applySubject)) | `AssertUtils.error(processType == null,"请选择申请类型！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L219 if (CommonUtil.isNotBlank(applySubject)) | `AssertUtils.error(processIds == null \|\| processIds.isEmpty(),"未找到匹配的申请事项！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | `new ValidateException(MSG_VISIBLE_TOO_LARGE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L139 else !(processType != null \|\| isConsole) | `new ValidateException(MSG_SEARCH_UNAVAILABLE)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L429 if (hits.size() > MAX_TITLE_HITS) | `new ValidateException(MSG_HITS_TOO_MANY)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/62 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminProcessController#getMyTodo(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L56-L80`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#getMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L272-L277`
- `[L2 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#getMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L94-L107`
- `[L3 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#queryMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L117-L158`
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L4 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getOperateUsers(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1323-L1349`
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#assembleCompanyOpUsers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L314-L323`（条件：`L129 if (!isConsole)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#resolveOfferBranchJobPairs(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L175-L182`
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#searchApplySubject(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L217-L229`（条件：`L139 if (processType != null || isConsole)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435`（条件：`L139 else !(processType != null || isConsole)`）
- `[L4 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#setInfo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385`
- `[L5 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getGroupsByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1351-L1355`（条件：`L1332 if (admin != null && admin.getIsAdmin() >= 3)`）
- `[L5 component]` `com.shy.db.spi.dept.SecretariatDeptReadSpiImpl#listDepts(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/dept/SecretariatDeptReadSpiImpl.java#L24-L27`（条件：`L1332 if (admin != null && admin.getIsAdmin() >= 3)`）
- `[L5 component]` `com.shy.db.spi.dept.SecretariatDeptReadSpiImpl#listDeptIdsByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/dept/SecretariatDeptReadSpiImpl.java#L44-L47`（条件：`L1332 else !(admin != null && admin.getIsAdmin() >= 3)`）
- `[L5 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getCompanyIdsByUserMemberInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L96-L109`（条件：`L129 if (!isConsole)`）
- `[L5 service]` `com.shy.db.service.impl.CompanyServiceImpl#getCompanyIdsByAdminIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L123-L126`（条件：`L129 if (!isConsole)`）
- `[L5 service]` `com.shy.db.member.spi.MemberOfferReadSpiImpl#listActiveOfferBranchJobsByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L176-L203`
- `[L5 component]` `com.shy.db.process.pipeline.meta.ProcessMetadataRegistry#get(int)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52`（条件：`L219 if (CommonUtil.isNotBlank(applySubject))`）
- `[L5 component]` `com.shy.db.process.metadata.PointApplyMetadataProvider#searchApplySubject(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L56-L59`（条件：`L222 if (provider != null)`）
- `[L5 component]` `com.shy.db.process.metadata.ProjectDeclareMetadataProvider#searchApplySubject(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L55-L58`（条件：`L222 if (provider != null)`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#normalizeKeyword(java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473`（条件：`L139 else !(processType != null || isConsole)`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTodoServiceImpl#loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461`（条件：`L139 else !(processType != null || isConsole)`）

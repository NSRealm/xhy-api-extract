# `POST /admin/chamber_audit/import` — 导入入驻企业

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e2efba90c604f2ba` |
| 声明路径模板 | `/admin/chamber_audit/import` |
| 解析后路径 | `/admin/chamber_audit/import` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberAuditController#importUser(java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L86-L92` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：96） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `branchId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `filePath` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端导入入驻企业：POST /admin/chamber_audit/import，需 /admin 管理端 Bearer 会话（开发环境内网直连可免登），@RequestShId 注入 shId，入参 branchId 与 filePath。@Transactional 的 fileImport 先读 Redis 预检缓存并校验，再读租户配置/已有会员/用户，随后批量写 xhy_member、xhy_company、zp_company_content、xhy_form_answer、zp_login、zp_member_industry、zp_statistics_report_temporary，任一失败整份回滚，成功清理预检缓存并返回导入结果。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | importUser(@RequestShId shId, @RequestParam branchId, filePath) 调 memberDataImportService.fileImport(filePath, shId, branchId)，方法带 @Transactional(rollbackFor=Exception.class) | fileImport, @Transactional | 进入导入事务，后续任一步抛异常则整份回滚 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L86-L91`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L238-L240` |
| 2 | 无条件（前置校验通过后执行） | redisUtil.get(filePath) 读取预览预检缓存并反序列化：缓存为空、JSON 解析失败、列表为空或超过 MAX_IMPORT_ROWS 均抛 ValidateException | Redis filePath 缓存, List<MemberFullInfoDto> | 得到待导入行 importData；任一校验失败返 HTTP 200 业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L241-L258` |
| 3 | 无条件（前置校验通过后执行） | 读配置与字典：globalConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_config 并据此判定代管模式；按独立运营模式选择职务查询入参读 zp_job；getBranchMap 读 zp_chamber_branch 构建分支机构映射 | xhy_global_config, zp_job, zp_chamber_branch | 得到独立运营模式、职务列表与分支机构映射 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L274-L283`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L356` |
| 4 | 仅在 L357 if (needChamberName) 成立时触发 | chamberMapper.selectByPrimaryKey(shId) 读 zp_chamber，取 shortName（为空取 name）作为总会名称放入 branchMap[0]；else 分支写空串 | zp_chamber | 分支机构映射的 key=0 补充总会名称（或空串） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L357-L364` |
| 5 | 无条件（前置校验通过后执行） | 反查已有数据：userService.getByMobiles 读 zp_login 取用户、memberService.getImportCandidates 读 xhy_member 取候选会员、getConcatUsers 取联系人，构建 userId 与 branchId_tag 匹配键 | zp_login, xhy_member, existMemberTagMap | 区分新增/更新会员并复用已有 userId，避免重复插入 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L286-L333` |
| 6 | 无条件（前置校验通过后执行） | 单位信息批写 xhy_company 与 zp_company_content：已存在走 companyMapper.batchUpdateSelective(companyList)、companyContentMapper.batchUpdateSelective(contentList)，新单位走两者 batchInsertSelectiveWithoutGeneratedKeys | xhy_company, zp_company_content | 单位主体及单位内容按新增/更新分别落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L146-L153`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L181-L182` |
| 7 | 无条件（前置校验通过后执行） | memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers) 批量插入新增会员到 xhy_member | xhy_member | 本次导入需新增的会员批量入库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L492` |
| 8 | 仅在 L266 if (!toUpdate.isEmpty()) 成立时触发 | memberMapper.batchUpdateSelective(toUpdate.subList(from,to)) 更新 xhy_member 排序/职务字段，按职务与分支机构重排会员顺序 | xhy_member | 有需要重排的会员时批量更新其排序值 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L270` |
| 9 | 无条件（前置校验通过后执行） | loginMapper.batchUpdateSelective(loginList) 批量更新 zp_login 的会员登录账号信息 | zp_login | 登录账号与会员信息同步落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L288` |
| 10 | 仅在 L71 if (!adds.isEmpty()) 成立时触发（仅约束新增行业归属；已有记录由 updateByExampleSelective 更新） | memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) 新增 zp_member_industry；memberIndustryMapper.updateByExampleSelective(memberIndustry,example) 更新已有行业 | zp_member_industry | 会员行业归属按新增/更新分别写入 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| 11 | 仅在 L504 if (!addOffers.isEmpty()) 或 L528 if (!updateOffers.isEmpty()) 成立时触发 | 表单答案写 xhy_form_answer：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 新增、answerMapper.batchUpdateSelective(updateList) 更新 | xhy_form_answer | 导入行的表单答案按新增/更新批量落库 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 12 | 仅在 L483 if (newMemberCount > 0) 成立时触发（统计临时表写入）；缓存清理与响应返回无条件执行 | statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId,type,count,day) 或 insertSelective(record) 写 zp_statistics_report_temporary；随后 redisUtil.del(filePath) 清理预检缓存并返回结果 | zp_statistics_report_temporary, Redis filePath, import result map | 当日新增会员统计落库、预检缓存删除，HTTP 200 返回导入结果 map | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L52-L64`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L486-L489` |

### 5.2 副作用汇总

- **db_write** `xhy_company`：companyMapper.batchUpdateSelective(companyList) 更新已有单位；companyMapper.batchInsertSelectiveWithoutGeneratedKeys(companyList) 新增单位（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L146`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L181`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 新增答案；answerMapper.batchUpdateSelective(updateList) 更新答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **db_write** `xhy_member`：memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers) 新增会员；memberMapper.batchUpdateSelective(toUpdate.subList(from,to)) 更新会员排序（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L492`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L270`）
- **db_write** `zp_company_content`：companyContentMapper.batchUpdateSelective(contentList) 更新；companyContentMapper.batchInsertSelectiveWithoutGeneratedKeys(contentList) 新增单位主体内容（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L153`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L182`）
- **db_write** `zp_login`：loginMapper.batchUpdateSelective(loginList) 批量更新会员登录账号（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L288`）
- **db_write** `zp_member_industry`：memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) 新增行业归属；memberIndustryMapper.updateByExampleSelective(memberIndustry,example) 更新已有行业（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`）
- **db_write** `zp_statistics_report_temporary`：statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId,type,count,day) 累加当日统计；statisticsReportTemporaryMapper.insertSelective(record) 新增统计临时记录（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L52`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L64`）
- **transaction** `MemberDataImportServiceImpl.fileImport`：@Transactional(rollbackFor=Exception.class) 包裹整份导入，任一批写库失败全部回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L239`）
- **redis** `Redis 预检缓存 filePath / STATISTICS_REPORT 统计计数`：redisUtil.get(filePath) 读取预检缓存，导入成功后 redisUtil.del(filePath) 清理；统计侧 redisUtil.hIncr(Constants.STATISTICS_REPORT + shId, type, count) 累加（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L241`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L48`）

### 5.3 边界条件与异常分支

- Redis 中不存在该 filePath 的预检缓存（cache == null） → HTTP 200、业务码 447，提示“请重新上传excel文件！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L250-L251`）
- 预检缓存 JSON 反序列化失败（旧版缓存含 $ref 标记等） → HTTP 200、业务码 447，提示“导入预检数据已损坏，请重新上传文件后再导入！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L247-L248`）
- 预检数据为空列表 → HTTP 200、业务码 447，提示“未识别到有效数据”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L253-L254`）
- 预检数据条数超过 MAX_IMPORT_ROWS → HTTP 200、业务码 447，提示“单次最多导入 … 条会员数据，请拆分文件后导入”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L257-L258`）
- 已有会员数据但未找到负责人信息（priId == null） → HTTP 200、业务码 447，提示“导入失败，第{}行为已有会员数据但未找到负责人信息”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L378-L379`）
- 会员主体不存在且未填写会员等级（memberId 与 jobId 均为 null） → HTTP 200、业务码 447，提示“第{}行，会员主体不存在系统，请填写会员等级后导入！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L815-L816`）
- 新增会员未设置会员等级 → HTTP 200、抛出 BizException 业务异常，提示“导入失败，新增会员未设置会员等级！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L447`）
- 缺少必填请求参数 branchId 或 filePath → HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）

### 5.4 静态不可判定 / 待核实项

- fileImport 方法体被截断（摘要仅保留 L238-L489），内部写库动作的精确先后顺序无法静态确认。
- MAX_IMPORT_ROWS 的具体数值未在摘要中给出，超量阈值只能引用常量名。
- 统计临时表写入由 @Async 的 StatisticsReportTemporaryServiceImpl 异步触发，其线程与事务边界未展开。
- zp_statistics_report_temporary 的统计 SQL 依赖 Mapper XML 条件，摘要只给出 XML 片段行号。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_job` | L278 if (globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentB...) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |
| `read` (SELECT) | `zp_job` | L450 if (!offers.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `zp_chamber_branch` | L450 if (!offers.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `write` (DML) | `xhy_form_answer` | L504 if (!addOffers.isEmpty()) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L528 if (!updateOffers.isEmpty()) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_member` | 无条件 | `memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L492` |
| `write` (DML) | `xhy_company` | 无条件 | `companyMapper.batchUpdateSelective(companyList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L146` |
| `write` (DML) | `zp_company_content` | 无条件 | `companyContentMapper.batchUpdateSelective(contentList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L153` |
| `write` (DML) | `xhy_company` | 无条件 | `companyMapper.batchInsertSelectiveWithoutGeneratedKeys(companyList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L181` |
| `write` (DML) | `zp_company_content` | 无条件 | `companyContentMapper.batchInsertSelectiveWithoutGeneratedKeys(contentList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L182` |
| `read` (SELECT) | `zp_member_industry` | 无条件 | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L117` |
| `read` (SELECT) | `xhy_tag_subject` | 无条件 | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282` |
| `read` (SELECT) | `zp_member_committee` | 无条件 | `memberCommitteeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L244` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getJobMaxSortOrder(shId,branchId,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L253` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832` |
| `write` (DML) | `xhy_member` | L266 if (!toUpdate.isEmpty()) | `memberMapper.batchUpdateSelective(toUpdate.subList(from,to))` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L270` |
| `write` (DML) | `zp_login` | 无条件 | `loginMapper.batchUpdateSelective(loginList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L288` |
| `write` (UPDATE) | `zp_statistics_report_temporary` | L483 if (newMemberCount > 0) | `statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId,type,count,day)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L52` / XML `xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/ZpStatisticsReportTemporaryMapper.xml#L19-22` |
| `write` (DML) | `zp_statistics_report_temporary` | L483 if (newMemberCount > 0) | `statisticsReportTemporaryMapper.insertSelective(record)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L64` |
| `read` (SELECT) | `xhy_global_form_config` | L450 if (!offers.isEmpty()) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L528 if (!updateOffers.isEmpty()) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58` |
| `read` (SELECT) | `zp_chamber_branch` | L252 if (branchType == null) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |
| `read` (SELECT) | `xhy_member` | L120 if (member.getId() != null) | `memberMapper.selectByPrimaryKey(member.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121` |
| `read` (SELECT) | `xhy_member_offer` | L450 if (!offers.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `read` (SELECT) | `zp_member_industry` | 无条件 | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294` |
| `write` (DML) | `zp_member_industry` | 无条件 | `memberIndustryMapper.updateByExampleSelective(memberIndustry,example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L243 if (cache != null) | `new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L248` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L243 else !(cache != null) | `new ValidateException("请重新上传excel文件！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L251` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L253 if (importData.isEmpty()) | `new ValidateException("未识别到有效数据")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L254` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L257 if (importData.size() > MAX_IMPORT_ROWS) | `new ValidateException("单次最多导入 {} 条会员数据，当前 {} 条，请拆分文件后导入",MAX_IMPORT_ROWS,importData.size())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L258` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L378 if (priId == null) | `new ValidateException("导入失败，第{}行为已有会员数据但未找到负责人信息",data.getRowIndex())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L379` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("导入失败，新增会员未设置会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L447` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L815 if (data.getMember().getMemberId() == null && data.getMember().getJobId() == null) | `new ValidateException("第{}行，会员主体不存在系统，请填写会员等级后导入！",data.getRowIndex())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L816` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L245 if (job == null) | `new ValidateException("职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L246` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (!jobList.isEmpty()) | `AssertUtils.error(branchIds.size() != 1,"职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L239`), `@Async` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryServiceImpl.java#L42`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L131`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L158`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3582`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L241`); `del` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L486`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `hIncr` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L48`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/96 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberAuditController#importUser(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L86-L92`
- `[L1 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#fileImport(java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L238-L489`
- `[L2 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#findByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271`（条件：`L278 if (globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentB...)`）
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getByMobiles(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L133-L136`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#getIdMapByCompanyNames(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L103-L106`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getImportCandidates(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L277-L280`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getConcatUsers(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1097-L1105`（条件：`L331 if (CollUtil.isNotEmpty(existMemberIds))`）
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#memberUniqueKey(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L782-L790`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealMemberJob(com.shy.common.dto.bizForm.MemberFormDto,com.shy.db.entity.XhyMember,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L601-L612`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealMemberIdForUserOrCompany(com.shy.common.dto.MemberFullInfoDto,java.util.Map,java.util.Map,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L792-L818`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#addMemberUser(java.util.List,java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L632-L642`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealOffers(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L491-L541`（条件：`L450 if (!offers.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#doInWriteBatches(java.util.List,java.util.function.Consumer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L769-L780`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#batchInsert(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L282-L285`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#batchUpdate(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L58-L61`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#batchInsert(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L63-L66`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealUser(java.lang.Integer,java.util.Map,java.util.List,java.util.Collection)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L543-L571`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealMemberIndustry(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L735-L767`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealMemberTag(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L573-L598`
- `[L2 service]` `com.shy.db.service.impl.MemberDataImportServiceImpl#dealMemberCommittees(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L644-L684`

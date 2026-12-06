# `POST /superAdmin/supportTool/transBranchMemberJob2Chamber` — 迁移分支机构的会员的会籍到总会，同时保留管理机构的id

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `9a0712b7cea2bccb` |
| 声明路径模板 | `/superAdmin/supportTool/transBranchMemberJob2Chamber` |
| 解析后路径 | `/superAdmin/supportTool/transBranchMemberJob2Chamber` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperSupportToolController#transBranchMemberJob2Chamber(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperSupportToolController.java#L160-L166` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：45） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `branchId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端迁移工具接口，在 @Transactional 事务内校验分支机构所有职务名称均已在总会配置后，将指定分支机构会员的职务 ID（`xhy_member`）、表单答案中的职务字段（`xhy_form_answer`）、有效缴费记录职务（`xhy_membership_payment`）及入会申请职务（`xhy_member_apply`）全部映射为总会对应职务 ID，同时保留原管理分支机构 ID。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 /superAdmin/supportTool/transBranchMemberJob2Chamber 且参数校验通过 | 接收超管端 POST 请求并绑定必填参数 shId、branchId，调用 supportToolService.transBranchMemberJob2Chamber(shId, branchId) 开启事务（@Transactional(rollbackFor=Exception.class)） | SuperSupportToolController#transBranchMemberJob2Chamber, SupportToolServiceImpl#transBranchMemberJob2Chamber | 进入职务迁移事务逻辑 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperSupportToolController.java#L160-L166`, `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L326-L328` |
| 2 | 进入 transBranchMemberJob2Chamber 事务后 | 分别查询总会（branchId=0）与目标分支机构（branchId）的会员职务 `zp_job`（type=1），校验分支职务名称是否在总会中全部存在，构建分支 jobId 到总会 jobId 的映射 branchJobId2ChamberJobMap | `zp_job` | 若总会缺失任一分支职务则抛出 ValidateException（businessCode=447）并回滚；否则获得职务映射关系 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L329-L337`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |
| 3 | 职务校验通过后查询分支会员 | 查询 `xhy_member` 获取分支机构会员列表，若为空则直接结束；否则查询 `xhy_global_form_config` 获取 memberPool，再分批查询 `xhy_form_answer` 及 `xhy_form_field`（必要时读 Redis 选项计数）构建会员答案映射 | `xhy_member`, `xhy_global_form_config`, `xhy_form_field` | 分支无会员时提前返回；否则获取待迁移会员及对应的表单答案对象 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L339-L346`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L450`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49` |
| 4 | members 非空 | 遍历会员列表，将 jobId/job2/job3 映射为总会职务 ID 并重新拼接 jobName，同步改写对应表单答案中 StaticFieldPool.JOB_ID 的选项值；随后批量更新 `xhy_member` 与 `xhy_form_answer` | `xhy_member`, `xhy_form_answer` | 完成会员主表与表单答案中的职务信息迁移落库 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L348-L370`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573` |
| 5 | 完成会员与表单答案更新后 | 按 memberIds 查询有效缴费记录 `xhy_membership_payment`，将 jobId 映射为总会职务 ID 后批量更新 `xhy_membership_payment`；再按 shId 查询 `xhy_member_apply` 并筛选出该 branchId 的申请记录，非空时将 applyJob 映射为总会职务 ID 并批量更新 `xhy_member_apply` | `xhy_membership_payment`, `xhy_member_apply` | 完成有效会费缴费记录与入会申请记录中的职务 ID 同步更新 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L372-L387`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentQueryServiceImpl.java#L54`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L633-L639`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L275-L286`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L785-L788` |
| 6 | 事务提交无异常 | 返回统一成功响应 ResponseUtil.ok() | SuperSupportToolController#transBranchMemberJob2Chamber | 返回 HTTP 200，businessCode=0 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperSupportToolController.java#L164-L165` |

### 5.2 副作用汇总

- **db_write** ``xhy_member``：在 @Transactional(rollbackFor=Exception.class) 事务内按主键批量选择性更新分支会员的 jobId、job2、job3 与 jobName 字段（保留 branchId）（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L369`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52`）
- **db_write** ``xhy_form_answer``：当 formAnswers 非空时，批量更新对应记录的表单答案中 StaticFieldPool.JOB_ID 字段内容（batchUpdateSelective）（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L370`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573`）
- **db_write** ``xhy_membership_payment``：当有效缴费记录 paymentList 非空时，将缴费记录中的 jobId 替换为总会对应职务 ID 并批量更新（batchUpdateSelective）（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L376`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L633-L639`）
- **db_write** ``xhy_member_apply``：当 branchId 对应的入会申请记录 list 非空时，将 applyJob 替换为总会对应职务 ID 并批量更新（batchUpdateSelective）（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L381-L387`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L785-L788`）
- **redis_read** `Constants.FIELD_OPTION_COUNT`：读取表单字段选项计数时若开启 counterEnable 且存在选项则读取 Redis 键值 Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId()（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId/branchId 或参数类型转换失败 → 由 GlobeExceptionHandler 处理并返回 HTTP 200（缺少参数 businessCode=443，类型转换/校验失败 businessCode=445）（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperSupportToolController.java#L163`）
- 分支机构中存在总会（branchId=0）未配置的职务名称（!jobNameMap.containsKey(e.getJobName())） → 抛出 ValidateException("总会未找到分支机构对应的职务：{}", e.getJobName())，返回 HTTP 200 且 businessCode=447 并回滚事务（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L333-L335`）
- 指定 shId 与 branchId 下无任何会员记录（members.isEmpty()） → 直接 return 结束处理，不执行任何写操作，接口返回成功（businessCode=0）（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L340-L342`）
- 当前分支机构下不存在会员入会申请记录（list.isEmpty()） → 跳过 `xhy_member_apply` 批量更新直接 return，已执行的会员/表单答案/缴费记录更新正常提交（`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L381-L383`）
- 表单答案更新列表或缴费记录列表为空（updateList.isEmpty() / paymentList.isEmpty()） → 对应 batchUpdate 方法直接返回，不执行数据库更新 SQL（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3569-L3571`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L635-L637`）

### 5.4 静态不可判定 / 待核实项

- JobServiceImpl#getByShId、MemberQueryServiceImpl#getByBranchId、MemberWriteService#batchUpdateSelective、MembershipPaymentQueryServiceImpl#findByMemberId 及 UserApplyServiceImpl#setOtherInfo 的具体源码未在切片中展开。
- jobNameMap/jobIdNameMap/answerMap 使用 Collectors.toMap 构建，若存在同名职务或同一 recordId 多条答案记录，运行时可能触发键冲突异常（源码切片未见去重合并参数）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_membership_payment` | 无条件 | `membershipPaymentMapper.batchUpdateSelective(paymentList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L638` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L282` |
| `write` (DML) | `xhy_member_apply` | 无条件 | `memberApplyMapper.batchUpdateSelective(applies)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L787` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L450` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_membership_payment` | 无条件 | `membershipPaymentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentQueryServiceImpl.java#L54` |
| `write` (DML) | `xhy_member` | 无条件 | `memberMapper.batchUpdateSelective(list)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1004` |
| `read` (SELECT) | `zp_chamber_branch` | L252 if (branchType == null) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processLogMapper.findNodeLogs(shId,processIds)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("总会未找到分支机构对应的职务：{}",e.getJobName())` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L334` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L327`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/45 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperSupportToolController#transBranchMemberJob2Chamber(java.lang.Integer,java.lang.Integer)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperSupportToolController.java#L160-L166`
- `[L1 service]` `com.shy.db.service.impl.SupportToolServiceImpl#transBranchMemberJob2Chamber(java.lang.Integer,java.lang.Integer)` → `xhy-super-admin/src/main/java/com/shy/db/service/impl/SupportToolServiceImpl.java#L326-L388`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#findByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getByBranchId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1170-L1173`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#batchUpdateSelective(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L879-L882`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#batchUpdateAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573`
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#findByMemberId(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L1021-L1025`
- `[L2 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#batchUpdate(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L633-L639`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getListByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L275-L286`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#batchUpdate(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L785-L788`
- `[L3 service]` `com.shy.db.service.impl.JobServiceImpl#getByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L239-L266`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByBranchId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L445-L451`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#batchUpdateSelective(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L693-L696`
- `[L3 service]` `com.shy.db.service.impl.MembershipPaymentQueryServiceImpl#findByMemberId(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentQueryServiceImpl.java#L41-L55`
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#setOtherInfo(int,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L288-L366`
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchType(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L422-L432`（条件：`L252 if (branchType == null)`）
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L4 component]` `com.shy.db.service.impl.MemberRowWriteSupport#batchUpdateSelective(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L41-L53`
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfoBatch(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496`

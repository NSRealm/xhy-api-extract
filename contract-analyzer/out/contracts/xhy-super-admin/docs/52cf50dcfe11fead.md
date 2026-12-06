# `GET /admin/df/fillExpertSignScore` — fillExpertSignScore

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `52cf50dcfe11fead` |
| 声明路径模板 | `/admin/df/fillExpertSignScore` |
| 解析后路径 | `/admin/df/fillExpertSignScore` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminDataTransferController#fillExpertSignScore()` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/admin/controller/AdminDataTransferController.java#L201-L208` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：6） |

> Javadoc: 5.5 补充专家会审得分

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：查询所有专家会审（EXPERT_SIGN）节点对应的有效流程日志，按模板向前匹配最近的专家评审（EXPERT_COMMENT）节点并远程查询是否去极值规则，汇总计算平均分后批量回写会审日志的 finalScore。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 管理端认证与权限校验通过（admin_required） | 接收 GET /admin/df/fillExpertSignScore 请求并调用 dateTransferService.fillExpertSignScore() | AdminDataTransferController#fillExpertSignScore, DateTransferService#fillExpertSignScore | 进入专家会审得分补齐逻辑 | `xhy-super-admin/src/main/java/com/shy/admin/controller/AdminDataTransferController.java#L204-L207` |
| 2 | 无条件执行 | 查询 `xhy_process_node` 中类型为 EXPERT_SIGN 的节点 ID，再按 nodeId IN (...) 且 deleted = 0 查询 `xhy_process_log` 获取待补齐的会审日志列表 processLogs | `xhy_process_node`, `xhy_process_log` | 获取待处理的会审流程日志列表 processLogs | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L872-L878` |
| 3 | processLogs 存在记录时逐条执行；模板节点查询条件为 !(nodeMap.containsKey(process.getProcessTemplateId())) | 遍历 processLogs：按 processId 主键查询 `xhy_process`；若本地缓存 nodeMap 未命中该流程模板，则查询 `xhy_process_node`（deleted=false、onShow=true、按 sort_order 排序）并缓存；定位当前节点位置后向前查找最近的 EXPERT_COMMENT 节点 preNodeId | `xhy_process`, `xhy_process_node` | 确定当前会审日志对应的前置专家评审节点 preNodeId（或为 null） | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L880-L904`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1357-L1375` |
| 4 | preNodeId == null | 直接设置 processLog.setFinalScore(processLog.getScore()) 并跳过后续计算 | XhyProcessLog#finalScore | 仅使用会审自身得分作为 finalScore | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L905-L908` |
| 5 | preNodeId != null | 调用 processMapper.getProcessLastExpertCommentLogs 关联查询 xhy_process_log、xhy_process_node、xhy_process_node_user、xhy_process_group_user、xhy_user 获取前置专家评审日志，随后调用 Feign 客户端 com.shy.common.client.DeclareClient#getNeedTrimMin(java.lang.Long)（GET /admin/declaration/server/getNeedTrimMin，目标服务 xhy-declare）获取 needTrimMin，通过 ExpertCommentScoreUtils.computeAvg 计算平均分并与 processLog.getScore() 相加写入 finalScore | xhy_process_log, xhy_process_node, xhy_process_node_user, xhy_process_group_user, xhy_user, com.shy.common.client.DeclareClient#getNeedTrimMin(java.lang.Long), /admin/declaration/server/getNeedTrimMin | 计算出汇总后的 finalScore 并写回内存对象 processLog | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909-L912`, `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-L503`, `xhy-common/src/main/java/com/shy/common/util/ExpertCommentScoreUtils.java#L21-L49` |
| 6 | 所有日志计算完成后执行 | 调用 processLogMapper.batchUpdateSelective(processLogs) 批量更新 `xhy_process_log`，控制器返回 ResponseUtil.ok() | `xhy_process_log` | 落库更新 `xhy_process_log` 并返回 HTTP 200 业务码 0 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L914`, `xhy-super-admin/src/main/java/com/shy/admin/controller/AdminDataTransferController.java#L207` |

### 5.2 副作用汇总

- **outbound_http** `com.shy.common.client.DeclareClient#getNeedTrimMin(java.lang.Long) (/admin/declaration/server/getNeedTrimMin)`：当存在前置 EXPERT_COMMENT 节点（preNodeId != null）时，向 xhy-declare 服务发起同步 Feign GET 调用 com.shy.common.client.DeclareClient#getNeedTrimMin(java.lang.Long)（路径 /admin/declaration/server/getNeedTrimMin），查询该申报主题是否需要去掉最高/最低分（`xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L910`）
- **db_write** ``xhy_process_log``：在遍历计算完所有会审日志的 finalScore 后，通过 processLogMapper.batchUpdateSelective(processLogs) 批量更新 `xhy_process_log` 表记录（`xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L914`）

### 5.3 边界条件与异常分支

- 会审日志在所属流程模板节点列表中向前未找到类型为 EXPERT_COMMENT 的前置节点（preNodeId == null） → 跳过前置专家评分查询、Feign 调用与平均分计算，直接将 processLog.finalScore 设为 processLog.getScore()（`xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L905-L908`）
- 前置专家评分记录列表为空，或剔除无效记录（isChecker 为真、operateStatus 为 null 或 -1）后列表为空 → ExpertCommentScoreUtils.computeAvg 返回 BigDecimal.ZERO，finalScore 等于 processLog.getScore() + 0（`xhy-common/src/main/java/com/shy/common/util/ExpertCommentScoreUtils.java#L35-L44`）
- needTrimMin 为 true 且专家评论日志数量大于 2 → computeAvg 先调用 trimMean 各移除 1 条最高分与最低分记录，再移除无效记录后计算保留 2 位小数（四舍五入）的平均值（`xhy-common/src/main/java/com/shy/common/util/ExpertCommentScoreUtils.java#L21-L30`）
- 调用方未携带有效管理端 Bearer 会话（非开发环境内网直连免登场景）或主体非管理端类型 → 由认证/授权横切逻辑拦截（静态事实 authLevel=admin_required）（`xhy-super-admin/src/main/java/com/shy/admin/controller/AdminDataTransferController.java#L204-L207`）

### 5.4 静态不可判定 / 待核实项

- XhyProcessMapper.xml#L477-503 中 getProcessLastExpertCommentLogs 的具体 SQL 片段未在源码切片中展开，仅从静态事实得知其涉及 foreach 动态标签及多表关联。
- processLogMapper.batchUpdateSelective(processLogs) 的 XML/SQL 实现未展开；当 processNodes 或 processLogs 为空时的边界行为无法静态确认。
- Feign 接口 com.shy.common.client.DeclareClient#getNeedTrimMin（GET /admin/declaration/server/getNeedTrimMin）的提供方内部实现、超时重试与降级策略未在切片中展开，且本接口无 @Transactional 声明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L874` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processLogMapper.selectByExample(example)` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L878` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processLog.getProcessId())` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L881` |
| `read` (SELECT) | `xhy_process_log` | 无条件 | `processMapper.getProcessLastExpertCommentLogs(processLog.getShId(),processLog.getProcessId(),Collections.singletonList(preNodeId))` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-503` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processMapper.getProcessLastExpertCommentLogs(processLog.getShId(),processLog.getProcessId(),Collections.singletonList(preNodeId))` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-503` |
| `read` (SELECT) | `xhy_process_node_user` | 无条件 | `processMapper.getProcessLastExpertCommentLogs(processLog.getShId(),processLog.getProcessId(),Collections.singletonList(preNodeId))` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-503` |
| `read` (SELECT) | `xhy_process_group_user` | 无条件 | `processMapper.getProcessLastExpertCommentLogs(processLog.getShId(),processLog.getProcessId(),Collections.singletonList(preNodeId))` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-503` |
| `read` (SELECT) | `xhy_user` | 无条件 | `processMapper.getProcessLastExpertCommentLogs(processLog.getShId(),processLog.getProcessId(),Collections.singletonList(preNodeId))` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L909` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L477-503` |
| `write` (DML) | `xhy_process_log` | 无条件 | `processLogMapper.batchUpdateSelective(processLogs)` | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L914` |
| `read` (SELECT) | `xhy_process_node` | L883 else !(nodeMap.containsKey(process.getProcessTemplateId())) | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getNeedTrimMin` | `MATCHED` | 无条件 | `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L910` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminDataTransferController#fillExpertSignScore()` → `xhy-super-admin/src/main/java/com/shy/admin/controller/AdminDataTransferController.java#L201-L208`
- `[L1 service]` `com.shy.db.service.impl.DateTransferService#fillExpertSignScore()` → `xhy-super-admin/src/main/java/com/shy/db/service/impl/DateTransferService.java#L871-L915`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1357-L1360`（条件：`L883 else !(nodeMap.containsKey(process.getProcessTemplateId()))`）
- `[L2 other]` `com.shy.common.util.ExpertCommentScoreUtils#computeAvg(java.util.List,java.lang.Boolean)` → `xhy-common/src/main/java/com/shy/common/util/ExpertCommentScoreUtils.java#L32-L49`
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1375`（条件：`L883 else !(nodeMap.containsKey(process.getProcessTemplateId()))`）
- `[L3 other]` `com.shy.common.util.ExpertCommentScoreUtils#trimMean(java.util.List,java.lang.Boolean)` → `xhy-common/src/main/java/com/shy/common/util/ExpertCommentScoreUtils.java#L21-L30`

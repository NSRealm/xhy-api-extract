# `POST /admin/task/create` — 创建任务

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b5d3fb605ace86ae` |
| 声明路径模板 | `/admin/task/create` |
| 解析后路径 | `/admin/task/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminTaskController#createTask(com.shy.db.entity.XhyTask)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminTaskController.java#L46-L51` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：26） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `task` | `com.shy.db.entity.XhyTask` | 是 | - |  |

#### 请求对象展开：`task` (`com.shy.db.entity.XhyTask`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `linkType` | `java.lang.Integer` | 是 | NotNull | 任务关联类型 |
| `linkId` | `java.lang.Long` | 否 | - | 任务关联功能的id |
| `sourceBizType` | `java.lang.String` | 否 | - | 表决任务业务类型：finalCommentVote 终评议事表决 / normalVote 普通议事表决。由表决侧在创建任务时写入（冗余字段），task 域无需反查表决域即可区分终评任务 |
| `title` | `java.lang.String` | 是 | NotBlank |  |
| `startTime` | `java.util.Date` | 否 | - |  |
| `endTime` | `java.util.Date` | 是 | NotNull |  |
| `executeType` | `java.lang.Integer` | 是 | NotNull | 执行对象 0用户 1会员 2任职 3分支机构 4用户组 5专家组 |
| `orgId` | `java.lang.Integer` | 否 | - | 组织架构id，历史字段。新逻辑优先使用 targetId。 |
| `targetId` | `java.lang.Long` | 否 | - | 执行目标id：组织架构id/分支机构id/用户组id |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端创建任务接口（POST /admin/task/create），请求体为 XhyTask，需通过 Bearer 令牌认证与 /admin 管理端主体类型校验。方法在 @Transactional(rollbackFor=Exception.class) 内先校验任务非空、会费缴纳任务只能选会员大会、executeType 仅支持会员/任职/分支机构/用户组/专家组，再计算并校验 targetId；随后插入 xhy_task，按 executeType 分支读取 zp_organization_job、xhy_member、xhy_member_offer、zp_chamber_branch、zp_job、xhy_process_group_user 解析执行人，并批量插入 xhy_task_executor。无 Feign 跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 POST 请求体 XhyTask（@RequestBody @Validated），调用 taskService.createTask(task)。 | AdminTaskController#createTask, XhyTask 请求体 | 参数绑定通过后进入 createTask（该方法带 @Transactional 事务边界） | `xhy-api/src/main/java/com/shy/admin/controller/AdminTaskController.java#L46-L51` |
| 2 | 无条件（前置校验通过后执行） | 调用 checkTaskCreate(task)：断言 task 非空、linkType 为会费缴纳通知时 executeType 必须为 MEMBER、executeType 必须属于 MEMBER/OFFER/BRANCH/USER_GROUP/EXPERT_GROUP 白名单。 | XhyTask | 任一条 AssertUtils.error 不满足即抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L162-L168` |
| 3 | 无条件（前置校验通过后执行） | 调用 getTaskTargetId(task)（优先 targetId，否则 orgId.longValue()），并用 AssertUtils.error(targetId == null, "请选择需要完成任务的执行对象") 校验。 | XhyTask.targetId | targetId 为 null 时抛 ValidateException（业务码 447，请选择需要完成任务的执行对象） | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L94-L95`, `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L184-L189` |
| 4 | 无条件（前置校验通过后执行） | prepareTaskForInsert 设置 createTime 与 deleted=false，id 为空时用 SequenceUtils.getLongSequence() 生成并回填 targetId/orgId，再执行 taskMapper.insertSelective(task) 插入 xhy_task。 | xhy_task | 任务主记录落库，task.id 随后用于关联执行人 | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L96-L97`, `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L170-L182` |
| 5 | 仅在 L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) 成立时触发 | 会员分支 resolveExecutors：organizationService.getMemberList 内先 organizationJobMapper.selectByExample(example) 查 zp_organization_job 岗位，再 memberMapper.selectByExample(example) 查 xhy_member。 | zp_organization_job, xhy_member | memberList 为空时抛业务码 447（创建任务失败，组织架构下无成员），否则按 SUBJECT_TYPE_MEMBER 生成执行人 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L27`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L233` |
| 6 | 仅在 L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) 成立时触发 | 任职分支：organizationService.getMemberOfferList 经 MemberOfferQuerySupport 用 memberOfferMapper.selectByExample(example) 按 jobId in 岗位、deleted=0 查 xhy_member_offer。 | xhy_member_offer | offerList 为空时抛业务码 447（创建任务失败，组织架构下无任职成员），否则按 SUBJECT_TYPE_OFFER 生成执行人 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L77` |
| 7 | 仅在 L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) 成立时触发 | 分支机构分支：memberOfferService.getByBranchId 经 memberOfferMapper.selectByExample(example) 按 shId+branchId+deleted=0 查 xhy_member_offer，并过滤 offerStatus=1 保留在任任职。 | xhy_member_offer | 过滤后为空时抛业务码 447（创建任务失败，分支机构下无在任任职成员） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L62` |
| 8 | 仅在 L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) 成立时触发 | 同一分支机构分支内补查：chamberBranchMapper.selectByExample(example) 查 zp_chamber_branch、jobMapper.selectByExample(example) 查 zp_job，供 MemberOfferJobNameSupport.fillJobName 填充岗位名。 | zp_chamber_branch, zp_job | 查询结果用于填充任职岗位名，不改变执行人集合 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| 9 | 仅在 L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) \|\| Objects.equals(task.getExecuteType(...) 成立时触发 | 用户组/专家组分支：processTemplateService.findUserByGroupId 经 groupUserMapper.findUserByGroupId(shId,groupId) 查 xhy_process_group_user 得 userIds。 | xhy_process_group_user | userIds 为空时抛业务码 447（创建任务失败，用户组下无成员），否则按 SUBJECT_TYPE_USER 生成执行人 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1143` |
| 10 | 无条件（前置校验通过后执行） | 调用 insertExecutors：断言执行人非空，按 subjectType_subjectId 去重过滤后，executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList) 批量插入 xhy_task_executor。 | xhy_task_executor | 执行人批量落库，executeStatus 初始 0、deleted=false | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L237`, `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L260-L261` |
| 11 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok()。 | HTTP 响应 | 返回 HTTP 200、业务码 0（application/json） | `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_task`：taskMapper.insertSelective(task) 插入任务主记录（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L97`）
- **db_write** `xhy_task_executor`：executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList) 批量插入任务执行人（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L261`）
- **transaction** `com.shy.db.service.impl.TaskServiceImpl#createTask`：@Transactional(rollbackFor=Exception.class) 包裹任务与执行人写入，异常时整体回滚（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L91`）

### 5.3 边界条件与异常分支

- task 为 null → 返回 HTTP 200、业务码 447，提示“任务不能为空”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L163`）
- linkType 为会费缴纳通知且 executeType 不等于 MEMBER → 返回 HTTP 200、业务码 447，提示“会费缴纳任务只能选择会员大会”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L164`）
- executeType 不在 MEMBER/OFFER/BRANCH/USER_GROUP/EXPERT_GROUP 白名单内 → 返回 HTTP 200、业务码 447，提示“执行对象类型不支持”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L166`）
- 请求未带 targetId 且 orgId 为空，targetId 计算为 null → 返回 HTTP 200、业务码 447，提示“请选择需要完成任务的执行对象”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L95`）
- 仅在 L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) 成立时，组织架构下无成员 → 返回 HTTP 200、业务码 447，提示“创建任务失败，组织架构下无成员”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L195`）
- 仅在 L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) 成立时，组织架构下无任职成员 → 返回 HTTP 200、业务码 447，提示“创建任务失败，组织架构下无任职成员”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L204`）
- 仅在 L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) 成立时，分支机构下无在任任职成员 → 返回 HTTP 200、业务码 447，提示“创建任务失败，分支机构下无在任任职成员”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L216`）
- 仅在 L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) || Objects.equals(task.getExecuteType(...) 成立时，用户组下无成员 → 返回 HTTP 200、业务码 447，提示“创建任务失败，用户组下无成员”（`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L227`）

### 5.4 静态不可判定 / 待核实项

- resolveExecutors 末尾默认分支返回空列表，但前置白名单校验已限制 executeType，该分支实际可达性无法静态确认。
- MemberOfferJobNameSupport.fillJobName、ChamberBranchServiceImpl.getByIds 等切片已按预算截断，具体 SQL 与排序细节未展开。
- SequenceUtils 依赖 appId 与时间戳位配置，digest 未给出具体配置值。
- SUBJECT_TYPE_MEMBER/OFFER/USER 常量数值与 TaskSubject 构造细节未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_task` | 无条件 | `taskMapper.insertSelective(task)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L97` |
| `write` (DML) | `xhy_task_executor` | 无条件 | `executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList)` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L261` |
| `read` (SELECT) | `xhy_process_group_user` | L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) \|\| Objects.equals(task.getExecuteType(...) | `groupUserMapper.findUserByGroupId(shId,groupId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1143` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L19-21` |
| `read` (SELECT) | `xhy_member` | L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L233` |
| `read` (SELECT) | `xhy_member_offer` | L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L62` |
| `read` (SELECT) | `zp_organization_job` | L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | `organizationJobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L27` |
| `read` (SELECT) | `xhy_member_offer` | L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L77` |
| `read` (SELECT) | `zp_chamber_branch` | L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(targetId == null,"请选择需要完成任务的执行对象")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L95` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(task == null,"任务不能为空")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L163` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Objects.equals(task.getLinkType(),SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType()) && !Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEM...` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Arrays.asList(EXECUTE_TYPE_MEMBER,EXECUTE_TYPE_OFFER,EXECUTE_TYPE_BRANCH,EXECUTE_TYPE_USER_GROUP,EXECUTE_TYPE_EXPERT_GROUP).contains(task.get...` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L166` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(subjects == null \|\| subjects.isEmpty(),"创建任务失败，执行人为空")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L237` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(executorList.isEmpty(),"创建任务失败，执行人为空")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L260` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | `AssertUtils.error(memberList.isEmpty(),"创建任务失败，组织架构下无成员")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L195` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) | `AssertUtils.error(offerList.isEmpty(),"创建任务失败，组织架构下无任职成员")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L204` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | `AssertUtils.error(offerList.isEmpty(),"创建任务失败，分支机构下无在任任职成员")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L216` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) \|\| Objects.equals(task.getExecuteType(...) | `AssertUtils.error(userIds == null \|\| userIds.isEmpty(),"创建任务失败，用户组下无成员")` | `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L227` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L91`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/26 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminTaskController#createTask(com.shy.db.entity.XhyTask)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminTaskController.java#L46-L51`
- `[L1 service]` `com.shy.db.service.impl.TaskServiceImpl#createTask(com.shy.db.entity.XhyTask)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L90-L99`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#checkTaskCreate(com.shy.db.entity.XhyTask)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L162-L168`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#getTaskTargetId(com.shy.db.entity.XhyTask)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L184-L189`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#prepareTaskForInsert(com.shy.db.entity.XhyTask,java.lang.Long)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L170-L182`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#insertExecutors(com.shy.db.entity.XhyTask,java.util.List)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L236-L262`
- `[L2 service]` `com.shy.db.service.impl.TaskServiceImpl#resolveExecutors(com.shy.db.entity.XhyTask)` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L191-L234`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L173 if (task.getId() == null)`）
- `[L3 other]` `com.shy.db.service.impl.TaskServiceImpl.TaskSubject#getSubjectId()` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L1063-L1065`
- `[L3 other]` `com.shy.db.service.impl.TaskServiceImpl.TaskSubject#getSubjectType()` → `xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L1067-L1069`
- `[L3 service]` `com.shy.db.service.impl.OrganizationServiceImpl#getMemberList(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L304-L308`（条件：`L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))`）
- `[L3 service]` `com.shy.db.service.impl.OrganizationServiceImpl#getMemberOfferList(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L310-L314`（条件：`L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))`）
- `[L3 service]` `com.shy.db.service.impl.MemberOfferServiceImpl#getByBranchId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L866-L869`（条件：`L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))`）
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findUserByGroupId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1141-L1144`（条件：`L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) || Objects.equals(task.getExecuteType(...)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L173 if (task.getId() == null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.OrganizationServiceImpl#getOrgJobs(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L316-L320`（条件：`L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))`）
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByJobIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L224-L234`（条件：`L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))`）
- `[L4 service]` `com.shy.db.service.impl.MemberOfferQueryServiceImpl#getByJobIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L52-L55`（条件：`L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))`）
- `[L4 service]` `com.shy.db.service.impl.MemberOfferQueryServiceImpl#getByBranchId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L57-L65`（条件：`L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))`）
- `[L5 service]` `com.shy.db.service.impl.OrganizationJobQueryServiceImpl#getOrgJobs(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L23-L29`（条件：`L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByJobIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L66-L78`（条件：`L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))`）
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))`）

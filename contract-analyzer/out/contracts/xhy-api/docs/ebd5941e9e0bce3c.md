# `POST /admin/activity/importMatchTable` — 导入对阵表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ebd5941e9e0bce3c` |
| 声明路径模板 | `/admin/activity/importMatchTable` |
| 解析后路径 | `/admin/activity/importMatchTable` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityAgendaController#importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L150-L159` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：44） |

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
| `queryOrForm` | `activityId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `groupId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `roundNum` | `java.lang.Integer` | 是 | - |  |
| `multipart` | `file` | `org.springframework.web.multipart.MultipartFile` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端导入活动赛事对阵表接口：POST /admin/activity/importMatchTable，multipart 上传 Excel。需管理端 Bearer 令牌认证与 /admin 主体类型校验，shId 由 @RequestShId 注入。服务先校验活动报名信息与本组报名用户，解析 Excel 后软删除旧对阵、按轮次 upsert 并批量写入 xhy_activity_round_table、xhy_activity_round_table_user，返回成功/失败明细；无事务与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 方法入口即执行（不依赖业务分支） | 控制器以 @RequestParam 接收 activityId/groupId/roundNum、@RequestPart MultipartFile file 与 @RequestShId shId，调用 importMatchTable | MultipartFile file, activityId, shId | 参数绑定通过后进入导入流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L150-L158` |
| 2 | 无条件（前置校验通过后执行） | 调 getSignUpInfoBySubjectIdAndType(activityId,活动类型)，经 signUpInfoMapper.selectByExampleLimitOne(example) 读 xhy_sign_up_info；为空抛 ValidateException（参数错误-223） | xhy_sign_up_info, signUpInfo | 得到活动报名信息；为空返回业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L77-L83` |
| 3 | 无条件（前置校验通过后执行） | 用 shId+suId+registrationStatus=1 调 getActivityUserList，经 signUpUserMapper.getActivityUserList(searchBo) 关联读报名用户；为空抛 ValidateException（该活动报名人数为空！） | xhy_sign_up_user, signUpUserList | 得到活动报名用户；为空返回业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L405-L410`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L201-L203` |
| 4 | 无条件（前置校验通过后执行） | 按 groupId 过滤报名用户，为空抛 ValidateException（该活动该组报名人数为空！）；构造 mobile 到 userId 映射 | groupId, mobileMapUserId | 得到本组参赛用户；为空返回业务码 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L205-L214` |
| 5 | 无条件（前置校验通过后执行） | 调 readMatchTableData 解析 Excel 对阵表并累积 failList，解析异常仅 log.error 不抛出；无有效数据时直接返回空 successList 与 failList | excel, failList | 解析失败或无有效行时返回 200 与错误明细 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L220-L231` |
| 6 | 仅当轮次不存在（getRoundInfo 返回 null）时执行写库，否则复用已有轮次 | 调 getOrCreateRaceRoundInfo 按 shId+activityId+groupId+roundNum 查 xhy_activity_round_info，缺失时生成序列 id 后 roundInfoMapper.insertSelective(newRoundInfo) | xhy_activity_round_info, SequenceUtils.getLongSequence | 得到既有或新建的轮次记录 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L419-L434` |
| 7 | 无条件（前置校验通过后执行） | 调 setRoundTableAndMatchUserList 组装桌次与对阵用户集合并生成 successList/failList，期间经 removeRoundTableList/removeRoundTableUsers 以 updateByExampleSelective 软删除旧数据 | insertRoundTableList, insertRoundTableUserList, successList | 得到待插入集合与失败明细（该部分源码切片被截断） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L241-L242`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L400` |
| 8 | 仅在 L245 if (!insertRoundTableList.isEmpty()) 成立时触发 | 调 roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList) 批量插入 xhy_activity_round_table 桌次记录 | xhy_activity_round_table, insertRoundTableList | 桌次批量落库；集合为空时跳过 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L245-L246` |
| 9 | 仅在 L249 if (!insertRoundTableUserList.isEmpty()) 成立时触发 | 调 roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList) 批量插入 xhy_activity_round_table_user 对阵用户 | xhy_activity_round_table_user, insertRoundTableUserList | 对阵用户批量落库；集合为空时跳过 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L249-L250` |
| 10 | 无条件（前置校验通过后执行） | failList 按行号升序排序，map 写入 successList/failList 后由控制器 ResponseUtil.ok 返回 | successList, failList | HTTP 200、业务码 0，返回导入成功与失败明细 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L253-L259` |

### 5.2 副作用汇总

- **db_write** `xhy_activity_round_info`：轮次不存在时 roundInfoMapper.insertSelective(newRoundInfo) 新建轮次（L434）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L434`）
- **db_write** `xhy_activity_round_table`：roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList)（L246）新增桌次，roundTableMapper.updateByExampleSelective(deletedRecord,example)（L382）软删除旧桌次（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L245-L246`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L382`）
- **db_write** `xhy_activity_round_table_user`：roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList)（L250）新增对阵用户，roundTableUserMapper.updateByExampleSelective(deletedRecord,example)（L399）软删除旧对阵用户（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L249-L250`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L399`）

### 5.3 边界条件与异常分支

- 活动报名信息异常（signUpInfo 为空，L193；或报名信息查询为空时 L82 抛参数错误-223） → HTTP 200、业务码 447（ValidateException：活动信息异常！/参数错误-223）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L193-L194`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L82-L83`）
- 活动报名用户为空（L202） → HTTP 200、业务码 447（ValidateException：该活动报名人数为空！）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L202-L203`）
- 该分组报名用户为空（L208） → HTTP 200、业务码 447（ValidateException：该活动该组报名人数为空！）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L208-L209`）
- Excel 缺少必要列（L525 校验 headers） → HTTP 200、业务码 447（ValidateException：缺少必要列：{}！）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L525-L526`）
- 缺少必填请求参数 activityId/groupId/roundNum 或缺少 file 分片 → HTTP 200、业务码 443（MissingServletRequestParameter/MissingServletRequestPart 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 请求参数类型转换失败（如 roundNum 非数字） → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- readMatchTableData、setRoundTableAndMatchUserList 源码切片被截断，Excel 列格式与逐行校验细节未能静态确认。
- removeRoundTableList/removeRoundTableUsers 的调用位置在截断切片外，与 setRoundTableAndMatchUserList 的先后顺序为推断。
- getMatchedUserIds 等截断方法参与去重逻辑，具体去重规则未确认。
- 接口未配置事务，轮次创建与两批插入非原子，中途异常可能残留部分数据。
- SequenceUtils.getLongSequence 在时钟回拨时抛 RuntimeException，其异常映射未在 responses 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_activity_round_table` | L245 if (!insertRoundTableList.isEmpty()) | `roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L246` |
| `write` (DML) | `xhy_activity_round_table_user` | L249 if (!insertRoundTableUserList.isEmpty()) | `roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L250` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `write` (DML) | `xhy_activity_round_info` | 无条件 | `roundInfoMapper.insertSelective(newRoundInfo)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L434` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_point_relation` | L90 if (type == SignUpTypeEnum.TRAINING.getType()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `xhy_user` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `xhy_member` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `zp_activity_tag` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `xhy_sign_user_tag` | 无条件 | `signUpUserMapper.getActivityUserList(searchBo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659` |
| `read` (SELECT) | `xhy_activity_round_info` | 无条件 | `roundInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_activity_round_table` | 无条件 | `roundTableMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L141` |
| `write` (DML) | `xhy_activity_round_table` | 无条件 | `roundTableMapper.updateByExampleSelective(deletedRecord,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L382` |
| `write` (DML) | `xhy_activity_round_table_user` | 无条件 | `roundTableUserMapper.updateByExampleSelective(deletedRecord,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L399` |
| `read` (SELECT) | `xhy_activity_round_table_user` | 无条件 | `roundTableUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L181` |
| `read` (SELECT) | `zp_cert` | L102 if (signUpInfo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (signUpInfo == null) | `new ValidateException("活动信息异常！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L194` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L202 if (signUpUserList == null \|\| signUpUserList.isEmpty()) | `new ValidateException("该活动报名人数为空！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L203` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L208 if (signUpUserList.isEmpty()) | `new ValidateException("该活动该组报名人数为空！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L209` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L525 if (!headers.contains(eachMustColum)) | `new ValidateException("缺少必要列：{}！",eachMustColum)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L526` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityAgendaController#importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L150-L159`
- `[L1 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L184-L260`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getActivityUserList(com.shy.db.bo.SignUpSearchBo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L240-L243`
- `[L2 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#readMatchTableData(org.springframework.web.multipart.MultipartFile,java.util.List,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L439-L537`
- `[L2 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#getOrCreateRaceRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L409-L437`
- `[L2 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#setRoundTableAndMatchUserList(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map,java.util.List,java.util.List,java.util.List,java.util.List,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L262-L338`
- `[L3 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L3 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getActivityType()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L3 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getAuditStatus()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L3 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L90 if (type == SignUpTypeEnum.TRAINING.getType())`）
- `[L3 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getActivityUserList(com.shy.db.bo.SignUpSearchBo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L405-L410`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#getRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L144-L162`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#getTableListByRoundId(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L125-L142`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#getMatchedUserIds(java.lang.Integer,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L340-L365`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#removeRoundTableList(java.lang.Integer,java.util.List,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L383`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#removeRoundTableUsers(java.lang.Integer,java.util.List,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L385-L400`
- `[L4 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#toBo(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#setDelegateCompanyName(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L185-L207`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）

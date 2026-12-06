# `POST /open/activity/saveActivityRoundInfo` — 存储活动对阵表信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `0c4d3b75c43edefe` |
| 声明路径模板 | `/open/activity/saveActivityRoundInfo` |
| 解析后路径 | `/open/activity/saveActivityRoundInfo` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.thirdPlatform.controller.OpenActivityController#saveActivityRoundInfo(com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L209-L216` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `body` | `roundInfoDto` | `com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto` | 是 | - |  |
| `queryOrForm` | `appId` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `secret` | `java.lang.String` | 是 | - |  |

#### 请求对象展开：`roundInfoDto` (`com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `activityId` | `java.lang.Integer` | 是 | NotNull | 体育赛事活动id |
| `groupId` | `java.lang.Long` | 是 | NotNull | 组别id |
| `roundNum` | `java.lang.Integer` | 是 | NotNull | 轮次 |
| `tableList` | `java.util.List<com.shy.open.thirdPlatform.dto.activity.TableInfo>` | 是 | NotNull | 该轮次的排桌信息 |
| `tableList[].tableNum` | `java.lang.Integer` | 否 | - | 桌号 |
| `tableList[].participantInfoList` | `java.util.List<com.shy.open.thirdPlatform.dto.activity.ParticipantInfo>` | 否 | - | 参与人员 |
| `tableList[].participantInfoList[].userNo` | `java.lang.Integer` | 否 | - | 人员编号 |
| `tableList[].participantInfoList[].userId` | `java.lang.Long` | 否 | - | 用户id |
| `tableList[].participantInfoList[].name` | `java.lang.String` | 否 | - | 人员姓名 |
| `tableList[].participantInfoList[].team` | `java.lang.String` | 否 | - | 队伍名称 |
| `tableList[].participantInfoList[].point` | `java.lang.Integer` | 否 | - | 分数 |
| `tableList[].participantInfoList[].startFirst` | `java.lang.Boolean` | 否 | - | 是否先手 |
| `tableList[].participantInfoList[].rankNum` | `java.lang.Integer` | 否 | - | 排名 |
| `tableList[].participantInfoList[].extraRaceResultFieldList` | `java.util.List<com.shy.db.dto.ExtraRaceResultField>` | 否 | - | 比赛结果的额外字段json |
| `tableList[].participantInfoList[].extraRaceResultFieldList[].label` | `java.lang.String` | 否 | - |  |
| `tableList[].participantInfoList[].extraRaceResultFieldList[].value` | `java.lang.String` | 否 | - |  |
| `tableList[].result` | `java.lang.String` | 否 | - | 该桌的比赛结果 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 业务校验/异常抛出（1 处） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：开放平台存储活动对阵表信息接口：校验开放平台账号与 IP 白名单及活动存在性后，在事务内先逻辑删除该活动组别该轮次已有的轮次、排桌及对阵用户记录，再校验桌号非空与唯一性并重新插入新的轮次（`xhy_activity_round_info`）、排桌（`xhy_activity_round_table`）及参与者（`xhy_activity_round_table_user`）数据。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（入口请求到达） | 接收 POST /open/activity/saveActivityRoundInfo 请求（/open/** 处于安全链白名单，跳过认证与主体校验，经过全局 IP+URI 频控、官网关闭开关及请求体缓存与 JSON 参数合并过滤器），绑定 @Validated @RequestBody ActivityRoundInfoDto 与必填 @RequestParam appId、secret，并开启 @Transactional(rollbackFor = Exception.class) 事务调用 OpenThirdServiceImpl.saveActivityRoundInfo | OpenActivityController#saveActivityRoundInfo, OpenThirdServiceImpl#saveActivityRoundInfo | 缺参抛出 MissingServletRequestParameterException 返回业务码 443；参数绑定通过后进入服务层事务方法 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L209-L215`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L296-L298` |
| 2 | 进入 saveActivityRoundInfo 方法后执行 | 调用 OpenAccountService.check(appId, secret) 查询 zp_open_account（deleted = 0）校验账号存在性，并通过 IpUtil.getClientIp() 校验客户端 IP 白名单及 shIds 非空 | `zp_open_account`, OpenAccountService#check | appId/secret 为 null 抛 NoAuthorityException（业务码 426）；账号不存在抛 ValidateException("非法请求-411")，IP 不在白名单抛 ValidateException("无访问权限-412")，shIds 为空抛 ValidateException("无访问权限-413")（均业务码 447）；通过则返回 shIds（外层未校验活动 shId 是否在 shIds 内） | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L299`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L31-L51`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L33` |
| 3 | 账号校验通过后 | 检查 roundInfoDto.getTableList() 是否为 null 或空集合 | roundInfoDto.tableList | 为空则抛出 ValidateException("排桌不能为空！", 业务码 447) | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L301-L304` |
| 4 | tableList 非空后 | 调用 activityService.getById(activityId) 按主键查询 `xhy_activity` 获取活动与商户 shId | `xhy_activity`, ActivityServiceImpl#getById | activity == null 时抛出 ValidateException("未找到该活动信息！", 业务码 447)；否则取得 shId | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L306-L314`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L882-L885` |
| 5 | activity 存在；其中删除操作仅在 existRoundInfos 非空且对应 tableIds 非空时执行 | 调用 removeBeforeRoundInfo 查询 `xhy_activity_round_info`（shId、activityId、groupId、roundNum、deleted=0），若存在历史轮次记录则批量更新 deleted=true 逻辑删除 `xhy_activity_round_info`，再查询关联 `xhy_activity_round_table` 并调用 removeRoundTableList 与 removeRoundTableUsers 逻辑删除 `xhy_activity_round_table` 与 `xhy_activity_round_table_user` | `xhy_activity_round_info`, `xhy_activity_round_table`, `xhy_activity_round_table_user` | 该轮次历史对阵轮次、排桌及对阵用户记录被标记 deleted=true | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L317`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L383-L429`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L400` |
| 6 | 旧轮次清理完成后 | 调用 SequenceUtils.getLongSequence() 生成雪花 ID，构造 XhyActivityRoundInfo（deleted=false）并调用 roundInfoMapper.insertSelective 插入 `xhy_activity_round_info` | `xhy_activity_round_info`, SequenceUtils#getLongSequence | 生成新轮次记录主键并写入 `xhy_activity_round_info`；若时钟回拨则抛 RuntimeException | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L319-L328`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 7 | 新轮次记录插入后 | 遍历 tableList 校验桌号非空且无重复，利用 SequenceUtils.getLongSequence() 为每桌及桌内 participantInfoList 各参与者生成 ID，分别组装至 insertTableList 与 insertTableUserList | insertTableList, insertTableUserList | tableNum 为 null 抛 ValidateException("桌号不能为空！", 业务码 447)；桌号重复抛 ValidateException("桌号不能重复！", 业务码 447)；否则构建完成待插入排桌与参与者集合 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L330-L370`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 8 | !insertTableList.isEmpty() 时写入排桌；!insertTableUserList.isEmpty() 时写入对阵用户 | 判断集合非空后分别调用 roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys 与 roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys 批量写入 `xhy_activity_round_table` 和 `xhy_activity_round_table_user`，控制器返回 ResponseUtil.ok() | `xhy_activity_round_table`, `xhy_activity_round_table_user` | 完成排桌与用户数据持久化，返回 HTTP 200、业务码 0 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L372-L380`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L215` |

### 5.2 副作用汇总

- **db_write** ``xhy_activity_round_info``：若同活动同组别同轮次存在未删除的历史记录，先通过 roundInfoMapper.batchUpdateSelective 批量逻辑删除（deleted=true、更新 updateTime）；随后通过 roundInfoMapper.insertSelective 插入新的轮次记录。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L317-L328`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L385-L394`）
- **db_write** ``xhy_activity_round_table``：若存在历史轮次且查到对应的桌次记录（tableIds 非空），通过 roundTableMapper.updateByExampleSelective 逻辑删除旧排桌记录（deleted=true）；当 !insertTableList.isEmpty() 时，通过 roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys 批量写入新排桌记录。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L373-L375`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L400-L407`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L383`）
- **db_write** ``xhy_activity_round_table_user``：若存在历史轮次且 shId 与 tableIds 非空，通过 roundTableUserMapper.updateByExampleSelective 逻辑删除旧对阵用户记录（deleted=true）；当 !insertTableUserList.isEmpty() 时，通过 roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys 批量写入新对阵用户记录。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L378-L380`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L408-L409`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L385-L400`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 appId 或 secret → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 处理返回 HTTP 200、业务码 443（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L211-L213`）
- appId == null || appSecret == null → 抛出 NoAuthorityException，返回 HTTP 200、业务码 426（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L32-L34`）
- 未在 zp_open_account 中查到有效的开放平台账号（deleted = 0） → 抛出 ValidateException("非法请求-411")，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L35-L42`）
- 账号配置了 IP 白名单（CollUtil.isNotEmpty(openAccount.getWhiteList())）且客户端 IP 不在白名单中 → 抛出 ValidateException("无访问权限-412")，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L43-L46`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L33`）
- 账号的 shIds 列表为空（CollUtil.isEmpty(openAccount.getShIds())） → 抛出 ValidateException("无访问权限-413")，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L47-L49`）
- tableList == null || tableList.isEmpty() → 抛出 ValidateException("排桌不能为空！")，返回 HTTP 200、业务码 447（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L301-L304`）
- 根据 activityId 未查询到活动记录（activity == null） → 抛出 ValidateException("未找到该活动信息！")，返回 HTTP 200、业务码 447（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L310-L313`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L882-L885`）
- tableList 中某桌的 tableNum == null → 抛出 ValidateException("桌号不能为空！")，返回 HTTP 200、业务码 447（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L334-L336`）
- tableList 中存在重复的 tableNum（HashSet.add 返回 false） → 抛出 ValidateException("桌号不能重复！")，返回 HTTP 200、业务码 447（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L339-L342`）
- 调用 SequenceUtils.getLongSequence() 时检测到系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards.  Refusing to generate id") 并触发事务回滚（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L104`）
- 入参中某桌的 participantInfoList 为 null → for-each 遍历时直接抛出 NullPointerException（代码中未判空）并触发事务回滚（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L354-L355`）
- 事务内任意步骤抛出 Exception（@Transactional(rollbackFor = Exception.class)） → 数据库写入与逻辑删除全部回滚（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L297`）

### 5.4 静态不可判定 / 待核实项

- ActivityRoundInfoDto 及其内部 TableInfo、ParticipantInfo 的 JSR-303 @Validated 校验注解规则未在源码切片中展开，无法静态确定 DTO 字段级约束及校验失败细节。
- 底层 Mapper 方法（如 batchUpdateSelective、batchInsertSelectiveWithoutGeneratedKeys、selectByExampleLimitOne 等）的具体 SQL 与表结构定义未在切片中展开。
- 前置过滤器（安全链白名单、全局 IP+URI 频控与官网关闭开关、请求体缓存与 JSON 参数合并）、参数解析器及 GlobeExceptionHandler、ResponseUtil、RequestContextUtil 的具体实现源码未在切片中展开，仅通过接口行为元信息确认规则与业务码映射。
- SequenceUtils.getNextMill() 与字段初始化（START_STAMP、appId 等）未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_activity_round_info` | 无条件 | `roundInfoMapper.insertSelective(newRoundInfo)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L328` |
| `write` (DML) | `xhy_activity_round_table` | L373 if (!insertTableList.isEmpty()) | `roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertTableList)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L374` |
| `write` (DML) | `xhy_activity_round_table_user` | L378 if (!insertTableUserList.isEmpty()) | `roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertTableUserList)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L379` |
| `read` (SELECT) | `zp_open_account` | 无条件 | `openAccountMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L39` |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L884` |
| `write` (DML) | `xhy_activity_round_info` | 无条件 | `roundInfoMapper.batchUpdateSelective(existRoundInfos)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L394` |
| `read` (SELECT) | `xhy_activity_round_info` | 无条件 | `roundInfoMapper.selectByExample(example)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L428` |
| `read` (SELECT) | `xhy_activity_round_table` | 无条件 | `roundTableMapper.selectByExample(example)` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L417` |
| `write` (DML) | `xhy_activity_round_table` | 无条件 | `roundTableMapper.updateByExampleSelective(deletedRecord,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L382` |
| `write` (DML) | `xhy_activity_round_table_user` | 无条件 | `roundTableUserMapper.updateByExampleSelective(deletedRecord,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L399` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L302 if (tableList == null \|\| tableList.isEmpty()) | `new ValidateException("排桌不能为空！")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L303` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L311 if (activity == null) | `new ValidateException("未找到该活动信息！")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L312` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L334 if (eachTable.getTableNum() == null) | `new ValidateException("桌号不能为空！")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L335` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L340 if (!notSame) | `new ValidateException("桌号不能重复！")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L341` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L32 if (appId == null \|\| appSecret == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L33` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L40 if (openAccount == null) | `new ValidateException("非法请求-411")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L41` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L44 if (CollUtil.isNotEmpty(openAccount.getWhiteList()) && !openAccount.getWhiteList().contains(clientIp)) | `new ValidateException("无访问权限-412")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L47 if (CollUtil.isEmpty(openAccount.getShIds())) | `new ValidateException("无访问权限-413")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L48` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L297`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.thirdPlatform.controller.OpenActivityController#saveActivityRoundInfo(com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto,java.lang.String,java.lang.String)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L209-L216`
- `[L1 service]` `com.shy.open.thirdPlatform.service.impl.OpenThirdServiceImpl#saveActivityRoundInfo(com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto,java.lang.String,java.lang.String)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L296-L381`
- `[L2 service]` `com.shy.db.service.OpenAccountService#check(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L31-L52`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L882-L885`
- `[L2 service]` `com.shy.open.thirdPlatform.service.impl.OpenThirdServiceImpl#removeBeforeRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.util.Date)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L383-L410`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 other]` `com.shy.common.util.IpUtil#getClientIp()` → `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34`
- `[L3 service]` `com.shy.open.thirdPlatform.service.impl.OpenThirdServiceImpl#getRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L420-L429`
- `[L3 service]` `com.shy.open.thirdPlatform.service.impl.OpenThirdServiceImpl#getRoundTable(java.lang.Integer,java.util.List)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/service/impl/OpenThirdServiceImpl.java#L412-L418`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#removeRoundTableList(java.lang.Integer,java.util.List,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L383`
- `[L3 service]` `com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl#removeRoundTableUsers(java.lang.Integer,java.util.List,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L385-L400`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`

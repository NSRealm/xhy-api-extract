# `POST /server/process/getGroupUsersByGroupIds` — getGroupUsersByGroupIds

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0e4df36b47baedc7` |
| 声明路径模板 | `/server/process/getGroupUsersByGroupIds` |
| 解析后路径 | `/server/process/getGroupUsersByGroupIds` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#getGroupUsersByGroupIds(com.shy.common.process.dto.ProcessIdsQueryDto)` |
| 声明返回类型 | `java.util.List<com.shy.common.dto.ProcessGroupUserDto>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L153-L156` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：5） |
| 内部 Feign 调用方 | `ProcessClient.getGroupUsersByGroupIds(com.shy.common.process.dto.ProcessIdsQueryDto)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `queryDto` | `com.shy.common.process.dto.ProcessIdsQueryDto` | 是 | - |  |

#### 请求对象展开：`queryDto` (`com.shy.common.process.dto.ProcessIdsQueryDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `processIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `groupIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `processType` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "array",
  "items": {
    "type": "object",
    "properties": {
      "userId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer"
      },
      "groupId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer"
      },
      "isChecker": {
        "type": [
          "boolean",
          "null"
        ]
      },
      "isLeader": {
        "type": [
          "boolean",
          "null"
        ]
      },
      "username": {
        "type": [
          "string",
          "null"
        ]
      },
      "companyName": {
        "type": [
          "string",
          "null"
        ]
      },
      "mobile": {
        "type": [
          "string",
          "null"
        ]
      },
      "groupName": {
        "type": [
          "string",
          "null"
        ]
      },
      "temporary": {
        "type": [
          "boolean",
          "null"
        ]
      }
    },
    "x-javaType": "com.shy.common.dto.ProcessGroupUserDto"
  }
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /server/process/getGroupUsersByGroupIds 以请求体 ProcessIdsQueryDto（shId+groupIds）批量查询多个流程分组成员，返回 ProcessGroupUserDto 数组。路径位于安全链白名单内跳过认证，请求体经 RequestBodyFilter 缓存后绑定；只读查询 xhy_process_group、xhy_process_group_user 并补充用户信息，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 请求命中安全链白名单完全跳过认证，RequestBodyFilter 缓存并合并 JSON 请求体，避免请求体被重复读取 | /server/process/getGroupUsersByGroupIds, RequestBodyFilter | 请求体可被后续 @RequestBody 绑定 | `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`, `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80` |
| 2 | 无条件（前置校验通过后执行） | @RequestBody 将请求体绑定为 ProcessIdsQueryDto，取 getShId()/getGroupIds() 调用 processTemplateService.getGroupUsersByGroupIds | ProcessIdsQueryDto, processTemplateService.getGroupUsersByGroupIds | 解析出 shId 与 groupIds 后进入成员查询 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L153-L156` |
| 3 | 仅在 L1057 if (CollUtil.isEmpty(groupIds)) 成立时触发 | groupIds 为空时直接返回 Collections.emptyList()，不执行后续查询 | Collections.emptyList | HTTP 200 返回空成员数组 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1056-L1059` |
| 4 | 无条件（前置校验通过后执行） | 通过 getGroupByIds 构造 id IN groupIds 且 deleted=false 条件，执行 groupMapper.selectByExample(example) 读取 xhy_process_group | xhy_process_group, groupMapper.selectByExample | 得到分组实体列表并转为 groupId→分组 映射 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L332-L337` |
| 5 | 无条件（前置校验通过后执行） | 构造 shId 相等、groupId IN groupIds、deleted=0 条件，执行 groupUserMapper.selectByExample(example) 读取 xhy_process_group_user | xhy_process_group_user, groupUserMapper.selectByExample | 返回多个分组的成员关系列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1063-L1066` |
| 6 | 无条件（前置校验通过后执行） | 提取成员 subjectId 去重后调用 userService.getByIds 批量补充用户信息（BatchExecutor 分批执行 userMapper.selectByExample） | userService.getByIds, xhy_user | 得到 userId→用户信息映射 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69` |
| 7 | 无条件（前置校验通过后执行） | 逐条组装 ProcessGroupUserDto（isChecker、isLeader、userId、username、companyName、mobile、groupId、groupName、temporary） | ProcessGroupUserDto | HTTP 200 返回分组成员数组 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1070-L1084` |

### 5.3 边界条件与异常分支

- 请求体中 groupIds 为 null 或空数组 → HTTP 200 返回空成员数组，不执行任何库查询（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1056-L1059`）
- 请求体 groupIds 中无有效成员（分组不存在、已删除或 shId 不匹配） → HTTP 200 返回空成员数组（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1063-L1066`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1070-L1084`）

### 5.4 静态不可判定 / 待核实项

- responses 仅声明 return 分支（HTTP 200），请求体缺失、非法 JSON 或 shId 为 null 时的错误映射未在切片中体现。
- 用户表读取未列入 staticFacts.tablesRead，但源码切片显示会分批读取 XhyUser 补充用户信息。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_group_user` | 无条件 | `groupUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1066` |
| `read` (SELECT) | `xhy_process_group` | 无条件 | `groupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L336` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#getGroupUsersByGroupIds(com.shy.common.process.dto.ProcessIdsQueryDto)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L153-L156`
- `[L1 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getGroupUsersByGroupIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1055-L1085`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getGroupByIds(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L332-L337`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`

# `POST /admin/vote/move` — 修改分组内表决排序

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `68e6aacd9ac347db` |
| 声明路径模板 | `/admin/vote/move` |
| 解析后路径 | `/admin/vote/move` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminVoteController#move(java.lang.Long,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminVoteController.java#L138-L145` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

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
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `sortOrder` | `java.lang.Integer` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改分组内表决排序接口（POST /admin/vote/move），admin_required 主体并受请求签名与 @RequestShId 租户注入约束。先 requireVote 按 id+租户校验表决存在，再断言 groupId 非 0（未分组不可排序），随后按 shId+groupId 取出整组表决并按目标 sortOrder 重排，最后 voteMapper.batchUpdateSelective 批量写回 zp_vote。主要副作用为 zp_vote 批量更新，无事务与远程调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 requireVote(id,shId)：id 为空抛 ValidateException；否则按租户 voteMapper.selectByPrimaryKeyWithTenant(id,shId)（shId 为空回退 selectByPrimaryKey）读取 zp_vote，不存在或已删除抛“表决不存在！” | zp_vote | 取得 ZpVote，否则抛业务异常（业务码 447） | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L131-L141` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error 校验 vote.getGroupId()==0，未分组时抛 ValidateException（表决事项尚未分组，无法排序！） | zp_vote | 抛业务异常（447）或继续取整组数据 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1598-L1599` |
| 3 | 无条件（前置校验通过后执行） | 调用 getVoteListByGroupId(vote.getShId(),vote.getGroupId()) 以 shId、deleted=0、groupId 条件读 zp_vote 并按 sort_order 排序 | zp_vote | 返回同组表决列表（groupId 为空/0 时返回空列表） | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1600`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1610-L1614` |
| 4 | 无条件（前置校验通过后执行） | 调用 arrangeSort(voteList,sortOrder,id) 按目标位置重算整组表决的排序值 | zp_vote | voteList 中各表决 sortOrder 被重新分配 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1601` |
| 5 | 无条件（前置校验通过后执行） | 调用 voteMapper.batchUpdateSelective(voteList) 批量写回 zp_vote 排序字段 | zp_vote | controller 返回 ResponseUtil.ok()，HTTP 200、业务码 0 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1602`, `xhy-api/src/main/java/com/shy/admin/controller/AdminVoteController.java#L143-L144` |

### 5.2 副作用汇总

- **db_write** `zp_vote`：voteMapper.batchUpdateSelective(voteList) 批量更新 zp_vote 同组表决的排序字段（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1602`）

### 5.3 边界条件与异常分支

- id 为空（L132 if (id == null)） → 返回 HTTP 200、业务码 447，抛出 ValidateException“表决不存在！”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L132-L133`）
- 表决不存在或已删除（含跨租户查不到） → 返回 HTTP 200、业务码 447，抛出 ValidateException“表决不存在！”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L137-L138`）
- 表决尚未分组（vote.getGroupId()==0） → 返回 HTTP 200、业务码 447，AssertUtils.error 抛出“表决事项尚未分组，无法排序！”（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1599`）
- 缺少必填参数 id/sortOrder（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换或绑定失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- arrangeSort 的排序算法源码未包含在摘要中，重排边界（首尾/越界）无法静态判定
- voteMapper.batchUpdateSelective 的 XML 片段未给出，批量更新字段与分批策略无法静态判定
- vote.getGroupId() 为 null 时 L1599 的 ==0 比较可能拆箱空指针，异常映射未在摘要中给出
- groupId 为空/0 时提前返回空列表的分支在 L1599 断言后通常不可达，实际覆盖无法静态确认

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_vote` | 无条件 | `voteMapper.batchUpdateSelective(voteList)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1602` |
| `read` (SELECT) | `zp_vote` | 无条件 | `voteMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L135` |
| `read` (SELECT) | `zp_vote` | 无条件 | `voteMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L136` |
| `read` (SELECT) | `zp_vote` | 无条件 | `voteMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1614` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(vote.getGroupId() == 0,"表决事项尚未分组，无法排序！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1599` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 if (id == null) | `new ValidateException("表决不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L133` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L137 if (vote == null \|\| Boolean.TRUE.equals(vote.getDeleted())) | `new ValidateException("表决不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L138` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminVoteController#move(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminVoteController.java#L138-L145`
- `[L1 service]` `com.shy.db.service.impl.VoteServiceImpl#move(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1596-L1603`
- `[L2 service]` `com.shy.db.service.impl.VoteServiceImpl#requireVote(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L128-L141`
- `[L2 service]` `com.shy.db.service.impl.VoteServiceImpl#getVoteListByGroupId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1605-L1615`

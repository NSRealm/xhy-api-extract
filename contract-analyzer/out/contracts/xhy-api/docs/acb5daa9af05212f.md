# `GET /wechatWork/getTicket` — getTicket

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `acb5daa9af05212f` |
| 声明路径模板 | `/wechatWork/getTicket` |
| 解析后路径 | `/wechatWork/getTicket` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.wechatWork.WechatWorkController#getTicket(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L72-L89` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：12） |

> Javadoc: @return 获取ticket

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `query` | `corpId` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": -1
    },
    "errmsg": {
      "const": "企业ID不能为空"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单接口（SecurityConfig 忽略路径，跳过认证与主体校验），仅受全局 IP+URI 频控与 MyBatis 慢 SQL 日志约束。按 corpId 查询 zp_wechat_work 定位企业，为空或不存在时返回业务码 -1；随后读取 Redis 缓存的 agent ticket，缓存缺失时依次获取 suite token、corp token 并调用企业微信 ticket/get 接口生成后回写缓存。最终返回 ticket 与 agentId，成功业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入方法即执行） | 校验入参 corpId：CommonUtil.isBlank(corpId) 为真时直接 ResponseUtil.fail(-1,"企业ID不能为空") | corpId | corpId 为空返回 HTTP 200、业务码 -1；非空继续 | `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L76-L80` |
| 2 | 无条件（前置校验通过后执行） | 调用 wechatWorkService.findByCorpId(corpId)，底层执行 zpWechatWorkMapper.selectByExampleLimitOne(example) 读取 zp_wechat_work（corpId 匹配且 deleted=false） | zp_wechat_work, WechatWorkServiceImpl.findByCorpId | 返回 ZpWechatWork 或 null | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L77-L82` |
| 3 | 仅在查库结果为 wechatWork == null 时触发 | 返回 ResponseUtil.fail(-1,"企业ID不存在")，终止后续 ticket 获取 | WechatWorkController#getTicket | HTTP 200、业务码 -1 | `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L82-L84` |
| 4 | 无条件（企业存在时执行） | 调用 wechatWorkUtil.getTicket(corpId, permanentCode)：以 REDIS_KEY_CROP_TICKET+corpId 为键执行 redisUtil.hasKey/get，命中则直接返回缓存 ticket | Redis REDIS_KEY_CROP_TICKET | 缓存命中直接返回 ticket，不走企业微信 HTTP 调用 | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L313-L318` |
| 5 | 仅在 ticket 缓存未命中（!redisUtil.hasKey(key)）时触发 | 调用 getCorpToken 读取 REDIS_KEY_CROP_TOKEN+corpId 缓存的企业凭证（redisUtil.hasKey/get） | Redis REDIS_KEY_CROP_TOKEN | 缓存命中直接得到 access_token 并用于拼接 ticket/get URL | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L140-L145` |
| 6 | 仅在 corp token 缓存未命中（getCorpToken 的 !redisUtil.hasKey(key)）时触发 | 调用 getSuiteToken()：读 REDIS_KEY_SUITE_TOKEN 缓存，未命中则 getSuiteTicket() 取 REDIS_KEY_SUITE_TICKET 并 POST /cgi-bin/service/get_suite_token，回写缓存 | 企业微信 get_suite_token, Redis REDIS_KEY_SUITE_TOKEN | 返回 suite_access_token；失败为空串 | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L111-L133`, `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L208-L210` |
| 7 | 仅在 corp token 响应包含 access_token（L153 if (resObj.containsKey("access_token"))）成立时触发 | POST https://qyapi.weixin.qq.com/cgi-bin/service/get_corp_token（auth_corpid、permanent_code），并 redisUtil.set(key, token, expires_in) 回写 REDIS_KEY_CROP_TOKEN | 企业微信 get_corp_token, Redis REDIS_KEY_CROP_TOKEN | 企业 access_token 写入缓存并返回 | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L146-L156` |
| 8 | 仅在 ticket 缓存未命中（!redisUtil.hasKey(key)）时触发 | GET https://qyapi.weixin.qq.com/cgi-bin/ticket/get?type=agent_config&access_token=...，由 RestHttpUtil.sendGetRequest 发出并解析 ticket/expires_in | 企业微信 ticket/get, RestHttpUtil.sendGetRequest | 得到 ticket；响应无 ticket 字段时为 null | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L319-L325`, `xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L57-L59` |
| 9 | 仅在 L326 if (CommonUtil.isNotEmpty(ticket)) 成立时触发 | redisUtil.set(key, ticket, expires) 将新 ticket 回写 REDIS_KEY_CROP_TICKET 缓存 | Redis REDIS_KEY_CROP_TICKET | 缓存写入成功（RedisUtil 内部捕获异常返回 false） | `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L326-L329` |
| 10 | 无条件（ticket 生成流程返回后执行） | 组装 result{ticket, agentId} 并 return ResponseUtil.ok(result) | WechatWorkController#getTicket | HTTP 200、业务码 0，data 含 ticket 与 agentId | `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L85-L88`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **cache** `Redis REDIS_KEY_CROP_TICKET、REDIS_KEY_CROP_TOKEN、REDIS_KEY_SUITE_TOKEN、REDIS_KEY_SUITE_TICKET`：读取并回写企业微信 ticket/corp token/suite token 缓存（redisUtil.hasKey/get/set，写值带 expires_in 秒级过期）（`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L313-L332`, `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L111-L133`）
- **other** `企业微信开放平台 HTTP API`：GET /cgi-bin/ticket/get?type=agent_config；POST /cgi-bin/service/get_corp_token、/cgi-bin/service/get_suite_token（RestHttpUtil.sendGetRequest/sendPostRequestJson）（`xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L57-L59`, `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L319-L321`）

### 5.3 边界条件与异常分支

- corpId 为空或全空白 → 返回 HTTP 200、业务码 -1，message 为“企业ID不能为空”，不查库（`xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L78-L80`）
- corpId 在 zp_wechat_work 中不存在或 deleted=true → 返回 HTTP 200、业务码 -1，message 为“企业ID不存在”（`xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L81-L84`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L77-L82`）
- ticket 缓存未命中且企业微信 ticket/get 响应无 ticket 字段 → ticket 为 null，不写 Redis 缓存，接口仍返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L319-L330`）
- get_corp_token 响应不含 access_token → corp token 保持空串继续请求 ticket，接口仍返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L152-L157`）
- Redis hasKey 执行异常 → RedisUtil.hasKey 捕获异常返回 false，降级为企业微信 HTTP 重新获取；RedisUtil.get 仅 finally 释放连接不吞异常（`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L74-L81`）
- 正常返回分支 → ResponseUtil.ok 返回 HTTP 200、业务码 0，data 为 ticket/agentId 组成的 Map（`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`）

### 5.4 静态不可判定 / 待核实项

- 企业微信 HTTP 调用失败或网络异常时 RestTemplate 抛出的异常类型与全局错误码未在 digest 中给出。
- RedisUtil.get 未捕获异常（仅 finally 释放连接），Redis 不可用时的最终响应行为未静态判定。
- REDIS_KEY_SUITE_TICKET 的写入来源不在本接口闭包内，suite_ticket 为空时依赖企业微信侧返回。
- agentId 字段来源未在 digest 中单独说明，仅知来自 ZpWechatWork 实体。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_wechat_work` | 无条件 | `zpWechatWorkMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L81` |

- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L315`); `get` (`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L316`); `set` (`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L327`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L143`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wechatWork.WechatWorkController#getTicket(java.lang.String)` → `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L72-L89`
- `[L1 service]` `com.shy.db.service.impl.WechatWorkServiceImpl#findByCorpId(java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L77-L82`
- `[L1 component]` `com.shy.common.util.WechatWorkUtil#getTicket(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L313-L332`
- `[L2 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`
- `[L2 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L315 if (redisUtil.hasKey(key))`）
- `[L2 component]` `com.shy.common.util.WechatWorkUtil#getCorpToken(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L135-L159`（条件：`L315 else !(redisUtil.hasKey(key))`）
- `[L2 other]` `com.shy.common.util.RestHttpUtil#sendGetRequest(org.springframework.web.client.RestTemplate,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L57-L59`（条件：`L315 else !(redisUtil.hasKey(key))`）
- `[L2 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L326 if (CommonUtil.isNotEmpty(ticket))`）
- `[L3 component]` `com.shy.common.util.WechatWorkUtil#getSuiteToken()` → `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L111-L133`（条件：`L143 else !(redisUtil.hasKey(key))`）
- `[L3 other]` `com.shy.common.util.RestHttpUtil#sendPostRequestJson(org.springframework.web.client.RestTemplate,java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L62-L70`（条件：`L143 else !(redisUtil.hasKey(key))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L4 component]` `com.shy.common.util.WechatWorkUtil#getSuiteTicket()` → `xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L208-L210`（条件：`L116 else !(redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN))`）

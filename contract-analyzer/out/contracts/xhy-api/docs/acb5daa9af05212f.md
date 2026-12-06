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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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

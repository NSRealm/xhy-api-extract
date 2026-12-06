# `GET /superAdmin/open/getMiniApp` — 获取小程序绑定的开放账户下所有的应用

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `ec3efcf0b4dc8e59` |
| 声明路径模板 | `/superAdmin/open/getMiniApp` |
| 解析后路径 | `/superAdmin/open/getMiniApp` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperWxOpenController#getMiniApp(java.lang.String)` |
| 声明返回类型 | `java.util.List<com.shy.common.entity.WxAMPLinkResult>` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxOpenController.java#L127-L131` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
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
| `query` | `appId` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "array",
  "items": {
    "type": "object",
    "properties": {
      "nickname": {
        "type": [
          "string",
          "null"
        ]
      },
      "headImgUrl": {
        "type": [
          "string",
          "null"
        ]
      },
      "appId": {
        "type": [
          "string",
          "null"
        ]
      }
    },
    "x-javaType": "com.shy.common.entity.WxAMPLinkResult"
  }
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：校验超管权限后，根据 appId 获取其微信访问令牌并调用微信 wxamplinkget 接口，解析返回关联的小程序应用列表；微信调用失败或 errcode 非 0 时返回空列表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求 GET /superAdmin/open/getMiniApp | 超管身份鉴权并校验必填参数 appId 后，调用 wxOpenApiService.getMiniApp(appId) | wxOpenApiService | 缺少 appId 返回业务码 443；参数有效则进入 Service 方法 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxOpenController.java#L127-L130` |
| 2 | 进入 WxOpenApiServiceImpl.getMiniApp | 通过 wxOpenService 获取 appId 对应的 accessToken，并向微信 wxamplinkget 接口发起 POST 请求 | wxOpenService, https://api.weixin.qq.com/cgi-bin/wxopen/wxamplinkget | 若抛出 WxErrorException 则捕获并返回空列表 []；否则获得响应字符串 res | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L763-L772` |
| 3 | 成功取得微信接口响应 res | 使用 JSON.parseObject 解析响应字符串并校验 errcode 字段是否为 0 | jsonObject | errcode != 0 时直接返回空列表 [] | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L773-L776` |
| 4 | errcode == 0 | 遍历 wxopens.items 数组，提取 appid、headimg_url、nickname 封装为 WxAMPLinkResult 列表并返回 | WxAMPLinkResult | 返回关联小程序结果列表 List<WxAMPLinkResult>（HTTP 200） | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L777-L788` |

### 5.2 副作用汇总

- **externalHttpCall** `https://api.weixin.qq.com/cgi-bin/wxopen/wxamplinkget`：向微信接口 https://api.weixin.qq.com/cgi-bin/wxopen/wxamplinkget?access_token=%s 发起 HTTP POST 请求（请求体为 null）（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L764-L769`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 appId → 触发参数绑定异常，返回 HTTP 200、业务码 443（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxOpenController.java#L129`）
- 获取 accessToken 或请求微信接口抛出 WxErrorException → 捕获异常并返回空列表 Lists.newArrayList()（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L767-L772`）
- 微信接口返回 JSON 中 errcode 不等于 0 → 返回空列表 Lists.newArrayList()（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L773-L776`）

### 5.4 静态不可判定 / 待核实项

- wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getAccessToken() 与 wxOpenService.post(...) 的底层缓存与超时配置未在切片中展开
- 若微信返回报文缺少 errcode、wxopens 或 items 字段时是否可能触发空指针异常，切片中未见额外判空保护

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperWxOpenController#getMiniApp(java.lang.String)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxOpenController.java#L127-L131`
- `[L1 service]` `com.shy.db.service.impl.WxOpenApiServiceImpl#getMiniApp(java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L762-L789`

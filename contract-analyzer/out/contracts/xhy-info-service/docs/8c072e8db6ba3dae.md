# `GET /admin/infoApp/wechatNews/mpNewsContent` — 根据媒体id获取公众号文章内容

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `8c072e8db6ba3dae` |
| 声明路径模板 | `/admin/${application.prefix}/wechatNews/mpNewsContent` |
| 解析后路径 | `/admin/infoApp/wechatNews/mpNewsContent` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminWechatNewsController#mpNewsContent(java.lang.String,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L65-L70` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `appId` | `java.lang.String` | 是 | - |  |
| `query` | `mediaId` | `java.lang.String` | 是 | - |  |
| `query` | `title` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |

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
      "type": [
        "string",
        "null"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端根据公众号 appId、草稿 mediaId 与文章标题 title 从微信草稿箱接口查询草稿列表，并筛选返回对应文章的正文内容。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | GET /admin/infoApp/wechatNews/mpNewsContent 请求到达且管理端鉴权/验签及必填参数绑定通过 | 接收查询参数 appId、mediaId、title 并调用 wxMaterialService.getNewsByMediaId(appId, mediaId, title) | com.info.controller.admin.AdminWechatNewsController#mpNewsContent, com.info.service.impl.WxMaterialServiceImpl#getNewsByMediaId | 进入 WxMaterialServiceImpl#getNewsByMediaId | `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L65-L68` |
| 2 | 进入 getNewsByMediaId 方法 | 通过 xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId) 获取对应公众号的 WxOpenMpService 实例 | com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService | 获得 WxOpenMpService 实例（具体创建委托给 XhyWechatOpenComponentService） | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L572-L573`, `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38` |
| 3 | 在 try 块内执行草稿查询与标题过滤 | 调用 mpService.getDraftService().getDraft(mediaId) 获取公众号草稿信息，并在 newsItem 流中按 e.getTitle().equals(title) 过滤获取首篇匹配文章 | WxMpDraftService#getDraft, WxMpDraftInfo#getNewsItem | 若存在匹配文章则取 draftArticle.getContent()，否则返回 null；若抛出 WxErrorException 则记录 error 日志并返回 null | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L574-L576` |
| 4 | Service 调用返回后 | 将获取到的文章正文 content（或 null）通过 ResponseUtil.ok(content) 包装返回 | ResponseUtil#ok | 返回 HTTP 200、JSON 业务码 0 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L69` |

### 5.2 副作用汇总

- **external_api** `WeChat MP Draft API (getDraft)`：向微信公众号开放平台接口发起外部只读查询，调用 mpService.getDraftService().getDraft(mediaId) 获取草稿详情（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L573-L575`, `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 appId、mediaId 或 title 时触发参数绑定异常（MissingServletRequestParameterException） → 由 GlobeExceptionHandler 处理，返回 HTTP 200、业务码 443（`xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L67`）
- 调用微信草稿接口抛出 WxErrorException 时 → 捕获异常并记录 error 日志后返回 null，Controller 仍返回 ResponseUtil.ok(null)（HTTP 200、业务码 0）（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L578-L581`, `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L69`）
- 草稿文章列表 draft.getNewsItem() 中不存在标题等于 title 的文章时 → draftArticle 为 null，Service 返回 null，Controller 返回 ResponseUtil.ok(null)（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L576-L577`, `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L69`）

### 5.4 静态不可判定 / 待核实项

- XhyWechatOpenComponentService 及其 getWxMpServiceByAppid(appId) 的内部实现（如令牌读取或微信调用）未在切片中展开。
- WxMpDraftService#getDraft 底层微信 HTTP 请求细节，以及 draft、draft.getNewsItem() 或文章 title 为 null 时是否可能触发空指针异常无法仅凭切片确认。
- ResponseUtil#ok 与 GlobeExceptionHandler 的源码实现未在切片中展开，业务码依据静态契约 responses 描述。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminWechatNewsController#mpNewsContent(java.lang.String,java.lang.String,java.lang.String)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminWechatNewsController.java#L65-L70`
- `[L1 service]` `com.info.service.impl.WxMaterialServiceImpl#getNewsByMediaId(java.lang.String,java.lang.String,java.lang.String)` → `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L571-L582`
- `[L2 service]` `com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService()` → `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`

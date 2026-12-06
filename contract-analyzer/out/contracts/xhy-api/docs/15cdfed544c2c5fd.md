# `GET /admin/api/resetTemplateMsg` — resetTemplateMsg

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `15cdfed544c2c5fd` |
| 声明路径模板 | `/admin/api/resetTemplateMsg` |
| 解析后路径 | `/admin/api/resetTemplateMsg` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.admin.controller.AdminWxMpController#resetTemplateMsg(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L173-L179` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `appId` | `java.lang.String` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/api/resetTemplateMsg 重置指定 appId 公众号的模板消息行业与模板配置。该路径位于 SecurityConfig 安全链白名单，跳过认证与主体校验；appId 为必填查询参数。流程为按 appId 获取 WxMpService，先 setIndustry 设置公众号行业，再 addTemplate 查询已有模板并补充缺失模板，微信 WxErrorException 仅记录日志，最终统一返回 ResponseUtil.ok；不读写数据库、无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定必填查询参数 appId（@RequestParam String appId），由 Spring 参数解析器完成绑定。 | appId | 绑定成功进入后续流程；缺少 appId 时抛 MissingServletRequestParameterException，返回 HTTP 200、业务码 443。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L173-L179`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76` |
| 2 | 无条件（前置校验通过后执行） | 调用 wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId) 获取该公众号的 WxMpService 实例。 | WxMpService, getWxMpServiceByAppid | 得到可操作该公众号的 WxMpService，后续两个配置操作均基于该实例。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L175` |
| 3 | 无条件（前置校验通过后执行） | openFansService.setIndustry(mpService)：构造主行业 PUBLIC_WORKS_NONPROFIT、次行业 INTERMEDIARY_SERVICES 的 WxMpTemplateIndustry，调用 wxMpService.getTemplateMsgService().setIndustry(industry)。 | WxMpTemplateIndustry, setIndustry | 设置公众号模板消息行业；抛 WxErrorException 时记录日志“设置公众号行业失败！”并继续后续流程。 | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L160-L170` |
| 4 | 无条件（前置校验通过后执行） | openFansService.addTemplate(mpService) 内先调 getPrivateTemplate：wxMpService.getTemplateMsgService().getAllPrivateTemplate() 读取公众号已有模板。 | getAllPrivateTemplate, WxMpTemplate | 得到已有模板列表；抛 WxErrorException 时记录日志并返回空列表（Lists.newArrayList()）。 | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L172-L179`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L184` |
| 5 | 仅在 L192 if (!existTmp.contains(wxMpTemplateShortIdEnum.getTitle())) 成立时触发 | 计算已有模板标题集合 existTmp（privateTemplate 为 null 时取空列表），遍历 WxMpTemplateShortIdEnum，对标题不存在的项调用 wxMpService.getTemplateMsgService().addTemplate(shortId) 并记录返回结果。 | WxMpTemplateShortIdEnum, addTemplate | 缺少的模板被逐个新增；循环中抛 WxErrorException 时记录日志（logger.error(e.getMessage())），异常不再上抛。 | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L185-L197`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L198-L200` |
| 6 | 无条件（前置校验通过后执行） | 控制器调用 ResponseUtil.ok() 返回无数据的成功响应。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0（即使微信侧设置失败也只记日志仍返回成功）。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L176-L178`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **other** `微信公众平台模板消息 setIndustry 接口`：通过 wxMpService.getTemplateMsgService().setIndustry(industry) 修改公众号所属行业（主行业 PUBLIC_WORKS_NONPROFIT，次行业 INTERMEDIARY_SERVICES），异常被捕获仅记日志。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L160-L170`）
- **other** `微信公众平台模板消息 addTemplate 接口`：遍历 WxMpTemplateShortIdEnum，对不存在于 getAllPrivateTemplate 结果中的模板调用 addTemplate(shortId) 新增公众号模板消息模板，异常被捕获仅记日志。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L191-L200`）

### 5.3 边界条件与异常分支

- 请求未提供必填查询参数 appId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException -> GlobeExceptionHandler）。（`xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L174`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- setIndustry 调用微信接口抛出 WxErrorException → 记录 error 日志“设置公众号行业失败！”，异常被吞掉，流程继续执行 addTemplate，最终仍返回 HTTP 200、业务码 0。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L165-L169`）
- getAllPrivateTemplate 调用抛出 WxErrorException → 记录 error 日志后返回空模板列表，按“全部模板都缺失”继续补模板流程。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L172-L179`）
- addTemplate 循环内调用微信接口抛出 WxErrorException → 记录 error 日志后结束循环，不再上抛，最终返回 HTTP 200、业务码 0。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L198-L200`, `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L178`）

### 5.4 静态不可判定 / 待核实项

- WxMpTemplateShortIdEnum 的枚举项数量与各 shortId 具体值未在 digest 中给出，实际补哪些模板无法静态确定。
- getWxMpServiceByAppid 在 appId 无效或公众号未授权时的返回与异常类型（是否 WxErrorException）无法静态判定。
- setIndustry 与 addTemplate 均吞掉 WxErrorException，调用方无法感知微信侧是否真正设置成功。
- getAllPrivateTemplate 失败时返回空列表，可能导致对全部枚举模板重复调用 addTemplate，微信侧是否去重未知。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminWxMpController#resetTemplateMsg(java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L173-L179`
- `[L1 service]` `com.shy.db.service.impl.WxOpenFansServiceImpl#setIndustry(me.chanjar.weixin.mp.api.WxMpService)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L160-L170`
- `[L1 service]` `com.shy.db.service.impl.WxOpenFansServiceImpl#addTemplate(me.chanjar.weixin.mp.api.WxMpService)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L181-L201`
- `[L2 service]` `com.shy.db.service.impl.WxOpenFansServiceImpl#getPrivateTemplate(me.chanjar.weixin.mp.api.WxMpService)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L172-L179`

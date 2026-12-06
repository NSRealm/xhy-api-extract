# `GET /pcWeb/infoApp/setting/globalSetting` — 获取全局配置

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `bb8ea1d2f9955afb` |
| 声明路径模板 | `/pcWeb/${application.prefix}/setting/globalSetting` |
| 解析后路径 | `/pcWeb/infoApp/setting/globalSetting` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.info.controller.pcweb.PcWebSettingController#globalSetting(com.info.entity.bo.XhyWebDomainSiteBo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L56-L61` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.domain-mapping-info` | 为 xhy-info-service 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（XhyWebDomainSiteBo），逻辑与 xhy-api 版一致但直连本地 XhyWebDomainSiteDao，未找到站点时错误文案为「未找到协会信息！」。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `site` | `pcWeb.domainShId` | 是 | `com.info.entity.bo.XhyWebDomainSiteBo` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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
      "properties": {
        "id": {
          "type": [
            "integer",
            "null"
          ]
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "siteId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "站点id"
        },
        "webType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "网站类型：0 中文网站 1 英文网站"
        },
        "themeColor": {
          "type": [
            "string",
            "null"
          ],
          "description": "全局主题色"
        },
        "subColor": {
          "type": [
            "string",
            "null"
          ],
          "description": "辅助色"
        },
        "articleShowType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "列表展示形式 1标题+配图 2纯标题"
        },
        "menuAside": {
          "type": [
            "integer",
            "null"
          ],
          "description": "菜单位置 1左侧 2右侧"
        },
        "menuStyleType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "菜单样式"
        },
        "floatImage": {
          "type": [
            "string",
            "null"
          ],
          "description": "右侧悬浮图"
        },
        "floatLink": {
          "type": [
            "string",
            "null"
          ],
          "description": "悬浮图链接"
        },
        "floatType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "悬浮方式 1固定右侧 2首页漂浮"
        },
        "appletCodeSwitch": {
          "type": [
            "integer",
            "null"
          ],
          "description": "官网小程序图片开关"
        },
        "globalBgImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "页面背景图"
        },
        "titleBackImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "模块标题背景图"
        },
        "titleStyle": {
          "type": [
            "integer",
            "null"
          ],
          "description": "模块标题样式"
        },
        "moduleStyle": {
          "type": [
            "string",
            "null"
          ],
          "description": "模块样式"
        },
        "openGrayStyle": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否启用全局调灰样式"
        },
        "showForeword": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否显示前言摘要"
        },
        "toppingColor": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否置顶变黑"
        },
        "flipSpeed": {
          "type": [
            "integer",
            "null"
          ],
          "description": "轮播滚动时间间隔"
        },
        "themeWidth": {
          "type": [
            "integer",
            "null"
          ],
          "description": "首页宽度"
        },
        "viewDisplay": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "浏览量隐藏 0隐藏 1不隐藏"
        },
        "allowCopy": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否允许复制：true允许，false禁止选择复制并拦截F12"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        }
      },
      "x-javaType": "com.info.entity.bo.XhyWebGlobalBo"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：PC 官网获取站点全局配置接口：匿名白名单放行，经频控、官网开关与签名校验后，通过 @DomainMapping 注入站点上下文，按 shId 与 siteId 查询单条 XhyWebGlobal 全局配置并返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 GET /pcWeb/infoApp/setting/globalSetting 请求 | 入口横切处理：路径匹配 /pcWeb/** 跳过安全链认证与主体校验，经过全局 IP+URI 频控与官网关闭开关过滤器、请求签名校验与防重放，并通过 @DomainMapping 解析域名映射注入站点对象 site（XhyWebDomainSiteBo） | PcWebSettingController#globalSetting | 获得当前站点信息 site（包含 shId 与 id）；若上下文注入缺失则抛出 NoAuthorityException 返回 426 | `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L56-L58` |
| 2 | site 注入成功 | 调用 webService.getGlobalSetting(site.getShId(), site.getId()) -> globalDao.getGlobalSetting(shId, siteId)，使用 LambdaQueryWrapper<XhyWebGlobal> 按 shId 与 siteId 条件调用 selectLimitOne(wrapper) 查询单条全局配置 | XhyWebSettingServiceImpl#getGlobalSetting, XhyWebGlobalDaoImpl#getGlobalSetting | 返回 XhyWebGlobalBo 对象或 null | `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L59`, `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L77-L80`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebGlobalDaoImpl.java#L22-L27` |
| 3 | 查询完成 | 调用 ResponseUtil.ok(globalSetting) 返回查询结果 | ResponseUtil.ok | 返回 HTTP 200、businessCode 0 的 JSON 响应 | `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L60` |

### 5.3 边界条件与异常分支

- @DomainMapping 上下文注入 site 缺失抛出 NoAuthorityException → 由 GlobeExceptionHandler 捕获并返回 HTTP 200、businessCode 426（`xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L58`）
- 未查到对应 shId 与 siteId 的全局配置记录 → selectLimitOne 返回 null，接口返回 ResponseUtil.ok(null)（HTTP 200、businessCode 0）（`xhy-info-service/src/main/java/com/info/dao/impl/XhyWebGlobalDaoImpl.java#L23-L27`, `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L59-L60`）

### 5.4 静态不可判定 / 待核实项

- XhyWebGlobal 实体对应的数据库物理表名及 selectLimitOne 底层实现未在 staticFacts 与源码切片中展开。
- @DomainMapping 解析站点及全局 IP+URI 频控/官网关闭开关过滤器的具体拦截逻辑未在切片中展开。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.pcweb.PcWebSettingController#globalSetting(com.info.entity.bo.XhyWebDomainSiteBo)` → `xhy-info-service/src/main/java/com/info/controller/pcweb/PcWebSettingController.java#L56-L61`
- `[L1 service]` `com.info.service.impl.XhyWebSettingServiceImpl#getGlobalSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L77-L80`
- `[L2 service]` `com.info.dao.impl.XhyWebGlobalDaoImpl#getGlobalSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebGlobalDaoImpl.java#L22-L27`

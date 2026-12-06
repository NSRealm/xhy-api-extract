# `POST /info/server/wxMaterial/initMenu` — initMenu

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `aedd9c6eef45e2d8` |
| 声明路径模板 | `/info/server/wxMaterial/initMenu` |
| 解析后路径 | `/info/server/wxMaterial/initMenu` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.info.server.WxMaterialServer#initMenu(java.lang.String)` |
| 声明返回类型 | `java.lang.Integer` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/server/WxMaterialServer.java#L29-L33` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：5） |
| 内部 Feign 调用方 | `WxMaterialClient.initMenu(java.lang.String)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `appId` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "integer",
    "null"
  ]
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /info/server/wxMaterial/initMenu 为白名单接口（跳过认证与主体校验）。根据 appId 从微信拉取当前公众号菜单配置并转换后，先删除 xhy_wx_mp_menu 表中该 mpAppId 的旧菜单，再批量插入新菜单，随后调用微信 menuCreate 接口重建菜单，最后返回整型 1（HTTP 200）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 POST /info/server/wxMaterial/initMenu 请求（命中 /**/server/** 安全链白名单跳过认证与主体校验，且经请求体缓存与 JSON 参数合并过滤器处理） | 接收请求参数 appId（非必填），调用 wxMaterialService.initMenu(appId) | com.info.server.WxMaterialServer#initMenu, WxMaterialService.initMenu | 进入微信菜单初始化流程；若发生 WxErrorException 则向上抛出 | `xhy-info-service/src/main/java/com/info/server/WxMaterialServer.java#L29-L33` |
| 2 | 进入 WxMaterialServiceImpl.initMenu | 通过 xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getMenuService().getSelfMenuInfo() 获取微信当前菜单配置，并将主按钮与子按钮转换为 menuBoList（主菜单 no 从 1 递增） | com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService, WxMpMenuService.getSelfMenuInfo | 生成层级菜单 BO 列表 menuBoList；若微信接口调用失败则抛出 WxErrorException | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L603-L624`, `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38` |
| 3 | menuBoList 转换完成 | 调用 saveMenu(menuBoList, appId) 并首先执行 wxMpMenuDao.deleteMenuByMpAppId(mpAppId)，按 mpAppId 等值条件调用 this.remove(wrapper) 删除表 xhy_wx_mp_menu 中的旧菜单 | xhy_wx_mp_menu, com.info.dao.impl.XhyWxMpMenuDaoImpl#deleteMenuByMpAppId | 删除 xhy_wx_mp_menu 表中该 mpAppId 下的全部历史菜单记录 | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L626`, `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L643-L645`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWxMpMenuDaoImpl.java#L28-L33` |
| 4 | 旧菜单删除完成后 | 为主菜单与子菜单填充 id=null、时间、mpAppId、parentNo、no 及 key（mpAppId + "menu_no:" + no），合并全部子菜单与主菜单后调用 wxMpMenuDao.batchInsert(subMenus) 批量写入表 xhy_wx_mp_menu | xhy_wx_mp_menu, wxMpMenuDao.batchInsert | 完成新菜单全量记录向 xhy_wx_mp_menu 表的批量插入 | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L646-L669` |
| 5 | 数据库批量插入完成后 | 遍历 subMenus（跳过 parentNo > 0 项，为主菜单及其子菜单拷贝属性组装 WxMenu），调用 menuService.menuCreate(wxMenu) 向微信重建菜单 | WxMpMenuService.menuCreate, WxMenu | 微信菜单创建成功则返回控制器并返回 Integer 值 1（HTTP 200 JSON）；失败则抛出 WxErrorException | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L671-L696`, `xhy-info-service/src/main/java/com/info/server/WxMaterialServer.java#L31-L32` |

### 5.2 副作用汇总

- **database_write** `xhy_wx_mp_menu`：先按 mpAppId 删除 xhy_wx_mp_menu 表中原有的菜单记录（wxMpMenuDao.deleteMenuByMpAppId -> remove），再将新构建的主菜单与子菜单批量插入 xhy_wx_mp_menu 表（wxMpMenuDao.batchInsert）（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L645`, `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L669`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWxMpMenuDaoImpl.java#L28-L33`）
- **external_api** `WxMpMenuService (getSelfMenuInfo / menuCreate)`：通过 xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getMenuService() 调用微信接口读取公众号自定义菜单（getSelfMenuInfo）并在入库后调用 menuCreate 重建菜单（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L605-L607`, `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L671-L695`, `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`）

### 5.3 边界条件与异常分支

- 调用微信获取菜单或创建菜单接口抛出 WxErrorException → 异常直接沿调用链向上抛出；由于 staticFacts.transactions 为空且切片中未见事务注解，若 menuCreate 失败，已完成对 xhy_wx_mp_menu 的删除与批量插入在无外层事务包裹时不会自动回滚（`xhy-info-service/src/main/java/com/info/server/WxMaterialServer.java#L30-L31`, `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L643-L695`）
- initMenu 中子菜单 lambda（L618）调用的是 menuBo.setAppId(appId) 而非 sub.setAppId(appId) → 子菜单对象 sub 的 appId 字段未在构建阶段设置（后续在 saveMenu 中统一设置了 mpAppId）（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L615-L620`, `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L659`）
- selfMenuInfo 或 selfMenuInfo.getButtons() 为 null → L609 直接调用 getButtons().stream()，可能触发 NullPointerException（`xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L607-L609`）

### 5.4 静态不可判定 / 待核实项

- 控制器方法声明抛出 WxErrorException，异常被全局异常处理器转换后的 HTTP 状态码或业务错误码未在当前切片中展开。
- wxMpMenuDao.batchInsert(subMenus)、XhyWechatOpenComponentService 以及 XhyWxMpMenuBo.copyFrom 的底层实现代码未在当前源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_wx_mp_menu` | 无条件 | `wxMpMenuDao.batchInsert(subMenus)` | `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L669` |
| `write` (DML) | `xhy_wx_mp_menu` | 无条件 | `this.remove(wrapper)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyWxMpMenuDaoImpl.java#L32` |


**调用链源码切片索引**：

- `[L0 controller]` `com.info.server.WxMaterialServer#initMenu(java.lang.String)` → `xhy-info-service/src/main/java/com/info/server/WxMaterialServer.java#L29-L33`
- `[L1 service]` `com.info.service.impl.WxMaterialServiceImpl#initMenu(java.lang.String)` → `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L603-L627`
- `[L2 service]` `com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService()` → `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`
- `[L2 service]` `com.info.service.impl.WxMaterialServiceImpl#saveMenu(java.util.List,java.lang.String)` → `xhy-info-service/src/main/java/com/info/service/impl/WxMaterialServiceImpl.java#L643-L696`
- `[L3 service]` `com.info.dao.impl.XhyWxMpMenuDaoImpl#deleteMenuByMpAppId(java.lang.String)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWxMpMenuDaoImpl.java#L28-L33`

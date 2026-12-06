# `POST /superAdmin/infoApp/webSetting/copySite` — 复制站点

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `acaace9e5d00aeed` |
| 声明路径模板 | `/superAdmin/${application.prefix}/webSetting/copySite` |
| 解析后路径 | `/superAdmin/infoApp/webSetting/copySite` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.info.controller.superAdmin.SuperAdminWebSettingController#copySite(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L44-L49` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `copySiteId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：在事务中将指定站点 copySiteId 及其全局、页脚、页头、模块和子模块配置复制生成属于目标 shId 的新站点。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求到达 POST /superAdmin/infoApp/webSetting/copySite 且参数绑定通过 | 接收必填参数 shId 和 copySiteId，调用开启了 @Transactional(rollbackFor = Exception.class) 的 wbDomainSiteService.copySite(shId, copySiteId) | WbDomainSiteServiceImpl#copySite | 在事务上下文中开始复制站点 | `xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L44-L47`, `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L252-L254` |
| 2 | 进入 WbDomainSiteServiceImpl#copySite | 调用 domainSiteDao.getById(copySiteId) 从 xhy_web_domain_site 读取原站点 copySite 及 copySiteShId，重置 shId、mainSite=false、id=null、domain=""、createTime 为当前时间后，调用 domainSiteDao.save(copySite) 写入 xhy_web_domain_site 生成新站点 siteId | xhy_web_domain_site, domainSiteDao.getById, domainSiteDao.save | 完成新站点主记录入库并获得 copySite.getId() | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L255-L262` |
| 3 | 新站点主记录保存完成 | 调用 xhyWebSettingService.copySiteSetting(shId, copySite.getId(), copySiteId, copySiteShId)，依次通过 globalDao.getGlobalSetting、footDao.getFootSetting、headDao.getHeadSetting 与 moduleDao.getModules(..., null, 0) 读取原站点配置和一级模块，并清空主键 id、更新 createTime/shId/siteId | XhyWebSettingServiceImpl#copySiteSetting | 准备就绪新站点的全局、页脚、页头与一级模块数据 | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L264`, `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L486-L503`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebGlobalDaoImpl.java#L22-L27`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebFootDaoImpl.java#L22-L27`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebHeadDaoImpl.java#L22-L27`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebModuleDaoImpl.java#L26-L38` |
| 4 | 遍历 modules 列表，且子模块仅在 e.getShowType() == 0 时触发 | 遍历一级模块并调用 moduleDao.save(e) 写入 xhy_web_module 表；当 e.getShowType() == 0 时，查询原模块下子模块、重置属性并关联新 parentId 后调用 moduleDao.batchInsert(subModules) 批量写入 xhy_web_module 表 | xhy_web_module, moduleDao.save, moduleDao.batchInsert | 完成一级模块及对应子模块写入 xhy_web_module | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L505-L523` |
| 5 | 模块复制循环结束且无异常 | 依次调用 footDao.save(footSetting)、headDao.save(headSetting)、globalDao.save(globalSetting) 分别写入 xhy_web_foot、xhy_web_head、xhy_web_global 表，最终返回 ResponseUtil.ok() | xhy_web_foot, xhy_web_head, xhy_web_global | 事务提交，返回 HTTP 200、业务码 0 | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L525-L527`, `xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L48` |

### 5.2 副作用汇总

- **db_write** `xhy_web_domain_site`：调用 domainSiteDao.save(copySite) 向 xhy_web_domain_site 表插入复制后的新站点记录（重置 shId、mainSite=false、domain=""、createTime）（`xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L257-L262`）
- **db_write** `xhy_web_module`：遍历一级模块调用 moduleDao.save(e) 写入 xhy_web_module；当 e.getShowType() == 0 时调用 moduleDao.batchInsert(subModules) 批量插入子模块到 xhy_web_module（`xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L505-L523`）
- **db_write** `xhy_web_foot`：调用 footDao.save(footSetting) 向 xhy_web_foot 表写入复制后的页脚配置（`xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L525`）
- **db_write** `xhy_web_head`：调用 headDao.save(headSetting) 向 xhy_web_head 表写入复制后的页头配置（`xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L526`）
- **db_write** `xhy_web_global`：调用 globalDao.save(globalSetting) 向 xhy_web_global 表写入复制后的全局配置（`xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L527`）

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或 copySiteId → 由 GlobeExceptionHandler 捕获 MissingServletRequestParameterException，返回 HTTP 200、业务码 443（`xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L46`）
- 参数类型转换或校验失败 → 由 GlobeExceptionHandler 返回 HTTP 200、业务码 445（`xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L46`）
- 原站点 copySite 或全局/页脚/页头配置记录为 null → 代码未判空，调用 setter/getter 时将抛出 NullPointerException，并因 @Transactional(rollbackFor = Exception.class) 触发事务回滚（`xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L255-L256`, `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L488-L503`）
- 一级模块 e.getShowType() == 0 与非 0 分支 → 等于 0 时额外查询并批量插入子模块；不等于 0 时不复制子模块（`xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L512-L522`）

### 5.4 静态不可判定 / 待核实项

- 各 DAO 的 save/getById/batchInsert 底层实现细节、e.getShowType() 为 null 时的拆箱行为，以及 subModules 为空列表时 moduleDao.batchInsert 的具体 SQL 行为未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_web_domain_site` | 无条件 | `domainSiteDao.getById(copySiteId)` | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L255` |
| `write` (DML) | `xhy_web_domain_site` | 无条件 | `domainSiteDao.save(copySite)` | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L262` |
| `write` (DML) | `xhy_web_module` | 无条件 | `moduleDao.save(e)` | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L511` |
| `write` (DML) | `xhy_web_module` | L512 if (e.getShowType() == 0) | `moduleDao.batchInsert(subModules)` | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L521` |
| `write` (DML) | `xhy_web_foot` | 无条件 | `footDao.save(footSetting)` | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L525` |
| `write` (DML) | `xhy_web_head` | 无条件 | `headDao.save(headSetting)` | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L526` |
| `write` (DML) | `xhy_web_global` | 无条件 | `globalDao.save(globalSetting)` | `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L527` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L253`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.superAdmin.SuperAdminWebSettingController#copySite(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/superAdmin/SuperAdminWebSettingController.java#L44-L49`
- `[L1 service]` `com.info.service.impl.WbDomainSiteServiceImpl#copySite(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L252-L265`
- `[L2 service]` `com.info.service.impl.XhyWebSettingServiceImpl#copySiteSetting(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L486-L529`
- `[L3 service]` `com.info.service.impl.XhyWebSettingServiceImpl#getGlobalSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L77-L80`
- `[L3 service]` `com.info.service.impl.XhyWebSettingServiceImpl#getFootSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L87-L90`
- `[L3 service]` `com.info.service.impl.XhyWebSettingServiceImpl#getHeadSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L82-L85`
- `[L3 service]` `com.info.service.impl.XhyWebSettingServiceImpl#getModules(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/XhyWebSettingServiceImpl.java#L139-L142`
- `[L4 service]` `com.info.dao.impl.XhyWebGlobalDaoImpl#getGlobalSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebGlobalDaoImpl.java#L22-L27`
- `[L4 service]` `com.info.dao.impl.XhyWebFootDaoImpl#getFootSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebFootDaoImpl.java#L22-L27`
- `[L4 service]` `com.info.dao.impl.XhyWebHeadDaoImpl#getHeadSetting(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebHeadDaoImpl.java#L22-L27`
- `[L4 service]` `com.info.dao.impl.XhyWebModuleDaoImpl#getModules(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebModuleDaoImpl.java#L26-L38`

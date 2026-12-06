# `POST /admin/homeIcon/create` — 创建工具栏

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dd53cecdd9011ecc` |
| 声明路径模板 | `/admin/homeIcon/create` |
| 解析后路径 | `/admin/homeIcon/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminHomeIconController#create(com.shy.db.dto.HomeIconDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L76-L81` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：5） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `homeIcon` | `com.shy.db.dto.HomeIconDto` | 是 | - |  |

#### 请求对象展开：`homeIcon` (`com.shy.db.dto.HomeIconDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `typeName` | `java.lang.String` | 否 | - |  |
| `pagePath` | `java.lang.String` | 否 | - |  |
| `imageUrl` | `java.lang.String` | 否 | - |  |
| `online` | `java.lang.Boolean` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `iconName` | `java.lang.String` | 否 | - |  |
| `iconType` | `java.lang.Integer` | 否 | - |  |
| `location` | `java.lang.Integer` | 否 | - |  |
| `disclaimer` | `java.lang.String` | 否 | - |  |
| `iconClass` | `java.lang.String` | 否 | - |  |
| `subjectId` | `java.lang.Long` | 否 | - | 工具栏绑定的主体id |
| `otherSet` | `com.shy.common.dto.IconOtherSet` | 是 | NotNull |  |
| `otherSet.showType` | `java.lang.Integer` | 否 | - |  |
| `otherSet.powerType` | `java.lang.String` | 否 | - | h5跳转进入权限 visitor - 访客 user - 用户 |
| `otherSet.val` | `java.lang.String` | 否 | - |  |
| `otherSet.groupType` | `java.lang.String` | 否 | - | 会员名录（单位会员）：分类展示 none / industry / tag |
| `otherSet.memberTagGroupIds` | `java.util.List<java.lang.Integer>` | 否 | - | 会员名录（单位会员 + 会员标签）：限定展示的一级标签分组 id；空或空列表表示展示全部分组 |
| `otherSet.wxFinderUserNameId` | `java.lang.String` | 否 | - |  |
| `otherSet.wxOfficialAccountId` | `java.lang.String` | 否 | - |  |
| `otherSet.wxStoreAppId` | `java.lang.String` | 否 | - | 微信小店ID |
| `otherSet.valList` | `java.util.List<java.lang.String>` | 否 | - |  |
| `otherSet.appId` | `java.lang.String` | 否 | - |  |
| `otherSet.appPath` | `java.lang.String` | 否 | - |  |
| `otherSet.liveType` | `java.lang.Integer` | 否 | - | 直播工具项：1 视频号、2 直播小程序、3 腾讯会议 APP、4 腾讯会议小程序 |
| `otherSet.meetingNo` | `java.lang.String` | 否 | - |  |
| `otherSet.album` | `java.lang.String` | 否 | - |  |
| `otherSet.orientation` | `java.lang.String` | 否 | - |  |
| `otherSet.albumId` | `java.lang.Integer` | 否 | - |  |
| `otherSet.albumType` | `java.lang.Integer` | 否 | - |  |
| `otherSet.tabDisplayType` | `java.lang.Integer` | 否 | - | tab展现方式 |
| `otherSet.canHideImg` | `java.lang.Boolean` | 否 | - | 是否隐藏文章配图 |
| `otherSet.serviceShowType` | `java.lang.Integer` | 否 | - | 服务窗口展示类型  1列表 2分类 |
| `otherSet.canHideSearch` | `java.lang.Boolean` | 否 | - |  |
| `otherSet.webUrl` | `java.lang.String` | 否 | - |  |
| `otherSet.columnWidth` | `java.lang.Integer` | 否 | - | 左侧栏目字数 |
| `otherSet.tagId` | `java.lang.Integer` | 否 | - | 专家风采只显示某一具体分类,相册视频，电子会刊等筛选用，tagId：分类标签id |
| `otherSet.certType` | `java.lang.Integer` | 否 | - |  |
| `otherSet.categorySnOptions` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `otherSet.toolbarPurview` | `java.lang.Integer` | 否 | - | 工具栏权限 |
| `otherSet.activityPermission` | `java.lang.String` | 否 | - | 活动工具栏显示权限：none 不限制、registered 已报名、checkedIn 已签到、checkedOut 已签退 |
| `otherSet.categorySn` | `java.lang.Integer` | 否 | - | 收纳盒绑定栏目 |
| `otherSet.customerPath` | `java.lang.String` | 否 | - | 自定义跳转路径 |
| `otherSet.branchShowType` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `xhy_home_icon` | L100 else !(homeIcon.getSortOrder() == null) | `homeIconMapper.updateSortByAdd(homeIcon.getShId(),homeIcon.getSortOrder(),homeIcon.getLocation(),homeIcon.getSubjectId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L103` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyHomeIconMapper.xml#L28-38` |
| `write` (DML) | `xhy_home_icon` | 无条件 | `homeIconMapper.insertSelective(icon)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_home_icon` | L100 if (homeIcon.getSortOrder() == null) | `homeIconMapper.getMaxSort(shId,location,subjectId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L376` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyHomeIconMapper.xml#L50-60` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L121 if (subjectToolbar && subjectId == null) | `new ValidateException("主体id不能为空！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L122` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L126 if (HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location) && isToolbarContainerType(...) | `new ValidateException("活动模板工具栏不支持收纳盒/小程序盒子！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L128` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L91`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminHomeIconController#create(com.shy.db.dto.HomeIconDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L76-L81`
- `[L1 service]` `com.shy.db.service.impl.HomeIconServiceImpl#create(com.shy.db.dto.HomeIconDto)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L90-L108`
- `[L2 service]` `com.shy.db.service.impl.HomeIconServiceImpl#checkHomeIcon(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L110-L130`
- `[L2 service]` `com.shy.db.service.impl.HomeIconServiceImpl#getMaxSort(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L375-L377`（条件：`L100 if (homeIcon.getSortOrder() == null)`）
- `[L3 service]` `com.shy.db.service.impl.HomeIconServiceImpl#isToolbarContainerType(java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L294-L302`

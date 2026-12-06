# `POST /admin/album_photo/update` — update

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9a02c7ce1cfc31eb` |
| 声明路径模板 | `/admin/album_photo/update` |
| 解析后路径 | `/admin/album_photo/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminAlbumPhotoController#update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L74-L84` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `modelAttribute` | `photo` | `com.shy.db.entity.TkAlbumPhoto` | 否 | - |  |

#### 请求对象展开：`photo` (`com.shy.db.entity.TkAlbumPhoto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - | 主键 |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `albumId` | `java.lang.Integer` | 否 | - | 相册的主键id |
| `thumbImg` | `java.lang.String` | 否 | - | 照片缩略图 |
| `photo` | `java.lang.String` | 否 | - | 照片的URL |
| `subTitle` | `java.lang.String` | 否 | - | 每张照片的小标题 |
| `type` | `java.lang.Integer` | 否 | - | 类型,1表示图片，2表示视频 |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `online` | `java.lang.Integer` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `title` | `java.lang.String` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端更新单张照片（POST /admin/album_photo/update），需管理端主体登录，受 SecurityConfig 管理端鉴权及 Bearer 令牌、内网免登、请求签名、@RequestShId 租户注入等横切约束。控制器先校验 photo.id，再调用 albumPhotoService.update：按 shId 校验照片归属（并校验改挂的目标相册归属），回填租户后 selective 更新 zp_album_photo；当更新成功且照片被置为下线时重算相册在线照片数，为 0 则把 zp_album.publishStatus 置 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 校验 modelAttribute 参数 photo 的 id，若为 null 直接返回 ResponseUtil.badArgument()，不进入服务层。 | TkAlbumPhoto | id 为空返回 HTTP 200、业务码 443；否则调用 albumPhotoService.update(photo, shId)。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L74-L84` |
| 2 | 仅在 L173 if (shId != null) 成立时触发 | 调用 photoMapper.selectByPrimaryKeyWithTenant(id,shId) 校验照片归属，照片为空或 deleted=1 时抛出 ValidateException（照片不存在！）。 | zp_album_photo | 校验通过则继续；照片不存在返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L313`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315` |
| 3 | 仅在 L176 if (photo.getAlbumId() != null) 成立时触发 | 调用 albumMapper.selectByPrimaryKeyWithTenant(albumId,shId) 校验目标相册归属，为空或 deleted=1 抛出 ValidateException（相册不存在！），随后 photo.setShId(shId)。 | zp_album | 校验通过则强制使用登录租户；相册不存在返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L324`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326` |
| 4 | 无条件（前置校验通过后执行） | 执行 photoMapper.updateByPrimaryKeySelective(photo) 更新 zp_album_photo 记录。 | zp_album_photo | 返回受影响行数 num；控制器仅在 num==1 时继续判定是否联动相册。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L181` |
| 5 | 仅在 L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null) 成立时触发 | 调用 getOnlineCountByAlbumId：photoMapper.selectCountByExample(example) 统计 zp_album_photo 中 albumId 相同、deleted=0、online=1 的记录数。 | zp_album_photo | 得到相册当前在线照片数 onlineCount。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L349`, `xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L80-L82` |
| 6 | 仅在 L434 if (onlineCount == 0) 成立时触发 | 构造 TkAlbum 并执行 albumMapper.updateByPrimaryKeySelective(album)，将 zp_album.publishStatus 置 0。 | zp_album | 相册无在线照片时取消发布；否则不改写 zp_album。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L438` |

### 5.2 副作用汇总

- **db_write** `zp_album_photo`：photoMapper.updateByPrimaryKeySelective(photo) 更新照片记录（含 shId、albumId、online 等非空字段）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L181`）
- **db_write** `zp_album`：albumMapper.updateByPrimaryKeySelective(album) 将 zp_album.publishStatus 置 0（仅在 onlineCount==0 时）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L438`）

### 5.3 边界条件与异常分支

- photo.id 为空 → 返回 HTTP 200、业务码 443（badArgument）（`xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L74-L84`）
- 照片不存在或已逻辑删除（requirePhoto） → 返回 HTTP 200、业务码 447（ValidateException 照片不存在！）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315`）
- 照片改挂的目标相册不存在或已逻辑删除（requireAlbum） → 返回 HTTP 200、业务码 447（ValidateException 相册不存在！）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326`）
- shId 为 null（租户上下文未注入） → 跳过归属校验与 shId 回填，直接对请求参数执行 selective 更新（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L170-L182`）
- @RequestShId 上下文注入缺失抛出 NoAuthorityException → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 实际更新的字段集合由 Mapper XML 与实体非空判断决定，digest 未展开。
- 在线照片统计条件仅含 albumId/deleted/online，不含 shId，跨租户计数风险无法静态排除。
- albumService.updateOnlineWithPhotoCount 只处理 onlineCount==0 的分支，其它状态无补偿逻辑。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_album_photo` | 无条件 | `photoMapper.updateByPrimaryKeySelective(photo)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L181` |
| `write` (DML) | `zp_album` | L434 if (onlineCount == 0) | `albumMapper.updateByPrimaryKeySelective(album)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L438` |
| `read` (SELECT) | `zp_album_photo` | L173 if (shId != null) | `photoMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L313` |
| `read` (SELECT) | `zp_album` | L176 if (photo.getAlbumId() != null) | `albumMapper.selectByPrimaryKeyWithTenant(albumId,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L324` |
| `read` (SELECT) | `zp_album_photo` | L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null) | `photoMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L349` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L314 if (photo == null \|\| Objects.equals(photo.getDeleted(),1)) | `new ValidateException("照片不存在！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L325 if (album == null \|\| Objects.equals(album.getDeleted(),1)) | `new ValidateException("相册不存在！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminAlbumPhotoController#update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L74-L84`
- `[L1 service]` `com.shy.db.service.impl.AlbumPhotoServiceImpl#update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L170-L182`
- `[L1 service]` `com.shy.db.service.impl.AlbumServiceImpl#updateOnlineWithPhotoCount(java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L431-L440`（条件：`L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.AlbumPhotoServiceImpl#requirePhoto(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L309-L318`（条件：`L173 if (shId != null)`）
- `[L2 service]` `com.shy.db.service.impl.AlbumPhotoServiceImpl#requireAlbum(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L320-L329`（条件：`L176 if (photo.getAlbumId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.AlbumPhotoServiceImpl#getOnlineCountByAlbumId(java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L345-L350`（条件：`L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null)`）

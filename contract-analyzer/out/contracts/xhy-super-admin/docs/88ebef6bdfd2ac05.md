# `POST /superAdmin/admin/updateAdmin` — 编辑管理员

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `88ebef6bdfd2ac05` |
| 声明路径模板 | `/superAdmin/admin/updateAdmin` |
| 解析后路径 | `/superAdmin/admin/updateAdmin` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperAdminController#updateAdmin(com.shy.db.entity.XhyAdmin)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L74-L79` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `admin` | `com.shy.db.entity.XhyAdmin` | 是 | - |  |

#### 请求对象展开：`admin` (`com.shy.db.entity.XhyAdmin`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `wechatWorkId` | `java.lang.String` | 否 | - | 企业微信成员 UserId，用于企微侧边栏识别操作人 |
| `isAdmin` | `java.lang.Integer` | 否 | - | 管理员身份标识 1普通管理员 2高级管理员(销售) 3超级管理员 4 技术支持 |
| `adminBranch` | `java.lang.Integer` | 否 | - | 管理分支机构id |
| `receiveSms` | `java.lang.Integer` | 否 | - | 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收 |
| `canMinaConsole` | `java.lang.Boolean` | 否 | - | 是否能使用管理端小程序 |
| `exportTaskLimit` | `java.lang.Integer` | 否 | - | 允许同时未完成的导出任务数，默认 1；仅 is_admin>=3 的操作人可见、可改 |
| `adminRegion` | `java.lang.Integer` | 否 | - | 管理区域 |
| `keyGenTime` | `java.util.Date` | 否 | - | app_key最后一次生成时间 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `username` | `java.lang.String` | 否 | - |  |
| `mobile` | `java.lang.String` | 否 | - |  |
| `password` | `java.lang.String` | 否 | - |  |
| `adminRoleIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `branchIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `identityList` | `java.util.List<com.shy.db.vo.AdminIdentityVo>` | 否 | - |  |
| `identityList[].branchId` | `java.lang.Integer` | 否 | - | 0 表示总会身份，其他值表示分支机构身份 |
| `identityList[].branchName` | `java.lang.String` | 否 | - |  |
| `identityList[].branchType` | `java.lang.Integer` | 否 | - |  |
| `identityList[].adminRoleIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `identityList[].isAdmin` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端 POST /superAdmin/admin/updateAdmin 接口，先根据主键分别查询 `xhy_admin` 与关联 `xhy_user` 记录，更新用户名、手机号及可选 MD5 加密后的密码并写回 `xhy_user` 表，再选择性更新 `xhy_admin` 表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 通过全局频控、Bearer 令牌认证、/superAdmin 主体校验及请求体缓存过滤器的 JSON 反序列化 | 接收请求体 @RequestBody XhyAdmin admin 并调用 adminService.updateSuperAdmin(admin) | SuperAdminController#updateAdmin, AdminServiceImpl#updateSuperAdmin | 进入超管编辑服务逻辑 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L74-L78` |
| 2 | 无前置分支 | 调用 getById(admin.getId()) 通过 adminMapper.selectByPrimaryKey 查询 `xhy_admin` 表获取已有记录 exist | `xhy_admin`, adminMapper.selectByPrimaryKey | 获得 exist 管理员实体 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L253-L256`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L281` |
| 3 | exist 非空（且 userId 非空时执行 userMapper.selectByPrimaryKey） | 调用 userService.getById(exist.getUserId()) -> userQueryService.getById 查询 `xhy_user` 表并经 toBo 转换为 UserBo | `xhy_user`, userMapper.selectByPrimaryKey | 获得关联用户的 UserBo 对象 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L282`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L374-L381`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 4 | user 非空；密码仅在 StringUtils.isNotBlank(admin.getPassword()) 时加密覆盖 | 将 admin 的 username、mobile 写入 user；若 admin.getPassword() 非空白串，则调用 Md5Util.encoderByMd5 进行 MD5+Base64 编码后写入 user.password | Md5Util.encoderByMd5 | 完成待更新用户字段组装 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L283-L287`, `xhy-common/src/main/java/com/shy/common/util/Md5Util.java#L24-L30` |
| 5 | 完成用户属性组装后执行 | 拷贝属性至 XhyUser 实体并调用 userService.updateById -> userWriteService.updateById，对 gender 做枚举/空白规范化及设置 updateTime 后，调用 userMapper.updateByPrimaryKeySelective(user) 更新 `xhy_user` 表 | `xhy_user`, userMapper.updateByPrimaryKeySelective | 完成 `xhy_user` 表记录更新 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L288-L290`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L368-L376`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L388-L396` |
| 6 | userService.updateById 正常完成后执行 | 调用 updateById(admin) 执行 adminMapper.updateByPrimaryKeySelective(admin) 更新 `xhy_admin` 表，随后 Controller 返回 ResponseUtil.ok() | `xhy_admin`, adminMapper.updateByPrimaryKeySelective, ResponseUtil.ok | 更新 `xhy_admin` 表并返回 HTTP 200、业务码 0 的成功响应 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L258-L261`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L291-L292`, `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L77-L79` |

### 5.2 副作用汇总

- **db_write** ``xhy_user``：调用 userMapper.updateByPrimaryKeySelective(user) 更新表 `xhy_user` 中的用户名、手机号、性别（规范化）、更新时间及可选 MD5 加密密码（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L283-L290`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72`）
- **db_write** ``xhy_admin``：调用 adminMapper.updateByPrimaryKeySelective(admin) 按主键选择性更新表 `xhy_admin` 记录（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L258-L261`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L291`）

### 5.3 边界条件与异常分支

- admin.getId() 对应的管理员记录不存在（exist == null）或 exist.getUserId() 对应的用户记录不存在（user == null） → updateSuperAdmin 未做判空保护，直接调用 exist.getUserId() 或 user.setUsername(...) 会抛出 NullPointerException（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L281-L284`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L46`）
- admin.getPassword() 非空且非空白串，Md5Util.encoderByMd5 初始化 MD5 算法失败 → 方法签名声明并可能抛出 NoSuchAlgorithmException（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L285-L287`, `xhy-common/src/main/java/com/shy/common/util/Md5Util.java#L24-L29`）

### 5.4 静态不可判定 / 待核实项

- staticFacts.transactions 为空，方法上未见 @Transactional 注解，若在更新 `xhy_user` 后更新 `xhy_admin` 失败是否跨表回滚未从当前切片确认
- XhyAdmin 请求体反序列化字段校验注解及 GenderEnum.getByDesc 具体枚举映射未在源码切片中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L255` |
| `write` (DML) | `xhy_admin` | 无条件 | `adminMapper.updateByPrimaryKeySelective(admin)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L260` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperAdminController#updateAdmin(com.shy.db.entity.XhyAdmin)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L74-L79`
- `[L1 service]` `com.shy.db.service.impl.AdminServiceImpl#updateSuperAdmin(com.shy.db.entity.XhyAdmin)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L279-L292`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L253-L256`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#toBo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L374-L381`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 other]` `com.shy.common.util.Md5Util#encoderByMd5(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/Md5Util.java#L21-L30`（条件：`L285 if (StringUtils.isNotBlank(admin.getPassword()))`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#updateById(com.shy.db.entity.XhyAdmin)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L258-L261`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72`

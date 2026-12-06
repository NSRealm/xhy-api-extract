# `GET /admin/memberShip/exportExpiredListNew` — 导出未缴费会员信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e4d1c59ffab5de1f` |
| 声明路径模板 | `/admin/memberShip/exportExpiredListNew` |
| 解析后路径 | `/admin/memberShip/exportExpiredListNew` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberShipController#exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L81-L89` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |

> Javadoc: 导出未缴费会员信息

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `branchId` | `java.lang.Integer` | 否 | `0` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/memberShip/exportExpiredListNew 是管理端「导出未缴费会员信息」接口，需 admin_required（Bearer 令牌 + 管理端主体校验 + 请求签名与防重放），并由 @RequestShId/@RequestUser 注入租户与登录用户。流程为解析管理员数据区域、查询过期未缴费会员、批量补联系人、组装 ExpiredMemberExportBo 生成 Excel 并上传 COS，最后返回文件地址。主要副作用是写入 COS 文件，全程只读库表且无 Feign 调用，会员为空时抛业务异常 447。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET /admin/memberShip/exportExpiredListNew：@RequestShId 注入 shId、@RequestUser 注入 userId，branchId 默认 0，调用 membershipPaymentService.exportExpiredListNew(shId,branchId,userId)，再用 ResponseUtil.ok(path) 返回。 | AdminMemberShipController#exportExpiredListNew, membershipPaymentService.exportExpiredListNew | HTTP 200、业务码 0，data 为导出文件访问地址 path。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L84-L89`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | adminService.getAdminRegion(shId,userId) 解析数据权限区域：getByUserId 用 adminMapper.selectByExampleLimitOne 读 xhy_admin 并装配 xhy_user；adminRegion>0 时返回 RegionCache 区域码，否则经服务中心读 zp_chamber_branch 取区域码。 | xhy_admin, xhy_user, zp_chamber_branch | 得到 regionCode，作为会员查询的区域过滤条件。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L445`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| 3 | 无条件（前置校验通过后执行） | memberService.getExpiredMembers(shId,branchId,jobDesc,regionCode) 委托 memberMapper.getExpiredMembers 查询过期未缴费会员（expireTime=当前时间、expired=true、sort=jobDesc），读取 xhy_member、xhy_company、xhy_user、zp_job。 | memberMapper.getExpiredMembers, xhy_member, zp_job | 得到 MemberExpireInfo 列表（含 memberId、customFee、payedTo 等）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L446`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316` |
| 4 | 仅在 L448 if (memberExpireInfos == null \|\| memberExpireInfos.isEmpty()) 成立时触发 | 列表为空时抛出 ValidateException（提示：暂无过期未缴费会员！），终止导出，不生成 Excel、不上传 COS。 | ValidateException, exportExpiredListNew | HTTP 200、业务码 447，返回该提示，无文件产出。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L448-L450` |
| 5 | 无条件（过期会员列表非空后执行） | memberUserService.getByMemberIds(memberIds,3) 入口先判断 memberIds.isEmpty()，为空时直接返回空 ArrayList，不执行任何联系人/代表查询。 | memberUserService.getByMemberIds, memberIds | 为空则短路返回空列表；非空则继续按 userType 分支查询联系人。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L865-L866` |
| 6 | 仅在 L869 if (userType == null) 成立时触发 | userType 为空时先 getContactUsersByMemberIds(memberIds,null,null,null,null) 读 xhy_member_user/xhy_user，再 getDelegateUserByMemberIds(memberIds,null,1,null,null,null) 读 xhy_member/xhy_user，合并排序。 | xhy_member_user, xhy_user, xhy_member | 返回联系人+代表的合并用户列表，按 userType 升序。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` |
| 7 | 仅在 L875 if (userType == 1) 成立时触发 | userType==1 时仅执行 memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)，读取 xhy_member、xhy_user 作为代表用户列表。 | xhy_member, xhy_user | 直接返回代表用户列表。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` |
| 8 | 仅在 L869 if (userType == null) 与 L875 if (userType == 1) 均不成立时触发（本接口传 userType=3，命中该兜底分支） | memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) 读 xhy_member_user、xhy_user 作为联系人列表。 | xhy_member_user, xhy_user | 返回联系人用户列表；列表非空时按 memberId 分组得到 userMap。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` |
| 9 | 无条件（前置校验通过后执行） | 遍历会员组装 ExpiredMemberExportBo：customFee 有值且大于 -1 时以 customFee 覆盖会费标准，BeanUtils.copyProperties 后格式化 payedTo，并按 memberId 取首个联系人填 contactName、contactMobile。 | ExpiredMemberExportBo, userMap | 得到导出用的 exportBoList。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L459-L473` |
| 10 | 无条件（前置校验通过后执行） | ExcelUtils.writeExcel 生成「未缴费会员信息」工作簿字节，再 cosClientUtils.uploadFile(bytes,shId,CosFilePathEnum.EXCEL,FileSuffixEnum.XLSX) 上传 COS 并返回 CDN 地址。 | COS, 未缴费会员信息.xlsx | 返回文件访问地址，接口 HTTP 200、业务码 0。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L475-L476`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120` |

### 5.2 副作用汇总

- **file** `COS 对象存储 xlsx 导出文件`：ExcelUtils.writeExcel 生成「未缴费会员信息」字节后由 cosClientUtils.uploadFile(bytes,shId,CosFilePathEnum.EXCEL,FileSuffixEnum.XLSX) 上传，文件名为 shy/{shId}{EXCEL目录}{UUID}.xlsx，返回 CDN 地址。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L475-L476`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1120`）

### 5.3 边界条件与异常分支

- memberExpireInfos 为 null 或为空（L448） → HTTP 200、业务码 447，抛出 ValidateException「暂无过期未缴费会员！」，不生成、不上传文件。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L448-L450`）
- ExcelUtils.writeExcel 时 needHead 为 true 且 headers、clazz 均为 null（L113） → HTTP 200、业务码 447，抛出 ValidateException「excel表头数据不能为空！」；本接口传入 ExpiredMemberExportBo.class，通常不触发。（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L113-L114`）
- 参数类型转换或绑定失败（branchId 非整数等 MethodArgumentTypeMismatchException） → HTTP 200、业务码 445，由 GlobeExceptionHandler 统一包装。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426，由 GlobeExceptionHandler 统一包装。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- COS 上传抛 CosClientException → 捕获后记录日志并返回空字符串，接口仍为 HTTP 200、业务码 0，但 data 为空地址。（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L291-L295`）
- Excel 生成过程抛异常（EasyExcel 写入失败） → ExcelUtils.writeExcel 捕获异常返回空 byte 数组，随后仍以空内容上传 COS，可能产出空文件。（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L144-L147`）

### 5.4 静态不可判定 / 待核实项

- ExcelUtils.truncateExcelRows（L72-L90）切片被截断，单次导出最大行数截断阈值无法静态确定。
- COS bucket、CDN 域名取自外部配置（cosBucket/cdnAddress），返回 URL 的完整前缀无法静态确定。
- 管理员未配置区域时 chamberBranchReadSpi 的实现（ChamberBranchServiceImpl L647-L662）被截断，区域码取值细节不确定。
- XhyMemberMapper.getExpiredMembers（L687-750）为动态 SQL，regionCode 与 branchId 的实际过滤组合以 XML 为准。
- getByMemberIds 的 userType 分支（L869/L875/L878）由调用方传入 3 决定，联系人取首个用户的排序稳定性未在切片体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L448 if (memberExpireInfos == null \|\| memberExpireInfos.isEmpty()) | `new ValidateException("暂无过期未缴费会员！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L449` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberShipController#exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L81-L89`
- `[L1 service]` `com.shy.db.service.impl.MembershipPaymentServiceImpl#exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L443-L477`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L237-L240`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getExpiredMembers(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L266-L269`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getExpiredMembers(java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.String,java.lang.Boolean,java.lang.Long,java.lang.String,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L312-L317`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L4 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`（条件：`L247 if (adminRegion > 0)`）
- `[L4 service]` `com.shy.db.member.spi.ChamberBranchReadSpiImpl#getServiceRegionCodeIfServiceCentre(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ChamberBranchReadSpiImpl.java#L33-L36`
- `[L4 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
- `[L5 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L5 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getServiceRegionCodeIfServiceCentre(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L647-L662`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#truncateExcelRows(java.util.List)` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#cellStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212`
- `[L5 other]` `com.shy.common.export.excel.ExcelUtils#customerStyle()` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260`

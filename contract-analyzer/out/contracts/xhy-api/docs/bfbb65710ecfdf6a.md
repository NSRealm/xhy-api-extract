# `GET /mina/wx/specialFile/getListWithRoleCode` — getListWithRoleCode

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bfbb65710ecfdf6a` |
| 声明路径模板 | `/${minaCp.name}/wx/specialFile/getListWithRoleCode` |
| 解析后路径 | `/mina/wx/specialFile/getListWithRoleCode` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSpecialFileController#getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java#L39-L52` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：43） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 列表不带文件url @return

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端文件库列表接口：先按 @LoginInfo 登录主体计算文件库资源角色码，再读商会全局配置决定是否全量可见；全量时跳过标签过滤，否则汇总可读会员标签，分页查询 zp_special_file 后统一清空 fileUrl 并回填 permission 展示名。租户角色为空时会批量补写 zp_role，无跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（参数绑定成功后执行） | 控制器接收 shId、page（默认1）、size（默认10）、可选 tagId/keyword 与 @LoginInfo 主体，调用 specialFileService.getListWithRoleCode(shId,page,size,principal,tagId,keyword) | WxSpecialFileController#getListWithRoleCode, specialFileService.getListWithRoleCode | 转发到 7 参数重载，进入列表查询流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java#L44-L52` |
| 2 | 无条件（登录主体已注入） | resourcePermissionSpi.getUserRoleCode → UserPermissionServiceImpl.getRoleCodeByResourceId 计算 roleCode：匿名/非本租户返回访客，再依次按会员职务、任职、单位权限、专家身份取最高角色 | resourcePermissionSpi.getUserRoleCode, roleCode | 得到 roleCode，作为文件库列表的可见等级过滤值 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82` |
| 3 | 无条件（前置角色计算完成后执行） | chamberConfigService.getGlobalConfig(shId) 经 globalConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_config，取 fileShowAll 决定是否全量可见 | xhy_global_config, chamberConfigService.getGlobalConfig | 配置存在则继续；为 null 抛 ValidateException「invalid argument!」，返回业务码 447 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L164-L167`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59` |
| 4 | 仅在 L169 的 showAll 为 false（fileShowAll 非 TRUE）时触发 | 调用 getReadableMemberTagIds(shId,userId) 汇总可读标签：读 xhy_member_user/xhy_member、xhy_company_employee_permission、xhy_tag_subject、xhy_tag | xhy_tag_subject, xhy_company_employee_permission, xhy_tag | 得到 memberTagIds；showAll=true 时直接使用空集合，跳过标签过滤 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L168-L173`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L113-L134` |
| 5 | 无条件（全局配置校验通过后执行） | PageHelper.startPage(page,size) 后调用 specialFileMapper.getListWithPermission(shId,roleCode,memberTagIds,showAll,tagId,keyword) 查询 zp_special_file（XML 含 foreach/if 动态条件） | zp_special_file, specialFileMapper.getListWithPermission | 返回按角色等级与标签权限过滤后的文件列表，权限条件在分页前生效 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L170-L172`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSpecialFileMapper.xml#L28-50` |
| 6 | 仅在 L36 if (roleList == null \|\| roleList.isEmpty()) 时触发 | setFilePermission 中 roleService.getList(shId) 查 zp_role，租户角色为空时 roleMapper.batchInsertSelective(list) 批量补默认角色后重查；再按标签或等级回填 permission 展示名 | zp_role, roleMapper.batchInsertSelective, xhy_tag | 每条文件 permission 为角色名、标签名、「已删除」或访客描述 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L93-L111` |
| 7 | 无条件（列表权限回填完成后执行） | 遍历列表把 fileUrl 置空，组装 map：total 取 PageInfo.of(list).getTotal()，list 为文件集合，最后 ResponseUtil.ok(map) 返回 | ResponseUtil.ok, total | HTTP 200、业务码 0，data 含 total 与 list | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L343-L355`, `xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java#L51` |

### 5.2 副作用汇总

- **db_write** `zp_role`：roleService.getList 发现租户角色为空时 roleMapper.batchInsertSelective(list) 批量补写默认角色到 zp_role（受 branch L36 控制）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43`）

### 5.3 边界条件与异常分支

- 缺少必填参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- shId/page/size/tagId 传入无法转换的整数值 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 租户全局配置不存在（chamberSetting == null） → 返回 HTTP 200、业务码 447（ValidateException「invalid argument!」）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L164-L166`）
- @LoginInfo 上下文缺失，XhyPrincipal 无法注入 → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 请求未携带登录身份（userId 为空或 0） → roleCode 直接取访客等级，仅能看到访客等级可读的文件（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L37-L39`）
- tagId 与 keyword 均为空 → 动态 SQL 不追加标签/关键字过滤，返回该租户符合角色与标签权限的全部文件（`xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSpecialFileMapper.xml#L28-50`）

### 5.4 静态不可判定 / 待核实项

- specialFileMapper.getListWithPermission 的 XML 动态条件逐条细节未完全展开。
- fileShowAll 为 null 时按非全量处理，具体默认值依赖 xhy_global_config 数据。
- 列表侧标签/等级过滤在 XML 内实现，具体比较语义未在切片中展开。
- getTagIdsBySubjectIds 下层切片被截断，标签汇总细节未知。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_special_file` | 无条件 | `specialFileMapper.getListWithPermission(shId,roleCode,memberTagIds,showAll,tagId,keyword)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L172` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSpecialFileMapper.xml#L28-50` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `write` (DML) | `zp_role` | L36 if (roleList == null \|\| roleList.isEmpty()) | `roleMapper.batchInsertSelective(list)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43` |
| `read` (SELECT) | `xhy_tag_subject` | 无条件 | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282` |
| `read` (SELECT) | `zp_role` | 无条件 | `roleMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213` |
| `read` (SELECT) | `xhy_tag` | 无条件 | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L326` |
| `read` (SELECT) | `zp_job` | L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `zp_expert_info` | L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_job` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_role` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `xhy_company_employee_permission` | 无条件 | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L165 if (chamberSetting == null) | `new ValidateException("invalid argument!")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L166` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSpecialFileController#getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java#L39-L52`
- `[L1 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L328-L331`
- `[L2 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L333-L355`
- `[L3 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59`
- `[L3 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#getSpecialFilesWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L162-L173`
- `[L3 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#setFilePermission(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L93-L111`
- `[L4 service]` `com.shy.db.service.impl.UserPermissionServiceImpl#getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82`
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L4 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#getReadableMemberTagIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L113-L134`
- `[L4 service]` `com.shy.db.service.impl.RoleServiceImpl#getList(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47`
- `[L4 service]` `com.shy.db.service.impl.TagServiceImpl#getTagByIds(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L311-L314`
- `[L5 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136`
- `[L5 service]` `com.shy.db.service.impl.JobServiceImpl#getMaxJob(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1007-L1024`（条件：`L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))`）
- `[L5 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#getRoleCodeByResourceId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L86-L94`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）
- `[L5 service]` `com.shy.db.service.impl.ExpertServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214`（条件：`L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)`）
- `[L5 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L5 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#isMemberReader(com.shy.common.bo.MemberBo,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L136-L145`
- `[L5 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#getEmployeeTagMemberIds(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L61-L75`
- `[L5 service]` `com.shy.db.service.impl.TagServiceImpl#getTagIdsBySubjectIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-L284`
- `[L5 service]` `com.shy.db.service.impl.RoleServiceImpl#getRolesByShId(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L209-L214`
- `[L5 service]` `com.shy.db.service.impl.TagServiceImpl#getTagByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L316-L327`
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L6 service]` `com.shy.db.service.impl.JobServiceImpl#findByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L866-L875`（条件：`L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))`）
- `[L6 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)`）

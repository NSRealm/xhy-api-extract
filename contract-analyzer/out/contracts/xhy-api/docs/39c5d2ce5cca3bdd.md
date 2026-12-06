# `GET /mms/user/personalMembers` — 某个单位的个人会员列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `39c5d2ce5cca3bdd` |
| 声明路径模板 | `/mms/user/personalMembers` |
| 解析后路径 | `/mms/user/personalMembers` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsUserController#personalMembers(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L259-L270` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

> Javadoc: 个人会员列表

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `companyId` | `java.lang.Long` | 是 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：查询某单位（companyId）下的个人会员列表（GET /mms/user/personalMembers，MmsUserController.personalMembers）。需 Bearer 令牌、内网租户注入与请求签名校验，companyId/shId 必填，page/size 默认 1/10。先按 @LoginInfo 登录主体校验单位操作权限，再分页查询个人会员并用 XML 多表关联读取任职与分支机构信息，返回 list/total；无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | MmsUserController.personalMembers 接收 companyId、shId、keyword、@LoginInfo principal、page=1、size=10，先调用 memberUserService.checkCompanyEmployeeOperateAuth(principal, null, true)。 | /mms/user/personalMembers, checkCompanyEmployeeOperateAuth(principal, null, true) | 进入单位权限校验 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L262-L268` |
| 2 | 仅在 L2101 if (principal.getPrincipalType() == PrincipalType.COMPANY.getType()) 成立时触发 | 登录主体为单位时执行 companyQueryService.findById(principal.getId()) 取对应单位，不做员工级校验。 | companyQueryService.findById(principal.getId()) | 得到单位 company | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2098-L2102` |
| 3 | 仅在 L2103 else if (!principal.isMember()) 成立时触发 | 非会员员工主体分支：按 principal.getCompanyId() 查单位；company==null 抛 BizException("登录信息错误，未找到单位信息")；targetUserId 非空且等于单位 adminId 时抛 BizException("非单位管理员，无操作权限")。 | companyQueryService.findById(principal.getCompanyId()), BizException | 得到单位或抛出对应业务异常（HTTP 200） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2103-L2110` |
| 4 | 仅在 L2103 else !(!principal.isMember()) 成立时触发 | 会员主体分支：memberQueryService.getById(principal.getMemberId()) 执行 memberMapper.selectByPrimaryKey(memberId) 读 xhy_member；member==null 抛 NeedLoginException；再按 member.getCompanyId() 查单位。 | xhy_member, memberMapper.selectByPrimaryKey(memberId) | 得到会员所属单位，或抛出 NeedLoginException | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2111-L2117`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L114-L117` |
| 5 | 无条件（前置校验通过后执行） | company==null 时抛 BizException("未找到单位信息")；allowCreate=true（本接口传 true）时直接 return company，跳过 targetUserId 员工查询校验。 | BizException, allowCreate | 权限校验通过，返回 unit company | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2118-L2123` |
| 6 | 无条件（前置校验通过后执行） | memberService.personalMembers → MemberStaffServiceImpl.personalMembers：PageHelper.startPage(page, size)；memberQueryService.getPersonalMembersByCompanyId 执行 XML 查询（读取 xhy_member 并关联 xhy_user、zp_job，keyword 走动态 if）。 | xhy_member, xhy_user, xhy_job (zp_job) | 得到当前页个人会员列表 StaffVo | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L94-L98`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L426-L429`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644` |
| 7 | 仅在 L98 if (CollUtil.isNotEmpty(staffVoList)) 成立时触发 | getOfferByLinkIds → getMemberOffersByMemberIds 执行 XhyMemberMapper.getMemberOffersByMemberIds（foreach 按 memberIds 批量，读取 xhy_member_offer 并关联 xhy_user、zp_job），结果按 linkId 分组为 offerMap。 | xhy_member_offer, xhy_user, xhy_job (zp_job) | 得到每个会员的任职信息列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L99-L102`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L299-L305`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| 8 | 仅在 L98 if (CollUtil.isNotEmpty(staffVoList)) 成立时触发 | getOfferByLinkIds 内继续调用 getBranchMap(shId, true) → queryChamberBranches 执行 chamberBranchMapper.selectByExample 读 zp_chamber_branch（deleted=0、branch_type<>3，按 branch_type,sort_order），构建 branchId→branchName。 | zp_chamber_branch, chamberBranchMapper.selectByExample(example) | 得到分支机构名映射 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L146-L152`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170` |
| 9 | 仅在 L357 if (needChamberName) 成立时触发 | chamberMapper.selectByPrimaryKey(shId) 读取 zp_chamber，取 shortName（为空取 name）作为总会名放入 branchNameMap 的 key=0。 | zp_chamber, chamberMapper.selectByPrimaryKey(shId) | branchNameMap 中 key=0 为协会简称/名称 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L357-L364` |
| 10 | 无条件（前置校验通过后执行） | JobNameFormatUtil.fillOfferInfoWithBranch 把任职展示名拼接为 branchName+jobName 并按 linkId 分组回填 staffVoList.offers；随后组装 map{list, total=PageInfo.total} 经 ResponseUtil.ok 返回。 | JobNameFormatUtil.fillOfferInfoWithBranch, ResponseUtil.ok(personalMembers) | 返回 HTTP 200、业务码 0，data 含 list 与 total | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L69-L82`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L104-L108`, `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L268-L270` |

### 5.3 边界条件与异常分支

- @LoginInfo 注入失败（登录上下文缺失或主体类型异常） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 缺少必填 query 参数 companyId 或 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- companyId/shId/page/size 参数类型转换失败 → 返回 HTTP 200、业务码 445（TypeMismatch 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 非会员员工主体按 companyId 查不到单位（L2105 company == null） → 返回 HTTP 200，业务异常提示“登录信息错误，未找到单位信息”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2105-L2106`）
- 会员主体对应 member 记录不存在（L2113 member == null） → 抛出 NeedLoginException（HTTP 200），需重新登录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2112-L2114`）
- 权限校验后 company 仍为 null（L2118） → 返回 HTTP 200，业务异常提示“未找到单位信息”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2118-L2119`）
- targetUserId 非空且等于单位管理员 ID（本接口调用传 null，不进入该分支） → 返回 HTTP 200，业务异常提示“非单位管理员，无操作权限”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2108-L2109`）

### 5.4 静态不可判定 / 待核实项

- XhyMemberMapper.getPersonalMembersByCompanyId 的 XML 动态 if 条件分支细节未完全展开。
- companyQueryService.findById 的底层 SQL 与数据表未在静态事实中给出。
- userMapper.selectByPrimaryKey 仅在 allowCreate=false 分支执行，本接口传 true 不会触达。
- PageHelper 分页总数与越界页行为依赖 PageHelper 配置。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | L2103 else !(!principal.isMember()) | `memberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644` |
| `read` (SELECT) | `xhy_member_offer` | L98 if (CollUtil.isNotEmpty(staffVoList)) | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `xhy_user` | L98 if (CollUtil.isNotEmpty(staffVoList)) | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `zp_job` | L98 if (CollUtil.isNotEmpty(staffVoList)) | `memberMapper.getMemberOffersByMemberIds(shId,memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_chamber_branch` | L98 if (CollUtil.isNotEmpty(staffVoList)) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L2105 if (company == null) | `new BizException("登录信息错误，未找到单位信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2106` |
| `com.shy.common.exception.BizException` | `-` | L2108 if (targetUserId != null && Objects.equals(targetUserId,company.getAdminId())) | `new BizException("非单位管理员，无操作权限")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2109` |
| `com.shy.common.exception.NeedLoginException` | `-` | L2113 if (member == null) | `new NeedLoginException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2114` |
| `com.shy.common.exception.BizException` | `-` | L2118 if (company == null) | `new BizException("未找到单位信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2119` |
| `com.shy.common.exception.BizException` | `-` | L2125 if (user == null) | `new BizException("未找到员工信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2126` |
| `com.shy.common.exception.BizException` | `-` | L2128 if (!Objects.equals(user.getCompanyId(),company.getId())) | `new BizException("无删除权限")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2129` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsUserController#personalMembers(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L259-L270`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#checkCompanyEmployeeOperateAuth(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2098-L2132`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#personalMembers(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1109-L1112`
- `[L2 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17`（条件：`L2101 if (principal.getPrincipalType() == PrincipalType.COMPANY.getType())`）
- `[L2 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L114-L117`（条件：`L2103 else !(!principal.isMember())`）
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L2 service]` `com.shy.db.service.impl.MemberStaffServiceImpl#personalMembers(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L94-L108`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getPersonalMembersByCompanyId(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L426-L429`
- `[L3 service]` `com.shy.db.service.impl.MemberStaffServiceImpl#getOfferByLinkIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L146-L152`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getMemberOffersByMemberIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L299-L305`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L4 other]` `com.shy.db.bo.JobNameFormatUtil#fillOfferInfoWithBranch(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L63-L82`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L4 service]` `com.shy.db.service.impl.MemberBranchQueryServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L5 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L187-L190`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L7 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L143-L145`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）
- `[L8 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#queryChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170`（条件：`L98 if (CollUtil.isNotEmpty(staffVoList))`）

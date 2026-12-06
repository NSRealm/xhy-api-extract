# `GET /mina/wx/member_fee/applyPaymentInfo` — applyPaymentInfo

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `7ad06b2dedb52b4a` |
| 声明路径模板 | `/${minaCp.name}/wx/member_fee/applyPaymentInfo` |
| 解析后路径 | `/mina/wx/member_fee/applyPaymentInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMemberFeeController#applyPaymentInfo(java.lang.Integer,java.lang.Long,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L68-L76` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：51） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `applyId` | `java.lang.Long` | 是 | - |  |
| `query` | `minaVersion` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "type": "integer"
    },
    "errmsg": {
      "type": "string"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端 GET /mina/wx/member_fee/applyPaymentInfo 按申请ID返回补缴岗位与会员费信息：先校验 minaVersion，过旧返回升级提示；随后读 xhy_member_apply 并回填申请主体/表单ID，若存在 applyJob 则读 zp_job、zp_role、xhy_global_config 等重算会员价格与员工折扣，并回填已缴至与价格选项。接口无写库、无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（接口入口前置版本校验） | supportsCurrentVersion(minaVersion) 比对版本，低于 MIN_MINA_VERSION 时 return ResponseUtil.levelUp() 升级提示 | WxMemberFeeController.applyPaymentInfo | 版本不满足返回升级提示（HTTP 200）；满足则继续 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L68-L76` |
| 2 | 无条件（版本校验通过后执行） | getById(applyId) 经 memberApplyMapper.selectByPrimaryKey 读 xhy_member_apply，apply 为空抛 ValidateException（447） | xhy_member_apply | 读取申请实体；不存在返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L919-L920` |
| 3 | 无条件（申请读取后执行）；内部读取受 L709 if (apply.getApplyType() == 12)、L712 else !(apply.getApplyType() == 13)、L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) 控制 | fillApplyDetail：setApplySubject 读 xhy_user，getApplyFormId 读 xhy_global_form_config/xhy_member_apply_type，practitionerType>0 读从业类型 | xhy_global_form_config, xhy_member_apply_type, xhy_actor_type | 回填申请主体、formId 与 practitionerFormId | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240` |
| 4 | 仅在 L921 if (apply.getApplyJob() == null \|\| apply.getApplyJob() == 0) 时触发 | 直接 return null，跳过岗位与费用查询 | XhyMemberApply.applyJob | 返回 HTTP 200、业务码 0 的空数据 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L917-L935` |
| 5 | 无条件（applyJob 有效时执行） | jobService.findById 经 jobMapper.selectByPrimaryKey(jobId) 读 zp_job | zp_job | 得到岗位 TKJob；为空时跳过后续组装 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| 6 | 仅在 L925 if (job != null) 时触发 | roleMapper.selectLimitOne 读 zp_role 回填 memberModel；getGlobalConfig 读 xhy_global_config；读 xhy_company_employee_permission 取员工折扣权限 | zp_role, xhy_global_config, xhy_company_employee_permission | 回填会员模型、协会配置与员工折扣权限 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L97` |
| 7 | 仅在 L143 if (memberApply.getMemberType() == 1) 时触发 | memberType==1 时 userQueryService.getById 读 xhy_user，按员工折扣重算会员价 | xhy_user | job.membershipFees 更新为员工折扣价 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 8 | 仅在 L1055 if (hasEmployeeFeeDiscount(authPermission)) 时触发 | hasEmployeeFeeDiscount 分支经 memberUserMapper.getMemberInfoByUserId 读 xhy_member_user/xhy_member 算员工折扣 | xhy_member_user, xhy_member | 得到员工折扣系数用于价格计算 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` |
| 9 | 无条件（job 非空时执行）；内部读取受 L952 if (apply.getMemberId() != null && apply.getMemberId() > 0)、L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null)、L962 if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) 控制 | resolveMemberPayedToForApply：getMemberInfoByUserId 读 xhy_member_user/xhy_member，selectByExampleLimitOne 读 xhy_member（企业） | xhy_member_user, xhy_member | job.payedTo 回填已缴费截止日期 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L947-L966` |
| 10 | 仅在 L925 if (job != null) 时触发 | attachApplyMemberFeePriceOptions 组装 memberFeePriceOptions；controller 返回 ResponseUtil.ok(job) | TKJob.membershipFees, TKJob.memberFeePriceOptions | 返回 HTTP 200、业务码 0 的岗位费用信息 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L482-L491` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId/applyId/minaVersion → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 参数类型转换失败（如 applyId 非数字） → 返回 HTTP 200、业务码 445（参数类型/绑定校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- minaVersion 为空或低于最低版本 → 返回 HTTP 200 升级提示（ResponseUtil.levelUp()），不查询数据库（`xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L127-L130`）
- applyId 对应申请记录不存在 → 返回 HTTP 200、业务码 447（申请记录不存在！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L920`）
- apply.applyJob 为空或 0 → 返回 HTTP 200、业务码 0、data 为空（null）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L917-L935`）
- applyJob 对应岗位不存在（job == null） → 返回 HTTP 200、业务码 0 的空岗位信息，价格选项不做处理（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L917-L935`）
- applyType 非 12/13 且未匹配到会员类型申请表单 → 返回 HTTP 200、业务码 447（未找到对应会员类型的申请表单！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`）

### 5.4 静态不可判定 / 待核实项

- roleService.getByRoleCode 为 null 时 job.setMemberModel(role.getMemberModel()) 可能 NPE。
- MIN_MINA_VERSION 取值与 ResponseUtil.levelUp() 的具体响应体/业务码需运行期确认。
- 会员价格、员工折扣与已缴费至日期依赖运行期配置数据，静态无法确定。
- 51 个下层方法仅保留 24 个源码切片，部分读取细节依据静态事实推断。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| `read` (SELECT) | `zp_role` | L925 if (job != null) | `roleMapper.selectLimitOne(record,null,null)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L97` |
| `read` (SELECT) | `xhy_global_config` | L925 if (job != null) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_user` | L143 if (memberApply.getMemberType() == 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_apply_type` | L712 else !(apply.getApplyType() == 13) | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_actor_type` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_member_user` | L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L962 if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_company_employee_permission` | L925 if (job != null) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093` |
| `read` (SELECT) | `xhy_member_user` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_global_form_config` | L709 if (apply.getApplyType() == 12) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_member` | L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(apply == null,"申请记录不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L920` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L712 else !(apply.getApplyType() == 13) | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/51 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMemberFeeController#applyPaymentInfo(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L68-L76`
- `[L1 controller]` `com.shy.wx.controller.WxMemberFeeController#supportsCurrentVersion(java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L127-L130`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getApplyJobInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L917-L935`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276`
- `[L2 service]` `com.shy.db.service.impl.RoleServiceImpl#getByRoleCode(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L89-L98`（条件：`L925 if (job != null)`）
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L135-L138`（条件：`L925 if (job != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#attachApplyPayedTo(com.shy.db.entity.TKJob,com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L937-L945`（条件：`L925 if (job != null)`）
- `[L2 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#attachApplyMemberFeePriceOptions(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L482-L491`（条件：`L925 if (job != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#fillApplyDetail(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240`
- `[L3 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L138-L149`（条件：`L925 if (job != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#resolveMemberPayedToForApply(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L947-L966`（条件：`L925 if (job != null)`）
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`（条件：`L925 if (job != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#attachMemberFeePriceOptions(com.shy.db.entity.TKJob,com.shy.db.entity.XhyGlobalConfig,boolean,java.lang.Integer,int,java.math.BigDecimal)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L493-L505`（条件：`L925 if (job != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getEmployeeFeeDiscount(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1044-L1051`（条件：`L925 if (job != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#setApplySubject(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754`
- `[L4 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#getApplyFormId(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718`
- `[L4 service]` `com.shy.db.service.impl.PractitionerServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91`（条件：`L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipFeeByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.math.BigDecimal,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1027-L1029`（条件：`L143 if (memberApply.getMemberType() == 1)`）
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917`（条件：`L952 if (apply.getMemberId() != null && apply.getMemberId() > 0)`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011`（条件：`L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#getByCompanyId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L177-L180`（条件：`L962 if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getV2MemberFeePriceConfig(com.shy.db.entity.TKJob)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L636-L644`（条件：`L925 if (job != null)`）

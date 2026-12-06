# `GET /admin/classHour/excelExport` — 导出学时明细

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0fce3cdee670bd5b` |
| 声明路径模板 | `/admin/classHour/excelExport` |
| 解析后路径 | `/admin/classHour/excelExport` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberClassHourController#excelExport(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberClassHourController.java#L108-L114` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：42） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `year` | `java.lang.Integer` | 否 | - |  |
| `query` | `username` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端同步导出学时明细（GET /admin/classHour/excelExport）：按登录协会 shId 与可选 year、username 过滤，classHourMapper.sumClassHourByUser 按用户汇总学时（联查 xhy_member_class_hour 等表），无数据抛 447；再批量装配用户身份后生成 Excel 上传对象存储并返回路径。需管理端 Bearer 令牌与请求签名校验，全程只读、无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 year、username 与 @LoginInfo principal，取 principal.getShId() 调用 memberClassHourService.excelExport(shId, year, username) | ClassHourExportVo | 进入导出服务，返回值（对象存储文件路径）由 ResponseUtil.ok 包装 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberClassHourController.java#L110-L113` |
| 2 | 无条件（前置校验通过后执行） | keyword 去空白（StrUtil.isBlank 则置 null）后按用户汇总：classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear)，SQL 联查 xhy_member_class_hour、xhy_user、xhy_member、xhy_company | xhy_member_class_hour, xhy_user, xhy_member | 得到一人一行的 ClassHourUserSumVo 汇总 rows | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L323-L325` |
| 3 | 仅在 L326 if (rows.isEmpty()) 成立时触发 | 抛 new ValidateException("暂无数据！")，中止导出 | xhy_member_class_hour | 返回 HTTP 200、业务码 447，提示“暂无数据！” | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L326-L327` |
| 4 | 无条件（前置校验通过后执行） | 批量装配身份：buildUserIdentityTexts 内 BatchExecutor 调 memberUserService.getByIds、expertQueryService.getExpertMapByUserIds、memberUserService.buildPersonalIdentity，分批只读 xhy_user、zp_expert_info、xhy_member_user、xhy_member、xhy_member_offer、xhy_company 等表 | xhy_user, zp_expert_info, xhy_member | 生成 userId 到身份文本映射，无身份时兜底为“用户” | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L330-L331`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L360-L363` |
| 5 | 无条件（前置校验通过后执行） | 循环组装 ClassHourExportVo 后用 ExcelUtils.writeExcel(exportList,"学时统计",null,ClassHourExportVo.class) 生成 xlsx 字节，再 cosClientUtils.uploadFile(bytes,shId,"学时统计",CosFilePathEnum.EXCEL,FileSuffixEnum.XLSX) 上传 | Excel 文件, COS 对象存储 | 返回文件访问路径，控制器以 HTTP 200、业务码 0 返回 path | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L346-L347`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1153-L1155` |

### 5.2 副作用汇总

- **file** `COS 对象存储 shy/{shId}/excel/学时统计-{timestamp}.xlsx`：ExcelUtils.writeExcel 生成 xlsx 字节后由 cosClientUtils.uploadFile(bytes, shId, "学时统计", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX) 上传，返回访问路径（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L346-L347`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1153-L1155`）

### 5.3 边界条件与异常分支

- 按用户汇总结果 rows 为空 → 返回 HTTP 200、业务码 447，提示“暂无数据！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L326-L327`）
- year 等 query 参数类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @LoginInfo 登录主体注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- COS 上传抛出 CosClientException → 异常被捕获记日志并返回空字符串路径，接口仍返回 HTTP 200、业务码 0，但 path 为空（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L291-L295`）

### 5.4 静态不可判定 / 待核实项

- sumClassHourByUser 的 Mapper XML（#L204-244）动态 bind/if 细节未完整展开，筛选与联查条件以 XML 原件为准。
- 身份装配链路（getByIds/getExpertMapByUserIds/buildPersonalIdentity）部分下层方法切片被截断，查询条件无法完全确认。
- ExcelUtils 表头为空分支（#L113-L114）在本调用传入 clazz=ClassHourExportVo.class 时不可达。
- COS 上传与 Excel 生成依赖外部配置，上传失败后的客户端影响未在服务端切片体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_class_hour` | 无条件 | `classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244` |
| `read` (SELECT) | `xhy_user` | 无条件 | `classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244` |
| `read` (SELECT) | `xhy_member` | 无条件 | `classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244` |
| `read` (SELECT) | `xhy_company` | 无条件 | `classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1242` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L326 if (rows.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L327` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/42 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberClassHourController#excelExport(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberClassHourController.java#L108-L114`
- `[L1 service]` `com.shy.db.service.impl.MemberClassHourServiceImpl#excelExport(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L321-L348`
- `[L2 service]` `com.shy.db.service.impl.MemberClassHourServiceImpl#buildUserIdentityTexts(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L350-L397`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.ExpertQueryServiceImpl#getExpertMapByUserIds(java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L25-L34`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#buildPersonalIdentity(java.util.List,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L886-L954`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberUserMapByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1236-L1253`
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`
- `[L4 service]` `com.shy.db.service.impl.MemberOfferQueryServiceImpl#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L35-L40`
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78`
- `[L4 service]` `com.shy.db.service.CompanyQueryService#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28`
- `[L4 service]` `com.shy.db.service.impl.MemberBranchQueryServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#dealUserMemberData(com.shy.db.vo.UserManageVo,java.util.Map,java.util.List,com.shy.db.entity.XhyMemberUser,com.shy.db.entity.XhyMember,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1165-L1200`（条件：`L921 if (member != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#dealNoMemberData(java.util.Map,com.shy.db.vo.UserManageVo,java.util.Map,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1211-L1233`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#addUserIdentity(java.util.List,java.lang.Long,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1202-L1209`（条件：`L950 if (userManageVo.getIdentityList().isEmpty())`）
- `[L4 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148`
- `[L4 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L4 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139`

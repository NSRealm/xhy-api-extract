# `POST /admin/member_guide/batchCreateMemberGuide` — 批量生成会员风采

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e1db244c105edaca` |
| 声明路径模板 | `/admin/member_guide/batchCreateMemberGuide` |
| 解析后路径 | `/admin/member_guide/batchCreateMemberGuide` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberGuideController#batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L131-L136` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `branchId` | `java.lang.Integer` | 否 | `0` |  |
| `queryOrForm` | `jobId` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：批量生成会员风采接口（POST /admin/member_guide/batchCreateMemberGuide），需管理端 Bearer 令牌、/admin 主体类型与请求签名校验，租户 shId 由 @RequestShId 注入。流程为：事务内查询本分支会员与已有风采并剔除已生成会员，批量读取人员/单位信息，按岗位分组校验后维护排序并批量插入 zp_member_guide，最后删除会员风采 Redis 缓存。无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 注入 @RequestShId 租户 shId，绑定 branchId（默认 0）与 jobId 参数后调用 memberGuideService.batchCreateMemberGuide(shId, branchId, jobId) | AdminMemberGuideController#batchCreateMemberGuide, branchId, jobId | 进入批量生成流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L131-L136` |
| 2 | 无条件（前置校验通过后执行） | memberQueryService.getByShIdAndBranchId(shId, branchId, jobId) 经 memberMapper.getByShIdAnBranchId 查询待处理 xhy_member 会员列表 | xhy_member, memberMapper.getByShIdAnBranchId | 得到待处理会员列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L366`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L188-L191` |
| 3 | 无条件（前置校验通过后执行） | memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null) 查询已有 zp_member_guide，剔除已生成风采的会员；剔除后列表为空则直接 return | zp_member_guide, memberGuideMapper.getWithBranchV2 | 过滤后无待生成会员时提前结束并返回成功 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367-L376` |
| 4 | 无条件（前置校验通过后执行） | 批量读取 XhyUser（userService.getListByIds）与 XhyCompany（companyService.findByIds），并按 jobId 将会员分组 | xhy_user, xhy_company, memberMapByJobId | 人员/单位映射与岗位分组就绪 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L377-L387` |
| 5 | 仅在 L389 if (jobId != null) 取到非空岗位分组或 L394 else 遍历到非空分组时触发 | 调用 insertMemberGuide 处理目标会员分组；循环中 memberType 为 1 但人员信息缺失、memberType 为 2 但单位信息缺失时抛出 ValidateException | MemberGuideServiceImpl.insertMemberGuide, ValidateException | 会员信息不全时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L389-L400`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L417-L421` |
| 6 | 仅在 L391 if (memberList != null && !memberList.isEmpty()) 成立时触发 | getMaxSortByJobId：jobService.findById(jobId) 经 jobMapper.selectByPrimaryKey 查 zp_job，再调用 memberGuideMapper.getMaxSortByJob 取该岗位当前最大排序号 | zp_job, memberGuideMapper.getMaxSortByJob | 排序基准就绪 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L405-L407`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L199-L202` |
| 7 | 无条件（insertMemberGuide 处理会员时执行） | 循环构造 TkMemberGuide：复制单位/人员/会员属性，设置缩略图、sortOrder、contentStyle=3、publishStatus=0、branchId、deleted=0 及创建/发布时间 | TkMemberGuide | 待插入风采对象列表就绪 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L408-L449` |
| 8 | 仅在 L450 if (!list.isEmpty()) 成立时触发 | 先调用 memberGuideMapper.updateSort(shId,maxSortByJobId,list.size(),branchId) 维护排序，再调用 memberGuideMapper.batchInsertSelective(list) 批量插入 zp_member_guide | zp_member_guide, memberGuideMapper.updateSort, memberGuideMapper.batchInsertSelective | 会员风采批量落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L450-L453` |
| 9 | 仅在 L391 if (memberList != null && !memberList.isEmpty()) 成立时触发 | redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId) 按前缀删除会员风采缓存 | Redis PC_MEMBER_GUIDE:{shId} | 会员风采缓存失效 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L455`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L128` |
| 10 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok() | ResponseUtil.ok | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L135`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_member_guide`：memberGuideMapper.updateSort(shId,maxSortByJobId,list.size(),branchId) 与 memberGuideMapper.batchInsertSelective(list)，均受 L450 if (!list.isEmpty()) 控制（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L452`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L453`）
- **transaction** `MemberGuideServiceImpl.batchCreateMemberGuide`：@Transactional(rollbackFor=Exception.class) 事务边界，批量插入与排序维护一并回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L364`）
- **redis** `PC_MEMBER_GUIDE:{shId}`：RedisUtil.batchDel 按前缀删除会员风采缓存（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L455`）

### 5.3 边界条件与异常分支

- memberType 为 1 且用户信息缺失 → 返回 HTTP 200、业务码 447，抛出 ValidateException“个人会员信息有误，请检查是否每个会员都有人员信息”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L417-L418`）
- memberType 为 2 且单位信息缺失 → 返回 HTTP 200、业务码 447，抛出 ValidateException“单位会员信息有误，请检查是否每个会员都有单位信息”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L420-L421`）
- branchId/jobId 参数类型转换失败或空白串（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- insertMemberGuide 中成员属性复制依赖 BeanUtils，字段覆盖顺序细节未完全展开。
- getWithBranchV2 的 XML 动态 SQL 仅展示片段，exists 过滤细节不可静态确认。
- batchInsertSelective 的 SQL 未展示，批量大小与分批策略未在 digest 中体现。
- jobService.findById 返回 null 时读取 sortOrder 会空指针，digest 未给出显式校验。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getByShIdAnBranchId(shId,branchId,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getByShIdAnBranchId(shId,branchId,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberMapper.getByShIdAnBranchId(shId,branchId,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933` |
| `write` (UPDATE) | `zp_member_guide` | L450 if (!list.isEmpty()) | `memberGuideMapper.updateSort(shId,maxSortByJobId,list.size(),branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L452` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L79-86` |
| `write` (DML) | `zp_member_guide` | L450 if (!list.isEmpty()) | `memberGuideMapper.batchInsertSelective(list)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L453` |
| `read` (SELECT) | `zp_member_guide` | L391 if (memberList != null && !memberList.isEmpty()) | `memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129` |
| `read` (SELECT) | `xhy_member` | L391 if (memberList != null && !memberList.isEmpty()) | `memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129` |
| `read` (SELECT) | `zp_job` | L391 if (memberList != null && !memberList.isEmpty()) | `memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129` |
| `read` (SELECT) | `zp_job` | L391 if (memberList != null && !memberList.isEmpty()) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L417 if (xhyMember.getMemberType() == 1 && user == null) | `new ValidateException("个人会员信息有误，请检查是否每个会员都有人员信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L418` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L420 if (xhyMember.getMemberType() == 2 && company == null) | `new ValidateException("单位会员信息有误，请检查是否每个会员都有单位信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L421` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L364`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L455`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberGuideController#batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L131-L136`
- `[L1 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L363-L401`
- `[L2 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByShIdAndBranchId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L188-L191`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getListByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L128-L131`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#findByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L33-L36`
- `[L2 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#insertMemberGuide(java.lang.Integer,java.lang.Integer,java.util.Map,java.util.Map,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L403-L456`（条件：`L391 if (memberList != null && !memberList.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getListByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L85-L95`
- `[L3 service]` `com.shy.db.service.CompanyQueryService#findByIdsWithContent(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L26-L26`
- `[L3 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#getMaxSortByJobId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L199-L202`（条件：`L391 if (memberList != null && !memberList.isEmpty())`）
- `[L3 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`（条件：`L391 if (memberList != null && !memberList.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.JobServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276`（条件：`L391 if (memberList != null && !memberList.isEmpty())`）

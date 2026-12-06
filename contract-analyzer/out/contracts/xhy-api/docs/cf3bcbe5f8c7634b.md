# `GET /mina/wx/my/userAttendList` — 会员动态列表，year 为空查全部，有值按自然年

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `cf3bcbe5f8c7634b` |
| 声明路径模板 | `/${minaCp.name}/wx/my/userAttendList` |
| 解析后路径 | `/mina/wx/my/userAttendList` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMyInfoController#userAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L564-L581` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：49） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `myMemberId` | `java.lang.Long` | 否 | - |  |
| `query` | `subjectType` | `java.lang.Integer` | 否 | - |  |
| `query` | `year` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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
      "properties": {
        "list": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "companyId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "title": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "participantNames": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss"
              },
              "subjectTypeShow": {
                "type": [
                  "string",
                  "null"
                ]
              }
            },
            "x-javaType": "com.shy.db.vo.UserAttendListVo"
          }
        },
        "total": {
          "type": [
            "integer",
            "null"
          ],
          "x-javaType": "java.lang.Long"
        }
      },
      "x-javaType": "com.shy.db.vo.PageRespVo<com.shy.db.vo.UserAttendListVo>"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员动态列表接口（GET /mina/wx/my/userAttendList）：shId 必填，myMemberId 可选，@RequestUser 注入 userId。服务层先经 zp_login 与 xhy_member 校验本人或单位员工身份（不通过抛 447），year 非空时校验 2000~2100 并折算自然年起止；随后按会员类型分页查询 xhy_user_attend（单位会员按 companyId 走 getCompanyAttendList，个人走 getUserAttendList），回填事项标题与参与者姓名后返回业务码 0。只读接口，无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器时执行） | 接收 shId（必填）、myMemberId/subjectType/year/keyword（可选）、page=1/size=10 默认值及 @RequestUser userId | WxMyInfoController#userAttendList | 参数绑定成功并进入身份校验 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L564-L578` |
| 2 | 无条件（前置校验通过后执行） | getSelfMemberId 先 AssertUtils.notNull(shId) 与 AssertUtils.notNull(userId)，再经 loginReadSpi.getByUserId 读 zp_login；memberId 优先取 myMemberId，否则取登录记录 memberId，为空则报「请先登录会员」 | zp_login | 得到目标 memberId；shId/userId 缺失或 memberId 无效时抛 447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L232-L239`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L36-L42` |
| 3 | 无条件（前置校验通过后执行） | getMemberById 经 memberReadSpi.getById 主键直查 xhyMemberMapper.selectByPrimaryKey(memberId)，并校验 member 非空且 shId 一致 | xhy_member | 得到会员信息；不存在或跨租户时报「会员信息不存在」447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L241-L242`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58` |
| 4 | 无条件（前置校验通过后执行） | 本人（loginMemberId==memberId 或 member.getUserId()==userId）直接放行；否则 memberUserSpi.getByMemberIdWithCompanyEmployee 读 xhy_member_user/xhy_user 校验单位员工归属，不属于则报「无权查看该会员动态」447 | xhy_member_user, xhy_user | 校验通过返回 memberId，否则抛 447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L243-L251`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L183-L194` |
| 5 | 仅在 L317 if (year != null) 成立时触发 | buildYearRange 校验 year 在 2000~2100 之间（否则报「年份不正确」447），并用开始/结束时间构造自然年起止；year 为空则 startTime/endTime 为 null（不限年份） | 年份筛选条件 | 确定 startTime/endTime 或不做年份限制 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L322`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402` |
| 6 | 无条件（前置校验通过后执行） | queryAttendList 校验 memberId/userId 至少一个有值；keyword 非空时转义 LIKE 并先按姓名或事项标题受限查询 id 集合，均无匹配则直接返回空分页 | keyword 过滤 | 得到 keyword 命中的 nameUserIds/titleSubjectIds 或空结果 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L174-L190` |
| 7 | 仅在 L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) 成立时触发 | PageHelper.startPage(page,size) 后 userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) 查询 xhy_user_attend | xhy_user_attend | 单位会员按 companyId 返回动态（同参与主体仅展示最新一条），companyId 无效时返回空页 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L200-L208` |
| 8 | 仅在 L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) 成立时触发 | PageHelper.startPage(page,size) 后 userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds) 查询 xhy_user_attend | xhy_user_attend | 个人会员按 userId 返回动态，userId 无效时返回空页 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L209-L215` |
| 9 | 仅在 L194 else !(memberId != null && memberId > 0) 成立时触发 | PageHelper.startPage(page,size) 后 userAttendMapper.getUserAttendList(shId,userId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) 按传入 userId 直查 xhy_user_attend | xhy_user_attend | 返回该用户的动态分页列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L217-L220` |
| 10 | 无条件（查询结果返回后执行） | 结果非空时按 subjectTypeCode 分组，经 titleProvider 读 zp_training_course/zp_examination/xhy_continue_education/zp_questionnaire 回填标题并读 xhy_member_user/xhy_member 等回填参与者姓名，转 VO 后返回 ok(PageRespVo.page(list)) | xhy_user_attend, zp_training_course, HTTP 响应体 | 返回 HTTP 200、业务码 0，data 为分页后的 UserAttendListVo 列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L222-L229`, `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L579-L580` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/subjectType/year/page/size 参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文缺失，无法注入 userId → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- shId 或 userId 为空（AssertUtils.notNull 断言失败） → 返回 HTTP 200、业务码 447（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L234-L235`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- myMemberId 与登录记录均拿不到有效 memberId（为空或 <=0） → 返回 HTTP 200、业务码 447，提示「请先登录会员」（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L239`）
- 按 memberId 查不到会员，或会员 shId 与入参 shId 不一致 → 返回 HTTP 200、业务码 447，提示「会员信息不存在」（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L242`）
- 既非本人也非该会员的单位员工 → 返回 HTTP 200、业务码 447，提示「无权查看该会员动态」（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L250`）
- 仅在 L317 if (year != null) 成立且 year < 2000 或 year > 2100 时 → 返回 HTTP 200、业务码 447，提示「年份不正确」（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399`）

### 5.4 静态不可判定 / 待核实项

- 标题回填与参与者姓名填充的下层方法源码被截断，具体 SQL 与动态查询条件无法静态确定。
- PageHelper 分页参数 page/size 未做范围校验，越界行为由分页插件决定。
- xhy_user_attend 的两个 XML 查询含 choose/foreach 动态标签，最终 SQL 取决于 memberId/subjectType/keyword 组合。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user_attend` | L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | `userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L207` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L89-103` |
| `read` (SELECT) | `xhy_user_attend` | L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | `userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L214` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72` |
| `read` (SELECT) | `xhy_user_attend` | L194 else !(memberId != null && memberId > 0) | `userAttendMapper.getUserAttendList(shId,userId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L219` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `xhy_member` | 无条件 | `xhyMemberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L57` |
| `read` (SELECT) | `xhy_member_user` | L795 if (userType == null) | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_user` | L795 if (userType == null) | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_member` | L795 if (userType == null) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_user` | L795 if (userType == null) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_member` | L802 if (userType == 1) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_user` | L802 if (userType == 1) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `zp_training_course` | L71 switch (code) | `trainingCourseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L75` |
| `read` (SELECT) | `zp_examination` | L71 switch (code) | `examinationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L82` |
| `read` (SELECT) | `xhy_continue_education` | L71 switch (code) | `continueEducationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L89` |
| `read` (SELECT) | `zp_questionnaire` | L332 if (titleService.getSupportedCodes().contains(code)) | `questionnaireMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L46` |
| `read` (SELECT) | `xhy_user_attend` | L411 if (companyId != null && companyId > 0) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L452` |
| `read` (SELECT) | `xhy_member` | L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType())) | `memberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116` |
| `read` (SELECT) | `xhy_user` | L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType())) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L234` |
| `read` (SELECT) | `xhy_user` | L181 if (keywordSearch) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| `read` (SELECT) | `zp_training_course` | L39 switch (code) | `trainingCourseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L45` |
| `read` (SELECT) | `zp_examination` | L39 switch (code) | `examinationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L39 switch (code) | `continueEducationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L57` |
| `read` (SELECT) | `zp_questionnaire` | L158 if (titleService.getSupportedCodes().contains(code)) | `questionnaireMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L33` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(shId,"shId")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(userId,"userId")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(memberId == null \|\| memberId <= 0,"请先登录会员")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L239` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(member == null \|\| !Objects.equals(member.getShId(),shId),"会员信息不存在")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L242` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!belongs,"无权查看该会员动态")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L250` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L317 if (year != null) | `AssertUtils.error(year == null \|\| year < 2000 \|\| year > 2100,"年份不正确")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error((memberId == null \|\| memberId == 0) && (userId == null \|\| userId == 0),"参数错误")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMyInfoController#userAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L564-L581`
- `[L1 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getSelfMemberId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L232-L252`
- `[L1 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getAttendListByYear(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L323`
- `[L2 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`
- `[L2 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L726-L731`
- `[L2 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByMemberIdWithCompanyEmployee(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L183-L194`
- `[L2 service]` `com.shy.db.service.impl.UserAttendServiceImpl#buildYearRange(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402`（条件：`L317 if (year != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserAttendServiceImpl#queryAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L171-L230`
- `[L3 service]` `com.shy.db.member.spi.LoginReadSpiImpl#toBo(com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54`
- `[L3 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`
- `[L3 service]` `com.shy.db.member.spi.MemberReadSpiImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIdWithCompanyEmployee(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L821-L844`
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#toLikeKeyword(java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L353-L356`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#limitKeywordIds(java.util.function.Supplier)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L344-L351`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getIdsByUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L169-L176`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#listSubjectIdsByTitle(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L325-L338`（条件：`L184 if (subjectType != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#emptyAttendPage(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L358-L364`（条件：`L187 if (nameUserIds == null && titleSubjectIds == null)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#toAttendListVos(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L366-L382`（条件：`L222 if (CollUtil.isEmpty(list))`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#setTitle(java.util.Map)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L139-L150`
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#fillParticipantNames(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L404-L430`
- `[L4 service]` `com.shy.db.member.spi.MemberReadSpiImpl#toBo(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L121-L125`
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getAuthCompanyEmployees(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L846-L861`（条件：`L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType()))`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIdAndUserType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L807`
- `[L4 service]` `com.shy.db.service.impl.UserAttendServiceImpl#emptyToNull(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L340-L342`（条件：`L181 if (keywordSearch)`）

# `GET /mina/wx/member_guide/tabs` — tabs

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `63ae8aeda515e0cc` |
| 声明路径模板 | `/${minaCp.name}/wx/member_guide/tabs` |
| 解析后路径 | `/mina/wx/member_guide/tabs` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMemberGuideController#tabs(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L42-L51` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：5） |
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
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端小程序『会员风采』页签查询接口（标注 @ApiDeprecated 3.2.2）。/mina/** 匿名准入，受 Bearer/开发内网免登与请求签名横切约束；绑定必填 shId 后先查 xhy_mina_style_config，memberTitle==1 时直接返回空 data，否则按 roleCode 1/2/3 汇总三类职务并各查一次 zp_member_guide 判断页签是否展示，最终返回页签编号列表。纯只读：无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求绑定与横切校验通过后执行） | 绑定必填查询参数 shId，并调用 chamberConfigService.getMinaStyleConfig(shId)，内部执行 minaStyleConfigMapper.selectByPrimaryKey(shId) 读取 xhy_mina_style_config 租户样式配置。 | xhy_mina_style_config, chamberConfigService.getMinaStyleConfig, shId | 得到 XhyMinaStyleConfig chamberSetting（含 memberTitle 字段）。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L42-L45`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L61-L64` |
| 2 | 仅在 chamberSetting.getMemberTitle() == 1 成立时触发 | 直接 return ResponseUtil.ok() 返回空 data，跳过后续职务与风采查询。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为空。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L46-L48` |
| 3 | 仅在 chamberSetting.getMemberTitle() != 1 成立时触发 | 调用 memberGuideService.getMemberTabs(shId)（MemberGuideServiceImpl#getMemberTabs）构建页签，方法内按 roleCode=1/2/3 依次生成三类职务 id 列表。 | memberGuideService.getMemberTabs | 进入页签判定流程，方法返回 List<Integer> 页签编号。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L49-L50`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L296-L302` |
| 4 | 无条件（getMemberTabs 内部依次执行三类职务查询） | 依次调用 jobService.getJobIdsByLessRoleCode(1,shId,0) 与两次 getJobIdsByRoleCode(shId,2,0)/(shId,3,0)，内部通过 jobMapper.selectByExample(example) 读取 zp_job（shId、deleted=0、forbidden=0 及 roleCode/type 条件）。 | zp_job, jobMapper.selectByExample | 得到 roleCode<=1、==2、==3 三类职务 id 列表，可能为空。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L917-L929`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L654-L666` |
| 5 | 仅在对应 jobIds 非空时触发（jobIds 为空时按空列表跳过查询） | 对三类 jobIds 分别调用 memberGuideMapper.getListByJobIds(shId,jobIds)，按 XML foreach 动态条件关联读取 zp_member_guide 与 xhy_member，命中即向 result 追加页签编号。 | zp_member_guide, xhy_member, memberGuideMapper.getListByJobIds | 得到 1/2/3 子集组成的页签列表，由控制器 ResponseUtil.ok(memberTabs) 返回，业务码 0。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302-L321`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |

### 5.3 边界条件与异常分支

- 请求缺少必填查询参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 无法转换为 Integer（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- xhy_mina_style_config 中 memberTitle == 1（关闭会员风采页签） → 返回 HTTP 200、业务码 0，data 为空，不再查询职务与风采记录。（`xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L46-L48`）
- 三类职务查询均无匹配职务，或对应 jobIds 下均无 zp_member_guide 记录 → 返回 HTTP 200、业务码 0，data 为空数组。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302-L321`）

### 5.4 静态不可判定 / 待核实项

- xhy_mina_style_config 按 shId 查不到时 chamberSetting 为 null，L46 直接调用 getMemberTitle() 可能触发 NPE，digest 未给出空值兜底与异常映射。
- TkMemberGuideMapper.xml#L130-144 仅知含 foreach 动态条件，具体 join 与租户过滤字段未在 digest 中展开。
- PageHelper.startPage(1,1,false) 仅用于三次存在性判定，分页插件在连续调用间的具体行为未展开。
- /mina/** 匿名准入、开发环境内网免登与请求签名豁免的生效条件依赖运行环境配置。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_mina_style_config` | 无条件 | `minaStyleConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L63` |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L310` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L310` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L318` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberGuideMapper.getListByJobIds(shId,jobIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L318` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L927` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L664` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMemberGuideController#tabs(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L42-L51`
- `[L1 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getMinaStyleConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L61-L64`
- `[L1 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#getMemberTabs(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L296-L323`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#getJobIdsByLessRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L917-L929`
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#getJobIdsByRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L654-L666`

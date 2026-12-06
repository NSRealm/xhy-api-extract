# `POST /mina/wx/examination/confirmResultSign` — 确认考试成绩签名

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b1b3bb3c5e403eec` |
| 声明路径模板 | `/${minaCp.name}/wx/examination/confirmResultSign` |
| 解析后路径 | `/mina/wx/examination/confirmResultSign` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExaminationController#confirmResultSign(com.shy.db.bo.ExaminationResultSignBo,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L112-L117` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `bo` | `com.shy.db.bo.ExaminationResultSignBo` | 是 | - |  |

#### 请求对象展开：`bo` (`com.shy.db.bo.ExaminationResultSignBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `resultId` | `java.lang.Long` | 是 | NotNull |  |
| `signPic` | `java.lang.String` | 是 | NotBlank, Size |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（11 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `zp_examination_result` | 无条件 | `examinationResultMapper.confirmResultSign(result.getShId(),userId,resultId,signPic)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2317` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L388-393` |
| `read` (SELECT) | `zp_examination_result` | L2318 if (updated == 0) | `examinationResultMapper.getResultSignForUpdate(result.getShId(),userId,resultId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2320` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L395-399` |
| `read` (SELECT) | `zp_examination_result` | 无条件 | `examinationResultMapper.selectByPrimaryKey(resultId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2328` |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByPrimaryKey(examinationId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_exercise` | L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isSignConfirmEnabled(result.getShId(),examination) \|\| !Objects.equals(result.getExaminationType(),1),"当前考试无需签名确认！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()),"考试尚未交卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Boolean.TRUE.equals(result.getNeedCorrect()) \|\| !getCanViewExamResult(examination),"考试成绩尚未公布！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(signPic),"签名图片地址不合法！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2308` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!key.matches(ownedPrefix + "[a-zA-Z0-9-]+/[a-zA-Z0-9_-]+_signa\\.(?i:png\|jpg\|jpeg)"),"签名图片不属于当前考生！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2311` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2313 if (StrUtil.isNotBlank(result.getSignPic())) | `AssertUtils.error(!Objects.equals(signPic,result.getSignPic()),"考试已签名，不能重复签名！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2314` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2318 if (updated == 0) | `AssertUtils.error(!Objects.equals(signPic,savedSignPic),"考试已签名，不能重复签名！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2321` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"未找到个人信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2327` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(result == null \|\| Boolean.TRUE.equals(result.getDeleted()),"未找到考试参与记录！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2329` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(result.getUserId(),userId) \|\| !Objects.equals(result.getShId(),user.getShId()),"无权操作该考试记录！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2330` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L262 if (examination == null) | `new ValidateException("未找到考试信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2298`), `@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2299`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExaminationController#confirmResultSign(com.shy.db.bo.ExaminationResultSignBo,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L112-L117`
- `[L1 service]` `com.shy.db.service.impl.ExaminationServiceImpl#confirmResultSign(java.lang.Long,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2297-L2323`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getOwnedResult(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2325-L2333`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getExaminationById(java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L259-L268`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#isSignConfirmEnabled(java.lang.Integer,com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1636-L1642`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getCanViewExamResult(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3985-L4000`
- `[L2 other]` `com.shy.common.util.XhyStorageUrlUtils#isTrustedStorageUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50`
- `[L2 component]` `com.shy.common.util.COSClientUtils#getKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#setExerciseInfo(com.shy.common.itfc.ExerciseEnable)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123`
- `[L3 component]` `com.shy.common.util.COSClientUtils#decodeUtf8Key(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseId()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12`
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getExercise(java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#setOpenExercise(java.lang.Boolean)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseQuestionnaire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseSourceType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#setExercisePaperIds(java.util.List)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#parsePaperIds(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）

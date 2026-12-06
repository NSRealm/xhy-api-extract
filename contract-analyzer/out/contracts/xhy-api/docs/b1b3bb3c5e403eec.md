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
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端确认考试成绩签名接口（POST /mina/wx/examination/confirmResultSign），@Validated 请求体与 @RequestUser 注入当前用户 ID，处于 /mina/** 匿名+Bearer 令牌与请求签名约束下，方法带 @Transactional 与写库数据源。流程为校验用户、考试结果归属、签名开关/交卷/成绩公布状态及签名图片可信性与归属，随后条件更新 zp_examination_result 签名图片，更新 0 行时当前读确认幂等；失败返回 HTTP 200 业务码 447/426。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | WxExaminationController.confirmResultSign 接收 ExaminationResultSignBo 与 @RequestUser userId，调用 examinationService.confirmResultSign(userId, resultId, signPic)。 | WxExaminationController#confirmResultSign, @RequestUser userId | 进入签名确认服务。 | `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L112-L117` |
| 2 | 无条件（前置校验通过后执行） | userService.getById(userId) 经 userMapper.selectByPrimaryKey 查询 xhy_user，为 null 抛 447「未找到个人信息！」。 | xhy_user, userMapper.selectByPrimaryKey | 取得当前用户及其 shId；用户不存在则 447。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2325-L2327`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 3 | 无条件（前置校验通过后执行） | examinationResultMapper.selectByPrimaryKey(resultId) 查 zp_examination_result，为空或 deleted 抛 447；结果不属于当前用户/租户抛 447「无权操作该考试记录！」。 | zp_examination_result, examinationResultMapper.selectByPrimaryKey | 取得归属校验通过的考试结果记录。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2328-L2331` |
| 4 | 无条件（前置校验通过后执行） | getExaminationById 查 zp_examination，为空抛 447；exerciseId>0 时再经 exerciseMapper.selectByPrimaryKey 查 xhy_exercise 填充演练配置。 | zp_examination, xhy_exercise, exerciseMapper.selectByPrimaryKey | 取得考试配置（deployType、signConfirm、endTime 等）。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L259-L268`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123` |
| 5 | 无条件（前置校验通过后执行） | 校验 isSignConfirmEnabled 且 examinationType==1，否则 447「当前考试无需签名确认！」；再校验已交卷 commited，否则 447「考试尚未交卷！」。 | isSignConfirmEnabled, ZpExaminationResult.commited | 仅正式考试且已交卷才允许签名。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303-L2305` |
| 6 | 无条件（前置校验通过后执行） | 校验 needCorrect 非真且 getCanViewExamResult 允许查看成绩，否则抛 447「考试成绩尚未公布！」。 | getCanViewExamResult, needCorrect | 成绩已公布才允许确认签名。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306-L2307`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3985-L4000` |
| 7 | 无条件（前置校验通过后执行） | 校验签名图片为可信存储地址且 key 匹配 shy/<shId>/examination/<userId>/..._signa.(png\|jpg\|jpeg)，否则抛 447。 | XhyStorageUrlUtils.isTrustedStorageUrl, COSClientUtils.getKey | 签名图片地址合法且归属当前考生才继续。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2308-L2312`, `xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50` |
| 8 | 仅在 L2313 if (StrUtil.isNotBlank(result.getSignPic())) 成立时触发 | 记录已有签名图片时：图片一致直接 return 幂等成功，不一致抛 447「考试已签名，不能重复签名！」。 | ZpExaminationResult.signPic, StrUtil.isNotBlank | 重复提交同图返回成功，不同图则 447。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2313-L2315` |
| 9 | 仅在 result.signPic 为空白（尚未签名）时触发 | examinationResultMapper.confirmResultSign(shId,userId,resultId,signPic) 条件更新 zp_examination_result 签名图片（@Transactional @DataSource(WRITE)）。 | zp_examination_result, examinationResultMapper.confirmResultSign | 返回受影响行数 updated，1 行表示签名保存成功。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2317`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L388-393` |
| 10 | 仅在 L2318 if (updated == 0) 成立时触发 | getResultSignForUpdate 当前读已保存签名图片，与本次不一致则抛 447「考试已签名，不能重复签名！」。 | zp_examination_result, examinationResultMapper.getResultSignForUpdate | 并发下同一图片视为幂等成功；不同图片则 447。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2318-L2321`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L395-399` |
| 11 | 无条件（前置校验通过后执行） | controller 以 ResponseUtil.ok() 返回成功（无业务数据）。 | ResponseUtil.ok | HTTP 200，业务码 0，返回空成功响应。 | `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L116` |

### 5.2 副作用汇总

- **db_write** `zp_examination_result`：examinationResultMapper.confirmResultSign(result.getShId(),userId,resultId,signPic) 条件更新考试结果签名图片（XML 条件 UPDATE）。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2317`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L388-393`）
- **transaction** `@Transactional(rollbackFor=Exception.class) + @DataSource(DataSourceType.WRITE) ExaminationServiceImpl.confirmResultSign`：签名确认的校验与条件更新在写库数据源事务内执行，抛出异常时回滚。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2298-L2299`）

### 5.3 边界条件与异常分支

- userId 对应的用户不存在 → 返回 HTTP 200、业务码 447，提示「未找到个人信息！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2327`）
- resultId 对应考试结果不存在或已删除 → 返回 HTTP 200、业务码 447，提示「未找到考试参与记录！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2329`）
- 考试结果不属于当前用户或租户不匹配 → 返回 HTTP 200、业务码 447，提示「无权操作该考试记录！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2330`）
- 考试记录关联的考试不存在 → 返回 HTTP 200、业务码 447，提示「未找到考试信息！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263`）
- 考试未开启签名确认或非正式考试（examinationType!=1） → 返回 HTTP 200、业务码 447，提示「当前考试无需签名确认！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303`）
- 考试尚未交卷，或成绩未公布（needCorrect 为真 / deployType 不允许查看） → 返回 HTTP 200、业务码 447，提示「考试尚未交卷！」或「考试成绩尚未公布！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2305`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306`）
- @RequestUser 上下文缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 签名图片地址不可信、key 不属于当前考生，或已签名后重复提交不同图片 → 返回 HTTP 200、业务码 447，提示「签名图片地址不合法！」「签名图片不属于当前考生！」或「考试已签名，不能重复签名！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2308`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2314`）

### 5.4 静态不可判定 / 待核实项

- isSignConfirmEnabled 依赖考试 type/deployType/signConfirm 配置，具体配置值来源不在本接口闭包内。
- confirmResultSign 条件 UPDATE 的 WHERE 条件（含签名图片为空）由 XML 给出，完整 SQL 未展开。
- 已签名同图片分支直接 return，幂等语义依赖事务内快照读取，并发下由 updated==0 分支兜底。
- getCanViewExamResult 依赖 examination.deployType 与 endTime，未配置时的可见性默认值由源码分支推断。

### 5.5 静态确定性行为证据表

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

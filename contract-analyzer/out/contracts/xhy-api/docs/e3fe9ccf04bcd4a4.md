# `GET /mina/wx/signUp/activityExpertContractContext` — 获取活动专家劳务合同

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e3fe9ccf04bcd4a4` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/activityExpertContractContext` |
| 解析后路径 | `/mina/wx/signUp/activityExpertContractContext` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityExpertContractController#activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |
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
| `query` | `xh_id` | `java.lang.Integer` | 是 | - |  |
| `query` | `id` | `java.lang.Long` | 是 | - |  |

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
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "activityName": {
          "type": [
            "string",
            "null"
          ]
        },
        "feeName": {
          "type": [
            "string",
            "null"
          ]
        },
        "expertTask": {
          "type": [
            "string",
            "null"
          ]
        },
        "username": {
          "type": [
            "string",
            "null"
          ]
        },
        "amount": {
          "type": [
            "number",
            "null"
          ]
        },
        "backgroundUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "content": {
          "type": [
            "string",
            "null"
          ]
        },
        "signed": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "expertInvoiceEnabled": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "signatureUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedContractUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedContractHash": {
          "type": [
            "string",
            "null"
          ]
        },
        "signedTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        }
      },
      "x-javaType": "com.shy.db.vo.ActivityExpertContractContextVo"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端查询活动专家劳务合同上下文（GET /mina/wx/signUp/activityExpertContractContext）：/mina/** 匿名准入叠加 Bearer 与内网免登、请求签名校验，@RequestUser 注入当前用户 ID。依次读取 xhy_sign_up_expert、zp_expert_info、xhy_sign_up_info、xhy_user 完成参数与租户/归属校验；未签署合同时再读 xhy_labor_contract_template 渲染合同内容，组装 ActivityExpertContractContextVo 返回。接口只读，无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（HTTP 请求进入控制器即执行） | 解析必填查询参数 xh_id、id 并注入 @RequestUser userId，调用 activityExpertContractService.getContext(shId,userId,id) | WxActivityExpertContractController, ActivityExpertContractServiceImpl.getContext | 进入业务层，最终由 ResponseUtil.ok 包装返回 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31` |
| 2 | 仅在 L142 if (shId == null \|\| userId == null \|\| signUpExpertId == null) 成立时触发 | loadAndAssertAccess 校验 xh_id、当前用户、id 三个参数，任一为空即抛 BizException（参数错误） | ActivityExpertContractServiceImpl.loadAndAssertAccess | 返回 HTTP 200，抛 BizException「参数错误」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L142-L144` |
| 3 | 无条件（参数非空后执行） | 调用 signUpExpertMapper.selectByPrimaryKey(signUpExpertId) 读 xhy_sign_up_expert，校验未删除且 shId 与 xh_id 一致 | xhy_sign_up_expert, signUpExpertMapper.selectByPrimaryKey | 记录不存在或已删除抛「未找到活动专家记录」，shId 不一致抛「无权限访问该活动专家记录」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L145-L153` |
| 4 | 无条件（活动专家记录校验通过后执行） | 调用 expertService.getExpertById 经 expertInfoMapper.selectByPrimaryKey(id) 读 zp_expert_info，校验 expertInfo.userId 等于当前用户 | zp_expert_info, expertInfoMapper.selectByPrimaryKey | 专家信息不存在或归属不符抛 BizException「无权限访问该活动专家记录」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L155-L158`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112` |
| 5 | 无条件（专家归属校验通过后执行） | 调用 signUpInfoService.getSignUpInfoById 经 signUpInfoMapper.selectByPrimaryKey(id) 读 xhy_sign_up_info，校验其 shId 与 xh_id 一致 | xhy_sign_up_info, signUpInfoMapper.selectByPrimaryKey | 报名配置不存在或 shId 不一致抛 BizException「未找到活动报名配置」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L159-L162`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62` |
| 6 | 无条件（报名配置校验通过后执行） | 校验 signUpExpert.signStatus 必须为 TRUE | xhy_sign_up_expert | 否则抛 BizException「请先提交专家表单」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L163-L165` |
| 7 | 无条件（专家表单提交校验通过后执行） | 调用 userService.getById 经 userMapper.selectByPrimaryKey(userId) 读 xhy_user，校验其 shId 与 xh_id 一致 | xhy_user, userMapper.selectByPrimaryKey | 用户不存在或 shId 不一致抛 BizException「未找到专家用户信息」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L166-L169`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 8 | 仅在 L178 else !(signed) 时触发 | 未签署时先校验活动 expertContractEnabled，再调 laborContractTemplateMapper.selectByExampleLimitOne(example) 读 xhy_labor_contract_template 并替换 #{...} 变量 | xhy_labor_contract_template, laborContractTemplateMapper.selectByExampleLimitOne | 生成待签合同内容与背景图；活动未开启合同或模板不可用时抛对应 BizException | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L182-L185`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L47-L49` |
| 9 | 无条件（上下文数据准备完成后执行） | 封装 ActivityExpertContractContextVo（活动名、费用事项、专家任务、金额、背景、内容、签署状态、发票代开开关等），由 ResponseUtil.ok 返回 | ActivityExpertContractContextVo, ResponseUtil.ok | HTTP 200，业务码 0，返回合同上下文 JSON | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L188-L203`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 xh_id 或 id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- xh_id 或 id 参数类型转换失败、绑定校验失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文注入缺失（如 NoAuthorityException） → 返回 HTTP 200、业务码 426（GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 活动专家记录不存在或已逻辑删除 → 返回 HTTP 200，抛 BizException「未找到活动专家记录」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L148-L150`）
- 记录 shId 与 xh_id 不一致，或专家 userId 与当前用户不一致 → 返回 HTTP 200，抛 BizException「无权限访问该活动专家记录」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L151-L152`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L156-L157`）
- signUpExpert.signStatus 不为 TRUE → 返回 HTTP 200，抛 BizException「请先提交专家表单」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L163-L164`）
- 未签署且活动未开启专家合同 → 返回 HTTP 200，抛 BizException「当前活动无需签署劳务合同」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L207-L208`）
- 协会无启用劳务合同模板、模板内容为空或 shId 为空 → 返回 HTTP 200，抛 BizException「协会尚未配置可用的劳务合同模板」或「协会ID不能为空」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L214-L215`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L44-L45`）

### 5.4 静态不可判定 / 待核实项

- 本接口 responses 未给出 BizException 的业务码映射，参数/权限类业务异常的实际业务码无法静态确认。
- Jsoup 模板变量替换仅处理文本节点，#{...} 出现在 HTML 属性或样式内时是否保留未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByIdForUpdate(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L146` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByPrimaryKey(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L147` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_labor_contract_template` | L178 else !(signed) | `laborContractTemplateMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L49` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L142 if (shId == null \|\| userId == null \|\| signUpExpertId == null) | `new BizException("参数错误")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L143` |
| `com.shy.common.exception.BizException` | `-` | L148 if (signUpExpert == null \|\| Boolean.TRUE.equals(signUpExpert.getDeleted())) | `new BizException("未找到活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L149` |
| `com.shy.common.exception.BizException` | `-` | L151 if (!Objects.equals(signUpExpert.getShId(),shId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L152` |
| `com.shy.common.exception.BizException` | `-` | L156 if (expertInfo == null \|\| !Objects.equals(expertInfo.getUserId(),userId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L157` |
| `com.shy.common.exception.BizException` | `-` | L160 if (signUpInfo == null \|\| !Objects.equals(signUpInfo.getShId(),shId)) | `new BizException("未找到活动报名配置")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L161` |
| `com.shy.common.exception.BizException` | `-` | L163 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | `new BizException("请先提交专家表单")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L164` |
| `com.shy.common.exception.BizException` | `-` | L167 if (user == null \|\| !Objects.equals(user.getShId(),shId)) | `new BizException("未找到专家用户信息")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L168` |
| `com.shy.common.exception.BizException` | `-` | L207 if (!Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled())) | `new BizException("当前活动无需签署劳务合同")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L208` |
| `com.shy.common.exception.BizException` | `-` | L214 if (template == null \|\| !Boolean.TRUE.equals(template.getEnabled()) \|\| StringUtils.isBlank(template.getC...) | `new BizException("协会尚未配置可用的劳务合同模板")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L215` |
| `com.shy.common.exception.BizException` | `-` | L44 if (shId == null) | `new BizException("协会ID不能为空")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L45` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityExpertContractController#activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31`
- `[L1 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#getContext(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L84-L88`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L141-L171`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#buildContext(com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L173-L204`
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#assertContractRequired(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L206-L210`（条件：`L178 else !(signed)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#getEnabledTemplate(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L212-L218`（条件：`L178 else !(signed)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#resolveTemplateContent(java.lang.String,com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L220-L238`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.service.impl.LaborContractTemplateServiceImpl#getByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L42-L50`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#formatAmount(java.math.BigDecimal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L252-L254`（条件：`L178 else !(signed)`）
- `[L4 service]` `com.shy.db.service.impl.ActivityExpertContractServiceImpl#collectTextNodes(org.jsoup.nodes.Element)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L240-L250`（条件：`L178 else !(signed)`）

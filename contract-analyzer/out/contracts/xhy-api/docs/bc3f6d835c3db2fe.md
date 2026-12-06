# `POST /admin/activityTag/batchAddTags` — 批量给主体添加标签

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bc3f6d835c3db2fe` |
| 声明路径模板 | `/admin/activityTag/batchAddTags` |
| 解析后路径 | `/admin/activityTag/batchAddTags` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityTagController#batchAddTags(com.shy.common.dto.AcitivityTagDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java#L72-L77` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `acitivityTagDto` | `com.shy.common.dto.AcitivityTagDto` | 是 | - |  |

#### 请求对象展开：`acitivityTagDto` (`com.shy.common.dto.AcitivityTagDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - | 管理端由 RequestBodyAdvice 用登录租户覆盖 |
| `signUserIds` | `java.util.List<java.lang.Long>` | 是 | NotNull |  |
| `tagId` | `java.lang.Long` | 是 | NotNull |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端批量给报名主体添加活动标签（POST /admin/activityTag/batchAddTags），admin_required 鉴权，请求体 AcitivityTagDto 携带 tagId、shId、signUserIds。服务先校验标签可用与报名人员归属，再去重已打过的关系，批量写入 xhy_sign_user_tag，随后按每人剩余标签重算冗余 tagId 并更新/清空 xhy_sign_up_user；无事务、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestBody @Validated AcitivityTagDto acitivityTagDto 并调用 activityTagService.batchAddTags(acitivityTagDto)。 | acitivityTagDto, tagId, signUserIds | 进入服务层 batchAddTags。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java#L72-L77` |
| 2 | 无条件（前置校验通过后执行） | requireAvailableTag(tagId, shId)：tagId 为空抛错；否则 tagMapper.selectByPrimaryKey(tagId) 查 zp_activity_tag，标签不存在/已删除或 shId 既非 0 也不等于当前租户时抛错。 | zp_activity_tag, tagId | 校验失败抛 ValidateException（业务码 447“标签不存在！”）；通过则继续。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L374-L386` |
| 3 | 无条件（前置校验通过后执行） | requireSignUpUsers(signUserIds, shId)：列表为空抛错；去重去 null 后 signUpUserMapper.selectCountByExample 统计 xhy_sign_up_user（shId+id in+deleted=0），数量与入参不一致抛错。 | xhy_sign_up_user, signUserIds | 校验失败抛业务码 447（“报名人员不能为空！”/“报名人员不存在！”）；通过则继续。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L388-L404` |
| 4 | 无条件（前置校验通过后执行） | getBySignUserIdsAndTag(shId, signUserIds, tagId) 用 userTagMapper.selectByExample 查 xhy_sign_user_tag 已存在关系，并把已打过该标签的 signUserId 从入参列表中 removeAll。 | xhy_sign_user_tag | 入参 signUserIds 只保留尚未打该标签的人员。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L426-L430`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L367-L372` |
| 5 | 仅在 L432 if (acitivityTagDto.getSignUserIds().isEmpty()) 成立时触发 | 直接 return，跳过批量插入与冗余标签更新（全部人员已打过该标签，避免空 IN 查询）。 | acitivityTagDto.signUserIds | 接口正常返回，不产生任何写库。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L431-L434` |
| 6 | 无条件（前置校验通过后执行） | 为剩余 signUserId 构造 XhySignUserTag（SequenceUtils.getLongSequence() 生成 id，补 createTime/updateTime），userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems) 批量写入 xhy_sign_user_tag。 | xhy_sign_user_tag | 新增人员-标签关系落库。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L435-L446` |
| 7 | 无条件（前置校验通过后执行） | dealTag(shId, signUserIds)：getSignUserTagBySignUserIds(shId, signUserIds) 读 xhy_sign_user_tag（deleted=0，shId 非空时限定 shId），按 signUserId 分组出每人剩余 tagId 列表。 | xhy_sign_user_tag | 得到 userTagMap 供重算冗余 tagId 使用。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L448`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L358-L365` |
| 8 | 仅在 L457 if (userTagMap.containsKey(e)) 成立时触发 | getMinTagId(该用户 tagIds) 取 sortOrder 最靠前的标签（多标签时 tagMapper.selectByExample 查 zp_activity_tag），再 signUpUserWriteSupport.updateById 调 signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 回写冗余 tagId。 | xhy_sign_up_user, zp_activity_tag | 报名人 xhy_sign_up_user.tagId 更新为当前排序最靠前标签。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L457-L462`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L36-L39` |
| 9 | 仅在 L457 else !(userTagMap.containsKey(e)) 成立时触发 | signUpUserWriteSupport.clearTagId(shId, e) 调 signUpUserMapper.clearTagId 清空该报名人在 xhy_sign_up_user 上的冗余标签。 | xhy_sign_up_user | 报名人冗余标签被清空（当时无任何剩余标签）。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L463-L465`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L44-L46` |
| 10 | 无条件（前置校验通过后执行） | 控制器 return ResponseUtil.ok()。 | HTTP 响应 | 返回 HTTP 200、业务码 0，data 为空。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java#L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_user_tag`：userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems) 批量插入人员-标签关系（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L446`）
- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 在 L457 if (userTagMap.containsKey(e)) 时回写 tagId；signUpUserMapper.clearTagId(shId,signUserId) 在 else 分支清空 tagId（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L45`）

### 5.3 边界条件与异常分支

- tagId 为空（请求体未带标签 id） → 返回 HTTP 200、业务码 447“标签不存在！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L378-L379`）
- 标签不存在、已删除，或标签 shId 既非 0 也不等于当前租户 shId → 返回 HTTP 200、业务码 447“标签不存在！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L381-L384`）
- signUserIds 为空或去重去 null 后为空 → 返回 HTTP 200、业务码 447“报名人员不能为空！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L392-L397`）
- 存在 signUserId 不属于当前 shId（未删除报名人数量与入参不一致） → 返回 HTTP 200、业务码 447“报名人员不存在！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L401-L402`）
- 全部待处理人员均已打过该标签（移除已存在关系后列表为空） → 返回 HTTP 200、业务码 0，直接 return，不产生写库（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L431-L434`）
- SequenceUtils.getLongSequence() 检测到时钟回拨 → 抛出 RuntimeException“Clock moved backwards. Refusing to generate id”，digest 标注 HTTP 200 但未给出业务码（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- AcitivityTagDto 的 @Validated 约束以及 shId 来源未在 digest 展开（控制器未显式 setShId）。
- getMinTagId 仅在标签数>1 时查 zp_activity_tag，sortOrder 的具体语义与默认值未在 digest 说明。
- batchInsertSelectiveWithoutGeneratedKeys 与 clearTagId 的 XML 映射、批量大小未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_sign_user_tag` | 无条件 | `userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L446` |
| `read` (SELECT) | `zp_activity_tag` | 无条件 | `tagMapper.selectByPrimaryKey(tagId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L381` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L401` |
| `read` (SELECT) | `xhy_sign_user_tag` | 无条件 | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L371` |
| `read` (SELECT) | `xhy_sign_user_tag` | 无条件 | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364` |
| `read` (SELECT) | `zp_activity_tag` | L457 if (userTagMap.containsKey(e)) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331` |
| `write` (DML) | `xhy_sign_up_user` | L457 if (userTagMap.containsKey(e)) | `signUpUserMapper.updateByPrimaryKeySelective(signUpUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |
| `write` (UPDATE) | `xhy_sign_up_user` | L457 else !(userTagMap.containsKey(e)) | `signUpUserMapper.clearTagId(shId,signUserId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L45` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L55-61` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L378 if (tagId == null) | `new ValidateException("标签不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L379` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L382 if (tag == null \|\| Boolean.TRUE.equals(tag.getDeleted()) \|\| !(Objects.equals(tag.getShId(),0) \|\| Objects...) | `new ValidateException("标签不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L384` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L392 if (CollectionUtils.isEmpty(signUserIds)) | `new ValidateException("报名人员不能为空！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L393` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L396 if (idList.isEmpty()) | `new ValidateException("报名人员不能为空！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L397` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L401 if (signUpUserMapper.selectCountByExample(example) != idList.size()) | `new ValidateException("报名人员不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L402` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityTagController#batchAddTags(com.shy.common.dto.AcitivityTagDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java#L72-L77`
- `[L1 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#batchAddTags(com.shy.common.dto.AcitivityTagDto)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L422-L449`
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#requireAvailableTag(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L374-L386`
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#requireSignUpUsers(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L388-L404`
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getBySignUserIdsAndTag(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L367-L372`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#dealTag(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L451-L467`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getSignUserTagBySignUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L358-L365`
- `[L3 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getMinTagId(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337`（条件：`L457 if (userTagMap.containsKey(e))`）
- `[L3 component]` `com.shy.db.service.impl.SignUpUserWriteSupport#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39`（条件：`L457 if (userTagMap.containsKey(e))`）
- `[L3 component]` `com.shy.db.service.impl.SignUpUserWriteSupport#clearTagId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L41-L46`（条件：`L457 else !(userTagMap.containsKey(e))`）

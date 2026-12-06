# `POST /admin/expertApply/{id}/audit` — 专家入会审核

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `27eb50afdcc65aa2` |
| 声明路径模板 | `/admin/expertApply/{id}/audit` |
| 解析后路径 | `/admin/expertApply/{id}/audit` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertApplyController#audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L74-L79` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：198） |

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
| `path` | `id` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `applyStatus` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `rejectRemark` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（34 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端专家入会审核：POST /admin/expertApply/{id}/audit 对指定申请执行通过、拒绝或忽略。需管理端 Bearer 会话与 /admin 主体类型校验，shId 由 @RequestShId 注入。方法先按租户查 zp_expert_apply 并校验状态，再按 applyStatus 分支：拒绝/忽略仅回写申请（拒绝另异步推送通知），通过则生成专家编号、保存专家档案与标签归属、复制子表单答案、回写申请并生成专家证书；整体处于 @Transactional(rollbackFor=Exception.class) 内，无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | expertApplyMapper.selectByPrimaryKeyWithTenant(id,shId) 按登录租户查 zp_expert_apply，并校验申请存在、未软删、applyStatus 为 0 或 3 | zp_expert_apply | 校验通过进入状态分支；失败返回 HTTP 200、业务码 447（申请不存在/申请记录已删除/当前申请已审核） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L819`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821` |
| 2 | 仅在 L828 if (applyStatus == 2) 成立时触发 | expertApplyMapper.updateByPrimaryKeySelective(expertApply) 将拒绝状态与 rejectRemark 写入 zp_expert_apply，随后 return 结束审核 | zp_expert_apply | 申请被标记为拒绝，接口返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L829` |
| 3 | 仅在 L831 if (!StrUtil.equals(rejectRemark, AUDIT_REMARK_APPLY_USER_FINISH)) 成立时触发 | subscribeTemplateService.push(shId,applyUser,null,EXPERT_APPLY_FAIL,...) 异步发送拒绝通知，内部 userMessageMapper.insertSelective(message) 写 xhy_user_message | xhy_user_message | 通知异步处理；其失败不影响已落库的拒绝结果，接口仍返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85` |
| 4 | 仅在 L840 if (applyStatus == 3) 成立时触发 | expertApplyMapper.updateByPrimaryKeySelective(expertApply) 仅把忽略状态写入 zp_expert_apply 后 return，不再生成专家数据 | zp_expert_apply | 申请状态置为忽略，接口返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L841` |
| 5 | 仅在 L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) 成立时触发 | xhyNoService.genExpertNo(shId,fields) 按编号规则 genNo，经 XhyNoRuleAllocator 递增或插入 xhy_no_rule、xhy_no_job_level_config 计数 | xhy_no_rule, xhy_no_job_level_config | 生成专家编号并回填编号字段；无编号规则时可能返回空编号 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L286`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447` |
| 6 | 仅在 L237 if (expertFormInfo.getExpertId() == null) 成立时 insert，否则按 L237 else !(expertFormInfo.getExpertId() == null) 更新 | expertService.saveExpertInfo：expertInfoMapper.insertSelective(expertInfo) 新增或 updateByPrimaryKeySelective 更新 zp_expert_info 专家档案 | zp_expert_info | 保存专家档案并返回 expertId 供后续复制答案与生成证书使用 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244` |
| 7 | 仅在 L55 if (!adds.isEmpty()) 或 L59 if (!deleteIds.isEmpty()) 成立时触发 | expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) 新增标签，expertTagMapper.updateByExampleSelective 软删 zp_expert_tag 中待删除标签 | zp_expert_tag | 专家标签集合按本次申请信息同步完成 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170` |
| 8 | 仅在 L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) 成立时触发 | ActorTypeRefServiceImpl.upsert：先 selectByUniqueKey 查 xhy_actor_type_ref，命中软删行则 updateById 恢复（L138），否则 insertSelective 新增主体↔专家类型归属 | xhy_actor_type_ref | 专家与本次申请选择的专家类型建立归属关系；默认类型不建归属 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139` |
| 9 | 仅在 L297 if (exist == null) 成立时 insert，否则按 L297 else !(exist == null) 更新 | UserWriteServiceImpl 保存专家个人用户：userMapper.insertSelective(user) 新建或 updateByPrimaryKeySelective(user) 更新 xhy_user | xhy_user | 专家个人用户档案随审核通过落库 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| 10 | 仅在 L6722 if (!answerList.isEmpty()) 成立时触发 | copySubFormAnswersToExpert 对每个子表单调用 formService.copyFormAnswer，answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) 写 xhy_form_answer | xhy_form_answer | 申请记录下的子表单答案复制到专家 recordId | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723` |
| 11 | 无条件（审核通过分支内执行，前置校验已通过） | expertApplyMapper.updateByPrimaryKeySelective(expertApply) 把 expertId、updateTime 回写到 zp_expert_apply | zp_expert_apply | 申请与新建专家建立关联，后续继续生成证书 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L874` |
| 12 | 无条件（审核通过分支末端执行） | expertService.genExpertCert：memberCertMapper.insertSelective(memberCert) 写 zp_member_cert 生成证书，autoGenRecordMapper.insertSelective(record) 写 xhy_cert_auto_gen_record | zp_member_cert, xhy_cert_auto_gen_record | 专家证书与自动生成流水落库，接口返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1324`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAutoGenServiceImpl.java#L59` |

### 5.2 副作用汇总

- **db_write** `zp_expert_apply`：expertApplyMapper.updateByPrimaryKeySelective 回写审核状态、rejectRemark、expertId、updateTime（拒绝 L829、忽略 L841、通过后 L874）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L829`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L874`）
- **db_write** `zp_expert_info`：expertInfoMapper.insertSelective/updateByPrimaryKeySelective 保存专家档案，证书生成时再次更新专家状态（ExpertCertServiceImpl#L81）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L81`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys 批量复制申请子表单答案到专家记录，另有 insertSelective/updateByPrimaryKeySelective 等答案写入（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective(message) 写入专家申请失败订阅消息（@Async 通知）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **db_write** `xhy_no_rule`：certNoMapper.batchUpdateSelective 更新编号片段配置，noRuleMapper.incrCurrentValue 递增规则当前值（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`）
- **db_write** `xhy_no_job_level_config`：noJobLevelConfigMapper 按 jobLevel/tag/branch 规则 incr 计数或 insertSelective 补齐配置行（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`）
- **db_write** `zp_expert_tag`：expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys 新增标签、updateByExampleSelective 软删标签（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170`）
- **db_write** `xhy_actor_type_ref`：actorTypeRefMapper.updateById 恢复软删归属、insertSelective 新增主体↔专家类型归属（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145`）
- **db_write** `zp_member_cert`：memberCertMapper.insertSelective 生成专家会员证书记录（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1324`）
- **db_write** `xhy_user`：userMapper.insertSelective/updateByPrimaryKeySelective 新建或更新专家个人用户档案（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`）
- **db_write** `xhy_cert_auto_gen_record`：autoGenRecordMapper.insertSelective 记录证书自动生成流水（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAutoGenServiceImpl.java#L59`）
- **transaction** `ExpertApplyServiceImpl.audit`：@Transactional(rollbackFor=Exception.class) 覆盖审核及专家、答案、证书生成等全部读写（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L816`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 applyStatus → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- applyStatus 等参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 登录上下文注入缺失（@RequestShId 抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 按登录租户查不到申请 → 返回 HTTP 200、业务码 447，提示“申请不存在”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821`）
- 申请记录已软删 → 返回 HTTP 200、业务码 447，提示“申请记录已删除”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L822`）
- 申请当前状态不在 {0,3} → 返回 HTTP 200、业务码 447，提示“当前申请已审核”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L823`）
- 专家编号规则未配置可递增片段 → 返回 HTTP 200、业务码 447，提示“请先设置可递增的编号规则！”（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`）
- 发证时协会数据缺失 → 返回 HTTP 200、业务码 447，提示“协会数据错误！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1319`）

### 5.4 静态不可判定 / 待核实项

- ExpertApplyTypeSupport.replacePersonPage 源码被截断，类型专属字段替换与答案补齐细节未静态确认。
- saveExpertInfo、copyFormAnswer、genExpertCert 下层方法源码被截断，副作用按静态 dbOps 归并概括。
- subscribeTemplateService.push 标为 @Async，通知失败与重试策略未静态确认。
- genNo 内部按规则类型选择递增片段（含 incrCurrentValue 等），各分支细节未完整展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_apply` | 无条件 | `expertApplyMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L819` |
| `write` (DML) | `zp_expert_apply` | L828 if (applyStatus == 2) | `expertApplyMapper.updateByPrimaryKeySelective(expertApply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L829` |
| `write` (DML) | `zp_expert_apply` | L840 if (applyStatus == 3) | `expertApplyMapper.updateByPrimaryKeySelective(expertApply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L841` |
| `write` (DML) | `zp_expert_apply` | 无条件 | `expertApplyMapper.updateByPrimaryKeySelective(expertApply)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L874` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_no_rule` | L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) | `certNoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470` |
| `write` (DML) | `zp_expert_info` | L237 if (expertFormInfo.getExpertId() == null) | `expertInfoMapper.insertSelective(expertInfo)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244` |
| `write` (DML) | `zp_expert_info` | L237 else !(expertFormInfo.getExpertId() == null) | `expertInfoMapper.updateByPrimaryKeySelective(expertInfo)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L251` |
| `write` (DML) | `xhy_form_answer` | L6722 if (!answerList.isEmpty()) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(expertId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L73` |
| `write` (DML) | `zp_expert_info` | 无条件 | `expertInfoMapper.updateByPrimaryKeySelective(expertInfo)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L81` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `actorTypeMapper.selectByPrimaryKey(typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_form_page` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_no_rule` | L446 if (!noBo.getAllFragments().isEmpty()) | `certNoMapper.batchUpdateSelective(noBo.getAllFragments())` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447` |
| `read` (SELECT) | `zp_expert_info` | L237 if (expertFormInfo.getExpertId() == null) | `expertInfoMapper.getMaxSort(shId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L210` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/ZpExpertInfoMapper.xml#L159-161` |
| `write` (DML) | `zp_expert_tag` | L55 if (!adds.isEmpty()) | `expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_actor_type_ref` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `actorTypeRefMapper.selectByUniqueKey(shId,subjectType,subjectId,typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L135` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L10-25` |
| `write` (DML) | `xhy_actor_type_ref` | L138 if (Boolean.TRUE.equals(exist.getDeleted())) | `actorTypeRefMapper.updateById(exist.getId(),"deleted",false)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139` |
| `write` (DML) | `xhy_actor_type_ref` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `actorTypeRefMapper.insertSelective(buildRef(refId,shId,subjectType,subjectId,typeId,new Date()))` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.insertSelective(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1324` |
| `read` (SELECT) | `xhy_user` | L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `xhy_form_field` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_apply_field` | L1654 if (isApply) | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `write` (UPDATE) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.incrCurrentValue(ruleId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35` |
| `read` (SELECT) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.selectByPrimaryKey(ruleId)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | `noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | `noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.lockByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62` |
| `write` (DML) | `xhy_no_job_level_config` | L84 if (config == null) | `noJobLevelConfigMapper.insertSelective(config)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46` |
| `read` (SELECT) | `xhy_no_job_level_config` | L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(expertApply,"申请不存在")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Boolean.TRUE.equals(expertApply.getDeleted()),"申请记录已删除")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L822` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Arrays.asList(0,3).contains(expertApply.getApplyStatus()),"当前申请已审核")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L823` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `AssertUtils.error(composite.getFormId() == null,"表单id不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L339 if (CommonUtil.collectionIsNull(change)) | `new ValidateException("请先设置可递增的编号规则！")` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userPage == null,"未找到个人信息页！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L208` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(userPage.getPageFieldAnswers()),"未找到个人信息字段！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L209` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expertPage == null,"未找到专业信息页！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L212` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(expertPage.getPageFieldAnswers()),"未找到专业信息字段！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L213` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expertInfo == null,"未找到专家信息！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L74` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L229 if (!duplicated.isEmpty()) | `new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、",duplicated) + "，请先在人员类型的字段管理里处理后再申请")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L610 if (expertInfo != null && (excludeExpertId == null \|\| !excludeExpertId.equals(expertInfo.getId()))) | `new ValidateException("专家已存在!")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L612` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `AssertUtils.error(shId == null \|\| subjectType == null \|\| subjectId == null \|\| typeId == null,"协会、主体类型、主体与类型都不能为空！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L132` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"未找到专家个人信息！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L86` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(chamber == null,"协会数据错误！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1319` |
| `com.shy.common.exception.BizException` | `-` | L46 if (throwException != null && throwException) | `new BizException(errorMsg)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(cert == null,"证书模板不存在")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1332 if (CollUtil.isEmpty(results)) | `new ValidateException("证书字段信息不能为空！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1333` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L816`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L286`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L203`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6708`), `@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L67`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L128`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/198 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertApplyController#audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L74-L79`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L807-L878`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`（条件：`L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L219-L233`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617`
- `[L2 service]` `com.shy.db.service.impl.XhyNoServiceImpl#genExpertNo(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L285-L304`（条件：`L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))`）
- `[L2 service]` `com.shy.db.service.impl.ExpertServiceImpl#saveExpertInfo(com.shy.common.dto.ExpertFormInfo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L336-L339`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyServiceImpl#copySubFormAnswersToExpert(java.lang.Integer,java.util.List,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L880-L895`
- `[L2 service]` `com.shy.db.service.impl.ExpertServiceImpl#genExpertCert(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L266-L269`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`（条件：`L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))`）
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#getTypeFormId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L185-L197`
- `[L3 component]` `com.shy.db.service.support.ExpertApplyTypeSupport#replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L51-L114`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633`
- `[L3 service]` `com.shy.db.service.impl.XhyNoServiceImpl#getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471`（条件：`L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))`）
- `[L3 service]` `com.shy.db.service.impl.XhyNoServiceImpl#genNo(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360`（条件：`L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))`）
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#saveExpertInfo(com.shy.common.dto.ExpertFormInfo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L202-L285`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6707-L6725`
- `[L3 service]` `com.shy.db.service.impl.ExpertCertServiceImpl#genExpertCert(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L66-L82`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`（条件：`L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))`）
- `[L4 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80`

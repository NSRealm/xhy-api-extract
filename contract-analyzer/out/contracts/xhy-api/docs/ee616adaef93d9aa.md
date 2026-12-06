# `POST /admin/expert/save` — 新增专家

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ee616adaef93d9aa` |
| 声明路径模板 | `/admin/expert/save` |
| 解析后路径 | `/admin/expert/save` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertController#update(com.shy.common.dto.ExpertFormInfo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L89-L95` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：92） |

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
| 102 | `authorization` | `aop.admin-perm` | 校验管理端调用方是否具备目标按钮码/菜单路由权限，并强制校验/回填请求 query 参数与方法入参对象中的 Integer 类型 shId 为当前登录主体所属协会（平台账号/超管/技术支持除外）。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `expertFormInfo` | `com.shy.common.dto.ExpertFormInfo` | 是 | - |  |

#### 请求对象展开：`expertFormInfo` (`com.shy.common.dto.ExpertFormInfo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `expertId` | `java.lang.Long` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `expertNo` | `java.lang.String` | 否 | - |  |
| `formPages` | `java.util.List<com.shy.common.bo.FormPageBo>` | 是 | NotNull |  |
| `formPages[].id` | `java.lang.Long` | 否 | - | 入参时为pageId出参时为answerId |
| `formPages[].shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `formPages[].formId` | `java.lang.Long` | 是 | NotNull | 关联主体的id |
| `formPages[].flag` | `java.lang.Integer` | 否 | - | 项目申报用 tab类型，对应SubjectEnum枚举 |
| `formPages[].pageName` | `java.lang.String` | 是 | NotBlank | 该页的tab名称 |
| `formPages[].multiAble` | `java.lang.Boolean` | 否 | - | 此表单 tab页 是否能提交多份 |
| `formPages[].sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `formPages[].createTime` | `java.util.Date` | 否 | - | 创建时间 |
| `formPages[].updateTime` | `java.util.Date` | 否 | - | 更新时间 |
| `formPages[].deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除 |
| `formPages[].recordId` | `java.lang.Long` | 否 | - |  |
| `formPages[].docTemplate` | `java.lang.String` | 否 | - |  |
| `formPages[].required` | `java.lang.Boolean` | 否 | - | 此页是否必须提交 |
| `formPages[].scoreLimit` | `java.lang.Double` | 否 | - |  |
| `formPages[].scoreMin` | `java.lang.Double` | 否 | - | 页得分下限（打分表单） |
| `formPages[].nodeId` | `java.lang.Long` | 否 | - |  |
| `formPages[].showType` | `java.lang.Integer` | 否 | - | 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致） |
| `formPages[].pageFieldAnswers` | `java.util.List<com.shy.common.bo.PageFieldBo>` | 否 | - | tab页答案数据没有答案时返回字段数据 |
| `formPages[].pageFieldAnswers[].id` | `java.lang.Long` | 否 | - | answerId |
| `formPages[].pageFieldAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].userId` | `java.lang.Long` | 否 | - |  |
| `formPages[].pageFieldAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `formPages[].pageFieldAnswers[].recordId` | `java.lang.Long` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].idx` | `java.lang.Integer` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `formPages[].pageFieldAnswers[].flag` | `java.lang.Integer` | 否 | - |  |
| `formPages[].pageFieldAnswers[].pageName` | `java.lang.String` | 否 | - |  |
| `formPages[].pageFieldAnswers[].fields` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotEmpty |  |
| `formPages[].pageFieldAnswers[].fields[].id` | `java.lang.Long` | 否 | - |  |
| `formPages[].pageFieldAnswers[].fields[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].fields[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `formPages[].pageFieldAnswers[].fields[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `formPages[].pageFieldAnswers[].fields[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `formPages[].pageFieldAnswers[].fields[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `formPages[].pageFieldAnswers[].fields[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `formPages[].pageFieldAnswers[].fields[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `formPages[].pageFieldAnswers[].fields[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `formPages[].pageFieldAnswers[].fields[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `formPages[].pageFieldAnswers[].fields[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `formPages[].pageFieldAnswers[].fields[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `formPages[].pageFieldAnswers[].fields[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `formPages[].pageFieldAnswers[].fields[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `formPages[].pageFieldAnswers[].fields[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `formPages[].pageFieldAnswers[].fields[].sampleFileUrl` | `java.lang.String` | 否 | - | 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。 |
| `formPages[].pageFieldAnswers[].fields[].sampleFileUrls` | `java.util.List<java.lang.String>` | 否 | - | 示例文件列表，不入库。仅多文件上传字段使用。 |
| `formPages[].pageFieldAnswers[].fields[].fieldProperty` | `java.lang.String` | 否 | - | 表单对应字段名 |
| `formPages[].pageFieldAnswers[].fields[].tipMsg` | `java.lang.String` | 否 | - | 提示信息 |
| `formPages[].pageFieldAnswers[].fields[].fullTips` | `java.lang.String` | 否 | - | 详细说明 |
| `formPages[].pageFieldAnswers[].fields[].width` | `java.lang.Integer` | 否 | - | 字段宽度 1标准宽度 2双倍宽度 |
| `formPages[].pageFieldAnswers[].fields[].scoreLimit` | `java.lang.Double` | 否 | - | 字段得分上限 |
| `formPages[].pageFieldAnswers[].fields[].scoreCalcType` | `java.lang.Integer` | 否 | - | 计分方式：1加分 2减分 |
| `formPages[].pageFieldAnswers[].fields[].option` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - | 题目选项  格式：[{"t":"你好"},{"t":"我好"},{"t":"大家好","i":1},{"t":"大家好","j":"123"}]t表示text,i表示input用于判断是否带输入框,j表示跳转到指定题目 |
| `formPages[].pageFieldAnswers[].fields[].paramType` | `java.lang.String` | 是 | NotBlank | 参数类型 |
| `formPages[].pageFieldAnswers[].fields[].bzType` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（23 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增或更新专家接口（POST /admin/expert/save）：在 @AdminPerm("expertList.edit") 鉴权及事务保护下，校验专家类型与表单页/字段完整性，处理非默认专家类型的既有专家复用后更新或新增 xhy_user 用户信息，按 expertId 是否为空分别插入或更新 zp_expert_info，同步 zp_expert_tag 专家标签，保存专家表单答案至 xhy_form_answer（含可选 Redis 计数与事件发布），并在非默认专家类型时写入 xhy_actor_type_ref 主体类型归属。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置过滤器、鉴权及参数校验通过后执行） | 接收请求并经管理端鉴权、签名校验、请求体 shId 租户覆盖、@AdminPerm("expertList.edit") 权限校验及 @Validated 参数校验后，调用 expertService.saveExpertInfoByAdmin(expertFormInfo) | AdminExpertController#update, ExpertServiceImpl#saveExpertInfoByAdmin | 进入专家保存事务服务方法 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L89-L93` |
| 2 | 无条件 | 开启事务，校验 expertFormInfo.getActorTypeId() 非空；随后读取 xhy_expert_apply_type 查询启用类型列表并合并默认类型 DEFAULT_ACTOR_TYPE_ID，校验所选 actorTypeId 是否可用 | xhy_expert_apply_type | actorTypeId 为空或不可用时抛出 ValidateException（业务码 447），通过则调用 expertFormService.saveExpertInfo | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L342-L348`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L217-L222`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L360` |
| 3 | 无条件 | 开启事务，从 expertFormInfo.getFormPages() 查找个人信息页（PERSON_FIELD_FORM）和专业信息页（EXPERT_FIELD_FORM），校验两者及其 pageFieldAnswers 均非空 | ExpertFormServiceImpl#saveExpertInfo | 任一页面或字段列表缺失时抛出 ValidateException（业务码 447） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L203-L214` |
| 4 | 仅在 !(actorTypeId == null \|\| ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) 时触发 | 调用 listTypeOnlyFields 从个人信息页提取非默认专家类型的专属字段并设置 idx | typeOnlyFields | 得到需随专家答案一并落库的个人页类型专属字段 listTypeOnlyFields | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L146-L150`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L218-L222` |
| 5 | 无条件（前置校验通过后执行） | 将 userAns.getFields() 的 id 重写为 refId，并构建 UserFormDto 调用 fillPropertyValues() 填充属人属性字段 | UserFormDto | 准备好待保存的 UserFormDto 属人表单数据 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L223-L227` |
| 6 | 仅在 expertFormInfo.getExpertId() == null 且 !(actorTypeId == null \|\| ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) 时触发 | 调用 adoptExistExpertWhenAddType，读取 xhy_user 与 zp_expert_info 识别是否已存在同一用户的专家记录；若存在则复用 expertId、userId 并过滤仅保留有答案项的属人字段 | xhy_user, zp_expert_info | 已存在非默认类型专家时转为复用原专家记录补齐类型 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L229`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L559-L583`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| 7 | 无条件（前置校验通过后执行；内部分支含 exist == null、!(exist == null)、StringUtils.isBlank(user.getPassword()) 等） | 调用 userService.updatePersonInfo 更新或新增用户个人信息，内部读写 xhy_user、xhy_company、xhy_global_config、xhy_form_field 及 xhy_form_answer，按 exist == null 分支向 xhy_user 插入或按 !(exist == null) 更新，并更新 xhy_user 后续字段及空密码默认值 | xhy_user, xhy_company, xhy_global_config, xhy_form_field, xhy_form_answer | 回填 userFormDto.userId 并完成 xhy_user 落库，校验失败时抛出 ValidateException（业务码 447） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L230`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507-L509`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| 8 | 无条件（前置校验通过后执行） | 回填 expertFormInfo.userId 并调用 checkExpertExist 查询 zp_expert_info 检查用户是否已关联其他专家记录 | zp_expert_info | 存在冲突专家记录时抛出 ValidateException("专家已存在!")（业务码 447） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L231-L232`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L605-L614`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| 9 | 仅在 expertFormInfo.getExpertId() == null 时触发 | 调用 SequenceUtils.getLongSequence 生成主键并查询 zp_expert_info 最大排序号 getMaxSort(shId) + 1，随后向 zp_expert_info 插入专家记录并回填 expertId | zp_expert_info | 在 zp_expert_info 新增专家记录并设置 expertFormInfo.expertId；时钟回拨时抛出 RuntimeException | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L237-L246`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L103`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L208-L210`, `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/ZpExpertInfoMapper.xml#L159-L161` |
| 10 | 仅在 !(expertFormInfo.getExpertId() == null) 时触发 | 按主键选择性更新 zp_expert_info 专家记录 | zp_expert_info | 完成 zp_expert_info 记录更新 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L246-L252` |
| 11 | 无条件（前置校验通过后执行） | 调用 expertTagService.processExpertTagItems 查询 zp_expert_tag 已有专家标签记录 | zp_expert_tag | 比对计算出待新增与待删除标签列表 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L253`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L162` |
| 12 | 仅在 !adds.isEmpty() 时触发 | 批量插入新增专家标签记录到 zp_expert_tag | zp_expert_tag | 向 zp_expert_tag 新增标签关联记录 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56` |
| 13 | 仅在 !deleteIds.isEmpty() 时触发 | 按条件更新 zp_expert_tag 处理待删除标签记录 | zp_expert_tag | 更新 zp_expert_tag 移除已取消的标签关联 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170` |
| 14 | 无条件（前置校验通过后执行；内部分支含 userId != null && userId > 0、exist.containsKey(...)、exist == null / !(exist == null)、updateUserInfo 等） | 整理非个人页表单字段并追加 typeOnlyFields，读取 xhy_global_form_config 获取 expertForm 表单 ID，调用 formService.saveAnswers 校验并向 xhy_form_answer 批量/单条插入或更新表单答案（含 xhy_form_field / xhy_form_answer 查询及按需更新 Redis 选项计数与发布 UserPersonInfoSyncEvent） | xhy_global_form_config, xhy_form_field, xhy_form_answer | 完成 xhy_form_answer 落库，校验不通过时抛出 ValidateException（业务码 447） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L255-L276`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3240`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221` |
| 15 | 仅在 actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId) 时触发 | 调用 actorTypeRefService.upsert 查询 xhy_actor_type_ref 唯一键记录；若存在且已逻辑删除则更新恢复 xhy_actor_type_ref，否则向 xhy_actor_type_ref 插入新的主体类型归属记录 | xhy_actor_type_ref | 完成非默认专家类型在 xhy_actor_type_ref 的归属绑定 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L280-L284`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L128-L145`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L10-L25` |
| 16 | 无条件（上述步骤全部成功提交后执行） | 返回 ResponseUtil.ok() | HTTP Response | 返回 HTTP 200 及业务码 0 成功响应 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L94` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：通过 UserWriteServiceImpl 新增或更新 xhy_user 用户个人信息及空密码补齐写入（含属人资料池表单答案同步流程）。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`）
- **db_write** `zp_expert_info`：仅在 expertFormInfo.getExpertId() == null 时向 zp_expert_info 插入新专家记录；否则在 !(expertFormInfo.getExpertId() == null) 分支按主键选择性更新 zp_expert_info。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L237-L252`）
- **db_write** `zp_expert_tag`：仅在 !adds.isEmpty() 时批量插入 zp_expert_tag，仅在 !deleteIds.isEmpty() 时按条件更新 zp_expert_tag。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170`）
- **db_write** `xhy_form_answer`：保存专家表单答案及属人表单答案时，按分支对 xhy_form_answer 执行批量插入、批量更新或单条插入/更新。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`）
- **db_write** `xhy_actor_type_ref`：仅在 actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId) 时，对 xhy_actor_type_ref 执行恢复更新（exist.getDeleted() 为 true）或插入主体与专家类型归属记录。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L281-L283`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145`）
- **redis** `FIELD_OPTION_COUNT 选项计数缓存`：仅在字段开启选项计数（e.getCounterEnable() && e.getOption() != null）或选项计数变动（diff < 0 / diff != 0）时读取或增减 Redis 选项计数。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）
- **event** `UserPersonInfoSyncEvent`：仅在 FormServiceImpl#saveAnswers 中 updateUserInfo 为 true 时发布 UserPersonInfoSyncEvent 事件。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- 专家类型为空（expertFormInfo.getActorTypeId() == null）或不在可选列表（!expertApplyTypeService.selectableActorTypeIds(expertFormInfo.getShId()).contains(expertFormInfo.getActorTypeId())） → 抛出 ValidateException（"请选择专家类型" 或 "该专家类型不可用，请重新选择！"），HTTP 200，业务码 447，事务回滚。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L344-L347`）
- 表单页缺失或字段答案为空（userPage == null、userPage.getPageFieldAnswers() 为空、expertPage == null 或 expertPage.getPageFieldAnswers() 为空） → 抛出 ValidateException（"未找到个人信息页！" / "未找到个人信息字段！" / "未找到专业信息页！" / "未找到专业信息字段！"），HTTP 200，业务码 447，事务回滚。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L208-L213`）
- 用户资料更新校验失败（如非系统管理员路径手机号/身份证为空、姓名不一致、未找到用户、手机号已存在、身份证关联手机号不一致/缺失、单位不存在、选项计数已满等） → 抛出 ValidateException，HTTP 200，业务码 447，事务回滚。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682`）
- 该 userId 已绑定其他专家记录（expertInfo != null && (excludeExpertId == null || !excludeExpertId.equals(expertInfo.getId()))） → 抛出 ValidateException("专家已存在!")，HTTP 200，业务码 447，事务回滚（注：若为非默认类型且新建时认出已有专家，会在之前步骤复用 expertId 走补类型更新）。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L610-L612`）
- 新增专家生成主键时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards.  Refusing to generate id")，HTTP 200，事务回滚。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- 表单答案保存参数校验失败、重复提交、选项计数已满或非默认类型归属入参为空（recordId/shId/formId/answers 为空、!pass、count + diff < 0、actorTypeRef 入参缺失） → 抛出 ValidateException，HTTP 200，业务码 447，事务回滚。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3235`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L132`）

### 5.4 静态不可判定 / 待核实项

- 本接口源码切片因截断仅保留前 24/91 个方法：UserWriteServiceImpl、UserQueryServiceImpl、UserPoolFormSupport、ExpertTagServiceImpl、ActorTypeRefServiceImpl、FormServiceImpl#saveAnswers、ExpertApplyTypeSupport#listTypeOnlyFields、ExpertFormServiceImpl#findExistUserId 及 BizFormDtoToFieldAnswer#fillPropertyValues 的具体方法体未在切片中展开，其内部分支条件与执行细节仅能依据 staticFacts 汇总确认。
- XhyFormAnswerMapper.xml 中 answerMapper.getByConditions 使用了 foreach/if/trim 动态 SQL 标签，具体查询条件在运行时由参数决定。
- UserPersonInfoSyncEvent 的监听消费逻辑未包含在本接口调用链切片中，无法静态判定其下游副作用。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_expert_info` | L237 if (expertFormInfo.getExpertId() == null) | `expertInfoMapper.insertSelective(expertInfo)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244` |
| `write` (DML) | `zp_expert_info` | L237 else !(expertFormInfo.getExpertId() == null) | `expertInfoMapper.updateByPrimaryKeySelective(expertInfo)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L251` |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| `read` (SELECT) | `zp_expert_info` | L237 if (expertFormInfo.getExpertId() == null) | `expertInfoMapper.getMaxSort(shId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L210` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/ZpExpertInfoMapper.xml#L159-161` |
| `write` (DML) | `zp_expert_tag` | L55 if (!adds.isEmpty()) | `expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56` |
| `read` (SELECT) | `xhy_actor_type_ref` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `actorTypeRefMapper.selectByUniqueKey(shId,subjectType,subjectId,typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L135` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L10-25` |
| `write` (DML) | `xhy_actor_type_ref` | L138 if (Boolean.TRUE.equals(exist.getDeleted())) | `actorTypeRefMapper.updateById(exist.getId(),"deleted",false)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139` |
| `write` (DML) | `xhy_actor_type_ref` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `actorTypeRefMapper.insertSelective(buildRef(refId,shId,subjectType,subjectId,typeId,new Date()))` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `zp_expert_tag` | 无条件 | `expertTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L162` |
| `write` (DML) | `zp_expert_tag` | L59 if (!deleteIds.isEmpty()) | `expertTagMapper.updateByExampleSelective(zpExpertTag,example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_user` | L589 if (StrUtil.isNotBlank(userFormDto.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108` |
| `read` (SELECT) | `xhy_user` | L595 if (StrUtil.isNotBlank(userFormDto.getIdCard())) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L160` |
| `read` (SELECT) | `xhy_user` | L635 if (id != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | L647 if (StringUtils.isNotBlank(user.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L81 if (StringUtils.isBlank(user.getPassword())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_company` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_user` | L656 if (StringUtils.isNotBlank(user.getIdCard())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_company` | L589 else !(requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_global_config` | L81 if (StringUtils.isBlank(user.getPassword())) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_form_answer` | L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | L3738 else !(exist == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expertFormInfo.getActorTypeId() == null,"请选择专家类型")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L344` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!expertApplyTypeService.selectableActorTypeIds(expertFormInfo.getShId()).contains(expertFormInfo.getActorTypeId()),"该专家类型不可用，请重新选择！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L345` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userPage == null,"未找到个人信息页！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L208` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(userPage.getPageFieldAnswers()),"未找到个人信息字段！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L209` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expertPage == null,"未找到专业信息页！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L212` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(expertPage.getPageFieldAnswers()),"未找到专业信息字段！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L213` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L610 if (expertInfo != null && (excludeExpertId == null \|\| !excludeExpertId.equals(expertInfo.getId()))) | `new ValidateException("专家已存在!")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L612` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | `AssertUtils.error(shId == null \|\| subjectType == null \|\| subjectId == null \|\| typeId == null,"协会、主体类型、主体与类型都不能为空！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L132` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L342`), `@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L203`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L128`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/92 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertController#update(com.shy.common.dto.ExpertFormInfo)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L89-L95`
- `[L1 service]` `com.shy.db.service.impl.ExpertServiceImpl#saveExpertInfoByAdmin(com.shy.common.dto.ExpertFormInfo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L341-L349`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#selectableActorTypeIds(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L216-L223`
- `[L2 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#saveExpertInfo(com.shy.common.dto.ExpertFormInfo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L202-L285`
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#selectList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361`
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#listTypeOnlyFields(java.lang.Long,com.shy.common.bo.FormPageBo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L140-L151`
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#fillPropertyValues()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L230-L312`
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#adoptExistExpertWhenAddType(com.shy.common.dto.ExpertFormInfo,com.shy.common.dto.bizForm.UserFormDto)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L550-L583`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510`
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#checkExpertExist(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L605-L614`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L237 if (expertFormInfo.getExpertId() == null)`）
- `[L3 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getMaxSort(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L208-L211`（条件：`L237 if (expertFormInfo.getExpertId() == null)`）
- `[L3 service]` `com.shy.db.service.impl.ExpertTagServiceImpl#processExpertTagItems(java.lang.Long,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L38-L62`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`
- `[L3 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#upsert(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L127-L147`（条件：`L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId))`）
- `[L4 component]` `com.shy.db.service.support.ExpertApplyTypeSupport#listTypeOnlyFields(com.shy.common.bo.FormPageBo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L193-L214`
- `[L4 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#getFormAnswers()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38`
- `[L4 other]` `com.shy.common.util.FunctionUtils#mapMergeThrow(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L18-L22`
- `[L4 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#findExistUserId(com.shy.common.dto.bizForm.UserFormDto)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L585-L603`
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L72-L77`
- `[L4 service]` `com.shy.db.service.impl.UserWriteServiceImpl#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L282-L319`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L237 if (expertFormInfo.getExpertId() == null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）

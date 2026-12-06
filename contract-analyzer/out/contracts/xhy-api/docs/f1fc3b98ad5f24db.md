# `POST /mina/wx/update_member_card` — updateMemberCard

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f1fc3b98ad5f24db` |
| 声明路径模板 | `/${minaCp.name}/wx/update_member_card` |
| 解析后路径 | `/mina/wx/update_member_card` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxacodeController#updateMemberCard(java.lang.Integer,com.shy.common.dto.BizCardInfo,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L122-L146` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：41） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `modelAttribute` | `bizCardInfo` | `com.shy.common.dto.BizCardInfo` | 否 | - |  |
| `queryOrForm` | `userId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `companyId` | `java.lang.Long` | 是 | - |  |

#### 请求对象展开：`bizCardInfo` (`com.shy.common.dto.BizCardInfo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `mobile` | `java.lang.String` | 否 | - |  |
| `email` | `java.lang.String` | 否 | - |  |
| `address` | `java.lang.String` | 否 | - |  |
| `socialDuty` | `java.lang.String` | 否 | - |  |
| `telephone` | `java.lang.String` | 否 | - |  |
| `memberIntroduction` | `java.lang.String` | 否 | - |  |
| `companyProduct` | `java.lang.String` | 否 | - |  |
| `companyBrief` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `401` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 401
    },
    "errmsg": {
      "const": "登录过期！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员小程序更新名片接口（POST /mina/wx/update_member_card）：控制器校验登录态后把 BizCardInfo 拆成 User/Company/Member DTO 调用事务方法 WxUserInfoServiceImpl.updateMemberCard。在 /mina/** 匿名准入、Bearer/内网免登、签名校验等横切规则下，按 companyId>0、memberId>0 分支更新单位、单位内容、行业、会员、用户并两次保存表单答案；主要副作用是 xhy_company、xhy_form_answer、zp_company_content、xhy_member、xhy_user、zp_member_industry 写库。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | loginService.getByUserId 经 loginMapper.selectByExampleLimitOne 读 zp_login 校验登录态；formService.getGlobalFormConfig 经 formConfigMapper.selectByPrimaryKey 读 xhy_global_form_config 取单位池/用户池表单 ID | zp_login, xhy_global_form_config | login 为 null 返回业务码 401；userId==0 抛 NeedLoginException；取得 companyPool 与 userPool | `xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L126-L132`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L36-L42`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 2 | 仅在 L231 if (company.getCompanyId() > 0) 成立时触发 | companyService.findById → companyMapper.selectByPrimaryKey 读 xhy_company，回填单位名 | xhy_company | 得到原单位记录 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| 3 | 仅在 L110 if (content == null) 成立时触发 | companyContentMapper.insertSelective(companyContent) 写入 zp_company_content | zp_company_content | 新建单位内容 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| 4 | 仅在 L110 else !(content == null) 成立时触发 | companyContentMapper.updateByPrimaryKeySelective(companyContent) 更新 zp_company_content | zp_company_content | 覆盖单位内容 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| 5 | 仅在 L231 if (company.getCompanyId() > 0) 成立时触发 | companyMapper.updateByPrimaryKeySelective 写 xhy_company；CompanyPoolFormSupport 同步单位名到 xhy_user、xhy_form_answer | xhy_company, xhy_user, xhy_form_answer | 单位与关联单位名更新 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181-L183` |
| 6 | 仅在 L117 if (company.getIndustryIds() != null) 成立时触发 | memberIndustryMapper.updateByExampleSelective 更新 zp_member_industry；其中新增行业另按 L71 if (!adds.isEmpty()) 走 batchInsertSelectiveWithoutGeneratedKeys(adds) | zp_member_industry | 行业关联更新或批量新增 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| 7 | 仅在 L231 if (company.getCompanyId() > 0) 成立时触发 | formService.saveUserFieldAnswer 写单位池 xhy_form_answer：以 formConfig.companyPool 为 formId 构造答案后调用，内部按 exist 是否为空走插入或更新 | xhy_form_answer | 单位池答案保存 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L241-L246` |
| 8 | 仅在 L248 if (memberFormDto.getMemberId() > 0) 成立时触发 | memberService.updateWithFields → memberMapper.updateByPrimaryKeySelective 写 xhy_member | xhy_member | 会员档案更新 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L112` |
| 9 | 无条件（前置校验通过后执行） | userService.checkMobileWithId → userMapper.selectByExampleLimitOne 读 xhy_user 校验手机号是否已被占用 | xhy_user | 被占用抛 ValidateException（HTTP 200/业务码 447） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166-L168` |
| 10 | 无条件（前置校验通过后执行） | userService.updateById → userMapper.updateByPrimaryKeySelective 写 xhy_user | xhy_user | 用户资料落库 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| 11 | 仅在 L3738 if (exist == null) 成立时触发 | 用户池 formService.saveUserFieldAnswer 中 answerMapper.insertSelective(formAnswer)：SequenceUtils.getLongSequence 生成 id 并写 createTime/updateTime 后插入 xhy_form_answer | xhy_form_answer | 新增用户池表单答案记录，随后返回 result=1、业务码 0 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3738-L3742` |
| 12 | 仅在 L3738 else !(exist == null) 成立时触发 | answerMapper.updateByPrimaryKeySelective(exist)：先 getFields 读 xhy_form_field 并按 resetAnswerMapKey 重排答案键，再更新 xhy_form_answer | xhy_form_answer, xhy_form_field | 覆盖已有用户池表单答案，随后返回 result=1、业务码 0 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3743-L3749` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.insertSelective / updateByPrimaryKeySelective 保存单位池、用户池答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`）
- **db_write** `zp_company_content`：companyContentMapper.insertSelective / updateByPrimaryKeySelective（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111`）
- **db_write** `xhy_company`：companyMapper.updateByPrimaryKeySelective 与 updateStaffCompanyName（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`）
- **db_write** `xhy_member`：memberMapper.updateByPrimaryKeySelective（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L112`）
- **db_write** `xhy_user`：userMapper.updateByPrimaryKeySelective 与 updateStaffCompanyName（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`）
- **db_write** `zp_member_industry`：memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys / updateByExampleSelective（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`）
- **transaction** `WxUserInfoServiceImpl.updateMemberCard`：@Transactional(rollbackFor=Exception.class)（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L228`）

### 5.3 边界条件与异常分支

- userId 无未删除登录记录 → 返回 HTTP 200、业务码 401（`xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L126-L129`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`）
- login.getUserId() == 0 → 抛 NeedLoginException，HTTP 200、业务码 447（`xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L130-L132`）
- 单位分支 company 为 null 或 id 为 null → 抛 ValidateException（数据异常），业务码 447（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101`）
- 手机号与其他用户重复 → 抛 ValidateException（手机号码已被占用），业务码 447（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168`）
- 缺少必填参数 shId/userId/companyId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）

### 5.4 静态不可判定 / 待核实项

- CompanyWriteServiceImpl#L97-L121 与 UserIndustryServiceImpl 源码被截断，行业同步触发点未完全展开，zp_member_industry 写入按闭包归入单位更新分支。
- CompanyPoolFormSupport#L181/L183 对应 XhyCompanyMapper.xml 的具体更新列未展开；内层事务传播行为未静态确认。
- FormServiceImpl#L3743-L3749 的 resetAnswerMapKey、getFields 下层实现被切片截断，答案键重排细节未完全静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_company` | L231 if (company.getCompanyId() > 0) | `companyMapper.selectByPrimaryKey(company.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| `read` (SELECT) | `zp_company_content` | L231 if (company.getCompanyId() > 0) | `companyContentMapper.selectByPrimaryKey(companyContent.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109` |
| `write` (DML) | `zp_company_content` | L110 if (content == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| `write` (DML) | `zp_company_content` | L110 else !(content == null) | `companyContentMapper.updateByPrimaryKeySelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| `write` (DML) | `xhy_company` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| `write` (DML) | `xhy_member` | L248 if (memberFormDto.getMemberId() > 0) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `write` (UPDATE) | `xhy_user` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `read` (UPDATE_JOIN_READ) | `xhy_company` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner_registration` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_actor_type_ref` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner_type_config` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_company` | L231 if (company.getCompanyId() > 0) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (SELECT) | `xhy_form_answer` | L231 if (company.getCompanyId() > 0) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `zp_member_industry` | L117 if (company.getIndustryIds() != null) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294` |
| `write` (DML) | `zp_member_industry` | L117 if (company.getIndustryIds() != null) | `memberIndustryMapper.updateByExampleSelective(memberIndustry,example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| `read` (SELECT) | `xhy_form_field` | L231 if (company.getCompanyId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L3738 else !(exist == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.NeedLoginException` | `-` | L130 if (login.getUserId() == 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L131` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (company == null \|\| company.getId() == null) | `new ValidateException("数据异常!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L167 if (user != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName())` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L228`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L106`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxacodeController#updateMemberCard(java.lang.Integer,com.shy.common.dto.BizCardInfo,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L122-L146`
- `[L1 service]` `com.shy.db.service.impl.LoginServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L344-L347`
- `[L1 service]` `com.shy.db.service.impl.WxUserInfoServiceImpl#updateMemberCard(com.shy.common.dto.bizForm.UserFormDto,com.shy.common.dto.bizForm.CompanyFormDto,com.shy.common.dto.bizForm.MemberFormDto,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L227-L265`
- `[L2 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#update(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L43-L46`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L2 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#assembleAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#updateWithFields(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L600-L603`（条件：`L248 if (memberFormDto.getMemberId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#update(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L97-L121`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#getFormAnswers()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#needAssemblePropertyAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L40-L46`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`（条件：`L231 if (company.getCompanyId() > 0)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L3738 if (exist == null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L3738 else !(exist == null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3753-L3755`（条件：`L3738 else !(exist == null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberFormServiceImpl#updateWithFields(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L105-L121`（条件：`L248 if (memberFormDto.getMemberId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L158-L170`
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72`

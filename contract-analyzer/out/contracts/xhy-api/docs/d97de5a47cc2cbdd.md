# `POST /admin/cert/searchMemberCerts` — 证书列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d97de5a47cc2cbdd` |
| 声明路径模板 | `/admin/cert/searchMemberCerts` |
| 解析后路径 | `/admin/cert/searchMemberCerts` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCertController#searchMemberCerts(com.shy.db.bo.CertSearchBo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L453-L459` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：53） |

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
| `body` | `certSearchBo` | `com.shy.db.bo.CertSearchBo` | 是 | - |  |

#### 请求对象展开：`certSearchBo` (`com.shy.db.bo.CertSearchBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `sortField` | `java.lang.String` | 否 | - | 列表排序字段以及排序方式 |
| `sortType` | `java.lang.String` | 否 | - |  |
| `keyword` | `java.lang.String` | 否 | - | 通用搜的关键字 |
| `page` | `java.lang.Integer` | 是 | NotNull, Min | 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，导出、详情等不分页入参不受影响。 |
| `size` | `java.lang.Integer` | 是 | NotNull, Min |  |
| `searchCondition` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 否 | - |  |
| `searchCondition[].staticFieldId` | `java.lang.Long` | 否 | - | 默认字段的常量id |
| `searchCondition[].fieldId` | `java.lang.Long` | 否 | - |  |
| `searchCondition[].fieldName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].fieldProperty` | `java.lang.String` | 否 | - |  |
| `searchCondition[].canVague` | `java.lang.Boolean` | 否 | - | 是否支持模糊查询 |
| `searchCondition[].select` | `boolean` | 否 | - | 是否是下拉选择 |
| `searchCondition[].region` | `boolean` | 否 | - | 是否是区域选择 |
| `searchCondition[].isBiz` | `boolean` | 否 | - | 是否是业务字段 |
| `searchCondition[].keyword` | `java.lang.String` | 否 | - | 输入的关键字 |
| `searchCondition[].optionId` | `java.lang.String` | 否 | - | 选项id |
| `searchCondition[].optionIds` | `java.util.List<java.lang.String>` | 否 | - | 多选条件的选项id列表；同一字段内按任一选项命中 |
| `searchCondition[].paramType` | `java.lang.String` | 否 | - | 字段类型 |
| `searchCondition[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `searchCondition[].idxName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].startTime` | `java.lang.String` | 否 | - | 日期类型的字段选择的时区间 |
| `searchCondition[].endTime` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - |  |
| `searchCondition[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `searchCondition[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `searchCondition[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `searchCondition[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `searchCondition[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `searchCondition[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `searchCondition[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `searchCondition[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `searchCondition[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `searchCondition[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `searchCondition[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `searchCondition[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `searchCondition[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `searchCondition[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `searchCondition[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `searchCondition[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `searchCondition[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `searchCondition[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `searchCondition[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `searchCondition[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `searchCondition[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `searchCondition[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `searchCondition[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `searchCondition[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端证书列表查询接口（POST /admin/cert/searchMemberCerts），接收 CertSearchBo 请求体；需管理端 Bearer 令牌认证（/admin 主体校验），并经过请求签名、请求体缓存与 TenantShIdBody.shId 覆盖等横切规则。流程为按检索条件先查表单答案定位 recordId，再分页查询 zp_member_cert 并回填证书名、持有人、状态与表单答案，返回 list/total。只读接口，无写库与 Feign，仅在字段选项计数分支读取 Redis 缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @Validated(Valid.Page) 请求体 CertSearchBo，调用 certService.searchMemberCerts 进入业务层 | AdminCertController#searchMemberCerts | 进入会员证书查询流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L453-L458`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | certSearchBo.checkSortField() 规整并校验排序字段，避免非法排序参数 | CertSearchBo.checkSortField | 排序字段就绪，继续处理检索条件 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L246-L248` |
| 3 | 仅在 L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) 成立时触发 | certMapper.selectByPrimaryKey 读 zp_cert 取 formId；formService.searchRecord 经 getByConditions 查 xhy_form_answer 得 recordId；异常被 catch 后返回空 map | zp_cert, xhy_form_answer | certSearchBo.ids 被填充；无匹配时直接返回空 map | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L250-L258`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2531` |
| 4 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,size) 开启分页后 memberCertMapper.searchMemberCerts(certSearchBo) 按 XML 动态 SQL 分页查询 zp_member_cert 并关联 zp_cert | zp_member_cert | 得到会员证分页列表 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L261-L263`, `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L267-L317` |
| 5 | 无条件（前置校验通过后执行） | setCertName 调 certTemplateService.getCertByIds 读 zp_cert 回填证书名/类型，并对手机号脱敏 | zp_cert, certTemplateService.getCertByIds | 证书名与脱敏手机号回填 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L481-L492`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L598` |
| 6 | 无条件（前置校验通过后执行） | setCertOwner 调 userService.getByIds 与 companyService.getByIds 回填证书持有人（单位名称或用户名） | userService.getByIds, companyService.getByIds | certOwn 字段填充 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L550-L568` |
| 7 | 无条件（前置校验通过后执行） | setStatus 依据 invalid/online/awardStatus 计算状态文本：已作废、已下线、已颁发、未颁发 | ZpMemberCert.status | status 字段填充 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L495-L504` |
| 8 | 仅在 L268 if (certSearchBo.getCertId() != null) 成立时触发 | 再次读 zp_cert；setListColumnFormAnswers 读 xhy_form_answer/xhy_form_field/xhy_global_form_config 回填表单答案；fillUnawardReason 调 getPermitList 补未颁发原因 | xhy_form_answer, certTemplateService.getPermitList | 列表回填字段答案与未颁发缺项原因 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L268-L272`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L513-L538` |
| 9 | 无条件（前置校验通过后执行） | map 放入 list 与 total（PageInfo.of(list).getTotal()），经 ResponseUtil.ok 返回 | ResponseUtil.ok | HTTP 200、业务码 0，返回 {list,total} | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L275-L278`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT:<fieldId>:<optionId>`：getFields 内 fillOptionCounter 在 counterEnable 且有 option 的分支读取字段选项计数缓存，异常被静默忽略（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L142`）

### 5.3 边界条件与异常分支

- searchCondition 非空但表单答案无匹配记录 → searchRecord 抛出 ValidateException("暂无数据！")，被 catch 捕获后返回空 map（HTTP 200、业务码 0，无 list/total）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L253-L257`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2528-L2529`）
- certId 非空且 getPermitList 按主键查不到证书模板 → HTTP 200、业务码 447，提示“证书模板不存在”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305-L307`）
- 多模板链路 getLevelPermitField 按 certId+shId 查不到证书模板 → HTTP 200、业务码 447，提示“未找到证书模板！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L846-L849`）

### 5.4 静态不可判定 / 待核实项

- searchMemberCerts 的 XML 动态 SQL 过滤条件由 choose/foreach/if 组合决定，未逐条展开
- setCertOwner 依赖的 userService/companyService.getByIds 底层查询未在切片中展开
- fillUnawardReason 调用的 getPermitList、getAnsByRecordIds 源码被预算截断，内部细节未完全展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_cert` | L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | `certMapper.selectByPrimaryKey(certSearchBo.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L251` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.searchMemberCerts(certSearchBo)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L263` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L267-317` |
| `read` (SELECT) | `zp_cert` | 无条件 | `memberCertMapper.searchMemberCerts(certSearchBo)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L263` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L267-317` |
| `read` (SELECT) | `zp_cert` | L268 if (certSearchBo.getCertId() != null) | `certMapper.selectByPrimaryKey(certSearchBo.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L269` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597` |
| `read` (SELECT) | `xhy_form_answer` | L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_global_form_config` | L268 if (certSearchBo.getCertId() != null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `zp_cert` | L268 if (certSearchBo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305` |
| `read` (SELECT) | `zp_cert` | L268 if (certSearchBo.getCertId() != null) | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_form_field` | L268 if (certSearchBo.getCertId() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L268 if (certSearchBo.getCertId() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831` |
| `read` (SELECT) | `zp_member_cert` | L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | `memberCertMapper.selectByPrimaryKey(memberCertId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848` |
| `read` (SELECT) | `zp_cert_page` | L524 if (defaultPageId == null \|\| defaultPageId == 0) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |
| `read` (SELECT) | `xhy_form_field` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2528 if (throwException && formAnswers.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L268 if (certSearchBo.getCertId() != null) | `AssertUtils.error(cert == null,"证书模板不存在")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `AssertUtils.error(cert == null,"未找到证书模板！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCertController#searchMemberCerts(com.shy.db.bo.CertSearchBo)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L453-L459`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#searchMemberCerts(com.shy.db.bo.CertSearchBo)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L566-L569`
- `[L2 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#searchMemberCerts(com.shy.db.bo.CertSearchBo)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L245-L279`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#searchRecord(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532`（条件：`L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#setCertName(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L481-L493`
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#setCertOwner(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L550-L569`
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#setStatus(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L495-L505`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#setListColumnFormAnswers(java.lang.Integer,java.lang.Long,java.util.List,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4372-L4399`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#fillUnawardReason(com.shy.db.entity.ZpCert,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L507-L540`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4339-L4342`（条件：`L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition()))`）
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertByIds(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599`
- `[L4 other]` `com.shy.common.util.MobileCoverUtil#coverMobile(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L21-L23`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4040-L4052`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 other]` `com.shy.common.itfc.ListColumnItem#setFieldAnswers(java.util.Map)` → `xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L18-L18`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 other]` `com.shy.common.itfc.ListColumnItem#getId()` → `xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L16-L16`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 other]` `com.shy.common.itfc.ListColumnItem#formSubject()` → `xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L29-L34`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 other]` `com.shy.common.itfc.ListColumnItem#getSubjectId()` → `xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L36-L41`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 other]` `com.shy.common.itfc.ListColumnItem#getFieldAnswers()` → `xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L20-L20`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getPermitList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L297-L300`（条件：`L268 if (certSearchBo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L268 if (certSearchBo.getCertId() != null)`）

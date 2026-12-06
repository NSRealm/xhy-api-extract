# `POST /admin/declaration/expert/list` — 专家库列表，增强原接口，标识出已分配的专家

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `ff6becc0fbb0447c` |
| 声明路径模板 | `/admin/declaration/expert/list` |
| 解析后路径 | `/admin/declaration/expert/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminExpertGroupController#list(java.lang.Integer,com.declare.entity.bo.DeclareExpertSearchBo,java.lang.Long)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.util.Map<java.lang.String,java.lang.Object>>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L284-L291` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `expertSearchBo` | `com.declare.entity.bo.DeclareExpertSearchBo` | 是 | - |  |

#### 请求对象展开：`expertSearchBo` (`com.declare.entity.bo.DeclareExpertSearchBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - | 协会id |
| `sortField` | `java.lang.String` | 否 | - | 列表排序字段以及排序方式 |
| `sortType` | `java.lang.String` | 否 | - |  |
| `keyword` | `java.lang.String` | 否 | - | 关键字搜索，支持姓名、职称、从事专业 |
| `page` | `java.lang.Integer` | 否 | - | 页面页码 |
| `size` | `java.lang.Integer` | 否 | - | 页面大小 |
| `searchCondition` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 否 | - | 表单搜索条件 |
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

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "additionalProperties": true
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.util.Map<java.lang.String,java.lang.Object>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端专家库列表查询接口（POST /admin/declaration/expert/list）：注入登录租户 shId 与用户 userId 并以 shId 覆盖查询参数后，先通过 Feign（ApiClient POST /server/expert/list）从 xhy-api 获取基础专家列表；若结果非空，则再联合本地表查询当前申报/工作组已分配的专家 ID 并为每条专家记录填充 isAssigned 标识后返回，无数据库写操作。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | POST /admin/declaration/expert/list 请求进入控制器且认证、签名及上下文注入通过 | 通过请求体缓存合并、请求签名校验与防重放、管理端 Bearer 令牌认证及 @RequestShId / @RequestUser 注入后，将上下文 shId 覆盖写入请求体 expertSearchBo.shId，并调用 expertGroupService.expertList(expertSearchBo, userId) | expertSearchBo, com.declare.service.impl.ExpertGroupServiceImpl#expertList | 进入专家库列表查询服务逻辑 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L284-L290` |
| 2 | 无条件（每次进入 expertList 方法均执行） | 调用 Feign 客户端 com.shy.common.client.ApiClient#expertList（POST /server/expert/list，目标服务 xhy-api）获取专家列表分页数据 map，并将 map.get("list") 转换为 List<DeclareExpertSimpleInfo>（expertInfoList） | com.shy.common.client.ApiClient POST /server/expert/list, expertInfoList | 获得基础专家列表 map 与 expertInfoList | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1365-L1367` |
| 3 | L1368 if (CollUtil.isNotEmpty(expertInfoList)) 成立 | 调用 expertGroupUserDao.getList(shId, groupId, declareId, null) 执行 baseMapper.getList 关联查询表 xhy_project_expert_group_user、xhy_project_expert_group、xhy_project_declaration，提取已分配专家 userId 集合 assignedUserIds | xhy_project_expert_group_user, xhy_project_expert_group, xhy_project_declaration | 得到当前租户/工作组/申报下的已分配专家 userId 列表 assignedUserIds | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1368-L1372`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92` |
| 4 | L1368 if (CollUtil.isNotEmpty(expertInfoList)) 成立后执行标识填充，否则直接返回原 map | 遍历 expertInfoList，按 assignedUserIds.contains(userId) 设置每条记录的 isAssigned 标识并回写 map.put("list", expertInfoList)；控制器封装返回 ApiResult.ok(map) | expertInfoList, map | 返回 HTTP 200、businessCode=0 的 JSON 结果，包含标注了 isAssigned 的专家列表 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1374-L1379`, `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L290` |

### 5.2 副作用汇总

- **feignCall** `com.shy.common.client.ApiClient POST /server/expert/list`：无条件同步调用 xhy-api 服务（POST /server/expert/list，com.shy.common.client.ApiClient#expertList）查询专家库列表（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1365`）

### 5.3 边界条件与异常分支

- 上下文注入缺失（如 @RequestShId 或 @RequestUser 无法解析时抛出 NoAuthorityException） → 由 GlobeExceptionHandler 捕获并返回 HTTP 200、businessCode=426 的 JSON 响应（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L286`）
- Feign 接口 apiClient.expertList 返回的 map 中 list 字段为 null 或非 List 类型 → 代码未做判空即强转并调用 stream()，可能抛出 NullPointerException 或 ClassCastException（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1365-L1367`）
- 转换后的 expertInfoList 为空集合 → 跳过本地数据库已分配专家查询及 isAssigned 标识填充，直接原样返回 map（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1368-L1379`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectExpertGroupUserMapper.xml#L18-35 包含动态 <if> SQL 标签，三表（xhy_project_expert_group_user、xhy_project_expert_group、xhy_project_declaration）的具体联表条件与参数过滤逻辑未在源码切片中展开
- 下游 Feign 接口 xhy-api POST /server/expert/list（com.shy.server.ExpertServer#list）内部查询逻辑及 map 返回结构（除 "list" 键外）未展开
- 请求签名校验、Bearer 令牌认证、JSON 参数合并及慢 SQL 日志阈值（>1000ms）等横切切面的具体实现细节未展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_expert_group_user` | L1368 if (CollUtil.isNotEmpty(expertInfoList)) | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_project_expert_group` | L1368 if (CollUtil.isNotEmpty(expertInfoList)) | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_project_declaration` | L1368 if (CollUtil.isNotEmpty(expertInfoList)) | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `POST /server/expert/list` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1365` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminExpertGroupController#list(java.lang.Integer,com.declare.entity.bo.DeclareExpertSearchBo,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L284-L291`
- `[L1 service]` `com.declare.service.impl.ExpertGroupServiceImpl#expertList(com.declare.entity.bo.DeclareExpertSearchBo,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1362-L1380`
- `[L2 service]` `com.declare.dao.impl.XhyProjectExpertGroupUserDaoImpl#getList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92`（条件：`L1368 if (CollUtil.isNotEmpty(expertInfoList))`）

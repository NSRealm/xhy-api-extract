# `POST /minaAdmin/supplyDemand/update` — 编辑供求

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `49f2b3ecebb03ad3` |
| 声明路径模板 | `/minaAdmin/supplyDemand/update` |
| 解析后路径 | `/minaAdmin/supplyDemand/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaSupplyDemandController#update(com.shy.db.entity.ZpSupplyDemand)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L66-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：22） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 106 | `other` | `aop.sec-check` | 对标记 @NeedSecCheck 的接口，收集方法参数及 DTO 中标注 @SecCheck 的 String 文本与图片 URL，分别调用微信内容安全接口进行同步文本审查（违规即拦截）与异步图片审查（写入 Redis 跟踪键）。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `modelAttribute` | `demand` | `com.shy.db.entity.ZpSupplyDemand` | 否 | - |  |

#### 请求对象展开：`demand` (`com.shy.db.entity.ZpSupplyDemand`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `userId` | `java.lang.Long` | 是 | NotNull | 用户id |
| `username` | `java.lang.String` | 否 | - | 用户名称 |
| `phone` | `java.lang.String` | 是 | NotBlank | 联系方式 |
| `jobName` | `java.lang.String` | 否 | - | 职位 |
| `type` | `java.lang.Integer` | 是 | NotNull | 供需类型  0 需求  1供应 2 项目 |
| `title` | `java.lang.String` | 是 | NotNull | 供需标题 |
| `thumbImg` | `java.lang.String` | 是 | NotNull | 供需配图 |
| `content` | `java.lang.String` | 是 | NotNull | 供需内容 |
| `tags` | `java.lang.String` | 否 | - | 供需标签 |
| `companyName` | `java.lang.String` | 否 | - | 企业(单位)名称 |
| `audit` | `java.lang.Byte` | 否 | - | 审核 -1未通过 0未审核 1审核通过 |
| `onTop` | `java.lang.Boolean` | 否 | - | 置顶 |
| `online` | `java.lang.Boolean` | 否 | - | 上线状态 0 下线 1上线 |
| `createTime` | `java.util.Date` | 否 | - | 供需发布时间 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间 |
| `updateTime` | `java.util.Date` | 否 | - | 供需修改时间 |
| `deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除  0未删除  1已删除 |
| `createUser` | `java.lang.String` | 否 | - | 创建人 |
| `displayedPublisher` | `java.lang.String` | 否 | - | 显示的发布人 |
| `updateUser` | `java.lang.String` | 否 | - | 修改人 |
| `viewCount` | `java.lang.Integer` | 否 | - |  |
| `viewDisplay` | `java.lang.Integer` | 否 | - |  |
| `messageCount` | `java.lang.Integer` | 否 | - |  |
| `telCount` | `java.lang.Integer` | 否 | - |  |
| `callable` | `java.lang.Boolean` | 否 | - |  |
| `expireTime` | `java.util.Date` | 否 | - |  |
| `qrCode` | `java.lang.String` | 否 | - | 供求二维码 |
| `consultModel` | `java.lang.Integer` | 否 | - | 咨询模式 1 联系发布人 2 联系秘书处 |
| `tagNames` | `java.lang.String` | 否 | - |  |
| `isExpire` | `java.lang.Boolean` | 否 | - | 这个供需是否过期  true过期 false没过期 |
| `supplyTagIds` | `java.lang.String` | 否 | - | 供需分类分类所有id |
| `btnText` | `java.lang.String` | 否 | - | 供求底部按钮文字 |
| `unfoldText` | `java.lang.String` | 否 | - | 展开全文部分提示语 |
| `memberType` | `java.lang.Integer` | 否 | - |  |
| `categorySn` | `java.lang.Long` | 否 | - |  |
| `memberName` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑供求接口（POST /minaAdmin/supplyDemand/update，控制器标注 @NeedSecCheck），需管理端 Bearer 认证，并受全局 IP+URI 频控、请求签名校验与请求体缓存约束。事务内先按主键读取并校验供求存在（不存在返回业务码 447），必要时按 userId 补全用户职务/姓名，expireTime 为空时清空过期时间，再 updateByPrimaryKeySelective 更新 zp_supply_demand，并通过 processTagItems 差量新增/软删 zp_supply_demand_tag 标签关联。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入方法即执行） | 控制器 update 调用 supplyDemandService.update(demand)，在 @Transactional(rollbackFor=Exception.class) 事务方法内委托 update(demand, null)。 | MinaSupplyDemandController#update, SupplyDemandServiceImpl#update | 进入事务方法，shId 为 null 走旧入口逻辑 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L69-L71`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L233-L243` |
| 2 | 无条件（前置校验通过后执行） | 调用 supplyDemandMapper.selectByPrimaryKey(demand.getId()) 读取 zp_supply_demand 的现有记录 exist。 | zp_supply_demand | exist 为当前供求记录（可能为 null） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L242-L244` |
| 3 | 仅在 L245 if (exist == null) 成立时触发 | 抛出 ValidateException("未找到供求详情！")，由全局异常处理映射为业务码 447。 | 响应体 | HTTP 200、业务码 447，事务回滚 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L245-L246`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84` |
| 4 | 仅在 L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) 成立时触发 | 调用 memberUserSpi.getByIdWithMemberInfo，经 userMapper.selectByPrimaryKey、memberUserMapper.getMemberInfoByUserId、memberOfferMapper.selectByExample 读取用户/会员/任职，回填 jobName、username，companyName 为 null 时置空串。 | memberUserSpi.getByIdWithMemberInfo, zp_chamber_branch, zp_job | demand 补充展示用用户信息后继续更新 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L251-L258`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 5 | 仅在 L260 if (demand.getExpireTime() == null) 成立时触发 | 调用 supplyDemandMapper.clearExpireTime(demand.getId()) 将 zp_supply_demand 的 expire_time 置空。 | zp_supply_demand | 过期时间被清空（XML L41-45 定义该 UPDATE） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L260-L261`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L41-L45` |
| 6 | 无条件（前置校验通过后执行） | 调用 supplyDemandMapper.updateByPrimaryKeySelective(demand) 选择性更新 zp_supply_demand。 | zp_supply_demand | 供求主体字段按非空值更新 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L263` |
| 7 | 无条件（前置校验通过后执行） | 调用 sdTagService.processTagItems(id, shId, supplyTagIds)，内部先 demandTagMapper.getTagBySupplyId(id) 读取 xhy_classification 与 zp_supply_demand_tag 的现有标签。 | zp_supply_demand_tag, xhy_classification | 得到旧标签 id 集 oldIds 与新标签 id 集 newIds | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L27` |
| 8 | 仅在 L40 if (!adds.isEmpty()) 成立时触发 | 调用 demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) 批量插入 zp_supply_demand_tag，id 由 SequenceUtils.getLongSequence() 生成。 | zp_supply_demand_tag | 新增的标签关联被写入 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L37-L41` |
| 9 | 仅在 L44 if (!deleteIds.isEmpty()) 成立时触发 | 经 deleteTagByTagIds 调用 demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example) 将 zp_supply_demand_tag 的 deleted 置 1。 | zp_supply_demand_tag | 被移除的标签关联被软删除 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L44-L45`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L91` |
| 10 | 无条件（前置校验通过后执行） | 调用 ResponseUtil.ok() 返回成功响应。 | 响应体 | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L70-L71`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_supply_demand`：clearExpireTime(demand.getId())（L260 expireTime 为 null 时置空 expire_time）与 updateByPrimaryKeySelective(demand) 选择性更新 zp_supply_demand（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L261`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L263`）
- **db_write** `zp_supply_demand_tag`：batchInsertSelectiveWithoutGeneratedKeys(adds) 新增（L40 非空时）与 deleteTagByTagIds 内 updateByExampleSelective 置 deleted=1（L44 非空时）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L41`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L91`）
- **transaction** `@Transactional(rollbackFor=Exception.class)`：update(demand) 与 update(demand, shId) 均声明事务，异常时回滚 zp_supply_demand 与 zp_supply_demand_tag 的写操作（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L233`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L239`）

### 5.3 边界条件与异常分支

- exist == null（主键未命中） → 抛 ValidateException「未找到供求详情！」，返回 HTTP 200、业务码 447，事务回滚（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L245-L246`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- shId 非空时按 id+shId 校验：记录不存在或 deleted=true（requireSupplyDemand） → 同样抛 ValidateException，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167-L169`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- SequenceUtils.getLongSequence 检测到时钟回拨（nowTime < lastStamp） → 抛 RuntimeException「Clock moved backwards. Refusing to generate id」，返回 HTTP 200 错误响应（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L104`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 仅更新非空字段，实际更新列取决于请求体传入字段。
- memberUserSpi.getByIdWithMemberInfo 返回 null 时 L253-L254 直接取值可能 NPE，切片未展示空值保护。
- clearExpireTime 的具体 SQL 由 ZpSupplyDemandMapper.xml#L41-L45 决定，未展开 SQL 文本。
- 标签差量依赖 CommonUtil.getIdList 解析 supplyTagIds 逗号串，空值/非法格式处理未展示。
- 控制器 @NeedSecCheck 内容安全校验的拦截行为未在 digest 的 keyCrosscutting 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKey(demand.getId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L243` |
| `write` (UPDATE) | `zp_supply_demand` | L260 if (demand.getExpireTime() == null) | `supplyDemandMapper.clearExpireTime(demand.getId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L261` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L41-45` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.updateByPrimaryKeySelective(demand)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L263` |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `demandTagMapper.getTagBySupplyId(id)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L27` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L16-27` |
| `read` (SELECT) | `zp_supply_demand_tag` | 无条件 | `demandTagMapper.getTagBySupplyId(id)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L27` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L16-27` |
| `write` (DML) | `zp_supply_demand_tag` | L40 if (!adds.isEmpty()) | `demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L41` |
| `write` (DML) | `zp_supply_demand_tag` | L44 if (!deleteIds.isEmpty()) | `demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L91` |
| `read` (SELECT) | `xhy_user` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L245 if (exist == null) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L246` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L168 if (supplyDemand == null \|\| Boolean.TRUE.equals(supplyDemand.getDeleted())) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L233`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L239`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaSupplyDemandController#update(com.shy.db.entity.ZpSupplyDemand)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L66-L72`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#update(com.shy.db.entity.ZpSupplyDemand)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L232-L236`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#update(com.shy.db.entity.ZpSupplyDemand,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L238-L266`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#requireSupplyDemand(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172`
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#processTagItems(java.lang.Long,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L25-L47`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#deleteTagByTagIds(java.util.List,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L86-L92`（条件：`L44 if (!deleteIds.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L6 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L6 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L7 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L7 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`（条件：`L82 if (CollUtil.isNotEmpty(memberInfos))`）
- `[L8 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))`）

# `GET /mina/wx/voucher/getAvailableVouchers` — 查询可用代金券列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bd1e1eae3bdde33d` |
| 声明路径模板 | `/${minaCp.name}/wx/voucher/getAvailableVouchers` |
| 解析后路径 | `/mina/wx/voucher/getAvailableVouchers` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxVoucherController#getAvailableVouchers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.shy.common.entity.ApiPageInfo<com.shy.db.entity.XhyVoucher>>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxVoucherController.java#L21-L37` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - | 商会ID |
| `query` | `ownerType` | `java.lang.Integer` | 是 | - | 主体类型：0-单位，1-个人 |
| `query` | `ownerId` | `java.lang.Long` | 是 | - | 主体ID |
| `query` | `type` | `java.lang.Integer` | 否 | - | 业务类型：0-活动 |
| `query` | `subjectId` | `java.lang.Long` | 否 | - | 业务ID |
| `query` | `registerCompanyId` | `java.lang.Long` | 否 | - | 单位报名所选单位，传入后可抵扣该单位的代金券 |
| `query` | `includeOwnedCompany` | `java.lang.Boolean` | 否 | - | 是否附带查询人所属单位的单位券，仅我的代金券传 true |
| `query` | `holdSignUserId` | `java.lang.Long` | 否 | - | 修改预报名时传入当前报名人员 id，把这条已占用的券也返回 |
| `query` | `page` | `java.lang.Integer` | 否 | `1` | 页码 |
| `query` | `size` | `java.lang.Integer` | 否 | `10` | 每页数量 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
        "list": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "主键id"
              },
              "type": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "业务类型：0-活动"
              },
              "subjectId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "关联的业务id"
              },
              "ownerType": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "持有代金券的主体对象类型：0-单位，1-个人"
              },
              "ownerId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "持有代金券的主体id"
              },
              "amount": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "抵扣金额"
              },
              "validStartTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "有效期开始时间"
              },
              "validEndTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "有效期结束时间"
              },
              "quantity": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "代金券数量"
              },
              "usedQuantity": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "已使用数量"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "商会id"
              },
              "deleted": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否软删除：0-正常，1-删除"
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss"
              },
              "updateTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss"
              },
              "createUserId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "创建用户id"
              },
              "updateUserId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "更新用户id"
              },
              "voucherName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "代金券名称/描述"
              },
              "remark": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "备注"
              }
            },
            "x-javaType": "com.shy.db.entity.XhyVoucher"
          },
          "description": "当前页列表"
        },
        "total": {
          "type": "integer",
          "description": "总页数"
        }
      },
      "x-javaType": "com.shy.common.entity.ApiPageInfo<com.shy.db.entity.XhyVoucher>"
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<com.shy.common.entity.ApiPageInfo<com.shy.db.entity.XhyVoucher>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端查询可用代金券列表（GET /mina/wx/voucher/getAvailableVouchers）。先将 registerCompanyId 或查询人所属单位解析为可用单位范围，PageHelper 分页后经动态 SQL 查询 xhy_voucher，并在 holdSignUserId 场景补回已被占用的券。只读接口，无写库、事务与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器绑定 shId/ownerType/ownerId 必填参数与 type/subjectId/registerCompanyId/includeOwnedCompany/holdSignUserId，page 默认 1、size 默认 10，直接调用 voucherService.getAvailableVoucherList | WxVoucherController#getAvailableVouchers | 进入服务层，控制器无额外业务校验 | `xhy-api/src/main/java/com/shy/wx/controller/WxVoucherController.java#L21-L36` |
| 2 | registerCompanyId != null 时 | resolveAvailableCompanyIds 直接返回 Collections.singletonList(registerCompanyId)，不再查询会员信息 | 单位过滤条件 | companyIds = [registerCompanyId] | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L381-L385` |
| 3 | registerCompanyId 为空、includeOwnedCompany 为 true 且 ownerType 为个人时 | memberUserSpi.getByIdWithMemberInfo(ownerId)：userMapper.selectByPrimaryKey 查 xhy_user，memberUserMapper.getMemberInfoByUserId 查 xhy_member_user 与 xhy_member，memberMapper.selectByExample 查 xhy_member | xhy_user, xhy_member_user, xhy_member | 得到用户及其会员信息列表；用户不存在时返回 null，不做单位过滤 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132` |
| 4 | 上一步得到用户信息后 | memberOfferMapper.selectByExample 查 xhy_member_offer，chamberBranchMapper.selectByExample 查 zp_chamber_branch，jobMapper.selectByExample 查 zp_job 补全任职/分支/职务，并汇总个人所属单位 companyIds | xhy_member_offer, zp_chamber_branch, zp_job | 得到 companyIds 列表；为空时返回 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849` |
| 5 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,size) 后 voucherMapper.getAvailableVoucherList(shId,type,subjectId,ownerType,ownerId,companyIds) 按 XML 动态 SQL（foreach/if）查询 xhy_voucher，用 PageInfo 取 baseTotal | xhy_voucher | 得到当前页代金券列表与总条数 baseTotal | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L291-L294`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L103-L144` |
| 6 | holdSignUserId != null 时 | appendHeldVouchers → listUsedRecords：voucherRecordMapper.selectByExample(example) 按 signUpUserId in、deleted=0、useStatus=USED 查询 xhy_voucher_record，按 use_time desc 排序 | xhy_voucher_record | 得到该报名人员已占用的代金券记录；无记录则直接返回 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L305-L317`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L423-L434` |
| 7 | 上一步存在已占用券且其 voucherId 不在当前查询结果中时 | getByIds → BatchExecutor 分批 voucherMapper.selectByExample(example) 按 id IN 查询 xhy_voucher，过滤已删除或跨租户的券后追加到列表 | xhy_voucher | 列表补回已占用券，added 计入返回总数 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L68-L78`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L321-L329` |
| 8 | 无条件（前置校验通过后执行） | 返回 new ApiPageInfo<>(voucherList, baseTotal + added)，由控制器 ApiResult.ok 包装 | ApiPageInfo | HTTP 200、业务码 0，返回分页代金券列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L299`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少 shId/ownerType/ownerId 任一必填查询参数时 → HTTP 200、业务码 443（MissingServletRequestParameterException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/ownerType/ownerId/type/subjectId 等参数类型转换失败时 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- includeOwnedCompany 为 true 但 ownerId 对应用户不存在时 → resolveAvailableCompanyIds 返回 null，不按单位过滤，正常返回可领券列表（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L390-L393`）

### 5.4 静态不可判定 / 待核实项

- getAvailableVoucherList 的 XML 动态 SQL 依赖 type/subjectId/companyIds 组合，具体过滤条件优先级未完全展开。
- PageHelper 分页 total 与 appendHeldVouchers 追加条目后总数的一致性取决于调用方语义，静态无法完全判定。
- VoucherOwnerTypeEnum.PERSONAL 与 MemberTypeEnum.COMPANY 的具体枚举值未展开，ownerType 传参以枚举为准。
- 被截断的 MemberQueryServiceImpl/ChamberBranchServiceImpl/JobServiceImpl 内部实现细节未完全展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_voucher` | 无条件 | `voucherMapper.getAvailableVoucherList(shId,type,subjectId,ownerType,ownerId,companyIds)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L293` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L103-144` |
| `read` (SELECT) | `xhy_voucher_record` | 无条件 | `voucherRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L434` |
| `read` (SELECT) | `xhy_voucher` | 无条件 | `voucherMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxVoucherController#getAvailableVouchers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxVoucherController.java#L21-L37`
- `[L1 service]` `com.shy.db.service.impl.VoucherServiceImpl#getAvailableVoucherList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L287-L300`
- `[L2 service]` `com.shy.db.service.impl.VoucherServiceImpl#resolveAvailableCompanyIds(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L378-L406`
- `[L2 service]` `com.shy.db.service.impl.VoucherServiceImpl#appendHeldVouchers(java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L302-L330`
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L3 service]` `com.shy.db.service.impl.VoucherServiceImpl#listUsedRecords(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L423-L435`
- `[L3 service]` `com.shy.db.service.impl.VoucherServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L68-L79`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L6 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L6 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`
- `[L7 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`
- `[L7 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`（条件：`L82 if (CollUtil.isNotEmpty(memberInfos))`）
- `[L8 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`

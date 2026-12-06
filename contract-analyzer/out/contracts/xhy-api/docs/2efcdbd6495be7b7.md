# `GET /mina/wx/supplyDemand/detail/{id}` — 供求详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2efcdbd6495be7b7` |
| 声明路径模板 | `/${minaCp.name}/wx/supplyDemand/detail/{id}` |
| 解析后路径 | `/mina/wx/supplyDemand/detail/{id}` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSupplyDemandController#detail(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L45-L53` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：34） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `path` | `id` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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
        "shId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "商会id"
        },
        "userId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "用户id"
        },
        "username": {
          "type": [
            "string",
            "null"
          ],
          "description": "用户名称"
        },
        "phone": {
          "type": [
            "string",
            "null"
          ],
          "description": "联系方式"
        },
        "jobName": {
          "type": [
            "string",
            "null"
          ],
          "description": "职位"
        },
        "type": {
          "type": [
            "integer",
            "null"
          ],
          "description": "供需类型  0 需求  1供应 2 项目"
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "供需标题"
        },
        "thumbImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "供需配图"
        },
        "content": {
          "type": [
            "string",
            "null"
          ],
          "description": "供需内容"
        },
        "tags": {
          "type": [
            "string",
            "null"
          ],
          "description": "供需标签"
        },
        "companyName": {
          "type": [
            "string",
            "null"
          ],
          "description": "企业(单位)名称"
        },
        "audit": {
          "type": [
            "integer",
            "null"
          ],
          "description": "审核 -1未通过 0未审核 1审核通过"
        },
        "onTop": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "置顶"
        },
        "online": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "上线状态 0 下线 1上线"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "供需发布时间"
        },
        "publishTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "发布时间"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "供需修改时间"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "逻辑删除  0未删除  1已删除"
        },
        "createUser": {
          "type": [
            "string",
            "null"
          ],
          "description": "创建人"
        },
        "displayedPublisher": {
          "type": [
            "string",
            "null"
          ],
          "description": "显示的发布人"
        },
        "updateUser": {
          "type": [
            "string",
            "null"
          ],
          "description": "修改人"
        },
        "viewCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "viewDisplay": {
          "type": [
            "integer",
            "null"
          ]
        },
        "messageCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "telCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "callable": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "expireTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "qrCode": {
          "type": [
            "string",
            "null"
          ],
          "description": "供求二维码"
        },
        "consultModel": {
          "type": [
            "integer",
            "null"
          ],
          "description": "咨询模式 1 联系发布人 2 联系秘书处"
        },
        "tagNames": {
          "type": [
            "string",
            "null"
          ]
        },
        "isExpire": {
          "type": "boolean",
          "description": "这个供需是否过期  true过期 false没过期"
        },
        "supplyTagIds": {
          "type": [
            "string",
            "null"
          ],
          "description": "供需分类分类所有id"
        },
        "btnText": {
          "type": [
            "string",
            "null"
          ],
          "description": "供求底部按钮文字"
        },
        "unfoldText": {
          "type": [
            "string",
            "null"
          ],
          "description": "展开全文部分提示语"
        },
        "memberType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "categorySn": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "memberName": {
          "type": [
            "string",
            "null"
          ]
        },
        "userName": {
          "type": [
            "string",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.ZpSupplyDemand"
    }
  },
  "required": [
    "data",
    "errm
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端供求详情接口，鉴权为 /mina/** 匿名准入叠加 Bearer 令牌与开发环境内网直连身份注入，并受签名防重放拦截。流程读取 zp_supply_demand 主记录，缺失、已删除或未上线时抛 ValidateException（业务码 447）；命中后自增浏览计数、按需生成并上传微信小程序码回写、更新展示数，按需补标签文案与发布人会员类型，最后清空 phone 返回详情。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | controller 调用 wxSupplyDemandService.findById(id,true)，在 @DataSource(WRITE) 下执行 supplyDemandMapper.selectByPrimaryKey(id) 读取 zp_supply_demand | zp_supply_demand | 返回供求主记录，记录不存在时为 null | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L78`, `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L49-L50` |
| 2 | 仅在 L79 if (supplyDemand == null \|\| supplyDemand.getDeleted() \|\| !supplyDemand.getOnline()) 成立时触发 | 抛出 ValidateException("供求已下线!") | 响应体 | HTTP 200、业务码 447，提示 供求已下线!，不返回详情 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L80`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84` |
| 3 | 无条件（主记录存在且校验通过后执行） | 计算 viewCount 加 1；若 viewDisplay 为 null 或小于 0，则将其置为自增后的 viewCount | viewCount, viewDisplay | 内存态计数更新，尚未落库 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L83-L86` |
| 4 | 无条件（主记录校验通过后执行，generateQrCode 在 id/shId 为空或 qrCode 非空时提前返回） | chamberReadSpi.getById(shId) 执行 tkChamberMapper.selectByPrimaryKey(shId) 读取 zp_chamber | zp_chamber | 得到协会 appid/secret；协会不存在时返回 null | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L219`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| 5 | 无条件（主记录校验通过后执行） | WxQrCodeUtil.getWxaCodeUnLimit 先 getAccessToken（redisUtil.get 缓存未命中则请求微信 stable_token 并 redisUtil.set 缓存 7000 秒）再 getQrCodeUnLimit，最后 COSClientUtils.uploadFile 上传 JPG 得到地址 | Redis MINA_TOKEN 缓存, 微信小程序码接口, COS 小程序码文件 | 得到小程序码 URL；accessToken 为空时返回空串 | `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L208-L216`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52-L78` |
| 6 | 无条件（主记录校验通过后执行） | 回填 qrCode 与 updateTime，构造仅含 id/qrCode/updateTime 的 ZpSupplyDemand 后执行 supplyDemandMapper.updateByPrimaryKeySelective(update)，写入 zp_supply_demand | zp_supply_demand | 二维码列落库，方法无返回值 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L229` |
| 7 | 无条件（主记录校验通过后执行） | viewDisplay 再自增 1 后 updateById(supplyDemand)，执行 supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) 更新 zp_supply_demand | zp_supply_demand, viewDisplay | viewCount、viewDisplay、qrCode 等非空字段选择性落库 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L173`, `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L90-L91` |
| 8 | 仅在 L93 if (needCustomerSetting) 成立时触发 | getText 执行 demandTagMapper.getBySupplyDemandIdWithTagName 读取 zp_supply_demand_tag（XML 联表 xhy_classification），再 classificationMapper.selectByExample 读取 xhy_classification，取首个 btnText/unfoldText 回填，异常被 catch 忽略 | zp_supply_demand_tag, xhy_classification | 补 btnText/unfoldText；标签为空时文案为 null | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L93-L109`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L58` |
| 9 | 无条件（主记录校验通过后执行） | setMemberType 在 userId 非空时经 getByIdWithMemberInfo 读取 xhy_user、xhy_member_user 与 xhy_member（并补充 xhy_member_offer、zp_chamber_branch、zp_job 查询），memberId 大于 0 时回填 memberType | xhy_user, xhy_member, zp_job | 设置发布人 memberType；会员信息缺失时保持未设置 | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L124-L134`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` |
| 10 | 无条件（findById 正常返回后执行） | controller 将返回对象的 phone 置为 null 后返回 ResponseUtil.ok(supplyDemand) | phone, 响应体 | HTTP 200、业务码 0，返回供求详情且电话已脱敏 | `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L50-L52`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_supply_demand`：SupplyDemandServiceImpl.generateQrCode 的 supplyDemandMapper.updateByPrimaryKeySelective(update) 回写 qrCode/updateTime，以及 WxSupplyDemandService.updateById 的 supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) 回写 viewCount/viewDisplay 等（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L229`, `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L173`）
- **redis** `Redis MINA_TOKEN + appId`：redisUtil.get 读取微信 access_token 缓存，未命中则 redisUtil.set(...,7000) 写入 7000 秒缓存（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）
- **file** `COS 小程序码图片`：COSClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG) 上传小程序码并返回访问 URL（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1118-L1121`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L215`）
- **other** `微信小程序服务端接口`：restTemplate.postForEntity 调用 https://api.weixin.qq.com/cgi-bin/stable_token 获取令牌、调用 /wxa/getwxacodeunlimit 生成小程序码（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L65`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L155`）

### 5.3 边界条件与异常分支

- 供求记录不存在、已删除或未上线（L79 条件成立） → HTTP 200、业务码 447，提示 供求已下线!（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L79-L80`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- id 无法转换为 Long（类型转换失败） → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- needCustomerSetting 分支内 getText 抛异常 → 异常被 catch 忽略，btnText/unfoldText 保持 null，接口仍返回详情与业务码 0（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L96-L111`）
- 协会记录不存在，chamberReadSpi.getById 返回 null → generateQrCode 未做空值校验，chamber.getAppid() 可能抛 NullPointerException 并由全局异常兜底（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L219-L220`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L29-L30`）
- 微信 accessToken 获取失败（appId 为空或接口返回空 token） → getWxaCodeUnLimit 返回空串，qrCode 以空串回写，详情中二维码缺失（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L209-L212`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L55`）
- 供求记录 qrCode 已非空（L214 条件成立） → 跳过小程序码生成与 COS 上传，不写 qrCode 列（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L214-L216`）
- 供求的发布人 userId 为 null → setMemberType 直接返回，不查会员信息、不设置 memberType（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L125-L128`）
- 发布人无有效会员信息（memberId 为 null 或不大于 0） → memberType 保持未设置，接口仍返回详情与业务码 0（`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L130-L134`）

### 5.4 静态不可判定 / 待核实项

- setMemberInfos 的具体会员、职位、分所查询条件在切片中被截断，仅知读取 xhy_member_user、xhy_member、xhy_member_offer、zp_chamber_branch、zp_job。
- sourceSlices 仅保留 24/34 个方法，下层会员与商会查询的实现细节未完整展示。
- 微信令牌或小程序码生成在非空串失败分支下的降级行为未静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByPrimaryKey(id)` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L78` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand)` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L173` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L229` |
| `read` (SELECT) | `xhy_classification` | L93 if (needCustomerSetting) | `demandTagMapper.getBySupplyDemandIdWithTagName(shId,supplyDemandId)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L58` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L28-40` |
| `read` (SELECT) | `zp_supply_demand_tag` | L93 if (needCustomerSetting) | `demandTagMapper.getBySupplyDemandIdWithTagName(shId,supplyDemandId)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L58` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L28-40` |
| `read` (SELECT) | `xhy_classification` | L93 if (needCustomerSetting) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L448` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L79 if (supplyDemand == null \|\| supplyDemand.getDeleted() \|\| !supplyDemand.getOnline()) | `new ValidateException("供求已下线!")` | `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L80` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L76`), `@DataSource` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L209`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSupplyDemandController#detail(java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L45-L53`
- `[L1 service]` `com.shy.wx.service.WxSupplyDemandService#findById(java.lang.Long,boolean)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L76-L117`
- `[L2 service]` `com.shy.wx.service.WxSupplyDemandService#generateQrCode(com.shy.db.entity.ZpSupplyDemand)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L226-L231`
- `[L2 service]` `com.shy.wx.service.WxSupplyDemandService#updateById(com.shy.db.entity.ZpSupplyDemand)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L172-L174`
- `[L2 service]` `com.shy.wx.service.WxSupplyDemandService#getText(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L208-L224`（条件：`L93 if (needCustomerSetting)`）
- `[L2 service]` `com.shy.wx.service.WxSupplyDemandService#setMemberType(com.shy.db.entity.ZpSupplyDemand)` → `xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L119-L135`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#generateQrCode(com.shy.db.entity.ZpSupplyDemand)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L208-L230`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#getBySupplyDemandId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L49-L59`（条件：`L93 if (needCustomerSetting)`）
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L440-L449`（条件：`L93 if (needCustomerSetting)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136`
- `[L4 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L4 component]` `com.shy.common.util.WxQrCodeUtil#getWxaCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L202-L216`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L5 component]` `com.shy.common.util.WxQrCodeUtil#getAccessToken(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81`
- `[L5 component]` `com.shy.common.util.WxQrCodeUtil#getQrCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L142-L183`
- `[L5 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L6 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`
- `[L6 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L6 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L6 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`

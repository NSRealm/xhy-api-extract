# `GET /mina/wx/message/receiptDetail` — receiptDetail

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ab124bc5ed39e1cd` |
| 声明路径模板 | `/${minaCp.name}/wx/message/receiptDetail` |
| 解析后路径 | `/mina/wx/message/receiptDetail` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMessageController#receiptDetail(java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L55-L59` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：48） |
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
| `query` | `receiptId` | `java.lang.Long` | 是 | - |  |
| `query` | `messageId` | `java.lang.Long` | 否 | - |  |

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
          ]
        },
        "branchId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "发送机构：发送人所属分支机构 id，0 = 本会（总会）。只由服务端按登录身份写入，不接收前端传值（见 ReceiptMessageServiceImpl 的 insert/update 重载）。"
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "回执标题"
        },
        "contentId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "回执消息内容"
        },
        "contentUrl": {
          "type": [
            "string",
            "null"
          ],
          "description": "cos文章链接"
        },
        "linkId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "attachment": {
          "type": [
            "string",
            "null"
          ]
        },
        "paramId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "paramCode": {
          "type": [
            "string",
            "null"
          ]
        },
        "officialLetterTemplate": {
          "type": [
            "string",
            "null"
          ]
        },
        "sendTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "是否已发送"
        },
        "type": {
          "type": [
            "integer",
            "null"
          ],
          "description": "同SystemMessageTypeEnum"
        },
        "sendType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "confirmType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "回执需要处理的状态  2需要表决 1确认收到 3需要回复"
        },
        "receiptUsers": {
          "type": [
            "string",
            "null"
          ],
          "description": "回执消息发送至"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ]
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
        "content": {
          "type": [
            "string",
            "null"
          ]
        },
        "readCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "sendCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "username": {
          "type": [
            "string",
            "null"
          ]
        },
        "dealTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "smsContent": {
          "type": [
            "string",
            "null"
          ]
        },
        "msgId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "readStatus": {
          "type": [
            "integer",
            "null"
          ]
        },
        "canDeal": {
          "type": [
            "integer",
            "null"
          ]
        },
        "reply": {
          "type": [
            "string",
            "null"
          ]
        },
        "pagePath": {
          "type": [
            "string",
            "null"
          ]
        },
        "questionnaireId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "回执需要处理的状态  2需要表决 1确认收到 3需要回复  3.0.9可删除"
        },
        "receiptUserList": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "memberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "userIds": {
                "type": "array",
                "items": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                }
              }
            },
            "x-javaType": "com.shy.db.dto.ReceiptUserDto"
          }
        },
        "receiptSendUserVOList": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "memberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "offerId": {
                "type
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mina/wx/message/receiptDetail 返回给当前用户展示的回执消息详情：按 receiptId 查回执记录并校验存在，补全用户/会员信息后替换正文变量，再查用户消息回填已读状态、回复、内容与跳转路径。接口属 /mina/** 匿名准入并受 Bearer/内网直连认证与签名校验横切；只读，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器即执行） | 接收 GET /mina/wx/message/receiptDetail，绑定必填 receiptId 与可选 messageId，@RequestUser 解析注入 userId；/mina/** 匿名准入，叠加 Bearer/内网直连认证与请求签名校验。 | WxMessageController#receiptDetail, receiptId/messageId | 参数就绪后进入详情查询；缺参或类型错误由全局异常处理器转 443/445。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L55-L59`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置参数绑定通过后执行） | 调用 receiptMessageService.getDetailWithUser(receiptId,userId,messageId)，先执行 receiptMessageMapper.selectByPrimaryKey(receiptId) 查询 zp_receipt_message；为空抛 ValidateException(“未找到消息详情！”)。 | zp_receipt_message | 命中则继续补全用户信息；未命中返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L714-L743`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L716` |
| 3 | 无条件（回执记录存在时执行） | memberUserSpi.getByIdWithMemberInfo(userId)：userMapper.selectByPrimaryKey(userId) 查询 xhy_user，setMemberInfos 再补会员、任职与职务信息。 | xhy_user, xhy_member, xhy_member_offer | 得到带会员/任职信息的 UserBo；用户不存在时返回 null。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 4 | 无条件（用户信息查询完成后执行） | replaceVarIfNecessary 解析正文 HTML 文本节点，替换公司名、职务、用户名、会员费等变量；user 为空时直接返回，正文不做替换。 | ZpReceiptMessage.content | 正文变量被替换为当前用户数据，未识别变量保持原样。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L796-L851`, `xhy-common/src/main/java/com/shy/common/util/JsoupUtil.java#L35-L52` |
| 5 | 仅在 L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) 成立时触发 | ReceiptResourceVarResolver 按 paramCode 分发到活动域，执行 zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId) 查询 zp_activity_resource，结果用于替换资源桌号类变量。 | zp_activity_resource | 得到活动资源变量映射；无贡献者返回空集合。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptResourceVarResolver.java#L35-L46` |
| 6 | 仅在 L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) 成立时触发 | 执行 xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) 查询 xhy_meeting_seat 与 xhy_sign_up_user，并执行 xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId) 查询 xhy_meeting_seat_layout。 | xhy_meeting_seat, xhy_sign_up_user, xhy_meeting_seat_layout | 得到会议座位类变量映射与座位布局数据。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74` |
| 7 | 仅在 L724 if (messageId != null) 成立时触发 | messageService.getById(messageId) 执行 userMessageMapper.selectByPrimaryKey(messageId) 查询 xhy_user_message；若类型属 CONSOLE_ONLY_TYPES 抛 ValidateException。 | xhy_user_message | 得到指定用户消息；管理端专用类型返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L450-L458`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L452` |
| 8 | 仅在 L724 else !(messageId != null) 成立时触发 | messageService.getByMessageAndUserId(receiptId,userId) 执行 userMessageMapper.selectByExampleLimitOne(example)，按 userId+receiptId+deleted=0 且排除管理端类型查询 xhy_user_message。 | xhy_user_message | 得到当前用户与该回执对应的消息。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L333-L339`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L338` |
| 9 | 无条件（用户消息查询完成后执行） | userMessage 为空抛 ValidateException(“未找到对应消息！”)；否则按 contentId/contentUrl 覆盖正文，回填 readStatus、reply、canDeal=1、msgId、pagePath 后 return ResponseUtil.ok(message)。 | ZpReceiptMessage | HTTP 200、业务码 0 返回回执详情；无消息时业务码 447。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L714-L743`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- receiptId 缺失 → 返回 HTTP 200、业务码 443（缺少必填请求参数）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- receiptId/messageId 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型/绑定校验失败）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 上下文注入缺失（@RequestUser 解析抛 NoAuthorityException） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- receiptId 对应回执记录不存在（L717 if (message == null)） → 返回 HTTP 200、业务码 447，提示未找到消息详情。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L718`）
- 按 messageId 或 receiptId+userId 均查不到用户消息（L729 if (userMessage == null)） → 返回 HTTP 200、业务码 447，提示未找到对应消息。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L730`）
- messageId 指向的消息类型属 CONSOLE_ONLY_TYPES（L454 判断成立） → 返回 HTTP 200、业务码 447，提示请在管理后台查看此提醒。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L455`）
- userId 对应用户不存在（getByIdWithMemberInfo 返回 null） → replaceVarIfNecessary 直接返回，正文变量不替换，接口仍返回业务码 0 的详情。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L796-L851`）

### 5.4 静态不可判定 / 待核实项

- CONSOLE_ONLY_TYPES 常量内容未展开，无法确定被判定为管理端专用的消息类型集合。
- receiptResourceVarResolver 的 SPI 贡献者由运行时装配决定，digest 仅包含活动域实现。
- memberFeeReadSpi 的会员费计算实现被截断，MSG_VAR_MEMBER_FEE 的具体取值逻辑未知。
- 活动域 getMsgVarInfo 的 XML 查询细节与返回结构未展开，仅有 xmlEvidence 行号。
- userMessage.articleContent() 的正文组装逻辑未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_receipt_message` | 无条件 | `receiptMessageMapper.selectByPrimaryKey(receiptId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L716` |
| `read` (SELECT) | `xhy_user_message` | L724 if (messageId != null) | `userMessageMapper.selectByPrimaryKey(messageId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L452` |
| `read` (SELECT) | `xhy_user_message` | L724 else !(messageId != null) | `userMessageMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L338` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `zp_activity_resource` | L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | `zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170` |
| `read` (SELECT) | `xhy_meeting_seat` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221` |
| `read` (SELECT) | `xhy_sign_up_user` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `xhy_meeting_seat_layout` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `zp_job` | L818 else !(memberInfos == null \|\| memberInfos.isEmpty()) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| `read` (SELECT) | `xhy_company_employee_permission` | L127 if (member.getMemberType() == 1) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093` |
| `read` (SELECT) | `xhy_member` | L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_member_user` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L1055 if (hasEmployeeFeeDiscount(authPermission)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L717 if (message == null) | `new ValidateException("未找到消息详情！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L718` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L729 if (userMessage == null) | `new ValidateException("未找到对应消息！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L730` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L454 if (message != null && CONSOLE_ONLY_TYPES.contains(message.getType())) | `new ValidateException("请在管理后台查看此提醒！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L455` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/48 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMessageController#receiptDetail(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L55-L59`
- `[L1 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#getDetailWithUser(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L714-L743`
- `[L2 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L2 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#replaceVarIfNecessary(com.shy.db.entity.ZpReceiptMessage,com.shy.common.bo.UserBo)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L796-L851`
- `[L2 service]` `com.shy.db.service.impl.MessageServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L450-L458`（条件：`L724 if (messageId != null)`）
- `[L2 service]` `com.shy.db.service.impl.MessageServiceImpl#getByMessageAndUserId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L333-L339`（条件：`L724 else !(messageId != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L3 other]` `com.shy.common.util.JsoupUtil#getTextNode(org.jsoup.nodes.Document)` → `xhy-common/src/main/java/com/shy/common/util/JsoupUtil.java#L35-L52`（条件：`L801 if (StringUtils.isNotBlank(content))`）
- `[L3 component]` `com.shy.db.service.impl.ReceiptResourceVarResolver#resolveVarList(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptResourceVarResolver.java#L35-L46`（条件：`L805 if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#ifNull(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L853-L855`（条件：`L812 if (node.text().contains(Constants.MSG_VAR_COMPANY))`）
- `[L3 service]` `com.shy.db.service.impl.spi.MemberFeeReadSpiImpl#getMembershipFeeByMemberId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L19-L29`（条件：`L818 else !(memberInfos == null || memberInfos.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L4 service]` `com.shy.db.activity.spi.ActivityResourceReadSpiImpl#resolveVarList(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L137-L149`（条件：`L805 if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907`（条件：`L818 else !(memberInfos == null || memberInfos.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#getMembershipFeeByMemberId(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L125-L128`（条件：`L818 else !(memberInfos == null || memberInfos.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L5 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L5 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L5 service]` `com.shy.db.activity.spi.ActivityResourceReadSpiImpl#getMsgVarInfo(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L39-L49`（条件：`L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode))`）
- `[L5 service]` `com.shy.db.activity.spi.ActivityResourceReadSpiImpl#getMeetingSeatMsgVarInfo(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L51-L71`（条件：`L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode))`）
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`（条件：`L818 else !(memberInfos == null || memberInfos.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getMembershipFeeByMemberId(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L110-L114`（条件：`L818 else !(memberInfos == null || memberInfos.isEmpty())`）

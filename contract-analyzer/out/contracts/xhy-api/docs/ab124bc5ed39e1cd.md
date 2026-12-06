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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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

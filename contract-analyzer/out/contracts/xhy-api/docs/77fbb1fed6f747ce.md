# `GET /mina/wx/chamberAudit/detail` — 获取商会信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `77fbb1fed6f747ce` |
| 声明路径模板 | `/${minaCp.name}/wx/chamberAudit/detail` |
| 解析后路径 | `/mina/wx/chamberAudit/detail` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxChamberAuditController#detail(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java#L40-L44` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：2） |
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
| `query` | `branchId` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
        "id": {
          "type": [
            "integer",
            "null"
          ],
          "description": "主键"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "租户 id（登录租户，由服务端覆盖）"
        },
        "branchName": {
          "type": [
            "string",
            "null"
          ],
          "description": "分会名字"
        },
        "branchLogo": {
          "type": [
            "string",
            "null"
          ],
          "description": "分会名字"
        },
        "sortOrder": {
          "type": [
            "integer",
            "null"
          ],
          "description": "预留，上下移动"
        },
        "branchType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "分支机构类型 1 分会 2 专委会 3 入驻商会 4 服务中心"
        },
        "branchAddress": {
          "type": [
            "string",
            "null"
          ]
        },
        "introduction": {
          "type": [
            "string",
            "null"
          ],
          "description": "分会简介"
        },
        "branchCert": {
          "type": [
            "string",
            "null"
          ]
        },
        "serviceRegionCode": {
          "type": [
            "integer",
            "null"
          ],
          "description": "服务中心服务区域的行政代码（仅服务中心模式生效，单选）"
        },
        "upline": {
          "type": [
            "integer",
            "null"
          ],
          "description": "预留字段，1-上线0-下线"
        },
        "offerApplyMemberType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可"
        },
        "memberApplyMemberType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可"
        },
        "changeoverStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "换届状态 0正常 1换届中"
        },
        "currentSessionId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "当前届 id，关联 xhy_org_session.id"
        },
        "tagId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "deleted": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否软删除1表示删除"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "appPath": {
          "type": [
            "string",
            "null"
          ]
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "appId": {
          "type": [
            "string",
            "null"
          ]
        },
        "tags": {
          "type": [
            "string",
            "null"
          ]
        },
        "branchClass": {
          "type": [
            "string",
            "null"
          ]
        },
        "type": {
          "type": [
            "integer",
            "null"
          ]
        },
        "president": {
          "type": [
            "string",
            "null"
          ]
        },
        "presidentUnit": {
          "type": [
            "string",
            "null"
          ]
        },
        "classificationTags": {
          "type": [
            "string",
            "null"
          ],
          "description": "商会标签（目前只有入驻商会有）"
        },
        "classificationIds": {
          "type": [
            "string",
            "null"
          ],
          "description": "商会标签id（目前只有入驻商会有）"
        },
        "parentId": {
          "type": [
            "string",
            "null"
          ]
        },
        "sonId": {
          "type": [
            "string",
            "null"
          ]
        },
        "tagName": {
          "type": [
            "string",
            "null"
          ]
        },
        "session": {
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
              "description": "分支机构id，总会为0"
            },
            "sessionNum": {
              "type": [
                "integer",
                "null"
              ]
            },
            "startTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss"
            },
            "endTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss"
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
      
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端查询分会详情接口（WxChamberAuditController#detail，GET /mina/wx/chamberAudit/detail?branchId=）。/mina/** 匿名准入并叠加 Bearer/内网直连租户注入与请求签名横切；签名校验通过后按主键读 zp_chamber_branch，再联表读取会长信息回填 president/presidentUnit，全程只读、无写库与跨服务调用，返回业务码 0；参数类型转换失败返回 445。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求签名校验通过后执行） | 控制器接收 query 参数 branchId（Integer，非必填），调用 auditService.detail(branchId) 查询分会详情 | WxChamberAuditController, branchId 查询参数 | 进入服务层查询流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java#L40-L44` |
| 2 | 无条件（进入服务方法后首先执行） | 调用 chamberBranchMapper.selectByPrimaryKey(branchId) 按主键读取 zp_chamber_branch 分会记录 | zp_chamber_branch | 返回分会实体 chamberBranch（不存在时为 null） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L137` |
| 3 | 无条件（分会主键查询后执行） | 以仅含当前 branchId 的 branchIds 调用 chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(), branchIds)，动态 SQL 联表读取 xhy_user、xhy_member、zp_job | xhy_user, xhy_member, zp_job | 返回会长信息 Map 列表 presidentMapList | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L138-L140`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54` |
| 4 | 仅在 L141 if (presidentMapList.size() != 0) 成立时触发 | 取 presidentMapList 首条的 username 设为 president、companyName 设为 presidentUnit，回填到分会详情对象 | TkChamberBranch 详情对象 | 返回对象带上会长姓名与会长单位字段 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L141-L144` |
| 5 | 无条件（查询与回填完成后返回） | 控制器返回 ResponseUtil.ok(分会详情对象) | 响应体 | HTTP 200、业务码 0，data 为分会详情 | `xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java#L42-L44`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- branchId 传入非整数等类型转换失败或绑定失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- branchId 对应分会不存在，selectByPrimaryKey 返回 null 后 L140 直接解引用 chamberBranch.getShId() → 抛出 NullPointerException，由全局异常处理器统一返回非 0 错误（digest 未给出具体业务码）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L137-L140`）
- presidentMapList 为空（无匹配会长信息） → 跳过会长字段回填，仍正常返回分会详情，业务码 0（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L141-L145`）

### 5.4 静态不可判定 / 待核实项

- getPresidentInfoByShId 的 XML 动态 SQL（foreach/if）具体关联条件与列别名未展示，会长信息各字段来源表无法完全确证。
- branchId 为 null 时 selectByPrimaryKey(null) 的 MyBatis 实际行为（忽略条件或报错）未静态判定。
- 分会不存在导致 NPE 时最终返回的 HTTP 状态与业务码未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L137` |
| `read` (SELECT) | `xhy_user` | 无条件 | `chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54` |
| `read` (SELECT) | `xhy_member` | 无条件 | `chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54` |
| `read` (SELECT) | `zp_job` | 无条件 | `chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxChamberAuditController#detail(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java#L40-L44`
- `[L1 service]` `com.shy.db.service.impl.ChamberAuditServiceImpl#detail(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L132-L146`

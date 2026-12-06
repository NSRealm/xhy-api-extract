# `GET /mina/wx/declaration/list` — 项目申报列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `3bec5ec1dd4ea735` |
| 声明路径模板 | `/${minaCp.name}/wx/declaration/list` |
| 解析后路径 | `/mina/wx/declaration/list` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.declare.controller.WxProjectDeclarationController#declarationList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L42-L48` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：25） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `title` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `isMember` | `java.lang.Boolean` | 否 | `true` |  |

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
        "countId": {
          "type": [
            "string",
            "null"
          ]
        },
        "current": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "maxLimit": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "optimizeCountSql": {
          "type": "boolean"
        },
        "orders": {
          "type": "array",
          "items": {
            "x-javaType": "com.baomidou.mybatisplus.core.metadata.OrderItem"
          }
        },
        "searchCount": {
          "type": "boolean"
        },
        "size": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "total": {
          "type": "integer",
          "x-javaType": "J"
        },
        "pages": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "haveBranch": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "协会是否启用分支。小程序和 MMS 申报列表据此决定是否展示所属。"
        },
        "allNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "doneNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "submittedNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "已正式提交记录数量，草稿不计入。"
        },
        "draftNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "草稿记录数量。"
        },
        "todoNum": {
          "type": [
            "integer",
            "null"
          ]
        },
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
                "description": "所属分支机构，0 表示总会"
              },
              "manageDeptId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "管理部门：shy_dep.xhy_secretariat_dept.id<p>NULL = 不限部门（有项目申报权限的管理员都能看到）；仅所属为总会（branchId=0）的申报可设置，分支机构申报强制为 NULL；部门在 shy_dep 库、申报在 xhy_declare 库，跨库只存部门 id，不做外键、不做跨库 JOIN。"
              },
              "formId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "title": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "thumbImg": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "配图"
              },
              "declarationSubject": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "申报主体类型  1团体 2个人 3 项目"
              },
              "publishStatus": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "上下线"
              },
              "hideLastExpertName": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否隐藏上轮评审专家的姓名"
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
              "endTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "截止时间"
              },
              "partakePoint": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "参与积分"
              },
              "note": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "备注"
              },
              "contentId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "申报说明，富文本。 zp_article_content表id"
              },
              "contentUrl": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "expertAcceptanceForm": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：微信小程序/会员端项目申报列表只读接口：强制校验登录态并提取用户 ID 后，以 publishStatus=true、isConsole=false 分页查询申报主题并调用商会服务补充分支名称，再结合单位管理员身份展开同单位用户集合，统计 xhy_project_declare_record 中各主题已提交/全量记录数及顶部已申报/草稿卡片数量后返回分页结果。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（参数校验与切面通过后） | 接收 GET /mina/wx/declaration/list 请求参数 shId（必填）、title、page（默认 1）、size（默认 10）、isMember（默认 true）与 HttpServletRequest，固定传入 publishStatus=true、isConsole=false、branchId=null 调用 projectDeclarationService.getList | WxProjectDeclarationController#declarationList, ProjectDeclarationServiceImpl#getList | 进入申报列表服务方法 getList | `xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L42-48` |
| 2 | 无条件（若 request == null 抛出 BizException；若令牌缺失或 authentication == null 抛出 AuthorityExpiredException） | 调用 tokenUtils.getPrincipal(request) 读取请求令牌并从 Redis 获取 Authentication 认证对象及 principal.getUserId() | TokenUtils#getPrincipal | 获取当前登录身份 XhyPrincipal 与 userId，或抛出认证异常中断执行 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L191-192`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-62`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| 3 | 无条件调用两方法（因本接口固定传入 isConsole = false，两者均直接返回 null，不触发 AdminClient 调用） | 调用 resolveListBranchId 与 resolveManageDeptIds 解析分支与部门过滤条件；其中 resolveManageDeptIds 仅在 isConsole == true && principal != null && principal.getIsAdmin() < 2 && (listBranchId == null \|\| listBranchId <= 0) && userId > 0 && deptShId > 0 时调用 Feign 客户端 com.shy.common.client.AdminClient（GET /server/admin/listDeptIdsByUserId），异常或返回 null 时抛 BizException | ProjectDeclarationServiceImpl#resolveListBranchId, ProjectDeclarationServiceImpl#resolveManageDeptIds, com.shy.common.client.AdminClient (/server/admin/listDeptIdsByUserId) | 本接口得到 listBranchId = null、manageDeptIds = null | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L193-196`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L266-274`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L283-313` |
| 4 | 无条件 | 调用 projectDeclarationDao.getList(shId, title, true, isMember, null, null, page, size) 按 shId、title（非空时模糊匹配）、publishStatus=true、isMember 分页查询申报主题列表 | XhyProjectDeclarationDaoImpl#getList | 得到分页对象 projectDeclarationBoPage | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L197`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L36-44` |
| 5 | page != null && shId != null（其中 /server/chamber/getBranchName 仅当 haveBranch == true 时触发） | 调用 fillBranchDisplay(shId, projectDeclarationBoPage)：调用 Feign 客户端 com.shy.common.client.ChamberClient（GET /server/chamber/getById）设置 haveBranch 与商会名；当 haveBranch == true 时再调用 Feign 客户端 com.shy.common.client.ChamberClient（GET /server/chamber/getBranchName）获取分支名称映射，并在 records 非空时回填 branchId 与 branchName | com.shy.common.client.ChamberClient (/server/chamber/getById), com.shy.common.client.ChamberClient (/server/chamber/getBranchName) | 完成分页对象与当前页记录的商会/分支名称展示字段填充 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L198`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L371-395` |
| 6 | declarations.isEmpty() && !isConsole（本接口固定 isConsole = false；/server/user/getByCompanyId 仅在 companyBo != null 时触发） | 当 declarations 为空且 !isConsole 时，调用 getMmsUserIds(shId, userId)（调用 Feign 客户端 com.shy.common.client.UserClient 的 GET /server/user/checkIsCompanyAdmin；若返回 companyBo != null 则再调用 com.shy.common.client.UserClient 的 GET /server/user/getByCompanyId），随后调用 fillMmsDeclarationCardNum 对 xhy_project_declare_record 表执行 countMmsUserCommit 统计 submittedNum、draftNum 与 doneNum 并直接返回（若 isConsole == true 且非空则会走分批查询 getCommitCount 的控制台分支，本接口不进入） | com.shy.common.client.UserClient (/server/user/checkIsCompanyAdmin), com.shy.common.client.UserClient (/server/user/getByCompanyId), xhy_project_declare_record | 若当前页无记录，补充顶部卡片统计后提前返回分页结果 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L199-221`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L246-263`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3079-3089`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L46-49`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L234`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L8-29` |
| 7 | !declarations.isEmpty() && !isConsole（本接口固定 isConsole = false；/server/user/getByCompanyId 仅在 companyBo != null 时触发） | 当 declarations 非空且 !isConsole 时，调用 getAllDecIds 查询全部可见主题 ID，调用 getMmsUserIds(shId, userId)（触发 UserClient /server/user/checkIsCompanyAdmin 及在 companyBo != null 时触发 /server/user/getByCompanyId），查询 xhy_project_declare_record 表的 getSubmittedCount 与 getAllRecordCount 回填各主题的 declareNum、allRecordNum、hasRecord，再调用 fillMmsDeclarationCardNum 统计顶部卡片数（countMmsUserCommit）并设置 todoNum 与 allNum，最后经 ResponseUtil.ok 返回 | xhy_project_declare_record, com.shy.common.client.UserClient (/server/user/checkIsCompanyAdmin), com.shy.common.client.UserClient (/server/user/getByCompanyId), ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON 分页响应，包含申报列表、分支展示名、行内申报计数与顶部卡片计数 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L224-243`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L246-263`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3079-3089`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L197-201`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L53`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L63`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L234`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L32-52`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L77-95`, `xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L47` |

### 5.2 副作用汇总

- **feign** `com.shy.common.client.AdminClient (/server/admin/listDeptIdsByUserId)`：条件触发（仅在 ProjectDeclarationServiceImpl#resolveManageDeptIds 满足 isConsole == true && principal != null && principal.getIsAdmin() < 2 && (listBranchId == null || listBranchId <= 0) && userId != null && userId > 0 && deptShId != null && deptShId > 0 时调用）：远程获取管理员所属部门 ID 列表；本接口固定传入 isConsole = false，运行时不会触发。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L283-301`, `xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L47`）
- **feign** `com.shy.common.client.ChamberClient (/server/chamber/getById)`：条件触发（在 fillBranchDisplay 中当 page != null && shId != null 时触发）：远程调用 xhy-api 获取商会基本信息以判断是否开启分支机构（haveBranch）及商会名称。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L371-376`）
- **feign** `com.shy.common.client.ChamberClient (/server/chamber/getBranchName)`：条件触发（在 fillBranchDisplay 中当 page != null && shId != null 且 chamber != null && Objects.equals(chamber.getHaveBranch(), 1) 即 haveBranch == true 时触发）：远程调用 xhy-api 获取分支机构名称映射表。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L376-382`）
- **feign** `com.shy.common.client.UserClient (/server/user/checkIsCompanyAdmin)`：条件触发（在 !isConsole 分支下，当 declarations.isEmpty() 为真或为非空列表统计用户申报数时调用 getMmsUserIds(shId, userId)）：远程校验当前用户是否为单位管理员；本接口固定 isConsole = false，必定触发。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L202-203`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L226`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3083`）
- **feign** `com.shy.common.client.UserClient (/server/user/getByCompanyId)`：条件触发（在 getMmsUserIds 中当 userClient.checkIsCompanyAdmin(userId) 返回 companyBo != null 时触发）：远程按单位 ID 查询单位成员列表以展开统计用户集合。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3083-3086`）

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或参数类型转换失败 → 由 Spring 参数绑定与 GlobeExceptionHandler 统一拦截，返回 HTTP 200 及业务码 443（缺参）或 445（类型转换/校验失败）。（`xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L44-45`）
- 请求对象为空（request == null）或令牌缺失/Redis 中无对应认证信息（authentication == null） → tokenUtils.getPrincipal(request) 抛出 BizException("系统异常，未获取到请求") 或 AuthorityExpiredException（HTTP 200，由全局异常处理）。（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L58-60`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135`）
- resolveManageDeptIds 中调用 AdminClient 异常或返回 null（仅限 isConsole=true 且满足普通管理员条件时可能到达） → 记录 error 日志并抛出 BizException("获取管理员所属部门失败，请稍后重试")；但本接口控制器固定传入 isConsole = false，不会进入该分支。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L301-312`）
- 当前页申报列表 declarations 为空（declarations.isEmpty() == true） → 仍调用 getMmsUserIds 与 fillMmsDeclarationCardNum 统计已提交与草稿卡片数量（submittedNum、draftNum、doneNum），避免已下线主题上的历史记录计数归零，随后提前返回分页对象。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L199-206`）
- getMmsUserIds 中 userIds 过滤后为空，或 fillBranchDisplay 中 page == null / shId == null / records 为空 → fillMmsDeclarationCardNum 将卡片数置 0 返回；fillBranchDisplay 在 page 或 shId 为空时直接返回，在 records 为空时跳过条目名称回填。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L248-253`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L372-389`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclarationDaoImpl#getList 与 getAllDecIds 调用的 getQueryWrapper(...) 内部筛选条件及对应物理表名未在源码切片或 staticFacts.tablesRead 中展开。
- XhyProjectDeclareRecordMapper.xml 中 getCommitCount、getSubmittedCount、getAllRecordCount 使用了 <foreach>、<if> 等动态 SQL 标签，具体生成 SQL 与 buildMmsUserCommitWrapper 过滤细节未在源码切片中展开。
- 外部 Feign 接口（AdminClient、ChamberClient、UserClient 对应 xhy-api 服务）的内部业务逻辑与超时/降级策略未在切片中展开；另外注意本接口虽声明了 /mina/** 匿名准入切面，但内部调用 tokenUtils.getPrincipal(request) 时若无有效认证信息会抛出 AuthorityExpiredException。
- 全局认证、请求签名校验及慢 SQL 日志切面的具体实现细节未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | L208 if (isConsole) | `projectDeclareRecordMapper.getCommitCount(shId,decIds,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L48` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L8-29` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordMapper.getSubmittedCount(shId,decIds,userIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L53` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L32-52` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordMapper.getAllRecordCount(shId,decIds,userIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L63` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L77-95` |
| `read` (SELECT) | `xhy_project_declare_record` | L202 if (!isConsole) | `this.count(buildMmsUserCommitWrapper(shId,userIds,searchDto))` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L234` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/admin/listDeptIdsByUserId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L301` |
| `xhy-api` | `GET /server/chamber/getById` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L375` |
| `xhy-api` | `GET /server/chamber/getBranchName` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L382` |
| `xhy-api` | `GET /server/user/checkIsCompanyAdmin` | `MATCHED` | L202 if (!isConsole) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3083` |
| `xhy-api` | `GET /server/user/getByCompanyId` | `MATCHED` | L3084 if (companyBo != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3085` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L58 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L59` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("获取管理员所属部门失败，请稍后重试")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L305` |
| `com.shy.common.exception.BizException` | `-` | L309 if (deptIds == null) | `new BizException("获取管理员所属部门失败，请稍后重试")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L311` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/25 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.WxProjectDeclarationController#declarationList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,javax.servlet.http.HttpServletRequest)` → `xhy-declare-service/src/main/java/com/declare/controller/WxProjectDeclarationController.java#L42-L48`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getList(java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Integer,java.lang.Integer,boolean,java.lang.Boolean,java.lang.Integer,javax.servlet.http.HttpServletRequest)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L188-L243`
- `[L2 component]` `com.shy.common.util.TokenUtils#getPrincipal(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#resolveListBranchId(boolean,java.lang.Integer,javax.servlet.http.HttpServletRequest)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L265-L275`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#resolveManageDeptIds(boolean,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L277-L314`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getList(java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Boolean,java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L36-L44`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillBranchDisplay(java.lang.Integer,com.declare.entity.common.XhyPage)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L371-L395`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillMmsDeclarationCardNum(com.declare.entity.common.XhyPage,java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L245-L263`（条件：`L202 if (!isConsole)`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getMmsUserIds(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3079-L3089`（条件：`L202 if (!isConsole)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getAllDecIds(java.lang.Integer,java.lang.Boolean,java.lang.Boolean,java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L197-L201`（条件：`L208 if (isConsole)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getCommitCount(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L46-L49`（条件：`L208 if (isConsole)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getAllDecIds(java.lang.Integer,java.lang.Boolean,java.lang.Boolean,java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L197-L201`（条件：`L208 if (isConsole)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getAllDecIds(java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Boolean)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L203-L206`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getSubmittedCount(java.lang.Integer,java.util.List,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L51-L54`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getAllRecordCount(java.lang.Integer,java.util.List,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L61-L64`
- `[L3 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getQueryWrapper(java.lang.Integer,java.lang.Boolean,java.lang.Boolean,java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L237-L266`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#countMmsUserCommit(java.lang.Integer,java.util.List,com.declare.entity.dto.MmsDeclareRecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L231-L235`（条件：`L202 if (!isConsole)`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getAllDecIds(java.lang.Integer,java.lang.String,java.lang.Boolean,java.lang.Boolean,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L208-L216`
- `[L4 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
- `[L4 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#buildMmsUserCommitWrapper(java.lang.Integer,java.util.List,com.declare.entity.dto.MmsDeclareRecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L237-L261`（条件：`L202 if (!isConsole)`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#getQueryWrapper(java.lang.Integer,java.lang.Boolean,java.lang.Boolean,java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L237-L266`

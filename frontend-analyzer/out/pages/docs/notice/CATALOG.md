# 前端页面行为说明目录：`notice`

已渲染 **11** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [notice](notice.md) | `/notice` | 消息通知 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/notice`（菜单分组「消息通知」），挂载共享布局组件 `comp__views__Home`（`src/views |
| [notice__autoSend](notice__autoSend.md) | `/notice/autoSend` | 消息通知 > 自动发送 | `COMPLEX` | `llm` | 7 | 「自动发送」页（/notice/autoSend）位于「消息通知 -> 自动发送」，集中管理协会各类消息事项（会员到期提醒、缴费通知、生日祝 |
| [notice__groupManage](notice__groupManage.md) | `/notice/groupManage` | 消息通知 > 分组管理 | `COMPLEX` | `llm` | 7 | 「分组管理」页（/notice/groupManage）位于「消息通知 -> 分组管理」，用于维护消息收件人分组：左栏是分组列表（新增 /  |
| [notice__msgList](notice__msgList.md) | `/notice/msgList` | 消息通知 > 消息列表 | `COMPLEX` | `llm` | 5 | 「消息列表」页（/notice/msgList）位于「消息通知 -> 消息列表」，是已发送 / 未发送消息的统一台账：顶部按发送机构（仅 h |
| [notice__msgSend](notice__msgSend.md) | `/notice/msgSend` | 消息通知 > 消息发送 | `COMPLEX` | `llm` | 13 | 「消息发送」页（/notice/msgSend）是消息通知的统一发送台，路由表声明 meta.hidden: true，左侧菜单是否出现由  |
| [notice__receiptList](notice__receiptList.md) | `/notice/receiptList` | 消息通知 > 消息回执 | `BRANCHED` | `llm` | 1 | 「消息回执」页（/notice/receiptList）位于「消息通知 -> 消息回执」，是单条回执/表决消息的收件人处理明细表：由消息列表 |
| [notice__sendNotice](notice__sendNotice.md) | `/notice/sendNotice` | 消息通知 > 发送通知 | `SIMPLE_CRUD` | `llm` | 0 | 「发送通知」页（/notice/sendNotice）位于「消息通知 -> 发送通知」，是消息发送体系的纯入口分流页：把 10 个消息类型入 |
| [notice__ShFlow](notice__ShFlow.md) | `/notice/ShFlow` | 消息通知 > 流量使用记录 | `BRANCHED` | `llm` | 2 | 「流量使用记录」页（/notice/ShFlow）位于「消息通知 -> 流量使用记录」，用于查看协会官网资源消耗的按月流量统计与逐条资源访问 |
| [notice__smsRecord](notice__smsRecord.md) | `/notice/smsRecord` | 消息通知 > 短信记录 | `BRANCHED` | `llm` | 1 | 「短信记录」页（/notice/smsRecord）位于「消息通知 -> 短信记录」，是短信发送留痕的双 Tab 查询页：默认「发送记录」T |
| [notice__taskDetail](notice__taskDetail.md) | `/notice/taskDetail` | 消息通知 > 任务详情 | `COMPLEX` | `llm` | 17 | 「任务详情」页（/notice/taskDetail）位于「消息通知 -> 任务详情」，是任务的新建与详情双模态页：无 query.id 时 |
| [notice__taskList](notice__taskList.md) | `/notice/taskList` | 消息通知 > 任务列表 | `COMPLEX` | `llm` | 3 | 「任务列表」页（/notice/taskList）位于「消息通知 -> 任务列表」，是任务（信息收集、议事表决、会费缴纳）的列表与运营入口。 |

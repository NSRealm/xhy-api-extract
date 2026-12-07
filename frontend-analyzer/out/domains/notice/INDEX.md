# 菜单域索引与确定性导航图：`notice`

- 路由总数：**11**（page=10 / layout=1 / redirect=0）
- 跨页跳转边：**16**（已解析目标路由：9）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `notice` | `layout` | `/notice` | 消息通知 | `BRANCHED` | 0 | 1 | 0/0 |
| `notice__ShFlow` | `page` | `/notice/ShFlow` | 消息通知 > 流量使用记录 | `BRANCHED` | 2 | 0 | 0/1 |
| `notice__autoSend` | `page` | `/notice/autoSend` | 消息通知 > 自动发送 | `COMPLEX` | 7 | 1 | 0/1 |
| `notice__groupManage` | `page` | `/notice/groupManage` | 消息通知 > 分组管理 | `BRANCHED` | 5 | 1 | 0/0 |
| `notice__msgList` | `page` | `/notice/msgList` | 消息通知 > 消息列表 | `COMPLEX` | 5 | 1 | 0/5 |
| `notice__msgSend` | `page` | `/notice/msgSend` | 消息通知 > 消息发送 | `COMPLEX` | 9 | 6 | 24/1 |
| `notice__receiptList` | `page` | `/notice/receiptList` | 消息通知 > 消息回执 | `BRANCHED` | 1 | 0 | 1/0 |
| `notice__sendNotice` | `page` | `/notice/sendNotice` | 消息通知 > 发送通知 | `SIMPLE_CRUD` | 0 | 0 | 0/2 |
| `notice__smsRecord` | `page` | `/notice/smsRecord` | 消息通知 > 短信记录 | `BRANCHED` | 1 | 2 | 0/0 |
| `notice__taskDetail` | `page` | `/notice/taskDetail` | 消息通知 > 任务详情 | `COMPLEX` | 17 | 2 | 5/1 |
| `notice__taskList` | `page` | `/notice/taskList` | 消息通知 > 任务列表 | `COMPLEX` | 3 | 1 | 0/5 |

# 前端页面行为说明目录：`info`

已渲染 **4** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [info](info.md) | `/info` | 协会信息 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/info`（菜单分组「协会信息」），挂载共享布局组件 `comp__views__Home`（`src/views/H |
| [info__operateRecord](info__operateRecord.md) | `/info/operateRecord` | 协会信息 > 操作日志 | `SIMPLE_CRUD` | `llm` | 1 | 「操作日志」页（/info/operateRecord）位于「协会信息 -> 操作日志」，用只读表格展示协会后台操作记录（操作内容 / 操作 |
| [info__smsSendCollect](info__smsSendCollect.md) | `/info/smsSendCollect` | 协会信息 > 短信发送统计 | `BRANCHED` | `llm` | 4 | 「短信发送统计」页（/info/smsSendCollect）位于「协会信息 -> 短信发送统计」，用一张只读表格按短信类型展示发送量，并额 |
| [info__visitLog](info__visitLog.md) | `/info/visitLog` | 协会信息 > 访问日志 | `BRANCHED` | `llm` | 2 | 「访问日志」页（/info/visitLog）位于「协会信息 -> 访问日志」，是协会后台登录/访问日志的分页列表页。路由静态声明 meta |

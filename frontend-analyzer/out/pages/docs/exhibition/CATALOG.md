# 前端页面行为说明目录：`exhibition`

已渲染 **6** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [exhibition](exhibition.md) | `/exhibition` | 展会管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/exhibition`（菜单分组「展会管理」），挂载共享布局组件 `comp__views__Home`（`src/v |
| [exhibition__exhibitionCompany](exhibition__exhibitionCompany.md) | `/exhibition/exhibitionCompany` | 展会管理 > 企业展示 | `BRANCHED` | `llm` | 5 | 「企业展示」页（/exhibition/exhibitionCompany）位于「展会管理 -> 企业展示」，从上游展会列表带 query. |
| [exhibition__exhibitionEdit](exhibition__exhibitionEdit.md) | `/exhibition/exhibitionEdit` | 展会管理 > 展会编辑 | `COMPLEX` | `llm` | 7 | 「展会编辑」页（/exhibition/exhibitionEdit）位于「展会管理 -> 展会编辑」，同一个页面承担展会新增与编辑：带 q |
| [exhibition__exhibitionList](exhibition__exhibitionList.md) | `/exhibition/exhibitionList` | 展会管理 > 展会列表 | `COMPLEX` | `llm` | 2 | 「展会列表」页（/exhibition/exhibitionList）位于「展会管理 -> 展会列表」，以分页表格展示本协会展会（配图、名称 |
| [exhibition__exhibitionProduct](exhibition__exhibitionProduct.md) | `/exhibition/exhibitionProduct` | 展会管理 > 展会产品 | `COMPLEX` | `llm` | 6 | 「展会产品」页（/exhibition/exhibitionProduct）位于「展会管理 -> 展会产品」，按展会维度维护已加入展会的参展 |
| [exhibition__exhibitionSignList](exhibition__exhibitionSignList.md) | `/exhibition/exhibitionSignList` | 展会管理 > 参展列表 | `BRANCHED` | `llm` | 4 | 「参展列表」页（/exhibition/exhibitionSignList）位于「展会管理 -> 参展列表」，以分页表格展示指定展会的报名 |

# 前端页面行为说明目录：`pc`

已渲染 **7** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [pc](pc.md) | `/pc` | 平台官网 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/pc`（菜单分组「平台官网」），挂载共享布局组件 `comp__views__Home`（`src/views/Hom |
| [pc__articleCategories](pc__articleCategories.md) | `/pc/articleCategories` | 平台官网 > 文章栏目 | `COMPLEX` | `llm` | 7 | 「文章栏目」页（/pc/articleCategories）位于「平台官网 -> 文章栏目」，用 el-tree 懒加载树管理官网的全部栏目 |
| [pc__ColumnEdit](pc__ColumnEdit.md) | `/pc/ColumnEdit` | 平台官网 > 编辑栏目 | `BRANCHED` | `llm` | 5 | 「编辑栏目」页（/pc/ColumnEdit）位于「平台官网 -> 编辑栏目」，是某个一级栏目下「二级栏目」的配置与管理页：列表、新增、修改 |
| [pc__ExpandEdit](pc__ExpandEdit.md) | `/pc/ExpandEdit` | 平台官网 > 编辑栏目文章 | `BRANCHED` | `llm` | 3 | 「编辑栏目文章」页（/pc/ExpandEdit）位于「平台官网 -> 编辑栏目文章」，用于编辑某个「单篇文章」类型栏目下的唯一一篇文章：左 |
| [pc__homeSet](pc__homeSet.md) | `/pc/homeSet` | 平台官网 > 网页配置 | `COMPLEX` | `llm` | 20 | 「网页配置」页（/pc/homeSet）位于左侧菜单「平台官网 → 网页配置」，是协会 PC 官网的可视化配置壳：先按站点分 Tab，每个站 |
| [pc__moduleList](pc__moduleList.md) | `/pc/moduleList` | 平台官网 > 功能模块 | `BRANCHED` | `llm` | 3 | 「功能模块」页（/pc/moduleList）位于左侧「平台官网 -> 功能模块」，用表格列出本协会官网一级模块（单篇文章 / 文章列表 / |
| [pc__navBarList](pc__navBarList.md) | `/pc/navBarList` | 平台官网 > 导航栏管理 | `COMPLEX` | `llm` | 6 | 「导航栏管理」页（/pc/navBarList?siteId=）位于「平台官网」域，入口组件 zhNavBarList 先从 $route. |

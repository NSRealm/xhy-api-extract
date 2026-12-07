# 菜单域索引与确定性导航图：`pc`

- 路由总数：**7**（page=6 / layout=1 / redirect=0）
- 跨页跳转边：**13**（已解析目标路由：11）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `pc` | `layout` | `/pc` | 平台官网 | `BRANCHED` | 0 | 1 | 0/0 |
| `pc__ColumnEdit` | `page` | `/pc/ColumnEdit` | 平台官网 > 编辑栏目 | `BRANCHED` | 5 | 1 | 2/2 |
| `pc__ExpandEdit` | `page` | `/pc/ExpandEdit` | 平台官网 > 编辑栏目文章 | `BRANCHED` | 1 | 5 | 1/1 |
| `pc__articleCategories` | `page` | `/pc/articleCategories` | 平台官网 > 文章栏目 | `BRANCHED` | 5 | 1 | 1/2 |
| `pc__homeSet` | `page` | `/pc/homeSet` | 平台官网 > 网页配置 | `COMPLEX` | 18 | 4 | 1/2 |
| `pc__moduleList` | `page` | `/pc/moduleList` | 平台官网 > 功能模块 | `BRANCHED` | 1 | 0 | 0/2 |
| `pc__navBarList` | `page` | `/pc/navBarList` | 平台官网 > 导航栏管理 | `COMPLEX` | 4 | 1 | 1/4 |

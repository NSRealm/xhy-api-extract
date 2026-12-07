# 菜单域索引与确定性导航图：`form`

- 路由总数：**5**（page=4 / layout=1 / redirect=0）
- 跨页跳转边：**1**（已解析目标路由：0）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `form` | `layout` | `/form` | - | `BRANCHED` | 0 | 1 | 0/0 |
| `form__fieldIntegration` | `page` | `/form/fieldIntegration` | 字段管理 | `COMPLEX` | 10 | 7 | 10/1 |
| `form__fieldLayoutSort` | `page` | `/form/fieldLayoutSort` | 字段排版 | `BRANCHED` | 1 | 1 | 0/0 |
| `form__setFormField` | `page` | `/form/setFormField` | 表单字段设置 | `BRANCHED` | 4 | 2 | 1/0 |
| `form__subFormList` | `page` | `/form/subFormList` | 子表单设置 | `BRANCHED` | 0 | 1 | 0/0 |

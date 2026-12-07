# 菜单域索引与确定性导航图：`exhibition`

- 路由总数：**6**（page=5 / layout=1 / redirect=0）
- 跨页跳转边：**11**（已解析目标路由：11）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `exhibition` | `layout` | `/exhibition` | 展会管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `exhibition__exhibitionCompany` | `page` | `/exhibition/exhibitionCompany` | 展会管理 > 企业展示 | `BRANCHED` | 5 | 0 | 1/2 |
| `exhibition__exhibitionEdit` | `page` | `/exhibition/exhibitionEdit` | 展会管理 > 展会编辑 | `BRANCHED` | 5 | 2 | 1/2 |
| `exhibition__exhibitionList` | `page` | `/exhibition/exhibitionList` | 展会管理 > 展会列表 | `COMPLEX` | 2 | 0 | 0/5 |
| `exhibition__exhibitionProduct` | `page` | `/exhibition/exhibitionProduct` | 展会管理 > 展会产品 | `COMPLEX` | 6 | 1 | 1/1 |
| `exhibition__exhibitionSignList` | `page` | `/exhibition/exhibitionSignList` | 展会管理 > 参展列表 | `BRANCHED` | 4 | 2 | 1/1 |

# 菜单域索引与确定性导航图：`set`

- 路由总数：**20**（page=18 / layout=1 / redirect=1）
- 跨页跳转边：**20**（已解析目标路由：11）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `set` | `layout` | `/set` | 设置管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `set__AdminChange` | `page` | `/set/AdminChange` | 设置管理 > 账号编辑 | `BRANCHED` | 4 | 0 | 0/1 |
| `set__Auth` | `page` | `/set/Auth` | 设置管理 > 一键授权 | `COMPLEX` | 7 | 0 | 2/3 |
| `set__CocSet` | `page` | `/set/CocSet` | 设置管理 > 基础设置 | `COMPLEX` | 85 | 9 | 1/4 |
| `set__adminList` | `page` | `/set/adminList` | 设置管理 > 管理账号 | `COMPLEX` | 9 | 1 | 0/1 |
| `set__adminRole` | `page` | `/set/adminRole` | 设置管理 > 管理角色 | `BRANCHED` | 4 | 0 | 0/0 |
| `set__branchLabel` | `page` | `/set/branchLabel` | 设置管理 > 分支机构分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `set__branchSet` | `page` | `/set/branchSet` | 设置管理 > 分支机构 | `COMPLEX` | 10 | 1 | 0/1 |
| `set__fieldPool` | `page` | `/set/fieldPool` | 设置管理 > 字段池 | `BRANCHED` | 1 | 1 | 0/0 |
| `set__gzhSet` | `page` | `/set/gzhSet` | 设置管理 > 公众号菜单设置 | `COMPLEX` | 8 | 0 | 1/1 |
| `set__homeIcon` | `page` | `/set/homeIcon` | 设置管理 > 首页工具栏 | `COMPLEX` | 41 | 5 | 2/3 |
| `set__imgList` | `page` | `/set/imgList` | 设置管理 > 常用图片 | `BRANCHED` | 4 | 1 | 0/0 |
| `set__manageRole` | `page` | `/set/manageRole` | 设置管理 > 管理角色 | `BRANCHED` | 5 | 0 | 1/0 |
| `set__minaBox` | `page` | `/set/minaBox` | 设置管理 > 盒子配置 | `BRANCHED` | 5 | 0 | 1/2 |
| `set__minaBoxCategory` | `page` | `/set/minaBoxCategory` | 设置管理 > 盒子小程序类型 | `BRANCHED` | 2 | 0 | 1/1 |
| `set__minaStyle` | `redirect` | `/set/minaStyle` | 设置管理 > 界面设置 | `TRIVIAL` | 0 | 0 | 0/1 |
| `set__mpFans` | `page` | `/set/mpFans` | 设置管理 > 公众号粉丝列表 | `BRANCHED` | 1 | 1 | 1/1 |
| `set__mpNew` | `page` | `/set/mpNew` | 设置管理 > 公众号文章搬运 | `BRANCHED` | 5 | 0 | 1/1 |
| `set__setupChecklist` | `page` | `/set/setupChecklist` | 设置管理 > 搭建清单 | `COMPLEX` | 2 | 0 | 0/0 |
| `set__tagManagement` | `page` | `/set/tagManagement` | 设置管理 > 标签管理 | `BRANCHED` | 4 | 0 | 1/0 |

# 前端页面行为说明目录：`set`

已渲染 **20** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [set](set.md) | `/set` | 设置管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/set`（菜单分组「设置管理」），挂载共享布局组件 `comp__views__Home`（`src/views/Ho |
| [set__AdminChange](set__AdminChange.md) | `/set/AdminChange` | 设置管理 > 账号编辑 | `BRANCHED` | `llm` | 4 | 「账号编辑」页（/set/AdminChange?id=管理员ID）位于「设置管理」域，是协会后台管理员的单账号表单页：不带 id 时是新增 |
| [set__adminList](set__adminList.md) | `/set/adminList` | 设置管理 > 管理账号 | `COMPLEX` | `llm` | 9 | 「管理账号」页（/set/adminList）位于「设置管理 -> 管理账号」，用于查询协会全部管理账号，并为每个账号配置管理身份（分会所属 |
| [set__adminRole](set__adminRole.md) | `/set/adminRole` | 设置管理 > 管理角色 | `BRANCHED` | `llm` | 4 | 「管理角色」页（/set/adminRole）位于「设置管理 -> 管理角色」，把角色-资源授权关系渲染成一张矩阵表：行为资源模块（/adm |
| [set__Auth](set__Auth.md) | `/set/Auth` | 设置管理 > 一键授权 | `COMPLEX` | `llm` | 7 | 「一键授权」页（/set/Auth，左侧菜单「设置管理 -> 一键授权」，组件 src/views/set/auth.vue）是协会后台的微 |
| [set__branchLabel](set__branchLabel.md) | `/set/branchLabel` | 设置管理 > 分支机构分类 | `BRANCHED` | `llm` | 0 | 「分支机构分类」页（/set/branchLabel）位于「设置管理 -> 分支机构分类」，是只做装配的壳容器：模板仅一行 <Tag :ty |
| [set__branchSet](set__branchSet.md) | `/set/branchSet` | 设置管理 > 分支机构 | `COMPLEX` | `llm` | 12 | 「分支机构」页（/set/branchSet）位于「设置管理 -> 分支机构」，用于维护协会的分支机构（专委会 / 服务中心 / 分会）主数 |
| [set__CocSet](set__CocSet.md) | `/set/CocSet` | 设置管理 > 基础设置 | `COMPLEX` | `llm` | 76 | 「基础设置」页（/set/CocSet，路由名 CocSet）位于「设置管理 -> 基础设置」，是一个用 el-tabs 聚合 10 个设置 |
| [set__fieldPool](set__fieldPool.md) | `/set/fieldPool` | 设置管理 > 字段池 | `BRANCHED` | `llm` | 1 | 「字段池」页面位于「设置管理 → 字段池」（路由 `/set/fieldPool`），用于维护当前协会的会员字段池、单位字段池与用户字段池三 |
| [set__gzhSet](set__gzhSet.md) | `/set/gzhSet` | 设置管理 > 公众号菜单设置 | `COMPLEX` | `llm` | 10 | 「公众号菜单设置」页（/set/gzhSet）用于配置某个已授权公众号的自定义菜单：左侧是微信公众平台风格的手机预览，右侧是被选中菜单的编辑 |
| [set__homeIcon](set__homeIcon.md) | `/set/homeIcon` | 设置管理 > 首页工具栏 | `COMPLEX` | `llm` | 41 | 「首页工具栏」页（/set/homeIcon，routeName=homeIcon）位于左侧导航「设置管理 -> 首页工具栏」，用于按「位置 |
| [set__imgList](set__imgList.md) | `/set/imgList` | 设置管理 > 常用图片 | `BRANCHED` | `llm` | 4 | 「常用图片」页（/set/imgList）位于「设置管理 -> 常用图片」，是协会素材库中图片备注与「常用图片」标记的维护页。左侧菜单显隐由 |
| [set__manageRole](set__manageRole.md) | `/set/manageRole` | 设置管理 > 管理角色 | `BRANCHED` | `llm` | 5 | 「管理角色」页（/set/manageRole）位于「设置管理 -> 管理角色」，维护协会后台的管理角色及其菜单权限、操作权限。左侧菜单显隐 |
| [set__minaBox](set__minaBox.md) | `/set/minaBox` | 设置管理 > 盒子配置 | `COMPLEX` | `llm` | 7 | 「盒子配置」页（/set/minaBox）是首页工具栏「小程序盒子」入口（typeName='minaBox'，按 query.id 归属到 |
| [set__minaBoxCategory](set__minaBoxCategory.md) | `/set/minaBoxCategory` | 设置管理 > 盒子小程序类型 | `BRANCHED` | `llm` | 4 | 「盒子小程序类型」页（/set/minaBoxCategory）位于「设置管理 -> 盒子小程序类型」，是盒子小程序首页图标分类的维护页：顶 |
| [set__minaStyle](set__minaStyle.md) | `/set/minaStyle` | 设置管理 > 界面设置 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/set/minaStyle`（所属域 `set`），访问后由 Vue Router 自动重定向至 `() => ({pat |
| [set__mpFans](set__mpFans.md) | `/set/mpFans` | 设置管理 > 公众号粉丝列表 | `BRANCHED` | `llm` | 1 | 「公众号粉丝列表」页（/set/mpFans）位于「设置管理 -> 公众号粉丝列表」，用于查看指定公众号的关注粉丝：顶部展示「当前公众号：{ |
| [set__mpNew](set__mpNew.md) | `/set/mpNew` | 设置管理 > 公众号文章搬运 | `BRANCHED` | `llm` | 5 | 「公众号文章搬运」页（/set/mpNew）位于「设置管理 -> 公众号文章搬运」，用于把公众号已发布的图文素材批量搬运为协会官网「新闻动态 |
| [set__setupChecklist](set__setupChecklist.md) | `/set/setupChecklist` | 设置管理 > 搭建清单 | `COMPLEX` | `llm` | 2 | 「搭建清单」页（/set/setupChecklist）位于「设置管理 -> 搭建清单」，是新协会官网/小程序搭建材料的分步采集表单，共 5 |
| [set__tagManagement](set__tagManagement.md) | `/set/tagManagement` | 设置管理 > 标签管理 | `COMPLEX` | `llm` | 8 | 「标签管理」页（/set/tagManagement）位于「设置管理 -> 标签管理」，按「标签分类 → 标签」两级维护协会自定义标签：分类 |

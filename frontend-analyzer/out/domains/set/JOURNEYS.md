# 跨页核心业务旅程：系统设置（`set`）

> 所属布局路由：[set](../../pages/docs/set/set.md)（`/set`，菜单分组「设置管理」，挂载 `comp__views__Home`）。本域共 20 条路由（含 1 条布局、1 条重定向、18 个业务页）、20 条跨页/外链边，覆盖协会基础装修与小程序工具栏、微信/公众号/企微一键授权、管理账号角色权限及超管专属字段池。

## 全域跨页导航总览

```mermaid
flowchart LR
  minaStyle["界面设置重定向 (/set/minaStyle)"]
  cocSet["基础设置 (/set/CocSet)"]
  dashHome["首页工作台 (/dashboard/home)"]
  homeIcon["首页工具栏 (/set/homeIcon)"]
  minaBox["盒子配置 (/set/minaBox)"]
  minaBoxCat["盒子小程序类型 (/set/minaBoxCategory)"]
  album["协会相册 (/new/ChamberAlbum)"]
  auth["一键授权 (/set/Auth)"]
  gzhSet["公众号菜单设置 (/set/gzhSet)"]
  mpNew["公众号文章搬运 (/set/mpNew)"]
  mpFans["公众号粉丝列表 (/set/mpFans)"]
  adminList["管理账号 (/set/adminList)"]
  manageRole["管理角色 (/set/manageRole)"]
  branchSet["分支机构 (/set/branchSet)"]
  branchLabel["分支机构分类 (/set/branchLabel)"]
  adminChg["账号编辑 (/set/AdminChange)"]
  legacyAdmin["未注册遗留路径 (/set/Admin)"]

  minaStyle -->|"route_redirect (tab=minaStyle)"| cocSet
  cocSet -->|"goDashboardQr"| dashHome
  cocSet -->|"goHomeIcon / goCustomModuleSet (type)"| homeIcon
  homeIcon -->|"goMinaBoxList (id)"| minaBox
  homeIcon -->|"getAlbumImgList"| album
  minaBox -->|"goBoxType"| minaBoxCat
  auth -->|"goMenuSet (id, name)"| gzhSet
  auth -->|"goMoveMp (id, name)"| mpNew
  auth -.->|"goFansList 已注释死入口 (id, name)"| mpFans
  adminList -->|"manageRole"| manageRole
  branchSet -->|"morePage"| branchLabel
  adminChg -.->|"returnParentPage (adminId)"| legacyAdmin
```

## 旅程一：基础设置、界面装修与小程序工具栏/盒子多级配置

- **主链路**：[set__minaStyle](../../pages/docs/set/set__minaStyle.md)（`/set/minaStyle`）→ [set__CocSet](../../pages/docs/set/set__CocSet.md)（`/set/CocSet`）→ [set__homeIcon](../../pages/docs/set/set__homeIcon.md)（`/set/homeIcon`）→ [set__minaBox](../../pages/docs/set/set__minaBox.md)（`/set/minaBox`）→ [set__minaBoxCategory](../../pages/docs/set/set__minaBoxCategory.md)（`/set/minaBoxCategory`）
- **入口与参数传递**：
  - 纯重定向路由 [set__minaStyle](../../pages/docs/set/set__minaStyle.md) 访问后自动 `route_redirect` 至 `/set/CocSet?tab=minaStyle`，定位 10 Tab 壳页 [set__CocSet](../../pages/docs/set/set__CocSet.md) 的「界面设置」页签（该页支持 `?tab=页签名` 深链）。
  - [set__CocSet](../../pages/docs/set/set__CocSet.md) 从界面/小程序设置页签经 `goHomeIcon`（无 query）或 `goCustomModuleSet`（`query: { type }`）跳转 [set__homeIcon](../../pages/docs/set/set__homeIcon.md)，另经 `goDashboardQr` 跨域跳转 [constant__dashboard__home](../../pages/docs/constant/constant__dashboard__home.md)，印章管理页签 `handleAuthSubmit` 经 `window_open(authUrl)` 跳转第三方签章授权。
  - [set__homeIcon](../../pages/docs/set/set__homeIcon.md) 中针对小程序盒子入口经 `goMinaBoxList` 携 `query: { id }` 进入 [set__minaBox](../../pages/docs/set/set__minaBox.md)，再经 `goBoxType` 无 query 进入 [set__minaBoxCategory](../../pages/docs/set/set__minaBoxCategory.md)（两级均由 `returnBack` 走 `go(-1)` 返回）；关联相册时经 `getAlbumImgList` 跨域跳转 [new__ChamberAlbum](../../pages/docs/new/new__ChamberAlbum.md)。
- **核心共享组件与接口**：
  - [set__CocSet](../../pages/docs/set/set__CocSet.md)（76 APIs）：复用 `comp__components__wEditor__wEditor`、`comp__components__cropperPic__cropperPic`、`comp__components__135Editor`、`comp__components__xhyForm__setListField`、`comp__components__table__CustomTableColumn`、`comp__views__set__minaStyle__preview__PhoneFrame`，核心配置接口 `GET /admin/chamber/detail`、`GET /admin/chamber/contact/detail`、`GET /admin/chamber/get_wxacode`、`GET /admin/chamber/createNewWxacode`、`GET /admin/chamberConfig/globalConfig`、`GET /admin/chamberConfig/formConfig`、`GET /admin/chamberConfig/minaStyleConfig`、`GET /admin/cert/certList`。
  - [set__homeIcon](../../pages/docs/set/set__homeIcon.md)（41 APIs）：复用 `comp__components__column__DraggedSvg`、`comp__components__util__homeIconFont`、`comp__components__util__IconSelector`、`comp__components__cropperPic__cropperPic`、`comp__components__135Editor`，关联栏目/相册/证书/企业展示等数据源（`GET /admin/album/all`、`GET /admin/album/list`、`GET /admin/cert/certList`、`GET /admin/certAudit/list`、`GET /admin/classification/getList`、`GET /admin/companyShow/list`）。
  - [set__minaBox](../../pages/docs/set/set__minaBox.md) 与 [set__minaBoxCategory](../../pages/docs/set/set__minaBoxCategory.md)：覆盖 `GET /admin/homeIcon/box/list`、`POST /admin/homeIcon/box/create`、`POST /admin/homeIcon/box/update`、`POST /admin/homeIcon/box/delete`、`POST /admin/homeIcon/box/move`、`POST /admin/homeIcon/box/online` 及 `GET /admin/homeIcon/boxCategory/list`、`POST /admin/homeIcon/boxCategory/create`、`POST /admin/homeIcon/boxCategory/update`。

## 旅程二：微信生态一键授权与公众号菜单、文章搬运、粉丝联动

- **主链路**：[set__Auth](../../pages/docs/set/set__Auth.md)（`/set/Auth`）→ [set__gzhSet](../../pages/docs/set/set__gzhSet.md)（`/set/gzhSet`）/ [set__mpNew](../../pages/docs/set/set__mpNew.md)（`/set/mpNew`）/ [set__mpFans](../../pages/docs/set/set__mpFans.md)（`/set/mpFans`，入口已注释）
- **入口与参数传递**：
  - [set__Auth](../../pages/docs/set/set__Auth.md) 首屏同步拉取小程序/公众号授权状态与企业微信客户联系配置；对已授权公众号行（`scope.row.authorized`），`goMenuSet` 携 `query: { id, name }`（appId 与昵称）进入 [set__gzhSet](../../pages/docs/set/set__gzhSet.md)，`goMoveMp` 携 `query: { id, name }` 进入 [set__mpNew](../../pages/docs/set/set__mpNew.md)。
  - `goFansList` 携 `query: { id, name }` 指向 [set__mpFans](../../pages/docs/set/set__mpFans.md)，但对应模板按钮已在 `auth.vue` 第 50 行注释，当前属无 UI 绑定的死方法；三张子页均以 `returnParentPage` 走 `go(-1)` 返回。
- **核心共享组件与接口**：
  - [set__Auth](../../pages/docs/set/set__Auth.md)：`GET /admin/api/auth/goto_auth_url`、`GET /admin/api/getAuthorizerInfo`、`GET /admin/api/getMpInfo`、`GET /admin/wechatWork/getWechatWork`、`GET /admin/wechatWork/getTempAuthCodeUrl`、`GET /admin/wechatWork/syncExternalUsers`、`POST /admin/wechatWork/updateContactSecret`。
  - [set__gzhSet](../../pages/docs/set/set__gzhSet.md)：`GET /admin/infoApp/wechatNews/getMenu`、`GET /admin/api/getMiniApp`、`POST /admin/api/bindingMiniApp`、`POST /admin/infoApp/wechatNews/saveMenu`、`GET /admin/infoApp/wxMaterial/getMaterials`、`GET /admin/infoApp/wxMaterial/getNewsByMediaId`、`GET /admin/infoApp/wxMaterial/getPublishList`、`POST /admin/infoApp/wxMaterial/syncPublishList`。
  - [set__mpNew](../../pages/docs/set/set__mpNew.md) 与 [set__mpFans](../../pages/docs/set/set__mpFans.md)：文章搬运调用 `GET /admin/infoApp/category/categoryList`、`GET /admin/infoApp/wxMaterial/getMaterials`、`POST /admin/infoApp/wxMaterial/syncMaterials`、`POST /admin/infoApp/wechatNews/batchGetArticle`、`POST /admin/infoApp/wxMaterial/publishDraft`；粉丝列表挂载 `comp__components__tmpMsg__tmpMsg` 并调用 `GET /admin/api/fansList`。

## 旅程三：管理员账号、角色权限体系与组织/字段池治理

- **主链路**：[set__adminList](../../pages/docs/set/set__adminList.md)（`/set/adminList`）→ [set__manageRole](../../pages/docs/set/set__manageRole.md)（`/set/manageRole`）；[set__branchSet](../../pages/docs/set/set__branchSet.md)（`/set/branchSet`）→ [set__branchLabel](../../pages/docs/set/set__branchLabel.md)（`/set/branchLabel`）；配套独立治理页：[set__adminRole](../../pages/docs/set/set__adminRole.md)、[set__AdminChange](../../pages/docs/set/set__AdminChange.md)、[set__fieldPool](../../pages/docs/set/set__fieldPool.md)（`adminPerm: 3`）
- **入口与参数传递**：
  - [set__adminList](../../pages/docs/set/set__adminList.md) 维护管理员身份、区域与四类业务通知开关，经 `manageRole` 无 query 跳转 [set__manageRole](../../pages/docs/set/set__manageRole.md) 配置菜单/操作权限树；导出任务并发数与角色管理按钮显隐受 Vuex `adminInfo.isAdmin`（超管/技术支持 `>= 3`）约束。
  - [set__branchSet](../../pages/docs/set/set__branchSet.md) 通过「分支机构设置 -> 分类设置」（`morePage`）跳转壳页 [set__branchLabel](../../pages/docs/set/set__branchLabel.md)。
  - 遗留页 [set__AdminChange](../../pages/docs/set/set__AdminChange.md) 按 `?id=` 区分新增/编辑管理员，但提交成功后 `returnParentPage` 跳转未注册路径 `/set/Admin?adminId=`。
  - 超管专属页 [set__fieldPool](../../pages/docs/set/set__fieldPool.md)（`/set/fieldPool`）维护会员/单位/用户三套字段池，不受后端 `res.path` 裁剪，而是受 `meta.adminPerm: 3` 强守卫保护。
  - 其余独立基础运维页：[set__setupChecklist](../../pages/docs/set/set__setupChecklist.md)（5 步搭建清单，`GET /admin/setupChecklist/detail`、`POST /admin/setupChecklist/submit`）、[set__tagManagement](../../pages/docs/set/set__tagManagement.md)（二级标签管理，`/admin/tag/*`）、[set__imgList](../../pages/docs/set/set__imgList.md)（常用图片，`comp__components__xhyTable__xhyTable`，`/admin/CosInfo/*`）。
- **核心共享组件与接口**：
  - **账号与角色**：[set__adminList](../../pages/docs/set/set__adminList.md)（`comp__components__roleMenuConfig__roleMenuConfig`、`GET /admin/chamber_admin/adminList`、`GET /admin/adminRole/listAdminRoles`、`GET /admin/chamber_branch/settleList`、`GET /admin/region/regionList`、`GET /admin/user/findMemberUsers`、`POST /admin/chamber_admin/updateAdmin`、`POST /admin/chamberConfig/updateGlobalConfig`）；[set__manageRole](../../pages/docs/set/set__manageRole.md)（`GET /admin/adminRole/allRoutes`、`GET /admin/adminRole/listRoleWithRoutes`、`POST /admin/adminRole/addAdminRole`、`POST /admin/adminRole/updateAdminRole`、`POST /admin/adminRole/removeAdminRole`）；[set__adminRole](../../pages/docs/set/set__adminRole.md)（`/admin/roleResource/*` 矩阵授权）；[set__AdminChange](../../pages/docs/set/set__AdminChange.md)（`GET /admin/chamber_admin/{*}/detail`、`GET /admin/roleResource/roleList`、`POST /admin/chamber_admin/add`、`POST /admin/chamber_admin/update`）。
  - **分支机构与字段池**：[set__branchSet](../../pages/docs/set/set__branchSet.md)（`comp__components__column__DraggedSvg`、`GET /admin/chamber_branch/listWithOutSettledChamber`、`POST /admin/chamber_branch/add`、`POST /admin/chamber_branch/update`、`POST /admin/chamber_branch/delete`、`GET /admin/classification/getList`、`GET /admin/region/regionList`）；[set__branchLabel](../../pages/docs/set/set__branchLabel.md)（薄壳委托 `comp__components__tagComponents__Tag`）；[set__fieldPool](../../pages/docs/set/set__fieldPool.md)（`GET /admin/chamberConfig/formConfig` + `comp__components__xhyForm__xhyForm`）。

## 跨域跳转与权限/守卫要点

| 类别 | 源页面 / 路由 | 目标 / 规则 | 参数与触发方法 | 权限/守卫与陷阱说明 |
| :--- | :--- | :--- | :--- | :--- |
| 跨域跳转 | [set__CocSet](../../pages/docs/set/set__CocSet.md) | [constant__dashboard__home](../../pages/docs/constant/constant__dashboard__home.md)（`constant` 域） | `goDashboardQr`，无 query | 界面设置联动首页小程序码展示 |
| 跨域跳转 | [set__homeIcon](../../pages/docs/set/set__homeIcon.md) | [new__ChamberAlbum](../../pages/docs/new/new__ChamberAlbum.md)（`new` 域） | `getAlbumImgList`，无 query | 工具栏项关联协会相册管理 |
| 强守卫 `adminPerm` | [set__fieldPool](../../pages/docs/set/set__fieldPool.md)（`/set/fieldPool`） | **`meta.adminPerm: 3`** | 登录态 + `beforeEach` 管理员级别校验 | **区别于普通 `res.path` 菜单裁剪**：本路由不受后端菜单路径动态隐藏，但非超级管理员 URL 直达时会被 `beforeEach` 强制重定向至 `/dashboard/home` |
| 遗留死链陷阱 | [set__AdminChange](../../pages/docs/set/set__AdminChange.md) | `/set/Admin?adminId=`（`toPageId: null`） | `returnParentPage`（`push`） | 提交成功后跳转历史遗留路径 `/set/Admin`，该路径在当前路由表**未注册**，易触发空页/404 陷阱 |
| 死入口 & 静态隐藏 | [set__Auth](../../pages/docs/set/set__Auth.md) → [set__mpFans](../../pages/docs/set/set__mpFans.md) 及 8 个 `staticHidden: true` 路由 | `goFansList` 已注释；`res.path` 动态重算 `meta.hidden` | `AdminChange`、`gzhSet`、`imgList`、`minaBox`、`minaBoxCategory`、`minaStyle`、`mpFans`、`mpNew` | 除 `set__fieldPool` 外，其余 19 条路由均为 `adminPerm: null`、`isWhiteList: false`，`permission.js` 用后端 `res.path` 覆盖静态 `hidden` 且仅控制左侧菜单展示，不阻断已登录管理员 URL 直达 |

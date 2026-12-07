# 菜单域索引与确定性导航图：`new`

- 路由总数：**50**（page=49 / layout=1 / redirect=0）
- 跨页跳转边：**88**（已解析目标路由：71）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `new` | `layout` | `/new` | 信息发布 | `BRANCHED` | 0 | 1 | 0/1 |
| `new__ChamberAlbum` | `page` | `/new/ChamberAlbum` | 信息发布 > 相册视频 | `COMPLEX` | 7 | 2 | 2/5 |
| `new__ChamberAlbumEdit` | `page` | `/new/ChamberAlbumEdit` | 信息发布 > 编辑相册视频 | `COMPLEX` | 13 | 1 | 0/2 |
| `new__ChamberAlbumTag` | `page` | `/new/ChamberAlbumTag` | 信息发布 > 相册视频分类 | `BRANCHED` | 0 | 1 | 0/0 |
| `new__ChamberGuide` | `page` | `/new/ChamberGuide` | 信息发布 > 社团介绍 | `BRANCHED` | 5 | 1 | 2/2 |
| `new__ChamberGuideModify` | `page` | `/new/ChamberGuideModify` | 信息发布 > 编辑社团介绍 | `BRANCHED` | 3 | 4 | 2/1 |
| `new__HomeSlide` | `page` | `/new/HomeSlide` | 信息发布 > 首页轮播 | `COMPLEX` | 6 | 1 | 1/2 |
| `new__HomeSlideEdit` | `page` | `/new/HomeSlideEdit` | 信息发布 > 编辑首页轮播 | `COMPLEX` | 11 | 1 | 2/2 |
| `new__MemberGuide` | `page` | `/new/MemberGuide` | 信息发布 > 会员风采 | `COMPLEX` | 9 | 1 | 1/2 |
| `new__MemberGuideAdd` | `page` | `/new/MemberGuideAdd` | 信息发布 > 编辑会员风采 | `BRANCHED` | 4 | 5 | 2/1 |
| `new__NewsEvents` | `page` | `/new/NewsEvents` | 信息发布 > 新闻动态 | `COMPLEX` | 30 | 6 | 4/13 |
| `new__NewsEventsEdit` | `page` | `/new/NewsEventsEdit` | 信息发布 > 编辑新闻动态 | `COMPLEX` | 15 | 6 | 5/2 |
| `new__adSpaceEdit` | `page` | `/new/adSpaceEdit` | 信息发布 > 编辑广告 | `BRANCHED` | 3 | 4 | 2/1 |
| `new__adSpaceList` | `page` | `/new/adSpaceList` | 信息发布 > 广告列表 | `BRANCHED` | 5 | 1 | 0/2 |
| `new__addInfoQuery` | `page` | `/new/addInfoQuery` | 信息发布 > 编辑信息查询 | `BRANCHED` | 2 | 0 | 1/1 |
| `new__albumCommentsList` | `page` | `/new/albumCommentsList` | 信息发布 > 相册评论 | `BRANCHED` | 4 | 0 | 1/1 |
| `new__allChamberNews` | `page` | `/new/allChamberNews` | 信息发布 > 友商动态 | `BRANCHED` | 5 | 0 | 1/1 |
| `new__articleAudit` | `page` | `/new/articleAudit` | 信息发布 > 文章审核 | `BRANCHED` | 3 | 0 | 0/0 |
| `new__companyShow` | `page` | `/new/companyShow` | 信息发布 > 企业展示 | `COMPLEX` | 6 | 2 | 1/2 |
| `new__companyShowDetail` | `page` | `/new/companyShowDetail` | 信息发布 > 编辑企业展示 | `BRANCHED` | 3 | 3 | 3/1 |
| `new__headLines` | `page` | `/new/headLines` | 信息发布 > 首页头条 | `COMPLEX` | 8 | 1 | 0/0 |
| `new__infoQueryContent` | `page` | `/new/infoQueryContent` | 信息发布 > 信息查询内容 | `BRANCHED` | 4 | 0 | 1/0 |
| `new__infoQueryList` | `page` | `/new/infoQueryList` | 信息发布 > 信息查询 | `COMPLEX` | 6 | 0 | 1/3 |
| `new__infoQuerySet` | `page` | `/new/infoQuerySet` | 信息发布 > 信息查询模版 | `BRANCHED` | 0 | 2 | 1/0 |
| `new__journalEdit` | `page` | `/new/journalEdit` | 信息发布 > 编辑电子会刊 | `BRANCHED` | 5 | 0 | 2/2 |
| `new__journalList` | `page` | `/new/journalList` | 信息发布 > 电子会刊 | `COMPLEX` | 6 | 0 | 1/5 |
| `new__journalTag` | `page` | `/new/journalTag` | 信息发布 > 电子会刊分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `new__mpMoveLog` | `page` | `/new/mpMoveLog` | 信息发布 > 公众号同步记录 | `BRANCHED` | 2 | 0 | 1/1 |
| `new__productEdit` | `page` | `/new/productEdit` | 信息发布 > 编辑产品展示 | `BRANCHED` | 4 | 4 | 2/1 |
| `new__productList` | `page` | `/new/productList` | 信息发布 > 产品展示 | `COMPLEX` | 10 | 1 | 0/5 |
| `new__productTags` | `page` | `/new/productTags` | 信息发布 > 产品展示分类 | `BRANCHED` | 0 | 1 | 2/0 |
| `new__project` | `page` | `/new/project` | 信息发布 > 项目合作 | `BRANCHED` | 0 | 1 | 0/0 |
| `new__projectEdit` | `page` | `/new/projectEdit` | 信息发布 > 项目合作编辑 | `BRANCHED` | 0 | 1 | 2/0 |
| `new__projectInvest` | `page` | `/new/projectInvest` | 信息发布 > 项目地图 | `COMPLEX` | 7 | 1 | 0/3 |
| `new__projectInvestDetail` | `page` | `/new/projectInvestDetail` | 信息发布 > 编辑项目 | `BRANCHED` | 4 | 3 | 2/1 |
| `new__projectInvestTag` | `page` | `/new/projectInvestTag` | 信息发布 > 项目地图分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `new__projectTags` | `page` | `/new/projectTags` | 信息发布 > 项目合作分类 | `BRANCHED` | 0 | 1 | 2/0 |
| `new__proofread` | `page` | `/new/proofread` | 信息发布 > 审校结果 | `BRANCHED` | 3 | 0 | 2/1 |
| `new__record` | `page` | `/new/record` | 信息发布 > 文章发布记录 | `BRANCHED` | 2 | 0 | 1/1 |
| `new__specRead` | `page` | `/new/specRead` | 信息发布 > 文件阅读列表 | `SIMPLE_CRUD` | 1 | 0 | 8/1 |
| `new__specialFile` | `page` | `/new/specialFile` | 信息发布 > 文件库 | `COMPLEX` | 15 | 3 | 0/3 |
| `new__specialFileTag` | `page` | `/new/specialFileTag` | 信息发布 > 文件库分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `new__suggestList` | `page` | `/new/suggestList` | 信息发布 > 意见建议 | `SIMPLE_CRUD` | 1 | 0 | 0/0 |
| `new__supplyDemand` | `page` | `/new/supplyDemand` | 信息发布 > 供求信息 | `COMPLEX` | 10 | 1 | 0/10 |
| `new__supplyDemandEdit` | `page` | `/new/supplyDemandEdit` | 信息发布 > 供求信息详情 | `COMPLEX` | 6 | 3 | 2/2 |
| `new__supplyTag` | `page` | `/new/supplyTag` | 信息发布 > 供求分类 | `BRANCHED` | 5 | 2 | 2/1 |
| `new__tag` | `page` | `/new/tag` | 信息发布 > 文章分类标签 | `BRANCHED` | 0 | 1 | 1/0 |
| `new__thirdParty` | `page` | `/new/thirdParty` | 信息发布 > 三方服务 | `BRANCHED` | 4 | 1 | 0/3 |
| `new__thirdPartyDetail` | `page` | `/new/thirdPartyDetail` | 信息发布 > 编辑三方服务 | `BRANCHED` | 4 | 2 | 2/2 |
| `new__thirdPartyType` | `page` | `/new/thirdPartyType` | 信息发布 > 三方服务类型 | `BRANCHED` | 5 | 0 | 2/1 |

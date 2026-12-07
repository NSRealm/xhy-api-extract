# 前端页面行为说明目录：`new`

已渲染 **50** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [new](new.md) | `/new` | 信息发布 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/new`（菜单分组「信息发布」），挂载共享布局组件 `comp__views__Home`（`src/views/Ho |
| [new__addInfoQuery](new__addInfoQuery.md) | `/new/addInfoQuery` | 信息发布 > 编辑信息查询 | `BRANCHED` | `llm` | 2 | 「编辑信息查询」页（/new/addInfoQuery，左侧导航「信息发布 -> 编辑信息查询」）是信息查询条目的新增表单：仅「标题」（表单 |
| [new__adSpaceEdit](new__adSpaceEdit.md) | `/new/adSpaceEdit` | 信息发布 > 编辑广告 | `BRANCHED` | `llm` | 3 | 「编辑广告」页（/new/adSpaceEdit，左侧导航「信息发布 -> 编辑广告」）是广告位的新增/编辑表单页：既由广告列表「编辑」携  |
| [new__adSpaceList](new__adSpaceList.md) | `/new/adSpaceList` | 信息发布 > 广告列表 | `BRANCHED` | `llm` | 5 | 「广告列表」页（/new/adSpaceList，左侧导航「信息发布 -> 广告列表」）维护本协会小程序广告位：顶栏展示已上线数量「广告上线 |
| [new__albumCommentsList](new__albumCommentsList.md) | `/new/albumCommentsList` | 信息发布 > 相册评论 | `BRANCHED` | `llm` | 4 | 「相册评论」页（/new/albumCommentsList）位于「信息发布 -> 相册评论」，是「相册视频」页进入的二级明细页：按 que |
| [new__allChamberNews](new__allChamberNews.md) | `/new/allChamberNews` | 信息发布 > 友商动态 | `BRANCHED` | `llm` | 5 | 「友商动态」页（/new/allChamberNews）位于「信息发布 -> 友商动态」，用于浏览其他协会最近发布的文章，并把看中的文章「引 |
| [new__articleAudit](new__articleAudit.md) | `/new/articleAudit` | 信息发布 > 文章审核 | `BRANCHED` | `llm` | 3 | 「文章审核」页（/new/articleAudit）位于「信息发布 -> 文章审核」，用于审核分会提交的新闻文章：列表展示所属分会、发布栏目 |
| [new__ChamberAlbum](new__ChamberAlbum.md) | `/new/ChamberAlbum` | 信息发布 > 相册视频 | `COMPLEX` | `llm` | 7 | 「信息发布 -> 相册视频」列表页（/new/ChamberAlbum），按相册类型（照片/视频/音频/视频号）、上线状态、相册分类与标题检 |
| [new__ChamberAlbumEdit](new__ChamberAlbumEdit.md) | `/new/ChamberAlbumEdit` | 信息发布 > 编辑相册视频 | `COMPLEX` | `llm` | 13 | 「信息发布 -> 编辑相册视频」的相册编辑/新建页（/new/ChamberAlbumEdit，路由 meta.hidden: true，业 |
| [new__ChamberAlbumTag](new__ChamberAlbumTag.md) | `/new/ChamberAlbumTag` | 信息发布 > 相册视频分类 | `BRANCHED` | `llm` | 0 | 「信息发布 -> 相册视频分类」页（/new/ChamberAlbumTag）本身只有 17 行：模板仅渲染 <Tag :type="3"> |
| [new__ChamberGuide](new__ChamberGuide.md) | `/new/ChamberGuide` | 信息发布 > 社团介绍 | `BRANCHED` | `llm` | 5 | 「社团介绍」页（/new/ChamberGuide）挂在左侧「信息发布 -> 社团介绍」下，是本会/分会社团介绍栏目的列表管理页：顶部展示「 |
| [new__ChamberGuideModify](new__ChamberGuideModify.md) | `/new/ChamberGuideModify` | 信息发布 > 编辑社团介绍 | `BRANCHED` | `llm` | 3 | 「编辑社团介绍」页（/new/ChamberGuideModify）是社团介绍栏目的新增/编辑表单页，由列表页 new__ChamberGu |
| [new__companyShow](new__companyShow.md) | `/new/companyShow` | 信息发布 > 企业展示 | `COMPLEX` | `llm` | 6 | 「企业展示」页（/new/companyShow）位于「信息发布 -> 企业展示」，是单位会员企业展示的管理列表页：表格按列展示企业配图、企 |
| [new__companyShowDetail](new__companyShowDetail.md) | `/new/companyShowDetail` | 信息发布 > 编辑企业展示 | `BRANCHED` | `llm` | 3 | 「编辑企业展示」页（/new/companyShowDetail）位于「信息发布 -> 编辑企业展示」，是从企业展示列表进入的单位信息编辑/ |
| [new__headLines](new__headLines.md) | `/new/headLines` | 信息发布 > 首页头条 | `COMPLEX` | `llm` | 8 | 「首页头条」页（/new/headLines）位于「信息发布 -> 首页头条」，管理协会小程序首页头条记录（自定义、会费缴纳、新闻动态、赞助 |
| [new__HomeSlide](new__HomeSlide.md) | `/new/HomeSlide` | 信息发布 > 首页轮播 | `COMPLEX` | `llm` | 6 | 「首页轮播」页（/new/HomeSlide）位于左侧「信息发布 -> 首页轮播」，按轮播平台（0 小程序首页 / 1 官网首页 / 2 小 |
| [new__HomeSlideEdit](new__HomeSlideEdit.md) | `/new/HomeSlideEdit` | 信息发布 > 编辑首页轮播 | `COMPLEX` | `llm` | 11 | 「编辑首页轮播」页（/new/HomeSlideEdit，信息发布 -> 编辑首页轮播）是首页/小程序轮播位的新增与编辑表单，由轮播列表页  |
| [new__infoQueryContent](new__infoQueryContent.md) | `/new/infoQueryContent` | 信息发布 > 信息查询内容 | `BRANCHED` | `llm` | 4 | 「信息查询内容」页（/new/infoQueryContent）位于「信息发布 -> 信息查询内容」，是某个信息查询模板已提交结果的浏览与维 |
| [new__infoQueryList](new__infoQueryList.md) | `/new/infoQueryList` | 信息发布 > 信息查询 | `COMPLEX` | `llm` | 6 | 「信息查询」页（/new/infoQueryList）位于「信息发布 -> 信息查询」，是信息查询模板的列表与运营入口：列表来自 /admi |
| [new__infoQuerySet](new__infoQuerySet.md) | `/new/infoQuerySet` | 信息发布 > 信息查询模版 | `BRANCHED` | `llm` | 0 | 「信息查询模版」页（/new/infoQuerySet）位于「信息发布 -> 信息查询模版」，本身不含任何接口调用，是一个纯容器页：crea |
| [new__journalEdit](new__journalEdit.md) | `/new/journalEdit` | 信息发布 > 编辑电子会刊 | `BRANCHED` | `llm` | 5 | 「编辑电子会刊」页（/new/journalEdit）位于「信息发布 -> 编辑电子会刊」，是电子会刊的新增/编辑表单页：左侧填写会刊标题、 |
| [new__journalList](new__journalList.md) | `/new/journalList` | 信息发布 > 电子会刊 | `COMPLEX` | `llm` | 6 | 「电子会刊」列表页（/new/journalList）位于「信息发布 -> 电子会刊」，用带分页的 el-table 展示会刊（配图、会刊分 |
| [new__journalTag](new__journalTag.md) | `/new/journalTag` | 信息发布 > 电子会刊分类 | `BRANCHED` | `llm` | 0 | 「电子会刊分类」页（/new/journalTag）是「信息发布 -> 电子会刊分类」下的二级路由，入口模板只有一行 <Tag :type= |
| [new__MemberGuide](new__MemberGuide.md) | `/new/MemberGuide` | 信息发布 > 会员风采 | `COMPLEX` | `llm` | 9 | 「会员风采」页（/new/MemberGuide，信息发布 -> 会员风采）是协会会员风采记录的列表与运维入口：查询筛选、批量生成、批量上下 |
| [new__MemberGuideAdd](new__MemberGuideAdd.md) | `/new/MemberGuideAdd` | 信息发布 > 编辑会员风采 | `BRANCHED` | `llm` | 4 | 「编辑会员风采」页（/new/MemberGuideAdd）是「信息发布 -> 会员风采」的新增/编辑表单页：左侧内容面板由共享组件 con |
| [new__mpMoveLog](new__mpMoveLog.md) | `/new/mpMoveLog` | 信息发布 > 公众号同步记录 | `BRANCHED` | `llm` | 2 | 「公众号同步记录」页（/new/mpMoveLog）位于「信息发布 -> 公众号同步记录」，用于查看公众号文章「预览/同步」任务的执行结果。 |
| [new__NewsEvents](new__NewsEvents.md) | `/new/NewsEvents` | 信息发布 > 新闻动态 | `COMPLEX` | `llm` | 30 | 「新闻动态」页（/new/NewsEvents）位于「信息发布 -> 新闻动态」，是协会新闻文章的分页列表与批量维护工作台。页面在左侧菜单中 |
| [new__NewsEventsEdit](new__NewsEventsEdit.md) | `/new/NewsEventsEdit` | 信息发布 > 编辑新闻动态 | `COMPLEX` | `llm` | 15 | 「编辑新闻动态」页（/new/NewsEventsEdit）位于「信息发布 -> 编辑新闻动态」，是新闻动态文章的新增/编辑页，按 quer |
| [new__productEdit](new__productEdit.md) | `/new/productEdit` | 信息发布 > 编辑产品展示 | `BRANCHED` | `llm` | 4 | 「编辑产品展示」页（/new/productEdit）位于「信息发布 -> 编辑产品展示」，是产品新建与编辑共用的表单页。created 中 |
| [new__productList](new__productList.md) | `/new/productList` | 信息发布 > 产品展示 | `COMPLEX` | `llm` | 10 | 「产品展示」页（/new/productList）位于「信息发布 -> 产品展示」，是协会侧产品展示条目的列表管理页。左侧菜单显隐由 per |
| [new__productTags](new__productTags.md) | `/new/productTags` | 信息发布 > 产品展示分类 | `BRANCHED` | `llm` | 0 | 「产品展示分类」页（/new/productTags）位于「信息发布 -> 产品展示分类」，入口模板只有一行 <supplyTag :pag |
| [new__project](new__project.md) | `/new/project` | 信息发布 > 项目合作 | `BRANCHED` | `llm` | 0 | 「项目合作」页（/new/project）位于「信息发布 -> 项目合作」，入口模板只有一行 <supplydemand :pageType |
| [new__projectEdit](new__projectEdit.md) | `/new/projectEdit` | 信息发布 > 项目合作编辑 | `BRANCHED` | `llm` | 0 | 「项目合作编辑」页（/new/projectEdit）位于左侧菜单「信息发布 -> 项目合作编辑」，本身是一个极薄的壳容器：入口模板只有一行 |
| [new__projectInvest](new__projectInvest.md) | `/new/projectInvest` | 信息发布 > 项目地图 | `COMPLEX` | `llm` | 7 | 「项目地图」页（/new/projectInvest）位于左侧菜单「信息发布 -> 项目地图」，是协会项目（企业展示数据 type=3）的列 |
| [new__projectInvestDetail](new__projectInvestDetail.md) | `/new/projectInvestDetail` | 信息发布 > 编辑项目 | `BRANCHED` | `llm` | 4 | 「编辑项目」页（/new/projectInvestDetail）是项目地图（企业展示 type=3）的单条项目编辑/审核页，由「项目地图」 |
| [new__projectInvestTag](new__projectInvestTag.md) | `/new/projectInvestTag` | 信息发布 > 项目地图分类 | `BRANCHED` | `llm` | 0 | 「项目地图分类」页（/new/projectInvestTag，路由 name projectInvestTag）位于「信息发布 -> 项目 |
| [new__projectTags](new__projectTags.md) | `/new/projectTags` | 信息发布 > 项目合作分类 | `BRANCHED` | `llm` | 0 | 「项目合作分类」页（/new/projectTags，路由 name projectTags）位于「信息发布 -> 项目合作分类」，是页面自 |
| [new__proofread](new__proofread.md) | `/new/proofread` | 信息发布 > 审校结果 | `BRANCHED` | `llm` | 3 | 「审校结果」页（/new/proofread，路由 name newsProofread）位于「信息发布 -> 审校结果」，是公众号文章 A |
| [new__record](new__record.md) | `/new/record` | 信息发布 > 文章发布记录 | `BRANCHED` | `llm` | 2 | 「文章发布记录」页（/new/record）位于「信息发布 -> 文章发布记录」，用于按文章标题与时间区间检索已发布文章的发布记录并导出明细 |
| [new__specialFile](new__specialFile.md) | `/new/specialFile` | 信息发布 > 文件库 | `COMPLEX` | `llm` | 15 | 「文件库」页（/new/specialFile）位于「信息发布 -> 文件库」，是协会可下载文件的分类、阅读权限与上下线管理台。create |
| [new__specialFileTag](new__specialFileTag.md) | `/new/specialFileTag` | 信息发布 > 文件库分类 | `BRANCHED` | `llm` | 0 | 「文件库分类」页（/new/specialFileTag）位于「信息发布 -> 文件库分类」，入口模板只有一行 <Tag :type="5" |
| [new__specRead](new__specRead.md) | `/new/specRead` | 信息发布 > 文件阅读列表 | `SIMPLE_CRUD` | `llm` | 1 | 「文件阅读列表」页（/new/specRead）挂在「信息发布 -> 文件阅读列表」，是文件库、新闻、视频、供求、课程、活动、产品、会刊 8 |
| [new__suggestList](new__suggestList.md) | `/new/suggestList` | 信息发布 > 意见建议 | `SIMPLE_CRUD` | `llm` | 1 | 「意见建议」页（/new/suggestList）位于「信息发布 -> 意见建议」，是会员意见建议的只读列表页：只有一张 el-table（ |
| [new__supplyDemand](new__supplyDemand.md) | `/new/supplyDemand` | 信息发布 > 供求信息 | `COMPLEX` | `llm` | 10 | 「供求信息」页（/new/supplyDemand）位于「信息发布 -> 供求信息」，是后台对供求信息做审核跟踪、上下线、置顶、删除、上首页 |
| [new__supplyDemandEdit](new__supplyDemandEdit.md) | `/new/supplyDemandEdit` | 信息发布 > 供求信息详情 | `COMPLEX` | `llm` | 6 | 「供求信息详情」页（/new/supplyDemandEdit）隶属「信息发布 -> 供求信息详情」，是供求信息（pageType ===  |
| [new__supplyTag](new__supplyTag.md) | `/new/supplyTag` | 信息发布 > 供求分类 | `BRANCHED` | `llm` | 5 | 「供求分类」页（/new/supplyTag）位于「信息发布 -> 供求分类」，是供求/产品展示分类（支持两级）的树形维护页：顶部展示分类总 |
| [new__tag](new__tag.md) | `/new/tag` | 信息发布 > 文章分类标签 | `BRANCHED` | `llm` | 0 | 「文章分类标签」页（/new/tag）位于「信息发布 -> 文章分类标签」，是文章分类标签维护的壳页面：入口模板只有一行 `<Tag :ty |
| [new__thirdParty](new__thirdParty.md) | `/new/thirdParty` | 信息发布 > 三方服务 | `BRANCHED` | `llm` | 4 | 「三方服务」页（/new/thirdParty）是「信息发布 -> 三方服务」下的二级路由，固定以 type=2 维护协会第三方服务（企业展 |
| [new__thirdPartyDetail](new__thirdPartyDetail.md) | `/new/thirdPartyDetail` | 信息发布 > 编辑三方服务 | `BRANCHED` | `llm` | 4 | 「编辑三方服务」页（/new/thirdPartyDetail）是「信息发布 -> 编辑三方服务」下的隐藏二级路由，固定 type=2，用于 |
| [new__thirdPartyType](new__thirdPartyType.md) | `/new/thirdPartyType` | 信息发布 > 三方服务类型 | `BRANCHED` | `llm` | 5 | 「三方服务类型」页（/new/thirdPartyType）是「信息发布 -> 三方服务类型」下的隐藏二级路由，固定 type=2，集中维护 |

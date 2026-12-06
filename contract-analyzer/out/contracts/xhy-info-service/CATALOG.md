# xhy-info-service 接口契约与行为目录

- 路由总数：**253** 条（其中含 LLM 行为说明：**253** 条）

## AdminArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/infoApp/article/list` | 获取文章列表 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/25ee97766422dfd0.md) |
| `GET` | `/admin/infoApp/article/getDistinctList` | 获取不重复的文章 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/d6410cee7076e153.md) |
| `GET` | `/admin/infoApp/article/sourceList` | 获取文章来源列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/f0d51f8f5d56d606.md) |
| `GET` | `/admin/infoApp/article/{id}/detail` | 根据文章id查询文章信息 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/9c3393b11c449d41.md) |
| `POST` | `/admin/infoApp/article/{id}/delete` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_home_headline` ... | [✨ LLM](docs/3fa8665826bc47f4.md) |
| `POST` | `/admin/infoApp/article/batchDelete` | 新闻动态批量删除 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_home_headline` ... | [✨ LLM](docs/cb29919955dc9616.md) |
| `POST` | `/admin/infoApp/article/batchModifyThumbImg` | 新闻批量修改标题配图 | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/af393dd60803ab80.md) |
| `POST` | `/admin/infoApp/article/update` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/26f849467112def1.md) |
| `POST` | `/admin/infoApp/article/online` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_home_headline`, `xhy_home_slide` | [✨ LLM](docs/d27fcf62f7424cbf.md) |
| `POST` | `/admin/infoApp/article/batchOnline` | 新闻动态批量上下线 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_home_headline`, `xhy_home_slide` | [✨ LLM](docs/24fef2d7848bb5da.md) |
| `POST` | `/admin/infoApp/article/{id}/onTop` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/7006c57fa3489a23.md) |
| `POST` | `/admin/infoApp/article/add` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/55d6e08dd6c2701d.md) |
| `POST` | `/admin/infoApp/article/updatePublishTerm` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/393bad432117dc26.md) |
| `POST` | `/admin/infoApp/article/updateOuterLink` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/bb8d606cf1ecb67b.md) |
| `POST` | `/admin/infoApp/article/updateCategorySn` |  | `admin_required` | `COMPLEX` | `xhy_article_category`, `xhy_category` | [✨ LLM](docs/b8e0c5869dab9aec.md) |
| `GET` | `/admin/infoApp/article/recentNews` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/592e86b9ecdc8f41.md) |
| `POST` | `/admin/infoApp/article/copyNews` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/4f0932b17f95d6f3.md) |
| `POST` | `/admin/infoApp/article/sendWxSub` | 同步或预览文章到公众号 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_wx_mp_news_sync` | [✨ LLM](docs/d971476b43450ed2.md) |
| `GET` | `/admin/infoApp/article/checkSyncArticle` |  | `admin_required` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/2ff7c61cb538a3b8.md) |
| `GET` | `/admin/infoApp/article/mpNewsSyncRecords` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_article`, `xhy_wx_mp_news_sync` | [✨ LLM](docs/b9e059f40479c786.md) |
| `POST` | `/admin/infoApp/article/syncCancel` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_wx_mp_news_sync` | [✨ LLM](docs/f8f9a0e56efe2f22.md) |
| `POST` | `/admin/infoApp/article/clearArticlesImg` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/c5c2bb81bb8cd8e0.md) |
| `GET` | `/admin/infoApp/article/getListByIds` |  | `admin_required` | `COMPLEX` | `xhy_article_category`, `xhy_category` | [✨ LLM](docs/65b2107502a2113c.md) |
| `GET` | `/admin/infoApp/article/getArticleRecordList` | 获取文章发布记录列表 | `admin_required` | `BRANCHED` | `xhy_article`, `xhy_category` | [✨ LLM](docs/797c0582c0af98da.md) |
| `POST` | `/admin/infoApp/article/addArticleRecord` | 添加文章发布记录 | `admin_required` | `BRANCHED` | `xhy_article_publish_record` | [✨ LLM](docs/887599d03e7f6a0f.md) |
| `GET` | `/admin/infoApp/article/exportArticleRecord` | 导出文章发布记录 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_category` | [✨ LLM](docs/d11950502cfcdc4a.md) |
| `GET` | `/admin/infoApp/article/exportArticles` | 导出文章 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/363c011c22bf1b38.md) |

## AdminArticleProofreadController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/infoApp/article/proofread/sync` | 编辑页智能审校 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_proofread_task` | [✨ LLM](docs/3ae42e9ab9168edc.md) |
| `POST` | `/admin/infoApp/article/proofread/batch` | 批量智能审校 | `admin_required` | `COMPLEX` | `xhy_article_proofread_task` | [✨ LLM](docs/a1dfbc301b571247.md) |
| `POST` | `/admin/infoApp/article/proofread/taskList` | 审校结果列表 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_proofread_task` | [✨ LLM](docs/be7b6446ac817073.md) |
| `GET` | `/admin/infoApp/article/proofread/taskDetail` | 审校结果详情 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_proofread_task` | [✨ LLM](docs/f0568342807b4967.md) |
| `POST` | `/admin/infoApp/article/proofread/taskSync` | 主动同步审校任务状态 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_proofread_task` | [✨ LLM](docs/a7232ab594004134.md) |
| `POST` | `/admin/infoApp/article/proofread/callback` |  | `public_ignore_path` | `COMPLEX` | `xhy_article_proofread_task` | [✨ LLM](docs/b604d02f93bb6fb3.md) |

## AdminCategoryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/category/moduleList` | 功能模块列表 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/7aff7a3d9f44527b.md) |
| `GET` | `/admin/infoApp/category/articleCategories` | 新闻栏目列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/e3d9f1ed6e1566b4.md) |
| `GET` | `/admin/infoApp/category/parent_list` | 获取子栏目列表 | `admin_required` | `COMPLEX` | `xhy_category` | [✨ LLM](docs/909a2518d9f29585.md) |
| `GET` | `/admin/infoApp/category/branchCategory` | 获取分会可用栏目 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/34b39851b6b9a93d.md) |
| `GET` | `/admin/infoApp/category/categoryList` | 获取栏目树 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/ccf783395dc51fb1.md) |
| `GET` | `/admin/infoApp/category/{id}/detail` | 栏目详情 | `admin_required` | `BRANCHED` | `xhy_category` | [✨ LLM](docs/d664c4110fe2eed8.md) |
| `POST` | `/admin/infoApp/category/delete` | 删除自定义栏目 | `admin_required` | `COMPLEX` | `xhy_article_category`, `xhy_category` | [✨ LLM](docs/63f649d3870df703.md) |
| `POST` | `/admin/infoApp/category/update` | 编辑栏目 | `admin_required` | `COMPLEX` | `xhy_article_category`, `xhy_category` | [✨ LLM](docs/8a222859450312ae.md) |
| `POST` | `/admin/infoApp/category/add` | 添加自定义栏目 | `admin_required` | `COMPLEX` | `xhy_category` | [✨ LLM](docs/d0961dc4d15110b1.md) |
| `POST` | `/admin/infoApp/category/online` | 上线栏目 | `admin_required` | `COMPLEX` | `xhy_category` | [✨ LLM](docs/86d3f5a6b8d988f0.md) |
| `POST` | `/admin/infoApp/category/downLine` | 下线栏目 | `admin_required` | `BRANCHED` | `xhy_category` | [✨ LLM](docs/c6f543739b0c82d5.md) |
| `POST` | `/admin/infoApp/category/move` | 调整栏目排序 | `admin_required` | `COMPLEX` | `xhy_category` | [✨ LLM](docs/726a6645d429a69a.md) |

## AdminChamberGuideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/chamber_guide/list` | 分页查询【协会简介】列表 | `admin_required` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/371cf397a3b1fb31.md) |
| `GET` | `/admin/infoApp/chamber_guide/getDetailByCategorySn` | 通过栏目获取详情 | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/8b93c96dd82ae52d.md) |
| `GET` | `/admin/infoApp/chamber_guide/{id}/detail` | 【商会简介】查看详情 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/6662c7dff91455a8.md) |
| `POST` | `/admin/infoApp/chamber_guide/add` | 【商会简介】添加 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/fbe0d1355adae6d9.md) |
| `POST` | `/admin/infoApp/chamber_guide/update` | 【商会简介】修改 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_category` | [✨ LLM](docs/f3ae0f95afc6db83.md) |
| `POST` | `/admin/infoApp/chamber_guide/delete` | 删除【商会简介】 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/d2a766f3843e4bfd.md) |
| `POST` | `/admin/infoApp/chamber_guide/online` | 上线【商会简介】 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` ... | [✨ LLM](docs/46c9691d845050a0.md) |

## AdminHomeHeadlineController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/headline/list` | 头条列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/fd03104e11d2bbee.md) |
| `POST` | `/admin/infoApp/headline/addRecord` | 添加头条记录 | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/55c8a2c34b55e642.md) |
| `POST` | `/admin/infoApp/headline/updateRecord` | 更新头条记录 | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/cbcda47023c62ca1.md) |
| `GET` | `/admin/infoApp/headline/getDetail` | 获取头条详情 | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/6963c4290410b8b8.md) |
| `POST` | `/admin/infoApp/headline/deleteRecord` | 删除头条记录 | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/cf8f708317348868.md) |
| `POST` | `/admin/infoApp/headline/onlineRecord` | 头条上下线 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/b761c713912b18c8.md) |
| `POST` | `/admin/infoApp/headline/toHomeHeadline` | 直接上头条 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/7707081f250b58fc.md) |

## AdminHomeSlideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/homeSlide/list` | 轮播图列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/9ad2c667b7d9c4f4.md) |
| `GET` | `/admin/infoApp/homeSlide/categoryList` | 获取栏目列表 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/f1fc8fc70b37f541.md) |
| `GET` | `/admin/infoApp/homeSlide/articleOrNewsList` | 根据类别获取文章列表 | `admin_required` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/8f51aa044e0d8fef.md) |
| `GET` | `/admin/infoApp/homeSlide/detail` | 获取轮播图详情 | `admin_required` | `BRANCHED` | `xhy_home_slide` | [✨ LLM](docs/8a3c6f7648c2bbbd.md) |
| `POST` | `/admin/infoApp/homeSlide/{id}/delete` | 删除轮播图 | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/3fe9854b67080be2.md) |
| `POST` | `/admin/infoApp/homeSlide/update` | 更新轮播图 | `admin_required` | `BRANCHED` | `xhy_home_slide` | [✨ LLM](docs/98297e74f0b1cc1a.md) |
| `POST` | `/admin/infoApp/homeSlide/add` | 添加轮播图 | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/9031d33138f12242.md) |
| `POST` | `/admin/infoApp/homeSlide/online` | 轮播图上下线 | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/ebe5cd2b418400d3.md) |
| `POST` | `/admin/infoApp/homeSlide/move` | 轮播图上下移 | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/533e62ab7a33fdbe.md) |

## AdminInfoQueryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/infoQuery/list` | 信息查询列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/0aee7cef007b0e25.md) |
| `POST` | `/admin/infoApp/infoQuery/delete` | 删除信息查询 | `admin_required` | `BRANCHED` | `xhy_info_query` | [✨ LLM](docs/3ec480373047b108.md) |
| `POST` | `/admin/infoApp/infoQuery/update` | 编辑信息查询 | `admin_required` | `BRANCHED` | `xhy_info_query` | [✨ LLM](docs/b922b395a19b877f.md) |
| `POST` | `/admin/infoApp/infoQuery/create` | 创建信息查询 | `admin_required` | `BRANCHED` | `xhy_info_query` | [✨ LLM](docs/01ee47688686b442.md) |
| `POST` | `/admin/infoApp/infoQuery/importInfo` |  | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/9ed8a3595c050dd8.md) |
| `POST` | `/admin/infoApp/infoQuery/searchByCondition` | 动态条件搜索 | `admin_required` | `COMPLEX` | `xhy_info_query`, `xhy_info_set` | [✨ LLM](docs/380a520253590cdf.md) |
| `POST` | `/admin/infoApp/infoQuery/updateInfoSet` | 编辑信息查询结果 | `admin_required` | `BRANCHED` | `xhy_info_query`, `xhy_info_set` | [✨ LLM](docs/8283ac763571bdd3.md) |
| `POST` | `/admin/infoApp/infoQuery/deleteInfoSet` | 删除信息查询结果 | `admin_required` | `COMPLEX` | `xhy_info_set` | [✨ LLM](docs/1be573d43f2d7b22.md) |
| `GET` | `/admin/infoApp/infoQuery/searchFields` | 当前可选择的搜索字段 | `admin_required` | `BRANCHED` | `xhy_info_query` | [✨ LLM](docs/917fb8467243285e.md) |
| `GET` | `/admin/infoApp/infoQuery/sortFields` | 当前可选择的排序字段 | `admin_required` | `BRANCHED` | `xhy_info_query` | [✨ LLM](docs/35bbccc3d696e8a0.md) |

## AdminNewsTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/newsTemplate/list` | 模板列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/7217d73ea6d17457.md) |
| `POST` | `/admin/infoApp/newsTemplate/create` | 创建自定义模板 | `admin_required` | `SIMPLE_CRUD` | `xhy_news_template` | [✨ LLM](docs/ebe167c632a1ba16.md) |
| `POST` | `/admin/infoApp/newsTemplate/update` | 修改模板 | `admin_required` | `BRANCHED` | `xhy_news_template` | [✨ LLM](docs/fdbce41710ea8e25.md) |
| `POST` | `/admin/infoApp/newsTemplate/delete/{id}` | 删除模板，只能删除自定义模板 | `admin_required` | `BRANCHED` | `xhy_news_template` | [✨ LLM](docs/69e148b60ae44a42.md) |

## AdminWebSiteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/web/domainSites` | 获取官网站点列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/d9e8994555e5cb9a.md) |
| `GET` | `/admin/infoApp/web/globalSetting` | 获取全局配置 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/660e636306945151.md) |
| `POST` | `/admin/infoApp/web/updateGlobalSetting` | 编辑全局配置 | `admin_required` | `BRANCHED` | `xhy_web_global` | [✨ LLM](docs/c9300a3fc747bb2e.md) |
| `GET` | `/admin/infoApp/web/headSetting` | 获取顶部配置 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/6123ba87af20afa0.md) |
| `POST` | `/admin/infoApp/web/updateHeadSetting` | 编辑顶部配置 | `admin_required` | `BRANCHED` | `xhy_web_head` | [✨ LLM](docs/d0170657f8137e34.md) |
| `GET` | `/admin/infoApp/web/footSetting` | 获取底部配置 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/8ea02260736be4d0.md) |
| `POST` | `/admin/infoApp/web/updateFootSetting` | 编辑底部配置 | `admin_required` | `BRANCHED` | `xhy_web_foot` | [✨ LLM](docs/8902c626d4efb83e.md) |
| `GET` | `/admin/infoApp/web/getModules` | 获取首页模块列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/d3af7c7cc597832c.md) |
| `POST` | `/admin/infoApp/web/addModule` | 添加首页模块 | `admin_required` | `SIMPLE_CRUD` | `xhy_web_module` | [✨ LLM](docs/a5237779a80f756f.md) |
| `POST` | `/admin/infoApp/web/deleteModule` | 删除首页模块 | `admin_required` | `COMPLEX` | `xhy_web_module` | [✨ LLM](docs/87e5dc46ed77be5e.md) |
| `POST` | `/admin/infoApp/web/updateModuleStatus` | 修改首页模块上下线状态 | `admin_required` | `BRANCHED` | `xhy_web_module` | [✨ LLM](docs/8ff79aa568249a9f.md) |
| `POST` | `/admin/infoApp/web/updateModule` | 编辑首页模块 | `admin_required` | `BRANCHED` | `xhy_web_module` | [✨ LLM](docs/46d9c09a5a393b59.md) |
| `POST` | `/admin/infoApp/web/move` | 调整模块排序 | `admin_required` | `COMPLEX` | `xhy_web_module` | [✨ LLM](docs/9da16267f5e63dc6.md) |
| `GET` | `/admin/infoApp/web/navBars` | 导航栏 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/1a0baab251e9ce76.md) |
| `POST` | `/admin/infoApp/web/saveNavBars` | 保存导航栏 | `admin_required` | `SIMPLE_CRUD` | `xhy_web_head` | [✨ LLM](docs/0d10b85ca7415b2e.md) |
| `GET` | `/admin/infoApp/web/viewCarouselSyncEligible` | 是否可同步官网视图轮播 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/f0ea9d9985e44e36.md) |
| `POST` | `/admin/infoApp/web/addArticleToViewCarousel` | 文章加入官网视图轮播 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_web_module` | [✨ LLM](docs/36ca9af8bd17c788.md) |

## AdminWechatNewsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/infoApp/wechatNews/getArticle` | 根据公众新闻链接获取微信公众号文章 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/9a439742eecd77ca.md) |
| `POST` | `/admin/infoApp/wechatNews/batchGetArticle` | 批量获取微信公众号文章 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` ... | [✨ LLM](docs/bd1ea78c5ac42216.md) |
| `GET` | `/admin/infoApp/wechatNews/mpNewsContent` | 根据媒体id获取公众号文章内容 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/8c072e8db6ba3dae.md) |
| `POST` | `/admin/infoApp/wechatNews/saveMenu` | 保存公众号菜单 | `admin_required` | `SIMPLE_CRUD` | `xhy_wx_mp_menu` | [✨ LLM](docs/29911bae77a2311e.md) |
| `GET` | `/admin/infoApp/wechatNews/getMenu` | 获取公众号菜单 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/e67e604ae4cc9ce6.md) |

## AdminWxMaterialController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/infoApp/wxMaterial/getMaterials` |  | `admin_required` | `BRANCHED` | `xhy_wx_mp_material` | [✨ LLM](docs/249fe5a265e440f8.md) |
| `POST` | `/admin/infoApp/wxMaterial/syncMaterials` |  | `admin_required` | `COMPLEX` | `xhy_wx_mp_material` | [✨ LLM](docs/d1e721f5f5a8e531.md) |
| `POST` | `/admin/infoApp/wxMaterial/publishDraft` |  | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/fc32c645cd4cc58d.md) |
| `POST` | `/admin/infoApp/wxMaterial/syncPublishList` |  | `admin_required` | `COMPLEX` | `xhy_wx_mp_material` | [✨ LLM](docs/b78915b9f4408d95.md) |
| `GET` | `/admin/infoApp/wxMaterial/getPublishList` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/c05bf3fe17b67ae4.md) |
| `POST` | `/admin/infoApp/wxMaterial/uploadImg` |  | `admin_required` | `COMPLEX` | `xhy_wx_mp_material` | [✨ LLM](docs/2f3a33822b96b2da.md) |
| `GET` | `/admin/infoApp/wxMaterial/getNewsByMediaId` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/39fb36d3d6dd438c.md) |

## InfoServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/info/server/updateArticleEsSyncStatus` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/bc2ad8d04d75dbf1.md) |
| `GET` | `/info/server/findArticleNeedSyncEs` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/40b5f837139bbbdd.md) |
| `POST` | `/info/server/updateInfoSetEsSyncStatus` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_info_set` | [✨ LLM](docs/dba3185c7fc275ce.md) |
| `GET` | `/info/server/findInfoSetNeedSyncEs` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_info_set` | [✨ LLM](docs/e9ea03602c9aad1e.md) |
| `POST` | `/info/server/homeSlide/deleteByArticleId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/77187700308377ae.md) |
| `POST` | `/info/server/homeSlide/updatePublishStatusByArticleId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/239e91ce2914021c.md) |
| `POST` | `/info/server/homeSlide/batchUpdatePublishStatusByArticleIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/193797fdcd8eab08.md) |
| `POST` | `/info/server/homeSlide/batchDeleteByArticleId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/65d966e53b0db19c.md) |
| `POST` | `/info/server/homeSlide/onlineBySupplyDemand` |  | `public_ignore_path` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/b8e4f6077c47d2e3.md) |
| `POST` | `/info/server/homeSlide/deleteBySupplyDemand` |  | `public_ignore_path` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/3a17b9b766e81fc4.md) |
| `POST` | `/info/server/homeSlide/updatePublishStatusByInfoType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/8d461d5248836d27.md) |
| `POST` | `/info/server/homeSlide/deleteByInfoType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/a88ea4e3ddad5963.md) |
| `POST` | `/info/server/homeSlide/updateWxPathAndSlideImg` |  | `public_ignore_path` | `BRANCHED` | `xhy_home_slide` | [✨ LLM](docs/3b7a63b8f20f6ca7.md) |
| `GET` | `/info/server/homeSlide/getWxList` |  | `public_ignore_path` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/04357f21e553e13a.md) |
| `GET` | `/info/server/headLine/deleteByLinkId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/6f89cf4401d77560.md) |
| `POST` | `/info/server/headLine/updatePublishStatusByLinkId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/35998bca13e39dfa.md) |
| `POST` | `/info/server/article/auditArticle` |  | `public_ignore_path` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/006a8b86e51269e6.md) |
| `GET` | `/info/server/article/getApplySubject` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/283161557643d3ab.md) |
| `GET` | `/info/server/article/getArticleTitle` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/799eae28965472a2.md) |
| `POST` | `/info/server/article/exportArticlesWithNoZip` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/c6937877242384a5.md) |
| `POST` | `/info/server/article/exportArticleList` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/328b3ebd7bbc5226.md) |
| `GET` | `/info/server/article/countByPublishTime` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/f63797553cb1f19e.md) |
| `GET` | `/info/server/article/countByShId` | 统计协会文章总数 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/8b67865fe164d1a6.md) |
| `GET` | `/info/server/article/searchArticleByEs` |  | `public_ignore_path` | `BRANCHED` | - | [✨ LLM](docs/288fa8045e111ba9.md) |
| `GET` | `/info/server/article/getForwardToMina` |  | `public_ignore_path` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/e9e1f284f4425709.md) |
| `GET` | `/info/server/article/searchTitle` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/49857ae543b0c722.md) |
| `GET` | `/info/server/article/searchTitle4Process` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/6185c552c19feea0.md) |
| `GET` | `/info/server/category/getByCategorySns` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/0235dec30df62eb9.md) |
| `GET` | `/info/server/category/getByCategorySn` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/2530f564a57c4261.md) |
| `POST` | `/info/server/category/initCategory` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/c8b222b150eec836.md) |
| `POST` | `/info/server/category/deleteCategoryByBranch` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_category` | [✨ LLM](docs/7c9f3c847384db07.md) |
| `GET` | `/info/server/category/getCategoryByParentSn` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/663c03fc56d5ea3b.md) |
| `GET` | `/info/server/category/getCategoryTree` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/7df64f2748abe67b.md) |
| `GET` | `/info/server/getArticleByOldHtmlId` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b1e3c222b73c971c.md) |
| `POST` | `/info/server/pushArticle` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/cc3e4e25a88ca68a.md) |
| `POST` | `/info/server/updateArticleByAi` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/4f6d011fb4c23c44.md) |
| `GET` | `/info/server/getArticleById` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/bfe2a86c15956cd3.md) |
| `GET` | `/info/server/category/getLeaveList` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/03d94055c5fabbcf.md) |
| `GET` | `/info/server/category/branchCategory` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/206f61d4540137da.md) |
| `GET` | `/info/server/category/getOnlineCategory` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/aa3a85eec7a71452.md) |
| `GET` | `/info/server/website/getByDomain` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/ebc1f3e2b2b28940.md) |
| `GET` | `/info/server/website/getMainSiteByShId` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f455bf1aa1c6291e.md) |
| `GET` | `/info/server/website/getBySiteId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/c95df91d796d94c7.md) |
| `GET` | `/info/server/website/getSiteByShIds` | 根据shIds获取客户域名站点列表 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/bbbcddf9aaa3e468.md) |
| `POST` | `/info/server/homeSlide/copyWebBanner` |  | `public_ignore_path` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/795c669c3bfc9119.md) |

## MinaArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/infoApp/article/{id}/detail` | 根据文章id查询文章信息 | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/0d5782103c50d7e8.md) |

## MinaHomeHeadlineController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/infoApp/headline/list` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/018b7dec21011fc8.md) |
| `POST` | `/minaAdmin/infoApp/headline/addRecord` |  | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/f96b54af92599c2b.md) |
| `POST` | `/minaAdmin/infoApp/headline/updateRecord` |  | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/d3ef46cb225f2c46.md) |
| `GET` | `/minaAdmin/infoApp/headline/getDetail` |  | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/cb4bb342de36567f.md) |
| `POST` | `/minaAdmin/infoApp/headline/deleteRecord` |  | `admin_required` | `BRANCHED` | `xhy_home_headline` | [✨ LLM](docs/9392536990196476.md) |

## MinaHomeSlideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/infoApp/home_slide/list` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_home_slide` | [✨ LLM](docs/5317c34e38777b41.md) |
| `POST` | `/minaAdmin/infoApp/home_slide/downline` |  | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/63953af9361819b2.md) |
| `POST` | `/minaAdmin/infoApp/home_slide/upline` |  | `admin_required` | `COMPLEX` | `xhy_home_slide` | [✨ LLM](docs/6788795d360e8d91.md) |

## MinaNewsEventsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/infoApp/news_events/list` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/2d6483ff25dab82d.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/{id}/detail` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/a3e1b4d291b1b1d7.md) |
| `POST` | `/minaAdmin/infoApp/news_events/{id}/delete` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_home_headline` ... | [✨ LLM](docs/dce1edb8d9f1962b.md) |
| `POST` | `/minaAdmin/infoApp/news_events/update` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/dc631e20e19175d9.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/downline` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_home_headline`, `xhy_home_slide` | [✨ LLM](docs/c5adb0bb1a2877c9.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/upline` |  | `admin_required` | `COMPLEX` | `xhy_article`, `xhy_home_headline`, `xhy_home_slide` | [✨ LLM](docs/dc52e8e28580085e.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/{id}/ontop` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/ce8026d310d46176.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/{id}/cancel_top` |  | `admin_required` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/424feaa5023f6f8f.md) |
| `POST` | `/minaAdmin/infoApp/news_events/add` |  | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/3565e8eda63595b3.md) |
| `ANY` | `/minaAdmin/infoApp/news_events/category_list` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/c10b26a387edd94b.md) |
| `POST` | `/minaAdmin/infoApp/news_events/toHomeHeadline` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_home_headline` | [✨ LLM](docs/ffa8e7c4a3b36c63.md) |

## MmsArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/infoApp/{id}/detail` | 根据文章id查询文章信息 | `bearer_token_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/ed72a952086c879b.md) |
| `GET` | `/mms/infoApp/article/list` |  | `bearer_token_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/f750f872f10ddcdd.md) |
| `POST` | `/mms/infoApp/article/update` |  | `bearer_token_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/b3aa9346aac5e035.md) |
| `POST` | `/mms/infoApp/article/add` |  | `bearer_token_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/8d2e2af0bc2f8447.md) |
| `POST` | `/mms/infoApp/article/addArticleRecord` | 添加文章发布记录 | `bearer_token_required` | `BRANCHED` | `xhy_article_publish_record` | [✨ LLM](docs/9898934e747a4c3c.md) |
| `GET` | `/mms/infoApp/article/templates` | 模板列表 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/2b3fac9e696eecf5.md) |

## PcArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/infoApp/article/categoryArticle` | 获取父栏目下所有子栏目以及子栏目下的文章 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/4b9345459ac263de.md) |
| `GET` | `/pcWeb/infoApp/article/list` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/d96d82a702686c2d.md) |
| `GET` | `/pcWeb/infoApp/article/getListByIds` |  | `public_ignore_path` | `COMPLEX` | `xhy_article_category`, `xhy_category` | [✨ LLM](docs/d8cb3c0e7fe5d327.md) |
| `GET` | `/pcWeb/infoApp/article/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/16d6188490ff7d4e.md) |
| `GET` | `/pcWeb/infoApp/article/detailByCategorySn` |  | `public_ignore_path` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/5e0ea5f7cf9d7c76.md) |
| `GET` | `/pcWeb/infoApp/article/banner` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/25558f519dd9ef26.md) |

## PcWebInfoQueryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/infoApp/infoQuery/infoDetail` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_info_query` | [✨ LLM](docs/a11c58a544c3c8ea.md) |
| `GET` | `/pcWeb/infoApp/infoQuery/conditions` | 获取已配置的搜索条件 | `public_ignore_path` | `BRANCHED` | - | [✨ LLM](docs/8ef1f53b7381936f.md) |
| `POST` | `/pcWeb/infoApp/infoQuery/searchByCondition` | 动态条件搜索 | `public_ignore_path` | `COMPLEX` | `xhy_info_query`, `xhy_info_set` | [✨ LLM](docs/fd43d3f2b90b8e55.md) |

## PcWebSettingController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/infoApp/setting/modules` | 模块列表 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/16fcf9a94a437eb5.md) |
| `GET` | `/pcWeb/infoApp/setting/headSetting` | 获取顶部配置 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f58a86bde083aee8.md) |
| `GET` | `/pcWeb/infoApp/setting/globalSetting` | 获取全局配置 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/bb8ea1d2f9955afb.md) |
| `GET` | `/pcWeb/infoApp/setting/footSetting` | 获取底部配置 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/9cc9db3ef71e4db1.md) |
| `GET` | `/pcWeb/infoApp/setting/navBars` | 获取导航栏信息 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/e60dfae05ae8a544.md) |
| `GET` | `/pcWeb/infoApp/setting/childList` | 获取子栏目列表 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/0b7493fbeccf685f.md) |
| `GET` | `/pcWeb/infoApp/setting/getByDomain` |  | `public_ignore_path` | `TRIVIAL` | - | [✨ LLM](docs/72540a1a6c7d8292.md) |

## SuperAdminNewsTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/infoApp/newsTemplate/create` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_news_template` | [✨ LLM](docs/3ea6581dbd56a184.md) |
| `GET` | `/superAdmin/infoApp/newsTemplate/list` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/004c29217e5ffcf1.md) |
| `POST` | `/superAdmin/infoApp/newsTemplate/update` |  | `superadmin_required` | `BRANCHED` | `xhy_news_template` | [✨ LLM](docs/444a5571e069c032.md) |
| `POST` | `/superAdmin/infoApp/newsTemplate/delete/{id}` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_news_template` | [✨ LLM](docs/4394e429c4df11cc.md) |
| `GET` | `/superAdmin/infoApp/newsTemplate/detail/{id}` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_news_template` | [✨ LLM](docs/b3d8257534860ec0.md) |

## SuperAdminWebSettingController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/infoApp/webSetting/sites` | 获取单个客户域名站点列表 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/3044fd85b7eed56b.md) |
| `POST` | `/superAdmin/infoApp/webSetting/saveOrUpdate` | 保存或更新官网配置 | `superadmin_required` | `COMPLEX` | `xhy_web_domain_site` | [✨ LLM](docs/4f5cee566355fb70.md) |
| `POST` | `/superAdmin/infoApp/webSetting/copySite` | 复制站点 | `superadmin_required` | `COMPLEX` | `xhy_web_domain_site`, `xhy_web_foot`, `xhy_web_global` ... | [✨ LLM](docs/acaace9e5d00aeed.md) |
| `POST` | `/superAdmin/infoApp/webSetting/deleteSite` | 删除站点 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/c039d342dd5efcf6.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateMainSite` | 选定主站点 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/34dd26355f4e7d77.md) |
| `GET` | `/superAdmin/infoApp/webSetting/list4SEO` | 所有客户站点管理列表 | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/46e074a0311c3ee8.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateOpenHttps` | 修改站点https开启状态 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/030a00680d0f5fc3.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updatePassedBd` | 修改站点https状态 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/63e33707ede87003.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateBdCode` | 修改站点百度标签码 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/378c4f4fdf55849b.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateBingCode` | 修改站点Bing标签码 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/6a26b883a2aa4fc1.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateBdStatCode` | 修改站点百度统计码 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/fdf0db1017e97488.md) |
| `GET` | `/superAdmin/infoApp/webSetting/queryBdCode` | 获取站点百度标签码 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/1688f99dea23b4bb.md) |
| `POST` | `/superAdmin/infoApp/webSetting/updateDomain` | 修改站点来源和域名信息 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_domain_site` | [✨ LLM](docs/5a26f525da7db364.md) |
| `POST` | `/superAdmin/infoApp/webSetting/pushUrlToBd` | 百度推送 | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_web_domain_site` | [✨ LLM](docs/722f945eba0e255d.md) |

## SuperArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/infoApp/article/listByCategorySn` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/6bbf7aa2296b1ec1.md) |
| `GET` | `/superAdmin/infoApp/article/{id}/detail` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/12ef0ee43d86206c.md) |
| `POST` | `/superAdmin/infoApp/article/{id}/delete` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_home_headline` ... | [✨ LLM](docs/330ca040733b5af0.md) |
| `POST` | `/superAdmin/infoApp/article/update` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/f95e179eab921f88.md) |
| `POST` | `/superAdmin/infoApp/article/online` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_home_headline`, `xhy_home_slide` | [✨ LLM](docs/f9eacc458c3f93a6.md) |
| `POST` | `/superAdmin/infoApp/article/{id}/onTop` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/4c2c7f429aa886e9.md) |
| `POST` | `/superAdmin/infoApp/article/add` |  | `superadmin_required` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/0f5395dc82a09352.md) |

## WebFetchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/infoApp/webFetch/list` |  | `superadmin_required` | `BRANCHED` | `xhy_category`, `xhy_web_fetch_record` | [✨ LLM](docs/540f33a716652d56.md) |
| `GET` | `/superAdmin/infoApp/webFetch/getCurNumById` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/0687668b747f2bce.md) |
| `GET` | `/superAdmin/infoApp/webFetch/stopWebFetch` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_web_fetch_record` | [✨ LLM](docs/d2eb6f2831ac348d.md) |

## WxChamberGuideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/infoApp/chamber_guide/list` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_article` | [✨ LLM](docs/f7932988d5633ad4.md) |
| `GET` | `/mina/wx/infoApp/chamber_guide/{id}/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/58af92df91337308.md) |
| `GET` | `/mina/wx/infoApp/chamber_guide/getDetailByCategorySn` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/064b8f3ff7e003a6.md) |

## WxHomeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/infoApp/home_article` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/c1f8e3e3894f8048.md) |
| `GET` | `/mina/wx/infoApp/searchHomeSide` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/27da2f18988244b2.md) |
| `GET` | `/mina/wx/infoApp/getHomeHeadline` |  | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/adb5756ad82a34bb.md) |
| `GET` | `/mina/wx/infoApp/searchEvents` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/742dac541509391e.md) |
| `GET` | `/mina/wx/infoApp/home/news` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article` | [✨ LLM](docs/7421f411d72b8fe7.md) |
| `GET` | `/mina/wx/infoApp/extendCategory` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b57748bca19c44c0.md) |

## WxInfoQueryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/infoApp/infoQuery/conditions` | 获取已配置的搜索条件 | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/278e55a7762364ea.md) |
| `GET` | `/mina/wx/infoApp/infoQuery/infoDetail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_info_query` | [✨ LLM](docs/4906cc593ba9c2ca.md) |
| `POST` | `/mina/wx/infoApp/infoQuery/searchByCondition` | 动态条件搜索 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_info_query`, `xhy_info_set` | [✨ LLM](docs/ad44bfcc929602b4.md) |

## WxMaterialServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/info/server/wxMaterial/updateMassSyncResult` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_wx_mp_news_sync` | [✨ LLM](docs/42bd000597a1bd3e.md) |
| `POST` | `/info/server/wxMaterial/initMenu` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_wx_mp_menu` | [✨ LLM](docs/aedd9c6eef45e2d8.md) |
| `GET` | `/info/server/wxMaterial/updateMassSyncResult` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_wx_mp_menu` | [✨ LLM](docs/52f436d1d5aba1c9.md) |

## WxNewsEventsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/infoApp/news_events/category_list` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/91e27fcf8b75ba94.md) |
| `GET` | `/mina/wx/infoApp/news_events/branchCategory` | 获取分会可用栏目 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/bb569a7fe0638ab9.md) |
| `GET` | `/mina/wx/infoApp/news_events/categoryDetail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/5309bd757331cc0e.md) |
| `GET` | `/mina/wx/infoApp/news_events/categoryTree` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/3df80886e28915f5.md) |
| `GET` | `/mina/wx/infoApp/news_events/getSingleArticleByCategorySn` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/c001e1e4afad6c1c.md) |
| `GET` | `/mina/wx/infoApp/news_events/list_by_categorySn` | 获取新闻列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/3db97c3b4c9abdae.md) |
| `GET` | `/mina/wx/infoApp/news_events/{id}/detail_v2` |  | `mina_public_readonly` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/eb86f4e10f2706c5.md) |
| `GET` | `/mina/wx/infoApp/news_events/{id}/home_slide_detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_category` | [✨ LLM](docs/7cd55803729cc2a8.md) |
| `GET` | `/mina/wx/infoApp/news_events/parent_list` | 三级栏目，根据分类显示栏目 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/5985ca7e48e17656.md) |
| `GET` | `/mina/wx/infoApp/news_events/article_list` | 三级栏目，根据分类显示文章列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_article`, `xhy_article_category`, `xhy_article_publish_record` ... | [✨ LLM](docs/78fe6ba4887a5cf7.md) |
| `GET` | `/mina/wx/infoApp/news_events/getDetailByCategorySn` | 三级栏目，根据分类显示单篇文章 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_article` | [✨ LLM](docs/0aac44cfeeb39d75.md) |

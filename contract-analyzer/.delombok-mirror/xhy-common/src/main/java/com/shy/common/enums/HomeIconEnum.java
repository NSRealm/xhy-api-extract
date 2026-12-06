package com.shy.common.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 首页icon跳转类型枚举
 * @since : 2020/11/23
 */
public enum HomeIconEnum {

    MEMBER_APPLY(null,null,"memberApply", "id", 1),
    ALBUM_ICON(null,"package-album/pages/albumList/albumList?type=1","album", "id", 2),
    QUESTION(null,"package-question/pages/questionList/questionList","question", "id", 3),
    SUPPLY_DEMAND(null,"package-supplydemand/pages/supplydemand/supplyDemand","supplyDemandList", "id", 4),
    MEMBER_LOGIN(null,null,"memberLogin", "id", 6),
    CALL_BOOK(null,null,"callBook", "id", 9),
    PARTY_CENTER(null,"package-home/pages/partyCenter/partyCenter","partyCenter", "id", 11),
    SERVE_LIST(null,"package-home/pages/memberServe/serveList/serveList","serveList", "id", 12),
    TYPE_LIST(null,"package-company/pages/typeList/typeList?type=1","serveList", "id", 12),
    MY_MESSAGE(null,null,"myMessage", "id", 13),
    MY_CARD(null,null,"myCard", "id", 14),
    /**
     * 动态列表
     */
    NEWS(1, "pages/news/news?categorySn=", "newList", "categorySn", null),
    /**
     * 跳转外部小程序
     */
    GO_TO_EXTERNAL_APP(2, "", "jumpMina", "id", null),
    /**
     * 活动详情
     */
    ACTIVITY_DETAIL(3, "pages/activity/detail/activityDetail?id=", "activity", "id", null),
    /**
     * 具体某个视频
     */
    VIDEO(5, "package-album/pages/albumDetail/albumDetail?id=", "video", "", null),
    /**
     * 活动列表
     */
    ACTIVITY_LIST(6, "pages/activity/activity", "activity", "id", null),
    /**
     * 我的协会(缴费)
     */
    MEMBERSHIP(7, "package-member/pages/mychamber/mychamber", "myChamber", "id", null),
    /**
     * 跳转H5页面
     */
    GO_TO_H5(8, "pages/web/web", "jumpH5", "id", null),
    /**
     * 问卷详情(具体某个问卷)
     */
    QUESTION_DETAIL(9, "pages/question/questStart/questStart?id=", "question", "id", null),
    /**
     * 动态详情
     */
    NEWS_DETAIL(10, "pages/news/article/article?id=", "article", "id", null),
    /**
     * 企业展示列表
     */
    COMPANY_SHOW(11, "package-company/pages/companyShow/companyShow", "companyShow", "id", null),
    /**
     * 企业展示详情
     */
    COMPANY_SHOW_DETAIL(12, "package-company/pages/detail/detail?id=", "companyShow", "id", null),
    /**
     * 小程序盒子
     */
    MINA_BOX(13, "package-home/pages/shopMall/shopMall", "minaBox", "id", null),
    /**
     * 我的证书
     */
    MY_CERT(14, "package-home/pages/certificate/certificate", "myCert", "id", null),
    /**
     * 我的信息
     */
    MEMBER_INFO(15, "package-mine/pages/personal/personInfo", "myInfo", "id", null),
    /**
     * 在线课堂
     */
    ONLINE_CLASSROOM(16, "package-home/pages/onlineClassroom/classroomList/classroomList?categorySn=", "classroom", "categorySn", null),
    /**
     * 分会板块
     */
    BRANCH(17, "package-home/pages/branchInfo/branchInfo?branchId=", "branchSection", "branchId", null),
    BRANCH_SECTION(17, "package-home/pages/branchShow/branchShow?type=1&branchId=", "branchSection", "branchId", null),
    /**
     * 在线培训
     */
    TRAINING_COURSE(18, "package-training/pages/list/list?tagId=", "training", "tagId", null),
    TRAINING_COURSE_2(67, "package-training/pages/list/list?tagId=", "training", "tagId", null),
    /**
     * 证书中心
     */
    CERT_CENT(19, "package-home/pages/certCenter/certCenter", "certCenter", "id", null),
    /**
     * 投票列表
     */
    VOTE_LIST(20, "package-vote/pages/voteList/voteList", "voteList", "id", null),
    /**
     * 专家风采
     */
    EXPERT_GUIDE(21, "package-expert/pages/expertStyle/expertStyle?tagId=", "expertShow", "tagId", null),
    /**
     * 信息收集
     */
    INFO_COLLECT_LIST(22, "package-question/pages/questionList/questionList?type=4", "collectInfo", "id", null),
    /**
     * 信息收集详情
     */
    INFO_COLLECT_DETAIL(23, "pages/question/questStart/questStart?type=9&id=", "collectInfo", "id", null),
    /**
     * 考试列表
     */
    EXAMINATION_LIST(24, "package-training/pages/examList/examList", "examination", "id", null),
    /**
     * 会员地图
     */
    COMPANY_MAP(25, "package-map/pages/companyMap/companyMap", "memberMap", "id", null),
    /**
     * 入驻商会列表
     */
    SETTLE_CHAMBERS(26, "package-branch/pages/branchList/branchList", "settled", "id", null),
    /**
     * 申请入驻
     */
    CHAMBER_APPLY(27, "package-branch/pages/settledBranch/settledBranch", "settledApply", "id", null),
    /**
     * 项目合作
     */
    PROJECT(28, "package-supplydemand/pages/supplydemand/supplyDemand?type=3", "project", "id", null),
    /**
     * 企业信息
     */
    COMPANY_INFO(29, "package-company/pages/companyInfo/companyInfo", "memberCompany", "id", null),
    /**
     * 栏目文章列表
     */
    CATEGORY_LIST(30, "package-home/pages/categoryList/categoryList?categorySn=", "columnArticleList2", "", null),
    /**
     * 三方服务
     */
    THREE_SERVICE(31, "package-company/pages/typeList/typeList", "threeService", "id", null),
    THREE_SERVICE_2(31, "package-company/pages/company/company?type=2&id=", "threeService", "id", null),

    UTIL_BOX(-1, "package-home/pages/storageList/storageList?showType=", "utilBox", "id", -1),
    /**
     * 服务窗口某个服务
     */
    MEMBER_SERVICE_DETAIL(32, "package-home/pages/memberServe/consult/consult?id=", "serveList", "id", null),
    /**
     * 项目招商列表
     */
    PROJECT_INVESTMENTS(33, "package-company/pages/projectInvest/projectInvest", "projectInvest", "id", null),
    /**
     * 项目招商详情
     */
    PROJECT_INVESTMENT_DETAIL(34, "package-company/pages/projectInvestDetail/projectInvestDetail?id=", "projectInvest", "id", null),
    /**
     * 项目招商详情
     */
    SPEC_LIST(35, "package-home/pages/specList/specList", "spec", "id", null),
    /**
     * 证书查询
     */
    CERT_SEARCH(36, "package-home/pages/certSearch/certSearch?searchType=2", "certQuery", "certId", null),
    /**
     * 单类供求
     */
    SINGLE_SUPPLY(37, "package-supplydemand/pages/mySupplydemand/mySupplydemand?type=1&tagName=", "supplyDemandList", "tagName", null),
    /**
     * 企业证书查询
     */
    COMPANY_CERT_SEARCH(38, "package-home/pages/certSearch/certSearch?searchType=1", "certQuery", "certId", null),
    /**
     * 项目申报列表
     */
    PROJECT_DEC_LIST(39, "package-project/pages/declarationList/declarationList", "declaration", "id", null),
    /**
     * 项目申报详情
     */
    PROJECT_DEC_DETAIL(41, "package-project/pages/declarationDetail/declarationDetail?id=", "declaration", "id", null),
    /**
     * 专家申请
     */
    EXPERT_APPLY(40, "package-expert/pages/expertApply/preface/preface", "expertApply", "id", null),
    /**
     * 活跃积分
     */
    ACTIVE_POINT(42, "package-aboutUsers/pages/activeintegral/activeIntegral", "pointsList", "id", null),
    /**
     * 贡献积分
     */
    CONTRIBUTE_POINT(43, "package-aboutUsers/pages/contribute/contribute", "pointsList", "id", null),
    /**
     * 积分排行榜
     */
    POINTS_LEADERBOARD(44, "package-aboutUsers/pages/scoreBoard/scoreBoard?activeScoreboardVis=&contributionScoreboardVis=", "pointsRanking", "id", null),
    /**
     * 企业入驻
     */
    COMPANY_SETTLE(45, "package-aboutUsers/pages/companyApply/companyApply", "companySettled", "id", null),
    /**
     * 协会概况
     */
    ASSOCIATION_PROFILE(47, "package-chamber/pages/chamber/chamber", "chamberStyle", "id", null),
    /**
     * 会员风采
     */
    MEMBER_STYLE(48, "package-member/pages/member/member", "memberStyle", "id", null),
    /**
     * 作品投稿列表
     */
    WORKS_COMMISSION(49, "package-question/pages/questionList/questionList?type=6", "works", "id", null),
    /**
     * 作品投稿详情
     */
    COMMISSION_DETAIL(50, "package-vote/pages/worksList/worksList?id=", "works", "id", null),

    /**
     * 专家风采(某个具体分类)
     */
    ONE_EXPERT_GUIDE(51, "package-expert/pages/expertStyle/expertStyle", "expertShow", "tagId", null),
    /**
     * 证书地图
     */
    CERT_MAP(52, "package-map/pages/certMap/certMap?certId=", "certMap", "certId", null),

    /**
     * 协会相册(某个具体分类)
     */
    ONE_TYPE_ALBUM_PHOTO(53, "package-album/pages/albumList/albumList?type=1", "album", "", null),

    /**
     * 协会视频(某个具体分类)
     */
    ONE_TYPE_ALBUM_VIDEO(54, "package-album/pages/albumList/albumList?type=2", "album", "", null),

    /**
     * 电子书(某个具体分类)
     */
    ONE_TYPE_PERIODICAL(55, "package-chamber/pages/journal/journal", "journal", "tagId", null),

    /**
     * 分组表决
     */
    MESSAGE_VOTE_DETAIL(56, "package-vote/pages/batchResolve/batchResolve?id=", "resolve", "id", null),

    /**
     * 展会详情
     */
    EXHIBITION_DETAIL(57, "package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "exhibition", "id", null),

    /**
     * 文章栏目列表（三级）
     */
    CATEGORY_LIST_THIRD(58, "package-home/pages/categoryCol/categoryCol?categorySn=", "columnArticleList3", "", null),
    /**
     * 证书上传
     */
    CERT_ADD(59, "package-home/pages/certAdd/certAdd?certId=", "certUpload", "certId", null),
    /**
     * 相册视频整合
     */
    ALBUM(60, "package-album/pages/albumList/albumList", "album", "id", null),
    /**
     * 相册视频整合（某个具体分类）
     */
    ONE_TYPE_ALBUM(61, "package-album/pages/albumList/albumList", "album", "id", null),

    /**
     * 产品展示
     */
    PRODUCT_DISPLAY(62, "package-company/pages/productList/productList", "productShow", "id", null),
    /**
     * 单个证书搜索
     */
    CUSTOM_CERT_SEARCH(63, "package-home/pages/certSearch/certSearch?searchType=3&certId=", "certQuery", "certId", null),
    /**
     * 信息查询
     */
    INFO_QUERY_SEARCH(64, "package-home/pages/infoQuerySearch/infoQuerySearch?infoId=", "infoQuery", "infoId", null),

    /**
     * 知识竞赛列表
     */
    RACE_LIST(65, "package-race/pages/raceList/raceList", "knowledgeRace", "id", null),

    /**
     * 知识竞赛详情
     */
    RACE_DETAIL(66, "package-race/pages/raceDetail/raceDetail?id=", "knowledgeRace", "id", null),

    /**
     * 相册(单个相册)
     */
    ONE_PHOTO_LIVE(68, "package-activity/pages/photoLive/photoLive?albumId=", "album", "albumId", null),

    /**
     * 文章列表
     */
    ARTICLE_LIST(69, "package-home/pages/articleList/articleList?categorySn=", "articleList", "tagId", null),

    /**
     * 从业人员搜索
     */
    PRACTICE_SEARCH(70, "package-home/pages/practiceSearch/practiceSearch", "practitionerQuery", "id", null),
    /**
     * 从业人员登记
     */
    PRACTICE_REGISTER(71, "package-mine/pages/editPractice/editPractice", "editPractice", "id", null),
    /**
     * 从业人员注册
     */
    PRACTICE_REG(72, "package-practice/pages/practiceUserInfo/practiceUserInfo?id=", "practitionerRegister", "id", null),
    SCAN(73, null, "scan", "id", null),
    /**
     * 作品投稿展示
     */
    VOTE_PICTURE_LIST(74, "package-vote/pages/pictureList/pictureList?id=", "worksShow", "id", null),
    /**
     * 从业机构查询
     */
    COMPANY_PRACTICE_SEARCH(75, "package-home/pages/practiceCompanySearch/practiceCompanySearch?practitionerType=", "practitionerCompanyQuery", "practitionerType", null),
    /**
     * 专家评审
     */
    EXPERT_REVIEW(76, "package-expert/pages/expertReview/expertReview", "expertReview", "id", null),
    /**
     * 互评
     */
    MUTUAL_EVALUATION(77, "package-project/pages/mutualEvaluation/mutualEvaluation?id=", "declarationEachComment", "id", null),
    /**
     * 单位注册
     */
    REGISTER_COMPANY(78, "package-company/pages/registerCompany/registerCompany", "companyRegister", "id", null),
    /**
     * 每日答题
     */
    DAILY_ANSWER(79, "package-daily/pages/dailyDetail/dailyDetail?id=", "dailyQuestion", "id", null),
    /**
     * 企业库
     */
    COMPANY_LIST(80, "package-company/pages/companyInfo/companyInfo?hasAllCompany=1", "companyAllList", "id", null),
    /**
     * 会费补缴
     */
    MEMBER_FEE_BACK_PAY(81, "package-member/pages/memberFeeBackPay/memberFeeBackPay", "memberFeeBackPay", "id", null),
    /**
     * 专委会列表。typeName 不能与分会板块的 branchSection 重复，否则 getByTypeName 会取到 type 17。
     */
    COMMITTEE_SECTION(82, "package-home/pages/branchInfo/branchInfo?branchType=2", "committeeSection", "id", null);


    private final Integer type;

    private final String pagePath;

    private final String typeName;

    private final String valName;

    private final Integer iconId;

    public String getValName() {
        return valName;
    }

    HomeIconEnum(Integer type, String pagePath, String typeName, String valName, Integer iconId) {
        this.type = type;
        this.pagePath = pagePath;
        this.typeName = typeName;
        this.valName = valName;
        this.iconId = iconId;
    }

    public String getTypeName() {
        return typeName;
    }

    public Integer getIconId() {
        return iconId;
    }

    public Integer getType() {
        return type;
    }

    public String getPagePath() {
        return pagePath;
    }

    public static HomeIconEnum getByTypeName(String typeName) {
        for (HomeIconEnum iconEnum : HomeIconEnum.values()) {
            if (iconEnum.typeName.equals(typeName)) {
                return iconEnum;
            }
        }
        return null;
    }

    public static HomeIconEnum getUniqByTypeName(String typeName) {
        List<HomeIconEnum> enumList = Arrays.stream(HomeIconEnum.values()).filter(iconEnum -> iconEnum.typeName.equals(typeName))
                .collect(Collectors.toList());
        return enumList.size() == 1 ? enumList.get(0) : null;
    }

}

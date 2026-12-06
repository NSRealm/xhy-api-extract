package com.shy.common.client;

import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.*;
import com.shy.common.dto.JudgDeclareNoDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "apiClient",path = "/server")
public interface ApiClient{

    @GetMapping("/classification/getTagNameByIds")
    Map<Integer, String> getTagNameByIds(@RequestParam Integer shId, @RequestParam List<Integer> tagIds);

    @GetMapping("/classification/getListByType")
    List<ClassificationBo> getListByType(@RequestParam Integer shId, @RequestParam Integer type, @RequestParam boolean isShow);

    @GetMapping("/classification/getTagListWithUsed")
    List<ClassificationBo> getTagListWithUsed(@RequestParam Integer shId);

    @GetMapping("/questionnaire/getQuestionnaireDetail")
    QuestionnaireBo getQuestionnaireDetail(@RequestParam Integer questionnaireId);

    @GetMapping("/comment/getCountBySubjectId")
    long getCountBySubjectId(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer type);

    /**
     * 取轮播可选的活动（已发布且已到发布时间的活动）
     *
     * @param categorySn 活动分类 id；传 Constants.ACTIVITY_CATEGORY_ALL 表示不限分类
     */
    @GetMapping("/activity/getByCategorySnForHomeSlide")
    List<GuideBo> getByCategorySnForHomeSlide(@RequestParam Integer shId, @RequestParam Integer categorySn);

    @GetMapping("/activity/getNoAccessActivity")
    List<Integer> getNoAccessActivity(@RequestParam List<Integer> activityIds);

    @PostMapping("/interactive/getDataByTypeAndArticleIds")
    Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(@RequestParam Integer shId, @RequestParam int type, @RequestBody List<Long> ids);

    @GetMapping("/interactive/getStatisticsByArticleId")
    Map<String, Object> getStatisticsByArticleId(@RequestParam Integer shId, @RequestParam Long articleId, @RequestParam String openId,
                                                 @RequestParam(required = false) Long userId, @RequestParam Integer type);

    @GetMapping("/interactive/addViews")
    ArticleInteractiveData addViews(@RequestParam Integer mappingShId, @RequestParam Integer id, @RequestParam(required = false) Long userId);

    @GetMapping("/interactive/getViewList")
    List<ArticleInteractiveBo> getViewList(@RequestParam Long articleId, @RequestParam Integer shId, @RequestParam int type);

    @GetMapping("/company/checkCompanyIsExist")
    Boolean checkCompanyIsExist(@RequestParam Integer shId, @RequestParam String companyName);

    @PostMapping("/company/insert")
    void insert(@RequestBody CompanyBo companyBo);

    @GetMapping("/company/getCompanyByIds")
    List<CompanyBo> getCompanyByIds(@RequestParam Integer shId, @RequestParam List<Long> companyIds);

    @PostMapping("/classification/genRecordNo")
    String genRecordNo(@RequestBody JudgDeclareNoDto declareNoDto);

    @PostMapping("/userPoint/addPointRelation")
    void addPointRelation(@RequestParam(required = false) Integer pointRuleId, @RequestParam Long subjectId, @RequestParam Integer type);

    @PostMapping("/userPoint/clearPointRelation")
    void clearPointRelation(@RequestParam Long subjectId, @RequestParam Integer type);

    @PostMapping("/userPoint/addUserPoint")
    void addUserPoint(@RequestParam Integer shId, @RequestParam(required = false) Long memberId, @RequestParam(required = false) Long userId,
                      @RequestParam Long subjectId, @RequestParam int autoType);

    @GetMapping("/userPoint/getPointRuleId")
    Integer getPointRuleId(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer type);

    @PostMapping("/expert/list")
    @Operation(summary = "专家库列表")
    Map<String, Object> expertList(@RequestBody ExpertSearchBo expertSearchBo, @RequestParam Long userId);

    /**
     * 内部支持工具：按订单类型调用完整支付处理器修复支付状态。
     * 超管服务不加载 signup/training 等业务模块，活动报名等订单必须回到 xhy-api 执行。
     */
    @PostMapping("/support/fixPayStatus")
    void fixPayStatus(@RequestParam Integer payId, @RequestParam(value = "outTradeNo", required = false) String outTradeNo,
                      @RequestParam Long userId);
}

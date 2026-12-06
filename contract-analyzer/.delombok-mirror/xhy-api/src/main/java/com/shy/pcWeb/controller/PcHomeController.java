package com.shy.pcWeb.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.TokenUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.bo.FormStatSearchBo;
import com.shy.common.client.InfoClient;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/8
 */
@RestController
@RequestMapping("pcWeb/home")
public class PcHomeController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PcHomeController.class);
    @Resource
    private ChamberService chamberService;
    @Autowired
    private PeriodicalService periodicalService;
    @Autowired
    private MemberUserService MemberUserService;
    @Resource
    private SpecialFileService specialFileService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private TrainingService trainingService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;
    @Resource
    private FormService formService;
    @Autowired
    private SearchService searchService;

    @GetMapping("loginInfo")
    public Object loginInfo(@DomainMapping Integer shIdMapping, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipalWithOutCheck(request);
        if (principal.getId() == null) {
            return ResponseUtil.ok();
        }
        if (!principal.getShId().equals(shIdMapping)) {
            return ResponseUtil.ok();
        }
        if (principal.getPrincipalType() == PrincipalType.COMPANY.getType()) {
            XhyMember member = memberService.getByCompanyId(principal.getId());
            principal.setMember(member != null);
        } else {
            XhyUser user = MemberUserService.getByIdWithMemberInfo(principal.getUserId());
            principal.setMember(user.getMemberId() != null);
        }
        return ResponseUtil.ok(principal);
    }

    /**
     * 官网获取在线培训列表
     *
     * @param shIdMapping 商会id
     * @param page 页码
     * @param limit 页面大小
     */
    @GetMapping("courseList")
    public Object courseList(@DomainMapping Integer shIdMapping, Integer tagId, String title, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> courseList = trainingService.getCourseListByUser(shIdMapping, 0L, page, limit, tagId, title);
        @SuppressWarnings("unchecked")
        List<ZpTrainingCourse> list = (List<ZpTrainingCourse>) courseList.get("list");
        trainingService.fillCourseFees(list);
        courseList.put("isList", 1);
        return ResponseUtil.ok(courseList);
    }

    /**
     * 官网培训分类（用于分类更多页等，与 courseHome 解耦）
     */
    @GetMapping("courseTagList")
    public Object courseTagList(@DomainMapping Integer shIdMapping) {
        return ResponseUtil.ok(trainingService.getTagListWithUsed(shIdMapping));
    }

    /**
     * 官网培训主页：统一 { hasTag, sections }
     */
    @GetMapping("courseHome")
    public Object courseHome(@DomainMapping Integer shIdMapping, @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(trainingService.getPcCourseHome(shIdMapping, limit));
    }

    /**
     * 官网获取在线培训信息
     *
     * @param courseId 课程id
     */
    @GetMapping("courseDetail")
    public Object courseDetail(@DomainMapping Integer shIdMapping, @RequestParam Long courseId) {
        ZpTrainingCourse course = trainingService.getPcCourseDetail(shIdMapping, courseId);
        if (course == null) {
            return ResponseUtil.fail(456, "未找到培训信息！");
        }
        return ResponseUtil.ok(course);
    }

    @GetMapping("/branchList")
    public Object branchList(@DomainMapping Integer shIdMapping) {
        List<TkChamberBranch> branchList = chamberBranchService.getChamberBranchesWithoutSettle(shIdMapping);
        return ResponseUtil.ok(branchList);
    }

    @GetMapping("specialFiles")
    public Object specialFiles(@DomainMapping Integer shIdMapping, Integer tagId, @RequestUser(false) Long userId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = specialFileService.getListWithRoleCode(shIdMapping, page, size, userId, null, tagId, "");
        return ResponseUtil.ok(map);
    }

    @GetMapping("specialFile/getDetail")
    public Object getSpecialFileDetail(@RequestParam Integer id, @DomainMapping Integer shIdMapping, @RequestUser(false) Long userId) {
        ZpSpecialFile specialFile = specialFileService.read(shIdMapping, id, null, userId);
        return ResponseUtil.ok(specialFile);
    }

    @GetMapping("periodicals")
    public Object periodical(@DomainMapping Integer shIdMapping, Integer tagId, @RequestUser(false) Long userId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = periodicalService.getWxPeriodicalList(shIdMapping, page, size, userId, tagId, "");
        return ResponseUtil.ok(map);
    }

    /**
     * 官网获取期刊分类/类型列表（用于筛选标签）
     */
    @GetMapping("getPeriodicalTypeList")
    public Object getPeriodicalTypeList(@DomainMapping Integer shIdMapping, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer size) {
        PageHelper.startPage(page, size);
        List<XhyClassification> tagList = periodicalService.getPeriodicalTypeList(shIdMapping);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", tagList);
        map.put("total", (int) PageInfo.of(tagList).getTotal());
        return ResponseUtil.ok(map);
    }

    @GetMapping("periodical/getDetail")
    public Object getDetail(@RequestParam Long id, @DomainMapping Integer shIdMapping, @RequestUser(false) Long userId) {
        ZpPeriodical periodical = periodicalService.getPeriodicalDetailById(shIdMapping, id, userId);
        return ResponseUtil.ok(periodical);
    }

    @GetMapping("chamberContact")
    public Object chamberContact(@DomainMapping Integer shIdMapping) {
        ZpChamberContact contactDetail = chamberService.getContactDetail(shIdMapping);
        return ResponseUtil.ok(contactDetail);
    }

    @GetMapping("search")
    public Object search(@DomainMapping Integer shIdMapping, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return ResponseUtil.fail(456, "请输入搜索关键字！");
        }
        if (shIdMapping == null) {
            return ResponseUtil.fail(456, "missing value:shId");
        }
        log.info("===============keyword:{}", keyword);
        List<SearchResultVO> result = searchService.pcSearch(shIdMapping, keyword);
        return ResponseUtil.ok(result);
    }

    @PostMapping("getFormStat")
    @Operation(summary = "查询统计报表")
    public Object getFormStat(@RequestBody FormStatSearchBo searchBo) {
        return ResponseUtil.ok(formService.getFormStat(searchBo));
    }

    @GetMapping("formStatList")
    @Operation(summary = "查询统计报表")
    public Object formStatList(@RequestParam Integer shId, Long formId) {
        List<XhyFormStat> list = formService.formStatList(shId, formId);
        return ResponseUtil.ok(list);
    }

    @Operation(summary = "表单题目")
    @GetMapping("/fieldList")
    public Object fieldList(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "true") Boolean onlyShow) {
        List<XhyFormField> fieldList = formService.getFields(shId, formId, onlyShow);
        return ResponseUtil.ok(fieldList);
    }
}

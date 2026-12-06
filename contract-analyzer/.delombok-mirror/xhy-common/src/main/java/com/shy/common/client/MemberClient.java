package com.shy.common.client;

import com.shy.common.bo.*;
import com.shy.common.vo.MemberListItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "xhy-api", contextId = "memberClient", path = "/server/member")
public interface MemberClient {

    @GetMapping("getMemberGuideJobList")
    List<JobBo> getMemberGuideJobList(@RequestParam Integer shId, @RequestParam Integer branchId);

    @GetMapping("getMemberGuideRoleList")
    List<RoleBo> getMemberGuideRoleList(@RequestParam Integer shId, @RequestParam Integer branchId);

    @GetMapping("selectListByJobId")
    List<GuideBo> selectListByJobId(@RequestParam Integer shId, @RequestParam Integer jobId);

    @GetMapping("getMemberGuide")
    MemberGuideBo getMemberGuide(@RequestParam Integer shId, @RequestParam Integer id);

    @GetMapping("findByMemberId")
    MemberBo findByMemberId(@RequestParam Long memberId);

    @GetMapping("getCompanyInfo")
    CompanyBo getCompanyInfo(@RequestParam Long companyId);

    /**
     * 判断手机号是否是会员，包含个人会员，单位联络人和代表人
     */
    @GetMapping("checkMobileIsMember")
    Boolean checkMobileIsMember(@RequestParam Integer shId, @RequestParam String mobile);

    @GetMapping("checkUserIdIsMember")
    Boolean checkUserIdIsMember(@RequestParam Integer shId, @RequestParam Long userId);

    @GetMapping("checkCompanyIsMember")
    Long checkCompanyIsMember(@RequestParam Integer shId, @RequestParam String companyName);

    @GetMapping("checkUserIdIsCompanyMember")
    Boolean checkUserIdIsCompanyMember(@RequestParam Integer shId, @RequestParam Long userId);

    @GetMapping("getMemberInfoWithStaff")
    MemberBo getMemberInfoWithStaff(@RequestParam Integer shId, @RequestParam Long userId, @RequestParam Long memberId);

    @GetMapping("/jobList")
    List<JobBo> getJobList(@RequestParam Integer shId, @RequestParam Integer branchId);

    @GetMapping("/getMemberFields")
    List<FormFieldBo> getMemberFields(@RequestParam Integer shId, @RequestParam Integer memberType);

    @GetMapping("/getOfferById")
    MemberBo getOfferById(@RequestParam Long memberId);
}

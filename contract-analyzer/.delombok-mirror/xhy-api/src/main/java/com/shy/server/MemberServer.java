package com.shy.server;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.GuideBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.RoleBo;
import com.shy.common.dto.EsMemberDataDto;
import com.shy.common.vo.MemberListItem;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkMemberGuide;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.ZpRole;
import com.shy.db.service.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/server/member")
public class MemberServer {

    @Resource
    private MemberService memberService;
    @Resource
    private MemberOfferService memberOfferService;
    @Resource
    private JobService jobService;
    @Resource
    private MemberGuideService memberGuideService;
    @Resource
    private CompanyService companyService;

    @GetMapping("/findNeedSyncEs")
    public List<MemberListItem> findNeedSyncEs(@RequestParam Integer shId,@RequestParam Integer memberType) {
        return memberService.findNeedSyncEs(shId, memberType);
    }

    @GetMapping("/getMemberFields")
    public List<FormFieldBo> getMemberFields(@RequestParam Integer shId,@RequestParam Integer memberType){
        return memberService.getMemberFields(shId, memberType);
    }

    @GetMapping("/getOfferById")
    public XhyMemberOffer getOfferById(@RequestParam Long memberId){
        return memberOfferService.getById(memberId);
    }

    @PostMapping("/updateEsSync")
    public int updateEsSync(@RequestParam Integer shId, @RequestParam List<Long> ids){
        memberService.updateEsSync(shId, ids);
        return 1;
    }

    @GetMapping("getMemberInfoWithStaff")
    public XhyMember getMemberInfoWithStaff(@RequestParam Integer shId, @RequestParam Long userId, @RequestParam(defaultValue = "0") Long memberId){
        return memberService.getMemberInfoWithStaff(shId, userId, memberId);
    }

    @GetMapping("/findByMemberId")
    public Object findByMemberId(@RequestParam Long memberId) {
        return memberService.getMemberById(memberId);
    }

    @GetMapping("/getMemberGuideRoleList")
    public List<RoleBo> getMemberGuideRoleList(@RequestParam Integer shId, @RequestParam Integer branchId) {
        List<ZpRole> roleList = memberGuideService.getDataRoles(shId, branchId);
        List<RoleBo> roleBoList = new ArrayList<>();
        if (roleList == null) {
            return roleBoList;
        }
        for (ZpRole role : roleList) {
            RoleBo roleBo = new RoleBo();
            roleBo.setId(role.getId());
            roleBo.setRoleName(role.getRoleName());
            roleBo.setRoleCode(role.getRoleCode());
            roleBoList.add(roleBo);
        }
        return roleBoList;
    }

    @GetMapping("/getCompanyInfo")
    public Object getCompanyInfo(@RequestParam Long companyId) {
        return companyService.findById(companyId, false);
    }

    /**
     * 判断手机号是否是会员，包含个人会员，单位联络人和代表人
     */
    @GetMapping("/checkMobileIsMember")
    public Object checkMobileIsMember(@RequestParam Integer shId, @RequestParam String mobile) {
        return memberService.checkMobileIsMember(shId, mobile);
    }

    @GetMapping("/checkUserIdIsMember")
    public Object checkUserIdIsMember(@RequestParam Integer shId, @RequestParam Long userId) {
        return memberService.checkUserIdIsMember(shId, userId);
    }

    @GetMapping("/checkUserIdIsCompanyMember")
    public Object checkUserIdIsCompanyMember(@RequestParam Integer shId, @RequestParam Long userId) {
        return memberService.checkUserIdIsCompanyMember(shId, userId);
    }

    @GetMapping("/checkCompanyIsMember")
    public Object checkCompanyIsMember(@RequestParam Integer shId, @RequestParam String companyName) {
        XhyMember member = memberService.checkCompanyIsMember(shId, companyName, true);
        return member == null ? 0 : member.getId();
    }

    @GetMapping("/checkUserInMembers")
    public Object checkUserInMembers(@RequestParam Long userId, @RequestParam List<Long> memberIds) {
        return memberService.checkUserInMembers(userId, memberIds);
    }

    @GetMapping("/getMemberGuideJobList")
    public List<TKJob> getMemberGuideJobList(@RequestParam Integer shId, @RequestParam Integer branchId) {
        return jobService.getMemberGuideJobList(shId, branchId);
    }

    @GetMapping("/jobList")
    public List<TKJob> getJobList(@RequestParam Integer shId, @RequestParam Integer branchId) {
        return jobService.findByShId(shId, branchId, 1);
    }


    @GetMapping("selectListByJobId")
    List<GuideBo> selectListByJobId(@RequestParam Integer shId, @RequestParam Integer jobId){
        return memberGuideService.selectListByJobId(shId, jobId);
    }

    @GetMapping("getMemberGuide")
    TkMemberGuide getMemberGuide(@RequestParam Integer shId, @RequestParam Integer id){
        return memberGuideService.getDetail(shId, id);
    }

}

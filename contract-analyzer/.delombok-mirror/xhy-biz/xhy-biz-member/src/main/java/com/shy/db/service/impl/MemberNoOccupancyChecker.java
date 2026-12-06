package com.shy.db.service.impl;

import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example.Criteria;

/**
 * 会员编号占用查重（只依赖 XhyMemberMapper 的无状态小 bean）。
 * <p>
 * 单独成 bean 的原因：编号生成（{@code MemberNoGenerateServiceImpl}）与会员写入（{@code MemberWriteServiceImpl}）
 * 都要用这段查重，而「会员创建提交后补号」又要求会员写入侧反向依赖编号生成服务：
 * 把查重下沉到本 bean 后两边都只依赖它，避免 MemberWrite ↔ MemberNoGenerate 形成 Bean 循环依赖
 * （Spring Boot 2.7 默认 {@code spring.main.allow-circular-references=false}，成环即启动失败）。
 * <p>
 * 口径与历史实现 {@code MemberWriteServiceImpl.existsMemberNo} 完全一致：同 shId 下 member_no 相同即占用，
 * 且仅统计正式会员（isSettle=0）—— 入驻企业不参与会员编号占用判断。
 */
@Service
public class MemberNoOccupancyChecker {

    @Autowired
    private XhyMemberMapper memberMapper;

    /**
     * 判断会员编号是否已被占用。
     *
     * @param shId     商会 id
     * @param branchId 分支机构 id，null 表示不限分支机构
     * @param memberNo 待校验编号，为空直接视为未占用
     * @param memberId 排除自身（编辑场景），可为 null
     * @return true=已被其它会员占用
     */
    public boolean exists(Integer shId, Integer branchId, String memberNo, Long memberId) {
        if (StringUtils.isBlank(memberNo)) {
            return false;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("memberNo", memberNo)
                .andEqualTo("isSettle", 0);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        if (memberId != null) {
            criteria.andNotEqualTo("id", memberId);
        }
        example.selectProperties("memberNo");
        return memberMapper.selectByExampleLimitOne(example) != null;
    }
}

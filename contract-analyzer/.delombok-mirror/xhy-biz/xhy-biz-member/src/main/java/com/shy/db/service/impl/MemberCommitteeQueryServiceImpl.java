package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.ZpMemberCommitteeLogMapper;
import com.shy.db.dao.ZpMemberCommitteeMapper;
import com.shy.db.service.MemberCommitteeQueryService;
import com.shy.db.service.MemberFormService;
import com.shy.db.service.MemberSearchService;
import com.shy.db.vo.CommitteeFollowLogVo;
import com.shy.db.vo.CommitteeMemberVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 专委会关注会员列表查询（设计说明书-专委会关注完善-4056-v2 §4.2 / §4.3）。
 *
 * <p>表头由会员列表的列配置驱动，所以行数据要按会员列表的口径补齐：
 * ① 会员表单答案（会员编号/入会时间/已缴费至/有效期至与各协会自定义字段都从答案取，取不到才回落行字段）；
 * ② 会员标签。两者都走会员列表同一套服务方法，不另写一份口径。</p>
 *
 * <p>为什么取数单独成服务、而不是放进 {@code MemberCommitteeService}：补表单答案要用 {@code MemberFormService}，
 * 而 {@code MemberFormServiceImpl} 注入 {@code MemberUserService}，{@code MemberUserServiceImpl} 又注入
 * {@code MemberCommitteeService}；本仓 {@code spring.main.allow-circular-references=false}（#4049 已清零 @Lazy），
 * 注进 {@code MemberCommitteeServiceImpl} 会形成装配环、启动直接失败。本服务是叶子 bean（只有 Controller 注入它），
 * 反向依赖 {@code MemberFormService} / {@code MemberSearchService} 不会闭环。</p>
 *
 * @author chengzhihui
 * @date 2026/10/20
 */
@Service
public class MemberCommitteeQueryServiceImpl implements MemberCommitteeQueryService {

    @Autowired
    private ZpMemberCommitteeMapper memberCommitteeMapper;
    @Autowired
    private ZpMemberCommitteeLogMapper memberCommitteeLogMapper;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private MemberSearchService memberSearchService;

    @Override
    public Map<String, Object> getCommitteeMembers(Integer shId, Integer branchId, Integer memberType, Integer page, Integer size) {
        AssertUtils.error(memberType == null || (memberType != 1 && memberType != 2), "会员类型错误");

        PageHelper.startPage(page, size);
        List<CommitteeMemberVo> list = memberCommitteeMapper.getCommitteeMembers(shId, branchId, memberType);
        // 分页总数必须在补数据之前取：补数据只改元素内容，不影响 Page 行数，但先把总数拿出来更稳妥
        int total = (int) PageInfo.of(list).getTotal();

        if (CollUtil.isNotEmpty(list)) {
            // 答案与标签都按当前页批量查，不逐行查库；两者都是会员列表同一个入口
            memberFormService.fillMemberListFieldAnswers(shId, list, memberType, true);
            memberSearchService.fillMemberTags(shId, list);
        }

        Map<String, Object> result = new HashMap<>(4);
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    /**
     * 专委会关注/取关记录（bug 8166）：分页取日志，会员/专委会名称由 SQL 实时关联。
     */
    @Override
    public Map<String, Object> getCommitteeFollowLogs(Integer shId, Integer branchId, Integer opType, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<CommitteeFollowLogVo> list = memberCommitteeLogMapper.getCommitteeFollowLogs(shId, branchId, opType);
        int total = (int) PageInfo.of(list).getTotal();

        Map<String, Object> result = new HashMap<>(4);
        result.put("total", total);
        result.put("list", list);
        return result;
    }
}

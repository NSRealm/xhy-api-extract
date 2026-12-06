package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.db.dao.ZpUserLogDetailMapper;
import com.shy.db.dao.ZpUserModifyLogMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpUserLogDetail;
import com.shy.db.entity.ZpUserModifyLog;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberModifyLogVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
@Service
public class UserUpdateLogServiceImpl implements UserUpdateLogService {

    @Resource
    private ZpUserLogDetailMapper userLogDetailMapper;
    @Resource
    private ZpUserModifyLogMapper userModifyLogMapper;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberUserService memberUserService;

    @Override
    public Map<String, Object> getLogListByMemberId(Integer shId, Long memberId, Integer page, Integer size) {
        XhyMember member = memberService.getMemberById(memberId);
        // 会员必须属于当前登录协会，避免按会员 id 读取其他协会的修改日志
        if (member == null || !Objects.equals(member.getShId(), shId)) {
            return null;
        }
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, null);
        if (userList.isEmpty()) {
            return null;
        }
        String username = userList.get(0).getUsername();
        List<Long> subjectIds = userList.stream().map(XhyUser::getId).collect(Collectors.toList());
        subjectIds.add(memberId);
        if (member.getCompanyId() != null && member.getCompanyId() > 0) {
            XhyCompany company = companyService.findById(member.getCompanyId(), false);
            if (company == null || !Objects.equals(company.getShId(), shId)) {
                return null;
            }
            subjectIds.add(member.getCompanyId());
            username = company.getCompanyName();
        }

        ZPExample example = new ZPExample(ZpUserModifyLog.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("subjectId", subjectIds);

        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpUserModifyLog> modifyLogs = userModifyLogMapper.selectByExample(example);

        Map<String, Object> map = Maps.newHashMap();
        map.put("total", PageInfo.of(modifyLogs).getTotal());
        map.put("list", modifyLogs);
        map.put("username", username);
        map.put("jobName", member.getJobName());
        return map;
    }

    @Override
    public List<ZpUserLogDetail> findLogDetailListByShId(Integer shId, Long logId) {
        ZPExample example = new ZPExample(ZpUserLogDetail.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("logId", logId);
        example.setOrderByClause("create_time desc");
        return userLogDetailMapper.selectByExample(example);
    }

    @Override
    public Map<Long, List<ZpUserLogDetail>> findLogDetailMapByLogIds(Integer shId, List<Long> logIds) {
        if (logIds == null || logIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpUserLogDetail.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("logId", logIds);
        // 按 id 升序：同一条日志内的字段顺序固定，导出的明细每次一致
        example.setOrderByClause("id asc");
        // 一次 IN 查回多条日志的明细，调用方据此分组展示，避免在循环里逐条查库；
        // 过滤 logId 为空的历史脏数据：groupingBy 的 key 为 null 会直接抛 NPE
        return userLogDetailMapper.selectByExample(example).stream()
                .filter(detail -> detail.getLogId() != null)
                .collect(Collectors.groupingBy(ZpUserLogDetail::getLogId, LinkedHashMap::new, Collectors.toList()));
    }

    @Override
    public int deleteLog(Long logId, Integer shId) {
        ZpUserModifyLog exist = userModifyLogMapper.selectByPrimaryKeyWithTenant(logId, shId);
        if (exist == null || Integer.valueOf(1).equals(exist.getDeleted())) {
            throw new ValidateException("日志不存在！");
        }
        ZpUserModifyLog record = new ZpUserModifyLog();
        record.setId(logId);
        record.setDeleted(1);
        return userModifyLogMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateLog(ZpUserModifyLog record) {
        // 日志实体已由登录上下文覆盖 shId，直接按 id + shId 校验归属
        ZpUserModifyLog exist = userModifyLogMapper.selectByPrimaryKeyWithTenant(record.getId(), record.getShId());
        if (exist == null || Integer.valueOf(1).equals(exist.getDeleted())) {
            throw new ValidateException("日志不存在！");
        }
        return userModifyLogMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public void updateLogReadStatus(Long logId, Integer shId) {
        ZPExample example = new ZPExample(ZpUserModifyLog.class);
        example.or().andEqualTo("id", logId).andEqualTo("shId", shId);
        ZpUserModifyLog log = new ZpUserModifyLog();
        log.setReadStatus(1);
        log.setUpdateTime(new Date());
        userModifyLogMapper.updateByExampleSelective(log, example);
    }

    @Override
    public int getUserModifyUnReadNum(Integer shId) {
        return userModifyLogMapper.getUserModifyUnReadNum(shId);
    }

    @Override
    public Map<String, Object> userModifyLogs(Integer shId, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpUserModifyLog> unReadMemberModifyLogs = userModifyLogMapper.getUnReadUserModifyLogs(shId, keyword);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(unReadMemberModifyLogs).getTotal()));
        map.put("list", unReadMemberModifyLogs);

        return map;
    }

    @Override
    public void batchRead(Integer shId, List<Long> logIds) {
        ZPExample example = new ZPExample(ZpUserModifyLog.class);
        example.or().andIn("id", logIds).andEqualTo("shId", shId);
        ZpUserModifyLog log = new ZpUserModifyLog();
        log.setReadStatus(1);
        log.setUpdateTime(new Date());
        userModifyLogMapper.updateByExampleSelective(log, example);
    }

    @Override
    public List<ZpUserModifyLog> signUpModifyLogs(Integer shId, Long signUserId) {
        ZPExample example = new ZPExample(ZpUserModifyLog.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("type", 5)
                .andEqualTo("subjectId", signUserId);
        example.setOrderByClause("create_time desc");
        return userModifyLogMapper.selectByExample(example);
    }
}

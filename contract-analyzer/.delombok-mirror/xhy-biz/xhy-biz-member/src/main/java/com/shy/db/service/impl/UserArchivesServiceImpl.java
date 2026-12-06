package com.shy.db.service.impl;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkUserArchivesMapper;
import com.shy.db.entity.TkUserArchives;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyMember;
import com.shy.common.event.MemberAddOrUpdateEvent;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.UserArchivesService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/13
 */
@Service
public class UserArchivesServiceImpl implements UserArchivesService {

    @Autowired
    private TkUserArchivesMapper archivesMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private ChamberBranchService chamberBranchService;

    @Override
    public int insert(TkUserArchives record) {
        return archivesMapper.insertSelective(record);
    }

    @Override
    public List<TkUserArchives> selectList(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(TkUserArchives.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        example.setOrderByClause("event_time  DESC");
        return archivesMapper.selectByExample(example);
    }

    @Override
    public int update(TkUserArchives userArchives) {
        // 按 id + shId 更新，避免请求体伪造 id 改到其他协会档案
        if (userArchives == null || userArchives.getId() == null || userArchives.getShId() == null) {
            return 0;
        }
        ZPExample example = new ZPExample(TkUserArchives.class);
        example.or().andEqualTo("id", userArchives.getId())
                .andEqualTo("shId", userArchives.getShId());
        return archivesMapper.updateByExampleSelective(userArchives, example);
    }

    @Override
    public void deleteLastArchive(Long memberId, Integer shId) {
        ZPExample example = new ZPExample(TkUserArchives.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        TkUserArchives userArchives = archivesMapper.selectByExampleLimitOne(example);
        if (userArchives != null) {
            userArchives.setDeleted(1);
            archivesMapper.updateByPrimaryKeySelective(userArchives);
        }
    }

    @EventListener(MemberAddOrUpdateEvent.class)
    public void addUserArchives(MemberAddOrUpdateEvent event) {
        XhyMember member = memberQueryService.getById(event.getMemberId());
        //如果是修改信息且职务没变，无需记录档案
        if (!event.getAdd() && event.getOldJobName().equals(member.getJobName())) {
            return;
        }
        TkUserArchives record = new TkUserArchives();
        record.setShId(event.getShId());
        record.setMemberId(member.getId());
        record.setId(SequenceUtils.getLongSequence());

        if (!event.getAdd()) {
            record.setContent("职务由" + event.getOldJobName() + "变更为" + member.getJobName());
        } else {
            record.setEventTime(member.getJoinTime());
            record.setContent("正式加入并成为" + member.getJobName());
        }
        insert(record);
    }

    /**
     * 批量插入
     * @param archivesList
     * @return
     */
    @Override
    public int batchInsertSelectiveWithReturnId(List<TkUserArchives> archivesList){
        return archivesMapper.batchInsertSelectiveWithoutGeneratedKeys(archivesList);
    }

    @Override
    @Async
    public void addArchivesWhenDepart(Integer shId, Long memberId) {
        if (shId == null || memberId == null) {
            return;
        }
        insert(buildDepartArchives(shId, memberId));
    }

    @Override
    @Async
    public void batchAddArchivesWhenDepart(List<TkUserDepart> departUserList) {
        if (CollectionUtils.isEmpty(departUserList)) {
            return;
        }
        List<TkUserArchives> archivesList = new ArrayList<>();
        for (TkUserDepart userDepart : departUserList) {
            Integer shId = userDepart.getShId();
            Long memberId = userDepart.getMemberId();
            if (shId == null || memberId == null) {
                continue;
            }
            archivesList.add(buildDepartArchives(shId, memberId));
        }
        if (!CollectionUtils.isEmpty(archivesList)) {
            batchInsertSelectiveWithReturnId(archivesList);
        }
    }

    @Override
    public void addArchivesWhenBranchChange(Integer shId, Long memberId, Integer oldBranchId, Integer newBranchId) {
        if (shId == null || memberId == null || oldBranchId == null || newBranchId == null
                || oldBranchId.equals(newBranchId)) {
            return;
        }
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        TkUserArchives record = new TkUserArchives();
        record.setShId(shId);
        record.setMemberId(memberId);
        record.setDeleted(0);
        record.setId(SequenceUtils.getLongSequence());
        record.setEventTime(new Date());
        record.setContent("所属机构由" + buildBranchName(branchMap, oldBranchId) + "变更为" + buildBranchName(branchMap, newBranchId));
        insert(record);
    }

    private TkUserArchives buildDepartArchives(Integer shId, Long memberId) {
        TkUserArchives record = new TkUserArchives();
        record.setShId(shId);
        record.setMemberId(memberId);
        record.setDeleted(0);
        record.setId(SequenceUtils.getLongSequence());
        record.setContent("退出协会");
        return record;
    }

    private String buildBranchName(Map<Integer, String> branchMap, Integer branchId) {
        if (branchId == null || branchId == 0) {
            return "总会";
        }
        return branchMap.getOrDefault(branchId, "分支机构#" + branchId);
    }

}

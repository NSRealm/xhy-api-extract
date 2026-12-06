package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpTencentMeetingMapper;
import com.shy.db.entity.ZpTencentMeeting;
import com.shy.db.service.TencentMeetingService;
import com.shy.db.spi.training.CourseContentSourceSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.PageRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/4/25
 * @desc
 */
@Service
public class TencentMeetingServiceImpl implements TencentMeetingService {

    @Autowired
    private ZpTencentMeetingMapper tencentMeetingMapper;
    // content 域不直接读 training 表：课程内容引用解析走 SPI
    @Autowired
    private CourseContentSourceSpi courseContentSourceSpi;

    @Override
    public PageRespVo<ZpTencentMeeting> getList(Integer shId, Long subjectId, Integer type, Boolean publishStatus,
                                                Long sectionId, Integer page, Integer size) {
        // 培训课程会议按内容源课程查：引用课程的会议挂在源课程上，用引用课程 id 会查不到
        Long resolvedSubjectId = resolveTrainingCourseId(shId, type, subjectId);
        ZPExample example = new ZPExample(ZpTencentMeeting.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("subjectId", resolvedSubjectId)
                .andEqualTo("type", type).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        if (sectionId != null) {
            criteria.andEqualTo("sectionId", sectionId);
        }
        example.setOrderByClause("create_time desc");

        PageHelper.startPage(page, size);
        List<ZpTencentMeeting> tencentMeetings = tencentMeetingMapper.selectByExample(example);

        return PageRespVo.page(tencentMeetings);
    }

    @Override
    public void create(ZpTencentMeeting meeting) {
        // 写入穿透：从引用课程入口新增会议也要落到内容源课程，否则读链路（按内容课程查）看不到
        Integer meetingType = meeting.getType();
        meeting.setSubjectId(resolveTrainingCourseId(meeting.getShId(), meetingType, meeting.getSubjectId()));
        if (Objects.equals(2, meeting.getType())) {
            ZpTencentMeeting exist = getExistBySubjectId(meeting.getSubjectId(), 2, null, null, meeting.getShId());
            if (exist != null) {
                throw new ValidateException("活动腾讯会议配置已存在，请勿重复添加！");
            }
        }
        meeting.setId(SequenceUtils.getLongSequence());
        meeting.setCreateTime(new Date());
        meeting.setUpdateTime(new Date());
        tencentMeetingMapper.insertSelective(meeting);
    }

    @Override
    public ZpTencentMeeting getExistBySubjectId(Long subjectId, Integer type, Integer publishStatus, Long sectionId) {
        return getExistBySubjectId(subjectId, type, publishStatus, sectionId, null);
    }

    /**
     * 管理端重复配置检查按租户收敛，避免不同协会相同 subjectId 误判。
     */
    private ZpTencentMeeting getExistBySubjectId(Long subjectId, Integer type, Integer publishStatus,
                                                 Long sectionId, Integer shId) {
        ZPExample example = new ZPExample(ZpTencentMeeting.class);
        Example.Criteria criteria = example.or().andEqualTo("subjectId", subjectId).andEqualTo("type", type)
                .andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        if (sectionId != null) {
            criteria.andEqualTo("sectionId", sectionId);
        }
        return tencentMeetingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void update(ZpTencentMeeting meeting, Integer shId) {
        // 管理端传 token 时校验并覆盖归属；活动内部入口沿用实体自带 shId
        if (shId != null) {
            requireMeeting(meeting.getId(), shId);
            meeting.setShId(shId);
        }
        // 编辑时同样穿透到内容源课程；请求若没带 shId/type，按库里的记录补齐再解析
        if (meeting.getSubjectId() != null) {
            Integer meetingShId = meeting.getShId();
            Integer type = meeting.getType();
            if ((meetingShId == null || type == null) && meeting.getId() != null) {
                ZpTencentMeeting exist = tencentMeetingMapper.selectByPrimaryKey(meeting.getId());
                if (exist != null) {
                    meetingShId = meetingShId == null ? exist.getShId() : meetingShId;
                    type = type == null ? exist.getType() : type;
                }
            }
            meeting.setSubjectId(resolveTrainingCourseId(meetingShId, type, meeting.getSubjectId()));
        }
        meeting.setUpdateTime(new Date());
        tencentMeetingMapper.updateByPrimaryKeySelective(meeting);
    }

    /**
     * 培训课程会议（type=1）的 subjectId 是课程 id：引用课程要解析成内容源课程；
     * 活动会议（type=2）等其它类型原样返回，不能误当课程 id 解析。
     */
    private Long resolveTrainingCourseId(Integer shId, Integer type, Long subjectId) {
        if (!Objects.equals(1, type) || shId == null || subjectId == null || subjectId <= 0) {
            return subjectId;
        }
        return courseContentSourceSpi.resolveContentCourseId(shId, subjectId);
    }



    @Override
    public ZpTencentMeeting getDetail(Long id, Integer shId) {
        return requireMeeting(id, shId);
    }

    @Override
    public void bindingSection(List<Long> meetingIds, Long sectionId, Integer shId) {
        // 批量绑定前逐个校验归属，避免用别家的会议 id 写入
        meetingIds.forEach(id -> requireMeeting(id, shId));
        List<ZpTencentMeeting> meetingList = meetingIds.stream().map(e -> {
            ZpTencentMeeting meeting = new ZpTencentMeeting();
            meeting.setId(e);
            meeting.setSectionId(sectionId);
            return meeting;
        }).collect(Collectors.toList());
        tencentMeetingMapper.batchUpdateSelective(meetingList);
    }

    /**
     * 管理端按 id + sh_id 校验会议归属，删除态视为不存在。
     */
    private ZpTencentMeeting requireMeeting(Long id, Integer shId) {
        ZpTencentMeeting meeting = tencentMeetingMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (meeting == null || Boolean.TRUE.equals(meeting.getDeleted())) {
            throw new ValidateException("腾讯会议不存在！");
        }
        return meeting;
    }


}

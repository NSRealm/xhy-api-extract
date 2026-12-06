package com.shy.db.service;

import com.shy.db.entity.ZpTencentMeeting;
import com.shy.db.vo.PageRespVo;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/4/25
 * @desc
 */
public interface TencentMeetingService {

    PageRespVo<ZpTencentMeeting> getList(Integer shId, Long subjectId, Integer type, Boolean publishStatus, Long sectionId, Integer page, Integer size);

    void create(ZpTencentMeeting meeting);

    ZpTencentMeeting getExistBySubjectId(Long subjectId, Integer type, Integer publishStatus, Long sectionId);

    /**
     * 管理端更新会议：先按 id + sh_id 校验归属，再按主键更新。
     */
    void update(ZpTencentMeeting meeting, Integer shId);

    ZpTencentMeeting getDetail(Long id, Integer shId);

    void bindingSection(List<Long> meetingIds, Long sectionId, Integer shId);
}

package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyVoteGroup;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyVoteGroupMapper extends CustomerMapper<XhyVoteGroup> {

    /**
     * 更新表决分组信息，支持空值更新
     * startTime、endTime、passLimitMin、passLimitMax 为空时更新为空值（置空=不限制），其它不为空时更新
     * 全量保存专用（null 即置空）；局部更新请走 VoteService#updateGroupSwitch，否则会清掉表决时间与赞成数区间
     * @param group 表决分组信息
     * @return 更新的记录数
     */
    int updateByIdWithNull(XhyVoteGroup group);

    /**
     * 活动表决发起时更新分组配置：起止时间、三个表决开关、应投人数。
     * <p>起止时间允许置空（与 edit 页面"开始时间可空"一致），故这里无条件写；赞成数区间不参与，避免误清。</p>
     *
     * @param group 只需 id / shId 与上述字段
     * @return 更新的记录数
     */
    int updateForActivityVote(XhyVoteGroup group);

}

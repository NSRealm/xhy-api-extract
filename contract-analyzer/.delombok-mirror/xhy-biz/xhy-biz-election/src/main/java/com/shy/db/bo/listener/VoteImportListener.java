package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dto.VoteImportDto;
import com.shy.db.entity.ZpVote;
import com.shy.db.service.VoteService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/6/17
 * @desc
 */
public class VoteImportListener extends AnalysisEventListener<VoteImportDto> {

    private final VoteService voteService;

    private final Long groupId;

    private final Integer shId;
    private final List<VoteImportDto> dtoList = new ArrayList<>();
    private Integer startRow;
    private final AtomicInteger sort;

    public VoteImportListener(VoteService voteService, Integer shId, Long groupId, Integer startRow, Integer count) {
        this.shId = shId;
        this.voteService = voteService;
        this.groupId = groupId;
        this.startRow = startRow;
        sort = new AtomicInteger(count);
    }

    @Override
    public void invoke(VoteImportDto data, AnalysisContext context) {
        if(CommonUtil.isBlank(data.getTitle())){
            throw new ValidateException("第{}行标题不能为空！", startRow);
        }else{
            List<String> titles = dtoList.stream().map(VoteImportDto::getTitle).collect(Collectors.toList());
            if(titles.contains(data.getTitle())){
                throw new ValidateException("第{}行标题重复！", startRow);
            }
            /*if(CommonUtil.isNotBlank(data.getHandSign()) && (!Objects.equals(data.getHandSign(), "是") && !Objects.equals(data.getHandSign(), "否"))){
                throw new ValidateException("第{}行是否手写签名值错误，只能为是或者否！", startRow);
            }*/
            dtoList.add(data);
        }
        startRow++;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if(CollUtil.isNotEmpty(dtoList)){
            List<ZpVote> voteList = dtoList.stream().map(e -> {
                ZpVote vote = new ZpVote();
                vote.setId(SequenceUtils.getLongSequence());
                vote.setGroupId(groupId);
                vote.setSortOrder(sort.incrementAndGet());
                vote.setTitle(e.getTitle());
                vote.setContent(e.getContent());
                vote.setShId(shId);
                //以下配置已转移至表决分组 4.7.0
                //vote.setHandSigned(Objects.equals("是", e.getHandSign()));
                //vote.setVoteLimit(e.getVoteLimit());
                return vote;
            }).collect(Collectors.toList());
            voteService.batchAdd(voteList);
        }
    }
}

package com.shy.db.service.impl;

import com.shy.db.dao.XhyNoJobLevelConfigMapper;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.service.XhyNoConfigService;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 */
@Service
public class XhyNoConfigServiceImpl implements XhyNoConfigService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyNoJobLevelConfigMapper noJobLevelConfigMapper;

    @Override
    public XhyNoJobLevelConfig findByJobLevelId(Integer shId, Integer certNoId, Integer jobLevelId){
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", certNoId)
                .andEqualTo("jobLevelId", jobLevelId).andEqualTo("deleted", false);
        return noJobLevelConfigMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyNoJobLevelConfig findByTagId(Integer shId, Integer certNoId, Long tagId){
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", certNoId)
                .andEqualTo("tagId", tagId).andEqualTo("deleted", false);
        return noJobLevelConfigMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyNoJobLevelConfig> findByNoId(Integer shId, Integer certNoId) {
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", certNoId).andEqualTo("deleted", false);
        return noJobLevelConfigMapper.selectByExample(example);
    }

    @Override
    public void batchUpdateSelective(List<XhyNoJobLevelConfig> increaseConfigList) {
        noJobLevelConfigMapper.batchUpdateSelective(increaseConfigList);
    }

    @Override
    public void deleteByNoId(Integer shId, Integer certNoId) {
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", certNoId).andEqualTo("deleted", false);

        XhyNoJobLevelConfig config = new XhyNoJobLevelConfig();
        config.setDeleted(true);
        config.setUpdateTime(new Date());

        noJobLevelConfigMapper.updateByExampleSelective(config, example);
    }

    @Override
    public void batchInsertSelective(List<XhyNoJobLevelConfig> notHasIdList) {
        noJobLevelConfigMapper.batchInsertSelective(notHasIdList);
    }

    /**
     * 根据商会id 和 主键列表查询编号关联的职级配置列表
     *
     * @param shId 商会id
     * @param ids  主键列表
     * @return 编号关联的职级配置列表
     */
    @Override
    public List<XhyNoJobLevelConfig> getNoJobLevelListByIds(Integer shId, List<Integer> ids) {
        if (shId == null || ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }

        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", ids);
        return noJobLevelConfigMapper.selectByExample(example);
    }

    @Override
    public void updateById(XhyNoJobLevelConfig theNoJobLevelConfig) {
        theNoJobLevelConfig.setUpdateTime(new Date());
        noJobLevelConfigMapper.updateByPrimaryKeySelective(theNoJobLevelConfig);
    }

    @Override
    public XhyNoJobLevelConfig selectByBranchId(Integer shId, Integer noId, Integer branchId) {
        return noJobLevelConfigMapper.selectByBranchId(shId, noId, branchId);
    }

    @Override
    public XhyNoJobLevelConfig lockByBranchId(Integer shId, Integer noId, Integer branchId) {
        return noJobLevelConfigMapper.lockByBranchId(shId, noId, branchId);
    }

    @Override
    public void insertBranchConfig(XhyNoJobLevelConfig branchConfig) {
        noJobLevelConfigMapper.insertSelective(branchConfig);
    }

}

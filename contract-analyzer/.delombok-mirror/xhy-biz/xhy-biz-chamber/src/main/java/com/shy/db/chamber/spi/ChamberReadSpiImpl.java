package com.shy.db.chamber.spi;

import com.shy.common.bo.ChamberBo;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.spi.chamber.ChamberReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChamberReadSpiImpl implements ChamberReadSpi {

    @Autowired
    private TkChamberMapper tkChamberMapper;

    @Override
    public ChamberBo getById(Integer shId) {
        if (shId == null) {
            return null;
        }
        TkChamber chamber = tkChamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            return null;
        }
        ChamberBo bo = new ChamberBo();
        BeanUtils.copyProperties(chamber, bo);
        return bo;
    }

    @Override
    public Map<Integer, ChamberBo> getByIds(List<Integer> shIds) {
        if (shIds == null || shIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Example example = new Example(TkChamber.class);
        example.createCriteria().andIn("id", shIds);
        List<TkChamber> chambers = tkChamberMapper.selectByExample(example);
        if (chambers == null || chambers.isEmpty()) {
            return Collections.emptyMap();
        }
        return chambers.stream().map(c -> {
            ChamberBo bo = new ChamberBo();
            BeanUtils.copyProperties(c, bo);
            return bo;
        }).collect(Collectors.toMap(ChamberBo::getId, e -> e, (a, b) -> a));
    }
}

package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.db.dao.ZpAdminOpLogMapper;
import com.shy.db.entity.ZpAdminOpLog;
import com.shy.db.service.AdminOpLogService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
@Service
public class AdminOpLogServiceImpl implements AdminOpLogService {

    @Autowired
    private ZpAdminOpLogMapper adminOpLogMapper;

    @Override
    public void insertLog(String username, String desc, Integer shId, Integer type, String ipAddress) {
        ZpAdminOpLog log = new ZpAdminOpLog();
        log.setOpContent(desc);
        log.setOpUser(username);
        log.setOpTime(new Date());
        log.setShId(shId);
        log.setIpAddress(ipAddress);
        log.setOpType(type);
        adminOpLogMapper.insertSelective(log);
    }

    @Override
    public Map<String, Object> getOpLogs(Integer shId, Integer type, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpAdminOpLog.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId);
        if (type != null) {
            criteria.andEqualTo("opType", type);
        }
        example.setOrderByClause("op_time desc");
        PageHelper.startPage(page, size);
        List<ZpAdminOpLog> opLogs = adminOpLogMapper.selectByExample(example);

        Map<String, Object> map = Maps.newHashMap();
        map.put("total", ((int) PageInfo.of(opLogs).getTotal()));
        map.put("list", opLogs);
        return map;
    }
}

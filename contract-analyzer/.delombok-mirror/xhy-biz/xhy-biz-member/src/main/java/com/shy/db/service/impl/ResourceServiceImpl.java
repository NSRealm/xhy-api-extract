package com.shy.db.service.impl;

import com.shy.db.dao.ZpResourceMapper;
import com.shy.db.entity.ZpResource;
import com.shy.db.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
@Service
public class ResourceServiceImpl implements ResourceService {

    @Autowired
    private ZpResourceMapper resourceMapper;

    @Override
    public List<ZpResource> getAll() {
        return resourceMapper.selectAll();
    }
}

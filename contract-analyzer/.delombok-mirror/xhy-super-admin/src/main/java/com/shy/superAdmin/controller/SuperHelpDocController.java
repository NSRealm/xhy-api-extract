package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.dao.ZpHelpDocMapper;
import com.shy.db.entity.ZpHelpDoc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/1
 */
@RestController
@RequestMapping("/superAdmin/help/doc")
public class SuperHelpDocController {

    @Autowired
    private ZpHelpDocMapper helpDocMapper;

    @PostMapping("create")
    public Object create(@RequestBody ZpHelpDoc helpDoc) {
        helpDoc.setShId(0);
        Date now = new Date();
        helpDoc.setCreateTime(now);
        helpDoc.setUpdateTime(now);
        helpDocMapper.insertSelective(helpDoc);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    public Object update(@RequestBody ZpHelpDoc helpDoc) {
        if (helpDoc.getId() == null) {
            return ResponseUtil.badArgument();
        }
        helpDoc.setUpdateTime(new Date());
        helpDocMapper.updateByPrimaryKeySelective(helpDoc);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    public Object detail(@RequestParam(defaultValue = "1") Integer type) {
        ZpHelpDoc doc = new ZpHelpDoc();
        doc.setType(type);
        ZpHelpDoc helpDoc = helpDocMapper.selectLimitOne(doc, null, null);
        return ResponseUtil.ok(helpDoc);
    }
}

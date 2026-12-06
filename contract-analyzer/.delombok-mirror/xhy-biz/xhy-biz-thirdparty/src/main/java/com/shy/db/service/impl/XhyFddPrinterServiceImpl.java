package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyFddPrinterMapper;
import com.shy.db.entity.XhyFddPrinter;
import com.shy.db.service.XhyFddPrinterService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class XhyFddPrinterServiceImpl implements XhyFddPrinterService {

    @Autowired
    private XhyFddPrinterMapper fddPrinterMapper;

    @Override
    public XhyFddPrinter getByShId(Integer shId, Boolean check) {
        ZPExample example = new ZPExample(XhyFddPrinter.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        XhyFddPrinter printer = fddPrinterMapper.selectByExampleLimitOne(example);
        if (check) {
            if (printer == null || printer.getOpen() == null || !printer.getOpen()) {
                throw new ValidateException("抱歉，您还没有开通打印服务，请联系协会易进行开通");
            }
        }
        return printer;
    }

    @Override
    public void addOrUpdatePrinter(XhyFddPrinter printer) {
        Integer shId = printer.getShId();
        if (shId == null) {
            throw new IllegalArgumentException("参数异常");
        }
        XhyFddPrinter exist = getByShId(shId, false);
        Date now = new Date();
        if (exist != null) {
            printer.setUpdateTime(now);
            fddPrinterMapper.updateByPrimaryKeySelective(printer);
        } else {
            printer.setCreateTime(now);
            printer.setUpdateTime(now);
            printer.setDeleted(false);
            fddPrinterMapper.insert(printer);
        }
    }
}

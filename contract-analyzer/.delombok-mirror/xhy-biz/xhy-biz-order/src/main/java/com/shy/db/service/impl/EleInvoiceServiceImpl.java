package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.crypto.SecureUtil;
import com.shy.common.util.AESUtil;
import com.shy.db.dao.XhyEleInvoiceInfoMapper;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.service.EleInvoiceService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;

@Service
public class EleInvoiceServiceImpl implements EleInvoiceService {

    @Autowired
    private XhyEleInvoiceInfoMapper eleInvoiceMapper;

    /**
     * 金财数科获取token时需要传输密码密文，密码使用aes加密，这个值是秘钥
     */
    private static final String AES_TEXT_KEY = "O2BEeIv399qHQNhD6aGW8R8DEj4bqHXm";

    @Override
    public Integer insertOrUpdate(XhyEleInvoiceInfo eleInvoice) {
        if (eleInvoice.getId() == null) {
            eleInvoice.setCreateTime(new Date());
            eleInvoice.setUpdateTime(new Date());
            eleInvoice.setEiPassword(getPwd(eleInvoice.getEiPassword()));
            eleInvoiceMapper.insertSelective(eleInvoice);
        } else {
            XhyEleInvoiceInfo old = eleInvoiceMapper.selectByPrimaryKey(eleInvoice.getId());
            if (!eleInvoice.getEiPassword().equals(old.getEiPassword())) {
                eleInvoice.setEiPassword(getPwd(eleInvoice.getEiPassword()));
            }
            eleInvoice.setUpdateTime(new Date());
            eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice);
        }
        return eleInvoice.getId();
    }

    @Override
    public void delete(Integer id) {
        eleInvoiceMapper.logicDeleteById(id);
    }

    @Override
    public XhyEleInvoiceInfo getByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyEleInvoiceInfo.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("openOn", 1)
                .andEqualTo("deleted", 0);
        return eleInvoiceMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateById(XhyEleInvoiceInfo eleInvoice) {
        eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice);
    }

    private String getPwd(String plaintextPassword) {
        String md5 = SecureUtil.md5(plaintextPassword);
        String base64 = AESUtil.encryptToBase64(md5, AES_TEXT_KEY);
        try {
            return URLEncoder.encode(base64, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new ValidateException("系统开小差了，请联系管理员");
        }
    }
}

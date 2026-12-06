package com.shy.db.service.impl;

import com.shy.db.dao.TkPayMchMapper;
import com.shy.db.dao.ZpCorporateAccountMapper;
import com.shy.db.entity.*;
import com.shy.db.service.PayMchService;
import com.shy.db.spi.order.PayChamberConfigProvider;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MallBookPayMchVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class PayMchServiceImpl implements PayMchService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PayMchServiceImpl.class);
    @Autowired
    private TkPayMchMapper payMchMapper;
    @Autowired
    private PayChamberConfigProvider payChamberConfigProvider;
    @Autowired
    private ZpCorporateAccountMapper corpCorporateAccountMapper;

    @Override
    public TkPayMch getByShId(Integer shId, Integer type) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.or().andEqualTo("shId", shId).andNotEqualTo("type", 4).andEqualTo("deleted", 0);
        return payMchMapper.selectByExampleLimitOne(example);
    }

    private void addOrUpdate(TkPayMch payMch) {
        TkPayMch exist = getExistByShIdAndType(payMch.getShId(), payMch.getType());
        if (exist == null) {
            addPayInfo(payMch);
        } else {
            updatePayInfo(payMch);
        }
    }

    private TkPayMch getExistByShIdAndType(Integer shId, Integer type) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", type);
        return payMchMapper.selectByExampleLimitOne(example);
    }

    @Override
    public TkPayMch getById(Integer id) {
        return payMchMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<TkPayMch> getByShId(Integer shId) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andNotEqualTo("type", 4);
        return payMchMapper.selectByExample(example);
    }

    @Override
    public TkPayMch getByMchId(String mchId) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.or().andEqualTo("mchId", mchId).andEqualTo("deleted", 0);
        return payMchMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<ZpCorporateAccount> getCorporateAccount(Integer shId) {
        ZPExample example = new ZPExample(ZpCorporateAccount.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return corpCorporateAccountMapper.selectByExample(example);
    }

    /**
     * 根据 offlineAccountId 和 协会 id 查询线下对公账户
     *
     * @param shId             商会id
     * @param offlineAccountId 线下账户的 id 0 表示 全部
     */
    @Override
    public List<ZpCorporateAccount> getCorporateAccountById(Integer shId, Integer offlineAccountId) {
        ZPExample example = new ZPExample(ZpCorporateAccount.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (offlineAccountId != null && offlineAccountId != 0) {
            example.and().andEqualTo("id", offlineAccountId);
        }
        return corpCorporateAccountMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCorporateAccount(List<ZpCorporateAccount> account) {
        List<Integer> ids = account.stream().map(ZpCorporateAccount::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Integer shId = account.get(0).getShId();
        if (!ids.isEmpty()) {
            ZPExample example = new ZPExample(ZpCorporateAccount.class);
            example.or().andEqualTo("shId", shId).andNotIn("id", ids);
            ZpCorporateAccount record = new ZpCorporateAccount();
            record.setDeleted(true);
            corpCorporateAccountMapper.updateByExampleSelective(record, example);
        }
        for (ZpCorporateAccount corporateAccount : account) {
            if (corporateAccount.getId() != null) {
                corporateAccount.setUpdateTime(new Date());
                corpCorporateAccountMapper.updateByPrimaryKey(corporateAccount);
            } else {
                corporateAccount.setCreateTime(new Date());
                corporateAccount.setUpdateTime(new Date());
                corpCorporateAccountMapper.insertSelective(corporateAccount);
            }
        }
    }

    /**
     * 获取分账账户信息
     *
     * @param shId 商会id
     */
    @Override
    public MallBookPayMchVo getMBPayInfo(Integer shId) {
        MallBookPayMchVo mchVo = new MallBookPayMchVo();
        TkPayMch mainAccount = getByShId(shId, 3);
        List<TkPayMch> subAccounts = getMBSubAccounts(shId);
        mchVo.setMainAccount(mainAccount);
        mchVo.setSubAccounts(subAccounts);
        return mchVo;
    }

    @Override
    public List<TkPayMch> getByIds(Integer shId, List<Integer> payMchIds) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", payMchIds);
        return payMchMapper.selectByExample(example);
    }

    @Override
    public void addPayInfo(TkPayMch payMch) {
        // appid 由 chamber 域经 SPI 提供，支付核心不再反向依赖商会表
        payMch.setAppid(payChamberConfigProvider.getAppId(payMch.getShId()));
        payMch.setCreateTime(new Date());
        payMch.setUpdateTime(new Date());
        payMchMapper.insertSelective(payMch);
    }

    @Override
    public void updatePayInfo(TkPayMch payMch) {
        payMch.setUpdateTime(new Date());
        // appid 由 chamber 域经 SPI 提供，支付核心不再反向依赖商会表
        payMch.setAppid(payChamberConfigProvider.getAppId(payMch.getShId()));
        payMchMapper.updateByPrimaryKeySelective(payMch);
    }

    @Override
    public void delete(Integer id) {
        payMchMapper.logicDeleteById(id);
    }

    /**
     * 获取某个协会 所有的分账子商户
     *
     * @param shId 商会id
     */
    public List<TkPayMch> getMBSubAccounts(Integer shId) {
        ZPExample example = new ZPExample(TkPayMch.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", 4).andEqualTo("deleted", 0);
        return payMchMapper.selectByExample(example);
    }
}

package com.shy.db.service;

import com.shy.common.prop.WxPayProperties;
import com.shy.db.entity.TkPayMch;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.ZpCorporateAccount;
import com.shy.db.vo.MallBookPayMchVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface PayMchService {

    TkPayMch getByShId(Integer shId, Integer type);

    TkPayMch getById(Integer id);

    List<TkPayMch> getByShId(Integer shId);

    TkPayMch getByMchId(String mchId);

    List<ZpCorporateAccount> getCorporateAccount(Integer shId);

    List<ZpCorporateAccount> getCorporateAccountById(Integer shId, Integer offlineAccountId);

    void saveCorporateAccount(List<ZpCorporateAccount> account);

    MallBookPayMchVo getMBPayInfo(Integer shId);

    List<TkPayMch> getByIds(Integer shId, List<Integer> payMchIds);

    void addPayInfo(TkPayMch payMch);

    void updatePayInfo(TkPayMch payMch);

    void delete(Integer id);
}

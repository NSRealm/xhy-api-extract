package com.shy.db.dao;

import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkChamber;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface TkChamberMapper extends CustomerMapper<TkChamber> {

    void reduceChamberSmsNumber(@Param("shId") Integer shId, @Param("num") int num);

    int updateChamberCloseSms(@Param("shId") Integer shId, @Param("closeSms") String closeSms);

    String selectCloseSmsByShId(Integer id);

    List<Integer> selectAllShId();

//    void updateSDLimit(@Param("shId") Integer shId, @Param("supplyLimit") Integer supplyLimit, @Param("demandLimit") Integer demandLimit);

    List<ZpSmsRecordForSend> getMemberInfoList(@Param("shIds") String shIds, @Param("lunarDate") String lunarDate);

    /**
     * 有会籍的在任任职人员中，生日与当前日（阳历/阴历）匹配的短信发送名单，字段形态与 {@link #getMemberInfoList} 一致。
     */
    List<ZpSmsRecordForSend> getOfferHolderBirthdaySmsList(@Param("shIds") String shIds, @Param("lunarDate") String lunarDate);

    TkChamber getSecretWithMinaVersion(Integer shId);

    List<TkChamber> getChamberList(@Param("chamberName") String chamberName, @Param("chamberId") Integer chamberId,
                                   @Param("saleId") Long saleId, @Param("cooperateStatus") Boolean cooperateStatus,
                                   @Param("beforeContractExpireTime") Date beforeContractExpireTime, @Param("supportUserId") Long supportUserId,
                                   @Param("siteTransport") Boolean siteTransport, @Param("filings") Boolean filings, @Param("buildStatus") Boolean buildStatus
            , @Param("sortBy") String sortBy);

    List<TkChamber> getChamberListWithLimit(@Param("chamberName") String chamberName, @Param("cooperateStatus") Boolean cooperateStatus);
}

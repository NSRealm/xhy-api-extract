package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.vo.ReceiptVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpReceiptMessageMapper extends CustomerMapper<ZpReceiptMessage> {

    List<ReceiptVO> getUserByMessageAndType(@Param("shId") Integer shId, @Param("receiptId") Long receiptId, @Param("readStatus") Integer readStatus,
                                            @Param("keyword") String keyword);
}
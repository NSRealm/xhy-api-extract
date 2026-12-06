package com.shy.db.spi.member;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 消息分组用户编排 SPI（member 域实现），供 message 域调用，避免 message 依赖 member 用户/表单实现。
 */
public interface MessageGroupUserSpi {

    /**
     * @return 含 list、total 的展示结构（list 元素为回执发送用户 VO）
     */
    Map<String, Object> buildGroupUsersView(Integer shId, List<MessageGroupUserRowBo> groupUsers);

    /**
     * 从 Excel 解析并落库用户后，返回分组导入预览列表。
     */
    List<?> importUsersFromExcel(InputStream excelStream, Integer shId) throws IOException;
}

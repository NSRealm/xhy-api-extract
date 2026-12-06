package com.shy.db.spi.form;

import com.shy.common.dto.SingleFieldAnswer;

/**
 * SPI for updating business field answers across domains.
 * Implemented by member module to allow practitioner module
 * to clear field answers without circular dependency.
 */
public interface BizFieldAnswerSpi {

    void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit);
}

package com.shy.db.vo;

import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;

public class ProcessAuditResultVo {
    private XhyProcessNode nextNode;
    private XhyProcessLog processLog;

    public void setNextNode(final XhyProcessNode nextNode) {
        this.nextNode = nextNode;
    }

    public void setProcessLog(final XhyProcessLog processLog) {
        this.processLog = processLog;
    }

    public XhyProcessNode getNextNode() {
        return this.nextNode;
    }

    public XhyProcessLog getProcessLog() {
        return this.processLog;
    }
}

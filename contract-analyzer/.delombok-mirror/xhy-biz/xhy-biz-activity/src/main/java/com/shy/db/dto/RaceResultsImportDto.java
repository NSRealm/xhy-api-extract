package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.util.Objects;

public class RaceResultsImportDto implements Serializable {
    @ExcelProperty("号码布")
    private String scanCode;
    @ExcelProperty("参赛项目")
    private String agendaName;
    @ExcelProperty("比赛成绩")
    private String result;
    @ExcelProperty("名次奖项")
    private String prize;
    @ExcelIgnore
    private Long agendaUserId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceResultsImportDto that = (RaceResultsImportDto) o;
        return Objects.equals(scanCode, that.scanCode) && Objects.equals(agendaName, that.agendaName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scanCode, agendaName);
    }

    public RaceResultsImportDto() {
    }

    public String getScanCode() {
        return this.scanCode;
    }

    public String getAgendaName() {
        return this.agendaName;
    }

    public String getResult() {
        return this.result;
    }

    public String getPrize() {
        return this.prize;
    }

    public Long getAgendaUserId() {
        return this.agendaUserId;
    }

    public void setScanCode(final String scanCode) {
        this.scanCode = scanCode;
    }

    public void setAgendaName(final String agendaName) {
        this.agendaName = agendaName;
    }

    public void setResult(final String result) {
        this.result = result;
    }

    public void setPrize(final String prize) {
        this.prize = prize;
    }

    public void setAgendaUserId(final Long agendaUserId) {
        this.agendaUserId = agendaUserId;
    }

    @Override
    public String toString() {
        return "RaceResultsImportDto(scanCode=" + this.getScanCode() + ", agendaName=" + this.getAgendaName() + ", result=" + this.getResult() + ", prize=" + this.getPrize() + ", agendaUserId=" + this.getAgendaUserId() + ")";
    }
}

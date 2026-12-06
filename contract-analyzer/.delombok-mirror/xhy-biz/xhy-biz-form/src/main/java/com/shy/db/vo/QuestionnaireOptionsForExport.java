package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;

@ColumnWidth(25)
@ContentRowHeight(14)
public class QuestionnaireOptionsForExport {

    @ExcelProperty("选项")
    private String option;

    @ExcelProperty("次数")
    private Integer selectCount;

    @ExcelProperty("百分比")
    private String percentage;

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public Integer getSelectCount() {
        return selectCount;
    }

    public void setSelectCount(Integer selectCount) {
        this.selectCount = selectCount;
    }

    public String getPercentage() {
        return percentage;
    }

    public void setPercentage(String percentage) {
        this.percentage = percentage;
    }

}

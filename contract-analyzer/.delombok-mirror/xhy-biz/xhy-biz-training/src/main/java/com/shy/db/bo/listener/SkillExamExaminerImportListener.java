package com.shy.db.bo.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelAnalysisStopException;
import com.shy.db.dto.SkillExamExaminerImportRow;

import java.util.ArrayList;
import java.util.List;

/**
 * 考评员导入监听器：按行收集，行数超过上限立即中断解析（不读完整个大文件）
 */
public class SkillExamExaminerImportListener extends AnalysisEventListener<SkillExamExaminerImportRow> {

    private final List<SkillExamExaminerImportRow> rows = new ArrayList<>();

    private final int maxRows;

    /**
     * 是否因超过行数上限被主动中断
     */
    private boolean overLimit;

    public SkillExamExaminerImportListener(int maxRows) {
        this.maxRows = maxRows;
    }

    @Override
    public void invoke(SkillExamExaminerImportRow data, AnalysisContext context) {
        if (rows.size() >= maxRows) {
            overLimit = true;
            // EasyExcel 4.x 提前结束读取的约定异常，由调用方捕获后转成业务提示
            throw new ExcelAnalysisStopException();
        }
        rows.add(data);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 无需收尾处理
    }

    public List<SkillExamExaminerImportRow> getRows() {
        return rows;
    }

    public boolean isOverLimit() {
        return overLimit;
    }
}

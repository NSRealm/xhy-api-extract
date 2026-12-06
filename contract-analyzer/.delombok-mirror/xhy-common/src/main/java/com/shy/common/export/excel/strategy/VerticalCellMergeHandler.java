package com.shy.common.export.excel.strategy;

import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

/**
 * 按给定区域纵向合并。每项为 [数据行起, 数据行止, 列]，数据行从 0 起，不含表头。
 */
public class VerticalCellMergeHandler implements CellWriteHandler {

    private final List<int[]> ranges;
    private final int dataStartRowIndex;
    private boolean merged;

    public VerticalCellMergeHandler(List<int[]> ranges, int dataStartRowIndex) {
        this.ranges = ranges;
        this.dataStartRowIndex = dataStartRowIndex;
    }

    @Override
    public void afterCellDispose(CellWriteHandlerContext context) {
        if (merged || ranges == null || ranges.isEmpty()) {
            return;
        }
        merged = true;
        Sheet sheet = context.getWriteSheetHolder().getSheet();
        for (int[] range : ranges) {
            if (range == null || range.length < 3 || range[1] <= range[0]) {
                continue;
            }
            sheet.addMergedRegion(new CellRangeAddress(
                    dataStartRowIndex + range[0], dataStartRowIndex + range[1], range[2], range[2]));
        }
    }
}

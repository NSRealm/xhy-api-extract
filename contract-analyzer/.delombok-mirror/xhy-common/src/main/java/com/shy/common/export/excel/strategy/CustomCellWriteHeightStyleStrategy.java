package com.shy.common.export.excel.strategy;

import com.alibaba.excel.write.style.row.AbstractRowHeightStyleStrategy;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;

import java.util.Iterator;

/**
 * @author lxl
 * @Description 自适应行高
 * @createTime 2026年01月29日 10:33:00
 */
public class CustomCellWriteHeightStyleStrategy extends AbstractRowHeightStyleStrategy {

    private static final Integer DEFAULT_HEIGHT = 360;

    @Override
    protected void setHeadColumnHeight(Row row, int relativeRowIndex) {
        row.setHeight((short) (getRowHeight(row) * DEFAULT_HEIGHT));
    }

    private int getRowHeight(Row row) {
        int maxHeight = 1;
        Iterator<Cell> cellIterator = row.cellIterator();
        if (!cellIterator.hasNext()) {
            return maxHeight;
        }
        // 默认为 1行高度
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            if (cell.getCellType() == CellType.STRING) {
                if (cell.getStringCellValue().contains("\n")) {
                    int length = cell.getStringCellValue().split("\n").length;
                    maxHeight = Math.max(maxHeight, length);
                }
            }
        }
        return maxHeight;
    }

    @Override
    protected void setContentColumnHeight(Row row, int relativeRowIndex) {
        row.setHeight((short) (getRowHeight(row) * DEFAULT_HEIGHT));
    }
}

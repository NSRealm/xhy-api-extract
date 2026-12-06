package com.shy.db.bo;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import org.apache.poi.ss.usermodel.DateUtil;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 时间转换 将数字类型 或者字符串类型的时间 转为统一的 yyyy-MM-dd
 */
public class LocalDateConverter implements Converter<Date> {

    @Override
    public Class<Date> supportJavaTypeKey() {
        return Date.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Date convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
        if (null == cellData) {
            return null;
        }
        Date result = null;
        if (cellData.getType() == CellDataTypeEnum.NUMBER) {
            if (contentProperty == null || contentProperty.getDateTimeFormatProperty() == null) {
                java.util.Date date = DateUtil.getJavaDate(cellData.getNumberValue().doubleValue(),
                        globalConfiguration.getUse1904windowing(), null);
                result = new Date(date.getTime());
            } else {
                java.util.Date date = DateUtil.getJavaDate(cellData.getNumberValue().doubleValue(),
                        contentProperty.getDateTimeFormatProperty().getUse1904windowing(), null);
                result = new Date(date.getTime());
            }
        }
        if (cellData.getType() == CellDataTypeEnum.STRING) {
            String value = cellData.getStringValue();
            if (value.contains("-")) {
                try {
                    LocalDate localDate = LocalDate.parse(cellData.getStringValue());
                    result = Date.valueOf(localDate);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (value.contains("/")) {
                try {
                    LocalDate localDate = LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy/MM/dd"));
                    result = Date.valueOf(localDate);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return result;
    }

    @Override
    public WriteCellData<?> convertToExcelData(Date value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        return new WriteCellData<>(value.toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }
}



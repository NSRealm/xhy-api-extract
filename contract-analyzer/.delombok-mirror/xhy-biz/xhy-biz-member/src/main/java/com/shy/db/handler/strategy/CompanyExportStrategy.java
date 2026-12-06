package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.CompanyExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class CompanyExportStrategy implements ExportTaskStrategy {
    @Autowired
    private MemberUserService MemberUserService;



    @Resource
    private UserService userService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        CompanyExportDto companyExportDto = JsonUtils.jsonToPojo(task.getReqParams(), CompanyExportDto.class);
        AssertUtils.error(companyExportDto == null, "参数错误");
        return MemberUserService.exportCompanyList(companyExportDto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.COMPANY_EXPORT.getType();
    }
}

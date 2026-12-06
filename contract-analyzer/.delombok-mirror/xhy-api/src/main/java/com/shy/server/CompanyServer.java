package com.shy.server;

import com.shy.common.bo.CompanyBo;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.CompanyService;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/server/company")
public class CompanyServer {

    @Resource
    private CompanyService companyService;

    @GetMapping("/checkCompanyIsExist")
    public Object checkCompanyIsExist(@RequestParam Integer shId, @RequestParam String companyName) {
        XhyCompany company = companyService.getExistByCompanyName(shId, companyName);
        return company != null;
    }

    @PostMapping("/insert")
    public void insert(@RequestBody CompanyBo companyBo) {
        XhyCompany company = new XhyCompany();
        BeanUtils.copyProperties(companyBo, company);
        companyService.insert(company);
    }

    @GetMapping("/getCompanyByIds")
    public List<XhyCompany> getCompanyByIds(@RequestParam Integer shId, @RequestParam List<Long> companyIds) {
        return companyService.findByIds(companyIds);
    }


}

package com.shy.server;

import com.shy.common.bo.ChamberBo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server/chamber")
public class ChamberServer {

    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private ChamberBranchService chamberBranchService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private StatisticsReportTemporaryService statisticsReportService;
    @Resource
    private AdminOpLogService adminOpLogService;
    @Resource
    private WxOpenFansService wxOpenFansService;
    @Resource
    private CacheService cacheService;

    @GetMapping("/getAll")
    List<TkChamber> getAll(){
        return chamberService.findAll();
    }

    @PostMapping("removeCache")
    void removeCache(@RequestParam Integer shId, @RequestParam String key) {
        cacheService.removeCache(shId, key);
    }

    @GetMapping("getById")
    TkChamber getById(@RequestParam Integer shId){
        return chamberService.findById(shId);
    }

    @GetMapping("getProcessConfig")
    XhyGlobalProcessConfig getProcessConfig(@RequestParam Integer shId){
        return processTemplateService.getProcessConfig(shId);
    }

    @GetMapping("getGlobalConfig")
    XhyGlobalConfig getGlobalConfig(@RequestParam Integer shId){
        return chamberConfigService.getGlobalConfig(shId);
    }

    @GetMapping("getBranchName")
    Map<Integer, String> getBranchName(@RequestParam Integer shId){
        return chamberBranchService.getBranchMap(shId, true);
    }

    @GetMapping("getShIdByChamberName")
    List<Integer> getShIdByChamberName(@RequestParam String chamberName){
        return chamberService.getShIdByChamberName(chamberName);
    }

    @GetMapping("getChamberByIds")
    Map<Integer, TkChamber> getChamberByIds(@RequestParam List<Integer> shIds){
        return chamberService.getNameByIds(shIds);
    }

    @GetMapping("getChamberBranchesWithoutSettle")
    List<TkChamberBranch> getChamberBranchesWithoutSettle(@RequestParam Integer shId){
        return chamberBranchService.getChamberBranchesWithoutSettle(shId);
    }

    @GetMapping("getMinaStyleConfig")
    XhyMinaStyleConfig getMinaStyleConfig(@RequestParam Integer shId){
        return chamberConfigService.getMinaStyleConfig(shId);
    }

    @PostMapping("addStatisticsReportTemporaryByShId")
    void addStatisticsReportTemporaryByShId(Integer shId, int type){
        statisticsReportService.addStatisticsReportTemporaryByShId(shId, type);
    }

    @PostMapping("insertLog")
    void insertLog(String username, String desc, Integer shId, Integer type, String ipAddress){
        adminOpLogService.insertLog(username, desc, shId, type, ipAddress);
    }

    @PostMapping("addOrUpdateChamberVersion")
    void addOrUpdateChamberVersion(@RequestParam Integer id, @RequestParam(required = false) String wxVersion){
        chamberService.addOrUpdateChamberVersion(id, wxVersion);
    }

    @PostMapping("updateByMinaStatus")
    void updateByMinaStatus(@RequestParam Integer id, @RequestParam Integer status){
        chamberService.updateByMinaStatus(id, status);
    }

    @GetMapping("getAuthAppIds")
    List<String> getAuthAppIds(@RequestParam Integer shId){
        return wxOpenFansService.getAuthByShId(shId);
    }

    /**
     * 根据名称、销售id、技术支持id 获取关联的协会id
     * @param chamberName
     * @param saleId
     * @param supportId
     * @return
     */
    @GetMapping("/getRelationShIds")
    List<Integer> getRelationShIds(@RequestParam(required = false) String chamberName,
                                    @RequestParam(defaultValue = "0") Long saleId,
                                    @RequestParam(defaultValue = "0") Long supportId){
        return chamberService.getRelationShIds(chamberName, saleId, supportId);
    }

}

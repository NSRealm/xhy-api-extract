package com.shy.common.client;

import com.shy.common.bo.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "chamberClient", path = "/server/chamber")
public interface ChamberClient {

    @GetMapping("getById")
    ChamberBo getById(@RequestParam Integer shId);

    @GetMapping("getProcessConfig")
    ProcessConfigBo getProcessConfig(@RequestParam Integer shId);

    @GetMapping("getGlobalConfig")
    GlobalConfigBo getGlobalConfig(@RequestParam Integer shId);

    @GetMapping("getBranchName")
    Map<Integer, String> getBranchName(@RequestParam Integer shId);

    @GetMapping("getShIdByChamberName")
    List<Integer> getShIdByChamberName(@RequestParam String chamberName);

    @GetMapping("getChamberByIds")
    Map<Integer, ChamberBo> getChamberByIds(@RequestParam List<Integer> shIds);

    @GetMapping("getChamberBranchesWithoutSettle")
    List<ChamberBranchBo> getChamberBranchesWithoutSettle(@RequestParam Integer shId);

    @GetMapping("getMinaStyleConfig")
    MinaStyleConfigBo getMinaStyleConfig(@RequestParam Integer shId);

    @PostMapping("addStatisticsReportTemporaryByShId")
    void addStatisticsReportTemporaryByShId(@RequestParam Integer shId, @RequestParam int type);

    @PostMapping("insertLog")
    void insertLog(@RequestParam String username, @RequestParam String desc, @RequestParam Integer shId, @RequestParam Integer type, @RequestParam String ipAddress);

    @PostMapping("addOrUpdateChamberVersion")
    void addOrUpdateChamberVersion(@RequestParam Integer id, @RequestParam(required = false) String wxVersion);

    @PostMapping("updateByMinaStatus")
    void updateByMinaStatus(@RequestParam Integer id, @RequestParam Integer status);

    @GetMapping("getAuthAppIds")
    List<String> getAuthAppIds(@RequestParam Integer shId);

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
                                   @RequestParam(defaultValue = "0") Long supportId);

    @GetMapping("/getAll")
    List<ChamberBo> getAll();

    @PostMapping("removeCache")
    void removeCache(@RequestParam Integer shId, @RequestParam String key);
}

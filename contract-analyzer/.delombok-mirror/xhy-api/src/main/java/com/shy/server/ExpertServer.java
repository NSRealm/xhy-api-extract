package com.shy.server;

import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.ExpertSearchBo;
import com.shy.db.service.ExpertService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/server/expert")
public class ExpertServer {

    @Autowired
    private ExpertService expertService;

    @PostMapping("list")
    @Operation(summary = "专家库列表")
    public Map<String, Object> list(@RequestBody ExpertSearchBo expertSearchBo, @RequestParam Long userId) {
        return expertService.getListWithFields(expertSearchBo, userId);
    }

}

package com.shy.server;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpPeriodical;
import com.shy.db.service.PeriodicalService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/server/periodical")
public class PeriodicalServer {

    @Resource
    private PeriodicalService periodicalService;

    @PostMapping("/updatePdfImages")
    public void updatePdfImages(@RequestParam Long periodicalId,@RequestBody Map<String, String> img) {
        ZpPeriodical periodical = new ZpPeriodical();
        periodical.setId(periodicalId);
        periodical.setPdfImg(img.get("img"));
        periodical.setUpdateTime(new Date());
        periodicalService.updateRecord(periodical);
    }

}

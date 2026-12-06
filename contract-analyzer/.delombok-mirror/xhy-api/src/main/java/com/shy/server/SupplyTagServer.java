package com.shy.server;

import com.shy.common.bo.EntityTrans;
import com.shy.common.bo.SupplyTagBo;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ClassificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 跨服务 Feign 入口（对外契约不变：URL 与 SupplyTagBo 字段保持原样）。
 * <p>
 * 历史返回的是 zp_supply_tag 数据，迁移后底层切到 xhy_classification.type=19/20/21/22，
 * 通过 {@link SupplyTypeMapper#toClientType(Integer)} 把存储 type 还原成
 * 客户端 type（0/1/2/3），其它字段 BeanUtils 直接拷贝，跨服务调用方零感知。
 */
@RestController
@RequestMapping("/server/supplyTag")
public class SupplyTagServer {

    @Resource
    private ClassificationService classificationService;
    @Resource
    private EntityTrans entityTrans;

    @GetMapping("/findByIds")
    public Object findByIds(@RequestParam Integer shId, @RequestParam List<Integer> ids) {
        List<XhyClassification> tags = classificationService.getByIds(shId, ids);
        List<SupplyTagBo> bos = entityTrans.listTrans(tags, SupplyTagBo.class);
        // 把存储 type (19/20/21/22) 还原为客户端 type (0/1/2/3)
        if (bos != null) {
            for (SupplyTagBo bo : bos) {
                bo.setType(SupplyTypeMapper.toClientType(bo.getType()));
            }
        }
        return bos;
    }

}

package com.shy.db.context;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 获取动态表头的表单字段
 * @createTime 2026年05月12日 15:35:00
 * <p>
 * 收集时机改为「容器刷新完成后」（原 ApplicationContextAware.setApplicationContext 时机过早）：
 * getBeansOfType 会在调用点当场创建 Handler Bean，而此时部分 Handler 的依赖仍在创建中，
 * 创建失败会被 Spring 静默跳过，导致 handlerMap 缺项（表现为"不支持该列表类型"）；
 * 刷新后收集时所有单例都已就绪，且 Handler 仍是启动即建的单例，运行期行为不变
 * （xhy Bean 循环依赖治理 #4049）。
 */
@Component
public class ListColumnFormHandlerContext implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ListColumnFormHandlerContext.class);
    @Autowired
    private FormService formService;
    /**
     * 列表类型 -> Handler（容器刷新完成后填充）
     */
    private final Map<ListColumnTypeEnum, ListColumnFormHandler> handlerMap = new ConcurrentHashMap<>();
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // 会拿到不全的 Handler 快照（看到过 6/7/8/11 逐步增长的过程）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        Map<String, ListColumnFormHandler> beans = applicationContext.getBeansOfType(ListColumnFormHandler.class);
        handlerMap.clear();
        for (Map.Entry<String, ListColumnFormHandler> entry : beans.entrySet()) {
            ListColumnFormHandler listColumnFormHandler = entry.getValue();
            for (ListColumnTypeEnum listColumnTypeEnum : listColumnFormHandler.getListType()) {
                handlerMap.put(listColumnTypeEnum, listColumnFormHandler);
            }
        }
        log.info("ListColumnFormHandlerContext 初始化完成，共注册 {} 个列表类型（{} 个 Handler）", handlerMap.size(), beans.size());
    }

    public List<FormFieldBo> getColumnFormFields(ListColumnTypeEnum columnTypeEnum, Integer shId, Integer subType, Long subjectId, Integer signUpType) {
        if (!handlerMap.containsKey(columnTypeEnum)) {
            throw new BizException("不支持该列表类型");
        }
        if (columnTypeEnum.needReturnFields()) {
            return handlerMap.get(columnTypeEnum).getColumnFormFields(shId, subjectId, subType, signUpType);
        }
        List<Long> columnFormIds = handlerMap.get(columnTypeEnum).getColumnFormIds(shId, subjectId, subType, signUpType);
        List<XhyFormField> fields = formService.getFieldsByFormIdsWithoutMultiPageField(shId, columnFormIds, false);
        return fields.stream().map(XhyFormField::trans2Bo).sorted(Comparator.comparing(FormFieldBo::getFormId).thenComparing(FormFieldBo::getPageId).thenComparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
    }
}

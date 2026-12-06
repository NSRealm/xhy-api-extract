package com.shy.common.bo;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class EntityTrans {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EntityTrans.class);

    public <T1, T2> List<T2> listTrans(List<T1> source, Class<T2> type) {
        List<T2> targets = new ArrayList<>();
        for (T1 t : source) {
            targets.add(trans(t, type));
        }
        return targets;
    }

    public <T1, T2> T2 trans(T1 t, Class<T2> type) {
        try {
            if (t != null) {
                T2 k = type.newInstance();
                BeanUtils.copyProperties(t, k);
                return k;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }
}

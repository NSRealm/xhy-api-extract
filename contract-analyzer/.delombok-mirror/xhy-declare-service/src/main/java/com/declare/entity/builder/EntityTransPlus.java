package com.declare.entity.builder;

import com.declare.entity.common.XhyPage;
import com.shy.common.bo.EntityTrans;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EntityTransPlus extends EntityTrans {

    public <T1, T2> XhyPage<T2> pageTrans(XhyPage<T1> source, Class<T2> type){
        XhyPage<T2> target = new XhyPage<>();
        List<T1> sourceList = source.getRecords();
        if(sourceList != null && !sourceList.isEmpty()){
            BeanUtils.copyProperties(source, target);
            target.setRecords(listTrans(sourceList, type));
        }
        return target;
    }

}

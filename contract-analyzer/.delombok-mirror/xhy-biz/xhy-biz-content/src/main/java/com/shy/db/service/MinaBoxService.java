package com.shy.db.service;

import com.shy.db.entity.ZpMinaBox;
import com.shy.db.entity.ZpMinaBoxCategory;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/16
 */
public interface MinaBoxService {

    void createBox(ZpMinaBox box);

    void updateBox(ZpMinaBox box);

    void updateBox(ZpMinaBox box, Integer shId);

    List<ZpMinaBox> getList(Integer shId, Integer iconId, Boolean online, Integer categoryId);

    void delete(Integer boxId);

    void delete(Integer boxId, Integer shId);

    void move(Integer boxId, Integer upDown);

    void move(Integer boxId, Integer upDown, Integer shId);

    void createBoxCategory(ZpMinaBoxCategory category);

    void updateBoxCategory(ZpMinaBoxCategory category);

    void updateBoxCategory(ZpMinaBoxCategory category, Integer shId);

    List<ZpMinaBoxCategory> getCategoryList(Integer shId);

    List<ZpMinaBoxCategory> getAllList(Integer shId, Integer iconId);
}

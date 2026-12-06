package com.shy.db.service;

import com.shy.db.dto.HomeIconDto;
import com.shy.db.entity.XhyHomeIcon;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/19
 */
public interface HomeIconService {

    List<XhyHomeIcon> getList(Integer shId, Integer location, Long subjectId);

    void update(HomeIconDto record);

    void update(HomeIconDto record, Integer shId);

    void submit(List<XhyHomeIcon> record);

    void create(HomeIconDto homeIcon);

    void delete(Integer id);

    void delete(Integer id, Integer shId);

    void move(Integer id, Integer type);

    void move(Integer id, Integer type, Integer shId);

    String resetImg(String typeName, Integer id);

    String resetImg(String typeName, Integer id, Integer shId);

    void batchInsert(List<XhyHomeIcon> iconList);

    /**
     * 把一个主体的工具栏项整批复制到另一个主体下（活动工具栏 location=3 ↔ 活动模板工具栏 location=8）。
     * 用于：套用模板建活动、从活动生成模板、复制活动。
     * <p>
     * 两条约定：
     * ① 容器类项（收纳盒 utilBox、小程序盒子 minaBox）不复制——它们的内容分别挂在
     * {@code location=盒id} 的行与 {@code zp_mina_box.icon_id} 上，只复制容器行会得到空容器；
     * ② 调用方须保证目标主体的工具栏为空，本方法只追加、不清空（清空会误删）。
     * <p>
     * 方法名用 add 前缀：内部会写库，必须路由到主库。
     *
     * @param shId          协会 id，源与目标必须同协会
     * @param fromLocation  源工具栏位置，如 3=活动工具栏、8=活动模板工具栏
     * @param fromSubjectId 源主体 id（活动 id 或模板 id）
     * @param toLocation    目标工具栏位置
     * @param toSubjectId   目标主体 id
     */
    void addToolbarCopy(Integer shId, Integer fromLocation, Long fromSubjectId,
                        Integer toLocation, Long toSubjectId);

    /**
     * 按主体软删某个位置的工具栏项（活动模板删除时清理它的工具栏，避免留下无主数据）。
     * 方法名用 del 前缀：内部会写库。
     *
     * @param shId      协会 id
     * @param location  工具栏位置
     * @param subjectId 主体 id（活动 id 或模板 id）
     */
    void deleteToolbarBySubject(Integer shId, Integer location, Long subjectId);


    void deleteByShId(Integer destShId);

    List<XhyHomeIcon> getStorageList(Integer shId, Integer location, Long subjectId);

    Integer getBindingCategory(Integer boxId);

    Integer getBindingCategory(Integer boxId, Integer shId);

    void bindingCategorySn(Integer boxId, Integer categorySn);

    void bindingCategorySn(Integer boxId, Integer categorySn, Integer shId);

    XhyHomeIcon getById(Integer id, Integer shId);
}

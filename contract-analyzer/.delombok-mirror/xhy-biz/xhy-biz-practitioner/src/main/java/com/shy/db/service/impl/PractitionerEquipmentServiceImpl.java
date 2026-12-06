package com.shy.db.service.impl;

import com.shy.common.dto.bizForm.PractitionerEquipmentItem;
import com.shy.common.enums.PractitionerEquipmentVerificationStatusEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyPractitionerEquipmentMapper;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dto.PractitionerEquipmentDto;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerEquipment;
import com.shy.db.service.PractitionerEquipmentService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.PractitionerEquipmentVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PractitionerEquipmentServiceImpl implements PractitionerEquipmentService {

    private final XhyPractitionerEquipmentMapper equipmentMapper;
    private final XhyPractitionerMapper practitionerMapper;

    public PractitionerEquipmentServiceImpl(XhyPractitionerEquipmentMapper equipmentMapper,
                                            XhyPractitionerMapper practitionerMapper) {
        this.equipmentMapper = equipmentMapper;
        this.practitionerMapper = practitionerMapper;
    }

    @Override
    public List<PractitionerEquipmentVo> list(Integer shId, Long practitionerId) {
        AssertUtils.error(shId == null || practitionerId == null, "参数不能为空");
        validatePractitioner(shId, practitionerId);

        ZPExample example = new ZPExample(XhyPractitionerEquipment.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("practitionerId", practitionerId)
                .andEqualTo("deleted", false);
        example.setOrderByClause(" id asc ");
        List<XhyPractitionerEquipment> equipmentList = equipmentMapper.selectByExample(example);
        if (equipmentList == null || equipmentList.isEmpty()) {
            return Collections.emptyList();
        }
        return equipmentList.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsert(PractitionerEquipmentDto dto) {
        AssertUtils.error(dto.getShId() == null, "shId不能为空");
        PractitionerEquipmentVerificationStatusEnum.validate(dto.getVerificationStatus());
        AssertUtils.error(StringUtils.isBlank(dto.getEquipmentName()), "仪器设备名称不能为空");

        int quantity = dto.getQuantity() == null ? 1 : dto.getQuantity();
        AssertUtils.error(quantity < 1, "数量不能小于1");

        Date now = new Date();
        if (dto.getId() == null) {
            AssertUtils.error(dto.getPractitionerId() == null, "practitionerId不能为空");
            validatePractitioner(dto.getShId(), dto.getPractitionerId());

            XhyPractitionerEquipment equipment = new XhyPractitionerEquipment();
            equipment.setId(SequenceUtils.getLongSequence());
            equipment.setShId(dto.getShId());
            equipment.setPractitionerId(dto.getPractitionerId());
            equipment.setEquipmentName(StringUtils.trimToEmpty(dto.getEquipmentName()));
            equipment.setSpecModel(StringUtils.trimToNull(dto.getSpecModel()));
            equipment.setEquipmentNo(StringUtils.trimToNull(dto.getEquipmentNo()));
            equipment.setQuantity(quantity);
            equipment.setVerificationStatus(dto.getVerificationStatus());
            equipment.setRemark(StringUtils.trimToNull(dto.getRemark()));
            equipment.setCreateTime(now);
            equipment.setUpdateTime(now);
            equipment.setDeleted(false);
            equipmentMapper.insertSelective(equipment);
            return;
        }

        XhyPractitionerEquipment dbEquipment = equipmentMapper.selectByPrimaryKey(dto.getId());
        AssertUtils.error(dbEquipment == null || Boolean.TRUE.equals(dbEquipment.getDeleted()), "仪器设备不存在");
        AssertUtils.error(!dto.getShId().equals(dbEquipment.getShId()), "无权操作该仪器设备");
        validatePractitioner(dto.getShId(), dbEquipment.getPractitionerId());

        XhyPractitionerEquipment update = new XhyPractitionerEquipment();
        update.setId(dto.getId());
        update.setEquipmentName(StringUtils.trimToEmpty(dto.getEquipmentName()));
        update.setSpecModel(StringUtils.trimToNull(dto.getSpecModel()));
        update.setEquipmentNo(StringUtils.trimToNull(dto.getEquipmentNo()));
        update.setQuantity(quantity);
        update.setVerificationStatus(dto.getVerificationStatus());
        update.setRemark(StringUtils.trimToNull(dto.getRemark()));
        update.setUpdateTime(now);
        equipmentMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Integer shId, List<Long> ids) {
        AssertUtils.error(shId == null || ids == null || ids.isEmpty(), "参数不能为空");

        ZPExample example = new ZPExample(XhyPractitionerEquipment.class);
        example.or().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
        List<XhyPractitionerEquipment> equipmentList = equipmentMapper.selectByExample(example);
        AssertUtils.error(equipmentList == null || equipmentList.isEmpty(), "仪器设备不存在");

        Date now = new Date();
        List<XhyPractitionerEquipment> updateList = equipmentList.stream().map(item -> {
            XhyPractitionerEquipment update = new XhyPractitionerEquipment();
            update.setId(item.getId());
            update.setDeleted(true);
            update.setUpdateTime(now);
            return update;
        }).collect(Collectors.toList());
        equipmentMapper.batchUpdateSelective(updateList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByPractitionerIds(List<Long> practitionerIds) {
        if (practitionerIds == null || practitionerIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyPractitionerEquipment.class);
        example.or().andIn("practitionerId", practitionerIds).andEqualTo("deleted", false);
        List<XhyPractitionerEquipment> equipmentList = equipmentMapper.selectByExample(example);
        if (equipmentList == null || equipmentList.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<XhyPractitionerEquipment> updateList = equipmentList.stream().map(item -> {
            XhyPractitionerEquipment update = new XhyPractitionerEquipment();
            update.setId(item.getId());
            update.setDeleted(true);
            update.setUpdateTime(now);
            return update;
        }).collect(Collectors.toList());
        equipmentMapper.batchUpdateSelective(updateList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceAll(Integer shId, Long practitionerId, List<PractitionerEquipmentItem> list) {
        AssertUtils.error(shId == null || practitionerId == null, "参数不能为空");
        validatePractitioner(shId, practitionerId);
        removeByPractitionerIds(Collections.singletonList(practitionerId));

        if (list == null || list.isEmpty()) {
            return;
        }
        Date now = new Date();
        for (PractitionerEquipmentItem item : list) {
            AssertUtils.error(item == null || StringUtils.isBlank(item.getEquipmentName()), "仪器设备名称不能为空");
            PractitionerEquipmentVerificationStatusEnum.validate(item.getVerificationStatus());
            int quantity = item.getQuantity() == null ? 1 : item.getQuantity();
            AssertUtils.error(quantity < 1, "数量不能小于1");

            XhyPractitionerEquipment equipment = new XhyPractitionerEquipment();
            equipment.setId(SequenceUtils.getLongSequence());
            equipment.setShId(shId);
            equipment.setPractitionerId(practitionerId);
            equipment.setEquipmentName(StringUtils.trimToEmpty(item.getEquipmentName()));
            equipment.setSpecModel(StringUtils.trimToNull(item.getSpecModel()));
            equipment.setEquipmentNo(StringUtils.trimToNull(item.getEquipmentNo()));
            equipment.setQuantity(quantity);
            equipment.setVerificationStatus(item.getVerificationStatus());
            equipment.setRemark(StringUtils.trimToNull(item.getRemark()));
            equipment.setCreateTime(now);
            equipment.setUpdateTime(now);
            equipment.setDeleted(false);
            equipmentMapper.insertSelective(equipment);
        }
    }

    private void validatePractitioner(Integer shId, Long practitionerId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()), "从业机构不存在");
        AssertUtils.error(!shId.equals(practitioner.getShId()), "无权操作该从业机构");
    }

    private PractitionerEquipmentVo toVo(XhyPractitionerEquipment equipment) {
        PractitionerEquipmentVo vo = new PractitionerEquipmentVo();
        BeanUtils.copyProperties(equipment, vo);
        return vo;
    }
}

package com.shy.db.bo.listener;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.lang.TypeReference;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.db.dto.RaceResultsImportDto;
import com.shy.db.entity.ZpActivityAgendaUser;
import com.shy.db.service.SignUpUserService;
import com.shy.db.vo.AgendaUserVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 赛事成绩导入监听器
 * 注意事项：
 * 1、号码布和参赛项目相同视为同一记录
 * 2、errorMap 存放的是不符合系统规范的数据的行数。
 * 3、导入的数据需要在赛事成绩列表中存在，而是否存在与成绩列表取决于用户是否报名并签到该赛事
 * 4、不存在于成绩列表中的记录的行数（只考虑号码布，参赛项目）视为未知记录，对应的是 unKnownScanCodeList 和 unKnownAgendaNameList 两个list
 * 5、Excel中存在重复的记录（重复的依据见第一条）返回的数据对应的为 repeatScanCodeAgendaNameList
 * 6、当Excel中的数据与系统中的数据重复时（重复的依据见第一条），使用 cover 判断是否覆盖
 * 7、正确的导入数据暂存在redis中，前端回显错误数据后由用户自行决定是否导入
 *
 * @author liujinhua
 * @since 2.7.7
 */
public class RaceResultsImportListener extends AnalysisEventListener<RaceResultsImportDto> {
    private final SignUpUserService signUpUserService;
    private final Long suId;
    private final List<String> signUpUserScanCodeList;
    private final List<String> agendaNameList;
    private final Map<String, Object> errorMap;
    //是否覆盖成绩
    private final Boolean cover;
    //系统中不存在的号码布，回显用
    private final List<Integer> unKnownScanCodeList = new ArrayList<>();
    //系统中不存在的参赛项目，回显用
    private final List<Integer> unKnownAgendaNameList = new ArrayList<>();
    private final List<RaceResultsImportDto> noRepeatScanCodeAgendaNameList = new ArrayList<>();
    //Excel中重复的数据（号码布和参赛项目相同视为两条记录相同）
    private final List<Integer> repeatScanCodeAgendaNameList = new ArrayList<>();

    private final List<Integer> scanCodeNotExistAgendaNameList = new ArrayList<>();
    private final List<ZpActivityAgendaUser> importData;
    private final Map<String, List<AgendaUserVo>> agendaMap;


    public RaceResultsImportListener(Boolean cover, SignUpUserService signUpUserService, List<String> signUpUserScanCodeList, Long suId, Map<String, List<AgendaUserVo>> agendaMap,
                                     List<String> agendaNameList, Map<String, Object> errorMap, List<ZpActivityAgendaUser> importData) {
        this.signUpUserService = signUpUserService;
        this.signUpUserScanCodeList = signUpUserScanCodeList;
        this.suId = suId;
        this.agendaNameList = agendaNameList;
        this.errorMap = errorMap;
        this.cover = cover;
        this.importData = importData;
        this.agendaMap = agendaMap;
    }


    @Override
    public void invoke(RaceResultsImportDto raceResultsImportDto, AnalysisContext analysisContext) {
        String scanCode = raceResultsImportDto.getScanCode();
        String agendaName = raceResultsImportDto.getAgendaName();
        if (StringUtils.isBlank(scanCode) || StringUtils.isBlank(agendaName)) {
            throw new ValidateException("导入失败，号码布和参赛项目为必填项，请填写完整后再导入");
        }
        //行号
        Integer rowIndex = analysisContext.readRowHolder().getRowIndex() + 1;
        AtomicBoolean isRepeat = new AtomicBoolean(false);
        if (!signUpUserScanCodeList.contains(scanCode)) {
            unKnownScanCodeList.add(rowIndex);
        }
        if (!agendaNameList.contains(agendaName)) {
            unKnownAgendaNameList.add(rowIndex);
        }
        List<AgendaUserVo> agendaUserVoList = agendaMap.get(scanCode);
        if (agendaUserVoList != null && !agendaUserVoList.isEmpty()) {
            List<String> scanCodeAgendaList = agendaUserVoList.stream().filter(Objects::nonNull)
                    .map(AgendaUserVo::getAgendaName).filter(StringUtils::isNotBlank).collect(Collectors.toList());
            if (!scanCodeAgendaList.contains(agendaName)) {
                scanCodeNotExistAgendaNameList.add(rowIndex);
            }
        }
        //检查同一参赛项目，同一号码布是否存在数据冗余
        if (!noRepeatScanCodeAgendaNameList.isEmpty()) {
            noRepeatScanCodeAgendaNameList.forEach(e -> {
                if (e.equals(raceResultsImportDto)) {
                    isRepeat.set(true);
                    repeatScanCodeAgendaNameList.add(rowIndex);
                }
            });
        }
        if (!isRepeat.get()) {
            noRepeatScanCodeAgendaNameList.add(raceResultsImportDto);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        List<RaceResultsImportDto> existData = new ArrayList<>();
        if (!unKnownScanCodeList.isEmpty() || !unKnownAgendaNameList.isEmpty() ||
                !repeatScanCodeAgendaNameList.isEmpty() || !scanCodeNotExistAgendaNameList.isEmpty()) {
            errorMap.put("unKnownScanCodeList", unKnownScanCodeList.stream().distinct().collect(Collectors.toList()));
            errorMap.put("unKnownAgendaNameList", unKnownAgendaNameList.stream().distinct().collect(Collectors.toList()));
            errorMap.put("repeatScanCodeAgendaNameList", repeatScanCodeAgendaNameList);
            errorMap.put("scanCodeNotExistAgendaNameList", scanCodeNotExistAgendaNameList);
        }
        Map<String, Object> agendaUsers = signUpUserService.getAgendaUsers(suId, null, null, 1, 0, null);
        List<AgendaUserVo> agendaUserVoList = Convert.convert(new TypeReference<List<AgendaUserVo>>() {
        }, agendaUsers.get("list"), new ArrayList<>());

        for (AgendaUserVo agendaUserVo : agendaUserVoList) {
            RaceResultsImportDto dto = new RaceResultsImportDto();
            BeanUtils.copyProperties(agendaUserVo, dto);
            noRepeatScanCodeAgendaNameList.forEach(e -> {
                if (!cover) {
                    if (e.equals(dto) && StringUtils.isBlank(dto.getPrize()) && StringUtils.isBlank(dto.getResult())) {
                        e.setAgendaUserId(agendaUserVo.getId());
                        existData.add(e);
                    }
                } else {
                    if (e.equals(dto)) {
                        e.setAgendaUserId(agendaUserVo.getId());
                        existData.add(e);
                    }
                }
            });
        }
        if (!existData.isEmpty()) {
            for (RaceResultsImportDto existDatum : existData) {
                ZpActivityAgendaUser agendaUser = new ZpActivityAgendaUser();
                BeanUtils.copyProperties(existDatum, agendaUser);
                agendaUser.setId(existDatum.getAgendaUserId());
                importData.add(agendaUser);
            }
        }
    }
}

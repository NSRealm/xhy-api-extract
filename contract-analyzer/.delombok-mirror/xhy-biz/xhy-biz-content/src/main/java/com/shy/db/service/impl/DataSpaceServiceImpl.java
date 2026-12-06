package com.shy.db.service.impl;

import com.shy.db.service.DataSpaceService;
import com.shy.db.vo.DataSpaceVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/26
 */
@Service
public class DataSpaceServiceImpl implements DataSpaceService {

    @Override
    public DataSpaceVo getData(Integer shId, Integer dateType) {
        DataSpaceVo data = new DataSpaceVo();
        List<String> hot = new ArrayList<>();
        hot.add("文新");
        hot.add("北山");
        hot.add("灵隐");
        hot.add("古荡");
        hot.add("西溪");
        hot.add("西湖景区");

        List<String> inc = new ArrayList<>();
        inc.add("双浦镇");
        inc.add("留下");
        inc.add("蒋村");
        inc.add("转塘");
        inc.add("西溪");
        inc.add("西湖景区");

        data.setHotBranches(hot);
        data.setIncreaseBranches(inc);
        data.setActivityNum(15);
        data.setCompanyServiceNum(20);
        data.setMemberNum(35);
        data.setNewsNum(89);
        data.setSupplyNum(46);

        List<Map<String, Integer>> mi = getIndustrySort(shId);
        data.setIndustrySort(mi);

        List<Map<String, Integer>> branchMemberCount = getBranchMemberCount(shId);
        data.setBranchMemberNums(branchMemberCount);

        return data;
    }

    private List<Map<String, Integer>> getBranchMemberCount(Integer shId) {
        List<Map<String, Integer>> bm = new ArrayList<>();
        Map<String, Integer> b0 = new HashMap<>();
        b0.put("branchCount", 20);
        Map<String, Integer> b1 = new HashMap<>();
        b1.put("转塘", 200);
        Map<String, Integer> b2 = new HashMap<>();
        b2.put("留下", 300);
        Map<String, Integer> b3 = new HashMap<>();
        b3.put("西溪", 110);
        Map<String, Integer> b4 = new HashMap<>();
        b4.put("灵隐", 150);
        Map<String, Integer> b5 = new HashMap<>();
        b5.put("北山", 95);
        bm.add(b0);
        bm.add(b1);
        bm.add(b2);
        bm.add(b3);
        bm.add(b4);
        bm.add(b5);

        return bm;
    }

    private List<Map<String, Integer>> getIndustrySort(Integer shId) {
        List<Map<String, Integer>> mi = new ArrayList<>();
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("电商", 1600);
        Map<String, Integer> m2 = new HashMap<>();
        m2.put("物流", 1200);
        Map<String, Integer> m3 = new HashMap<>();
        m3.put("贸易", 800);
        Map<String, Integer> m4 = new HashMap<>();
        m4.put("机械", 600);
        Map<String, Integer> m5 = new HashMap<>();
        m5.put("其他", 900);
        mi.add(m1);
        mi.add(m2);
        mi.add(m3);
        mi.add(m4);
        mi.add(m5);
        return mi;
    }
}

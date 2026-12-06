package com.shy.admin.controller;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.XhyFormAnswerMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyUser;
import com.shy.db.util.ZPExample;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("admin/df")
@Tag(name = "数据迁移api")
public class DateTransferController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DateTransferController.class);
    @Resource
    private XhyFormAnswerMapper formAnswerMapper;
    @Resource
    private XhyUserMapper userMapper;
    @Resource
    private RedisUtil redisUtil;

    @GetMapping("/dealFirstLetter")
    public void dealFirstLetter() {
        if (redisUtil.tryLock("dealFirstLetter", 3600000)) {
            Long maxId = 0L;
            int size = 1;
            int count = 0;
            while (size > 0) {
                log.error("===============处理首字母：" + count++);
                List<XhyUser> list = getList(maxId);
                size = list.size();
                userMapper.batchUpdateSelective(list);
            }
        }
    }

    public List<XhyUser> getList(Long maxId) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andGreaterThan("id", maxId).andEqualTo("firstLetter", "").andNotEqualTo("username", "").andIsNotNull("username").andEqualTo("deleted", false);
        example.selectProperties("id", "username");
        example.setOrderByClause(" id limit 1000");
        return userMapper.selectByExample(example);
    }

    @PostMapping("/dealAnswerRepeat")
    public void dealAnswerRepeat(@RequestParam(name = "ids") List<Long> ids) {
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.and().andIn("id", ids);
        List<XhyFormAnswer> formAnswers = formAnswerMapper.selectByExample(example);
        for (XhyFormAnswer formAnswer : formAnswers) {
            if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) {
                Map<String, List<FormAnswerItem>> map = formAnswer.getAnswer();
                for (String key : map.keySet()) {
                    List<FormAnswerItem> items = map.get(key);
                    if (CommonUtil.collectionIsNotNull(items)) {
                        List<FormAnswerItem> newItems = items.stream().distinct().collect(Collectors.toList());
                        map.put(key, newItems);
                    }
                }
                XhyFormAnswer saveItem = new XhyFormAnswer();
                saveItem.setId(formAnswer.getId());
                saveItem.setAnswer(map);
                formAnswerMapper.updateByPrimaryKeySelective(saveItem);
            }
        }
    }
}

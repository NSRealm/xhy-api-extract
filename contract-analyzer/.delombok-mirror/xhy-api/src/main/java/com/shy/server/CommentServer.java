package com.shy.server;

import com.shy.db.service.CommentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/server/comment")
public class CommentServer {

    @Resource
    private CommentService commentService;

    @GetMapping("getCountBySubjectId")
    public long getCountBySubjectId(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer type){
        return commentService.getCountBySubjectId(subjectId, type);
    }
}

package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.Feedback;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.FeedbackService;
import com.gk.study.utils.HttpContextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    
    private final static Logger logger = LoggerFactory.getLogger(FeedbackController.class);
    
    @Autowired
    FeedbackService feedbackService;
    
    // 前台：提交反馈
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @Transactional
    public APIResponse create(@RequestBody Feedback feedback) {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        if (feedback.getTitle() == null || feedback.getTitle().trim().isEmpty()) {
            return new APIResponse(ResponeCode.FAIL, "反馈标题不能为空");
        }
        if (feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            return new APIResponse(ResponeCode.FAIL, "反馈内容不能为空");
        }
        feedback.setUserId(Long.parseLong(userId));
        feedbackService.createFeedback(feedback);
        return new APIResponse(ResponeCode.SUCCESS, "提交成功");
    }
    
    // 前台：我的反馈列表
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/myList", method = RequestMethod.GET)
    public APIResponse myList() {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        List<Feedback> list = feedbackService.getFeedbackList(Long.parseLong(userId), null);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 后台：获取反馈列表
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(String status) {
        List<Feedback> list = feedbackService.getFeedbackList(null, status);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 后台：回复反馈
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/reply", method = RequestMethod.POST)
    @Transactional
    public APIResponse reply(@RequestBody java.util.Map<String, Object> params) {
        Long id = null;
        if (params.get("id") != null) {
            if (params.get("id") instanceof Number) {
                id = ((Number) params.get("id")).longValue();
            } else {
                id = Long.parseLong(params.get("id").toString());
            }
        }
        String reply = params.get("reply") != null ? params.get("reply").toString() : null;
        if (id == null) {
            return new APIResponse(ResponeCode.FAIL, "反馈ID不能为空");
        }
        if (reply == null || reply.trim().isEmpty()) {
            return new APIResponse(ResponeCode.FAIL, "回复内容不能为空");
        }
        feedbackService.replyFeedback(id, reply);
        return new APIResponse(ResponeCode.SUCCESS, "回复成功");
    }
}


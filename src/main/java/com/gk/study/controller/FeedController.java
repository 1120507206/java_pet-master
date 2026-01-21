package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.FeedRecordService;
import com.gk.study.utils.HttpContextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feed")
public class FeedController {
    
    private final static Logger logger = LoggerFactory.getLogger(FeedController.class);
    
    @Autowired
    FeedRecordService feedService;
    
    // 前台：投喂猫咪
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/feed", method = RequestMethod.POST)
    @Transactional
    public APIResponse feed(@RequestBody java.util.Map<String, Object> params) {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        Long catId = null;
        if (params.get("catId") != null) {
            if (params.get("catId") instanceof Number) {
                catId = ((Number) params.get("catId")).longValue();
            } else {
                catId = Long.parseLong(params.get("catId").toString());
            }
        }
        if (catId == null) {
            return new APIResponse(ResponeCode.FAIL, "猫咪ID不能为空");
        }
        feedService.feedCat(Long.parseLong(userId), catId);
        return new APIResponse(ResponeCode.SUCCESS, "投喂成功");
    }
}


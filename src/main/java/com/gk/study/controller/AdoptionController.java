package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.AdoptionApplication;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.AdoptionApplicationService;
import com.gk.study.utils.HttpContextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/adoption")
public class AdoptionController {
    
    private final static Logger logger = LoggerFactory.getLogger(AdoptionController.class);
    
    @Autowired
    AdoptionApplicationService adoptionService;
    
    // 前台：申请领养
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    @Transactional
    public APIResponse apply(@RequestBody AdoptionApplication application) {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        if (application.getCatId() == null) {
            return new APIResponse(ResponeCode.FAIL, "猫咪ID不能为空");
        }
        application.setUserId(Long.parseLong(userId));
        adoptionService.createApplication(application);
        return new APIResponse(ResponeCode.SUCCESS, "申请成功");
    }
    
    // 前台：我的猫咪（已通过领养的）
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/myCats", method = RequestMethod.GET)
    public APIResponse myCats() {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        List<AdoptionApplication> list = adoptionService.getMyCats(Long.parseLong(userId));
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 后台：获取申请列表
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(String status) {
        List<AdoptionApplication> list = adoptionService.getApplicationList(status, null);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 后台：审核申请
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/review", method = RequestMethod.POST)
    @Transactional
    public APIResponse review(@RequestBody java.util.Map<String, Object> params) {
        Long id = null;
        if (params.get("id") != null) {
            if (params.get("id") instanceof Number) {
                id = ((Number) params.get("id")).longValue();
            } else {
                id = Long.parseLong(params.get("id").toString());
            }
        }
        String status = params.get("status") != null ? params.get("status").toString() : null;
        String reviewComment = params.get("reviewComment") != null ? params.get("reviewComment").toString() : null;
        if (id == null) {
            return new APIResponse(ResponeCode.FAIL, "申请ID不能为空");
        }
        if (status == null || status.trim().isEmpty()) {
            return new APIResponse(ResponeCode.FAIL, "审核状态不能为空");
        }
        adoptionService.reviewApplication(id, status, reviewComment);
        return new APIResponse(ResponeCode.SUCCESS, "审核成功");
    }
}


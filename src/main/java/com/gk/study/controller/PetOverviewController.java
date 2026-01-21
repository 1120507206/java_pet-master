package com.gk.study.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.AdoptionApplication;
import com.gk.study.entity.Article;
import com.gk.study.entity.Cat;
import com.gk.study.entity.User;
import com.gk.study.mapper.AdoptionApplicationMapper;
import com.gk.study.mapper.ArticleMapper;
import com.gk.study.mapper.CatMapper;
import com.gk.study.mapper.UserMapper;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/petOverview")
public class PetOverviewController {
    
    private final static Logger logger = LoggerFactory.getLogger(PetOverviewController.class);
    
    @Autowired
    UserMapper userMapper;
    
    @Autowired
    CatMapper catMapper;
    
    @Autowired
    ArticleMapper articleMapper;
    
    @Autowired
    AdoptionApplicationMapper adoptionApplicationMapper;
    
    // 后台：数据统计首页
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/count", method = RequestMethod.GET)
    public APIResponse count() {
        Map<String, Object> map = new HashMap<>();
        
        // 用户总数
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("role", String.valueOf(User.NormalUser));
        long userCount = userMapper.selectCount(userQueryWrapper);
        map.put("userCount", userCount);
        
        // 猫咪总数
        QueryWrapper<Cat> catQueryWrapper = new QueryWrapper<>();
        long catCount = catMapper.selectCount(catQueryWrapper);
        map.put("catCount", catCount);
        
        // 文章总数
        QueryWrapper<Article> articleQueryWrapper = new QueryWrapper<>();
        long articleCount = articleMapper.selectCount(articleQueryWrapper);
        map.put("articleCount", articleCount);
        
        // 待审核申请数
        QueryWrapper<AdoptionApplication> applicationQueryWrapper = new QueryWrapper<>();
        applicationQueryWrapper.eq("status", "pending");
        long pendingCount = adoptionApplicationMapper.selectCount(applicationQueryWrapper);
        map.put("pendingCount", pendingCount);
        
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", map);
    }
}


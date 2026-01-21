package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.AdoptionApplication;
import com.gk.study.entity.Cat;
import com.gk.study.entity.User;
import com.gk.study.mapper.AdoptionApplicationMapper;
import com.gk.study.mapper.CatMapper;
import com.gk.study.mapper.UserMapper;
import com.gk.study.service.AdoptionApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdoptionApplicationServiceImpl extends ServiceImpl<AdoptionApplicationMapper, AdoptionApplication> implements AdoptionApplicationService {
    
    @Autowired
    AdoptionApplicationMapper applicationMapper;
    
    @Autowired
    CatMapper catMapper;
    
    @Autowired
    UserMapper userMapper;
    
    @Override
    public List<AdoptionApplication> getApplicationList(String status, Long userId) {
        QueryWrapper<AdoptionApplication> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.isNotBlank(status) && !status.equals("-1")) {
            queryWrapper.eq("status", status);
        }
        
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        List<AdoptionApplication> applications = applicationMapper.selectList(queryWrapper);
        
        // 填充关联信息
        for (AdoptionApplication app : applications) {
            Cat cat = catMapper.selectById(app.getCatId());
            app.setCat(cat);
            if (userId == null) { // 管理员查看时才填充用户信息
                User user = userMapper.selectById(app.getUserId());
                app.setUser(user);
            }
        }
        
        return applications;
    }
    
    @Override
    public AdoptionApplication getApplicationById(Long id) {
        AdoptionApplication application = applicationMapper.selectById(id);
        if (application != null) {
            Cat cat = catMapper.selectById(application.getCatId());
            application.setCat(cat);
            User user = userMapper.selectById(application.getUserId());
            application.setUser(user);
        }
        return application;
    }
    
    @Override
    @Transactional
    public void createApplication(AdoptionApplication application) {
        application.setStatus("pending");
        application.setCreateTime(String.valueOf(System.currentTimeMillis()));
        applicationMapper.insert(application);
    }
    
    @Override
    @Transactional
    public void updateApplication(AdoptionApplication application) {
        applicationMapper.updateById(application);
    }
    
    @Override
    @Transactional
    public void reviewApplication(Long id, String status, String reviewComment) {
        AdoptionApplication application = applicationMapper.selectById(id);
        if (application != null) {
            application.setStatus(status);
            application.setReviewTime(String.valueOf(System.currentTimeMillis()));
            application.setReviewComment(reviewComment);
            
            // 如果审核通过，更新猫咪状态为已领养
            if ("approved".equals(status)) {
                Cat cat = catMapper.selectById(application.getCatId());
                if (cat != null) {
                    cat.setStatus("adopted");
                    catMapper.updateById(cat);
                }
            }
            
            applicationMapper.updateById(application);
        }
    }
    
    @Override
    public List<AdoptionApplication> getMyCats(Long userId) {
        QueryWrapper<AdoptionApplication> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("status", "approved");
        queryWrapper.orderByDesc("create_time");
        
        List<AdoptionApplication> applications = applicationMapper.selectList(queryWrapper);
        
        // 填充猫咪信息
        for (AdoptionApplication app : applications) {
            Cat cat = catMapper.selectById(app.getCatId());
            app.setCat(cat);
        }
        
        return applications;
    }
}


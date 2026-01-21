package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Feedback;
import com.gk.study.entity.User;
import com.gk.study.mapper.FeedbackMapper;
import com.gk.study.mapper.UserMapper;
import com.gk.study.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {
    
    @Autowired
    FeedbackMapper feedbackMapper;
    
    @Autowired
    UserMapper userMapper;
    
    @Override
    public List<Feedback> getFeedbackList(Long userId, String status) {
        QueryWrapper<Feedback> queryWrapper = new QueryWrapper<>();
        
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        
        if (StringUtils.isNotBlank(status) && !status.equals("-1")) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        List<Feedback> feedbacks = feedbackMapper.selectList(queryWrapper);
        
        // 填充用户信息
        for (Feedback feedback : feedbacks) {
            User user = userMapper.selectById(feedback.getUserId());
            feedback.setUser(user);
        }
        
        return feedbacks;
    }
    
    @Override
    public Feedback getFeedbackById(Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            User user = userMapper.selectById(feedback.getUserId());
            feedback.setUser(user);
        }
        return feedback;
    }
    
    @Override
    @Transactional
    public void createFeedback(Feedback feedback) {
        feedback.setStatus("pending");
        feedback.setCreateTime(String.valueOf(System.currentTimeMillis()));
        feedbackMapper.insert(feedback);
    }
    
    @Override
    @Transactional
    public void replyFeedback(Long id, String reply) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setReply(reply);
            feedback.setStatus("processed");
            feedback.setReplyTime(String.valueOf(System.currentTimeMillis()));
            feedbackMapper.updateById(feedback);
        }
    }
}


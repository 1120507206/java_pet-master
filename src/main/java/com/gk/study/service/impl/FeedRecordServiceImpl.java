package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Cat;
import com.gk.study.entity.FeedRecord;
import com.gk.study.mapper.CatMapper;
import com.gk.study.mapper.FeedRecordMapper;
import com.gk.study.service.FeedRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedRecordServiceImpl extends ServiceImpl<FeedRecordMapper, FeedRecord> implements FeedRecordService {
    
    @Autowired
    FeedRecordMapper feedRecordMapper;
    
    @Autowired
    CatMapper catMapper;
    
    @Override
    @Transactional
    public void feedCat(Long userId, Long catId) {
        // 检查用户是否有权限投喂（必须是已通过领养的猫咪）
        // 这里简化处理，实际应该检查领养申请状态
        
        // 创建投喂记录
        FeedRecord feedRecord = new FeedRecord();
        feedRecord.setUserId(userId);
        feedRecord.setCatId(catId);
        feedRecord.setFeedTime(String.valueOf(System.currentTimeMillis()));
        feedRecordMapper.insert(feedRecord);
        
        // 减少猫咪饥饿值（每次减少10，最低为0）
        Cat cat = catMapper.selectById(catId);
        if (cat != null) {
            int currentHunger = cat.getHungerValue() != null ? cat.getHungerValue() : 100;
            int newHunger = Math.max(0, currentHunger - 10);
            cat.setHungerValue(newHunger);
            catMapper.updateById(cat);
        }
    }
    
    @Override
    public List<FeedRecord> getFeedRecords(Long catId, Long userId) {
        QueryWrapper<FeedRecord> queryWrapper = new QueryWrapper<>();
        
        if (catId != null) {
            queryWrapper.eq("cat_id", catId);
        }
        
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        
        queryWrapper.orderByDesc("feed_time");
        
        return feedRecordMapper.selectList(queryWrapper);
    }
}


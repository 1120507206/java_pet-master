package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.CatDynamic;
import com.gk.study.mapper.CatDynamicMapper;
import com.gk.study.service.CatDynamicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatDynamicServiceImpl extends ServiceImpl<CatDynamicMapper, CatDynamic> implements CatDynamicService {
    
    @Autowired
    CatDynamicMapper catDynamicMapper;
    
    @Override
    public List<CatDynamic> getCatDynamics(Long catId) {
        QueryWrapper<CatDynamic> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("cat_id", catId);
        queryWrapper.orderByDesc("create_time");
        return catDynamicMapper.selectList(queryWrapper);
    }
    
    @Override
    public void createCatDynamic(CatDynamic catDynamic) {
        catDynamic.setCreateTime(String.valueOf(System.currentTimeMillis()));
        catDynamicMapper.insert(catDynamic);
    }
    
    @Override
    public void deleteCatDynamic(Long id) {
        catDynamicMapper.deleteById(id);
    }
}


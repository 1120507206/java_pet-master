package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Cat;
import com.gk.study.entity.CatDynamic;
import com.gk.study.mapper.CatDynamicMapper;
import com.gk.study.mapper.CatMapper;
import com.gk.study.service.CatService;
import com.gk.study.utils.JsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatServiceImpl extends ServiceImpl<CatMapper, Cat> implements CatService {
    
    @Autowired
    CatMapper catMapper;
    
    @Autowired
    CatDynamicMapper catDynamicMapper;
    
    @Override
    public List<Cat> getCatList(String keyword, String breed) {
        QueryWrapper<Cat> queryWrapper = new QueryWrapper<>();
        
        // 搜索
        queryWrapper.like(StringUtils.isNotBlank(keyword), "name", keyword);
        
        // 品种筛选
        if (StringUtils.isNotBlank(breed) && !breed.equals("-1")) {
            queryWrapper.eq("breed", breed);
        }
        
        // 只显示可领养的猫咪
        queryWrapper.eq("status", "available");
        
        // 按创建时间倒序
        queryWrapper.orderByDesc("create_time");
        
        List<Cat> cats = catMapper.selectList(queryWrapper);
        
        // 解析照片JSON
        for (Cat cat : cats) {
            if (StringUtils.isNotBlank(cat.getPhotos())) {
                cat.setPhotoList(JsonUtils.parseArray(cat.getPhotos(), String.class));
            }
        }
        
        return cats;
    }
    
    @Override
    public Cat getCatById(Long id) {
        Cat cat = catMapper.selectById(id);
        if (cat != null) {
            // 解析照片JSON
            if (StringUtils.isNotBlank(cat.getPhotos())) {
                cat.setPhotoList(JsonUtils.parseArray(cat.getPhotos(), String.class));
            }
            
            // 获取近期动态
            QueryWrapper<CatDynamic> dynamicQueryWrapper = new QueryWrapper<>();
            dynamicQueryWrapper.eq("cat_id", id);
            dynamicQueryWrapper.orderByDesc("create_time");
            dynamicQueryWrapper.last("LIMIT 10");
            List<CatDynamic> dynamics = catDynamicMapper.selectList(dynamicQueryWrapper);
            cat.setDynamics(dynamics);
        }
        return cat;
    }
    
    @Override
    public void createCat(Cat cat) {
        cat.setCreateTime(String.valueOf(System.currentTimeMillis()));
        cat.setUpdateTime(String.valueOf(System.currentTimeMillis()));
        
        if (cat.getHungerValue() == null) {
            cat.setHungerValue(100);
        }
        
        if (cat.getStatus() == null) {
            cat.setStatus("available");
        }
        
        // 处理照片JSON
        if (cat.getPhotoList() != null && !cat.getPhotoList().isEmpty()) {
            cat.setPhotos(JsonUtils.toJsonString(cat.getPhotoList()));
        }
        
        catMapper.insert(cat);
    }
    
    @Override
    public void deleteCat(Long id) {
        catMapper.deleteById(id);
    }
    
    @Override
    public void updateCat(Cat cat) {
        cat.setUpdateTime(String.valueOf(System.currentTimeMillis()));
        
        // 处理照片JSON
        if (cat.getPhotoList() != null && !cat.getPhotoList().isEmpty()) {
            cat.setPhotos(JsonUtils.toJsonString(cat.getPhotoList()));
        }
        
        catMapper.updateById(cat);
    }
    
    @Override
    public List<String> getBreedList() {
        QueryWrapper<Cat> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("DISTINCT breed");
        queryWrapper.isNotNull("breed");
        queryWrapper.ne("breed", "");
        List<Cat> cats = catMapper.selectList(queryWrapper);
        return cats.stream()
                .map(Cat::getBreed)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }
}


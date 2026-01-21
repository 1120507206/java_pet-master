package com.gk.study.service;

import com.gk.study.entity.CatDynamic;

import java.util.List;

public interface CatDynamicService {
    List<CatDynamic> getCatDynamics(Long catId);
    void createCatDynamic(CatDynamic catDynamic);
    void deleteCatDynamic(Long id);
}


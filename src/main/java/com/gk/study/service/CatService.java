package com.gk.study.service;

import com.gk.study.entity.Cat;

import java.util.List;

public interface CatService {
    List<Cat> getCatList(String keyword, String breed);
    Cat getCatById(Long id);
    void createCat(Cat cat);
    void deleteCat(Long id);
    void updateCat(Cat cat);
    List<String> getBreedList();
}


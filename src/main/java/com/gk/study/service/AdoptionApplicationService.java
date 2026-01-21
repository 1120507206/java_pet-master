package com.gk.study.service;

import com.gk.study.entity.AdoptionApplication;

import java.util.List;

public interface AdoptionApplicationService {
    List<AdoptionApplication> getApplicationList(String status, Long userId);
    AdoptionApplication getApplicationById(Long id);
    void createApplication(AdoptionApplication application);
    void updateApplication(AdoptionApplication application);
    void reviewApplication(Long id, String status, String reviewComment);
    List<AdoptionApplication> getMyCats(Long userId);
}


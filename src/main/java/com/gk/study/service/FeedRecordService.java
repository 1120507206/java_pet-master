package com.gk.study.service;

import com.gk.study.entity.FeedRecord;

import java.util.List;

public interface FeedRecordService {
    void feedCat(Long userId, Long catId);
    List<FeedRecord> getFeedRecords(Long catId, Long userId);
}


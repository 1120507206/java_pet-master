package com.gk.study.service;

import com.gk.study.entity.Feedback;

import java.util.List;

public interface FeedbackService {
    List<Feedback> getFeedbackList(Long userId, String status);
    Feedback getFeedbackById(Long id);
    void createFeedback(Feedback feedback);
    void replyFeedback(Long id, String reply);
}


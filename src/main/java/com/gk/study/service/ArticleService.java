package com.gk.study.service;

import com.gk.study.entity.Article;

import java.util.List;

public interface ArticleService {
    List<Article> getArticleList(String keyword);
    Article getArticleById(Long id, Long userId);
    void createArticle(Article article);
    void deleteArticle(Long id);
    void updateArticle(Article article);
    void likeArticle(Long articleId, Long userId);
    void unlikeArticle(Long articleId, Long userId);
}


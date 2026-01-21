package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Article;
import com.gk.study.entity.ArticleLike;
import com.gk.study.mapper.ArticleLikeMapper;
import com.gk.study.mapper.ArticleMapper;
import com.gk.study.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    
    @Autowired
    ArticleMapper articleMapper;
    
    @Autowired
    ArticleLikeMapper articleLikeMapper;
    
    @Override
    public List<Article> getArticleList(String keyword) {
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        
        // 搜索
        queryWrapper.like(StringUtils.isNotBlank(keyword), "title", keyword);
        
        // 只显示已发布的文章
        queryWrapper.eq("status", "published");
        
        // 按创建时间倒序
        queryWrapper.orderByDesc("create_time");
        
        return articleMapper.selectList(queryWrapper);
    }
    
    @Override
    public Article getArticleById(Long id, Long userId) {
        Article article = articleMapper.selectById(id);
        
        if (article != null) {
            // 增加浏览量
            article.setPv((article.getPv() != null ? article.getPv() : 0) + 1);
            articleMapper.updateById(article);
            
            // 检查用户是否已点赞
            if (userId != null) {
                QueryWrapper<ArticleLike> likeQueryWrapper = new QueryWrapper<>();
                likeQueryWrapper.eq("article_id", id);
                likeQueryWrapper.eq("user_id", userId);
                ArticleLike like = articleLikeMapper.selectOne(likeQueryWrapper);
                article.setIsLiked(like != null);
            }
        }
        
        return article;
    }
    
    @Override
    @Transactional
    public void createArticle(Article article) {
        article.setCreateTime(String.valueOf(System.currentTimeMillis()));
        article.setUpdateTime(String.valueOf(System.currentTimeMillis()));
        
        if (article.getLikeCount() == null) {
            article.setLikeCount(0);
        }
        
        if (article.getPv() == null) {
            article.setPv(0);
        }
        
        if (article.getStatus() == null) {
            article.setStatus("published");
        }
        
        articleMapper.insert(article);
    }
    
    @Override
    @Transactional
    public void deleteArticle(Long id) {
        articleMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateArticle(Article article) {
        article.setUpdateTime(String.valueOf(System.currentTimeMillis()));
        articleMapper.updateById(article);
    }
    
    @Override
    @Transactional
    public void likeArticle(Long articleId, Long userId) {
        // 检查是否已点赞
        QueryWrapper<ArticleLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("article_id", articleId);
        queryWrapper.eq("user_id", userId);
        ArticleLike existingLike = articleLikeMapper.selectOne(queryWrapper);
        
        if (existingLike == null) {
            // 添加点赞记录
            ArticleLike like = new ArticleLike();
            like.setArticleId(articleId);
            like.setUserId(userId);
            like.setCreateTime(String.valueOf(System.currentTimeMillis()));
            articleLikeMapper.insert(like);
            
            // 增加点赞数
            Article article = articleMapper.selectById(articleId);
            if (article != null) {
                article.setLikeCount((article.getLikeCount() != null ? article.getLikeCount() : 0) + 1);
                articleMapper.updateById(article);
            }
        }
    }
    
    @Override
    @Transactional
    public void unlikeArticle(Long articleId, Long userId) {
        // 删除点赞记录
        QueryWrapper<ArticleLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("article_id", articleId);
        queryWrapper.eq("user_id", userId);
        articleLikeMapper.delete(queryWrapper);
        
        // 减少点赞数
        Article article = articleMapper.selectById(articleId);
        if (article != null && article.getLikeCount() != null && article.getLikeCount() > 0) {
            article.setLikeCount(article.getLikeCount() - 1);
            articleMapper.updateById(article);
        }
    }
}


package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.Article;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.ArticleService;
import com.gk.study.utils.HttpContextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/article")
public class ArticleController {
    
    private final static Logger logger = LoggerFactory.getLogger(ArticleController.class);
    
    @Autowired
    ArticleService articleService;
    
    @Value("${File.uploadPath}")
    private String uploadPath;
    
    // 前台：获取文章列表
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(String keyword) {
        List<Article> list = articleService.getArticleList(keyword);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 前台：获取文章详情
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public APIResponse detail(Long id) {
        String userId = HttpContextUtils.getUserId();
        Long userIdLong = userId != null ? Long.parseLong(userId) : null;
        Article article = articleService.getArticleById(id, userIdLong);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", article);
    }
    
    // 前台：点赞文章
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/like", method = RequestMethod.POST)
    @Transactional
    public APIResponse like(@RequestBody java.util.Map<String, Object> params) {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        Long articleId = null;
        if (params.get("articleId") != null) {
            if (params.get("articleId") instanceof Number) {
                articleId = ((Number) params.get("articleId")).longValue();
            } else {
                articleId = Long.parseLong(params.get("articleId").toString());
            }
        }
        if (articleId == null) {
            return new APIResponse(ResponeCode.FAIL, "文章ID不能为空");
        }
        articleService.likeArticle(articleId, Long.parseLong(userId));
        return new APIResponse(ResponeCode.SUCCESS, "点赞成功");
    }
    
    // 前台：取消点赞
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/unlike", method = RequestMethod.POST)
    @Transactional
    public APIResponse unlike(@RequestBody java.util.Map<String, Object> params) {
        String userId = HttpContextUtils.getUserId();
        if (userId == null) {
            return new APIResponse(ResponeCode.FAIL, "未登录");
        }
        Long articleId = null;
        if (params.get("articleId") != null) {
            if (params.get("articleId") instanceof Number) {
                articleId = ((Number) params.get("articleId")).longValue();
            } else {
                articleId = Long.parseLong(params.get("articleId").toString());
            }
        }
        if (articleId == null) {
            return new APIResponse(ResponeCode.FAIL, "文章ID不能为空");
        }
        articleService.unlikeArticle(articleId, Long.parseLong(userId));
        return new APIResponse(ResponeCode.SUCCESS, "取消点赞成功");
    }
    
    // 后台：创建文章
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @Transactional
    public APIResponse create(Article article) throws IOException {
        String coverUrl = saveImage(article.getCoverFile(), "article");
        if (!StringUtils.isEmpty(coverUrl)) {
            article.setCover(coverUrl);
        }
        articleService.createArticle(article);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }
    
    // 后台：删除文章
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public APIResponse delete(String ids) {
        String[] arr = ids.split(",");
        for (String id : arr) {
            articleService.deleteArticle(Long.parseLong(id));
        }
        return new APIResponse(ResponeCode.SUCCESS, "删除成功");
    }
    
    // 后台：更新文章
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @Transactional
    public APIResponse update(Article article) throws IOException {
        String coverUrl = saveImage(article.getCoverFile(), "article");
        if (!StringUtils.isEmpty(coverUrl)) {
            article.setCover(coverUrl);
        }
        articleService.updateArticle(article);
        return new APIResponse(ResponeCode.SUCCESS, "更新成功");
    }
    
    private String saveImage(MultipartFile file, String subFolder) throws IOException {
        String newFileName = null;
        if (file != null && !file.isEmpty()) {
            String oldFileName = file.getOriginalFilename();
            String randomStr = UUID.randomUUID().toString();
            newFileName = randomStr + oldFileName.substring(oldFileName.lastIndexOf("."));
            String filePath = uploadPath + File.separator + subFolder + File.separator + newFileName;
            File destFile = new File(filePath);
            if (!destFile.getParentFile().exists()) {
                destFile.getParentFile().mkdirs();
            }
            file.transferTo(destFile);
        }
        return newFileName;
    }
}


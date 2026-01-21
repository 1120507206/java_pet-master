package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Data
@TableName("b_article")
public class Article implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public String title;
    
    @TableField
    public String content;
    
    @TableField
    public String cover;
    
    @TableField
    public Integer likeCount;
    
    @TableField
    public Integer pv;
    
    @TableField
    public String status; // published-已发布，draft-草稿
    
    @TableField
    public String createTime;
    
    @TableField
    public String updateTime;
    
    @TableField(exist = false)
    public MultipartFile coverFile;
    
    @TableField(exist = false)
    public Boolean isLiked; // 当前用户是否已点赞
}


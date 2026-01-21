package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("b_feed_record")
public class FeedRecord implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public Long userId;
    
    @TableField
    public Long catId;
    
    @TableField
    public String feedTime;
    
    @TableField(exist = false)
    public Cat cat; // 关联的猫咪信息
    
    @TableField(exist = false)
    public User user; // 关联的用户信息
}


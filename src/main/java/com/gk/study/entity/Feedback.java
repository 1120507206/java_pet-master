package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("b_feedback")
public class Feedback implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public Long userId;
    
    @TableField
    public String title;
    
    @TableField
    public String content;
    
    @TableField
    public String status; // pending-待处理，processed-已处理
    
    @TableField
    public String reply;
    
    @TableField
    public String createTime;
    
    @TableField
    public String replyTime;
    
    @TableField(exist = false)
    public User user; // 关联的用户信息
}


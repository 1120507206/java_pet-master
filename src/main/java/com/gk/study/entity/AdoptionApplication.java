package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("b_adoption_application")
public class AdoptionApplication implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public Long userId;
    
    @TableField
    public Long catId;
    
    @TableField
    public String reason;
    
    @TableField
    public String status; // pending-待审核，approved-已通过，rejected-已拒绝
    
    @TableField
    public String createTime;
    
    @TableField
    public String reviewTime;
    
    @TableField
    public String reviewComment;
    
    @TableField(exist = false)
    public Cat cat; // 关联的猫咪信息
    
    @TableField(exist = false)
    public User user; // 关联的用户信息
}


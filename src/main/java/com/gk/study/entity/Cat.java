package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;

@Data
@TableName("b_cat")
public class Cat implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public String name;
    
    @TableField
    public String breed;
    
    @TableField
    public Integer age;
    
    @TableField
    public String gender;
    
    @TableField
    public String personality;
    
    @TableField
    public String photos; // JSON字符串，存储多个照片文件名
    
    @TableField
    public String cover;
    
    @TableField
    public String status; // available-可领养，adopted-已领养，sick-生病，other-其他
    
    @TableField
    public Integer hungerValue;
    
    @TableField
    public String description;
    
    @TableField
    public String createTime;
    
    @TableField
    public String updateTime;
    
    @TableField(exist = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    public MultipartFile coverFile;
    
    @TableField(exist = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<MultipartFile> photoFiles;
    
    @TableField(exist = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<String> photoList; // 解析后的照片列表
    
    @TableField(exist = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<CatDynamic> dynamics; // 近期动态
}


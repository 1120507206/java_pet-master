package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.Cat;
import com.gk.study.entity.CatDynamic;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.CatDynamicService;
import com.gk.study.service.CatService;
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
@RequestMapping("/cat")
public class CatController {
    
    private final static Logger logger = LoggerFactory.getLogger(CatController.class);
    
    @Autowired
    CatService catService;
    
    @Autowired
    CatDynamicService catDynamicService;
    
    @Value("${File.uploadPath}")
    private String uploadPath;
    
    // 前台：获取猫咪列表
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(String keyword, String breed) {
        List<Cat> list = catService.getCatList(keyword, breed);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }
    
    // 前台：获取猫咪详情
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public APIResponse detail(Long id) {
        Cat cat = catService.getCatById(id);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", cat);
    }
    
    // 前台：获取品种列表
    @RequestMapping(value = "/breeds", method = RequestMethod.GET)
    public APIResponse breeds() {
        List<String> breeds = catService.getBreedList();
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", breeds);
    }
    
    // 后台：创建猫咪
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/create", method = RequestMethod.POST, consumes = "multipart/form-data")
    @Transactional
    public APIResponse create(@ModelAttribute Cat cat) throws IOException {
        // 清空不需要的字段，避免类型转换错误
        cat.setDynamics(null);
        cat.setPhotoList(null);
        
        String coverUrl = saveImage(cat.getCoverFile(), "cat");
        if (!StringUtils.isEmpty(coverUrl)) {
            cat.setCover(coverUrl);
        }
        
        // 处理多张照片
        if (cat.getPhotoFiles() != null && !cat.getPhotoFiles().isEmpty()) {
            List<String> photoUrls = new java.util.ArrayList<>();
            for (MultipartFile file : cat.getPhotoFiles()) {
                String url = saveImage(file, "cat");
                if (!StringUtils.isEmpty(url)) {
                    photoUrls.add(url);
                }
            }
            cat.setPhotoList(photoUrls);
        }
        
        catService.createCat(cat);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }
    
    // 后台：删除猫咪
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public APIResponse delete(String ids) {
        String[] arr = ids.split(",");
        for (String id : arr) {
            catService.deleteCat(Long.parseLong(id));
        }
        return new APIResponse(ResponeCode.SUCCESS, "删除成功");
    }
    
    // 后台：更新猫咪
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/update", method = RequestMethod.POST, consumes = "multipart/form-data")
    @Transactional
    public APIResponse update(@ModelAttribute Cat cat) throws IOException {
        // 清空不需要的字段，避免类型转换错误
        cat.setDynamics(null);
        cat.setPhotoList(null);
        
        String coverUrl = saveImage(cat.getCoverFile(), "cat");
        if (!StringUtils.isEmpty(coverUrl)) {
            cat.setCover(coverUrl);
        }
        
        // 处理多张照片
        if (cat.getPhotoFiles() != null && !cat.getPhotoFiles().isEmpty()) {
            List<String> photoUrls = new java.util.ArrayList<>();
            for (MultipartFile file : cat.getPhotoFiles()) {
                String url = saveImage(file, "cat");
                if (!StringUtils.isEmpty(url)) {
                    photoUrls.add(url);
                }
            }
            cat.setPhotoList(photoUrls);
        }
        
        catService.updateCat(cat);
        return new APIResponse(ResponeCode.SUCCESS, "更新成功");
    }
    
    // 后台：添加猫咪动态
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/addDynamic", method = RequestMethod.POST)
    @Transactional
    public APIResponse addDynamic(@RequestBody CatDynamic catDynamic) {
        if (catDynamic.getCatId() == null) {
            return new APIResponse(ResponeCode.FAIL, "猫咪ID不能为空");
        }
        if (catDynamic.getContent() == null || catDynamic.getContent().trim().isEmpty()) {
            return new APIResponse(ResponeCode.FAIL, "动态内容不能为空");
        }
        catDynamicService.createCatDynamic(catDynamic);
        return new APIResponse(ResponeCode.SUCCESS, "添加成功");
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


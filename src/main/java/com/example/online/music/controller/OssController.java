package com.example.online.music.controller;

import com.example.online.music.service.ObjectStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 阿里云对象存储服务对外接口
 *
 * @author yaojianfeng
 */
@RestController
@RequestMapping("oss")
public class OssController {

    @Autowired
    private ObjectStoreService objectStoreService;

    /**
     * 新建一个方法,方法名叫test
     */
    @RequestMapping("test")
    public String test() {
        return "This is a test method.";
    }


    /**
     * @param file
     * @return
     */
    @RequestMapping("upload")
    public String upload(@RequestParam("file") MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String filePath;
        try {
            filePath = objectStoreService.uploadFile("img/swiper", fileName, file);
        } catch (IOException e) {
            e.printStackTrace();
            return "File upload failed.";
        }

        return filePath;
    }




}

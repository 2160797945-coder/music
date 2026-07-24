package com.example.online.music.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 阿里云对象存储服务接口
 * @author yaojianfeng
 */
public interface ObjectStoreService {
    /**
     * 文件上传
     * @param dirName 存储路径
     * @param objectName 文件名
     * @param file 文件
     * @return 文件访问路径
     * @throws IOException 有可能抛出IO异常
     */
    public String uploadFile(String dirName, String objectName, MultipartFile file) throws IOException;

    public void deleteFile(String objectName);
}
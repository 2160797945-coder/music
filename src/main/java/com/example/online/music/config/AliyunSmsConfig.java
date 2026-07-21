package com.example.online.music.config;

import com.example.online.music.service.impl.SmsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;


@Configuration
public class AliyunSmsConfig {

    @Value("${aliyun.sms.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.sms.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.sms.signName}")
    private String signName;

    @Value("${aliyun.sms.templateCode}")
    private String templateCode;

    @Value("${aliyun.sms.regionId}")
    private String regionId;

    @Bean
    public SmsServiceImpl smsService() {
        return new SmsServiceImpl(accessKeyId, accessKeySecret, regionId, templateCode, signName);
    }
}
